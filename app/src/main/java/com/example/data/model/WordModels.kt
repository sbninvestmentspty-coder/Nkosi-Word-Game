package com.example.data.model

data class UserProfile(
    val displayName: String = "Word Explorer",
    val coins: Long = 150L,
    val currentLevel: Long = 1L,
    val highestLevelUnlocked: Long = 1L,
    val totalWordsFound: Long = 0L,
    val totalBonusWords: Long = 0L,
    val dailyStreak: Long = 0L,
    val lastDailyDate: String? = null,
    val hintsUsed: Long = 0L,
    val soundEnabled: Boolean = true,
    val levelsCompleted: Long = 0L,
    val totalStars: Long = 0L
)

data class LevelState(
    val id: String = "",
    val levelNumber: Long = 1L,
    val dailyChallenge: Boolean = false,
    val foundWords: List<String> = emptyList(),
    val bonusWords: List<String> = emptyList(),
    val revealedCells: List<String> = emptyList(),
    val completed: Boolean = false,
    val starsEarned: Long = 0L,
    val bestStars: Long = 0L,
    val lastPlayedAtMillis: Long = 0L
)

enum class GridDirection {
    ACROSS,
    DOWN
}

data class BoardWordPlacement(
    val word: String,
    val row: Int,
    val col: Int,
    val direction: GridDirection,
    val definition: String
)

data class PuzzleLevel(
    val levelNumber: Int,
    val title: String,
    val letters: List<Char>,
    val rows: Int,
    val cols: Int,
    val placements: List<BoardWordPlacement>,
    val bonusDictionary: Map<String, String>,
    val dailyChallenge: Boolean = false
) {
    val boardWords: List<String>
        get() = placements.map { it.word }
}

data class CellCoordinate(
    val row: Int,
    val col: Int
) {
    val key: String get() = "${row}_${col}"
}

data class BoardCell(
    val row: Int,
    val col: Int,
    val letter: Char,
    val belongsToWords: List<String>
)
