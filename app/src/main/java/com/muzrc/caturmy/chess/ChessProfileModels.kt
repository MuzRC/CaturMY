package com.muzrc.caturmy.chess

enum class ChessScreenPhase {
    SELECT_PROFILE,
    PROFILE_LOBBY,
    PLAYING
}

enum class ChessAvatar(
    val id: Int,
    val label: String,
    val subtitle: String,
    val pieceType: PieceType,
    val pieceColor: PieceColor,
    val accentHex: Long
) {
    KING_OBSIDIAN(0, "Raja Obsidian", "Pemimpin Papan", PieceType.KING, PieceColor.WHITE, 0xFFF5F7FA),
    QUEEN_ROYAL(1, "Ratu Mahkota", "Kuasa Penuh", PieceType.QUEEN, PieceColor.WHITE, 0xFFFFD54F),
    KNIGHT_SILVER(2, "Kesatria Perak", "Serangan Pantas", PieceType.KNIGHT, PieceColor.BLACK, 0xFFB0BEC5),
    ROOK_FORTRESS(3, "Benteng Besi", "Pertahanan Kebal", PieceType.ROOK, PieceColor.WHITE, 0xFF90CAF9),
    BISHOP_TACTIC(4, "Gajah Strategi", "Taktik Tajam", PieceType.BISHOP, PieceColor.BLACK, 0xFFCE93D8),
    PAWN_RISING(5, "Bidak Juara", "Semangat Juang", PieceType.PAWN, PieceColor.WHITE, 0xFFA5D6A7);

    companion object {
        fun fromId(id: Int): ChessAvatar = entries.firstOrNull { it.id == id } ?: KING_OBSIDIAN
    }
}

enum class ChessRank(
    val title: String,
    val minPoints: Int,
    val accentHex: Long
) {
    PEMULA("Pemula", 0, 0xFFB0BEC5),
    PERANTIS("Perantis", 4, 0xFF90CAF9),
    TAKTIKAL("Taktikal", 10, 0xFF80CBC4),
    JAGUH("Jaguh Kelab", 20, 0xFFFFD54F),
    MASTER("Master Catur", 36, 0xFFFFAB40),
    GRANDMASTER("Grandmaster", 60, 0xFFE1F5FE)
}

data class ChessMedalDef(
    val id: String,
    val title: String,
    val tierLabel: String,
    val requirementText: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val pieceIcon: PieceType,
    val isUnlocked: (ChessProfileData) -> Boolean
)

data class ChessAchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardPoints: Int,
    val progress: (ChessProfileData) -> Int
)

data class ChessAchievementRecord(
    val unlocked: Boolean = false,
    val claimed: Boolean = false,
    val claimedAt: Long = 0L
)

data class ChessProfileData(
    val id: String,
    val name: String,
    val avatarId: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val checkmateWins: Int = 0,
    val fastCheckmateWins: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val botEasyWins: Int = 0,
    val botMediumWins: Int = 0,
    val botHardWins: Int = 0,
    val castlesPerformed: Int = 0,
    val promotionsPerformed: Int = 0,
    val totalCaptures: Int = 0,
    val queenPreservedWins: Int = 0,
    val achievements: Map<String, ChessAchievementRecord> = emptyMap()
) {
    val totalMatches: Int get() = wins + losses + draws

    val winRatePercent: Int
        get() = if (totalMatches <= 0) 0 else ((wins * 100f) / totalMatches).toInt().coerceIn(0, 100)

    val claimedAchievementCount: Int
        get() = ChessProgression.achievements.count { achievements[it.id]?.claimed == true }

    val unlockedAchievementCount: Int
        get() = ChessProgression.achievements.count { achievements[it.id]?.unlocked == true }

    val unclaimedAchievementCount: Int
        get() = ChessProgression.achievements.count {
            val rec = achievements[it.id]
            rec != null && rec.unlocked && !rec.claimed
        }

    val rankPoints: Int
        get() = (wins * 2) + draws + ChessProgression.achievements.sumOf { def ->
            if (achievements[def.id]?.claimed == true) def.rewardPoints else 0
        }

    fun rank(): ChessRank {
        return ChessRank.entries.lastOrNull { rankPoints >= it.minPoints } ?: ChessRank.PEMULA
    }

    fun nextRank(): ChessRank? {
        val current = rank()
        val idx = ChessRank.entries.indexOf(current)
        return ChessRank.entries.getOrNull(idx + 1)
    }

    fun unlockedMedalsCount(): Int {
        return ChessProgression.medals.count { it.isUnlocked(this) }
    }
}

object ChessProgression {

