package com.muzrc.caturmy.math

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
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

private val MathGold = Color(0xFFFFD54F)
private val MathCyan = Color(0xFF29B6F6)
private val MathGreen = Color(0xFF43A047)
private val MathRed = Color(0xFFEF5350)
private val MathPurple = Color(0xFFAB47BC)
private val MathOrange = Color(0xFFFF9800)

private val ChoicePalette = listOf(
    Color(0xFF1E88E5), // Biru Ceria
    Color(0xFF8E24AA), // Ungu Ceria
    Color(0xFFFB8C00), // Oren Ceria
    Color(0xFF00897B)  // Hijau Toska Ceria
)

@Composable
fun MathGameScreen(
    uiState: MathUiState,
    viewModel: MathViewModel
) {
    var showEditProfileDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0E1324), Color(0xFF151C36), Color(0xFF0A0D18))
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Bar Tab Dalaman: MAIN & PROFIL (dengan lencana notifikasi Claim!)
            MathTopTabBar(
                selectedTab = uiState.selectedTab,
                unclaimedCount = uiState.profile.unclaimedCount(),
                onSelectTab = { viewModel.selectTab(it) }
            )

            // 2. Kandungan Tab
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                when (uiState.selectedTab) {
                    MathTab.PLAY -> when (uiState.phase) {
                        MathPhase.SETUP -> MathSetupView(
                            uiState = uiState,
                            viewModel = viewModel,
                            onEditProfile = { showEditProfileDialog = true }
                        )
                        MathPhase.PLAYING -> MathPlayingView(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                        MathPhase.RESULT -> MathResultView(
                            uiState = uiState,
                            viewModel = viewModel
                        )
                    }
                    MathTab.PROFILE -> MathProfileView(
                        profile = uiState.profile,
                        onEditProfile = { showEditProfileDialog = true },
                        onClaim = { viewModel.claimAchievement(it) }
                    )
                }
            }
        }

        // 3. Efek Konfeti & Bintang Ceria di atas skrin (tidak menghalang sentuhan!)
        if (uiState.confetti.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                uiState.confetti.forEach { pt ->
                    val alpha = (pt.life / pt.maxLife).coerceIn(0f, 1f)
                    drawCircle(
                        color = pt.color.copy(alpha = alpha),
                        radius = pt.size,
                        center = Offset(pt.x * size.width, pt.y * size.height)
                    )
                }
            }
        }

        // 4. Banner Notifikasi Emas bila Pencapaian Terbuka / Di-Claim
        AnimatedVisibility(
            visible = uiState.unlockedToast != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 58.dp, start = 16.dp, end = 16.dp)
        ) {
            uiState.unlockedToast?.let { toast ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xF02B1D00)),
                    border = BorderStroke(2.dp, MathGold),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = toast,
                        color = MathGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }

    if (showEditProfileDialog) {
        MathEditProfileDialog(
            currentName = uiState.profile.playerName,
            currentAvatarId = uiState.profile.avatarId,
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, avId ->
                viewModel.updatePlayerProfile(name, avId)
                showEditProfileDialog = false
            }
        )
    }
}

@Composable
private fun MathTopTabBar(
    selectedTab: MathTab,
    unclaimedCount: Int,
    onSelectTab: (MathTab) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1A223D), RoundedCornerShape(14.dp))
            .border(1.5.dp, Color(0xFF344270), RoundedCornerShape(14.dp))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        val playSelected = selectedTab == MathTab.PLAY
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (playSelected) MathCyan else Color.Transparent)
                .clickable { onSelectTab(MathTab.PLAY) }
                .padding(vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.PlayArrow,
                    contentDescription = "Main",
                    tint = if (playSelected) PureBlack else PureWhite,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Main Kuiz",
                    color = if (playSelected) PureBlack else PureWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
        }

        val profileSelected = selectedTab == MathTab.PROFILE
        Box(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(10.dp))
                .background(if (profileSelected) MathGold else Color.Transparent)
                .clickable { onSelectTab(MathTab.PROFILE) }
                .padding(vertical = 9.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    Icons.Default.Person,
                    contentDescription = "Profil",
                    tint = if (profileSelected) PureBlack else PureWhite,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Profil & Piala",
                    color = if (profileSelected) PureBlack else PureWhite,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                if (unclaimedCount > 0) {
                    Box(
                        modifier = Modifier
                            .background(MathRed, CircleShape)
                            .padding(horizontal = 6.dp, vertical = 1.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$unclaimedCount",
                            color = PureWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Black
                        )
                    }
                }
            }
        }
    }
}

