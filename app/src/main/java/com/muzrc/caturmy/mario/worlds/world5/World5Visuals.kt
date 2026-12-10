package com.muzrc.caturmy.mario.worlds.world5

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
import com.muzrc.caturmy.ui.theme.PureWhite
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun world5ThemeAccent(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.SHINOBI_ROOFTOPS -> Color(0xFFEF5350)
    MarioLevelTheme.MINE_RAIL_TUNNEL -> Color(0xFFFFCA28)
    MarioLevelTheme.MIDNIGHT_CIRCUS -> Color(0xFFFF5252)
    MarioLevelTheme.MAGNETIC_CITY -> Color(0xFF448AFF)
    MarioLevelTheme.POLAR_AURORA_PEAKS -> Color(0xFF69F0AE)
    MarioLevelTheme.TOY_BLOCK_TOWN -> Color(0xFFFFEB3B)
    MarioLevelTheme.HOURGLASS_SANDSTORM -> Color(0xFFFFB74D)
    MarioLevelTheme.SOLAR_CORE_REACTOR -> Color(0xFFFF6D00)
    MarioLevelTheme.COSMIC_EMPEROR_PALACE -> Color(0xFFE040FB)
    else -> Color(0xFFEF5350)
}

internal fun world5CastleColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.SHINOBI_ROOFTOPS -> Color(0xFF263238)
    MarioLevelTheme.MINE_RAIL_TUNNEL -> Color(0xFF5D4037)
    MarioLevelTheme.MIDNIGHT_CIRCUS -> Color(0xFFC62828)
    MarioLevelTheme.MAGNETIC_CITY -> Color(0xFF1565C0)
    MarioLevelTheme.POLAR_AURORA_PEAKS -> Color(0xFF00796B)
    MarioLevelTheme.TOY_BLOCK_TOWN -> Color(0xFFEF5350)
    MarioLevelTheme.HOURGLASS_SANDSTORM -> Color(0xFF8C561E)
    MarioLevelTheme.SOLAR_CORE_REACTOR -> Color(0xFFBF360C)
    MarioLevelTheme.COSMIC_EMPEROR_PALACE -> Color(0xFF4A148C)
    else -> Color(0xFFB85428)
}

internal fun world5BrickColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.SHINOBI_ROOFTOPS -> Color(0xFF455A64)
    MarioLevelTheme.MINE_RAIL_TUNNEL -> Color(0xFF8D6E63)
    MarioLevelTheme.MIDNIGHT_CIRCUS -> Color(0xFFD32F2F)
    MarioLevelTheme.MAGNETIC_CITY -> Color(0xFF1E88E5)
    MarioLevelTheme.POLAR_AURORA_PEAKS -> Color(0xFF26A69A)
    MarioLevelTheme.TOY_BLOCK_TOWN -> Color(0xFFEF5350)
    MarioLevelTheme.HOURGLASS_SANDSTORM -> Color(0xFFC68425)
    MarioLevelTheme.SOLAR_CORE_REACTOR -> Color(0xFFE65100)
    MarioLevelTheme.COSMIC_EMPEROR_PALACE -> Color(0xFF6A1B9A)
    else -> Color(0xFF455A64)
}

internal fun world5HardBlockColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.SHINOBI_ROOFTOPS -> Color(0xFF607D8B)
    MarioLevelTheme.MINE_RAIL_TUNNEL -> Color(0xFFA1887F)
    MarioLevelTheme.MIDNIGHT_CIRCUS -> Color(0xFFFFCA28)
    MarioLevelTheme.MAGNETIC_CITY -> Color(0xFF546E7A)
    MarioLevelTheme.POLAR_AURORA_PEAKS -> Color(0xFF80DEEA)
    MarioLevelTheme.TOY_BLOCK_TOWN -> Color(0xFF66BB6A)
    MarioLevelTheme.HOURGLASS_SANDSTORM -> Color(0xFFE6A23C)
    MarioLevelTheme.SOLAR_CORE_REACTOR -> Color(0xFFFFAB00)
    MarioLevelTheme.COSMIC_EMPEROR_PALACE -> Color(0xFFB388FF)
    else -> Color(0xFF9E7B56)
}

