package com.muzrc.caturmy.mario.worlds.world6.w6_2

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.muzrc.caturmy.mario.MarioLevels
import kotlin.math.sin

internal object Stage6_2Visuals {

    val accentColor = Color(0xFFFF4081)
    val castleColor = Color(0xFF4A148C)
    val brickColor = Color(0xFF3949AB)
    val hardBlockColor = Color(0xFF7E57C2)

    fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        val floorY = (MarioLevels.ROWS - 2) * tilePx

        // Langit dalaman katedral malam biru-ungu
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0A0D24), Color(0xFF1A1642), Color(0xFF2D1E5F))
            ),
            size = size
        )

        val archSpan = tilePx * 11f
        val archShift = (camX * tilePx * 0.28f) % archSpan
        val shimmer = 0.65f + 0.30f * sin(animTime * 2.6f)

        val paneColors = listOf(
            Color(0xFFEC407A),
            Color(0xFF29B6F6),
            Color(0xFFFFCA28),
            Color(0xFF66BB6A),
            Color(0xFFAB47BC)
        )

        for (i in -1..5) {
            val ax = i * archSpan - archShift + tilePx * 1.4f
            val archW = tilePx * 5.6f
            val archTop = tilePx * 1.1f
            val archBot = floorY - tilePx * 0.4f

            // Tiang batu gelap antara gerbang kaca
            drawRect(Color(0xFF12102B), Offset(ax - tilePx * 1.6f, 0f), Size(tilePx * 1.5f, floorY))
            drawLine(Color(0x55FFD54F), Offset(ax - tilePx * 0.2f, 0f), Offset(ax - tilePx * 0.2f, floorY), strokeWidth = 2f)

            // Bingkai lengkung katedral kaca patri
            val archPath = Path().apply {
                moveTo(ax, archBot)
                lineTo(ax, archTop + tilePx * 2.2f)
                quadraticTo(ax + archW * 0.5f, archTop - tilePx * 0.6f, ax + archW, archTop + tilePx * 2.2f)
                lineTo(ax + archW, archBot)
                close()
            }
            val mainGlass = paneColors[Math.floorMod(i, paneColors.size)]
            val subGlass = paneColors[Math.floorMod(i + 2, paneColors.size)]
            drawPath(
                archPath,
                Brush.verticalGradient(
                    listOf(mainGlass.copy(alpha = 0.42f * shimmer), subGlass.copy(alpha = 0.28f * shimmer)),
                    startY = archTop,
                    endY = archBot
                )
            )
            // Garisan mozek kaca patri
            drawLine(Color(0x88141028), Offset(ax + archW * 0.5f, archTop + tilePx * 0.8f), Offset(ax + archW * 0.5f, archBot), strokeWidth = 3f)
            for (row in 1..4) {
                val ry = archTop + tilePx * (1.8f + row * 1.55f)
                if (ry < archBot) {
                    drawLine(Color(0x88141028), Offset(ax, ry), Offset(ax + archW, ry), strokeWidth = 2.5f)
                }
            }
            // Roset bulat bercahaya di atas gerbang
            val roseCx = ax + archW * 0.5f
            val roseCy = archTop + tilePx * 2.1f
            drawCircle(Color(0x88FFD54F).copy(alpha = shimmer), radius = tilePx * 0.95f, center = Offset(roseCx, roseCy))
            drawCircle(mainGlass.copy(alpha = 0.85f), radius = tilePx * 0.55f, center = Offset(roseCx, roseCy))
            drawPath(archPath, Color(0xAAFFD54F), style = Stroke(width = 3f))

            // Pancaran cahaya serong berwarna jatuh ke lantai
            val beam = Path().apply {
                moveTo(ax + tilePx * 0.8f, archTop + tilePx * 2.5f)
                lineTo(ax + archW - tilePx * 0.6f, archTop + tilePx * 2.5f)
                lineTo(ax + archW + tilePx * 2.6f, floorY)
                lineTo(ax + tilePx * 2.2f, floorY)
                close()
            }
            drawPath(beam, mainGlass.copy(alpha = 0.09f * shimmer))
        }
    }

    fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        val abyssTop = (MarioLevels.ROWS - 1.20f) * tilePx
        val wave = sin(animTime * 4.2f) * (tilePx * 0.07f)
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0x88FF4081), Color(0xCC311B92), Color(0xFF090418))),
            topLeft = Offset(0f, abyssTop + wave),
            size = Size(size.width, size.height - abyssTop + tilePx)
        )
        drawLine(Color(0xAAFFD54F), Offset(0f, abyssTop + wave + 2f), Offset(size.width, abyssTop + wave + 2f), strokeWidth = 2.4f)
    }

    fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        drawRect(Color(0xFF231F42), Offset(px, py), Size(s + 1f, s + 1f))
        drawRect(Color(0xFF332D5E), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
        drawRect(Color(0xFFE8EAF6), Offset(px, py), Size(s + 1f, s * 0.22f))
        drawLine(Color(0xFFFFD54F), Offset(px, py + s * 0.23f), Offset(px + s, py + s * 0.23f), strokeWidth = 2.4f)
    }

    fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean {
        val diamond = Path().apply {
            moveTo(px, py - s * 0.78f)
            lineTo(px + s * 0.56f, py)
            lineTo(px, py + s * 0.78f)
            lineTo(px - s * 0.56f, py)
            close()
        }
        drawPath(diamond, col)
        return true
    }
}