// =============================================================================
// 1. SKRIN PILIHAN / SETUP CABARAN MATEMATIK (CERIA & BERWARNA)
// =============================================================================
@Composable
private fun MathSetupView(
    uiState: MathUiState,
    viewModel: MathViewModel,
    onEditProfile: () -> Unit
) {
    val avatar = MathAvatar.fromId(uiState.profile.avatarId)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Kad Mini Profil Ceria
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onEditProfile() },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1C2747)),
            border = BorderStroke(1.5.dp, avatar.ringColor),
            shape = RoundedCornerShape(16.dp)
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
                        .size(52.dp)
                        .background(avatar.bgColor, CircleShape)
                        .border(2.5.dp, avatar.ringColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(avatar.emoji, fontSize = 26.sp)
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = uiState.profile.playerName,
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MathCyan, modifier = Modifier.size(14.dp))
                    }
                    Text(
                        text = "🏅 ${uiState.profile.currentClaimedRankTitle()}",
                        color = MathGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Jumlah Betul: ${uiState.profile.totalCorrectAllTime}  •  Piala: ${uiState.profile.claimedCount()}/16",
                        color = Color(0xFFB8C7E8),
                        fontSize = 11.sp
                    )
                }
            }
        }

        // Pilih Mod Permainan
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17203B)),
            border = BorderStroke(1.dp, Color(0xFF303F6E)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("1. Pilih Mod Permainan", color = MathGold, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MathGameMode.entries.forEach { m ->
                        val selected = uiState.mode == m
                        val accent = if (m == MathGameMode.TIMED_60) MathOrange else MathCyan
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) accent else Color(0xFF10162B))
                                .border(2.dp, accent, RoundedCornerShape(12.dp))
                                .clickable { viewModel.setMode(m) }
                                .padding(horizontal = 10.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = if (m == MathGameMode.TIMED_60) "⏱️ ${m.label}" else "🌈 ${m.label}",
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 13.sp,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (m == MathGameMode.TIMED_60) "Soalan tanpa had" else "Tiada had masa",
                                    color = if (selected) Color(0xCC000000) else Color(0xFFAAB8D9),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }

                // Pilihan jumlah soalan jika Mod Santai dipilih
                if (uiState.mode == MathGameMode.RELAXED) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bilangan Soalan:", color = PureWhite, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        listOf(10, 20, 30).forEach { count ->
                            val selected = uiState.relaxedQuestionCount == count
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) MathGold else Color(0xFF10162B))
                                    .border(1.5.dp, MathGold, RoundedCornerShape(8.dp))
                                    .clickable { viewModel.setRelaxedCount(count) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "$count",
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pilih Operasi Matematik (+, -, ×, ÷, Campur)
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17203B)),
            border = BorderStroke(1.dp, Color(0xFF303F6E)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("2. Pilih Operasi Kira", color = MathCyan, fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    MathOperation.entries.forEach { op ->
                        val selected = uiState.operation == op
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) op.color else Color(0xFF10162B))
                                .border(2.dp, op.color, RoundedCornerShape(12.dp))
                                .clickable { viewModel.setOperation(op) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = op.symbol,
                                    color = if (selected) PureBlack else op.color,
                                    fontWeight = FontWeight.Black,
                                    fontSize = if (op == MathOperation.MIX) 15.sp else 20.sp
                                )
                                Text(
                                    text = op.label,
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Pilih Tahap Kesukaran
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF17203B)),
            border = BorderStroke(1.dp, Color(0xFF303F6E)),
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("3. Pilih Tahap Kesukaran", color = Color(0xFF81C784), fontWeight = FontWeight.ExtraBold, fontSize = 13.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    MathDifficulty.entries.forEach { diff ->
                        val selected = uiState.difficulty == diff
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selected) diff.color else Color(0xFF10162B))
                                .border(2.dp, diff.color, RoundedCornerShape(12.dp))
                                .clickable { viewModel.setDifficulty(diff) }
                                .padding(vertical = 11.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = diff.label,
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "+${diff.pointsPerCorrect} mata",
                                    color = if (selected) Color(0xCC000000) else Color(0xFFAAB8D9),
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // Butang Besar MULA CABARAN
        Button(
            onClick = { viewModel.startGame() },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MathGreen, contentColor = PureWhite)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(26.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("MULA CABARAN MATEMATIK!", fontWeight = FontWeight.Black, fontSize = 16.sp)
        }
    }
}

