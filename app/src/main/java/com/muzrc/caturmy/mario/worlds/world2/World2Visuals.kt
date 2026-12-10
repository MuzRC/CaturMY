package com.muzrc.caturmy.mario.worlds.world2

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
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun world2ThemeAccent(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.DEEP_OCEAN -> Color(0xFF26C6DA)
    MarioLevelTheme.SPACE_STATION -> Color(0xFF90CAF9)
    MarioLevelTheme.DRAGON_FORTRESS -> Color(0xFFFF7043)
    MarioLevelTheme.CYBER_CITY -> Color(0xFF00E5FF)
    MarioLevelTheme.CLOCKWORK_FACTORY -> Color(0xFFD48B45)
    MarioLevelTheme.ACID_SWAMP -> Color(0xFF76FF03)
    MarioLevelTheme.THUNDER_TOWER -> Color(0xFF64B5F6)
    MarioLevelTheme.SAKURA_GARDEN -> Color(0xFFFF80AB)
    MarioLevelTheme.GALAXY_CORE -> Color(0xFFE040FB)
    else -> Color(0xFF26C6DA)
}

internal fun world2CastleColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.DEEP_OCEAN -> Color(0xFF00838F)
    MarioLevelTheme.SPACE_STATION -> Color(0xFF546E7A)
    MarioLevelTheme.DRAGON_FORTRESS -> Color(0xFF3E0B1E)
    MarioLevelTheme.CYBER_CITY -> Color(0xFF1A237E)
    MarioLevelTheme.CLOCKWORK_FACTORY -> Color(0xFF8D5524)
    MarioLevelTheme.ACID_SWAMP -> Color(0xFF33691E)
    MarioLevelTheme.THUNDER_TOWER -> Color(0xFF37474F)
    MarioLevelTheme.SAKURA_GARDEN -> Color(0xFFAD1457)
    MarioLevelTheme.GALAXY_CORE -> Color(0xFF4A148C)
    else -> Color(0xFFB85428)
}

internal fun world2BrickColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.DEEP_OCEAN -> Color(0xFF00838F)
    MarioLevelTheme.SPACE_STATION -> Color(0xFF455A64)
    MarioLevelTheme.DRAGON_FORTRESS -> Color(0xFF6A1B2E)
    MarioLevelTheme.CYBER_CITY -> Color(0xFF283593)
    MarioLevelTheme.CLOCKWORK_FACTORY -> Color(0xFF9C5E2A)
    MarioLevelTheme.ACID_SWAMP -> Color(0xFF33691E)
    MarioLevelTheme.THUNDER_TOWER -> Color(0xFF37474F)
    MarioLevelTheme.SAKURA_GARDEN -> Color(0xFFD81B60)
    MarioLevelTheme.GALAXY_CORE -> Color(0xFF6A1B9A)
    else -> Color(0xFF00838F)
}

internal fun world2HardBlockColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.DEEP_OCEAN -> Color(0xFF0097A7)
    MarioLevelTheme.SPACE_STATION -> Color(0xFF607D8B)
    MarioLevelTheme.DRAGON_FORTRESS -> Color(0xFF4A142C)
    MarioLevelTheme.CYBER_CITY -> Color(0xFF00ACC1)
    MarioLevelTheme.CLOCKWORK_FACTORY -> Color(0xFFB87333)
    MarioLevelTheme.ACID_SWAMP -> Color(0xFF558B2F)
    MarioLevelTheme.THUNDER_TOWER -> Color(0xFF546E7A)
    MarioLevelTheme.SAKURA_GARDEN -> Color(0xFFEC407A)
    MarioLevelTheme.GALAXY_CORE -> Color(0xFF8E24AA)
    else -> Color(0xFF9E7B56)
}

