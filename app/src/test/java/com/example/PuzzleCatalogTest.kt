package com.example.data.puzzles

import com.example.data.model.CellCoordinate
import com.example.data.model.GridDirection
import com.example.data.model.PuzzleLevel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleCatalogTest {

    private fun verifyLevelIntegrity(level: PuzzleLevel) {
        assertTrue("Level ${level.levelNumber} '${level.title}' must have >= 3 letters", level.letters.size >= 3)
        assertTrue("Level ${level.levelNumber} '${level.title}' must have placements", level.placements.isNotEmpty())

        val seenLetters = mutableMapOf<CellCoordinate, Char>()
        for (placement in level.placements) {
            assertTrue(
                "Word ${placement.word} in level ${level.levelNumber} cannot be formed from ${level.letters}",
                PuzzleEngine.canFormFromLetters(placement.word, level.letters)
            )
            placement.word.forEachIndexed { idx, ch ->
                val r = if (placement.direction == GridDirection.ACROSS) placement.row else placement.row + idx
                val c = if (placement.direction == GridDirection.ACROSS) placement.col + idx else placement.col
                assertTrue("Row $r out of bounds [0..${level.rows}) for ${placement.word} in ${level.title}", r in 0 until level.rows)
                assertTrue("Col $c out of bounds [0..${level.cols}) for ${placement.word} in ${level.title}", c in 0 until level.cols)
                val coord = CellCoordinate(r, c)
                val prev = seenLetters[coord]
                if (prev != null) {
                    assertEquals(
                        "Letter collision at ($r,$c) in level ${level.levelNumber} '${level.title}' for ${placement.word}",
                        prev,
                        ch
                    )
                } else {
                    seenLetters[coord] = ch
                }
            }
        }

        for (bonus in level.bonusDictionary.keys) {
            assertTrue(
                "Bonus word $bonus in level ${level.levelNumber} cannot be formed from ${level.letters}",
                PuzzleEngine.canFormFromLetters(bonus, level.letters)
            )
            assertTrue(
                "Bonus word $bonus in level ${level.levelNumber} duplicates a board word",
                level.placements.none { it.word == bonus }
            )
        }
    }

    @Test
    fun `all 20 campaign levels have collision-free grids and valid letter sets`() {
        assertEquals(20, PuzzleCatalog.campaignLevels.size)
        PuzzleCatalog.campaignLevels.forEachIndexed { index, level ->
            assertEquals(index + 1, level.levelNumber)
            verifyLevelIntegrity(level)
        }
    }

    @Test
    fun `all daily challenges have collision-free grids and valid letter sets`() {
        assertTrue(PuzzleCatalog.dailyPuzzles.isNotEmpty())
        PuzzleCatalog.dailyPuzzles.forEach { level ->
            assertTrue(level.dailyChallenge)
            verifyLevelIntegrity(level)
        }
    }
}