// =============================================================================
// 2. SKRIN BERMAIN (4 PILIHAN JAWAPAN BESAR, BERWARNA & KOMBO CERIA)
// =============================================================================
@Composable
private fun MathPlayingView(
    uiState: MathUiState,
    viewModel: MathViewModel
) {
    val q = uiState.currentQuestion ?: return
    val progress = if (uiState.mode == MathGameMode.TIMED_60) {
        (uiState.timeLeftSec / 60f).coerceIn(0f, 1f)
    } else {
        (uiState.questionIndex.toFloat() / uiState.relaxedQuestionCount.toFloat()).coerceIn(0f, 1f)
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // HUD Atas Semasa Main: Masa/Soalan, Skor, Kombo & Keluar
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1A2342), RoundedCornerShape(14.dp))
                    .border(1.5.dp, Color(0xFF344578), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Icon(
                        imageVector = if (uiState.mode == MathGameMode.TIMED_60) Icons.Default.Timer else Icons.Default.Star,
                        contentDescription = null,
                        tint = if (uiState.mode == MathGameMode.TIMED_60 && uiState.timeLeftSec <= 10) MathRed else MathGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (uiState.mode == MathGameMode.TIMED_60) "${uiState.timeLeftSec}s" else "${uiState.questionIndex}/${uiState.relaxedQuestionCount}",
                        color = if (uiState.mode == MathGameMode.TIMED_60 && uiState.timeLeftSec <= 10) MathRed else PureWhite,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("SKOR", color = Color(0xFF9EB0D8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${uiState.score}",
                        color = MathGold,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "✅${uiState.correctCount}",
                        color = Color(0xFF69F0AE),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF2B1C2E))
                            .border(1.dp, MathRed, RoundedCornerShape(8.dp))
                            .clickable { viewModel.backToSetup() }
                            .padding(horizontal = 9.dp, vertical = 5.dp)
                    ) {
                        Text("Tamat", color = MathRed, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Bar Kemajuan / Masa
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(6.dp)),
                color = if (uiState.mode == MathGameMode.TIMED_60 && uiState.timeLeftSec <= 10) MathRed else MathCyan,
                trackColor = Color(0xFF1F2A4D)
            )
        }

        // Kad Soalan Besar & Berwarna di Tengah
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Lencana Kombo Menyala bila >= 2 berturut-turut!
            if (uiState.currentStreak >= 2) {
                Row(
                    modifier = Modifier
                        .background(Color(0xFF4A2100), RoundedCornerShape(20.dp))
                        .border(1.5.dp, MathGold, RoundedCornerShape(20.dp))
                        .padding(horizontal = 14.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Default.LocalFireDepartment, contentDescription = null, tint = MathOrange, modifier = Modifier.size(18.dp))
                    Text(
                        text = "KOMBO ×${uiState.currentStreak}!",
                        color = MathGold,
                        fontWeight = FontWeight.Black,
                        fontSize = 13.sp
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(2.5.dp, q.operation.color),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1C274A))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .background(q.operation.color.copy(alpha = 0.22f), RoundedCornerShape(10.dp))
                            .border(1.dp, q.operation.color, RoundedCornerShape(10.dp))
                            .padding(horizontal = 12.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "${q.operation.label.uppercase()} • ${uiState.difficulty.label.uppercase()}",
                            color = q.operation.color,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = q.text,
                        color = PureWhite,
                        fontSize = 40.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        textAlign = TextAlign.Center
                    )

                    val fb = uiState.feedbackText
                    Text(
                        text = fb ?: "Pilih jawapan yang tepat di bawah!",
                        color = when (uiState.lastAnswerCorrect) {
                            true -> Color(0xFF69F0AE)
                            false -> Color(0xFFFF8A80)
                            null -> Color(0xFFAAB8D9)
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        // 4 Butang Pilihan Jawapan Besar (Grid 2x2 Berwarna Ceria!)
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val rows = q.choices.chunked(2)
            rows.forEachIndexed { rIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEachIndexed { cIdx, choiceVal ->
                        val flatIdx = rIdx * 2 + cIdx
                        val baseColor = ChoicePalette[flatIdx % ChoicePalette.size]
                        val isSelected = uiState.selectedAnswer == choiceVal
                        val isCorrectChoice = choiceVal == q.correctAnswer

                        val bgColor = when {
                            uiState.selectedAnswer == null -> baseColor
                            isCorrectChoice -> Color(0xFF2E7D32) // Terang hijau untuk jawapan betul
                            isSelected && !isCorrectChoice -> Color(0xFFC62828) // Merah bila salah
                            else -> Color(0xFF1F2740)
                        }
                        val borderColor = when {
                            uiState.selectedAnswer == null -> PureWhite.copy(alpha = 0.45f)
                            isCorrectChoice -> Color(0xFF69F0AE)
                            isSelected -> Color(0xFFFF8A80)
                            else -> Color(0xFF344270)
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(74.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(bgColor)
                                .border(2.5.dp, borderColor, RoundedCornerShape(18.dp))
                                .clickable(enabled = !uiState.isLockedTransition) {
                                    viewModel.submitAnswer(choiceVal)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "$choiceVal",
                                color = PureWhite,
                                fontSize = 28.sp,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

// =============================================================================
// 3. SKRIN KEPUTUSAN PUSINGAN
// =============================================================================
@Composable
private fun MathResultView(
    uiState: MathUiState,
    viewModel: MathViewModel
) {
    val total = uiState.correctCount + uiState.wrongCount
    val acc = if (total > 0) (uiState.correctCount * 100) / total else 0
    val unclaimed = uiState.profile.unclaimedCount()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2546)),
            border = BorderStroke(2.5.dp, MathGold),
            shape = RoundedCornerShape(20.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = MathGold, modifier = Modifier.size(56.dp))
                Text(
                    text = if (acc >= 80) "SYABAS! HEBAT SEKALI! 🌟" else "TAHNIAH! TERUSKAN USAHA! 👏",
                    color = MathGold,
                    fontWeight = FontWeight.Black,
                    fontSize = 18.sp,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Skor Akhir: ${uiState.score}",
                    color = PureWhite,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResultStatPill("Betul", "${uiState.correctCount}", Color(0xFF69F0AE), Modifier.weight(1f))
                    ResultStatPill("Salah", "${uiState.wrongCount}", Color(0xFFFF8A80), Modifier.weight(1f))
                    ResultStatPill("Tepat", "$acc%", MathCyan, Modifier.weight(1f))
                    ResultStatPill("Kombo", "×${uiState.bestStreakThisRun}", MathOrange, Modifier.weight(1f))
                }

                Text(
                    text = "Jumlah Betul Terkumpul: ${uiState.profile.totalCorrectAllTime}",
                    color = Color(0xFFB8C7E8),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                if (unclaimed > 0) {
                    Button(
                        onClick = { viewModel.selectTab(MathTab.PROFILE) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MathGold, contentColor = PureBlack),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Claim $unclaimed Piala di Tab Profil!", fontWeight = FontWeight.Black)
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { viewModel.startGame() },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = MathGreen, contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Main Lagi", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { viewModel.backToSetup() },
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.5.dp, PureWhite),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Tukar Mod", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultStatPill(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFF111830), RoundedCornerShape(12.dp))
            .border(1.dp, color.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, color = color, fontWeight = FontWeight.Black, fontSize = 16.sp)
        Text(label, color = Color(0xFFAAB8D9), fontSize = 10.sp)
    }
}

// =============================================================================
// 4. TAB PROFIL (AVATAR, NAMA, GELARAN & 16 ACHIEVEMENT + CLAIM SEKALI + TARIKH)
// =============================================================================
@Composable
private fun MathProfileView(
    profile: MathProfileData,
    onEditProfile: () -> Unit,
    onClaim: (String) -> Unit
) {
    val avatar = MathAvatar.fromId(profile.avatarId)
    val df = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    val rankItems = remember { MathAchievementsCatalog.all.filter { it.category == MathAchievementCategory.RANK } }
    val challengeItems = remember { MathAchievementsCatalog.all.filter { it.category == MathAchievementCategory.CHALLENGE } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Kad Profil Besar (Avatar, Nama, Gelaran Rasmi, Statistik)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2547)),
            border = BorderStroke(2.dp, MathGold),
            shape = RoundedCornerShape(18.dp)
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
                        .size(76.dp)
                        .background(avatar.bgColor, CircleShape)
                        .border(3.dp, MathGold, CircleShape)
                        .clickable { onEditProfile() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(avatar.emoji, fontSize = 38.sp)
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.clickable { onEditProfile() }
                    ) {
                        Text(
                            text = profile.playerName,
                            color = PureWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Black
                        )
                        Icon(Icons.Default.Edit, contentDescription = "Edit Profil", tint = MathCyan, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .background(Color(0xFF3A2800), RoundedCornerShape(20.dp))
                            .border(1.5.dp, MathGold, RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "👑 ${profile.currentClaimedRankTitle()}",
                            color = MathGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    ResultStatPill("Jumlah Betul", "${profile.totalCorrectAllTime}", Color(0xFF69F0AE), Modifier.weight(1f))
                    ResultStatPill("Rekod Kombo", "×${profile.bestStreakAllTime}", MathOrange, Modifier.weight(1f))
                    ResultStatPill("Piala Claim", "${profile.claimedCount()}/16", MathGold, Modifier.weight(1f))
                }
            }
        }

        // Bahagian A: 8 Pangkat & Gelaran Rasmi (300 hingga 10,000)
        Text(
            text = "👑 Pangkat & Gelaran (300 – 10,000 Betul)",
            color = MathGold,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp
        )

        rankItems.forEach { def ->
            val rec = profile.achievements[def.id] ?: MathAchievementRecord()
            AchievementCardRow(
                def = def,
                record = rec,
                currentProgress = profile.totalCorrectAllTime.coerceAtMost(def.targetCount),
                dateFormat = df,
                onClaim = { onClaim(def.id) }
            )
        }

        HorizontalDivider(color = Color(0xFF344578), modifier = Modifier.padding(vertical = 4.dp))

        // Bahagian B: 8 Lencana Cabaran Khas
        Text(
            text = "🏆 Lencana Cabaran Khas",
            color = MathCyan,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp
        )

        challengeItems.forEach { def ->
            val rec = profile.achievements[def.id] ?: MathAchievementRecord()
            val curProg = when (def.id) {
                "FIRST_GAME" -> if (rec.unlocked) 1 else 0
                "PERFECT_RELAXED" -> if (rec.unlocked) 1 else 0
                "STREAK_5" -> profile.bestStreakAllTime.coerceAtMost(5)
                "STREAK_10" -> profile.bestStreakAllTime.coerceAtMost(10)
                "BLITZ_20" -> profile.bestBlitzCorrect.coerceAtMost(20)
                "MULTIPLY_MASTER" -> if (rec.unlocked) 1 else 0
                "HARD_GENIUS" -> profile.bestHardScore.coerceAtMost(150)
                "TOTAL_100" -> profile.totalCorrectAllTime.coerceAtMost(100)
                else -> if (rec.unlocked) def.targetCount else 0
            }
            AchievementCardRow(
                def = def,
                record = rec,
                currentProgress = curProg,
                dateFormat = df,
                onClaim = { onClaim(def.id) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun AchievementCardRow(
    def: MathAchievementDef,
    record: MathAchievementRecord,
    currentProgress: Int,
    dateFormat: SimpleDateFormat,
    onClaim: () -> Unit
) {
    val canClaim = record.unlocked && !record.claimed
    val isClaimed = record.claimed
    val borderColor = when {
        canClaim -> MathGold
        isClaimed -> def.badgeColor
        else -> Color(0xFF2B3863)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isClaimed) Color(0xFF1A2844) else if (canClaim) Color(0xFF2B2412) else Color(0xFF131A30)
        ),
        border = BorderStroke(if (canClaim || isClaimed) 1.8.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Ikon Lencana
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (isClaimed || canClaim) def.badgeColor.copy(alpha = 0.24f) else Color(0xFF0E1324),
                        CircleShape
                    )
                    .border(1.5.dp, if (isClaimed || canClaim) def.badgeColor else Color(0xFF3E4B73), CircleShape),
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
                        canClaim -> MathGold
                        else -> Color(0xFF6B7AA6)
                    },
                    modifier = Modifier.size(22.dp)
                )
            }

            // Maklumat + Progress Bar + Tarikh Capai
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = def.title,
                    color = if (isClaimed || canClaim) PureWhite else Color(0xFFAAB8D9),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
                Text(
                    text = def.description,
                    color = Color(0xFF8C9EC8),
                    fontSize = 11.sp
                )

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
                            color = if (canClaim) MathGold else def.badgeColor,
                            trackColor = Color(0xFF232F54)
                        )
                        Text(
                            text = "$currentProgress/${def.targetCount}",
                            color = if (canClaim) MathGold else Color(0xFF9EB0D8),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // Butang Claim (Hanya muncul & aktif bila unlocked & belum di-claim — sekali claim saja!)
            if (canClaim) {
                Button(
                    onClick = onClaim,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MathGold, contentColor = PureBlack),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text("Claim", fontWeight = FontWeight.Black, fontSize = 12.sp)
                }
            }
        }
    }
}

@Composable
private fun MathEditProfileDialog(
    currentName: String,
    currentAvatarId: Int,
    onDismiss: () -> Unit,
    onSave: (String, Int) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    var selectedAvatar by remember { mutableIntStateOf(currentAvatarId) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Sunting Profil Matematik", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nama Pemain") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Pilih Avatar Ceria:", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                val rows = MathAvatar.entries.chunked(4)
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
                                        .border(if (isSel) 3.dp else 1.dp, if (isSel) MathGold else BorderGray, CircleShape)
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
