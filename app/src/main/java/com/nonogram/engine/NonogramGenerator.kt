package com.nonogram.engine

import com.nonogram.domain.model.Difficulty
import com.nonogram.domain.model.GenerationProfile
import com.nonogram.domain.model.NonogramLevel
import kotlin.random.Random

object NonogramGenerator {

    fun generate(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        generationProfile: GenerationProfile = GenerationProfile()
    ): NonogramLevel {
        var attemptSeed = seed
        repeat(64) {
            val level = buildLevel(attemptSeed, levelNumber, difficulty, generationProfile)
            if (NonogramEngine.validateLevel(level)) return level
            attemptSeed++
        }
        return TutorialLevels.getTutorialLevel(1)!!.copy(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            isTutorial = false,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    fun generateForChallenge(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty
    ): NonogramLevel = generate(seed, levelNumber, difficulty)

    fun seedFromLevelNumber(levelNumber: Int, difficulty: Difficulty): Long {
        val difficultyOffset = difficulty.ordinal * 100_000L
        return levelNumber.toLong() * 9973L + difficultyOffset + 42L
    }

    fun formatShareText(seed: Long, levelNumber: Int, difficulty: Difficulty): String =
        "Nonogram • Level $levelNumber • ${difficulty.displayName} • Seed $seed"

    private fun buildLevel(
        seed: Long,
        levelNumber: Int,
        difficulty: Difficulty,
        profile: GenerationProfile
    ): NonogramLevel {
        val random = Random(seed)
        val size = gridSizeFor(difficulty, profile.colorCountModifier, levelNumber)
        val density = fillDensityFor(difficulty, profile.emptyTubeModifier)
        val solution = generatePattern(size, size, density, random)
        val rowClues = NonogramEngine.computeRowClues(solution, size, size)
        val colClues = NonogramEngine.computeColumnClues(solution, size, size)
        return NonogramLevel(
            seed = seed,
            levelNumber = levelNumber,
            difficulty = difficulty,
            width = size,
            height = size,
            rowClues = rowClues,
            colClues = colClues,
            solution = solution,
            isEndless = difficulty == Difficulty.ENDLESS
        )
    }

    private fun gridSizeFor(difficulty: Difficulty, modifier: Int, levelNumber: Int): Int {
        val base = when (difficulty) {
            Difficulty.BEGINNER -> 5
            Difficulty.EASY -> 7
            Difficulty.MEDIUM -> 9
            Difficulty.HARD -> 11
            Difficulty.EXPERT -> 13
            Difficulty.MASTER -> 15
            Difficulty.ENDLESS -> 7 + (levelNumber % 7)
        }
        return (base + modifier).coerceIn(5, 15)
    }

    private fun fillDensityFor(difficulty: Difficulty, modifier: Int): Float {
        val base = when (difficulty) {
            Difficulty.BEGINNER -> 0.32f
            Difficulty.EASY -> 0.36f
            Difficulty.MEDIUM -> 0.40f
            Difficulty.HARD -> 0.44f
            Difficulty.EXPERT, Difficulty.MASTER -> 0.48f
            Difficulty.ENDLESS -> 0.40f
        }
        return (base + modifier * 0.02f).coerceIn(0.25f, 0.55f)
    }

    private fun generatePattern(
        width: Int,
        height: Int,
        density: Float,
        random: Random
    ): List<Boolean> {
        val cells = BooleanArray(width * height) { random.nextFloat() < density }
        for (row in 0 until height) {
            for (col in 0 until width / 2) {
                val left = row * width + col
                val right = row * width + (width - 1 - col)
                cells[right] = cells[left]
            }
        }
        if (!cells.any { it }) {
            cells[height / 2 * width + width / 2] = true
        }
        if (cells.count { it } < 3) {
            val indices = cells.indices.shuffled(random).take(3)
            indices.forEach { cells[it] = true }
        }
        return cells.toList()
    }
}
