package com.muzrc.caturmy.mario.worlds.world3

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioLevels
import com.muzrc.caturmy.mario.drawCloud
import com.muzrc.caturmy.ui.theme.PureWhite
import kotlin.math.cos
import kotlin.math.sin

internal fun world3ThemeAccent(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.BAMBOO_VALLEY -> Color(0xFF66BB6A)
    MarioLevelTheme.GOLDEN_TEMPLE -> Color(0xFFFFD54F)
    MarioLevelTheme.CANDY_VILLAGE -> Color(0xFFFF80AB)
    MarioLevelTheme.GHOST_SHIP -> Color(0xFF69F0AE)
    MarioLevelTheme.VOLCANO_PEAK -> Color(0xFFFF5722)
    MarioLevelTheme.DIAMOND_ICE_CAVE -> Color(0xFF84FFFF)
    MarioLevelTheme.TIME_ZERO_ZONE -> Color(0xFF40C4FF)
    MarioLevelTheme.GOLDEN_SKY_BRIDGE -> Color(0xFFFFE082)
    MarioLevelTheme.SHADOW_THRONE -> Color(0xFFD500F9)
    else -> Color(0xFF66BB6A)
}

internal fun world3CastleColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.BAMBOO_VALLEY -> Color(0xFF2E7D32)
    MarioLevelTheme.GOLDEN_TEMPLE -> Color(0xFFC79100)
    MarioLevelTheme.CANDY_VILLAGE -> Color(0xFFEC407A)
    MarioLevelTheme.GHOST_SHIP -> Color(0xFF3E2723)
    MarioLevelTheme.VOLCANO_PEAK -> Color(0xFF6D1B07)
    MarioLevelTheme.DIAMOND_ICE_CAVE -> Color(0xFF00838F)
    MarioLevelTheme.TIME_ZERO_ZONE -> Color(0xFF1565C0)
    MarioLevelTheme.GOLDEN_SKY_BRIDGE -> Color(0xFFD99B2B)
    MarioLevelTheme.SHADOW_THRONE -> Color(0xFF2A093B)
    else -> Color(0xFFB85428)
}

internal fun world3BrickColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.BAMBOO_VALLEY -> Color(0xFF388E3C)
    MarioLevelTheme.GOLDEN_TEMPLE -> Color(0xFFC79100)
    MarioLevelTheme.CANDY_VILLAGE -> Color(0xFFEC407A)
    MarioLevelTheme.GHOST_SHIP -> Color(0xFF4E342E)
    MarioLevelTheme.VOLCANO_PEAK -> Color(0xFFBF360C)
    MarioLevelTheme.DIAMOND_ICE_CAVE -> Color(0xFF00ACC1)
    MarioLevelTheme.TIME_ZERO_ZONE -> Color(0xFF1E88E5)
    MarioLevelTheme.GOLDEN_SKY_BRIDGE -> Color(0xFFFFB300)
    MarioLevelTheme.SHADOW_THRONE -> Color(0xFF6A1B9A)
    else -> Color(0xFF388E3C)
}

internal fun world3HardBlockColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.BAMBOO_VALLEY -> Color(0xFF66BB6A)
    MarioLevelTheme.GOLDEN_TEMPLE -> Color(0xFFFFB300)
    MarioLevelTheme.CANDY_VILLAGE -> Color(0xFFF48FB1)
    MarioLevelTheme.GHOST_SHIP -> Color(0xFF5D4037)
    MarioLevelTheme.VOLCANO_PEAK -> Color(0xFF8D2812)
    MarioLevelTheme.DIAMOND_ICE_CAVE -> Color(0xFF4DD0E1)
    MarioLevelTheme.TIME_ZERO_ZONE -> Color(0xFF29B6F6)
    MarioLevelTheme.GOLDEN_SKY_BRIDGE -> Color(0xFFFFCA28)
    MarioLevelTheme.SHADOW_THRONE -> Color(0xFF4A148C)
    else -> Color(0xFF9E7B56)
}

