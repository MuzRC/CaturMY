package com.muzrc.caturmy.bot

enum class BotDifficulty(val code: String, val labelBm: String, val labelEn: String) {
    EASY("EASY", "Senang", "Easy"),
    MEDIUM("MEDIUM", "Sederhana", "Medium"),
    HARD("HARD", "Susah", "Hard");

    companion object {
        fun fromCode(code: String?): BotDifficulty {
            return entries.firstOrNull { it.code == code } ?: MEDIUM
        }
    }
}
