package com.muzrc.caturmy.mario.worlds.world6.w6_4

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.muzrc.caturmy.mario.MarioLevels
import kotlin.math.cos
import kotlin.math.sin

internal object Stage6_4Visuals {

    val accentColor = Color(0xFFFFC107)
    val castleColor = Color(0xFF8C5600)
    val brickColor = Color(0xFFD48B14)
    val hardBlockColor = Color(0xFFE6A82E)

    fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        val floorY = (MarioLevels.ROWS - 2) * tilePx

        // Dalaman gua sarang lebah ambar hangat
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF1F1004), Color(0xFF472408), Color(0xFF783E0A))
            ),
            size = size
        )

        // Corak sel heksagon sarang lebah bercahaya parallax
        val hexR = tilePx * 1.45f
        val colStep = hexR * 1.75f
        val rowStep = hexR * 1.55f
        val shiftX = (camX * tilePx * 0.25f) % colStep
        val glow = 0.55f + 0.30f * sin(animTime * 2.8f)

        val colsCount = (size.width / colStep).toInt() + 4
        val rowsCount = (floorY / rowStep).toInt() + 2
        for (r in 0..rowsCount) {
            val cy = r * rowStep + tilePx * 0.8f
            val rowOffset = if (r % 2 == 0) 0f else colStep * 0.5f
            for (c in -1..colsCount) {
                val cx = c * colStep + rowOffset - shiftX
                val hex = Path().apply {
                    for (k in 0 until 6) {
                        val ang = (k * 60.0 - 30.0) * (Math.PI / 180.0)
                        val vx = cx + (cos(ang) * hexR * 0.88).toFloat()
                        val vy = cy + (sin(ang) * hexR * 0.88).toFloat()
                        if (k == 0) moveTo(vx, vy) else lineTo(vx, vy)
                    }
                    close()
                }
                val isLit = Math.floorMod(c * 3 + r * 5, 4) == 0
                if (isLit) {
                    drawPath(hex, Color(0xFFFFC107).copy(alpha = 0.16f * glow))
                }
                drawPath(hex, Color(0x55FFB300), style = Stroke(width = 2.2f))
            }
        }

        // Titisan madu emas menitis dari siling gua parallax
        val dripSpan = tilePx * 9f
        val dripShift = (camX * tilePx * 0.34f) % dripSpan
        for (i in -1..6) {
            val dx = i * dripSpan - dripShift + tilePx * 2f
            val dripLen = tilePx * (1.6f + (Math.floorMod(i, 3)) * 0.65f) + sin(animTime * 2.2f + i) * tilePx * 0.18f
            drawRect(Color(0xCCFFB300), Offset(dx - tilePx * 0.22f, 0f), Size(tilePx * 0.44f, dripLen))
            drawCircle(Color(0xEEFFD54F), radius = tilePx * 0.30f, center = Offset(dx, dripLen))
        }
    }

    fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        // Tasik madu emas pekat beralun perlahan di dasar jurang
        val honeyTop = (MarioLevels.ROWS - 1.25f) * tilePx
        val wave = sin(animTime * 3.0f) * (tilePx * 0.08f)
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xEEFFD54F), Color(0xEEFF8F00), Color(0xFF5D2D00))),
            topLeft = Offset(0f, honeyTop + wave),
            size = Size(size.width, size.height - honeyTop + tilePx)
        )
        drawLine(Color(0xEEFFF8E1), Offset(0f, honeyTop + wave + 2.5f), Offset(size.width, honeyTop + wave + 2.5f), strokeWidth = 3f)
    }

    fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        drawRect(Color(0xFF6B3A0A), Offset(px, py), Size(s + 1f, s + 1f))
        drawRect(Color(0xFF8C4E0E), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
        drawRect(Color(0xFFFFB300), Offset(px, py), Size(s + 1f, s * 0.28f))
        drawRect(Color(0xFFFFE082), Offset(px, py), Size(s + 1f, s * 0.11f))
    }

    fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean {
        drawCircle(col.copy(alpha = alpha * 0.42f), radius = s * 1.30f, center = Offset(px, py))
        drawCircle(col, radius = s * 0.56f, center = Offset(px, py))
        return true
    }
}
