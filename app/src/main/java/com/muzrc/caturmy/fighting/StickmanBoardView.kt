package com.muzrc.caturmy.fighting

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SportsMma
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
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
    var showCreateProfileDialog by remember { mutableStateOf(false) }
    var showEditProfileDialog by remember { mutableStateOf(false) }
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

    Box(modifier = Modifier.fillMaxSize()) {
        when (uiState.screenMode) {
            StickmanScreenMode.MENU -> StickmanStartMenuScreen(
                uiState = uiState,
                onOpenProfile = { viewModel.openProfile() },
                onSelectDifficulty = { diff -> viewModel.updateOptions(diff, uiState.arenaTheme) },
                onSelectArena = { arena -> viewModel.updateOptions(uiState.botDifficulty, arena) },
                onStartMatch = { viewModel.startMatchFromMenu() }
            )
            StickmanScreenMode.PROFILE -> StickmanProfileScreen(
                uiState = uiState,
                onBack = { viewModel.openMenu() },
                onSwitchProfile = { viewModel.switchProfile(it) },
                onOpenCreateProfile = { showCreateProfileDialog = true },
                onOpenEditProfile = { showEditProfileDialog = true },
                onDeleteProfile = { viewModel.deleteProfile(it) },
                onClaim = { viewModel.claimAchievement(it) }
            )
            StickmanScreenMode.PLAYING -> StickmanPlayingScreen(
                uiState = uiState,
                viewModel = viewModel,
                onEditName = { showEditProfileDialog = true },
                onOpenSettings = { showSettingsDialog = true },
                onBackToMenu = { viewModel.openMenu() }
            )
        }

        // Notifikasi Emas Pencapaian Terbuka / Di-Claim
        AnimatedVisibility(
            visible = uiState.achievementToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 14.dp, start = 16.dp, end = 16.dp)
        ) {
            uiState.achievementToast?.let { toast ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xF02B1D00)),
                    border = BorderStroke(2.dp, SpecialGold),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = toast,
                        color = SpecialGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }

    if (showCreateProfileDialog) {
        StickmanProfileFormDialog(
            title = "Tambah Profil Pejuang Baharu",
            initialName = "",
            initialAvatarId = 0,
            onDismiss = { showCreateProfileDialog = false },
            onSave = { name, avId ->
                viewModel.createProfile(name, avId)
                showCreateProfileDialog = false
            }
        )
    }

    if (showEditProfileDialog) {
        StickmanProfileFormDialog(
            title = "Sunting Profil Pejuang",
            initialName = uiState.activeProfile.name,
            initialAvatarId = uiState.activeProfile.avatarId,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, avId ->
                viewModel.updateActiveProfile(name, avId)
                showEditProfileDialog = false
            }
        )
    }

    if (showSettingsDialog) {
        StickmanSettingsDialog(
            botDifficulty = uiState.botDifficulty,
            arenaTheme = uiState.arenaTheme,
            onDismiss = { showSettingsDialog = false },
            onUpdate = { diff, arena ->
                viewModel.updateOptions(diff, arena)
            }
        )
    }
}

