package com.muzrc.caturmy.snakes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muzrc.caturmy.audio.ChessSoundEngine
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
import kotlin.random.Random

class SnakesViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val soundEngine = ChessSoundEngine(application)
    private var rollJob: Job? = null
    private var botAutoJob: Job? = null

    // Jejak prestasi Pemain 1 (profil aktif) dalam perlawanan semasa
    private var p1LaddersInMatch = 0
    private var p1SnakesInMatch = 0
    private var p1SixesInMatch = 0
    private var p1DoubleSixInMatch = 0
    private var p1HitKingSnakeInMatch = false

    private val _uiState = MutableStateFlow(SnakesUiState())
    val uiState: StateFlow<SnakesUiState> = _uiState.asStateFlow()

    init {
        val settings = prefs.loadSettings()
        val loadedProfiles = prefs.loadSnakesProfiles(settings.snakesPlayer1Name)
        val savedActiveId = prefs.loadActiveSnakesProfileId()
        val resolvedActive = loadedProfiles.firstOrNull { it.id == savedActiveId } ?: loadedProfiles.first()
        if (settings.snakesPlayer1Name != resolvedActive.name) {
            prefs.saveSnakesNamesAndBots(
                resolvedActive.name,
                settings.snakesPlayer2Name,
                settings.snakesPlayer3Name,
                settings.snakesPlayer4Name,
                settings.snakesBotMask
            )
        }
        val refreshedSettings = prefs.loadSettings()
        val safeMask = refreshedSettings.snakesBotMask and 0b1110
        val initPlayers = buildPlayers(2, safeMask, refreshedSettings, resolvedActive.name)

        _uiState.value = SnakesUiState(
            screenPhase = SnakesScreenPhase.SELECT_PROFILE,
            profiles = loadedProfiles,
            activeProfileId = resolvedActive.id,
            playerCount = 2,
            botMask = safeMask,
            players = initPlayers,
            currentTurnIndex = 0,
            diceValue = 1,
            isRolling = false,
            isMoving = false,
            consecutiveSixes = 0,
            totalTurns = 0,
            winnerIndex = null,
            statusLog = "Giliran ${initPlayers.first().name}. Tekan Dadu!"
        )
    }

    fun openProfileSelector() {
        rollJob?.cancel()
        botAutoJob?.cancel()
        _uiState.update {
            it.copy(
                screenPhase = SnakesScreenPhase.SELECT_PROFILE,
                isRolling = false,
                isMoving = false
            )
        }
    }

    fun openProfileLobby() {
        rollJob?.cancel()
        botAutoJob?.cancel()
        _uiState.update {
            it.copy(
                screenPhase = SnakesScreenPhase.PROFILE_LOBBY,
                isRolling = false,
                isMoving = false,
                newlyUnlockedCount = 0
            )
        }
    }

    fun selectProfile(profileId: String) {
        val target = _uiState.value.profiles.firstOrNull { it.id == profileId } ?: return
        prefs.saveActiveSnakesProfileId(target.id)
        val s = prefs.loadSettings()
        prefs.saveSnakesNamesAndBots(
            target.name,
            s.snakesPlayer2Name,
            s.snakesPlayer3Name,
            s.snakesPlayer4Name,
            s.snakesBotMask
        )
        _uiState.update { state ->
            val updatedPlayers = state.players.map { p ->
                if (p.index == 0) p.copy(name = target.name) else p
            }
            state.copy(
                activeProfileId = target.id,
                players = updatedPlayers,
                screenPhase = SnakesScreenPhase.PROFILE_LOBBY,
                newlyUnlockedCount = 0
            )
        }
    }

    fun createProfile(name: String, avatarId: Int, openLobbyImmediately: Boolean = true) {
        val cleanName = name.trim().ifEmpty { "Pemain ${_uiState.value.profiles.size + 1}" }
        val newProfile = SnakesProfileData(
            id = "snakes_${System.currentTimeMillis()}",
            name = cleanName,
            avatarId = avatarId
        )
        val updatedList = _uiState.value.profiles + newProfile
        prefs.saveSnakesProfiles(updatedList)
        prefs.saveActiveSnakesProfileId(newProfile.id)
        val s = prefs.loadSettings()
        prefs.saveSnakesNamesAndBots(
            newProfile.name,
            s.snakesPlayer2Name,
            s.snakesPlayer3Name,
            s.snakesPlayer4Name,
            s.snakesBotMask
        )
        _uiState.update { state ->
            val updatedPlayers = state.players.map { p ->
                if (p.index == 0) p.copy(name = newProfile.name) else p
            }
            state.copy(
                profiles = updatedList,
                activeProfileId = newProfile.id,
                players = updatedPlayers,
                screenPhase = if (openLobbyImmediately) SnakesScreenPhase.PROFILE_LOBBY else state.screenPhase
            )
        }
    }

    fun updateProfile(profileId: String, name: String, avatarId: Int) {
        val cleanName = name.trim().ifEmpty { "Pemain 1" }
        val updatedList = _uiState.value.profiles.map { p ->
            if (p.id == profileId) p.copy(name = cleanName, avatarId = avatarId) else p
        }
        prefs.saveSnakesProfiles(updatedList)
        val isActive = _uiState.value.activeProfileId == profileId
        if (isActive) {
            val s = prefs.loadSettings()
            prefs.saveSnakesNamesAndBots(
                cleanName,
                s.snakesPlayer2Name,
                s.snakesPlayer3Name,
                s.snakesPlayer4Name,
                s.snakesBotMask
            )
        }
        _uiState.update { state ->
            val updatedPlayers = if (isActive) {
                state.players.map { p -> if (p.index == 0) p.copy(name = cleanName) else p }
            } else {
                state.players
            }
            state.copy(
                profiles = updatedList,
                players = updatedPlayers
            )
        }
    }

    fun deleteProfile(profileId: String) {
        val currentList = _uiState.value.profiles
        if (currentList.size <= 1) return
        val remaining = currentList.filterNot { it.id == profileId }
        prefs.saveSnakesProfiles(remaining)
        val nextActive = if (_uiState.value.activeProfileId == profileId) {
            remaining.first()
        } else {
            remaining.firstOrNull { it.id == _uiState.value.activeProfileId } ?: remaining.first()
        }
        prefs.saveActiveSnakesProfileId(nextActive.id)
        val s = prefs.loadSettings()
        prefs.saveSnakesNamesAndBots(
            nextActive.name,
            s.snakesPlayer2Name,
            s.snakesPlayer3Name,
            s.snakesPlayer4Name,
            s.snakesBotMask
        )
        _uiState.update { state ->
            val updatedPlayers = state.players.map { p ->
                if (p.index == 0) p.copy(name = nextActive.name) else p
            }
            state.copy(
                profiles = remaining,
                activeProfileId = nextActive.id,
                players = updatedPlayers
            )
        }
    }

    fun claimAchievement(achievementId: String) {
        val active = _uiState.value.activeProfile
        val rec = active.achievements[achievementId] ?: return
        if (!rec.unlocked || rec.claimed) return

        val updatedAch = active.achievements.toMutableMap()
        updatedAch[achievementId] = SnakesAchievementRecord(
            unlocked = true,
            claimed = true,
            claimedAt = System.currentTimeMillis()
        )
        val updatedProfile = active.copy(achievements = updatedAch)
        val updatedList = _uiState.value.profiles.map { if (it.id == active.id) updatedProfile else it }
        prefs.saveSnakesProfiles(updatedList)
        val s = prefs.loadSettings()
        soundEngine.playMathClaim(s.soundEnabled, s.vibrationEnabled)
        _uiState.update { it.copy(profiles = updatedList) }
    }

    fun updateLobbyPlayerCount(playerCount: Int) {
        val count = playerCount.coerceIn(2, 4)
        val s = prefs.loadSettings()
        val safeMask = s.snakesBotMask and 0b1110
        val activeName = _uiState.value.activeProfile.name
        val players = buildPlayers(count, safeMask, s, activeName)
        resetMatchTrackers()
        _uiState.update { state ->
            state.copy(
                playerCount = count,
                botMask = safeMask,
                players = players,
                currentTurnIndex = 0,
                diceValue = 1,
                isRolling = false,
                isMoving = false,
                consecutiveSixes = 0,
                totalTurns = 0,
                winnerIndex = null,
                statusLog = "Giliran ${players.first().name}. Tekan Dadu!"
            )
        }
    }

    fun startFreshMatchFromLobby() {
        _uiState.update {
            it.copy(
                screenPhase = SnakesScreenPhase.PLAYING,
                newlyUnlockedCount = 0
            )
        }
        startNewGame(_uiState.value.playerCount)
    }

    fun resumeMatchFromLobby() {
        val activeName = _uiState.value.activeProfile.name
        _uiState.update { state ->
            val syncedPlayers = state.players.map { p ->
                if (p.index == 0) p.copy(name = activeName) else p
            }
            state.copy(
                players = syncedPlayers,
                screenPhase = SnakesScreenPhase.PLAYING
            )
        }
        if (_uiState.value.hasOngoingGame) {
            scheduleBotTurnIfNeeded()
        }
    }

    fun getStoredNames(): List<String> {
        val s = prefs.loadSettings()
        return listOf(s.snakesPlayer1Name, s.snakesPlayer2Name, s.snakesPlayer3Name, s.snakesPlayer4Name)
    }

    fun toggleQuickBotMode() {
        val cur = _uiState.value
        val activeMaskForOthers = ((1 shl cur.playerCount) - 1) and 0b1110
        val anyBot = (cur.botMask and activeMaskForOthers) != 0
        val nextMask = if (anyBot) 0 else activeMaskForOthers
        val names = getStoredNames()
        saveNamesAndBots(names[0], names[1], names[2], names[3], nextMask)
    }

    fun saveNamesAndBots(p1: String, p2: String, p3: String, p4: String, botMask: Int) {
        val safeMask = botMask and 0b1110 // Pemain 1 sentiasa manusia
        val cleanP1 = p1.trim().ifEmpty { _uiState.value.activeProfile.name }
        prefs.saveSnakesNamesAndBots(cleanP1, p2, p3, p4, safeMask)

        val activeId = _uiState.value.activeProfileId
        val updatedProfiles = _uiState.value.profiles.map { prof ->
            if (prof.id == activeId) prof.copy(name = cleanP1) else prof
        }
        prefs.saveSnakesProfiles(updatedProfiles)

        val settings = prefs.loadSettings()
        _uiState.update { state ->
            val updated = state.players.map { p ->
                val botFlag = p.index > 0 && ((safeMask and (1 shl p.index)) != 0)
                val resolvedName = if (botFlag) "Bot ${p.index}" else resolvePlayerName(p.index, settings)
                p.copy(name = resolvedName, isBot = botFlag)
            }
            val active = updated.getOrNull(state.currentTurnIndex)
            val updatedLog = if (state.winnerIndex == null && !state.isRolling && !state.isMoving && active != null) {
                if (active.isBot) "Giliran ${active.name}..." else "Giliran ${active.name}. Tekan Dadu!"
            } else {
                state.statusLog
            }
            state.copy(
                profiles = updatedProfiles,
                botMask = safeMask,
                players = updated,
                statusLog = updatedLog
            )
        }
        scheduleBotTurnIfNeeded()
    }

    fun startNewGame(playerCount: Int = _uiState.value.playerCount) {
        rollJob?.cancel()
        botAutoJob?.cancel()
        resetMatchTrackers()
        val count = playerCount.coerceIn(2, 4)
        val settings = prefs.loadSettings()
        val safeMask = settings.snakesBotMask and 0b1110
        val activeName = _uiState.value.activeProfile.name
        val players = buildPlayers(count, safeMask, settings, activeName)

        _uiState.update { state ->
            state.copy(
                playerCount = count,
                botMask = safeMask,
                players = players,
                currentTurnIndex = 0,
                diceValue = 1,
                isRolling = false,
                isMoving = false,
                consecutiveSixes = 0,
                totalTurns = 0,
                winnerIndex = null,
                newlyUnlockedCount = 0,
                statusLog = "Giliran ${players.first().name}. Tekan Dadu!"
            )
        }
    }

    fun rollDiceFromUser() {
        val cur = _uiState.value
        if (cur.screenPhase != SnakesScreenPhase.PLAYING) return
        val active = cur.players.getOrNull(cur.currentTurnIndex) ?: return
        if (active.isBot) return
        performRoll()
    }

    private fun scheduleBotTurnIfNeeded() {
        botAutoJob?.cancel()
        val cur = _uiState.value
        if (cur.screenPhase != SnakesScreenPhase.PLAYING) return
        if (cur.winnerIndex != null || cur.isRolling || cur.isMoving) return
        val active = cur.players.getOrNull(cur.currentTurnIndex) ?: return
        if (!active.isBot) return

        botAutoJob = viewModelScope.launch {
            delay(650L)
            val latest = _uiState.value
            val latestActive = latest.players.getOrNull(latest.currentTurnIndex) ?: return@launch
            if (latest.screenPhase == SnakesScreenPhase.PLAYING &&
                latestActive.isBot &&
                latest.winnerIndex == null &&
                !latest.isRolling &&
                !latest.isMoving
            ) {
                performRoll()
            }
        }
    }

    private fun performRoll() {
        val current = _uiState.value
        if (current.screenPhase != SnakesScreenPhase.PLAYING) return
        if (current.isRolling || current.isMoving || current.winnerIndex != null) return

        val settings = prefs.loadSettings()
        soundEngine.playDiceRoll(settings.soundEnabled, settings.vibrationEnabled)

        rollJob = viewModelScope.launch {
            val activeAtStart = _uiState.value.players[_uiState.value.currentTurnIndex]
            _uiState.update {
                it.copy(
                    isRolling = true,
                    statusLog = if (activeAtStart.isBot) "${activeAtStart.name} membaling dadu..." else "Menggoncang dadu..."
                )
            }

            repeat(7) {
                _uiState.update { it.copy(diceValue = Random.nextInt(1, 7)) }
                delay(55L)
            }

            val rolled = Random.nextInt(1, 7)
            val turnIdx = _uiState.value.currentTurnIndex
            val activePlayer = _uiState.value.players[turnIdx]

            val nextSixCount = if (rolled == 6) _uiState.value.consecutiveSixes + 1 else 0
            if (turnIdx == 0 && rolled == 6) {
                p1SixesInMatch++
                if (nextSixCount == 2) {
                    p1DoubleSixInMatch++
                }
            }

            if (nextSixCount >= 3) {
                val nextTurn = (turnIdx + 1) % _uiState.value.playerCount
                val nextName = _uiState.value.players[nextTurn].name
                _uiState.update {
                    it.copy(
                        diceValue = rolled,
                        isRolling = false,
                        consecutiveSixes = 0,
                        currentTurnIndex = nextTurn,
                        totalTurns = it.totalTurns + 1,
                        statusLog = "${activePlayer.name} dapat 6 tiga kali! Giliran batal → $nextName"
                    )
                }
                scheduleBotTurnIfNeeded()
                return@launch
            }

            _uiState.update {
                it.copy(
                    diceValue = rolled,
                    isRolling = false,
                    isMoving = true,
                    consecutiveSixes = nextSixCount,
                    totalTurns = it.totalTurns + 1,
                    statusLog = "${activePlayer.name} dapat $rolled!"
                )
            }

            val path = SnakesEngine.calculateStepPath(activePlayer.position, rolled)
            var finalPos = activePlayer.position
            for (step in path) {
                finalPos = step
                updatePlayerPosition(turnIdx, step)
                soundEngine.playStepHop(settings.soundEnabled, settings.vibrationEnabled)
                delay(150L)
            }

            val ladder = SnakesEngine.ladderAt(finalPos)
            val snake = SnakesEngine.snakeAt(finalPos)
            var eventText = ""

            if (ladder != null) {
                delay(160L)
                soundEngine.playLadderUp(settings.soundEnabled, settings.vibrationEnabled)
                if (turnIdx == 0) p1LaddersInMatch++
                finalPos = ladder.end
                updatePlayerPosition(turnIdx, finalPos)
                eventText = " Naik tangga ${ladder.start} → ${ladder.end}!"
                delay(220L)
            } else if (snake != null) {
                delay(160L)
                soundEngine.playSnakeDown(settings.soundEnabled, settings.vibrationEnabled)
                if (turnIdx == 0) {
                    p1SnakesInMatch++
                    if (snake.start == 99) p1HitKingSnakeInMatch = true
                }
                finalPos = snake.end
                updatePlayerPosition(turnIdx, finalPos)
                eventText = " Kena ular ${snake.start} → ${snake.end}!"
                delay(220L)
            }

            if (finalPos == 100) {
                soundEngine.playGameOver(settings.soundEnabled, settings.vibrationEnabled)
                val latestState = _uiState.value
                val allNames = latestState.players.joinToString(", ") { it.name }
                prefs.addMatchRecord(
                    MatchRecord(
                        id = System.currentTimeMillis(),
                        gameType = GameTypes.SNAKES,
                        whiteName = "${latestState.playerCount} Pemain",
                        blackName = allNames,
                        resultText = "${activePlayer.name} Menang (Tamat Petak 100)",
                        totalMoves = latestState.totalTurns,
                        timestamp = System.currentTimeMillis()
                    )
                )

                val (updatedProfiles, newlyUnlocked) = updateProfileStatsAfterMatch(
                    state = latestState,
                    winnerIndex = turnIdx
                )

                _uiState.update {
                    it.copy(
                        profiles = updatedProfiles,
                        isMoving = false,
                        winnerIndex = turnIdx,
                        newlyUnlockedCount = newlyUnlocked,
                        statusLog = "TAHNIAH! ${activePlayer.name} Menang Dam Ular!"
                    )
                }
                return@launch
            }

            if (rolled == 6) {
                _uiState.update {
                    it.copy(
                        isMoving = false,
                        statusLog = "${activePlayer.name} dapat 6!$eventText Baling lagi!"
                    )
                }
            } else {
                val nextTurn = (turnIdx + 1) % _uiState.value.playerCount
                val nextName = _uiState.value.players[nextTurn].name
                _uiState.update {
                    it.copy(
                        isMoving = false,
                        currentTurnIndex = nextTurn,
                        consecutiveSixes = 0,
                        statusLog = "${activePlayer.name} ke petak $finalPos.$eventText Giliran: $nextName"
                    )
                }
            }
            scheduleBotTurnIfNeeded()
        }
    }

    private fun updateProfileStatsAfterMatch(
        state: SnakesUiState,
        winnerIndex: Int
    ): Pair<List<SnakesProfileData>, Int> {
        val active = state.activeProfile
        val unlockedBefore = active.unlockedAchievementCount
        val p1Won = winnerIndex == 0
        val hadBotOpponent = state.players.any { it.index > 0 && it.isBot }

        val nextStreak = if (p1Won) active.currentWinStreak + 1 else 0
        val updatedStats = active.copy(
            wins = active.wins + if (p1Won) 1 else 0,
            losses = active.losses + if (!p1Won) 1 else 0,
            currentWinStreak = nextStreak,
            bestWinStreak = maxOf(active.bestWinStreak, nextStreak),
            botWins = active.botWins + if (p1Won && hadBotOpponent) 1 else 0,
            wins3P = active.wins3P + if (p1Won && state.playerCount == 3) 1 else 0,
            wins4P = active.wins4P + if (p1Won && state.playerCount == 4) 1 else 0,
            totalLaddersClimbed = active.totalLaddersClimbed + p1LaddersInMatch,
            totalSnakesBitten = active.totalSnakesBitten + p1SnakesInMatch,
            totalSixesRolled = active.totalSixesRolled + p1SixesInMatch,
            doubleSixCount = active.doubleSixCount + p1DoubleSixInMatch,
            kingSnakeComebackWins = active.kingSnakeComebackWins + if (p1Won && p1HitKingSnakeInMatch) 1 else 0,
            noSnakeWins = active.noSnakeWins + if (p1Won && p1SnakesInMatch == 0) 1 else 0,
            fastWins = active.fastWins + if (p1Won && state.totalTurns <= 25) 1 else 0
        )

        val evaluated = SnakesProgression.evaluateAchievements(updatedStats)
        val newlyUnlocked = (evaluated.unlockedAchievementCount - unlockedBefore).coerceAtLeast(0)
        val updatedProfiles = state.profiles.map { if (it.id == active.id) evaluated else it }
        prefs.saveSnakesProfiles(updatedProfiles)
        return updatedProfiles to newlyUnlocked
    }

    private fun buildPlayers(
        count: Int,
        safeMask: Int,
        settings: AppSettings,
        activeProfileName: String
    ): List<SnakesPlayer> {
        return (0 until count).map { idx ->
            val isBot = idx > 0 && ((safeMask and (1 shl idx)) != 0)
            val resolvedName = when {
                idx == 0 -> activeProfileName
                isBot -> "Bot $idx"
                else -> resolvePlayerName(idx, settings)
            }
            SnakesPlayer(
                index = idx,
                name = resolvedName,
                color = SnakesEngine.playerColors[idx],
                position = 1,
                isBot = isBot
            )
        }
    }

    private fun resetMatchTrackers() {
        p1LaddersInMatch = 0
        p1SnakesInMatch = 0
        p1SixesInMatch = 0
        p1DoubleSixInMatch = 0
        p1HitKingSnakeInMatch = false
    }

    private fun updatePlayerPosition(index: Int, newPos: Int) {
        _uiState.update { state ->
            val updated = state.players.map { p ->
                if (p.index == index) p.copy(position = newPos) else p
            }
            state.copy(players = updated)
        }
    }

    private fun resolvePlayerName(index: Int, settings: AppSettings): String {
        return when (index) {
            0 -> settings.snakesPlayer1Name
            1 -> settings.snakesPlayer2Name
            2 -> settings.snakesPlayer3Name
            else -> settings.snakesPlayer4Name
        }
    }

    override fun onCleared() {
        rollJob?.cancel()
        botAutoJob?.cancel()
        super.onCleared()
    }
}
