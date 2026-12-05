package com.muzrc.caturmy.wordsearch

import com.muzrc.caturmy.bot.BotDifficulty

enum class WordLanguage(val code: String) {
    BM("BM"),
    EN("EN")
}

enum class WordGameMode {
    SOLO,
    DUAL,
    BOT
}

enum class WordDifficulty(val gridSize: Int, val targetWords: Int, val labelBm: String, val labelEn: String) {
    EASY(8, 7, "8x8", "8x8"),
    MEDIUM(10, 10, "10x10", "10x10"),
    HARD(12, 13, "12x12", "12x12")
}

enum class WordCategory(val labelBm: String, val labelEn: String) {
    MIX("Campur Semua", "Random Mix"),
    ANIMALS("Haiwan", "Animals"),
    FOOD("Makanan & Buah", "Food & Fruits"),
    PLACES("Tempat Sabah & MY", "World Places"),
    SPORTS("Sukan", "Sports"),
    NATURE("Alam & Cuaca", "Nature"),
    OBJECTS("Objek Harian", "Home Objects"),
    VEHICLES("Kenderaan & Kerja", "Vehicles & Jobs"),
    TECH("Sains & Tech", "Science & Tech");

    fun displayName(lang: WordLanguage): String = if (lang == WordLanguage.BM) labelBm else labelEn
}

data class GridCell(val row: Int, val col: Int)

data class PlacedWord(
    val word: String,
    val cells: List<GridCell>
)

data class FoundWord(
    val word: String,
    val cells: List<GridCell>,
    val foundByPlayer: Int // 0 = Solo / P1, 1 = P2 / Bot
)

data class WordSearchUiState(
    val screenPhase: WordSearchScreenPhase = WordSearchScreenPhase.SELECT_PROFILE,
    val profiles: List<WordSearchProfileData> = emptyList(),
    val activeProfileId: String = "wordsearch_default_1",
    val language: WordLanguage = WordLanguage.BM,
    val mode: WordGameMode = WordGameMode.SOLO,
    val botDifficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val difficulty: WordDifficulty = WordDifficulty.MEDIUM,
    val category: WordCategory = WordCategory.MIX,
    val grid: List<List<Char>> = emptyList(),
    val placedWords: List<PlacedWord> = emptyList(),
    val foundWords: List<FoundWord> = emptyList(),
    val currentSelection: List<GridCell> = emptyList(),
    val hintCell: GridCell? = null,
    val soloPlayerName: String = "Pemain Solo",
    val player1Name: String = "Pemain 1",
    val player2Name: String = "Pemain 2",
    val activePlayerIndex: Int = 0,
    val player1Score: Int = 0,
    val player2Score: Int = 0,
    val elapsedSeconds: Int = 0,
    val hintsUsed: Int = 0,
    val isCompleted: Boolean = false,
    val statusText: String = "Sapu jari pada huruf untuk cari kata.",
    val newlyUnlockedCount: Int = 0
) {
    val activeProfile: WordSearchProfileData
        get() = profiles.firstOrNull { it.id == activeProfileId }
            ?: profiles.firstOrNull()
            ?: WordSearchProfileData(id = "wordsearch_default_1", name = soloPlayerName)

    val hasOngoingGame: Boolean
        get() = grid.isNotEmpty() && !isCompleted && (foundWords.isNotEmpty() || elapsedSeconds > 0)
}
