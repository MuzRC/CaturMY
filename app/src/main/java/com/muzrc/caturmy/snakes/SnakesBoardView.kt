package com.muzrc.caturmy.snakes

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
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.DeepSurface
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import kotlin.math.hypot

private val TilePalette = listOf(
    Color(0xFFFFF8E1),
    Color(0xFFE3F2FD),
    Color(0xFFE8F5E9),
    Color(0xFFFCE4EC),
    Color(0xFFF3E5F5)
)

@Composable
fun SnakesGameScreen(
    uiState: SnakesUiState,
    storedNames: List<String>,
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

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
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
                        onSelect = onChangePlayerCount,
                        onToggleBot = onToggleQuickBot,
                        onEditNames = { showNameDialog = true },
                        onNewGame = onNewGame
                    )

                    PlayersGrid(
                        players = uiState.players,
                        currentTurnIndex = uiState.currentTurnIndex,
                        winnerIndex = uiState.winnerIndex
                    )

                    StatusBanner(uiState.statusLog)

                    DiceControlPanel(
                        diceValue = uiState.diceValue,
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
                    onSelect = onChangePlayerCount,
                    onToggleBot = onToggleQuickBot,
                    onEditNames = { showNameDialog = true },
                    onNewGame = onNewGame
                )

                PlayersGrid(
                    players = uiState.players,
                    currentTurnIndex = uiState.currentTurnIndex,
                    winnerIndex = uiState.winnerIndex
                )

                StatusBanner(uiState.statusLog)

                SnakesBoardCanvas(
                    players = uiState.players,
                    modifier = Modifier.fillMaxWidth()
                )

                DiceControlPanel(
                    diceValue = uiState.diceValue,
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
            listOf(2, 3, 4).forEach { count ->
                val selected = currentCount == count
                Box(
                    modifier = Modifier
                        .background(if (selected) PureWhite else CardSurface, RoundedCornerShape(8.dp))
                        .border(1.dp, BorderGray, RoundedCornerShape(8.dp))
                        .clickable { onSelect(count) }
                        .padding(horizontal = 10.dp, vertical = 7.dp)
                ) {
                    Text(
                        text = "${count}P",
                        color = if (selected) PureBlack else PureWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }

            // Butang pantas Lawan Bot dengan ikon Robot
            Row(
                modifier = Modifier
                    .background(if (hasAnyBot) PureWhite else CardSurface, RoundedCornerShape(8.dp))
                    .border(1.dp, if (hasAnyBot) PureWhite else BorderGray, RoundedCornerShape(8.dp))
                    .clickable { onToggleBot() }
                    .padding(horizontal = 9.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    Icons.Default.SmartToy,
                    contentDescription = "Bot",
                    tint = if (hasAnyBot) PureBlack else Color(0xFFFFD54F),
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Bot",
                    color = if (hasAnyBot) PureBlack else PureWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(CardSurface, RoundedCornerShape(8.dp))
                    .border(1.dp, BorderGray, RoundedCornerShape(8.dp))
                    .clickable { onEditNames() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Nama & Bot", tint = PureWhite, modifier = Modifier.size(15.dp))
            }

            Box(
                modifier = Modifier
                    .size(34.dp)
                    .background(PureWhite, RoundedCornerShape(8.dp))
                    .clickable { onNewGame() },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Mula Baru", tint = PureBlack, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun SnakesNamesAndBotsDialog(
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
                    label = { Text("Pemain 1 (Merah - Anda)") },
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
                tint = if (isBot) Color(0xFFFFD54F) else MutedText,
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
    winnerIndex: Int?
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        players.forEach { p ->
            val isActive = p.index == currentTurnIndex && winnerIndex == null
            val isWinner = p.index == winnerIndex
            Card(
                modifier = Modifier.weight(1f),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                border = BorderStroke(
                    width = if (isActive || isWinner) 2.dp else 1.dp,
                    color = if (isActive || isWinner) p.color else BorderGray
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (p.isBot) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = "Bot",
                                tint = p.color,
                                modifier = Modifier.size(13.dp)
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .background(p.color, CircleShape)
                                    .border(1.dp, PureWhite, CircleShape)
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = p.name,
                            color = PureWhite,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "Petak ${p.position}",
                        color = if (isActive) p.color else MutedText,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusBanner(text: String) {
    Text(
        text = text,
        color = PureWhite,
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun DiceControlPanel(
    diceValue: Int,
    isBusy: Boolean,
    isBotTurn: Boolean,
    isGameOver: Boolean,
    activeColor: Color,
    onRoll: () -> Unit,
    onNewGame: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderGray),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            DiceFaceView(
                value = diceValue,
                accentColor = activeColor,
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
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
                ) {
                    Text("Main Lagi", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            } else {
                Button(
                    onClick = onRoll,
                    enabled = !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeColor,
                        contentColor = PureWhite
                    )
                ) {
                    if (isBotTurn) {
                        Icon(Icons.Default.SmartToy, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Text(
                        text = when {
                            isBotTurn -> "Giliran Bot..."
                            isBusy -> "Bergerak..."
                            else -> "BALING DADU"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun DiceFaceView(value: Int, accentColor: Color, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val corner = w * 0.18f

        drawRoundRect(
            color = PureWhite,
            topLeft = Offset.Zero,
            size = Size(w, h),
            cornerRadius = CornerRadius(corner, corner)
        )
        drawRoundRect(
            color = accentColor,
            topLeft = Offset(2f, 2f),
            size = Size(w - 4f, h - 4f),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = 4f)
        )

        val r = w * 0.095f
        val c1 = w * 0.27f
        val c2 = w * 0.50f
        val c3 = w * 0.73f

        val dots = when (value) {
            1 -> listOf(Offset(c2, c2))
            2 -> listOf(Offset(c1, c1), Offset(c3, c3))
            3 -> listOf(Offset(c1, c1), Offset(c2, c2), Offset(c3, c3))
            4 -> listOf(Offset(c1, c1), Offset(c3, c1), Offset(c1, c3), Offset(c3, c3))
            5 -> listOf(Offset(c1, c1), Offset(c3, c1), Offset(c2, c2), Offset(c1, c3), Offset(c3, c3))
            else -> listOf(
                Offset(c1, c1), Offset(c3, c1),
                Offset(c1, c2), Offset(c3, c2),
                Offset(c1, c3), Offset(c3, c3)
            )
        }
        dots.forEach { pos ->
            drawCircle(color = if (value == 6) Color(0xFFD32F2F) else Color(0xFF1A1A1A), radius = r, center = pos)
        }
    }
}

@Composable
fun SnakesBoardCanvas(
    players: List<SnakesPlayer>,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .border(2.dp, BorderGray, RoundedCornerShape(6.dp))
            .background(DeepSurface)
    ) {
        val tileSize = maxWidth / 10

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
                        val tileColor = when (num) {
                            100 -> Color(0xFFFFD54F)
                            1 -> Color(0xFFC8E6C9)
                            else -> TilePalette[(row * 3 + col) % TilePalette.size]
                        }

                        Box(
                            modifier = Modifier
                                .size(tileSize)
                                .background(tileColor)
                                .border(0.5.dp, Color(0x33000000))
                                .padding(2.dp)
                        ) {
                            Text(
                                text = "$num",
                                color = Color(0xAA222222),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.align(Alignment.TopStart)
                            )
                        }
                    }
                }
            }
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = size.width / 10f
            val cellH = size.height / 10f

            fun centerOf(square: Int): Offset {
                val (r, c) = SnakesEngine.squareToGrid(square)
                return Offset(c * cellW + cellW / 2f, r * cellH + cellH / 2f)
            }

            SnakesEngine.ladders.forEach { ladder ->
                drawLadder(centerOf(ladder.start), centerOf(ladder.end), ladder.color, cellW)
            }

            SnakesEngine.snakes.forEach { snake ->
                drawSnake(centerOf(snake.start), centerOf(snake.end), snake.color, cellW)
            }

            val grouped = players.groupBy { it.position }
            grouped.forEach { (pos, group) ->
                val baseCenter = centerOf(pos)
                val tokenR = cellW * 0.25f
                group.forEachIndexed { idx, player ->
                    val offset = when (group.size) {
                        1 -> Offset.Zero
                        2 -> if (idx == 0) Offset(-tokenR * 0.65f, 0f) else Offset(tokenR * 0.65f, 0f)
                        else -> {
                            val dx = if (idx % 2 == 0) -tokenR * 0.6f else tokenR * 0.6f
                            val dy = if (idx < 2) -tokenR * 0.6f else tokenR * 0.6f
                            Offset(dx, dy)
                        }
                    }
                    val c = baseCenter + offset
                    drawCircle(Color(0x55000000), radius = tokenR + 2f, center = c + Offset(1.5f, 2f))
                    drawCircle(PureWhite, radius = tokenR + 2f, center = c)
                    drawCircle(player.color, radius = tokenR, center = c)
                    drawCircle(Color(0x66FFFFFF), radius = tokenR * 0.35f, center = c - Offset(tokenR * 0.25f, tokenR * 0.25f))
                }
            }
        }
    }
}

private fun DrawScope.drawLadder(start: Offset, end: Offset, color: Color, cellW: Float) {
    val dx = end.x - start.x
    val dy = end.y - start.y
    val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
    val nx = -dy / dist
    val ny = dx / dist
    val halfWidth = cellW * 0.18f

    val sLeft = Offset(start.x + nx * halfWidth, start.y + ny * halfWidth)
    val eLeft = Offset(end.x + nx * halfWidth, end.y + ny * halfWidth)
    val sRight = Offset(start.x - nx * halfWidth, start.y - ny * halfWidth)
    val eRight = Offset(end.x - nx * halfWidth, end.y - ny * halfWidth)

    val railStroke = (cellW * 0.09f).coerceAtLeast(3f)
    drawLine(color, sLeft, eLeft, strokeWidth = railStroke, cap = StrokeCap.Round)
    drawLine(color, sRight, eRight, strokeWidth = railStroke, cap = StrokeCap.Round)

    val rungs = (dist / (cellW * 0.42f)).toInt().coerceIn(3, 12)
    val rungStroke = (cellW * 0.065f).coerceAtLeast(2.2f)
    for (i in 1 until rungs) {
        val t = i.toFloat() / rungs
        val p1 = Offset(sLeft.x + (eLeft.x - sLeft.x) * t, sLeft.y + (eLeft.y - sLeft.y) * t)
        val p2 = Offset(sRight.x + (eRight.x - sRight.x) * t, sRight.y + (eRight.y - sRight.y) * t)
        drawLine(Color(0xFFD7CCC8), p1, p2, strokeWidth = rungStroke, cap = StrokeCap.Round)
    }
}

private fun DrawScope.drawSnake(head: Offset, tail: Offset, color: Color, cellW: Float) {
    val dx = tail.x - head.x
    val dy = tail.y - head.y
    val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
    val nx = -dy / dist
    val ny = dx / dist
    val wave = cellW * 0.55f

    val ctrl1 = Offset(head.x + dx * 0.33f + nx * wave, head.y + dy * 0.33f + ny * wave)
    val ctrl2 = Offset(head.x + dx * 0.66f - nx * wave, head.y + dy * 0.66f - ny * wave)

    val bodyPath = Path().apply {
        moveTo(head.x, head.y)
        cubicTo(ctrl1.x, ctrl1.y, ctrl2.x, ctrl2.y, tail.x, tail.y)
    }

    val bodyWidth = (cellW * 0.22f).coerceAtLeast(5f)
    drawPath(bodyPath, Color(0x33000000), style = Stroke(width = bodyWidth + 3f, cap = StrokeCap.Round))
    drawPath(bodyPath, color, style = Stroke(width = bodyWidth, cap = StrokeCap.Round))
    drawPath(bodyPath, Color(0x55FFFFFF), style = Stroke(width = bodyWidth * 0.35f, cap = StrokeCap.Round))

    val headR = cellW * 0.22f
    drawCircle(color, radius = headR, center = head)
    val eyeR = headR * 0.26f
    drawCircle(PureWhite, radius = eyeR, center = head + Offset(-headR * 0.35f, -headR * 0.25f))
    drawCircle(PureWhite, radius = eyeR, center = head + Offset(headR * 0.35f, -headR * 0.25f))
    drawCircle(PureBlack, radius = eyeR * 0.5f, center = head + Offset(-headR * 0.35f, -headR * 0.25f))
    drawCircle(PureBlack, radius = eyeR * 0.5f, center = head + Offset(headR * 0.35f, -headR * 0.25f))
}
