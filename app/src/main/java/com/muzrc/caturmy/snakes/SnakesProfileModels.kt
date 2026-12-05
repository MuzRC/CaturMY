package com.muzrc.caturmy.snakes

enum class SnakesScreenPhase {
    SELECT_PROFILE,
    PROFILE_LOBBY,
    PLAYING
}

enum class SnakesAvatarStyle {
    COBRA,
    DICE,
    LADDER,
    VIPER,
    TOKEN,
    CROWN
}

enum class SnakesAvatar(
    val id: Int,
    val label: String,
    val subtitle: String,
    val style: SnakesAvatarStyle,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long
) {
    COBRA_EMERALD(0, "Cobra Rimba", "Lincah & Waspada", SnakesAvatarStyle.COBRA, 0xFF43A047, 0xFF1B5E20, 0xFF69F0AE),
    DICE_RUBY(1, "Dadu Bertuah", "Raja Nombor 6", SnakesAvatarStyle.DICE, 0xFFE53935, 0xFF8E0000, 0xFFFF8A80),
    LADDER_GOLD(2, "Tangga Emas", "Pantas Mendaki", SnakesAvatarStyle.LADDER, 0xFFFFB300, 0xFF8D5B00, 0xFFFFE082),
    VIPER_CYAN(3, "Ular Kristal", "Tenang & Tajam", SnakesAvatarStyle.VIPER, 0xFF00ACC1, 0xFF004D5A, 0xFF80DEEA),
    TOKEN_ROYAL(4, "Bidak Diraja", "Juara Papan", SnakesAvatarStyle.TOKEN, 0xFF1E88E5, 0xFF0D47A1, 0xFF82B1FF),
    CROWN_LEGEND(5, "Mahkota 100", "Penakluk Puncak", SnakesAvatarStyle.CROWN, 0xFFAB47BC, 0xFF4A148C, 0xFFEA80FC);

    companion object {
        fun fromId(id: Int): SnakesAvatar = entries.firstOrNull { it.id == id } ?: COBRA_EMERALD
    }
}

enum class SnakesRank(
    val title: String,
    val minPoints: Int,
    val accentHex: Long
) {
    PEMULA("Pemula Rimba", 0, 0xFFB0BEC5),
    PENJELAJAH("Penjelajah", 4, 0xFF81C784),
    PENDAKI("Pendaki Tangga", 10, 0xFF4FC3F7),
    PAWANG_ULAR("Pawang Ular", 20, 0xFFFFD54F),
    JAGUH_DADU("Jaguh Dadu", 36, 0xFFFF8A65),
    RAJA_100("Raja Petak 100", 60, 0xFF69F0AE)
}

data class SnakesMedalDef(
    val id: String,
    val title: String,
    val tierLabel: String,
    val requirementText: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val iconStyle: SnakesAvatarStyle,
    val isUnlocked: (SnakesProfileData) -> Boolean
)

data class SnakesAchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardPoints: Int,
    val progress: (SnakesProfileData) -> Int
)

data class SnakesAchievementRecord(
    val unlocked: Boolean = false,
    val claimed: Boolean = false,
    val claimedAt: Long = 0L
)

data class SnakesProfileData(
    val id: String,
    val name: String,
    val avatarId: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val botWins: Int = 0,
    val wins3P: Int = 0,
    val wins4P: Int = 0,
    val totalLaddersClimbed: Int = 0,
    val totalSnakesBitten: Int = 0,
    val totalSixesRolled: Int = 0,
    val doubleSixCount: Int = 0,
    val kingSnakeComebackWins: Int = 0,
    val noSnakeWins: Int = 0,
    val fastWins: Int = 0,
    val achievements: Map<String, SnakesAchievementRecord> = emptyMap()
) {
    val totalMatches: Int get() = wins + losses

    val winRatePercent: Int
        get() = if (totalMatches <= 0) 0 else ((wins * 100f) / totalMatches).toInt().coerceIn(0, 100)

    val unlockedAchievementCount: Int
        get() = SnakesProgression.achievements.count { achievements[it.id]?.unlocked == true }

    val unclaimedAchievementCount: Int
        get() = SnakesProgression.achievements.count {
            val rec = achievements[it.id]
            rec != null && rec.unlocked && !rec.claimed
        }

    val rankPoints: Int
        get() = (wins * 2) + SnakesProgression.achievements.sumOf { def ->
            if (achievements[def.id]?.claimed == true) def.rewardPoints else 0
        }

    fun rank(): SnakesRank {
        return SnakesRank.entries.lastOrNull { rankPoints >= it.minPoints } ?: SnakesRank.PEMULA
    }

    fun nextRank(): SnakesRank? {
        val current = rank()
        val idx = SnakesRank.entries.indexOf(current)
        return SnakesRank.entries.getOrNull(idx + 1)
    }

    fun unlockedMedalsCount(): Int {
        return SnakesProgression.medals.count { it.isUnlocked(this) }
    }
}

