package com.muzrc.caturmy.dam

enum class DamScreenPhase {
    SELECT_PROFILE,
    PROFILE_LOBBY,
    PLAYING
}

enum class DamAvatar(
    val id: Int,
    val label: String,
    val subtitle: String,
    val pieceColor: DamColor,
    val isKing: Boolean,
    val accentHex: Long
) {
    HAJI_MERAH(0, "Haji Delima", "Penguasa Papan", DamColor.RED, true, 0xFFEF5350),
    HAJI_HITAM(1, "Haji Obsidian", "Strategi Senyap", DamColor.BLACK, true, 0xFFE5EAF0),
    PANGLIMA_MERAH(2, "Panglima Merah", "Serangan Berani", DamColor.RED, false, 0xFFFF8A65),
    BAYANG_HITAM(3, "Bayang Hitam", "Taktik Licik", DamColor.BLACK, false, 0xFF90CAF9),
    MAHKOTA_EMAS(4, "Mahkota Emas", "Juara Dam Haji", DamColor.RED, true, 0xFFFFD54F),
    PERISAI_PERAK(5, "Perisai Perak", "Pertahanan Kebal", DamColor.BLACK, true, 0xFF80DEEA);

    companion object {
        fun fromId(id: Int): DamAvatar = entries.firstOrNull { it.id == id } ?: HAJI_MERAH
    }
}

enum class DamRank(
    val title: String,
    val minPoints: Int,
    val accentHex: Long
) {
    PEMULA("Pemula", 0, 0xFFB0BEC5),
    PENGATUR("Pengatur", 4, 0xFF90CAF9),
    JAGUH("Jaguh Dam", 10, 0xFF80CBC4),
    TUAN_HAJI("Tuan Haji", 20, 0xFFFFD54F),
    RAJA_PAPAN("Raja Papan", 36, 0xFFFF7043),
    LEGENDA("Legenda Dam", 60, 0xFFE1F5FE)
}

data class DamMedalDef(
    val id: String,
    val title: String,
    val tierLabel: String,
    val requirementText: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val pieceColor: DamColor,
    val isKingIcon: Boolean,
    val isUnlocked: (DamProfileData) -> Boolean
)

data class DamAchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardPoints: Int,
    val progress: (DamProfileData) -> Int
)

data class DamAchievementRecord(
    val unlocked: Boolean = false,
    val claimed: Boolean = false,
    val claimedAt: Long = 0L
)

data class DamProfileData(
    val id: String,
    val name: String,
    val avatarId: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val botEasyWins: Int = 0,
    val botMediumWins: Int = 0,
    val botHardWins: Int = 0,
    val kingsPromoted: Int = 0,
    val totalCaptures: Int = 0,
    val bestChainCapture: Int = 0,
    val wins8x8: Int = 0,
    val wins10x10: Int = 0,
    val wins12x12: Int = 0,
    val achievements: Map<String, DamAchievementRecord> = emptyMap()
) {
    val totalMatches: Int get() = wins + losses + draws

    val winRatePercent: Int
        get() = if (totalMatches <= 0) 0 else ((wins * 100f) / totalMatches).toInt().coerceIn(0, 100)

    val unlockedAchievementCount: Int
        get() = DamProgression.achievements.count { achievements[it.id]?.unlocked == true }

    val unclaimedAchievementCount: Int
        get() = DamProgression.achievements.count {
            val rec = achievements[it.id]
            rec != null && rec.unlocked && !rec.claimed
        }

    val rankPoints: Int
        get() = (wins * 2) + draws + DamProgression.achievements.sumOf { def ->
            if (achievements[def.id]?.claimed == true) def.rewardPoints else 0
        }

    fun rank(): DamRank {
        return DamRank.entries.lastOrNull { rankPoints >= it.minPoints } ?: DamRank.PEMULA
    }

    fun nextRank(): DamRank? {
        val current = rank()
        val idx = DamRank.entries.indexOf(current)
        return DamRank.entries.getOrNull(idx + 1)
    }

    fun unlockedMedalsCount(): Int {
        return DamProgression.medals.count { it.isUnlocked(this) }
    }
}

object DamProgression {

