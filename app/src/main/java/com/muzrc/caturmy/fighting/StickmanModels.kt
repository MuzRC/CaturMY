package com.muzrc.caturmy.fighting

import androidx.compose.ui.graphics.Color
import com.muzrc.caturmy.bot.BotDifficulty

enum class ArenaTheme(val code: String, val label: String) {
    DOJO("DOJO", "Senja Dojo"),
    CYBER("CYBER", "Cyber Neon"),
    MOUNTAIN("MOUNTAIN", "Puncak Gunung");

    companion object {
        fun fromCode(code: String?): ArenaTheme = entries.firstOrNull { it.code == code } ?: DOJO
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

data class FighterState(
    val id: Int,
    val x: Float,
    val y: Float, // 0f = atas lantai, nilai positif = tinggi di udara
    val vx: Float = 0f,
    val vy: Float = 0f,
    val facing: Int = 1, // 1 = kanan, -1 = kiri
    val hp: Int = 100,
    val energy: Float = 25f, // 0f..100f
    val action: FighterAction = FighterAction.IDLE,
    val actionTimer: Float = 0f,
    val actionDuration: Float = 0f,
    val hasHitThisAction: Boolean = false,
    val walkPhase: Float = 0f,
    val hurtFlash: Float = 0f,
    val color: Color
)

data class EnergyOrb(
    val id: Long,
    val ownerId: Int,
    val x: Float,
    val y: Float,
    val vx: Float,
    val color: Color,
    val life: Float = 2.0f
)

data class HitSpark(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val color: Color,
    val radius: Float,
    val life: Float,
    val maxLife: Float
)

data class StickmanUiState(
    val p1: FighterState = FighterState(id = 1, x = 250f, y = 0f, facing = 1, color = Color(0xFF00E5FF)),
    val p2: FighterState = FighterState(id = 2, x = 750f, y = 0f, facing = -1, color = Color(0xFFFF3D57)),
    val orbs: List<EnergyOrb> = emptyList(),
    val sparks: List<HitSpark> = emptyList(),
    val p1Name: String = "Pejuang Biru",
    val p2Name: String = "Pejuang Merah",
    val vsBot: Boolean = true,
    val botDifficulty: BotDifficulty = BotDifficulty.MEDIUM,
    val arenaTheme: ArenaTheme = ArenaTheme.DOJO,
    val roundNumber: Int = 1,
    val p1RoundsWon: Int = 0,
    val p2RoundsWon: Int = 0,
    val totalHitsLanded: Int = 0,
    val screenShake: Float = 0f,
    val bannerText: String? = "PUSINGAN 1 • LAWAN!",
    val bannerTimer: Float = 1.4f,
    val isRoundOver: Boolean = false,
    val isMatchOver: Boolean = false,
    val matchWinnerId: Int? = null
)
