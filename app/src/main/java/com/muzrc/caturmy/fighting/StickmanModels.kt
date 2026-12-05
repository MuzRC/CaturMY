package com.muzrc.caturmy.fighting

import androidx.compose.ui.graphics.Color
import com.muzrc.caturmy.bot.BotDifficulty

enum class StickmanScreenMode {
    MENU,
    PROFILE,
    PLAYING
}

enum class ArenaTheme(val code: String, val label: String) {
    DOJO("DOJO", "Senja Dojo"),
    CYBER("CYBER", "Cyber Neon"),
    MOUNTAIN("MOUNTAIN", "Puncak Gunung");

    companion object {
        fun fromCode(code: String?): ArenaTheme = entries.firstOrNull { it.code == code } ?: DOJO
    }
}

enum class StickmanAvatar(val id: Int, val label: String, val emoji: String, val bgColor: Color, val ringColor: Color) {
    NINJA(0, "Ninja", "🥷", Color(0xFF00838F), Color(0xFF00E5FF)),
    DRAGON(1, "Naga", "🐉", Color(0xFFC62828), Color(0xFFFF8A80)),
    TIGER(2, "Harimau", "🐯", Color(0xFFEF6C00), Color(0xFFFFD54F)),
    WOLF(3, "Serigala", "🐺", Color(0xFF37474F), Color(0xFFB0BEC5)),
    SAMURAI(4, "Samurai", "⚔️", Color(0xFF6A1B9A), Color(0xFFCE93D8)),
    LIGHTNING(5, "Kilat", "⚡", Color(0xFFF9A825), Color(0xFFFFF59D)),
    EAGLE(6, "Helang", "🦅", Color(0xFF1565C0), Color(0xFF90CAF9)),
    FIRE(7, "Api", "🔥", Color(0xFFD84315), Color(0xFFFFAB91));

    companion object {
        fun fromId(id: Int): StickmanAvatar = entries.firstOrNull { it.id == id } ?: NINJA
    }
}

enum class StickmanAchievementCategory {
    RANK,
    COMBAT
}

data class StickmanAchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val rankTitle: String? = null,
    val targetCount: Int = 1,
    val category: StickmanAchievementCategory,
    val badgeColor: Color
)

