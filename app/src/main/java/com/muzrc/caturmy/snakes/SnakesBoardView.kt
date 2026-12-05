package com.muzrc.caturmy.snakes

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.DeepSurface
import com.muzrc.caturmy.ui.theme.GlossyGold
import com.muzrc.caturmy.ui.theme.GlossyObsidianBottom
import com.muzrc.caturmy.ui.theme.GlossyObsidianTop
import com.muzrc.caturmy.ui.theme.GlossySilverBorder
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// Palet Petak Rimba Ceria Glossy (atas -> bawah untuk gradien halus)
private val TileGradientPalette = listOf(
    Color(0xFFFFFDF0) to Color(0xFFFFEAB6), // Krim Emas
    Color(0xFFF0F8FF) to Color(0xFFC5E3FA), // Biru Langit
    Color(0xFFF1FBF2) to Color(0xFFC2EBC6), // Hijau Pudina
    Color(0xFFFFF2F6) to Color(0xFFF9C8DA), // Merah Jambu Lembut
    Color(0xFFF9F1FC) to Color(0xFFE4C6F2)  // Lavender Cerah
)

private val SnakesEmeraldBorder = Color(0xFF3E8E4A)

@Composable
fun SnakesGameScreen(
    uiState: SnakesUiState,
    storedNames: List<String>,
    onBackToLobby: () -> Unit,
    onRollDice: () -> Unit,
    onChangePlayerCount: (Int) -> Unit,
    onToggleQuickBot: () -> Unit,
    onSaveNamesAndBots: (String, String, String, String, Int) -> Unit,
    onNewGame: () -> Unit
) {
    var showNameDialog by remember { mutableStateOf(false) }
    val activePlayer = uiState.players.getOrNull(uiState.currentTurnIndex)
    val isBotTurn = activePlayer?.isBot == true
    val hasAnyBot = uiState.players.any { it.isBot }
    val activeProfileAvatarId = uiState.activeProfile.avatarId

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0E1A14), PureBlack, Color(0xFF060908))
                )
            )
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        val isTabletLandscape = maxWidth > maxHeight && maxWidth >= 600.dp

        if (isTabletLandscape) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(1.25f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    SnakesBoardCanvas(
                        players = uiState.players,
                        currentTurnIndex = uiState.currentTurnIndex,
                        winnerIndex = uiState.winnerIndex,
                        modifier = Modifier.fillMaxHeight()
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.75f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    PlayerCountSelector(
                        currentCount = uiState.playerCount,
                        hasAnyBot = hasAnyBot,
                        newlyUnlockedCount = uiState.newlyUnlockedCount,
                        onBackToLobby = onBackToLobby,
                        onSelect = onChangePlayerCount,
                        onToggleBot = onToggleQuickBot,
                        onEditNames = { showNameDialog = true },
                        onNewGame = onNewGame
                    )

                    PlayersGrid(
                        players = uiState.players,
                        currentTurnIndex = uiState.currentTurnIndex,
                        winnerIndex = uiState.winnerIndex,
                        p1AvatarId = activeProfileAvatarId
                    )

                    StatusBanner(
                        text = uiState.statusLog,
                        accentColor = activePlayer?.color ?: PureWhite,
                        isWinner = uiState.winnerIndex != null
                    )

                    DiceControlPanel(
                        diceValue = uiState.diceValue,
                        isRolling = uiState.isRolling,
                        isBusy = uiState.isRolling || uiState.isMoving || isBotTurn,
                        isBotTurn = isBotTurn,
                        isGameOver = uiState.winnerIndex != null,
                        activeColor = activePlayer?.color ?: PureWhite,
                        onRoll = onRollDice,
                        onNewGame = onNewGame
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlayerCountSelector(
                    currentCount = uiState.playerCount,
                    hasAnyBot = hasAnyBot,
                    newlyUnlockedCount = uiState.newlyUnlockedCount,
                    onBackToLobby = onBackToLobby,
                    onSelect = onChangePlayerCount,
                    onToggleBot = onToggleQuickBot,
                    onEditNames = { showNameDialog = true },
                    onNewGame = onNewGame
                )

                PlayersGrid(
                    players = uiState.players,
                    currentTurnIndex = uiState.currentTurnIndex,
                    winnerIndex = uiState.winnerIndex,
                    p1AvatarId = activeProfileAvatarId
                )

                StatusBanner(
                    text = uiState.statusLog,
                    accentColor = activePlayer?.color ?: PureWhite,
                    isWinner = uiState.winnerIndex != null
                )

                SnakesBoardCanvas(
                    players = uiState.players,
                    currentTurnIndex = uiState.currentTurnIndex,
                    winnerIndex = uiState.winnerIndex,
                    modifier = Modifier.fillMaxWidth()
                )

                DiceControlPanel(
                    diceValue = uiState.diceValue,
                    isRolling = uiState.isRolling,
                    isBusy = uiState.isRolling || uiState.isMoving || isBotTurn,
                    isBotTurn = isBotTurn,
                    isGameOver = uiState.winnerIndex != null,
                    activeColor = activePlayer?.color ?: PureWhite,
                    onRoll = onRollDice,
                    onNewGame = onNewGame
                )
            }
        }
    }

    if (showNameDialog) {
        SnakesNamesAndBotsDialog(
            initialNames = storedNames,
            initialBotMask = uiState.botMask,
            playerCount = uiState.playerCount,
            onDismiss = { showNameDialog = false },
            onSave = { p1, p2, p3, p4, mask ->
                onSaveNamesAndBots(p1, p2, p3, p4, mask)
                showNameDialog = false
            }
        )
    }
}