internal fun DrawScope.drawWorld3FloorHazard(
    theme: MarioLevelTheme,
    camX: Float,
    tilePx: Float,
    animTime: Float
) {
    when (theme) {
        MarioLevelTheme.VOLCANO_PEAK -> {
            val lavaTop = (MarioLevels.ROWS - 1.35f) * tilePx
            val wave = sin(animTime * 7.2f) * (tilePx * 0.09f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFF176), Color(0xFFFF5722), Color(0xFF6D1B07))),
                topLeft = Offset(0f, lavaTop + wave),
                size = Size(size.width, size.height - lavaTop + tilePx)
            )
        }
        MarioLevelTheme.GHOST_SHIP -> {
            val seaTop = (MarioLevels.ROWS - 1.28f) * tilePx
            val wave = sin(animTime * 5.0f) * (tilePx * 0.12f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xDD00695C), Color(0xEE00332E), Color(0xFF001414))),
                topLeft = Offset(0f, seaTop + wave),
                size = Size(size.width, size.height - seaTop + tilePx)
            )
            drawLine(
                color = Color(0xAA69F0AE),
                start = Offset(0f, seaTop + wave + 2f),
                end = Offset(size.width, seaTop + wave + 2f),
                strokeWidth = 2.8f
            )
        }
        MarioLevelTheme.GOLDEN_SKY_BRIDGE -> {
            val cloudFloorY = (MarioLevels.ROWS - 0.55f) * tilePx
            val span = tilePx * 4.5f
            val shift = (camX * tilePx * 0.5f) % span
            for (i in -1..((size.width / span).toInt() + 3)) {
                val cx = i * span - shift
                drawCircle(Color(0xCCFFE082), radius = tilePx * 1.4f, center = Offset(cx, cloudFloorY))
                drawCircle(Color(0xDDFFF8E1), radius = tilePx * 1.15f, center = Offset(cx + tilePx * 1.8f, cloudFloorY + tilePx * 0.25f))
            }
        }
        MarioLevelTheme.SHADOW_THRONE -> {
            val shadowTop = (MarioLevels.ROWS - 1.32f) * tilePx
            val wave = sin(animTime * 7.8f) * (tilePx * 0.11f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xEED500F9), Color(0xEE880E4F), Color(0xFF12001A))),
                topLeft = Offset(0f, shadowTop + wave),
                size = Size(size.width, size.height - shadowTop + tilePx)
            )
            drawLine(
                color = Color(0xCCFF1744),
                start = Offset(0f, shadowTop + wave + 2f),
                end = Offset(size.width, shadowTop + wave + 2f),
                strokeWidth = 3f
            )
        }
        else -> Unit
    }
}

