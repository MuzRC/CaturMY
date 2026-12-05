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

    private val _uiState = MutableStateFlow(SnakesUiState())
    val uiState: StateFlow<SnakesUiState> = _uiState.asStateFlow()

    init {
        startNewGame(playerCount = 2)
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
        prefs.saveSnakesNamesAndBots(p1, p2, p3, p4, safeMask)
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
            state.copy(botMask = safeMask, players = updated, statusLog = updatedLog)
        }
        scheduleBotTurnIfNeeded()
    }

    fun startNewGame(playerCount: Int = _uiState.value.playerCount) {
        rollJob?.cancel()
        botAutoJob?.cancel()
        val count = playerCount.coerceIn(2, 4)
        val settings = prefs.loadSettings()
        val safeMask = settings.snakesBotMask and 0b1110
        val players = (0 until count).map { idx ->
            val isBot = idx > 0 && ((safeMask and (1 shl idx)) != 0)
            SnakesPlayer(
                index = idx,
                name = if (isBot) "Bot $idx" else resolvePlayerName(idx, settings),
                color = SnakesEngine.playerColors[idx],
                position = 1,
                isBot = isBot
            )
        }
        _uiState.value = SnakesUiState(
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

    fun rollDiceFromUser() {
        val cur = _uiState.value
        val active = cur.players.getOrNull(cur.currentTurnIndex) ?: return
        if (active.isBot) return
        performRoll()
    }

    private fun scheduleBotTurnIfNeeded() {
        botAutoJob?.cancel()
        val cur = _uiState.value
        if (cur.winnerIndex != null || cur.isRolling || cur.isMoving) return
        val active = cur.players.getOrNull(cur.currentTurnIndex) ?: return
        if (!active.isBot) return

        botAutoJob = viewModelScope.launch {
            delay(650L)
            val latest = _uiState.value
            val latestActive = latest.players.getOrNull(latest.currentTurnIndex) ?: return@launch
            if (latestActive.isBot && latest.winnerIndex == null && !latest.isRolling && !latest.isMoving) {
                performRoll()
            }
        }
    }

    private fun performRoll() {
        val current = _uiState.value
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
                finalPos = ladder.end
                updatePlayerPosition(turnIdx, finalPos)
                eventText = " Naik tangga ${ladder.start} → ${ladder.end}!"
                delay(220L)
            } else if (snake != null) {
                delay(160L)
                soundEngine.playSnakeDown(settings.soundEnabled, settings.vibrationEnabled)
                finalPos = snake.end
                updatePlayerPosition(turnIdx, finalPos)
                eventText = " Kena ular ${snake.start} → ${snake.end}!"
                delay(220L)
            }

            if (finalPos == 100) {
                soundEngine.playGameOver(settings.soundEnabled, settings.vibrationEnabled)
                val allNames = _uiState.value.players.joinToString(", ") { it.name }
                prefs.addMatchRecord(
                    MatchRecord(
                        id = System.currentTimeMillis(),
                        gameType = GameTypes.SNAKES,
                        whiteName = "${_uiState.value.playerCount} Pemain",
                        blackName = allNames,
                        resultText = "${activePlayer.name} Menang (Tamat Petak 100)",
                        totalMoves = _uiState.value.totalTurns,
                        timestamp = System.currentTimeMillis()
                    )
                )
                _uiState.update {
                    it.copy(
                        isMoving = false,
                        winnerIndex = turnIdx,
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
