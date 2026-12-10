package com.muzrc.caturmy.mario

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawMarioMenuBackdrop() {
    val floorY = size.height * 0.84f
    drawRect(
        brush = Brush.verticalGradient(listOf(Color(0xFF1976D2), Color(0xFF42A5F5), Color(0xFF90CAF9))),
        size = Size(size.width, floorY)
    )
    drawCloud(size.width * 0.18f, floorY * 0.22f, size.width * 0.08f)
    drawCloud(size.width * 0.78f, floorY * 0.18f, size.width * 0.09f)
    drawCloud(size.width * 0.52f, floorY * 0.34f, size.width * 0.06f)

    val hill1 = Path().apply {
        moveTo(-size.width * 0.08f, floorY)
        quadraticTo(size.width * 0.22f, floorY * 0.46f, size.width * 0.52f, floorY)
        close()
    }
    val hill2 = Path().apply {
        moveTo(size.width * 0.46f, floorY)
        quadraticTo(size.width * 0.78f, floorY * 0.54f, size.width * 1.08f, floorY)
        close()
    }
    drawPath(hill1, Color(0xFF2E7D32))
    drawPath(hill2, Color(0xFF388E3C))

    val pw = size.width * 0.14f
    val ph = size.height * 0.18f
    val px = size.width * 0.80f
    drawRect(
        brush = Brush.horizontalGradient(
            listOf(Color(0xFF1B5E20), Color(0xFF66BB6A), Color(0xFFA5D6A7), Color(0xFF2E7D32), Color(0xFF1B5E20)),
            startX = px,
            endX = px + pw
        ),
        topLeft = Offset(px, floorY - ph),
        size = Size(pw, ph)
    )

    drawRect(Color(0xFF6D4C41), Offset(0f, floorY), Size(size.width, size.height - floorY))
    drawRect(Color(0xFF43A047), Offset(0f, floorY), Size(size.width, 16f))
    drawLine(Color(0xFFA5D6A7), Offset(0f, floorY + 2f), Offset(size.width, floorY + 2f), strokeWidth = 3f)
}

internal fun DrawScope.drawCloud(cx: Float, cy: Float, r: Float) {
    drawCircle(Color(0xDDFFFFFF), radius = r, center = Offset(cx, cy))
    drawCircle(Color(0xEEFFFFFF), radius = r * 1.25f, center = Offset(cx + r * 0.9f, cy - r * 0.25f))
    drawCircle(Color(0xDDFFFFFF), radius = r * 0.95f, center = Offset(cx + r * 1.8f, cy))
}

internal fun DrawScope.drawPipeSegment(px: Float, py: Float, s: Float, isLeft: Boolean, isTop: Boolean) {
    val colors = if (isLeft) {
        listOf(Color(0xFF1B5E20), Color(0xFF4CAF50), Color(0xFFA5D6A7), Color(0xFF66BB6A))
    } else {
        listOf(Color(0xFF66BB6A), Color(0xFF43A047), Color(0xFF2E7D32), Color(0xFF144217))
    }
    val inset = if (isTop) 0f else s * 0.08f
    val leftX = if (isLeft) px + inset else px
    val width = if (isTop) s + 1f else (s - inset + 1f)

    drawRect(
        brush = Brush.horizontalGradient(colors, startX = leftX, endX = leftX + width),
        topLeft = Offset(leftX, py),
        size = Size(width, s + 1f)
    )
    if (isTop) {
        drawLine(Color(0xAA000000), Offset(leftX, py + 1.5f), Offset(leftX + width, py + 1.5f), strokeWidth = 2.5f)
        drawLine(Color(0xAA000000), Offset(leftX, py + s - 1.5f), Offset(leftX + width, py + s - 1.5f), strokeWidth = 2.5f)
    }
    val edgeX = if (isLeft) leftX else (leftX + width - 1.5f)
    drawLine(Color(0xAA000000), Offset(edgeX, py), Offset(edgeX, py + s), strokeWidth = 2.5f)
}

