package com.muzrc.caturmy.wordsearch

enum class WordSearchScreenPhase {
    SELECT_PROFILE,
    PROFILE_LOBBY,
    PLAYING
}

enum class WordAvatarGlyph {
    MAGNIFIER,
    BOOK,
    COMPASS,
    OWL,
    BOLT,
    CROWN
}

enum class WordSearchAvatar(
    val id: Int,
    val label: String,
    val subtitle: String,
    val glyph: WordAvatarGlyph,
    val accentHex: Long
) {
    DETECTIVE(0, "Detektif Kata", "Mata Tajam", WordAvatarGlyph.MAGNIFIER, 0xFFF5F7FA),
    SCHOLAR(1, "Kamus Emas", "Kaya Bahasa", WordAvatarGlyph.BOOK, 0xFFFFD54F),
    NAVIGATOR(2, "Kompas Huruf", "Arah Tepat", WordAvatarGlyph.COMPASS, 0xFF80DEEA),
    SAGE(3, "Cendekia Bijak", "Fokus Penuh", WordAvatarGlyph.OWL, 0xFFCE93D8),
    FLASH(4, "Kilat Aksara", "Pantas Mencari", WordAvatarGlyph.BOLT, 0xFF90CAF9),
    MONARCH(5, "Raja Teka", "Juara Papan", WordAvatarGlyph.CROWN, 0xFFA5D6A7);

    companion object {
        fun fromId(id: Int): WordSearchAvatar = entries.firstOrNull { it.id == id } ?: DETECTIVE
    }
}

enum class WordSearchRank(
    val title: String,
    val minPoints: Int,
    val accentHex: Long
) {
    PEMULA("Pemula", 0, 0xFFB0BEC5),
    PENCARI("Pencari Kata", 4, 0xFF90CAF9),
    DETEKTIF("Detektif Huruf", 10, 0xFF80CBC4),
    JAGUH("Jaguh Kamus", 20, 0xFFFFD54F),
    MASTER("Master Kata", 36, 0xFFFFAB40),
    LEGENDA("Legenda Aksara", 60, 0xFFE1F5FE)
}

data class WordSearchMedalDef(
    val id: String,
    val title: String,
    val tierLabel: String,
    val requirementText: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val glyph: WordAvatarGlyph,
    val isUnlocked: (WordSearchProfileData) -> Boolean
)

data class WordSearchAchievementDef(
    val id: String,
    val title: String,
    val description: String,
    val target: Int,
    val rewardPoints: Int,
    val progress: (WordSearchProfileData) -> Int
)

data class WordSearchAchievementRecord(
    val unlocked: Boolean = false,
    val claimed: Boolean = false,
    val claimedAt: Long = 0L
)

data class WordSearchProfileData(
    val id: String,
    val name: String,
    val avatarId: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val draws: Int = 0,
    val soloClears: Int = 0,
    val noHintClears: Int = 0,
    val fastClears: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val easyClears: Int = 0,
    val mediumClears: Int = 0,
    val hardClears: Int = 0,
    val botEasyWins: Int = 0,
    val botMediumWins: Int = 0,
    val botHardWins: Int = 0,
    val bmClears: Int = 0,
    val enClears: Int = 0,
    val totalWordsFound: Int = 0,
    val bestTimeSeconds: Int = 0,
    val categoriesClearedCodes: Set<String> = emptySet(),
    val achievements: Map<String, WordSearchAchievementRecord> = emptyMap()
) {
    val totalMatches: Int get() = wins + losses + draws

    val winRatePercent: Int
        get() = if (totalMatches <= 0) 0 else ((wins * 100f) / totalMatches).toInt().coerceIn(0, 100)

    val bilingualProgress: Int
        get() = (if (bmClears > 0) 1 else 0) + (if (enClears > 0) 1 else 0)

    val claimedAchievementCount: Int
        get() = WordSearchProgression.achievements.count { achievements[it.id]?.claimed == true }

    val unlockedAchievementCount: Int
        get() = WordSearchProgression.achievements.count { achievements[it.id]?.unlocked == true }

    val unclaimedAchievementCount: Int
        get() = WordSearchProgression.achievements.count {
            val rec = achievements[it.id]
            rec != null && rec.unlocked && !rec.claimed
        }

    val rankPoints: Int
        get() = (wins * 2) + draws + WordSearchProgression.achievements.sumOf { def ->
            if (achievements[def.id]?.claimed == true) def.rewardPoints else 0
        }

    fun rank(): WordSearchRank {
        return WordSearchRank.entries.lastOrNull { rankPoints >= it.minPoints } ?: WordSearchRank.PEMULA
    }

    fun nextRank(): WordSearchRank? {
        val current = rank()
        val idx = WordSearchRank.entries.indexOf(current)
        return WordSearchRank.entries.getOrNull(idx + 1)
    }

    fun unlockedMedalsCount(): Int {
        return WordSearchProgression.medals.count { it.isUnlocked(this) }
    }
}

