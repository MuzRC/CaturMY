package com.muzrc.caturmy.fighting

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.bot.BotDifficulty
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.DeepSurface
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin
import kotlin.random.Random

private val P1Cyan = Color(0xFF00E5FF)
private val P2Red = Color(0xFFFF3D57)
private val SpecialGold = Color(0xFFFFD54F)

@Composable
fun StickmanGameScreen(
    uiState: StickmanUiState,
    viewModel: StickmanViewModel
) {
    var showNameDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        var lastNanos = 0L
        while (true) {
            withFrameNanos { frameNanos ->
                if (lastNanos != 0L) {
                    val dt = (frameNanos - lastNanos) / 1_000_000_000f
                    viewModel.stepFrame(dt)
                }
                lastNanos = frameNanos
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose { viewModel.clearAllInputs() }
    }

    val p2DisplayName = if (uiState.vsBot) "Bot (${uiState.botDifficulty.labelBm})" else uiState.p2Name

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        val isWide = maxWidth >= 600.dp

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            StickmanHudBar(
                uiState = uiState,
                p2DisplayName = p2DisplayName,
                onEditNames = { showNameDialog = true },
                onSettings = { showSettingsDialog = true },
                onNewMatch = { viewModel.startNewMatch() }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .border(2.dp, BorderGray, RoundedCornerShape(12.dp))
            ) {
                StickmanArenaCanvas(
                    uiState = uiState,
                    modifier = Modifier.fillMaxSize()
                )

                uiState.bannerText?.let { banner ->
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(Color(0xCC000000), RoundedCornerShape(12.dp))
                            .border(1.5.dp, SpecialGold, RoundedCornerShape(12.dp))
                            .padding(horizontal = 20.dp, vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = banner,
                            color = SpecialGold,
                            fontSize = if (isWide) 22.sp else 16.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        if (uiState.isMatchOver) {
                            Button(
                                onClick = { viewModel.startNewMatch() },
                                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
                            ) {
                                Text("Lawan Semula", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            if (uiState.vsBot) {
                SinglePlayerControls(
                    specialReady = uiState.p1.energy >= 100f,
                    isWide = isWide,
                    onInput = { viewModel.setP1Input(it) }
                )
            } else {
                TwoPlayerControls(
                    p1SpecialReady = uiState.p1.energy >= 100f,
                    p2SpecialReady = uiState.p2.energy >= 100f,
                    isWide = isWide,
                    onP1Input = { viewModel.setP1Input(it) },
                    onP2Input = { viewModel.setP2Input(it) }
                )
            }
        }
    }

    if (showNameDialog) {
        StickmanNamesDialog(
            p1Name = uiState.p1Name,
            p2Name = uiState.p2Name,
            onDismiss = { showNameDialog = false },
            onSave = { n1, n2 ->
                viewModel.saveNames(n1, n2)
                showNameDialog = false
            }
        )
    }

    if (showSettingsDialog) {
        StickmanSettingsDialog(
            vsBot = uiState.vsBot,
            botDifficulty = uiState.botDifficulty,
            arenaTheme = uiState.arenaTheme,
            onDismiss = { showSettingsDialog = false },
            onUpdate = { vsBot, diff, arena ->
                viewModel.updateOptions(vsBot, diff, arena)
            }
        )
    }
}

@Composable
private fun StickmanHudBar(
    uiState: StickmanUiState,
    p2DisplayName: String,
    onEditNames: () -> Unit,
    onSettings: () -> Unit,
    onNewMatch: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSurface, RoundedCornerShape(10.dp))
            .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FighterHudColumn(
            name = uiState.p1Name,
            hp = uiState.p1.hp,
            energy = uiState.p1.energy,
            roundsWon = uiState.p1RoundsWon,
            color = P1Cyan,
            isBot = false,
            alignRight = false,
            modifier = Modifier.weight(1f),
            onClickName = onEditNames
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = "R${uiState.roundNumber}",
                color = SpecialGold,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(DeepSurface, RoundedCornerShape(6.dp))
                        .border(1.dp, BorderGray, RoundedCornerShape(6.dp))
                        .clickable { onSettings() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Settings, contentDescription = "Tetapan", tint = PureWhite, modifier = Modifier.size(15.dp))
                }
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(PureWhite, RoundedCornerShape(6.dp))
                        .clickable { onNewMatch() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Baru", tint = PureBlack, modifier = Modifier.size(15.dp))
                }
            }
        }

        FighterHudColumn(
            name = p2DisplayName,
            hp = uiState.p2.hp,
            energy = uiState.p2.energy,
            roundsWon = uiState.p2RoundsWon,
            color = P2Red,
            isBot = uiState.vsBot,
            alignRight = true,
            modifier = Modifier.weight(1f),
            onClickName = if (uiState.vsBot) onSettings else onEditNames
        )
    }
}

@Composable
private fun FighterHudColumn(
    name: String,
    hp: Int,
    energy: Float,
    roundsWon: Int,
    color: Color,
    isBot: Boolean,
    alignRight: Boolean,
    modifier: Modifier = Modifier,
    onClickName: () -> Unit
) {
    val hpFrac = (hp / 100f).coerceIn(0f, 1f)
    val enFrac = (energy / 100f).coerceIn(0f, 1f)
    val readySpecial = energy >= 100f

    Column(
        modifier = modifier,
        horizontalAlignment = if (alignRight) Alignment.End else Alignment.Start,
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.clickable { onClickName() }
        ) {
            if (!alignRight) RoundDots(roundsWon = roundsWon, color = color)
            if (isBot) {
                Icon(Icons.Default.SmartToy, contentDescription = "Bot", tint = SpecialGold, modifier = Modifier.size(14.dp))
            }
            Text(
                text = name,
                color = PureWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!isBot) {
                Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MutedText, modifier = Modifier.size(11.dp))
            }
            if (alignRight) RoundDots(roundsWon = roundsWon, color = color)
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(11.dp)
                .background(DeepSurface, RoundedCornerShape(4.dp))
                .border(1.dp, BorderGray, RoundedCornerShape(4.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(hpFrac)
                    .align(if (alignRight) Alignment.CenterEnd else Alignment.CenterStart)
                    .background(if (hp > 25) color else Color(0xFFFF9100), RoundedCornerShape(4.dp))
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .background(DeepSurface, RoundedCornerShape(3.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(enFrac)
                    .align(if (alignRight) Alignment.CenterEnd else Alignment.CenterStart)
                    .background(if (readySpecial) SpecialGold else Color(0xFF90CAF9), RoundedCornerShape(3.dp))
            )
        }
    }
}

@Composable
private fun RoundDots(roundsWon: Int, color: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
        repeat(2) { idx ->
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(if (idx < roundsWon) SpecialGold else DeepSurface, CircleShape)
                    .border(1.dp, color, CircleShape)
            )
        }
    }
}

