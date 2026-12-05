package com.muzrc.caturmy.data

import android.content.Context
import com.muzrc.caturmy.chess.ChessAchievementRecord
import com.muzrc.caturmy.chess.ChessProfileData
import com.muzrc.caturmy.chess.ChessProgression
import com.muzrc.caturmy.dam.DamAchievementRecord
import com.muzrc.caturmy.dam.DamProfileData
import com.muzrc.caturmy.dam.DamProgression
import com.muzrc.caturmy.fighting.StickmanAchievementRecord
import com.muzrc.caturmy.fighting.StickmanProfileData
import com.muzrc.caturmy.mario.MarioLevels
import com.muzrc.caturmy.mario.MarioPower
import com.muzrc.caturmy.mario.MarioSaveData
import com.muzrc.caturmy.math.MathAchievementRecord
import com.muzrc.caturmy.math.MathProfileData
import com.muzrc.caturmy.snakes.SnakesAchievementRecord
import com.muzrc.caturmy.snakes.SnakesProfileData
import com.muzrc.caturmy.snakes.SnakesProgression
import com.muzrc.caturmy.wordsearch.WordSearchAchievementRecord
import com.muzrc.caturmy.wordsearch.WordSearchProfileData
import com.muzrc.caturmy.wordsearch.WordSearchProgression
import org.json.JSONArray
import org.json.JSONObject

object GameTypes {
    const val CHESS = "CHESS"
    const val SNAKES = "SNAKES"
    const val WORD_SEARCH = "WORD_SEARCH"
    const val DAM = "DAM"
    const val STICKMAN = "STICKMAN"
    const val MARIO = "MARIO"
    const val MATH = "MATH"
}

data class AppSettings(
    // Catur
    val chessWhiteName: String = "Pemain Putih",
    val chessBlackName: String = "Pemain Hitam",
    val chessVsBot: Boolean = false,
    val chessBotLevel: String = "MEDIUM",
    // Dam Ular (1-4)
    val snakesPlayer1Name: String = "Pemain 1",
    val snakesPlayer2Name: String = "Pemain 2",
    val snakesPlayer3Name: String = "Pemain 3",
    val snakesPlayer4Name: String = "Pemain 4",
    val snakesBotMask: Int = 0,
    // Cari Kata
    val wordSoloName: String = "Pemain Solo",
    val wordPlayer1Name: String = "Pemain 1",
    val wordPlayer2Name: String = "Pemain 2",
    val wordBotLevel: String = "MEDIUM",
    // Dam Merah & Hitam
    val damRedName: String = "Pemain Merah",
    val damBlackName: String = "Pemain Hitam",
    val damBoardSize: Int = 8,
    val damFlyingKing: Boolean = true,
    val damTabletopMode: Boolean = true,
    val damShowHints: Boolean = true,
    val damVsBot: Boolean = false,
    val damBotLevel: String = "MEDIUM",
    // Laga Lidi (Stickman Fight)
    val stickmanP1Name: String = "Pejuang Biru",
    val stickmanP2Name: String = "Pejuang Merah",
    val stickmanVsBot: Boolean = true,
    val stickmanBotLevel: String = "MEDIUM",
    val stickmanArena: String = "DOJO",
    // Super Mario
    val marioPlayerName: String = "Mario",
    val marioControlScale: Int = 1,
    val marioBgmEnabled: Boolean = true,
    // Tetapan umum & Catur
    val timeControlMinutes: Int = 10,
    val tabletopMode: Boolean = true,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val showLegalHints: Boolean = true,
    val showCoordinates: Boolean = true
) {
    val whitePlayerName: String get() = chessWhiteName
    val blackPlayerName: String get() = chessBlackName
}

