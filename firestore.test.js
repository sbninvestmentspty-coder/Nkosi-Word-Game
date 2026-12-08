const {
  initializeTestEnvironment,
  assertFails,
  assertSucceeds,
} = require("@firebase/rules-unit-testing");
const { test, before, after, beforeEach } = require("node:test");
const fs = require("node:fs");

let testEnv;
const PROJECT_ID = process.env.GCP_PROJECT || "demo-no-project";
const ALICE_UID = "alice_123";
const BOB_UID = "bob_456";

const [emulatorHost, emulatorPortStr] = (process.env.FIRESTORE_EMULATOR_HOST || "127.0.0.1:8085").split(":");
const emulatorPort = parseInt(emulatorPortStr, 10);

before(async () => {
  const rules = fs.readFileSync("./firestore.rules", "utf8");
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: emulatorHost,
      port: emulatorPort,
    },
  });
});

after(async () => {
  if (testEnv) {
    await testEnv.cleanup();
  }
});

beforeEach(async () => {
  if (testEnv) {
    await testEnv.clearFirestore();
  }
});

function validProfilePayload(uid, ts) {
  return {
    userId: uid,
    displayName: "Nkosi Player",
    coins: 120,
    currentLevel: 1,
    highestLevelUnlocked: 1,
    totalWordsFound: 0,
    totalBonusWords: 0,
    dailyStreak: 0,
    hintsUsed: 0,
    soundEnabled: true,
    createdAt: ts,
    updatedAt: ts,
  };
}

function validLevelPayload(uid, levelNumber, ts) {
  return {
    userId: uid,
    levelNumber,
    dailyChallenge: false,
    foundWords: ["LOW", "BOW"],
    bonusWords: ["OWL"],
    revealedCells: ["0_0"],
    completed: false,
    starsEarned: 0,
    createdAt: ts,
    updatedAt: ts,
  };
}

test("Unauthenticated user cannot read or write profiles or levelStates", async () => {
  const unauthDb = testEnv.unauthenticatedContext().firestore();
  const past = new Date(Date.now() - 2000);
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).get());
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, past)));
  await assertFails(unauthDb.collection("users").doc(ALICE_UID).collection("levelStates").get());
  await assertFails(
    unauthDb.collection("users").doc(ALICE_UID).collection("levelStates").doc("level_1").set(
      validLevelPayload(ALICE_UID, 1, past)
    )
  );
});

test("Owner can create, read, and partially update user profile", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 150,
      currentLevel: 2,
      highestLevelUnlocked: 2,
      totalWordsFound: 4,
      lastDailyDate: "2026-12-04",
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject immutable createdAt mutation
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      createdAt: new Date(Date.now() - 500),
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject ghost field
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      isAdmin: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject future timestamp
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).update({
      coins: 200,
      updatedAt: new Date(Date.now() + 60000),
    })
  );
});

test("Cross-user isolation blocks Bob from reading or writing Alice profile and levels", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const bobDb = testEnv.authenticatedContext(BOB_UID).firestore();
  const created = new Date(Date.now() - 10000);

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).set(validProfilePayload(ALICE_UID, created))
  );
  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelStates").doc("level_1").set(
      validLevelPayload(ALICE_UID, 1, created)
    )
  );

  await assertFails(bobDb.collection("users").doc(ALICE_UID).get());
  await assertFails(bobDb.collection("users").doc(ALICE_UID).update({ coins: 9999, updatedAt: new Date(Date.now() - 500) }));
  await assertFails(bobDb.collection("users").doc(ALICE_UID).collection("levelStates").get());
  await assertFails(
    bobDb.collection("users").doc(ALICE_UID).collection("levelStates").doc("level_1").update({
      completed: true,
      updatedAt: new Date(Date.now() - 500),
    })
  );
});

test("Owner can list empty/populated levelStates and update progress safely", async () => {
  const aliceDb = testEnv.authenticatedContext(ALICE_UID).firestore();
  const created = new Date(Date.now() - 10000);

  // Empty subcollection list must succeed without referencing resource.data
  await assertSucceeds(aliceDb.collection("users").doc(ALICE_UID).collection("levelStates").get());

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelStates").doc("level_1").set(
      validLevelPayload(ALICE_UID, 1, created)
    )
  );

  await assertSucceeds(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelStates").doc("level_1").update({
      foundWords: ["LOW", "BOW", "BOWL", "BLOW"],
      completed: true,
      starsEarned: 3,
      updatedAt: new Date(Date.now() - 1000),
    })
  );

  // Reject mutating immutable levelNumber
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelStates").doc("level_1").update({
      levelNumber: 99,
      updatedAt: new Date(Date.now() - 500),
    })
  );

  // Reject @DocumentId `id` injection on create
  await assertFails(
    aliceDb.collection("users").doc(ALICE_UID).collection("levelStates").doc("level_2").set({
      id: "level_2",
      ...validLevelPayload(ALICE_UID, 2, created),
    })
  );
});
