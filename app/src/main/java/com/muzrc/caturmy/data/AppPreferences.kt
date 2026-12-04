package com.muzrc.caturmy.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class AppSettings(
    val whitePlayerName: String = "Pemain Putih",
    val blackPlayerName: String = "Pemain Hitam",
    val player3Name: String = "Pemain 3",
    val player4Name: String = "Pemain 4",
    val timeControlMinutes: Int = 10, // 0 = Tiada Jam
    val tabletopMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val showLegalHints: Boolean = true,
    val showCoordinates: Boolean = true
)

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
        return AppSettings(
            whitePlayerName = prefs.getString("white_name", "Pemain Putih") ?: "Pemain Putih",
            blackPlayerName = prefs.getString("black_name", "Pemain Hitam") ?: "Pemain Hitam",
            player3Name = prefs.getString("player3_name", "Pemain 3") ?: "Pemain 3",
            player4Name = prefs.getString("player4_name", "Pemain 4") ?: "Pemain 4",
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
            .putString("white_name", s.whitePlayerName.trim().ifEmpty { "Pemain Putih" })
            .putString("black_name", s.blackPlayerName.trim().ifEmpty { "Pemain Hitam" })
            .putString("player3_name", s.player3Name.trim().ifEmpty { "Pemain 3" })
            .putString("player4_name", s.player4Name.trim().ifEmpty { "Pemain 4" })
            .putInt("time_minutes", s.timeControlMinutes)
            .putBoolean("tabletop_mode", s.tabletopMode)
            .putBoolean("sound_enabled", s.soundEnabled)
            .putBoolean("vibration_enabled", s.vibrationEnabled)
            .putBoolean("show_hints", s.showLegalHints)
            .putBoolean("show_coords", s.showCoordinates)
            .apply()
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
