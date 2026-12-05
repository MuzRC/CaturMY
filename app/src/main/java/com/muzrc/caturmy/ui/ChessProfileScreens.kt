package com.muzrc.caturmy.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.bot.BotDifficulty
import com.muzrc.caturmy.chess.ChessAchievementDef
import com.muzrc.caturmy.chess.ChessAvatar
import com.muzrc.caturmy.chess.ChessMedalDef
import com.muzrc.caturmy.chess.ChessPiece
import com.muzrc.caturmy.chess.ChessProfileData
import com.muzrc.caturmy.chess.ChessProgression
import com.muzrc.caturmy.chess.PieceColor
import com.muzrc.caturmy.data.AppSettings
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.DeepSurface
import com.muzrc.caturmy.ui.theme.GlossyGold
import com.muzrc.caturmy.ui.theme.GlossyObsidianBottom
import com.muzrc.caturmy.ui.theme.GlossyObsidianMid
import com.muzrc.caturmy.ui.theme.GlossyObsidianTop
import com.muzrc.caturmy.ui.theme.GlossySilverBorder
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite

// ============================================================================
// PAPARAN 1: PILIH PROFIL PEMAIN CATUR
// ============================================================================
@Composable
fun ChessProfileSelectScreen(
    uiState: ChessUiState,
    onSelectProfile: (String) -> Unit,
    onCreateProfile: (String, Int) -> Unit,
    onUpdateProfile: (String, String, Int) -> Unit,
    onDeleteProfile: (String) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<ChessProfileData?>(null) }
    var deletingProfile by remember { mutableStateOf<ChessProfileData?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF14161B), PureBlack, Color(0xFF060709))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Glossy Catur
        GlossyCardBox(
            borderColor = GlossySilverBorder,
            cornerRadius = 18.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                ChessAvatarBadge(
                    avatarId = ChessAvatar.KING_OBSIDIAN.id,
                    size = 56.dp,
                    highlighted = true
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "CATUR KLASIK",
                        color = MutedText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.6.sp
                    )
                    Text(
                        text = "Pilih Profil Pemain",
                        color = PureWhite,
                        fontSize = 21.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Rekod menang, pingat & pencapaian disimpan mengikut profil.",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Senarai Profil
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Profil Tersedia (${uiState.profiles.size})",
                color = PureWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            OutlinedButton(
                onClick = { showCreateDialog = true },
                border = BorderStroke(1.dp, PureWhite),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Profil Baru", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        uiState.profiles.forEach { profile ->
            val isLastActive = profile.id == uiState.activeProfileId
            val rank = profile.rank()
            val medalCount = profile.unlockedMedalsCount()

            GlossyCardBox(
                borderColor = if (isLastActive) PureWhite else GlossySilverBorder,
                borderWidth = if (isLastActive) 1.6.dp else 1.dp,
                cornerRadius = 16.dp,
                modifier = Modifier.clickable { onSelectProfile(profile.id) }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChessAvatarBadge(
                        avatarId = profile.avatarId,
                        size = 58.dp,
                        highlighted = isLastActive
                    )

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = profile.name,
                                color = PureWhite,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Box(
                                modifier = Modifier
                                    .background(Color(rank.accentHex).copy(alpha = 0.16f), RoundedCornerShape(6.dp))
                                    .border(1.dp, Color(rank.accentHex).copy(alpha = 0.65f), RoundedCornerShape(6.dp))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = rank.title,
                                    color = Color(rank.accentHex),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        Text(
                            text = "Menang ${profile.wins}  •  Seri ${profile.draws}  •  Kalah ${profile.losses}",
                            color = MutedText,
                            fontSize = 12.sp
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Default.WorkspacePremium,
                                    contentDescription = null,
                                    tint = GlossyGold,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "$medalCount/${ChessProgression.medals.size} Pingat",
                                    color = Color(0xFFE5EAF0),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    Icons.Default.EmojiEvents,
                                    contentDescription = null,
                                    tint = Color(0xFFB0BEC5),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${profile.unlockedAchievementCount}/${ChessProgression.achievements.size} Pencapaian",
                                    color = MutedText,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row {
                            IconButton(
                                onClick = { editingProfile = profile },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    Icons.Default.Edit,
                                    contentDescription = "Sunting",
                                    tint = MutedText,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            if (uiState.profiles.size > 1) {
                                IconButton(
                                    onClick = { deletingProfile = profile },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Padam",
                                        tint = Color(0xFFE57373),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        Icon(
                            Icons.Default.ChevronRight,
                            contentDescription = "Masuk",
                            tint = PureWhite,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = { showCreateDialog = true },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Cipta Profil Pemain Baru", fontWeight = FontWeight.ExtraBold, fontSize = 14.sp)
        }
    }

    if (showCreateDialog) {
        ChessProfileEditorDialog(
            title = "Profil Catur Baru",
            initialName = "",
            initialAvatarId = 0,
            confirmLabel = "Cipta & Masuk",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, avatarId ->
                onCreateProfile(name, avatarId)
                showCreateDialog = false
            }
        )
    }

    editingProfile?.let { target ->
        ChessProfileEditorDialog(
            title = "Sunting Profil",
            initialName = target.name,
            initialAvatarId = target.avatarId,
            confirmLabel = "Simpan",
            onDismiss = { editingProfile = null },
            onConfirm = { name, avatarId ->
                onUpdateProfile(target.id, name, avatarId)
                editingProfile = null
            }
        )
    }

    deletingProfile?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingProfile = null },
            containerColor = CardSurface,
            title = { Text("Padam Profil?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Profil \"${target.name}\" bersama semua statistik, pingat, dan pencapaiannya akan dipadam secara kekal.",
                    color = MutedText,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteProfile(target.id)
                        deletingProfile = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F), contentColor = PureWhite)
                ) {
                    Text("Padam", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingProfile = null }) {
                    Text("Batal", color = MutedText)
                }
            }
        )
    }
}

// ============================================================================
// PAPARAN 2: PROFIL PEMAIN + AVATAR -> PINGAT -> MULA MAIN -> ACHIEVEMENT
// ============================================================================
@Composable
fun ChessProfileLobbyScreen(
    uiState: ChessUiState,
    onBackToProfiles: () -> Unit,
    onUpdateProfile: (String, String, Int) -> Unit,
    onUpdateSettings: (AppSettings) -> Unit,
    onStartNewGame: () -> Unit,
    onResumeGame: () -> Unit,
    onClaimAchievement: (String) -> Unit
) {
    val profile = uiState.activeProfile
    val settings = uiState.settings
    val rank = profile.rank()
    val nextRank = profile.nextRank()

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showOpponentDialog by remember { mutableStateOf(false) }
    var inspectedMedal by remember { mutableStateOf<ChessMedalDef?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF15181E), PureBlack, Color(0xFF06070A))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Bar Navigasi Atas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A1D24))
                    .border(1.dp, GlossySilverBorder, RoundedCornerShape(10.dp))
                    .clickable { onBackToProfiles() }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Tukar Profil", tint = PureWhite, modifier = Modifier.size(16.dp))
                Text("Tukar Profil", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A1D24))
                    .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                    .clickable { showEditProfileDialog = true }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Sunting", tint = PureWhite, modifier = Modifier.size(15.dp))
                Text("Sunting", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            }
        }

        // 1. KAD PROFIL & AVATAR
        GlossyCardBox(
            borderColor = PureWhite.copy(alpha = 0.85f),
            borderWidth = 1.4.dp,
            cornerRadius = 20.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ChessAvatarBadge(
                    avatarId = profile.avatarId,
                    size = 86.dp,
                    highlighted = true
                )

                Text(
                    text = profile.name,
                    color = PureWhite,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color(rank.accentHex).copy(alpha = 0.18f), RoundedCornerShape(20.dp))
                            .border(1.dp, Color(rank.accentHex), RoundedCornerShape(20.dp))
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = rank.title.uppercase(),
                            color = Color(rank.accentHex),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp
                        )
                    }
                    Text(
                        text = "${profile.rankPoints} Mata",
                        color = MutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (nextRank != null) {
                    val span = (nextRank.minPoints - rank.minPoints).coerceAtLeast(1)
                    val progress = ((profile.rankPoints - rank.minPoints).toFloat() / span).coerceIn(0f, 1f)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 2.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Pangkat Seterusnya: ${nextRank.title}", color = MutedText, fontSize = 11.sp)
                            Text("${profile.rankPoints}/${nextRank.minPoints}", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = Color(rank.accentHex),
                            trackColor = Color(0xFF2A2F38)
                        )
                    }
                }

                HorizontalDivider(color = Color(0x28FFFFFF))

                // Bar Statistik Ringkas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    MiniStatColumn("Menang", "${profile.wins}", PureWhite)
                    MiniStatColumn("Seri", "${profile.draws}", Color(0xFFB0BEC5))
                    MiniStatColumn("Kalah", "${profile.losses}", Color(0xFF9E9E9E))
                    MiniStatColumn("Streak", "${profile.bestWinStreak}x", GlossyGold)
                }
            }
        }

        // 2. SENARAI PINGAT (MEDALS)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = GlossyGold, modifier = Modifier.size(18.dp))
                    Text("Senarai Pingat", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(
                    text = "${profile.unlockedMedalsCount()} / ${ChessProgression.medals.size} Dimiliki",
                    color = MutedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Grid 3x2 Pingat Glossy
            val medalRows = ChessProgression.medals.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                medalRows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { medal ->
                            val unlocked = medal.isUnlocked(profile)
                            ChessMedalTile(
                                medal = medal,
                                unlocked = unlocked,
                                onClick = { inspectedMedal = medal },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // 3. BAHAGIAN MULA MAIN
        GlossyCardBox(
            borderColor = PureWhite.copy(alpha = 0.7f),
            borderWidth = 1.2.dp,
            cornerRadius = 18.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text("Mula Permainan", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)

                // Pilih Mod: Lawan Bot vs 2 Pemain
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ModeSelectChip(
                        label = "Lawan Bot",
                        icon = Icons.Default.SmartToy,
                        selected = settings.chessVsBot,
                        onClick = { onUpdateSettings(settings.copy(chessVsBot = true)) },
                        modifier = Modifier.weight(1f)
                    )
                    ModeSelectChip(
                        label = "2 Pemain",
                        icon = Icons.Default.People,
                        selected = !settings.chessVsBot,
                        onClick = { onUpdateSettings(settings.copy(chessVsBot = false)) },
                        modifier = Modifier.weight(1f)
                    )
                }

                if (settings.chessVsBot) {
                    val currentDiff = BotDifficulty.fromCode(settings.chessBotLevel)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BotDifficulty.entries.forEach { diff ->
                            val selected = currentDiff == diff
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) PureWhite else Color(0xFF181B22))
                                    .border(1.dp, if (selected) PureWhite else BorderGray, RoundedCornerShape(8.dp))
                                    .clickable { onUpdateSettings(settings.copy(chessBotLevel = diff.code)) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = diff.labelBm,
                                    color = if (selected) PureBlack else PureWhite,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF171A21))
                            .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                            .clickable { showOpponentDialog = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Lawan (Buah Hitam)", color = MutedText, fontSize = 11.sp)
                            Text(settings.chessBlackName, color = PureWhite, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                        Icon(Icons.Default.Edit, contentDescription = "Tukar Nama Lawan", tint = MutedText, modifier = Modifier.size(16.dp))
                    }
                }

                // Jam Catur Ringkas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Jam:", color = MutedText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.width(2.dp))
                    listOf(0, 3, 5, 10, 15).forEach { mins ->
                        val selected = settings.timeControlMinutes == mins
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (selected) PureWhite else Color(0xFF181B22))
                                .border(1.dp, if (selected) PureWhite else BorderGray, RoundedCornerShape(7.dp))
                                .clickable { onUpdateSettings(settings.copy(timeControlMinutes = mins)) }
                                .padding(vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (mins == 0) "Off" else "${mins}m",
                                color = if (selected) PureBlack else PureWhite,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Butang Mula Main Utama
                Button(
                    onClick = onStartNewGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(22.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("MULA MAIN", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                }

                if (uiState.hasOngoingGame) {
                    OutlinedButton(
                        onClick = onResumeGame,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, GlossySilverBorder),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
                    ) {
                        Text(
                            text = "Sambung Permainan (${uiState.snapshot.moveHistory.size} langkah)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. SENARAI ACHIEVEMENT
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = PureWhite, modifier = Modifier.size(18.dp))
                    Text("Senarai Achievement", color = PureWhite, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (profile.unclaimedAchievementCount > 0) {
                        Box(
                            modifier = Modifier
                                .background(GlossyGold, RoundedCornerShape(8.dp))
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${profile.unclaimedAchievementCount} Sedia Tuntut",
                                color = PureBlack,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Text(
                        text = "${profile.unlockedAchievementCount}/${ChessProgression.achievements.size}",
                        color = MutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Susun: sedia dituntut di atas, diikuti sedang berjalan, kemudian sudah dituntut
            val sortedAchievements = remember(profile) {
                ChessProgression.achievements.sortedBy { def ->
                    val rec = profile.achievements[def.id]
                    when {
                        rec != null && rec.unlocked && !rec.claimed -> 0
                        rec == null || !rec.unlocked -> 1
                        else -> 2
                    }
                }
            }

            sortedAchievements.forEach { def ->
                val rec = profile.achievements[def.id]
                ChessAchievementCard(
                    def = def,
                    currentValue = def.progress(profile),
                    unlocked = rec?.unlocked == true,
                    claimed = rec?.claimed == true,
                    onClaim = { onClaimAchievement(def.id) }
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }

    if (showEditProfileDialog) {
        ChessProfileEditorDialog(
            title = "Sunting Profil Pemain",
            initialName = profile.name,
            initialAvatarId = profile.avatarId,
            confirmLabel = "Simpan",
            onDismiss = { showEditProfileDialog = false },
            onConfirm = { newName, newAvatarId ->
                onUpdateProfile(profile.id, newName, newAvatarId)
                showEditProfileDialog = false
            }
        )
    }

    if (showOpponentDialog) {
        var blackNameInput by remember(settings.chessBlackName) { mutableStateOf(settings.chessBlackName) }
        AlertDialog(
            onDismissRequest = { showOpponentDialog = false },
            containerColor = CardSurface,
            title = { Text("Nama Pemain Hitam", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = blackNameInput,
                    onValueChange = { blackNameInput = it },
                    label = { Text("Pemain Hitam") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onUpdateSettings(settings.copy(chessBlackName = blackNameInput.trim().ifEmpty { "Pemain Hitam" }))
                        showOpponentDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOpponentDialog = false }) {
                    Text("Batal", color = MutedText)
                }
            }
        )
    }

    inspectedMedal?.let { medal ->
        val isOwned = medal.isUnlocked(profile)
        AlertDialog(
            onDismissRequest = { inspectedMedal = null },
            containerColor = CardSurface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isOwned) Icons.Default.WorkspacePremium else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (isOwned) Color(medal.primaryHex) else MutedText
                    )
                    Text(medal.title, color = PureWhite, fontWeight = FontWeight.Bold)
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isOwned) "Status: Dimiliki" else "Status: Belum Dibuka",
                        color = if (isOwned) Color(medal.primaryHex) else MutedText,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = medal.requirementText,
                        color = PureWhite,
                        fontSize = 13.sp
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { inspectedMedal = null },
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
                ) {
                    Text("Tutup", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

// ============================================================================
// KOMPONEN UI GLOSSY HITAM / PUTIH
// ============================================================================

@Composable
fun GlossyCardBox(
    modifier: Modifier = Modifier,
    borderColor: Color = GlossySilverBorder,
    borderWidth: Dp = 1.dp,
    cornerRadius: Dp = 16.dp,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(GlossyObsidianTop, GlossyObsidianMid, GlossyObsidianBottom)
                )
            )
            .border(borderWidth, borderColor, shape)
    ) {
        // Kilauan kaca pepenjuru halus di belakang kandungan
        Canvas(modifier = Modifier.matchParentSize()) {
            val sheen = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width * 0.72f, 0f)
                lineTo(0f, size.height * 0.58f)
                close()
            }
            drawPath(
                path = sheen,
                brush = Brush.linearGradient(
                    colors = listOf(Color(0x1CFFFFFF), Color(0x05FFFFFF), Color.Transparent),
                    start = Offset.Zero,
                    end = Offset(size.width * 0.45f, size.height * 0.55f)
                )
            )
        }
        content()
    }
}

@Composable
fun ChessAvatarBadge(
    avatarId: Int,
    size: Dp,
    highlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val avatar = ChessAvatar.fromId(avatarId)
    val accent = Color(avatar.accentHex)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.28f),
                        Color(0xFF1D2129),
                        Color(0xFF0A0C10)
                    )
                )
            )
            .border(
                width = if (highlighted) 2.dp else 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(PureWhite, accent, Color(0xFF4B5563))
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        // Kilauan bulat atas avatar
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x45FFFFFF), Color.Transparent),
                    startY = 0f,
                    endY = this.size.height * 0.48f
                ),
                topLeft = Offset(this.size.width * 0.14f, this.size.height * 0.05f),
                size = androidx.compose.ui.geometry.Size(this.size.width * 0.72f, this.size.height * 0.40f)
            )
        }
        ChessPieceVector(
            piece = ChessPiece(avatar.pieceType, avatar.pieceColor),
            modifier = Modifier.fillMaxSize(0.74f)
        )
    }
}