object SnakesProgression {

    val medals: List<SnakesMedalDef> = listOf(
        SnakesMedalDef(
            id = "snakes_medal_bronze",
            title = "Pingat Gangsa",
            tierLabel = "GANGSA",
            requirementText = "Menang sekurang-kurangnya 1 perlawanan Dam Ular.",
            primaryHex = 0xFFCD7F32,
            secondaryHex = 0xFF6D3B12,
            iconStyle = SnakesAvatarStyle.TOKEN,
            isUnlocked = { it.wins >= 1 }
        ),
        SnakesMedalDef(
            id = "snakes_medal_silver",
            title = "Pingat Perak",
            tierLabel = "PERAK",
            requirementText = "Capai 5 kemenangan dalam permainan Dam Ular.",
            primaryHex = 0xFFE5EAF0,
            secondaryHex = 0xFF6B7785,
            iconStyle = SnakesAvatarStyle.DICE,
            isUnlocked = { it.wins >= 5 }
        ),
        SnakesMedalDef(
            id = "snakes_medal_gold",
            title = "Pingat Emas",
            tierLabel = "EMAS",
            requirementText = "Capai 15 kemenangan dalam permainan Dam Ular.",
            primaryHex = 0xFFFFD54F,
            secondaryHex = 0xFF9E6B00,
            iconStyle = SnakesAvatarStyle.CROWN,
            isUnlocked = { it.wins >= 15 }
        ),
        SnakesMedalDef(
            id = "snakes_medal_climber",
            title = "Pendaki Ulung",
            tierLabel = "TANGGA",
            requirementText = "Panjat sekurang-kurangnya 15 tangga secara terkumpul.",
            primaryHex = 0xFF69F0AE,
            secondaryHex = 0xFF1B5E20,
            iconStyle = SnakesAvatarStyle.LADDER,
            isUnlocked = { it.totalLaddersClimbed >= 15 }
        ),
        SnakesMedalDef(
            id = "snakes_medal_survivor",
            title = "Kebal Raja Ular",
            tierLabel = "BANGKIT",
            requirementText = "Bangkit menang walaupun pernah jatuh kena Raja Ular di petak 99.",
            primaryHex = 0xFFEF5350,
            secondaryHex = 0xFF7F0000,
            iconStyle = SnakesAvatarStyle.COBRA,
            isUnlocked = { it.kingSnakeComebackWins >= 1 }
        ),
        SnakesMedalDef(
            id = "snakes_medal_diamond",
            title = "Pingat Berlian",
            tierLabel = "BERLIAN",
            requirementText = "Capai 30 kemenangan ATAU buka 10 pencapaian Dam Ular.",
            primaryHex = 0xFFE1F5FE,
            secondaryHex = 0xFF29B6F6,
            iconStyle = SnakesAvatarStyle.VIPER,
            isUnlocked = { it.wins >= 30 || it.unlockedAchievementCount >= 10 }
        )
    )

