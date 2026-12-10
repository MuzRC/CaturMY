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

    // Cahaya luar dinding tenaga
    drawRect(
        color = accentColor.copy(alpha = 0.24f * pulse),
        topLeft = Offset(screenX - wallW * 0.6f, 0f),
        size = Size(wallW * 2.2f, floorY)
    )
    // Teras dinding tenaga
    drawRect(
        brush = Brush.horizontalGradient(
            listOf(accentColor.copy(alpha = 0.2f), PureWhite.copy(alpha = 0.85f * pulse), accentColor.copy(alpha = 0.2f)),
            startX = screenX,
            endX = screenX + wallW
        ),
        topLeft = Offset(screenX, 0f),
        size = Size(wallW, floorY)
    )
    // Garis scan mendatar bergerak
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
    // Kunci tenaga di tengah dinding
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

    // Gelang tenaga berputar di belakang untuk Big Boss / Eternal Monarch
    if (boss.def.visualStyle == BossVisualStyle.ETERNAL_MONARCH || boss.def.isBigBoss) {
        val ringR = w * 0.62f
        drawCircle(
            color = accent.copy(alpha = 0.45f * fadeAlpha),
            radius = ringR,
            center = Offset(cx, cy - drawH * 0.05f),
            style = Stroke(width = 3.5f)
        )
        for (k in 0 until 4) {
            val ang = animTime * 2.4f + k * 1.5707963f
            val ox = cx + cos(ang) * ringR
            val oy = (cy - drawH * 0.05f) + sin(ang) * ringR
            drawCircle(accent, radius = s * 0.13f, center = Offset(ox, oy))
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

    // Badan perisai utama mengikut gaya visual bos
    when (boss.def.visualStyle) {
        BossVisualStyle.SUBMARINE_MECH -> {
            // Periskop atas kapal selam
            drawRect(accent, Offset(cx - w * 0.06f, drawY - drawH * 0.14f), Size(w * 0.12f, drawH * 0.22f))
            val periTipX = if (dir > 0f) cx - w * 0.06f else cx - w * 0.20f
            drawRoundRect(
                color = accent,
                topLeft = Offset(periTipX, drawY - drawH * 0.16f),
                size = Size(w * 0.26f, drawH * 0.10f),
                cornerRadius = CornerRadius(4f, 4f)
            )

            // Badan kapsul perisai selam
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
            // Tingkap sonar bulat menyala menghadap Mario
            val visorX = cx + dir * w * 0.16f
            val visorY = drawY + drawH * 0.44f
            drawCircle(darkArmor, radius = w * 0.22f, center = Offset(visorX, visorY))
            drawCircle(accent, radius = w * 0.22f, center = Offset(visorX, visorY), style = Stroke(width = 3f))
            val eyeCol = if (boss.enraged) Color(0xFFFF1744) else Color(0xFF00E5FF)
            drawCircle(eyeCol.copy(alpha = fadeAlpha), radius = w * 0.12f, center = Offset(visorX + dir * w * 0.04f, visorY))
            drawCircle(PureWhite.copy(alpha = fadeAlpha), radius = w * 0.045f, center = Offset(visorX + dir * w * 0.06f, visorY - w * 0.03f))
        }

        else -> {
            // Badan Titan Berperisai + Mahkota / Tanduk diraja (Eternal Monarch & lain-lain)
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
            // Mahkota / Tanduk emas di puncak kepala
            val crown = Path().apply {
                moveTo(drawX + w * 0.18f, drawY + drawH * 0.18f)
                lineTo(drawX + w * 0.26f, drawY - drawH * 0.08f)
                lineTo(cx, drawY + drawH * 0.08f)
                lineTo(drawX + w * 0.74f, drawY - drawH * 0.08f)
                lineTo(drawX + w * 0.82f, drawY + drawH * 0.18f)
                close()
            }
            drawPath(crown, accent)
            // Teras dada tenaga
            drawCircle(accent.copy(alpha = 0.85f), radius = w * 0.12f, center = Offset(cx, drawY + drawH * 0.62f))
            // Mata garang menghadap Mario
            val eyeBaseX = cx + dir * w * 0.14f
            val eyeY = drawY + drawH * 0.38f
            val eyeGlow = if (boss.enraged) Color(0xFFFF1744) else Color(0xFFFFEB3B)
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
    }

    // Isyarat amaran serbuan di atas kepala bos
    if (boss.action == BossActionState.WINDUP_CHARGE) {
        drawCircle(Color(0xFFFF1744), radius = s * 0.22f, center = Offset(cx, drawY - s * 0.45f))
        drawCircle(PureWhite, radius = s * 0.09f, center = Offset(cx, drawY - s * 0.45f))
    }
}