@Composable
private fun ChessMedalTile(
    medal: ChessMedalDef,
    unlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = Color(medal.primaryHex)
    val secondary = Color(medal.secondaryHex)
    val shape = RoundedCornerShape(14.dp)

    Box(
        modifier = modifier
            .clip(shape)
            .background(
                if (unlocked) {
                    Brush.linearGradient(
                        colors = listOf(
                            primary.copy(alpha = 0.24f),
                            Color(0xFF161920),
                            secondary.copy(alpha = 0.22f)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF17191E), Color(0xFF0D0F13))
                    )
                }
            )
            .border(
                width = if (unlocked) 1.3.dp else 1.dp,
                color = if (unlocked) primary.copy(alpha = 0.85f) else Color(0xFF2B2F38),
                shape = shape
            )
            .clickable { onClick() }
            .padding(horizontal = 8.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(
                        if (unlocked) {
                            Brush.radialGradient(colors = listOf(primary, secondary))
                        } else {
                            Brush.radialGradient(colors = listOf(Color(0xFF282C34), Color(0xFF121418)))
                        }
                    )
                    .border(
                        width = 1.2.dp,
                        color = if (unlocked) PureWhite.copy(alpha = 0.85f) else Color(0xFF3A3F4A),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (unlocked) {
                    ChessPieceVector(
                        piece = ChessPiece(medal.pieceIcon, PieceColor.WHITE),
                        modifier = Modifier.fillMaxSize(0.72f)
                    )
                } else {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "Terkunci",
                        tint = Color(0xFF6B7280),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = medal.title,
                color = if (unlocked) PureWhite else Color(0xFF757D8A),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (unlocked) medal.tierLabel else "TERKUNCI",
                color = if (unlocked) primary else Color(0xFF555C68),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
        }
    }
}

@Composable
private fun ChessAchievementCard(
    def: ChessAchievementDef,
    currentValue: Int,
    unlocked: Boolean,
    claimed: Boolean,
    onClaim: () -> Unit
) {
    val clamped = currentValue.coerceAtMost(def.target)
    val progress = (clamped.toFloat() / def.target.coerceAtLeast(1)).coerceIn(0f, 1f)
    val readyToClaim = unlocked && !claimed

    GlossyCardBox(
        borderColor = when {
            readyToClaim -> GlossyGold
            claimed -> Color(0xFF66BB6A)
            else -> BorderGray
        },
        borderWidth = if (readyToClaim) 1.5.dp else 1.dp,
        cornerRadius = 14.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(13.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            when {
                                readyToClaim -> GlossyGold.copy(alpha = 0.22f)
                                claimed -> Color(0xFF66BB6A).copy(alpha = 0.18f)
                                else -> Color(0xFF1B1F27)
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                readyToClaim -> GlossyGold
                                claimed -> Color(0xFF66BB6A)
                                else -> Color(0xFF333944)
                            },
                            RoundedCornerShape(10.dp)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = when {
                            claimed -> Icons.Default.CheckCircle
                            readyToClaim -> Icons.Default.Star
                            else -> Icons.Default.EmojiEvents
                        },
                        contentDescription = null,
                        tint = when {
                            readyToClaim -> GlossyGold
                            claimed -> Color(0xFF81C784)
                            else -> Color(0xFF6B7280)
                        },
                        modifier = Modifier.size(20.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = def.title,
                            color = PureWhite,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Text(
                            text = "+${def.rewardPoints} Mata",
                            color = if (readyToClaim || claimed) GlossyGold else MutedText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = def.description,
                        color = MutedText,
                        fontSize = 11.sp
                    )
                }

                if (readyToClaim) {
                    Button(
                        onClick = onClaim,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GlossyGold, contentColor = PureBlack),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Text("Tuntut", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                    }
                } else if (claimed) {
                    Text(
                        text = "Selesai",
                        color = Color(0xFF81C784),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                } else {
                    Text(
                        text = "$clamped/${def.target}",
                        color = MutedText,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(4.dp)),
                color = when {
                    readyToClaim -> GlossyGold
                    claimed -> Color(0xFF66BB6A)
                    else -> PureWhite
                },
                trackColor = Color(0xFF272C35)
            )
        }
    }
}

@Composable
private fun ModeSelectChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) PureWhite else Color(0xFF181B22))
            .border(1.dp, if (selected) PureWhite else GlossySilverBorder, RoundedCornerShape(10.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 10.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (selected) PureBlack else PureWhite,
            modifier = Modifier.size(17.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            color = if (selected) PureBlack else PureWhite,
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun MiniStatColumn(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = valueColor, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = label, color = MutedText, fontSize = 11.sp)
    }
}

@Composable
private fun ChessProfileEditorDialog(
    title: String,
    initialName: String,
    initialAvatarId: Int,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedAvatarId by remember { mutableIntStateOf(initialAvatarId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text(title, color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Pemain") },
                    placeholder = { Text("Contoh: Muz") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Pilih Avatar Catur", color = PureWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                val avatarRows = ChessAvatar.entries.chunked(3)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    avatarRows.forEach { row ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            row.forEach { avatar ->
                                val chosen = selectedAvatarId == avatar.id
                                Column(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (chosen) Color(0xFF282E3A) else DeepSurface)
                                        .border(
                                            width = if (chosen) 1.5.dp else 1.dp,
                                            color = if (chosen) PureWhite else BorderGray,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedAvatarId = avatar.id }
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    ChessAvatarBadge(
                                        avatarId = avatar.id,
                                        size = 44.dp,
                                        highlighted = chosen
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = avatar.label.substringBefore(" "),
                                        color = if (chosen) PureWhite else MutedText,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name, selectedAvatarId) },
                colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = MutedText)
            }
        }
    )
}