    val achievements: List<SnakesAchievementDef> = listOf(
        SnakesAchievementDef(
            id = "snakes_first_match",
            title = "Langkah Pertama",
            description = "Tamatkan perlawanan Dam Ular pertama anda.",
            target = 1,
            rewardPoints = 2,
            progress = { it.totalMatches }
        ),
        SnakesAchievementDef(
            id = "snakes_first_win",
            title = "Kemenangan Sulung",
            description = "Tiba di Petak 100 dan catat kemenangan pertama.",
            target = 1,
            rewardPoints = 3,
            progress = { it.wins }
        ),
        SnakesAchievementDef(
            id = "snakes_bot_win",
            title = "Penakluk Bot",
            description = "Menang perlawanan Dam Ular menentang Bot.",
            target = 1,
            rewardPoints = 3,
            progress = { it.botWins }
        ),
        SnakesAchievementDef(
            id = "snakes_win_3p",
            title = "Juara Bertiga",
            description = "Menang perlawanan dalam mod 3 Pemain.",
            target = 1,
            rewardPoints = 4,
            progress = { it.wins3P }
        ),
        SnakesAchievementDef(
            id = "snakes_win_4p",
            title = "Raja Empat Penjuru",
            description = "Menang perlawanan dalam mod 4 Pemain.",
            target = 1,
            rewardPoints = 5,
            progress = { it.wins4P }
        ),
        SnakesAchievementDef(
            id = "snakes_ladders_5",
            title = "Pencari Tangga",
            description = "Panjat 5 tangga secara terkumpul.",
            target = 5,
            rewardPoints = 2,
            progress = { it.totalLaddersClimbed }
        ),
        SnakesAchievementDef(
            id = "snakes_ladders_25",
            title = "Pendaki Rimba",
            description = "Panjat 25 tangga secara terkumpul.",
            target = 25,
            rewardPoints = 5,
            progress = { it.totalLaddersClimbed }
        ),
        SnakesAchievementDef(
            id = "snakes_sixes_10",
            title = "Tangan Bertuah",
            description = "Baling nombor 6 sebanyak 10 kali secara terkumpul.",
            target = 10,
            rewardPoints = 3,
            progress = { it.totalSixesRolled }
        ),
        SnakesAchievementDef(
            id = "snakes_double_six",
            title = "Berganda Enam",
            description = "Baling nombor 6 dua kali berturut-turut dalam satu giliran.",
            target = 1,
            rewardPoints = 3,
            progress = { it.doubleSixCount }
        ),
        SnakesAchievementDef(
            id = "snakes_king_snake_comeback",
            title = "Bangkit Dari 99",
            description = "Menang perlawanan walaupun jatuh kena Raja Ular di petak 99.",
            target = 1,
            rewardPoints = 8,
            progress = { it.kingSnakeComebackWins }
        ),
        SnakesAchievementDef(
            id = "snakes_no_snake_win",
            title = "Laluan Selamat",
            description = "Menang perlawanan tanpa jatuh kena sebarang ular.",
            target = 1,
            rewardPoints = 6,
            progress = { it.noSnakeWins }
        ),
        SnakesAchievementDef(
            id = "snakes_streak_3",
            title = "Rentetan 3 Kemenangan",
            description = "Menang 3 perlawanan Dam Ular berturut-turut.",
            target = 3,
            rewardPoints = 4,
            progress = { it.bestWinStreak }
        ),
        SnakesAchievementDef(
            id = "snakes_fast_win",
            title = "Pecutan Kilat",
            description = "Tamat di Petak 100 dalam 25 jumlah giliran atau kurang.",
            target = 1,
            rewardPoints = 5,
            progress = { it.fastWins }
        ),
        SnakesAchievementDef(
            id = "snakes_veteran_10",
            title = "Pemain Tegar",
            description = "Kumpul 10 kemenangan Dam Ular keseluruhan.",
            target = 10,
            rewardPoints = 6,
            progress = { it.wins }
        )
    )

    fun evaluateAchievements(profile: SnakesProfileData): SnakesProfileData {
        val updated = profile.achievements.toMutableMap()
        for (def in achievements) {
            val currentVal = def.progress(profile)
            val existing = updated[def.id]
            if (currentVal >= def.target) {
                if (existing == null || !existing.unlocked) {
                    updated[def.id] = SnakesAchievementRecord(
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
