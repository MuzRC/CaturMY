package com.muzrc.caturmy.mario

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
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

// =============================================================================
// 1. SKRIN MENU UTAMA SUPER MARIO (DINAMIK + SUIS KESUKARAN)
// =============================================================================
private const val MARIO_DEV_SECRET_PIN = "0404"

@Composable
internal fun MarioMainMenuScreen(
    uiState: MarioUiState,
    viewModel: MarioViewModel
) {
    var logoTapCount by remember { mutableIntStateOf(0) }
    var lastLogoTapMs by remember { mutableLongStateOf(0L) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showDevMenuDialog by remember { mutableStateOf(false) }
    val silentInteraction = remember { MutableInteractionSource() }
    val lastWorldCode = MarioLevels.codeForIndex(MarioLevels.TOTAL_LEVELS - 1)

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
                    subtitle = "Terbuka $unlockedCount/${MarioLevels.TOTAL_LEVELS} Tahap (World 1-1 hingga $lastWorldCode)",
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
internal fun MarioSecretDevMenuDialog(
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
// 2. SKRIN SELECT LEVEL (SISTEM KUNCI MANGGA DINAMIK)
// =============================================================================
@Composable
internal fun MarioSelectLevelScreen(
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

internal fun levelThemeAccent(theme: MarioLevelTheme): Color {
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

internal fun difficultyAccent(difficulty: MarioDifficulty): Color = when (difficulty) {
    MarioDifficulty.EASY -> Color(0xFF69F0AE)
    MarioDifficulty.MEDIUM -> MarioGold
    MarioDifficulty.HARD -> Color(0xFFFF5252)
}

// =============================================================================
// 3. SKRIN SAVE GAME
// =============================================================================
@Composable
internal fun MarioSaveGameScreen(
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
// 4. SKRIN TETAPAN KHAS SUPER MARIO (TEMA 1X MAIN + KESUKARAN + RESET DINAMIK)
// =============================================================================
@Composable
internal fun MarioSettingsScreen(
    uiState: MarioUiState,
    viewModel: MarioViewModel
) {
    var nameInput by remember(uiState.playerName) { mutableStateOf(uiState.playerName) }
    var ctrlScale by remember(uiState.controlScale) { mutableIntStateOf(uiState.controlScale) }
    var bgmOn by remember(uiState.bgmEnabled) { mutableStateOf(uiState.bgmEnabled) }
    var showResetConfirm by remember { mutableStateOf(false) }
    val lastWorldCode = MarioLevels.codeForIndex(MarioLevels.TOTAL_LEVELS - 1)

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
                    Text(
                        text = "Tahap Kesukaran Permainan (Semua ${MarioLevels.TOTAL_LEVELS} Dunia)",
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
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
                Text(
                    text = "Kawalan & Fizik ${MarioLevels.TOTAL_LEVELS} Dunia (1-1..$lastWorldCode)",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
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
                    text = "Semua tahap World 1-2 hingga $lastWorldCode akan dikunci semula dan slot simpanan aktif akan dipadam. Teruskan?",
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
