package com.muzrc.caturmy.snakes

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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.DeepSurface
import com.muzrc.caturmy.ui.theme.GlossyGold
import com.muzrc.caturmy.ui.theme.GlossySilverBorder
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite

private val SnakesEmeraldAccent = Color(0xFF4CAF50)
private val SnakesEmeraldBright = Color(0xFF69F0AE)
private val SnakesEmeraldBorder = Color(0xFF3D8B4C)
private val SnakesCardTop = Color(0xFF16241B)
private val SnakesCardMid = Color(0xFF101813)
private val SnakesCardBottom = Color(0xFF080D0A)

// ============================================================================
// PAPARAN 1: PILIH PROFIL PEMAIN DAM ULAR
// ============================================================================
@Composable
fun SnakesProfileSelectScreen(
    uiState: SnakesUiState,
    onSelectProfile: (String) -> Unit,
    onCreateProfile: (String, Int) -> Unit,
    onUpdateProfile: (String, String, Int) -> Unit,
    onDeleteProfile: (String) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<SnakesProfileData?>(null) }
    var deletingProfile by remember { mutableStateOf<SnakesProfileData?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0E1D14), PureBlack, Color(0xFF050807))
                )
            )
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header Glossy Dam Ular
        SnakesGlossyCardBox(
            borderColor = SnakesEmeraldBorder,
            cornerRadius = 18.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                SnakesAvatarBadge(
                    avatarId = SnakesAvatar.COBRA_EMERALD.id,
                    size = 56.dp,
                    highlighted = true
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "DAM ULAR RIMBA",
                        color = SnakesEmeraldBright,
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
                        text = "Rekod menang, pingat & pencapaian Petak 100 disimpan mengikut profil.",
                        color = MutedText,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Bar Tajuk Senarai Profil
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
                border = BorderStroke(1.dp, SnakesEmeraldAccent),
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

            SnakesGlossyCardBox(
                borderColor = if (isLastActive) SnakesEmeraldBright else GlossySilverBorder,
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
                    SnakesAvatarBadge(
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
                            text = "Menang ${profile.wins}  •  Kalah ${profile.losses}  •  Tangga ${profile.totalLaddersClimbed}",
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
                                    text = "$medalCount/${SnakesProgression.medals.size} Pingat",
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
                                    text = "${profile.unlockedAchievementCount}/${SnakesProgression.achievements.size} Pencapaian",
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
        SnakesProfileEditorDialog(
            title = "Profil Dam Ular Baru",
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
        SnakesProfileEditorDialog(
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
                    text = "Profil '${target.name}' bersama semua statistik, pingat, dan pencapaiannya akan dipadam secara kekal.",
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
// PAPARAN 2: PROFIL + AVATAR -> PINGAT -> MULA MAIN -> ACHIEVEMENT
// ============================================================================
@Composable
fun SnakesProfileLobbyScreen(
    uiState: SnakesUiState,
    storedNames: List<String>,
    onBackToProfiles: () -> Unit,
    onUpdateProfile: (String, String, Int) -> Unit,
    onChangePlayerCount: (Int) -> Unit,
    onToggleQuickBot: () -> Unit,
    onSaveNamesAndBots: (String, String, String, String, Int) -> Unit,
    onStartNewGame: () -> Unit,
    onResumeGame: () -> Unit,
    onClaimAchievement: (String) -> Unit
) {
    val profile = uiState.activeProfile
    val rank = profile.rank()
    val nextRank = profile.nextRank()
    val hasAnyBot = uiState.players.any { it.isBot }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showOpponentsDialog by remember { mutableStateOf(false) }
    var inspectedMedal by remember { mutableStateOf<SnakesMedalDef?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0E1E14), PureBlack, Color(0xFF050807))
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
                    .background(Color(0xFF132219))
                    .border(1.dp, SnakesEmeraldBorder, RoundedCornerShape(10.dp))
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
                    .background(Color(0xFF171D1A))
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
        SnakesGlossyCardBox(
            borderColor = SnakesEmeraldBright.copy(alpha = 0.85f),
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
                SnakesAvatarBadge(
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
                            trackColor = Color(0xFF1F2D24)
                        )
                    }
                }

                HorizontalDivider(color = Color(0x28FFFFFF))

                // Bar Statistik Ringkas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    SnakesMiniStatColumn("Menang", "${profile.wins}", PureWhite)
                    SnakesMiniStatColumn("Kalah", "${profile.losses}", Color(0xFF9E9E9E))
                    SnakesMiniStatColumn("Tangga", "${profile.totalLaddersClimbed}", SnakesEmeraldBright)
                    SnakesMiniStatColumn("Streak", "${profile.bestWinStreak}x", GlossyGold)
                }
            }
        }

        // 2. SENARAI PINGAT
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
                    text = "${profile.unlockedMedalsCount()} / ${SnakesProgression.medals.size} Dimiliki",
                    color = MutedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            val medalRows = SnakesProgression.medals.chunked(3)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                medalRows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowItems.forEach { medal ->
                            val unlocked = medal.isUnlocked(profile)
                            SnakesMedalTile(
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
        SnakesGlossyCardBox(
            borderColor = SnakesEmeraldAccent.copy(alpha = 0.78f),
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

                // Pilih Bilangan Pemain: 2P / 3P / 4P
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Pemain:", color = MutedText, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    listOf(2, 3, 4).forEach { count ->
                        val selected = uiState.playerCount == count
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) PureWhite else Color(0xFF151E18))
                                .border(1.dp, if (selected) PureWhite else BorderGray, RoundedCornerShape(8.dp))
                                .clickable { onChangePlayerCount(count) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$count Pemain",
                                color = if (selected) PureBlack else PureWhite,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Pilih Mod: Lawan Bot vs Pass & Play
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SnakesModeSelectChip(
                        label = "Lawan Bot",
                        icon = Icons.Default.SmartToy,
                        selected = hasAnyBot,
                        onClick = { if (!hasAnyBot) onToggleQuickBot() },
                        modifier = Modifier.weight(1f)
                    )
                    SnakesModeSelectChip(
                        label = "Pass & Play",
                        icon = Icons.Default.People,
                        selected = !hasAnyBot,
                        onClick = { if (hasAnyBot) onToggleQuickBot() },
                        modifier = Modifier.weight(1f)
                    )
                }

                // Ringkasan Lawan & Butang Sunting Slot Pemain/Bot
                val opponentSummary = uiState.players.drop(1).joinToString(" • ") { p ->
                    if (p.isBot) "${p.name} (AI)" else p.name
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF121C16))
                        .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                        .clickable { showOpponentsDialog = true }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Lawan Di Atas Papan", color = MutedText, fontSize = 11.sp)
                        Text(
                            text = opponentSummary.ifBlank { "Pemain 2" },
                            color = PureWhite,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Icon(Icons.Default.Edit, contentDescription = "Ubah Lawan", tint = MutedText, modifier = Modifier.size(16.dp))
                }

                // Butang Mula Main Utama
                Button(
                    onClick = onStartNewGame,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SnakesEmeraldAccent, contentColor = PureWhite)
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
                            text = "Sambung Permainan (${uiState.totalTurns} giliran)",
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
                        text = "${profile.unlockedAchievementCount}/${SnakesProgression.achievements.size}",
                        color = MutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            val sortedAchievements = remember(profile) {
                SnakesProgression.achievements.sortedBy { def ->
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
                SnakesAchievementCard(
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
        SnakesProfileEditorDialog(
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

    if (showOpponentsDialog) {
        SnakesNamesAndBotsDialog(
            initialNames = storedNames,
            initialBotMask = uiState.botMask,
            playerCount = uiState.playerCount,
            onDismiss = { showOpponentsDialog = false },
            onSave = { p1, p2, p3, p4, mask ->
                onSaveNamesAndBots(p1, p2, p3, p4, mask)
                showOpponentsDialog = false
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
// KOMPONEN UI GLOSSY & AVATAR VEKTOR DAM ULAR
// ============================================================================

@Composable
fun SnakesGlossyCardBox(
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
                    colors = listOf(SnakesCardTop, SnakesCardMid, SnakesCardBottom)
                )
            )
            .border(borderWidth, borderColor, shape)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val sheen = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width * 0.70f, 0f)
                lineTo(0f, size.height * 0.56f)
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
fun SnakesAvatarBadge(
    avatarId: Int,
    size: Dp,
    highlighted: Boolean = false,
    modifier: Modifier = Modifier
) {
    val avatar = SnakesAvatar.fromId(avatarId)
    val primary = Color(avatar.primaryHex)
    val secondary = Color(avatar.secondaryHex)
    val accent = Color(avatar.accentHex)

    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        primary.copy(alpha = 0.34f),
                        Color(0xFF142119),
                        Color(0xFF080C0A)
                    )
                )
            )
            .border(
                width = if (highlighted) 2.dp else 1.2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(PureWhite, accent, secondary)
                ),
                shape = CircleShape
            ),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawOval(
                brush = Brush.verticalGradient(
                    colors = listOf(Color(0x45FFFFFF), Color.Transparent),
                    startY = 0f,
                    endY = this.size.height * 0.46f
                ),
                topLeft = Offset(this.size.width * 0.14f, this.size.height * 0.05f),
                size = Size(this.size.width * 0.72f, this.size.height * 0.38f)
            )
        }
        SnakesEmblemVector(
            style = avatar.style,
            primary = primary,
            secondary = secondary,
            accent = accent,
            modifier = Modifier.fillMaxSize(0.72f)
        )
    }
}

@Composable
private fun SnakesEmblemVector(
    style: SnakesAvatarStyle,
    primary: Color,
    secondary: Color,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        when (style) {
            SnakesAvatarStyle.COBRA, SnakesAvatarStyle.VIPER -> drawAvatarSnake(w, h, primary, secondary, accent)
            SnakesAvatarStyle.DICE -> drawAvatarDice(w, h, primary)
            SnakesAvatarStyle.LADDER -> drawAvatarLadder(w, h, primary, accent)
            SnakesAvatarStyle.TOKEN -> drawAvatarToken(w, h, primary, secondary, accent)
            SnakesAvatarStyle.CROWN -> drawAvatarCrown(w, h, primary, accent)
        }
    }
}