@Composable
private fun PlayerCountSelector(
    currentCount: Int,
    hasAnyBot: Boolean,
    newlyUnlockedCount: Int,
    onBackToLobby: () -> Unit,
    onSelect: (Int) -> Unit,
    onToggleBot: () -> Unit,
    onEditNames: () -> Unit,
    onNewGame: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            // Butang kembali ke Lobi Profil
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF132219))
                    .border(
                        1.dp,
                        if (newlyUnlockedCount > 0) GlossyGold else SnakesEmeraldBorder,
                        RoundedCornerShape(8.dp)
                    )
                    .clickable { onBackToLobby() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(Icons.Default.ArrowBack, contentDescription = "Profil", tint = PureWhite, modifier = Modifier.size(14.dp))
                Text("Profil", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                if (newlyUnlockedCount > 0) {
                    Icon(Icons.Default.EmojiEvents, contentDescription = "Pencapaian Baru", tint = GlossyGold, modifier = Modifier.size(13.dp))
                }
            }

            listOf(2, 3, 4).forEach { count ->
                val selected = currentCount == count
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) PureWhite else Color(0xFF171D1A))
                        .border(1.dp, if (selected) PureWhite else GlossySilverBorder, RoundedCornerShape(8.dp))
                        .clickable { onSelect(count) }
                        .padding(horizontal = 9.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "${count}P",
                        color = if (selected) PureBlack else PureWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            // Butang pantas Lawan Bot
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (hasAnyBot) PureWhite else Color(0xFF171D1A))
                    .border(1.dp, if (hasAnyBot) PureWhite else GlossySilverBorder, RoundedCornerShape(8.dp))
                    .clickable { onToggleBot() }
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    Icons.Default.SmartToy,
                    contentDescription = "Bot",
                    tint = if (hasAnyBot) PureBlack else GlossyGold,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = "Bot",
                    color = if (hasAnyBot) PureBlack else PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF171D1A))
                    .border(1.dp, GlossySilverBorder, RoundedCornerShape(8.dp))
                    .clickable { onEditNames() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Nama & Bot", tint = PureWhite, modifier = Modifier.size(15.dp))
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(PureWhite)
                    .clickable { onNewGame() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Mula Baru", tint = PureBlack, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
internal fun SnakesNamesAndBotsDialog(
    initialNames: List<String>,
    initialBotMask: Int,
    playerCount: Int,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, Int) -> Unit
) {
    var p1 by remember { mutableStateOf(initialNames.getOrElse(0) { "Pemain 1" }) }
    var p2 by remember { mutableStateOf(initialNames.getOrElse(1) { "Pemain 2" }) }
    var p3 by remember { mutableStateOf(initialNames.getOrElse(2) { "Pemain 3" }) }
    var p4 by remember { mutableStateOf(initialNames.getOrElse(3) { "Pemain 4" }) }
    var mask by remember { mutableIntStateOf(initialBotMask) }

    fun isBot(idx: Int): Boolean = (mask and (1 shl idx)) != 0
    fun setBot(idx: Int, enabled: Boolean) {
        mask = if (enabled) (mask or (1 shl idx)) else (mask and (1 shl idx).inv())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Pemain & Bot (Dam Ular)", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = p1,
                    onValueChange = { p1 = it },
                    label = { Text("Pemain 1 (Merah - Profil Anda)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                SnakesPlayerSlotRow(
                    label = "Pemain 2 (Biru)",
                    name = p2,
                    isBot = isBot(1),
                    onNameChange = { p2 = it },
                    onBotToggle = { setBot(1, it) }
                )

                if (playerCount >= 3) {
                    SnakesPlayerSlotRow(
                        label = "Pemain 3 (Hijau)",
                        name = p3,
                        isBot = isBot(2),
                        onNameChange = { p3 = it },
                        onBotToggle = { setBot(2, it) }
                    )
                }

                if (playerCount >= 4) {
                    SnakesPlayerSlotRow(
                        label = "Pemain 4 (Kuning)",
                        name = p4,
                        isBot = isBot(3),
                        onNameChange = { p4 = it },
                        onBotToggle = { setBot(3, it) }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(p1, p2, p3, p4, mask) },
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
private fun SnakesPlayerSlotRow(
    label: String,
    name: String,
    isBot: Boolean,
    onNameChange: (String) -> Unit,
    onBotToggle: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedTextField(
            value = if (isBot) "Bot" else name,
            onValueChange = onNameChange,
            enabled = !isBot,
            label = { Text(label, fontSize = 11.sp) },
            singleLine = true,
            modifier = Modifier.weight(1f)
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                Icons.Default.SmartToy,
                contentDescription = "Bot",
                tint = if (isBot) GlossyGold else MutedText,
                modifier = Modifier.size(16.dp)
            )
            Switch(
                checked = isBot,
                onCheckedChange = onBotToggle,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = PureBlack,
                    checkedTrackColor = PureWhite,
                    uncheckedThumbColor = MutedText,
                    uncheckedTrackColor = DeepSurface
                )
            )
        }
    }
}

@Composable
private fun PlayersGrid(
    players: List<SnakesPlayer>,
    currentTurnIndex: Int,
    winnerIndex: Int?,
    p1AvatarId: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        players.forEach { p ->
            val isActive = p.index == currentTurnIndex && winnerIndex == null
            val isWinner = p.index == winnerIndex
            val progress = (p.position.toFloat() / 100f).coerceIn(0.01f, 1f)
            val shape = RoundedCornerShape(10.dp)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            colors = if (isActive || isWinner) {
                                listOf(p.color.copy(alpha = 0.22f), GlossyObsidianTop, GlossyObsidianBottom)
                            } else {
                                listOf(GlossyObsidianTop, GlossyObsidianBottom)
                            }
                        )
                    )
                    .border(
                        width = if (isActive || isWinner) 1.8.dp else 1.dp,
                        color = if (isActive || isWinner) p.color else GlossySilverBorder,
                        shape = shape
                    )
                    .padding(horizontal = 7.dp, vertical = 6.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (p.index == 0) {
                            SnakesAvatarBadge(
                                avatarId = p1AvatarId,
                                size = 20.dp,
                                highlighted = isActive || isWinner
                            )
                        } else if (p.isBot) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .clip(CircleShape)
                                    .background(p.color.copy(alpha = 0.22f))
                                    .border(1.dp, p.color, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.SmartToy,
                                    contentDescription = "Bot",
                                    tint = p.color,
                                    modifier = Modifier.size(11.dp)
                                )
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(13.dp)
                                    .clip(CircleShape)
                                    .background(
                                        Brush.radialGradient(
                                            colors = listOf(Color.White.copy(alpha = 0.55f), p.color)
                                        )
                                    )
                                    .border(1.dp, PureWhite, CircleShape)
                            )
                        }

                        Text(
                            text = p.name,
                            color = PureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Petak ${p.position}",
                            color = if (isActive || isWinner) p.color else MutedText,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${p.position}%",
                            color = MutedText,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = p.color,
                        trackColor = Color(0xFF23282E)
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBanner(
    text: String,
    accentColor: Color,
    isWinner: Boolean
) {
    val shape = RoundedCornerShape(10.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                if (isWinner) {
                    Brush.horizontalGradient(listOf(Color(0xFF2B230B), Color(0xFF17130A)))
                } else {
                    Brush.horizontalGradient(listOf(Color(0xFF151A18), Color(0xFF101314)))
                }
            )
            .border(1.dp, if (isWinner) GlossyGold else accentColor.copy(alpha = 0.45f), shape)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (isWinner) GlossyGold else PureWhite,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DiceControlPanel(
    diceValue: Int,
    isRolling: Boolean,
    isBusy: Boolean,
    isBotTurn: Boolean,
    isGameOver: Boolean,
    activeColor: Color,
    onRoll: () -> Unit,
    onNewGame: () -> Unit
) {
    val shape = RoundedCornerShape(14.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(GlossyObsidianTop, GlossyObsidianBottom)
                )
            )
            .border(1.2.dp, if (isGameOver) GlossyGold else GlossySilverBorder, shape)
            .padding(horizontal = 12.dp, vertical = 9.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DiceFace3DView(
                value = diceValue,
                accentColor = activeColor,
                isRolling = isRolling,
                modifier = Modifier
                    .size(58.dp)
                    .clickable(enabled = !isBusy && !isGameOver) { onRoll() }
            )

            Spacer(modifier = Modifier.width(12.dp))

            if (isGameOver) {
                Button(
                    onClick = onNewGame,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GlossyGold, contentColor = PureBlack)
                ) {
                    Text("MAIN LAGI", fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, letterSpacing = 0.8.sp)
                }
            } else {
                val btnShape = RoundedCornerShape(12.dp)
                val btnBrush = if (!isBusy) {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(
                                red = (activeColor.red + 0.16f).coerceAtMost(1f),
                                green = (activeColor.green + 0.16f).coerceAtMost(1f),
                                blue = (activeColor.blue + 0.16f).coerceAtMost(1f)
                            ),
                            activeColor,
                            Color(
                                red = activeColor.red * 0.65f,
                                green = activeColor.green * 0.65f,
                                blue = activeColor.blue * 0.65f
                            )
                        )
                    )
                } else {
                    Brush.verticalGradient(colors = listOf(Color(0xFF2A2F36), Color(0xFF1A1E24)))
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(btnShape)
                        .background(btnBrush)
                        .border(
                            1.2.dp,
                            if (!isBusy) PureWhite.copy(alpha = 0.55f) else BorderGray,
                            btnShape
                        )
                        .clickable(enabled = !isBusy) { onRoll() },
                    contentAlignment = Alignment.Center
                ) {
                    // Kilauan kaca atas butang
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(
                            brush = Brush.verticalGradient(
                                colors = listOf(Color(0x40FFFFFF), Color.Transparent),
                                startY = 0f,
                                endY = size.height * 0.48f
                            ),
                            size = Size(size.width, size.height * 0.48f)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (isBotTurn) {
                            Icon(Icons.Default.SmartToy, contentDescription = null, tint = GlossyGold, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = when {
                                isBotTurn -> "Giliran Bot..."
                                isRolling -> "Menggoncang..."
                                isBusy -> "Bergerak..."
                                else -> "BALING DADU"
                            },
                            color = PureWhite,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DiceFace3DView(
    value: Int,
    accentColor: Color,
    isRolling: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = w * 0.20f

        // Bayang bawah dadu 3D
        drawRoundRect(
            color = Color(0x66000000),
            topLeft = Offset(2f, 4f),
            size = Size(w - 2f, h - 2f),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Badan dadu putih mutiara bergradien
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFF3F6FA), Color(0xFFCFD8E3)),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            ),
            topLeft = Offset(0f, 0f),
            size = Size(w - 2f, h - 4f),
            cornerRadius = CornerRadius(corner, corner)
        )

        // Bevel dalaman lembut
        drawRoundRect(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFFFFF), Color(0xFFE7EDF4)),
                center = Offset(w * 0.35f, h * 0.30f),
                radius = w * 0.65f
            ),
            topLeft = Offset(w * 0.08f, h * 0.08f),
            size = Size(w * 0.82f, h * 0.80f),
            cornerRadius = CornerRadius(corner * 0.72f, corner * 0.72f)
        )

        // Kilauan kaca atas dadu
        drawRoundRect(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x88FFFFFF), Color(0x00FFFFFF)),
                startY = h * 0.04f,
                endY = h * 0.44f
            ),
            topLeft = Offset(w * 0.10f, h * 0.04f),
            size = Size(w * 0.78f, h * 0.38f),
            cornerRadius = CornerRadius(corner * 0.6f, corner * 0.6f)
        )

        // Bingkai warna giliran
        drawRoundRect(
            color = if (isRolling) GlossyGold else accentColor,
            topLeft = Offset(1.5f, 1.5f),
            size = Size(w - 5f, h - 7f),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = (w * 0.06f).coerceAtLeast(2.5f))
        )

        // Titik (pip) 3D berlekuk — titik 1 warna merah delima klasik (besar sedikit), 2-6 hitam arang
        val c1 = w * 0.27f
        val c2 = w * 0.49f
        val c3 = w * 0.71f
        val y1 = h * 0.26f
        val y2 = h * 0.48f
        val y3 = h * 0.70f

        val dots = when (value) {
            1 -> listOf(Offset(c2, y2))
            2 -> listOf(Offset(c1, y1), Offset(c3, y3))
            3 -> listOf(Offset(c1, y1), Offset(c2, y2), Offset(c3, y3))
            4 -> listOf(Offset(c1, y1), Offset(c3, y1), Offset(c1, y3), Offset(c3, y3))
            5 -> listOf(Offset(c1, y1), Offset(c3, y1), Offset(c2, y2), Offset(c1, y3), Offset(c3, y3))
            else -> listOf(
                Offset(c1, y1), Offset(c3, y1),
                Offset(c1, y2), Offset(c3, y2),
                Offset(c1, y3), Offset(c3, y3)
            )
        }

        val isOne = value == 1
        val pipR = if (isOne) w * 0.14f else w * 0.088f
        dots.forEach { pos ->
            // Rim terang bawah lekukan
            drawCircle(
                color = Color(0xAAFFFFFF),
                radius = pipR,
                center = pos + Offset(0.8f, 1.2f)
            )
            // Badan pip bergradien
            val pipBrush = if (isOne) {
                Brush.radialGradient(
                    colors = listOf(Color(0xFFFF5252), Color(0xFFC62828), Color(0xFF6A0707)),
                    center = pos + Offset(pipR * 0.25f, pipR * 0.25f),
                    radius = pipR * 1.4f
                )
            } else {
                Brush.radialGradient(
                    colors = listOf(Color(0xFF454C56), Color(0xFF171A1F), Color(0xFF050608)),
                    center = pos + Offset(pipR * 0.25f, pipR * 0.25f),
                    radius = pipR * 1.4f
                )
            }
            drawCircle(brush = pipBrush, radius = pipR, center = pos)
            // Kilauan halus dalam pip
            drawCircle(
                color = Color(0x55FFFFFF),
                radius = pipR * 0.26f,
                center = pos - Offset(pipR * 0.28f, pipR * 0.28f)
            )
        }
    }
}

