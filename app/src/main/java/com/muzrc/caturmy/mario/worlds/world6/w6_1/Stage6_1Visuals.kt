package com.muzrc.caturmy.mario.worlds.world6.w6_1

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.muzrc.caturmy.mario.MarioLevels
import com.muzrc.caturmy.mario.drawCloud
import kotlin.math.sin

internal object Stage6_1Visuals {

    val accentColor = Color(0xFF00E676)
    val castleColor = Color(0xFF1B5E20)
    val brickColor = Color(0xFF2E7D6B)
    val hardBlockColor = Color(0xFF4E8C76)

    fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        val floorY = (MarioLevels.ROWS - 2) * tilePx

        // Langit zamrud-biru cerah segar
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF004D5A), Color(0xFF00897B), Color(0xFF80CBC4), Color(0xFFE0F7FA))
            ),
            size = size
        )

        // Matahari pagi berkabus & pelangi lembut atas lembah
        val sunX = size.width * 0.78f
        val sunY = tilePx * 2.1f
        drawCircle(Color(0x33FFF59D), radius = tilePx * 2.7f, center = Offset(sunX, sunY))
        drawCircle(Color(0xDDFFFDE7), radius = tilePx * 1.15f, center = Offset(sunX, sunY))

        val rainbowLeft = size.width * 0.16f
        val rainbowTop = tilePx * 2.3f
        val rainbowW = size.width * 0.68f
        val rainbowH = tilePx * 7.2f
        drawArc(Color(0x28FF5252), 180f, 180f, false, Offset(rainbowLeft, rainbowTop), Size(rainbowW, rainbowH), style = Stroke(width = 6f))
        drawArc(Color(0x28FFD740), 180f, 180f, false, Offset(rainbowLeft + 6f, rainbowTop + 6f), Size(rainbowW - 12f, rainbowH - 12f), style = Stroke(width = 6f))
        drawArc(Color(0x2869F0AE), 180f, 180f, false, Offset(rainbowLeft + 12f, rainbowTop + 12f), Size(rainbowW - 24f, rainbowH - 24f), style = Stroke(width = 6f))
        drawArc(Color(0x2840C4FF), 180f, 180f, false, Offset(rainbowLeft + 18f, rainbowTop + 18f), Size(rainbowW - 36f, rainbowH - 36f), style = Stroke(width = 6f))

        // Awan putih perlahan
        val cloudSpan = tilePx * 14f
        val cloudShift = ((camX * tilePx * 0.15f) + animTime * 7f) % cloudSpan
        for (i in -1..4) {
            val cx = i * cloudSpan - cloudShift + tilePx * 2.5f
            val cy = if (i % 2 == 0) tilePx * 1.9f else tilePx * 3.0f
            drawCloud(cx, cy, tilePx * 0.68f)
        }

        // Banjaran tebing zamrud jauh + air terjun beranimasi parallax
        val cliffSpan = tilePx * 16f
        val cliffShift = (camX * tilePx * 0.30f) % cliffSpan
        val fallOffset = (animTime * tilePx * 4.2f) % (tilePx * 2.0f)

        for (i in -1..4) {
            val cx = i * cliffSpan - cliffShift
            val cliffTop = floorY - tilePx * (if (i % 2 == 0) 6.6f else 5.4f)
            val cliffW = tilePx * 10.5f

            // Badan tebing batu zamrud
            val cliff = Path().apply {
                moveTo(cx, floorY)
                lineTo(cx + tilePx * 1.1f, cliffTop)
                lineTo(cx + cliffW - tilePx * 1.1f, cliffTop)
                lineTo(cx + cliffW, floorY)
                close()
            }
            drawPath(cliff, Color(0xFF1B5E4B))
            // Rumput lumut hijau cerah di puncak tebing
            drawRect(Color(0xFF43A047), Offset(cx + tilePx * 1.1f, cliffTop), Size(cliffW - tilePx * 2.2f, tilePx * 0.52f))
            drawLine(Color(0xFFA5D6A7), Offset(cx + tilePx * 1.1f, cliffTop + 2f), Offset(cx + cliffW - tilePx * 1.1f, cliffTop + 2f), strokeWidth = 2.5f)

            // Aliran Air Terjun Turun Menegak dengan jalur buih bergerak!
            val wfX = cx + cliffW * 0.36f
            val wfW = tilePx * 2.6f
            val wfH = floorY - cliffTop
            drawRect(
                brush = Brush.horizontalGradient(
                    listOf(Color(0xBB26C6DA), Color(0xDDE0F7FA), Color(0xCC80DEEA), Color(0xBB00ACC1)),
                    startX = wfX,
                    endX = wfX + wfW
                ),
                topLeft = Offset(wfX, cliffTop + tilePx * 0.25f),
                size = Size(wfW, wfH - tilePx * 0.25f)
            )
            // Garis arus putih jatuh berterusan
            for (s in 0..3) {
                val sy = cliffTop + tilePx * 0.4f + ((fallOffset + s * tilePx * 1.6f) % (wfH - tilePx * 0.6f))
                val sx = wfX + tilePx * (0.45f + (s % 3) * 0.72f)
                drawLine(
                    color = Color(0xCCFFFFFF),
                    start = Offset(sx, sy),
                    end = Offset(sx, (sy + tilePx * 0.95f).coerceAtMost(floorY)),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
            }
            // Kabus buih air terjun di dasar tebing
            val mistPulse = sin(animTime * 4.5f + i) * tilePx * 0.10f
            drawCircle(Color(0xAAE0F7FA), radius = tilePx * 1.05f + mistPulse, center = Offset(wfX + wfW * 0.3f, floorY - tilePx * 0.2f))
            drawCircle(Color(0xBBFFFFFF), radius = tilePx * 0.90f - mistPulse, center = Offset(wfX + wfW * 0.75f, floorY - tilePx * 0.1f))
        }
    }

    fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        // Sungai deras biru-zamrud di dasar jurang
        val riverTop = (MarioLevels.ROWS - 1.25f) * tilePx
        val wave = sin(animTime * 5.4f) * (tilePx * 0.09f)
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xDD4DD0E1), Color(0xEE00838F), Color(0xFF00363A))),
            topLeft = Offset(0f, riverTop + wave),
            size = Size(size.width, size.height - riverTop + tilePx)
        )
        // Buih ombak putih bergerak
        val foamSpan = tilePx * 3.8f
        val foamShift = ((camX * tilePx * 0.6f) + animTime * 52f) % foamSpan
        for (i in -1..((size.width / foamSpan).toInt() + 3)) {
            val fx = i * foamSpan - foamShift
            drawLine(
                color = Color(0xDDE0F7FA),
                start = Offset(fx, riverTop + wave + 3f),
                end = Offset(fx + tilePx * 1.4f, riverTop + wave + 3f),
                strokeWidth = 3.2f,
                cap = StrokeCap.Round
            )
        }
    }

    fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        drawRect(Color(0xFF3E4E46), Offset(px, py), Size(s + 1f, s + 1f))
        drawRect(Color(0xFF2D3B34), Offset(px + s * 0.12f, py + s * 0.42f), Size(s * 0.38f, s * 0.24f))
        drawRect(Color(0xFF2D3B34), Offset(px + s * 0.56f, py + s * 0.68f), Size(s * 0.32f, s * 0.22f))
        drawRect(Color(0xFF1B8A5A), Offset(px, py), Size(s + 1f, s * 0.28f))
        drawRect(Color(0xFF69F0AE), Offset(px, py), Size(s + 1f, s * 0.11f))
    }

    fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean {
        drawCircle(col.copy(alpha = alpha * 0.45f), radius = s * 1.15f, center = Offset(px, py))
        drawCircle(col, radius = s * 0.52f, center = Offset(px, py))
        return true
    }
}
