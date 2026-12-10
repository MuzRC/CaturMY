package com.muzrc.caturmy.mario.worlds.world4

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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun world4ThemeAccent(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> Color(0xFF18FFFF)
    MarioLevelTheme.DINO_FOSSIL_VALLEY -> Color(0xFFFF7043)
    MarioLevelTheme.CLOUD_RAIL_VIADUCT -> Color(0xFF90CAF9)
    MarioLevelTheme.ATLANTIS_RUINS -> Color(0xFF64FFDA)
    MarioLevelTheme.TESLA_LAB -> Color(0xFF00E5FF)
    MarioLevelTheme.ORIGAMI_WORLD -> Color(0xFFFFAB91)
    MarioLevelTheme.FLOATING_LIBRARY -> Color(0xFFFFD54F)
    MarioLevelTheme.AIRSHIP_ARMADA -> Color(0xFFFFAB40)
    MarioLevelTheme.OMEGA_CITADEL -> Color(0xFFFF1744)
    else -> Color(0xFF18FFFF)
}

internal fun world4CastleColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> Color(0xFF4527A0)
    MarioLevelTheme.DINO_FOSSIL_VALLEY -> Color(0xFF8C3A20)
    MarioLevelTheme.CLOUD_RAIL_VIADUCT -> Color(0xFF455A64)
    MarioLevelTheme.ATLANTIS_RUINS -> Color(0xFF00796B)
    MarioLevelTheme.TESLA_LAB -> Color(0xFF1565C0)
    MarioLevelTheme.ORIGAMI_WORLD -> Color(0xFFFF7043)
    MarioLevelTheme.FLOATING_LIBRARY -> Color(0xFF5D4037)
    MarioLevelTheme.AIRSHIP_ARMADA -> Color(0xFF4E342E)
    MarioLevelTheme.OMEGA_CITADEL -> Color(0xFF880E4F)
    else -> Color(0xFFB85428)
}

internal fun world4BrickColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> Color(0xFF00ACC1)
    MarioLevelTheme.DINO_FOSSIL_VALLEY -> Color(0xFFBF360C)
    MarioLevelTheme.CLOUD_RAIL_VIADUCT -> Color(0xFF607D8B)
    MarioLevelTheme.ATLANTIS_RUINS -> Color(0xFF00897B)
    MarioLevelTheme.TESLA_LAB -> Color(0xFF0288D1)
    MarioLevelTheme.ORIGAMI_WORLD -> Color(0xFFFF7043)
    MarioLevelTheme.FLOATING_LIBRARY -> Color(0xFF8D6E63)
    MarioLevelTheme.AIRSHIP_ARMADA -> Color(0xFF795548)
    MarioLevelTheme.OMEGA_CITADEL -> Color(0xFFC62828)
    else -> Color(0xFF00ACC1)
}

internal fun world4HardBlockColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> Color(0xFF7E57C2)
    MarioLevelTheme.DINO_FOSSIL_VALLEY -> Color(0xFFD84315)
    MarioLevelTheme.CLOUD_RAIL_VIADUCT -> Color(0xFF78909C)
    MarioLevelTheme.ATLANTIS_RUINS -> Color(0xFF4DB6AC)
    MarioLevelTheme.TESLA_LAB -> Color(0xFF29B6F6)
    MarioLevelTheme.ORIGAMI_WORLD -> Color(0xFFFFAB91)
    MarioLevelTheme.FLOATING_LIBRARY -> Color(0xFFFFB300)
    MarioLevelTheme.AIRSHIP_ARMADA -> Color(0xFF8D6E63)
    MarioLevelTheme.OMEGA_CITADEL -> Color(0xFFFFB300)
    else -> Color(0xFF9E7B56)
}