@Composable
private fun StickmanStartMenuScreen(
    uiState: StickmanUiState,
    onOpenProfile: () -> Unit,
    onSelectDifficulty: (BotDifficulty) -> Unit,
    onSelectArena: (ArenaTheme) -> Unit,
    onStartMatch: () -> Unit
) {
    val active = uiState.activeProfile
    val avatar = StickmanAvatar.fromId(active.avatarId)
    val unclaimed = active.unclaimedCount()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        val isWide = maxWidth >= 600.dp

        Canvas(modifier = Modifier.fillMaxSize()) {
            val sx = size.width / StickmanViewModel.WORLD_W
            val floorPx = size.height * 0.80f
            val fighterH = minOf(size.height * 0.38f, size.width * 0.42f)
            val unitY = fighterH / StickmanViewModel.FIGHTER_HEIGHT

            drawArenaBackground(uiState.arenaTheme, floorPx)
            drawFighterShadow(uiState.p1, sx, floorPx, fighterH)
            drawFighterShadow(uiState.p2, sx, floorPx, fighterH)
            drawMartialFighter(uiState.p1, sx, unitY, floorPx, fighterH, uiState.timeSec)
            drawMartialFighter(uiState.p2, sx, unitY, floorPx, fighterH, uiState.timeSec)

            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x99060912), Color(0xBB060912), Color(0xDD060912))
                ),
                size = size
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isWide) 48.dp else 16.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xCC0D1322)),
                border = BorderStroke(2.dp, P1Cyan),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SportsMma,
                        contentDescription = null,
                        tint = SpecialGold,
                        modifier = Modifier.size(30.dp)
                    )
                    Column {
                        Text(
                            text = "LAGA LIDI",
                            color = PureWhite,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "1P VS BOT • BEST OF 3 • MULTI-PROFIL",
                            color = P1Cyan,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Column(
                modifier = Modifier.fillMaxWidth(if (isWide) 0.72f else 1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Kad Profil Aktif (Avatar, Nama, Gelaran & Butang Profil / Tukar Pemain)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenProfile() },
                    colors = CardDefaults.cardColors(containerColor = Color(0xDD121826)),
                    border = BorderStroke(1.5.dp, if (unclaimed > 0) SpecialGold else avatar.ringColor),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(avatar.bgColor, CircleShape)
                                .border(2.dp, avatar.ringColor, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(avatar.emoji, fontSize = 24.sp)
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = active.name,
                                color = PureWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "👑 ${active.currentClaimedRankTitle()}",
                                color = SpecialGold,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Menang: ${active.wins}  •  Piala: ${active.claimedCount()}/14",
                                color = MutedText,
                                fontSize = 10.sp
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .background(DeepSurface, RoundedCornerShape(10.dp))
                                .border(1.dp, P1Cyan, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Icon(Icons.Default.Person, contentDescription = "Profil", tint = P1Cyan, modifier = Modifier.size(16.dp))
                            Text("Profil", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            if (unclaimed > 0) {
                                Box(
                                    modifier = Modifier
                                        .background(P2Red, CircleShape)
                                        .padding(horizontal = 5.dp, vertical = 1.dp)
                                ) {
                                    Text("$unclaimed", color = PureWhite, fontSize = 9.sp, fontWeight = FontWeight.Black)
                                }
                            }
                        }
                    }
                }

                // Kad Pilih Tahap Bot
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xDD121826)),
                    border = BorderStroke(1.5.dp, BorderGray),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = SpecialGold, modifier = Modifier.size(18.dp))
                            Text("PILIH TAHAP BOT", color = PureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            BotDifficulty.entries.forEach { diff ->
                                val selected = uiState.botDifficulty == diff
                                val accent = when (diff) {
                                    BotDifficulty.EASY -> Color(0xFF66BB6A)
                                    BotDifficulty.MEDIUM -> SpecialGold
                                    BotDifficulty.HARD -> P2Red
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) accent else DeepSurface)
                                        .border(1.5.dp, accent, RoundedCornerShape(10.dp))
                                        .clickable { onSelectDifficulty(diff) }
                                        .padding(vertical = 10.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = diff.labelBm,
                                        color = if (selected) PureBlack else PureWhite,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }

                        val botHint = when (uiState.botDifficulty) {
                            BotDifficulty.EASY -> "Bot santai — sesuai untuk berlatih gerak & kuasa khas."
                            BotDifficulty.MEDIUM -> "Bot taktikal — pandai jaga jarak, tepis & buat kombo."
                            BotDifficulty.HARD -> "Bot agresif — refleks pantas, elak kuasa khas & kombo padu!"
                        }
                        Text(botHint, color = MutedText, fontSize = 11.sp)
                    }
                }

                // Kad Pilih Latar Arena (Live Preview!)
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xDD121826)),
                    border = BorderStroke(1.5.dp, BorderGray),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("PILIH LATAR ARENA (PRATONTON LIVE)", color = PureWhite, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ArenaTheme.entries.forEach { theme ->
                                val selected = uiState.arenaTheme == theme
                                val accent = when (theme) {
                                    ArenaTheme.DOJO -> Color(0xFFFFB74D)
                                    ArenaTheme.CYBER -> P1Cyan
                                    ArenaTheme.MOUNTAIN -> Color(0xFF66BB6A)
                                }
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (selected) accent else DeepSurface)
                                        .border(1.5.dp, accent, RoundedCornerShape(10.dp))
                                        .clickable { onSelectArena(theme) }
                                        .padding(horizontal = 6.dp, vertical = 11.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = theme.label,
                                        color = if (selected) PureBlack else PureWhite,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onStartMatch,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = P1Cyan, contentColor = PureBlack)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(24.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("MULA LAWAN!", fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 1.sp)
                }
            }
        }
    }
}