object WordSearchProgression {

    val medals: List<WordSearchMedalDef> = listOf(
        WordSearchMedalDef(
            id = "ws_medal_bronze",
            title = "Pingat Gangsa",
            tierLabel = "GANGSA",
            requirementText = "Tamat atau menangi sekurang-kurangnya 1 pusingan Cari Kata.",
            primaryHex = 0xFFCD7F32,
            secondaryHex = 0xFF6D3B12,
            glyph = WordAvatarGlyph.MAGNIFIER,
            isUnlocked = { it.wins >= 1 }
        ),
        WordSearchMedalDef(
            id = "ws_medal_silver",
            title = "Pingat Perak",
            tierLabel = "PERAK",
            requirementText = "Capai 5 kemenangan atau pusingan Cari Kata tamat.",
            primaryHex = 0xFFE5EAF0,
            secondaryHex = 0xFF6B7785,
            glyph = WordAvatarGlyph.BOOK,
            isUnlocked = { it.wins >= 5 }
        ),
        WordSearchMedalDef(
            id = "ws_medal_gold",
            title = "Pingat Emas",
            tierLabel = "EMAS",
            requirementText = "Capai 15 kemenangan atau pusingan Cari Kata tamat.",
            primaryHex = 0xFFFFD54F,
            secondaryHex = 0xFF9E6B00,
            glyph = WordAvatarGlyph.CROWN,
            isUnlocked = { it.wins >= 15 }
        ),
        WordSearchMedalDef(
            id = "ws_medal_speed",
            title = "Pingat Kilat",
            tierLabel = "PANTAS",
            requirementText = "Tamatkan atau menangi 1 pusingan dalam 60 saat atau kurang.",
            primaryHex = 0xFF80DEEA,
            secondaryHex = 0xFF006064,
            glyph = WordAvatarGlyph.BOLT,
            isUnlocked = { it.fastClears >= 1 }
        ),
        WordSearchMedalDef(
            id = "ws_medal_bot_slayer",
            title = "Pemburu Bot",
            tierLabel = "ELIT",
            requirementText = "Tewaskan Bot tahap Susah sekurang-kurangnya sekali.",
            primaryHex = 0xFFEF5350,
            secondaryHex = 0xFF7F0000,
            glyph = WordAvatarGlyph.COMPASS,
            isUnlocked = { it.botHardWins >= 1 }
        ),
        WordSearchMedalDef(
            id = "ws_medal_diamond",
            title = "Pingat Berlian",
            tierLabel = "BERLIAN",
            requirementText = "Capai 30 kemenangan ATAU buka 10 pencapaian.",
            primaryHex = 0xFFE1F5FE,
            secondaryHex = 0xFF29B6F6,
            glyph = WordAvatarGlyph.OWL,
            isUnlocked = { it.wins >= 30 || it.unlockedAchievementCount >= 10 }
        )
    )