data class MatchRecord(
    val id: Long,
    val gameType: String = GameTypes.CHESS,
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
        val rawDamSize = prefs.getInt("dam_board_size", 8)
        val validDamSize = if (rawDamSize in listOf(8, 10, 12)) rawDamSize else 8

        return AppSettings(
            chessWhiteName = prefs.getString("chess_white_name", oldWhite) ?: oldWhite,
            chessBlackName = prefs.getString("chess_black_name", oldBlack) ?: oldBlack,
            chessVsBot = prefs.getBoolean("chess_vs_bot", false),
            chessBotLevel = prefs.getString("chess_bot_level", "MEDIUM") ?: "MEDIUM",
            snakesPlayer1Name = prefs.getString("snakes_p1_name", "Pemain 1") ?: "Pemain 1",
            snakesPlayer2Name = prefs.getString("snakes_p2_name", "Pemain 2") ?: "Pemain 2",
            snakesPlayer3Name = prefs.getString("snakes_p3_name", prefs.getString("player3_name", "Pemain 3") ?: "Pemain 3") ?: "Pemain 3",
            snakesPlayer4Name = prefs.getString("snakes_p4_name", prefs.getString("player4_name", "Pemain 4") ?: "Pemain 4") ?: "Pemain 4",
            snakesBotMask = prefs.getInt("snakes_bot_mask", 0),
            wordSoloName = prefs.getString("ws_solo_name", "Pemain Solo") ?: "Pemain Solo",
            wordPlayer1Name = prefs.getString("ws_p1_name", "Pemain 1") ?: "Pemain 1",
            wordPlayer2Name = prefs.getString("ws_p2_name", "Pemain 2") ?: "Pemain 2",
            wordBotLevel = prefs.getString("ws_bot_level", "MEDIUM") ?: "MEDIUM",
            damRedName = prefs.getString("dam_red_name", "Pemain Merah") ?: "Pemain Merah",
            damBlackName = prefs.getString("dam_black_name", "Pemain Hitam") ?: "Pemain Hitam",
            damBoardSize = validDamSize,
            damFlyingKing = prefs.getBoolean("dam_flying_king", true),
            damTabletopMode = prefs.getBoolean("dam_tabletop_mode", true),
            damShowHints = prefs.getBoolean("dam_show_hints", true),
            damVsBot = prefs.getBoolean("dam_vs_bot", false),
            damBotLevel = prefs.getString("dam_bot_level", "MEDIUM") ?: "MEDIUM",
            stickmanP1Name = prefs.getString("sm_p1_name", "Pejuang Biru") ?: "Pejuang Biru",
            stickmanP2Name = prefs.getString("sm_p2_name", "Pejuang Merah") ?: "Pejuang Merah",
            stickmanVsBot = prefs.getBoolean("sm_vs_bot", true),
            stickmanBotLevel = prefs.getString("sm_bot_level", "MEDIUM") ?: "MEDIUM",
            stickmanArena = prefs.getString("sm_arena", "DOJO") ?: "DOJO",
            marioPlayerName = prefs.getString("mario_player_name", "Mario") ?: "Mario",
            marioControlScale = prefs.getInt("mario_ctrl_scale", 1).coerceIn(0, 2),
            marioBgmEnabled = prefs.getBoolean("mario_bgm_enabled", true),
            timeControlMinutes = prefs.getInt("time_minutes", 10),
            tabletopMode = prefs.getBoolean("tabletop_mode", true),
            soundEnabled = prefs.getBoolean("sound_enabled", true),
            vibrationEnabled = prefs.getBoolean("vibration_enabled", true),
            showLegalHints = prefs.getBoolean("show_hints", true),
            showCoordinates = prefs.getBoolean("show_coords", true)
        )
    }

    fun saveSettings(s: AppSettings) {
        val validDamSize = if (s.damBoardSize in listOf(8, 10, 12)) s.damBoardSize else 8
        prefs.edit()
            .putString("chess_white_name", s.chessWhiteName.trim().ifEmpty { "Pemain Putih" })
            .putString("chess_black_name", s.chessBlackName.trim().ifEmpty { "Pemain Hitam" })
            .putBoolean("chess_vs_bot", s.chessVsBot)
            .putString("chess_bot_level", s.chessBotLevel)
            .putString("snakes_p1_name", s.snakesPlayer1Name.trim().ifEmpty { "Pemain 1" })
            .putString("snakes_p2_name", s.snakesPlayer2Name.trim().ifEmpty { "Pemain 2" })
            .putString("snakes_p3_name", s.snakesPlayer3Name.trim().ifEmpty { "Pemain 3" })
            .putString("snakes_p4_name", s.snakesPlayer4Name.trim().ifEmpty { "Pemain 4" })
            .putInt("snakes_bot_mask", s.snakesBotMask)
            .putString("ws_solo_name", s.wordSoloName.trim().ifEmpty { "Pemain Solo" })
            .putString("ws_p1_name", s.wordPlayer1Name.trim().ifEmpty { "Pemain 1" })
            .putString("ws_p2_name", s.wordPlayer2Name.trim().ifEmpty { "Pemain 2" })
            .putString("ws_bot_level", s.wordBotLevel)
            .putString("dam_red_name", s.damRedName.trim().ifEmpty { "Pemain Merah" })
            .putString("dam_black_name", s.damBlackName.trim().ifEmpty { "Pemain Hitam" })
            .putInt("dam_board_size", validDamSize)
            .putBoolean("dam_flying_king", s.damFlyingKing)
            .putBoolean("dam_tabletop_mode", s.damTabletopMode)
            .putBoolean("dam_show_hints", s.damShowHints)
            .putBoolean("dam_vs_bot", s.damVsBot)
            .putString("dam_bot_level", s.damBotLevel)
            .putString("sm_p1_name", s.stickmanP1Name.trim().ifEmpty { "Pejuang Biru" })
            .putString("sm_p2_name", s.stickmanP2Name.trim().ifEmpty { "Pejuang Merah" })
            .putBoolean("sm_vs_bot", s.stickmanVsBot)
            .putString("sm_bot_level", s.stickmanBotLevel)
            .putString("sm_arena", s.stickmanArena)
            .putString("mario_player_name", s.marioPlayerName.trim().ifEmpty { "Mario" })
            .putInt("mario_ctrl_scale", s.marioControlScale.coerceIn(0, 2))
            .putBoolean("mario_bgm_enabled", s.marioBgmEnabled)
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

    fun loadChessProfiles(defaultName: String = "Pemain Putih"): List<ChessProfileData> {
        val fallbackName = defaultName.trim().ifEmpty { "Pemain Putih" }
        val raw = prefs.getString("chess_profiles_json", null)
        if (raw.isNullOrBlank()) {
            return listOf(ChessProfileData(id = "chess_default_1", name = fallbackName, avatarId = 0))
        }
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<ChessProfileData>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val achMap = mutableMapOf<String, ChessAchievementRecord>()
                val achObj = o.optJSONObject("achievements")
                if (achObj != null) {
                    val keys = achObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val item = achObj.optJSONObject(k)
                        if (item != null) {
                            achMap[k] = ChessAchievementRecord(
                                unlocked = item.optBoolean("unlocked", false),
                                claimed = item.optBoolean("claimed", false),
                                claimedAt = item.optLong("claimedAt", 0L)
                            )
                        }
                    }
                }
                val profile = ChessProfileData(
                    id = o.optString("id", "chess_p_$i").ifBlank { "chess_p_$i" },
                    name = o.optString("name", fallbackName).ifBlank { fallbackName },
                    avatarId = o.optInt("avatarId", 0),
                    wins = o.optInt("wins", 0).coerceAtLeast(0),
                    losses = o.optInt("losses", 0).coerceAtLeast(0),
                    draws = o.optInt("draws", 0).coerceAtLeast(0),
                    checkmateWins = o.optInt("checkmateWins", 0).coerceAtLeast(0),
                    fastCheckmateWins = o.optInt("fastCheckmateWins", 0).coerceAtLeast(0),
                    currentWinStreak = o.optInt("currentWinStreak", 0).coerceAtLeast(0),
                    bestWinStreak = o.optInt("bestWinStreak", 0).coerceAtLeast(0),
                    botEasyWins = o.optInt("botEasyWins", 0).coerceAtLeast(0),
                    botMediumWins = o.optInt("botMediumWins", 0).coerceAtLeast(0),
                    botHardWins = o.optInt("botHardWins", 0).coerceAtLeast(0),
                    castlesPerformed = o.optInt("castlesPerformed", 0).coerceAtLeast(0),
                    promotionsPerformed = o.optInt("promotionsPerformed", 0).coerceAtLeast(0),
                    totalCaptures = o.optInt("totalCaptures", 0).coerceAtLeast(0),
                    queenPreservedWins = o.optInt("queenPreservedWins", 0).coerceAtLeast(0),
                    achievements = achMap
                )
                list.add(ChessProgression.evaluateAchievements(profile))
            }
            if (list.isEmpty()) {
                listOf(ChessProfileData(id = "chess_default_1", name = fallbackName, avatarId = 0))
            } else {
                list
            }
        } catch (_: Exception) {
            listOf(ChessProfileData(id = "chess_default_1", name = fallbackName, avatarId = 0))
        }
    }

    fun saveChessProfiles(profiles: List<ChessProfileData>) {
        val arr = JSONArray()
        for (p in profiles) {
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name.trim().ifEmpty { "Pemain Catur" })
            o.put("avatarId", p.avatarId)
            o.put("wins", p.wins)
            o.put("losses", p.losses)
            o.put("draws", p.draws)
            o.put("checkmateWins", p.checkmateWins)
            o.put("fastCheckmateWins", p.fastCheckmateWins)
            o.put("currentWinStreak", p.currentWinStreak)
            o.put("bestWinStreak", p.bestWinStreak)
            o.put("botEasyWins", p.botEasyWins)
            o.put("botMediumWins", p.botMediumWins)
            o.put("botHardWins", p.botHardWins)
            o.put("castlesPerformed", p.castlesPerformed)
            o.put("promotionsPerformed", p.promotionsPerformed)
            o.put("totalCaptures", p.totalCaptures)
            o.put("queenPreservedWins", p.queenPreservedWins)
            val achObj = JSONObject()
            for ((k, rec) in p.achievements) {
                val item = JSONObject()
                item.put("unlocked", rec.unlocked)
                item.put("claimed", rec.claimed)
                item.put("claimedAt", rec.claimedAt)
                achObj.put(k, item)
            }
            o.put("achievements", achObj)
            arr.put(o)
        }
        prefs.edit().putString("chess_profiles_json", arr.toString()).apply()
    }

    fun loadActiveChessProfileId(): String {
        return prefs.getString("chess_active_profile_id", "chess_default_1") ?: "chess_default_1"
    }

    fun saveActiveChessProfileId(id: String) {
        prefs.edit().putString("chess_active_profile_id", id).apply()
    }

    fun loadDamProfiles(defaultName: String = "Pemain Merah"): List<DamProfileData> {
        val fallbackName = defaultName.trim().ifEmpty { "Pemain Merah" }
        val raw = prefs.getString("dam_profiles_json", null)
        if (raw.isNullOrBlank()) {
            return listOf(DamProfileData(id = "dam_default_1", name = fallbackName, avatarId = 0))
        }
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<DamProfileData>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val achMap = mutableMapOf<String, DamAchievementRecord>()
                val achObj = o.optJSONObject("achievements")
                if (achObj != null) {
                    val keys = achObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val item = achObj.optJSONObject(k)
                        if (item != null) {
                            achMap[k] = DamAchievementRecord(
                                unlocked = item.optBoolean("unlocked", false),
                                claimed = item.optBoolean("claimed", false),
                                claimedAt = item.optLong("claimedAt", 0L)
                            )
                        }
                    }
                }
                val profile = DamProfileData(
                    id = o.optString("id", "dam_p_$i").ifBlank { "dam_p_$i" },
                    name = o.optString("name", fallbackName).ifBlank { fallbackName },
                    avatarId = o.optInt("avatarId", 0),
                    wins = o.optInt("wins", 0).coerceAtLeast(0),
                    losses = o.optInt("losses", 0).coerceAtLeast(0),
                    draws = o.optInt("draws", 0).coerceAtLeast(0),
                    currentWinStreak = o.optInt("currentWinStreak", 0).coerceAtLeast(0),
                    bestWinStreak = o.optInt("bestWinStreak", 0).coerceAtLeast(0),
                    botEasyWins = o.optInt("botEasyWins", 0).coerceAtLeast(0),
                    botMediumWins = o.optInt("botMediumWins", 0).coerceAtLeast(0),
                    botHardWins = o.optInt("botHardWins", 0).coerceAtLeast(0),
                    kingsPromoted = o.optInt("kingsPromoted", 0).coerceAtLeast(0),
                    totalCaptures = o.optInt("totalCaptures", 0).coerceAtLeast(0),
                    bestChainCapture = o.optInt("bestChainCapture", 0).coerceAtLeast(0),
                    wins8x8 = o.optInt("wins8x8", 0).coerceAtLeast(0),
                    wins10x10 = o.optInt("wins10x10", 0).coerceAtLeast(0),
                    wins12x12 = o.optInt("wins12x12", 0).coerceAtLeast(0),
                    achievements = achMap
                )
                list.add(DamProgression.evaluateAchievements(profile))
            }
            if (list.isEmpty()) {
                listOf(DamProfileData(id = "dam_default_1", name = fallbackName, avatarId = 0))
            } else {
                list
            }
        } catch (_: Exception) {
            listOf(DamProfileData(id = "dam_default_1", name = fallbackName, avatarId = 0))
        }
    }

    fun saveDamProfiles(profiles: List<DamProfileData>) {
        val arr = JSONArray()
        for (p in profiles) {
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name.trim().ifEmpty { "Pemain Dam" })
            o.put("avatarId", p.avatarId)
            o.put("wins", p.wins)
            o.put("losses", p.losses)
            o.put("draws", p.draws)
            o.put("currentWinStreak", p.currentWinStreak)
            o.put("bestWinStreak", p.bestWinStreak)
            o.put("botEasyWins", p.botEasyWins)
            o.put("botMediumWins", p.botMediumWins)
            o.put("botHardWins", p.botHardWins)
            o.put("kingsPromoted", p.kingsPromoted)
            o.put("totalCaptures", p.totalCaptures)
            o.put("bestChainCapture", p.bestChainCapture)
            o.put("wins8x8", p.wins8x8)
            o.put("wins10x10", p.wins10x10)
            o.put("wins12x12", p.wins12x12)
            val achObj = JSONObject()
            for ((k, rec) in p.achievements) {
                val item = JSONObject()
                item.put("unlocked", rec.unlocked)
                item.put("claimed", rec.claimed)
                item.put("claimedAt", rec.claimedAt)
                achObj.put(k, item)
            }
            o.put("achievements", achObj)
            arr.put(o)
        }
        prefs.edit().putString("dam_profiles_json", arr.toString()).apply()
    }

    fun loadActiveDamProfileId(): String {
        return prefs.getString("dam_active_profile_id", "dam_default_1") ?: "dam_default_1"
    }

    fun saveActiveDamProfileId(id: String) {
        prefs.edit().putString("dam_active_profile_id", id).apply()
    }

    fun loadSnakesProfiles(defaultName: String = "Pemain 1"): List<SnakesProfileData> {
        val fallbackName = defaultName.trim().ifEmpty { "Pemain 1" }
        val raw = prefs.getString("snakes_profiles_json", null)
        if (raw.isNullOrBlank()) {
            return listOf(SnakesProfileData(id = "snakes_default_1", name = fallbackName, avatarId = 0))
        }
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<SnakesProfileData>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val achMap = mutableMapOf<String, SnakesAchievementRecord>()
                val achObj = o.optJSONObject("achievements")
                if (achObj != null) {
                    val keys = achObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val item = achObj.optJSONObject(k)
                        if (item != null) {
                            achMap[k] = SnakesAchievementRecord(
                                unlocked = item.optBoolean("unlocked", false),
                                claimed = item.optBoolean("claimed", false),
                                claimedAt = item.optLong("claimedAt", 0L)
                            )
                        }
                    }
                }
                val profile = SnakesProfileData(
                    id = o.optString("id", "snakes_p_$i").ifBlank { "snakes_p_$i" },
                    name = o.optString("name", fallbackName).ifBlank { fallbackName },
                    avatarId = o.optInt("avatarId", 0),
                    wins = o.optInt("wins", 0).coerceAtLeast(0),
                    losses = o.optInt("losses", 0).coerceAtLeast(0),
                    currentWinStreak = o.optInt("currentWinStreak", 0).coerceAtLeast(0),
                    bestWinStreak = o.optInt("bestWinStreak", 0).coerceAtLeast(0),
                    botWins = o.optInt("botWins", 0).coerceAtLeast(0),
                    wins3P = o.optInt("wins3P", 0).coerceAtLeast(0),
                    wins4P = o.optInt("wins4P", 0).coerceAtLeast(0),
                    totalLaddersClimbed = o.optInt("totalLaddersClimbed", 0).coerceAtLeast(0),
                    totalSnakesBitten = o.optInt("totalSnakesBitten", 0).coerceAtLeast(0),
                    totalSixesRolled = o.optInt("totalSixesRolled", 0).coerceAtLeast(0),
                    doubleSixCount = o.optInt("doubleSixCount", 0).coerceAtLeast(0),
                    kingSnakeComebackWins = o.optInt("kingSnakeComebackWins", 0).coerceAtLeast(0),
                    noSnakeWins = o.optInt("noSnakeWins", 0).coerceAtLeast(0),
                    fastWins = o.optInt("fastWins", 0).coerceAtLeast(0),
                    achievements = achMap
                )
                list.add(SnakesProgression.evaluateAchievements(profile))
            }
            if (list.isEmpty()) {
                listOf(SnakesProfileData(id = "snakes_default_1", name = fallbackName, avatarId = 0))
            } else {
                list
            }
        } catch (_: Exception) {
            listOf(SnakesProfileData(id = "snakes_default_1", name = fallbackName, avatarId = 0))
        }
    }

    fun saveSnakesProfiles(profiles: List<SnakesProfileData>) {
        val arr = JSONArray()
        for (p in profiles) {
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name.trim().ifEmpty { "Pemain 1" })
            o.put("avatarId", p.avatarId)
            o.put("wins", p.wins)
            o.put("losses", p.losses)
            o.put("currentWinStreak", p.currentWinStreak)
            o.put("bestWinStreak", p.bestWinStreak)
            o.put("botWins", p.botWins)
            o.put("wins3P", p.wins3P)
            o.put("wins4P", p.wins4P)
            o.put("totalLaddersClimbed", p.totalLaddersClimbed)
            o.put("totalSnakesBitten", p.totalSnakesBitten)
            o.put("totalSixesRolled", p.totalSixesRolled)
            o.put("doubleSixCount", p.doubleSixCount)
            o.put("kingSnakeComebackWins", p.kingSnakeComebackWins)
            o.put("noSnakeWins", p.noSnakeWins)
            o.put("fastWins", p.fastWins)
            val achObj = JSONObject()
            for ((k, rec) in p.achievements) {
                val item = JSONObject()
                item.put("unlocked", rec.unlocked)
                item.put("claimed", rec.claimed)
                item.put("claimedAt", rec.claimedAt)
                achObj.put(k, item)
            }
            o.put("achievements", achObj)
            arr.put(o)
        }
        prefs.edit().putString("snakes_profiles_json", arr.toString()).apply()
    }

    fun loadActiveSnakesProfileId(): String {
        return prefs.getString("snakes_active_profile_id", "snakes_default_1") ?: "snakes_default_1"
    }

    fun saveActiveSnakesProfileId(id: String) {
        prefs.edit().putString("snakes_active_profile_id", id).apply()
    }

    fun saveSnakesNamesAndBots(p1: String, p2: String, p3: String, p4: String, botMask: Int) {
        val current = loadSettings()
        saveSettings(
            current.copy(
                snakesPlayer1Name = p1.trim().ifEmpty { "Pemain 1" },
                snakesPlayer2Name = p2.trim().ifEmpty { "Pemain 2" },
                snakesPlayer3Name = p3.trim().ifEmpty { "Pemain 3" },
                snakesPlayer4Name = p4.trim().ifEmpty { "Pemain 4" },
                snakesBotMask = botMask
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

    fun saveWordBotLevel(level: String) {
        val current = loadSettings()
        saveSettings(current.copy(wordBotLevel = level))
    }

    fun saveDamNames(red: String, black: String) {
        val current = loadSettings()
        saveSettings(
            current.copy(
                damRedName = red.trim().ifEmpty { "Pemain Merah" },
                damBlackName = black.trim().ifEmpty { "Pemain Hitam" }
            )
        )
    }

    fun saveDamOptions(
        boardSize: Int,
        flyingKing: Boolean,
        tabletopMode: Boolean,
        showHints: Boolean,
        vsBot: Boolean,
        botLevel: String
    ) {
        val current = loadSettings()
        saveSettings(
            current.copy(
                damBoardSize = boardSize,
                damFlyingKing = flyingKing,
                damTabletopMode = tabletopMode,
                damShowHints = showHints,
                damVsBot = vsBot,
                damBotLevel = botLevel
            )
        )
    }

    fun saveStickmanNames(p1: String, p2: String) {
        val current = loadSettings()
        saveSettings(
            current.copy(
                stickmanP1Name = p1.trim().ifEmpty { "Pejuang Biru" },
                stickmanP2Name = p2.trim().ifEmpty { "Pejuang Merah" }
            )
        )
    }

    fun saveStickmanOptions(vsBot: Boolean, botLevel: String, arena: String) {
        val current = loadSettings()
        saveSettings(
            current.copy(
                stickmanVsBot = vsBot,
                stickmanBotLevel = botLevel,
                stickmanArena = arena
            )
        )
    }

    fun saveMarioOptions(
        playerName: String,
        controlScale: Int,
        bgmEnabled: Boolean = loadSettings().marioBgmEnabled
    ) {
        val current = loadSettings()
        saveSettings(
            current.copy(
                marioPlayerName = playerName.trim().ifEmpty { "Mario" },
                marioControlScale = controlScale.coerceIn(0, 2),
                marioBgmEnabled = bgmEnabled
            )
        )
    }

    fun loadMarioSave(): MarioSaveData {
        val raw = prefs.getString("mario_save_json", null) ?: return MarioSaveData(exists = false)
        return try {
            val o = JSONObject(raw)
            if (!o.optBoolean("exists", false)) return MarioSaveData(exists = false)
            MarioSaveData(
                exists = true,
                levelIndex = o.optInt("levelIndex", 0).coerceIn(0, MarioLevels.TOTAL_LEVELS - 1),
                lives = o.optInt("lives", 3).coerceAtLeast(1),
                coins = o.optInt("coins", 0).coerceAtLeast(0),
                score = o.optInt("score", 0).coerceAtLeast(0),
                power = MarioPower.fromCode(o.optString("power", "SMALL")),
                playerX = o.optDouble("playerX", 2.5).toFloat(),
                playerY = o.optDouble("playerY", 9.0).toFloat(),
                timestamp = o.optLong("timestamp", 0L)
            )
        } catch (_: Exception) {
            MarioSaveData(exists = false)
        }
    }

    fun saveMarioSave(data: MarioSaveData) {
        val o = JSONObject()
        o.put("exists", data.exists)
        o.put("levelIndex", data.levelIndex.coerceIn(0, MarioLevels.TOTAL_LEVELS - 1))
        o.put("lives", data.lives)
        o.put("coins", data.coins)
        o.put("score", data.score)
        o.put("power", data.power.code)
        o.put("playerX", data.playerX.toDouble())
        o.put("playerY", data.playerY.toDouble())
        o.put("timestamp", data.timestamp)
        prefs.edit().putString("mario_save_json", o.toString()).apply()
    }

    fun clearMarioSave() {
        prefs.edit().remove("mario_save_json").apply()
    }

    fun loadMarioBestScores(totalLevels: Int = MarioLevels.TOTAL_LEVELS): List<Int> {
        return List(totalLevels.coerceAtLeast(1)) { idx ->
            prefs.getInt("mario_best_$idx", 0)
        }
    }

    fun updateMarioBestScore(levelIndex: Int, score: Int) {
        val safeIdx = levelIndex.coerceIn(0, MarioLevels.TOTAL_LEVELS - 1)
        val key = "mario_best_$safeIdx"
        val prev = prefs.getInt(key, 0)
        if (score > prev) {
            prefs.edit().putInt(key, score).apply()
        }
    }

    fun loadMarioMaxUnlockedLevel(): Int {
        return prefs.getInt("mario_max_unlocked_level", 0)
            .coerceIn(0, MarioLevels.TOTAL_LEVELS - 1)
    }

    fun unlockMarioLevel(levelIndex: Int): Int {
        val target = levelIndex.coerceIn(0, MarioLevels.TOTAL_LEVELS - 1)
        val current = loadMarioMaxUnlockedLevel()
        val nextMax = maxOf(current, target)
        if (nextMax > current) {
            prefs.edit().putInt("mario_max_unlocked_level", nextMax).apply()
        }
        return nextMax
    }

    fun resetMarioUnlockedProgress() {
        prefs.edit()
            .putInt("mario_max_unlocked_level", 0)
            .remove("mario_save_json")
            .apply()
    }

    fun loadStickmanProfiles(defaultName: String = "Pejuang Biru"): List<StickmanProfileData> {
        val raw = prefs.getString("sm_profiles_json", null)
        if (raw.isNullOrBlank()) {
            return listOf(StickmanProfileData(id = "default_p1", name = defaultName.trim().ifEmpty { "Pejuang Biru" }))
        }
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<StickmanProfileData>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val achMap = mutableMapOf<String, StickmanAchievementRecord>()
                val achObj = o.optJSONObject("achievements")
                if (achObj != null) {
                    val keys = achObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val item = achObj.optJSONObject(k)
                        if (item != null) {
                            achMap[k] = StickmanAchievementRecord(
                                unlocked = item.optBoolean("unlocked", false),
                                claimed = item.optBoolean("claimed", false),
                                claimedAt = item.optLong("claimedAt", 0L)
                            )
                        }
                    }
                }
                val arenasSet = mutableSetOf<String>()
                val arenasArr = o.optJSONArray("arenasWonCodes")
                if (arenasArr != null) {
                    for (j in 0 until arenasArr.length()) {
                        val code = arenasArr.optString(j, "")
                        if (code.isNotBlank()) arenasSet.add(code)
                    }
                }
                list.add(
                    StickmanProfileData(
                        id = o.optString("id", "p_$i").ifBlank { "p_$i" },
                        name = o.optString("name", "Pejuang").ifBlank { "Pejuang" },
                        avatarId = o.optInt("avatarId", 0),
                        wins = o.optInt("wins", 0).coerceAtLeast(0),
                        losses = o.optInt("losses", 0).coerceAtLeast(0),
                        currentWinStreak = o.optInt("currentWinStreak", 0).coerceAtLeast(0),
                        bestWinStreak = o.optInt("bestWinStreak", 0).coerceAtLeast(0),
                        totalHits = o.optInt("totalHits", 0).coerceAtLeast(0),
                        bestBlocksInMatch = o.optInt("bestBlocksInMatch", 0).coerceAtLeast(0),
                        arenasWonCodes = arenasSet,
                        achievements = achMap
                    )
                )
            }
            if (list.isEmpty()) listOf(StickmanProfileData(id = "default_p1", name = defaultName)) else list
        } catch (_: Exception) {
            listOf(StickmanProfileData(id = "default_p1", name = defaultName))
        }
    }

    fun saveStickmanProfiles(profiles: List<StickmanProfileData>) {
        val arr = JSONArray()
        for (p in profiles) {
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name.trim().ifEmpty { "Pejuang" })
            o.put("avatarId", p.avatarId)
            o.put("wins", p.wins)
            o.put("losses", p.losses)
            o.put("currentWinStreak", p.currentWinStreak)
            o.put("bestWinStreak", p.bestWinStreak)
            o.put("totalHits", p.totalHits)
            o.put("bestBlocksInMatch", p.bestBlocksInMatch)
            val arenasArr = JSONArray()
            p.arenasWonCodes.forEach { arenasArr.put(it) }
            o.put("arenasWonCodes", arenasArr)
            val achObj = JSONObject()
            for ((k, rec) in p.achievements) {
                val item = JSONObject()
                item.put("unlocked", rec.unlocked)
                item.put("claimed", rec.claimed)
                item.put("claimedAt", rec.claimedAt)
                achObj.put(k, item)
            }
            o.put("achievements", achObj)
            arr.put(o)
        }
        prefs.edit().putString("sm_profiles_json", arr.toString()).apply()
    }

    fun loadActiveStickmanProfileId(): String {
        return prefs.getString("sm_active_profile_id", "default_p1") ?: "default_p1"
    }

    fun saveActiveStickmanProfileId(id: String) {
        prefs.edit().putString("sm_active_profile_id", id).apply()
    }

    fun loadMathProfile(): MathProfileData {
        val raw = prefs.getString("math_profile_json", null) ?: return MathProfileData()
        return try {
            val o = JSONObject(raw)
            val achMap = mutableMapOf<String, MathAchievementRecord>()
            val achObj = o.optJSONObject("achievements")
            if (achObj != null) {
                val keys = achObj.keys()
                while (keys.hasNext()) {
                    val k = keys.next()
                    val item = achObj.optJSONObject(k)
                    if (item != null) {
                        achMap[k] = MathAchievementRecord(
                            unlocked = item.optBoolean("unlocked", false),
                            claimed = item.optBoolean("claimed", false),
                            claimedAt = item.optLong("claimedAt", 0L)
                        )
                    }
                }
            }
            MathProfileData(
                playerName = o.optString("playerName", "Adik Pintar").ifBlank { "Adik Pintar" },
                avatarId = o.optInt("avatarId", 0),
                totalCorrectAllTime = o.optInt("totalCorrectAllTime", 0).coerceAtLeast(0),
                totalGamesCompleted = o.optInt("totalGamesCompleted", 0).coerceAtLeast(0),
                bestStreakAllTime = o.optInt("bestStreakAllTime", 0).coerceAtLeast(0),
                bestBlitzCorrect = o.optInt("bestBlitzCorrect", 0).coerceAtLeast(0),
                bestHardScore = o.optInt("bestHardScore", 0).coerceAtLeast(0),
                achievements = achMap
            )
        } catch (_: Exception) {
            MathProfileData()
        }
    }

    fun saveMathProfile(profile: MathProfileData) {
        val o = JSONObject()
        o.put("playerName", profile.playerName.trim().ifEmpty { "Adik Pintar" })
        o.put("avatarId", profile.avatarId)
        o.put("totalCorrectAllTime", profile.totalCorrectAllTime)
        o.put("totalGamesCompleted", profile.totalGamesCompleted)
        o.put("bestStreakAllTime", profile.bestStreakAllTime)
        o.put("bestBlitzCorrect", profile.bestBlitzCorrect)
        o.put("bestHardScore", profile.bestHardScore)
        val achObj = JSONObject()
        for ((k, rec) in profile.achievements) {
            val item = JSONObject()
            item.put("unlocked", rec.unlocked)
            item.put("claimed", rec.claimed)
            item.put("claimedAt", rec.claimedAt)
            achObj.put(k, item)
        }
        o.put("achievements", achObj)
        prefs.edit().putString("math_profile_json", o.toString()).apply()
    }

    fun loadWordSearchProfiles(defaultName: String = "Pemain Solo"): List<WordSearchProfileData> {
        val fallbackName = defaultName.trim().ifEmpty { "Pemain Solo" }
        val raw = prefs.getString("wordsearch_profiles_json", null)
        if (raw.isNullOrBlank()) {
            return listOf(WordSearchProfileData(id = "wordsearch_default_1", name = fallbackName, avatarId = 0))
        }
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<WordSearchProfileData>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val achMap = mutableMapOf<String, WordSearchAchievementRecord>()
                val achObj = o.optJSONObject("achievements")
                if (achObj != null) {
                    val keys = achObj.keys()
                    while (keys.hasNext()) {
                        val k = keys.next()
                        val item = achObj.optJSONObject(k)
                        if (item != null) {
                            achMap[k] = WordSearchAchievementRecord(
                                unlocked = item.optBoolean("unlocked", false),
                                claimed = item.optBoolean("claimed", false),
                                claimedAt = item.optLong("claimedAt", 0L)
                            )
                        }
                    }
                }
                val catSet = mutableSetOf<String>()
                val catArr = o.optJSONArray("categoriesClearedCodes")
                if (catArr != null) {
                    for (c in 0 until catArr.length()) {
                        val code = catArr.optString(c, "").trim()
                        if (code.isNotEmpty()) catSet.add(code)
                    }
                }
                val profile = WordSearchProfileData(
                    id = o.optString("id", "wordsearch_p_$i").ifBlank { "wordsearch_p_$i" },
                    name = o.optString("name", fallbackName).ifBlank { fallbackName },
                    avatarId = o.optInt("avatarId", 0),
                    wins = o.optInt("wins", 0).coerceAtLeast(0),
                    losses = o.optInt("losses", 0).coerceAtLeast(0),
                    draws = o.optInt("draws", 0).coerceAtLeast(0),
                    soloClears = o.optInt("soloClears", 0).coerceAtLeast(0),
                    noHintClears = o.optInt("noHintClears", 0).coerceAtLeast(0),
                    fastClears = o.optInt("fastClears", 0).coerceAtLeast(0),
                    currentWinStreak = o.optInt("currentWinStreak", 0).coerceAtLeast(0),
                    bestWinStreak = o.optInt("bestWinStreak", 0).coerceAtLeast(0),
                    easyClears = o.optInt("easyClears", 0).coerceAtLeast(0),
                    mediumClears = o.optInt("mediumClears", 0).coerceAtLeast(0),
                    hardClears = o.optInt("hardClears", 0).coerceAtLeast(0),
                    botEasyWins = o.optInt("botEasyWins", 0).coerceAtLeast(0),
                    botMediumWins = o.optInt("botMediumWins", 0).coerceAtLeast(0),
                    botHardWins = o.optInt("botHardWins", 0).coerceAtLeast(0),
                    bmClears = o.optInt("bmClears", 0).coerceAtLeast(0),
                    enClears = o.optInt("enClears", 0).coerceAtLeast(0),
                    totalWordsFound = o.optInt("totalWordsFound", 0).coerceAtLeast(0),
                    bestTimeSeconds = o.optInt("bestTimeSeconds", 0).coerceAtLeast(0),
                    categoriesClearedCodes = catSet,
                    achievements = achMap
                )
                list.add(WordSearchProgression.evaluateAchievements(profile))
            }
            if (list.isEmpty()) {
                listOf(WordSearchProfileData(id = "wordsearch_default_1", name = fallbackName, avatarId = 0))
            } else {
                list
            }
        } catch (_: Exception) {
            listOf(WordSearchProfileData(id = "wordsearch_default_1", name = fallbackName, avatarId = 0))
        }
    }

    fun saveWordSearchProfiles(profiles: List<WordSearchProfileData>) {
        val arr = JSONArray()
        for (p in profiles) {
            val o = JSONObject()
            o.put("id", p.id)
            o.put("name", p.name)
            o.put("avatarId", p.avatarId)
            o.put("wins", p.wins)
            o.put("losses", p.losses)
            o.put("draws", p.draws)
            o.put("soloClears", p.soloClears)
            o.put("noHintClears", p.noHintClears)
            o.put("fastClears", p.fastClears)
            o.put("currentWinStreak", p.currentWinStreak)
            o.put("bestWinStreak", p.bestWinStreak)
            o.put("easyClears", p.easyClears)
            o.put("mediumClears", p.mediumClears)
            o.put("hardClears", p.hardClears)
            o.put("botEasyWins", p.botEasyWins)
            o.put("botMediumWins", p.botMediumWins)
            o.put("botHardWins", p.botHardWins)
            o.put("bmClears", p.bmClears)
            o.put("enClears", p.enClears)
            o.put("totalWordsFound", p.totalWordsFound)
            o.put("bestTimeSeconds", p.bestTimeSeconds)
            val catArr = JSONArray()
            for (c in p.categoriesClearedCodes) {
                catArr.put(c)
            }
            o.put("categoriesClearedCodes", catArr)
            val achObj = JSONObject()
            for ((k, rec) in p.achievements) {
                val item = JSONObject()
                item.put("unlocked", rec.unlocked)
                item.put("claimed", rec.claimed)
                item.put("claimedAt", rec.claimedAt)
                achObj.put(k, item)
            }
            o.put("achievements", achObj)
            arr.put(o)
        }
        prefs.edit().putString("wordsearch_profiles_json", arr.toString()).apply()
    }

    fun loadActiveWordSearchProfileId(): String {
        return prefs.getString("wordsearch_active_profile_id", "wordsearch_default_1") ?: "wordsearch_default_1"
    }

    fun saveActiveWordSearchProfileId(id: String) {
        prefs.edit().putString("wordsearch_active_profile_id", id).apply()
    }

    fun loadHistory(): List<MatchRecord> {
        val raw = prefs.getString("match_history_json", "[]") ?: "[]"
        return try {
            val arr = JSONArray(raw)
            val list = mutableListOf<MatchRecord>()
            for (i in 0 until arr.length()) {
                val o = arr.getJSONObject(i)
                val whiteName = o.optString("whiteName", "Putih")
                val storedType = o.optString("gameType", "")
                val resolvedType = if (storedType.isNotBlank()) storedType else inferGameType(whiteName)
                list.add(
                    MatchRecord(
                        id = o.optLong("id", i.toLong()),
                        gameType = resolvedType,
                        whiteName = whiteName,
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
        saveHistoryList(current.take(100))
    }

    fun clearHistoryForGame(gameType: String) {
        val remaining = loadHistory().filter { it.gameType != gameType }
        saveHistoryList(remaining)
    }

    fun clearHistory() {
        prefs.edit().putString("match_history_json", "[]").apply()
    }

    private fun saveHistoryList(records: List<MatchRecord>) {
        val arr = JSONArray()
        for (item in records) {
            val o = JSONObject()
            o.put("id", item.id)
            o.put("gameType", item.gameType)
            o.put("whiteName", item.whiteName)
            o.put("blackName", item.blackName)
            o.put("resultText", item.resultText)
            o.put("totalMoves", item.totalMoves)
            o.put("timestamp", item.timestamp)
            arr.put(o)
        }
        prefs.edit().putString("match_history_json", arr.toString()).apply()
    }

    private fun inferGameType(whiteName: String): String {
        return when {
            whiteName.startsWith("[Dam Ular]") -> GameTypes.SNAKES
            whiteName.startsWith("[Cari Kata]") || whiteName.startsWith("[Word Search]") -> GameTypes.WORD_SEARCH
            whiteName.startsWith("[Dam]") -> GameTypes.DAM
            whiteName.startsWith("[Laga Lidi]") -> GameTypes.STICKMAN
            whiteName.startsWith("[Super Mario]") -> GameTypes.MARIO
            whiteName.startsWith("[Matematik]") -> GameTypes.MATH
            else -> GameTypes.CHESS
        }
    }
}
