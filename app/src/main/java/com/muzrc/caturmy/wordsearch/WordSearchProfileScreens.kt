package com.muzrc.caturmy.wordsearch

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.drawscope.Stroke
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
import com.muzrc.caturmy.ui.theme.GlossyHighlightSheen
import com.muzrc.caturmy.ui.theme.GlossyObsidianBottom
import com.muzrc.caturmy.ui.theme.GlossyObsidianMid
import com.muzrc.caturmy.ui.theme.GlossyObsidianTop
import com.muzrc.caturmy.ui.theme.GlossySilverBorder
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import java.util.Locale

// ============================================================================
// PAPARAN 1: PILIH PROFIL PEMAIN CARI KATA
// ============================================================================

@Composable
fun WordSearchProfileSelectScreen(
    uiState: WordSearchUiState,
    onSelectProfile: (String) -> Unit,
    onCreateProfile: (String, Int) -> Unit,
    onUpdateProfile: (String, String, Int) -> Unit,
    onDeleteProfile: (String) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }
    var editingProfile by remember { mutableStateOf<WordSearchProfileData?>(null) }
    var deletingProfile by remember { mutableStateOf<WordSearchProfileData?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        WordGlossyCard(
            borderColor = GlossySilverBorder
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFF2D333E), Color(0xFF14171D))
                            )
                        )
                        .border(1.2.dp, GlossyGold.copy(alpha = 0.7f), RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Cari Kata",
                        tint = GlossyGold,
                        modifier = Modifier.size(26.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Cari Kata / Word Search",
                        color = PureWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Pilih profil pemain untuk lihat pingat, pencapaian & mula bermain.",
                        color = MutedText,
                        fontSize = 12.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Profil Pemain (${uiState.profiles.size})",
                color = PureWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
            Button(
                onClick = { showCreateDialog = true },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PureWhite,
                    contentColor = PureBlack
                ),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Tambah Profil",
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Profil Baru",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        uiState.profiles.forEach { profile ->
            val isActive = profile.id == uiState.activeProfileId
            val rank = profile.rank()
            val rankColor = Color(rank.accentHex)

            WordGlossyCard(
                borderColor = if (isActive) GlossyGold else GlossySilverBorder.copy(alpha = 0.65f),
                modifier = Modifier.clickable { onSelectProfile(profile.id) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    WordSearchAvatarBadge(
                        avatarId = profile.avatarId,
                        size = 54.dp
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
                                fontSize = 15.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (isActive) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GlossyGold.copy(alpha = 0.2f))
                                        .border(1.dp, GlossyGold.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                                        .padding(horizontal = 6.dp, vertical = 1.dp)
                                ) {
                                    Text(
                                        text = "AKTIF",
                                        color = GlossyGold,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(rankColor.copy(alpha = 0.16f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "${rank.title} • ${profile.rankPoints} pt",
                                    color = rankColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            if (profile.unclaimedAchievementCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(GlossyGold)
                                        .padding(horizontal = 6.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "+${profile.unclaimedAchievementCount} Tuntut",
                                        color = PureBlack,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        Text(
                            text = "Tamat/Menang: ${profile.wins} • Kata: ${profile.totalWordsFound} • Pingat: ${profile.unlockedMedalsCount()}/${WordSearchProgression.medals.size}",
                            color = MutedText,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { editingProfile = profile },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Profil",
                                tint = PureWhite.copy(alpha = 0.85f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (uiState.profiles.size > 1) {
                            IconButton(
                                onClick = { deletingProfile = profile },
                                modifier = Modifier.size(34.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = "Padam Profil",
                                    tint = Color(0xFFEF5350),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = "Masuk Lobi",
                            tint = MutedText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }

    if (showCreateDialog) {
        WordSearchProfileEditorDialog(
            title = "Tambah Profil Cari Kata",
            initialName = "",
            initialAvatarId = uiState.profiles.size % WordSearchAvatar.entries.size,
            confirmLabel = "Cipta Profil",
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, avatarId ->
                onCreateProfile(name, avatarId)
                showCreateDialog = false
            }
        )
    }

    editingProfile?.let { target ->
        WordSearchProfileEditorDialog(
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
            containerColor = DeepSurface,
            title = {
                Text(
                    text = "Padam Profil?",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Semua rekod pingat dan pencapaian untuk \"${target.name}\" akan dipadam secara kekal.",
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
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFD32F2F),
                        contentColor = PureWhite
                    )
                ) {
                    Text("Padam", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingProfile = null }) {
                    Text("Batal", color = PureWhite)
                }
            }
        )
    }
}

// ============================================================================
// PAPARAN 2: LOBI PROFIL, PINGAT & PENCAPAIAN CARI KATA
// ============================================================================

@Composable
fun WordSearchProfileLobbyScreen(
    uiState: WordSearchUiState,
    onBackToProfiles: () -> Unit,
    onUpdateProfile: (String, String, Int) -> Unit,
    onLanguage: (WordLanguage) -> Unit,
    onMode: (WordGameMode) -> Unit,
    onCycleBotDifficulty: () -> Unit,
    onDifficulty: (WordDifficulty) -> Unit,
    onCategory: (WordCategory) -> Unit,
    onSaveOpponentName: (String) -> Unit,
    onStartNewGame: () -> Unit,
    onResumeGame: () -> Unit,
    onClaimAchievement: (String) -> Unit
) {
    val profile = uiState.activeProfile
    val rank = profile.rank()
    val nextRank = profile.nextRank()
    val rankColor = Color(rank.accentHex)
    val rankProgress = remember(profile.rankPoints, rank, nextRank) {
        if (nextRank == null) {
            1f
        } else {
            val span = (nextRank.minPoints - rank.minPoints).coerceAtLeast(1)
            ((profile.rankPoints - rank.minPoints).toFloat() / span.toFloat()).coerceIn(0f, 1f)
        }
    }

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showOpponentDialog by remember { mutableStateOf(false) }
    var selectedMedal by remember { mutableStateOf<WordSearchMedalDef?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bar Atas: Balik ke senarai profil + Edit profil aktif
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardSurface)
                    .border(1.dp, GlossySilverBorder.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                    .clickable { onBackToProfiles() }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ArrowBack,
                    contentDescription = "Tukar Profil",
                    tint = PureWhite,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Tukar Profil",
                    color = PureWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardSurface)
                    .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                    .clickable { showEditProfileDialog = true }
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = "Sunting Profil",
                    tint = GlossyGold,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Sunting",
                    color = PureWhite,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Kad Hero Profil & Pangkat
        WordGlossyCard(borderColor = GlossyGold.copy(alpha = 0.75f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                WordSearchAvatarBadge(
                    avatarId = profile.avatarId,
                    size = 64.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = profile.name,
                        color = PureWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WorkspacePremium,
                            contentDescription = "Pangkat",
                            tint = rankColor,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = rank.title,
                            color = rankColor,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "• ${profile.rankPoints} mata",
                            color = MutedText,
                            fontSize = 12.sp
                        )
                    }
                    WordGlossyProgressBar(
                        progress = rankProgress,
                        fillColor = rankColor,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(7.dp)
                    )
                    Text(
                        text = if (nextRank != null) {
                            "Seterusnya: ${nextRank.title} (${profile.rankPoints}/${nextRank.minPoints} mata)"
                        } else {
                            "Pangkat Tertinggi Dicapai!"
                        },
                        color = MutedText,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(BorderGray.copy(alpha = 0.7f))
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                WordMiniStatColumn(
                    label = "Menang/Tamat",
                    value = "${profile.wins}",
                    valueColor = Color(0xFF81C784)
                )
                WordMiniStatColumn(
                    label = "Kata Jumpa",
                    value = "${profile.totalWordsFound}",
                    valueColor = GlossyGold
                )
                WordMiniStatColumn(
                    label = "Streak Max",
                    value = "${profile.bestWinStreak}",
                    valueColor = Color(0xFF80DEEA)
                )
                WordMiniStatColumn(
                    label = "Masa Terbaik",
                    value = formatLobbyTime(profile.bestTimeSeconds),
                    valueColor = PureWhite
                )
            }
        }

        // Kad Tetapan Pantas & Butang Mula Bermain
        WordGlossyCard(borderColor = GlossySilverBorder) {
            Text(
                text = "Tetapan Pusingan",
                color = PureWhite,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Baris 1: Bahasa + Mod Permainan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WordOptionChip(
                    label = "BM",
                    selected = uiState.language == WordLanguage.BM,
                    onClick = { onLanguage(WordLanguage.BM) },
                    modifier = Modifier.weight(0.75f)
                )
                WordOptionChip(
                    label = "EN",
                    selected = uiState.language == WordLanguage.EN,
                    onClick = { onLanguage(WordLanguage.EN) },
                    modifier = Modifier.weight(0.75f)
                )
                WordOptionChip(
                    label = "Solo",
                    selected = uiState.mode == WordGameMode.SOLO,
                    onClick = { onMode(WordGameMode.SOLO) },
                    modifier = Modifier.weight(1f)
                )
                WordOptionChip(
                    label = "2P",
                    selected = uiState.mode == WordGameMode.DUAL,
                    onClick = { onMode(WordGameMode.DUAL) },
                    modifier = Modifier.weight(0.85f)
                )
                WordOptionChip(
                    label = "Bot",
                    selected = uiState.mode == WordGameMode.BOT,
                    onClick = { onMode(WordGameMode.BOT) },
                    modifier = Modifier.weight(0.9f)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Baris 2: Saiz Papan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WordDifficulty.entries.forEach { diff ->
                    val label = if (uiState.language == WordLanguage.BM) {
                        "${diff.labelBm} (${diff.targetWords} kata)"
                    } else {
                        "${diff.labelEn} (${diff.targetWords} words)"
                    }
                    WordOptionChip(
                        label = label,
                        selected = uiState.difficulty == diff,
                        onClick = { onDifficulty(diff) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Opsyen tambahan untuk Bot atau 2P
            if (uiState.mode == WordGameMode.BOT) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DeepSurface)
                        .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                        .clickable { onCycleBotDifficulty() }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.SmartToy,
                            contentDescription = "Tahap Bot",
                            tint = GlossyGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Tahap Kelajuan Bot",
                            color = PureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "${uiState.botDifficulty.labelBm} (Ketik tukar)",
                        color = GlossyGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else if (uiState.mode == WordGameMode.DUAL) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(DeepSurface)
                        .border(1.dp, BorderGray, RoundedCornerShape(10.dp))
                        .clickable { showOpponentDialog = true }
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.People,
                            contentDescription = "Pemain 2",
                            tint = Color(0xFF90CAF9),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Lawan 2P: ${uiState.player2Name}",
                            color = PureWhite,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Text(
                        text = "Tukar Nama",
                        color = Color(0xFF90CAF9),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Baris 3: Kategori Tema
            Text(
                text = "Kategori Tema",
                color = MutedText,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(WordCategory.entries) { cat ->
                    val selected = uiState.category == cat
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) PureWhite else DeepSurface)
                            .border(
                                1.dp,
                                if (selected) PureWhite else BorderGray,
                                RoundedCornerShape(8.dp)
                            )
                            .clickable { onCategory(cat) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = cat.displayName(uiState.language),
                            color = if (selected) PureBlack else PureWhite,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Butang Mula / Sambung Permainan
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (uiState.hasOngoingGame) {
                    OutlinedButton(
                        onClick = onResumeGame,
                        border = BorderStroke(1.2.dp, GlossyGold),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(46.dp)
                    ) {
                        Text(
                            text = "Sambung",
                            color = GlossyGold,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Button(
                    onClick = onStartNewGame,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = PureBlack
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(46.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Mula Main",
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (uiState.hasOngoingGame) "Pusingan Baru" else "Mula Bermain",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        // Bahagian Pingat (6 Pingat dalam grid 3x2)
        WordGlossyCard(borderColor = GlossySilverBorder.copy(alpha = 0.8f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Pingat",
                        tint = GlossyGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Koleksi Pingat",
                        color = PureWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${profile.unlockedMedalsCount()} / ${WordSearchProgression.medals.size}",
                    color = GlossyGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            val medalRows = remember { WordSearchProgression.medals.chunked(3) }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                medalRows.forEach { rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEach { medal ->
                            val unlocked = medal.isUnlocked(profile)
                            WordSearchMedalTile(
                                medal = medal,
                                unlocked = unlocked,
                                onClick = { selectedMedal = medal },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Bahagian Pencapaian (14 Pencapaian + butang Tuntut)
        WordGlossyCard(borderColor = GlossySilverBorder.copy(alpha = 0.8f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Pencapaian",
                        tint = GlossyGold,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Pencapaian",
                        color = PureWhite,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (profile.unclaimedAchievementCount > 0) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(GlossyGold)
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "${profile.unclaimedAchievementCount} sedia dituntut",
                                color = PureBlack,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Text(
                        text = "${profile.claimedAchievementCount}/${WordSearchProgression.achievements.size}",
                        color = MutedText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                WordSearchProgression.achievements.forEach { def ->
                    val rec = profile.achievements[def.id]
                    val currentProgress = def.progress(profile).coerceAtMost(def.target)
                    WordSearchAchievementCard(
                        def = def,
                        currentProgress = currentProgress,
                        unlocked = rec?.unlocked == true || currentProgress >= def.target,
                        claimed = rec?.claimed == true,
                        onClaim = { onClaimAchievement(def.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
    }

    if (showEditProfileDialog) {
        WordSearchProfileEditorDialog(
            title = "Sunting Profil Aktif",
            initialName = profile.name,
            initialAvatarId = profile.avatarId,
            confirmLabel = "Simpan",
            onDismiss = { showEditProfileDialog = false },
            onConfirm = { name, avatarId ->
                onUpdateProfile(profile.id, name, avatarId)
                showEditProfileDialog = false
            }
        )
    }

    if (showOpponentDialog) {
        var oppName by remember(uiState.player2Name) { mutableStateOf(uiState.player2Name) }
        AlertDialog(
            onDismissRequest = { showOpponentDialog = false },
            containerColor = DeepSurface,
            title = {
                Text(
                    text = "Nama Pemain 2 (Mod 2P)",
                    color = PureWhite,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                OutlinedTextField(
                    value = oppName,
                    onValueChange = { oppName = it },
                    label = { Text("Nama Pemain 2") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveOpponentName(oppName.trim().ifEmpty { "Pemain 2" })
                        showOpponentDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PureWhite,
                        contentColor = PureBlack
                    )
                ) {
                    Text("Simpan", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showOpponentDialog = false }) {
                    Text("Batal", color = PureWhite)
                }
            }
        )
    }

    selectedMedal?.let { medal ->
        val isUnlocked = medal.isUnlocked(profile)
        AlertDialog(
            onDismissRequest = { selectedMedal = null },
            containerColor = DeepSurface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    WordMedalEmblem(
                        primary = Color(medal.primaryHex),
                        secondary = Color(medal.secondaryHex),
                        glyph = medal.glyph,
                        unlocked = isUnlocked,
                        size = 42.dp
                    )
                    Column {
                        Text(
                            text = medal.title,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = if (isUnlocked) "TERBUKA • ${medal.tierLabel}" else "TERKUNCI • ${medal.tierLabel}",
                            color = if (isUnlocked) GlossyGold else MutedText,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            text = {
                Text(
                    text = medal.requirementText,
                    color = PureWhite.copy(alpha = 0.9f),
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                TextButton(onClick = { selectedMedal = null }) {
                    Text("Tutup", color = GlossyGold, fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

// ============================================================================
// KOMPONEN GLOSSY, AVATAR, PINGAT & PENCAPAIAN
// ============================================================================

@Composable
private fun WordGlossyCard(
    borderColor: Color = GlossySilverBorder,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(GlossyObsidianTop, GlossyObsidianMid, GlossyObsidianBottom)
                )
            )
            .border(1.1.dp, borderColor, RoundedCornerShape(16.dp))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp)
                .background(
                    Brush.verticalGradient(
                        listOf(GlossyHighlightSheen, Color.Transparent)
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            content()
        }
    }
}

@Composable
private fun WordGlossyProgressBar(
    progress: Float,
    fillColor: Color,
    modifier: Modifier = Modifier
) {
    val clamped = progress.coerceIn(0f, 1f)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xFF232730))
            .border(0.7.dp, BorderGray, RoundedCornerShape(999.dp))
    ) {
        if (clamped > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(clamped)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(fillColor.copy(alpha = 0.8f), fillColor)
                        )
                    )
            )
        }
    }
}

@Composable
fun WordSearchAvatarBadge(
    avatarId: Int,
    size: Dp = 52.dp
) {
    val avatar = WordSearchAvatar.fromId(avatarId)
    val accent = Color(avatar.accentHex)
    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(
                Brush.radialGradient(
                    listOf(accent.copy(alpha = 0.28f), GlossyObsidianBottom)
                )
            )
            .border(1.6.dp, accent.copy(alpha = 0.85f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        WordAvatarGlyphCanvas(
            glyph = avatar.glyph,
            tint = accent,
            modifier = Modifier.size(size * 0.56f)
        )
    }
}

@Composable
private fun WordMedalEmblem(
    primary: Color,
    secondary: Color,
    glyph: WordAvatarGlyph,
    unlocked: Boolean,
    size: Dp = 44.dp
) {
    val topColor = if (unlocked) primary else Color(0xFF343942)
    val botColor = if (unlocked) secondary else Color(0xFF1A1D22)
    val border = if (unlocked) primary.copy(alpha = 0.9f) else BorderGray

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.verticalGradient(listOf(topColor, botColor)))
            .border(1.5.dp, border, CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (unlocked) {
            WordAvatarGlyphCanvas(
                glyph = glyph,
                tint = PureBlack.copy(alpha = 0.85f),
                modifier = Modifier.size(size * 0.52f)
            )
        } else {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Terkunci",
                tint = MutedText.copy(alpha = 0.7f),
                modifier = Modifier.size(size * 0.45f)
            )
        }
    }
}

@Composable
private fun WordAvatarGlyphCanvas(
    glyph: WordAvatarGlyph,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = Stroke(
            width = (w * 0.11f).coerceAtLeast(2f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        when (glyph) {
            WordAvatarGlyph.MAGNIFIER -> {
                val r = w * 0.30f
                val center = Offset(w * 0.42f, h * 0.42f)
                drawCircle(color = tint, radius = r, center = center, style = stroke)
                drawLine(
                    color = tint,
                    start = Offset(center.x + r * 0.72f, center.y + r * 0.72f),
                    end = Offset(w * 0.86f, h * 0.86f),
                    strokeWidth = (w * 0.13f).coerceAtLeast(2.5f),
                    cap = StrokeCap.Round
                )
            }
            WordAvatarGlyph.BOOK -> {
                drawRoundRect(
                    color = tint,
                    topLeft = Offset(w * 0.14f, h * 0.16f),
                    size = Size(w * 0.72f, h * 0.68f),
                    cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                    style = stroke
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.50f, h * 0.18f),
                    end = Offset(w * 0.50f, h * 0.82f),
                    strokeWidth = (w * 0.09f).coerceAtLeast(1.8f),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.26f, h * 0.38f),
                    end = Offset(w * 0.40f, h * 0.38f),
                    strokeWidth = (w * 0.08f).coerceAtLeast(1.5f),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.60f, h * 0.38f),
                    end = Offset(w * 0.74f, h * 0.38f),
                    strokeWidth = (w * 0.08f).coerceAtLeast(1.5f),
                    cap = StrokeCap.Round
                )
            }
            WordAvatarGlyph.COMPASS -> {
                val c = Offset(w * 0.50f, h * 0.50f)
                drawCircle(color = tint, radius = w * 0.40f, center = c, style = stroke)
                val diamond = Path().apply {
                    moveTo(w * 0.50f, h * 0.22f)
                    lineTo(w * 0.62f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.78f)
                    lineTo(w * 0.38f, h * 0.50f)
                    close()
                }
                drawPath(path = diamond, color = tint)
            }
            WordAvatarGlyph.OWL -> {
                val r = w * 0.16f
                drawCircle(color = tint, radius = r, center = Offset(w * 0.33f, h * 0.44f), style = stroke)
                drawCircle(color = tint, radius = r, center = Offset(w * 0.67f, h * 0.44f), style = stroke)
                drawCircle(color = tint, radius = w * 0.05f, center = Offset(w * 0.33f, h * 0.44f))
                drawCircle(color = tint, radius = w * 0.05f, center = Offset(w * 0.67f, h * 0.44f))
                val beak = Path().apply {
                    moveTo(w * 0.44f, h * 0.58f)
                    lineTo(w * 0.56f, h * 0.58f)
                    lineTo(w * 0.50f, h * 0.72f)
                    close()
                }
                drawPath(path = beak, color = tint)
                drawLine(
                    color = tint,
                    start = Offset(w * 0.20f, h * 0.24f),
                    end = Offset(w * 0.34f, h * 0.30f),
                    strokeWidth = (w * 0.10f).coerceAtLeast(2f),
                    cap = StrokeCap.Round
                )
                drawLine(
                    color = tint,
                    start = Offset(w * 0.80f, h * 0.24f),
                    end = Offset(w * 0.66f, h * 0.30f),
                    strokeWidth = (w * 0.10f).coerceAtLeast(2f),
                    cap = StrokeCap.Round
                )
            }
            WordAvatarGlyph.BOLT -> {
                val bolt = Path().apply {
                    moveTo(w * 0.56f, h * 0.10f)
                    lineTo(w * 0.24f, h * 0.54f)
                    lineTo(w * 0.48f, h * 0.54f)
                    lineTo(w * 0.42f, h * 0.90f)
                    lineTo(w * 0.76f, h * 0.44f)
                    lineTo(w * 0.52f, h * 0.44f)
                    close()
                }
                drawPath(path = bolt, color = tint)
            }
            WordAvatarGlyph.CROWN -> {
                val crown = Path().apply {
                    moveTo(w * 0.14f, h * 0.74f)
                    lineTo(w * 0.20f, h * 0.30f)
                    lineTo(w * 0.38f, h * 0.50f)
                    lineTo(w * 0.50f, h * 0.24f)
                    lineTo(w * 0.62f, h * 0.50f)
                    lineTo(w * 0.80f, h * 0.30f)
                    lineTo(w * 0.86f, h * 0.74f)
                    close()
                }
                drawPath(path = crown, color = tint)
            }
        }
    }
}

@Composable
private fun WordSearchMedalTile(
    medal: WordSearchMedalDef,
    unlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val primary = Color(medal.primaryHex)
    val secondary = Color(medal.secondaryHex)
    val borderColor = if (unlocked) primary.copy(alpha = 0.75f) else BorderGray.copy(alpha = 0.7f)

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (unlocked) {
                    Brush.verticalGradient(listOf(primary.copy(alpha = 0.16f), DeepSurface))
                } else {
                    Brush.verticalGradient(listOf(Color(0xFF17191E), Color(0xFF101216)))
                }
            )
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        WordMedalEmblem(
            primary = primary,
            secondary = secondary,
            glyph = medal.glyph,
            unlocked = unlocked,
            size = 42.dp
        )
        Text(
            text = medal.title,
            color = if (unlocked) PureWhite else MutedText,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = if (unlocked) medal.tierLabel else "TERKUNCI",
            color = if (unlocked) primary else MutedText.copy(alpha = 0.65f),
            fontSize = 9.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}

@Composable
private fun WordSearchAchievementCard(
    def: WordSearchAchievementDef,
    currentProgress: Int,
    unlocked: Boolean,
    claimed: Boolean,
    onClaim: () -> Unit
) {
    val fraction = if (def.target <= 0) 1f else (currentProgress.toFloat() / def.target.toFloat()).coerceIn(0f, 1f)
    val cardBorder = when {
        unlocked && !claimed -> GlossyGold
        claimed -> Color(0xFF43A047).copy(alpha = 0.7f)
        else -> BorderGray.copy(alpha = 0.7f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (unlocked && !claimed) {
                    Brush.horizontalGradient(listOf(GlossyGold.copy(alpha = 0.14f), DeepSurface))
                } else {
                    Brush.horizontalGradient(listOf(CardSurface, DeepSurface))
                }
            )
            .border(1.dp, cardBorder, RoundedCornerShape(12.dp))
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(
                    when {
                        claimed -> Color(0xFF2E7D32).copy(alpha = 0.25f)
                        unlocked -> GlossyGold.copy(alpha = 0.22f)
                        else -> Color(0xFF20232A)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = when {
                    claimed -> Icons.Default.CheckCircle
                    unlocked -> Icons.Default.EmojiEvents
                    else -> Icons.Default.Lock
                },
                contentDescription = def.title,
                tint = when {
                    claimed -> Color(0xFF66BB6A)
                    unlocked -> GlossyGold
                    else -> MutedText
                },
                modifier = Modifier.size(19.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = def.title,
                    color = PureWhite,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Text(
                    text = "+${def.rewardPoints} pt",
                    color = GlossyGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold
                )
            }

            Text(
                text = def.description,
                color = MutedText,
                fontSize = 11.sp,
                lineHeight = 14.sp
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WordGlossyProgressBar(
                    progress = fraction,
                    fillColor = if (claimed) Color(0xFF66BB6A) else GlossyGold,
                    modifier = Modifier
                        .weight(1f)
                        .height(5.dp)
                )
                Text(
                    text = "$currentProgress/${def.target}",
                    color = MutedText,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        when {
            unlocked && !claimed -> {
                Button(
                    onClick = onClaim,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GlossyGold,
                        contentColor = PureBlack
                    ),
                    shape = RoundedCornerShape(9.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = "Tuntut",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            claimed -> {
                Text(
                    text = "Selesai",
                    color = Color(0xFF66BB6A),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            else -> {
                Text(
                    text = "Kunci",
                    color = MutedText.copy(alpha = 0.65f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun WordOptionChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(9.dp))
            .background(if (selected) PureWhite else DeepSurface)
            .border(1.dp, if (selected) PureWhite else BorderGray, RoundedCornerShape(9.dp))
            .clickable { onClick() }
            .padding(horizontal = 6.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) PureBlack else PureWhite,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun WordMiniStatColumn(
    label: String,
    value: String,
    valueColor: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            color = valueColor,
            fontSize = 16.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = label,
            color = MutedText,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun WordSearchProfileEditorDialog(
    title: String,
    initialName: String,
    initialAvatarId: Int,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var nameInput by remember(initialName) { mutableStateOf(initialName) }
    var selectedAvatarId by remember(initialAvatarId) { mutableIntStateOf(initialAvatarId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DeepSurface,
        title = {
            Text(
                text = title,
                color = PureWhite,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 17.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { if (it.length <= 24) nameInput = it },
                    label = { Text("Nama Pemain") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Pilih Avatar",
                    color = MutedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                val avatarRows = remember { WordSearchAvatar.entries.chunked(3) }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    avatarRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowItems.forEach { avatar ->
                                val picked = selectedAvatarId == avatar.id
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (picked) Color(0xFF232834) else CardSurface)
                                        .border(
                                            width = if (picked) 1.5.dp else 1.dp,
                                            color = if (picked) GlossyGold else BorderGray,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .clickable { selectedAvatarId = avatar.id }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    WordSearchAvatarBadge(avatarId = avatar.id, size = 38.dp)
                                    Text(
                                        text = avatar.label,
                                        color = if (picked) GlossyGold else PureWhite,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        textAlign = TextAlign.Center,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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
                onClick = { onConfirm(nameInput, selectedAvatarId) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = PureWhite,
                    contentColor = PureBlack
                )
            ) {
                Text(confirmLabel, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = PureWhite)
            }
        }
    )
}

private fun formatLobbyTime(sec: Int): String {
    if (sec <= 0) return "--:--"
    val m = sec / 60
    val s = sec % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}