private fun DrawScope.drawAvatarSnake(w: Float, h: Float, primary: Color, secondary: Color, accent: Color) {
    val body = Path().apply {
        moveTo(w * 0.24f, h * 0.80f)
        cubicTo(w * 0.78f, h * 0.82f, w * 0.80f, h * 0.50f, w * 0.48f, h * 0.48f)
        cubicTo(w * 0.20f, h * 0.46f, w * 0.22f, h * 0.22f, w * 0.62f, h * 0.24f)
    }
    drawPath(body, secondary, style = Stroke(width = w * 0.20f, cap = StrokeCap.Round))
    drawPath(body, primary, style = Stroke(width = w * 0.14f, cap = StrokeCap.Round))
    drawPath(body, accent.copy(alpha = 0.65f), style = Stroke(width = w * 0.045f, cap = StrokeCap.Round))

    // Kepala ular + lidah
    val headCenter = Offset(w * 0.64f, h * 0.24f)
    drawLine(Color(0xFFFF1744), headCenter + Offset(w * 0.12f, 0f), headCenter + Offset(w * 0.24f, -h * 0.04f), strokeWidth = (w * 0.045f).coerceAtLeast(1.2f), cap = StrokeCap.Round)
    drawCircle(primary, radius = w * 0.14f, center = headCenter)
    drawCircle(secondary, radius = w * 0.14f, center = headCenter, style = Stroke(width = (w * 0.03f).coerceAtLeast(1f)))
    drawCircle(PureWhite, radius = w * 0.048f, center = headCenter + Offset(w * 0.02f, -h * 0.035f))
    drawCircle(PureBlack, radius = w * 0.025f, center = headCenter + Offset(w * 0.03f, -h * 0.035f))
}

