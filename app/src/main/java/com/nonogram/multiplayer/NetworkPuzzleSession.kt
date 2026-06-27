package com.nonogram.multiplayer

import com.nonogram.domain.model.NonogramGame
import com.nonogram.domain.model.Difficulty
import com.nonogram.domain.model.MultiplayerMode
import com.nonogram.domain.model.MultiplayerSession
import com.nonogram.domain.model.P2PRole
import com.nonogram.engine.NonogramEngine
import com.nonogram.engine.NonogramGenerator
import com.nonogram.network.P2PMessage
import com.nonogram.network.P2PSessionManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkPuzzleSession @Inject constructor(
    private val p2pSessionManager: P2PSessionManager
) {
    private val _session = MutableStateFlow<MultiplayerSession?>(null)
    val session: StateFlow<MultiplayerSession?> = _session.asStateFlow()

    private var sharedGame: NonogramGame? = null
    private var localName = "Player 1"
    private var remoteName = "Player 2"
    private var isMyTurn = false

    val isLocalTurn: Boolean get() = isMyTurn

    suspend fun startAsHost(localPlayer: String, remotePlayer: String, difficulty: Difficulty) {
        localName = localPlayer
        remoteName = remotePlayer
        val seed = System.currentTimeMillis()
        val level = NonogramGenerator.generate(seed, 1, difficulty)
        val game = NonogramEngine.createInitialGame(level)
        sharedGame = game
        isMyTurn = true
        publishSession(difficulty, seed, isActive = true)
        p2pSessionManager.send(
            P2PMessage.gameStart(
                levelSeed = seed,
                levelNumber = 1,
                hostName = localName,
                difficulty = difficulty.name
            )
        )
    }

    fun getGame(): NonogramGame? = sharedGame

    suspend fun applyLocalToggle(row: Int, col: Int): NonogramGame? {
        if (!isMyTurn) return null
        val game = sharedGame ?: return null
        val previousMoves = game.moves
        val updated = NonogramEngine.toggleCell(game, row, col)
        if (updated == game) return updated
        sharedGame = updated
        if (updated.moves > previousMoves) {
            isMyTurn = false
            publishSession(
                difficulty = updated.level.difficulty,
                seed = updated.level.seed,
                isActive = true
            )
        }
        p2pSessionManager.send(P2PMessage.move(NonogramEngine.formatToggleMove(row, col)))
        return updated
    }

    suspend fun onRemoteMessage(message: P2PMessage): NonogramGame? {
        return when (message.type) {
            P2PMessage.TYPE_GAME_START -> {
                val seed = message.levelSeed ?: return null
                val levelNumber = message.levelNumber ?: 1
                val difficulty = message.difficulty?.let {
                    runCatching { Difficulty.valueOf(it) }.getOrNull()
                } ?: Difficulty.MEDIUM
                val level = NonogramGenerator.generate(seed, levelNumber, difficulty)
                val game = NonogramEngine.createInitialGame(level)
                sharedGame = game
                isMyTurn = false
                remoteName = message.playerName ?: remoteName
                publishSession(difficulty, seed, isActive = true)
                game
            }
            P2PMessage.TYPE_MOVE -> {
                if (isMyTurn) return sharedGame
                val payload = message.movePayload ?: return null
                val coords = NonogramEngine.parseToggleMove(payload)
                    ?: parseLegacyMove(payload)
                    ?: return null
                val (row, col) = coords
                val game = sharedGame ?: return null
                val previousMoves = game.moves
                val updated = NonogramEngine.toggleCell(game, row, col)
                sharedGame = updated
                if (updated.moves > previousMoves) {
                    isMyTurn = true
                    publishSession(updated.level.difficulty, updated.level.seed, isActive = true)
                }
                updated
            }
            P2PMessage.TYPE_RESIGN -> {
                isMyTurn = false
                sharedGame
            }
            else -> sharedGame
        }
    }

    private fun parseLegacyMove(payload: String): Pair<Int, Int>? {
        val parts = payload.removePrefix("cell:").split(":")
        if (parts.size != 2) return null
        val row = parts[0].toIntOrNull() ?: return null
        val col = parts[1].toIntOrNull() ?: return null
        return row to col
    }

    suspend fun resign() {
        p2pSessionManager.send(P2PMessage.resign())
    }

    fun onRoundWon(localWon: Boolean) {
        val session = _session.value ?: return
        val newLocal = session.localScore + if (localWon) 1 else 0
        val newRemote = session.remoteScore + if (localWon) 0 else 1
        val newLevel = NonogramGenerator.generate(
            session.seed + newLocal + newRemote,
            newLocal + newRemote + 1,
            session.difficulty
        )
        val newGame = NonogramEngine.createInitialGame(newLevel)
        sharedGame = newGame
        isMyTurn = if (localWon) {
            p2pSessionManager.role.value != P2PRole.HOST
        } else {
            p2pSessionManager.role.value == P2PRole.HOST
        }
        _session.value = session.copy(
            localScore = newLocal,
            remoteScore = newRemote,
            activePlayerName = if (isMyTurn) localName else remoteName
        )
    }

    fun end() {
        _session.value = null
        sharedGame = null
        isMyTurn = false
    }

    private fun publishSession(difficulty: Difficulty, seed: Long, isActive: Boolean) {
        _session.value = MultiplayerSession(
            mode = MultiplayerMode.LOCAL_P2P,
            localPlayerName = localName,
            remotePlayerName = remoteName,
            activePlayerName = if (isMyTurn) localName else remoteName,
            localScore = _session.value?.localScore ?: 0,
            remoteScore = _session.value?.remoteScore ?: 0,
            isActive = isActive,
            seed = seed,
            difficulty = difficulty
        )
    }
}
