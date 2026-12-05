package com.muzrc.caturmy.math

import androidx.compose.ui.graphics.Color

enum class MathTab {
    PLAY,
    PROFILE
}

enum class MathGameMode(val code: String, val label: String, val desc: String) {
    TIMED_60("TIMED_60", "Lumba Masa 60s", "Jawab sebanyak mungkin dalam 60 saat!"),
    RELAXED("RELAXED", "Santai", "Tiada had masa, pilih 10 / 20 / 30 soalan")
}

enum class MathOperation(val code: String, val symbol: String, val label: String, val color: Color) {
    ADD("ADD", "+", "Tambah", Color(0xFF29B6F6)),
    SUB("SUB", "-", "Tolak", Color(0xFFEF5350)),
    MUL("MUL", "×", "Darab", Color(0xFF66BB6A)),
    DIV("DIV", "÷", "Bahagi", Color(0xFFAB47BC)),
    MIX("MIX", "±×÷", "Campur", Color(0xFFFFA726));

    companion object {
        fun fromCode(code: String?): MathOperation = entries.firstOrNull { it.code == code } ?: MIX
    }
}

enum class MathDifficulty(val code: String, val label: String, val pointsPerCorrect: Int, val color: Color) {
    EASY("EASY", "Senang", 10, Color(0xFF4CAF50)),
    MEDIUM("MEDIUM", "Sederhana", 20, Color(0xFFFF9800)),
    HARD("HARD", "Susah", 30, Color(0xFFF44336));

    companion object {
        fun fromCode(code: String?): MathDifficulty = entries.firstOrNull { it.code == code } ?: EASY
    }
}

enum class MathAvatar(val id: Int, val label: String, val emoji: String, val bgColor: Color, val ringColor: Color) {
    LION(0, "Singa", "🦁", Color(0xFFFFB300), Color(0xFFFFE082)),
    ROCKET(1, "Roket", "🚀", Color(0xFF1E88E5), Color(0xFF81D4FA)),
    CAT(2, "Kucing", "🐱", Color(0xFFEC407A), Color(0xFFF8BBD0)),
    OWL(3, "Burung Hantu", "🦉", Color(0xFF7E57C2), Color(0xFFD1C4E9)),
    DINO(4, "Dino", "🦖", Color(0xFF43A047), Color(0xFFA5D6A7)),
    ROBOT(5, "Robot", "🤖", Color(0xFF00ACC1), Color(0xFF80DEEA)),
    UNICORN(6, "Unicorn", "🦄", Color(0xFFAB47BC), Color(0xFFE1BEE7)),
    STAR(7, "Bintang", "⭐", Color(0xFFFF7043), Color(0xFFFFCCBC));

    companion object {
        fun fromId(id: Int): MathAvatar = entries.firstOrNull { it.id == id } ?: LION
    }
}

data class MathQuestion(
    val text: String,
    val correctAnswer: Int,
    val choices: List<Int>,
    val operation: MathOperation
)

enum class MathAchievementCategory {
    RANK,
    CHALLENGE
}

data class MathAchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val rankTitle: String? = null, // Gelaran rasmi jika kategori RANK
    val targetCount: Int = 1,
    val category: MathAchievementCategory,
    val badgeColor: Color
)