internal fun DrawScope.drawWorld2FloorHazard(
    theme: MarioLevelTheme,
    camX: Float,
    tilePx: Float,
    animTime: Float
) {
    when (theme) {
        MarioLevelTheme.DRAGON_FORTRESS -> {
            val lavaTop = (MarioLevels.ROWS - 1.35f) * tilePx
            val wave = sin(animTime * 7.5f) * (tilePx * 0.09f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFEA00), Color(0xFFFF1744), Color(0xFF4A001F))),
                topLeft = Offset(0f, lavaTop + wave),
                size = Size(size.width, size.height - lavaTop + tilePx)
            )
        }
        MarioLevelTheme.DEEP_OCEAN -> {
            val trenchTop = (MarioLevels.ROWS - 1.1f) * tilePx
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0x66006064), Color(0xCC001829))),
                topLeft = Offset(0f, trenchTop),
                size = Size(size.width, size.height - trenchTop + tilePx)
            )
        }
        MarioLevelTheme.ACID_SWAMP -> {
            val acidTop = (MarioLevels.ROWS - 1.25f) * tilePx
            val wave = sin(animTime * 4.4f) * (tilePx * 0.08f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xEE76FF03), Color(0xEE33691E), Color(0xFF10280A))),
                topLeft = Offset(0f, acidTop + wave),
                size = Size(size.width, size.height - acidTop + tilePx)
            )
            drawLine(
                color = Color(0xCCDCEDC8),
                start = Offset(0f, acidTop + wave + 2f),
                end = Offset(size.width, acidTop + wave + 2f),
                strokeWidth = 3f
            )
        }
        MarioLevelTheme.GALAXY_CORE -> {
            val voidTop = (MarioLevels.ROWS - 1.25f) * tilePx
            val wave = sin(animTime * 6.2f) * (tilePx * 0.10f)
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xDDEA80FC), Color(0xDD6A1B9A), Color(0xFF1A0033))),
                topLeft = Offset(0f, voidTop + wave),
                size = Size(size.width, size.height - voidTop + tilePx)
            )
        }
        else -> Unit
    }
}