@Composable
private fun StickmanArenaCanvas(
    uiState: StickmanUiState,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val sx = size.width / StickmanViewModel.WORLD_W
        val floorPx = size.height * 0.84f

        // Skala SERAGAM berkadaran untuk watak — tidak lonjong di telefon potret & gagah besar di tab!
        val fighterHeightPx = minOf(size.height * 0.45f, size.width * 0.43f)
        val unitY = fighterHeightPx / StickmanViewModel.FIGHTER_HEIGHT

        val shakeX = if (uiState.screenShake > 0.2f) (Random.nextFloat() * 2f - 1f) * uiState.screenShake * unitY else 0f
        val shakeY = if (uiState.screenShake > 0.2f) (Random.nextFloat() * 2f - 1f) * uiState.screenShake * unitY else 0f

        withTransform({ translate(left = shakeX, top = shakeY) }) {
            // 1. Latar Arena Berwarna Terperinci
            drawArenaBackground(uiState.arenaTheme, floorPx)

            // 2. Bayang lembut atas lantai
            drawFighterShadow(uiState.p1, sx, floorPx, fighterHeightPx)
            drawFighterShadow(uiState.p2, sx, floorPx, fighterHeightPx)

            // 3. Lukis Pejuang Bersendi Realistik (Gaya Shadow Fight)
            drawMartialFighter(uiState.p1, sx, unitY, floorPx, fighterHeightPx, uiState.timeSec)
            drawMartialFighter(uiState.p2, sx, unitY, floorPx, fighterHeightPx, uiState.timeSec)

            // 4. Bebola Tenaga Kuasa Khas
            uiState.orbs.forEach { orb ->
                val ox = orb.x * sx
                val oy = floorPx - orb.y * unitY
                val orbR = fighterHeightPx * 0.11f
                drawCircle(orb.color.copy(alpha = 0.24f), radius = orbR * 2.1f, center = Offset(ox, oy))
                drawCircle(orb.color.copy(alpha = 0.62f), radius = orbR * 1.32f, center = Offset(ox, oy))
                drawCircle(PureWhite, radius = orbR * 0.68f, center = Offset(ox, oy))
            }

            // 5. Zarah Percikan & Debu Lantai
            uiState.sparks.forEach { sp ->
                val alpha = (sp.life / sp.maxLife).coerceIn(0f, 1f)
                val px = sp.x * sx
                val py = floorPx - sp.y * unitY
                val r = (sp.radius * unitY).coerceAtLeast(2f)
                drawCircle(
                    color = sp.color.copy(alpha = if (sp.isDust) alpha * 0.45f else alpha),
                    radius = if (sp.isDust) r * (1.4f - alpha * 0.4f) else r,
                    center = Offset(px, py)
                )
            }
        }
    }
}