internal fun DrawScope.drawSpinningCoin(cx: Float, cy: Float, r: Float, phase: Float) {
    val widthScale = (0.28f + 0.72f * abs(cos(phase)))
    val w = r * 2f * widthScale
    val h = r * 2f
    drawOval(Color(0xFFFFB300), Offset(cx - w / 2f, cy - h / 2f), Size(w, h))
    drawOval(Color(0xFFFFF176), Offset(cx - w * 0.36f, cy - h * 0.36f), Size(w * 0.72f, h * 0.72f))
    drawOval(Color(0xFF8D5500), Offset(cx - w / 2f, cy - h / 2f), Size(w, h), style = Stroke(width = 2f))
}

internal fun DrawScope.drawHdItem(kind: ItemKind, x: Float, y: Float, s: Float, animTime: Float) {
    if (kind == ItemKind.MUSHROOM) {
        drawRoundRect(
            color = Color(0xFFFFE0B2),
            topLeft = Offset(x + s * 0.22f, y + s * 0.45f),
            size = Size(s * 0.46f, s * 0.42f),
            cornerRadius = CornerRadius(s * 0.10f, s * 0.10f)
        )
        drawOval(Color(0xFFE52521), Offset(x + s * 0.04f, y + s * 0.04f), Size(s * 0.82f, s * 0.56f))
        drawCircle(PureWhite, radius = s * 0.13f, center = Offset(x + s * 0.45f, y + s * 0.24f))
        drawCircle(PureWhite, radius = s * 0.09f, center = Offset(x + s * 0.20f, y + s * 0.34f))
        drawCircle(PureWhite, radius = s * 0.09f, center = Offset(x + s * 0.70f, y + s * 0.34f))
        drawCircle(PureBlack, radius = s * 0.04f, center = Offset(x + s * 0.36f, y + s * 0.62f))
        drawCircle(PureBlack, radius = s * 0.04f, center = Offset(x + s * 0.54f, y + s * 0.62f))
    } else {
        val pulse = 1f + sin(animTime * 10f) * 0.07f
        val cx = x + s * 0.45f
        val cy = y + s * 0.34f
        drawLine(Color(0xFF43A047), Offset(cx, cy + s * 0.18f), Offset(cx, y + s * 0.88f), strokeWidth = s * 0.14f, cap = StrokeCap.Round)
        drawOval(Color(0xFFFF3D00), Offset(cx - s * 0.38f * pulse, cy - s * 0.28f * pulse), Size(s * 0.76f * pulse, s * 0.56f * pulse))
        drawOval(Color(0xFFFFD54F), Offset(cx - s * 0.26f * pulse, cy - s * 0.19f * pulse), Size(s * 0.52f * pulse, s * 0.38f * pulse))
        drawOval(PureWhite, Offset(cx - s * 0.14f, cy - s * 0.10f), Size(s * 0.28f, s * 0.20f))
    }
}

