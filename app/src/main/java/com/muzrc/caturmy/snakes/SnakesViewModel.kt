package com.muzrc.caturmy.snakes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muzrc.caturmy.audio.ChessSoundEngine
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.AppSettings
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

    private val _uiState = MutableStateFlow(SnakesUiState())
    val uiState: StateFlow<SnakesUiState> = _uiState.asStateFlow()

    init {
        startNewGame(playerCount = 2)
    }

    fun refreshPlayerNames(settings: AppSettings) {
        _uiState.update { state ->
            val updated = state.players.map { p ->
                p.copy(name = resolvePlayerName(p.index, settings))
            }
            state.copy(players = updated)
        }
    }

    fun startNewGame(playerCount: Int = _uiState.value.playerCount) {
        rollJob?.cancel()
        val count = playerCount.coerceIn(2, 4)
        val settings = prefs.loadSettings()
        val players = (0 until count).map { idx ->
            SnakesPlayer(
                index = idx,
                name = resolvePlayerName(idx, settings),
                color = SnakesEngine.playerColors[idx],
                position = 1
            )
        }
        _uiState.value = SnakesUiState(
            playerCount = count,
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

    fun rollDice() {
        val current = _uiState.value
        if (current.isRolling || current.isMoving || current.winnerIndex != null) return

        val settings = prefs.loadSettings()
        soundEngine.playDiceRoll(settings.soundEnabled, settings.vibrationEnabled)

        rollJob = viewModelScope.launch {
            _uiState.update { it.copy(isRolling = true, statusLog = "Menggoncang dadu...") }

            // Animasi guling dadu rawak
            repeat(7) {
                _uiState.update { it.copy(diceValue = Random.nextInt(1, 7)) }
                delay(55L)
            }

            val rolled = Random.nextInt(1, 7)
            val turnIdx = _uiState.value.currentTurnIndex
            val activePlayer = _uiState.value.players[turnIdx]

            // Semak 3 kali angka 6 berturut-turut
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

            // Gerak langkah satu demi satu
            val path = SnakesEngine.calculateStepPath(activePlayer.position, rolled)
            var finalPos = activePlayer.position
            for (step in path) {
                finalPos = step
                updatePlayerPosition(turnIdx, step)
                soundEngine.playStepHop(settings.soundEnabled, settings.vibrationEnabled)
                delay(150L)
            }

            // Semak Tangga atau Ular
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

            // Semak pemenang (tepat di petak 100)
            if (finalPos == 100) {
                soundEngine.playGameOver(settings.soundEnabled, settings.vibrationEnabled)
                val allNames = _uiState.value.players.joinToString(", ") { it.name }
                prefs.addMatchRecord(
                    MatchRecord(
                        id = System.currentTimeMillis(),
                        whiteName = "[Dam Ular] ${_uiState.value.playerCount} Pemain",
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

            // Giliran seterusnya (dapat 6 = bonus baling lagi)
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
            0 -> settings.whitePlayerName
            1 -> settings.blackPlayerName
            2 -> settings.player3Name
            else -> settings.player4Name
        }
    }
}