internal fun DrawScope.drawWorld2Parallax(
    theme: MarioLevelTheme,
    camX: Float,
    tilePx: Float,
    animTime: Float
) {
    val floorY = (MarioLevels.ROWS - 2) * tilePx
    when (theme) {
        MarioLevelTheme.DEEP_OCEAN -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF004D66), Color(0xFF00334E), Color(0xFF001929))),
                size = size
            )
            val raySpan = tilePx * 12f
            val rayShift = (camX * tilePx * 0.18f) % raySpan
            for (i in -1..4) {
                val rx = i * raySpan - rayShift + tilePx * 2f
                val rayPath = Path().apply {
                    moveTo(rx, 0f)
                    lineTo(rx + tilePx * 1.8f, 0f)
                    lineTo(rx + tilePx * 4.2f, floorY)
                    lineTo(rx + tilePx * 1.4f, floorY)
                    close()
                }
                drawPath(rayPath, Color(0x1880DEEA))
            }
            val reefSpan = tilePx * 11f
            val reefShift = (camX * tilePx * 0.36f) % reefSpan
            for (i in -1..5) {
                val bx = i * reefSpan - reefShift + tilePx * 2f
                val sway = sin(animTime * 2.4f + i) * tilePx * 0.32f
                val seaweed = Path().apply {
                    moveTo(bx, floorY)
                    quadraticTo(bx + sway, floorY - tilePx * 2.2f, bx - sway * 0.5f, floorY - tilePx * 4.2f)
                }
                drawPath(seaweed, Color(0x6600ACC1), style = Stroke(width = tilePx * 0.28f, cap = StrokeCap.Round))
                drawCircle(Color(0x4426C6DA), radius = tilePx * 1.35f, center = Offset(bx + tilePx * 3.5f, floorY - tilePx * 0.4f))
                drawCircle(Color(0x44EC407A), radius = tilePx * 0.85f, center = Offset(bx + tilePx * 4.8f, floorY - tilePx * 0.2f))
            }
        }

        MarioLevelTheme.SPACE_STATION -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF03050F), Color(0xFF091026), Color(0xFF101C3D))),
                size = size
            )
            val starSpan = tilePx * 14f
            val starShift = (camX * tilePx * 0.12f) % starSpan
            for (i in -1..5) {
                val sx = i * starSpan - starShift
                for (k in 0..5) {
                    val px = sx + ((k * 3.7f) % 13f) * tilePx
                    val py = (1.0f + ((k * 2.3f + i * 1.7f) % 8.5f)) * tilePx
                    val twinkle = 0.4f + 0.6f * abs(sin(animTime * 2.5f + i + k))
                    drawCircle(Color(0xFFFFFFFF).copy(alpha = twinkle), radius = if (k % 2 == 0) 2.5f else 1.6f, center = Offset(px, py))
                }
            }
            val planetX = size.width * 0.74f
            val planetY = tilePx * 3.1f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xFF64B5F6), Color(0xFF1565C0), Color(0xFF0D1B4C)),
                    center = Offset(planetX - tilePx * 0.4f, planetY - tilePx * 0.4f),
                    radius = tilePx * 2.2f
                ),
                radius = tilePx * 1.65f,
                center = Offset(planetX, planetY)
            )
            drawOval(
                color = Color(0x8890CAF9),
                topLeft = Offset(planetX - tilePx * 2.8f, planetY - tilePx * 0.45f),
                size = Size(tilePx * 5.6f, tilePx * 0.9f),
                style = Stroke(width = 3.5f)
            )
            val strutSpan = tilePx * 12f
            val strutShift = (camX * tilePx * 0.30f) % strutSpan
            for (i in -1..4) {
                val gx = i * strutSpan - strutShift
                drawRect(Color(0x284FC3F7), Offset(gx, floorY - tilePx * 3.8f), Size(tilePx * 0.55f, tilePx * 3.8f))
                drawLine(Color(0x2280DEEA), Offset(gx, floorY - tilePx * 3.8f), Offset(gx + strutSpan, floorY - tilePx * 3.8f), strokeWidth = 2f)
            }
        }

        MarioLevelTheme.DRAGON_FORTRESS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF09000E), Color(0xFF28051E), Color(0xFF6E0B14))),
                size = size
            )
            val flashPhase = sin(animTime * 1.7f) * sin(animTime * 5.3f)
            if (flashPhase > 0.88f) {
                drawRect(Color(0x22FFE082), size = size)
            }
            val span = tilePx * 10f
            val shift = (camX * tilePx * 0.38f) % span
            val pulse = 0.5f + 0.4f * sin(animTime * 6.0f)
            for (i in -1..5) {
                val px = i * span - shift
                drawRect(Color(0x8808040C), Offset(px, 0f), Size(tilePx * 2.1f, floorY))
                drawLine(Color(0x66FFD54F), Offset(px + tilePx * 0.25f, 0f), Offset(px + tilePx * 0.25f, floorY), strokeWidth = 2f)
                drawLine(Color(0x66FF1744), Offset(px + tilePx * 1.9f, 0f), Offset(px + tilePx * 1.9f, floorY), strokeWidth = 2.2f)
                drawCircle(
                    color = Color(0xFFFF1744).copy(alpha = pulse * 0.45f),
                    radius = tilePx * 1.45f,
                    center = Offset(px + tilePx * 5.0f, tilePx * 4.2f)
                )
                drawCircle(
                    color = Color(0xFFFFEA00).copy(alpha = pulse * 0.65f),
                    radius = tilePx * 0.48f,
                    center = Offset(px + tilePx * 5.0f, tilePx * 4.2f)
                )
            }
        }

        MarioLevelTheme.CYBER_CITY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF060518), Color(0xFF120C36), Color(0xFF28114A))),
                size = size
            )
            val horizonY = floorY - tilePx * 2.2f
            drawLine(Color(0x6600E5FF), Offset(0f, horizonY), Offset(size.width, horizonY), strokeWidth = 2.2f)
            drawLine(Color(0x44FF4081), Offset(0f, horizonY + tilePx * 0.7f), Offset(size.width, horizonY + tilePx * 0.7f), strokeWidth = 1.6f)

            val bSpan = tilePx * 11f
            val bShift = (camX * tilePx * 0.30f) % bSpan
            for (i in -1..5) {
                val bx = i * bSpan - bShift
                val h1 = tilePx * (4.8f + (abs(i) % 3) * 1.1f)
                val w1 = tilePx * 3.1f
                drawRect(Color(0xFF0E132B), Offset(bx, floorY - h1), Size(w1, h1))
                drawRect(Color(0x8800E5FF), Offset(bx, floorY - h1), Size(w1, h1), style = Stroke(width = 2f))
                for (wy in 0..3) {
                    val winY = floorY - h1 + tilePx * (0.55f + wy * 0.95f)
                    if (winY < floorY - tilePx * 0.5f) {
                        val wCol = if ((i + wy) % 2 == 0) Color(0xAA00E5FF) else Color(0xAAFF4081)
                        drawRect(wCol, Offset(bx + tilePx * 0.45f, winY), Size(tilePx * 0.85f, tilePx * 0.35f))
                        drawRect(wCol, Offset(bx + tilePx * 1.75f, winY), Size(tilePx * 0.85f, tilePx * 0.35f))
                    }
                }
                val bx2 = bx + tilePx * 4.2f
                val h2 = tilePx * 3.8f
                val w2 = tilePx * 2.6f
                drawRect(Color(0xFF151233), Offset(bx2, floorY - h2), Size(w2, h2))
                drawLine(Color(0xAAFF4081), Offset(bx2, floorY - h2), Offset(bx2 + w2, floorY - h2), strokeWidth = 3f)
            }
        }

        MarioLevelTheme.CLOCKWORK_FACTORY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1C120B), Color(0xFF332014), Color(0xFF4A2E1A))),
                size = size
            )
            val span = tilePx * 12f
            val shift = (camX * tilePx * 0.28f) % span
            for (i in -1..4) {
                val gx = i * span - shift + tilePx * 4.5f
                val gy = tilePx * 4.8f
                val r = tilePx * 2.1f
                drawRect(Color(0x5522140B), Offset(gx - tilePx * 3.8f, 0f), Size(tilePx * 1.1f, floorY))
                val angleOffset = animTime * (if (i % 2 == 0) 0.9f else -0.9f)
                drawCircle(Color(0x33D48B45), radius = r, center = Offset(gx, gy))
                drawCircle(Color(0x88D48B45), radius = r, center = Offset(gx, gy), style = Stroke(width = tilePx * 0.22f))
                drawCircle(Color(0xAA8D5524), radius = r * 0.42f, center = Offset(gx, gy))
                for (tooth in 0 until 8) {
                    val ang = angleOffset + tooth * (6.2831855f / 8f)
                    val tx = gx + cos(ang) * (r * 1.08f)
                    val ty = gy + sin(ang) * (r * 1.08f)
                    drawLine(
                        color = Color(0x88E0A05B),
                        start = Offset(gx + cos(ang) * (r * 0.45f), gy + sin(ang) * (r * 0.45f)),
                        end = Offset(tx, ty),
                        strokeWidth = tilePx * 0.24f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        MarioLevelTheme.ACID_SWAMP -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0A1A0E), Color(0xFF17331C), Color(0xFF244D23))),
                size = size
            )
            val fogWave = sin(animTime * 1.3f) * tilePx * 0.28f
            drawOval(
                color = Color(0x2A76FF03),
                topLeft = Offset(-tilePx * 2f, floorY - tilePx * 3.8f + fogWave),
                size = Size(size.width + tilePx * 4f, tilePx * 2.8f)
            )
            val span = tilePx * 11f
            val shift = (camX * tilePx * 0.34f) % span
            for (i in -1..5) {
                val tx = i * span - shift + tilePx * 2f
                drawRect(Color(0xFF112113), Offset(tx, floorY - tilePx * 5.2f), Size(tilePx * 0.9f, tilePx * 5.2f))
                drawLine(
                    color = Color(0xFF112113),
                    start = Offset(tx + tilePx * 0.45f, floorY - tilePx * 3.6f),
                    end = Offset(tx - tilePx * 1.2f, floorY - tilePx * 5.0f),
                    strokeWidth = tilePx * 0.28f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xFF112113),
                    start = Offset(tx + tilePx * 0.45f, floorY - tilePx * 4.2f),
                    end = Offset(tx + tilePx * 1.9f, floorY - tilePx * 5.4f),
                    strokeWidth = tilePx * 0.24f,
                    cap = StrokeCap.Round
                )
            }
        }

        MarioLevelTheme.THUNDER_TOWER -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF070D1A), Color(0xFF13223D), Color(0xFF21375C))),
                size = size
            )
            val flashPhase = sin(animTime * 2.1f) * sin(animTime * 6.7f)
            if (flashPhase > 0.87f) {
                drawRect(Color(0x30E3F2FD), size = size)
                val boltX = size.width * 0.68f
                val bolt = Path().apply {
                    moveTo(boltX, 0f)
                    lineTo(boltX - tilePx * 0.7f, tilePx * 2.6f)
                    lineTo(boltX + tilePx * 0.2f, tilePx * 3.1f)
                    lineTo(boltX - tilePx * 0.9f, tilePx * 6.4f)
                }
                drawPath(bolt, Color(0xEEFFFFFF), style = Stroke(width = 4f))
            }
            val cSpan = tilePx * 10f
            val cShift = ((camX * tilePx * 0.20f) + animTime * 22f) % cSpan
            for (i in -1..5) {
                val cx = i * cSpan - cShift
                drawCircle(Color(0xAA0C1526), radius = tilePx * 1.6f, center = Offset(cx, tilePx * 1.0f))
                drawCircle(Color(0xAA14233C), radius = tilePx * 1.3f, center = Offset(cx + tilePx * 1.8f, tilePx * 1.3f))
            }
            val tSpan = tilePx * 13f
            val tShift = (camX * tilePx * 0.34f) % tSpan
            for (i in -1..4) {
                val tx = i * tSpan - tShift + tilePx * 2f
                drawRect(Color(0x660B1324), Offset(tx, floorY - tilePx * 6.2f), Size(tilePx * 2.4f, tilePx * 6.2f))
                val spire = Path().apply {
                    moveTo(tx - tilePx * 0.2f, floorY - tilePx * 6.2f)
                    lineTo(tx + tilePx * 1.2f, floorY - tilePx * 8.4f)
                    lineTo(tx + tilePx * 2.6f, floorY - tilePx * 6.2f)
                    close()
                }
                drawPath(spire, Color(0x770B1324))
            }
        }

        MarioLevelTheme.SAKURA_GARDEN -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF4A1942), Color(0xFFC25975), Color(0xFFFFCBA4))),
                size = size
            )
            val sunX = size.width * 0.72f
            val sunY = tilePx * 4.2f
            drawCircle(Color(0x33FFE082), radius = tilePx * 2.9f, center = Offset(sunX, sunY))
            drawCircle(Color(0xEEFFF59D), radius = tilePx * 1.55f, center = Offset(sunX, sunY))

            val mSpan = tilePx * 18f
            val mShift = (camX * tilePx * 0.20f) % mSpan
            for (i in -1..3) {
                val mx = i * mSpan - mShift
                val peakX = mx + tilePx * 7.0f
                val peakY = floorY - tilePx * 5.8f
                val fuji = Path().apply {
                    moveTo(mx, floorY)
                    lineTo(peakX - tilePx * 1.0f, peakY)
                    lineTo(peakX + tilePx * 1.0f, peakY)
                    lineTo(mx + tilePx * 14f, floorY)
                    close()
                }
                drawPath(fuji, Color(0xFF5D3A6B))
                val cap = Path().apply {
                    moveTo(peakX - tilePx * 1.9f, peakY + tilePx * 1.4f)
                    lineTo(peakX - tilePx * 1.0f, peakY)
                    lineTo(peakX + tilePx * 1.0f, peakY)
                    lineTo(peakX + tilePx * 1.9f, peakY + tilePx * 1.4f)
                    close()
                }
                drawPath(cap, Color(0xDDFCE4EC))
            }
            val sSpan = tilePx * 11f
            val sShift = (camX * tilePx * 0.36f) % sSpan
            for (i in -1..5) {
                val tx = i * sSpan - sShift + tilePx * 2f
                drawRect(Color(0xFF4E2A35), Offset(tx, floorY - tilePx * 3.4f), Size(tilePx * 0.75f, tilePx * 3.4f))
                drawCircle(Color(0xCCF48FB1), radius = tilePx * 1.75f, center = Offset(tx + tilePx * 0.35f, floorY - tilePx * 3.8f))
                drawCircle(Color(0xCCFF80AB), radius = tilePx * 1.25f, center = Offset(tx - tilePx * 0.8f, floorY - tilePx * 3.2f))
                drawCircle(Color(0xCCF8BBD0), radius = tilePx * 1.30f, center = Offset(tx + tilePx * 1.45f, floorY - tilePx * 3.3f))
            }
        }

        MarioLevelTheme.GALAXY_CORE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF060014), Color(0xFF1E0538), Color(0xFF420A5E))),
                size = size
            )
            val cx = size.width * 0.65f
            val cy = tilePx * 3.8f
            val pulse = 1f + sin(animTime * 3.0f) * 0.08f
            drawCircle(
                brush = Brush.radialGradient(
                    listOf(Color(0xAAFFD54F), Color(0x66E040FB), Color(0x004A148C)),
                    center = Offset(cx, cy),
                    radius = tilePx * 4.2f * pulse
                ),
                radius = tilePx * 4.2f * pulse,
                center = Offset(cx, cy)
            )
            drawOval(
                color = Color(0x77FFD54F),
                topLeft = Offset(cx - tilePx * 3.6f, cy - tilePx * 0.85f),
                size = Size(tilePx * 7.2f, tilePx * 1.7f),
                style = Stroke(width = 3f)
            )
            val starSpan = tilePx * 13f
            val starShift = (camX * tilePx * 0.16f) % starSpan
            for (i in -1..5) {
                val sx = i * starSpan - starShift
                for (k in 0..6) {
                    val px = sx + ((k * 3.4f) % 12.5f) * tilePx
                    val py = (0.8f + ((k * 2.1f + i * 1.9f) % 9.2f)) * tilePx
                    val tw = 0.45f + 0.55f * abs(sin(animTime * 3.2f + i + k))
                    val sCol = when (k % 3) {
                        0 -> Color(0xFFFFF59D)
                        1 -> Color(0xFFEA80FC)
                        else -> Color(0xFF80DEEA)
                    }
                    drawCircle(sCol.copy(alpha = tw), radius = if (k % 2 == 0) 2.8f else 1.8f, center = Offset(px, py))
                }
            }
        }

        else -> Unit
    }
}