@Composable
fun SnakesBoardCanvas(
    players: List<SnakesPlayer>,
    currentTurnIndex: Int = 0,
    winnerIndex: Int? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "token_pulse")
    val pulseProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1050, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse_ring"
    )

    val outerShape = RoundedCornerShape(14.dp)
    val innerShape = RoundedCornerShape(8.dp)

    // Bingkai 3D Obsidian-Emerald Glossy dengan trim emas halus
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(outerShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF284635),
                        Color(0xFF101814),
                        Color(0xFF1E3226)
                    )
                )
            )
            .border(1.6.dp, Color(0xFF79C484), outerShape)
            .padding(5.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(innerShape)
                .border(1.dp, Color(0x88FFD54F), innerShape)
                .background(DeepSurface)
        ) {
            val tileSize = maxWidth / 10

            // Lapisan 1: Grid 10x10 Petak Glossy Bergradien + Lencana MULA & 100 Emas
            Column(modifier = Modifier.fillMaxSize()) {
                for (row in 0..9) {
                    Row(modifier = Modifier.weight(1f)) {
                        for (col in 0..9) {
                            val rowFromBottom = 9 - row
                            val num = if (rowFromBottom % 2 == 0) {
                                rowFromBottom * 10 + col + 1
                            } else {
                                rowFromBottom * 10 + (9 - col) + 1
                            }

                            val tileBrush = when (num) {
                                100 -> Brush.linearGradient(
                                    colors = listOf(Color(0xFFFFF59D), Color(0xFFFFCA28), Color(0xFFF57F17))
                                )
                                1 -> Brush.linearGradient(
                                    colors = listOf(Color(0xFFD7F9DC), Color(0xFF81C784))
                                )
                                else -> {
                                    val (topC, botC) = TileGradientPalette[(row * 3 + col) % TileGradientPalette.size]
                                    Brush.verticalGradient(colors = listOf(topC, botC))
                                }
                            }

                            Box(
                                modifier = Modifier
                                    .size(tileSize)
                                    .background(tileBrush)
                            ) {
                                // Bevel & kilauan kaca setiap petak + ikon khas petak 100 & anak panah zig-zag
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    // Kilauan kaca atas petak
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(Color(0x55FFFFFF), Color.Transparent),
                                            startY = 0f,
                                            endY = size.height * 0.42f
                                        ),
                                        size = Size(size.width, size.height * 0.42f)
                                    )
                                    // Garis sempadan & bevel halus
                                    drawRect(
                                        color = Color(0x24000000),
                                        style = Stroke(width = 1f)
                                    )
                                    drawLine(
                                        color = Color(0x28000000),
                                        start = Offset(0f, size.height - 0.8f),
                                        end = Offset(size.width, size.height - 0.8f),
                                        strokeWidth = 1.2f
                                    )

                                    // Ikon Piala / Mahkota Emas untuk petak 100
                                    if (num == 100) {
                                        drawGoalCrown(size.width, size.height)
                                    }

                                    // Anak panah arah laluan di hujung baris (10->11, 20->21, ..., 90->91)
                                    if (num in 10..90 && num % 10 == 0) {
                                        val ax = size.width * 0.78f
                                        val ayTop = size.height * 0.22f
                                        val ayBot = size.height * 0.46f
                                        val arrowPath = Path().apply {
                                            moveTo(ax, ayTop)
                                            lineTo(ax - size.width * 0.09f, ayTop + size.height * 0.10f)
                                            moveTo(ax, ayTop)
                                            lineTo(ax + size.width * 0.09f, ayTop + size.height * 0.10f)
                                            moveTo(ax, ayTop)
                                            lineTo(ax, ayBot)
                                        }
                                        drawPath(
                                            path = arrowPath,
                                            color = Color(0x771B5E20),
                                            style = Stroke(width = (size.minDimension * 0.06f).coerceAtLeast(1.3f), cap = StrokeCap.Round)
                                        )
                                    }
                                }

                                // Badge nombor separa lutsinar supaya tetap jelas walaupun dilintas ular/tangga
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(1.5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(
                                            when (num) {
                                                100 -> Color(0xCC4E342E)
                                                1 -> Color(0xCC1B5E20)
                                                else -> Color(0xA6FFFFFF)
                                            }
                                        )
                                        .padding(horizontal = 2.5.dp, vertical = 0.5.dp)
                                ) {
                                    Text(
                                        text = "$num",
                                        color = if (num == 100 || num == 1) PureWhite else Color(0xDD1F2937),
                                        fontSize = 7.5.sp,
                                        lineHeight = 8.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }

                                if (num == 1) {
                                    Text(
                                        text = "MULA",
                                        color = Color(0xFF1B5E20),
                                        fontSize = 6.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 1.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Lapisan 2: Tangga 3D, Ular Meruncing Bercorak & Token 3D Glossy dengan Pulse Glow
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cellW = size.width / 10f
                val cellH = size.height / 10f

                fun centerOf(square: Int): Offset {
                    val (r, c) = SnakesEngine.squareToGrid(square)
                    return Offset(c * cellW + cellW / 2f, r * cellH + cellH / 2f)
                }

                // 1. Lukis semua Tangga 3D Kayu/Buluh
                SnakesEngine.ladders.forEach { ladder ->
                    drawLadder3D(centerOf(ladder.start), centerOf(ladder.end), ladder.color, cellW)
                }

                // 2. Lukis semua Ular Meruncing Bercorak + Kepala Ekspresif
                SnakesEngine.snakes.forEach { snake ->
                    drawTaperedSnake(centerOf(snake.start), centerOf(snake.end), snake.color, cellW)
                }

                // 3. Lukis Token Pemain 3D Glossy
                val grouped = players.groupBy { it.position }
                grouped.forEach { (pos, group) ->
                    val baseCenter = centerOf(pos)
                    val tokenR = if (group.size >= 3) cellW * 0.215f else cellW * 0.255f
                    group.forEachIndexed { idx, player ->
                        val offset = when (group.size) {
                            1 -> Offset.Zero
                            2 -> if (idx == 0) Offset(-tokenR * 0.72f, 0f) else Offset(tokenR * 0.72f, 0f)
                            else -> {
                                val dx = if (idx % 2 == 0) -tokenR * 0.75f else tokenR * 0.75f
                                val dy = if (idx < 2) -tokenR * 0.75f else tokenR * 0.75f
                                Offset(dx, dy)
                            }
                        }
                        val c = baseCenter + offset
                        val isActiveTurn = player.index == currentTurnIndex && winnerIndex == null
                        val isWinner = player.index == winnerIndex

                        // Gelung cahaya berdenyut untuk pemain yang sedang giliran
                        if (isActiveTurn || isWinner) {
                            val ringColor = if (isWinner) GlossyGold else player.color
                            val expand = tokenR * (1.15f + pulseProgress * 0.85f)
                            val alpha = (1f - pulseProgress) * 0.78f
                            drawCircle(
                                color = ringColor.copy(alpha = alpha),
                                radius = expand,
                                center = c,
                                style = Stroke(width = (cellW * 0.075f).coerceAtLeast(2.2f))
                            )
                            drawCircle(
                                color = ringColor.copy(alpha = 0.28f),
                                radius = tokenR * 1.32f,
                                center = c
                            )
                        }

                        drawGlossyToken(c, tokenR, player.color, isActiveTurn || isWinner)
                    }
                }

                // 4. Kilauan pepenjuru kaca halus merentasi papan
                val boardSheen = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width * 0.55f, 0f)
                    lineTo(0f, size.height * 0.55f)
                    close()
                }
                drawPath(
                    path = boardSheen,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0x18FFFFFF), Color(0x03FFFFFF), Color.Transparent),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.40f, size.height * 0.40f)
                    )
                )
            }
        }
    }
}