object MathAchievementsCatalog {
    val all: List<MathAchievementDef> = listOf(
        // 8 Rank Gelaran (Jumlah Jawapan Betul Terkumpul)
        MathAchievementDef(
            id = "RANK_300",
            title = "Pangkat 300 • Perantis Kira",
            description = "Kumpul 300 jawapan betul terkumpul",
            rankTitle = "Perantis Kira",
            targetCount = 300,
            category = MathAchievementCategory.RANK,
            badgeColor = Color(0xFF4FC3F7)
        ),
        MathAchievementDef(
            id = "RANK_500",
            title = "Pangkat 500 • Pengira Pantas",
            description = "Kumpul 500 jawapan betul terkumpul",
            rankTitle = "Pengira Pantas",
            targetCount = 500,
            category = MathAchievementCategory.RANK,
            badgeColor = Color(0xFF66BB6A)
        ),
        MathAchievementDef(
            id = "RANK_850",
            title = "Pangkat 850 • Cendekia Muda",
            description = "Kumpul 850 jawapan betul terkumpul",
            rankTitle = "Cendekia Muda",
            targetCount = 850,
            category = MathAchievementCategory.RANK,
            badgeColor = Color(0xFF26C6DA)
        ),
        MathAchievementDef(
            id = "RANK_1000",
            title = "Pangkat 1,000 • Pakar Nombor",
            description = "Kumpul 1,000 jawapan betul terkumpul",
            rankTitle = "Pakar Nombor",
            targetCount = 1000,
            category = MathAchievementCategory.RANK,
            badgeColor = Color(0xFFFFCA28)
        ),
        MathAchievementDef(
            id = "RANK_2500",
            title = "Pangkat 2,500 • Pendekar Sifir",
            description = "Kumpul 2,500 jawapan betul terkumpul",
            rankTitle = "Pendekar Sifir",
            targetCount = 2500,
            category = MathAchievementCategory.RANK,
            badgeColor = Color(0xFFFF7043)
        ),
        MathAchievementDef(
            id = "RANK_5000",
            title = "Pangkat 5,000 • Sarjana Matematik",
            description = "Kumpul 5,000 jawapan betul terkumpul",
            rankTitle = "Sarjana Matematik",
            targetCount = 5000,
            category = MathAchievementCategory.RANK,
            badgeColor = Color(0xFFAB47BC)
        ),
        MathAchievementDef(
            id = "RANK_7500",
            title = "Pangkat 7,500 • Mahaguru Logik",
            description = "Kumpul 7,500 jawapan betul terkumpul",
            rankTitle = "Mahaguru Logik",
            targetCount = 7500,
            category = MathAchievementCategory.RANK,
            badgeColor = Color(0xFFEC407A)
        ),
        MathAchievementDef(
            id = "RANK_10000",
            title = "Pangkat 10,000 • Legenda Matematik",
            description = "Kumpul 10,000 jawapan betul terkumpul",
            rankTitle = "Legenda Matematik",
            targetCount = 10000,
            category = MathAchievementCategory.RANK,
            badgeColor = Color(0xFFFFD54F)
        ),
        // 8 Lencana Cabaran Khas
        MathAchievementDef(
            id = "FIRST_GAME",
            title = "Langkah Pertama",
            description = "Tamatkan pusingan pertama Cabaran Matematik",
            targetCount = 1,
            category = MathAchievementCategory.CHALLENGE,
            badgeColor = Color(0xFF81C784)
        ),
        MathAchievementDef(
            id = "PERFECT_RELAXED",
            title = "Tepat 100%",
            description = "Habiskan Mod Santai (10/20/30 soalan) tanpa salah",
            targetCount = 1,
            category = MathAchievementCategory.CHALLENGE,
            badgeColor = Color(0xFF4DD0E1)
        ),
        MathAchievementDef(
            id = "STREAK_5",
            title = "Kombo Panas",
            description = "Jawab 5 soalan betul berturut-turut",
            targetCount = 5,
            category = MathAchievementCategory.CHALLENGE,
            badgeColor = Color(0xFFFFB74D)
        ),
        MathAchievementDef(
            id = "STREAK_10",
            title = "Raja Kombo",
            description = "Jawab 10 soalan betul berturut-turut",
            targetCount = 10,
            category = MathAchievementCategory.CHALLENGE,
            badgeColor = Color(0xFFFF7043)
        ),
        MathAchievementDef(
            id = "BLITZ_20",
            title = "Kilat 60 Saat",
            description = "Capai 20+ jawapan betul dalam Mod Lumba Masa",
            targetCount = 20,
            category = MathAchievementCategory.CHALLENGE,
            badgeColor = Color(0xFF64B5F6)
        ),
        MathAchievementDef(
            id = "MULTIPLY_MASTER",
            title = "Pakar Sifir",
            description = "Tamat pusingan Darab (×) atau Bahagi (÷) dengan ketepatan 90%+",
            targetCount = 1,
            category = MathAchievementCategory.CHALLENGE,
            badgeColor = Color(0xFFBA68C8)
        ),
        MathAchievementDef(
            id = "HARD_GENIUS",
            title = "Otak Geliga",
            description = "Capai skor 150+ mata pada tahap Susah",
            targetCount = 150,
            category = MathAchievementCategory.CHALLENGE,
            badgeColor = Color(0xFFE57373)
        ),
        MathAchievementDef(
            id = "TOTAL_100",
            title = "Pemburu 100",
            description = "Kumpul 100 jawapan betul terkumpul sepanjang masa",
            targetCount = 100,
            category = MathAchievementCategory.CHALLENGE,
            badgeColor = Color(0xFFFFD54F)
        )
    )