internal fun DrawScope.drawWorld2GroundTile(
    theme: MarioLevelTheme,
    px: Float,
    py: Float,
    s: Float
) {
    when (theme) {
        MarioLevelTheme.DEEP_OCEAN -> {
            drawRect(Color(0xFF004D40), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF00695C), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFF26C6DA), Offset(px, py), Size(s + 1f, s * 0.20f))
        }
        MarioLevelTheme.SPACE_STATION -> {
            drawRect(Color(0xFF263238), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF37474F), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFF4FC3F7), Offset(px, py + 2.2f), Offset(px + s, py + 2.2f), strokeWidth = 2.6f)
        }
        MarioLevelTheme.DRAGON_FORTRESS -> {
            drawRect(Color(0xFF180A16), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF2B1224), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFFFD54F), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
        }
        MarioLevelTheme.CYBER_CITY -> {
            drawRect(Color(0xFF121833), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF1C254D), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFF00E5FF), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 3f)
        }
        MarioLevelTheme.CLOCKWORK_FACTORY -> {
            drawRect(Color(0xFF4E2F18), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF6B4223), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFD48B45), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
        }
        MarioLevelTheme.ACID_SWAMP -> {
            drawRect(Color(0xFF263820), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF1D2B18), Offset(px + s * 0.14f, py + s * 0.45f), Size(s * 0.36f, s * 0.24f))
            drawRect(Color(0xFF558B2F), Offset(px, py), Size(s + 1f, s * 0.26f))
            drawLine(Color(0xFF76FF03), Offset(px, py + 2f), Offset(px + s, py + 2f), strokeWidth = 2.2f)
        }
        MarioLevelTheme.THUNDER_TOWER -> {
            drawRect(Color(0xFF1F2B3D), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF2C3E57), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFF64B5F6), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.6f)
        }
        MarioLevelTheme.SAKURA_GARDEN -> {
            drawRect(Color(0xFF5D3A3A), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF7A4B4B), Offset(px + s * 0.12f, py + s * 0.44f), Size(s * 0.38f, s * 0.24f))
            drawRect(Color(0xFFF06292), Offset(px, py), Size(s + 1f, s * 0.26f))
            drawRect(Color(0xFFF8BBD0), Offset(px, py), Size(s + 1f, s * 0.10f))
        }
        MarioLevelTheme.GALAXY_CORE -> {
            drawRect(Color(0xFF220A3D), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF381363), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFE040FB), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
        }
        else -> Unit
    }
}