internal fun DrawScope.drawWorld3Parallax(
    theme: MarioLevelTheme,
    camX: Float,
    tilePx: Float,
    animTime: Float
) {
    val floorY = (MarioLevels.ROWS - 2) * tilePx
    when (theme) {
        MarioLevelTheme.BAMBOO_VALLEY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0A2E22), Color(0xFF1E5C45), Color(0xFF66A88A))),
                size = size
            )
            val mistWave = sin(animTime * 1.1f) * tilePx * 0.25f
            drawOval(
                color = Color(0x30E8F5E9),
                topLeft = Offset(-tilePx * 2f, floorY - tilePx * 3.2f + mistWave),
                size = Size(size.width + tilePx * 4f, tilePx * 2.6f)
            )
            val bSpan = tilePx * 7.5f
            val bShift = (camX * tilePx * 0.34f) % bSpan
            for (i in -1..7) {
                val bx = i * bSpan - bShift + tilePx * 1.2f
                val sway = sin(animTime * 1.6f + i) * tilePx * 0.14f
                val stalkW = tilePx * (if (i % 2 == 0) 0.52f else 0.38f)
                val stalkCol = if (i % 2 == 0) Color(0xFF2E7D32) else Color(0xFF1B5E20)
                drawRect(stalkCol, Offset(bx + sway * 0.5f, 0f), Size(stalkW, floorY))
                for (seg in 1..6) {
                    val sy = seg * tilePx * 1.85f
                    if (sy < floorY) {
                        drawLine(
                            color = Color(0xFF81C784),
                            start = Offset(bx + sway * 0.5f - 2f, sy),
                            end = Offset(bx + sway * 0.5f + stalkW + 2f, sy),
                            strokeWidth = 2.6f
                        )
                    }
                }
                drawOval(Color(0xAA43A047), Offset(bx - tilePx * 0.8f + sway, tilePx * 1.8f), Size(tilePx * 1.6f, tilePx * 0.48f))
                drawOval(Color(0xAA66BB6A), Offset(bx + stalkW * 0.5f + sway, tilePx * 2.6f), Size(tilePx * 1.5f, tilePx * 0.44f))
            }
        }

        MarioLevelTheme.GOLDEN_TEMPLE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF140D05), Color(0xFF2C1E0C), Color(0xFF473114))),
                size = size
            )
            val pSpan = tilePx * 11f
            val pShift = (camX * tilePx * 0.30f) % pSpan
            val torchPulse = 0.55f + 0.35f * sin(animTime * 5.8f)
            for (i in -1..5) {
                val px = i * pSpan - pShift
                drawRect(Color(0xFF3A2710), Offset(px, 0f), Size(tilePx * 2.2f, floorY))
                drawRect(Color(0x66FFD54F), Offset(px + tilePx * 0.2f, 0f), Size(tilePx * 0.16f, floorY))
                drawRect(Color(0x66FFD54F), Offset(px + tilePx * 1.84f, 0f), Size(tilePx * 0.16f, floorY))
                drawRect(Color(0x28FFD54F), Offset(px + tilePx * 3.6f, floorY - tilePx * 5.0f), Size(tilePx * 3.8f, tilePx * 5.0f))
                val tx = px + tilePx * 5.5f
                val ty = tilePx * 4.5f
                drawCircle(Color(0xFF40C4FF).copy(alpha = torchPulse * 0.45f), radius = tilePx * 1.45f, center = Offset(tx, ty))
                drawCircle(Color(0xFF80D8FF).copy(alpha = torchPulse * 0.85f), radius = tilePx * 0.48f, center = Offset(tx, ty))
            }
        }

        MarioLevelTheme.CANDY_VILLAGE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFB2D9), Color(0xFFFFD8EC), Color(0xFFB3E5FC))),
                size = size
            )
            val cSpan = tilePx * 13f
            val cShift = ((camX * tilePx * 0.18f) + animTime * 10f) % cSpan
            for (i in -1..4) {
                val cx = i * cSpan - cShift + tilePx * 2f
                val cy = if (i % 2 == 0) tilePx * 2.1f else tilePx * 3.3f
                drawCircle(Color(0xDDFFF0F6), radius = tilePx * 0.85f, center = Offset(cx, cy))
                drawCircle(Color(0xEEFFFFFF), radius = tilePx * 1.05f, center = Offset(cx + tilePx * 0.8f, cy - tilePx * 0.2f))
                drawCircle(Color(0xDDFFF0F6), radius = tilePx * 0.80f, center = Offset(cx + tilePx * 1.6f, cy))
            }
            val hSpan = tilePx * 15f
            val hShift = (camX * tilePx * 0.36f) % hSpan
            for (i in -1..4) {
                val hx = i * hSpan - hShift
                val cake = Path().apply {
                    moveTo(hx, floorY)
                    quadraticTo(hx + hSpan * 0.45f, floorY - tilePx * 5.0f, hx + hSpan * 0.90f, floorY)
                    close()
                }
                drawPath(cake, if (i % 2 == 0) Color(0xFFF48FB1) else Color(0xFFCE93D8))
                val lx = hx + tilePx * 2.6f
                val ly = floorY - tilePx * 3.6f
                drawRect(PureWhite, Offset(lx - tilePx * 0.12f, ly), Size(tilePx * 0.24f, tilePx * 3.6f))
                val lolliCol = if (i % 2 == 0) Color(0xFFFF4081) else Color(0xFF29B6F6)
                drawCircle(lolliCol, radius = tilePx * 0.95f, center = Offset(lx, ly))
                drawCircle(PureWhite, radius = tilePx * 0.55f, center = Offset(lx, ly), style = Stroke(width = 3.5f))
            }
        }

        MarioLevelTheme.GHOST_SHIP -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF030B14), Color(0xFF0A1F2E), Color(0xFF103642))),
                size = size
            )
            val moonX = size.width * 0.78f
            val moonY = tilePx * 2.4f
            drawCircle(Color(0x3369F0AE), radius = tilePx * 2.4f, center = Offset(moonX, moonY))
            drawCircle(Color(0xDDE0F2F1), radius = tilePx * 1.15f, center = Offset(moonX, moonY))
            drawCircle(Color(0xFF071521), radius = tilePx * 0.98f, center = Offset(moonX + tilePx * 0.42f, moonY - tilePx * 0.15f))

            val mSpan = tilePx * 14f
            val mShift = (camX * tilePx * 0.30f) % mSpan
            val lanternPulse = 0.60f + 0.35f * sin(animTime * 4.5f)
            for (i in -1..4) {
                val mx = i * mSpan - mShift + tilePx * 3f
                drawRect(Color(0xFF1B120D), Offset(mx, tilePx * 1.2f), Size(tilePx * 0.65f, floorY - tilePx * 1.2f))
                drawRect(Color(0xFF1B120D), Offset(mx - tilePx * 2.8f, tilePx * 3.0f), Size(tilePx * 6.2f, tilePx * 0.35f))
                val sail = Path().apply {
                    moveTo(mx - tilePx * 2.5f, tilePx * 3.35f)
                    lineTo(mx + tilePx * 3.1f, tilePx * 3.35f)
                    lineTo(mx + tilePx * 2.4f, tilePx * 7.8f)
                    lineTo(mx + tilePx * 0.6f, tilePx * 6.9f)
                    lineTo(mx - tilePx * 1.0f, tilePx * 8.1f)
                    lineTo(mx - tilePx * 2.2f, tilePx * 6.8f)
                    close()
                }
                drawPath(sail, Color(0x5537474F))
                val lx = mx + tilePx * 2.9f
                val ly = tilePx * 4.2f
                drawCircle(Color(0xFF69F0AE).copy(alpha = lanternPulse * 0.45f), radius = tilePx * 1.15f, center = Offset(lx, ly))
                drawCircle(Color(0xFFB9F6CA).copy(alpha = lanternPulse), radius = tilePx * 0.32f, center = Offset(lx, ly))
            }
        }

        MarioLevelTheme.VOLCANO_PEAK -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF140505), Color(0xFF3E1008), Color(0xFF7A220B))),
                size = size
            )
            val vSpan = tilePx * 18f
            val vShift = (camX * tilePx * 0.24f) % vSpan
            val eruptGlow = 0.55f + 0.40f * sin(animTime * 5.0f)
            for (i in -1..3) {
                val vx = i * vSpan - vShift
                val peakX = vx + tilePx * 7.5f
                val peakY = floorY - tilePx * 7.0f
                drawCircle(Color(0xFFFF5722).copy(alpha = eruptGlow * 0.45f), radius = tilePx * 2.8f, center = Offset(peakX, peakY))
                drawCircle(Color(0xFFFFD54F).copy(alpha = eruptGlow * 0.65f), radius = tilePx * 1.2f, center = Offset(peakX, peakY))
                val volc = Path().apply {
                    moveTo(vx, floorY)
                    lineTo(peakX - tilePx * 1.2f, peakY)
                    lineTo(peakX + tilePx * 1.2f, peakY)
                    lineTo(vx + tilePx * 15f, floorY)
                    close()
                }
                drawPath(volc, Color(0xFF2B0E0A))
                val stream = Path().apply {
                    moveTo(peakX - tilePx * 0.4f, peakY)
                    lineTo(peakX + tilePx * 0.4f, peakY)
                    lineTo(peakX + tilePx * 1.4f, floorY)
                    lineTo(peakX - tilePx * 0.6f, floorY)
                    close()
                }
                drawPath(stream, Color(0xBBFF5722))
            }
        }

        MarioLevelTheme.DIAMOND_ICE_CAVE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF041424), Color(0xFF0B2F4A), Color(0xFF154E70))),
                size = size
            )
            val cSpan = tilePx * 11f
            val cShift = (camX * tilePx * 0.30f) % cSpan
            val gleam = 0.55f + 0.40f * sin(animTime * 3.8f)
            for (i in -1..5) {
                val cx = i * cSpan - cShift + tilePx * 1.5f
                val icicle = Path().apply {
                    moveTo(cx, 0f)
                    lineTo(cx + tilePx * 1.2f, 0f)
                    lineTo(cx + tilePx * 0.6f, tilePx * 3.2f)
                    close()
                }
                drawPath(icicle, Color(0x5584FFFF))
                val gem = Path().apply {
                    moveTo(cx + tilePx * 3.0f, floorY)
                    lineTo(cx + tilePx * 3.9f, floorY - tilePx * 4.2f)
                    lineTo(cx + tilePx * 4.8f, floorY)
                    close()
                }
                drawPath(gem, Color(0x4400E5FF))
                drawPath(gem, Color(0xFF84FFFF).copy(alpha = gleam), style = Stroke(width = 2.6f))
            }
        }

        MarioLevelTheme.TIME_ZERO_ZONE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF060B24), Color(0xFF10224F), Color(0xFF2A3B6E))),
                size = size
            )
            val cSpan = tilePx * 15f
            val cShift = (camX * tilePx * 0.22f) % cSpan
            for (i in -1..3) {
                val cx = i * cSpan - cShift + tilePx * 6.5f
                val cy = tilePx * 4.6f
                val r = tilePx * 2.5f
                drawCircle(Color(0x2240C4FF), radius = r * 1.15f, center = Offset(cx, cy))
                drawCircle(Color(0x88FFD54F), radius = r, center = Offset(cx, cy), style = Stroke(width = 3.2f))
                drawCircle(Color(0x5540C4FF), radius = r * 0.78f, center = Offset(cx, cy), style = Stroke(width = 2.0f))
                val minAng = animTime * 1.8f + i
                val hrAng = animTime * 0.35f + i
                drawLine(
                    color = Color(0xDDFFD54F),
                    start = Offset(cx, cy),
                    end = Offset(cx + cos(minAng) * (r * 0.80f), cy + sin(minAng) * (r * 0.80f)),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xDD80D8FF),
                    start = Offset(cx, cy),
                    end = Offset(cx + cos(hrAng) * (r * 0.52f), cy + sin(hrAng) * (r * 0.52f)),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }
        }

        MarioLevelTheme.GOLDEN_SKY_BRIDGE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF3E1F47), Color(0xFFD97724), Color(0xFFFFE082))),
                size = size
            )
            val sunX = size.width * 0.52f
            val sunY = tilePx * 3.0f
            drawCircle(Color(0x38FFF59D), radius = tilePx * 3.8f, center = Offset(sunX, sunY))
            drawCircle(Color(0xDDFFFDE7), radius = tilePx * 1.5f, center = Offset(sunX, sunY))

            val tSpan = tilePx * 14f
            val tShift = (camX * tilePx * 0.26f) % tSpan
            for (i in -1..4) {
                val tx = i * tSpan - tShift + tilePx * 2f
                drawRect(Color(0x77FFE082), Offset(tx, floorY - tilePx * 5.2f), Size(tilePx * 2.2f, tilePx * 5.2f))
                val dome = Path().apply {
                    moveTo(tx - tilePx * 0.2f, floorY - tilePx * 5.2f)
                    lineTo(tx + tilePx * 1.1f, floorY - tilePx * 7.4f)
                    lineTo(tx + tilePx * 2.4f, floorY - tilePx * 5.2f)
                    close()
                }
                drawPath(dome, Color(0xAAFFD54F))
                drawCloud(tx + tilePx * 1.1f, floorY - tilePx * 1.3f, tilePx * 1.05f)
            }
        }

        MarioLevelTheme.SHADOW_THRONE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF050008), Color(0xFF1F032B), Color(0xFF4A0726))),
                size = size
            )
            val moonX = size.width * 0.70f
            val moonY = tilePx * 3.5f
            val eclipsePulse = 1f + sin(animTime * 2.8f) * 0.06f
            drawCircle(Color(0x55FF1744), radius = tilePx * 3.3f * eclipsePulse, center = Offset(moonX, moonY))
            drawCircle(Color(0xDDFF1744), radius = tilePx * 2.0f, center = Offset(moonX, moonY))
            drawCircle(Color(0xFF090010), radius = tilePx * 1.72f, center = Offset(moonX, moonY))

            val flashPhase = sin(animTime * 2.3f) * sin(animTime * 7.1f)
            if (flashPhase > 0.87f) {
                drawRect(Color(0x28EA80FC), size = size)
                val boltX = size.width * 0.34f
                val bolt = Path().apply {
                    moveTo(boltX, 0f)
                    lineTo(boltX + tilePx * 0.7f, tilePx * 2.8f)
                    lineTo(boltX - tilePx * 0.3f, tilePx * 3.4f)
                    lineTo(boltX + tilePx * 0.9f, tilePx * 6.8f)
                }
                drawPath(bolt, Color(0xEEF3E5F5), style = Stroke(width = 4f))
            }

            val sSpan = tilePx * 11f
            val sShift = (camX * tilePx * 0.36f) % sSpan
            for (i in -1..5) {
                val sx = i * sSpan - sShift
                drawRect(Color(0xAA0C0214), Offset(sx, floorY - tilePx * 6.0f), Size(tilePx * 2.4f, tilePx * 6.0f))
                val spire = Path().apply {
                    moveTo(sx - tilePx * 0.25f, floorY - tilePx * 6.0f)
                    lineTo(sx + tilePx * 1.2f, floorY - tilePx * 8.6f)
                    lineTo(sx + tilePx * 2.65f, floorY - tilePx * 6.0f)
                    close()
                }
                drawPath(spire, Color(0xCC0C0214))
                drawLine(Color(0x66D500F9), Offset(sx + tilePx * 1.2f, floorY - tilePx * 8.6f), Offset(sx + tilePx * 1.2f, floorY), strokeWidth = 2f)
            }
        }

        else -> Unit
    }
}

