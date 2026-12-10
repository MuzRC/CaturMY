package com.muzrc.caturmy.mario.worlds.world6.w6_3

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
import kotlin.math.cos
import kotlin.math.sin

internal object Stage6_3Visuals {

    val accentColor = Color(0xFFFFB74D)
    val castleColor = Color(0xFF8D401E)
    val brickColor = Color(0xFFC86428)
    val hardBlockColor = Color(0xFFD99038)

    fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        val floorY = (MarioLevels.ROWS - 2) * tilePx

        // Langit senja keemasan hangat
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF4A1C40), Color(0xFFC85A32), Color(0xFFF4A261), Color(0xFFFFE5B4))
            ),
            size = size
        )

        // Matahari senja besar rendah di ufuk
        val sunX = size.width * 0.70f
        val sunY = floorY - tilePx * 4.8f
        drawCircle(Color(0x33FFE082), radius = tilePx * 3.6f, center = Offset(sunX, sunY))
        drawCircle(Color(0xDDFFF59D), radius = tilePx * 1.85f, center = Offset(sunX, sunY))

        // Awan senja bergerak laju ke kanan ikut arah angin dorong
        val cloudSpan = tilePx * 13f
        val cloudShift = ((camX * tilePx * 0.16f) - animTime * 28f) % cloudSpan
        for (i in -2..5) {
            val cx = i * cloudSpan - cloudShift + tilePx * 2f
            val cy = if (i % 2 == 0) tilePx * 1.8f else tilePx * 3.1f
            drawCloud(cx, cy, tilePx * 0.76f)
        }

        // Bukit gandum emas beralun parallax
        val hillSpan = tilePx * 18f
        val hillShift = (camX * tilePx * 0.28f) % hillSpan
        for (i in -1..3) {
            val hx = i * hillSpan - hillShift
            val hill = Path().apply {
                moveTo(hx, floorY)
                quadraticTo(hx + hillSpan * 0.48f, floorY - tilePx * 4.4f, hx + hillSpan, floorY)
                close()
            }
            drawPath(hill, Color(0xFF8C4A22))
        }

        // Menara Kincir Angin Gergasi dengan 4 bilah layar berputar!
        val millSpan = tilePx * 16f
        val millShift = (camX * tilePx * 0.36f) % millSpan
        for (i in -1..4) {
            val mx = i * millSpan - millShift + tilePx * 5.0f
            val towerBaseY = floorY
            val towerTopY = floorY - tilePx * (if (i % 2 == 0) 5.8f else 4.7f)

            // Badan menara kincir angin tirus
            val tower = Path().apply {
                moveTo(mx - tilePx * 1.35f, towerBaseY)
                lineTo(mx - tilePx * 0.72f, towerTopY)
                lineTo(mx + tilePx * 0.72f, towerTopY)
                lineTo(mx + tilePx * 1.35f, towerBaseY)
                close()
            }
            drawPath(tower, Color(0xFF5D2A1C))
            drawPath(tower, Color(0x99FFE082), style = Stroke(width = 2f))
            // Bumbung kubah kecil menara
            val cap = Path().apply {
                moveTo(mx - tilePx * 0.85f, towerTopY)
                lineTo(mx, towerTopY - tilePx * 0.95f)
                lineTo(mx + tilePx * 0.85f, towerTopY)
                close()
            }
            drawPath(cap, Color(0xFF3E1810))
            // Tingkap bercahaya hangat
            drawRect(Color(0xDDFFD54F), Offset(mx - tilePx * 0.24f, towerTopY + tilePx * 1.5f), Size(tilePx * 0.48f, tilePx * 0.75f))

            // 4 Bilah Kincir Berputar Lancar
            val hubY = towerTopY + tilePx * 0.25f
            val bladeLen = tilePx * 2.85f
            val baseAngle = animTime * (if (i % 2 == 0) 1.55f else 1.25f) + i * 0.7f
            for (b in 0 until 4) {
                val ang = baseAngle + b * 1.5707963f
                val bx = mx + cos(ang) * bladeLen
                val by = hubY + sin(ang) * bladeLen
                drawLine(
                    color = Color(0xFF3E2723),
                    start = Offset(mx, hubY),
                    end = Offset(bx, by),
                    strokeWidth = 4.2f,
                    cap = StrokeCap.Round
                )
                // Layar kincir di sisi bilah
                val perpX = -sin(ang) * tilePx * 0.42f
                val perpY = cos(ang) * tilePx * 0.42f
                val s1x = mx + cos(ang) * (bladeLen * 0.28f)
                val s1y = hubY + sin(ang) * (bladeLen * 0.28f)
                val sail = Path().apply {
                    moveTo(s1x, s1y)
                    lineTo(bx, by)
                    lineTo(bx + perpX, by + perpY)
                    lineTo(s1x + perpX, s1y + perpY)
                    close()
                }
                drawPath(sail, Color(0xCCFFF3E0))
                drawPath(sail, Color(0x885D2A1C), style = Stroke(width = 1.6f))
            }
            drawCircle(Color(0xFFFFD54F), radius = tilePx * 0.26f, center = Offset(mx, hubY))
        }
    }

    fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        drawRect(Color(0xFF7A4424), Offset(px, py), Size(s + 1f, s + 1f))
        drawRect(Color(0xFF5D3118), Offset(px + s * 0.14f, py + s * 0.44f), Size(s * 0.36f, s * 0.24f))
        drawRect(Color(0xFF5D3118), Offset(px + s * 0.56f, py + s * 0.68f), Size(s * 0.34f, s * 0.22f))
        drawRect(Color(0xFFD9822B), Offset(px, py), Size(s + 1f, s * 0.28f))
        drawRect(Color(0xFFFFCA28), Offset(px, py), Size(s + 1f, s * 0.11f))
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
            start = Offset(px - s * 1.5f, py),
            end = Offset(px + s * 1.5f, py),
            strokeWidth = (s * 0.42f).coerceAtLeast(2f),
            cap = StrokeCap.Round
        )
        return true
    }
}