internal fun DrawScope.drawHdEnemy(e: MarioEnemy, x: Float, y: Float, s: Float) {
    if (e.kind == EnemyKind.GOOMBA) {
        if (e.state == EnemyState.SQUASHED) {
            drawOval(Color(0xFF794418), Offset(x, y + s * 0.56f), Size(s * 0.88f, s * 0.30f))
            return
        }
        val step = sin(e.animPhase) * s * 0.06f
        drawOval(Color(0xFF261408), Offset(x + s * 0.08f + step, y + s * 0.66f), Size(s * 0.30f, s * 0.22f))
        drawOval(Color(0xFF261408), Offset(x + s * 0.46f - step, y + s * 0.66f), Size(s * 0.30f, s * 0.22f))
        drawRoundRect(Color(0xFFFFCC99), Offset(x + s * 0.22f, y + s * 0.44f), Size(s * 0.40f, s * 0.32f), CornerRadius(s * 0.1f, s * 0.1f))
        drawOval(Color(0xFF8D4E1B), Offset(x + s * 0.02f, y + s * 0.04f), Size(s * 0.80f, s * 0.54f))
        drawOval(PureWhite, Offset(x + s * 0.18f, y + s * 0.22f), Size(s * 0.18f, s * 0.22f))
        drawOval(PureWhite, Offset(x + s * 0.48f, y + s * 0.22f), Size(s * 0.18f, s * 0.22f))
        drawCircle(PureBlack, radius = s * 0.055f, center = Offset(x + s * 0.28f, y + s * 0.33f))
        drawCircle(PureBlack, radius = s * 0.055f, center = Offset(x + s * 0.56f, y + s * 0.33f))
        drawLine(PureBlack, Offset(x + s * 0.14f, y + s * 0.18f), Offset(x + s * 0.38f, y + s * 0.28f), strokeWidth = 3f)
        drawLine(PureBlack, Offset(x + s * 0.70f, y + s * 0.18f), Offset(x + s * 0.46f, y + s * 0.28f), strokeWidth = 3f)
    } else {
        val inShell = e.state == EnemyState.SHELL_IDLE || e.state == EnemyState.SHELL_SLIDING
        if (inShell) {
            drawOval(Color(0xFF2E7D32), Offset(x + s * 0.04f, y + s * 0.14f), Size(s * 0.76f, s * 0.68f))
            drawOval(Color(0xFF66BB6A), Offset(x + s * 0.14f, y + s * 0.22f), Size(s * 0.56f, s * 0.44f))
            drawOval(PureWhite, Offset(x + s * 0.04f, y + s * 0.62f), Size(s * 0.76f, s * 0.20f))
            return
        }
        val step = sin(e.animPhase) * s * 0.07f
        val facingRight = e.vx > 0f
        drawOval(Color(0xFFFFCA28), Offset(x + s * 0.16f + step, y + s * 0.88f), Size(s * 0.24f, s * 0.22f))
        drawOval(Color(0xFFFFCA28), Offset(x + s * 0.44f - step, y + s * 0.88f), Size(s * 0.24f, s * 0.22f))
        drawOval(Color(0xFF2E7D32), Offset(x + s * 0.10f, y + s * 0.34f), Size(s * 0.64f, s * 0.60f))
        drawOval(Color(0xFF66BB6A), Offset(x + s * 0.18f, y + s * 0.40f), Size(s * 0.46f, s * 0.38f))
        val headX = if (facingRight) x + s * 0.48f else x + s * 0.04f
        drawOval(Color(0xFFFFD54F), Offset(headX, y + s * 0.04f), Size(s * 0.36f, s * 0.40f))
        drawCircle(PureWhite, radius = s * 0.08f, center = Offset(headX + s * 0.18f, y + s * 0.18f))
        drawCircle(PureBlack, radius = s * 0.04f, center = Offset(headX + (if (facingRight) s * 0.21f else s * 0.15f), y + s * 0.18f))
    }
}