object StickmanAchievementsCatalog {
    val all: List<StickmanAchievementDef> = listOf(
        // 6 Pangkat & Gelaran (Jumlah Kemenangan Perlawanan)
        StickmanAchievementDef(
            id = "RANK_1",
            title = "1 Menang • Pelatih Dojo",
            description = "Capai 1 kemenangan perlawanan penuh",
            rankTitle = "Pelatih Dojo",
            targetCount = 1,
            category = StickmanAchievementCategory.RANK,
            badgeColor = Color(0xFF4FC3F7)
        ),
        StickmanAchievementDef(
            id = "RANK_5",
            title = "5 Menang • Pejuang Muda",
            description = "Capai 5 kemenangan perlawanan penuh",
            rankTitle = "Pejuang Muda",
            targetCount = 5,
            category = StickmanAchievementCategory.RANK,
            badgeColor = Color(0xFF66BB6A)
        ),
        StickmanAchievementDef(
            id = "RANK_15",
            title = "15 Menang • Pendekar Bayang",
            description = "Capai 15 kemenangan perlawanan penuh",
            rankTitle = "Pendekar Bayang",
            targetCount = 15,
            category = StickmanAchievementCategory.RANK,
            badgeColor = Color(0xFF26C6DA)
        ),
        StickmanAchievementDef(
            id = "RANK_30",
            title = "30 Menang • Juara Gelanggang",
            description = "Capai 30 kemenangan perlawanan penuh",
            rankTitle = "Juara Gelanggang",
            targetCount = 30,
            category = StickmanAchievementCategory.RANK,
            badgeColor = Color(0xFFFFCA28)
        ),
        StickmanAchievementDef(
            id = "RANK_50",
            title = "50 Menang • Master Laga Lidi",
            description = "Capai 50 kemenangan perlawanan penuh",
            rankTitle = "Master Laga Lidi",
            targetCount = 50,
            category = StickmanAchievementCategory.RANK,
            badgeColor = Color(0xFFFF7043)
        ),
        StickmanAchievementDef(
            id = "RANK_100",
            title = "100 Menang • Legenda Abadi",
            description = "Capai 100 kemenangan perlawanan penuh",
            rankTitle = "Legenda Abadi",
            targetCount = 100,
            category = StickmanAchievementCategory.RANK,
            badgeColor = Color(0xFFFFD54F)
        ),
        // 8 Lencana Cabaran Kombat
        StickmanAchievementDef(
            id = "FIRST_WIN",
            title = "Langkah Pertama",
            description = "Menang perlawanan (Best of 3) pertama anda",
            targetCount = 1,
            category = StickmanAchievementCategory.COMBAT,
            badgeColor = Color(0xFF81C784)
        ),
        StickmanAchievementDef(
            id = "FLAWLESS_ROUND",
            title = "Kemenangan Bersih (Flawless)",
            description = "Menang 1 pusingan dengan nyawa kekal 100%",
            targetCount = 1,
            category = StickmanAchievementCategory.COMBAT,
            badgeColor = Color(0xFF00E5FF)
        ),
        StickmanAchievementDef(
            id = "BEAT_HARD_BOT",
            title = "Penakluk Bot Susah",
            description = "Kalahkan Bot tahap Susah dalam 1 perlawanan penuh",
            targetCount = 1,
            category = StickmanAchievementCategory.COMBAT,
            badgeColor = Color(0xFFFF5252)
        ),
        StickmanAchievementDef(
            id = "ALL_3_ARENAS",
            title = "Penjelajah 3 Arena",
            description = "Menang di Senja Dojo, Cyber Neon & Puncak Gunung",
            targetCount = 3,
            category = StickmanAchievementCategory.COMBAT,
            badgeColor = Color(0xFFBA68C8)
        ),
        StickmanAchievementDef(
            id = "SPECIAL_KO",
            title = "Kuasa Pemusnah ⚡",
            description = "Tumbangkan lawan (K.O.) menggunakan Bebola Kuasa Khas",
            targetCount = 1,
            category = StickmanAchievementCategory.COMBAT,
            badgeColor = Color(0xFFFFD54F)
        ),
        StickmanAchievementDef(
            id = "IRON_WALL",
            title = "Tembok Besi",
            description = "Berjaya tepis (block) 5 serangan dalam 1 perlawanan",
            targetCount = 5,
            category = StickmanAchievementCategory.COMBAT,
            badgeColor = Color(0xFFB0BEC5)
        ),
        StickmanAchievementDef(
            id = "WIN_STREAK_3",
            title = "Rentak Juara",
            description = "Menang 3 perlawanan berturut-turut tanpa kalah",
            targetCount = 3,
            category = StickmanAchievementCategory.COMBAT,
            badgeColor = Color(0xFFFF9800)
        ),
        StickmanAchievementDef(
            id = "TOTAL_HITS_100",
            title = "Tangan Kilat",
            description = "Kumpul 100 pukulan (hits) terkumpul sepanjang bermain",
            targetCount = 100,
            category = StickmanAchievementCategory.COMBAT,
            badgeColor = Color(0xFF64B5F6)
        )
    )

    val rankList: List<StickmanAchievementDef> = all.filter { it.category == StickmanAchievementCategory.RANK }
}

data class StickmanAchievementRecord(
    val unlocked: Boolean = false,
    val claimed: Boolean = false,
    val claimedAt: Long = 0L
)

