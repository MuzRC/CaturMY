package com.muzrc.caturmy.mario

import android.graphics.Paint
import android.graphics.Typeface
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.mario.worlds.MarioWorldRegistry
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.DeepSurface
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import java.util.Locale
import kotlin.math.floor
import kotlin.math.sin

internal val MarioRed = Color(0xFFE52521)
internal val MarioBlue = Color(0xFF1E6BF1)
internal val MarioGold = Color(0xFFFFD54F)
internal val MarioGreen = Color(0xFF43A047)

@Composable
fun MarioGameScreen(
    uiState: MarioUiState,
    viewModel: MarioViewModel
) {
    DisposableEffect(Unit) {
        onDispose {
            viewModel.clearInput()
            viewModel.stopBgm()
        }
    }

    when (uiState.screenMode) {
        MarioScreenMode.MENU -> MarioMainMenuScreen(uiState = uiState, viewModel = viewModel)
        MarioScreenMode.SELECT_LEVEL -> MarioSelectLevelScreen(uiState = uiState, viewModel = viewModel)
        MarioScreenMode.SAVE_GAME -> MarioSaveGameScreen(uiState = uiState, viewModel = viewModel)
        MarioScreenMode.SETTINGS -> MarioSettingsScreen(uiState = uiState, viewModel = viewModel)
        MarioScreenMode.PLAYING -> MarioPlayingScreen(uiState = uiState, viewModel = viewModel)
    }
}