private fun DrawScope.drawArenaBackground(theme: ArenaTheme, floorY: Float) {
    when (theme) {
        ArenaTheme.DOJO -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A0933), Color(0xFF5A189A), Color(0xFFE85D04), Color(0xFFFFBA08))
                ),
                size = Size(size.width, floorY)
            )
            // Matahari senja besar + halo lembut
            val sunCenter = Offset(size.width * 0.50f, floorY * 0.54f)
            val sunR = minOf(size.width, floorY) * 0.25f
            drawCircle(Color(0x28FFE082), radius = sunR * 1.65f, center = sunCenter)
            drawCircle(Color(0x55FFD54F), radius = sunR * 1.22f, center = sunCenter)
            drawCircle(Color(0xFFFFF3C4), radius = sunR, center = sunCenter)

            // Lapisan gunung jauh
            val farHills = Path().apply {
                moveTo(0f, floorY)
                lineTo(size.width * 0.16f, floorY * 0.68f)
                lineTo(size.width * 0.34f, floorY * 0.80f)
                lineTo(size.width * 0.62f, floorY * 0.64f)
                lineTo(size.width * 0.84f, floorY * 0.78f)
                lineTo(size.width, floorY * 0.68f)
                lineTo(size.width, floorY)
                close()
            }
            drawPath(farHills, Color(0xFF3C1642))

            // Siluet bumbung Pagoda di sebelah kanan belakang
            val px = size.width * 0.82f
            val pw = size.width * 0.14f
            drawRect(Color(0xFF210B2C), Offset(px - pw * 0.35f, floorY * 0.64f), Size(pw * 0.7f, floorY * 0.36f))
            val roof1 = Path().apply {
                moveTo(px - pw * 0.65f, floorY * 0.66f)
                lineTo(px, floorY * 0.56f)
                lineTo(px + pw * 0.65f, floorY * 0.66f)
                close()
            }
            drawPath(roof1, Color(0xFF170720))

            // Siluet buluh kiri
            for (i in 0..2) {
                val bx = size.width * (0.06f + i * 0.045f)
                drawLine(Color(0xAA170720), Offset(bx, floorY), Offset(bx - 12f, floorY * 0.18f), strokeWidth = 5f)
            }

            // Kabus senja nipis di ufuk
            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0x44FFBA08))),
                topLeft = Offset(0f, floorY * 0.78f),
                size = Size(size.width, floorY * 0.22f)
            )

            // Lantai kayu dojo dengan garisan papan perspektif
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF5C3416), Color(0xFF261206))),
                topLeft = Offset(0f, floorY),
                size = Size(size.width, size.height - floorY)
            )
            drawLine(Color(0xFFFFD166), Offset(0f, floorY), Offset(size.width, floorY), strokeWidth = 4f)
            for (i in 1..8) {
                val tx = size.width * (i / 9f)
                val bx = size.width * 0.5f + (tx - size.width * 0.5f) * 1.45f
                drawLine(Color(0x33000000), Offset(tx, floorY), Offset(bx, size.height), strokeWidth = 2f)
            }
        }

        ArenaTheme.CYBER -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF05081A), Color(0xFF101642), Color(0xFF2B0A4E))
                ),
                size = Size(size.width, floorY)
            )
            // Bulan neon belakang
            drawCircle(
                Color(0x33FF00AA),
                radius = minOf(size.width, floorY) * 0.26f,
                center = Offset(size.width * 0.5f, floorY * 0.45f)
            )
            // Siluet bandar + tingkap neon
            val heights = listOf(0.42f, 0.62f, 0.36f, 0.70f, 0.50f, 0.66f, 0.44f, 0.58f, 0.46f, 0.64f)
            val bw = size.width / heights.size
            heights.forEachIndexed { idx, h ->
                val top = floorY * (1f - h * 0.58f)
                val left = idx * bw + 3f
                val w = bw - 6f
                drawRect(Color(0xFF0D1230), Offset(left, top), Size(w, floorY - top))
                drawLine(Color(0x8800E5FF), Offset(left, top), Offset(left + w, top), strokeWidth = 2.5f)
                var wy = top + 14f
                while (wy < floorY - 14f) {
                    drawLine(
                        color = if ((idx + wy.toInt()) % 2 == 0) Color(0x4400E5FF) else Color(0x44FF2E93),
                        start = Offset(left + 5f, wy),
                        end = Offset(left + w - 5f, wy),
                        strokeWidth = 3f
                    )
                    wy += 16f
                }
            }
            // Lantai grid neon perspektif
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1D0738), Color(0xFF070210))),
                topLeft = Offset(0f, floorY),
                size = Size(size.width, size.height - floorY)
            )
            drawLine(Color(0xFF00E5FF), Offset(0f, floorY), Offset(size.width, floorY), strokeWidth = 4f)
            for (i in 1..9) {
                val tx = size.width * (i / 10f)
                val bx = size.width * 0.5f + (tx - size.width * 0.5f) * 1.6f
                drawLine(Color(0x55FF00AA), Offset(tx, floorY), Offset(bx, size.height), strokeWidth = 2f)
            }
        }

        ArenaTheme.MOUNTAIN -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF0D47A1), Color(0xFF2196F3), Color(0xFF90CAF9))
                ),
                size = Size(size.width, floorY)
            )
            // Awan berlapis
            drawCircle(Color(0xCCFFFFFF), radius = size.width * 0.06f, center = Offset(size.width * 0.20f, floorY * 0.25f))
            drawCircle(Color(0xDDFFFFFF), radius = size.width * 0.08f, center = Offset(size.width * 0.26f, floorY * 0.23f))
            drawCircle(Color(0xCCFFFFFF), radius = size.width * 0.06f, center = Offset(size.width * 0.74f, floorY * 0.22f))
            drawCircle(Color(0xDDFFFFFF), radius = size.width * 0.075f, center = Offset(size.width * 0.80f, floorY * 0.20f))

            // Gunung puncak bersalji
            val peak1 = Offset(size.width * 0.28f, floorY * 0.30f)
            val m1 = Path().apply {
                moveTo(-size.width * 0.05f, floorY)
                lineTo(peak1.x, peak1.y)
                lineTo(size.width * 0.58f, floorY)
                close()
            }
            val snow1 = Path().apply {
                moveTo(peak1.x, peak1.y)
                lineTo(peak1.x - size.width * 0.09f, floorY * 0.48f)
                lineTo(peak1.x, floorY * 0.44f)
                lineTo(peak1.x + size.width * 0.09f, floorY * 0.48f)
                close()
            }
            val peak2 = Offset(size.width * 0.74f, floorY * 0.24f)
            val m2 = Path().apply {
                moveTo(size.width * 0.40f, floorY)
                lineTo(peak2.x, peak2.y)
                lineTo(size.width * 1.05f, floorY)
                close()
            }
            val snow2 = Path().apply {
                moveTo(peak2.x, peak2.y)
                lineTo(peak2.x - size.width * 0.10f, floorY * 0.44f)
                lineTo(peak2.x, floorY * 0.40f)
                lineTo(peak2.x + size.width * 0.10f, floorY * 0.44f)
                close()
            }
            drawPath(m1, Color(0xFF455A64))
            drawPath(snow1, Color(0xFFE3F2FD))
            drawPath(m2, Color(0xFF37474F))
            drawPath(snow2, Color(0xFFFFFFFF))

            // Lantai tebing rumput & batu
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF2E7D32), Color(0xFF1B5E20))),
                topLeft = Offset(0f, floorY),
                size = Size(size.width, size.height - floorY)
            )
            drawLine(Color(0xFFA5D6A7), Offset(0f, floorY), Offset(size.width, floorY), strokeWidth = 4f)
        }
    }
}