private fun DrawScope.drawGoalCrown(w: Float, h: Float) {
    val crown = Path().apply {
        moveTo(w * 0.26f, h * 0.82f)
        lineTo(w * 0.20f, h * 0.48f)
        lineTo(w * 0.37f, h * 0.61f)
        lineTo(w * 0.50f, h * 0.38f)
        lineTo(w * 0.63f, h * 0.61f)
        lineTo(w * 0.80f, h * 0.48f)
        lineTo(w * 0.74f, h * 0.82f)
        close()
    }
    drawPath(crown, Color(0x88FFF8E1), style = Fill)
    drawPath(
        crown,
        Color(0xAA795548),
        style = Stroke(width = (w * 0.045f).coerceAtLeast(1f), cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}

private fun DrawScope.drawGlossyToken(
    center: Offset,
    radius: Float,
    color: Color,
    highlighted: Boolean
) {
    // Bayang 3D lembut
    drawCircle(
        color = Color(0x68000000),
        radius = radius * 1.04f,
        center = center + Offset(radius * 0.14f, radius * 0.22f)
    )

    // Rim luar putih/emas
    drawCircle(
        color = if (highlighted) GlossyGold else PureWhite,
        radius = radius * 1.06f,
        center = center
    )

    // Badan token 3D sfera bergradien
    val lightTint = Color(
        red = (color.red + 0.32f).coerceAtMost(1f),
        green = (color.green + 0.32f).coerceAtMost(1f),
        blue = (color.blue + 0.32f).coerceAtMost(1f)
    )
    val darkTint = Color(
        red = color.red * 0.55f,
        green = color.green * 0.55f,
        blue = color.blue * 0.55f
    )
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(lightTint, color, darkTint),
            center = center - Offset(radius * 0.28f, radius * 0.28f),
            radius = radius * 1.35f
        ),
        radius = radius * 0.90f,
        center = center
    )

    // Cincin ukiran dalam
    drawCircle(
        color = Color(0x55FFFFFF),
        radius = radius * 0.60f,
        center = center,
        style = Stroke(width = (radius * 0.14f).coerceAtLeast(1f))
    )

    // Kilauan kaca atas
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color(0x99FFFFFF), Color.Transparent),
            startY = center.y - radius * 0.78f,
            endY = center.y - radius * 0.10f
        ),
        topLeft = Offset(center.x - radius * 0.48f, center.y - radius * 0.72f),
        size = Size(radius * 0.96f, radius * 0.46f)
    )
}

