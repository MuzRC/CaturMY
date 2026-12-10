package com.muzrc.caturmy.mario

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import kotlin.math.cos
import kotlin.math.sin

@Composable
internal fun MarioBossHpBar(
    boss: MarioBossState,
    modifier: Modifier = Modifier
) {
    val ratio = (boss.hp.toFloat() / boss.maxHp.coerceAtLeast(1).toFloat()).coerceIn(0f, 1f)
    val accent = if (boss.enraged) Color(0xFFFF1744) else Color(boss.def.accentColorArgb)
    val fillColors = when {
        boss.enraged -> listOf(Color(0xFFFF5252), Color(0xFFD50000))
        ratio > 0.65f -> listOf(Color(0xFFFFE082), Color(0xFFFFA000))
        else -> listOf(Color(0xFFFFAB40), Color(0xFFFF3D00))
    }

    Column(
        modifier = modifier
            .fillMaxWidth(0.76f)
            .background(Color(0xCC0C0F18), RoundedCornerShape(10.dp))
            .border(1.5.dp, accent, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = if (boss.def.isBigBoss) "BOS BESAR: ${boss.def.name.uppercase()}" else "BOS: ${boss.def.name.uppercase()}",
                    color = PureWhite,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                if (boss.enraged) {
                    Box(
                        modifier = Modifier
                            .background(Color(0xFFD50000), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = "FASA 2",
                            color = PureWhite,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
            Text(
                text = "HP ${boss.hp}/${boss.maxHp}",
                color = accent,
                fontSize = 10.sp,
                fontWeight = FontWeight.Black
            )
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .background(Color(0xFF1F2433), RoundedCornerShape(4.dp))
                .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(ratio)
                    .fillMaxHeight()
                    .background(Brush.horizontalGradient(fillColors), RoundedCornerShape(4.dp))
            )
        }
    }
}

internal fun DrawScope.drawBossEnergyBarrier(
    screenX: Float,
    tilePx: Float,
    animTime: Float,
    accentColor: Color
) {
    val floorY = (MarioLevels.ROWS - 2) * tilePx
    val wallW = tilePx * 0.45f
    val pulse = 0.55f + 0.35f * sin(animTime * 8f)

    drawRect(
        color = accentColor.copy(alpha = 0.24f * pulse),
        topLeft = Offset(screenX - wallW * 0.6f, 0f),
        size = Size(wallW * 2.2f, floorY)
    )
    drawRect(
        brush = Brush.horizontalGradient(
            listOf(accentColor.copy(alpha = 0.2f), PureWhite.copy(alpha = 0.85f * pulse), accentColor.copy(alpha = 0.2f)),
            startX = screenX,
            endX = screenX + wallW
        ),
        topLeft = Offset(screenX, 0f),
        size = Size(wallW, floorY)
    )
    val shift = (animTime * tilePx * 3.5f) % (tilePx * 1.4f)
    var y = shift
    while (y < floorY) {
        drawLine(
            color = accentColor.copy(alpha = 0.8f),
            start = Offset(screenX - 4f, y),
            end = Offset(screenX + wallW + 4f, y),
            strokeWidth = 2.5f
        )
        y += tilePx * 1.4f
    }
    val lockCy = floorY - tilePx * 3.2f
    val lockCx = screenX + wallW * 0.5f
    drawCircle(Color(0xDD10131C), radius = tilePx * 0.42f, center = Offset(lockCx, lockCy))
    drawCircle(accentColor, radius = tilePx * 0.42f, center = Offset(lockCx, lockCy), style = Stroke(width = 3f))
    drawCircle(PureWhite, radius = tilePx * 0.14f, center = Offset(lockCx, lockCy))
}

internal fun DrawScope.drawBossProjectile(
    proj: MarioBossProjectile,
    x: Float,
    y: Float,
    s: Float,
    animTime: Float
) {
    val r = proj.radius * s
    val col = Color(proj.colorArgb)
    val pulse = 1f + sin(animTime * 14f + proj.id) * 0.12f
    drawCircle(col.copy(alpha = 0.35f), radius = r * 1.85f * pulse, center = Offset(x, y))
    drawCircle(col, radius = r * 1.15f * pulse, center = Offset(x, y))
    drawCircle(Color(0xFFFFF9C4), radius = r * 0.62f, center = Offset(x, y))
}

internal fun DrawScope.drawHdBoss(
    boss: MarioBossState,
    x: Float,
    y: Float,
    s: Float,
    animTime: Float
) {
    if (boss.isDefeated && boss.defeatTimer > 1.25f) return

    val w = boss.width * s
    val h = boss.height * s
    val cx = x + w * 0.5f
    val cy = y + h * 0.5f
    val dir = if (boss.facingRight) 1f else -1f

    val hurtFlash = boss.hurtInvulnTimer > 0f && ((boss.hurtInvulnTimer * 20f).toInt() % 2 == 0)
    val squashY = if (boss.action == BossActionState.WINDUP_CHARGE) h * 0.10f else 0f
    val fadeAlpha = if (boss.isDefeated) (1f - boss.defeatTimer / 1.25f).coerceIn(0f, 1f) else 1f
    val shakeX = if (boss.isDefeated || boss.action == BossActionState.WINDUP_CHARGE) {
        sin(animTime * 48f) * s * 0.08f
    } else {
        0f
    }

    val drawX = x + shakeX
    val drawY = y + squashY
    val drawH = h - squashY

    val primary = if (hurtFlash) PureWhite else Color(boss.def.primaryColorArgb).copy(alpha = fadeAlpha)
    val accent = if (hurtFlash) Color(0xFFFFF59D) else Color(boss.def.accentColorArgb).copy(alpha = fadeAlpha)
    val darkArmor = Color(0xFF1A1E2B).copy(alpha = fadeAlpha)

    // Aura merah menyala apabila Bos masuk Fasa 2 (Mengamuk)
    if (boss.enraged && !boss.isDefeated) {
        val auraPulse = 1.0f + 0.12f * sin(animTime * 11f)
        drawCircle(
            brush = Brush.radialGradient(
                listOf(Color(0x66FF1744), Color(0x22FF6D00), Color(0x00000000)),
                center = Offset(cx, cy),
                radius = w * 0.85f * auraPulse
            ),
            radius = w * 0.85f * auraPulse,
            center = Offset(cx, cy)
        )
    }

    // Gelang tenaga berputar di belakang untuk Big Boss (World 2-9, 5-9, 6-9)
    val hasOrbitRing = boss.def.visualStyle == BossVisualStyle.ETERNAL_MONARCH ||
        boss.def.visualStyle == BossVisualStyle.GALAXY_GUARDIAN ||
        boss.def.visualStyle == BossVisualStyle.COSMIC_EMPEROR ||
        boss.def.isBigBoss
    if (hasOrbitRing) {
        val ringR = w * 0.62f
        drawCircle(
            color = accent.copy(alpha = 0.42f * fadeAlpha),
            radius = ringR,
            center = Offset(cx, cy - drawH * 0.05f),
            style = Stroke(width = 3.2f)
        )
        for (k in 0 until 4) {
            val ang = animTime * 2.4f + k * 1.5707963f
            val ox = cx + cos(ang) * ringR
            val oy = (cy - drawH * 0.05f) + sin(ang) * ringR
            drawCircle(accent, radius = s * 0.12f, center = Offset(ox, oy))
        }
    }

    // Kaki mekanikal / tapak berat bergerak ikut langkah
    val step = sin(boss.animPhase) * w * 0.09f
    drawRoundRect(
        color = darkArmor,
        topLeft = Offset(drawX + w * 0.12f + step, drawY + drawH * 0.80f),
        size = Size(w * 0.30f, drawH * 0.20f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )
    drawRoundRect(
        color = darkArmor,
        topLeft = Offset(drawX + w * 0.58f - step, drawY + drawH * 0.80f),
        size = Size(w * 0.30f, drawH * 0.20f),
        cornerRadius = CornerRadius(w * 0.08f, w * 0.08f)
    )

    // Badan perisai & hiasan kepala mengikut gaya visual setiap bos World 1..6
    when (boss.def.visualStyle) {
        BossVisualStyle.SUBMARINE_MECH -> {
            drawRect(accent, Offset(cx - w * 0.06f, drawY - drawH * 0.14f), Size(w * 0.12f, drawH * 0.22f))
            val periTipX = if (dir > 0f) cx - w * 0.06f else cx - w * 0.20f
            drawRoundRect(
                color = accent,
                topLeft = Offset(periTipX, drawY - drawH * 0.16f),
                size = Size(w * 0.26f, drawH * 0.10f),
                cornerRadius = CornerRadius(4f, 4f)
            )
            drawRoundRect(
                color = primary,
                topLeft = Offset(drawX + w * 0.06f, drawY + drawH * 0.14f),
                size = Size(w * 0.88f, drawH * 0.72f),
                cornerRadius = CornerRadius(w * 0.28f, w * 0.28f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(drawX + w * 0.06f, drawY + drawH * 0.14f),
                size = Size(w * 0.88f, drawH * 0.72f),
                cornerRadius = CornerRadius(w * 0.28f, w * 0.28f),
                style = Stroke(width = 3.2f)
            )
            val visorX = cx + dir * w * 0.16f
            val visorY = drawY + drawH * 0.44f
            drawCircle(darkArmor, radius = w * 0.22f, center = Offset(visorX, visorY))
            drawCircle(accent, radius = w * 0.22f, center = Offset(visorX, visorY), style = Stroke(width = 3f))
            val eyeCol = if (boss.enraged) Color(0xFFFF1744) else Color(0xFF00E5FF)
            drawCircle(eyeCol.copy(alpha = fadeAlpha), radius = w * 0.12f, center = Offset(visorX + dir * w * 0.04f, visorY))
            drawCircle(PureWhite.copy(alpha = fadeAlpha), radius = w * 0.045f, center = Offset(visorX + dir * w * 0.06f, visorY - w * 0.03f))
        }

        BossVisualStyle.PYRAMID_GOLEM -> {
            // Badan batu piramid bertingkat + teras firus (World 1-5)
            val body = Path().apply {
                moveTo(drawX + w * 0.06f, drawY + drawH * 0.84f)
                lineTo(drawX + w * 0.24f, drawY + drawH * 0.12f)
                lineTo(drawX + w * 0.76f, drawY + drawH * 0.12f)
                lineTo(drawX + w * 0.94f, drawY + drawH * 0.84f)
                close()
            }
            drawPath(body, primary)
            drawPath(body, accent, style = Stroke(width = 3.2f))
            // Puncak piramid emas
            val apex = Path().apply {
                moveTo(drawX + w * 0.30f, drawY + drawH * 0.12f)
                lineTo(cx, drawY - drawH * 0.12f)
                lineTo(drawX + w * 0.70f, drawY + drawH * 0.12f)
                close()
            }
            drawPath(apex, accent)
            drawCircle(Color(0xFF00E5FF).copy(alpha = fadeAlpha), radius = w * 0.13f, center = Offset(cx, drawY + drawH * 0.60f))
            drawAngryEyes(cx, drawY + drawH * 0.34f, w, drawH, dir, if (boss.enraged) Color(0xFFFF1744) else Color(0xFFFFEB3B), fadeAlpha)
        }

        BossVisualStyle.CLOCKWORK_MECH -> {
            // Dandang tembaga + cerobong wap + gear berputar (World 2-5)
            drawRect(darkArmor, Offset(cx - dir * w * 0.26f - w * 0.07f, drawY - drawH * 0.12f), Size(w * 0.14f, drawH * 0.26f))
            drawRoundRect(
                color = primary,
                topLeft = Offset(drawX + w * 0.08f, drawY + drawH * 0.14f),
                size = Size(w * 0.84f, drawH * 0.70f),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(drawX + w * 0.08f, drawY + drawH * 0.14f),
                size = Size(w * 0.84f, drawH * 0.70f),
                cornerRadius = CornerRadius(w * 0.16f, w * 0.16f),
                style = Stroke(width = 3.2f)
            )
            // Gear berputar di dada
            val gearY = drawY + drawH * 0.62f
            drawCircle(accent, radius = w * 0.15f, center = Offset(cx, gearY), style = Stroke(width = 3f))
            for (t in 0 until 6) {
                val ang = animTime * 3.0f + t * 1.0471976f
                drawLine(
                    color = accent,
                    start = Offset(cx, gearY),
                    end = Offset(cx + cos(ang) * (w * 0.19f), gearY + sin(ang) * (w * 0.19f)),
                    strokeWidth = 2.6f
                )
            }
            drawAngryEyes(cx, drawY + drawH * 0.35f, w, drawH, dir, if (boss.enraged) Color(0xFFFF1744) else Color(0xFF80D8FF), fadeAlpha)
        }

        BossVisualStyle.TESLA_CORE -> {
            // Menara gegelung Tesla berkembar dengan arka elektrik (World 4-5)
            drawRect(accent, Offset(drawX + w * 0.22f, drawY - drawH * 0.12f), Size(w * 0.10f, drawH * 0.28f))
            drawRect(accent, Offset(drawX + w * 0.68f, drawY - drawH * 0.12f), Size(w * 0.10f, drawH * 0.28f))
            drawCircle(Color(0xFF00E5FF).copy(alpha = fadeAlpha), radius = w * 0.10f, center = Offset(drawX + w * 0.27f, drawY - drawH * 0.14f))
            drawCircle(Color(0xFF00E5FF).copy(alpha = fadeAlpha), radius = w * 0.10f, center = Offset(drawX + w * 0.73f, drawY - drawH * 0.14f))
            drawLine(
                color = PureWhite.copy(alpha = fadeAlpha),
                start = Offset(drawX + w * 0.27f, drawY - drawH * 0.14f),
                end = Offset(drawX + w * 0.73f, drawY - drawH * 0.14f),
                strokeWidth = 2.6f
            )
            drawRoundRect(
                color = primary,
                topLeft = Offset(drawX + w * 0.08f, drawY + drawH * 0.15f),
                size = Size(w * 0.84f, drawH * 0.69f),
                cornerRadius = CornerRadius(w * 0.20f, w * 0.20f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(drawX + w * 0.08f, drawY + drawH * 0.15f),
                size = Size(w * 0.84f, drawH * 0.69f),
                cornerRadius = CornerRadius(w * 0.20f, w * 0.20f),
                style = Stroke(width = 3.2f)
            )
            drawCircle(Color(0xFF00E5FF).copy(alpha = fadeAlpha), radius = w * 0.14f, center = Offset(cx, drawY + drawH * 0.62f))
            drawAngryEyes(cx, drawY + drawH * 0.36f, w, drawH, dir, if (boss.enraged) Color(0xFFFF1744) else Color(0xFF84FFFF), fadeAlpha)
        }

        BossVisualStyle.FROST_TITAN -> {
            // Titan Kristal Ais dengan mahkota duri glasier (World 5-5)
            val iceCrown = Path().apply {
                moveTo(drawX + w * 0.14f, drawY + drawH * 0.18f)
                lineTo(drawX + w * 0.22f, drawY - drawH * 0.14f)
                lineTo(drawX + w * 0.38f, drawY + drawH * 0.08f)
                lineTo(cx, drawY - drawH * 0.18f)
                lineTo(drawX + w * 0.62f, drawY + drawH * 0.08f)
                lineTo(drawX + w * 0.78f, drawY - drawH * 0.14f)
                lineTo(drawX + w * 0.86f, drawY + drawH * 0.18f)
                close()
            }
            drawPath(iceCrown, Color(0xFF84FFFF).copy(alpha = fadeAlpha))
            drawRoundRect(
                color = primary,
                topLeft = Offset(drawX + w * 0.07f, drawY + drawH * 0.16f),
                size = Size(w * 0.86f, drawH * 0.68f),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(drawX + w * 0.07f, drawY + drawH * 0.16f),
                size = Size(w * 0.86f, drawH * 0.68f),
                cornerRadius = CornerRadius(w * 0.18f, w * 0.18f),
                style = Stroke(width = 3.2f)
            )
            drawCircle(Color(0xFF69F0AE).copy(alpha = fadeAlpha), radius = w * 0.13f, center = Offset(cx, drawY + drawH * 0.62f))
            drawAngryEyes(cx, drawY + drawH * 0.37f, w, drawH, dir, if (boss.enraged) Color(0xFFFF1744) else Color(0xFFE0F7FA), fadeAlpha)
        }

        BossVisualStyle.LAVA_KING,
        BossVisualStyle.VOLCANO_TITAN,
        BossVisualStyle.SHADOW_EMPEROR -> {
            // Tanduk melengkung garang untuk Bos Lava, Gunung Berapi & Bayang (1-9, 3-5, 3-9)
            val leftHorn = Path().apply {
                moveTo(drawX + w * 0.16f, drawY + drawH * 0.22f)
                lineTo(drawX + w * 0.04f, drawY - drawH * 0.14f)
                lineTo(drawX + w * 0.32f, drawY + drawH * 0.14f)
                close()
            }
            val rightHorn = Path().apply {
                moveTo(drawX + w * 0.84f, drawY + drawH * 0.22f)
                lineTo(drawX + w * 0.96f, drawY - drawH * 0.14f)
                lineTo(drawX + w * 0.68f, drawY + drawH * 0.14f)
                close()
            }
            drawPath(leftHorn, accent)
            drawPath(rightHorn, accent)
            drawRoundRect(
                color = primary,
                topLeft = Offset(drawX + w * 0.07f, drawY + drawH * 0.16f),
                size = Size(w * 0.86f, drawH * 0.68f),
                cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(drawX + w * 0.07f, drawY + drawH * 0.16f),
                size = Size(w * 0.86f, drawH * 0.68f),
                cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                style = Stroke(width = 3.2f)
            )
            drawCircle(accent.copy(alpha = 0.88f), radius = w * 0.13f, center = Offset(cx, drawY + drawH * 0.62f))
            drawAngryEyes(cx, drawY + drawH * 0.38f, w, drawH, dir, if (boss.enraged) Color(0xFFFF1744) else Color(0xFFFFEA00), fadeAlpha)
        }

        else -> {
            // Badan Titan Berperisai + Mahkota Diraja (Galaxy Guardian, Omega General, Cosmic Emperor, Eternal Monarch)
            drawRoundRect(
                color = primary,
                topLeft = Offset(drawX + w * 0.08f, drawY + drawH * 0.16f),
                size = Size(w * 0.84f, drawH * 0.68f),
                cornerRadius = CornerRadius(w * 0.22f, w * 0.22f)
            )
            drawRoundRect(
                color = accent,
                topLeft = Offset(drawX + w * 0.08f, drawY + drawH * 0.16f),
                size = Size(w * 0.84f, drawH * 0.68f),
                cornerRadius = CornerRadius(w * 0.22f, w * 0.22f),
                style = Stroke(width = 3.2f)
            )
            val crown = Path().apply {
                moveTo(drawX + w * 0.18f, drawY + drawH * 0.18f)
                lineTo(drawX + w * 0.26f, drawY - drawH * 0.08f)
                lineTo(cx, drawY + drawH * 0.08f)
                lineTo(drawX + w * 0.74f, drawY - drawH * 0.08f)
                lineTo(drawX + w * 0.82f, drawY + drawH * 0.18f)
                close()
            }
            drawPath(crown, accent)
            drawCircle(accent.copy(alpha = 0.85f), radius = w * 0.12f, center = Offset(cx, drawY + drawH * 0.62f))
            drawAngryEyes(cx, drawY + drawH * 0.38f, w, drawH, dir, if (boss.enraged) Color(0xFFFF1744) else Color(0xFFFFEB3B), fadeAlpha)
        }
    }

    // Isyarat amaran serbuan di atas kepala bos
    if (boss.action == BossActionState.WINDUP_CHARGE) {
        drawCircle(Color(0xFFFF1744), radius = s * 0.22f, center = Offset(cx, drawY - s * 0.45f))
        drawCircle(PureWhite, radius = s * 0.09f, center = Offset(cx, drawY - s * 0.45f))
    }
}

private fun DrawScope.drawAngryEyes(
    cx: Float,
    eyeY: Float,
    w: Float,
    h: Float,
    dir: Float,
    eyeGlow: Color,
    fadeAlpha: Float
) {
    val eyeBaseX = cx + dir * w * 0.14f
    drawOval(eyeGlow.copy(alpha = fadeAlpha), Offset(eyeBaseX - w * 0.15f, eyeY - h * 0.05f), Size(w * 0.13f, h * 0.09f))
    drawOval(eyeGlow.copy(alpha = fadeAlpha), Offset(eyeBaseX + w * 0.04f, eyeY - h * 0.05f), Size(w * 0.13f, h * 0.09f))
    drawLine(
        color = PureBlack.copy(alpha = fadeAlpha),
        start = Offset(eyeBaseX - w * 0.16f, eyeY - h * 0.08f),
        end = Offset(eyeBaseX + w * 0.18f, eyeY - h * 0.03f),
        strokeWidth = 3.5f,
        cap = StrokeCap.Round
    )
}