private fun DrawScope.drawFighterShadow(f: FighterState, sx: Float, floorPx: Float, fighterH: Float) {
    val scale = (1f - (f.y / 340f)).coerceIn(0.40f, 1f)
    val shadowW = fighterH * 0.46f * scale
    val shadowH = fighterH * 0.075f * scale
    val cx = f.x * sx
    drawOval(
        color = Color(0x66000000),
        topLeft = Offset(cx - shadowW / 2f, floorPx - shadowH / 2f),
        size = Size(shadowW, shadowH)
    )
}

/**
 * Lukis watak pahlawan siluet seni bela diri bersendi penuh (bahu, siku, lengan, penumbuk,
 * badan berotot tirus, paha, lutut, betis, tapak kaki, mata bercahaya & headband berkibar).
 */
private fun DrawScope.drawMartialFighter(
    f: FighterState,
    sx: Float,
    unitY: Float,
    floorPx: Float,
    H: Float,
    timeSec: Float
) {
    val dir = f.facing.toFloat()
    val pose = f.pose

    val baseX = f.x * sx
    val baseY = floorPx - f.y * unitY

    // Nisbah anatomi realistik berdasarkan tinggi badan seragam H
    val thighLen = H * 0.245f
    val shinLen = H * 0.235f
    val torsoLen = H * 0.305f
    val upperArmLen = H * 0.175f
    val forearmLen = H * 0.175f
    val headR = H * 0.088f

    // Warna siluet gelap berbingkai cahaya warna pejuang (gaya Shadow Fight moden!)
    val accent = if (f.hurtFlash > 0f) PureWhite else f.color
    val bodyDark = if (f.hurtFlash > 0f) Color(0xFFE0F7FA) else Color(0xFF141824)
    val backDark = if (f.hurtFlash > 0f) Color(0xFFB2EBF2) else Color(0xFF0C0F18)
    val rimColor = accent.copy(alpha = 0.92f)

    // Aura emas menyala bila Bar Kuasa Khas penuh (100%)
    if (f.energy >= 100f && f.action != FighterAction.KO) {
        val pulse = 1f + sin(timeSec * 8f) * 0.08f
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(SpecialGold.copy(alpha = 0.34f), Color.Transparent),
                center = Offset(baseX, baseY - H * 0.50f),
                radius = H * 0.52f * pulse
            ),
            radius = H * 0.52f * pulse,
            center = Offset(baseX, baseY - H * 0.50f)
        )
    }

    fun jointFrom(origin: Offset, length: Float, degFromDown: Float): Offset {
        val rad = degFromDown * (PI / 180.0)
        return Offset(
            origin.x + (sin(rad) * length * dir).toFloat(),
            origin.y + (cos(rad) * length).toFloat()
        )
    }

    // Kedudukan pinggul (berdasarkan tinggi kaki & kuda-kuda)
    val hipY = baseY - (thighLen + shinLen) * (1f - pose.hipDrop).coerceIn(0.45f, 1.0f)
    val hip = Offset(baseX, hipY)

    // Bahu & kepala berdasarkan sudut condong badan
    val leanRad = pose.torsoLean * (PI / 180.0)
    val shoulder = Offset(
        hip.x + (sin(leanRad) * torsoLen * dir).toFloat(),
        hip.y - (cos(leanRad) * torsoLen).toFloat()
    )
    val neck = Offset(
        shoulder.x + (sin(leanRad) * headR * 0.45f * dir).toFloat(),
        shoulder.y - (cos(leanRad) * headR * 0.45f).toFloat()
    )
    val headRad = (pose.torsoLean + pose.headTilt) * (PI / 180.0)
    val headCenter = Offset(
        neck.x + (sin(headRad) * headR * 1.05f * dir).toFloat(),
        neck.y - (cos(headRad) * headR * 1.05f).toFloat()
    )

    // Sendi Kaki Belakang & Kaki Depan
    val backKnee = jointFrom(hip, thighLen, pose.backThigh)
    val backFoot = jointFrom(backKnee, shinLen, pose.backShin)
    val frontKnee = jointFrom(hip, thighLen, pose.frontThigh)
    val frontFoot = jointFrom(frontKnee, shinLen, pose.frontShin)

    // Sendi Tangan Belakang & Tangan Depan
    val backElbow = jointFrom(shoulder, upperArmLen, pose.backUpperArm)
    val backHand = jointFrom(backElbow, forearmLen, pose.backForearm)
    val frontElbow = jointFrom(shoulder, upperArmLen, pose.frontUpperArm)
    val frontHand = jointFrom(frontElbow, forearmLen, pose.frontForearm)

    // 1. Lapisan belakang: tangan belakang & kaki belakang (tona sedikit gelap untuk kedalaman 3D)
    drawTaperedSegment(shoulder, backElbow, H * 0.044f, H * 0.036f, backDark, rimColor.copy(alpha = 0.55f))
    drawTaperedSegment(backElbow, backHand, H * 0.036f, H * 0.028f, backDark, rimColor.copy(alpha = 0.55f))
    drawCircle(accent.copy(alpha = 0.7f), radius = H * 0.030f, center = backHand)

    drawTaperedSegment(hip, backKnee, H * 0.058f, H * 0.044f, backDark, rimColor.copy(alpha = 0.55f))
    drawTaperedSegment(backKnee, backFoot, H * 0.043f, H * 0.030f, backDark, rimColor.copy(alpha = 0.55f))

    // 2. Badan pahlawan berotot tirus (dada bidang -> pinggang kemas)
    drawTaperedSegment(shoulder, hip, H * 0.072f, H * 0.050f, bodyDark, rimColor)

    // Tali pinggang seni bela diri + hujung berkibar
    val beltWave = sin(timeSec * 9f + f.id) * H * 0.03f
    drawLine(
        color = accent,
        start = Offset(hip.x - dir * H * 0.055f, hip.y - H * 0.02f),
        end = Offset(hip.x + dir * H * 0.055f, hip.y - H * 0.02f),
        strokeWidth = (H * 0.030f).coerceAtLeast(3f),
        cap = StrokeCap.Round
    )
    drawLine(
        color = accent,
        start = Offset(hip.x - dir * H * 0.04f, hip.y - H * 0.01f),
        end = Offset(hip.x - dir * H * 0.13f, hip.y + H * 0.09f + beltWave),
        strokeWidth = (H * 0.022f).coerceAtLeast(2.2f),
        cap = StrokeCap.Round
    )

    // 3. Kaki depan
    drawTaperedSegment(hip, frontKnee, H * 0.060f, H * 0.045f, bodyDark, rimColor)
    drawTaperedSegment(frontKnee, frontFoot, H * 0.044f, H * 0.031f, bodyDark, rimColor)
    // Balutan buku lali bercahaya
    drawCircle(accent, radius = H * 0.028f, center = frontFoot)

    // 4. Kepala + Headband berkibar (2 segmen beralun) + Mata Bercahaya Tajam
    drawCircle(bodyDark, radius = headR, center = headCenter)
    drawCircle(rimColor, radius = headR, center = headCenter, style = Stroke(width = (H * 0.016f).coerceAtLeast(2f)))

    // Headband di dahi
    val bandY = headCenter.y - headR * 0.25f
    drawLine(
        color = accent,
        start = Offset(headCenter.x - headR * 0.92f, bandY),
        end = Offset(headCenter.x + headR * 0.92f, bandY),
        strokeWidth = (headR * 0.34f).coerceAtLeast(3f),
        cap = StrokeCap.Round
    )
    // Ekor headband berkibar dinamik
    val wave1 = sin(timeSec * 12f + f.id) * headR * 0.45f
    val wave2 = cos(timeSec * 11f + f.id) * headR * 0.60f
    val tailStart = Offset(headCenter.x - dir * headR * 0.88f, bandY)
    val tailMid = Offset(tailStart.x - dir * headR * 1.15f, tailStart.y + headR * 0.25f + wave1)
    val tailEnd = Offset(tailMid.x - dir * headR * 1.10f, tailMid.y + headR * 0.35f + wave2)
    drawLine(accent, tailStart, tailMid, strokeWidth = (headR * 0.24f).coerceAtLeast(2.5f), cap = StrokeCap.Round)
    drawLine(accent.copy(alpha = 0.8f), tailMid, tailEnd, strokeWidth = (headR * 0.16f).coerceAtLeast(2f), cap = StrokeCap.Round)

    // Mata bercahaya tajam menghadap lawan
    if (f.action != FighterAction.KO) {
        val eyeCenter = Offset(headCenter.x + dir * headR * 0.44f, headCenter.y - headR * 0.04f)
        drawLine(
            color = SpecialGold,
            start = Offset(eyeCenter.x - dir * headR * 0.22f, eyeCenter.y - headR * 0.08f),
            end = Offset(eyeCenter.x + dir * headR * 0.24f, eyeCenter.y + headR * 0.05f),
            strokeWidth = (headR * 0.20f).coerceAtLeast(2f),
            cap = StrokeCap.Round
        )
    }

    // 5. Tangan depan + Sarung Tangan / Penumbuk Bercahaya
    drawTaperedSegment(shoulder, frontElbow, H * 0.046f, H * 0.038f, bodyDark, rimColor)
    drawTaperedSegment(frontElbow, frontHand, H * 0.038f, H * 0.030f, bodyDark, rimColor)
    drawCircle(accent, radius = H * 0.036f, center = frontHand)
    drawCircle(PureWhite.copy(alpha = 0.65f), radius = H * 0.016f, center = frontHand)

    // 6. Efek Libasan Cahaya (Motion Slash Arc) semasa Tumbuk / Tendang
    if (f.slashAlpha > 0.05f) {
        val a = f.slashAlpha.coerceIn(0f, 1f)
        if (f.slashIsKick) {
            val slashPath = Path().apply {
                moveTo(hip.x + dir * H * 0.12f, hip.y + H * 0.18f)
                quadraticTo(
                    frontFoot.x + dir * H * 0.14f,
                    frontFoot.y + H * 0.05f,
                    frontFoot.x - dir * H * 0.04f,
                    frontFoot.y - H * 0.16f
                )
            }
            drawPath(
                slashPath,
                color = accent.copy(alpha = a * 0.72f),
                style = Stroke(width = (H * 0.055f).coerceAtLeast(4f), cap = StrokeCap.Round)
            )
            drawPath(
                slashPath,
                color = PureWhite.copy(alpha = a * 0.85f),
                style = Stroke(width = (H * 0.020f).coerceAtLeast(2f), cap = StrokeCap.Round)
            )
        } else {
            val punchTrailStart = Offset(frontHand.x - dir * H * 0.24f, frontHand.y)
            drawLine(
                color = accent.copy(alpha = a * 0.70f),
                start = punchTrailStart,
                end = frontHand,
                strokeWidth = (H * 0.050f).coerceAtLeast(4f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = PureWhite.copy(alpha = a * 0.85f),
                start = punchTrailStart,
                end = frontHand,
                strokeWidth = (H * 0.018f).coerceAtLeast(2f),
                cap = StrokeCap.Round
            )
        }
    }

    // 7. Efek Perisai Tenaga Melengkung semasa Tepis (Block)
    if (f.action == FighterAction.BLOCK) {
        val shieldX = shoulder.x + dir * H * 0.24f
        val shieldTop = headCenter.y - headR * 0.6f
        val shieldBottom = baseY - H * 0.08f
        val shieldPath = Path().apply {
            moveTo(shieldX - dir * H * 0.05f, shieldTop)
            quadraticTo(
                shieldX + dir * H * 0.10f,
                (shieldTop + shieldBottom) / 2f,
                shieldX - dir * H * 0.05f,
                shieldBottom
            )
        }
        drawPath(
            shieldPath,
            color = accent.copy(alpha = 0.45f),
            style = Stroke(width = (H * 0.055f).coerceAtLeast(6f), cap = StrokeCap.Round)
        )
        drawPath(
            shieldPath,
            color = PureWhite.copy(alpha = 0.90f),
            style = Stroke(width = (H * 0.018f).coerceAtLeast(2.5f), cap = StrokeCap.Round)
        )
    }
}