internal fun DrawScope.drawWorld4FloorHazard(
    theme: MarioLevelTheme,
    camX: Float,
    tilePx: Float,
    animTime: Float
) {
    when (theme) {
        MarioLevelTheme.CLOUD_RAIL_VIADUCT -> {
            val cloudFloorY = (MarioLevels.ROWS - 0.55f) * tilePx
            val span = tilePx * 4.5f
            val shift = ((camX * tilePx * 0.5f) - animTime * 48f) % span
            for (i in -2..((size.width / span).toInt() + 4)) {
                val cx = i * span - shift
                drawCircle(Color(0xCCFFFFFF), radius = tilePx * 1.35f, center = Offset(cx, cloudFloorY))
                drawCircle(Color(0xDDE3F2FD), radius = tilePx * 1.10f, center = Offset(cx + tilePx * 1.8f, cloudFloorY + tilePx * 0.22f))
            }
        }
        MarioLevelTheme.ATLANTIS_RUINS -> {
            val aquaTop = (MarioLevels.ROWS - 1.20f) * tilePx
            val wave = sin(animTime * 4.2f) * (tilePx * 0.08f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0x7764FFDA), Color(0xBB00695C), Color(0xEE002429))),
                topLeft = Offset(0f, aquaTop + wave),
                size = Size(size.width, size.height - aquaTop + tilePx)
            )
            drawLine(
                color = Color(0xAA80DEEA),
                start = Offset(0f, aquaTop + wave + 2f),
                end = Offset(size.width, aquaTop + wave + 2f),
                strokeWidth = 2.6f
            )
        }
        MarioLevelTheme.AIRSHIP_ARMADA -> {
            val cloudFloorY = (MarioLevels.ROWS - 0.55f) * tilePx
            val span = tilePx * 4.6f
            val shift = ((camX * tilePx * 0.55f) + animTime * 40f) % span
            for (i in -1..((size.width / span).toInt() + 3)) {
                val cx = i * span - shift
                drawCircle(Color(0xCC37474F), radius = tilePx * 1.45f, center = Offset(cx, cloudFloorY))
                drawCircle(Color(0xDD4E342E), radius = tilePx * 1.15f, center = Offset(cx + tilePx * 1.9f, cloudFloorY + tilePx * 0.25f))
            }
        }
        MarioLevelTheme.OMEGA_CITADEL -> {
            val omegaTop = (MarioLevels.ROWS - 1.32f) * tilePx
            val wave = sin(animTime * 8.2f) * (tilePx * 0.11f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xEEFFD54F), Color(0xEEFF1744), Color(0xFF0B0A28))),
                topLeft = Offset(0f, omegaTop + wave),
                size = Size(size.width, size.height - omegaTop + tilePx)
            )
            drawLine(
                color = Color(0xDD00E5FF),
                start = Offset(0f, omegaTop + wave + 2f),
                end = Offset(size.width, omegaTop + wave + 2f),
                strokeWidth = 3f
            )
        }
        else -> Unit
    }
}