internal fun DrawScope.drawWorld3GroundTile(
    theme: MarioLevelTheme,
    px: Float,
    py: Float,
    s: Float
) {
    when (theme) {
        MarioLevelTheme.BAMBOO_VALLEY -> {
            drawRect(Color(0xFF4E342E), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF3E2723), Offset(px + s * 0.14f, py + s * 0.46f), Size(s * 0.36f, s * 0.24f))
            drawRect(Color(0xFF2E7D32), Offset(px, py), Size(s + 1f, s * 0.28f))
            drawRect(Color(0xFF81C784), Offset(px, py), Size(s + 1f, s * 0.10f))
        }
        MarioLevelTheme.GOLDEN_TEMPLE -> {
            drawRect(Color(0xFF4A3516), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF6B4E20), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFFFD54F), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
        }
        MarioLevelTheme.CANDY_VILLAGE -> {
            drawRect(Color(0xFFA15C44), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF8C4934), Offset(px + s * 0.12f, py + s * 0.44f), Size(s * 0.38f, s * 0.24f))
            drawRect(Color(0xFFFF80AB), Offset(px, py), Size(s + 1f, s * 0.28f))
            drawRect(Color(0xFFFFF0F6), Offset(px, py), Size(s + 1f, s * 0.11f))
        }
        MarioLevelTheme.GHOST_SHIP -> {
            drawRect(Color(0xFF2B1D14), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF3E2B1E), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFF69F0AE), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.5f)
        }
        MarioLevelTheme.VOLCANO_PEAK -> {
            drawRect(Color(0xFF26120E), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF3E1C14), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFFF5722), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
        }
        MarioLevelTheme.DIAMOND_ICE_CAVE -> {
            drawRect(Color(0xFF006080), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF26C6DA), Offset(px + 2f, py + s * 0.26f), Size(s - 4f, s * 0.70f))
            drawRect(Color(0xFFE0F7FA), Offset(px, py), Size(s + 1f, s * 0.28f))
            drawLine(Color(0xFF84FFFF), Offset(px, py + s * 0.28f), Offset(px + s, py + s * 0.28f), strokeWidth = 2.2f)
        }
        MarioLevelTheme.TIME_ZERO_ZONE -> {
            drawRect(Color(0xFF142147), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF21366E), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFF40C4FF), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
        }
        MarioLevelTheme.GOLDEN_SKY_BRIDGE -> {
            drawRect(Color(0xFFB27B22), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFFD99B2B), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFFFFF8E1), Offset(px, py), Size(s + 1f, s * 0.22f))
        }
        MarioLevelTheme.SHADOW_THRONE -> {
            drawRect(Color(0xFF16041F), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF2A093B), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFD500F9), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 3f)
        }
        else -> Unit
    }
}

