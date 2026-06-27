package com.nonogram.engine

import com.nonogram.domain.model.CellState
import com.nonogram.domain.model.GameStatus
import com.nonogram.domain.model.NonogramGame
import com.nonogram.domain.model.NonogramLevel

object NonogramEngine {

    fun createInitialGame(level: NonogramLevel): NonogramGame = NonogramGame(
        level = level,
        cells = List(level.width * level.height) { CellState.EMPTY }
    )

    fun toggleCell(game: NonogramGame, row: Int, col: Int): NonogramGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        val index = cellIndex(game.level, row, col) ?: return game
        val nextState = when (game.cells[index]) {
            CellState.EMPTY -> CellState.FILLED
            CellState.FILLED -> CellState.MARKED
            CellState.MARKED -> CellState.EMPTY
        }
        return applyCellState(game, index, nextState, countMove = true)
    }

    fun markCell(game: NonogramGame, row: Int, col: Int): NonogramGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        val index = cellIndex(game.level, row, col) ?: return game
        if (game.cells[index] == CellState.MARKED) return game
        return applyCellState(game, index, CellState.MARKED, countMove = true)
    }

    fun fillCell(game: NonogramGame, row: Int, col: Int): NonogramGame {
        if (game.status != GameStatus.IN_PROGRESS) return game
        val index = cellIndex(game.level, row, col) ?: return game
        if (game.cells[index] == CellState.FILLED) return game
        return applyCellState(game, index, CellState.FILLED, countMove = true)
    }

    private fun applyCellState(
        game: NonogramGame,
        index: Int,
        state: CellState,
        countMove: Boolean
    ): NonogramGame {
        if (game.cells[index] == state) return game
        val cells = game.cells.toMutableList()
        cells[index] = state
        var updated = game.copy(
            cells = cells,
            moves = if (countMove) game.moves + 1 else game.moves,
            lastPlayedAt = System.currentTimeMillis()
        )
        if (isWon(updated)) {
            updated = markCompleted(updated)
        }
        return updated
    }

    fun isWon(game: NonogramGame): Boolean {
        val level = game.level
        if (game.cells.size != level.solution.size) return false
        return game.cells.indices.all { index ->
            val shouldFill = level.solution[index]
            val cell = game.cells[index]
            if (shouldFill) cell == CellState.FILLED else cell != CellState.FILLED
        }
    }

    fun getHintCell(game: NonogramGame): Pair<Int, Int>? {
        if (game.status != GameStatus.IN_PROGRESS || isWon(game)) return null
        val level = game.level
        level.solution.indices.forEach { index ->
            if (level.solution[index] && game.cells[index] != CellState.FILLED) {
                return indexToRowCol(level, index)
            }
        }
        level.solution.indices.forEach { index ->
            if (!level.solution[index] && game.cells[index] == CellState.FILLED) {
                return indexToRowCol(level, index)
            }
        }
        return null
    }

    fun applyHint(game: NonogramGame): NonogramGame {
        val (row, col) = getHintCell(game) ?: return game
        val index = cellIndex(game.level, row, col) ?: return game
        val target = if (game.level.solution[index]) CellState.FILLED else CellState.MARKED
        var updated = applyCellState(game, index, target, countMove = false).copy(
            hintsUsed = game.hintsUsed + 1,
            lastPlayedAt = System.currentTimeMillis()
        )
        if (isWon(updated)) {
            updated = markCompleted(updated)
        }
        return updated
    }

    fun validateLevel(level: NonogramLevel): Boolean {
        if (level.width <= 0 || level.height <= 0) return false
        if (level.solution.size != level.width * level.height) return false
        if (level.rowClues.size != level.height) return false
        if (level.colClues.size != level.width) return false
        val rowClues = computeRowClues(level.solution, level.width, level.height)
        val colClues = computeColumnClues(level.solution, level.width, level.height)
        return rowClues == level.rowClues && colClues == level.colClues
    }

    fun computeRowClues(solution: List<Boolean>, width: Int, height: Int): List<List<Int>> =
        (0 until height).map { row ->
            computeLineClues((0 until width).map { col -> solution[row * width + col] })
        }

    fun computeColumnClues(solution: List<Boolean>, width: Int, height: Int): List<List<Int>> =
        (0 until width).map { col ->
            computeLineClues((0 until height).map { row -> solution[row * width + col] })
        }

    fun computeLineClues(line: List<Boolean>): List<Int> {
        val clues = mutableListOf<Int>()
        var run = 0
        line.forEach { filled ->
            if (filled) {
                run++
            } else if (run > 0) {
                clues.add(run)
                run = 0
            }
        }
        if (run > 0) clues.add(run)
        if (clues.isEmpty()) clues.add(0)
        return clues
    }

    fun optimalMoveCount(game: NonogramGame): Int =
        game.level.solution.count { it }.coerceAtLeast(1)

    fun filledCellCount(game: NonogramGame): Int =
        game.cells.count { it == CellState.FILLED }

    fun turnEnded(previous: NonogramGame, updated: NonogramGame): Boolean =
        updated.isCompleted || updated.moves > previous.moves

    fun cellIndex(level: NonogramLevel, row: Int, col: Int): Int? {
        if (row !in 0 until level.height || col !in 0 until level.width) return null
        return row * level.width + col
    }

    fun indexToRowCol(level: NonogramLevel, index: Int): Pair<Int, Int> {
        val row = index / level.width
        val col = index % level.width
        return row to col
    }

    fun parseToggleMove(payload: String): Pair<Int, Int>? {
        val parts = payload.split(":")
        if (parts.size != 3) return null
        val row = parts[1].toIntOrNull() ?: return null
        val col = parts[2].toIntOrNull() ?: return null
        return row to col
    }

    fun formatToggleMove(row: Int, col: Int): String = "toggle:$row:$col"

    private fun markCompleted(game: NonogramGame): NonogramGame = game.copy(
        status = GameStatus.COMPLETED,
        completedAt = System.currentTimeMillis(),
        lastPlayedAt = System.currentTimeMillis()
    )
}
