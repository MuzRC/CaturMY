package com.muzrc.caturmy.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muzrc.caturmy.audio.ChessSoundEngine
import com.muzrc.caturmy.chess.ChessEngine
import com.muzrc.caturmy.chess.ChessMove
import com.muzrc.caturmy.chess.ChessSnapshot
import com.muzrc.caturmy.chess.GameStatus
import com.muzrc.caturmy.chess.PieceColor
import com.muzrc.caturmy.chess.PieceType
import com.muzrc.caturmy.chess.Square
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.AppSettings
import com.muzrc.caturmy.data.GameTypes
import com.muzrc.caturmy.data.MatchRecord
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ChessUiState(
    val snapshot: ChessSnapshot = ChessEngine.initialSnapshot(),
    val selectedSquare: Square? = null,
    val legalMoves: List<ChessMove> = emptyList(),
    val pendingPromotionMove: ChessMove? = null,
    val whiteTimeMillis: Long = 10 * 60 * 1000L,
    val blackTimeMillis: Long = 10 * 60 * 1000L,
    val clockStarted: Boolean = false,
    val canUndo: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val matchHistory: List<MatchRecord> = emptyList()
)

class ChessViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val soundEngine = ChessSoundEngine(application)

    private val undoStack = ArrayDeque<ChessSnapshot>()
    private var clockJob: Job? = null
    private var recordSavedForCurrentGame = false

    private val _uiState = MutableStateFlow(ChessUiState())
    val uiState: StateFlow<ChessUiState> = _uiState.asStateFlow()

    init {
        val loadedSettings = prefs.loadSettings()
        val loadedHistory = prefs.loadHistory()
        val initialTime = loadedSettings.timeControlMinutes * 60_000L
        _uiState.value = ChessUiState(
            snapshot = ChessEngine.initialSnapshot(),
            whiteTimeMillis = initialTime,
            blackTimeMillis = initialTime,
            settings = loadedSettings,
            matchHistory = loadedHistory
        )
    }

    fun onSquareClicked(square: Square) {
        val current = _uiState.value
        val snap = current.snapshot
        if (snap.status.isGameOver() || current.pendingPromotionMove != null) return

        val matchingMove = current.legalMoves.firstOrNull { it.to == square }
        if (matchingMove != null) {
            if (ChessEngine.needsPromotion(matchingMove)) {
                _uiState.update { it.copy(pendingPromotionMove = matchingMove) }
            } else {
                executeMove(matchingMove, null)
            }
            return
        }

        val piece = snap.board[square.row][square.col]
        if (piece != null && piece.color == snap.turn) {
            if (current.selectedSquare == square) {
                _uiState.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
            } else {
                val moves = ChessEngine.getLegalMovesForSquare(snap, square)
                _uiState.update { it.copy(selectedSquare = square, legalMoves = moves) }
            }
        } else {
            _uiState.update { it.copy(selectedSquare = null, legalMoves = emptyList()) }
        }
    }

    fun onPromotionSelected(pieceType: PieceType) {
        val move = _uiState.value.pendingPromotionMove ?: return
        _uiState.update { it.copy(pendingPromotionMove = null) }
        executeMove(move, pieceType)
    }

    fun cancelPromotion() {
        _uiState.update { it.copy(pendingPromotionMove = null) }
    }

    private fun executeMove(move: ChessMove, promotion: PieceType?) {
        val current = _uiState.value
        undoStack.addLast(current.snapshot)
        val nextSnap = ChessEngine.applyMove(current.snapshot, move, promotion)

        val settings = current.settings
        when {
            nextSnap.status.isGameOver() -> soundEngine.playGameOver(settings.soundEnabled, settings.vibrationEnabled)
            nextSnap.status == GameStatus.CHECK -> soundEngine.playCheck(settings.soundEnabled, settings.vibrationEnabled)
            move.captured != null -> soundEngine.playCapture(settings.soundEnabled, settings.vibrationEnabled)
            else -> soundEngine.playMove(settings.soundEnabled, settings.vibrationEnabled)
        }

        _uiState.update {
            it.copy(
                snapshot = nextSnap,
                selectedSquare = null,
                legalMoves = emptyList(),
                clockStarted = true,
                canUndo = undoStack.isNotEmpty()
            )
        }

        if (nextSnap.status.isGameOver()) {
            stopClock()
            saveMatchResultIfNeeded(nextSnap)
        } else {
            ensureClockRunning()
        }
    }

    fun undoLastMove() {
        if (undoStack.isEmpty()) return
        val prev = undoStack.removeLast()
        recordSavedForCurrentGame = false
        _uiState.update {
            it.copy(
                snapshot = prev,
                selectedSquare = null,
                legalMoves = emptyList(),
                pendingPromotionMove = null,
                canUndo = undoStack.isNotEmpty()
            )
        }
        if (prev.moveHistory.isNotEmpty()) {
            ensureClockRunning()
        } else {
            stopClock()
        }
    }

    fun newGame() {
        stopClock()
        undoStack.clear()
        recordSavedForCurrentGame = false
        val mins = _uiState.value.settings.timeControlMinutes
        val ms = mins * 60_000L
        _uiState.update {
            it.copy(
                snapshot = ChessEngine.initialSnapshot(),
                selectedSquare = null,
                legalMoves = emptyList(),
                pendingPromotionMove = null,
                whiteTimeMillis = ms,
                blackTimeMillis = ms,
                clockStarted = false,
                canUndo = false
            )
        }
    }

    fun resignCurrentPlayer() {
        val snap = _uiState.value.snapshot
        if (snap.status.isGameOver()) return
        val nextStatus = if (snap.turn == PieceColor.WHITE) {
            GameStatus.RESIGN_BLACK_WINS
        } else {
            GameStatus.RESIGN_WHITE_WINS
        }
        val ended = snap.copy(status = nextStatus)
        stopClock()
        val s = _uiState.value.settings
        soundEngine.playGameOver(s.soundEnabled, s.vibrationEnabled)
        _uiState.update { it.copy(snapshot = ended, selectedSquare = null, legalMoves = emptyList()) }
        saveMatchResultIfNeeded(ended)
    }

    fun declareDraw() {
        val snap = _uiState.value.snapshot
        if (snap.status.isGameOver()) return
        val ended = snap.copy(status = GameStatus.DRAW_AGREEMENT)
        stopClock()
        val s = _uiState.value.settings
        soundEngine.playGameOver(s.soundEnabled, s.vibrationEnabled)
        _uiState.update { it.copy(snapshot = ended, selectedSquare = null, legalMoves = emptyList()) }
        saveMatchResultIfNeeded(ended)
    }

    fun saveChessPlayerNames(white: String, black: String) {
        prefs.saveChessNames(white, black)
        val refreshed = prefs.loadSettings()
        _uiState.update { it.copy(settings = refreshed) }
    }

    fun updateSettings(newSettings: AppSettings) {
        val oldTime = _uiState.value.settings.timeControlMinutes
        prefs.saveSettings(newSettings)
        val latest = prefs.loadSettings()
        _uiState.update { state ->
            val resetClocks = !state.clockStarted && oldTime != latest.timeControlMinutes
            val ms = latest.timeControlMinutes * 60_000L
            state.copy(
                settings = latest,
                whiteTimeMillis = if (resetClocks) ms else state.whiteTimeMillis,
                blackTimeMillis = if (resetClocks) ms else state.blackTimeMillis
            )
        }
    }

    fun clearHistoryForGame(gameType: String) {
        prefs.clearHistoryForGame(gameType)
        _uiState.update { it.copy(matchHistory = prefs.loadHistory()) }
    }

    fun clearHistory() {
        prefs.clearHistory()
        _uiState.update { it.copy(matchHistory = emptyList()) }
    }

    private fun ensureClockRunning() {
        if (_uiState.value.settings.timeControlMinutes <= 0) return
        if (clockJob?.isActive == true) return
        clockJob = viewModelScope.launch {
            while (true) {
                delay(200L)
                val state = _uiState.value
                if (!state.clockStarted || state.snapshot.status.isGameOver() || state.settings.timeControlMinutes <= 0) {
                    break
                }
                if (state.snapshot.turn == PieceColor.WHITE) {
                    val nextMs = (state.whiteTimeMillis - 200L).coerceAtLeast(0L)
                    if (nextMs == 0L) {
                        val ended = state.snapshot.copy(status = GameStatus.TIMEOUT_BLACK_WINS)
                        soundEngine.playGameOver(state.settings.soundEnabled, state.settings.vibrationEnabled)
                        _uiState.update { it.copy(whiteTimeMillis = 0L, snapshot = ended) }
                        saveMatchResultIfNeeded(ended)
                        break
                    } else {
                        _uiState.update { it.copy(whiteTimeMillis = nextMs) }
                    }
                } else {
                    val nextMs = (state.blackTimeMillis - 200L).coerceAtLeast(0L)
                    if (nextMs == 0L) {
                        val ended = state.snapshot.copy(status = GameStatus.TIMEOUT_WHITE_WINS)
                        soundEngine.playGameOver(state.settings.soundEnabled, state.settings.vibrationEnabled)
                        _uiState.update { it.copy(blackTimeMillis = 0L, snapshot = ended) }
                        saveMatchResultIfNeeded(ended)
                        break
                    } else {
                        _uiState.update { it.copy(blackTimeMillis = nextMs) }
                    }
                }
            }
        }
    }

    private fun stopClock() {
        clockJob?.cancel()
        clockJob = null
    }

    private fun saveMatchResultIfNeeded(snap: ChessSnapshot) {
        if (recordSavedForCurrentGame) return
        recordSavedForCurrentGame = true
        val s = _uiState.value.settings
        val resultLabel = when (snap.status) {
            GameStatus.CHECKMATE_WHITE_WINS -> "${s.chessWhiteName} Menang (Checkmate)"
            GameStatus.CHECKMATE_BLACK_WINS -> "${s.chessBlackName} Menang (Checkmate)"
            GameStatus.TIMEOUT_WHITE_WINS -> "${s.chessWhiteName} Menang (Masa Tamat)"
            GameStatus.TIMEOUT_BLACK_WINS -> "${s.chessBlackName} Menang (Masa Tamat)"
            GameStatus.RESIGN_WHITE_WINS -> "${s.chessWhiteName} Menang (Lawan Menyerah)"
            GameStatus.RESIGN_BLACK_WINS -> "${s.chessBlackName} Menang (Lawan Menyerah)"
            GameStatus.STALEMATE -> "Seri (Stalemate)"
            GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "Seri (Buah Tidak Mencukupi)"
            GameStatus.DRAW_FIFTY_MOVE -> "Seri (Peraturan 50 Langkah)"
            GameStatus.DRAW_AGREEMENT -> "Seri (Persetujuan)"
            else -> "Tamat"
        }
        val rec = MatchRecord(
            id = System.currentTimeMillis(),
            gameType = GameTypes.CHESS,
            whiteName = s.chessWhiteName,
            blackName = s.chessBlackName,
            resultText = resultLabel,
            totalMoves = snap.moveHistory.size,
            timestamp = System.currentTimeMillis()
        )
        prefs.addMatchRecord(rec)
        _uiState.update { it.copy(matchHistory = prefs.loadHistory()) }
    }

    override fun onCleared() {
        stopClock()
        super.onCleared()
    }
}