    val medals: List<DamMedalDef> = listOf(
        DamMedalDef(
            id = "dam_medal_bronze",
            title = "Pingat Gangsa",
            tierLabel = "GANGSA",
            requirementText = "Menang sekurang-kurangnya 1 perlawanan Dam.",
            primaryHex = 0xFFCD7F32,
            secondaryHex = 0xFF6D3B12,
            pieceColor = DamColor.RED,
            isKingIcon = false,
            isUnlocked = { it.wins >= 1 }
        ),
        DamMedalDef(
            id = "dam_medal_silver",
            title = "Pingat Perak",
            tierLabel = "PERAK",
            requirementText = "Capai 5 kemenangan dalam permainan Dam.",
            primaryHex = 0xFFE5EAF0,
            secondaryHex = 0xFF6B7785,
            pieceColor = DamColor.BLACK,
            isKingIcon = false,
            isUnlocked = { it.wins >= 5 }
        ),
        DamMedalDef(
            id = "dam_medal_gold",
            title = "Pingat Emas",
            tierLabel = "EMAS",
            requirementText = "Capai 15 kemenangan dalam permainan Dam.",
            primaryHex = 0xFFFFD54F,
            secondaryHex = 0xFF9E6B00,
            pieceColor = DamColor.RED,
            isKingIcon = true,
            isUnlocked = { it.wins >= 15 }
        ),
        DamMedalDef(
            id = "dam_medal_combo",
            title = "Pingat Rantaian",
            tierLabel = "COMBO",
            requirementText = "Lakukan makan berantai sekurang-kurangnya 2 buah dalam satu giliran.",
            primaryHex = 0xFF80DEEA,
            secondaryHex = 0xFF006064,
            pieceColor = DamColor.RED,
            isKingIcon = true,
            isUnlocked = { it.bestChainCapture >= 2 }
        ),
        DamMedalDef(
            id = "dam_medal_bot_slayer",
            title = "Pemburu Bot",
            tierLabel = "ELIT",
            requirementText = "Tewaskan Bot Dam tahap Susah sekurang-kurangnya sekali.",
            primaryHex = 0xFFEF5350,
            secondaryHex = 0xFF7F0000,
            pieceColor = DamColor.BLACK,
            isKingIcon = true,
            isUnlocked = { it.botHardWins >= 1 }
        ),
        DamMedalDef(
            id = "dam_medal_diamond",
            title = "Pingat Berlian",
            tierLabel = "BERLIAN",
            requirementText = "Capai 30 kemenangan ATAU buka 10 pencapaian Dam.",
            primaryHex = 0xFFE1F5FE,
            secondaryHex = 0xFF29B6F6,
            pieceColor = DamColor.RED,
            isKingIcon = true,
            isUnlocked = { it.wins >= 30 || it.unlockedAchievementCount >= 10 }
        )
    )

    val achievements: List<DamAchievementDef> = listOf(
        DamAchievementDef(
            id = "dam_first_match",
            title = "Langkah Pertama",
            description = "Tamatkan perlawanan Dam pertama anda.",
            target = 1,
            rewardPoints = 2,
            progress = { it.totalMatches }
        ),
        DamAchievementDef(
            id = "dam_first_win",
            title = "Kemenangan Sulung",
            description = "Catat kemenangan pertama di papan Dam.",
            target = 1,
            rewardPoints = 3,
            progress = { it.wins }
        ),
        DamAchievementDef(
            id = "dam_first_king",
            title = "Naik Haji",
            description = "Promosikan buah Dam menjadi Haji buat pertama kali.",
            target = 1,
            rewardPoints = 2,
            progress = { it.kingsPromoted }
        ),
        DamAchievementDef(
            id = "dam_kings_5",
            title = "Tuan Haji",
            description = "Naikkan 5 buah Dam menjadi Haji secara terkumpul.",
            target = 5,
            rewardPoints = 4,
            progress = { it.kingsPromoted }
        ),
        DamAchievementDef(
            id = "dam_chain_2",
            title = "Makan Berganda",
            description = "Makan 2 buah lawan berturut-turut dalam satu giliran.",
            target = 2,
            rewardPoints = 3,
            progress = { it.bestChainCapture }
        ),
        DamAchievementDef(
            id = "dam_chain_3",
            title = "Rantaian Maut",
            description = "Makan 3 buah lawan atau lebih dalam satu giliran.",
            target = 3,
            rewardPoints = 6,
            progress = { it.bestChainCapture }
        ),
        DamAchievementDef(
            id = "dam_bot_easy",
            title = "Pemanas Badan",
            description = "Tewaskan Bot Dam tahap Senang.",
            target = 1,
            rewardPoints = 2,
            progress = { it.botEasyWins }
        ),
        DamAchievementDef(
            id = "dam_bot_medium",
            title = "Penakluk Sederhana",
            description = "Tewaskan Bot Dam tahap Sederhana.",
            target = 1,
            rewardPoints = 4,
            progress = { it.botMediumWins }
        ),
        DamAchievementDef(
            id = "dam_bot_hard",
            title = "Penumpas Bot Susah",
            description = "Tewaskan Bot Dam tahap Susah.",
            target = 1,
            rewardPoints = 8,
            progress = { it.botHardWins }
        ),
        DamAchievementDef(
            id = "dam_board_10",
            title = "Arena 10x10",
            description = "Menang perlawanan pada saiz papan 10x10.",
            target = 1,
            rewardPoints = 3,
            progress = { it.wins10x10 }
        ),
        DamAchievementDef(
            id = "dam_board_12",
            title = "Medan Besar 12x12",
            description = "Menang perlawanan pada saiz papan 12x12.",
            target = 1,
            rewardPoints = 5,
            progress = { it.wins12x12 }
        ),
        DamAchievementDef(
            id = "dam_streak_3",
            title = "Rentetan 3 Kemenangan",
            description = "Menang 3 perlawanan Dam berturut-turut.",
            target = 3,
            rewardPoints = 4,
            progress = { it.bestWinStreak }
        ),
        DamAchievementDef(
            id = "dam_capture_50",
            title = "Pemburu Buah",
            description = "Makan 50 buah Dam lawan secara terkumpul.",
            target = 50,
            rewardPoints = 5,
            progress = { it.totalCaptures }
        ),
        DamAchievementDef(
            id = "dam_veteran_10",
            title = "Pemain Tegar",
            description = "Kumpul 10 kemenangan Dam keseluruhan.",
            target = 10,
            rewardPoints = 6,
            progress = { it.wins }
        )
    )

    fun evaluateAchievements(profile: DamProfileData): DamProfileData {
        val updated = profile.achievements.toMutableMap()
        for (def in achievements) {
            val currentVal = def.progress(profile)
            val existing = updated[def.id]
            if (currentVal >= def.target) {
                if (existing == null || !existing.unlocked) {
                    updated[def.id] = DamAchievementRecord(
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
