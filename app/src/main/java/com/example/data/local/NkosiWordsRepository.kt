package com.example.data.local

import com.example.data.model.LevelState
import com.example.data.model.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class NkosiWordsRepository(
    private val dao: NkosiDao,
    private val runInTransaction: suspend (suspend () -> Unit) -> Unit = { block -> block() }
) {

    fun observeProfile(): Flow<UserProfile?> = dao.observeProfile().map { entity ->
        entity?.toDomain()
    }

    fun observeLevelStates(): Flow<List<LevelState>> = dao.observeLevelStates().map { entities ->
        entities.map { it.toDomain() }
    }

    suspend fun ensureProfileExists() {
        runInTransaction {
            if (dao.getProfileOnce() == null) {
                dao.upsertProfile(PlayerProfileEntity())
            }
        }
    }

    suspend fun updateActiveLevel(levelNumber: Long) {
        runInTransaction {
            val existing = dao.getProfileOnce() ?: PlayerProfileEntity()
            val clamped = levelNumber.coerceIn(1L, existing.highestLevelUnlocked.coerceAtLeast(1L))
            dao.upsertProfile(existing.copy(currentLevel = clamped))
        }
    }

    suspend fun updateSoundEnabled(enabled: Boolean) {
        runInTransaction {
            val existing = dao.getProfileOnce() ?: PlayerProfileEntity()
            dao.upsertProfile(existing.copy(soundEnabled = enabled))
        }
    }

    suspend fun saveGameplayMove(
        levelId: String,
        levelNumber: Int,
        dailyChallenge: Boolean,
        foundWords: List<String>,
        bonusWords: List<String>,
        revealedCells: List<String>,
        completed: Boolean,
        starsEarned: Int,
        coinsDelta: Long,
        wordsDelta: Long,
        bonusDelta: Long,
        hintsDelta: Long,
        highestLevelUnlockedCandidate: Long,
        dailyStreak: Long,
        lastDailyDate: String?,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        runInTransaction {
            val existingProfile = dao.getProfileOnce() ?: PlayerProfileEntity()
            val existingLevel = dao.getLevelStateOnce(levelId)

            val prevBestStars = existingLevel?.bestStars ?: 0L
            val nextBestStars = if (completed) maxOf(prevBestStars, starsEarned.coerceIn(0, 3).toLong()) else prevBestStars
            val starGain = if (!dailyChallenge) (nextBestStars - prevBestStars).coerceAtLeast(0L) else 0L
            val newlyCompletedInDb = completed && (existingLevel?.completed != true) && !dailyChallenge

            val updatedLevel = LevelStateEntity(
                id = levelId,
                levelNumber = levelNumber.coerceIn(0, 500).toLong(),
                dailyChallenge = dailyChallenge,
                foundWords = foundWords.distinct().take(40),
                bonusWords = bonusWords.distinct().take(100),
                revealedCells = revealedCells.distinct().take(80),
                completed = completed || (existingLevel?.completed == true),
                starsEarned = starsEarned.coerceIn(0, 3).toLong(),
                bestStars = nextBestStars,
                lastPlayedAtMillis = nowMillis
            )
            dao.upsertLevelState(updatedLevel)

            val updatedProfile = existingProfile.copy(
                coins = (existingProfile.coins + coinsDelta).coerceIn(0L, 1_000_000L),
                highestLevelUnlocked = maxOf(existingProfile.highestLevelUnlocked, highestLevelUnlockedCandidate).coerceIn(1L, 500L),
                totalWordsFound = (existingProfile.totalWordsFound + wordsDelta).coerceIn(0L, 100_000L),
                totalBonusWords = (existingProfile.totalBonusWords + bonusDelta).coerceIn(0L, 100_000L),
                dailyStreak = dailyStreak.coerceIn(0L, 10_000L),
                lastDailyDate = lastDailyDate?.takeIf { it.isNotBlank() } ?: existingProfile.lastDailyDate,
                hintsUsed = (existingProfile.hintsUsed + hintsDelta).coerceIn(0L, 100_000L),
                levelsCompleted = (existingProfile.levelsCompleted + if (newlyCompletedInDb) 1L else 0L).coerceIn(0L, 500L),
                totalStars = (existingProfile.totalStars + starGain).coerceIn(0L, 1500L)
            )
            dao.upsertProfile(updatedProfile)
        }
    }

    suspend fun resetLevelForReplay(levelId: String) {
        runInTransaction {
            val existingLevel = dao.getLevelStateOnce(levelId) ?: return@runInTransaction
            dao.upsertLevelState(
                existingLevel.copy(
                    foundWords = emptyList(),
                    revealedCells = emptyList(),
                    completed = false,
                    starsEarned = 0L,
                    lastPlayedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun resetAllProgress() {
        dao.resetAllProgress()
    }

    private fun PlayerProfileEntity.toDomain(): UserProfile = UserProfile(
        displayName = displayName,
        coins = coins,
        currentLevel = currentLevel,
        highestLevelUnlocked = highestLevelUnlocked,
        totalWordsFound = totalWordsFound,
        totalBonusWords = totalBonusWords,
        dailyStreak = dailyStreak,
        lastDailyDate = lastDailyDate,
        hintsUsed = hintsUsed,
        soundEnabled = soundEnabled,
        levelsCompleted = levelsCompleted,
        totalStars = totalStars
    )

    private fun LevelStateEntity.toDomain(): LevelState = LevelState(
        id = id,
        levelNumber = levelNumber,
        dailyChallenge = dailyChallenge,
        foundWords = foundWords,
        bonusWords = bonusWords,
        revealedCells = revealedCells,
        completed = completed,
        starsEarned = starsEarned,
        bestStars = bestStars,
        lastPlayedAtMillis = lastPlayedAtMillis
    )
}
