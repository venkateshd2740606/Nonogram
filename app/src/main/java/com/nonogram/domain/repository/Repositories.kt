package com.nonogram.domain.repository

import com.nonogram.domain.model.Achievement
import com.nonogram.domain.model.ChallengeRecord
import com.nonogram.domain.model.ChallengeType
import com.nonogram.domain.model.NonogramGame
import com.nonogram.domain.model.NonogramLevel
import com.nonogram.domain.model.Difficulty
import com.nonogram.domain.model.EconomyState
import com.nonogram.domain.model.PuzzleProfile
import com.nonogram.domain.model.UserStats
import kotlinx.coroutines.flow.Flow

interface GameRepository {
    suspend fun createNewGame(difficulty: Difficulty, levelNumber: Int): NonogramGame
    suspend fun createGameFromSeed(seed: Long, levelNumber: Int, difficulty: Difficulty): NonogramGame
    suspend fun createTutorialGame(tutorialIndex: Int): NonogramGame?
    suspend fun createEndlessGame(wave: Int): NonogramGame
    suspend fun saveGame(game: NonogramGame): Long
    suspend fun getGame(gameId: Long): NonogramGame?
    suspend fun getInProgressGame(): NonogramGame?
    fun observeInProgressGame(): Flow<NonogramGame?>
    suspend fun completeGame(game: NonogramGame): NonogramGame
    suspend fun abandonGame(gameId: Long)
    suspend fun getLevel(seed: Long, levelNumber: Int, difficulty: Difficulty): NonogramLevel
}

interface ChallengeRepository {
    suspend fun getChallenge(type: ChallengeType, key: String): ChallengeRecord?
    suspend fun createChallenge(type: ChallengeType, key: String, difficulty: Difficulty): ChallengeRecord
    suspend fun resolveActiveChallenge(type: ChallengeType): ChallengeRecord
    fun observeActiveChallenge(type: ChallengeType): Flow<ChallengeRecord?>
    suspend fun completeChallenge(record: ChallengeRecord, timeSeconds: Long, moves: Int): ChallengeRecord
    fun observeChallengeHistory(type: ChallengeType): Flow<List<ChallengeRecord>>
    suspend fun getCurrentStreak(type: ChallengeType): Int
    suspend fun getChallengeGame(record: ChallengeRecord): NonogramGame
}

interface ProgressionRepository {
    fun observeStats(): Flow<UserStats>
    suspend fun getStats(): UserStats
    suspend fun updateStatsAfterGame(game: NonogramGame)
    suspend fun grantChallengeRewards(rewardCoins: Int, rewardXp: Int)
    fun observePuzzleProfile(): Flow<PuzzleProfile>
    suspend fun getPuzzleProfile(): PuzzleProfile
    fun observeAchievements(): Flow<List<Achievement>>
    suspend fun checkAndUnlockAchievements(
        game: NonogramGame,
        sameDevicePlayed: Boolean = false
    ): List<Achievement>
    fun observeEconomy(): Flow<EconomyState>
    suspend fun getEconomy(): EconomyState
    suspend fun spendCoins(amount: Int): Boolean
    suspend fun earnCoins(amount: Int)
    suspend fun unlockTheme(themeId: String): Boolean
}

interface PreferencesRepository {
    fun getUserPreferences(): Flow<com.nonogram.domain.model.UserPreferences>
    suspend fun updatePreferences(transform: (com.nonogram.domain.model.UserPreferences) -> com.nonogram.domain.model.UserPreferences)
    suspend fun getCampaignLevel(difficulty: Difficulty): Int
    suspend fun advanceCampaignLevel(difficulty: Difficulty): Int
}