internal fun DrawScope.drawWorld5FloorHazard(
    theme: MarioLevelTheme,
    camX: Float,
    tilePx: Float,
    animTime: Float
) {
    when (theme) {
        MarioLevelTheme.SOLAR_CORE_REACTOR -> {
            val solarTop = (MarioLevels.ROWS - 1.35f) * tilePx
            val wave = sin(animTime * 8.6f) * (tilePx * 0.12f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xEEFFF59D), Color(0xEEFF6D00), Color(0xFFB71C1C))),
                topLeft = Offset(0f, solarTop + wave),
                size = Size(size.width, size.height - solarTop + tilePx)
            )
            drawLine(
                color = Color(0xEEFFFFFF),
                start = Offset(0f, solarTop + wave + 2f),
                end = Offset(size.width, solarTop + wave + 2f),
                strokeWidth = 3.2f
            )
        }
        MarioLevelTheme.COSMIC_EMPEROR_PALACE -> {
            val voidTop = (MarioLevels.ROWS - 1.34f) * tilePx
            val wave = sin(animTime * 7.6f) * (tilePx * 0.11f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xDDFFD54F), Color(0xDD7C4DFF), Color(0xFF05020C))),
                topLeft = Offset(0f, voidTop + wave),
                size = Size(size.width, size.height - voidTop + tilePx)
            )
            drawLine(
                color = Color(0xEEFFFFFF),
                start = Offset(0f, voidTop + wave + 2f),
                end = Offset(size.width, voidTop + wave + 2f),
                strokeWidth = 2.8f
            )
        }
        else -> Unit
    }
}

