package com.muzrc.caturmy.fighting

import androidx.compose.foundation.BorderStroke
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

    // Gelung permainan 60fps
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
            // 1. HUD Atas: Bar Nyawa, Bar Kuasa Khas, Skor Pusingan & Butang Tetapan
            StickmanHudBar(
                uiState = uiState,
                p2DisplayName = p2DisplayName,
                onEditNames = { showNameDialog = true },
                onSettings = { showSettingsDialog = true },
                onNewMatch = { viewModel.startNewMatch() }
            )

            // 2. Arena Berwarna (ambil ruang paling besar supaya orang lidi besar & gagah di telefon/tab)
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

                // Banner Pusingan / K.O. / Juara di tengah arena
                uiState.bannerText?.let { banner ->
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .background(Color(0xBB000000), RoundedCornerShape(12.dp))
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

            // 3. Kawalan Sentuhan Multi-Touch (1P vs Bot atau 2P Kiri-Kanan)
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
        // P1 Status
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

        // Tengah: Pusingan + Ikon Tetapan & Baru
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

        // P2 / Bot Status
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
            if (!alignRight) {
                RoundDots(roundsWon = roundsWon, color = color)
            }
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
            if (alignRight) {
                RoundDots(roundsWon = roundsWon, color = color)
            }
        }

        // Bar Nyawa (HP)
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

        // Bar Kuasa Khas (0..100%)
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
        val sy = size.height / StickmanViewModel.WORLD_H
        val u = minOf(sx, sy) // Unit skala berkadaran untuk ketebalan garisan & saiz kepala

        val shakeX = if (uiState.screenShake > 0.2f) (Random.nextFloat() * 2f - 1f) * uiState.screenShake * u else 0f
        val shakeY = if (uiState.screenShake > 0.2f) (Random.nextFloat() * 2f - 1f) * uiState.screenShake * u else 0f

        withTransform({ translate(left = shakeX, top = shakeY) }) {
            // 1. Latar Arena Berwarna
            drawArenaBackground(uiState.arenaTheme, sx, sy)

            // 2. Bayang bawah kedua-dua pejuang di atas lantai
            val floorPx = StickmanViewModel.FLOOR_Y * sy
            drawFighterShadow(uiState.p1, sx, sy, floorPx)
            drawFighterShadow(uiState.p2, sx, sy, floorPx)

            // 3. Lukis Orang Lidi (tinggi dinamik ~41% arena, garisan tebal & tajam!)
            drawStickmanFighter(uiState.p1, sx, sy, u)
            drawStickmanFighter(uiState.p2, sx, sy, u)

            // 4. Bebola Tenaga Kuasa Khas (bercahaya + aura)
            uiState.orbs.forEach { orb ->
                val ox = orb.x * sx
                val oy = orb.y * sy
                val orbR = 26f * u
                drawCircle(orb.color.copy(alpha = 0.28f), radius = orbR * 1.9f, center = Offset(ox, oy))
                drawCircle(orb.color.copy(alpha = 0.65f), radius = orbR * 1.25f, center = Offset(ox, oy))
                drawCircle(PureWhite, radius = orbR * 0.65f, center = Offset(ox, oy))
            }

            // 5. Zarah Percikan Hentaman & Letupan
            uiState.sparks.forEach { sp ->
                val alpha = (sp.life / sp.maxLife).coerceIn(0f, 1f)
                drawCircle(
                    color = sp.color.copy(alpha = alpha),
                    radius = (sp.radius * u).coerceAtLeast(2f),
                    center = Offset(sp.x * sx, sp.y * sy)
                )
            }
        }
    }
}

