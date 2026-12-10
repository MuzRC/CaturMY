package com.muzrc.caturmy.mario.worlds.world1

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.muzrc.caturmy.mario.MarioGreen
import com.muzrc.caturmy.mario.MarioLevelTheme
import com.muzrc.caturmy.mario.MarioLevels
import com.muzrc.caturmy.mario.drawCloud
import com.muzrc.caturmy.ui.theme.PureWhite
import kotlin.math.sin

internal fun world1ThemeAccent(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.OVERWORLD -> MarioGreen
    MarioLevelTheme.UNDERGROUND -> Color(0xFF42A5F5)
    MarioLevelTheme.LAVA_CASTLE -> Color(0xFFFF5722)
    MarioLevelTheme.SKY_CLOUD -> Color(0xFF29B6F6)
    MarioLevelTheme.DESERT_PYRAMID -> Color(0xFFFFB300)
    MarioLevelTheme.SNOW_ICE -> Color(0xFF80DEEA)
    MarioLevelTheme.CRYSTAL_CAVERN -> Color(0xFFCE93D8)
    MarioLevelTheme.FINAL_FORTRESS -> Color(0xFFE53935)
    MarioLevelTheme.JUNGLE_NIGHT -> Color(0xFF66BB6A)
    else -> MarioGreen
}

internal fun world1CastleColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.SKY_CLOUD -> Color(0xFFB0BEC5)
    MarioLevelTheme.DESERT_PYRAMID -> Color(0xFFC98A3A)
    MarioLevelTheme.SNOW_ICE -> Color(0xFF4FC3F7)
    MarioLevelTheme.CRYSTAL_CAVERN -> Color(0xFF6A1B9A)
    MarioLevelTheme.FINAL_FORTRESS -> Color(0xFF263238)
    MarioLevelTheme.JUNGLE_NIGHT -> Color(0xFF2E7D32)
    else -> Color(0xFFB85428)
}

internal fun world1BrickColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.OVERWORLD -> Color(0xFFC85A28)
    MarioLevelTheme.UNDERGROUND -> Color(0xFF3F51B5)
    MarioLevelTheme.LAVA_CASTLE -> Color(0xFF546E7A)
    MarioLevelTheme.SKY_CLOUD -> Color(0xFF90CAF9)
    MarioLevelTheme.DESERT_PYRAMID -> Color(0xFFD4923A)
    MarioLevelTheme.SNOW_ICE -> Color(0xFF4FC3F7)
    MarioLevelTheme.CRYSTAL_CAVERN -> Color(0xFF7B1FA2)
    MarioLevelTheme.FINAL_FORTRESS -> Color(0xFF374151)
    MarioLevelTheme.JUNGLE_NIGHT -> Color(0xFF2E7D32)
    else -> Color(0xFFC85A28)
}

internal fun world1HardBlockColor(theme: MarioLevelTheme): Color = when (theme) {
    MarioLevelTheme.SKY_CLOUD -> Color(0xFFB0BEC5)
    MarioLevelTheme.DESERT_PYRAMID -> Color(0xFFC98A3A)
    MarioLevelTheme.SNOW_ICE -> Color(0xFF81D4FA)
    MarioLevelTheme.CRYSTAL_CAVERN -> Color(0xFF5E35B1)
    MarioLevelTheme.FINAL_FORTRESS -> Color(0xFF455A64)
    MarioLevelTheme.JUNGLE_NIGHT -> Color(0xFF5D4037)
    else -> Color(0xFF9E7B56)
}

