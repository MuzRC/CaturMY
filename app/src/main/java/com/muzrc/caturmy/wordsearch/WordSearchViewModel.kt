package com.muzrc.caturmy.wordsearch

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muzrc.caturmy.audio.ChessSoundEngine
import com.muzrc.caturmy.bot.BotDifficulty
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.GameTypes
import com.muzrc.caturmy.data.MatchRecord
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.random.Random

class WordSearchViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val soundEngine = ChessSoundEngine(application)
    private var timerJob: Job? = null
    private var botRaceJob: Job? = null
    private var lastDraggedCell: GridCell? = null

    private val _uiState = MutableStateFlow(WordSearchUiState())
    val uiState: StateFlow<WordSearchUiState> = _uiState.asStateFlow()

    init {
        val s = prefs.loadSettings()
        _uiState.update {
            it.copy(
                soloPlayerName = s.wordSoloName,
                player1Name = s.wordPlayer1Name,
                player2Name = s.wordPlayer2Name,
                botDifficulty = BotDifficulty.fromCode(s.wordBotLevel)
            )
        }
        startNewGame()
    }

    fun setLanguage(lang: WordLanguage) {
        if (_uiState.value.language == lang) return
        _uiState.update { it.copy(language = lang) }
        startNewGame()
    }

    fun setMode(mode: WordGameMode) {
        if (_uiState.value.mode == mode) return
        _uiState.update { it.copy(mode = mode) }
        startNewGame()
    }

    fun cycleBotDifficulty() {
        val next = when (_uiState.value.botDifficulty) {
            BotDifficulty.EASY -> BotDifficulty.MEDIUM
            BotDifficulty.MEDIUM -> BotDifficulty.HARD
            BotDifficulty.HARD -> BotDifficulty.EASY
        }
        prefs.saveWordBotLevel(next.code)
        _uiState.update { it.copy(botDifficulty = next) }
        if (_uiState.value.mode == WordGameMode.BOT && !_uiState.value.isCompleted) {
            startBotRaceLoop()
        }
    }

    fun setDifficulty(difficulty: WordDifficulty) {
        if (_uiState.value.difficulty == difficulty) return
        _uiState.update { it.copy(difficulty = difficulty) }
        startNewGame()
    }

    fun setCategory(category: WordCategory) {
        if (_uiState.value.category == category) return
        _uiState.update { it.copy(category = category) }
        startNewGame()
    }

    fun savePlayerNames(solo: String, p1: String, p2: String) {
        prefs.saveWordSearchNames(solo, p1, p2)
        val s = prefs.loadSettings()
        _uiState.update { state ->
            val updatedStatus = if (!state.isCompleted && state.mode == WordGameMode.DUAL) {
                val activeName = if (state.activePlayerIndex == 0) s.wordPlayer1Name else s.wordPlayer2Name
                if (state.language == WordLanguage.BM) "Giliran: $activeName" else "Turn: $activeName"
            } else {
                state.statusText
            }
            state.copy(
                soloPlayerName = s.wordSoloName,
                player1Name = s.wordPlayer1Name,
                player2Name = s.wordPlayer2Name,
                statusText = updatedStatus
            )
        }
    }

    fun startNewGame() {
        stopTimer()
        stopBotRace()
        val cur = _uiState.value
        val s = prefs.loadSettings()
        val puzzle = WordSearchEngine.generatePuzzle(cur.language, cur.category, cur.difficulty)

        val initialStatus = when (cur.mode) {
            WordGameMode.SOLO -> if (cur.language == WordLanguage.BM) {
                "Sapu jari pada huruf untuk cari kata."
            } else {
                "Drag across letters to find words."
            }
            WordGameMode.DUAL -> if (cur.language == WordLanguage.BM) {
                "Giliran: ${s.wordPlayer1Name}"
            } else {
                "Turn: ${s.wordPlayer1Name}"
            }
            WordGameMode.BOT -> if (cur.language == WordLanguage.BM) {
                "Lumba cari kata lawan Bot (${cur.botDifficulty.labelBm})!"
            } else {
                "Race against Bot (${cur.botDifficulty.labelEn})!"
            }
        }

        _uiState.value = cur.copy(
            grid = puzzle.grid,
            placedWords = puzzle.placedWords,
            foundWords = emptyList(),
            currentSelection = emptyList(),
            hintCell = null,
            soloPlayerName = s.wordSoloName,
            player1Name = s.wordPlayer1Name,
            player2Name = s.wordPlayer2Name,
            activePlayerIndex = 0,
            player1Score = 0,
            player2Score = 0,
            elapsedSeconds = 0,
            hintsUsed = 0,
            isCompleted = false,
            statusText = initialStatus
        )
        startTimer()
        if (cur.mode == WordGameMode.BOT) {
            startBotRaceLoop()
        }
    }

    private fun startBotRaceLoop() {
        stopBotRace()
        botRaceJob = viewModelScope.launch {
            while (true) {
                val cur = _uiState.value
                if (cur.isCompleted || cur.mode != WordGameMode.BOT) break

                val delayRange = when (cur.botDifficulty) {
                    BotDifficulty.EASY -> 11_000L..17_000L
                    BotDifficulty.MEDIUM -> 6_500L..11_000L
                    BotDifficulty.HARD -> 3_800L..6_800L
                }
                delay(Random.nextLong(delayRange.first, delayRange.last + 1))

                val latest = _uiState.value
                if (latest.isCompleted || latest.mode != WordGameMode.BOT) break

                val foundSet = latest.foundWords.map { it.word }.toSet()
                val remaining = latest.placedWords.filter { !foundSet.contains(it.word) }
                if (remaining.isEmpty()) break

                val pick = remaining.random()
                recordWordFoundBy(pick, finderIndex = 1)
            }
        }
    }

    private fun stopBotRace() {
        botRaceJob?.cancel()
        botRaceJob = null
    }

    fun onDragStart(cell: GridCell) {
        val state = _uiState.value
        if (state.isCompleted) return
        lastDraggedCell = cell
        val s = prefs.loadSettings()
        soundEngine.playWordTick(s.soundEnabled, s.vibrationEnabled)
        _uiState.update { it.copy(currentSelection = listOf(cell)) }
    }

    fun onDragMove(startCell: GridCell, currentCell: GridCell) {
        val state = _uiState.value
        if (state.isCompleted || state.grid.isEmpty()) return
        val snapped = WordSearchEngine.getSnappedLineCells(startCell, currentCell, state.grid.size)
        val tail = snapped.lastOrNull()
        if (tail != null && tail != lastDraggedCell) {
            lastDraggedCell = tail
            val s = prefs.loadSettings()
            soundEngine.playWordTick(s.soundEnabled, s.vibrationEnabled)
        }
        _uiState.update { it.copy(currentSelection = snapped) }
    }

    fun onDragEnd() {
        val state = _uiState.value
        val selection = state.currentSelection
        lastDraggedCell = null

        if (state.isCompleted || selection.size < 2) {
            _uiState.update { it.copy(currentSelection = emptyList()) }
            return
        }

        val foundSet = state.foundWords.map { it.word }.toSet()
        val matched = state.placedWords.firstOrNull { pw ->
            !foundSet.contains(pw.word) && (pw.cells == selection || pw.cells.reversed() == selection)
        }

        if (matched != null) {
            val finderIndex = if (state.mode == WordGameMode.DUAL) state.activePlayerIndex else 0
            recordWordFoundBy(matched, finderIndex)
        } else {
            val s = prefs.loadSettings()
            soundEngine.playWordWrong(s.soundEnabled, s.vibrationEnabled)
            if (state.mode == WordGameMode.DUAL) {
                val nextTurn = if (state.activePlayerIndex == 0) 1 else 0
                val nextName = if (nextTurn == 0) state.player1Name else state.player2Name
                val msg = if (state.language == WordLanguage.BM) {
                    "Tiada padanan. Giliran: $nextName"
                } else {
                    "No match. Turn: $nextName"
                }
                _uiState.update {
                    it.copy(
                        currentSelection = emptyList(),
                        activePlayerIndex = nextTurn,
                        statusText = msg
                    )
                }
            } else {
                _uiState.update { it.copy(currentSelection = emptyList()) }
            }
        }
    }

    private fun recordWordFoundBy(matched: PlacedWord, finderIndex: Int) {
        val state = _uiState.value
        if (state.isCompleted) return
        if (state.foundWords.any { it.word == matched.word }) return

        val s = prefs.loadSettings()
        val newFound = state.foundWords + FoundWord(
            word = matched.word,
            cells = matched.cells,
            foundByPlayer = finderIndex
        )
        val newP1Score = if (finderIndex == 0) state.player1Score + 1 else state.player1Score
        val newP2Score = if (finderIndex == 1) state.player2Score + 1 else state.player2Score
        val allFound = newFound.size >= state.placedWords.size
        val clearHint = if (state.hintCell != null && matched.cells.contains(state.hintCell)) null else state.hintCell

        if (allFound) {
            stopTimer()
            stopBotRace()
            soundEngine.playGameOver(s.soundEnabled, s.vibrationEnabled)
            val completeMsg = buildCompletionStatus(state, newP1Score, newP2Score)
            saveHistoryRecord(state, newP1Score, newP2Score, newFound.size)
            _uiState.update {
                it.copy(
                    foundWords = newFound,
                    currentSelection = emptyList(),
                    hintCell = null,
                    player1Score = newP1Score,
                    player2Score = newP2Score,
                    isCompleted = true,
                    statusText = completeMsg
                )
            }
        } else {
            soundEngine.playWordFound(s.soundEnabled, s.vibrationEnabled)
            val statusMsg = when (state.mode) {
                WordGameMode.SOLO -> if (state.language == WordLanguage.BM) {
                    "Jumpa: ${matched.word} (${newFound.size}/${state.placedWords.size})"
                } else {
                    "Found: ${matched.word} (${newFound.size}/${state.placedWords.size})"
                }
                WordGameMode.DUAL -> {
                    val finderName = if (finderIndex == 0) state.player1Name else state.player2Name
                    if (state.language == WordLanguage.BM) "$finderName jumpa ${matched.word}! Sambung giliran."
                    else "$finderName found ${matched.word}! Go again."
                }
                WordGameMode.BOT -> {
                    val finderName = if (finderIndex == 0) state.player1Name else "Bot"
                    if (state.language == WordLanguage.BM) "$finderName dapat ${matched.word}!"
                    else "$finderName got ${matched.word}!"
                }
            }

            _uiState.update {
                it.copy(
                    foundWords = newFound,
                    currentSelection = if (finderIndex == 0) emptyList() else it.currentSelection,
                    hintCell = clearHint,
                    player1Score = newP1Score,
                    player2Score = newP2Score,
                    statusText = statusMsg
                )
            }
        }
    }

    fun onDragCancel() {
        lastDraggedCell = null
        _uiState.update { it.copy(currentSelection = emptyList()) }
    }

    fun useHint() {
        val state = _uiState.value
        if (state.isCompleted) return
        val foundSet = state.foundWords.map { it.word }.toSet()
        val remaining = state.placedWords.firstOrNull { !foundSet.contains(it.word) } ?: return
        val firstCell = remaining.cells.firstOrNull() ?: return
        val s = prefs.loadSettings()
        soundEngine.playWordTick(s.soundEnabled, s.vibrationEnabled)
        val msg = if (state.language == WordLanguage.BM) {
            "Petunjuk: Huruf pertama '${remaining.word.first()}' ditandakan."
        } else {
            "Hint: First letter '${remaining.word.first()}' highlighted."
        }
        _uiState.update {
            it.copy(
                hintCell = firstCell,
                hintsUsed = it.hintsUsed + 1,
                statusText = msg
            )
        }
    }

    private fun buildCompletionStatus(state: WordSearchUiState, p1Score: Int, p2Score: Int): String {
        val p2Label = if (state.mode == WordGameMode.BOT) "Bot" else state.player2Name
        return if (state.mode == WordGameMode.SOLO) {
            val timeStr = formatDuration(state.elapsedSeconds)
            if (state.language == WordLanguage.BM) "TAHNIAH ${state.soloPlayerName}! Tamat dalam $timeStr."
            else "CONGRATS ${state.soloPlayerName}! Finished in $timeStr."
        } else {
            when {
                p1Score > p2Score -> if (state.language == WordLanguage.BM) "${state.player1Name} Menang ($p1Score - $p2Score)!"
                else "${state.player1Name} Wins ($p1Score - $p2Score)!"
                p2Score > p1Score -> if (state.language == WordLanguage.BM) "$p2Label Menang ($p2Score - $p1Score)!"
                else "$p2Label Wins ($p2Score - $p1Score)!"
                else -> if (state.language == WordLanguage.BM) "Seri ($p1Score - $p2Score)!" else "Draw ($p1Score - $p2Score)!"
            }
        }
    }

    private fun saveHistoryRecord(state: WordSearchUiState, p1Score: Int, p2Score: Int, wordCount: Int) {
        val langTag = state.language.code
        val catName = state.category.displayName(state.language)
        val timeStr = formatDuration(state.elapsedSeconds)

        val record = when (state.mode) {
            WordGameMode.SOLO -> MatchRecord(
                id = System.currentTimeMillis(),
                gameType = GameTypes.WORD_SEARCH,
                whiteName = "${state.soloPlayerName} (Solo • $langTag)",
                blackName = "$catName (${state.difficulty.labelBm})",
                resultText = "Tamat $wordCount kata dalam $timeStr (Hint: ${state.hintsUsed})",
                totalMoves = wordCount,
                timestamp = System.currentTimeMillis()
            )
            WordGameMode.DUAL -> {
                val winnerLabel = when {
                    p1Score > p2Score -> "${state.player1Name} Menang ($p1Score - $p2Score)"
                    p2Score > p1Score -> "${state.player2Name} Menang ($p2Score - $p1Score)"
                    else -> "Seri ($p1Score - $p2Score)"
                }
                MatchRecord(
                    id = System.currentTimeMillis(),
                    gameType = GameTypes.WORD_SEARCH,
                    whiteName = "${state.player1Name} vs ${state.player2Name}",
                    blackName = "$catName ($langTag)",
                    resultText = winnerLabel,
                    totalMoves = wordCount,
                    timestamp = System.currentTimeMillis()
                )
            }
            WordGameMode.BOT -> {
                val botName = "Bot (${state.botDifficulty.labelBm})"
                val winnerLabel = when {
                    p1Score > p2Score -> "${state.player1Name} Menang ($p1Score - $p2Score)"
                    p2Score > p1Score -> "$botName Menang ($p2Score - $p1Score)"
                    else -> "Seri ($p1Score - $p2Score)"
                }
                MatchRecord(
                    id = System.currentTimeMillis(),
                    gameType = GameTypes.WORD_SEARCH,
                    whiteName = "${state.player1Name} vs $botName",
                    blackName = "$catName ($langTag)",
                    resultText = winnerLabel,
                    totalMoves = wordCount,
                    timestamp = System.currentTimeMillis()
                )
            }
        }
        prefs.addMatchRecord(record)
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _uiState.value
                if (cur.isCompleted) break
                _uiState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
            }
        }
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    private fun formatDuration(sec: Int): String {
        val m = sec / 60
        val s = sec % 60
        return String.format(Locale.US, "%02d:%02d", m, s)
    }

    override fun onCleared() {
        stopTimer()
        stopBotRace()
        super.onCleared()
    }
}