/**
 * Lukis segmen anggota badan berotot tirus (dari radius startR ke endR) siap garisan tepi bercahaya.
 */
private fun DrawScope.drawTaperedSegment(
    a: Offset,
    b: Offset,
    startR: Float,
    endR: Float,
    fillColor: Color,
    rimColor: Color
) {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(0.01f)
    val nx = -dy / dist
    val ny = dx / dist

    val p1 = Offset(a.x + nx * startR, a.y + ny * startR)
    val p2 = Offset(b.x + nx * endR, b.y + ny * endR)
    val p3 = Offset(b.x - nx * endR, b.y - ny * endR)
    val p4 = Offset(a.x - nx * startR, a.y - ny * startR)

    val poly = Path().apply {
        moveTo(p1.x, p1.y)
        lineTo(p2.x, p2.y)
        lineTo(p3.x, p3.y)
        lineTo(p4.x, p4.y)
        close()
    }

    drawPath(poly, fillColor)
    drawCircle(fillColor, radius = startR, center = a)
    drawCircle(fillColor, radius = endR, center = b)

    val rimW = (startR * 0.28f).coerceAtLeast(1.8f)
    drawLine(rimColor, p1, p2, strokeWidth = rimW, cap = StrokeCap.Round)
    drawLine(rimColor.copy(alpha = 0.45f), p4, p3, strokeWidth = rimW * 0.7f, cap = StrokeCap.Round)
}