internal fun DrawScope.drawHdMario(p: MarioPlayerState, x: Float, y: Float, s: Float) {
    val w = p.width * s
    val h = p.height * s
    val dir = if (p.facingRight) 1f else -1f
    val cx = x + w / 2f

    val isFire = p.power == MarioPower.FIRE
    val hatColor = if (isFire) PureWhite else MarioRed
    val shirtColor = if (isFire) PureWhite else MarioRed
    val overallColor = if (isFire) MarioRed else MarioBlue
    val skinColor = Color(0xFFFFCC99)
    val bootColor = Color(0xFF6D3B16)

    val stride = if (p.onGround && abs(p.vx) > 0.3f) sin(p.walkPhase) * w * 0.26f else 0f
    val jumpLift = if (!p.onGround) -h * 0.05f else 0f

    drawOval(bootColor, Offset(cx - w * 0.36f - stride, y + h * 0.82f + jumpLift), Size(w * 0.34f, h * 0.18f))
    drawOval(bootColor, Offset(cx + w * 0.04f + stride, y + h * 0.82f - jumpLift), Size(w * 0.34f, h * 0.18f))

    drawRoundRect(
        color = overallColor,
        topLeft = Offset(x + w * 0.14f, y + h * 0.46f),
        size = Size(w * 0.72f, h * 0.40f),
        cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
    )
    drawCircle(MarioGold, radius = w * 0.065f, center = Offset(cx - w * 0.14f, y + h * 0.56f))
    drawCircle(MarioGold, radius = w * 0.065f, center = Offset(cx + w * 0.14f, y + h * 0.56f))

    drawRoundRect(
        color = shirtColor,
        topLeft = Offset(x + w * 0.08f, y + h * 0.42f),
        size = Size(w * 0.84f, h * 0.16f),
        cornerRadius = CornerRadius(w * 0.12f, w * 0.12f)
    )
    val handY = if (!p.onGround) y + h * 0.22f else y + h * 0.56f
    drawCircle(PureWhite, radius = w * 0.13f, center = Offset(cx + dir * w * 0.42f, handY))
    drawCircle(Color(0xFFCCCCCC), radius = w * 0.13f, center = Offset(cx + dir * w * 0.42f, handY), style = Stroke(width = 1.5f))

    val headR = w * 0.36f
    val headCy = y + h * 0.26f
    drawCircle(skinColor, radius = headR, center = Offset(cx, headCy))
    drawCircle(skinColor, radius = headR * 0.34f, center = Offset(cx + dir * headR * 0.82f, headCy + headR * 0.08f))
    drawCircle(PureBlack, radius = headR * 0.15f, center = Offset(cx + dir * headR * 0.38f, headCy - headR * 0.12f))
    drawRoundRect(
        color = Color(0xFF3E2723),
        topLeft = Offset(cx + (if (dir > 0f) 0f else -headR * 0.88f), headCy + headR * 0.18f),
        size = Size(headR * 0.88f, headR * 0.26f),
        cornerRadius = CornerRadius(4f, 4f)
    )

    drawOval(hatColor, Offset(cx - headR * 1.05f, headCy - headR * 1.25f), Size(headR * 2.1f, headR * 1.15f))
    drawRoundRect(
        color = hatColor,
        topLeft = Offset(cx + (if (dir > 0f) -headR * 0.2f else -headR * 1.3f), headCy - headR * 0.55f),
        size = Size(headR * 1.5f, headR * 0.32f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawCircle(PureWhite, radius = headR * 0.28f, center = Offset(cx + dir * headR * 0.32f, headCy - headR * 0.72f))
}

internal fun DrawScope.drawFlagpoleAndCastle(
    flagScreenX: Float,
    tilePx: Float,
    theme: MarioLevelTheme,
    flagSlideProgress: Float
) {
    val baseY = (MarioLevels.ROWS - 3) * tilePx
    val topY = tilePx * 2.5f
    val poleX = flagScreenX + tilePx * 0.5f

    drawLine(Color(0xFFE0E0E0), Offset(poleX, topY), Offset(poleX, baseY), strokeWidth = tilePx * 0.14f, cap = StrokeCap.Round)
    drawCircle(MarioGold, radius = tilePx * 0.24f, center = Offset(poleX, topY))

    val flagY = topY + tilePx * 0.3f + (baseY - topY - tilePx * 1.4f) * flagSlideProgress
    val flagPath = Path().apply {
        moveTo(poleX, flagY)
        lineTo(poleX - tilePx * 1.4f, flagY + tilePx * 0.45f)
        lineTo(poleX, flagY + tilePx * 0.90f)
        close()
    }
    drawPath(flagPath, MarioRed)
    drawPath(flagPath, MarioGold, style = Stroke(width = 2.5f))

    val castleMain = when (theme) {
        MarioLevelTheme.SKY_CLOUD -> Color(0xFFB0BEC5)
        MarioLevelTheme.DESERT_PYRAMID -> Color(0xFFC98A3A)
        MarioLevelTheme.SNOW_ICE -> Color(0xFF4FC3F7)
        MarioLevelTheme.CRYSTAL_CAVERN -> Color(0xFF6A1B9A)
        MarioLevelTheme.FINAL_FORTRESS -> Color(0xFF263238)
        MarioLevelTheme.JUNGLE_NIGHT -> Color(0xFF2E7D32)
        MarioLevelTheme.DEEP_OCEAN -> Color(0xFF00838F)
        MarioLevelTheme.SPACE_STATION -> Color(0xFF546E7A)
        MarioLevelTheme.DRAGON_FORTRESS -> Color(0xFF3E0B1E)
        MarioLevelTheme.CYBER_CITY -> Color(0xFF1A237E)
        MarioLevelTheme.CLOCKWORK_FACTORY -> Color(0xFF8D5524)
        MarioLevelTheme.ACID_SWAMP -> Color(0xFF33691E)
        MarioLevelTheme.THUNDER_TOWER -> Color(0xFF37474F)
        MarioLevelTheme.SAKURA_GARDEN -> Color(0xFFAD1457)
        MarioLevelTheme.GALAXY_CORE -> Color(0xFF4A148C)
        MarioLevelTheme.BAMBOO_VALLEY -> Color(0xFF2E7D32)
        MarioLevelTheme.GOLDEN_TEMPLE -> Color(0xFFC79100)
        MarioLevelTheme.CANDY_VILLAGE -> Color(0xFFEC407A)
        MarioLevelTheme.GHOST_SHIP -> Color(0xFF3E2723)
        MarioLevelTheme.VOLCANO_PEAK -> Color(0xFF6D1B07)
        MarioLevelTheme.DIAMOND_ICE_CAVE -> Color(0xFF00838F)
        MarioLevelTheme.TIME_ZERO_ZONE -> Color(0xFF1565C0)
        MarioLevelTheme.GOLDEN_SKY_BRIDGE -> Color(0xFFD99B2B)
        MarioLevelTheme.SHADOW_THRONE -> Color(0xFF2A093B)
        MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> Color(0xFF4527A0)
        MarioLevelTheme.DINO_FOSSIL_VALLEY -> Color(0xFF8C3A20)
        MarioLevelTheme.CLOUD_RAIL_VIADUCT -> Color(0xFF455A64)
        MarioLevelTheme.ATLANTIS_RUINS -> Color(0xFF00796B)
        MarioLevelTheme.TESLA_LAB -> Color(0xFF1565C0)
        MarioLevelTheme.ORIGAMI_WORLD -> Color(0xFFFF7043)
        MarioLevelTheme.FLOATING_LIBRARY -> Color(0xFF5D4037)
        MarioLevelTheme.AIRSHIP_ARMADA -> Color(0xFF4E342E)
        MarioLevelTheme.OMEGA_CITADEL -> Color(0xFF880E4F)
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
    val castleTop = castleMain.copy(alpha = 0.85f)

    val castleX = flagScreenX + tilePx * 3.0f
    val castleFloor = (MarioLevels.ROWS - 2) * tilePx
    val cw = tilePx * 4.2f
    val ch = tilePx * 3.6f
    drawRect(castleMain, Offset(castleX, castleFloor - ch), Size(cw, ch))
    drawRect(castleTop, Offset(castleX + cw * 0.2f, castleFloor - ch - tilePx * 1.3f), Size(cw * 0.6f, tilePx * 1.3f))
    drawRoundRect(
        color = Color(0xFF141414),
        topLeft = Offset(castleX + cw * 0.34f, castleFloor - tilePx * 1.9f),
        size = Size(cw * 0.32f, tilePx * 1.9f),
        cornerRadius = CornerRadius(tilePx * 0.6f, tilePx * 0.6f)
    )
}