internal fun DrawScope.drawWorld1FloorHazard(
    theme: MarioLevelTheme,
    camX: Float,
    tilePx: Float,
    animTime: Float
) {
    when (theme) {
        MarioLevelTheme.LAVA_CASTLE,
        MarioLevelTheme.FINAL_FORTRESS -> {
            val lavaTop = (MarioLevels.ROWS - 1.35f) * tilePx
            val speed = if (theme == MarioLevelTheme.FINAL_FORTRESS) 6.5f else 5f
            val wave = sin(animTime * speed) * (tilePx * 0.09f)
            val lavaColors = if (theme == MarioLevelTheme.FINAL_FORTRESS) {
                listOf(Color(0xFFFFD740), Color(0xFFFF3D00), Color(0xFF7F0000))
            } else {
                listOf(Color(0xFFFFAB00), Color(0xFFFF3D00), Color(0xFFB71C1C))
            }
            drawRect(
                brush = Brush.verticalGradient(lavaColors),
                topLeft = Offset(0f, lavaTop + wave),
                size = Size(size.width, size.height - lavaTop + tilePx)
            )
        }
        MarioLevelTheme.SKY_CLOUD -> {
            val cloudFloorY = (MarioLevels.ROWS - 0.55f) * tilePx
            val span = tilePx * 4.5f
            val shift = (camX * tilePx * 0.5f) % span
            for (i in -1..((size.width / span).toInt() + 3)) {
                val cx = i * span - shift
                drawCircle(Color(0xBBFFFFFF), radius = tilePx * 1.4f, center = Offset(cx, cloudFloorY))
                drawCircle(Color(0xDDE1F5FE), radius = tilePx * 1.15f, center = Offset(cx + tilePx * 1.8f, cloudFloorY + tilePx * 0.25f))
            }
        }
        else -> Unit
    }
}

