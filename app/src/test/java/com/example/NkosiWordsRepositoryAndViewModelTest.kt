package com.example

import com.example.data.local.LevelStateEntity
import com.example.data.local.NkosiDao
import com.example.data.local.NkosiWordsRepository
import com.example.data.local.PlayerProfileEntity
import com.example.ui.game.GameUiState
import com.example.ui.game.NkosiWordsViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class NkosiWordsRepositoryAndViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private class InMemoryNkosiDao : NkosiDao {
        private val profileFlow = MutableStateFlow<PlayerProfileEntity?>(null)
        private val levelsFlow = MutableStateFlow<Map<String, LevelStateEntity>>(emptyMap())

        override fun observeProfile(): Flow<PlayerProfileEntity?> = profileFlow

        override suspend fun getProfileOnce(): PlayerProfileEntity? = profileFlow.value

        override suspend fun upsertProfile(profile: PlayerProfileEntity) {
            profileFlow.value = profile
        }

        override fun observeLevelStates(): Flow<List<LevelStateEntity>> =
            levelsFlow.map { it.values.sortedBy { state -> state.levelNumber } }

        override suspend fun getLevelStateOnce(id: String): LevelStateEntity? = levelsFlow.value[id]

        override suspend fun upsertLevelState(state: LevelStateEntity) {
            levelsFlow.value = levelsFlow.value + (state.id to state)
        }

        override suspend fun clearAllLevelStates() {
            levelsFlow.value = emptyMap()
        }

        override suspend fun clearProfile() {
            profileFlow.value = null
        }
    }

    @Test
    fun `repository tracks level completion, stars, replay, and reset`() = runTest {
        val dao = InMemoryNkosiDao()
        val repo = NkosiWordsRepository(dao)

        repo.ensureProfileExists()
        val initial = repo.observeProfile().first()!!
        assertEquals(150L, initial.coins)
        assertEquals(1L, initial.currentLevel)

        repo.saveGameplayMove(
            levelId = "level_1",
            levelNumber = 1,
            dailyChallenge = false,
            foundWords = listOf("LOW", "BOW", "BOWL", "BLOW"),
            bonusWords = listOf("OWL"),
            revealedCells = emptyList(),
            completed = true,
            starsEarned = 3,
            coinsDelta = 40L,
            wordsDelta = 4L,
            bonusDelta = 1L,
            hintsDelta = 0L,
            highestLevelUnlockedCandidate = 2L,
            dailyStreak = 0L,
            lastDailyDate = null
        )

        val afterWin = repo.observeProfile().first()!!
        assertEquals(190L, afterWin.coins)
        assertEquals(2L, afterWin.highestLevelUnlocked)
        assertEquals(1L, afterWin.levelsCompleted)
        assertEquals(3L, afterWin.totalStars)

        repo.updateActiveLevel(2L)
        assertEquals(2L, repo.observeProfile().first()!!.currentLevel)

        repo.resetLevelForReplay("level_1")
        val replayed = dao.getLevelStateOnce("level_1")!!
        assertFalse(replayed.completed)
        assertTrue(replayed.foundWords.isEmpty())
        assertEquals(3L, replayed.bestStars)
        assertEquals(listOf("OWL"), replayed.bonusWords)

        repo.resetAllProgress()
        val resetProfile = repo.observeProfile().first()!!
        assertEquals(150L, resetProfile.coins)
        assertEquals(1L, resetProfile.currentLevel)
        assertEquals(0L, resetProfile.totalStars)
        assertTrue(repo.observeLevelStates().first().isEmpty())
    }

    @Test
    fun `viewmodel solves level 1, advances to level 2, and resumes on level 2 after restart`() = runTest {
        val dao = InMemoryNkosiDao()
        val repo = NkosiWordsRepository(dao)
        val vm = NkosiWordsViewModel(repo)
        val collectorJob = launch { vm.uiState.collect() }
        advanceUntilIdle()

        val initialState = vm.uiState.value as GameUiState.Ready
        assertEquals(1, initialState.activeLevel.levelNumber)
        assertEquals(150L, initialState.profile.coins)

        // Level 1 letters: B(0), L(1), O(2), W(3)
        fun spell(word: String) {
            val state = vm.uiState.value as GameUiState.Ready
            val indices = word.map { ch ->
                state.wheelLetters.indexOf(ch)
            }
            vm.updateSelection(indices)
            vm.submitSelection()
            advanceUntilIdle()
        }

        // Bonus word OWL (+5 coins)
        spell("OWL")
        assertEquals(setOf("OWL"), (vm.uiState.value as GameUiState.Ready).bonusWords)
        assertEquals(155L, (vm.uiState.value as GameUiState.Ready).profile.coins)

        // Solve all 4 board words (+10 each = +40, plus +30 completion = +70)
        spell("LOW")
        spell("BOW")
        spell("BOWL")
        spell("BLOW")

        val completedState = vm.uiState.value as GameUiState.Ready
        assertTrue(completedState.completed)
        assertTrue(completedState.showCompletionModal)
        assertEquals(3, completedState.starsEarned)
        assertEquals(225L, completedState.profile.coins)
        assertEquals(2L, completedState.profile.highestLevelUnlocked)

        // Advance to Level 2
        vm.advanceToNextLevel()
        advanceUntilIdle()
        assertEquals(2, (vm.uiState.value as GameUiState.Ready).activeLevel.levelNumber)
        collectorJob.cancel()

        // Simulate app restart with new ViewModel reading the same database
        val restartedVm = NkosiWordsViewModel(NkosiWordsRepository(dao))
        val restartJob = launch { restartedVm.uiState.collect() }
        advanceUntilIdle()

        val resumedState = restartedVm.uiState.value as GameUiState.Ready
        assertEquals(2, resumedState.activeLevel.levelNumber)
        assertEquals(225L, resumedState.profile.coins)
        assertEquals(3L, resumedState.profile.totalStars)
        restartJob.cancel()
    }
}
