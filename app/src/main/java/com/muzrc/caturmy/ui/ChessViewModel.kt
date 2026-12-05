package com.muzrc.caturmy.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muzrc.caturmy.audio.ChessSoundEngine
import com.muzrc.caturmy.bot.BotDifficulty
import com.muzrc.caturmy.chess.ChessAchievementRecord
import com.muzrc.caturmy.chess.ChessBot
import com.muzrc.caturmy.chess.ChessEngine
import com.muzrc.caturmy.chess.ChessMove
import com.muzrc.caturmy.chess.ChessProfileData
import com.muzrc.caturmy.chess.ChessProgression
import com.muzrc.caturmy.chess.ChessScreenPhase
import com.muzrc.caturmy.chess.ChessSnapshot
import com.muzrc.caturmy.chess.GameStatus
import com.muzrc.caturmy.chess.PieceColor
import com.muzrc.caturmy.chess.PieceType
import com.muzrc.caturmy.chess.Square
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.AppSettings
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

data class ChessUiState(
    val screenPhase: ChessScreenPhase = ChessScreenPhase.SELECT_PROFILE,
    val profiles: List<ChessProfileData> = emptyList(),
    val activeProfileId: String = "chess_default_1",
    val snapshot: ChessSnapshot = ChessEngine.initialSnapshot(),
    val selectedSquare: Square? = null,
    val legalMoves: List<ChessMove> = emptyList(),
    val pendingPromotionMove: ChessMove? = null,
    val whiteTimeMillis: Long = 10 * 60 * 1000L,
    val blackTimeMillis: Long = 10 * 60 * 1000L,
    val clockStarted: Boolean = false,
    val canUndo: Boolean = false,
    val isBotThinking: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val matchHistory: List<MatchRecord> = emptyList(),
    val newlyUnlockedCount: Int = 0
) {
    val activeProfile: ChessProfileData
        get() = profiles.firstOrNull { it.id == activeProfileId }
            ?: profiles.firstOrNull()
            ?: ChessProfileData(id = "chess_default_1", name = settings.chessWhiteName)

    val hasOngoingGame: Boolean
        get() = snapshot.moveHistory.isNotEmpty() && !snapshot.status.isGameOver()
}

class ChessViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val soundEngine = ChessSoundEngine(application)

    private val undoStack = ArrayDeque<ChessSnapshot>()
    private var clockJob: Job? = null
    private var botJob: Job? = null
    private var recordSavedForCurrentGame = false

    private val _uiState = MutableStateFlow(ChessUiState())
    val uiState: StateFlow<ChessUiState> = _uiState.asStateFlow()

    init {
        val loadedSettings = prefs.loadSettings()
        val loadedHistory = prefs.loadHistory()
        val loadedProfiles = prefs.loadChessProfiles(loadedSettings.chessWhiteName)
        val savedActiveId = prefs.loadActiveChessProfileId()
        val resolvedActive = loadedProfiles.firstOrNull { it.id == savedActiveId } ?: loadedProfiles.first()
        val syncedSettings = if (loadedSettings.chessWhiteName != resolvedActive.name) {
            loadedSettings.copy(chessWhiteName = resolvedActive.name).also { prefs.saveSettings(it) }
        } else {
            loadedSettings
        }
        val initialTime = syncedSettings.timeControlMinutes * 60_000L
        _uiState.value = ChessUiState(
            screenPhase = ChessScreenPhase.SELECT_PROFILE,
            profiles = loadedProfiles,
            activeProfileId = resolvedActive.id,
            snapshot = ChessEngine.initialSnapshot(),
            whiteTimeMillis = initialTime,
            blackTimeMillis = initialTime,
            settings = syncedSettings,
            matchHistory = loadedHistory
        )
    }

    fun openProfileSelector() {
        stopClock()
        cancelBot()
        _uiState.update { it.copy(screenPhase = ChessScreenPhase.SELECT_PROFILE) }
    }

    fun openProfileLobby() {
        stopClock()
        cancelBot()
        _uiState.update { it.copy(screenPhase = ChessScreenPhase.PROFILE_LOBBY, newlyUnlockedCount = 0) }
    }

    fun selectProfile(profileId: String) {
        val target = _uiState.value.profiles.firstOrNull { it.id == profileId } ?: return
        prefs.saveActiveChessProfileId(target.id)
        val updatedSettings = _uiState.value.settings.copy(chessWhiteName = target.name)
        prefs.saveSettings(updatedSettings)
        _uiState.update {
            it.copy(
                activeProfileId = target.id,
                settings = updatedSettings,
                screenPhase = ChessScreenPhase.PROFILE_LOBBY,
                newlyUnlockedCount = 0
            )
        }
    }

    fun createProfile(name: String, avatarId: Int, openLobbyImmediately: Boolean = true) {
        val cleanName = name.trim().ifEmpty { "Pemain ${_uiState.value.profiles.size + 1}" }
        val newProfile = ChessProfileData(
            id = "chess_${System.currentTimeMillis()}",
            name = cleanName,
            avatarId = avatarId
        )
        val updatedList = _uiState.value.profiles + newProfile
        prefs.saveChessProfiles(updatedList)
        prefs.saveActiveChessProfileId(newProfile.id)
        val updatedSettings = _uiState.value.settings.copy(chessWhiteName = newProfile.name)
        prefs.saveSettings(updatedSettings)
        _uiState.update {
            it.copy(
                profiles = updatedList,
                activeProfileId = newProfile.id,
                settings = updatedSettings,
                screenPhase = if (openLobbyImmediately) ChessScreenPhase.PROFILE_LOBBY else it.screenPhase
            )
        }
    }

    fun updateProfile(profileId: String, name: String, avatarId: Int) {
        val cleanName = name.trim().ifEmpty { "Pemain Catur" }
        val updatedList = _uiState.value.profiles.map { p ->
            if (p.id == profileId) p.copy(name = cleanName, avatarId = avatarId) else p
        }
        prefs.saveChessProfiles(updatedList)
        val isActive = _uiState.value.activeProfileId == profileId
        val updatedSettings = if (isActive) {
            _uiState.value.settings.copy(chessWhiteName = cleanName).also { prefs.saveSettings(it) }
        } else {
            _uiState.value.settings
        }
        _uiState.update {
            it.copy(
                profiles = updatedList,
                settings = updatedSettings
            )
        }
    }

    fun deleteProfile(profileId: String) {
        val currentList = _uiState.value.profiles
        if (currentList.size <= 1) return
        val remaining = currentList.filterNot { it.id == profileId }
        prefs.saveChessProfiles(remaining)
        val nextActive = if (_uiState.value.activeProfileId == profileId) {
            remaining.first()
        } else {
            remaining.firstOrNull { it.id == _uiState.value.activeProfileId } ?: remaining.first()
        }
        prefs.saveActiveChessProfileId(nextActive.id)
        val updatedSettings = _uiState.value.settings.copy(chessWhiteName = nextActive.name)
        prefs.saveSettings(updatedSettings)
        _uiState.update {
            it.copy(
                profiles = remaining,
                activeProfileId = nextActive.id,
                settings = updatedSettings
            )
        }
    }

    fun claimAchievement(achievementId: String) {
        val active = _uiState.value.activeProfile
        val rec = active.achievements[achievementId] ?: return
        if (!rec.unlocked || rec.claimed) return

        val updatedAch = active.achievements.toMutableMap()
        updatedAch[achievementId] = ChessAchievementRecord(
            unlocked = true,
            claimed = true,
            claimedAt = System.currentTimeMillis()
        )
        val updatedProfile = active.copy(achievements = updatedAch)
        val updatedList = _uiState.value.profiles.map { if (it.id == active.id) updatedProfile else it }
        prefs.saveChessProfiles(updatedList)
        val s = _uiState.value.settings
        soundEngine.playMove(s.soundEnabled, s.vibrationEnabled)
        _uiState.update { it.copy(profiles = updatedList) }
    }

    fun startFreshMatchFromLobby() {
        val active = _uiState.value.activeProfile
        val synced = _uiState.value.settings.copy(chessWhiteName = active.name)
        prefs.saveSettings(synced)
        _uiState.update { it.copy(settings = synced, screenPhase = ChessScreenPhase.PLAYING, newlyUnlockedCount = 0) }
        newGame()
    }

    fun resumeMatchFromLobby() {
        val state = _uiState.value
        val synced = state.settings.copy(chessWhiteName = state.activeProfile.name)
        prefs.saveSettings(synced)
        _uiState.update { it.copy(settings = synced, screenPhase = ChessScreenPhase.PLAYING) }
        if (state.hasOngoingGame) {
            ensureClockRunning()
            triggerBotIfNeeded()
        }
    }

    fun onSquareClicked(square: Square) {
        val current = _uiState.value
        val snap = current.snapshot
        if (snap.status.isGameOver() || current.pendingPromotionMove != null || current.isBotThinking) return
        if (current.settings.chessVsBot && snap.turn == PieceColor.BLACK) return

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
            cancelBot()
            saveMatchResultIfNeeded(nextSnap)
        } else {
            ensureClockRunning()
            triggerBotIfNeeded()
        }
    }

    private fun triggerBotIfNeeded() {
        val state = _uiState.value
        if (state.screenPhase != ChessScreenPhase.PLAYING) return
        if (!state.settings.chessVsBot) return
        if (state.snapshot.turn != PieceColor.BLACK || state.snapshot.status.isGameOver()) return

        cancelBot()
        val difficulty = BotDifficulty.fromCode(state.settings.chessBotLevel)
        botJob = viewModelScope.launch {
            _uiState.update { it.copy(isBotThinking = true) }
            delay(350L)
            val snapBefore = _uiState.value.snapshot
            if (snapBefore.status.isGameOver() ||
                snapBefore.turn != PieceColor.BLACK ||
                !_uiState.value.settings.chessVsBot ||
                _uiState.value.screenPhase != ChessScreenPhase.PLAYING
            ) {
                _uiState.update { it.copy(isBotThinking = false) }
                return@launch
            }
            val chosen = withContext(Dispatchers.Default) {
                ChessBot.chooseMove(snapBefore, difficulty)
            }
            _uiState.update { it.copy(isBotThinking = false) }
            if (chosen != null && _uiState.value.snapshot == snapBefore) {
                executeMove(chosen, PieceType.QUEEN)
            }
        }
    }

    fun undoLastMove() {
        if (undoStack.isEmpty()) return
        cancelBot()
        val vsBot = _uiState.value.settings.chessVsBot
        var prev = undoStack.removeLast()
        if (vsBot && prev.turn == PieceColor.BLACK && undoStack.isNotEmpty()) {
            prev = undoStack.removeLast()
        }
        recordSavedForCurrentGame = false
        _uiState.update {
            it.copy(
                snapshot = prev,
                selectedSquare = null,
                legalMoves = emptyList(),
                pendingPromotionMove = null,
                isBotThinking = false,
                canUndo = undoStack.isNotEmpty()
            )
        }
        if (prev.moveHistory.isNotEmpty()) {
            ensureClockRunning()
            triggerBotIfNeeded()
        } else {
            stopClock()
        }
    }

    fun newGame() {
        stopClock()
        cancelBot()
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
                isBotThinking = false,
                canUndo = false,
                newlyUnlockedCount = 0
            )
        }
    }

    fun resignCurrentPlayer() {
        val snap = _uiState.value.snapshot
        if (snap.status.isGameOver()) return
        cancelBot()
        val nextStatus = if (_uiState.value.settings.chessVsBot) {
            GameStatus.RESIGN_BLACK_WINS
        } else if (snap.turn == PieceColor.WHITE) {
            GameStatus.RESIGN_BLACK_WINS
        } else {
            GameStatus.RESIGN_WHITE_WINS
        }
        val ended = snap.copy(status = nextStatus)
        stopClock()
        val s = _uiState.value.settings
        soundEngine.playGameOver(s.soundEnabled, s.vibrationEnabled)
        _uiState.update { it.copy(snapshot = ended, selectedSquare = null, legalMoves = emptyList(), isBotThinking = false) }
        saveMatchResultIfNeeded(ended)
    }

    fun declareDraw() {
        val snap = _uiState.value.snapshot
        if (snap.status.isGameOver()) return
        cancelBot()
        val ended = snap.copy(status = GameStatus.DRAW_AGREEMENT)
        stopClock()
        val s = _uiState.value.settings
        soundEngine.playGameOver(s.soundEnabled, s.vibrationEnabled)
        _uiState.update { it.copy(snapshot = ended, selectedSquare = null, legalMoves = emptyList(), isBotThinking = false) }
        saveMatchResultIfNeeded(ended)
    }

    fun saveChessPlayerNames(white: String, black: String) {
        val cleanWhite = white.trim().ifEmpty { _uiState.value.activeProfile.name }
        prefs.saveChessNames(cleanWhite, black)
        val activeId = _uiState.value.activeProfileId
        val updatedProfiles = _uiState.value.profiles.map { p ->
            if (p.id == activeId) p.copy(name = cleanWhite) else p
        }
        prefs.saveChessProfiles(updatedProfiles)
        val refreshed = prefs.loadSettings()
        _uiState.update { it.copy(settings = refreshed, profiles = updatedProfiles) }
    }

    fun updateSettings(newSettings: AppSettings) {
        val oldSettings = _uiState.value.settings
        prefs.saveSettings(newSettings)
        val latest = prefs.loadSettings()
        _uiState.update { state ->
            val resetClocks = !state.clockStarted && oldSettings.timeControlMinutes != latest.timeControlMinutes
            val ms = latest.timeControlMinutes * 60_000L
            state.copy(
                settings = latest,
                whiteTimeMillis = if (resetClocks) ms else state.whiteTimeMillis,
                blackTimeMillis = if (resetClocks) ms else state.blackTimeMillis
            )
        }
        if (latest.chessVsBot && _uiState.value.screenPhase == ChessScreenPhase.PLAYING) {
            triggerBotIfNeeded()
        } else {
            cancelBot()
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
        if (_uiState.value.screenPhase != ChessScreenPhase.PLAYING) return
        if (clockJob?.isActive == true) return
        clockJob = viewModelScope.launch {
            while (true) {
                delay(200L)
                val state = _uiState.value
                if (state.screenPhase != ChessScreenPhase.PLAYING ||
                    !state.clockStarted ||
                    state.snapshot.status.isGameOver() ||
                    state.settings.timeControlMinutes <= 0
                ) {
                    break
                }
                if (state.snapshot.turn == PieceColor.WHITE) {
                    val nextMs = (state.whiteTimeMillis - 200L).coerceAtLeast(0L)
                    if (nextMs == 0L) {
                        val ended = state.snapshot.copy(status = GameStatus.TIMEOUT_BLACK_WINS)
                        cancelBot()
                        soundEngine.playGameOver(state.settings.soundEnabled, state.settings.vibrationEnabled)
                        _uiState.update { it.copy(whiteTimeMillis = 0L, snapshot = ended, isBotThinking = false) }
                        saveMatchResultIfNeeded(ended)
                        break
                    } else {
                        _uiState.update { it.copy(whiteTimeMillis = nextMs) }
                    }
                } else {
                    val nextMs = (state.blackTimeMillis - 200L).coerceAtLeast(0L)
                    if (nextMs == 0L) {
                        val ended = state.snapshot.copy(status = GameStatus.TIMEOUT_WHITE_WINS)
                        cancelBot()
                        soundEngine.playGameOver(state.settings.soundEnabled, state.settings.vibrationEnabled)
                        _uiState.update { it.copy(blackTimeMillis = 0L, snapshot = ended, isBotThinking = false) }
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

    private fun cancelBot() {
        botJob?.cancel()
        botJob = null
        _uiState.update { it.copy(isBotThinking = false) }
    }

    private fun saveMatchResultIfNeeded(snap: ChessSnapshot) {
        if (recordSavedForCurrentGame) return
        recordSavedForCurrentGame = true
        val state = _uiState.value
        val s = state.settings
        val blackLabel = if (s.chessVsBot) {
            "Bot (${BotDifficulty.fromCode(s.chessBotLevel).labelBm})"
        } else {
            s.chessBlackName
        }
        val resultLabel = when (snap.status) {
            GameStatus.CHECKMATE_WHITE_WINS -> "${s.chessWhiteName} Menang (Checkmate)"
            GameStatus.CHECKMATE_BLACK_WINS -> "$blackLabel Menang (Checkmate)"
            GameStatus.TIMEOUT_WHITE_WINS -> "${s.chessWhiteName} Menang (Masa Tamat)"
            GameStatus.TIMEOUT_BLACK_WINS -> "$blackLabel Menang (Masa Tamat)"
            GameStatus.RESIGN_WHITE_WINS -> "${s.chessWhiteName} Menang (Lawan Menyerah)"
            GameStatus.RESIGN_BLACK_WINS -> "$blackLabel Menang (Lawan Menyerah)"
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
            blackName = blackLabel,
            resultText = resultLabel,
            totalMoves = snap.moveHistory.size,
            timestamp = System.currentTimeMillis()
        )
        prefs.addMatchRecord(rec)

        // Kemas kini statistik & pencapaian profil aktif (Pemain Putih)
        val active = state.activeProfile
        val unlockedBefore = active.unlockedAchievementCount
        val whiteWon = snap.status == GameStatus.CHECKMATE_WHITE_WINS ||
            snap.status == GameStatus.TIMEOUT_WHITE_WINS ||
            snap.status == GameStatus.RESIGN_WHITE_WINS
        val blackWon = snap.status == GameStatus.CHECKMATE_BLACK_WINS ||
            snap.status == GameStatus.TIMEOUT_BLACK_WINS ||
            snap.status == GameStatus.RESIGN_BLACK_WINS
        val isDraw = !whiteWon && !blackWon

        val nextStreak = when {
            whiteWon -> active.currentWinStreak + 1
            blackWon -> 0
            else -> active.currentWinStreak
        }
        val castlesInMatch = snap.moveHistory.count {
            it.piece.color == PieceColor.WHITE && (it.isCastlingKingSide || it.isCastlingQueenSide)
        }
        val promosInMatch = snap.moveHistory.count {
            it.piece.color == PieceColor.WHITE && it.promotion != null
        }
        val whiteLostQueen = snap.capturedByBlack.any { it.type == PieceType.QUEEN }
        val botDiff = BotDifficulty.fromCode(s.chessBotLevel)

        val updatedStats = active.copy(
            wins = active.wins + if (whiteWon) 1 else 0,
            losses = active.losses + if (blackWon) 1 else 0,
            draws = active.draws + if (isDraw) 1 else 0,
            checkmateWins = active.checkmateWins + if (snap.status == GameStatus.CHECKMATE_WHITE_WINS) 1 else 0,
            fastCheckmateWins = active.fastCheckmateWins + if (snap.status == GameStatus.CHECKMATE_WHITE_WINS && snap.fullMoveNumber <= 25) 1 else 0,
            currentWinStreak = nextStreak,
            bestWinStreak = maxOf(active.bestWinStreak, nextStreak),
            botEasyWins = active.botEasyWins + if (whiteWon && s.chessVsBot && botDiff == BotDifficulty.EASY) 1 else 0,
            botMediumWins = active.botMediumWins + if (whiteWon && s.chessVsBot && botDiff == BotDifficulty.MEDIUM) 1 else 0,
            botHardWins = active.botHardWins + if (whiteWon && s.chessVsBot && botDiff == BotDifficulty.HARD) 1 else 0,
            castlesPerformed = active.castlesPerformed + castlesInMatch,
            promotionsPerformed = active.promotionsPerformed + promosInMatch,
            totalCaptures = active.totalCaptures + snap.capturedByWhite.size,
            queenPreservedWins = active.queenPreservedWins + if (whiteWon && !whiteLostQueen) 1 else 0
        )
        val evaluatedProfile = ChessProgression.evaluateAchievements(updatedStats)
        val newlyUnlocked = (evaluatedProfile.unlockedAchievementCount - unlockedBefore).coerceAtLeast(0)
        val updatedProfiles = state.profiles.map { if (it.id == active.id) evaluatedProfile else it }
        prefs.saveChessProfiles(updatedProfiles)

        _uiState.update {
            it.copy(
                profiles = updatedProfiles,
                matchHistory = prefs.loadHistory(),
                newlyUnlockedCount = newlyUnlocked
            )
        }
    }

    override fun onCleared() {
        stopClock()
        cancelBot()
        super.onCleared()
    }
}
