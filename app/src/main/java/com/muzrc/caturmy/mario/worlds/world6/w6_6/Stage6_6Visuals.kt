package com.muzrc.caturmy.mario.worlds.world6.w6_6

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

internal object Stage6_6Visuals {

    val accentColor = Color(0xFFFF80AB)
    val castleColor = Color(0xFF880E4F)
    val brickColor = Color(0xFF00838F)
    val hardBlockColor = Color(0xFFEC407A)

    fun DrawScope.drawParallax(camX: Float, tilePx: Float, animTime: Float) {
        val floorY = (MarioLevels.ROWS - 2) * tilePx

        // Langit angkasa-lautan biru ungu berkilau
        drawRect(
            brush = Brush.verticalGradient(
                listOf(Color(0xFF0B1038), Color(0xFF28206B), Color(0xFF4A3D94), Color(0xFF80DEEA))
            ),
            size = size
        )

        // Bulan mutiara besar & gelang cahaya firus
        val moonX = size.width * 0.76f
        val moonY = tilePx * 2.5f
        drawCircle(Color(0x3380DEEA), radius = tilePx * 3.0f, center = Offset(moonX, moonY))
        drawCircle(Color(0xEEFFF0F6), radius = tilePx * 1.35f, center = Offset(moonX, moonY))
        drawOval(
            color = Color(0x66FF80AB),
            topLeft = Offset(moonX - tilePx * 2.4f, moonY - tilePx * 0.35f),
            size = Size(tilePx * 4.8f, tilePx * 0.72f),
            style = Stroke(width = 2.8f)
        )

        // Awan lembut bergerak ke kiri ikut arah angin lawan -3.5
        val cloudSpan = tilePx * 13f
        val cloudShift = ((camX * tilePx * 0.16f) + animTime * 22f) % cloudSpan
        for (i in -1..5) {
            val cx = i * cloudSpan - cloudShift + tilePx * 2f
            val cy = if (i % 2 == 0) tilePx * 2.0f else tilePx * 3.4f
            drawCloud(cx, cy, tilePx * 0.78f)
        }

        // Pulau terumbu karang terapung & cabang karang warna-warni parallax
        val reefSpan = tilePx * 14f
        val reefShift = (camX * tilePx * 0.32f) % reefSpan
        for (i in -1..4) {
            val rx = i * reefSpan - reefShift + tilePx * 3.2f
            val bob = sin(animTime * 1.7f + i * 1.3f) * tilePx * 0.22f
            val baseY = floorY - tilePx * (if (i % 2 == 0) 2.5f else 3.8f) + bob
            val w = tilePx * 5.2f

            // Tapak pulau batu karang terapung
            val rock = Path().apply {
                moveTo(rx, baseY)
                lineTo(rx + w, baseY)
                lineTo(rx + w * 0.72f, baseY + tilePx * 1.6f)
                lineTo(rx + w * 0.28f, baseY + tilePx * 1.8f)
                close()
            }
            drawPath(rock, Color(0xFF392B6B))
            drawLine(Color(0xAA80DEEA), Offset(rx, baseY), Offset(rx + w, baseY), strokeWidth = 4f)

            // Cabang karang merah jambu & firus bergoyang lembut
            val sway = sin(animTime * 2.4f + i) * tilePx * 0.16f
            val coral1X = rx + w * 0.28f
            drawLine(Color(0xFFFF4081), Offset(coral1X, baseY), Offset(coral1X + sway, baseY - tilePx * 2.1f), strokeWidth = tilePx * 0.32f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF80AB), Offset(coral1X, baseY - tilePx * 0.9f), Offset(coral1X - tilePx * 0.75f + sway, baseY - tilePx * 1.7f), strokeWidth = tilePx * 0.24f, cap = StrokeCap.Round)
            drawLine(Color(0xFFFF80AB), Offset(coral1X, baseY - tilePx * 1.1f), Offset(coral1X + tilePx * 0.72f + sway, baseY - tilePx * 1.9f), strokeWidth = tilePx * 0.22f, cap = StrokeCap.Round)

            // Karang kipas firus di sebelah kanan pulau
            val coral2X = rx + w * 0.72f
            drawLine(Color(0xFF00E5FF), Offset(coral2X, baseY), Offset(coral2X - sway, baseY - tilePx * 1.65f), strokeWidth = tilePx * 0.26f, cap = StrokeCap.Round)
            drawCircle(Color(0x8864FFDA), radius = tilePx * 0.75f, center = Offset(coral2X - sway, baseY - tilePx * 1.75f))
        }
    }

    fun DrawScope.drawFloorHazard(camX: Float, tilePx: Float, animTime: Float) {
        // Lautan awan firus-ungu bercahaya di bawah terumbu langit
        val cloudFloorY = (MarioLevels.ROWS - 0.55f) * tilePx
        val span = tilePx * 4.4f
        val shift = ((camX * tilePx * 0.50f) + animTime * 34f) % span
        for (i in -1..((size.width / span).toInt() + 4)) {
            val cx = i * span - shift
            drawCircle(Color(0xCC80DEEA), radius = tilePx * 1.38f, center = Offset(cx, cloudFloorY))
            drawCircle(Color(0xCCF8BBD0), radius = tilePx * 1.12f, center = Offset(cx + tilePx * 1.85f, cloudFloorY + tilePx * 0.22f))
        }
    }

    fun DrawScope.drawGroundTile(px: Float, py: Float, s: Float) {
        drawRect(Color(0xFF2B225A), Offset(px, py), Size(s + 1f, s + 1f))
        drawRect(Color(0xFF3E307A), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
        drawRect(Color(0xFFFF4081), Offset(px, py), Size(s + 1f, s * 0.26f))
        drawLine(Color(0xFF80DEEA), Offset(px, py + s * 0.26f), Offset(px + s, py + s * 0.26f), strokeWidth = 2.4f)
    }

    fun DrawScope.drawAmbientParticle(
        px: Float,
        py: Float,
        s: Float,
        col: Color,
        alpha: Float
    ): Boolean {
        drawCircle(col.copy(alpha = alpha * 0.35f), radius = s * 1.15f, center = Offset(px, py))
        drawCircle(col, radius = s * 0.65f, center = Offset(px, py), style = Stroke(width = 2.1f))
        return true
    }
}
