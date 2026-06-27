package com.nonogram.engine

import com.nonogram.domain.model.CellState
import com.nonogram.domain.model.Difficulty
import com.nonogram.domain.model.GameStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NonogramEngineTest {

    @Test
    fun win_whenSolutionMatches() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = NonogramEngine.createInitialGame(level)
        level.solution.indices.forEach { index ->
            if (level.solution[index]) {
                val (row, col) = NonogramEngine.indexToRowCol(level, index)
                game = NonogramEngine.fillCell(game, row, col)
            }
        }
        assertTrue(NonogramEngine.isWon(game))
        assertEquals(GameStatus.COMPLETED, game.status)
    }

    @Test
    fun hint_revealsOneCorrectCell() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        val game = NonogramEngine.applyHint(NonogramEngine.createInitialGame(level))
        assertEquals(1, game.hintsUsed)
        assertTrue(game.cells.any { it == CellState.FILLED })
    }

    @Test
    fun toggleCell_cyclesStates() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        var game = NonogramEngine.createInitialGame(level)
        game = NonogramEngine.toggleCell(game, 0, 2)
        assertEquals(CellState.FILLED, game.cells[2])
        game = NonogramEngine.toggleCell(game, 0, 2)
        assertEquals(CellState.MARKED, game.cells[2])
        game = NonogramEngine.toggleCell(game, 0, 2)
        assertEquals(CellState.EMPTY, game.cells[2])
    }

    @Test
    fun validateLevel_matchesClues() {
        val level = TutorialLevels.getTutorialLevel(0)!!
        assertTrue(NonogramEngine.validateLevel(level))
    }

    @Test
    fun generatedLevel_isValid() {
        val level = NonogramGenerator.generate(12345L, 1, Difficulty.EASY)
        assertTrue(NonogramEngine.validateLevel(level))
    }

    @Test
    fun generator_sameSeed_producesSameLevel() {
        val a = NonogramGenerator.generate(999L, 5, Difficulty.MEDIUM)
        val b = NonogramGenerator.generate(999L, 5, Difficulty.MEDIUM)
        assertEquals(a.solution, b.solution)
        assertEquals(a.rowClues, b.rowClues)
        assertEquals(a.colClues, b.colClues)
    }
}