@Composable
private fun SinglePlayerControls(
    specialReady: Boolean,
    isWide: Boolean,
    onInput: ((FighterInput) -> FighterInput) -> Unit
) {
    val btnH = if (isWide) 48.dp else 44.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSurface, RoundedCornerShape(12.dp))
            .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Kiri: Pad Arah 2 Baris Kemas (Atas: Lompat, Bawah: Kiri & Kanan)
        Column(
            modifier = Modifier.weight(0.95f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HoldActionButton(
                icon = Icons.Default.ArrowUpward,
                label = "Lompat",
                accent = P1Cyan,
                height = btnH,
                modifier = Modifier.fillMaxWidth(),
                onHold = { pressed -> onInput { it.copy(jump = pressed) } }
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HoldActionButton(
                    icon = Icons.Default.ArrowBack,
                    label = null,
                    accent = PureWhite,
                    height = btnH,
                    modifier = Modifier.weight(1f),
                    onHold = { pressed -> onInput { it.copy(left = pressed) } }
                )
                HoldActionButton(
                    icon = Icons.Default.ArrowForward,
                    label = null,
                    accent = PureWhite,
                    height = btnH,
                    modifier = Modifier.weight(1f),
                    onHold = { pressed -> onInput { it.copy(right = pressed) } }
                )
            }
        }

        // Kanan: Pad Aksi 2x2 Kemas (Tiada butang terpotong!)
        Column(
            modifier = Modifier.weight(1.15f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HoldActionButton(
                    icon = Icons.Default.Shield,
                    label = "Tepis",
                    accent = Color(0xFFB0BEC5),
                    height = btnH,
                    modifier = Modifier.weight(1f),
                    onHold = { pressed -> onInput { it.copy(block = pressed) } }
                )
                HoldActionButton(
                    icon = Icons.Default.Bolt,
                    label = "Kuasa",
                    accent = if (specialReady) SpecialGold else BorderGray,
                    filled = specialReady,
                    height = btnH,
                    modifier = Modifier.weight(1f),
                    onHold = { pressed -> onInput { it.copy(special = pressed) } }
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                HoldActionButton(
                    icon = null,
                    label = "Tumbuk",
                    accent = P1Cyan,
                    height = btnH,
                    modifier = Modifier.weight(1f),
                    onHold = { pressed -> onInput { it.copy(punch = pressed) } }
                )
                HoldActionButton(
                    icon = null,
                    label = "Tendang",
                    accent = Color(0xFFFF7043),
                    height = btnH,
                    modifier = Modifier.weight(1f),
                    onHold = { pressed -> onInput { it.copy(kick = pressed) } }
                )
            }
        }
    }
}