internal fun DrawScope.drawWorld3AmbientParticle(
    theme: MarioLevelTheme,
    px: Float,
    py: Float,
    s: Float,
    col: Color,
    alpha: Float
): Boolean {
    return when (theme) {
        MarioLevelTheme.GOLDEN_TEMPLE,
        MarioLevelTheme.GOLDEN_SKY_BRIDGE,
        MarioLevelTheme.SHADOW_THRONE -> {
            drawCircle(col.copy(alpha = alpha * 0.4f), radius = s * 1.35f, center = Offset(px, py))
            drawCircle(col, radius = s * 0.55f, center = Offset(px, py))
            true
        }
        MarioLevelTheme.TIME_ZERO_ZONE -> {
            drawLine(
                color = col,
                start = Offset(px - s * 1.6f, py),
                end = Offset(px + s * 1.6f, py),
                strokeWidth = (s * 0.45f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
            true
        }
        MarioLevelTheme.GHOST_SHIP -> {
            drawLine(
                color = col,
                start = Offset(px, py),
                end = Offset(px - s * 1.1f, py + s * 1.5f),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
            true
        }
        MarioLevelTheme.BAMBOO_VALLEY -> {
            drawOval(col, Offset(px - s * 0.75f, py - s * 0.40f), Size(s * 1.5f, s * 0.80f))
            true
        }
        MarioLevelTheme.CANDY_VILLAGE -> {
            drawCircle(col, radius = s * 0.52f, center = Offset(px, py))
            true
        }
        MarioLevelTheme.DIAMOND_ICE_CAVE -> {
            val d = Path().apply {
                moveTo(px, py - s * 0.75f)
                lineTo(px + s * 0.55f, py)
                lineTo(px, py + s * 0.75f)
                lineTo(px - s * 0.55f, py)
                close()
            }
            drawPath(d, col)
            true
        }
        else -> false
    }
}