private fun DrawScope.drawArenaBackground(theme: ArenaTheme, sx: Float, sy: Float) {
    val floorY = StickmanViewModel.FLOOR_Y * sy
    when (theme) {
        ArenaTheme.DOJO -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF2B1055), Color(0xFF7B2CBF), Color(0xFFFF6D00), Color(0xFFFFB703))
                ),
                size = Size(size.width, floorY)
            )
            // Matahari senja besar
            val sunCenter = Offset(size.width * 0.50f, floorY * 0.56f)
            val sunR = minOf(size.width, floorY) * 0.24f
            drawCircle(Color(0x44FFE082), radius = sunR * 1.35f, center = sunCenter)
            drawCircle(Color(0xFFFFE082), radius = sunR, center = sunCenter)

            // Siluet gunung & bumbung dojo
            val hills = Path().apply {
                moveTo(0f, floorY)
                lineTo(size.width * 0.18f, floorY * 0.72f)
                lineTo(size.width * 0.38f, floorY * 0.86f)
                lineTo(size.width * 0.64f, floorY * 0.68f)
                lineTo(size.width * 0.85f, floorY * 0.82f)
                lineTo(size.width, floorY * 0.74f)
                lineTo(size.width, floorY)
                close()
            }
            drawPath(hills, Color(0xFF2D142C))

            // Lantai kayu dojo
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF5D3A1A), Color(0xFF2B180A))),
                topLeft = Offset(0f, floorY),
                size = Size(size.width, size.height - floorY)
            )
            drawLine(Color(0xFFFFB703), Offset(0f, floorY), Offset(size.width, floorY), strokeWidth = 4f)
        }

        ArenaTheme.CYBER -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF070B24), Color(0xFF141B4D), Color(0xFF240046))
                ),
                size = Size(size.width, floorY)
            )
            // Siluet bangunan bandar neon
            val heights = listOf(0.45f, 0.62f, 0.38f, 0.70f, 0.52f, 0.65f, 0.42f, 0.58f, 0.48f, 0.66f)
            val bw = size.width / heights.size
            heights.forEachIndexed { idx, h ->
                val top = floorY * (1f - h * 0.55f)
                drawRect(
                    color = Color(0xFF101538),
                    topLeft = Offset(idx * bw + 4f, top),
                    size = Size(bw - 8f, floorY - top)
                )
                drawLine(
                    color = Color(0x5500E5FF),
                    start = Offset(idx * bw + 4f, top),
                    end = Offset((idx + 1) * bw - 4f, top),
                    strokeWidth = 2.5f
                )
            }
            // Lantai grid neon
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1A0933), Color(0xFF090414))),
                topLeft = Offset(0f, floorY),
                size = Size(size.width, size.height - floorY)
            )
            drawLine(Color(0xFF00E5FF), Offset(0f, floorY), Offset(size.width, floorY), strokeWidth = 4f)
            for (i in 1..9) {
                val gx = size.width * (i / 10f)
                drawLine(Color(0x44FF00AA), Offset(gx, floorY), Offset(gx, size.height), strokeWidth = 2f)
            }
        }

        ArenaTheme.MOUNTAIN -> {
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0xFF1565C0), Color(0xFF42A5F5), Color(0xFF90CAF9))
                ),
                size = Size(size.width, floorY)
            )
            // Awan putih lembut
            drawCircle(Color(0xCCFFFFFF), radius = 26f * sy, center = Offset(size.width * 0.22f, floorY * 0.26f))
            drawCircle(Color(0xCCFFFFFF), radius = 34f * sy, center = Offset(size.width * 0.26f, floorY * 0.24f))
            drawCircle(Color(0xCCFFFFFF), radius = 24f * sy, center = Offset(size.width * 0.76f, floorY * 0.22f))
            drawCircle(Color(0xCCFFFFFF), radius = 30f * sy, center = Offset(size.width * 0.80f, floorY * 0.21f))

            // Gunung belakang & salji puncak
            val m1 = Path().apply {
                moveTo(0f, floorY)
                lineTo(size.width * 0.28f, floorY * 0.34f)
                lineTo(size.width * 0.56f, floorY)
                close()
            }
            val m2 = Path().apply {
                moveTo(size.width * 0.42f, floorY)
                lineTo(size.width * 0.74f, floorY * 0.26f)
                lineTo(size.width, floorY)
                close()
            }
            drawPath(m1, Color(0xFF37474F))
            drawPath(m2, Color(0xFF263238))

            // Lantai rumput & batu
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF2E7D32), Color(0xFF1B5E20))),
                topLeft = Offset(0f, floorY),
                size = Size(size.width, size.height - floorY)
            )
            drawLine(Color(0xFFA5D6A7), Offset(0f, floorY), Offset(size.width, floorY), strokeWidth = 4f)
        }
    }
}