    val achievements: List<WordSearchAchievementDef> = listOf(
        WordSearchAchievementDef(
            id = "ws_first_match",
            title = "Langkah Pertama",
            description = "Tamatkan pusingan Cari Kata pertama anda.",
            target = 1,
            rewardPoints = 2,
            progress = { it.totalMatches }
        ),
        WordSearchAchievementDef(
            id = "ws_first_win",
            title = "Kemenangan Sulung",
            description = "Catat kemenangan atau tamat pusingan solo pertama.",
            target = 1,
            rewardPoints = 3,
            progress = { it.wins }
        ),
        WordSearchAchievementDef(
            id = "ws_no_hint",
            title = "Mata Helang",
            description = "Tamat atau menang pusingan tanpa guna sebarang petunjuk (Hint).",
            target = 1,
            rewardPoints = 4,
            progress = { it.noHintClears }
        ),
        WordSearchAchievementDef(
            id = "ws_fast_clear",
            title = "Kilat Mencari",
            description = "Tamat atau menang pusingan dalam 60 saat atau kurang.",
            target = 1,
            rewardPoints = 5,
            progress = { it.fastClears }
        ),
        WordSearchAchievementDef(
            id = "ws_grid_easy",
            title = "Pemanas 8x8",
            description = "Menang atau tamatkan papan saiz 8x8.",
            target = 1,
            rewardPoints = 2,
            progress = { it.easyClears }
        ),
        WordSearchAchievementDef(
            id = "ws_grid_medium",
            title = "Cabaran 10x10",
            description = "Menang atau tamatkan papan saiz 10x10.",
            target = 1,
            rewardPoints = 3,
            progress = { it.mediumClears }
        ),
        WordSearchAchievementDef(
            id = "ws_grid_hard",
            title = "Raja 12x12",
            description = "Menang atau tamatkan papan saiz 12x12.",
            target = 1,
            rewardPoints = 5,
            progress = { it.hardClears }
        ),
        WordSearchAchievementDef(
            id = "ws_bot_easy",
            title = "Lumba Santai",
            description = "Tewaskan Bot tahap Senang dalam mod lumba.",
            target = 1,
            rewardPoints = 2,
            progress = { it.botEasyWins }
        ),
        WordSearchAchievementDef(
            id = "ws_bot_medium",
            title = "Pecut Bot",
            description = "Tewaskan Bot tahap Sederhana dalam mod lumba.",
            target = 1,
            rewardPoints = 4,
            progress = { it.botMediumWins }
        ),
        WordSearchAchievementDef(
            id = "ws_bot_hard",
            title = "Penumpas Bot",
            description = "Tewaskan Bot tahap Susah dalam mod lumba.",
            target = 1,
            rewardPoints = 8,
            progress = { it.botHardWins }
        ),
        WordSearchAchievementDef(
            id = "ws_streak_3",
            title = "Rentetan 3 Kemenangan",
            description = "Menang atau tamatkan 3 pusingan berturut-turut.",
            target = 3,
            rewardPoints = 4,
            progress = { it.bestWinStreak }
        ),
        WordSearchAchievementDef(
            id = "ws_bilingual",
            title = "Dwibahasa",
            description = "Tamatkan sekurang-kurangnya 1 pusingan BM dan 1 pusingan EN.",
            target = 2,
            rewardPoints = 4,
            progress = { it.bilingualProgress }
        ),
        WordSearchAchievementDef(
            id = "ws_categories_5",
            title = "Penjelajah Tema",
            description = "Tamatkan sekurang-kurangnya 5 kategori tema berbeza.",
            target = 5,
            rewardPoints = 5,
            progress = { it.categoriesClearedCodes.size }
        ),
        WordSearchAchievementDef(
            id = "ws_words_100",
            title = "Pemburu 100 Kata",
            description = "Temui 100 perkataan secara terkumpul.",
            target = 100,
            rewardPoints = 6,
            progress = { it.totalWordsFound }
        )
    )

    fun evaluateAchievements(profile: WordSearchProfileData): WordSearchProfileData {
        val updated = profile.achievements.toMutableMap()
        for (def in achievements) {
            val currentVal = def.progress(profile)
            val existing = updated[def.id]
            if (currentVal >= def.target) {
                if (existing == null || !existing.unlocked) {
                    updated[def.id] = WordSearchAchievementRecord(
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
