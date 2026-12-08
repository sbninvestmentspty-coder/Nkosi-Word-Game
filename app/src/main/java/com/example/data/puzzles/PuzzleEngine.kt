package com.example.data.puzzles

import com.example.data.model.BoardCell
import com.example.data.model.BoardWordPlacement
import com.example.data.model.CellCoordinate
import com.example.data.model.GridDirection
import com.example.data.model.PuzzleLevel

object PuzzleEngine {

    fun buildBoardGrid(level: PuzzleLevel): Map<CellCoordinate, BoardCell> {
        val map = mutableMapOf<CellCoordinate, MutablePair>()
        for (placement in level.placements) {
            placement.word.forEachIndexed { index, ch ->
                val r = if (placement.direction == GridDirection.ACROSS) placement.row else placement.row + index
                val c = if (placement.direction == GridDirection.ACROSS) placement.col + index else placement.col
                val coord = CellCoordinate(r, c)
                val existing = map[coord]
                if (existing == null) {
                    map[coord] = MutablePair(ch, mutableListOf(placement.word))
                } else {
                    existing.words.add(placement.word)
                }
            }
        }
        return map.mapValues { (coord, pair) ->
            BoardCell(
                row = coord.row,
                col = coord.col,
                letter = pair.letter,
                belongsToWords = pair.words.toList()
            )
        }
    }

    fun coordinatesForPlacement(placement: BoardWordPlacement): List<CellCoordinate> {
        return placement.word.indices.map { index ->
            if (placement.direction == GridDirection.ACROSS) {
                CellCoordinate(placement.row, placement.col + index)
            } else {
                CellCoordinate(placement.row + index, placement.col)
            }
        }
    }

    fun canFormFromLetters(word: String, availableLetters: List<Char>): Boolean {
        if (word.isBlank()) return false
        val counts = availableLetters.groupingBy { it.uppercaseChar() }.eachCount().toMutableMap()
        for (ch in word.uppercaseCharArray()) {
            val remaining = counts[ch] ?: 0
            if (remaining <= 0) return false
            counts[ch] = remaining - 1
        }
        return true
    }

    private fun String.uppercaseCharArray(): CharArray = this.uppercase().toCharArray()

    sealed interface WordSubmissionResult {
        data class BoardWordFound(val word: String, val definition: String) : WordSubmissionResult
        data class AlreadyFoundBoardWord(val word: String) : WordSubmissionResult
        data class BonusWordFound(val word: String, val definition: String) : WordSubmissionResult
        data class AlreadyFoundBonusWord(val word: String) : WordSubmissionResult
        data object InvalidWord : WordSubmissionResult
    }

    fun evaluateWord(
        candidate: String,
        level: PuzzleLevel,
        foundWords: Set<String>,
        bonusWords: Set<String>
    ): WordSubmissionResult {
        val upper = candidate.trim().uppercase()
        if (upper.length < 3) return WordSubmissionResult.InvalidWord

        val placement = level.placements.firstOrNull { it.word == upper }
        if (placement != null) {
            return if (upper in foundWords) {
                WordSubmissionResult.AlreadyFoundBoardWord(upper)
            } else {
                WordSubmissionResult.BoardWordFound(upper, placement.definition)
            }
        }

        val bonusDef = level.bonusDictionary[upper]
        if (bonusDef != null) {
            return if (upper in bonusWords) {
                WordSubmissionResult.AlreadyFoundBonusWord(upper)
            } else {
                WordSubmissionResult.BonusWordFound(upper, bonusDef)
            }
        }

        return WordSubmissionResult.InvalidWord
    }

    fun findNextHintCell(
        level: PuzzleLevel,
        foundWords: Set<String>,
        revealedCells: Set<String>
    ): CellCoordinate? {
        val grid = buildBoardGrid(level)
        val unrevealed = grid.values.filter { cell ->
            val key = CellCoordinate(cell.row, cell.col).key
            val solvedByWord = cell.belongsToWords.any { it in foundWords }
            !solvedByWord && key !in revealedCells
        }
        val chosen = unrevealed.minWithOrNull(compareBy({ it.row }, { it.col })) ?: return null
        return CellCoordinate(chosen.row, chosen.col)
    }

    private data class MutablePair(
        val letter: Char,
        val words: MutableList<String>
    )
}
