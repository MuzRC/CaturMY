package com.muzrc.caturmy.mario.worlds.world6.w6_7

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

internal object Stage6_7Visuals {

    val accentColor = Color(0xFF76FF03)
    val castleColor = Color(0xFF311B92)
    val brickColor = Color(0xFF4527A0)
    val hardBlockColor = Color(0xFF26A69A)

    fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        val floorY = (MarioLevels.ROWS - 2) * tilePx

        // Dewan batu alkimia ungu gelap & cahaya zamrud
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0A0618), Color(0xFF1A0E33), Color(0xFF10302A))
            ),
            size = size
        )

        // Bulatan simbol alkimia gergasi berputar perlahan di dinding belakang
        val circleSpan = tilePx * 14f
        val circleShift = (camX * tilePx * 0.22f) % circleSpan
        val pulse = 0.55f + 0.35f * sin(animTime * 2.8f)

        for (i in -1..4) {
            val cx = i * circleSpan - circleShift + tilePx * 6.5f
            val cy = tilePx * 4.7f
            val r = tilePx * 2.4f

            drawCircle(Color(0x4476FF03).copy(alpha = 0.45f * pulse), radius = r, center = Offset(cx, cy), style = Stroke(width = 2.6f))
            drawCircle(Color(0x44E040FB).copy(alpha = 0.45f * pulse), radius = r * 0.72f, center = Offset(cx, cy), style = Stroke(width = 2.0f))

            // Segi tiga alkimia berputar di dalam bulatan
            val rot = animTime * (if (i % 2 == 0) 0.55f else -0.55f)
            val tri = Path().apply {
                for (k in 0 until 3) {
                    val ang = rot + k * (6.2831855f / 3f)
                    val vx = cx + cos(ang) * (r * 0.92f)
                    val vy = cy + sin(ang) * (r * 0.92f)
                    if (k == 0) moveTo(vx, vy) else lineTo(vx, vy)
                }
                close()
            }
            drawPath(tri, Color(0x55FFD54F), style = Stroke(width = 2.2f))

            // Kelalang kaca eliksir bercahaya di kaki dinding
            val fx = cx - tilePx * 4.4f
            val fy = floorY - tilePx * 1.4f
            val elixirCol = if (Math.floorMod(i, 2) == 0) Color(0xAA76FF03) else Color(0xAAE040FB)
            drawRect(Color(0x55CFD8DC), Offset(fx - tilePx * 0.32f, fy - tilePx * 1.85f), Size(tilePx * 0.64f, tilePx * 1.0f))
            drawCircle(elixirCol, radius = tilePx * 1.05f, center = Offset(fx, fy))
            drawCircle(Color(0xAAFFFFFF), radius = tilePx * 1.12f, center = Offset(fx, fy), style = Stroke(width = 2.4f))
        }
    }

    fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        // Kawah eliksir ungu-hijau menggelegak di dasar jurang
        val potTop = (MarioLevels.ROWS - 1.28f) * tilePx
        val wave = sin(animTime * 5.2f) * (tilePx * 0.09f)
        drawRect(
            brush = Brush.verticalGradient(listOf(Color(0xEE76FF03), Color(0xEE8E24AA), Color(0xFF1A0033))),
            topLeft = Offset(0f, potTop + wave),
            size = Size(size.width, size.height - potTop + tilePx)
        )
        drawLine(Color(0xEECCFF90), Offset(0f, potTop + wave + 2.5f), Offset(size.width, potTop + wave + 2.5f), strokeWidth = 3f)
    }

    fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        drawRect(Color(0xFF1B1236), Offset(px, py), Size(s + 1f, s + 1f))
        drawRect(Color(0xFF2D1E57), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
        drawRect(Color(0xFF00BFA5), Offset(px, py), Size(s + 1f, s * 0.24f))
        drawLine(Color(0xFF76FF03), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.6f)
    }

    fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean {
        drawCircle(col.copy(alpha = alpha * 0.42f), radius = s * 1.32f, center = Offset(px, py))
        drawCircle(col, radius = s * 0.56f, center = Offset(px, py))
        return true
    }
}
