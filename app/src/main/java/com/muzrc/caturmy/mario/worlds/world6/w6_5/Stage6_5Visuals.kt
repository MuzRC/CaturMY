package com.muzrc.caturmy.mario.worlds.world6.w6_5

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.muzrc.caturmy.mario.MarioLevels
import kotlin.math.cos
import kotlin.math.sin

internal object Stage6_5Visuals {

    val accentColor = Color(0xFF00E5FF)
    val castleColor = Color(0xFF004D5A)
    val brickColor = Color(0xFF2B5B6B)
    val hardBlockColor = Color(0xFF607D8B)

    fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        val floorY = (MarioLevels.ROWS - 2) * tilePx

        // Dinding dalaman keluli gelap kapal selam jurang dalam
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF05101A), Color(0xFF0A2233), Color(0xFF103447))
            ),
            size = size
        )

        // Grid garis sonar hijau lembut di latar
        val gridSpan = tilePx * 4f
        val gridShift = (camX * tilePx * 0.16f) % gridSpan
        for (i in -1..((size.width / gridSpan).toInt() + 2)) {
            val gx = i * gridSpan - gridShift
            drawLine(Color(0x1600E676), Offset(gx, 0f), Offset(gx, floorY), strokeWidth = 1.5f)
        }
        for (r in 1..5) {
            val gy = r * tilePx * 2.1f
            if (gy < floorY) {
                drawLine(Color(0x1400E676), Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1.5f)
            }
        }

        // Paip wap tembaga mendatar di bahagian atas & bawah dinding
        val pipeY1 = tilePx * 1.15f
        val pipeY2 = floorY - tilePx * 1.15f
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF6D421C), Color(0xFFD48B45), Color(0xFF5D3414)),
                startY = pipeY1,
                endY = pipeY1 + tilePx * 0.55f
            ),
            topLeft = Offset(0f, pipeY1),
            size = Size(size.width, tilePx * 0.55f)
        )
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF5D3414), Color(0xFFB87333), Color(0xFF3E220C)),
                startY = pipeY2,
                endY = pipeY2 + tilePx * 0.50f
            ),
            topLeft = Offset(0f, pipeY2),
            size = Size(size.width, tilePx * 0.50f)
        )

        // Tingkap bulat kapal selam (portholes) pandang lautan dalam + sapuan radar sonar!
        val portSpan = tilePx * 11.5f
        val portShift = (camX * tilePx * 0.30f) % portSpan
        val sweepAng = animTime * 2.2f

        for (i in -1..5) {
            val cx = i * portSpan - portShift + tilePx * 4.5f
            val cy = tilePx * 5.2f
            val r = tilePx * 2.15f

            // Dinding penyekat menegak antara tingkap
            drawRect(Color(0x6606131F), Offset(cx - portSpan * 0.5f, 0f), Size(tilePx * 1.15f, floorY))
            drawLine(Color(0x4480DEEA), Offset(cx - portSpan * 0.5f + tilePx * 1.15f, 0f), Offset(cx - portSpan * 0.5f + tilePx * 1.15f, floorY), strokeWidth = 1.8f)

            // Kaca tingkap melihat jurang laut gelap
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF005B70), Color(0xFF00263B), Color(0xFF010D18)),
                    center = Offset(cx, cy),
                    radius = r
                ),
                radius = r,
                center = Offset(cx, cy)
            )

            // Buih & titik bioluminesen halus di luar tingkap
            val bubbleY = cy + r * 0.55f - ((animTime * tilePx * 1.1f + i * 25f) % (r * 1.2f))
            drawCircle(Color(0x8880DEEA), radius = tilePx * 0.16f, center = Offset(cx - r * 0.35f, bubbleY), style = Stroke(width = 1.8f))
            drawCircle(Color(0xAA00E676), radius = tilePx * 0.11f, center = Offset(cx + r * 0.38f, cy - r * 0.18f))

            // Skrin sonar berdenyut di tingkap berselang
            if (Math.floorMod(i, 2) == 0) {
                drawCircle(Color(0x3300E676), radius = r * 0.68f, center = Offset(cx, cy), style = Stroke(width = 1.6f))
                drawCircle(Color(0x2800E676), radius = r * 0.36f, center = Offset(cx, cy), style = Stroke(width = 1.4f))
                val ang = sweepAng + i
                drawLine(
                    color = Color(0xAA00E676),
                    start = Offset(cx, cy),
                    end = Offset(cx + cos(ang) * (r * 0.90f), cy + sin(ang) * (r * 0.90f)),
                    strokeWidth = 2.6f,
                    cap = StrokeCap.Round
                )
            }

            // Bingkai tembaga tebal tingkap bulat + 6 bolt rivet
            drawCircle(Color(0xFFD48B45), radius = r, center = Offset(cx, cy), style = Stroke(width = tilePx * 0.30f))
            drawCircle(Color(0xFFFFE082), radius = r + tilePx * 0.12f, center = Offset(cx, cy), style = Stroke(width = 1.8f))
            for (b in 0 until 6) {
                val bAng = b * (6.2831855f / 6f)
                val bx = cx + cos(bAng) * r
                val by = cy + sin(bAng) * r
                drawCircle(Color(0xFF4E2F14), radius = tilePx * 0.09f, center = Offset(bx, by))
            }
        }
    }

    fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        // Jurang laut dalam bertekanan dengan cahaya sonar hijau-biru
        val abyssTop = (MarioLevels.ROWS - 1.25f) * tilePx
        val wave = sin(animTime * 4.6f) * (tilePx * 0.08f)
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xBB00E5FF), Color(0xDD004D5A), Color(0xFF010E18))),
            topLeft = Offset(0f, abyssTop + wave),
            size = Size(size.width, size.height - abyssTop + tilePx)
        )
        drawLine(
            color = Color(0xCC69F0AE),
            start = Offset(0f, abyssTop + wave + 2.5f),
            end = Offset(size.width, abyssTop + wave + 2.5f),
            strokeWidth = 2.8f
        )
    }

    fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        drawRect(Color(0xFF1A2D3B), Offset(px, py), Size(s + 1f, s + 1f))
        drawRect(Color(0xFF284254), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
        drawRect(Color(0xFFB87333), Offset(px, py), Size(s + 1f, s * 0.22f))
        drawLine(Color(0xFF00E5FF), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.4f)
        // Rivet kecil pada plat keluli dek kapal selam
        drawCircle(Color(0xFF607D8B), radius = s * 0.06f, center = Offset(px + s * 0.22f, py + s * 0.62f))
        drawCircle(Color(0xFF607D8B), radius = s * 0.06f, center = Offset(px + s * 0.78f, py + s * 0.62f))
    }

    fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean {
        drawCircle(col, radius = s * 0.68f, center = Offset(px, py), style = Stroke(width = 2.2f))
        return true
    }
}