    val rankList: List<MathAchievementDef> = all.filter { it.category == MathAchievementCategory.RANK }
}

data class MathAchievementRecord(
    val unlocked: Boolean = false,
    val claimed: Boolean = false,
    val claimedAt: Long = 0L
)

data class MathProfileData(
    val playerName: String = "Adik Pintar",
    val avatarId: Int = 0,
    val totalCorrectAllTime: Int = 0,
    val totalGamesCompleted: Int = 0,
    val bestStreakAllTime: Int = 0,
    val bestBlitzCorrect: Int = 0,
    val bestHardScore: Int = 0,
    val achievements: Map<String, MathAchievementRecord> = emptyMap()
) {
    fun currentClaimedRankTitle(): String {
        val claimedRank = MathAchievementsCatalog.rankList
            .lastOrNull { achievements[it.id]?.claimed == true }
        return claimedRank?.rankTitle ?: "Pelajar Baharu"
    }

    fun unclaimedCount(): Int {
        return MathAchievementsCatalog.all.count { def ->
            val rec = achievements[def.id]
            rec != null && rec.unlocked && !rec.claimed
        }
    }

    fun claimedCount(): Int {
        return MathAchievementsCatalog.all.count { def ->
            achievements[def.id]?.claimed == true
        }
    }
}

enum class MathPhase {
    SETUP,
    PLAYING,
    RESULT
}

data class MathConfetti(
    val x: Float, // 0..1 relative width
    val y: Float, // 0..1 relative height
    val vx: Float,
    val vy: Float,
    val color: Color,
    val size: Float,
    val life: Float,
    val maxLife: Float
)

data class MathUiState(
    val selectedTab: MathTab = MathTab.PLAY,
    val phase: MathPhase = MathPhase.SETUP,
    val mode: MathGameMode = MathGameMode.TIMED_60,
    val operation: MathOperation = MathOperation.MIX,
    val difficulty: MathDifficulty = MathDifficulty.EASY,
    val relaxedQuestionCount: Int = 10, // 10, 20, atau 30
    val currentQuestion: MathQuestion? = null,
    val questionIndex: Int = 0, // 1-based semasa bermain
    val correctCount: Int = 0,
    val wrongCount: Int = 0,
    val score: Int = 0,
    val currentStreak: Int = 0,
    val bestStreakThisRun: Int = 0,
    val timeLeftSec: Int = 60,
    val selectedAnswer: Int? = null,
    val lastAnswerCorrect: Boolean? = null,
    val feedbackText: String? = null,
    val isLockedTransition: Boolean = false,
    val unlockedToast: String? = null,
    val confetti: List<MathConfetti> = emptyList(),
    val profile: MathProfileData = MathProfileData()
)
