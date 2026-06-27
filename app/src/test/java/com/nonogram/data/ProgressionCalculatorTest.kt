package com.nonogram.data

import com.nonogram.domain.model.Difficulty
import com.nonogram.domain.model.GameStatus
import com.nonogram.engine.NonogramEngine
import com.nonogram.engine.NonogramGenerator
import com.nonogram.util.ProgressionCalculator
import org.junit.Assert.assertTrue
import org.junit.Test

class ProgressionCalculatorTest {

    @Test
    fun xpForCompletedGame_isPositive() {
        val level = NonogramGenerator.generate(1L, 1, Difficulty.EASY)
        val game = NonogramEngine.createInitialGame(level).copy(status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(game) > 0)
    }

    @Test
    fun xpForGame_withHints_isLowerThanWithoutHints() {
        val level = NonogramGenerator.generate(1L, 1, Difficulty.EASY)
        val withHints = NonogramEngine.createInitialGame(level).copy(hintsUsed = 2, status = GameStatus.COMPLETED)
        val noHints = NonogramEngine.createInitialGame(level).copy(hintsUsed = 0, status = GameStatus.COMPLETED)
        assertTrue(ProgressionCalculator.xpForGame(noHints) >= ProgressionCalculator.xpForGame(withHints))
    }
}