private fun DrawScope.drawAvatarDice(w: Float, h: Float, accent: Color) {
    val pad = w * 0.12f
    val boxSize = w - pad * 2f
    val corner = w * 0.16f
    drawRoundRect(
        brush = Brush.linearGradient(listOf(PureWhite, Color(0xFFD5DCE4))),
        topLeft = Offset(pad, pad),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(corner, corner)
    )
    drawRoundRect(
        color = accent,
        topLeft = Offset(pad, pad),
        size = Size(boxSize, boxSize),
        cornerRadius = CornerRadius(corner, corner),
        style = Stroke(width = (w * 0.055f).coerceAtLeast(1.6f))
    )
    val r = w * 0.07f
    val positions = listOf(
        Offset(w * 0.32f, h * 0.30f), Offset(w * 0.68f, h * 0.30f),
        Offset(w * 0.32f, h * 0.50f), Offset(w * 0.68f, h * 0.50f),
        Offset(w * 0.32f, h * 0.70f), Offset(w * 0.68f, h * 0.70f)
    )
    positions.forEach { drawCircle(accent, radius = r, center = it) }
}

private fun DrawScope.drawAvatarLadder(w: Float, h: Float, primary: Color, accent: Color) {
    val railW = (w * 0.10f).coerceAtLeast(2.5f)
    val rungW = (w * 0.075f).coerceAtLeast(2f)
    val sL = Offset(w * 0.24f, h * 0.84f)
    val eL = Offset(w * 0.44f, h * 0.16f)
    val sR = Offset(w * 0.56f, h * 0.84f)
    val eR = Offset(w * 0.76f, h * 0.16f)

    for (i in 1..4) {
        val t = i / 5f
        val p1 = Offset(sL.x + (eL.x - sL.x) * t, sL.y + (eL.y - sL.y) * t)
        val p2 = Offset(sR.x + (eR.x - sR.x) * t, sR.y + (eR.y - sR.y) * t)
        drawLine(accent, p1, p2, strokeWidth = rungW, cap = StrokeCap.Round)
    }
    drawLine(primary, sL, eL, strokeWidth = railW, cap = StrokeCap.Round)
    drawLine(primary, sR, eR, strokeWidth = railW, cap = StrokeCap.Round)
}