@Composable
private fun TwoPlayerControls(
    p1SpecialReady: Boolean,
    p2SpecialReady: Boolean,
    isWide: Boolean,
    onP1Input: ((FighterInput) -> FighterInput) -> Unit,
    onP2Input: ((FighterInput) -> FighterInput) -> Unit
) {
    val btnH = if (isWide) 46.dp else 40.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSurface, RoundedCornerShape(12.dp))
            .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        CompactFighterPad(
            accent = P1Cyan,
            specialReady = p1SpecialReady,
            btnHeight = btnH,
            modifier = Modifier.weight(1f),
            onInput = onP1Input
        )

        Box(
            modifier = Modifier
                .width(1.dp)
                .height(btnH * 2)
                .background(BorderGray)
        )

        CompactFighterPad(
            accent = P2Red,
            specialReady = p2SpecialReady,
            btnHeight = btnH,
            modifier = Modifier.weight(1f),
            onInput = onP2Input
        )
    }
}

@Composable
private fun CompactFighterPad(
    accent: Color,
    specialReady: Boolean,
    btnHeight: Dp,
    modifier: Modifier = Modifier,
    onInput: ((FighterInput) -> FighterInput) -> Unit
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            HoldActionButton(
                icon = Icons.Default.ArrowBack,
                label = null,
                accent = PureWhite,
                height = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(left = p) } }
            )
            HoldActionButton(
                icon = Icons.Default.ArrowUpward,
                label = null,
                accent = accent,
                height = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(jump = p) } }
            )
            HoldActionButton(
                icon = Icons.Default.ArrowForward,
                label = null,
                accent = PureWhite,
                height = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(right = p) } }
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            HoldActionButton(
                icon = null,
                label = "T",
                accent = accent,
                height = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(punch = p) } }
            )
            HoldActionButton(
                icon = null,
                label = "K",
                accent = Color(0xFFFF7043),
                height = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(kick = p) } }
            )
            HoldActionButton(
                icon = Icons.Default.Shield,
                label = null,
                accent = Color(0xFFB0BEC5),
                height = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(block = p) } }
            )
            HoldActionButton(
                icon = Icons.Default.Bolt,
                label = null,
                accent = if (specialReady) SpecialGold else BorderGray,
                filled = specialReady,
                height = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(special = p) } }
            )
        }
    }
}

