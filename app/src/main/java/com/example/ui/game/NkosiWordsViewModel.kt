package com.example.ui.game

import android.media.AudioManager
import android.media.ToneGenerator
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.NkosiWordsRepository
import com.example.data.model.LevelState
import com.example.data.model.PuzzleLevel
import com.example.data.model.UserProfile
import com.example.data.puzzles.PuzzleCatalog
import com.example.data.puzzles.PuzzleEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

sealed interface GameUiState {
    data object Loading : GameUiState
    data class Ready(
        val profile: UserProfile,
        val activeLevel: PuzzleLevel,
        val wheelLetters: List<Char>,
        val selectedIndices: List<Int>,
        val foundWords: Set<String>,
        val bonusWords: Set<String>,
        val revealedCells: Set<String>,
        val completed: Boolean,
        val starsEarned: Int,
        val allLevelStates: Map<String, LevelState>,
        val feedbackBanner: FeedbackMessage?,
        val lastCompletionCoinsAwarded: Int,
        val showCompletionModal: Boolean,
        val shakeTrigger: Int,
        val pulseWord: String?
    ) : GameUiState

    data class Error(val message: String) : GameUiState
}

data class FeedbackMessage(
    val text: String,
    val isPositive: Boolean,
    val id: Long = System.nanoTime()
)

private data class LocalSessionState(
    val activeLevelId: String? = null,
    val selectedIndices: List<Int> = emptyList(),
    val wheelOrder: List<Int> = emptyList(),
    val wheelLevelKey: String = "",
    val optimisticFoundWords: Map<String, Set<String>> = emptyMap(),
    val optimisticBonusWords: Map<String, Set<String>> = emptyMap(),
    val optimisticRevealedCells: Map<String, Set<String>> = emptyMap(),
    val optimisticCoinsDelta: Long = 0L,
    val feedbackBanner: FeedbackMessage? = null,
    val showCompletionModal: Boolean = false,
    val lastCompletionCoinsAwarded: Int = 0,
    val shakeTrigger: Int = 0,
    val pulseWord: String? = null
)