private fun DrawScope.drawLadder3D(start: Offset, end: Offset, color: Color, cellW: Float) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
    val nx = -dy / dist
    val ny = dx / dist
    val halfWidth = cellW * 0.20f

    val sLeft = Offset(start.x + nx * halfWidth, start.y + ny * halfWidth)
    val eLeft = Offset(end.x + nx * halfWidth, end.y + ny * halfWidth)
    val sRight = Offset(start.x - nx * halfWidth, start.y - ny * halfWidth)
    val eRight = Offset(end.x - nx * halfWidth, end.y - ny * halfWidth)

    val railStroke = (cellW * 0.115f).coerceAtLeast(3.8f)
    val rungStroke = (cellW * 0.082f).coerceAtLeast(2.6f)
    val shadowShift = Offset(cellW * 0.06f, cellW * 0.08f)

    val darkWood = Color(
        red = color.red * 0.55f,
        green = color.green * 0.55f,
        blue = color.blue * 0.55f
    )
    val warmBamboo = Color(0xFFD7A86E)
    val highlightWood = Color(0xFFFFE5B8)

    // 1. Bayang lembut di bawah tangga
    drawLine(Color(0x3E000000), sLeft + shadowShift, eLeft + shadowShift, strokeWidth = railStroke + 1.5f, cap = StrokeCap.Round)
    drawLine(Color(0x3E000000), sRight + shadowShift, eRight + shadowShift, strokeWidth = railStroke + 1.5f, cap = StrokeCap.Round)

    val rungs = (dist / (cellW * 0.42f)).toInt().coerceIn(3, 12)
    for (i in 1 until rungs) {
        val t = i.toFloat() / rungs
        val p1 = Offset(sLeft.x + (eLeft.x - sLeft.x) * t, sLeft.y + (eLeft.y - sLeft.y) * t)
        val p2 = Offset(sRight.x + (eRight.x - sRight.x) * t, sRight.y + (eRight.y - sRight.y) * t)
        drawLine(Color(0x35000000), p1 + shadowShift, p2 + shadowShift, strokeWidth = rungStroke + 1.2f, cap = StrokeCap.Round)
    }

    // 2. Anak tangga silinder 3D + ikatan sambungan
    for (i in 1 until rungs) {
        val t = i.toFloat() / rungs
        val p1 = Offset(sLeft.x + (eLeft.x - sLeft.x) * t, sLeft.y + (eLeft.y - sLeft.y) * t)
        val p2 = Offset(sRight.x + (eRight.x - sRight.x) * t, sRight.y + (eRight.y - sRight.y) * t)
        drawLine(darkWood, p1, p2, strokeWidth = rungStroke + 1.4f, cap = StrokeCap.Round)
        drawLine(warmBamboo, p1, p2, strokeWidth = rungStroke * 0.85f, cap = StrokeCap.Round)
        drawLine(
            highlightWood.copy(alpha = 0.72f),
            p1 - Offset(0f, rungStroke * 0.18f),
            p2 - Offset(0f, rungStroke * 0.18f),
            strokeWidth = rungStroke * 0.28f,
            cap = StrokeCap.Round
        )
    }

    // 3. Rel kiri & kanan kayu/buluh 3D
    listOf(sLeft to eLeft, sRight to eRight).forEach { (pStart, pEnd) ->
        drawLine(darkWood, pStart, pEnd, strokeWidth = railStroke + 1.6f, cap = StrokeCap.Round)
        drawLine(color, pStart, pEnd, strokeWidth = railStroke * 0.86f, cap = StrokeCap.Round)
        drawLine(
            highlightWood.copy(alpha = 0.58f),
            pStart + Offset(nx * railStroke * 0.18f, ny * railStroke * 0.18f),
            pEnd + Offset(nx * railStroke * 0.18f, ny * railStroke * 0.18f),
            strokeWidth = railStroke * 0.28f,
            cap = StrokeCap.Round
        )
    }

    // 4. Ikatan tali kecil di sambungan anak tangga
    val knotR = (railStroke * 0.42f).coerceAtLeast(1.8f)
    for (i in 1 until rungs) {
        val t = i.toFloat() / rungs
        val p1 = Offset(sLeft.x + (eLeft.x - sLeft.x) * t, sLeft.y + (eLeft.y - sLeft.y) * t)
        val p2 = Offset(sRight.x + (eRight.x - sRight.x) * t, sRight.y + (eRight.y - sRight.y) * t)
        drawCircle(Color(0xFF4E342E), radius = knotR, center = p1)
        drawCircle(Color(0xFF4E342E), radius = knotR, center = p2)
    }
}