internal fun DrawScope.drawWorld2AmbientParticle(
    theme: MarioLevelTheme,
    px: Float,
    py: Float,
    s: Float,
    col: Color,
    alpha: Float
): Boolean {
    return when (theme) {
        MarioLevelTheme.DEEP_OCEAN,
        MarioLevelTheme.ACID_SWAMP -> {
            drawCircle(col, radius = s * 0.65f, center = Offset(px, py), style = Stroke(width = 2.2f))
            true
        }
        MarioLevelTheme.GALAXY_CORE -> {
            drawCircle(col.copy(alpha = alpha * 0.4f), radius = s * 1.35f, center = Offset(px, py))
            drawCircle(col, radius = s * 0.55f, center = Offset(px, py))
            true
        }
        MarioLevelTheme.CYBER_CITY -> {
            drawLine(
                color = col,
                start = Offset(px - s * 1.6f, py),
                end = Offset(px + s * 1.6f, py),
                strokeWidth = (s * 0.45f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
            true
        }
        MarioLevelTheme.CLOCKWORK_FACTORY -> {
            drawCircle(col.copy(alpha = alpha * 0.55f), radius = s * 0.9f, center = Offset(px, py))
            true
        }
        MarioLevelTheme.THUNDER_TOWER -> {
            drawLine(
                color = col,
                start = Offset(px, py),
                end = Offset(px - s * 1.1f, py + s * 1.5f),
                strokeWidth = 2.2f,
                cap = StrokeCap.Round
            )
            true
        }
        MarioLevelTheme.SAKURA_GARDEN -> {
            drawOval(col, Offset(px - s * 0.75f, py - s * 0.40f), Size(s * 1.5f, s * 0.80f))
            true
        }
        else -> false
    }
}