internal fun DrawScope.drawWorld5Parallax(
    theme: MarioLevelTheme,
    camX: Float,
    tilePx: Float,
    animTime: Float
) {
    val floorY = (MarioLevels.ROWS - 2) * tilePx
    when (theme) {
        MarioLevelTheme.SHINOBI_ROOFTOPS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0A0D1E), Color(0xFF1A2342), Color(0xFF2E3B63))),
                size = size
            )
            val moonX = size.width * 0.78f
            val moonY = tilePx * 2.7f
            drawCircle(Color(0x28FFF8E1), radius = tilePx * 3.1f, center = Offset(moonX, moonY))
            drawCircle(Color(0xEEFFFDE7), radius = tilePx * 1.45f, center = Offset(moonX, moonY))

            val sSpan = tilePx * 14f
            val sShift = (camX * tilePx * 0.34f) % sSpan
            val sway = sin(animTime * 2.6f) * tilePx * 0.14f
            for (i in -1..4) {
                val sx = i * sSpan - sShift
                val h = tilePx * (if (i % 2 == 0) 4.6f else 3.5f)
                drawRect(Color(0xFF141826), Offset(sx + tilePx * 1.2f, floorY - h), Size(tilePx * 7.8f, h))
                val roof = Path().apply {
                    moveTo(sx + tilePx * 0.2f, floorY - h + tilePx * 0.2f)
                    lineTo(sx + tilePx * 5.1f, floorY - h - tilePx * 1.8f)
                    lineTo(sx + tilePx * 10.0f, floorY - h + tilePx * 0.2f)
                    close()
                }
                drawPath(roof, Color(0xFF263238))
                drawPath(roof, Color(0x6690A4AE), style = Stroke(width = 2.2f))
                val lx = sx + tilePx * 9.3f + sway
                val ly = floorY - h + tilePx * 0.9f
                drawCircle(Color(0x44EF5350), radius = tilePx * 0.95f, center = Offset(lx, ly))
                drawOval(Color(0xFFEF5350), Offset(lx - tilePx * 0.28f, ly - tilePx * 0.40f), Size(tilePx * 0.56f, tilePx * 0.80f))
                drawCircle(Color(0xFFFFE082), radius = tilePx * 0.16f, center = Offset(lx, ly))
            }
        }

        MarioLevelTheme.MINE_RAIL_TUNNEL -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF140D08), Color(0xFF281910), Color(0xFF3E2718))),
                size = size
            )
            val mSpan = tilePx * 11f
            val mShift = (camX * tilePx * 0.34f) % mSpan
            val flicker = 0.65f + 0.30f * sin(animTime * 5.6f)
            drawLine(Color(0x8890A4AE), Offset(0f, floorY - tilePx * 0.5f), Offset(size.width, floorY - tilePx * 0.5f), strokeWidth = 3.2f)
            for (i in -1..5) {
                val mx = i * mSpan - mShift
                drawRect(Color(0xFF4E342E), Offset(mx, 0f), Size(tilePx * 1.15f, floorY))
                drawRect(Color(0xFF3E2723), Offset(mx, tilePx * 1.0f), Size(mSpan, tilePx * 0.65f))
                val lx = mx + mSpan * 0.52f
                val ly = tilePx * 2.8f
                drawLine(Color(0xFF795548), Offset(lx, tilePx * 1.65f), Offset(lx, ly), strokeWidth = 2.2f)
                drawCircle(Color(0xFFFFD54F).copy(alpha = flicker * 0.35f), radius = tilePx * 1.65f, center = Offset(lx, ly))
                drawCircle(Color(0xFFFFF59D).copy(alpha = flicker), radius = tilePx * 0.36f, center = Offset(lx, ly))
                drawCircle(Color(0x77FFCA28), radius = tilePx * 0.22f, center = Offset(mx + tilePx * 3.2f, floorY - tilePx * 2.8f))
                drawCircle(Color(0x77FFD54F), radius = tilePx * 0.18f, center = Offset(mx + tilePx * 7.6f, floorY - tilePx * 4.2f))
            }
        }

        MarioLevelTheme.MIDNIGHT_CIRCUS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF100726), Color(0xFF28124D), Color(0xFF4A1B5C))),
                size = size
            )
            val fx = size.width * 0.72f
            val fy = floorY - tilePx * 4.3f
            val fr = tilePx * 3.2f
            drawCircle(Color(0x88FFD740), radius = fr, center = Offset(fx, fy), style = Stroke(width = 3.2f))
            drawCircle(Color(0x55FF5252), radius = fr * 0.72f, center = Offset(fx, fy), style = Stroke(width = 2.2f))
            drawLine(Color(0xAA4E342E), Offset(fx, fy), Offset(fx - tilePx * 1.8f, floorY), strokeWidth = 4f)
            drawLine(Color(0xAA4E342E), Offset(fx, fy), Offset(fx + tilePx * 1.8f, floorY), strokeWidth = 4f)
            for (k in 0 until 8) {
                val ang = animTime * 0.65f + k * (6.2831855f / 8f)
                val gx = fx + cos(ang) * fr
                val gy = fy + sin(ang) * fr
                drawLine(Color(0x55FFE082), Offset(fx, fy), Offset(gx, gy), strokeWidth = 1.8f)
                drawCircle(if (k % 2 == 0) Color(0xFFFF5252) else Color(0xFF40C4FF), radius = tilePx * 0.30f, center = Offset(gx, gy))
            }

            val tSpan = tilePx * 15f
            val tShift = (camX * tilePx * 0.34f) % tSpan
            for (i in -1..4) {
                val tx = i * tSpan - tShift
                val tent = Path().apply {
                    moveTo(tx, floorY)
                    lineTo(tx + tilePx * 4.2f, floorY - tilePx * 4.4f)
                    lineTo(tx + tilePx * 8.4f, floorY)
                    close()
                }
                drawPath(tent, if (i % 2 == 0) Color(0xBBC62828) else Color(0xBBAD1457))
                val stripe = Path().apply {
                    moveTo(tx + tilePx * 2.6f, floorY)
                    lineTo(tx + tilePx * 4.2f, floorY - tilePx * 4.4f)
                    lineTo(tx + tilePx * 5.8f, floorY)
                    close()
                }
                drawPath(stripe, Color(0xCCFFD740))
            }
        }

        MarioLevelTheme.MAGNETIC_CITY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF070D1F), Color(0xFF122347), Color(0xFF1F3666))),
                size = size
            )
            val mSpan = tilePx * 13f
            val mShift = (camX * tilePx * 0.32f) % mSpan
            val pulse = 0.55f + 0.40f * sin(animTime * 4.6f)
            for (i in -1..4) {
                val mx = i * mSpan - mShift + tilePx * 2f
                val isNorth = i % 2 == 0
                val poleCol = if (isNorth) Color(0xFFFF5252) else Color(0xFF448AFF)
                drawRect(Color(0xFF263238), Offset(mx, floorY - tilePx * 6.0f), Size(tilePx * 2.2f, tilePx * 6.0f))
                drawRect(poleCol.copy(alpha = 0.85f), Offset(mx - tilePx * 0.3f, floorY - tilePx * 6.8f), Size(tilePx * 2.8f, tilePx * 1.1f))
                drawCircle(poleCol.copy(alpha = pulse * 0.32f), radius = tilePx * 2.2f, center = Offset(mx + tilePx * 1.1f, floorY - tilePx * 6.2f), style = Stroke(width = 2.6f))
                drawCircle(poleCol.copy(alpha = pulse * 0.20f), radius = tilePx * 3.1f, center = Offset(mx + tilePx * 1.1f, floorY - tilePx * 6.2f), style = Stroke(width = 2.0f))
            }
        }

        MarioLevelTheme.POLAR_AURORA_PEAKS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF040B1A), Color(0xFF0C2240), Color(0xFF193C5E))),
                size = size
            )
            val wave1 = sin(animTime * 1.6f) * tilePx * 0.45f
            val wave2 = cos(animTime * 1.3f) * tilePx * 0.40f
            drawOval(
                color = Color(0x3369F0AE),
                topLeft = Offset(size.width * 0.05f, tilePx * 0.9f + wave1),
                size = Size(size.width * 0.85f, tilePx * 2.6f)
            )
            drawOval(
                color = Color(0x2AEA80FC),
                topLeft = Offset(size.width * 0.14f, tilePx * 1.9f + wave2),
                size = Size(size.width * 0.78f, tilePx * 2.4f)
            )
            val pSpan = tilePx * 15f
            val pShift = (camX * tilePx * 0.30f) % pSpan
            for (i in -1..4) {
                val px = i * pSpan - pShift
                val peak = Path().apply {
                    moveTo(px, floorY)
                    lineTo(px + tilePx * 5.5f, floorY - tilePx * 6.2f)
                    lineTo(px + tilePx * 11.2f, floorY)
                    close()
                }
                drawPath(peak, Color(0xFF284B6E))
                val iceEdge = Path().apply {
                    moveTo(px + tilePx * 5.5f, floorY - tilePx * 6.2f)
                    lineTo(px + tilePx * 7.4f, floorY - tilePx * 3.8f)
                    lineTo(px + tilePx * 5.5f, floorY - tilePx * 4.2f)
                    lineTo(px + tilePx * 3.6f, floorY - tilePx * 3.8f)
                    close()
                }
                drawPath(iceEdge, Color(0xCCE0F7FA))
            }
        }

        MarioLevelTheme.TOY_BLOCK_TOWN -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF29B6F6), Color(0xFF81D4FA), Color(0xFFFFF9C4))),
                size = size
            )
            val tSpan = tilePx * 13f
            val tShift = (camX * tilePx * 0.34f) % tSpan
            for (i in -1..4) {
                val tx = i * tSpan - tShift + tilePx * 1.2f
                val bCol1 = when (abs(i) % 3) {
                    0 -> Color(0xFFEF5350)
                    1 -> Color(0xFFFFCA28)
                    else -> Color(0xFF42A5F5)
                }
                val bCol2 = when (abs(i) % 3) {
                    0 -> Color(0xFF66BB6A)
                    1 -> Color(0xFFEF5350)
                    else -> Color(0xFFFFCA28)
                }
                drawRect(bCol1, Offset(tx, floorY - tilePx * 3.6f), Size(tilePx * 3.2f, tilePx * 3.6f))
                drawRect(bCol2, Offset(tx + tilePx * 0.5f, floorY - tilePx * 5.4f), Size(tilePx * 2.2f, tilePx * 1.8f))
                drawRect(bCol2, Offset(tx + tilePx * 0.8f, floorY - tilePx * 5.75f), Size(tilePx * 0.55f, tilePx * 0.35f))
                drawRect(bCol2, Offset(tx + tilePx * 1.85f, floorY - tilePx * 5.75f), Size(tilePx * 0.55f, tilePx * 0.35f))
                val wx = tx + tilePx * 6.5f
                val wy = floorY - tilePx * 4.4f
                drawLine(Color(0xFF8D6E63), Offset(wx, wy), Offset(wx, floorY), strokeWidth = 3f)
                for (b in 0 until 4) {
                    val ang = animTime * 3.6f + b * 1.5707963f
                    val ex = wx + cos(ang) * tilePx * 1.15f
                    val ey = wy + sin(ang) * tilePx * 1.15f
                    drawLine(if (b % 2 == 0) Color(0xFFFF5252) else Color(0xFFFFEB3B), Offset(wx, wy), Offset(ex, ey), strokeWidth = 4.5f, cap = StrokeCap.Round)
                }
                drawCircle(PureWhite, radius = tilePx * 0.22f, center = Offset(wx, wy))
            }
        }

        MarioLevelTheme.HOURGLASS_SANDSTORM -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF3E2008), Color(0xFF8D4E13), Color(0xFFD9953B))),
                size = size
            )
            val hSpan = tilePx * 15f
            val hShift = (camX * tilePx * 0.28f) % hSpan
            for (i in -1..4) {
                val hx = i * hSpan - hShift + tilePx * 3f
                val topY = floorY - tilePx * 6.8f
                val midY = floorY - tilePx * 3.4f
                val topTri = Path().apply {
                    moveTo(hx, topY)
                    lineTo(hx + tilePx * 3.8f, topY)
                    lineTo(hx + tilePx * 1.9f, midY)
                    close()
                }
                val botTri = Path().apply {
                    moveTo(hx + tilePx * 1.9f, midY)
                    lineTo(hx + tilePx * 3.8f, floorY)
                    lineTo(hx, floorY)
                    close()
                }
                drawPath(topTri, Color(0x66FFE082))
                drawPath(botTri, Color(0x88FFB300))
                drawPath(topTri, Color(0xAA4E342E), style = Stroke(width = 2.8f))
                drawPath(botTri, Color(0xAA4E342E), style = Stroke(width = 2.8f))
                drawLine(Color(0xDDFFF176), Offset(hx + tilePx * 1.9f, midY), Offset(hx + tilePx * 1.9f, floorY), strokeWidth = 2.4f)
            }
        }

        MarioLevelTheme.SOLAR_CORE_REACTOR -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF2B0602), Color(0xFF8C1D04), Color(0xFFE65100))),
                size = size
            )
            val sx = size.width * 0.68f
            val sy = tilePx * 4.4f
            val pulse = 1f + sin(animTime * 4.4f) * 0.08f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xCCFFFFFF), Color(0x99FFD54F), Color(0x00FF6D00)),
                    center = Offset(sx, sy),
                    radius = tilePx * 4.6f * pulse
                ),
                radius = tilePx * 4.6f * pulse,
                center = Offset(sx, sy)
            )
            val rSpan = tilePx * 13f
            val rShift = (camX * tilePx * 0.34f) % rSpan
            for (i in -1..4) {
                val rx = i * rSpan - rShift
                drawOval(
                    color = Color(0x88FFD54F),
                    topLeft = Offset(rx + tilePx * 1.2f, floorY - tilePx * 4.6f),
                    size = Size(tilePx * 6.0f, tilePx * 5.2f),
                    style = Stroke(width = 3.5f)
                )
                drawRect(Color(0xAA3E1208), Offset(rx, floorY - tilePx * 5.8f), Size(tilePx * 1.5f, tilePx * 5.8f))
            }
        }

        MarioLevelTheme.COSMIC_EMPEROR_PALACE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF04020B), Color(0xFF170B33), Color(0xFF2E124F))),
                size = size
            )
            val bx = size.width * 0.64f
            val by = tilePx * 3.9f
            val pulse = 1f + sin(animTime * 3.0f) * 0.07f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF000000), Color(0xDDFFD54F), Color(0x66B388FF), Color(0x00000000)),
                    center = Offset(bx, by),
                    radius = tilePx * 4.4f * pulse
                ),
                radius = tilePx * 4.4f * pulse,
                center = Offset(bx, by)
            )
            drawCircle(Color(0xFF030108), radius = tilePx * 1.45f, center = Offset(bx, by))
            drawCircle(Color(0xEEFFFFFF), radius = tilePx * 1.55f, center = Offset(bx, by), style = Stroke(width = 3.2f))
            drawOval(
                color = Color(0xCCFFD54F),
                topLeft = Offset(bx - tilePx * 3.8f, by - tilePx * 0.65f),
                size = Size(tilePx * 7.6f, tilePx * 1.3f),
                style = Stroke(width = 3.4f)
            )
            val flashPhase = sin(animTime * 2.5f) * sin(animTime * 8.1f)
            if (flashPhase > 0.88f) {
                drawRect(Color(0x24FFFFFF), size = size)
                val lx = size.width * 0.28f
                val bolt = Path().apply {
                    moveTo(lx, 0f)
                    lineTo(lx + tilePx * 0.7f, tilePx * 2.5f)
                    lineTo(lx - tilePx * 0.4f, tilePx * 3.4f)
                    lineTo(lx + tilePx * 0.9f, tilePx * 6.8f)
                }
                drawPath(bolt, Color(0xEEFFFFFF), style = Stroke(width = 4f))
            }
            val cSpan = tilePx * 12f
            val cShift = (camX * tilePx * 0.36f) % cSpan
            for (i in -1..5) {
                val cx = i * cSpan - cShift
                drawRect(Color(0xCC0D071E), Offset(cx, floorY - tilePx * 6.6f), Size(tilePx * 2.2f, tilePx * 6.6f))
                drawLine(Color(0x99FFD54F), Offset(cx + tilePx * 0.25f, floorY - tilePx * 6.6f), Offset(cx + tilePx * 0.25f, floorY), strokeWidth = 2.2f)
                drawLine(Color(0x99FFFFFF), Offset(cx + tilePx * 1.95f, floorY - tilePx * 6.6f), Offset(cx + tilePx * 1.95f, floorY), strokeWidth = 2.2f)
            }
        }

        else -> Unit
    }
}

