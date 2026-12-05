package com.muzrc.caturmy.dam

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muzrc.caturmy.audio.ChessSoundEngine
import com.muzrc.caturmy.bot.BotDifficulty
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.GameTypes
import com.muzrc.caturmy.data.MatchRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class DamUiState(
    val snapshot: DamSnapshot = DamEngine.initialSnapshot(8),
    val selectedSquare: DamSquare? = null,
    val legalMovesForSelected: List<DamMove> = emptyList(),
    val mandatoryCaptureSquares: Set<DamSquare> = emptySet(),
    val redPlayerName: String = "Pemain Merah",
    val blackPlayerName: String = "Pemain Hitam",
    val boardSize: Int = 8,
    val flyingKing: Boolean = true,
    val tabletopMode: Boolean = true,
    val showLegalHints: Boolean = true,
    val vsBot: Boolean = false,
    val botDifficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val isBotThinking: Boolean = false,
    val canUndo: Boolean = false
)

class DamViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val soundEngine = ChessSoundEngine(application)
    private val undoStack = ArrayDeque<DamSnapshot>()
    private var botJob: Job? = null
    private var recordSavedForCurrentGame = false

    private val _uiState = MutableStateFlow(DamUiState())
    val uiState: StateFlow<DamUiState> = _uiState.asStateFlow()

    init {
        val s = prefs.loadSettings()
        val initSnap = DamEngine.initialSnapshot(s.damBoardSize)
        _uiState.value = DamUiState(
            snapshot = initSnap,
            redPlayerName = s.damRedName,
            blackPlayerName = s.damBlackName,
            boardSize = s.damBoardSize,
            flyingKing = s.damFlyingKing,
            tabletopMode = s.damTabletopMode,
            showLegalHints = s.damShowHints,
            vsBot = s.damVsBot,
            botDifficulty = BotDifficulty.fromCode(s.damBotLevel)
        )
    }

    fun onSquareClicked(square: DamSquare) {
        val current = _uiState.value
        val snap = current.snapshot
        if (snap.status.isGameOver() || current.isBotThinking) return
        if (current.vsBot && snap.turn == DamColor.BLACK) return

        val chosenMove = current.legalMovesForSelected.firstOrNull { it.to == square }
        if (chosenMove != null) {
            executeMove(chosenMove)
            return
        }

        if (snap.lockedJumpSquare != null && square != snap.lockedJumpSquare) return

        val piece = snap.board[square.row][square.col]
        if (piece != null && piece.color == snap.turn) {
            if (current.selectedSquare == square && snap.lockedJumpSquare == null) {
                _uiState.update { it.copy(selectedSquare = null, legalMovesForSelected = emptyList()) }
            } else {
                val moves = DamEngine.getLegalMovesForSquare(snap, square, current.flyingKing)
                if (moves.isNotEmpty()) {
                    _uiState.update { it.copy(selectedSquare = square, legalMovesForSelected = moves) }
                } else {
                    _uiState.update { it.copy(selectedSquare = null, legalMovesForSelected = emptyList()) }
                }
            }
        } else if (snap.lockedJumpSquare == null) {
            _uiState.update { it.copy(selectedSquare = null, legalMovesForSelected = emptyList()) }
        }
    }

    private fun executeMove(move: DamMove) {
        val current = _uiState.value
        undoStack.addLast(current.snapshot)

        val (nextSnap, promoted) = DamEngine.applyMove(current.snapshot, move, current.flyingKing)
        val appSettings = prefs.loadSettings()

        when {
            nextSnap.status.isGameOver() -> soundEngine.playGameOver(appSettings.soundEnabled, appSettings.vibrationEnabled)
            promoted -> soundEngine.playCheck(appSettings.soundEnabled, appSettings.vibrationEnabled)
            move.isCapture -> soundEngine.playCapture(appSettings.soundEnabled, appSettings.vibrationEnabled)
            else -> soundEngine.playMove(appSettings.soundEnabled, appSettings.vibrationEnabled)
        }

        val lockedSq = nextSnap.lockedJumpSquare
        val isBotTurnNext = current.vsBot && nextSnap.turn == DamColor.BLACK
        val nextSelected = if (isBotTurnNext) null else lockedSq
        val nextLegalForSelected = if (!isBotTurnNext && lockedSq != null) {
            DamEngine.getLegalMovesForSquare(nextSnap, lockedSq, current.flyingKing)
        } else {
            emptyList()
        }
        val mandatorySquares = if (isBotTurnNext) emptySet() else computeMandatoryCaptureSquares(nextSnap, current.flyingKing)

        _uiState.update {
            it.copy(
                snapshot = nextSnap,
                selectedSquare = nextSelected,
                legalMovesForSelected = nextLegalForSelected,
                mandatoryCaptureSquares = mandatorySquares,
                canUndo = undoStack.isNotEmpty()
            )
        }

        if (nextSnap.status.isGameOver()) {
            cancelBot()
            saveMatchRecordIfNeeded(nextSnap)
        } else {
            triggerBotIfNeeded()
        }
    }

    private fun triggerBotIfNeeded() {
        val state = _uiState.value
        if (!state.vsBot || state.snapshot.turn != DamColor.BLACK || state.snapshot.status.isGameOver()) return
        if (botJob?.isActive == true) return

        botJob = viewModelScope.launch {
            _uiState.update { it.copy(isBotThinking = true) }
            try {
                while (true) {
                    delay(360L)
                    val cur = _uiState.value
                    val snap = cur.snapshot
                    if (!cur.vsBot || snap.turn != DamColor.BLACK || snap.status.isGameOver()) break

                    val chosen = withContext(Dispatchers.Default) {
                        DamBot.chooseMove(snap, cur.flyingKing, cur.botDifficulty)
                    } ?: break

                    if (_uiState.value.snapshot != snap) break
                    applyBotStep(chosen)
                }
            } finally {
                _uiState.update { it.copy(isBotThinking = false) }
            }
        }
    }

    private fun applyBotStep(move: DamMove) {
        val current = _uiState.value
        undoStack.addLast(current.snapshot)
        val (nextSnap, promoted) = DamEngine.applyMove(current.snapshot, move, current.flyingKing)
        val appSettings = prefs.loadSettings()

        when {
            nextSnap.status.isGameOver() -> soundEngine.playGameOver(appSettings.soundEnabled, appSettings.vibrationEnabled)
            promoted -> soundEngine.playCheck(appSettings.soundEnabled, appSettings.vibrationEnabled)
            move.isCapture -> soundEngine.playCapture(appSettings.soundEnabled, appSettings.vibrationEnabled)
            else -> soundEngine.playMove(appSettings.soundEnabled, appSettings.vibrationEnabled)
        }

        val mandatorySquares = if (nextSnap.turn == DamColor.RED) {
            computeMandatoryCaptureSquares(nextSnap, current.flyingKing)
        } else {
            emptySet()
        }

        _uiState.update {
            it.copy(
                snapshot = nextSnap,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                mandatoryCaptureSquares = mandatorySquares,
                canUndo = undoStack.isNotEmpty()
            )
        }

        if (nextSnap.status.isGameOver()) {
            saveMatchRecordIfNeeded(nextSnap)
        }
    }

    fun undoLastMove() {
        if (undoStack.isEmpty()) return
        cancelBot()
        val vsBot = _uiState.value.vsBot
        var prev = undoStack.removeLast()
        if (vsBot) {
            while (prev.turn == DamColor.BLACK && undoStack.isNotEmpty()) {
                prev = undoStack.removeLast()
            }
        }
        recordSavedForCurrentGame = false
        val flying = _uiState.value.flyingKing
        val lockedSq = prev.lockedJumpSquare
        val nextLegal = if (lockedSq != null) {
            DamEngine.getLegalMovesForSquare(prev, lockedSq, flying)
        } else {
            emptyList()
        }
        _uiState.update {
            it.copy(
                snapshot = prev,
                selectedSquare = lockedSq,
                legalMovesForSelected = nextLegal,
                mandatoryCaptureSquares = computeMandatoryCaptureSquares(prev, flying),
                isBotThinking = false,
                canUndo = undoStack.isNotEmpty()
            )
        }
    }

    fun newGame(customBoardSize: Int = _uiState.value.boardSize) {
        cancelBot()
        undoStack.clear()
        recordSavedForCurrentGame = false
        val validSize = if (customBoardSize in listOf(8, 10, 12)) customBoardSize else 8
        val initSnap = DamEngine.initialSnapshot(validSize)
        _uiState.update {
            it.copy(
                snapshot = initSnap,
                boardSize = validSize,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                mandatoryCaptureSquares = emptySet(),
                isBotThinking = false,
                canUndo = false
            )
        }
    }

    fun resignCurrentPlayer() {
        val snap = _uiState.value.snapshot
        if (snap.status.isGameOver()) return
        cancelBot()
        val nextStatus = if (_uiState.value.vsBot) {
            DamStatus.RESIGN_BLACK_WINS
        } else if (snap.turn == DamColor.RED) {
            DamStatus.RESIGN_BLACK_WINS
        } else {
            DamStatus.RESIGN_RED_WINS
        }
        val ended = snap.copy(status = nextStatus, lockedJumpSquare = null)
        val s = prefs.loadSettings()
        soundEngine.playGameOver(s.soundEnabled, s.vibrationEnabled)
        _uiState.update {
            it.copy(
                snapshot = ended,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                mandatoryCaptureSquares = emptySet(),
                isBotThinking = false
            )
        }
        saveMatchRecordIfNeeded(ended)
    }

    fun declareDraw() {
        val snap = _uiState.value.snapshot
        if (snap.status.isGameOver()) return
        cancelBot()
        val ended = snap.copy(status = DamStatus.DRAW_AGREEMENT, lockedJumpSquare = null)
        val s = prefs.loadSettings()
        soundEngine.playGameOver(s.soundEnabled, s.vibrationEnabled)
        _uiState.update {
            it.copy(
                snapshot = ended,
                selectedSquare = null,
                legalMovesForSelected = emptyList(),
                mandatoryCaptureSquares = emptySet(),
                isBotThinking = false
            )
        }
        saveMatchRecordIfNeeded(ended)
    }

    fun savePlayerNames(red: String, black: String) {
        prefs.saveDamNames(red, black)
        val s = prefs.loadSettings()
        _uiState.update {
            it.copy(
                redPlayerName = s.damRedName,
                blackPlayerName = s.damBlackName
            )
        }
    }

    fun updateDamOptions(
        boardSize: Int,
        flyingKing: Boolean,
        tabletopMode: Boolean,
        showLegalHints: Boolean,
        vsBot: Boolean,
        botDifficulty: BotDifficulty
    ) {
        val sizeChanged = boardSize != _uiState.value.boardSize
        prefs.saveDamOptions(boardSize, flyingKing, tabletopMode, showLegalHints, vsBot, botDifficulty.code)

        if (sizeChanged) {
            cancelBot()
            undoStack.clear()
            recordSavedForCurrentGame = false
            val freshSnap = DamEngine.initialSnapshot(boardSize)
            _uiState.update {
                it.copy(
                    snapshot = freshSnap,
                    boardSize = boardSize,
                    flyingKing = flyingKing,
                    tabletopMode = tabletopMode,
                    showLegalHints = showLegalHints,
                    vsBot = vsBot,
                    botDifficulty = botDifficulty,
                    selectedSquare = null,
                    legalMovesForSelected = emptyList(),
                    mandatoryCaptureSquares = emptySet(),
                    isBotThinking = false,
                    canUndo = false
                )
            }
        } else {
            val snap = _uiState.value.snapshot
            val mandatory = computeMandatoryCaptureSquares(snap, flyingKing)
            val sel = _uiState.value.selectedSquare
            val legalForSel = if (sel != null) {
                DamEngine.getLegalMovesForSquare(snap, sel, flyingKing)
            } else {
                emptyList()
            }
            _uiState.update {
                it.copy(
                    flyingKing = flyingKing,
                    tabletopMode = tabletopMode,
                    showLegalHints = showLegalHints,
                    vsBot = vsBot,
                    botDifficulty = botDifficulty,
                    legalMovesForSelected = legalForSel,
                    mandatoryCaptureSquares = mandatory
                )
            }
            if (vsBot) triggerBotIfNeeded() else cancelBot()
        }
    }

    private fun cancelBot() {
        botJob?.cancel()
        botJob = null
        _uiState.update { it.copy(isBotThinking = false) }
    }

    private fun computeMandatoryCaptureSquares(snap: DamSnapshot, flyingKing: Boolean): Set<DamSquare> {
        val all = DamEngine.getAllLegalMoves(snap, flyingKing)
        if (all.none { it.isCapture }) return emptySet()
        return all.filter { it.isCapture }.map { it.from }.toSet()
    }

    private fun saveMatchRecordIfNeeded(snap: DamSnapshot) {
        if (recordSavedForCurrentGame) return
        recordSavedForCurrentGame = true
        val cur = _uiState.value
        val blackLabel = if (cur.vsBot) "Bot (${cur.botDifficulty.labelBm})" else cur.blackPlayerName
        val modeDesc = "${snap.boardSize}x${snap.boardSize} • ${if (cur.flyingKing) "Haji Jauh" else "Haji 1 Petak"}"
        val resultLabel = when (snap.status) {
            DamStatus.RED_WINS -> "${cur.redPlayerName} Menang ($modeDesc)"
            DamStatus.BLACK_WINS -> "$blackLabel Menang ($modeDesc)"
            DamStatus.RESIGN_RED_WINS -> "${cur.redPlayerName} Menang (Lawan Menyerah)"
            DamStatus.RESIGN_BLACK_WINS -> "$blackLabel Menang (Lawan Menyerah)"
            DamStatus.DRAW_AGREEMENT -> "Seri (Persetujuan • $modeDesc)"
            DamStatus.DRAW_NO_PROGRESS -> "Seri (60 Langkah Tanpa Makan)"
            else -> "Tamat"
        }
        prefs.addMatchRecord(
            MatchRecord(
                id = System.currentTimeMillis(),
                gameType = GameTypes.DAM,
                whiteName = cur.redPlayerName,
                blackName = blackLabel,
                resultText = resultLabel,
                totalMoves = snap.moveCount,
                timestamp = System.currentTimeMillis()
            )
        )
    }

    override fun onCleared() {
        cancelBot()
        super.onCleared()
    }
}