class NkosiWordsViewModel(
    private val repository: NkosiWordsRepository
) : ViewModel() {

    private val localState = MutableStateFlow(LocalSessionState())
    private var toneGenerator: ToneGenerator? = null

    init {
        viewModelScope.launch {
            repository.ensureProfileExists()
        }
        toneGenerator = try {
            ToneGenerator(AudioManager.STREAM_MUSIC, 30)
        } catch (_: Exception) {
            null
        }
    }

    private data class LocalSnapshot(
        val profile: UserProfile?,
        val levelStates: Map<String, LevelState>
    )

    private sealed interface StoreResult {
        data class Loaded(val data: LocalSnapshot) : StoreResult
        data class Failed(val message: String) : StoreResult
    }

    private val storeFlow = combine(
        repository.observeProfile(),
        repository.observeLevelStates()
    ) { profile, states ->
        StoreResult.Loaded(
            LocalSnapshot(
                profile = profile,
                levelStates = states.associateBy { it.id }
            )
        ) as StoreResult
    }.catch { error ->
        if (error is CancellationException) throw error
        Log.w(TAG, "Error observing local SQLite game state", error)
        emit(StoreResult.Failed(error.localizedMessage ?: "Failed to load game data"))
    }

    val uiState: StateFlow<GameUiState> = combine(storeFlow, localState) { store, local ->
        when (store) {
            is StoreResult.Failed -> GameUiState.Error(store.message)
            is StoreResult.Loaded -> {
                val profile = store.data.profile ?: return@combine GameUiState.Loading
                val activeId = local.activeLevelId ?: levelIdForNumber(profile.currentLevel.toInt())
                val activeLevel = resolvePuzzleLevel(activeId)
                val saved = store.data.levelStates[activeId]

                val foundWords = (saved?.foundWords?.toSet() ?: emptySet()) +
                    (local.optimisticFoundWords[activeId] ?: emptySet())
                val bonusWords = (saved?.bonusWords?.toSet() ?: emptySet()) +
                    (local.optimisticBonusWords[activeId] ?: emptySet())
                val revealedCells = (saved?.revealedCells?.toSet() ?: emptySet()) +
                    (local.optimisticRevealedCells[activeId] ?: emptySet())

                val effectiveOrder = if (local.wheelLevelKey == activeId &&
                    local.wheelOrder.size == activeLevel.letters.size
                ) {
                    local.wheelOrder
                } else {
                    activeLevel.letters.indices.toList()
                }
                val wheelLetters = effectiveOrder.map { activeLevel.letters[it] }
                val completed = (saved?.completed == true) ||
                    (foundWords.size >= activeLevel.placements.size)
                val stars = if (completed) {
                    computeStars(revealedCells.size, activeLevel.placements.size)
                } else {
                    (saved?.starsEarned ?: 0L).toInt()
                }

                GameUiState.Ready(
                    profile = profile.copy(
                        coins = (profile.coins + local.optimisticCoinsDelta).coerceAtLeast(0L)
                    ),
                    activeLevel = activeLevel,
                    wheelLetters = wheelLetters,
                    selectedIndices = local.selectedIndices,
                    foundWords = foundWords,
                    bonusWords = bonusWords,
                    revealedCells = revealedCells,
                    completed = completed,
                    starsEarned = stars,
                    allLevelStates = store.data.levelStates,
                    feedbackBanner = local.feedbackBanner,
                    lastCompletionCoinsAwarded = local.lastCompletionCoinsAwarded,
                    showCompletionModal = local.showCompletionModal,
                    shakeTrigger = local.shakeTrigger,
                    pulseWord = local.pulseWord
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = GameUiState.Loading
    )

    fun retryLoad() {
        viewModelScope.launch {
            repository.ensureProfileExists()
        }
    }

    fun updateSelection(indices: List<Int>) {
        val state = uiState.value as? GameUiState.Ready ?: return
        if (indices.size > localState.value.selectedIndices.size && state.profile.soundEnabled) {
            playTone(ToneGenerator.TONE_PROP_BEEP, 35)
        }
        localState.update { it.copy(selectedIndices = indices) }
    }

    fun toggleTapTile(wheelIndex: Int) {
        val state = uiState.value as? GameUiState.Ready ?: return
        val current = localState.value.selectedIndices
        val updated = if (wheelIndex in current) {
            if (current.lastOrNull() == wheelIndex) current.dropLast(1) else current
        } else {
            current + wheelIndex
        }
        if (updated.size > current.size && state.profile.soundEnabled) {
            playTone(ToneGenerator.TONE_PROP_BEEP, 35)
        }
        localState.update { it.copy(selectedIndices = updated) }
    }

    fun clearSelection() {
        localState.update { it.copy(selectedIndices = emptyList()) }
    }

    fun shuffleWheel() {
        val state = uiState.value as? GameUiState.Ready ?: return
        val activeId = currentActiveId(state)
        val count = state.activeLevel.letters.size
        val baseOrder = if (localState.value.wheelLevelKey == activeId &&
            localState.value.wheelOrder.size == count
        ) {
            localState.value.wheelOrder
        } else {
            (0 until count).toList()
        }
        var shuffled = baseOrder.shuffled()
        if (shuffled == baseOrder && count > 1) {
            shuffled = baseOrder.drop(1) + baseOrder.first()
        }
        if (state.profile.soundEnabled) {
            playTone(ToneGenerator.TONE_PROP_ACK, 45)
        }
        localState.update {
            it.copy(
                wheelLevelKey = activeId,
                wheelOrder = shuffled,
                selectedIndices = emptyList()
            )
        }
    }

    fun submitSelection() {
        val state = uiState.value as? GameUiState.Ready ?: return
        val indices = localState.value.selectedIndices
        if (indices.isEmpty()) return

        val word = indices.mapNotNull { idx -> state.wheelLetters.getOrNull(idx) }.joinToString("")
        localState.update { it.copy(selectedIndices = emptyList()) }
        if (word.length < 3) {
            if (word.length >= 2) {
                emitShakeFeedback(state.profile.soundEnabled, "Connect at least 3 letters")
            }
            return
        }

        val activeId = currentActiveId(state)
        when (val result = PuzzleEngine.evaluateWord(word, state.activeLevel, state.foundWords, state.bonusWords)) {
            is PuzzleEngine.WordSubmissionResult.BoardWordFound -> {
                val updatedFound = state.foundWords + result.word
                val newlyCompleted = !state.completed && updatedFound.size >= state.activeLevel.placements.size
                val wordCoins = 10L
                val completionBonus = if (newlyCompleted) {
                    if (state.activeLevel.dailyChallenge) 50L else 30L
                } else {
                    0L
                }
                val totalCoinsDelta = wordCoins + completionBonus
                val stars = if (newlyCompleted) {
                    computeStars(state.revealedCells.size, state.activeLevel.placements.size)
                } else {
                    state.starsEarned
                }

                if (state.profile.soundEnabled) {
                    playTone(
                        if (newlyCompleted) ToneGenerator.TONE_PROP_BEEP2 else ToneGenerator.TONE_PROP_ACK,
                        if (newlyCompleted) 140 else 70
                    )
                }

                localState.update {
                    it.copy(
                        optimisticFoundWords = it.optimisticFoundWords + (activeId to updatedFound),
                        optimisticCoinsDelta = it.optimisticCoinsDelta + totalCoinsDelta,
                        pulseWord = result.word,
                        feedbackBanner = FeedbackMessage(
                            text = if (newlyCompleted) "Marvelous! +$totalCoinsDelta coins" else "${result.word} +10 coins",
                            isPositive = true
                        ),
                        showCompletionModal = newlyCompleted,
                        lastCompletionCoinsAwarded = totalCoinsDelta.toInt()
                    )
                }

                persistBoardAndProfile(
                    state = state,
                    levelId = activeId,
                    foundWords = updatedFound,
                    bonusWords = state.bonusWords,
                    revealedCells = state.revealedCells,
                    completed = state.completed || newlyCompleted,
                    stars = stars,
                    coinsDelta = totalCoinsDelta,
                    wordsDelta = 1L,
                    bonusDelta = 0L,
                    hintsDelta = 0L,
                    newlyCompleted = newlyCompleted
                )
            }

            is PuzzleEngine.WordSubmissionResult.AlreadyFoundBoardWord -> {
                emitShakeFeedback(state.profile.soundEnabled, "${result.word} already on board")
            }

            is PuzzleEngine.WordSubmissionResult.BonusWordFound -> {
                val updatedBonus = state.bonusWords + result.word
                val bonusCoins = 5L
                if (state.profile.soundEnabled) {
                    playTone(ToneGenerator.TONE_PROP_BEEP2, 65)
                }
                localState.update {
                    it.copy(
                        optimisticBonusWords = it.optimisticBonusWords + (activeId to updatedBonus),
                        optimisticCoinsDelta = it.optimisticCoinsDelta + bonusCoins,
                        feedbackBanner = FeedbackMessage(
                            text = "Bonus word ${result.word}! +5 coins",
                            isPositive = true
                        )
                    )
                }
                persistBoardAndProfile(
                    state = state,
                    levelId = activeId,
                    foundWords = state.foundWords,
                    bonusWords = updatedBonus,
                    revealedCells = state.revealedCells,
                    completed = state.completed,
                    stars = state.starsEarned,
                    coinsDelta = bonusCoins,
                    wordsDelta = 0L,
                    bonusDelta = 1L,
                    hintsDelta = 0L,
                    newlyCompleted = false
                )
            }

            is PuzzleEngine.WordSubmissionResult.AlreadyFoundBonusWord -> {
                emitShakeFeedback(state.profile.soundEnabled, "${result.word} already in bonus jar")
            }

            PuzzleEngine.WordSubmissionResult.InvalidWord -> {
                emitShakeFeedback(state.profile.soundEnabled, "Not in puzzle word list")
            }
        }
    }

    fun useHint() {
        val state = uiState.value as? GameUiState.Ready ?: return
        if (state.completed) return
        if (state.profile.coins < HINT_COST) {
            emitShakeFeedback(state.profile.soundEnabled, "Need $HINT_COST coins — swipe bonus words!")
            return
        }

        val hintCell = PuzzleEngine.findNextHintCell(
            level = state.activeLevel,
            foundWords = state.foundWords,
            revealedCells = state.revealedCells
        ) ?: return

        val activeId = currentActiveId(state)
        val updatedRevealed = state.revealedCells + hintCell.key
        if (state.profile.soundEnabled) {
            playTone(ToneGenerator.TONE_PROP_ACK, 55)
        }
        localState.update {
            it.copy(
                optimisticRevealedCells = it.optimisticRevealedCells + (activeId to updatedRevealed),
                optimisticCoinsDelta = it.optimisticCoinsDelta - HINT_COST,
                feedbackBanner = FeedbackMessage("Letter revealed!", isPositive = true)
            )
        }

        persistBoardAndProfile(
            state = state,
            levelId = activeId,
            foundWords = state.foundWords,
            bonusWords = state.bonusWords,
            revealedCells = updatedRevealed,
            completed = state.completed,
            stars = state.starsEarned,
            coinsDelta = -HINT_COST,
            wordsDelta = 0L,
            bonusDelta = 0L,
            hintsDelta = 1L,
            newlyCompleted = false
        )
    }

    fun selectCampaignLevel(levelNumber: Int) {
        val state = uiState.value as? GameUiState.Ready ?: return
        val maxUnlocked = state.profile.highestLevelUnlocked.toInt()
        if (levelNumber > maxUnlocked) return
        val targetId = levelIdForNumber(levelNumber)
        localState.update {
            it.copy(
                activeLevelId = targetId,
                selectedIndices = emptyList(),
                showCompletionModal = false,
                feedbackBanner = null,
                pulseWord = null
            )
        }
        viewModelScope.launch {
            repository.updateActiveLevel(levelNumber.toLong())
        }
    }

    fun openDailyChallenge() {
        val dailyId = dailyIdForToday()
        localState.update {
            it.copy(
                activeLevelId = dailyId,
                selectedIndices = emptyList(),
                showCompletionModal = false,
                feedbackBanner = null,
                pulseWord = null
            )
        }
    }

    fun exitDailyToCampaign() {
        val state = uiState.value as? GameUiState.Ready ?: return
        if (!state.activeLevel.dailyChallenge) return
        val resumeLevel = state.profile.currentLevel.toInt()
            .coerceIn(1, PuzzleCatalog.campaignLevels.size)
        selectCampaignLevel(resumeLevel)
    }

    fun advanceToNextLevel() {
        val state = uiState.value as? GameUiState.Ready ?: return
        localState.update { it.copy(showCompletionModal = false, selectedIndices = emptyList()) }
        if (state.activeLevel.dailyChallenge) {
            val resumeLevel = state.profile.currentLevel.toInt()
                .coerceIn(1, PuzzleCatalog.campaignLevels.size)
            selectCampaignLevel(resumeLevel)
        } else if (state.activeLevel.levelNumber >= PuzzleCatalog.campaignLevels.size) {
            openDailyChallenge()
        } else {
            val next = (state.activeLevel.levelNumber + 1)
                .coerceAtMost(PuzzleCatalog.campaignLevels.size)
            selectCampaignLevel(next)
        }
    }

    fun replayCurrentLevel() {
        val state = uiState.value as? GameUiState.Ready ?: return
        val activeId = currentActiveId(state)
        localState.update {
            it.copy(
                selectedIndices = emptyList(),
                showCompletionModal = false,
                optimisticFoundWords = it.optimisticFoundWords - activeId,
                optimisticRevealedCells = it.optimisticRevealedCells - activeId,
                feedbackBanner = FeedbackMessage("Board reset — play again!", isPositive = true),
                pulseWord = null
            )
        }
        viewModelScope.launch {
            repository.resetLevelForReplay(activeId)
        }
    }

    fun dismissCompletionModal() {
        localState.update { it.copy(showCompletionModal = false) }
    }

    fun toggleSound(enabled: Boolean) {
        viewModelScope.launch {
            repository.updateSoundEnabled(enabled)
        }
    }

    fun resetAllProgress() {
        localState.update { LocalSessionState() }
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }

    fun clearFeedbackBanner() {
        localState.update { it.copy(feedbackBanner = null, pulseWord = null) }
    }

    private fun emitShakeFeedback(soundEnabled: Boolean, message: String) {
        if (soundEnabled) {
            playTone(ToneGenerator.TONE_PROP_NACK, 60)
        }
        localState.update {
            it.copy(
                shakeTrigger = it.shakeTrigger + 1,
                feedbackBanner = FeedbackMessage(message, isPositive = false)
            )
        }
    }

    private fun persistBoardAndProfile(
        state: GameUiState.Ready,
        levelId: String,
        foundWords: Set<String>,
        bonusWords: Set<String>,
        revealedCells: Set<String>,
        completed: Boolean,
        stars: Int,
        coinsDelta: Long,
        wordsDelta: Long,
        bonusDelta: Long,
        hintsDelta: Long,
        newlyCompleted: Boolean
    ) {
        viewModelScope.launch {
            val todayStr = todayDateString()
            val yesterdayStr = yesterdayDateString()
            var nextStreak = state.profile.dailyStreak
            var nextDailyDate: String? = null
            if (newlyCompleted && state.activeLevel.dailyChallenge && state.profile.lastDailyDate != todayStr) {
                nextStreak = if (state.profile.lastDailyDate == yesterdayStr) {
                    state.profile.dailyStreak + 1L
                } else {
                    1L
                }
                nextDailyDate = todayStr
            }

            val nextUnlockedCandidate = if (newlyCompleted && !state.activeLevel.dailyChallenge) {
                (state.activeLevel.levelNumber + 1L).coerceAtMost(PuzzleCatalog.campaignLevels.size.toLong())
            } else {
                state.profile.highestLevelUnlocked
            }

            repository.saveGameplayMove(
                levelId = levelId,
                levelNumber = state.activeLevel.levelNumber,
                dailyChallenge = state.activeLevel.dailyChallenge,
                foundWords = foundWords.toList(),
                bonusWords = bonusWords.toList(),
                revealedCells = revealedCells.toList(),
                completed = completed,
                starsEarned = stars,
                coinsDelta = coinsDelta,
                wordsDelta = wordsDelta,
                bonusDelta = bonusDelta,
                hintsDelta = hintsDelta,
                highestLevelUnlockedCandidate = nextUnlockedCandidate,
                dailyStreak = nextStreak,
                lastDailyDate = nextDailyDate
            )

            localState.update { current ->
                current.copy(
                    optimisticCoinsDelta = current.optimisticCoinsDelta - coinsDelta,
                    optimisticFoundWords = current.optimisticFoundWords - levelId,
                    optimisticBonusWords = current.optimisticBonusWords - levelId,
                    optimisticRevealedCells = current.optimisticRevealedCells - levelId
                )
            }
        }
    }

    private fun currentActiveId(state: GameUiState.Ready): String {
        return if (state.activeLevel.dailyChallenge) {
            dailyIdForToday()
        } else {
            levelIdForNumber(state.activeLevel.levelNumber)
        }
    }

    private fun resolvePuzzleLevel(levelId: String): PuzzleLevel {
        return if (levelId.startsWith("daily_")) {
            PuzzleCatalog.dailyForDate()
        } else {
            val num = levelId.removePrefix("level_").toIntOrNull() ?: 1
            PuzzleCatalog.levelByNumber(num)
        }
    }

    private fun computeStars(hintsOnBoard: Int, wordCount: Int): Int {
        return when {
            hintsOnBoard == 0 -> 3
            hintsOnBoard <= maxOf(1, wordCount / 2) -> 2
            else -> 1
        }
    }

    private fun playTone(tone: Int, durationMs: Int) {
        try {
            toneGenerator?.startTone(tone, durationMs)
        } catch (_: Exception) {
            // Audio unavailable on headless environment
        }
    }

    override fun onCleared() {
        super.onCleared()
        try {
            toneGenerator?.release()
        } catch (_: Exception) {
        }
        toneGenerator = null
    }

    companion object {
        private const val TAG = "NkosiWordsVM"
        private const val STOP_TIMEOUT_MILLIS = 5000L
        const val HINT_COST = 25L

        fun levelIdForNumber(number: Int): String = "level_$number"
        fun dailyIdForToday(): String =
            "daily_${todayDateString().replace("-", "_")}"

        private fun todayDateString(): String =
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Calendar.getInstance().time)

        private fun yesterdayDateString(): String {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -1)
            return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
        }
    }
}