internal fun DrawScope.drawWorld5GroundTile(
    theme: MarioLevelTheme,
    px: Float,
    py: Float,
    s: Float
) {
    when (theme) {
        MarioLevelTheme.SHINOBI_ROOFTOPS -> {
            drawRect(Color(0xFF1C2536), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF2B384F), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFF455A64), Offset(px, py), Size(s + 1f, s * 0.24f))
            drawLine(Color(0xFFEF5350), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.4f)
        }
        MarioLevelTheme.MINE_RAIL_TUNNEL -> {
            drawRect(Color(0xFF3E2723), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF5D4037), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFF78909C), Offset(px, py), Size(s + 1f, s * 0.22f))
            drawLine(Color(0xFFFFCA28), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.4f)
        }
        MarioLevelTheme.MIDNIGHT_CIRCUS -> {
            drawRect(Color(0xFF311B4F), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF4A2574), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFFD32F2F), Offset(px, py), Size(s + 1f, s * 0.26f))
            drawLine(Color(0xFFFFD740), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.6f)
        }
        MarioLevelTheme.MAGNETIC_CITY -> {
            drawRect(Color(0xFF1A2639), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF2A3B59), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFF448AFF), Offset(px, py + 2.5f), Offset(px + s * 0.5f, py + 2.5f), strokeWidth = 2.8f)
            drawLine(Color(0xFFFF5252), Offset(px + s * 0.5f, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
        }
        MarioLevelTheme.POLAR_AURORA_PEAKS -> {
            drawRect(Color(0xFF103452), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF1F547A), Offset(px + 2f, py + s * 0.26f), Size(s - 4f, s * 0.70f))
            drawRect(Color(0xFFE0F7FA), Offset(px, py), Size(s + 1f, s * 0.26f))
            drawLine(Color(0xFF69F0AE), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.5f)
        }
        MarioLevelTheme.TOY_BLOCK_TOWN -> {
            drawRect(Color(0xFF1E88E5), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF42A5F5), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFFFFCA28), Offset(px, py), Size(s + 1f, s * 0.26f))
            drawLine(Color(0xFFFFF59D), Offset(px, py + 2.2f), Offset(px + s, py + 2.2f), strokeWidth = 2.2f)
        }
        MarioLevelTheme.HOURGLASS_SANDSTORM -> {
            drawRect(Color(0xFF6D4014), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF8C561E), Offset(px + s * 0.14f, py + s * 0.44f), Size(s * 0.36f, s * 0.24f))
            drawRect(Color(0xFFD9953B), Offset(px, py), Size(s + 1f, s * 0.26f))
            drawLine(Color(0xFFFFE082), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.2f)
        }
        MarioLevelTheme.SOLAR_CORE_REACTOR -> {
            drawRect(Color(0xFF3E1208), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF6D220B), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFFFD54F), Offset(px, py + 2.6f), Offset(px + s, py + 2.6f), strokeWidth = 3f)
        }
        MarioLevelTheme.COSMIC_EMPEROR_PALACE -> {
            drawRect(Color(0xFF100824), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF24124A), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFFFFFFF), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 3f)
        }
        else -> Unit
    }
}