internal fun DrawScope.drawWorld1Parallax(
    theme: MarioLevelTheme,
    camX: Float,
    tilePx: Float,
    animTime: Float
) {
    val floorY = (MarioLevels.ROWS - 2) * tilePx
    when (theme) {
        MarioLevelTheme.OVERWORLD -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5), Color(0xFFBBDEFB))),
                size = size
            )
            val cloudSpan = tilePx * 14f
            val cloudShift = ((camX * tilePx * 0.22f) + animTime * 8f) % cloudSpan
            for (i in -1..4) {
                val cx = i * cloudSpan - cloudShift + tilePx * 3f
                val cy = if (i % 2 == 0) tilePx * 2.1f else tilePx * 3.2f
                drawCloud(cx, cy, tilePx * 0.72f)
            }
            val hillSpan = tilePx * 18f
            val hillShift = (camX * tilePx * 0.40f) % hillSpan
            for (i in -1..3) {
                val hx = i * hillSpan - hillShift
                val hPath = Path().apply {
                    moveTo(hx, floorY)
                    quadraticTo(hx + hillSpan * 0.45f, floorY - tilePx * 4.4f, hx + hillSpan * 0.90f, floorY)
                    close()
                }
                drawPath(hPath, Color(0xFF43A047))
                drawPath(hPath, Color(0xFF2E7D32), style = Stroke(width = 3f))
            }
        }

        MarioLevelTheme.UNDERGROUND -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF090C1C), Color(0xFF121833), Color(0xFF1A2347))),
                size = size
            )
            val span = tilePx * 12f
            val shift = (camX * tilePx * 0.30f) % span
            for (i in -1..4) {
                val cx = i * span - shift + tilePx * 4f
                val cy = floorY - tilePx * 2.2f
                val crystal = Path().apply {
                    moveTo(cx, cy)
                    lineTo(cx + tilePx * 0.45f, cy - tilePx * 1.4f)
                    lineTo(cx + tilePx * 0.90f, cy)
                    close()
                }
                drawPath(crystal, Color(0x4440C4FF))
                drawPath(crystal, Color(0x8880D8FF), style = Stroke(width = 2f))
            }
        }

        MarioLevelTheme.LAVA_CASTLE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1A0606), Color(0xFF4A0E0E), Color(0xFF8C1D04))),
                size = size
            )
            val span = tilePx * 10f
            val shift = (camX * tilePx * 0.35f) % span
            for (i in -1..4) {
                val px = i * span - shift
                drawRect(Color(0x44000000), Offset(px, 0f), Size(tilePx * 2.2f, floorY))
                drawCircle(Color(0x33FF6D00), radius = tilePx * 1.1f, center = Offset(px + tilePx * 5f, tilePx * 4.5f))
            }
        }

        MarioLevelTheme.SKY_CLOUD -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0277BD), Color(0xFF29B6F6), Color(0xFFB3E5FC))),
                size = size
            )
            drawCircle(Color(0x44FFF59D), radius = tilePx * 2.4f, center = Offset(size.width * 0.82f, tilePx * 2.2f))
            drawCircle(Color(0xDDFFFDE7), radius = tilePx * 1.1f, center = Offset(size.width * 0.82f, tilePx * 2.2f))

            val backSpan = tilePx * 13f
            val backShift = ((camX * tilePx * 0.16f) + animTime * 11f) % backSpan
            for (i in -1..4) {
                val cx = i * backSpan - backShift + tilePx * 2f
                val cy = if (i % 2 == 0) tilePx * 2.4f else tilePx * 4.6f
                drawCloud(cx, cy, tilePx * 0.95f)
            }
            val frontSpan = tilePx * 11f
            val frontShift = ((camX * tilePx * 0.34f) + animTime * 18f) % frontSpan
            for (i in -1..4) {
                val cx = i * frontSpan - frontShift + tilePx * 1.5f
                drawCloud(cx, floorY - tilePx * 1.6f, tilePx * 1.15f)
            }
        }

        MarioLevelTheme.DESERT_PYRAMID -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFBF360C), Color(0xFFF57C00), Color(0xFFFFE082))),
                size = size
            )
            drawCircle(Color(0x44FFF176), radius = tilePx * 2.5f, center = Offset(size.width * 0.76f, tilePx * 2.6f))
            drawCircle(Color(0xFFFFF59D), radius = tilePx * 1.25f, center = Offset(size.width * 0.76f, tilePx * 2.6f))

            val pyrSpan = tilePx * 16f
            val pyrShift = (camX * tilePx * 0.28f) % pyrSpan
            for (i in -1..3) {
                val bx = i * pyrSpan - pyrShift
                val peakX = bx + tilePx * 5.2f
                val peakY = floorY - tilePx * 5.6f
                val leftFace = Path().apply {
                    moveTo(bx, floorY)
                    lineTo(peakX, peakY)
                    lineTo(peakX, floorY)
                    close()
                }
                val rightFace = Path().apply {
                    moveTo(peakX, peakY)
                    lineTo(bx + tilePx * 10.4f, floorY)
                    lineTo(peakX, floorY)
                    close()
                }
                drawPath(leftFace, Color(0xFFE0A44B))
                drawPath(rightFace, Color(0xFFAD7428))
            }
            val duneSpan = tilePx * 14f
            val duneShift = (camX * tilePx * 0.42f) % duneSpan
            for (i in -1..4) {
                val dx = i * duneSpan - duneShift
                val dune = Path().apply {
                    moveTo(dx, floorY)
                    quadraticTo(dx + duneSpan * 0.5f, floorY - tilePx * 2.3f, dx + duneSpan, floorY)
                    close()
                }
                drawPath(dune, Color(0xCCDA9A3B))
            }
        }

        MarioLevelTheme.SNOW_ICE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0D47A1), Color(0xFF29B6F6), Color(0xFFE1F5FE))),
                size = size
            )
            val auroraWave = sin(animTime * 1.4f) * tilePx * 0.35f
            drawOval(
                color = Color(0x3380DEEA),
                topLeft = Offset(size.width * 0.08f, tilePx * 1.1f + auroraWave),
                size = Size(size.width * 0.84f, tilePx * 2.4f)
            )
            val mSpan = tilePx * 15f
            val mShift = (camX * tilePx * 0.32f) % mSpan
            for (i in -1..3) {
                val mx = i * mSpan - mShift
                val peakX = mx + tilePx * 5.5f
                val peakY = floorY - tilePx * 6.0f
                val mountain = Path().apply {
                    moveTo(mx, floorY)
                    lineTo(peakX, peakY)
                    lineTo(mx + tilePx * 11f, floorY)
                    close()
                }
                drawPath(mountain, Color(0xFF5C93B8))
                val snowCap = Path().apply {
                    moveTo(peakX - tilePx * 1.85f, peakY + tilePx * 2.0f)
                    lineTo(peakX, peakY)
                    lineTo(peakX + tilePx * 1.85f, peakY + tilePx * 2.0f)
                    lineTo(peakX + tilePx * 0.6f, peakY + tilePx * 1.55f)
                    lineTo(peakX - tilePx * 0.6f, peakY + tilePx * 1.85f)
                    close()
                }
                drawPath(snowCap, Color(0xEEF4FAFF))
            }
        }

        MarioLevelTheme.CRYSTAL_CAVERN -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0B051A), Color(0xFF1D0B38), Color(0xFF311359))),
                size = size
            )
            val span = tilePx * 11f
            val shift = (camX * tilePx * 0.28f) % span
            val pulse = 0.55f + 0.35f * sin(animTime * 3.2f)
            for (i in -1..4) {
                val cx = i * span - shift + tilePx * 2.5f
                val bigCrystal = Path().apply {
                    moveTo(cx, floorY)
                    lineTo(cx + tilePx * 0.65f, floorY - tilePx * 3.2f)
                    lineTo(cx + tilePx * 1.35f, floorY)
                    close()
                }
                drawPath(bigCrystal, Color(0x55CE93D8))
                drawPath(bigCrystal, Color(0xAAEA80FC).copy(alpha = pulse), style = Stroke(width = 2.4f))

                val sideCrystal = Path().apply {
                    moveTo(cx + tilePx * 1.1f, floorY)
                    lineTo(cx + tilePx * 1.65f, floorY - tilePx * 1.9f)
                    lineTo(cx + tilePx * 2.15f, floorY)
                    close()
                }
                drawPath(sideCrystal, Color(0x4480DEEA))
                drawPath(sideCrystal, Color(0x9980D8FF).copy(alpha = pulse), style = Stroke(width = 2f))
            }
        }

        MarioLevelTheme.FINAL_FORTRESS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0B0204), Color(0xFF2B060B), Color(0xFF6A0F08))),
                size = size
            )
            val span = tilePx * 9f
            val shift = (camX * tilePx * 0.36f) % span
            val glow = 0.45f + 0.35f * sin(animTime * 5.2f)
            for (i in -1..5) {
                val px = i * span - shift
                drawRect(Color(0x66000000), Offset(px, 0f), Size(tilePx * 2.0f, floorY))
                drawLine(Color(0x44FF5722), Offset(px + tilePx * 2.0f, 0f), Offset(px + tilePx * 2.0f, floorY), strokeWidth = 2f)
                drawCircle(
                    color = Color(0xFFFF6D00).copy(alpha = glow * 0.45f),
                    radius = tilePx * 1.3f,
                    center = Offset(px + tilePx * 4.5f, tilePx * 4.4f)
                )
                drawCircle(
                    color = Color(0xFFFFD54F).copy(alpha = glow * 0.55f),
                    radius = tilePx * 0.5f,
                    center = Offset(px + tilePx * 4.5f, tilePx * 4.4f)
                )
            }
        }

        MarioLevelTheme.JUNGLE_NIGHT -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF031412), Color(0xFF0A2E26), Color(0xFF154D3E))),
                size = size
            )
            val moonX = size.width * 0.80f
            val moonY = tilePx * 2.2f
            drawCircle(Color(0x28C8E6C9), radius = tilePx * 2.6f, center = Offset(moonX, moonY))
            drawCircle(Color(0xEEF1F8E9), radius = tilePx * 1.05f, center = Offset(moonX, moonY))

            val treeSpan = tilePx * 10f
            val treeShift = (camX * tilePx * 0.34f) % treeSpan
            for (i in -1..5) {
                val tx = i * treeSpan - treeShift + tilePx * 1.5f
                val trunkW = tilePx * 1.15f
                val topY = if (i % 2 == 0) tilePx * 2.8f else tilePx * 3.8f
                drawRect(Color(0xFF0E2920), Offset(tx, topY), Size(trunkW, floorY - topY))
                drawCircle(Color(0xFF144233), radius = tilePx * 2.1f, center = Offset(tx + trunkW * 0.5f, topY))
                drawCircle(Color(0xFF1B5E42), radius = tilePx * 1.6f, center = Offset(tx - tilePx * 0.6f, topY + tilePx * 0.6f))
                drawCircle(Color(0xFF1B5E42), radius = tilePx * 1.55f, center = Offset(tx + trunkW + tilePx * 0.5f, topY + tilePx * 0.6f))
            }
        }

        else -> Unit
    }
}