internal fun DrawScope.drawWorld4Parallax(
    theme: MarioLevelTheme,
    camX: Float,
    tilePx: Float,
    animTime: Float
) {
    val floorY = (MarioLevels.ROWS - 2) * tilePx
    when (theme) {
        MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0A0E2B), Color(0xFF1D1B54), Color(0xFF392878))),
                size = size
            )
            val mSpan = tilePx * 11f
            val mShift = (camX * tilePx * 0.34f) % mSpan
            val glow = 0.60f + 0.35f * sin(animTime * 3.4f)
            for (i in -1..5) {
                val mx = i * mSpan - mShift + tilePx * 2f
                val stemH = tilePx * (if (i % 2 == 0) 4.6f else 3.4f)
                val capW = tilePx * (if (i % 2 == 0) 4.2f else 3.2f)
                val capCol = if (i % 2 == 0) Color(0xFF00B8D4) else Color(0xFFAA00FF)
                val spotCol = if (i % 2 == 0) Color(0xFF84FFFF) else Color(0xFFEA80FC)
                drawRect(Color(0xAA4A3B7C), Offset(mx + capW * 0.35f, floorY - stemH), Size(capW * 0.30f, stemH))
                drawCircle(capCol.copy(alpha = glow * 0.25f), radius = capW * 0.72f, center = Offset(mx + capW * 0.5f, floorY - stemH))
                drawOval(capCol.copy(alpha = 0.85f), Offset(mx, floorY - stemH - tilePx * 1.4f), Size(capW, tilePx * 2.1f))
                drawCircle(spotCol.copy(alpha = glow), radius = tilePx * 0.28f, center = Offset(mx + capW * 0.30f, floorY - stemH - tilePx * 0.55f))
                drawCircle(spotCol.copy(alpha = glow), radius = tilePx * 0.22f, center = Offset(mx + capW * 0.66f, floorY - stemH - tilePx * 0.65f))
                drawCircle(spotCol.copy(alpha = glow), radius = tilePx * 0.18f, center = Offset(mx + capW * 0.50f, floorY - stemH - tilePx * 1.05f))
            }
        }

        MarioLevelTheme.DINO_FOSSIL_VALLEY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF3E180A), Color(0xFFA8421B), Color(0xFFE6995C))),
                size = size
            )
            val sunX = size.width * 0.76f
            val sunY = tilePx * 2.8f
            drawCircle(Color(0x33FFD180), radius = tilePx * 3.0f, center = Offset(sunX, sunY))
            drawCircle(Color(0xDDFFE0B2), radius = tilePx * 1.45f, center = Offset(sunX, sunY))

            val dSpan = tilePx * 16f
            val dShift = (camX * tilePx * 0.28f) % dSpan
            for (i in -1..3) {
                val dx = i * dSpan - dShift
                val mesa = Path().apply {
                    moveTo(dx, floorY)
                    lineTo(dx + tilePx * 1.8f, floorY - tilePx * 4.8f)
                    lineTo(dx + tilePx * 8.2f, floorY - tilePx * 4.8f)
                    lineTo(dx + tilePx * 10.2f, floorY)
                    close()
                }
                drawPath(mesa, Color(0xFF6D2B17))
                for (rib in 0..3) {
                    val rx = dx + tilePx * (10.5f + rib * 1.1f)
                    drawOval(
                        color = Color(0xBBEFEBE9),
                        topLeft = Offset(rx, floorY - tilePx * 3.5f),
                        size = Size(tilePx * 0.85f, tilePx * 4.4f),
                        style = Stroke(width = tilePx * 0.22f)
                    )
                }
            }
        }

        MarioLevelTheme.CLOUD_RAIL_VIADUCT -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5), Color(0xFFBBDEFB))),
                size = size
            )
            val cSpan = tilePx * 12f
            val cShift = ((camX * tilePx * 0.22f) - animTime * 36f) % cSpan
            for (i in -2..5) {
                val cx = i * cSpan - cShift + tilePx * 2f
                val cy = if (i % 2 == 0) tilePx * 1.8f else tilePx * 3.1f
                drawCloud(cx, cy, tilePx * 0.88f)
            }
            val vSpan = tilePx * 11f
            val vShift = (camX * tilePx * 0.36f) % vSpan
            for (i in -1..5) {
                val vx = i * vSpan - vShift
                drawRect(Color(0xAA455A64), Offset(vx, floorY - tilePx * 4.2f), Size(tilePx * 1.5f, tilePx * 4.2f))
                drawRect(Color(0xBB37474F), Offset(vx, floorY - tilePx * 4.4f), Size(vSpan, tilePx * 0.55f))
                drawRect(Color(0x99263238), Offset(vx + tilePx * 2.0f, floorY - tilePx * 6.0f), Size(tilePx * 6.5f, tilePx * 1.6f))
                for (w in 0..3) {
                    drawRect(Color(0xAAFFE082), Offset(vx + tilePx * (2.5f + w * 1.45f), floorY - tilePx * 5.6f), Size(tilePx * 0.85f, tilePx * 0.55f))
                }
            }
        }

        MarioLevelTheme.ATLANTIS_RUINS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF004D57), Color(0xFF007978), Color(0xFF002E38))),
                size = size
            )
            val rSpan = tilePx * 11f
            val rShift = (camX * tilePx * 0.18f) % rSpan
            for (i in -1..5) {
                val rx = i * rSpan - rShift + tilePx * 2f
                val beam = Path().apply {
                    moveTo(rx, 0f)
                    lineTo(rx + tilePx * 1.8f, 0f)
                    lineTo(rx + tilePx * 4.0f, floorY)
                    lineTo(rx + tilePx * 1.4f, floorY)
                    close()
                }
                drawPath(beam, Color(0x1E64FFDA))
            }
            val pSpan = tilePx * 12f
            val pShift = (camX * tilePx * 0.34f) % pSpan
            for (i in -1..5) {
                val px = i * pSpan - pShift + tilePx * 1.5f
                val h = tilePx * (if (i % 2 == 0) 6.4f else 4.2f)
                drawRect(Color(0x88B2DFDB), Offset(px, floorY - h), Size(tilePx * 1.7f, h))
                drawRect(Color(0xAAE0F2F1), Offset(px - tilePx * 0.25f, floorY - h), Size(tilePx * 2.2f, tilePx * 0.55f))
                val ox = px + tilePx * 5.5f
                val obelisk = Path().apply {
                    moveTo(ox, floorY)
                    lineTo(ox + tilePx * 0.35f, floorY - tilePx * 5.2f)
                    lineTo(ox + tilePx * 0.90f, floorY - tilePx * 6.3f)
                    lineTo(ox + tilePx * 1.45f, floorY - tilePx * 5.2f)
                    lineTo(ox + tilePx * 1.80f, floorY)
                    close()
                }
                drawPath(obelisk, Color(0x55FFD54F))
                drawPath(obelisk, Color(0x8864FFDA), style = Stroke(width = 2.2f))
            }
        }

        MarioLevelTheme.TESLA_LAB -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF060B18), Color(0xFF0E1B33), Color(0xFF172B4D))),
                size = size
            )
            val tSpan = tilePx * 12f
            val tShift = (camX * tilePx * 0.32f) % tSpan
            val zap = sin(animTime * 7.4f) * sin(animTime * 3.1f)
            for (i in -1..4) {
                val tx = i * tSpan - tShift + tilePx * 3f
                val topY = floorY - tilePx * 6.2f
                drawRect(Color(0xFF263238), Offset(tx - tilePx * 0.55f, topY + tilePx * 0.8f), Size(tilePx * 1.1f, floorY - topY))
                for (ring in 0..4) {
                    val ry = topY + tilePx * (1.3f + ring * 0.85f)
                    drawLine(Color(0xFFD48B45), Offset(tx - tilePx * 0.85f, ry), Offset(tx + tilePx * 0.85f, ry), strokeWidth = 3.5f)
                }
                drawCircle(Color(0x4400E5FF), radius = tilePx * 1.55f, center = Offset(tx, topY))
                drawCircle(Color(0xFF90A4AE), radius = tilePx * 0.78f, center = Offset(tx, topY))
                drawCircle(Color(0xCC84FFFF), radius = tilePx * 0.35f, center = Offset(tx, topY))
                if (zap > 0.35f) {
                    val nextTx = tx + tSpan
                    val arc = Path().apply {
                        moveTo(tx, topY)
                        lineTo(tx + tSpan * 0.28f, topY - tilePx * 0.85f)
                        lineTo(tx + tSpan * 0.52f, topY + tilePx * 0.55f)
                        lineTo(tx + tSpan * 0.76f, topY - tilePx * 0.65f)
                        lineTo(nextTx, topY)
                    }
                    drawPath(arc, Color(0xCC00E5FF), style = Stroke(width = 3.2f))
                }
            }
        }

        MarioLevelTheme.ORIGAMI_WORLD -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFB3E5FC), Color(0xFFE1F5FE), Color(0xFFFFF8E1))),
                size = size
            )
            drawLine(Color(0x280288D1), Offset(0f, tilePx * 3.8f), Offset(size.width, tilePx * 3.8f), strokeWidth = 2f)
            val oSpan = tilePx * 14f
            val oShift = (camX * tilePx * 0.30f) % oSpan
            for (i in -1..4) {
                val ox = i * oSpan - oShift
                val peakX = ox + tilePx * 5.2f
                val peakY = floorY - tilePx * 6.0f
                val leftFold = Path().apply {
                    moveTo(ox, floorY)
                    lineTo(peakX, peakY)
                    lineTo(peakX, floorY)
                    close()
                }
                val rightFold = Path().apply {
                    moveTo(peakX, peakY)
                    lineTo(ox + tilePx * 10.4f, floorY)
                    lineTo(peakX, floorY)
                    close()
                }
                drawPath(leftFold, if (i % 2 == 0) Color(0xFFFFAB91) else Color(0xFF80DEEA))
                drawPath(rightFold, if (i % 2 == 0) Color(0xFFFF8A65) else Color(0xFF4DD0E1))
                val tx = ox + tilePx * 11.4f
                val tree = Path().apply {
                    moveTo(tx, floorY - tilePx * 4.2f)
                    lineTo(tx + tilePx * 1.4f, floorY - tilePx * 1.2f)
                    lineTo(tx - tilePx * 1.4f, floorY - tilePx * 1.2f)
                    close()
                }
                drawRect(Color(0xFF8D6E63), Offset(tx - tilePx * 0.25f, floorY - tilePx * 1.2f), Size(tilePx * 0.50f, tilePx * 1.2f))
                drawPath(tree, Color(0xFF81C784))
            }
        }

        MarioLevelTheme.FLOATING_LIBRARY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0E0921), Color(0xFF211640), Color(0xFF3A245C))),
                size = size
            )
            val lSpan = tilePx * 10f
            val lShift = (camX * tilePx * 0.30f) % lSpan
            val flicker = 0.65f + 0.30f * sin(animTime * 6.4f)
            for (i in -1..5) {
                val lx = i * lSpan - lShift
                drawRect(Color(0xFF2A1914), Offset(lx, 0f), Size(tilePx * 4.2f, floorY))
                for (shelf in 1..5) {
                    val sy = shelf * tilePx * 2.0f
                    if (sy < floorY) {
                        drawRect(Color(0xFF4E342E), Offset(lx, sy), Size(tilePx * 4.2f, tilePx * 0.25f))
                        drawRect(Color(0xAAAB47BC), Offset(lx + tilePx * 0.3f, sy - tilePx * 1.1f), Size(tilePx * 0.6f, tilePx * 1.1f))
                        drawRect(Color(0xAA42A5F5), Offset(lx + tilePx * 1.1f, sy - tilePx * 1.3f), Size(tilePx * 0.7f, tilePx * 1.3f))
                        drawRect(Color(0xAAFFB300), Offset(lx + tilePx * 2.0f, sy - tilePx * 1.0f), Size(tilePx * 0.6f, tilePx * 1.0f))
                        drawRect(Color(0xAAEF5350), Offset(lx + tilePx * 2.8f, sy - tilePx * 1.2f), Size(tilePx * 0.7f, tilePx * 1.2f))
                    }
                }
                val cx = lx + tilePx * 6.8f
                val cy = tilePx * (3.2f + (i % 2) * 1.4f) + sin(animTime * 2.2f + i) * tilePx * 0.25f
                drawRect(Color(0xFFFFF8E1), Offset(cx - tilePx * 0.16f, cy), Size(tilePx * 0.32f, tilePx * 1.1f))
                drawCircle(Color(0xFFFFD54F).copy(alpha = flicker * 0.45f), radius = tilePx * 0.95f, center = Offset(cx, cy - tilePx * 0.2f))
                drawCircle(Color(0xFFFFF59D).copy(alpha = flicker), radius = tilePx * 0.28f, center = Offset(cx, cy - tilePx * 0.2f))
            }
        }

        MarioLevelTheme.AIRSHIP_ARMADA -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1A1226), Color(0xFF5D261D), Color(0xFFD86B27))),
                size = size
            )
            val aSpan = tilePx * 18f
            val aShift = (camX * tilePx * 0.26f) % aSpan
            for (i in -1..3) {
                val ax = i * aSpan - aShift + tilePx * 2f
                val ay = tilePx * (3.0f + (if (i % 2 == 0) 0f else 1.4f)) + sin(animTime * 1.8f + i) * tilePx * 0.18f
                val hull = Path().apply {
                    moveTo(ax, ay)
                    lineTo(ax + tilePx * 9.5f, ay)
                    lineTo(ax + tilePx * 7.8f, ay + tilePx * 2.4f)
                    lineTo(ax + tilePx * 1.6f, ay + tilePx * 2.4f)
                    close()
                }
                drawPath(hull, Color(0xCC2B1D19))
                drawRect(Color(0xCC4E342E), Offset(ax + tilePx * 5.8f, ay - tilePx * 1.4f), Size(tilePx * 2.6f, tilePx * 1.4f))
                val px = ax + tilePx * 2.2f
                val py = ay + tilePx * 1.2f
                val bladeLen = tilePx * (0.45f + 0.55f * abs(cos(animTime * 14f + i)))
                drawLine(Color(0xDDFFAB40), Offset(px, py - bladeLen), Offset(px, py + bladeLen), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawCircle(Color(0xFFFFD54F), radius = tilePx * 0.22f, center = Offset(px, py))
            }
        }

        MarioLevelTheme.OMEGA_CITADEL -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF070414), Color(0xFF28061F), Color(0xFF0E1D42))),
                size = size
            )
            val cx = size.width * 0.64f
            val cy = tilePx * 3.8f
            val pulse = 1f + sin(animTime * 3.4f) * 0.08f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0x88FFD54F), Color(0x55FF1744), Color(0x0000E5FF)),
                    center = Offset(cx, cy),
                    radius = tilePx * 4.2f * pulse
                ),
                radius = tilePx * 4.2f * pulse,
                center = Offset(cx, cy)
            )
            drawCircle(Color(0xAAFFD54F), radius = tilePx * 2.4f * pulse, center = Offset(cx, cy), style = Stroke(width = 3.5f))
            drawCircle(Color(0xAA00E5FF), radius = tilePx * 1.65f, center = Offset(cx, cy), style = Stroke(width = 2.6f))
            val flashPhase = sin(animTime * 2.6f) * sin(animTime * 7.8f)
            if (flashPhase > 0.87f) {
                drawRect(Color(0x28FFD54F), size = size)
                val bx = size.width * 0.30f
                val bolt = Path().apply {
                    moveTo(bx, 0f)
                    lineTo(bx + tilePx * 0.8f, tilePx * 2.6f)
                    lineTo(bx - tilePx * 0.4f, tilePx * 3.4f)
                    lineTo(bx + tilePx * 0.9f, tilePx * 6.8f)
                }
                drawPath(bolt, Color(0xEEFFF59D), style = Stroke(width = 4f))
            }
            val oSpan = tilePx * 12f
            val oShift = (camX * tilePx * 0.36f) % oSpan
            for (i in -1..5) {
                val ox = i * oSpan - oShift
                drawRect(Color(0xCC100B1C), Offset(ox, floorY - tilePx * 6.5f), Size(tilePx * 2.3f, tilePx * 6.5f))
                drawLine(Color(0x88FFD54F), Offset(ox + tilePx * 0.25f, floorY - tilePx * 6.5f), Offset(ox + tilePx * 0.25f, floorY), strokeWidth = 2.2f)
                drawLine(Color(0x8800E5FF), Offset(ox + tilePx * 2.05f, floorY - tilePx * 6.5f), Offset(ox + tilePx * 2.05f, floorY), strokeWidth = 2.2f)
            }
        }

        else -> Unit
    }
}

