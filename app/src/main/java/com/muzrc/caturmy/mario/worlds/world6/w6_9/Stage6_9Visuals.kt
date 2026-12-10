package com.muzrc.caturmy.mario.worlds.world6.w6_9

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.muzrc.caturmy.mario.MarioLevels
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal object Stage6_9Visuals {

    val accentColor = Color(0xFFFFD54F)
    val castleColor = Color(0xFF1A142E)
    val brickColor = Color(0xFF2B2246)
    val hardBlockColor = Color(0xFFD4A024)

    fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        val floorY = (MarioLevels.ROWS - 2) * tilePx

        // Langit cakerawala abadi hitam-nila-emas
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF04030A), Color(0xFF120C24), Color(0xFF2B1C10))
            ),
            size = size
        )

        // Bintang emas & putih berkelip di latar jauh
        val starSpan = tilePx * 13f
        val starShift = (camX * tilePx * 0.14f) % starSpan
        for (i in -1..5) {
            val sx = i * starSpan - starShift
            for (k in 0..6) {
                val px = sx + ((k * 3.3f) % 12.2f) * tilePx
                val py = (0.7f + ((k * 2.1f + i * 1.7f) % 8.6f)) * tilePx
                val tw = 0.40f + 0.60f * abs(sin(animTime * 3.0f + i + k))
                val sCol = if (k % 2 == 0) Color(0xFFFFE082) else Color(0xFFFFFFFF)
                drawCircle(sCol.copy(alpha = tw), radius = if (k % 3 == 0) 2.8f else 1.8f, center = Offset(px, py))
            }
        }

        // Gelang Masa Abadi Gergasi berputar di tengah langit singgahsana
        val cx = size.width * 0.64f
        val cy = tilePx * 3.9f
        val pulse = 1.0f + sin(animTime * 2.8f) * 0.05f
        val outerR = tilePx * 3.4f * pulse

        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x66FFF8E1), Color(0x44FFD54F), Color(0x00000000)),
                center = Offset(cx, cy),
                radius = outerR * 1.35f
            ),
            radius = outerR * 1.35f,
            center = Offset(cx, cy)
        )
        drawCircle(Color(0xCCFFD54F), radius = outerR, center = Offset(cx, cy), style = Stroke(width = 3.5f))
        drawCircle(Color(0x99FFFFFF), radius = outerR * 0.76f, center = Offset(cx, cy), style = Stroke(width = 2.4f))
        drawCircle(Color(0x66FFD54F), radius = outerR * 0.50f, center = Offset(cx, cy), style = Stroke(width = 2.0f))

        // 12 tanda jam masa cakerawala berputar perlahan
        for (t in 0 until 12) {
            val ang = animTime * 0.42f + t * (6.2831855f / 12f)
            val ix = cx + cos(ang) * (outerR * 0.78f)
            val iy = cy + sin(ang) * (outerR * 0.78f)
            val ox = cx + cos(ang) * outerR
            val oy = cy + sin(ang) * outerR
            drawLine(Color(0xDDFFD54F), Offset(ix, iy), Offset(ox, oy), strokeWidth = 2.8f, cap = StrokeCap.Round)
        }
        // Jarum masa emas berpusing
        val handAng = animTime * 1.45f
        drawLine(
            color = Color(0xEEFFFFFF),
            start = Offset(cx, cy),
            end = Offset(cx + cos(handAng) * (outerR * 0.72f), cy + sin(handAng) * (outerR * 0.72f)),
            strokeWidth = 3.2f,
            cap = StrokeCap.Round
        )
        drawCircle(Color(0xFFFFF8E1), radius = tilePx * 0.34f, center = Offset(cx, cy))

        // Kilat keemasan berkala merentasi langit singgahsana
        val flashPhase = sin(animTime * 2.2f) * sin(animTime * 7.3f)
        if (flashPhase > 0.87f) {
            drawRect(Color(0x28FFE082), size = size)
            val bx = size.width * 0.28f
            val bolt = Path().apply {
                moveTo(bx, 0f)
                lineTo(bx + tilePx * 0.85f, tilePx * 2.5f)
                lineTo(bx - tilePx * 0.35f, tilePx * 3.3f)
                lineTo(bx + tilePx * 0.95f, tilePx * 6.8f)
            }
            drawPath(bolt, Color(0xEEFFF8E1), style = Stroke(width = 4.2f))
        }

        // Tiang Istana Obsidian & Emas menjulang tinggi parallax
        val pSpan = tilePx * 12f
        val pShift = (camX * tilePx * 0.36f) % pSpan
        for (i in -1..5) {
            val px = i * pSpan - pShift
            val pH = tilePx * (if (i % 2 == 0) 7.4f else 6.0f)
            drawRect(Color(0xCC0D0A1A), Offset(px, floorY - pH), Size(tilePx * 2.3f, pH))
            // Kemasan garis emas & putih diraja di sisi tiang
            drawLine(Color(0xAAFFD54F), Offset(px + tilePx * 0.24f, floorY - pH), Offset(px + tilePx * 0.24f, floorY), strokeWidth = 2.4f)
            drawLine(Color(0x88FFFFFF), Offset(px + tilePx * 2.06f, floorY - pH), Offset(px + tilePx * 2.06f, floorY), strokeWidth = 2.0f)
            // Puncak mahkota tiang
            val crown = Path().apply {
                moveTo(px - tilePx * 0.25f, floorY - pH)
                lineTo(px + tilePx * 1.15f, floorY - pH - tilePx * 1.8f)
                lineTo(px + tilePx * 2.55f, floorY - pH)
                close()
            }
            drawPath(crown, Color(0xDD1A142E))
            drawPath(crown, Color(0xAAFFD54F), style = Stroke(width = 2.4f))
        }
    }

    fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        // Jurang tenaga abadi putih-emas-hitam menyala di bawah singgahsana
        val voidTop = (MarioLevels.ROWS - 1.32f) * tilePx
        val wave = sin(animTime * 7.8f) * (tilePx * 0.11f)
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xEEFFF8E1), Color(0xEEFFD54F), Color(0xFF140C24))),
            topLeft = Offset(0f, voidTop + wave),
            size = Size(size.width, size.height - voidTop + tilePx)
        )
        drawLine(Color(0xEEFFFFFF), Offset(0f, voidTop + wave + 2.5f), Offset(size.width, voidTop + wave + 2.5f), strokeWidth = 3.2f)
    }

    fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        drawRect(Color(0xFF110D1F), Offset(px, py), Size(s + 1f, s + 1f))
        drawRect(Color(0xFF21193B), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
        drawRect(Color(0xFFD4A024), Offset(px, py), Size(s + 1f, s * 0.22f))
        drawLine(Color(0xFFFFF8E1), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.8f)
    }

    fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean {
        drawCircle(col.copy(alpha = alpha * 0.42f), radius = s * 1.40f, center = Offset(px, py))
        drawCircle(col, radius = s * 0.56f, center = Offset(px, py))
        return true
    }
}