internal fun DrawScope.drawWorld5AmbientParticle(
    theme: MarioLevelTheme,
    px: Float,
    py: Float,
    s: Float,
    col: Color,
    alpha: Float
): Boolean {
    return when (theme) {
        MarioLevelTheme.MINE_RAIL_TUNNEL,
        MarioLevelTheme.POLAR_AURORA_PEAKS,
        MarioLevelTheme.SOLAR_CORE_REACTOR,
        MarioLevelTheme.COSMIC_EMPEROR_PALACE -> {
            drawCircle(col.copy(alpha = alpha * 0.4f), radius = s * 1.35f, center = Offset(px, py))
            drawCircle(col, radius = s * 0.55f, center = Offset(px, py))
            true
        }
        MarioLevelTheme.MAGNETIC_CITY,
        MarioLevelTheme.HOURGLASS_SANDSTORM -> {
            drawLine(
                color = col,
                start = Offset(px - s * 1.6f, py),
                end = Offset(px + s * 1.6f, py),
                strokeWidth = (s * 0.45f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
            true
        }
        MarioLevelTheme.SHINOBI_ROOFTOPS -> {
            drawOval(col, Offset(px - s * 0.75f, py - s * 0.40f), Size(s * 1.5f, s * 0.80f))
            true
        }
        MarioLevelTheme.MIDNIGHT_CIRCUS -> {
            drawCircle(col, radius = s * 0.52f, center = Offset(px, py))
            true
        }
        else -> false
    }
}