internal fun DrawScope.drawWorld4GroundTile(
    theme: MarioLevelTheme,
    px: Float,
    py: Float,
    s: Float
) {
    when (theme) {
        MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> {
            drawRect(Color(0xFF271B4A), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF39276E), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFF00ACC1), Offset(px, py), Size(s + 1f, s * 0.24f))
            drawLine(Color(0xFF18FFFF), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.6f)
        }
        MarioLevelTheme.DINO_FOSSIL_VALLEY -> {
            drawRect(Color(0xFF6D2B17), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF8C3A20), Offset(px + s * 0.14f, py + s * 0.44f), Size(s * 0.36f, s * 0.24f))
            drawRect(Color(0xFFD84315), Offset(px, py), Size(s + 1f, s * 0.26f))
            drawLine(Color(0xFFFFAB91), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.2f)
        }
        MarioLevelTheme.CLOUD_RAIL_VIADUCT -> {
            drawRect(Color(0xFF37474F), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF546E7A), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFFB0BEC5), Offset(px, py), Size(s + 1f, s * 0.22f))
            drawLine(Color(0xFFE3F2FD), Offset(px, py + 2.2f), Offset(px + s, py + 2.2f), strokeWidth = 2.2f)
        }
        MarioLevelTheme.ATLANTIS_RUINS -> {
            drawRect(Color(0xFF004D40), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF00695C), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFF26A69A), Offset(px, py), Size(s + 1f, s * 0.24f))
            drawLine(Color(0xFF64FFDA), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.4f)
        }
        MarioLevelTheme.TESLA_LAB -> {
            drawRect(Color(0xFF141E30), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF243B55), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFF00E5FF), Offset(px, py + 2.6f), Offset(px + s, py + 2.6f), strokeWidth = 2.8f)
        }
        MarioLevelTheme.ORIGAMI_WORLD -> {
            drawRect(Color(0xFFD7CCC8), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFFEFEBE9), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFFFF8A65), Offset(px, py), Size(s + 1f, s * 0.26f))
            drawLine(Color(0xFFFFCCBC), Offset(px, py + 2.2f), Offset(px + s, py + 2.2f), strokeWidth = 2.2f)
        }
        MarioLevelTheme.FLOATING_LIBRARY -> {
            drawRect(Color(0xFF3E2723), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF5D4037), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFFFD54F), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
        }
        MarioLevelTheme.AIRSHIP_ARMADA -> {
            drawRect(Color(0xFF3E2723), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF6D4C41), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFFFAB40), Offset(px, py + 2.6f), Offset(px + s, py + 2.6f), strokeWidth = 2.6f)
        }
        MarioLevelTheme.OMEGA_CITADEL -> {
            drawRect(Color(0xFF140D24), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF28133D), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFFFD54F), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 3f)
        }
        else -> Unit
    }
}

