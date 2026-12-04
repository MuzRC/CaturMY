package com.muzrc.caturmy.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class AppSettings(
    // Nama pemain khas Catur
    val chessWhiteName: String = "Pemain Putih",
    val chessBlackName: String = "Pemain Hitam",
    // Nama pemain khas Dam Ular (1-4)
    val snakesPlayer1Name: String = "Pemain 1",
    val snakesPlayer2Name: String = "Pemain 2",
    val snakesPlayer3Name: String = "Pemain 3",
    val snakesPlayer4Name: String = "Pemain 4",
    // Nama pemain khas Cari Kata (Solo & 2P)
    val wordSoloName: String = "Pemain Solo",
    val wordPlayer1Name: String = "Pemain 1",
    val wordPlayer2Name: String = "Pemain 2",
    // Tetapan umum aplikasi
    val timeControlMinutes: Int = 10, // 0 = Tiada Jam
    val tabletopMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val showLegalHints: Boolean = true,
    val showCoordinates: Boolean = true
) {
    // Kekalkan alias untuk keserasian
    val whitePlayerName: String get() = chessWhiteName
    val blackPlayerName: String get() = chessBlackName
}

data class MatchRecord(
    val id: Long,
    val whiteName: String,
    val blackName: String,
    val resultText: String,
    val totalMoves: Int,
    val timestamp: Long
)

class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("caturmy_prefs", Context.MODE_PRIVATE)

    fun loadSettings(): AppSettings {
        val oldWhite = prefs.getString("white_name", "Pemain Putih") ?: "Pemain Putih"
        val oldBlack = prefs.getString("black_name", "Pemain Hitam") ?: "Pemain Hitam"
        return AppSettings(
            chessWhiteName = prefs.getString("chess_white_name", oldWhite) ?: oldWhite,
            chessBlackName = prefs.getString("chess_black_name", oldBlack) ?: oldBlack,
            snakesPlayer1Name = prefs.getString("snakes_p1_name", "Pemain 1") ?: "Pemain 1",
            snakesPlayer2Name = prefs.getString("snakes_p2_name", "Pemain 2") ?: "Pemain 2",
            snakesPlayer3Name = prefs.getString("snakes_p3_name", prefs.getString("player3_name", "Pemain 3") ?: "Pemain 3") ?: "Pemain 3",
            snakesPlayer4Name = prefs.getString("snakes_p4_name", prefs.getString("player4_name", "Pemain 4") ?: "Pemain 4") ?: "Pemain 4",
            wordSoloName = prefs.getString("ws_solo_name", "Pemain Solo") ?: "Pemain Solo",
            wordPlayer1Name = prefs.getString("ws_p1_name", "Pemain 1") ?: "Pemain 1",
            wordPlayer2Name = prefs.getString("ws_p2_name", "Pemain 2") ?: "Pemain 2",
            timeControlMinutes = prefs.getInt("time_minutes", 10),
            tabletopMode = prefs.getBoolean("tabletop_mode", true),
            soundEnabled = prefs.getBoolean("sound_enabled", true),
            vibrationEnabled = prefs.getBoolean("vibration_enabled", true),
            showLegalHints = prefs.getBoolean("show_hints", true),
            showCoordinates = prefs.getBoolean("show_coords", true)
        )
    }

    fun saveSettings(s: AppSettings) {
        prefs.edit()
            .putString("chess_white_name", s.chessWhiteName.trim().ifEmpty { "Pemain Putih" })
            .putString("chess_black_name", s.chessBlackName.trim().ifEmpty { "Pemain Hitam" })
            .putString("snakes_p1_name", s.snakesPlayer1Name.trim().ifEmpty { "Pemain 1" })
            .putString("snakes_p2_name", s.snakesPlayer2Name.trim().ifEmpty { "Pemain 2" })
            .putString("snakes_p3_name", s.snakesPlayer3Name.trim().ifEmpty { "Pemain 3" })
            .putString("snakes_p4_name", s.snakesPlayer4Name.trim().ifEmpty { "Pemain 4" })
            .putString("ws_solo_name", s.wordSoloName.trim().ifEmpty { "Pemain Solo" })
            .putString("ws_p1_name", s.wordPlayer1Name.trim().ifEmpty { "Pemain 1" })
            .putString("ws_p2_name", s.wordPlayer2Name.trim().ifEmpty { "Pemain 2" })
            .putInt("time_minutes", s.timeControlMinutes)
            .putBoolean("tabletop_mode", s.tabletopMode)
            .putBoolean("sound_enabled", s.soundEnabled)
            .putBoolean("vibration_enabled", s.vibrationEnabled)
            .putBoolean("show_hints", s.showLegalHints)
            .putBoolean("show_coords", s.showCoordinates)
            .apply()
    }

    fun saveChessNames(white: String, black: String) {
        val current = loadSettings()
        saveSettings(
            current.copy(
                chessWhiteName = white.trim().ifEmpty { "Pemain Putih" },
                chessBlackName = black.trim().ifEmpty { "Pemain Hitam" }
            )
        )
    }

    fun saveSnakesNames(p1: String, p2: String, p3: String, p4: String) {
        val current = loadSettings()
        saveSettings(
            current.copy(
                snakesPlayer1Name = p1.trim().ifEmpty { "Pemain 1" },
                snakesPlayer2Name = p2.trim().ifEmpty { "Pemain 2" },
                snakesPlayer3Name = p3.trim().ifEmpty { "Pemain 3" },
                snakesPlayer4Name = p4.trim().ifEmpty { "Pemain 4" }
            )
        )
    }

    fun saveWordSearchNames(solo: String, p1: String, p2: String) {
        val current = loadSettings()
        saveSettings(
            current.copy(
                wordSoloName = solo.trim().ifEmpty { "Pemain Solo" },
                wordPlayer1Name = p1.trim().ifEmpty { "Pemain 1" },
                wordPlayer2Name = p2.trim().ifEmpty { "Pemain 2" }
            )
        )
    }

    fun loadHistory(): List<MatchRecord> {
        val raw = prefs.getString("match_history_json", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<MatchRecord>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                list.add(
                    MatchRecord(
                        id = o.optLong("id", i.toLong()),
                        whiteName = o.optString("whiteName", "Putih"),
                        blackName = o.optString("blackName", "Hitam"),
                        resultText = o.optString("resultText", "-"),
                        totalMoves = o.optInt("totalMoves", 0),
                        timestamp = o.optLong("timestamp", 0L)
                    )
                )
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun addMatchRecord(record: MatchRecord) {
        val current = loadHistory().toMutableList()
        current.add(0, record)
        val trimmed = current.take(50)
        val arr = JSONArray()
        for (item in trimmed) {
            val o = JSONObject()
            o.put("id", item.id)
            o.put("whiteName", item.whiteName)
            o.put("blackName", item.blackName)
            o.put("resultText", item.resultText)
            o.put("totalMoves", item.totalMoves)
            o.put("timestamp", item.timestamp)
            arr.put(o)
        }
        prefs.edit().putString("match_history_json", arr.toString()).apply()
    }

    fun clearHistory() {
        prefs.edit().putString("match_history_json", "[]").apply()
    }
}