    val medals: List<ChessMedalDef> = listOf(
        ChessMedalDef(
            id = "medal_bronze",
            title = "Pingat Gangsa",
            tierLabel = "GANGSA",
            requirementText = "Menang sekurang-kurangnya 1 perlawanan catur.",
            primaryHex = 0xFFCD7F32,
            secondaryHex = 0xFF6D3B12,
            pieceIcon = PieceType.PAWN,
            isUnlocked = { it.wins >= 1 }
        ),
        ChessMedalDef(
            id = "medal_silver",
            title = "Pingat Perak",
            tierLabel = "PERAK",
            requirementText = "Capai 5 kemenangan dalam perlawanan catur.",
            primaryHex = 0xFFE5EAF0,
            secondaryHex = 0xFF6B7785,
            pieceIcon = PieceType.KNIGHT,
            isUnlocked = { it.wins >= 5 }
        ),
        ChessMedalDef(
            id = "medal_gold",
            title = "Pingat Emas",
            tierLabel = "EMAS",
            requirementText = "Capai 15 kemenangan dalam perlawanan catur.",
            primaryHex = 0xFFFFD54F,
            secondaryHex = 0xFF9E6B00,
            pieceIcon = PieceType.QUEEN,
            isUnlocked = { it.wins >= 15 }
        ),
        ChessMedalDef(
            id = "medal_streak",
            title = "Pingat Kilat",
            tierLabel = "STREAK",
            requirementText = "Menang 3 perlawanan berturut-turut.",
            primaryHex = 0xFF80DEEA,
            secondaryHex = 0xFF006064,
            pieceIcon = PieceType.BISHOP,
            isUnlocked = { it.bestWinStreak >= 3 }
        ),
        ChessMedalDef(
            id = "medal_bot_slayer",
            title = "Pemburu Bot",
            tierLabel = "ELIT",
            requirementText = "Tewaskan Bot tahap Susah sekurang-kurangnya sekali.",
            primaryHex = 0xFFEF5350,
            secondaryHex = 0xFF7F0000,
            pieceIcon = PieceType.ROOK,
            isUnlocked = { it.botHardWins >= 1 }
        ),
        ChessMedalDef(
            id = "medal_diamond",
            title = "Pingat Berlian",
            tierLabel = "BERLIAN",
            requirementText = "Capai 30 kemenangan ATAU buka 10 pencapaian.",
            primaryHex = 0xFFE1F5FE,
            secondaryHex = 0xFF29B6F6,
            pieceIcon = PieceType.KING,
            isUnlocked = { it.wins >= 30 || it.unlockedAchievementCount >= 10 }
        )
    )

    val achievements: List<ChessAchievementDef> = listOf(
        ChessAchievementDef(
            id = "first_match",
            title = "Langkah Pertama",
            description = "Tamatkan perlawanan catur pertama anda.",
            target = 1,
            rewardPoints = 2,
            progress = { it.totalMatches }
        ),
        ChessAchievementDef(
            id = "first_win",
            title = "Kemenangan Sulung",
            description = "Catat kemenangan pertama di atas papan.",
            target = 1,
            rewardPoints = 3,
            progress = { it.wins }
        ),
        ChessAchievementDef(
            id = "checkmate_3",
            title = "Raja Checkmate",
            description = "Menang 3 perlawanan dengan Checkmate.",
            target = 3,
            rewardPoints = 4,
            progress = { it.checkmateWins }
        ),
        ChessAchievementDef(
            id = "fast_checkmate",
            title = "Checkmate Kilat",
            description = "Menang Checkmate dalam 25 langkah atau kurang.",
            target = 1,
            rewardPoints = 5,
            progress = { it.fastCheckmateWins }
        ),
        ChessAchievementDef(
            id = "bot_easy",
            title = "Pemanas Badan",
            description = "Tewaskan Bot tahap Senang.",
            target = 1,
            rewardPoints = 2,
            progress = { it.botEasyWins }
        ),
        ChessAchievementDef(
            id = "bot_medium",
            title = "Penakluk Sederhana",
            description = "Tewaskan Bot tahap Sederhana.",
            target = 1,
            rewardPoints = 4,
            progress = { it.botMediumWins }
        ),
        ChessAchievementDef(
            id = "bot_hard",
            title = "Penumpas Grandmaster",
            description = "Tewaskan Bot tahap Susah.",
            target = 1,
            rewardPoints = 8,
            progress = { it.botHardWins }
        ),
        ChessAchievementDef(
            id = "streak_3",
            title = "Rentetan 3 Kemenangan",
            description = "Menang 3 perlawanan berturut-turut.",
            target = 3,
            rewardPoints = 4,
            progress = { it.bestWinStreak }
        ),
        ChessAchievementDef(
            id = "streak_5",
            title = "Tak Terkalahkan",
            description = "Menang 5 perlawanan berturut-turut.",
            target = 5,
            rewardPoints = 7,
            progress = { it.bestWinStreak }
        ),
        ChessAchievementDef(
            id = "royal_castle",
            title = "Kubu Raja",
            description = "Lakukan gerakan Castling dalam permainan.",
            target = 1,
            rewardPoints = 2,
            progress = { it.castlesPerformed }
        ),
        ChessAchievementDef(
            id = "pawn_promo",
            title = "Kebangkitan Bidak",
            description = "Promosikan bidak hingga ke hujung papan.",
            target = 1,
            rewardPoints = 3,
            progress = { it.promotionsPerformed }
        ),
        ChessAchievementDef(
            id = "queen_alive",
            title = "Ratu Abadi",
            description = "Menang perlawanan tanpa kehilangan Ratu anda.",
            target = 1,
            rewardPoints = 4,
            progress = { it.queenPreservedWins }
        ),
        ChessAchievementDef(
            id = "capture_50",
            title = "Pemburu Buah",
            description = "Makan 50 buah lawan secara terkumpul.",
            target = 50,
            rewardPoints = 5,
            progress = { it.totalCaptures }
        ),
        ChessAchievementDef(
            id = "veteran_10",
            title = "Pemain Tegar",
            description = "Kumpul 10 kemenangan catur keseluruhan.",
            target = 10,
            rewardPoints = 6,
            progress = { it.wins }
        )
    )

    fun evaluateAchievements(profile: ChessProfileData): ChessProfileData {
        val updated = profile.achievements.toMutableMap()
        for (def in achievements) {
            val currentVal = def.progress(profile)
            val existing = updated[def.id]
            if (currentVal >= def.target) {
                if (existing == null || !existing.unlocked) {
                    updated[def.id] = ChessAchievementRecord(
                        unlocked = true,
                        claimed = existing?.claimed ?: false,
                        claimedAt = existing?.claimedAt ?: 0L
                    )
                }
            }
        }
        return profile.copy(achievements = updated)
    }
}