data class StickmanProfileData(
    val id: String = "default_p1",
    val name: String = "Pejuang Biru",
    val avatarId: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val totalHits: Int = 0,
    val bestBlocksInMatch: Int = 0,
    val arenasWonCodes: Set<String> = emptySet(),
    val achievements: Map<String, StickmanAchievementRecord> = emptyMap()
) {
    fun currentClaimedRankTitle(): String {
        val claimedRank = StickmanAchievementsCatalog.rankList
            .lastOrNull { achievements[it.id]?.claimed == true }
        return claimedRank?.rankTitle ?: "Pejuang Baharu"
    }

    fun unclaimedCount(): Int {
        return StickmanAchievementsCatalog.all.count { def ->
            val rec = achievements[def.id]
            rec != null && rec.unlocked && !rec.claimed
        }
    }

    fun claimedCount(): Int {
        return StickmanAchievementsCatalog.all.count { def ->
            achievements[def.id]?.claimed == true
        }
    }
}

enum class FighterAction {
    IDLE,
    WALK,
    JUMP,
    PUNCH,
    KICK,
    BLOCK,
    SPECIAL,
    HURT,
    KO
}

data class FighterInput(
    val left: Boolean = false,
    val right: Boolean = false,
    val jump: Boolean = false,
    val punch: Boolean = false,
    val kick: Boolean = false,
    val block: Boolean = false,
    val special: Boolean = false
)

data class FighterPose(
    val torsoLean: Float = 8f,
    val hipDrop: Float = 0.04f,
    val frontUpperArm: Float = 42f,
    val frontForearm: Float = 112f,
    val backUpperArm: Float = -24f,
    val backForearm: Float = 72f,
    val frontThigh: Float = 26f,
    val frontShin: Float = -18f,
    val backThigh: Float = -26f,
    val backShin: Float = -16f,
    val headTilt: Float = 4f
)

data class FighterState(
    val id: Int,
    val x: Float,
    val y: Float,
    val vx: Float = 0f,
    val vy: Float = 0f,
    val facing: Int = 1,
    val hp: Int = 100,
    val energy: Float = 25f,
    val action: FighterAction = FighterAction.IDLE,
    val actionTimer: Float = 0f,
    val actionDuration: Float = 0f,
    val hasHitThisAction: Boolean = false,
    val walkPhase: Float = 0f,
    val idlePhase: Float = 0f,
    val hurtFlash: Float = 0f,
    val slashAlpha: Float = 0f,
    val slashIsKick: Boolean = false,
    val pose: FighterPose = FighterPose(),
    val color: Color
)

data class EnergyOrb(
    val id: Long,
    val ownerId: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val color: Color,
    val life: Float = 2.2f
)

data class HitSpark(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val radius: Float,
    val life: Float,
    val maxLife: Float,
    val isDust: Boolean = false
)

data class StickmanUiState(
    val screenMode: StickmanScreenMode = StickmanScreenMode.MENU,
    val p1: FighterState = FighterState(id = 1, x = 250f, y = 0f, facing = 1, color = Color(0xFF00E5FF)),
    val p2: FighterState = FighterState(id = 2, x = 750f, y = 0f, facing = -1, color = Color(0xFFFF3D57)),
    val orbs: List<EnergyOrb> = emptyList(),
    val sparks: List<HitSpark> = emptyList(),
    val p1Name: String = "Pejuang Biru",
    val profiles: List<StickmanProfileData> = listOf(StickmanProfileData()),
    val activeProfileId: String = "default_p1",
    val achievementToast: String? = null,
    val botDifficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val arenaTheme: ArenaTheme = ArenaTheme.DOJO,
    val roundNumber: Int = 1,
    val p1RoundsWon: Int = 0,
    val p2RoundsWon: Int = 0,
    val totalHitsLanded: Int = 0,
    val screenShake: Float = 0f,
    val timeSec: Float = 0f,
    val bannerText: String? = "PUSINGAN 1 • LAWAN!",
    val bannerTimer: Float = 1.4f,
    val isRoundOver: Boolean = false,
    val isMatchOver: Boolean = false,
    val matchWinnerId: Int? = null
) {
    val activeProfile: StickmanProfileData
        get() = profiles.firstOrNull { it.id == activeProfileId } ?: profiles.firstOrNull() ?: StickmanProfileData()
}