private fun DrawScope.drawAvatarToken(w: Float, h: Float, primary: Color, secondary: Color, accent: Color) {
    val c = Offset(w * 0.5f, h * 0.5f)
    val r = w * 0.38f
    drawCircle(
        brush = Brush.radialGradient(listOf(accent, primary, secondary), center = c - Offset(r * 0.25f, r * 0.25f), radius = r * 1.4f),
        radius = r,
        center = c
    )
    drawCircle(PureWhite, radius = r, center = c, style = Stroke(width = (w * 0.06f).coerceAtLeast(1.8f)))
    drawCircle(Color(0x66FFFFFF), radius = r * 0.58f, center = c, style = Stroke(width = (w * 0.04f).coerceAtLeast(1.2f)))
}

private fun DrawScope.drawAvatarCrown(w: Float, h: Float, primary: Color, accent: Color) {
    val crown = Path().apply {
        moveTo(w * 0.18f, h * 0.74f)
        lineTo(w * 0.14f, h * 0.34f)
        lineTo(w * 0.35f, h * 0.50f)
        lineTo(w * 0.50f, h * 0.24f)
        lineTo(w * 0.65f, h * 0.50f)
        lineTo(w * 0.86f, h * 0.34f)
        lineTo(w * 0.82f, h * 0.74f)
        close()
    }
    drawPath(
        crown,
        Brush.linearGradient(listOf(GlossyGold, accent, primary)),
        style = Fill
    )
    drawPath(
        crown,
        PureWhite,
        style = Stroke(width = (w * 0.045f).coerceAtLeast(1.4f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

@Composable
private fun SnakesMedalTile(
    medal: SnakesMedalDef,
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
                            Color(0xFF131D16),
                            secondary.copy(alpha = 0.22f)
                        )
                    )
                } else {
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF151B17), Color(0xFF0C100E))
                    )
                }
            )
            .border(
                width = if (unlocked) 1.3.dp else 1.dp,
                color = if (unlocked) primary.copy(alpha = 0.85f) else Color(0xFF26312A),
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
                            Brush.radialGradient(colors = listOf(Color(0xFF222B25), Color(0xFF101512)))
                        }
                    )
                    .border(
                        width = 1.2.dp,
                        color = if (unlocked) PureWhite.copy(alpha = 0.85f) else Color(0xFF334038),
                        shape = CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (unlocked) {
                    SnakesEmblemVector(
                        style = medal.iconStyle,
                        primary = PureWhite,
                        secondary = secondary,
                        accent = primary,
                        modifier = Modifier.fillMaxSize(0.72f)
                    )
                } else {
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "Terkunci",
                        tint = Color(0xFF66746B),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = medal.title,
                color = if (unlocked) PureWhite else Color(0xFF738178),
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = if (unlocked) medal.tierLabel else "TERKUNCI",
                color = if (unlocked) primary else Color(0xFF525E56),
                fontSize = 9.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp
            )
        }
    }
}

