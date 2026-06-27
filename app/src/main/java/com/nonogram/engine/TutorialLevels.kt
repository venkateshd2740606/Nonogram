package com.nonogram.engine

import com.nonogram.domain.model.Difficulty
import com.nonogram.domain.model.NonogramLevel

object TutorialLevels {

    val all: List<NonogramLevel> = listOf(
        level1Plus(),
        level2Frame(),
        level3Arrow(),
        level4Heart(),
        level5House()
    )

    fun getTutorialLevel(index: Int): NonogramLevel? = all.getOrNull(index)

    private fun level1Plus(): NonogramLevel = fromPattern(
        seed = 1,
        levelNumber = 1,
        difficulty = Difficulty.BEGINNER,
        pattern = """
            ..#..
            ..#..
            #####
            ..#..
            ..#..
        """.trimIndent()
    )

    private fun level2Frame(): NonogramLevel = fromPattern(
        seed = 2,
        levelNumber = 2,
        difficulty = Difficulty.BEGINNER,
        pattern = """
            .###.
            .#.#.
            .#.#.
            .#.#.
            .###.
        """.trimIndent()
    )

    private fun level3Arrow(): NonogramLevel = fromPattern(
        seed = 3,
        levelNumber = 3,
        difficulty = Difficulty.EASY,
        pattern = """
            ..#..
            .###.
            #####
            ..#..
            ..#..
        """.trimIndent()
    )

    private fun level4Heart(): NonogramLevel = fromPattern(
        seed = 4,
        levelNumber = 4,
        difficulty = Difficulty.EASY,
        pattern = """
            .#.#.
            #####
            #####
            .###.
            ..#..
        """.trimIndent()
    )

    private fun level5House(): NonogramLevel = fromPattern(
        seed = 5,
        levelNumber = 5,
        difficulty = Difficulty.MEDIUM,
        pattern = """
            ..#..
            .###.
            #####
            #...#
            #...#
        """.trimIndent()
    )

    private fun fromPattern(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        pattern: String
    ): NonogramLevel {
        val rows = pattern.lines().filter { it.isNotBlank() }
        val height = rows.size
        val width = rows.first().length
        val solution = rows.flatMap { row ->
            row.map { it == '#' }
        }
        return NonogramLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            width = width,
            height = height,
            rowClues = NonogramEngine.computeRowClues(solution, width, height),
            colClues = NonogramEngine.computeColumnClues(solution, width, height),
            solution = solution,
            isTutorial = true
        )
    }
}
