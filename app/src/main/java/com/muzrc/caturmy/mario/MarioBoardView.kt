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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.DeepSurface
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

private val MarioRed = Color(0xFFE52521)
private val MarioBlue = Color(0xFF1E6BF1)
private val MarioGold = Color(0xFFFFD54F)
private val MarioGreen = Color(0xFF43A047)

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
// 1. SKRIN MENU UTAMA SUPER MARIO (45 TAHAP HD + SUIS KESUKARAN)
// =============================================================================
private const val MARIO_DEV_SECRET_PIN = "0404"

@Composable
private fun MarioMainMenuScreen(
    uiState: MarioUiState,
    viewModel: MarioViewModel
) {
    var logoTapCount by remember { mutableIntStateOf(0) }
    var lastLogoTapMs by remember { mutableLongStateOf(0L) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showDevMenuDialog by remember { mutableStateOf(false) }
    val silentInteraction = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawMarioMenuBackdrop()
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.clickable(
                    interactionSource = silentInteraction,
                    indication = null
                ) {
                    val now = System.currentTimeMillis()
                    if (now - lastLogoTapMs > 3000L) {
                        logoTapCount = 1
                    } else {
                        logoTapCount += 1
                    }
                    lastLogoTapMs = now
                    if (logoTapCount >= 7) {
                        logoTapCount = 0
                        showPinDialog = true
                    }
                },
                colors = CardDefaults.cardColors(containerColor = Color(0xE6B71C1C)),
                border = BorderStroke(3.dp, MarioGold),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SUPER MARIO",
                        color = MarioGold,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 2.sp
                    )
                    Text(
                        text = "EDISI ${MarioLevels.TOTAL_LEVELS} TAHAP HD • ${uiState.playerName.uppercase()}",
                        color = PureWhite,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Pemilih Kesukaran Pantas di Menu Utama (Mudah / Sederhana / Sukar)
            Row(
                modifier = Modifier
                    .fillMaxWidth(0.88f)
                    .background(Color(0xDD111520), RoundedCornerShape(12.dp))
                    .border(1.dp, difficultyAccent(uiState.difficulty).copy(alpha = 0.75f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MarioDifficulty.entries.forEach { diff ->
                    val selected = uiState.difficulty == diff
                    val diffCol = difficultyAccent(diff)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (selected) diffCol else Color(0xFF1A2030),
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                if (selected) diffCol else BorderGray,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { viewModel.setDifficulty(diff) }
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = diff.label,
                            color = if (selected) PureBlack else PureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier.fillMaxWidth(0.88f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val hasSave = uiState.savedGame.exists
                val playLabel = if (hasSave) {
                    "Sambung (World ${MarioLevels.getLevel(uiState.savedGame.levelIndex).code})"
                } else {
                    "Mula Permainan Baru"
                }

                MarioMenuButton(
                    title = playLabel,
                    subtitle = if (hasSave) "Skor ${uiState.savedGame.score} • Nyawa ${uiState.savedGame.lives}" else "Terus masuk ke World 1-1",
                    icon = Icons.Default.PlayArrow,
                    accent = MarioGreen,
                    primary = true,
                    onClick = { viewModel.startOrContinueFromMenu() }
                )

                val unlockedCount = (uiState.maxUnlockedLevel + 1).coerceIn(1, MarioLevels.TOTAL_LEVELS)
                MarioMenuButton(
                    title = "Select Level / Pilih Tahap",
                    subtitle = "Terbuka $unlockedCount/${MarioLevels.TOTAL_LEVELS} Tahap (World 1-1 hingga 5-9)",
                    icon = Icons.Default.ViewList,
                    accent = MarioBlue,
                    onClick = { viewModel.openSelectLevel() }
                )

                MarioMenuButton(
                    title = "Save Game / Simpanan",
                    subtitle = if (hasSave) "Ada simpanan aktif • Muat atau urus" else "Tiada simpanan lagi",
                    icon = Icons.Default.Save,
                    accent = MarioGold,
                    onClick = { viewModel.openSaveGameScreen() }
                )

                MarioMenuButton(
                    title = "Settings / Tetapan",
                    subtitle = "Nama pemain, tema 8-bit (1x main), saiz butang & reset",
                    icon = Icons.Default.Settings,
                    accent = PureWhite,
                    onClick = { viewModel.openSettingsScreen() }
                )
            }
        }
    }

    if (showPinDialog) {
        MarioSecretPinDialog(
            onDismiss = { showPinDialog = false },
            onUnlocked = {
                showPinDialog = false
                showDevMenuDialog = true
            }
        )
    }

    if (showDevMenuDialog) {
        MarioSecretDevMenuDialog(
            maxUnlockedLevel = uiState.maxUnlockedLevel,
            initialPower = MarioPower.FIRE,
            initialGodMode = false,
            onDismiss = { showDevMenuDialog = false },
            onLaunchLevel = { levelIdx, power, godMode ->
                showDevMenuDialog = false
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
private fun MarioSecretPinDialog(
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = MarioGold, modifier = Modifier.size(20.dp))
                Text("Akses Mod Ujian (PIN)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Masukkan PIN 4 digit untuk membuka Menu Dev Rahsia (Sandbox).",
                    color = MutedText,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { raw ->
                        val digits = raw.filter { it.isDigit() }.take(4)
                        pinInput = digits
                        pinError = null
                        if (digits.length == 4) {
                            if (digits == MARIO_DEV_SECRET_PIN) {
                                onUnlocked()
                            } else {
                                pinError = "PIN salah! Cuba lagi."
                            }
                        }
                    },
                    label = { Text("PIN 4 Digit") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    modifier = Modifier.fillMaxWidth()
                )
                pinError?.let { err ->
                    Text(err, color = Color(0xFFEF5350), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pinInput == MARIO_DEV_SECRET_PIN) {
                        onUnlocked()
                    } else {
                        pinError = "PIN salah! Cuba lagi."
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = MarioGold, contentColor = PureBlack)
            ) {
                Text("Buka", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = PureWhite)
            }
        }
    )
}

@Composable
private fun MarioSecretDevMenuDialog(
    maxUnlockedLevel: Int,
    initialPower: MarioPower,
    initialGodMode: Boolean,
    onDismiss: () -> Unit,
    onLaunchLevel: (Int, MarioPower, Boolean) -> Unit
) {
    var chosenPower by remember { mutableStateOf(initialPower) }
    var godMode by remember { mutableStateOf(initialGodMode) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "MENU RAHSIA DEV (SANDBOX)",
                    color = MarioGold,
                    fontWeight = FontWeight.Black,
                    fontSize = 16.sp
                )
                Text(
                    text = "Uji mana-mana ${MarioLevels.TOTAL_LEVELS} dunia tanpa ubah tahap kunci, simpanan atau rekod.",
                    color = MutedText,
                    fontSize = 11.sp
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(410.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pilihan Kuasa Mula
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Kuasa Mula Ujian", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            MarioPower.SMALL to "Kecil",
                            MarioPower.SUPER to "Super",
                            MarioPower.FIRE to "Fire"
                        ).forEach { (pw, label) ->
                            val selected = chosenPower == pw
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (selected) MarioGold else DeepSurface,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (selected) MarioGold else BorderGray,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable { chosenPower = pw }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Suis Kebal Musuh (God Mode)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepSurface, RoundedCornerShape(10.dp))
                        .border(1.dp, if (godMode) Color(0xFF69F0AE) else BorderGray, RoundedCornerShape(10.dp))
                        .clickable { godMode = !godMode }
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Kebal Musuh (God Mode)",
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                        Text(
                            text = if (godMode) "Aktif • Langgar Goomba/Koopa tiada kerosakan" else "Mati • Kerosakan musuh normal",
                            color = MutedText,
                            fontSize = 10.sp
                        )
                    }
                    Switch(
                        checked = godMode,
                        onCheckedChange = { godMode = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureBlack,
                            checkedTrackColor = Color(0xFF69F0AE),
                            uncheckedThumbColor = PureWhite,
                            uncheckedTrackColor = BorderGray
                        )
                    )
                }

                HorizontalDivider(color = BorderGray)

                Text(
                    text = "Pilih Dunia Untuk Diuji (${MarioLevels.TOTAL_LEVELS} Tahap)",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )

                MarioLevels.allLevels.forEach { lvl ->
                    val accent = levelThemeAccent(lvl.theme)
                    val isLockedNormally = lvl.index > maxUnlockedLevel
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DeepSurface, RoundedCornerShape(10.dp))
                            .border(1.dp, accent.copy(alpha = 0.8f), RoundedCornerShape(10.dp))
                            .clickable { onLaunchLevel(lvl.index, chosenPower, godMode) }
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(accent.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .border(1.dp, accent, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = lvl.code,
                                color = accent,
                                fontWeight = FontWeight.Black,
                                fontSize = 13.sp
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = lvl.title,
                                    color = PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                if (isLockedNormally) {
                                    Text(
                                        text = "LOCKED",
                                        color = Color(0xFFEF5350),
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                            Text(
                                text = lvl.physics.badgeLabel,
                                color = accent,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Uji",
                            tint = PureWhite,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Tutup", color = MarioGold, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun MarioMenuButton(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    primary: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (primary) Color(0xEE1B5E20) else Color(0xDD111520)
        ),
        border = BorderStroke(2.dp, accent),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(accent.copy(alpha = 0.22f), CircleShape)
                    .border(1.5.dp, accent, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accent, modifier = Modifier.size(22.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = PureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
                Text(subtitle, color = Color(0xCCFFFFFF), fontSize = 11.sp)
            }
            Icon(Icons.Default.ArrowForward, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
        }
    }
}

// =============================================================================
// 2. SKRIN SELECT LEVEL (45 TAHAP + SISTEM KUNCI MANGGA)
// =============================================================================
@Composable
private fun MarioSelectLevelScreen(
    uiState: MarioUiState,
    viewModel: MarioViewModel
) {
    val unlockedCount = (uiState.maxUnlockedLevel + 1).coerceIn(1, MarioLevels.TOTAL_LEVELS)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        MarioSubHeader(title = "Pilih Tahap (Select Level)", onBack = { viewModel.openMenu() })

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface, RoundedCornerShape(12.dp))
                .border(1.dp, MarioGold.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Tamatkan tahap sebelumnya untuk buka dunia baru.",
                color = MutedText,
                fontSize = 11.sp,
                modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .background(MarioGold.copy(alpha = 0.18f), RoundedCornerShape(8.dp))
                    .border(1.dp, MarioGold, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$unlockedCount / ${MarioLevels.TOTAL_LEVELS}",
                    color = MarioGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }
        }

        uiState.saveNotice?.let { note ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0x33E52521), RoundedCornerShape(10.dp))
                    .border(1.dp, MarioRed, RoundedCornerShape(10.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = note,
                    color = MarioGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        MarioLevels.allLevels.forEach { lvl ->
            val unlocked = lvl.index <= uiState.maxUnlockedLevel
            val best = uiState.bestScores.getOrElse(lvl.index) { 0 }
            val accent = levelThemeAccent(lvl.theme)
            val cardBorder = if (unlocked) accent else BorderGray
            val cardBg = if (unlocked) CardSurface else Color(0xFF14161C)
            val prevCode = if (lvl.index > 0) MarioLevels.getLevel(lvl.index - 1).code else "1-1"

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.startFreshGame(lvl.index) },
                colors = CardDefaults.cardColors(containerColor = cardBg),
                border = BorderStroke(1.5.dp, cardBorder),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .background(
                                if (unlocked) accent.copy(alpha = 0.2f) else Color(0xFF20232C),
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                1.5.dp,
                                if (unlocked) accent else BorderGray,
                                RoundedCornerShape(12.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (unlocked) {
                            Text(
                                text = lvl.code,
                                color = accent,
                                fontWeight = FontWeight.Black,
                                fontSize = 18.sp
                            )
                        } else {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = "Terkunci",
                                    tint = MutedText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = lvl.code,
                                    color = MutedText,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "World ${lvl.code}: ${lvl.title}",
                                color = if (unlocked) PureWhite else MutedText,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (lvl.physics.badgeLabel != "Fizik Klasik") {
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (unlocked) accent.copy(alpha = 0.18f) else Color(0xFF232630),
                                            RoundedCornerShape(6.dp)
                                        )
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = lvl.physics.badgeLabel,
                                        color = if (unlocked) accent else MutedText,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (unlocked) lvl.subtitle else "Tamatkan World $prevCode untuk buka tahap ini.",
                            color = if (unlocked) MutedText else Color(0xFF7D8596),
                            fontSize = 11.sp,
                            lineHeight = 15.sp
                        )

                        Spacer(modifier = Modifier.height(2.dp))

                        if (unlocked) {
                            Text(
                                text = "Skor Terbaik: $best",
                                color = MarioGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        } else {
                            Text(
                                text = "TERKUNCI",
                                color = Color(0xFFEF5350),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }

                    Icon(
                        imageVector = if (unlocked) Icons.Default.PlayArrow else Icons.Default.Lock,
                        contentDescription = if (unlocked) "Main" else "Terkunci",
                        tint = if (unlocked) PureWhite else MutedText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
    }
}

private fun levelThemeAccent(theme: MarioLevelTheme): Color {
    return when (theme) {
        MarioLevelTheme.OVERWORLD -> MarioGreen
        MarioLevelTheme.UNDERGROUND -> Color(0xFF42A5F5)
        MarioLevelTheme.LAVA_CASTLE -> Color(0xFFFF5722)
        MarioLevelTheme.SKY_CLOUD -> Color(0xFF29B6F6)
        MarioLevelTheme.DESERT_PYRAMID -> Color(0xFFFFB300)
        MarioLevelTheme.SNOW_ICE -> Color(0xFF80DEEA)
        MarioLevelTheme.CRYSTAL_CAVERN -> Color(0xFFCE93D8)
        MarioLevelTheme.FINAL_FORTRESS -> Color(0xFFE53935)
        MarioLevelTheme.JUNGLE_NIGHT -> Color(0xFF66BB6A)
        MarioLevelTheme.DEEP_OCEAN -> Color(0xFF26C6DA)
        MarioLevelTheme.SPACE_STATION -> Color(0xFF90CAF9)
        MarioLevelTheme.DRAGON_FORTRESS -> Color(0xFFFF7043)
        MarioLevelTheme.CYBER_CITY -> Color(0xFF00E5FF)
        MarioLevelTheme.CLOCKWORK_FACTORY -> Color(0xFFD48B45)
        MarioLevelTheme.ACID_SWAMP -> Color(0xFF76FF03)
        MarioLevelTheme.THUNDER_TOWER -> Color(0xFF64B5F6)
        MarioLevelTheme.SAKURA_GARDEN -> Color(0xFFFF80AB)
        MarioLevelTheme.GALAXY_CORE -> Color(0xFFE040FB)
        MarioLevelTheme.BAMBOO_VALLEY -> Color(0xFF66BB6A)
        MarioLevelTheme.GOLDEN_TEMPLE -> Color(0xFFFFD54F)
        MarioLevelTheme.CANDY_VILLAGE -> Color(0xFFFF80AB)
        MarioLevelTheme.GHOST_SHIP -> Color(0xFF69F0AE)
        MarioLevelTheme.VOLCANO_PEAK -> Color(0xFFFF5722)
        MarioLevelTheme.DIAMOND_ICE_CAVE -> Color(0xFF84FFFF)
        MarioLevelTheme.TIME_ZERO_ZONE -> Color(0xFF40C4FF)
        MarioLevelTheme.GOLDEN_SKY_BRIDGE -> Color(0xFFFFE082)
        MarioLevelTheme.SHADOW_THRONE -> Color(0xFFD500F9)
        MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> Color(0xFF18FFFF)
        MarioLevelTheme.DINO_FOSSIL_VALLEY -> Color(0xFFFF7043)
        MarioLevelTheme.CLOUD_RAIL_VIADUCT -> Color(0xFF90CAF9)
        MarioLevelTheme.ATLANTIS_RUINS -> Color(0xFF64FFDA)
        MarioLevelTheme.TESLA_LAB -> Color(0xFF00E5FF)
        MarioLevelTheme.ORIGAMI_WORLD -> Color(0xFFFFAB91)
        MarioLevelTheme.FLOATING_LIBRARY -> Color(0xFFFFD54F)
        MarioLevelTheme.AIRSHIP_ARMADA -> Color(0xFFFFAB40)
        MarioLevelTheme.OMEGA_CITADEL -> Color(0xFFFF1744)
        MarioLevelTheme.SHINOBI_ROOFTOPS -> Color(0xFFEF5350)
        MarioLevelTheme.MINE_RAIL_TUNNEL -> Color(0xFFFFCA28)
        MarioLevelTheme.MIDNIGHT_CIRCUS -> Color(0xFFFF5252)
        MarioLevelTheme.MAGNETIC_CITY -> Color(0xFF448AFF)
        MarioLevelTheme.POLAR_AURORA_PEAKS -> Color(0xFF69F0AE)
        MarioLevelTheme.TOY_BLOCK_TOWN -> Color(0xFFFFEB3B)
        MarioLevelTheme.HOURGLASS_SANDSTORM -> Color(0xFFFFB74D)
        MarioLevelTheme.SOLAR_CORE_REACTOR -> Color(0xFFFF6D00)
        MarioLevelTheme.COSMIC_EMPEROR_PALACE -> Color(0xFFE040FB)
    }
}

private fun difficultyAccent(difficulty: MarioDifficulty): Color = when (difficulty) {
    MarioDifficulty.EASY -> Color(0xFF69F0AE)
    MarioDifficulty.MEDIUM -> MarioGold
    MarioDifficulty.HARD -> Color(0xFFFF5252)
}

// =============================================================================
// 3. SKRIN SAVE GAME
// =============================================================================
@Composable
private fun MarioSaveGameScreen(
    uiState: MarioUiState,
    viewModel: MarioViewModel
) {
    val save = uiState.savedGame
    val df = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MarioSubHeader(title = "Simpan Permainan (Save Game)", onBack = { viewModel.openMenu() })

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.5.dp, if (save.exists) MarioGold else BorderGray),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (save.exists) "Slot Simpanan Aktif" else "Tiada Simpanan Lagi",
                    color = if (save.exists) MarioGold else PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                if (save.exists) {
                    val lvl = MarioLevels.getLevel(save.levelIndex)
                    Text("Tahap: World ${lvl.code} (${lvl.title})", color = PureWhite, fontSize = 13.sp)
                    Text("Skor: ${save.score}  •  Syiling: ${save.coins}  •  Nyawa: ${save.lives}", color = PureWhite, fontSize = 13.sp)
                    Text("Kuasa Semasa: ${save.power.label}", color = MarioGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (save.timestamp > 0L) {
                        Text("Disimpan pada: ${df.format(Date(save.timestamp))}", color = MutedText, fontSize = 11.sp)
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Button(
                        onClick = { viewModel.loadSavedGame() },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MarioGreen, contentColor = PureWhite)
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Muat & Sambung Permainan", fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { viewModel.resetSavedGame() },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MarioRed),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MarioRed)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Padam Simpanan", fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        text = "Semasa bermain, tekan ikon Pause (⏸) di bahagian atas dan pilih 'Simpan Permainan' untuk menyimpan kemajuan anda secara offline.",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = { viewModel.startFreshGame(0) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
                    ) {
                        Text("Mula World 1-1 Sekarang", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        uiState.saveNotice?.let { note ->
            Text(note, color = MarioGold, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

// =============================================================================
// 4. SKRIN TETAPAN KHAS SUPER MARIO (TEMA 1X MAIN + KESUKARAN + RESET 45 TAHAP)
// =============================================================================
@Composable
private fun MarioSettingsScreen(
    uiState: MarioUiState,
    viewModel: MarioViewModel
) {
    var nameInput by remember(uiState.playerName) { mutableStateOf(uiState.playerName) }
    var ctrlScale by remember(uiState.controlScale) { mutableIntStateOf(uiState.controlScale) }
    var bgmOn by remember(uiState.bgmEnabled) { mutableStateOf(uiState.bgmEnabled) }
    var showResetConfirm by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        MarioSubHeader(title = "Tetapan Super Mario", onBack = { viewModel.openMenu() })

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderGray),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = { Text("Nama Pemain") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Suis Tema Tahap 8-Bit (Sekali Main)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepSurface, RoundedCornerShape(10.dp))
                        .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                        .clickable { bgmOn = !bgmOn }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Tema Tahap 8-Bit (Sekali Main)",
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            text = if (bgmOn) {
                                "Hidup • Main 1 pusingan masa mula, ulang & masuk dunia baru"
                            } else {
                                "Dimatikan • Kesan bunyi (SFX) kekal aktif"
                            },
                            color = MutedText,
                            fontSize = 11.sp
                        )
                    }
                    Switch(
                        checked = bgmOn,
                        onCheckedChange = { bgmOn = it },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureBlack,
                            checkedTrackColor = MarioGold,
                            uncheckedThumbColor = PureWhite,
                            uncheckedTrackColor = BorderGray
                        )
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Tahap Kesukaran Permainan (Semua 45 Dunia)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MarioDifficulty.entries.forEach { diff ->
                            val selected = uiState.difficulty == diff
                            val diffCol = difficultyAccent(diff)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selected) diffCol else DeepSurface, RoundedCornerShape(8.dp))
                                    .border(1.dp, if (selected) diffCol else BorderGray, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setDifficulty(diff) }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = diff.label,
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                    Text(
                        text = "Boleh juga ditukar terus di sudut atas-kanan skrin permainan semasa bermain.",
                        color = MutedText,
                        fontSize = 11.sp
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Saiz Butang Kawalan (Telefon / Tab)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(0 to "Kecil", 1 to "Sederhana", 2 to "Besar").forEach { (idx, lbl) ->
                            val selected = ctrlScale == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selected) PureWhite else DeepSurface, RoundedCornerShape(8.dp))
                                    .border(1.dp, BorderGray, RoundedCornerShape(8.dp))
                                    .clickable { ctrlScale = idx }
                                    .padding(vertical = 9.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = lbl,
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                Button(
                    onClick = {
                        viewModel.saveMarioSettings(nameInput, ctrlScale, bgmOn)
                        viewModel.openMenu()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
                ) {
                    Text("Simpan Tetapan", fontWeight = FontWeight.Bold)
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderGray),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Kemajuan Buka Kunci Tahap", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text(
                    text = "Tahap terbuka sekarang: ${(uiState.maxUnlockedLevel + 1).coerceIn(1, MarioLevels.TOTAL_LEVELS)} / ${MarioLevels.TOTAL_LEVELS} (sehingga World ${MarioLevels.getLevel(uiState.maxUnlockedLevel).code})",
                    color = MarioGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                OutlinedButton(
                    onClick = { showResetConfirm = true },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(1.dp, MarioRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MarioRed)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Reset Kemajuan Tahap ke World 1-1", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                uiState.saveNotice?.let { note ->
                    Text(note, color = Color(0xFF69F0AE), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderGray),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Kawalan & Fizik 45 Dunia (1-1..5-9)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                Text("• Kiri / Kanan: Berlari dengan momentum klasik", color = MutedText, fontSize = 12.sp)
                Text("• Butang A (Lompat): Tekan sekejap lompat rendah, tahan untuk lompat tinggi", color = MutedText, fontSize = 12.sp)
                Text("• Butang B (Lari / Api): Tahan untuk pecut laju, tekan untuk tembak api (Fire Mario)", color = MutedText, fontSize = 12.sp)
                Text("• World 1 (1-1..1-9): Graviti Ringan (1-4), Angin Gurun (1-5), Ais Licin (1-6), Musuh Agresif (1-7), Rimba (1-8), Istana Lava 240s (1-9)", color = MutedText, fontSize = 11.sp)
                Text("• World 2 (2-1..2-9): Tekanan Air (2-1), Graviti Bulan (2-2), Naga 220s (2-3), Neon (2-4), Graviti Berat (2-5), Lumut Licin (2-6), Ribut 230s (2-7), Sakura (2-8), Galaksi 200s (2-9)", color = MutedText, fontSize = 11.sp)
                Text("• World 3 (3-1..3-9): Buluh (3-1), Beban Kuil (3-2), Karamel (3-3), Kapal Hantu (3-4), Gunung Berapi 230s (3-5), Ais Cermin (3-6), Sifar Masa (3-7), Kayangan (3-8), Maharaja Bayang 190s (3-9)", color = MutedText, fontSize = 11.sp)
                Text("• World 4 (4-1..4-9 • Medium): Cendawan Neon (4-1), Fosil Dino (4-2), Kereta Api Awan 230s (4-3), Atlantis (4-4), Makmal Tesla 220s (4-5), Origami (4-6), Pustaka Sihir 210s (4-7), Armada Udara 200s (4-8), Kubu Omega 180s (4-9)", color = MutedText, fontSize = 11.sp)
                Text("• World 5 (5-1..5-9 • Medium-Pro): Shinobi (5-1), Lombong Rel (5-2), Sarkas Malam (5-3), Kota Magnet (5-4), Aurora Kutub 210s (5-5), Blok Mainan (5-6), Ribut Pasir 200s (5-7), Teras Matahari 190s (5-8), Maharaja Kosmos 175s (5-9)", color = MutedText, fontSize = 11.sp)
            }
        }
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = CardSurface,
            title = { Text("Reset Kemajuan Tahap?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Semua tahap World 1-2 hingga 5-9 akan dikunci semula dan slot simpanan aktif akan dipadam. Teruskan?",
                    color = MutedText,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.resetUnlockedProgress()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MarioRed, contentColor = PureWhite)
                ) {
                    Text("Ya, Reset", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Batal", color = PureWhite)
                }
            }
        )
    }
}

@Composable
private fun MarioSubHeader(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(CardSurface, RoundedCornerShape(10.dp))
                .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = PureWhite, modifier = Modifier.size(20.dp))
        }
        Text(title, color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
    }
}

// =============================================================================
// 5. SKRIN PERMAINAN UTAMA (60FPS HD VECTOR GAMEPLAY)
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

                if (uiState.statusBanner == null && (uiState.isDevSandbox || uiState.levelDef.physics.badgeLabel != "Fizik Klasik")) {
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

                // Suis Kesukaran Terus di Skrin Permainan (Ketik untuk tukar MUDAH -> MEDIUM -> SUKAR secara live)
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

                uiState.statusBanner?.let { banner ->
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 24.dp, start = 14.dp, end = 14.dp)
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
                        // Kawalan Pantas Mod Ujian (Kebal Musuh + Tukar Kuasa + Tukar Dunia)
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

                        Button(
                            onClick = { showDevSwitchDialog = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = MarioGold, contentColor = PureBlack)
                        ) {
                            Icon(Icons.Default.ViewList, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Lompat ke Dunia Lain (1-1..5-9)", fontWeight = FontWeight.Bold)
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
                Text(if (uiState.isDevSandbox) "×∞" else "×${uiState.lives}", color = if (uiState.isDevSandbox) Color(0xFF69F0AE) else PureWhite, fontWeight = FontWeight.Bold, fontSize = 12.sp)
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
// ENJIN LUKISAN VEKTOR HD SUPER MARIO (45 TEMA DUNIA, PARALLAX, 3D SHADING)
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

        // 1. Latar Belakang Parallax Berwarna HD (45 Tema)
        drawWorldParallaxBackground(theme, camX, tilePx, uiState.animTime)

        // 2. Kesan dasar dunia (Lava/Magma, Lautan Awan, Arus Dasar Laut)
        when (theme) {
            MarioLevelTheme.LAVA_CASTLE,
            MarioLevelTheme.FINAL_FORTRESS,
            MarioLevelTheme.DRAGON_FORTRESS,
            MarioLevelTheme.VOLCANO_PEAK -> {
                val lavaTop = (MarioLevels.ROWS - 1.35f) * tilePx
                val speed = when (theme) {
                    MarioLevelTheme.DRAGON_FORTRESS -> 7.5f
                    MarioLevelTheme.VOLCANO_PEAK -> 7.2f
                    MarioLevelTheme.FINAL_FORTRESS -> 6.5f
                    else -> 5f
                }
                val wave = sin(uiState.animTime * speed) * (tilePx * 0.09f)
                val lavaColors = when (theme) {
                    MarioLevelTheme.DRAGON_FORTRESS -> listOf(Color(0xFFFFEA00), Color(0xFFFF1744), Color(0xFF4A001F))
                    MarioLevelTheme.VOLCANO_PEAK -> listOf(Color(0xFFFFF176), Color(0xFFFF5722), Color(0xFF6D1B07))
                    MarioLevelTheme.FINAL_FORTRESS -> listOf(Color(0xFFFFD740), Color(0xFFFF3D00), Color(0xFF7F0000))
                    else -> listOf(Color(0xFFFFAB00), Color(0xFFFF3D00), Color(0xFFB71C1C))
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
            MarioLevelTheme.DEEP_OCEAN -> {
                // Air gelap di dasar parit lautan
                val trenchTop = (MarioLevels.ROWS - 1.1f) * tilePx
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0x66006064), Color(0xCC001829))),
                    topLeft = Offset(0f, trenchTop),
                    size = Size(size.width, size.height - trenchTop + tilePx)
                )
            }
            MarioLevelTheme.ACID_SWAMP -> {
                // Tasik asid hijau berombak di dasar paya
                val acidTop = (MarioLevels.ROWS - 1.25f) * tilePx
                val wave = sin(uiState.animTime * 4.4f) * (tilePx * 0.08f)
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
                // Medan tenaga kosmik berdenyut di jurang galaksi
                val voidTop = (MarioLevels.ROWS - 1.25f) * tilePx
                val wave = sin(uiState.animTime * 6.2f) * (tilePx * 0.10f)
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xDDEA80FC), Color(0xDD6A1B9A), Color(0xFF1A0033))),
                    topLeft = Offset(0f, voidTop + wave),
                    size = Size(size.width, size.height - voidTop + tilePx)
                )
            }
            MarioLevelTheme.GHOST_SHIP -> {
                // Laut malam bergelora di bawah dek kapal lanun
                val seaTop = (MarioLevels.ROWS - 1.28f) * tilePx
                val wave = sin(uiState.animTime * 5.0f) * (tilePx * 0.12f)
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xDD00695C), Color(0xEE00332E), Color(0xFF001414))),
                    topLeft = Offset(0f, seaTop + wave),
                    size = Size(size.width, size.height - seaTop + tilePx)
                )
                drawLine(
                    color = Color(0xAA69F0AE),
                    start = Offset(0f, seaTop + wave + 2f),
                    end = Offset(size.width, seaTop + wave + 2f),
                    strokeWidth = 2.8f
                )
            }
            MarioLevelTheme.GOLDEN_SKY_BRIDGE -> {
                // Lautan awan senja emas di bawah jambatan kayangan
                val cloudFloorY = (MarioLevels.ROWS - 0.55f) * tilePx
                val span = tilePx * 4.5f
                val shift = (camX * tilePx * 0.5f) % span
                for (i in -1..((size.width / span).toInt() + 3)) {
                    val cx = i * span - shift
                    drawCircle(Color(0xCCFFE082), radius = tilePx * 1.4f, center = Offset(cx, cloudFloorY))
                    drawCircle(Color(0xDDFFF8E1), radius = tilePx * 1.15f, center = Offset(cx + tilePx * 1.8f, cloudFloorY + tilePx * 0.25f))
                }
            }
            MarioLevelTheme.SHADOW_THRONE -> {
                // Jurang api bayang ungu-merah gerhana
                val shadowTop = (MarioLevels.ROWS - 1.32f) * tilePx
                val wave = sin(uiState.animTime * 7.8f) * (tilePx * 0.11f)
                drawRect(
                    brush = Brush.verticalGradient(listOf(Color(0xEED500F9), Color(0xEE880E4F), Color(0xFF12001A))),
                    topLeft = Offset(0f, shadowTop + wave),
                    size = Size(size.width, size.height - shadowTop + tilePx)
                )
                drawLine(
                    color = Color(0xCCFF1744),
                    start = Offset(0f, shadowTop + wave + 2f),
                    end = Offset(size.width, shadowTop + wave + 2f),
                    strokeWidth = 3f
                )
            }
            MarioLevelTheme.CLOUD_RAIL_VIADUCT -> {
                // Lautan awan putih laju di bawah jejambat kereta api
                val cloudFloorY = (MarioLevels.ROWS - 0.55f) * tilePx
                val span = tilePx * 4.5f
                val shift = ((camX * tilePx * 0.5f) - uiState.animTime * 48f) % span
                for (i in -2..((size.width / span).toInt() + 4)) {
                    val cx = i * span - shift
                    drawCircle(Color(0xCCFFFFFF), radius = tilePx * 1.35f, center = Offset(cx, cloudFloorY))
                    drawCircle(Color(0xDDE3F2FD), radius = tilePx * 1.10f, center = Offset(cx + tilePx * 1.8f, cloudFloorY + tilePx * 0.22f))
                }
            }
            MarioLevelTheme.ATLANTIS_RUINS -> {
                // Air biru firus bercahaya di dasar runtuhan Atlantis
                val aquaTop = (MarioLevels.ROWS - 1.20f) * tilePx
                val wave = sin(uiState.animTime * 4.2f) * (tilePx * 0.08f)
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
                // Awan ribut senja gelap bergulung di bawah kapal udara
                val cloudFloorY = (MarioLevels.ROWS - 0.55f) * tilePx
                val span = tilePx * 4.6f
                val shift = ((camX * tilePx * 0.55f) + uiState.animTime * 40f) % span
                for (i in -1..((size.width / span).toInt() + 3)) {
                    val cx = i * span - shift
                    drawCircle(Color(0xCC37474F), radius = tilePx * 1.45f, center = Offset(cx, cloudFloorY))
                    drawCircle(Color(0xDD4E342E), radius = tilePx * 1.15f, center = Offset(cx + tilePx * 1.9f, cloudFloorY + tilePx * 0.25f))
                }
            }
            MarioLevelTheme.OMEGA_CITADEL -> {
                // Jurang plasma dimensi emas-merah-biru di Kubu Omega
                val omegaTop = (MarioLevels.ROWS - 1.32f) * tilePx
                val wave = sin(uiState.animTime * 8.2f) * (tilePx * 0.11f)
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
            MarioLevelTheme.SOLAR_CORE_REACTOR -> {
                // Lautan plasma suria menyala di bawah Reaktor Matahari
                val solarTop = (MarioLevels.ROWS - 1.35f) * tilePx
                val wave = sin(uiState.animTime * 8.6f) * (tilePx * 0.12f)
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
                // Jurang lohong hitam & cakera akresi emas-putih Istana Maharaja Kosmos
                val voidTop = (MarioLevels.ROWS - 1.34f) * tilePx
                val wave = sin(uiState.animTime * 7.6f) * (tilePx * 0.11f)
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

        // 3. Tiang Bendera & Istana Penamat di hujung tahap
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

        // 10. Zarah Percikan, Serpihan Bata, Syiling Pop, Kelip-kelip/Buih/Magma & Teks Skor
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
                    when {
                        (theme == MarioLevelTheme.DEEP_OCEAN ||
                            theme == MarioLevelTheme.ACID_SWAMP ||
                            theme == MarioLevelTheme.ATLANTIS_RUINS) && pt.noGravity -> {
                            drawCircle(col, radius = s * 0.65f, center = Offset(px, py), style = Stroke(width = 2.2f))
                        }
                        (theme == MarioLevelTheme.JUNGLE_NIGHT ||
                            theme == MarioLevelTheme.GALAXY_CORE ||
                            theme == MarioLevelTheme.GOLDEN_TEMPLE ||
                            theme == MarioLevelTheme.GOLDEN_SKY_BRIDGE ||
                            theme == MarioLevelTheme.SHADOW_THRONE ||
                            theme == MarioLevelTheme.GLOW_MUSHROOM_GARDEN ||
                            theme == MarioLevelTheme.FLOATING_LIBRARY ||
                            theme == MarioLevelTheme.OMEGA_CITADEL ||
                            theme == MarioLevelTheme.MINE_RAIL_TUNNEL ||
                            theme == MarioLevelTheme.POLAR_AURORA_PEAKS ||
                            theme == MarioLevelTheme.SOLAR_CORE_REACTOR ||
                            theme == MarioLevelTheme.COSMIC_EMPEROR_PALACE) && pt.noGravity -> {
                            drawCircle(col.copy(alpha = alpha * 0.4f), radius = s * 1.35f, center = Offset(px, py))
                            drawCircle(col, radius = s * 0.55f, center = Offset(px, py))
                        }
                        (theme == MarioLevelTheme.CYBER_CITY ||
                            theme == MarioLevelTheme.TIME_ZERO_ZONE ||
                            theme == MarioLevelTheme.TESLA_LAB ||
                            theme == MarioLevelTheme.MAGNETIC_CITY ||
                            theme == MarioLevelTheme.HOURGLASS_SANDSTORM) && pt.noGravity -> {
                            drawLine(
                                color = col,
                                start = Offset(px - s * 1.6f, py),
                                end = Offset(px + s * 1.6f, py),
                                strokeWidth = (s * 0.45f).coerceAtLeast(2f),
                                cap = StrokeCap.Round
                            )
                        }
                        (theme == MarioLevelTheme.CLOCKWORK_FACTORY ||
                            theme == MarioLevelTheme.CLOUD_RAIL_VIADUCT ||
                            theme == MarioLevelTheme.AIRSHIP_ARMADA) && pt.noGravity -> {
                            drawCircle(col.copy(alpha = alpha * 0.55f), radius = s * 0.9f, center = Offset(px, py))
                        }
                        theme == MarioLevelTheme.ORIGAMI_WORLD && pt.noGravity -> {
                            val tri = Path().apply {
                                moveTo(px, py - s * 0.72f)
                                lineTo(px + s * 0.78f, py + s * 0.52f)
                                lineTo(px - s * 0.68f, py + s * 0.36f)
                                close()
                            }
                            drawPath(tri, col)
                        }
                        (theme == MarioLevelTheme.THUNDER_TOWER || theme == MarioLevelTheme.GHOST_SHIP) && pt.noGravity -> {
                            drawLine(
                                color = col,
                                start = Offset(px, py),
                                end = Offset(px - s * 1.1f, py + s * 1.5f),
                                strokeWidth = 2.2f,
                                cap = StrokeCap.Round
                            )
                        }
                        (theme == MarioLevelTheme.SAKURA_GARDEN ||
                            theme == MarioLevelTheme.BAMBOO_VALLEY ||
                            theme == MarioLevelTheme.SHINOBI_ROOFTOPS) && pt.noGravity -> {
                            drawOval(col, Offset(px - s * 0.75f, py - s * 0.40f), Size(s * 1.5f, s * 0.80f))
                        }
                        (theme == MarioLevelTheme.CANDY_VILLAGE || theme == MarioLevelTheme.MIDNIGHT_CIRCUS) && pt.noGravity -> {
                            drawCircle(col, radius = s * 0.52f, center = Offset(px, py))
                        }
                        theme == MarioLevelTheme.DIAMOND_ICE_CAVE && pt.noGravity -> {
                            val d = Path().apply {
                                moveTo(px, py - s * 0.75f)
                                lineTo(px + s * 0.55f, py)
                                lineTo(px, py + s * 0.75f)
                                lineTo(px - s * 0.55f, py)
                                close()
                            }
                            drawPath(d, col)
                        }
                        else -> {
                            drawRect(col, Offset(px - s / 2f, py - s / 2f), Size(s, s))
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawMarioMenuBackdrop() {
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

private fun DrawScope.drawCloud(cx: Float, cy: Float, r: Float) {
    drawCircle(Color(0xDDFFFFFF), radius = r, center = Offset(cx, cy))
    drawCircle(Color(0xEEFFFFFF), radius = r * 1.25f, center = Offset(cx + r * 0.9f, cy - r * 0.25f))
    drawCircle(Color(0xDDFFFFFF), radius = r * 0.95f, center = Offset(cx + r * 1.8f, cy))
}

private fun DrawScope.drawWorldParallaxBackground(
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

        // WORLD 1-8: HUTAN RIMBA MALAM
        MarioLevelTheme.JUNGLE_NIGHT -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF031412), Color(0xFF0A2E26), Color(0xFF154D3E))),
                size = size
            )
            // Bulan purnama zamrud
            val moonX = size.width * 0.80f
            val moonY = tilePx * 2.2f
            drawCircle(Color(0x28C8E6C9), radius = tilePx * 2.6f, center = Offset(moonX, moonY))
            drawCircle(Color(0xEEF1F8E9), radius = tilePx * 1.05f, center = Offset(moonX, moonY))

            // Siluet pokok rimba tinggi parallax
            val treeSpan = tilePx * 10f
            val treeShift = (camX * tilePx * 0.34f) % treeSpan
            for (i in -1..5) {
                val tx = i * treeSpan - treeShift + tilePx * 1.5f
                val trunkW = tilePx * 1.15f
                val topY = if (i % 2 == 0) tilePx * 2.8f else tilePx * 3.8f
                drawRect(Color(0xFF0E2920), Offset(tx, topY), Size(trunkW, floorY - topY))
                // Kanopi rimba berlapis
                drawCircle(Color(0xFF144233), radius = tilePx * 2.1f, center = Offset(tx + trunkW * 0.5f, topY))
                drawCircle(Color(0xFF1B5E42), radius = tilePx * 1.6f, center = Offset(tx - tilePx * 0.6f, topY + tilePx * 0.6f))
                drawCircle(Color(0xFF1B5E42), radius = tilePx * 1.55f, center = Offset(tx + trunkW + tilePx * 0.5f, topY + tilePx * 0.6f))
            }
        }

        // WORLD 2-1: DASAR LAUTAN DALAM
        MarioLevelTheme.DEEP_OCEAN -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF004D66), Color(0xFF00334E), Color(0xFF001929))),
                size = size
            )
            // Pancaran cahaya matahari menembusi permukaan air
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
            // Terumbu karang & rumpai laut bergoyang parallax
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
                // Terumbu bulat
                drawCircle(Color(0x4426C6DA), radius = tilePx * 1.35f, center = Offset(bx + tilePx * 3.5f, floorY - tilePx * 0.4f))
                drawCircle(Color(0x44EC407A), radius = tilePx * 0.85f, center = Offset(bx + tilePx * 4.8f, floorY - tilePx * 0.2f))
            }
        }

        // WORLD 2-2: STESEN ANGKASA
        MarioLevelTheme.SPACE_STATION -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF03050F), Color(0xFF091026), Color(0xFF101C3D))),
                size = size
            )
            // Bintang berkelip parallax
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
            // Planet bercincin besar di langit angkasa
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
            // Struktur rangka stesen logam di kejauhan
            val strutSpan = tilePx * 12f
            val strutShift = (camX * tilePx * 0.30f) % strutSpan
            for (i in -1..4) {
                val gx = i * strutSpan - strutShift
                drawRect(Color(0x284FC3F7), Offset(gx, floorY - tilePx * 3.8f), Size(tilePx * 0.55f, tilePx * 3.8f))
                drawLine(Color(0x2280DEEA), Offset(gx, floorY - tilePx * 3.8f), Offset(gx + strutSpan, floorY - tilePx * 3.8f), strokeWidth = 2f)
            }
        }

        // WORLD 2-3: KUBU NAGA GELAP
        MarioLevelTheme.DRAGON_FORTRESS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF09000E), Color(0xFF28051E), Color(0xFF6E0B14))),
                size = size
            )
            // Kilat ribut halus sekali-sekala
            val flashPhase = sin(animTime * 1.7f) * sin(animTime * 5.3f)
            if (flashPhase > 0.88f) {
                drawRect(Color(0x22FFE082), size = size)
            }
            // Tiang obsidian berjalur emas & mata naga menyala di latar
            val span = tilePx * 10f
            val shift = (camX * tilePx * 0.38f) % span
            val pulse = 0.5f + 0.4f * sin(animTime * 6.0f)
            for (i in -1..5) {
                val px = i * span - shift
                drawRect(Color(0x8808040C), Offset(px, 0f), Size(tilePx * 2.1f, floorY))
                drawLine(Color(0x66FFD54F), Offset(px + tilePx * 0.25f, 0f), Offset(px + tilePx * 0.25f, floorY), strokeWidth = 2f)
                drawLine(Color(0x66FF1744), Offset(px + tilePx * 1.9f, 0f), Offset(px + tilePx * 1.9f, floorY), strokeWidth = 2.2f)
                // Cahaya obor naga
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

        // WORLD 2-4: BANDAR NEON SIBER
        MarioLevelTheme.CYBER_CITY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF060518), Color(0xFF120C36), Color(0xFF28114A))),
                size = size
            )
            // Garisan ufuk grid neon
            val horizonY = floorY - tilePx * 2.2f
            drawLine(Color(0x6600E5FF), Offset(0f, horizonY), Offset(size.width, horizonY), strokeWidth = 2.2f)
            drawLine(Color(0x44FF4081), Offset(0f, horizonY + tilePx * 0.7f), Offset(size.width, horizonY + tilePx * 0.7f), strokeWidth = 1.6f)

            // Siluet bangunan pencakar langit + tingkap neon parallax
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

        // WORLD 2-5: KILANG GEAR TEMBAGA
        MarioLevelTheme.CLOCKWORK_FACTORY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1C120B), Color(0xFF332014), Color(0xFF4A2E1A))),
                size = size
            )
            // Paip wap menegak + roda gear tembaga berputar parallax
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

        // WORLD 2-6: PAYA ASID BERKABUT
        MarioLevelTheme.ACID_SWAMP -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0A1A0E), Color(0xFF17331C), Color(0xFF244D23))),
                size = size
            )
            // Jalur kabus hijau terapung
            val fogWave = sin(animTime * 1.3f) * tilePx * 0.28f
            drawOval(
                color = Color(0x2A76FF03),
                topLeft = Offset(-tilePx * 2f, floorY - tilePx * 3.8f + fogWave),
                size = Size(size.width + tilePx * 4f, tilePx * 2.8f)
            )
            // Pokok paya mati berliku parallax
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

        // WORLD 2-7: MENARA RIBUT PETIR
        MarioLevelTheme.THUNDER_TOWER -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF070D1A), Color(0xFF13223D), Color(0xFF21375C))),
                size = size
            )
            // Kilat petir menyambar sekali-sekala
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
            // Awan ribut gelap di langit atas
            val cSpan = tilePx * 10f
            val cShift = ((camX * tilePx * 0.20f) + animTime * 22f) % cSpan
            for (i in -1..5) {
                val cx = i * cSpan - cShift
                drawCircle(Color(0xAA0C1526), radius = tilePx * 1.6f, center = Offset(cx, tilePx * 1.0f))
                drawCircle(Color(0xAA14233C), radius = tilePx * 1.3f, center = Offset(cx + tilePx * 1.8f, tilePx * 1.3f))
            }
            // Menara batu tinggi di kejauhan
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

        // WORLD 2-8: TAMAN SAKURA SENJA
        MarioLevelTheme.SAKURA_GARDEN -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF4A1942), Color(0xFFC25975), Color(0xFFFFCBA4))),
                size = size
            )
            // Matahari senja besar
            val sunX = size.width * 0.72f
            val sunY = tilePx * 4.2f
            drawCircle(Color(0x33FFE082), radius = tilePx * 2.9f, center = Offset(sunX, sunY))
            drawCircle(Color(0xEEFFF59D), radius = tilePx * 1.55f, center = Offset(sunX, sunY))

            // Gunung Fuji senja parallax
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
            // Pokok sakura merah jambu parallax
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

        // WORLD 2-9: TERAS GALAKSI AKHIR
        MarioLevelTheme.GALAXY_CORE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF060014), Color(0xFF1E0538), Color(0xFF420A5E))),
                size = size
            )
            // Pusaran Teras Galaksi di langit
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
            // Bintang galaksi berkelip warna-warni parallax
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

        // WORLD 3-1: LEMBAH BULUH BERKABUS
        MarioLevelTheme.BAMBOO_VALLEY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0A2E22), Color(0xFF1E5C45), Color(0xFF66A88A))),
                size = size
            )
            // Kabus pagi zamrud di kaki lembah
            val mistWave = sin(animTime * 1.1f) * tilePx * 0.25f
            drawOval(
                color = Color(0x30E8F5E9),
                topLeft = Offset(-tilePx * 2f, floorY - tilePx * 3.2f + mistWave),
                size = Size(size.width + tilePx * 4f, tilePx * 2.6f)
            )
            // Batang buluh tinggi beruas parallax
            val bSpan = tilePx * 7.5f
            val bShift = (camX * tilePx * 0.34f) % bSpan
            for (i in -1..7) {
                val bx = i * bSpan - bShift + tilePx * 1.2f
                val sway = sin(animTime * 1.6f + i) * tilePx * 0.14f
                val stalkW = tilePx * (if (i % 2 == 0) 0.52f else 0.38f)
                val stalkCol = if (i % 2 == 0) Color(0xFF2E7D32) else Color(0xFF1B5E20)
                drawRect(stalkCol, Offset(bx + sway * 0.5f, 0f), Size(stalkW, floorY))
                // Ruas-ruas buluh
                for (seg in 1..6) {
                    val sy = seg * tilePx * 1.85f
                    if (sy < floorY) {
                        drawLine(
                            color = Color(0xFF81C784),
                            start = Offset(bx + sway * 0.5f - 2f, sy),
                            end = Offset(bx + sway * 0.5f + stalkW + 2f, sy),
                            strokeWidth = 2.6f
                        )
                    }
                }
                // Rumpun daun buluh di atas
                drawOval(Color(0xAA43A047), Offset(bx - tilePx * 0.8f + sway, tilePx * 1.8f), Size(tilePx * 1.6f, tilePx * 0.48f))
                drawOval(Color(0xAA66BB6A), Offset(bx + stalkW * 0.5f + sway, tilePx * 2.6f), Size(tilePx * 1.5f, tilePx * 0.44f))
            }
        }

        // WORLD 3-2: KUIL EMAS PURBA
        MarioLevelTheme.GOLDEN_TEMPLE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF140D05), Color(0xFF2C1E0C), Color(0xFF473114))),
                size = size
            )
            // Tiang kuil purba berukir emas + obor api biru parallax
            val pSpan = tilePx * 11f
            val pShift = (camX * tilePx * 0.30f) % pSpan
            val torchPulse = 0.55f + 0.35f * sin(animTime * 5.8f)
            for (i in -1..5) {
                val px = i * pSpan - pShift
                drawRect(Color(0xFF3A2710), Offset(px, 0f), Size(tilePx * 2.2f, floorY))
                drawRect(Color(0x66FFD54F), Offset(px + tilePx * 0.2f, 0f), Size(tilePx * 0.16f, floorY))
                drawRect(Color(0x66FFD54F), Offset(px + tilePx * 1.84f, 0f), Size(tilePx * 0.16f, floorY))
                // Gerbang ukiran emas di antara tiang
                drawRect(Color(0x28FFD54F), Offset(px + tilePx * 3.6f, floorY - tilePx * 5.0f), Size(tilePx * 3.8f, tilePx * 5.0f))
                // Obor api biru menyala
                val tx = px + tilePx * 5.5f
                val ty = tilePx * 4.5f
                drawCircle(Color(0xFF40C4FF).copy(alpha = torchPulse * 0.45f), radius = tilePx * 1.45f, center = Offset(tx, ty))
                drawCircle(Color(0xFF80D8FF).copy(alpha = torchPulse * 0.85f), radius = tilePx * 0.48f, center = Offset(tx, ty))
            }
        }

        // WORLD 3-3: KAMPUNG GULA-GULA
        MarioLevelTheme.CANDY_VILLAGE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFFFB2D9), Color(0xFFFFD8EC), Color(0xFFB3E5FC))),
                size = size
            )
            // Awan gula kapas pastel
            val cSpan = tilePx * 13f
            val cShift = ((camX * tilePx * 0.18f) + animTime * 10f) % cSpan
            for (i in -1..4) {
                val cx = i * cSpan - cShift + tilePx * 2f
                val cy = if (i % 2 == 0) tilePx * 2.1f else tilePx * 3.3f
                drawCircle(Color(0xDDFFF0F6), radius = tilePx * 0.85f, center = Offset(cx, cy))
                drawCircle(Color(0xEEFFFFFF), radius = tilePx * 1.05f, center = Offset(cx + tilePx * 0.8f, cy - tilePx * 0.2f))
                drawCircle(Color(0xDDFFF0F6), radius = tilePx * 0.80f, center = Offset(cx + tilePx * 1.6f, cy))
            }
            // Bukit kek beraising + pokok lolipop parallax
            val hSpan = tilePx * 15f
            val hShift = (camX * tilePx * 0.36f) % hSpan
            for (i in -1..4) {
                val hx = i * hSpan - hShift
                val cake = Path().apply {
                    moveTo(hx, floorY)
                    quadraticTo(hx + hSpan * 0.45f, floorY - tilePx * 5.0f, hx + hSpan * 0.90f, floorY)
                    close()
                }
                drawPath(cake, if (i % 2 == 0) Color(0xFFF48FB1) else Color(0xFFCE93D8))
                // Pokok lolipop
                val lx = hx + tilePx * 2.6f
                val ly = floorY - tilePx * 3.6f
                drawRect(PureWhite, Offset(lx - tilePx * 0.12f, ly), Size(tilePx * 0.24f, tilePx * 3.6f))
                val lolliCol = if (i % 2 == 0) Color(0xFFFF4081) else Color(0xFF29B6F6)
                drawCircle(lolliCol, radius = tilePx * 0.95f, center = Offset(lx, ly))
                drawCircle(PureWhite, radius = tilePx * 0.55f, center = Offset(lx, ly), style = Stroke(width = 3.5f))
            }
        }

        // WORLD 3-4: KAPAL HANTU LANUN
        MarioLevelTheme.GHOST_SHIP -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF030B14), Color(0xFF0A1F2E), Color(0xFF103642))),
                size = size
            )
            // Bulan sabit hantu di langit malam
            val moonX = size.width * 0.78f
            val moonY = tilePx * 2.4f
            drawCircle(Color(0x3369F0AE), radius = tilePx * 2.4f, center = Offset(moonX, moonY))
            drawCircle(Color(0xDDE0F2F1), radius = tilePx * 1.15f, center = Offset(moonX, moonY))
            drawCircle(Color(0xFF071521), radius = tilePx * 0.98f, center = Offset(moonX + tilePx * 0.42f, moonY - tilePx * 0.15f))

            // Tiang layar koyak & tanglung hijau parallax
            val mSpan = tilePx * 14f
            val mShift = (camX * tilePx * 0.30f) % mSpan
            val lanternPulse = 0.60f + 0.35f * sin(animTime * 4.5f)
            for (i in -1..4) {
                val mx = i * mSpan - mShift + tilePx * 3f
                // Tiang layar kayu gelap
                drawRect(Color(0xFF1B120D), Offset(mx, tilePx * 1.2f), Size(tilePx * 0.65f, floorY - tilePx * 1.2f))
                drawRect(Color(0xFF1B120D), Offset(mx - tilePx * 2.8f, tilePx * 3.0f), Size(tilePx * 6.2f, tilePx * 0.35f))
                // Layar koyak kelabu kehijauan
                val sail = Path().apply {
                    moveTo(mx - tilePx * 2.5f, tilePx * 3.35f)
                    lineTo(mx + tilePx * 3.1f, tilePx * 3.35f)
                    lineTo(mx + tilePx * 2.4f, tilePx * 7.8f)
                    lineTo(mx + tilePx * 0.6f, tilePx * 6.9f)
                    lineTo(mx - tilePx * 1.0f, tilePx * 8.1f)
                    lineTo(mx - tilePx * 2.2f, tilePx * 6.8f)
                    close()
                }
                drawPath(sail, Color(0x5537474F))
                // Tanglung hijau menyala tergantung di palang layar
                val lx = mx + tilePx * 2.9f
                val ly = tilePx * 4.2f
                drawCircle(Color(0xFF69F0AE).copy(alpha = lanternPulse * 0.45f), radius = tilePx * 1.15f, center = Offset(lx, ly))
                drawCircle(Color(0xFFB9F6CA).copy(alpha = lanternPulse), radius = tilePx * 0.32f, center = Offset(lx, ly))
            }
        }

        // WORLD 3-5: PUNCAK GUNUNG BERAPI
        MarioLevelTheme.VOLCANO_PEAK -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF140505), Color(0xFF3E1008), Color(0xFF7A220B))),
                size = size
            )
            // Gunung berapi meletus dengan aliran lahar menyala parallax
            val vSpan = tilePx * 18f
            val vShift = (camX * tilePx * 0.24f) % vSpan
            val eruptGlow = 0.55f + 0.40f * sin(animTime * 5.0f)
            for (i in -1..3) {
                val vx = i * vSpan - vShift
                val peakX = vx + tilePx * 7.5f
                val peakY = floorY - tilePx * 7.0f
                // Cahaya letusan kawah
                drawCircle(Color(0xFFFF5722).copy(alpha = eruptGlow * 0.45f), radius = tilePx * 2.8f, center = Offset(peakX, peakY))
                drawCircle(Color(0xFFFFD54F).copy(alpha = eruptGlow * 0.65f), radius = tilePx * 1.2f, center = Offset(peakX, peakY))
                // Badan gunung berapi
                val volc = Path().apply {
                    moveTo(vx, floorY)
                    lineTo(peakX - tilePx * 1.2f, peakY)
                    lineTo(peakX + tilePx * 1.2f, peakY)
                    lineTo(vx + tilePx * 15f, floorY)
                    close()
                }
                drawPath(volc, Color(0xFF2B0E0A))
                // Sungai lahar mengalir turun di lereng
                val stream = Path().apply {
                    moveTo(peakX - tilePx * 0.4f, peakY)
                    lineTo(peakX + tilePx * 0.4f, peakY)
                    lineTo(peakX + tilePx * 1.4f, floorY)
                    lineTo(peakX - tilePx * 0.6f, floorY)
                    close()
                }
                drawPath(stream, Color(0xBBFF5722))
            }
        }

        // WORLD 3-6: GUA BERLIAN AIS
        MarioLevelTheme.DIAMOND_ICE_CAVE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF041424), Color(0xFF0B2F4A), Color(0xFF154E70))),
                size = size
            )
            // Stalaktit ais di siling & kluster berlian ais berkilau parallax
            val cSpan = tilePx * 11f
            val cShift = (camX * tilePx * 0.30f) % cSpan
            val gleam = 0.55f + 0.40f * sin(animTime * 3.8f)
            for (i in -1..5) {
                val cx = i * cSpan - cShift + tilePx * 1.5f
                // Stalaktit ais tergantung dari atas
                val icicle = Path().apply {
                    moveTo(cx, 0f)
                    lineTo(cx + tilePx * 1.2f, 0f)
                    lineTo(cx + tilePx * 0.6f, tilePx * 3.2f)
                    close()
                }
                drawPath(icicle, Color(0x5584FFFF))
                // Kluster berlian besar di latar bawah
                val gem = Path().apply {
                    moveTo(cx + tilePx * 3.0f, floorY)
                    lineTo(cx + tilePx * 3.9f, floorY - tilePx * 4.2f)
                    lineTo(cx + tilePx * 4.8f, floorY)
                    close()
                }
                drawPath(gem, Color(0x4400E5FF))
                drawPath(gem, Color(0xFF84FFFF).copy(alpha = gleam), style = Stroke(width = 2.6f))
            }
        }

        // WORLD 3-7: ZON SIFAR MASA
        MarioLevelTheme.TIME_ZERO_ZONE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF060B24), Color(0xFF10224F), Color(0xFF2A3B6E))),
                size = size
            )
            // Jam dimensi gergasi berputar di langit ruang masa
            val cSpan = tilePx * 15f
            val cShift = (camX * tilePx * 0.22f) % cSpan
            for (i in -1..3) {
                val cx = i * cSpan - cShift + tilePx * 6.5f
                val cy = tilePx * 4.6f
                val r = tilePx * 2.5f
                drawCircle(Color(0x2240C4FF), radius = r * 1.15f, center = Offset(cx, cy))
                drawCircle(Color(0x88FFD54F), radius = r, center = Offset(cx, cy), style = Stroke(width = 3.2f))
                drawCircle(Color(0x5540C4FF), radius = r * 0.78f, center = Offset(cx, cy), style = Stroke(width = 2.0f))
                // Jarum jam & minit bergerak
                val minAng = animTime * 1.8f + i
                val hrAng = animTime * 0.35f + i
                drawLine(
                    color = Color(0xDDFFD54F),
                    start = Offset(cx, cy),
                    end = Offset(cx + cos(minAng) * (r * 0.80f), cy + sin(minAng) * (r * 0.80f)),
                    strokeWidth = 3f,
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = Color(0xDD80D8FF),
                    start = Offset(cx, cy),
                    end = Offset(cx + cos(hrAng) * (r * 0.52f), cy + sin(hrAng) * (r * 0.52f)),
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }
        }

        // WORLD 3-8: JAMBATAN LANGIT EMAS
        MarioLevelTheme.GOLDEN_SKY_BRIDGE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF3E1F47), Color(0xFFD97724), Color(0xFFFFE082))),
                size = size
            )
            // Pancaran cahaya suria kayangan
            val sunX = size.width * 0.52f
            val sunY = tilePx * 3.0f
            drawCircle(Color(0x38FFF59D), radius = tilePx * 3.8f, center = Offset(sunX, sunY))
            drawCircle(Color(0xDDFFFDE7), radius = tilePx * 1.5f, center = Offset(sunX, sunY))

            // Menara kota kayangan emas di atas awan parallax
            val tSpan = tilePx * 14f
            val tShift = (camX * tilePx * 0.26f) % tSpan
            for (i in -1..4) {
                val tx = i * tSpan - tShift + tilePx * 2f
                drawRect(Color(0x77FFE082), Offset(tx, floorY - tilePx * 5.2f), Size(tilePx * 2.2f, tilePx * 5.2f))
                val dome = Path().apply {
                    moveTo(tx - tilePx * 0.2f, floorY - tilePx * 5.2f)
                    lineTo(tx + tilePx * 1.1f, floorY - tilePx * 7.4f)
                    lineTo(tx + tilePx * 2.4f, floorY - tilePx * 5.2f)
                    close()
                }
                drawPath(dome, Color(0xAAFFD54F))
                drawCloud(tx + tilePx * 1.1f, floorY - tilePx * 1.3f, tilePx * 1.05f)
            }
        }

        // WORLD 3-9: TAKHTA MAHARAJA BAYANG
        MarioLevelTheme.SHADOW_THRONE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF050008), Color(0xFF1F032B), Color(0xFF4A0726))),
                size = size
            )
            // Bulan gerhana merah gergasi di langit takhta
            val moonX = size.width * 0.70f
            val moonY = tilePx * 3.5f
            val eclipsePulse = 1f + sin(animTime * 2.8f) * 0.06f
            drawCircle(Color(0x55FF1744), radius = tilePx * 3.3f * eclipsePulse, center = Offset(moonX, moonY))
            drawCircle(Color(0xDDFF1744), radius = tilePx * 2.0f, center = Offset(moonX, moonY))
            drawCircle(Color(0xFF090010), radius = tilePx * 1.72f, center = Offset(moonX, moonY))

            // Kilat ungu Maharaja Bayang sekali-sekala
            val flashPhase = sin(animTime * 2.3f) * sin(animTime * 7.1f)
            if (flashPhase > 0.87f) {
                drawRect(Color(0x28EA80FC), size = size)
                val boltX = size.width * 0.34f
                val bolt = Path().apply {
                    moveTo(boltX, 0f)
                    lineTo(boltX + tilePx * 0.7f, tilePx * 2.8f)
                    lineTo(boltX - tilePx * 0.3f, tilePx * 3.4f)
                    lineTo(boltX + tilePx * 0.9f, tilePx * 6.8f)
                }
                drawPath(bolt, Color(0xEEF3E5F5), style = Stroke(width = 4f))
            }

            // Menara runcing istana bayang gelap parallax
            val sSpan = tilePx * 11f
            val sShift = (camX * tilePx * 0.36f) % sSpan
            for (i in -1..5) {
                val sx = i * sSpan - sShift
                drawRect(Color(0xAA0C0214), Offset(sx, floorY - tilePx * 6.0f), Size(tilePx * 2.4f, tilePx * 6.0f))
                val spire = Path().apply {
                    moveTo(sx - tilePx * 0.25f, floorY - tilePx * 6.0f)
                    lineTo(sx + tilePx * 1.2f, floorY - tilePx * 8.6f)
                    lineTo(sx + tilePx * 2.65f, floorY - tilePx * 6.0f)
                    close()
                }
                drawPath(spire, Color(0xCC0C0214))
                drawLine(Color(0x66D500F9), Offset(sx + tilePx * 1.2f, floorY - tilePx * 8.6f), Offset(sx + tilePx * 1.2f, floorY), strokeWidth = 2f)
            }
        }

        // WORLD 4-1: TAMAN CENDAWAN BERCAHAYA
        MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0A0E2B), Color(0xFF1D1B54), Color(0xFF392878))),
                size = size
            )
            // Cendawan gergasi neon bercahaya parallax
            val mSpan = tilePx * 11f
            val mShift = (camX * tilePx * 0.34f) % mSpan
            val glow = 0.60f + 0.35f * sin(animTime * 3.4f)
            for (i in -1..5) {
                val mx = i * mSpan - mShift + tilePx * 2f
                val stemH = tilePx * (if (i % 2 == 0) 4.6f else 3.4f)
                val capW = tilePx * (if (i % 2 == 0) 4.2f else 3.2f)
                val capCol = if (i % 2 == 0) Color(0xFF00B8D4) else Color(0xFFAA00FF)
                val spotCol = if (i % 2 == 0) Color(0xFF84FFFF) else Color(0xFFEA80FC)
                // Batang cendawan
                drawRect(Color(0xAA4A3B7C), Offset(mx + capW * 0.35f, floorY - stemH), Size(capW * 0.30f, stemH))
                // Aura cahaya bawah tudung
                drawCircle(capCol.copy(alpha = glow * 0.25f), radius = capW * 0.72f, center = Offset(mx + capW * 0.5f, floorY - stemH))
                // Tudung cendawan neon
                drawOval(capCol.copy(alpha = 0.85f), Offset(mx, floorY - stemH - tilePx * 1.4f), Size(capW, tilePx * 2.1f))
                // Bintik-bintik bercahaya pada tudung
                drawCircle(spotCol.copy(alpha = glow), radius = tilePx * 0.28f, center = Offset(mx + capW * 0.30f, floorY - stemH - tilePx * 0.55f))
                drawCircle(spotCol.copy(alpha = glow), radius = tilePx * 0.22f, center = Offset(mx + capW * 0.66f, floorY - stemH - tilePx * 0.65f))
                drawCircle(spotCol.copy(alpha = glow), radius = tilePx * 0.18f, center = Offset(mx + capW * 0.50f, floorY - stemH - tilePx * 1.05f))
            }
        }

        // WORLD 4-2: LEMBAH FOSIL DINO
        MarioLevelTheme.DINO_FOSSIL_VALLEY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF3E180A), Color(0xFFA8421B), Color(0xFFE6995C))),
                size = size
            )
            // Matahari prasejarah besar
            val sunX = size.width * 0.76f
            val sunY = tilePx * 2.8f
            drawCircle(Color(0x33FFD180), radius = tilePx * 3.0f, center = Offset(sunX, sunY))
            drawCircle(Color(0xDDFFE0B2), radius = tilePx * 1.45f, center = Offset(sunX, sunY))

            // Tebing mesa batu merah + tulang rusuk dinosaur gergasi parallax
            val dSpan = tilePx * 16f
            val dShift = (camX * tilePx * 0.28f) % dSpan
            for (i in -1..3) {
                val dx = i * dSpan - dShift
                // Tebing batu merah
                val mesa = Path().apply {
                    moveTo(dx, floorY)
                    lineTo(dx + tilePx * 1.8f, floorY - tilePx * 4.8f)
                    lineTo(dx + tilePx * 8.2f, floorY - tilePx * 4.8f)
                    lineTo(dx + tilePx * 10.2f, floorY)
                    close()
                }
                drawPath(mesa, Color(0xFF6D2B17))
                // Gerbang tulang rusuk fosil dino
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

        // WORLD 4-3: JEJAMBAT KERETA API AWAN
        MarioLevelTheme.CLOUD_RAIL_VIADUCT -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1565C0), Color(0xFF42A5F5), Color(0xFFBBDEFB))),
                size = size
            )
            // Awan tinggi bergerak laju ke belakang (rasa pecutan ekspres)
            val cSpan = tilePx * 12f
            val cShift = ((camX * tilePx * 0.22f) - animTime * 36f) % cSpan
            for (i in -2..5) {
                val cx = i * cSpan - cShift + tilePx * 2f
                val cy = if (i % 2 == 0) tilePx * 1.8f else tilePx * 3.1f
                drawCloud(cx, cy, tilePx * 0.88f)
            }
            // Struktur jejambat besi melengkung & gerabak kereta api latar parallax
            val vSpan = tilePx * 11f
            val vShift = (camX * tilePx * 0.36f) % vSpan
            for (i in -1..5) {
                val vx = i * vSpan - vShift
                // Tiang batu & keluli jejambat
                drawRect(Color(0xAA455A64), Offset(vx, floorY - tilePx * 4.2f), Size(tilePx * 1.5f, tilePx * 4.2f))
                drawRect(Color(0xBB37474F), Offset(vx, floorY - tilePx * 4.4f), Size(vSpan, tilePx * 0.55f))
                // Gerabak ekspres siluet di atas jejambat latar
                drawRect(Color(0x99263238), Offset(vx + tilePx * 2.0f, floorY - tilePx * 6.0f), Size(tilePx * 6.5f, tilePx * 1.6f))
                // Tingkap kuning gerabak
                for (w in 0..3) {
                    drawRect(Color(0xAAFFE082), Offset(vx + tilePx * (2.5f + w * 1.45f), floorY - tilePx * 5.6f), Size(tilePx * 0.85f, tilePx * 0.55f))
                }
            }
        }

        // WORLD 4-4: RUNTUHAN ATLANTIS PURBA
        MarioLevelTheme.ATLANTIS_RUINS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF004D57), Color(0xFF007978), Color(0xFF002E38))),
                size = size
            )
            // Pancaran cahaya firus menembusi air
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
            // Tiang marmar purba retak & obelisk emas Atlantis parallax
            val pSpan = tilePx * 12f
            val pShift = (camX * tilePx * 0.34f) % pSpan
            for (i in -1..5) {
                val px = i * pSpan - pShift + tilePx * 1.5f
                val h = tilePx * (if (i % 2 == 0) 6.4f else 4.2f)
                drawRect(Color(0x88B2DFDB), Offset(px, floorY - h), Size(tilePx * 1.7f, h))
                drawRect(Color(0xAAE0F2F1), Offset(px - tilePx * 0.25f, floorY - h), Size(tilePx * 2.2f, tilePx * 0.55f))
                // Obelisk emas bersinar di antara tiang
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

        // WORLD 4-5: MAKMAL ELEKTRIK TESLA
        MarioLevelTheme.TESLA_LAB -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF060B18), Color(0xFF0E1B33), Color(0xFF172B4D))),
                size = size
            )
            // Gegelung Tesla gergasi & percikan arka kilat biru parallax
            val tSpan = tilePx * 12f
            val tShift = (camX * tilePx * 0.32f) % tSpan
            val zap = sin(animTime * 7.4f) * sin(animTime * 3.1f)
            for (i in -1..4) {
                val tx = i * tSpan - tShift + tilePx * 3f
                val topY = floorY - tilePx * 6.2f
                // Badan gegelung tembaga-keluli
                drawRect(Color(0xFF263238), Offset(tx - tilePx * 0.55f, topY + tilePx * 0.8f), Size(tilePx * 1.1f, floorY - topY))
                for (ring in 0..4) {
                    val ry = topY + tilePx * (1.3f + ring * 0.85f)
                    drawLine(Color(0xFFD48B45), Offset(tx - tilePx * 0.85f, ry), Offset(tx + tilePx * 0.85f, ry), strokeWidth = 3.5f)
                }
                // Sfera pengumpul cas di puncak gegelung
                drawCircle(Color(0x4400E5FF), radius = tilePx * 1.55f, center = Offset(tx, topY))
                drawCircle(Color(0xFF90A4AE), radius = tilePx * 0.78f, center = Offset(tx, topY))
                drawCircle(Color(0xCC84FFFF), radius = tilePx * 0.35f, center = Offset(tx, topY))
                // Arka elektrik melompat ke gegelung sebelah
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

        // WORLD 4-6: DUNIA KERTAS ORIGAMI
        MarioLevelTheme.ORIGAMI_WORLD -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFFB3E5FC), Color(0xFFE1F5FE), Color(0xFFFFF8E1))),
                size = size
            )
            // Garisan lipatan kertas halus di langit
            drawLine(Color(0x280288D1), Offset(0f, tilePx * 3.8f), Offset(size.width, tilePx * 3.8f), strokeWidth = 2f)
            // Gunung segi tiga lipatan kertas & pokok origami parallax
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
                // Pokok kertas lipat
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

        // WORLD 4-7: PERPUSTAKAAN SIHIR TERAPUNG
        MarioLevelTheme.FLOATING_LIBRARY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0E0921), Color(0xFF211640), Color(0xFF3A245C))),
                size = size
            )
            // Rak buku gergasi menjulang & lilin terapung parallax
            val lSpan = tilePx * 10f
            val lShift = (camX * tilePx * 0.30f) % lSpan
            val flicker = 0.65f + 0.30f * sin(animTime * 6.4f)
            for (i in -1..5) {
                val lx = i * lSpan - lShift
                // Rak buku kayu gelap
                drawRect(Color(0xFF2A1914), Offset(lx, 0f), Size(tilePx * 4.2f, floorY))
                for (shelf in 1..5) {
                    val sy = shelf * tilePx * 2.0f
                    if (sy < floorY) {
                        drawRect(Color(0xFF4E342E), Offset(lx, sy), Size(tilePx * 4.2f, tilePx * 0.25f))
                        // Deretan buku warna-warni
                        drawRect(Color(0xAAAB47BC), Offset(lx + tilePx * 0.3f, sy - tilePx * 1.1f), Size(tilePx * 0.6f, tilePx * 1.1f))
                        drawRect(Color(0xAA42A5F5), Offset(lx + tilePx * 1.1f, sy - tilePx * 1.3f), Size(tilePx * 0.7f, tilePx * 1.3f))
                        drawRect(Color(0xAAFFB300), Offset(lx + tilePx * 2.0f, sy - tilePx * 1.0f), Size(tilePx * 0.6f, tilePx * 1.0f))
                        drawRect(Color(0xAAEF5350), Offset(lx + tilePx * 2.8f, sy - tilePx * 1.2f), Size(tilePx * 0.7f, tilePx * 1.2f))
                    }
                }
                // Lilin sihir terapung di antara rak
                val cx = lx + tilePx * 6.8f
                val cy = tilePx * (3.2f + (i % 2) * 1.4f) + sin(animTime * 2.2f + i) * tilePx * 0.25f
                drawRect(Color(0xFFFFF8E1), Offset(cx - tilePx * 0.16f, cy), Size(tilePx * 0.32f, tilePx * 1.1f))
                drawCircle(Color(0xFFFFD54F).copy(alpha = flicker * 0.45f), radius = tilePx * 0.95f, center = Offset(cx, cy - tilePx * 0.2f))
                drawCircle(Color(0xFFFFF59D).copy(alpha = flicker), radius = tilePx * 0.28f, center = Offset(cx, cy - tilePx * 0.2f))
            }
        }

        // WORLD 4-8: ARMADA KAPAL UDARA
        MarioLevelTheme.AIRSHIP_ARMADA -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF1A1226), Color(0xFF5D261D), Color(0xFFD86B27))),
                size = size
            )
            // Kapal perang udara gergasi di langit ribut dengan kipas berputar parallax
            val aSpan = tilePx * 18f
            val aShift = (camX * tilePx * 0.26f) % aSpan
            for (i in -1..3) {
                val ax = i * aSpan - aShift + tilePx * 2f
                val ay = tilePx * (3.0f + (if (i % 2 == 0) 0f else 1.4f)) + sin(animTime * 1.8f + i) * tilePx * 0.18f
                // Badan kapal perang udara
                val hull = Path().apply {
                    moveTo(ax, ay)
                    lineTo(ax + tilePx * 9.5f, ay)
                    lineTo(ax + tilePx * 7.8f, ay + tilePx * 2.4f)
                    lineTo(ax + tilePx * 1.6f, ay + tilePx * 2.4f)
                    close()
                }
                drawPath(hull, Color(0xCC2B1D19))
                drawRect(Color(0xCC4E342E), Offset(ax + tilePx * 5.8f, ay - tilePx * 1.4f), Size(tilePx * 2.6f, tilePx * 1.4f))
                // Kipas baling-baling berputar di sisi kapal
                val px = ax + tilePx * 2.2f
                val py = ay + tilePx * 1.2f
                val bladeLen = tilePx * (0.45f + 0.55f * abs(cos(animTime * 14f + i)))
                drawLine(Color(0xDDFFAB40), Offset(px, py - bladeLen), Offset(px, py + bladeLen), strokeWidth = 3.5f, cap = StrokeCap.Round)
                drawCircle(Color(0xFFFFD54F), radius = tilePx * 0.22f, center = Offset(px, py))
            }
        }

        // WORLD 4-9: KUBU OMEGA DIMENSI
        MarioLevelTheme.OMEGA_CITADEL -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF070414), Color(0xFF28061F), Color(0xFF0E1D42))),
                size = size
            )
            // Gegelang tenaga Omega gergasi berdenyut di tengah langit retakan dimensi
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
            // Kilat emas dimensi sekali-sekala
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
            // Pilon obsidian-emas Kubu Omega parallax
            val oSpan = tilePx * 12f
            val oShift = (camX * tilePx * 0.36f) % oSpan
            for (i in -1..5) {
                val ox = i * oSpan - oShift
                drawRect(Color(0xCC100B1C), Offset(ox, floorY - tilePx * 6.5f), Size(tilePx * 2.3f, tilePx * 6.5f))
                drawLine(Color(0x88FFD54F), Offset(ox + tilePx * 0.25f, floorY - tilePx * 6.5f), Offset(ox + tilePx * 0.25f, floorY), strokeWidth = 2.2f)
                drawLine(Color(0x8800E5FF), Offset(ox + tilePx * 2.05f, floorY - tilePx * 6.5f), Offset(ox + tilePx * 2.05f, floorY), strokeWidth = 2.2f)
            }
        }

        // WORLD 5-1: BUMBUNG KAMPUNG SHINOBI
        MarioLevelTheme.SHINOBI_ROOFTOPS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF0A0D1E), Color(0xFF1A2342), Color(0xFF2E3B63))),
                size = size
            )
            // Bulan purnama besar berkabus di langit malam shinobi
            val moonX = size.width * 0.78f
            val moonY = tilePx * 2.7f
            drawCircle(Color(0x28FFF8E1), radius = tilePx * 3.1f, center = Offset(moonX, moonY))
            drawCircle(Color(0xEEFFFDE7), radius = tilePx * 1.45f, center = Offset(moonX, moonY))

            // Bumbung genting bertingkat & tanglung merah bergoyang parallax
            val sSpan = tilePx * 14f
            val sShift = (camX * tilePx * 0.34f) % sSpan
            val sway = sin(animTime * 2.6f) * tilePx * 0.14f
            for (i in -1..4) {
                val sx = i * sSpan - sShift
                val h = tilePx * (if (i % 2 == 0) 4.6f else 3.5f)
                // Dinding kayu gelap rumah shinobi
                drawRect(Color(0xFF141826), Offset(sx + tilePx * 1.2f, floorY - h), Size(tilePx * 7.8f, h))
                // Bumbung genting melengkung bertingkat
                val roof = Path().apply {
                    moveTo(sx + tilePx * 0.2f, floorY - h + tilePx * 0.2f)
                    lineTo(sx + tilePx * 5.1f, floorY - h - tilePx * 1.8f)
                    lineTo(sx + tilePx * 10.0f, floorY - h + tilePx * 0.2f)
                    close()
                }
                drawPath(roof, Color(0xFF263238))
                drawPath(roof, Color(0x6690A4AE), style = Stroke(width = 2.2f))
                // Tanglung merah tergantung di hujung bumbung
                val lx = sx + tilePx * 9.3f + sway
                val ly = floorY - h + tilePx * 0.9f
                drawCircle(Color(0x44EF5350), radius = tilePx * 0.95f, center = Offset(lx, ly))
                drawOval(Color(0xFFEF5350), Offset(lx - tilePx * 0.28f, ly - tilePx * 0.40f), Size(tilePx * 0.56f, tilePx * 0.80f))
                drawCircle(Color(0xFFFFE082), radius = tilePx * 0.16f, center = Offset(lx, ly))
            }
        }

        // WORLD 5-2: TEROWONG LOMBONG REL
        MarioLevelTheme.MINE_RAIL_TUNNEL -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF140D08), Color(0xFF281910), Color(0xFF3E2718))),
                size = size
            )
            // Tiang kayu balak lombong, rel besi & lampu gantung kuning parallax
            val mSpan = tilePx * 11f
            val mShift = (camX * tilePx * 0.34f) % mSpan
            val flicker = 0.65f + 0.30f * sin(animTime * 5.6f)
            // Garisan rel besi melintang di latar bawah
            drawLine(Color(0x8890A4AE), Offset(0f, floorY - tilePx * 0.5f), Offset(size.width, floorY - tilePx * 0.5f), strokeWidth = 3.2f)
            for (i in -1..5) {
                val mx = i * mSpan - mShift
                // Tiang balak menegak & palang atas
                drawRect(Color(0xFF4E342E), Offset(mx, 0f), Size(tilePx * 1.15f, floorY))
                drawRect(Color(0xFF3E2723), Offset(mx, tilePx * 1.0f), Size(mSpan, tilePx * 0.65f))
                // Lampu lombong tergantung di tengah bentang
                val lx = mx + mSpan * 0.52f
                val ly = tilePx * 2.8f
                drawLine(Color(0xFF795548), Offset(lx, tilePx * 1.65f), Offset(lx, ly), strokeWidth = 2.2f)
                drawCircle(Color(0xFFFFD54F).copy(alpha = flicker * 0.35f), radius = tilePx * 1.65f, center = Offset(lx, ly))
                drawCircle(Color(0xFFFFF59D).copy(alpha = flicker), radius = tilePx * 0.36f, center = Offset(lx, ly))
                // Kilauan urat emas pada dinding batu
                drawCircle(Color(0x77FFCA28), radius = tilePx * 0.22f, center = Offset(mx + tilePx * 3.2f, floorY - tilePx * 2.8f))
                drawCircle(Color(0x77FFD54F), radius = tilePx * 0.18f, center = Offset(mx + tilePx * 7.6f, floorY - tilePx * 4.2f))
            }
        }

        // WORLD 5-3: TAMAN SARKAS TENGAH MALAM
        MarioLevelTheme.MIDNIGHT_CIRCUS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF100726), Color(0xFF28124D), Color(0xFF4A1B5C))),
                size = size
            )
            // Roda Ferris gergasi berputar di kejauhan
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

            // Khemah sarkas belang merah-emas parallax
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

        // WORLD 5-4: KOTA MAGNETIK TERBALIK
        MarioLevelTheme.MAGNETIC_CITY -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF070D1F), Color(0xFF122347), Color(0xFF1F3666))),
                size = size
            )
            // Menara elektromagnet merah-biru & gegelung kutub berdenyut parallax
            val mSpan = tilePx * 13f
            val mShift = (camX * tilePx * 0.32f) % mSpan
            val pulse = 0.55f + 0.40f * sin(animTime * 4.6f)
            for (i in -1..4) {
                val mx = i * mSpan - mShift + tilePx * 2f
                val isNorth = i % 2 == 0
                val poleCol = if (isNorth) Color(0xFFFF5252) else Color(0xFF448AFF)
                // Badan menara keluli magnet
                drawRect(Color(0xFF263238), Offset(mx, floorY - tilePx * 6.0f), Size(tilePx * 2.2f, tilePx * 6.0f))
                // Kepala kutub merah/biru
                drawRect(poleCol.copy(alpha = 0.85f), Offset(mx - tilePx * 0.3f, floorY - tilePx * 6.8f), Size(tilePx * 2.8f, tilePx * 1.1f))
                // Gelombang medan magnet memancar
                drawCircle(poleCol.copy(alpha = pulse * 0.32f), radius = tilePx * 2.2f, center = Offset(mx + tilePx * 1.1f, floorY - tilePx * 6.2f), style = Stroke(width = 2.6f))
                drawCircle(poleCol.copy(alpha = pulse * 0.20f), radius = tilePx * 3.1f, center = Offset(mx + tilePx * 1.1f, floorY - tilePx * 6.2f), style = Stroke(width = 2.0f))
            }
        }

        // WORLD 5-5: BANJARAN AURORA KUTUB
        MarioLevelTheme.POLAR_AURORA_PEAKS -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF040B1A), Color(0xFF0C2240), Color(0xFF193C5E))),
                size = size
            )
            // Tirai cahaya aurora hijau-ungu beralun di langit kutub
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
            // Puncak banjaran ais berkilau parallax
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

        // WORLD 5-6: BANDAR BLOK MAINAN
        MarioLevelTheme.TOY_BLOCK_TOWN -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF29B6F6), Color(0xFF81D4FA), Color(0xFFFFF9C4))),
                size = size
            )
            // Menara blok mainan warna primer & kincir kertas berputar parallax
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
                // Stud blok mainan di atas
                drawRect(bCol2, Offset(tx + tilePx * 0.8f, floorY - tilePx * 5.75f), Size(tilePx * 0.55f, tilePx * 0.35f))
                drawRect(bCol2, Offset(tx + tilePx * 1.85f, floorY - tilePx * 5.75f), Size(tilePx * 0.55f, tilePx * 0.35f))
                // Kincir angin kertas berputar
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

        // WORLD 5-7: GURUN JAM PASIR RIBUT
        MarioLevelTheme.HOURGLASS_SANDSTORM -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF3E2008), Color(0xFF8D4E13), Color(0xFFD9953B))),
                size = size
            )
            // Jam pasir gergasi menjulang di tengah ribut pasir emas parallax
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
                // Aliran pasir halus jatuh di tengah
                drawLine(Color(0xDDFFF176), Offset(hx + tilePx * 1.9f, midY), Offset(hx + tilePx * 1.9f, floorY), strokeWidth = 2.4f)
            }
        }

        // WORLD 5-8: REAKTOR TERAS MATAHARI
        MarioLevelTheme.SOLAR_CORE_REACTOR -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF2B0602), Color(0xFF8C1D04), Color(0xFFE65100))),
                size = size
            )
            // Teras Matahari menyala & lengkungan suar suria di latar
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
            // Gelung suar suria & gelang reaktor parallax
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

        // WORLD 5-9: ISTANA MAHARAJA KOSMOS
        MarioLevelTheme.COSMIC_EMPEROR_PALACE -> {
            drawRect(
                brush = Brush.verticalGradient(listOf(Color(0xFF04020B), Color(0xFF170B33), Color(0xFF2E124F))),
                size = size
            )
            // Lohong hitam (black hole) gergasi dengan cakera cahaya emas-putih berputar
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
            // Kilat putih kosmos sekali-sekala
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
            // Tiang kristal istana kosmos parallax
            val cSpan = tilePx * 12f
            val cShift = (camX * tilePx * 0.36f) % cSpan
            for (i in -1..5) {
                val cx = i * cSpan - cShift
                drawRect(Color(0xCC0D071E), Offset(cx, floorY - tilePx * 6.6f), Size(tilePx * 2.2f, tilePx * 6.6f))
                drawLine(Color(0x99FFD54F), Offset(cx + tilePx * 0.25f, floorY - tilePx * 6.6f), Offset(cx + tilePx * 0.25f, floorY), strokeWidth = 2.2f)
                drawLine(Color(0x99FFFFFF), Offset(cx + tilePx * 1.95f, floorY - tilePx * 6.6f), Offset(cx + tilePx * 1.95f, floorY), strokeWidth = 2.2f)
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
                MarioLevelTheme.BAMBOO_VALLEY -> {
                    drawRect(Color(0xFF4E342E), Offset(px, py), Size(s + 1f, s + 1f))
                    drawRect(Color(0xFF3E2723), Offset(px + s * 0.14f, py + s * 0.46f), Size(s * 0.36f, s * 0.24f))
                    drawRect(Color(0xFF2E7D32), Offset(px, py), Size(s + 1f, s * 0.28f))
                    drawRect(Color(0xFF81C784), Offset(px, py), Size(s + 1f, s * 0.10f))
                }
                MarioLevelTheme.GOLDEN_TEMPLE -> {
                    drawRect(Color(0xFF4A3516), Offset(px, py), Size(s + 1f, s + 1f))
                    drawRect(Color(0xFF6B4E20), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
                    drawLine(Color(0xFFFFD54F), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
                }
                MarioLevelTheme.CANDY_VILLAGE -> {
                    drawRect(Color(0xFFA15C44), Offset(px, py), Size(s + 1f, s + 1f))
                    drawRect(Color(0xFF8C4934), Offset(px + s * 0.12f, py + s * 0.44f), Size(s * 0.38f, s * 0.24f))
                    drawRect(Color(0xFFFF80AB), Offset(px, py), Size(s + 1f, s * 0.28f))
                    drawRect(Color(0xFFFFF0F6), Offset(px, py), Size(s + 1f, s * 0.11f))
                }
                MarioLevelTheme.GHOST_SHIP -> {
                    drawRect(Color(0xFF2B1D14), Offset(px, py), Size(s + 1f, s + 1f))
                    drawRect(Color(0xFF3E2B1E), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
                    drawLine(Color(0xFF69F0AE), Offset(px, py + 2.4f), Offset(px + s, py + 2.4f), strokeWidth = 2.5f)
                }
                MarioLevelTheme.VOLCANO_PEAK -> {
                    drawRect(Color(0xFF26120E), Offset(px, py), Size(s + 1f, s + 1f))
                    drawRect(Color(0xFF3E1C14), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
                    drawLine(Color(0xFFFF5722), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
                }
                MarioLevelTheme.DIAMOND_ICE_CAVE -> {
                    drawRect(Color(0xFF006080), Offset(px, py), Size(s + 1f, s + 1f))
                    drawRect(Color(0xFF26C6DA), Offset(px + 2f, py + s * 0.26f), Size(s - 4f, s * 0.70f))
                    drawRect(Color(0xFFE0F7FA), Offset(px, py), Size(s + 1f, s * 0.28f))
                    drawLine(Color(0xFF84FFFF), Offset(px, py + s * 0.28f), Offset(px + s, py + s * 0.28f), strokeWidth = 2.2f)
                }
                MarioLevelTheme.TIME_ZERO_ZONE -> {
                    drawRect(Color(0xFF142147), Offset(px, py), Size(s + 1f, s + 1f))
                    drawRect(Color(0xFF21366E), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
                    drawLine(Color(0xFF40C4FF), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 2.8f)
                }
                MarioLevelTheme.GOLDEN_SKY_BRIDGE -> {
                    drawRect(Color(0xFFB27B22), Offset(px, py), Size(s + 1f, s + 1f))
                    drawRect(Color(0xFFD99B2B), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
                    drawRect(Color(0xFFFFF8E1), Offset(px, py), Size(s + 1f, s * 0.22f))
                }
                MarioLevelTheme.SHADOW_THRONE -> {
                    drawRect(Color(0xFF16041F), Offset(px, py), Size(s + 1f, s + 1f))
                    drawRect(Color(0xFF2A093B), Offset(px + 2f, py + 2f), Size(s - 4f, s - 4f))
                    drawLine(Color(0xFFD500F9), Offset(px, py + 2.5f), Offset(px + s, py + 2.5f), strokeWidth = 3f)
                }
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
            }
        }

        TileType.BRICK -> {
            val base = when (theme) {
                MarioLevelTheme.OVERWORLD -> Color(0xFFC85A28)
                MarioLevelTheme.UNDERGROUND -> Color(0xFF3F51B5)
                MarioLevelTheme.LAVA_CASTLE -> Color(0xFF546E7A)
                MarioLevelTheme.SKY_CLOUD -> Color(0xFF90CAF9)
                MarioLevelTheme.DESERT_PYRAMID -> Color(0xFFD4923A)
                MarioLevelTheme.SNOW_ICE -> Color(0xFF4FC3F7)
                MarioLevelTheme.CRYSTAL_CAVERN -> Color(0xFF7B1FA2)
                MarioLevelTheme.FINAL_FORTRESS -> Color(0xFF374151)
                MarioLevelTheme.JUNGLE_NIGHT -> Color(0xFF2E7D32)
                MarioLevelTheme.DEEP_OCEAN -> Color(0xFF00838F)
                MarioLevelTheme.SPACE_STATION -> Color(0xFF455A64)
                MarioLevelTheme.DRAGON_FORTRESS -> Color(0xFF6A1B2E)
                MarioLevelTheme.CYBER_CITY -> Color(0xFF283593)
                MarioLevelTheme.CLOCKWORK_FACTORY -> Color(0xFF9C5E2A)
                MarioLevelTheme.ACID_SWAMP -> Color(0xFF33691E)
                MarioLevelTheme.THUNDER_TOWER -> Color(0xFF37474F)
                MarioLevelTheme.SAKURA_GARDEN -> Color(0xFFD81B60)
                MarioLevelTheme.GALAXY_CORE -> Color(0xFF6A1B9A)
                MarioLevelTheme.BAMBOO_VALLEY -> Color(0xFF388E3C)
                MarioLevelTheme.GOLDEN_TEMPLE -> Color(0xFFC79100)
                MarioLevelTheme.CANDY_VILLAGE -> Color(0xFFEC407A)
                MarioLevelTheme.GHOST_SHIP -> Color(0xFF4E342E)
                MarioLevelTheme.VOLCANO_PEAK -> Color(0xFFBF360C)
                MarioLevelTheme.DIAMOND_ICE_CAVE -> Color(0xFF00ACC1)
                MarioLevelTheme.TIME_ZERO_ZONE -> Color(0xFF1E88E5)
                MarioLevelTheme.GOLDEN_SKY_BRIDGE -> Color(0xFFFFB300)
                MarioLevelTheme.SHADOW_THRONE -> Color(0xFF6A1B9A)
                MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> Color(0xFF00ACC1)
                MarioLevelTheme.DINO_FOSSIL_VALLEY -> Color(0xFFBF360C)
                MarioLevelTheme.CLOUD_RAIL_VIADUCT -> Color(0xFF607D8B)
                MarioLevelTheme.ATLANTIS_RUINS -> Color(0xFF00897B)
                MarioLevelTheme.TESLA_LAB -> Color(0xFF0288D1)
                MarioLevelTheme.ORIGAMI_WORLD -> Color(0xFFFF7043)
                MarioLevelTheme.FLOATING_LIBRARY -> Color(0xFF8D6E63)
                MarioLevelTheme.AIRSHIP_ARMADA -> Color(0xFF795548)
                MarioLevelTheme.OMEGA_CITADEL -> Color(0xFFC62828)
                MarioLevelTheme.SHINOBI_ROOFTOPS -> Color(0xFF455A64)
                MarioLevelTheme.MINE_RAIL_TUNNEL -> Color(0xFF8D6E63)
                MarioLevelTheme.MIDNIGHT_CIRCUS -> Color(0xFFD32F2F)
                MarioLevelTheme.MAGNETIC_CITY -> Color(0xFF1E88E5)
                MarioLevelTheme.POLAR_AURORA_PEAKS -> Color(0xFF26A69A)
                MarioLevelTheme.TOY_BLOCK_TOWN -> Color(0xFFEF5350)
                MarioLevelTheme.HOURGLASS_SANDSTORM -> Color(0xFFC68425)
                MarioLevelTheme.SOLAR_CORE_REACTOR -> Color(0xFFE65100)
                MarioLevelTheme.COSMIC_EMPEROR_PALACE -> Color(0xFF6A1B9A)
            }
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
            val hardBase = when (theme) {
                MarioLevelTheme.SKY_CLOUD -> Color(0xFFB0BEC5)
                MarioLevelTheme.DESERT_PYRAMID -> Color(0xFFC98A3A)
                MarioLevelTheme.SNOW_ICE -> Color(0xFF81D4FA)
                MarioLevelTheme.CRYSTAL_CAVERN -> Color(0xFF5E35B1)
                MarioLevelTheme.FINAL_FORTRESS -> Color(0xFF455A64)
                MarioLevelTheme.JUNGLE_NIGHT -> Color(0xFF5D4037)
                MarioLevelTheme.DEEP_OCEAN -> Color(0xFF0097A7)
                MarioLevelTheme.SPACE_STATION -> Color(0xFF607D8B)
                MarioLevelTheme.DRAGON_FORTRESS -> Color(0xFF4A142C)
                MarioLevelTheme.CYBER_CITY -> Color(0xFF00ACC1)
                MarioLevelTheme.CLOCKWORK_FACTORY -> Color(0xFFB87333)
                MarioLevelTheme.ACID_SWAMP -> Color(0xFF558B2F)
                MarioLevelTheme.THUNDER_TOWER -> Color(0xFF546E7A)
                MarioLevelTheme.SAKURA_GARDEN -> Color(0xFFEC407A)
                MarioLevelTheme.GALAXY_CORE -> Color(0xFF8E24AA)
                MarioLevelTheme.BAMBOO_VALLEY -> Color(0xFF66BB6A)
                MarioLevelTheme.GOLDEN_TEMPLE -> Color(0xFFFFB300)
                MarioLevelTheme.CANDY_VILLAGE -> Color(0xFFF48FB1)
                MarioLevelTheme.GHOST_SHIP -> Color(0xFF5D4037)
                MarioLevelTheme.VOLCANO_PEAK -> Color(0xFF8D2812)
                MarioLevelTheme.DIAMOND_ICE_CAVE -> Color(0xFF4DD0E1)
                MarioLevelTheme.TIME_ZERO_ZONE -> Color(0xFF29B6F6)
                MarioLevelTheme.GOLDEN_SKY_BRIDGE -> Color(0xFFFFCA28)
                MarioLevelTheme.SHADOW_THRONE -> Color(0xFF4A148C)
                MarioLevelTheme.GLOW_MUSHROOM_GARDEN -> Color(0xFF7E57C2)
                MarioLevelTheme.DINO_FOSSIL_VALLEY -> Color(0xFFD84315)
                MarioLevelTheme.CLOUD_RAIL_VIADUCT -> Color(0xFF78909C)
                MarioLevelTheme.ATLANTIS_RUINS -> Color(0xFF4DB6AC)
                MarioLevelTheme.TESLA_LAB -> Color(0xFF29B6F6)
                MarioLevelTheme.ORIGAMI_WORLD -> Color(0xFFFFAB91)
                MarioLevelTheme.FLOATING_LIBRARY -> Color(0xFFFFB300)
                MarioLevelTheme.AIRSHIP_ARMADA -> Color(0xFF8D6E63)
                MarioLevelTheme.OMEGA_CITADEL -> Color(0xFFFFB300)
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

private fun DrawScope.drawPipeSegment(px: Float, py: Float, s: Float, isLeft: Boolean, isTop: Boolean) {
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

private fun DrawScope.drawSpinningCoin(cx: Float, cy: Float, r: Float, phase: Float) {
    val widthScale = (0.28f + 0.72f * abs(cos(phase)))
    val w = r * 2f * widthScale
    val h = r * 2f
    drawOval(Color(0xFFFFB300), Offset(cx - w / 2f, cy - h / 2f), Size(w, h))
    drawOval(Color(0xFFFFF176), Offset(cx - w * 0.36f, cy - h * 0.36f), Size(w * 0.72f, h * 0.72f))
    drawOval(Color(0xFF8D5500), Offset(cx - w / 2f, cy - h / 2f), Size(w, h), style = Stroke(width = 2f))
}

private fun DrawScope.drawHdItem(kind: ItemKind, x: Float, y: Float, s: Float, animTime: Float) {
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

private fun DrawScope.drawHdEnemy(e: MarioEnemy, x: Float, y: Float, s: Float) {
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

private fun DrawScope.drawHdMario(p: MarioPlayerState, x: Float, y: Float, s: Float) {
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

private fun DrawScope.drawFlagpoleAndCastle(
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