@Composable
private fun SnakesAchievementCard(
    def: SnakesAchievementDef,
    currentValue: Int,
    unlocked: Boolean,
    claimed: Boolean,
    onClaim: () -> Unit
) {
    val clamped = currentValue.coerceAtMost(def.target)
    val progress = (clamped.toFloat() / def.target.coerceAtLeast(1)).coerceIn(0f, 1f)
    val readyToClaim = unlocked && !claimed

    SnakesGlossyCardBox(
        borderColor = when {
            readyToClaim -> GlossyGold
            claimed -> SnakesEmeraldBright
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
                                claimed -> SnakesEmeraldAccent.copy(alpha = 0.20f)
                                else -> Color(0xFF152019)
                            }
                        )
                        .border(
                            1.dp,
                            when {
                                readyToClaim -> GlossyGold
                                claimed -> SnakesEmeraldBright
                                else -> Color(0xFF2D3E33)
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
                            claimed -> SnakesEmeraldBright
                            else -> Color(0xFF6E7D73)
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
                        color = SnakesEmeraldBright,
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
                    claimed -> SnakesEmeraldBright
                    else -> SnakesEmeraldAccent
                },
                trackColor = Color(0xFF1F2B23)
            )
        }
    }
}

@Composable
private fun SnakesModeSelectChip(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) PureWhite else Color(0xFF151E18))
            .border(1.dp, if (selected) PureWhite else SnakesEmeraldBorder, RoundedCornerShape(10.dp))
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
private fun SnakesMiniStatColumn(label: String, value: String, valueColor: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, color = valueColor, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
        Text(text = label, color = MutedText, fontSize = 11.sp)
    }
}

@Composable
private fun SnakesProfileEditorDialog(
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

                Text("Pilih Avatar Dam Ular", color = PureWhite, fontSize = 13.sp, fontWeight = FontWeight.Bold)

                val avatarRows = SnakesAvatar.entries.chunked(3)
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
                                        .background(if (chosen) Color(0xFF192B20) else DeepSurface)
                                        .border(
                                            width = if (chosen) 1.5.dp else 1.dp,
                                            color = if (chosen) SnakesEmeraldBright else BorderGray,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedAvatarId = avatar.id }
                                        .padding(horizontal = 8.dp, vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    SnakesAvatarBadge(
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
