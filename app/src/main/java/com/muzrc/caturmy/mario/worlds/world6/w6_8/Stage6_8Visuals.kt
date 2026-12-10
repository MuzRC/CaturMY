package com.muzrc.caturmy.mario.worlds.world6.w6_8

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.muzrc.caturmy.mario.MarioLevels
import kotlin.math.sin

internal object Stage6_8Visuals {

    val accentColor = Color(0xFFFF6D00)
    val castleColor = Color(0xFF4E1108)
    val brickColor = Color(0xFF5D2618)
    val hardBlockColor = Color(0xFF78909C)

    fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        val floorY = (MarioLevels.ROWS - 2) * tilePx

        // Langit vulkanik merah menyala & jerebu bara
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF120304), Color(0xFF4A0C08), Color(0xFFA62608), Color(0xFFE65100))
            ),
            size = size
        )

        // Rangka menara gantung besi jambatan ekspres parallax
        val towerSpan = tilePx * 15f
        val towerShift = (camX * tilePx * 0.34f) % towerSpan
        val glow = 0.55f + 0.35f * sin(animTime * 5.6f)

        for (i in -1..4) {
            val tx = i * towerSpan - towerShift
            val topY = tilePx * 1.4f
            // Tiang keluli berkembar menara jambatan
            drawRect(Color(0xCC1E242B), Offset(tx, topY), Size(tilePx * 1.1f, floorY - topY))
            drawRect(Color(0xCC1E242B), Offset(tx + tilePx * 2.2f, topY), Size(tilePx * 1.1f, floorY - topY))
            // Palang X besi pada menara
            drawLine(Color(0x9937474F), Offset(tx + tilePx * 0.55f, topY + tilePx), Offset(tx + tilePx * 2.75f, topY + tilePx * 4f), strokeWidth = 3.5f)
            drawLine(Color(0x9937474F), Offset(tx + tilePx * 2.75f, topY + tilePx), Offset(tx + tilePx * 0.55f, topY + tilePx * 4f), strokeWidth = 3.5f)
            // Garis pantulan api magma di tepi tiang
            drawLine(Color(0xFFFF6D00).copy(alpha = 0.65f * glow), Offset(tx + tilePx * 1.1f, topY), Offset(tx + tilePx * 1.1f, floorY), strokeWidth = 2.2f)

            // Kabel gantung melengkung ke menara sebelah
            val cable = Path().apply {
                moveTo(tx + tilePx * 2.75f, topY + tilePx * 0.4f)
                quadraticTo(tx + towerSpan * 0.56f, floorY - tilePx * 3.0f, tx + towerSpan + tilePx * 0.55f, topY + tilePx * 0.4f)
            }
            drawPath(cable, Color(0xAA263238), style = Stroke(width = 4.5f))
            drawPath(cable, Color(0x66FFAB40), style = Stroke(width = 1.6f))

            // Lampu amaran jingga di puncak menara jambatan
            drawCircle(Color(0xFFFF6D00).copy(alpha = 0.45f * glow), radius = tilePx * 0.95f, center = Offset(tx + tilePx * 1.65f, topY))
            drawCircle(Color(0xFFFFF59D), radius = tilePx * 0.25f, center = Offset(tx + tilePx * 1.65f, topY))
        }
    }

    fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        // Lautan magma menggelegak laju di bawah jambatan besi
        val magmaTop = (MarioLevels.ROWS - 1.34f) * tilePx
        val wave = sin(animTime * 8.2f) * (tilePx * 0.11f)
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xEEFFF176), Color(0xEEFF3D00), Color(0xFF7F0000))),
            topLeft = Offset(0f, magmaTop + wave),
            size = Size(size.width, size.height - magmaTop + tilePx)
        )
        drawLine(Color(0xEEFFFFFF), Offset(0f, magmaTop + wave + 2.5f), Offset(size.width, magmaTop + wave + 2.5f), strokeWidth = 3f)
    }

    fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        drawRect(Color(0xFF263238), Offset(px, py), Size(s + 1f, s + 1f))
        drawRect(Color(0xFF37474F), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
        drawRect(Color(0xFF546E7A), Offset(px, py), Size(s + 1f, s * 0.22f))
        drawLine(Color(0xFFFF6D00), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
    }

    fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean {
        drawLine(
            color = col,
            start = Offset(px - s * 1.8f, py),
            end = Offset(px + s * 1.8f, py),
            strokeWidth = (s * 0.45f).coerceAtLeast(2.2f),
            cap = StrokeCap.Round
        )
        return true
    }
}
