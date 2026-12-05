package com.muzrc.caturmy.math

import android.app.Application
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.muzrc.caturmy.audio.ChessSoundEngine
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.GameTypes
import com.muzrc.caturmy.data.MatchRecord
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.launch

class MathViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = AppPreferences(application)
    private val soundEngine = ChessSoundEngine(application)

    private var timerJob: Job? = null
    private var transitionJob: Job? = null
    private var toastJob: Job? = null
    private var confettiJob: Job? = null

    private val _uiState = MutableStateFlow(MathUiState())
    val uiState: StateFlow<MathUiState> = _uiState.asStateFlow()

    private val cheerPhrases = listOf(
        "Hebat! 🌟",
        "Bijak Sangat! 🎉",
        "Tepat Sekali! ✨",
        "Luar Biasa! 🚀",
        "Terbaik! 👏",
        "Mantap! 🔥"
    )

    private val confettiColors = listOf(
        Color(0xFFFFD54F),
        Color(0xFF4FC3F7),
        Color(0xFF66BB6A),
        Color(0xFFFF7043),
        Color(0xFFEC407A),
        Color(0xFFBA68C8)
    )

    init {
        val loadedProfile = prefs.loadMathProfile()
        _uiState.update { it.copy(profile = loadedProfile) }
    }

    fun selectTab(tab: MathTab) {
        val cur = _uiState.value
        if (cur.phase == MathPhase.PLAYING && tab == MathTab.PROFILE) {
            stopActiveJobs()
            _uiState.update { it.copy(selectedTab = tab, phase = MathPhase.SETUP) }
        } else {
            _uiState.update { it.copy(selectedTab = tab) }
        }
    }

    fun setMode(mode: MathGameMode) {
        _uiState.update { it.copy(mode = mode) }
    }

    fun setOperation(op: MathOperation) {
        _uiState.update { it.copy(operation = op) }
    }

    fun setDifficulty(diff: MathDifficulty) {
        _uiState.update { it.copy(difficulty = diff) }
    }

    fun setRelaxedCount(count: Int) {
        _uiState.update { it.copy(relaxedQuestionCount = count.coerceIn(10, 30)) }
    }

    fun updatePlayerProfile(name: String, avatarId: Int) {
        val cleanName = name.trim().ifEmpty { "Adik Pintar" }
        val updated = _uiState.value.profile.copy(
            playerName = cleanName,
            avatarId = avatarId.coerceIn(0, MathAvatar.entries.lastIndex)
        )
        prefs.saveMathProfile(updated)
        _uiState.update { it.copy(profile = updated) }
    }

    fun backToSetup() {
        stopActiveJobs()
        _uiState.update {
            it.copy(
                phase = MathPhase.SETUP,
                selectedAnswer = null,
                lastAnswerCorrect = null,
                feedbackText = null,
                isLockedTransition = false
            )
        }
    }

    fun startGame() {
        stopActiveJobs()
        val cur = _uiState.value
        val firstQ = generateQuestion(cur.operation, cur.difficulty)
        _uiState.update {
            it.copy(
                selectedTab = MathTab.PLAY,
                phase = MathPhase.PLAYING,
                currentQuestion = firstQ,
                questionIndex = 1,
                correctCount = 0,
                wrongCount = 0,
                score = 0,
                currentStreak = 0,
                bestStreakThisRun = 0,
                timeLeftSec = 60,
                selectedAnswer = null,
                lastAnswerCorrect = null,
                feedbackText = null,
                isLockedTransition = false
            )
        }

        if (cur.mode == MathGameMode.TIMED_60) {
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    val s = _uiState.value
                    if (s.phase != MathPhase.PLAYING) break
                    val nextTime = (s.timeLeftSec - 1).coerceAtLeast(0)
                    _uiState.update { it.copy(timeLeftSec = nextTime) }
                    if (nextTime <= 0) {
                        finishRound()
                        break
                    }
                }
            }
        }
    }

    fun submitAnswer(choice: Int) {
        val cur = _uiState.value
        if (cur.phase != MathPhase.PLAYING || cur.isLockedTransition) return
        val q = cur.currentQuestion ?: return

        val settings = prefs.loadSettings()
        val sfx = settings.soundEnabled
        val vib = settings.vibrationEnabled

        val isCorrect = (choice == q.correctAnswer)
        var newScore = cur.score
        var newCorrect = cur.correctCount
        var newWrong = cur.wrongCount
        var newStreak = cur.currentStreak
        var newBestStreak = cur.bestStreakThisRun
        var profile = cur.profile
        val newlyUnlockedNames = mutableListOf<String>()

        if (isCorrect) {
            newCorrect++
            newStreak++
            if (newStreak > newBestStreak) newBestStreak = newStreak
            val comboBonus = if (newStreak >= 3) (newStreak - 2) * 5 else 0
            newScore += cur.difficulty.pointsPerCorrect + comboBonus

            soundEngine.playMathCorrect(newStreak, sfx, vib)
            triggerConfettiBurst(count = if (newStreak >= 5) 26 else 16)

            // Kemas kini jumlah jawapan betul terkumpul secara langsung
            val updatedTotal = profile.totalCorrectAllTime + 1
            val updatedBestStreak = maxOf(profile.bestStreakAllTime, newStreak)
            val updatedBestHard = if (cur.difficulty == MathDifficulty.HARD) {
                maxOf(profile.bestHardScore, newScore)
            } else profile.bestHardScore

            val achMap = profile.achievements.toMutableMap()
            fun tryUnlock(id: String) {
                val existing = achMap[id]
                if (existing == null || !existing.unlocked) {
                    achMap[id] = MathAchievementRecord(unlocked = true, claimed = false, claimedAt = 0L)
                    MathAchievementsCatalog.all.firstOrNull { it.id == id }?.let { def ->
                        newlyUnlockedNames.add(def.rankTitle ?: def.title)
                    }
                }
            }

            if (newStreak >= 5) tryUnlock("STREAK_5")
            if (newStreak >= 10) tryUnlock("STREAK_10")
            if (updatedTotal >= 100) tryUnlock("TOTAL_100")
            if (cur.difficulty == MathDifficulty.HARD && newScore >= 150) tryUnlock("HARD_GENIUS")
            if (cur.mode == MathGameMode.TIMED_60 && newCorrect >= 20) tryUnlock("BLITZ_20")

            // Semak semua 8 pangkat gelaran (300..10000)
            for (rank in MathAchievementsCatalog.rankList) {
                if (updatedTotal >= rank.targetCount) {
                    tryUnlock(rank.id)
                }
            }

            profile = profile.copy(
                totalCorrectAllTime = updatedTotal,
                bestStreakAllTime = updatedBestStreak,
                bestHardScore = updatedBestHard,
                achievements = achMap
            )
            prefs.saveMathProfile(profile)
        } else {
            newWrong++
            newStreak = 0
            soundEngine.playMathWrong(sfx, vib)
        }

        val feedback = if (isCorrect) {
            if (newStreak >= 3) "${cheerPhrases.random()} (Kombo ×$newStreak)" else cheerPhrases.random()
        } else {
            "Hampir! Jawapan tepat ialah ${q.correctAnswer}"
        }

        _uiState.update {
            it.copy(
                correctCount = newCorrect,
                wrongCount = newWrong,
                score = newScore,
                currentStreak = newStreak,
                bestStreakThisRun = newBestStreak,
                selectedAnswer = choice,
                lastAnswerCorrect = isCorrect,
                feedbackText = feedback,
                isLockedTransition = true,
                profile = profile
            )
        }

        if (newlyUnlockedNames.isNotEmpty()) {
            showUnlockToast("🏆 Pencapaian Terbuka: ${newlyUnlockedNames.first()}! Pergi tab Profil untuk Claim.")
        }

        val pauseMs = if (isCorrect) 420L else 900L
        transitionJob?.cancel()
        transitionJob = viewModelScope.launch {
            delay(pauseMs)
            val after = _uiState.value
            if (after.phase != MathPhase.PLAYING) return@launch

            if (after.mode == MathGameMode.RELAXED && after.questionIndex >= after.relaxedQuestionCount) {
                finishRound()
            } else {
                val nextQ = generateQuestion(after.operation, after.difficulty)
                _uiState.update {
                    it.copy(
                        currentQuestion = nextQ,
                        questionIndex = it.questionIndex + 1,
                        selectedAnswer = null,
                        lastAnswerCorrect = null,
                        feedbackText = null,
                        isLockedTransition = false
                    )
                }
            }
        }
    }

    private fun finishRound() {
        stopActiveJobs()
        val cur = _uiState.value
        val settings = prefs.loadSettings()
        soundEngine.playMathFinish(settings.soundEnabled, settings.vibrationEnabled)
        triggerConfettiBurst(count = 34)

        val totalAnswered = cur.correctCount + cur.wrongCount
        val accuracyPct = if (totalAnswered > 0) (cur.correctCount * 100) / totalAnswered else 0

        var profile = cur.profile
        val achMap = profile.achievements.toMutableMap()
        val newlyUnlocked = mutableListOf<String>()

        fun tryUnlock(id: String) {
            val existing = achMap[id]
            if (existing == null || !existing.unlocked) {
                achMap[id] = MathAchievementRecord(unlocked = true, claimed = false, claimedAt = 0L)
                MathAchievementsCatalog.all.firstOrNull { it.id == id }?.let { def ->
                    newlyUnlocked.add(def.rankTitle ?: def.title)
                }
            }
        }

        // Semak lencana tamat pusingan
        if (totalAnswered > 0) {
            tryUnlock("FIRST_GAME")
        }
        if (cur.mode == MathGameMode.RELAXED && cur.correctCount >= cur.relaxedQuestionCount && cur.wrongCount == 0) {
            tryUnlock("PERFECT_RELAXED")
        }
        if (cur.mode == MathGameMode.TIMED_60 && cur.correctCount >= 20) {
            tryUnlock("BLITZ_20")
        }
        if ((cur.operation == MathOperation.MUL || cur.operation == MathOperation.DIV) &&
            totalAnswered >= 10 && accuracyPct >= 90
        ) {
            tryUnlock("MULTIPLY_MASTER")
        }
        if (cur.difficulty == MathDifficulty.HARD && cur.score >= 150) {
            tryUnlock("HARD_GENIUS")
        }

        val updatedBestBlitz = if (cur.mode == MathGameMode.TIMED_60) {
            maxOf(profile.bestBlitzCorrect, cur.correctCount)
        } else profile.bestBlitzCorrect

        profile = profile.copy(
            totalGamesCompleted = profile.totalGamesCompleted + 1,
            bestBlitzCorrect = updatedBestBlitz,
            achievements = achMap
        )
        prefs.saveMathProfile(profile)

        // Simpan ke tab Sejarah RetroMY
        val modeLabel = if (cur.mode == MathGameMode.TIMED_60) "Lumba 60s" else "Santai ${cur.relaxedQuestionCount}"
        prefs.addMatchRecord(
            MatchRecord(
                id = System.currentTimeMillis(),
                gameType = GameTypes.MATH,
                whiteName = profile.playerName,
                blackName = "${cur.operation.label} • ${cur.difficulty.label}",
                resultText = "$modeLabel • Skor ${cur.score} ($accuracyPct% tepat, Kombo ×${cur.bestStreakThisRun})",
                totalMoves = cur.correctCount,
                timestamp = System.currentTimeMillis()
            )
        )

        _uiState.update {
            it.copy(
                phase = MathPhase.RESULT,
                isLockedTransition = false,
                profile = profile
            )
        }

        if (newlyUnlocked.isNotEmpty()) {
            showUnlockToast("🏆 Pencapaian Baharu: ${newlyUnlocked.first()}! Boleh Claim di tab Profil.")
        }
    }

    /**
     * Claim sekali sahaja untuk mana-mana achievement yang telah memenuhi syarat.
     * Simpan tarikh & masa tepat pencapaian di-claim.
     */
    fun claimAchievement(achievementId: String) {
        val cur = _uiState.value
        val currentRec = cur.profile.achievements[achievementId] ?: return
        if (!currentRec.unlocked || currentRec.claimed) return // Sekali claim saja!

        val settings = prefs.loadSettings()
        soundEngine.playMathClaim(settings.soundEnabled, settings.vibrationEnabled)
        triggerConfettiBurst(count = 36)

        val now = System.currentTimeMillis()
        val updatedMap = cur.profile.achievements.toMutableMap()
        updatedMap[achievementId] = currentRec.copy(claimed = true, claimedAt = now)

        val updatedProfile = cur.profile.copy(achievements = updatedMap)
        prefs.saveMathProfile(updatedProfile)

        val def = MathAchievementsCatalog.all.firstOrNull { it.id == achievementId }
        val msg = if (def?.rankTitle != null) {
            "🎉 Gelaran '${def.rankTitle}' berjaya di-Claim!"
        } else {
            "🎉 Lencana '${def?.title ?: ""}' berjaya di-Claim!"
        }

        _uiState.update { it.copy(profile = updatedProfile) }
        showUnlockToast(msg)
    }

    private fun showUnlockToast(message: String) {
        toastJob?.cancel()
        _uiState.update { it.copy(unlockedToast = message) }
        toastJob = viewModelScope.launch {
            delay(3200L)
            _uiState.update { it.copy(unlockedToast = null) }
        }
    }

    private fun triggerConfettiBurst(count: Int) {
        val burst = List(count) {
            val angle = Random.nextDouble(0.0, 2.0 * PI)
            val speed = Random.nextFloat() * 0.65f + 0.25f
            val life = Random.nextFloat() * 0.55f + 0.55f
            MathConfetti(
                x = 0.5f + Random.nextFloat() * 0.24f - 0.12f,
                y = 0.35f + Random.nextFloat() * 0.12f - 0.06f,
                vx = (cos(angle) * speed).toFloat(),
                vy = (sin(angle) * speed - 0.35f).toFloat(),
                color = confettiColors.random(),
                size = Random.nextFloat() * 10f + 7f,
                life = life,
                maxLife = life
            )
        }
        _uiState.update { it.copy(confetti = it.confetti + burst) }

        if (confettiJob?.isActive == true) return
        confettiJob = viewModelScope.launch {
            val dt = 0.025f
            while (_uiState.value.confetti.isNotEmpty()) {
                delay(25L)
                _uiState.update { state ->
                    val next = state.confetti.mapNotNull { c ->
                        val nl = c.life - dt
                        if (nl <= 0f) null else c.copy(
                            x = c.x + c.vx * dt,
                            y = c.y + c.vy * dt,
                            vy = c.vy + 1.45f * dt,
                            life = nl
                        )
                    }
                    state.copy(confetti = next)
                }
            }
        }
    }

    private fun stopActiveJobs() {
        timerJob?.cancel()
        transitionJob?.cancel()
    }

    // =========================================================================
    // PENJANA SOALAN AUTOMATIK (TIADA HAD & PILIHAN JAWAPAN PINTAR)
    // =========================================================================
    private fun generateQuestion(selectedOp: MathOperation, difficulty: MathDifficulty): MathQuestion {
        val actualOp = if (selectedOp == MathOperation.MIX) {
            listOf(MathOperation.ADD, MathOperation.SUB, MathOperation.MUL, MathOperation.DIV).random()
        } else {
            selectedOp
        }

        val (a, b, ans) = when (actualOp) {
            MathOperation.ADD -> {
                val range = when (difficulty) {
                    MathDifficulty.EASY -> 1..15
                    MathDifficulty.MEDIUM -> 12..65
                    MathDifficulty.HARD -> 45..250
                }
                val x = range.random()
                val y = range.random()
                Triple(x, y, x + y)
            }
            MathOperation.SUB -> {
                val range = when (difficulty) {
                    MathDifficulty.EASY -> 2..20
                    MathDifficulty.MEDIUM -> 15..80
                    MathDifficulty.HARD -> 60..280
                }
                val x = range.random()
                val y = range.random()
                val big = maxOf(x, y)
                val small = minOf(x, y)
                Triple(big, small, big - small)
            }
            MathOperation.MUL -> {
                val (r1, r2) = when (difficulty) {
                    MathDifficulty.EASY -> (2..9) to (2..9)
                    MathDifficulty.MEDIUM -> (3..12) to (4..12)
                    MathDifficulty.HARD -> (7..19) to (6..15)
                }
                val x = r1.random()
                val y = r2.random()
                Triple(x, y, x * y)
            }
            MathOperation.DIV -> {
                // Sentiasa hasil bahagi nombor bulat tepat (tiada baki / perpuluhan!)
                val (divRange, quotRange) = when (difficulty) {
                    MathDifficulty.EASY -> (2..9) to (2..9)
                    MathDifficulty.MEDIUM -> (3..12) to (3..12)
                    MathDifficulty.HARD -> (5..15) to (6..18)
                }
                val divisor = divRange.random()
                val quotient = quotRange.random()
                val dividend = divisor * quotient
                Triple(dividend, divisor, quotient)
            }
            MathOperation.MIX -> Triple(1, 1, 2)
        }

        val text = "$a ${actualOp.symbol} $b = ?"
        val choices = generateSmartChoices(ans, actualOp, b)
        return MathQuestion(text = text, correctAnswer = ans, choices = choices, operation = actualOp)
    }

    private fun generateSmartChoices(correct: Int, op: MathOperation, operandB: Int): List<Int> {
        val set = linkedSetOf(correct)
        val candidates = mutableListOf<Int>()

        if (op == MathOperation.MUL) {
            candidates.addAll(listOf(correct + operandB, correct - operandB, correct + 1, correct - 1, correct + 2, correct - 2, correct + 10, correct - 10))
        } else {
            candidates.addAll(listOf(correct + 1, correct - 1, correct + 2, correct - 2, correct + 3, correct - 3, correct + 5, correct - 5, correct + 10, correct - 10))
        }
        candidates.shuffle()

        for (cand in candidates) {
            if (set.size >= 4) break
            if (cand >= 0 && cand != correct) {
                set.add(cand)
            }
        }
        var fallback = 1
        while (set.size < 4) {
            val v = correct + fallback
            if (v >= 0) set.add(v)
            fallback++
        }
        return set.toList().shuffled()
    }

    override fun onCleared() {
        super.onCleared()
        stopActiveJobs()
        toastJob?.cancel()
        confettiJob?.cancel()
    }
}