// =============================================================================
// SKRIN PERMAINAN UTAMA (60FPS HD VECTOR GAMEPLAY)
// =============================================================================
@Composable
private fun MarioPlayingScreen(
    uiState: MarioUiState,
    viewModel: MarioViewModel
) {
    var showDevSwitchDialog by remember { mutableStateOf(false) }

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
        onDispose {
            viewModel.clearInput()
            viewModel.stopBgm()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        val isWide = maxWidth >= 600.dp
        val baseBtn = when (uiState.controlScale) {
            0 -> if (isWide) 56.dp else 52.dp
            2 -> if (isWide) 78.dp else 70.dp
            else -> if (isWide) 66.dp else 60.dp
        }

        Column(modifier = Modifier.fillMaxSize()) {
            MarioHudTopBar(
                uiState = uiState,
                onPause = { viewModel.togglePause() }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                MarioWorldCanvas(
                    uiState = uiState,
                    modifier = Modifier.fillMaxSize()
                )

                val totalCp = uiState.levelDef.checkpointCols.size
                val reachedCp = if (uiState.activeCheckpointCol != null) {
                    uiState.levelDef.checkpointCols.count { it <= uiState.activeCheckpointCol }
                } else {
                    0
                }

                if (uiState.statusBanner == null &&
                    (uiState.isDevSandbox || uiState.levelDef.physics.badgeLabel != "Fizik Klasik" || totalCp > 0)
                ) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 10.dp, top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.isDevSandbox) {
                            val devTag = if (uiState.devGodMode) "MOD UJIAN • KEBAL" else "MOD UJIAN"
                            val devColor = if (uiState.devGodMode) Color(0xFF69F0AE) else MarioGold
                            Box(
                                modifier = Modifier
                                    .background(Color(0xBB000000), RoundedCornerShape(8.dp))
                                    .border(1.dp, devColor, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = devTag,
                                    color = devColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        if (totalCp > 0) {
                            val cpCol = if (reachedCp > 0) Color(0xFF69F0AE) else Color(0xFFB0BEC5)
                            Box(
                                modifier = Modifier
                                    .background(Color(0xBB000000), RoundedCornerShape(8.dp))
                                    .border(1.dp, cpCol, RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = "CP $reachedCp/$totalCp",
                                    color = cpCol,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                        if (uiState.levelDef.physics.badgeLabel != "Fizik Klasik") {
                            Box(
                                modifier = Modifier
                                    .background(Color(0x99000000), RoundedCornerShape(8.dp))
                                    .border(1.dp, levelThemeAccent(uiState.levelDef.theme).copy(alpha = 0.8f), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = uiState.levelDef.physics.badgeLabel,
                                    color = levelThemeAccent(uiState.levelDef.theme),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Suis Kesukaran Terus di Skrin Permainan (MUDAH -> MEDIUM -> SUKAR secara live)
                if (!uiState.isGameOver && !uiState.isAllCleared) {
                    val diffAccent = difficultyAccent(uiState.difficulty)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = 10.dp, top = 8.dp)
                            .background(Color(0xBB0D111A), RoundedCornerShape(999.dp))
                            .border(1.2.dp, diffAccent, RoundedCornerShape(999.dp))
                            .clickable { viewModel.cycleDifficulty() }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (isWide) "KESUKARAN: ${uiState.difficulty.shortLabel}" else uiState.difficulty.shortLabel,
                            color = diffAccent,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Tukar Kesukaran",
                            tint = diffAccent,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                val activeBossHud = uiState.bossState?.takeIf { it.activated && !it.isDefeated }
                if (activeBossHud != null && !uiState.isGameOver && !uiState.isAllCleared) {
                    MarioBossHpBar(
                        boss = activeBossHud,
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 34.dp)
                    )
                }

                uiState.statusBanner?.let { banner ->
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = if (activeBossHud != null) 78.dp else 24.dp, start = 14.dp, end = 14.dp)
                            .background(Color(0xCC000000), RoundedCornerShape(12.dp))
                            .border(1.5.dp, MarioGold, RoundedCornerShape(12.dp))
                            .padding(horizontal = 18.dp, vertical = 10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = banner,
                            color = MarioGold,
                            fontSize = if (isWide) 19.sp else 14.sp,
                            fontWeight = FontWeight.Black
                        )
                        if (uiState.isGameOver || uiState.isAllCleared) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.restartCurrentLevel() },
                                    colors = ButtonDefaults.buttonColors(containerColor = MarioGreen, contentColor = PureWhite)
                                ) {
                                    Text("Main Semula", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                                OutlinedButton(
                                    onClick = { viewModel.openMenu() },
                                    border = BorderStroke(1.dp, PureWhite),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
                                ) {
                                    Text("Menu", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = if (isWide) 22.dp else 12.dp, bottom = if (isWide) 18.dp else 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    MarioControlCircle(
                        icon = Icons.Default.ArrowBack,
                        label = null,
                        accent = PureWhite,
                        size = baseBtn,
                        onHold = { held -> viewModel.setInput { it.copy(left = held) } }
                    )
                    MarioControlCircle(
                        icon = Icons.Default.ArrowForward,
                        label = null,
                        accent = PureWhite,
                        size = baseBtn,
                        onHold = { held -> viewModel.setInput { it.copy(right = held) } }
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = if (isWide) 22.dp else 12.dp, bottom = if (isWide) 18.dp else 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val isFire = uiState.player.power == MarioPower.FIRE
                    MarioControlCircle(
                        icon = if (isFire) Icons.Default.LocalFireDepartment else null,
                        label = if (isFire) "API" else "B",
                        accent = if (isFire) Color(0xFFFF9100) else Color(0xFFFFD54F),
                        size = baseBtn,
                        onHold = { held -> viewModel.setInput { it.copy(runHeld = held) } }
                    )
                    MarioControlCircle(
                        icon = null,
                        label = "A",
                        accent = MarioRed,
                        size = baseBtn + 6.dp,
                        onHold = { held -> viewModel.setInput { it.copy(jumpHeld = held) } }
                    )
                }
            }
        }
    }

    if (uiState.isPaused) {
        AlertDialog(
            onDismissRequest = { viewModel.togglePause() },
            containerColor = CardSurface,
            title = {
                Text(
                    text = if (uiState.isDevSandbox) {
                        "Mod Ujian Dijeda (World ${uiState.levelDef.code})"
                    } else {
                        "Permainan Dijeda (World ${uiState.levelDef.code})"
                    },
                    color = if (uiState.isDevSandbox) MarioGold else PureWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (uiState.isDevSandbox) {
                            "SANDBOX • Kemajuan & kunci asal tidak berubah"
                        } else {
                            "Skor: ${uiState.score} • Syiling: ${uiState.coinCount} • Nyawa: ${uiState.lives}"
                        },
                        color = MarioGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${uiState.levelDef.title} • ${uiState.levelDef.physics.badgeLabel}",
                        color = MutedText,
                        fontSize = 11.sp
                    )
                    uiState.saveNotice?.let { msg ->
                        Text(msg, color = Color(0xFF69F0AE), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    HorizontalDivider(color = BorderGray)
                    Button(
                        onClick = { viewModel.togglePause() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MarioGreen, contentColor = PureWhite)
                    ) {
                        Text("Sambung Main", fontWeight = FontWeight.Bold)
                    }

                    if (uiState.isDevSandbox) {
                        OutlinedButton(
                            onClick = { viewModel.setDevGodMode(!uiState.devGodMode) },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, if (uiState.devGodMode) Color(0xFF69F0AE) else BorderGray),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = if (uiState.devGodMode) Color(0xFF69F0AE) else PureWhite
                            )
                        ) {
                            Text(
                                text = if (uiState.devGodMode) "Kebal Musuh: HIDUP" else "Kebal Musuh: MATI",
                                fontWeight = FontWeight.Bold
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                MarioPower.SMALL to "Kecil",
                                MarioPower.SUPER to "Super",
                                MarioPower.FIRE to "Fire"
                            ).forEach { (pw, label) ->
                                val active = uiState.player.power == pw
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(if (active) MarioGold else DeepSurface, RoundedCornerShape(8.dp))
                                        .border(1.dp, if (active) MarioGold else BorderGray, RoundedCornerShape(8.dp))
                                        .clickable { viewModel.setDevPower(pw) }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = label,
                                        color = if (active) PureBlack else PureWhite,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        // Butang pintas lompat terus ke Checkpoint (khas Mod Ujian Sandbox)
                        val cps = uiState.levelDef.checkpointCols
                        if (cps.isNotEmpty()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = "Lompat Pantas Checkpoint (Zon Ujian)",
                                    color = Color(0xFF69F0AE),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    val isStart = uiState.activeCheckpointCol == null
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(if (isStart) Color(0xFF69F0AE) else DeepSurface, RoundedCornerShape(8.dp))
                                            .border(1.dp, if (isStart) Color(0xFF69F0AE) else BorderGray, RoundedCornerShape(8.dp))
                                            .clickable { viewModel.jumpToDevCheckpoint(null) }
                                            .padding(vertical = 7.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "Mula",
                                            color = if (isStart) PureBlack else PureWhite,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 10.sp
                                        )
                                    }
                                    cps.forEachIndexed { idx, cpCol ->
                                        val selected = uiState.activeCheckpointCol == cpCol
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .background(if (selected) Color(0xFF69F0AE) else DeepSurface, RoundedCornerShape(8.dp))
                                                .border(1.dp, if (selected) Color(0xFF69F0AE) else BorderGray, RoundedCornerShape(8.dp))
                                                .clickable { viewModel.jumpToDevCheckpoint(cpCol) }
                                                .padding(vertical = 7.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "CP${idx + 1}",
                                                color = if (selected) PureBlack else PureWhite,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 10.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        uiState.levelDef.boss?.let { bossDef ->
                            Button(
                                onClick = { viewModel.jumpToDevBossArena() },
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(containerColor = MarioRed, contentColor = PureWhite)
                            ) {
                                Text(
                                    text = "Lompat ke Arena Bos (${bossDef.name})",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        Button(
                            onClick = { showDevSwitchDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MarioGold, contentColor = PureBlack)
                        ) {
                            Icon(Icons.Default.ViewList, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Lompat ke Dunia Lain (1-1..${MarioLevels.codeForIndex(MarioLevels.TOTAL_LEVELS - 1)})",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = { viewModel.cycleDifficulty() },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, difficultyAccent(uiState.difficulty)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = difficultyAccent(uiState.difficulty)
                        )
                    ) {
                        Text(
                            text = "Kesukaran: ${uiState.difficulty.label.uppercase()} (Ketik Tukar)",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = { viewModel.setBgmEnabled(!uiState.bgmEnabled) },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, if (uiState.bgmEnabled) MarioGold else BorderGray),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (uiState.bgmEnabled) MarioGold else MutedText
                        )
                    ) {
                        Text(
                            text = if (uiState.bgmEnabled) "Tema Tahap 8-Bit: HIDUP (1x Main)" else "Tema Tahap 8-Bit: MATI",
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (!uiState.isDevSandbox) {
                        Button(
                            onClick = { viewModel.saveCurrentProgress() },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MarioGold, contentColor = PureBlack)
                        ) {
                            Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan Permainan (Save)", fontWeight = FontWeight.Bold)
                        }
                    }

                    OutlinedButton(
                        onClick = { viewModel.restartCurrentLevel() },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, BorderGray),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Mula Semula Tahap")
                    }

                    if (!uiState.isDevSandbox) {
                        OutlinedButton(
                            onClick = { viewModel.openSelectLevel() },
                            modifier = Modifier.fillMaxWidth(),
                            border = BorderStroke(1.dp, BorderGray),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
                        ) {
                            Text("Pilih Tahap (Select Level)")
                        }
                    }

                    OutlinedButton(
                        onClick = { viewModel.openMenu() },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MarioRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MarioRed)
                    ) {
                        Text("Kembali ke Menu Super Mario")
                    }
                }
            },
            confirmButton = {}
        )
    }

    if (showDevSwitchDialog && uiState.isDevSandbox) {
        MarioSecretDevMenuDialog(
            maxUnlockedLevel = uiState.maxUnlockedLevel,
            initialPower = uiState.player.power,
            initialGodMode = uiState.devGodMode,
            onDismiss = { showDevSwitchDialog = false },
            onLaunchLevel = { levelIdx, power, godMode ->
                showDevSwitchDialog = false
                viewModel.startDevTestLevel(
                    levelIndex = levelIdx,
                    startPower = power,
                    godMode = godMode
                )
            }
        )
    }
}

@Composable
private fun MarioHudTopBar(
    uiState: MarioUiState,
    onPause: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF10131C))
            .border(1.dp, BorderGray)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = uiState.playerName.uppercase(),
                color = PureWhite,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = String.format(Locale.US, "%06d", uiState.score),
                color = MarioGold,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("SYILING", color = MutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "● ×${String.format(Locale.US, "%02d", uiState.coinCount)}",
                color = MarioGold,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("WORLD", color = MutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(
                text = uiState.levelDef.code,
                color = PureWhite,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("MASA", color = MutedText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
            Text(
                text = "${uiState.timeLeft.toInt()}",
                color = if (uiState.timeLeft < 60f) MarioRed else PureWhite,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Icon(Icons.Default.Favorite, contentDescription = "Nyawa", tint = MarioRed, modifier = Modifier.size(14.dp))
                Text(
                    text = if (uiState.isDevSandbox) "×∞" else "×${uiState.lives}",
                    color = if (uiState.isDevSandbox) Color(0xFF69F0AE) else PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(CardSurface, RoundedCornerShape(8.dp))
                    .border(1.dp, PureWhite, RoundedCornerShape(8.dp))
                    .clickable { onPause() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Pause, contentDescription = "Jeda", tint = PureWhite, modifier = Modifier.size(18.dp))
            }
        }
    }
}

@Composable
private fun MarioControlCircle(
    icon: ImageVector?,
    label: String?,
    accent: Color,
    size: Dp,
    onHold: (Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val bg = if (pressed) accent.copy(alpha = 0.88f) else Color(0x7A10141F)
    val contentColor = if (pressed) PureBlack else PureWhite

    Box(
        modifier = Modifier
            .size(size)
            .background(bg, CircleShape)
            .border(2.dp, accent, CircleShape)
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
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = label ?: "Kawalan",
                    tint = if (pressed) PureBlack else accent,
                    modifier = Modifier.size(if (label != null) 20.dp else 26.dp)
                )
            }
            if (label != null) {
                Text(
                    text = label,
                    color = contentColor,
                    fontWeight = FontWeight.Black,
                    fontSize = if (icon != null) 10.sp else 18.sp
                )
            }
        }
    }
}

// =============================================================================
// KANVAS UTAMA SUPER MARIO (DELEGASI VISUAL PENUH KE MARIO WORLD REGISTRY)
// =============================================================================
@Composable
private fun MarioWorldCanvas(
    uiState: MarioUiState,
    modifier: Modifier = Modifier
) {
    val popupPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }
    val qPaint = remember {
        Paint().apply {
            isAntiAlias = true
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
    }

    Canvas(modifier = modifier) {
        val tilePx = size.height / MarioLevels.ROWS.toFloat()
        val camX = uiState.cameraX
        val visibleCols = (size.width / tilePx).toInt() + 3
        val startCol = floor(camX).toInt().coerceAtLeast(0)
        val endCol = (startCol + visibleCols).coerceAtMost(uiState.levelDef.widthCols - 1)
        val theme = uiState.levelDef.theme
        val worldPack = MarioWorldRegistry.findPack(theme)

        // 1. Latar Belakang Parallax Berwarna HD ikut WorldPack
        if (worldPack != null) {
            with(worldPack) {
                drawParallaxBackground(theme, camX, tilePx, uiState.animTime)
            }
        }

        // 2. Kesan dasar dunia (Lava/Magma, Lautan Awan, Asid, Sungai, Plasma, dll.)
        if (worldPack != null) {
            with(worldPack) {
                drawFloorHazard(theme, camX, tilePx, uiState.animTime)
            }
        }

        // 3a. Bendera Semakan (Checkpoints) sepanjang tahap maraton
        val activeCp = uiState.activeCheckpointCol
        uiState.levelDef.checkpointCols.forEach { cpCol ->
            val cpScreenX = (cpCol - camX) * tilePx
            if (cpScreenX > -tilePx * 2 && cpScreenX < size.width + tilePx * 2) {
                drawCheckpointFlag(
                    screenX = cpScreenX,
                    tilePx = tilePx,
                    activated = activeCp != null && cpCol <= activeCp,
                    animTime = uiState.animTime
                )
            }
        }

        // 3b. Tiang Bendera & Istana Penamat di hujung tahap
        val flagScreenX = (uiState.levelDef.flagCol - camX) * tilePx
        if (flagScreenX > -tilePx * 6 && flagScreenX < size.width + tilePx * 8) {
            drawFlagpoleAndCastle(
                flagScreenX = flagScreenX,
                tilePx = tilePx,
                theme = theme,
                flagSlideProgress = if (uiState.player.reachedFlag) (uiState.player.flagSlideTimer / 1.3f).coerceIn(0f, 1f) else 0f
            )
        }

        // 4. Lukis Semua Petak (Tanah, Bata 3D, Kotak ? Emas, Paip Hijau Silinder 3D)
        for (r in 0 until MarioLevels.ROWS) {
            val rowTiles = uiState.tiles[r]
            val py = r * tilePx
            for (c in startCol..endCol) {
                val t = rowTiles[c]
                if (t == TileType.EMPTY) continue
                val px = (c - camX) * tilePx
                drawHdTile(t, px, py, tilePx, theme, uiState.animTime, qPaint)
            }
        }

        // 5. Syiling Emas Berpusing
        uiState.coins.forEach { coin ->
            if (!coin.collected) {
                val cx = (coin.col + 0.5f - camX) * tilePx
                if (cx in -tilePx..(size.width + tilePx)) {
                    val cy = (coin.row + 0.5f) * tilePx
                    drawSpinningCoin(cx, cy, tilePx * 0.36f, uiState.animTime * 5f + coin.col)
                }
            }
        }

        // 6. Kuasa (Cendawan Merah & Bunga Api)
        uiState.items.forEach { item ->
            val ix = (item.x - camX) * tilePx
            if (ix in -tilePx * 2..(size.width + tilePx * 2)) {
                val riseOffset = (1f - item.emergeProgress) * tilePx * 0.85f
                val iy = item.y * tilePx + riseOffset
                drawHdItem(item.kind, ix, iy, tilePx, uiState.animTime)
            }
        }

        // 7. Musuh (Goomba & Koopa Troopa HD)
        uiState.enemies.forEach { e ->
            if (e.alive) {
                val ex = (e.x - camX) * tilePx
                if (ex in -tilePx * 2..(size.width + tilePx * 2)) {
                    drawHdEnemy(e, ex, e.y * tilePx, tilePx)
                }
            }
        }

        // 7b. Dinding Tenaga, Bos & Peluru Bos (jika tahap mempunyai Bos)
        uiState.bossState?.let { boss ->
            if (!boss.isDefeated) {
                val barrierX = (boss.def.arenaEndCol - camX) * tilePx
                if (barrierX in -tilePx * 2..(size.width + tilePx * 2)) {
                    drawBossEnergyBarrier(
                        screenX = barrierX,
                        tilePx = tilePx,
                        animTime = uiState.animTime,
                        accentColor = if (boss.enraged) Color(0xFFFF1744) else Color(boss.def.accentColorArgb)
                    )
                }
            }
            val bx = (boss.x - camX) * tilePx
            if (bx in -tilePx * 4..(size.width + tilePx * 4)) {
                drawHdBoss(boss, bx, boss.y * tilePx, tilePx, uiState.animTime)
            }
        }
        uiState.bossProjectiles.forEach { proj ->
            val px = (proj.x - camX) * tilePx
            if (px in -tilePx * 2..(size.width + tilePx * 2)) {
                drawBossProjectile(proj, px, proj.y * tilePx, tilePx, uiState.animTime)
            }
        }

        // 8. Bebola Api Mario
        uiState.fireballs.forEach { fb ->
            val fx = (fb.x - camX) * tilePx
            val fy = fb.y * tilePx
            val r = tilePx * 0.24f
            drawCircle(Color(0x55FF6D00), radius = r * 1.9f, center = Offset(fx, fy))
            drawCircle(Color(0xFFFF6D00), radius = r * 1.25f, center = Offset(fx, fy))
            drawCircle(Color(0xFFFFF59D), radius = r * 0.7f, center = Offset(fx, fy))
        }

        // 9. Watak Utama SUPER MARIO HD
        val p = uiState.player
        val blinkHide = p.invulnTimer > 0f && ((p.invulnTimer * 18f).toInt() % 2 == 0)
        if (!blinkHide) {
            drawHdMario(p, (p.x - camX) * tilePx, p.y * tilePx, tilePx)
        }

        // 10. Zarah Percikan, Serpihan Bata, Syiling Pop, Zarah Persekitaran & Teks Skor
        uiState.particles.forEach { pt ->
            val px = (pt.x - camX) * tilePx
            val py = pt.y * tilePx
            val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
            when {
                pt.textPopup != null -> {
                    popupPaint.color = android.graphics.Color.argb(
                        (alpha * 255).toInt(),
                        ((pt.colorArgb shr 16) and 0xFF).toInt(),
                        ((pt.colorArgb shr 8) and 0xFF).toInt(),
                        (pt.colorArgb and 0xFF).toInt()
                    )
                    popupPaint.textSize = tilePx * 0.44f
                    drawContext.canvas.nativeCanvas.drawText(pt.textPopup, px, py, popupPaint)
                }
                pt.isCoinPop -> drawSpinningCoin(px, py, tilePx * 0.34f, uiState.animTime * 16f)
                else -> {
                    val col = Color(pt.colorArgb).copy(alpha = alpha)
                    val s = pt.size * tilePx
                    val handledByWorld = pt.noGravity && worldPack != null && with(worldPack) {
                        drawAmbientParticle(theme, px, py, s, col, alpha)
                    }
                    if (!handledByWorld) {
                        drawRect(col, Offset(px - s / 2f, py - s / 2f), Size(s, s))
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawHdTile(
    tile: TileType,
    px: Float,
    py: Float,
    s: Float,
    theme: MarioLevelTheme,
    animTime: Float,
    qPaint: Paint
) {
    when (tile) {
        TileType.GROUND -> {
            MarioWorldRegistry.findPack(theme)?.let { pack ->
                with(pack) { drawGroundTile(theme, px, py, s) }
            }
        }

        TileType.BRICK -> {
            val base = MarioWorldRegistry.findPack(theme)?.brickColor(theme) ?: Color(0xFFC85A28)
            val hi = base.copy(alpha = 0.85f)
            drawRect(base, Offset(px, py), Size(s + 0.5f, s + 0.5f))
            drawLine(Color(0x66FFFFFF), Offset(px, py + 2f), Offset(px + s, py + 2f), strokeWidth = 2f)
            val mortar = Color(0xAA1A120E)
            drawLine(mortar, Offset(px, py + s * 0.5f), Offset(px + s, py + s * 0.5f), strokeWidth = 2.2f)
            drawLine(mortar, Offset(px + s * 0.5f, py), Offset(px + s * 0.5f, py + s * 0.5f), strokeWidth = 2.2f)
            drawLine(mortar, Offset(px + s * 0.25f, py + s * 0.5f), Offset(px + s * 0.25f, py + s), strokeWidth = 2.2f)
            drawLine(mortar, Offset(px + s * 0.75f, py + s * 0.5f), Offset(px + s * 0.75f, py + s), strokeWidth = 2.2f)
            drawRect(hi, Offset(px + 1f, py + 1f), Size(s - 2f, s - 2f), style = Stroke(width = 1.5f))
        }

        TileType.QUESTION_COIN, TileType.QUESTION_POWER -> {
            val shimmer = 0.86f + 0.14f * sin(animTime * 6f)
            val goldTop = Color(0xFFFFE082)
            val goldBot = Color(0xFFFFA000)
            drawRoundRect(
                brush = Brush.verticalGradient(listOf(goldTop, goldBot), startY = py, endY = py + s),
                topLeft = Offset(px + 1f, py + 1f),
                size = Size(s - 2f, s - 2f),
                cornerRadius = CornerRadius(s * 0.14f, s * 0.14f)
            )
            drawRoundRect(
                color = Color(0xFF5D3A00),
                topLeft = Offset(px + 1f, py + 1f),
                size = Size(s - 2f, s - 2f),
                cornerRadius = CornerRadius(s * 0.14f, s * 0.14f),
                style = Stroke(width = 2.4f)
            )
            val r = s * 0.055f
            val m = s * 0.16f
            drawCircle(Color(0xFF6D4C41), r, Offset(px + m, py + m))
            drawCircle(Color(0xFF6D4C41), r, Offset(px + s - m, py + m))
            drawCircle(Color(0xFF6D4C41), r, Offset(px + m, py + s - m))
            drawCircle(Color(0xFF6D4C41), r, Offset(px + s - m, py + s - m))

            qPaint.textSize = s * 0.68f
            qPaint.color = android.graphics.Color.argb(255, 90, 45, 0)
            drawContext.canvas.nativeCanvas.drawText("?", px + s * 0.52f, py + s * 0.77f, qPaint)
            qPaint.color = android.graphics.Color.argb((shimmer * 255).toInt(), 255, 255, 255)
            drawContext.canvas.nativeCanvas.drawText("?", px + s * 0.49f, py + s * 0.74f, qPaint)
        }

        TileType.USED_BLOCK -> {
            drawRoundRect(
                color = Color(0xFF6D4C41),
                topLeft = Offset(px + 1f, py + 1f),
                size = Size(s - 2f, s - 2f),
                cornerRadius = CornerRadius(s * 0.10f, s * 0.10f)
            )
            drawRoundRect(
                color = Color(0xFF3E2723),
                topLeft = Offset(px + 1f, py + 1f),
                size = Size(s - 2f, s - 2f),
                cornerRadius = CornerRadius(s * 0.10f, s * 0.10f),
                style = Stroke(width = 2.2f)
            )
        }

        TileType.HARD_BLOCK -> {
            val hardBase = MarioWorldRegistry.findPack(theme)?.hardBlockColor(theme) ?: Color(0xFF9E7B56)
            drawRect(hardBase, Offset(px, py), Size(s + 0.5f, s + 0.5f))
            drawLine(Color(0x88FFFFFF), Offset(px + 2f, py + 2f), Offset(px + s - 2f, py + 2f), strokeWidth = 3f)
            drawLine(Color(0x88FFFFFF), Offset(px + 2f, py + 2f), Offset(px + 2f, py + s - 2f), strokeWidth = 3f)
            drawLine(Color(0x88000000), Offset(px + 2f, py + s - 2f), Offset(px + s - 2f, py + s - 2f), strokeWidth = 3f)
            drawLine(Color(0x88000000), Offset(px + s - 2f, py + 2f), Offset(px + s - 2f, py + s - 2f), strokeWidth = 3f)
        }

        TileType.PIPE_TL -> drawPipeSegment(px, py, s, isLeft = true, isTop = true)
        TileType.PIPE_TR -> drawPipeSegment(px, py, s, isLeft = false, isTop = true)
        TileType.PIPE_BL -> drawPipeSegment(px, py, s, isLeft = true, isTop = false)
        TileType.PIPE_BR -> drawPipeSegment(px, py, s, isLeft = false, isTop = false)
        TileType.EMPTY -> Unit
    }
}