internal fun DrawScope.drawWorld4AmbientParticle(
    theme: MarioLevelTheme,
    px: Float,
    py: Float,
    s: Float,
    col: Color,
    alpha: Float
): Boolean {
    return when (theme) {
        MarioLevelTheme.ATLANTIS_RUINS -> {
            drawCircle(col, radius = s * 0.65f, center = Offset(px, py), style = Stroke(width = 2.2f))
            true
        }
        MarioLevelTheme.GLOW_MUSHROOM_GARDEN,
        MarioLevelTheme.FLOATING_LIBRARY,
        MarioLevelTheme.OMEGA_CITADEL -> {
            drawCircle(col.copy(alpha = alpha * 0.4f), radius = s * 1.35f, center = Offset(px, py))
            drawCircle(col, radius = s * 0.55f, center = Offset(px, py))
            true
        }
        MarioLevelTheme.TESLA_LAB -> {
            drawLine(
                color = col,
                start = Offset(px - s * 1.6f, py),
                end = Offset(px + s * 1.6f, py),
                strokeWidth = (s * 0.45f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
            true
        }
        MarioLevelTheme.CLOUD_RAIL_VIADUCT,
        MarioLevelTheme.AIRSHIP_ARMADA -> {
            drawCircle(col.copy(alpha = alpha * 0.55f), radius = s * 0.9f, center = Offset(px, py))
            true
        }
        MarioLevelTheme.ORIGAMI_WORLD -> {
            val tri = Path().apply {
                moveTo(px, py - s * 0.72f)
                lineTo(px + s * 0.78f, py + s * 0.52f)
                lineTo(px - s * 0.68f, py + s * 0.36f)
                close()
            }
            drawPath(tri, col)
            true
        }
        else -> false
    }
}
