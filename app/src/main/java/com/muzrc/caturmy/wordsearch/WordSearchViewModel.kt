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
        val loadedProfiles = prefs.loadWordSearchProfiles(s.wordSoloName)
        val savedActiveId = prefs.loadActiveWordSearchProfileId()
        val resolvedActive = loadedProfiles.firstOrNull { it.id == savedActiveId } ?: loadedProfiles.first()
        if (s.wordSoloName != resolvedActive.name || s.wordPlayer1Name != resolvedActive.name) {
            prefs.saveWordSearchNames(resolvedActive.name, resolvedActive.name, s.wordPlayer2Name)
        }
        val latestSettings = prefs.loadSettings()
        val initialPuzzle = WordSearchEngine.generatePuzzle(
            WordLanguage.BM,
            WordCategory.MIX,
            WordDifficulty.MEDIUM
        )
        _uiState.value = WordSearchUiState(
            screenPhase = WordSearchScreenPhase.SELECT_PROFILE,
            profiles = loadedProfiles,
            activeProfileId = resolvedActive.id,
            botDifficulty = BotDifficulty.fromCode(latestSettings.wordBotLevel),
            grid = initialPuzzle.grid,
            placedWords = initialPuzzle.placedWords,
            soloPlayerName = resolvedActive.name,
            player1Name = resolvedActive.name,
            player2Name = latestSettings.wordPlayer2Name
        )
    }

    fun openProfileSelector() {
        stopTimer()
        stopBotRace()
        _uiState.update { it.copy(screenPhase = WordSearchScreenPhase.SELECT_PROFILE) }
    }

    fun openProfileLobby() {
        stopTimer()
        stopBotRace()
        _uiState.update {
            it.copy(
                screenPhase = WordSearchScreenPhase.PROFILE_LOBBY,
                newlyUnlockedCount = 0
            )
        }
    }

    fun selectProfile(profileId: String) {
        val target = _uiState.value.profiles.firstOrNull { it.id == profileId } ?: return
        prefs.saveActiveWordSearchProfileId(target.id)
        val s = prefs.loadSettings()
        prefs.saveWordSearchNames(target.name, target.name, s.wordPlayer2Name)
        _uiState.update {
            it.copy(
                activeProfileId = target.id,
                soloPlayerName = target.name,
                player1Name = target.name,
                player2Name = s.wordPlayer2Name,
                screenPhase = WordSearchScreenPhase.PROFILE_LOBBY,
                newlyUnlockedCount = 0
            )
        }
    }

    fun createProfile(name: String, avatarId: Int, openLobbyImmediately: Boolean = true) {
        val cleanName = name.trim().ifEmpty { "Pemain ${_uiState.value.profiles.size + 1}" }
        val newProfile = WordSearchProfileData(
            id = "wordsearch_${System.currentTimeMillis()}",
            name = cleanName,
            avatarId = avatarId
        )
        val updatedList = _uiState.value.profiles + newProfile
        prefs.saveWordSearchProfiles(updatedList)
        prefs.saveActiveWordSearchProfileId(newProfile.id)
        val s = prefs.loadSettings()
        prefs.saveWordSearchNames(newProfile.name, newProfile.name, s.wordPlayer2Name)
        _uiState.update {
            it.copy(
                profiles = updatedList,
                activeProfileId = newProfile.id,
                soloPlayerName = newProfile.name,
                player1Name = newProfile.name,
                player2Name = s.wordPlayer2Name,
                screenPhase = if (openLobbyImmediately) WordSearchScreenPhase.PROFILE_LOBBY else it.screenPhase,
                newlyUnlockedCount = 0
            )
        }
    }

    fun updateProfile(profileId: String, name: String, avatarId: Int) {
        val cleanName = name.trim().ifEmpty { "Pemain Kata" }
        val updatedList = _uiState.value.profiles.map { p ->
            if (p.id == profileId) p.copy(name = cleanName, avatarId = avatarId) else p
        }
        prefs.saveWordSearchProfiles(updatedList)
        val isActive = _uiState.value.activeProfileId == profileId
        if (isActive) {
            val s = prefs.loadSettings()
            prefs.saveWordSearchNames(cleanName, cleanName, s.wordPlayer2Name)
        }
        _uiState.update { state ->
            state.copy(
                profiles = updatedList,
                soloPlayerName = if (isActive) cleanName else state.soloPlayerName,
                player1Name = if (isActive) cleanName else state.player1Name
            )
        }
    }

    fun deleteProfile(profileId: String) {
        val currentList = _uiState.value.profiles
        if (currentList.size <= 1) return
        val remaining = currentList.filterNot { it.id == profileId }
        prefs.saveWordSearchProfiles(remaining)
        val nextActive = if (_uiState.value.activeProfileId == profileId) {
            remaining.first()
        } else {
            remaining.firstOrNull { it.id == _uiState.value.activeProfileId } ?: remaining.first()
        }
        prefs.saveActiveWordSearchProfileId(nextActive.id)
        val s = prefs.loadSettings()
        prefs.saveWordSearchNames(nextActive.name, nextActive.name, s.wordPlayer2Name)
        _uiState.update {
            it.copy(
                profiles = remaining,
                activeProfileId = nextActive.id,
                soloPlayerName = nextActive.name,
                player1Name = nextActive.name,
                player2Name = s.wordPlayer2Name
            )
        }
    }

    fun claimAchievement(achievementId: String) {
        val active = _uiState.value.activeProfile
        val rec = active.achievements[achievementId] ?: return
        if (!rec.unlocked || rec.claimed) return

        val updatedAch = active.achievements.toMutableMap()
        updatedAch[achievementId] = WordSearchAchievementRecord(
            unlocked = true,
            claimed = true,
            claimedAt = System.currentTimeMillis()
        )
        val updatedProfile = active.copy(achievements = updatedAch)
        val updatedList = _uiState.value.profiles.map { if (it.id == active.id) updatedProfile else it }
        prefs.saveWordSearchProfiles(updatedList)
        val s = prefs.loadSettings()
        soundEngine.playWordFound(s.soundEnabled, s.vibrationEnabled)
        _uiState.update { it.copy(profiles = updatedList) }
    }

    fun startFreshMatchFromLobby() {
        val active = _uiState.value.activeProfile
        val s = prefs.loadSettings()
        prefs.saveWordSearchNames(active.name, active.name, s.wordPlayer2Name)
        _uiState.update {
            it.copy(
                soloPlayerName = active.name,
                player1Name = active.name,
                player2Name = s.wordPlayer2Name,
                screenPhase = WordSearchScreenPhase.PLAYING,
                newlyUnlockedCount = 0
            )
        }
        startNewGame()
    }

    fun resumeMatchFromLobby() {
        val state = _uiState.value
        if (!state.hasOngoingGame) {
            startFreshMatchFromLobby()
            return
        }
        val active = state.activeProfile
        val s = prefs.loadSettings()
        prefs.saveWordSearchNames(active.name, active.name, s.wordPlayer2Name)
        _uiState.update {
            it.copy(
                soloPlayerName = active.name,
                player1Name = active.name,
                player2Name = s.wordPlayer2Name,
                screenPhase = WordSearchScreenPhase.PLAYING,
                newlyUnlockedCount = 0
            )
        }
        startTimer()
        if (state.mode == WordGameMode.BOT && !state.isCompleted) {
            startBotRaceLoop()
        }
    }

    fun setLanguage(lang: WordLanguage) {
        if (_uiState.value.language == lang) return
        val isPlaying = _uiState.value.screenPhase == WordSearchScreenPhase.PLAYING
        _uiState.update { it.copy(language = lang) }
        if (isPlaying) {
            startNewGame()
        } else {
            resetInactiveBoard()
        }
    }

    fun setMode(mode: WordGameMode) {
        if (_uiState.value.mode == mode) return
        val isPlaying = _uiState.value.screenPhase == WordSearchScreenPhase.PLAYING
        _uiState.update { it.copy(mode = mode) }
        if (isPlaying) {
            startNewGame()
        } else {
            resetInactiveBoard()
        }
    }

    fun cycleBotDifficulty() {
        val next = when (_uiState.value.botDifficulty) {
            BotDifficulty.EASY -> BotDifficulty.MEDIUM
            BotDifficulty.MEDIUM -> BotDifficulty.HARD
            BotDifficulty.HARD -> BotDifficulty.EASY
        }
        prefs.saveWordBotLevel(next.code)
        _uiState.update { it.copy(botDifficulty = next) }
        val cur = _uiState.value
        if (cur.screenPhase == WordSearchScreenPhase.PLAYING && cur.mode == WordGameMode.BOT && !cur.isCompleted) {
            startBotRaceLoop()
        }
    }

    fun setDifficulty(difficulty: WordDifficulty) {
        if (_uiState.value.difficulty == difficulty) return
        val isPlaying = _uiState.value.screenPhase == WordSearchScreenPhase.PLAYING
        _uiState.update { it.copy(difficulty = difficulty) }
        if (isPlaying) {
            startNewGame()
        } else {
            resetInactiveBoard()
        }
    }

    fun setCategory(category: WordCategory) {
        if (_uiState.value.category == category) return
        val isPlaying = _uiState.value.screenPhase == WordSearchScreenPhase.PLAYING
        _uiState.update { it.copy(category = category) }
        if (isPlaying) {
            startNewGame()
        } else {
            resetInactiveBoard()
        }
    }

    fun savePlayerNames(solo: String, p1: String, p2: String) {
        val state = _uiState.value
        val activeName = when (state.mode) {
            WordGameMode.SOLO -> solo.trim().ifEmpty { state.activeProfile.name }
            WordGameMode.DUAL, WordGameMode.BOT -> p1.trim().ifEmpty { state.activeProfile.name }
        }
        prefs.saveWordSearchNames(activeName, activeName, p2)
        val activeId = state.activeProfileId
        val updatedProfiles = state.profiles.map { p ->
            if (p.id == activeId) p.copy(name = activeName) else p
        }
        prefs.saveWordSearchProfiles(updatedProfiles)
        val s = prefs.loadSettings()
        _uiState.update { cur ->
            val updatedStatus = if (!cur.isCompleted && cur.mode == WordGameMode.DUAL) {
                val turnName = if (cur.activePlayerIndex == 0) s.wordPlayer1Name else s.wordPlayer2Name
                if (cur.language == WordLanguage.BM) "Giliran: $turnName" else "Turn: $turnName"
            } else {
                cur.statusText
            }
            cur.copy(
                profiles = updatedProfiles,
                soloPlayerName = s.wordSoloName,
                player1Name = s.wordPlayer1Name,
                player2Name = s.wordPlayer2Name,
                statusText = updatedStatus
            )
        }
    }

    private fun resetInactiveBoard() {
        stopTimer()
        stopBotRace()
        _uiState.update {
            it.copy(
                grid = emptyList(),
                placedWords = emptyList(),
                foundWords = emptyList(),
                currentSelection = emptyList(),
                hintCell = null,
                activePlayerIndex = 0,
                player1Score = 0,
                player2Score = 0,
                elapsedSeconds = 0,
                hintsUsed = 0,
                isCompleted = false,
                newlyUnlockedCount = 0
            )
        }
    }

    fun startNewGame() {
        stopTimer()
        stopBotRace()
        val cur = _uiState.value
        val s = prefs.loadSettings()
        val activeName = cur.activeProfile.name
        val puzzle = WordSearchEngine.generatePuzzle(cur.language, cur.category, cur.difficulty)

        val initialStatus = when (cur.mode) {
            WordGameMode.SOLO -> if (cur.language == WordLanguage.BM) {
                "Sapu jari pada huruf untuk cari kata."
            } else {
                "Drag across letters to find words."
            }
            WordGameMode.DUAL -> if (cur.language == WordLanguage.BM) {
                "Giliran: $activeName"
            } else {
                "Turn: $activeName"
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
            soloPlayerName = activeName,
            player1Name = activeName,
            player2Name = s.wordPlayer2Name,
            activePlayerIndex = 0,
            player1Score = 0,
            player2Score = 0,
            elapsedSeconds = 0,
            hintsUsed = 0,
            isCompleted = false,
            statusText = initialStatus,
            newlyUnlockedCount = 0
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
            val (updatedProfiles, newlyUnlocked) = recordProfileMatchResult(
                state = state,
                p1Score = newP1Score,
                p2Score = newP2Score,
                totalWordCount = newFound.size
            )
            _uiState.update {
                it.copy(
                    profiles = updatedProfiles,
                    foundWords = newFound,
                    currentSelection = emptyList(),
                    hintCell = null,
                    player1Score = newP1Score,
                    player2Score = newP2Score,
                    isCompleted = true,
                    statusText = completeMsg,
                    newlyUnlockedCount = newlyUnlocked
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

    private fun recordProfileMatchResult(
        state: WordSearchUiState,
        p1Score: Int,
        p2Score: Int,
        totalWordCount: Int
    ): Pair<List<WordSearchProfileData>, Int> {
        val active = state.activeProfile
        val unlockedBefore = active.unlockedAchievementCount

        val playerWon = when (state.mode) {
            WordGameMode.SOLO -> true
            WordGameMode.DUAL, WordGameMode.BOT -> p1Score > p2Score
        }
        val playerLost = state.mode != WordGameMode.SOLO && p2Score > p1Score
        val isDraw = state.mode != WordGameMode.SOLO && p1Score == p2Score

        val newStreak = when {
            playerWon -> active.currentWinStreak + 1
            playerLost -> 0
            else -> active.currentWinStreak
        }
        val bestStreak = maxOf(active.bestWinStreak, newStreak)
        val wordsFoundByPlayer = if (state.mode == WordGameMode.SOLO) totalWordCount else p1Score

        val updatedBestTime = if (playerWon && state.elapsedSeconds > 0) {
            if (active.bestTimeSeconds <= 0) state.elapsedSeconds
            else minOf(active.bestTimeSeconds, state.elapsedSeconds)
        } else {
            active.bestTimeSeconds
        }

        val updatedCategories = if (playerWon) {
            active.categoriesClearedCodes + state.category.name
        } else {
            active.categoriesClearedCodes
        }

        val updatedStats = active.copy(
            wins = active.wins + if (playerWon) 1 else 0,
            losses = active.losses + if (playerLost) 1 else 0,
            draws = active.draws + if (isDraw) 1 else 0,
            soloClears = active.soloClears + if (state.mode == WordGameMode.SOLO) 1 else 0,
            noHintClears = active.noHintClears + if (playerWon && state.hintsUsed == 0) 1 else 0,
            fastClears = active.fastClears + if (playerWon && state.elapsedSeconds in 1..60) 1 else 0,
            currentWinStreak = newStreak,
            bestWinStreak = bestStreak,
            easyClears = active.easyClears + if (playerWon && state.difficulty == WordDifficulty.EASY) 1 else 0,
            mediumClears = active.mediumClears + if (playerWon && state.difficulty == WordDifficulty.MEDIUM) 1 else 0,
            hardClears = active.hardClears + if (playerWon && state.difficulty == WordDifficulty.HARD) 1 else 0,
            botEasyWins = active.botEasyWins + if (playerWon && state.mode == WordGameMode.BOT && state.botDifficulty == BotDifficulty.EASY) 1 else 0,
            botMediumWins = active.botMediumWins + if (playerWon && state.mode == WordGameMode.BOT && state.botDifficulty == BotDifficulty.MEDIUM) 1 else 0,
            botHardWins = active.botHardWins + if (playerWon && state.mode == WordGameMode.BOT && state.botDifficulty == BotDifficulty.HARD) 1 else 0,
            bmClears = active.bmClears + if (playerWon && state.language == WordLanguage.BM) 1 else 0,
            enClears = active.enClears + if (playerWon && state.language == WordLanguage.EN) 1 else 0,
            totalWordsFound = active.totalWordsFound + wordsFoundByPlayer,
            bestTimeSeconds = updatedBestTime,
            categoriesClearedCodes = updatedCategories
        )

        val evaluatedProfile = WordSearchProgression.evaluateAchievements(updatedStats)
        val newlyUnlocked = (evaluatedProfile.unlockedAchievementCount - unlockedBefore).coerceAtLeast(0)
        val updatedProfiles = state.profiles.map { if (it.id == active.id) evaluatedProfile else it }
        prefs.saveWordSearchProfiles(updatedProfiles)
        return updatedProfiles to newlyUnlocked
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
        stopTimer()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val cur = _uiState.value
                if (cur.isCompleted || cur.screenPhase != WordSearchScreenPhase.PLAYING) break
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