@Composable
private fun HoldActionButton(
    icon: ImageVector?,
    label: String?,
    accent: Color,
    height: Dp,
    filled: Boolean = false,
    modifier: Modifier = Modifier,
    onHold: (Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val active = pressed || filled
    val bg = if (active) accent else DeepSurface
    val contentTint = if (active) PureBlack else PureWhite
    val iconTint = if (active) PureBlack else accent

    Box(
        modifier = modifier
            .height(height)
            .background(bg, RoundedCornerShape(10.dp))
            .border(1.5.dp, accent, RoundedCornerShape(10.dp))
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        pressed = true
                        onHold(true)
                        try {
                            tryAwaitRelease()
                        } finally {
                            pressed = false
                            onHold(false)
                        }
                    }
                )
            }
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label ?: "Aksi",
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            if (label != null) {
                Text(
                    text = label,
                    color = contentTint,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 12.sp,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@Composable
private fun StickmanNamesDialog(
    p1Name: String,
    p2Name: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var n1 by remember { mutableStateOf(p1Name) }
    var n2 by remember { mutableStateOf(p2Name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Nama Pejuang (Laga Lidi)", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = n1,
                    onValueChange = { n1 = it },
                    label = { Text("Pemain 1 (Biru)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = n2,
                    onValueChange = { n2 = it },
                    label = { Text("Pemain 2 (Merah)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(n1, n2) },
                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
            ) {
                Text("Simpan", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MutedText)
            }
        }
    )
}

@Composable
private fun StickmanSettingsDialog(
    vsBot: Boolean,
    botDifficulty: BotDifficulty,
    arenaTheme: ArenaTheme,
    onDismiss: () -> Unit,
    onUpdate: (Boolean, BotDifficulty, ArenaTheme) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Tetapan Laga Lidi", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.SmartToy, contentDescription = null, tint = SpecialGold, modifier = Modifier.size(18.dp))
                        Text("Lawan Bot (Offline)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Switch(
                        checked = vsBot,
                        onCheckedChange = { onUpdate(it, botDifficulty, arenaTheme) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureBlack,
                            checkedTrackColor = PureWhite,
                            uncheckedThumbColor = MutedText,
                            uncheckedTrackColor = DeepSurface
                        )
                    )
                }

                if (vsBot) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BotDifficulty.entries.forEach { diff ->
                            val selected = botDifficulty == diff
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selected) PureWhite else DeepSurface, RoundedCornerShape(6.dp))
                                    .border(1.dp, BorderGray, RoundedCornerShape(6.dp))
                                    .clickable { onUpdate(vsBot, diff, arenaTheme) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = diff.labelBm,
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Mod 2P: Kiri untuk Pemain 1, Kanan untuk Pemain 2 (T = Tumbuk, K = Tendang).",
                        color = MutedText,
                        fontSize = 11.sp
                    )
                }

                HorizontalDivider(color = BorderGray)

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Pilih Latar Arena", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    ArenaTheme.entries.forEach { theme ->
                        val selected = arenaTheme == theme
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (selected) PureWhite else DeepSurface, RoundedCornerShape(8.dp))
                                .border(1.dp, BorderGray, RoundedCornerShape(8.dp))
                                .clickable { onUpdate(vsBot, botDifficulty, theme) }
                                .padding(horizontal = 12.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = theme.label,
                                color = if (selected) PureBlack else PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
            ) {
                Text("Tutup", fontWeight = FontWeight.Bold)
            }
        }
    )
}