@Composable
private fun StickmanProfileScreen(
    uiState: StickmanUiState,
    onBack: () -> Unit,
    onSwitchProfile: (String) -> Unit,
    onOpenCreateProfile: () -> Unit,
    onOpenEditProfile: () -> Unit,
    onDeleteProfile: (String) -> Unit,
    onClaim: (String) -> Unit
) {
    val active = uiState.activeProfile
    val avatar = StickmanAvatar.fromId(active.avatarId)
    val df = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    val rankItems = remember { StickmanAchievementsCatalog.all.filter { it.category == StickmanAchievementCategory.RANK } }
    val combatItems = remember { StickmanAchievementsCatalog.all.filter { it.category == StickmanAchievementCategory.COMBAT } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Balik ke Start Menu
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .background(CardSurface, RoundedCornerShape(10.dp))
                    .border(1.dp, P1Cyan, RoundedCornerShape(10.dp))
                    .clickable { onBack() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Kembali", tint = P1Cyan, modifier = Modifier.size(20.dp))
            }
            Text("Profil & Piala Laga Lidi", color = PureWhite, fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
        }

        // Bar Tukar Profil / Tambah Pemain Baharu
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            uiState.profiles.forEach { prof ->
                val isSel = prof.id == active.id
                val av = StickmanAvatar.fromId(prof.avatarId)
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .background(if (isSel) P1Cyan else CardSurface)
                        .border(1.5.dp, if (isSel) P1Cyan else BorderGray, RoundedCornerShape(22.dp))
                        .clickable { onSwitchProfile(prof.id) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(av.emoji, fontSize = 15.sp)
                    Text(
                        text = prof.name,
                        color = if (isSel) PureBlack else PureWhite,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(22.dp))
                    .background(DeepSurface)
                    .border(1.5.dp, SpecialGold, RoundedCornerShape(22.dp))
                    .clickable { onOpenCreateProfile() }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah", tint = SpecialGold, modifier = Modifier.size(16.dp))
                Text("Tambah Profil", color = SpecialGold, fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Kad Profil Aktif Besar
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(2.dp, SpecialGold),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .background(avatar.bgColor, CircleShape)
                        .border(3.dp, SpecialGold, CircleShape)
                        .clickable { onOpenEditProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(avatar.emoji, fontSize = 36.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.clickable { onOpenEditProfile() }
                    ) {
                        Text(active.name, color = PureWhite, fontSize = 20.sp, fontWeight = FontWeight.Black)
                        Icon(Icons.Default.Edit, contentDescription = "Sunting", tint = P1Cyan, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF3A2800), RoundedCornerShape(20.dp))
                            .border(1.5.dp, SpecialGold, RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text("👑 ${active.currentClaimedRankTitle()}", color = SpecialGold, fontWeight = FontWeight.ExtraBold, fontSize = 12.sp)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    StickmanStatBox("Menang", "${active.wins}", Color(0xFF69F0AE), Modifier.weight(1f))
                    StickmanStatBox("Rentak", "${active.bestWinStreak}", SpecialGold, Modifier.weight(1f))
                    StickmanStatBox("Pukulan", "${active.totalHits}", P1Cyan, Modifier.weight(1f))
                    StickmanStatBox("Piala", "${active.claimedCount()}/14", Color(0xFFFF7043), Modifier.weight(1f))
                }

                if (uiState.profiles.size > 1) {
                    OutlinedButton(
                        onClick = { onDeleteProfile(active.id) },
                        border = BorderStroke(1.dp, P2Red),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = P2Red),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Padam Profil Ini", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Bahagian A: 6 Pangkat & Gelaran
        Text("👑 Pangkat & Gelaran (1 – 100 Menang)", color = SpecialGold, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        rankItems.forEach { def ->
            val rec = active.achievements[def.id] ?: StickmanAchievementRecord()
            StickmanAchievementRow(
                def = def,
                record = rec,
                currentProgress = active.wins.coerceAtMost(def.targetCount),
                dateFormat = df,
                onClaim = { onClaim(def.id) }
            )
        }

        HorizontalDivider(color = BorderGray, modifier = Modifier.padding(vertical = 4.dp))

        // Bahagian B: 8 Lencana Cabaran Kombat
        Text("🏆 Lencana Cabaran Kombat", color = P1Cyan, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        combatItems.forEach { def ->
            val rec = active.achievements[def.id] ?: StickmanAchievementRecord()
            val curProg = when (def.id) {
                "ALL_3_ARENAS" -> active.arenasWonCodes.size.coerceAtMost(3)
                "IRON_WALL" -> active.bestBlocksInMatch.coerceAtMost(5)
                "WIN_STREAK_3" -> active.bestWinStreak.coerceAtMost(3)
                "TOTAL_HITS_100" -> active.totalHits.coerceAtMost(100)
                else -> if (rec.unlocked) def.targetCount else 0
            }
            StickmanAchievementRow(
                def = def,
                record = rec,
                currentProgress = curProg,
                dateFormat = df,
                onClaim = { onClaim(def.id) }
            )
        }
    }
}

@Composable
private fun StickmanStatBox(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(DeepSurface, RoundedCornerShape(10.dp))
            .border(1.dp, color.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
            .padding(vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = color, fontWeight = FontWeight.Black, fontSize = 15.sp)
        Text(label, color = MutedText, fontSize = 10.sp)
    }
}

@Composable
private fun StickmanAchievementRow(
    def: StickmanAchievementDef,
    record: StickmanAchievementRecord,
    currentProgress: Int,
    dateFormat: SimpleDateFormat,
    onClaim: () -> Unit
) {
    val canClaim = record.unlocked && !record.claimed
    val isClaimed = record.claimed
    val borderColor = when {
        canClaim -> SpecialGold
        isClaimed -> def.badgeColor
        else -> BorderGray
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isClaimed) Color(0xFF162238) else if (canClaim) Color(0xFF2B2412) else CardSurface
        ),
        border = BorderStroke(if (canClaim || isClaimed) 1.8.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(
                        if (isClaimed || canClaim) def.badgeColor.copy(alpha = 0.22f) else DeepSurface,
                        CircleShape
                    )
                    .border(1.5.dp, if (isClaimed || canClaim) def.badgeColor else BorderGray, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when {
                        isClaimed -> Icons.Default.CheckCircle
                        canClaim -> Icons.Default.EmojiEvents
                        else -> Icons.Default.Lock
                    },
                    contentDescription = null,
                    tint = when {
                        isClaimed -> def.badgeColor
                        canClaim -> SpecialGold
                        else -> MutedText
                    },
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = def.title,
                    color = if (isClaimed || canClaim) PureWhite else MutedText,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                Text(def.description, color = MutedText, fontSize = 11.sp)

                if (isClaimed) {
                    val dateStr = if (record.claimedAt > 0L) dateFormat.format(Date(record.claimedAt)) else "-"
                    Text(
                        text = "✅ Sudah Di-Claim • Dicapai: $dateStr",
                        color = Color(0xFF69F0AE),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    val frac = if (def.targetCount > 0) (currentProgress.toFloat() / def.targetCount.toFloat()).coerceIn(0f, 1f) else 0f
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        LinearProgressIndicator(
                            progress = { frac },
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = if (canClaim) SpecialGold else def.badgeColor,
                            trackColor = DeepSurface
                        )
                        Text(
                            text = "$currentProgress/${def.targetCount}",
                            color = if (canClaim) SpecialGold else MutedText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (canClaim) {
                Button(
                    onClick = onClaim,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SpecialGold, contentColor = PureBlack),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Claim", fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun StickmanProfileFormDialog(
    title: String,
    initialName: String,
    initialAvatarId: Int,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedAvatar by remember { mutableIntStateOf(initialAvatarId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text(title, color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Pejuang") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Pilih Avatar Pahlawan:", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                val rows = StickmanAvatar.entries.chunked(4)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    rows.forEach { rowAvatars ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            rowAvatars.forEach { av ->
                                val isSel = selectedAvatar == av.id
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .background(av.bgColor, CircleShape)
                                        .border(if (isSel) 3.dp else 1.dp, if (isSel) SpecialGold else BorderGray, CircleShape)
                                        .clickable { selectedAvatar = av.id },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(av.emoji, fontSize = 24.sp)
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(name, selectedAvatar) },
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
private fun StickmanPlayingScreen(
    uiState: StickmanUiState,
    viewModel: StickmanViewModel,
    onEditName: () -> Unit,
    onOpenSettings: () -> Unit,
    onBackToMenu: () -> Unit
) {
    val botDisplayName = "Bot (${uiState.botDifficulty.labelBm})"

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
            // 1. HUD Atas: Bar Nyawa, Kuasa Khas, Menu & Tetapan
            StickmanHudBar(
                uiState = uiState,
                botDisplayName = botDisplayName,
                onEditName = onEditName,
                onBackToMenu = onBackToMenu,
                onSettings = onOpenSettings,
                onNewMatch = { viewModel.startNewMatch() }
            )

            // 2. Arena Skrin Penuh + Kawalan Joystick & Butang Bulat Lut Sinar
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

                // Banner Pusingan / K.O. / Juara
                uiState.bannerText?.let { banner ->
                    Column(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = if (isWide) 24.dp else 44.dp)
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
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { viewModel.startNewMatch() },
                                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
                                ) {
                                    Text("Lawan Semula", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = onBackToMenu,
                                    border = BorderStroke(1.5.dp, P1Cyan),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = P1Cyan)
                                ) {
                                    Text("Menu", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Joystick 4 Arah di Bucu Bawah Kiri
                VirtualJoystickPad(
                    size = if (isWide) 142.dp else 130.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = if (isWide) 22.dp else 12.dp, bottom = if (isWide) 16.dp else 12.dp),
                    onDirectionChange = { left, right, up, down ->
                        viewModel.setJoystickDirection(left, right, up, down)
                    }
                )

                // 3 Butang Bulat Aksi & Kuasa Khas di Bucu Bawah Kanan
                FloatingActionButtonsCluster(
                    energy = uiState.p1.energy,
                    isWide = isWide,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = if (isWide) 22.dp else 12.dp, bottom = if (isWide) 16.dp else 12.dp),
                    onPunch = { pressed -> viewModel.setActionInput { it.copy(punch = pressed) } },
                    onKick = { pressed -> viewModel.setActionInput { it.copy(kick = pressed) } },
                    onSpecial = { pressed -> viewModel.setActionInput { it.copy(special = pressed) } }
                )
            }
        }
    }
}

@Composable
private fun VirtualJoystickPad(
    size: Dp,
    modifier: Modifier = Modifier,
    onDirectionChange: (left: Boolean, right: Boolean, up: Boolean, down: Boolean) -> Unit
) {
    var knobOffset by remember { mutableStateOf(Offset.Zero) }
    var activeDir by remember { mutableStateOf("") }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Box(
            modifier = Modifier
                .size(size)
                .pointerInput(Unit) {
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val center = Offset(this.size.width / 2f, this.size.height / 2f)
                        val maxR = (minOf(this.size.width, this.size.height) / 2f) * 0.64f

                        fun handlePos(pos: Offset) {
                            val delta = pos - center
                            val dist = hypot(delta.x.toDouble(), delta.y.toDouble()).toFloat()
                            val clamped = if (dist > maxR && dist > 0.01f) {
                                Offset(delta.x / dist * maxR, delta.y / dist * maxR)
                            } else {
                                delta
                            }
                            knobOffset = clamped
                            val nx = if (maxR > 1f) clamped.x / maxR else 0f
                            val ny = if (maxR > 1f) clamped.y / maxR else 0f

                            val isLeft = nx < -0.26f
                            val isRight = nx > 0.26f
                            val isUp = ny < -0.36f
                            val isDown = ny > 0.38f

                            activeDir = when {
                                isDown -> "TEPIS"
                                isUp -> "LOMPAT"
                                isLeft -> "UNDUR"
                                isRight -> "MARA"
                                else -> ""
                            }
                            onDirectionChange(isLeft, isRight, isUp, isDown)
                        }

                        handlePos(down.position)
                        try {
                            drag(down.id) { change ->
                                change.consume()
                                handlePos(change.position)
                            }
                        } finally {
                            knobOffset = Offset.Zero
                            activeDir = ""
                            onDirectionChange(false, false, false, false)
                        }
                    }
                }
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val center = Offset(this.size.width / 2f, this.size.height / 2f)
                val baseR = minOf(this.size.width, this.size.height) / 2f - 4f
                val knobR = baseR * 0.42f

                // Tapak luar joystick lut sinar
                drawCircle(color = Color(0x66000000), radius = baseR, center = center)
                drawCircle(
                    color = if (knobOffset != Offset.Zero) P1Cyan.copy(alpha = 0.85f) else Color(0x88FFFFFF),
                    radius = baseR,
                    center = center,
                    style = Stroke(width = 3f)
                )

                // Penunjuk 4 arah (Atas, Bawah, Kiri, Kanan)
                val arrowDist = baseR * 0.72f
                val tri = baseR * 0.13f

                // Atas (Lompat)
                val upPath = Path().apply {
                    moveTo(center.x, center.y - arrowDist - tri)
                    lineTo(center.x - tri, center.y - arrowDist + tri * 0.6f)
                    lineTo(center.x + tri, center.y - arrowDist + tri * 0.6f)
                    close()
                }
                drawPath(upPath, Color(0xAA00E5FF))

                // Bawah (Tunduk & Tepis)
                val downPath = Path().apply {
                    moveTo(center.x, center.y + arrowDist + tri)
                    lineTo(center.x - tri, center.y + arrowDist - tri * 0.6f)
                    lineTo(center.x + tri, center.y + arrowDist - tri * 0.6f)
                    close()
                }
                drawPath(downPath, Color(0xAAFFD54F))

                // Kiri
                val leftPath = Path().apply {
                    moveTo(center.x - arrowDist - tri, center.y)
                    lineTo(center.x - arrowDist + tri * 0.6f, center.y - tri)
                    lineTo(center.x - arrowDist + tri * 0.6f, center.y + tri)
                    close()
                }
                drawPath(leftPath, Color(0x99FFFFFF))

                // Kanan
                val rightPath = Path().apply {
                    moveTo(center.x + arrowDist + tri, center.y)
                    lineTo(center.x + arrowDist - tri * 0.6f, center.y - tri)
                    lineTo(center.x + arrowDist - tri * 0.6f, center.y + tri)
                    close()
                }
                drawPath(rightPath, Color(0x99FFFFFF))

                // Tombol tengah (thumb knob)
                val knobCenter = center + knobOffset
                drawCircle(color = Color(0x99101824), radius = knobR, center = knobCenter)
                drawCircle(
                    color = if (knobOffset != Offset.Zero) P1Cyan else Color(0xCCFFFFFF),
                    radius = knobR,
                    center = knobCenter,
                    style = Stroke(width = 3.5f)
                )
                drawCircle(
                    color = Color(0x5500E5FF),
                    radius = knobR * 0.55f,
                    center = knobCenter
                )
            }
        }

        Text(
            text = if (activeDir.isNotEmpty()) activeDir else "▲ Lompat • ▼ Tepis",
            color = Color(0xCCFFFFFF),
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun FloatingActionButtonsCluster(
    energy: Float,
    isWide: Boolean,
    modifier: Modifier = Modifier,
    onPunch: (Boolean) -> Unit,
    onKick: (Boolean) -> Unit,
    onSpecial: (Boolean) -> Unit
) {
    val specialReady = energy >= 100f
    val mainSize = if (isWide) 68.dp else 62.dp
    val specialSize = if (isWide) 62.dp else 56.dp

    Box(
        modifier = modifier.size(if (isWide) 156.dp else 142.dp)
    ) {
        // Butang Kuasa Khas ⚡ (atas kanan)
        CircularFightButton(
            label = if (specialReady) "KUASA" else "${energy.toInt()}%",
            showBolt = true,
            accent = if (specialReady) SpecialGold else Color(0x8890CAF9),
            filled = specialReady,
            size = specialSize,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .offset(x = (-4).dp, y = 2.dp),
            onHold = onSpecial
        )

        // Butang Tendang (bawah kiri dalam kluster kanan)
        CircularFightButton(
            label = "Tendang",
            showBolt = false,
            accent = Color(0xFFFF7043),
            filled = false,
            size = mainSize,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .offset(x = 2.dp, y = (-12).dp),
            onHold = onKick
        )

        // Butang Tumbuk (bawah kanan - paling dekat ibu jari)
        CircularFightButton(
            label = "Tumbuk",
            showBolt = false,
            accent = P1Cyan,
            filled = false,
            size = mainSize,
            modifier = Modifier.align(Alignment.BottomEnd),
            onHold = onPunch
        )
    }
}

@Composable
private fun CircularFightButton(
    label: String,
    showBolt: Boolean,
    accent: Color,
    filled: Boolean,
    size: Dp,
    modifier: Modifier = Modifier,
    onHold: (Boolean) -> Unit
) {
    var pressed by remember { mutableStateOf(false) }
    val active = pressed || filled
    val bgColor = if (active) accent.copy(alpha = 0.92f) else Color(0x88121620)
    val textColor = if (active) PureBlack else PureWhite

    Box(
        modifier = modifier
            .size(size)
            .background(bgColor, CircleShape)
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
            if (showBolt) {
                Icon(
                    imageVector = Icons.Default.Bolt,
                    contentDescription = "Kuasa Khas",
                    tint = if (active) PureBlack else accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = label,
                color = textColor,
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (showBolt) 9.sp else 11.sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun StickmanHudBar(
    uiState: StickmanUiState,
    botDisplayName: String,
    onEditName: () -> Unit,
    onBackToMenu: () -> Unit,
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
            onClickName = onEditName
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
                        .border(1.dp, P1Cyan, RoundedCornerShape(6.dp))
                        .clickable { onBackToMenu() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Menu", tint = P1Cyan, modifier = Modifier.size(15.dp))
                }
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
            name = botDisplayName,
            hp = uiState.p2.hp,
            energy = uiState.p2.energy,
            roundsWon = uiState.p2RoundsWon,
            color = P2Red,
            isBot = true,
            alignRight = true,
            modifier = Modifier.weight(1f),
            onClickName = onSettings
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
        val isLandscape = size.width > size.height
        // Lantai duduk kemas di atas zon kawalan lut sinar supaya watak tidak terlindung oleh ibu jari
        val floorPx = if (isLandscape) size.height * 0.80f else size.height * 0.69f

        val fighterHeightPx = if (isLandscape) {
            minOf(size.height * 0.46f, size.width * 0.36f)
        } else {
            minOf(size.height * 0.38f, size.width * 0.48f)
        }
        val unitY = fighterHeightPx / StickmanViewModel.FIGHTER_HEIGHT

        val shakeX = if (uiState.screenShake > 0.2f) (Random.nextFloat() * 2f - 1f) * uiState.screenShake * unitY else 0f
        val shakeY = if (uiState.screenShake > 0.2f) (Random.nextFloat() * 2f - 1f) * uiState.screenShake * unitY else 0f

        withTransform({ translate(left = shakeX, top = shakeY) }) {
            drawArenaBackground(uiState.arenaTheme, floorPx)

            drawFighterShadow(uiState.p1, sx, floorPx, fighterHeightPx)
            drawFighterShadow(uiState.p2, sx, floorPx, fighterHeightPx)

            drawMartialFighter(uiState.p1, sx, unitY, floorPx, fighterHeightPx, uiState.timeSec)
            drawMartialFighter(uiState.p2, sx, unitY, floorPx, fighterHeightPx, uiState.timeSec)

            uiState.orbs.forEach { orb ->
                val ox = orb.x * sx
                val oy = floorPx - orb.y * unitY
                val orbR = fighterHeightPx * 0.11f
                drawCircle(orb.color.copy(alpha = 0.24f), radius = orbR * 2.1f, center = Offset(ox, oy))
                drawCircle(orb.color.copy(alpha = 0.62f), radius = orbR * 1.32f, center = Offset(ox, oy))
                drawCircle(PureWhite, radius = orbR * 0.68f, center = Offset(ox, oy))
            }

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
            val sunCenter = Offset(size.width * 0.50f, floorY * 0.54f)
            val sunR = minOf(size.width, floorY) * 0.25f
            drawCircle(Color(0x28FFE082), radius = sunR * 1.65f, center = sunCenter)
            drawCircle(Color(0x55FFD54F), radius = sunR * 1.22f, center = sunCenter)
            drawCircle(Color(0xFFFFF3C4), radius = sunR, center = sunCenter)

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

            for (i in 0..2) {
                val bx = size.width * (0.06f + i * 0.045f)
                drawLine(Color(0xAA170720), Offset(bx, floorY), Offset(bx - 12f, floorY * 0.18f), strokeWidth = 5f)
            }

            drawRect(
                brush = Brush.verticalGradient(listOf(Color.Transparent, Color(0x44FFBA08))),
                topLeft = Offset(0f, floorY * 0.78f),
                size = Size(size.width, floorY * 0.22f)
            )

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
            drawCircle(
                Color(0x33FF00AA),
                radius = minOf(size.width, floorY) * 0.26f,
                center = Offset(size.width * 0.5f, floorY * 0.45f)
            )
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
            drawCircle(Color(0xCCFFFFFF), radius = size.width * 0.06f, center = Offset(size.width * 0.20f, floorY * 0.25f))
            drawCircle(Color(0xDDFFFFFF), radius = size.width * 0.08f, center = Offset(size.width * 0.26f, floorY * 0.23f))
            drawCircle(Color(0xCCFFFFFF), radius = size.width * 0.06f, center = Offset(size.width * 0.74f, floorY * 0.22f))
            drawCircle(Color(0xDDFFFFFF), radius = size.width * 0.075f, center = Offset(size.width * 0.80f, floorY * 0.20f))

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

    val thighLen = H * 0.245f
    val shinLen = H * 0.235f
    val torsoLen = H * 0.305f
    val upperArmLen = H * 0.175f
    val forearmLen = H * 0.175f
    val headR = H * 0.088f

    val accent = if (f.hurtFlash > 0f) PureWhite else f.color
    val bodyDark = if (f.hurtFlash > 0f) Color(0xFFE0F7FA) else Color(0xFF141824)
    val backDark = if (f.hurtFlash > 0f) Color(0xFFB2EBF2) else Color(0xFF0C0F18)
    val rimColor = accent.copy(alpha = 0.92f)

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

    val hipY = baseY - (thighLen + shinLen) * (1f - pose.hipDrop).coerceIn(0.45f, 1.0f)
    val hip = Offset(baseX, hipY)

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

    val backKnee = jointFrom(hip, thighLen, pose.backThigh)
    val backFoot = jointFrom(backKnee, shinLen, pose.backShin)
    val frontKnee = jointFrom(hip, thighLen, pose.frontThigh)
    val frontFoot = jointFrom(frontKnee, shinLen, pose.frontShin)

    val backElbow = jointFrom(shoulder, upperArmLen, pose.backUpperArm)
    val backHand = jointFrom(backElbow, forearmLen, pose.backForearm)
    val frontElbow = jointFrom(shoulder, upperArmLen, pose.frontUpperArm)
    val frontHand = jointFrom(frontElbow, forearmLen, pose.frontForearm)

    drawTaperedSegment(shoulder, backElbow, H * 0.044f, H * 0.036f, backDark, rimColor.copy(alpha = 0.55f))
    drawTaperedSegment(backElbow, backHand, H * 0.036f, H * 0.028f, backDark, rimColor.copy(alpha = 0.55f))
    drawCircle(accent.copy(alpha = 0.7f), radius = H * 0.030f, center = backHand)

    drawTaperedSegment(hip, backKnee, H * 0.058f, H * 0.044f, backDark, rimColor.copy(alpha = 0.55f))
    drawTaperedSegment(backKnee, backFoot, H * 0.043f, H * 0.030f, backDark, rimColor.copy(alpha = 0.55f))

    drawTaperedSegment(shoulder, hip, H * 0.072f, H * 0.050f, bodyDark, rimColor)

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

    drawTaperedSegment(hip, frontKnee, H * 0.060f, H * 0.045f, bodyDark, rimColor)
    drawTaperedSegment(frontKnee, frontFoot, H * 0.044f, H * 0.031f, bodyDark, rimColor)
    drawCircle(accent, radius = H * 0.028f, center = frontFoot)

    drawCircle(bodyDark, radius = headR, center = headCenter)
    drawCircle(rimColor, radius = headR, center = headCenter, style = Stroke(width = (H * 0.016f).coerceAtLeast(2f)))

    val bandY = headCenter.y - headR * 0.25f
    drawLine(
        color = accent,
        start = Offset(headCenter.x - headR * 0.92f, bandY),
        end = Offset(headCenter.x + headR * 0.92f, bandY),
        strokeWidth = (headR * 0.34f).coerceAtLeast(3f),
        cap = StrokeCap.Round
    )
    val wave1 = sin(timeSec * 12f + f.id) * headR * 0.45f
    val wave2 = cos(timeSec * 11f + f.id) * headR * 0.60f
    val tailStart = Offset(headCenter.x - dir * headR * 0.88f, bandY)
    val tailMid = Offset(tailStart.x - dir * headR * 1.15f, tailStart.y + headR * 0.25f + wave1)
    val tailEnd = Offset(tailMid.x - dir * headR * 1.10f, tailMid.y + headR * 0.35f + wave2)
    drawLine(accent, tailStart, tailMid, strokeWidth = (headR * 0.24f).coerceAtLeast(2.5f), cap = StrokeCap.Round)
    drawLine(accent.copy(alpha = 0.8f), tailMid, tailEnd, strokeWidth = (headR * 0.16f).coerceAtLeast(2f), cap = StrokeCap.Round)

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

    drawTaperedSegment(shoulder, frontElbow, H * 0.046f, H * 0.038f, bodyDark, rimColor)
    drawTaperedSegment(frontElbow, frontHand, H * 0.038f, H * 0.030f, bodyDark, rimColor)
    drawCircle(accent, radius = H * 0.036f, center = frontHand)
    drawCircle(PureWhite.copy(alpha = 0.65f), radius = H * 0.016f, center = frontHand)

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

    if (f.action == FighterAction.BLOCK) {
        val shieldX = shoulder.x + dir * H * 0.24f
        val shieldTop = headCenter.y - headR * 0.6f
        val shieldBottom = baseY - H * 0.06f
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
private fun StickmanNameDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Nama Pejuang Anda", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nama Pejuang (Biru)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onSave(name) },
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
    botDifficulty: BotDifficulty,
    arenaTheme: ArenaTheme,
    onDismiss: () -> Unit,
    onUpdate: (BotDifficulty, ArenaTheme) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Tetapan Laga Lidi", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                // Tahap Bot (1P Lawan Bot Offline)
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.SmartToy, contentDescription = null, tint = SpecialGold, modifier = Modifier.size(18.dp))
                        Text("Tahap Bot (Offline)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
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
                                    .clickable { onUpdate(diff, arenaTheme) }
                                    .padding(vertical = 8.dp),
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
                                .clickable { onUpdate(botDifficulty, theme) }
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