internal fun DrawScope.drawWorld1GroundTile(
    theme: MarioLevelTheme,
    px: Float,
    py: Float,
    s: Float
) {
    when (theme) {
        MarioLevelTheme.OVERWORLD -> {
            drawRect(Color(0xFF8D5524), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF6D4018), Offset(px + s * 0.1f, py + s * 0.36f), Size(s * 0.38f, s * 0.25f))
            drawRect(Color(0xFF6D4018), Offset(px + s * 0.56f, py + s * 0.65f), Size(s * 0.34f, s * 0.24f))
            drawRect(Color(0xFF2E7D32), Offset(px, py), Size(s + 1f, s * 0.28f))
            drawRect(Color(0xFF66BB6A), Offset(px, py), Size(s + 1f, s * 0.12f))
        }
        MarioLevelTheme.UNDERGROUND -> {
            drawRect(Color(0xFF283593), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF3949AB), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawRect(Color(0xFF1A237E), Offset(px, py), Size(s + 1f, s + 1f), style = Stroke(width = 2f))
        }
        MarioLevelTheme.LAVA_CASTLE -> {
            drawRect(Color(0xFF37474F), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF455A64), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFFF7043), Offset(px, py + 2f), Offset(px + s, py + 2f), strokeWidth = 2.5f)
        }
        MarioLevelTheme.SKY_CLOUD -> {
            drawRect(Color(0xFFCFD8DC), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFFECEFF1), Offset(px, py), Size(s + 1f, s * 0.45f))
            drawRect(PureWhite, Offset(px, py), Size(s + 1f, s * 0.22f))
            drawLine(Color(0xFF81D4FA), Offset(px, py + s * 0.45f), Offset(px + s, py + s * 0.45f), strokeWidth = 2f)
        }
        MarioLevelTheme.DESERT_PYRAMID -> {
            drawRect(Color(0xFFC88A3B), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFFB37428), Offset(px + s * 0.12f, py + s * 0.42f), Size(s * 0.40f, s * 0.22f))
            drawRect(Color(0xFFE6B566), Offset(px, py), Size(s + 1f, s * 0.24f))
            drawLine(Color(0xFFFFE082), Offset(px, py + 2f), Offset(px + s, py + 2f), strokeWidth = 2f)
        }
        MarioLevelTheme.SNOW_ICE -> {
            drawRect(Color(0xFF0288D1), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF4FC3F7), Offset(px + 2f, py + s * 0.28f), Size(s - 4f, s * 0.68f))
            drawRect(PureWhite, Offset(px, py), Size(s + 1f, s * 0.30f))
            drawLine(Color(0xFFB3E5FC), Offset(px, py + s * 0.30f), Offset(px + s, py + s * 0.30f), strokeWidth = 2.2f)
        }
        MarioLevelTheme.CRYSTAL_CAVERN -> {
            drawRect(Color(0xFF2A144D), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF3E1F70), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFCE93D8), Offset(px, py + 2f), Offset(px + s, py + 2f), strokeWidth = 2.6f)
        }
        MarioLevelTheme.FINAL_FORTRESS -> {
            drawRect(Color(0xFF1B1F26), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF282E38), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
            drawLine(Color(0xFFFF3D00), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 3f)
        }
        MarioLevelTheme.JUNGLE_NIGHT -> {
            drawRect(Color(0xFF3E2723), Offset(px, py), Size(s + 1f, s + 1f))
            drawRect(Color(0xFF2E1B16), Offset(px + s * 0.14f, py + s * 0.45f), Size(s * 0.36f, s * 0.24f))
            drawRect(Color(0xFF1B5E20), Offset(px, py), Size(s + 1f, s * 0.30f))
            drawRect(Color(0xFF66BB6A), Offset(px, py), Size(s + 1f, s * 0.12f))
        }
        else -> Unit
    }
}

internal fun DrawScope.drawWorld1AmbientParticle(
    theme: MarioLevelTheme,
    px: Float,
    py: Float,
    s: Float,
    col: Color,
    alpha: Float
): Boolean {
    return when (theme) {
        MarioLevelTheme.JUNGLE_NIGHT -> {
            drawCircle(col.copy(alpha = alpha * 0.4f), radius = s * 1.35f, center = Offset(px, py))
            drawCircle(col, radius = s * 0.55f, center = Offset(px, py))
            true
        }
        else -> false
    }
}
