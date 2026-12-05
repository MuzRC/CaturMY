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
    val screenPhase: DamScreenPhase = DamScreenPhase.SELECT_PROFILE,
    val profiles: List<DamProfileData> = emptyList(),
    val activeProfileId: String = "dam_default_1",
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
    val canUndo: Boolean = false,
    val newlyUnlockedCount: Int = 0
) {
    val activeProfile: DamProfileData
        get() = profiles.firstOrNull { it.id == activeProfileId }
            ?: profiles.firstOrNull()
            ?: DamProfileData(id = "dam_default_1", name = redPlayerName)

    val hasOngoingGame: Boolean
        get() = snapshot.moveCount > 0 && !snapshot.status.isGameOver()
}

class DamViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val soundEngine = ChessSoundEngine(application)
    private val undoStack = ArrayDeque<DamSnapshot>()
    private var botJob: Job? = null
    private var recordSavedForCurrentGame = false

    // Jejak prestasi pemain Merah dalam perlawanan semasa
    private var redPromotionsInMatch = 0
    private var currentTurnRedChain = 0
    private var bestRedChainInMatch = 0

    private val _uiState = MutableStateFlow(DamUiState())
    val uiState: StateFlow<DamUiState> = _uiState.asStateFlow()

    init {
        val s = prefs.loadSettings()
        val loadedProfiles = prefs.loadDamProfiles(s.damRedName)
        val savedActiveId = prefs.loadActiveDamProfileId()
        val resolvedActive = loadedProfiles.firstOrNull { it.id == savedActiveId } ?: loadedProfiles.first()
        if (s.damRedName != resolvedActive.name) {
            prefs.saveDamNames(resolvedActive.name, s.damBlackName)
        }
        val initSnap = DamEngine.initialSnapshot(s.damBoardSize)
        _uiState.value = DamUiState(
            screenPhase = DamScreenPhase.SELECT_PROFILE,
            profiles = loadedProfiles,
            activeProfileId = resolvedActive.id,
            snapshot = initSnap,
            redPlayerName = resolvedActive.name,
            blackPlayerName = s.damBlackName,
            boardSize = s.damBoardSize,
            flyingKing = s.damFlyingKing,
            tabletopMode = s.damTabletopMode,
            showLegalHints = s.damShowHints,
            vsBot = s.damVsBot,
            botDifficulty = BotDifficulty.fromCode(s.damBotLevel)
        )
    }

    fun openProfileSelector() {
        cancelBot()
        _uiState.update { it.copy(screenPhase = DamScreenPhase.SELECT_PROFILE) }
    }

    fun openProfileLobby() {
        cancelBot()
        _uiState.update { it.copy(screenPhase = DamScreenPhase.PROFILE_LOBBY, newlyUnlockedCount = 0) }
    }

    fun selectProfile(profileId: String) {
        val target = _uiState.value.profiles.firstOrNull { it.id == profileId } ?: return
        prefs.saveActiveDamProfileId(target.id)
        prefs.saveDamNames(target.name, _uiState.value.blackPlayerName)
        _uiState.update {
            it.copy(
                activeProfileId = target.id,
                redPlayerName = target.name,
                screenPhase = DamScreenPhase.PROFILE_LOBBY,
                newlyUnlockedCount = 0
            )
        }
    }

    fun createProfile(name: String, avatarId: Int, openLobbyImmediately: Boolean = true) {
        val cleanName = name.trim().ifEmpty { "Pemain ${_uiState.value.profiles.size + 1}" }
        val newProfile = DamProfileData(
            id = "dam_${System.currentTimeMillis()}",
            name = cleanName,
            avatarId = avatarId
        )
        val updatedList = _uiState.value.profiles + newProfile
        prefs.saveDamProfiles(updatedList)
        prefs.saveActiveDamProfileId(newProfile.id)
        prefs.saveDamNames(newProfile.name, _uiState.value.blackPlayerName)
        _uiState.update {
            it.copy(
                profiles = updatedList,
                activeProfileId = newProfile.id,
                redPlayerName = newProfile.name,
                screenPhase = if (openLobbyImmediately) DamScreenPhase.PROFILE_LOBBY else it.screenPhase
            )
        }
    }

    fun updateProfile(profileId: String, name: String, avatarId: Int) {
        val cleanName = name.trim().ifEmpty { "Pemain Dam" }
        val updatedList = _uiState.value.profiles.map { p ->
            if (p.id == profileId) p.copy(name = cleanName, avatarId = avatarId) else p
        }
        prefs.saveDamProfiles(updatedList)
        val isActive = _uiState.value.activeProfileId == profileId
        if (isActive) {
            prefs.saveDamNames(cleanName, _uiState.value.blackPlayerName)
        }
        _uiState.update {
            it.copy(
                profiles = updatedList,
                redPlayerName = if (isActive) cleanName else it.redPlayerName
            )
        }
    }

    fun deleteProfile(profileId: String) {
        val currentList = _uiState.value.profiles
        if (currentList.size <= 1) return
        val remaining = currentList.filterNot { it.id == profileId }
        prefs.saveDamProfiles(remaining)
        val nextActive = if (_uiState.value.activeProfileId == profileId) {
            remaining.first()
        } else {
            remaining.firstOrNull { it.id == _uiState.value.activeProfileId } ?: remaining.first()
        }
        prefs.saveActiveDamProfileId(nextActive.id)
        prefs.saveDamNames(nextActive.name, _uiState.value.blackPlayerName)
        _uiState.update {
            it.copy(
                profiles = remaining,
                activeProfileId = nextActive.id,
                redPlayerName = nextActive.name
            )
        }
    }

    fun claimAchievement(achievementId: String) {
        val active = _uiState.value.activeProfile
        val rec = active.achievements[achievementId] ?: return
        if (!rec.unlocked || rec.claimed) return

        val updatedAch = active.achievements.toMutableMap()
        updatedAch[achievementId] = DamAchievementRecord(
            unlocked = true,
            claimed = true,
            claimedAt = System.currentTimeMillis()
        )
        val updatedProfile = active.copy(achievements = updatedAch)
        val updatedList = _uiState.value.profiles.map { if (it.id == active.id) updatedProfile else it }
        prefs.saveDamProfiles(updatedList)
        val s = prefs.loadSettings()
        soundEngine.playMove(s.soundEnabled, s.vibrationEnabled)
        _uiState.update { it.copy(profiles = updatedList) }
    }

    fun startFreshMatchFromLobby() {
        val active = _uiState.value.activeProfile
        prefs.saveDamNames(active.name, _uiState.value.blackPlayerName)
        _uiState.update {
            it.copy(
                redPlayerName = active.name,
                screenPhase = DamScreenPhase.PLAYING,
                newlyUnlockedCount = 0
            )
        }
        newGame(_uiState.value.boardSize)
    }

    fun resumeMatchFromLobby() {
        val active = _uiState.value.activeProfile
        prefs.saveDamNames(active.name, _uiState.value.blackPlayerName)
        _uiState.update {
            it.copy(
                redPlayerName = active.name,
                screenPhase = DamScreenPhase.PLAYING
            )
        }
        if (_uiState.value.hasOngoingGame) {
            triggerBotIfNeeded()
        }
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
        val moverColor = current.snapshot.turn
        undoStack.addLast(current.snapshot)

        val (nextSnap, promoted) = DamEngine.applyMove(current.snapshot, move, current.flyingKing)
        val appSettings = prefs.loadSettings()

        // Rekod naik Haji & rantaian makan untuk profil Merah
        if (moverColor == DamColor.RED) {
            if (promoted) redPromotionsInMatch++
            if (move.isCapture) {
                currentTurnRedChain++
                if (currentTurnRedChain > bestRedChainInMatch) {
                    bestRedChainInMatch = currentTurnRedChain
                }
                if (nextSnap.turn != DamColor.RED || nextSnap.lockedJumpSquare == null) {
                    currentTurnRedChain = 0
                }
            } else {
                currentTurnRedChain = 0
            }
        } else {
            currentTurnRedChain = 0
        }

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
        if (state.screenPhase != DamScreenPhase.PLAYING) return
        if (!state.vsBot || state.snapshot.turn != DamColor.BLACK || state.snapshot.status.isGameOver()) return
        if (botJob?.isActive == true) return

        botJob = viewModelScope.launch {
            _uiState.update { it.copy(isBotThinking = true) }
            try {
                while (true) {
                    delay(360L)
                    val cur = _uiState.value
                    val snap = cur.snapshot
                    if (cur.screenPhase != DamScreenPhase.PLAYING ||
                        !cur.vsBot ||
                        snap.turn != DamColor.BLACK ||
                        snap.status.isGameOver()
                    ) break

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
        currentTurnRedChain = 0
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
        redPromotionsInMatch = 0
        currentTurnRedChain = 0
        bestRedChainInMatch = 0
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
                canUndo = false,
                newlyUnlockedCount = 0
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
        val cleanRed = red.trim().ifEmpty { _uiState.value.activeProfile.name }
        prefs.saveDamNames(cleanRed, black)
        val activeId = _uiState.value.activeProfileId
        val updatedProfiles = _uiState.value.profiles.map { p ->
            if (p.id == activeId) p.copy(name = cleanRed) else p
        }
        prefs.saveDamProfiles(updatedProfiles)
        val s = prefs.loadSettings()
        _uiState.update {
            it.copy(
                profiles = updatedProfiles,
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
            redPromotionsInMatch = 0
            currentTurnRedChain = 0
            bestRedChainInMatch = 0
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
            if (vsBot && _uiState.value.screenPhase == DamScreenPhase.PLAYING) {
                triggerBotIfNeeded()
            } else {
                cancelBot()
            }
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

        // Kemas kini statistik, pingat & pencapaian profil aktif (Pemain Merah)
        val active = cur.activeProfile
        val unlockedBefore = active.unlockedAchievementCount
        val redWon = snap.status == DamStatus.RED_WINS || snap.status == DamStatus.RESIGN_RED_WINS
        val blackWon = snap.status == DamStatus.BLACK_WINS || snap.status == DamStatus.RESIGN_BLACK_WINS
        val isDraw = !redWon && !blackWon

        val nextStreak = when {
            redWon -> active.currentWinStreak + 1
            blackWon -> 0
            else -> active.currentWinStreak
        }

        val updatedStats = active.copy(
            wins = active.wins + if (redWon) 1 else 0,
            losses = active.losses + if (blackWon) 1 else 0,
            draws = active.draws + if (isDraw) 1 else 0,
            currentWinStreak = nextStreak,
            bestWinStreak = maxOf(active.bestWinStreak, nextStreak),
            botEasyWins = active.botEasyWins + if (redWon && cur.vsBot && cur.botDifficulty == BotDifficulty.EASY) 1 else 0,
            botMediumWins = active.botMediumWins + if (redWon && cur.vsBot && cur.botDifficulty == BotDifficulty.MEDIUM) 1 else 0,
            botHardWins = active.botHardWins + if (redWon && cur.vsBot && cur.botDifficulty == BotDifficulty.HARD) 1 else 0,
            kingsPromoted = active.kingsPromoted + redPromotionsInMatch,
            totalCaptures = active.totalCaptures + snap.capturedByRed,
            bestChainCapture = maxOf(active.bestChainCapture, bestRedChainInMatch),
            wins8x8 = active.wins8x8 + if (redWon && snap.boardSize == 8) 1 else 0,
            wins10x10 = active.wins10x10 + if (redWon && snap.boardSize == 10) 1 else 0,
            wins12x12 = active.wins12x12 + if (redWon && snap.boardSize == 12) 1 else 0
        )
        val evaluated = DamProgression.evaluateAchievements(updatedStats)
        val newlyUnlocked = (evaluated.unlockedAchievementCount - unlockedBefore).coerceAtLeast(0)
        val updatedProfiles = cur.profiles.map { if (it.id == active.id) evaluated else it }
        prefs.saveDamProfiles(updatedProfiles)

        _uiState.update {
            it.copy(
                profiles = updatedProfiles,
                newlyUnlockedCount = newlyUnlocked
            )
        }
    }

    override fun onCleared() {
        cancelBot()
        super.onCleared()
    }
}