private fun DrawScope.drawTaperedSnake(head: Offset, tail: Offset, color: Color, cellW: Float) {
    val dx = tail.x - head.x
    val dy = tail.y - head.y
    val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
    val nx = -dy / dist
    val ny = dx / dist
    val wave = cellW * 0.58f

    val p0 = head
    val p1 = Offset(head.x + dx * 0.33f + nx * wave, head.y + dy * 0.33f + ny * wave)
    val p2 = Offset(head.x + dx * 0.66f - nx * wave, head.y + dy * 0.66f - ny * wave)
    val p3 = tail

    fun evalCubic(t: Float): Offset {
        val u = 1f - t
        val tt = t * t
        val uu = u * u
        val uuu = uu * u
        val ttt = tt * t
        val x = uuu * p0.x + 3f * uu * t * p1.x + 3f * u * tt * p2.x + ttt * p3.x
        val y = uuu * p0.y + 3f * uu * t * p1.y + 3f * u * tt * p2.y + ttt * p3.y
        return Offset(x, y)
    }

    fun evalTangent(t: Float): Offset {
        val u = 1f - t
        val tx = 3f * u * u * (p1.x - p0.x) + 6f * u * t * (p2.x - p1.x) + 3f * t * t * (p3.x - p2.x)
        val ty = 3f * u * u * (p1.y - p0.y) + 6f * u * t * (p2.y - p1.y) + 3f * t * t * (p3.y - p2.y)
        val len = hypot(tx.toDouble(), ty.toDouble()).toFloat().coerceAtLeast(0.001f)
        return Offset(tx / len, ty / len)
    }

    val steps = 28
    val maxHalfW = (cellW * 0.145f).coerceAtLeast(3.6f)
    val leftPts = ArrayList<Offset>(steps + 1)
    val rightPts = ArrayList<Offset>(steps + 1)
    val centerPts = ArrayList<Offset>(steps + 1)
    val normals = ArrayList<Offset>(steps + 1)
    val radii = ArrayList<Float>(steps + 1)

    for (i in 0..steps) {
        val t = i.toFloat() / steps
        val pt = evalCubic(t)
        val tan = evalTangent(t)
        val norm = Offset(-tan.y, tan.x)
        // Meruncing semula jadi: leher sedikit ramping -> badan penuh -> ekor tirus tajam
        val profile = when {
            t < 0.12f -> 0.72f + (t / 0.12f) * 0.28f
            else -> ((1f - ((t - 0.12f) / 0.88f)) * 0.90f + 0.10f).coerceAtLeast(0.08f)
        }
        val r = maxHalfW * profile
        centerPts.add(pt)
        normals.add(norm)
        radii.add(r)
        leftPts.add(pt + norm * r)
        rightPts.add(pt - norm * r)
    }

    fun buildTaperedPath(shift: Offset = Offset.Zero): Path {
        return Path().apply {
            moveTo(leftPts.first().x + shift.x, leftPts.first().y + shift.y)
            for (i in 1..steps) {
                lineTo(leftPts[i].x + shift.x, leftPts[i].y + shift.y)
            }
            lineTo(tail.x + shift.x, tail.y + shift.y)
            for (i in steps downTo 0) {
                lineTo(rightPts[i].x + shift.x, rightPts[i].y + shift.y)
            }
            close()
        }
    }

    val darkSkin = Color(
        red = color.red * 0.48f,
        green = color.green * 0.48f,
        blue = color.blue * 0.48f
    )
    val brightSkin = Color(
        red = (color.red + 0.24f).coerceAtMost(1f),
        green = (color.green + 0.24f).coerceAtMost(1f),
        blue = (color.blue + 0.24f).coerceAtMost(1f)
    )
    val patternColor = Color(
        red = (color.red + 0.42f).coerceAtMost(1f),
        green = (color.green + 0.36f).coerceAtMost(1f),
        blue = (color.blue * 0.7f + 0.22f).coerceAtMost(1f)
    )

    // 1. Bayang lembut di bawah badan ular
    val shadowShift = Offset(cellW * 0.06f, cellW * 0.085f)
    drawPath(buildTaperedPath(shadowShift), Color(0x45000000), style = Fill)

    // 2. Badan ular meruncing dengan gradien + garis tepi gelap
    val bodyPath = buildTaperedPath()
    drawPath(
        path = bodyPath,
        brush = Brush.linearGradient(
            colors = listOf(brightSkin, color, darkSkin),
            start = head,
            end = tail
        ),
        style = Fill
    )
    drawPath(
        path = bodyPath,
        color = darkSkin,
        style = Stroke(width = (cellW * 0.032f).coerceAtLeast(1.1f), join = StrokeJoin.Round)
    )

    // 3. Corak sisik berlian / belang lembut sepanjang badan
    for (i in 2 until steps - 2 step 3) {
        val c = centerPts[i]
        val n = normals[i]
        val r = radii[i] * 0.56f
        val prev = centerPts[i - 1]
        val next = centerPts[i + 1]
        val tx = next.x - prev.x
        val ty = next.y - prev.y
        val tLen = hypot(tx.toDouble(), ty.toDouble()).toFloat().coerceAtLeast(1f)
        val fwd = Offset(tx / tLen, ty / tLen)
        val diamond = Path().apply {
            moveTo(c.x + fwd.x * r * 1.15f, c.y + fwd.y * r * 1.15f)
            lineTo(c.x + n.x * r, c.y + n.y * r)
            lineTo(c.x - fwd.x * r * 1.15f, c.y - fwd.y * r * 1.15f)
            lineTo(c.x - n.x * r, c.y - n.y * r)
            close()
        }
        drawPath(diamond, patternColor.copy(alpha = 0.65f), style = Fill)
    }

    // 4. Garisan kilauan glossy di sisi atas badan
    val sheenPath = Path().apply {
        val firstShift = centerPts[1] + normals[1] * (radii[1] * 0.42f)
        moveTo(firstShift.x, firstShift.y)
        for (i in 2 until steps - 1) {
            val sp = centerPts[i] + normals[i] * (radii[i] * 0.42f)
            lineTo(sp.x, sp.y)
        }
    }
    drawPath(
        path = sheenPath,
        color = Color(0x66FFFFFF),
        style = Stroke(width = (cellW * 0.042f).coerceAtLeast(1.4f), cap = StrokeCap.Round)
    )

    // 5. Kepala ular ekspresif menghala berlawanan arah ekor + lidah bercabang
    val neckTan = evalTangent(0.02f)
    // Arah hadapan kepala ular (bertentangan dengan arah ke ekor)
    val headAngle = atan2(-neckTan.y.toDouble(), -neckTan.x.toDouble())
    val cosA = cos(headAngle).toFloat()
    val sinA = sin(headAngle).toFloat()

    fun localPt(lx: Float, ly: Float): Offset {
        return Offset(
            head.x + lx * cosA - ly * sinA,
            head.y + lx * sinA + ly * cosA
        )
    }

    val headLen = (cellW * 0.27f).coerceAtLeast(6.5f)
    val headWid = (cellW * 0.20f).coerceAtLeast(5.0f)

    // Lidah merah bercabang keluar dari muncung
    val tongueBase = localPt(headLen * 0.86f, 0f)
    val tongueMid = localPt(headLen * 1.38f, 0f)
    val tongueTipL = localPt(headLen * 1.66f, -headWid * 0.34f)
    val tongueTipR = localPt(headLen * 1.66f, headWid * 0.34f)
    val tongueW = (cellW * 0.036f).coerceAtLeast(1.2f)
    drawLine(Color(0xFFFF1744), tongueBase, tongueMid, strokeWidth = tongueW, cap = StrokeCap.Round)
    drawLine(Color(0xFFFF1744), tongueMid, tongueTipL, strokeWidth = tongueW * 0.85f, cap = StrokeCap.Round)
    drawLine(Color(0xFFFF1744), tongueMid, tongueTipR, strokeWidth = tongueW * 0.85f, cap = StrokeCap.Round)

    // Bentuk kepala bujur tajam bergaya
    fun buildHeadPath(shift: Offset = Offset.Zero): Path {
        val back = localPt(-headLen * 0.55f, 0f) + shift
        val cheekL = localPt(-headLen * 0.15f, -headWid * 1.08f) + shift
        val snoutL = localPt(headLen * 0.65f, -headWid * 0.68f) + shift
        val tip = localPt(headLen * 0.98f, 0f) + shift
        val snoutR = localPt(headLen * 0.65f, headWid * 0.68f) + shift
        val cheekR = localPt(-headLen * 0.15f, headWid * 1.08f) + shift
        return Path().apply {
            moveTo(back.x, back.y)
            cubicTo(cheekL.x, cheekL.y, snoutL.x, snoutL.y, tip.x, tip.y)
            cubicTo(snoutR.x, snoutR.y, cheekR.x, cheekR.y, back.x, back.y)
            close()
        }
    }

    drawPath(buildHeadPath(shadowShift * 0.7f), Color(0x45000000), style = Fill)
    val headPath = buildHeadPath()
    drawPath(
        path = headPath,
        brush = Brush.radialGradient(
            colors = listOf(brightSkin, color, darkSkin),
            center = localPt(-headLen * 0.10f, -headWid * 0.25f),
            radius = headLen * 1.3f
        ),
        style = Fill
    )
    drawPath(headPath, darkSkin, style = Stroke(width = (cellW * 0.034f).coerceAtLeast(1.2f), join = StrokeJoin.Round))

    // Kilauan dahi kepala
    drawCircle(
        color = Color(0x55FFFFFF),
        radius = headWid * 0.26f,
        center = localPt(headLen * 0.02f, -headWid * 0.24f)
    )

    // Mata ekspresif menghala ke depan
    val eyeR = headWid * 0.34f
    val eyeL = localPt(headLen * 0.18f, -headWid * 0.48f)
    val eyeRPos = localPt(headLen * 0.18f, headWid * 0.48f)
    val pupilShift = Offset(cosA * eyeR * 0.24f, sinA * eyeR * 0.24f)

    listOf(eyeL, eyeRPos).forEach { eyeCenter ->
        drawCircle(PureWhite, radius = eyeR, center = eyeCenter)
        drawCircle(darkSkin, radius = eyeR, center = eyeCenter, style = Stroke(width = (eyeR * 0.24f).coerceAtLeast(0.8f)))
        drawCircle(PureBlack, radius = eyeR * 0.54f, center = eyeCenter + pupilShift)
        drawCircle(PureWhite, radius = eyeR * 0.20f, center = eyeCenter - Offset(eyeR * 0.22f, eyeR * 0.22f))
    }
}
