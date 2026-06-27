package com.nonogram.multiplayer

import com.nonogram.domain.model.NonogramGame
import com.nonogram.domain.model.Difficulty
import com.nonogram.domain.model.MultiplayerMode
import com.nonogram.domain.model.MultiplayerSession
import com.nonogram.engine.NonogramEngine
import com.nonogram.engine.NonogramGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PuzzleBotSession @Inject constructor() {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var playerGame: NonogramGame? = null
    private var botGame: NonogramGame? = null
    private var playerName = "You"
    private val botName = "AI Bot"

    fun start(player: String, difficulty: Difficulty, seed: Long = System.currentTimeMillis()) {
        playerName = player
        val level = NonogramGenerator.generate(seed, 1, difficulty)
        val game = NonogramEngine.createInitialGame(level)
        playerGame = game
        botGame = game
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.SAME_DEVICE,
            localPlayerName = playerName,
            remotePlayerName = botName,
            activePlayerName = playerName,
            isActive = true,
            seed = seed,
            difficulty = difficulty
        )
    }

    fun getPlayerGame(): NonogramGame? = playerGame

    fun applyPlayerToggle(row: Int, col: Int): NonogramGame? {
        val game = playerGame ?: return null
        val updated = NonogramEngine.toggleCell(game, row, col)
        playerGame = updated
        botGame = updated
        return updated
    }

    fun applyBotMove(): NonogramGame? {
        val game = botGame ?: return null
        val hint = NonogramEngine.getHintCell(game) ?: return game
        val updated = NonogramEngine.fillCell(game, hint.first, hint.second)
        playerGame = updated
        botGame = updated
        val session = _session.value
        if (session != null) {
            _session.value = session.copy(
                remoteScore = session.remoteScore + if (updated.isCompleted) 1 else 0,
                activePlayerName = playerName
            )
        }
        return updated
    }

    fun onPlayerWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            localScore = session.localScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    fun onBotWon() {
        val session = _session.value ?: return
        _session.value = session.copy(
            remoteScore = session.remoteScore + 1,
            activePlayerName = playerName
        )
        startNewRound(session)
    }

    private fun startNewRound(session: MultiplayerSession) {
        val newSeed = session.seed + session.localScore + session.remoteScore
        val level = NonogramGenerator.generate(newSeed, session.localScore + session.remoteScore + 1, session.difficulty)
        val game = NonogramEngine.createInitialGame(level)
        playerGame = game
        botGame = game
    }

    fun isBotThinking(): Boolean = false

    fun end() {
        _session.value = null
        playerGame = null
        botGame = null
    }
}