private fun DrawScope.drawFighterShadow(f: FighterState, sx: Float, sy: Float, floorPx: Float) {
    val scale = (1f - (f.y / 320f)).coerceIn(0.45f, 1f)
    val shadowW = 92f * sx * scale
    val shadowH = 16f * sy * scale
    drawOval(
        color = Color(0x66000000),
        topLeft = Offset(f.x * sx - shadowW / 2f, floorPx - shadowH / 2f),
        size = Size(shadowW, shadowH)
    )
}

private fun DrawScope.drawStickmanFighter(f: FighterState, sx: Float, sy: Float, u: Float) {
    val H = StickmanViewModel.FIGHTER_HEIGHT
    val dir = f.facing.toFloat()
    val baseX = f.x * sx
    val baseY = (StickmanViewModel.FLOOR_Y - f.y) * sy

    // Ketebalan garisan dinamik ikut saiz skrin (tebal & jelas di tab besar!)
    val strokeW = (11.5f * u).coerceAtLeast(4.5f)
    val headR = 23f * u
    val drawColor = if (f.hurtFlash > 0f) PureWhite else f.color

    // Aura bercahaya bila Bar Kuasa Khas penuh (100%)
    if (f.energy >= 100f && f.action != FighterAction.KO) {
        drawCircle(
            color = SpecialGold.copy(alpha = 0.22f),
            radius = H * 0.45f * sy,
            center = Offset(baseX, baseY - H * 0.50f * sy)
        )
    }

    // Jika K.O. — terbaring atas lantai
    if (f.action == FighterAction.KO) {
        val ly = baseY - 16f * sy
        val headCenter = Offset(baseX - dir * 78f * sx, ly - 8f * sy)
        val hip = Offset(baseX + dir * 24f * sx, ly)
        val foot = Offset(baseX + dir * 92f * sx, ly + 4f * sy)
        drawLine(drawColor, headCenter, hip, strokeWidth = strokeW, cap = StrokeCap.Round)
        drawLine(drawColor, hip, foot, strokeWidth = strokeW, cap = StrokeCap.Round)
        drawCircle(drawColor, radius = headR, center = headCenter, style = Stroke(width = strokeW * 0.85f))
        return
    }

    // Kira kedudukan sendi badan mengikut aksi semasa
    val hipY = baseY - H * 0.43f * sy
    val shoulderY = baseY - H * 0.77f * sy
    val headY = shoulderY - headR * 1.25f

    val leanX = when (f.action) {
        FighterAction.PUNCH -> dir * 18f * sx
        FighterAction.KICK -> -dir * 16f * sx
        FighterAction.SPECIAL -> dir * 24f * sx
        FighterAction.HURT -> -dir * 26f * sx
        FighterAction.BLOCK -> -dir * 10f * sx
        else -> 0f
    }

    val hip = Offset(baseX, hipY)
    val shoulder = Offset(baseX + leanX, shoulderY)
    val headCenter = Offset(shoulder.x + leanX * 0.25f, headY)

    // Kaki (animasi jalan / lompat / tendang)
    val stride = if (f.action == FighterAction.WALK) sin(f.walkPhase) * 34f * sx else 0f
    val leftFoot: Offset
    val rightFoot: Offset
    when (f.action) {
        FighterAction.KICK -> {
            leftFoot = Offset(baseX - dir * 28f * sx, baseY)
            rightFoot = Offset(baseX + dir * 118f * sx, hipY - 14f * sy)
        }
        FighterAction.JUMP -> {
            leftFoot = Offset(baseX - 24f * sx, baseY - 24f * sy)
            rightFoot = Offset(baseX + 26f * sx, baseY - 36f * sy)
        }
        else -> {
            leftFoot = Offset(baseX - 26f * sx - stride, baseY)
            rightFoot = Offset(baseX + 26f * sx + stride, baseY)
        }
    }

    // Tangan (tumbuk / tepis / kuasa khas / bersedia)
    val backHand: Offset
    val frontHand: Offset
    when (f.action) {
        FighterAction.PUNCH -> {
            backHand = Offset(shoulder.x - dir * 26f * sx, shoulder.y + 26f * sy)
            frontHand = Offset(shoulder.x + dir * 106f * sx, shoulder.y + 4f * sy)
        }
        FighterAction.SPECIAL -> {
            backHand = Offset(shoulder.x + dir * 68f * sx, shoulder.y - 6f * sy)
            frontHand = Offset(shoulder.x + dir * 74f * sx, shoulder.y + 14f * sy)
        }
        FighterAction.BLOCK -> {
            backHand = Offset(shoulder.x + dir * 26f * sx, shoulder.y - 10f * sy)
            frontHand = Offset(shoulder.x + dir * 32f * sx, shoulder.y + 18f * sy)
        }
        FighterAction.HURT -> {
            backHand = Offset(shoulder.x - dir * 36f * sx, shoulder.y - 14f * sy)
            frontHand = Offset(shoulder.x + dir * 24f * sx, shoulder.y - 18f * sy)
        }
        else -> {
            backHand = Offset(shoulder.x - dir * 24f * sx, shoulder.y + 34f * sy)
            frontHand = Offset(shoulder.x + dir * 36f * sx, shoulder.y + 16f * sy)
        }
    }

    // Garisan luar gelap nipis supaya watak sentiasa menonjol atas semua warna latar
    val outlineW = strokeW + 4f
    val outlineColor = Color(0xAA000000)

    fun drawLimb(a: Offset, b: Offset) {
        drawLine(outlineColor, a, b, strokeWidth = outlineW, cap = StrokeCap.Round)
        drawLine(drawColor, a, b, strokeWidth = strokeW, cap = StrokeCap.Round)
    }

    // Kaki, Badan & Tangan
    drawLimb(hip, leftFoot)
    drawLimb(hip, rightFoot)
    drawLimb(hip, shoulder)
    drawLimb(shoulder, backHand)
    drawLimb(shoulder, frontHand)

    // Kepala pejuang + jalur ikat kepala (headband)
    drawCircle(outlineColor, radius = headR + 2f, center = headCenter)
    drawCircle(Color(0xFF101010), radius = headR * 0.88f, center = headCenter)
    drawCircle(drawColor, radius = headR, center = headCenter, style = Stroke(width = strokeW * 0.80f))

    // Tali headband berkibar ke belakang
    val bandStart = Offset(headCenter.x - dir * headR * 0.85f, headCenter.y - headR * 0.25f)
    val bandEnd = Offset(bandStart.x - dir * 26f * sx, bandStart.y + 10f * sy)
    drawLine(SpecialGold, bandStart, bandEnd, strokeWidth = (strokeW * 0.45f).coerceAtLeast(2.5f), cap = StrokeCap.Round)

    // Efek perisai cahaya bila sedang Tepis (Block)
    if (f.action == FighterAction.BLOCK) {
        val shieldX = shoulder.x + dir * 48f * sx
        drawLine(
            color = Color(0xCCFFFFFF),
            start = Offset(shieldX, headY),
            end = Offset(shieldX, baseY - 12f * sy),
            strokeWidth = (strokeW * 0.7f).coerceAtLeast(3.5f),
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun SinglePlayerControls(
    specialReady: Boolean,
    isWide: Boolean,
    onInput: ((FighterInput) -> FighterInput) -> Unit
) {
    val btnHeight = if (isWide) 54.dp else 48.dp
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CardSurface, RoundedCornerShape(12.dp))
            .border(1.dp, BorderGray, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Kiri: Gerak & Lompat
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            HoldIconButton(
                icon = Icons.Default.ArrowBack,
                contentDesc = "Kiri",
                accent = PureWhite,
                size = btnHeight,
                onHold = { pressed -> onInput { it.copy(left = pressed) } }
            )
            HoldIconButton(
                icon = Icons.Default.ArrowUpward,
                contentDesc = "Lompat",
                accent = P1Cyan,
                size = btnHeight,
                onHold = { pressed -> onInput { it.copy(jump = pressed) } }
            )
            HoldIconButton(
                icon = Icons.Default.ArrowForward,
                contentDesc = "Kanan",
                accent = PureWhite,
                size = btnHeight,
                onHold = { pressed -> onInput { it.copy(right = pressed) } }
            )
        }

        // Kanan: Tepis, Tumbuk, Tendang, Kuasa Khas
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            HoldIconButton(
                icon = Icons.Default.Shield,
                contentDesc = "Tepis",
                accent = Color(0xFFB0BEC5),
                size = btnHeight,
                onHold = { pressed -> onInput { it.copy(block = pressed) } }
            )
            HoldTextButton(
                label = "Tumbuk",
                accent = P1Cyan,
                height = btnHeight,
                onHold = { pressed -> onInput { it.copy(punch = pressed) } }
            )
            HoldTextButton(
                label = "Tendang",
                accent = Color(0xFFFF7043),
                height = btnHeight,
                onHold = { pressed -> onInput { it.copy(kick = pressed) } }
            )
            HoldIconButton(
                icon = Icons.Default.Bolt,
                contentDesc = "Kuasa Khas",
                accent = if (specialReady) SpecialGold else BorderGray,
                filled = specialReady,
                size = btnHeight,
                onHold = { pressed -> onInput { it.copy(special = pressed) } }
            )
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Panel Kiri: Pemain 1 (Biru)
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

        // Panel Kanan: Pemain 2 (Merah)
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
        // Baris 1: Kiri, Lompat, Kanan
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            HoldIconButton(
                icon = Icons.Default.ArrowBack,
                contentDesc = "Kiri",
                accent = PureWhite,
                size = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(left = p) } }
            )
            HoldIconButton(
                icon = Icons.Default.ArrowUpward,
                contentDesc = "Lompat",
                accent = accent,
                size = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(jump = p) } }
            )
            HoldIconButton(
                icon = Icons.Default.ArrowForward,
                contentDesc = "Kanan",
                accent = PureWhite,
                size = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(right = p) } }
            )
        }
        // Baris 2: Tumbuk, Tendang, Tepis, Kuasa Khas
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            HoldTextButton(
                label = "T",
                accent = accent,
                height = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(punch = p) } }
            )
            HoldTextButton(
                label = "K",
                accent = Color(0xFFFF7043),
                height = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(kick = p) } }
            )
            HoldIconButton(
                icon = Icons.Default.Shield,
                contentDesc = "Tepis",
                accent = Color(0xFFB0BEC5),
                size = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(block = p) } }
            )
            HoldIconButton(
                icon = Icons.Default.Bolt,
                contentDesc = "Kuasa Khas",
                accent = if (specialReady) SpecialGold else BorderGray,
                filled = specialReady,
                size = btnHeight,
                modifier = Modifier.weight(1f),
                onHold = { p -> onInput { it.copy(special = p) } }
            )
        }
    }
}

@Composable
private fun HoldIconButton(
    icon: ImageVector,
    contentDesc: String,
    accent: Color,
    size: Dp,
    filled: Boolean = false,
    modifier: Modifier = Modifier,
    onHold: (Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val bg = when {
        pressed -> accent
        filled -> accent
        else -> DeepSurface
    }
    val tint = if (pressed || filled) PureBlack else accent

    Box(
        modifier = modifier
            .height(size)
            .width(size)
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
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDesc, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun HoldTextButton(
    label: String,
    accent: Color,
    height: Dp,
    modifier: Modifier = Modifier,
    onHold: (Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .height(height)
            .background(if (pressed) accent else DeepSurface, RoundedCornerShape(10.dp))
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
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (pressed) PureBlack else PureWhite,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            maxLines = 1
        )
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
                // Suis Lawan Bot / 2P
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

                // Pilihan Arena Berwarna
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
