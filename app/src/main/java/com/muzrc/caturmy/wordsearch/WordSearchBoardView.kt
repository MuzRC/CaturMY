package com.muzrc.caturmy.wordsearch

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.DeepSurface
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import com.muzrc.caturmy.ui.theme.GlossyGold
import com.muzrc.caturmy.ui.theme.GlossyObsidianBottom
import com.muzrc.caturmy.ui.theme.GlossyObsidianTop
import com.muzrc.caturmy.ui.theme.GlossySilverBorder
import java.util.Locale

@Composable
fun WordSearchGameScreen(
    uiState: WordSearchUiState,
    viewModel: WordSearchViewModel,
    onBackToLobby: () -> Unit = { viewModel.openProfileLobby() }
) {
    var showNameDialog by remember { mutableStateOf(false) }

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
                        .weight(1.15f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    WordGridCanvas(
                        uiState = uiState,
                        onDragStart = { viewModel.onDragStart(it) },
                        onDragMove = { s, c -> viewModel.onDragMove(s, c) },
                        onDragEnd = { viewModel.onDragEnd() },
                        onDragCancel = { viewModel.onDragCancel() },
                        modifier = Modifier.fillMaxHeight()
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.85f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WordProfileTopBar(
                        uiState = uiState,
                        onBackToLobby = onBackToLobby
                    )
                    WordTopSwitches(
                        uiState = uiState,
                        onLanguage = { viewModel.setLanguage(it) },
                        onMode = { viewModel.setMode(it) },
                        onCycleBotLevel = { viewModel.cycleBotDifficulty() },
                        onDifficulty = { viewModel.setDifficulty(it) },
                        onEditNames = { showNameDialog = true }
                    )

                    CategoryChipsRow(
                        language = uiState.language,
                        selected = uiState.category,
                        onSelect = { viewModel.setCategory(it) }
                    )

                    ScoreAndStatusCard(uiState = uiState)

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                    ) {
                        WordListPanel(uiState = uiState)
                    }

                    WordBottomActions(
                        language = uiState.language,
                        isCompleted = uiState.isCompleted,
                        onHint = { viewModel.useHint() },
                        onNewGame = { viewModel.startNewGame() }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                WordProfileTopBar(
                    uiState = uiState,
                    onBackToLobby = onBackToLobby
                )
                WordTopSwitches(
                    uiState = uiState,
                    onLanguage = { viewModel.setLanguage(it) },
                    onMode = { viewModel.setMode(it) },
                    onCycleBotLevel = { viewModel.cycleBotDifficulty() },
                    onDifficulty = { viewModel.setDifficulty(it) },
                    onEditNames = { showNameDialog = true }
                )

                CategoryChipsRow(
                    language = uiState.language,
                    selected = uiState.category,
                    onSelect = { viewModel.setCategory(it) }
                )

                ScoreAndStatusCard(uiState = uiState)

                WordGridCanvas(
                    uiState = uiState,
                    onDragStart = { viewModel.onDragStart(it) },
                    onDragMove = { s, c -> viewModel.onDragMove(s, c) },
                    onDragEnd = { viewModel.onDragEnd() },
                    onDragCancel = { viewModel.onDragCancel() },
                    modifier = Modifier.fillMaxWidth()
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    WordListPanel(uiState = uiState)
                }

                WordBottomActions(
                    language = uiState.language,
                    isCompleted = uiState.isCompleted,
                    onHint = { viewModel.useHint() },
                    onNewGame = { viewModel.startNewGame() }
                )
            }
        }
    }

    if (showNameDialog) {
        WordSearchNamesDialog(
            soloName = uiState.soloPlayerName,
            p1Name = uiState.player1Name,
            p2Name = uiState.player2Name,
            onDismiss = { showNameDialog = false },
            onSave = { solo, p1, p2 ->
                viewModel.savePlayerNames(solo, p1, p2)
                showNameDialog = false
            }
        )
    }
}

@Composable
private fun WordTopSwitches(
    uiState: WordSearchUiState,
    onLanguage: (WordLanguage) -> Unit,
    onMode: (WordGameMode) -> Unit,
    onCycleBotLevel: () -> Unit,
    onDifficulty: (WordDifficulty) -> Unit,
    onEditNames: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Suis Bahasa (BM / EN)
        CompactPill(
            text = uiState.language.code,
            selected = true,
            onClick = {
                val next = if (uiState.language == WordLanguage.BM) WordLanguage.EN else WordLanguage.BM
                onLanguage(next)
            }
        )

        // Suis Mod (Solo / 2P / Bot dengan ikon Robot)
        Row(
            modifier = Modifier
                .background(PureWhite, RoundedCornerShape(8.dp))
                .border(1.dp, PureWhite, RoundedCornerShape(8.dp))
                .clickable {
                    val next = when (uiState.mode) {
                        WordGameMode.SOLO -> WordGameMode.DUAL
                        WordGameMode.DUAL -> WordGameMode.BOT
                        WordGameMode.BOT -> WordGameMode.SOLO
                    }
                    onMode(next)
                }
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            if (uiState.mode == WordGameMode.BOT) {
                Icon(
                    Icons.Default.SmartToy,
                    contentDescription = "Bot",
                    tint = PureBlack,
                    modifier = Modifier.size(13.dp)
                )
            }
            Text(
                text = when (uiState.mode) {
                    WordGameMode.SOLO -> "Solo"
                    WordGameMode.DUAL -> "2P"
                    WordGameMode.BOT -> "Bot"
                },
                color = PureBlack,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp,
                maxLines = 1
            )
        }

        // Tahap Bot bila dalam mod BOT
        if (uiState.mode == WordGameMode.BOT) {
            CompactPill(
                text = if (uiState.language == WordLanguage.BM) uiState.botDifficulty.labelBm else uiState.botDifficulty.labelEn,
                selected = false,
                onClick = onCycleBotLevel
            )
        }

        // Saiz Grid (8x8 / 10x10 / 12x12)
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            WordDifficulty.entries.forEach { diff ->
                CompactPill(
                    text = diff.labelBm,
                    selected = uiState.difficulty == diff,
                    onClick = { onDifficulty(diff) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Butang Sunting Nama Pemain
        Box(
            modifier = Modifier
                .size(32.dp)
                .background(CardSurface, RoundedCornerShape(8.dp))
                .border(1.dp, BorderGray, RoundedCornerShape(8.dp))
                .clickable { onEditNames() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Edit,
                contentDescription = "Nama Pemain",
                tint = PureWhite,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

@Composable
private fun CompactPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(if (selected) PureWhite else CardSurface, RoundedCornerShape(8.dp))
            .border(1.dp, if (selected) PureWhite else BorderGray, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(horizontal = 7.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) PureBlack else PureWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            maxLines = 1
        )
    }
}

@Composable
private fun CategoryChipsRow(
    language: WordLanguage,
    selected: WordCategory,
    onSelect: (WordCategory) -> Unit
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        items(WordCategory.entries) { cat ->
            val isSel = cat == selected
            Box(
                modifier = Modifier
                    .background(if (isSel) PureWhite else DeepSurface, RoundedCornerShape(16.dp))
                    .border(1.dp, if (isSel) PureWhite else BorderGray, RoundedCornerShape(16.dp))
                    .clickable { onSelect(cat) }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ) {
                Text(
                    text = cat.displayName(language),
                    color = if (isSel) PureBlack else MutedText,
                    fontSize = 11.sp,
                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ScoreAndStatusCard(uiState: WordSearchUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, BorderGray),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)) {
            if (uiState.mode == WordGameMode.SOLO) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.soloPlayerName,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${uiState.foundWords.size}/${uiState.placedWords.size}  •  ${formatSeconds(uiState.elapsedSeconds)}",
                        color = PureWhite,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            } else {
                val isBotMode = uiState.mode == WordGameMode.BOT
                val p1Active = (isBotMode || uiState.activePlayerIndex == 0) && !uiState.isCompleted
                val p2Active = (!isBotMode && uiState.activePlayerIndex == 1) && !uiState.isCompleted

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (p1Active) PureWhite else DeepSurface, RoundedCornerShape(6.dp))
                            .border(1.dp, if (p1Active) PureWhite else BorderGray, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "${uiState.player1Name}: ${uiState.player1Score}",
                            color = if (p1Active) PureBlack else PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (p2Active) PureWhite else DeepSurface, RoundedCornerShape(6.dp))
                            .border(1.dp, if (p2Active || isBotMode) PureWhite else BorderGray, RoundedCornerShape(6.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (isBotMode) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = "Bot",
                                tint = Color(0xFFFFD54F),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                        Text(
                            text = if (isBotMode) "Bot: ${uiState.player2Score}" else "${uiState.player2Name}: ${uiState.player2Score}",
                            color = if (p2Active) PureBlack else PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = uiState.statusText,
                color = MutedText,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WordGridCanvas(
    uiState: WordSearchUiState,
    onDragStart: (GridCell) -> Unit,
    onDragMove: (GridCell, GridCell) -> Unit,
    onDragEnd: () -> Unit,
    onDragCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val grid = uiState.grid
    val gridSize = grid.size
    if (gridSize == 0) return

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .border(2.dp, PureWhite, RoundedCornerShape(6.dp))
            .background(PureBlack, RoundedCornerShape(6.dp))
            .pointerInput(gridSize, uiState.isCompleted) {
                if (uiState.isCompleted) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val w = size.width.toFloat()
                    val h = size.height.toFloat()
                    if (w <= 0f || h <= 0f) return@awaitEachGesture

                    fun offsetToCell(pos: Offset): GridCell {
                        val c = ((pos.x / w) * gridSize).toInt().coerceIn(0, gridSize - 1)
                        val r = ((pos.y / h) * gridSize).toInt().coerceIn(0, gridSize - 1)
                        return GridCell(r, c)
                    }

                    val startCell = offsetToCell(down.position)
                    onDragStart(startCell)

                    var finishedCleanly = true
                    try {
                        drag(down.id) { change ->
                            change.consume()
                            val currentCell = offsetToCell(change.position)
                            onDragMove(startCell, currentCell)
                        }
                    } catch (_: Exception) {
                        finishedCleanly = false
                    }

                    if (finishedCleanly) onDragEnd() else onDragCancel()
                }
            }
    ) {
        val letterFontSize = when (gridSize) {
            8 -> 20.sp
            10 -> 16.sp
            else -> 13.sp
        }

        Canvas(modifier = Modifier.fillMaxSize()) {
            val cellW = size.width / gridSize
            val cellH = size.height / gridSize

            fun centerOf(cell: GridCell): Offset {
                return Offset(cell.col * cellW + cellW / 2f, cell.row * cellH + cellH / 2f)
            }

            for (i in 1 until gridSize) {
                drawLine(Color(0x28FFFFFF), Offset(i * cellW, 0f), Offset(i * cellW, size.height), strokeWidth = 1f)
                drawLine(Color(0x28FFFFFF), Offset(0f, i * cellH), Offset(size.width, i * cellH), strokeWidth = 1f)
            }

            uiState.foundWords.forEach { fw ->
                val start = fw.cells.firstOrNull() ?: return@forEach
                val end = fw.cells.lastOrNull() ?: return@forEach
                val p1 = centerOf(start)
                val p2 = centerOf(end)

                if (fw.foundByPlayer == 0) {
                    drawLine(
                        color = Color(0x55FFFFFF),
                        start = p1,
                        end = p2,
                        strokeWidth = cellW * 0.72f,
                        cap = StrokeCap.Round
                    )
                } else {
                    drawLine(
                        color = Color(0xCCDDDDDD),
                        start = p1,
                        end = p2,
                        strokeWidth = cellW * 0.74f,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = PureBlack,
                        start = p1,
                        end = p2,
                        strokeWidth = cellW * 0.56f,
                        cap = StrokeCap.Round
                    )
                }
            }

            uiState.hintCell?.let { hc ->
                drawCircle(
                    color = PureWhite,
                    radius = cellW * 0.42f,
                    center = centerOf(hc),
                    style = Stroke(width = 3f)
                )
            }

            if (uiState.currentSelection.isNotEmpty()) {
                val p1 = centerOf(uiState.currentSelection.first())
                val p2 = centerOf(uiState.currentSelection.last())
                if (uiState.currentSelection.size == 1) {
                    drawCircle(
                        color = Color(0x77FFFFFF),
                        radius = cellW * 0.36f,
                        center = p1
                    )
                } else {
                    drawLine(
                        color = Color(0x77FFFFFF),
                        start = p1,
                        end = p2,
                        strokeWidth = cellW * 0.72f,
                        cap = StrokeCap.Round
                    )
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            for (r in 0 until gridSize) {
                Row(modifier = Modifier.weight(1f)) {
                    for (c in 0 until gridSize) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = grid[r][c].toString(),
                                color = PureWhite,
                                fontSize = letterFontSize,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WordListPanel(uiState: WordSearchUiState) {
    val foundMap = uiState.foundWords.associateBy { it.word }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DeepSurface),
        border = BorderStroke(1.dp, BorderGray),
        shape = RoundedCornerShape(10.dp)
    ) {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            uiState.placedWords.forEach { pw ->
                val found = foundMap[pw.word]
                val isFound = found != null
                val suffix = if (isFound && uiState.mode != WordGameMode.SOLO) {
                    if (found!!.foundByPlayer == 0) " •1" else if (uiState.mode == WordGameMode.BOT) " •B" else " •2"
                } else {
                    ""
                }
                Box(
                    modifier = Modifier
                        .background(
                            if (isFound) PureBlack else CardSurface,
                            RoundedCornerShape(6.dp)
                        )
                        .border(
                            1.dp,
                            if (isFound) Color(0xFF444444) else BorderGray,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = pw.word + suffix,
                        color = if (isFound) MutedText else PureWhite,
                        fontSize = 11.sp,
                        fontWeight = if (isFound) FontWeight.Normal else FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        textDecoration = if (isFound) TextDecoration.LineThrough else TextDecoration.None
                    )
                }
            }
        }
    }
}

@Composable
private fun WordBottomActions(
    language: WordLanguage,
    isCompleted: Boolean,
    onHint: () -> Unit,
    onNewGame: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onHint,
            enabled = !isCompleted,
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, BorderGray),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Lightbulb, contentDescription = "Hint", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (language == WordLanguage.BM) "Petunjuk" else "Hint", fontSize = 12.sp)
        }

        Button(
            onClick = onNewGame,
            modifier = Modifier.weight(1.2f),
            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = "Baru", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (language == WordLanguage.BM) "Papan Baru" else "New Board",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp
            )
        }
    }
}

@Composable
private fun WordSearchNamesDialog(
    soloName: String,
    p1Name: String,
    p2Name: String,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var solo by remember { mutableStateOf(soloName) }
    var p1 by remember { mutableStateOf(p1Name) }
    var p2 by remember { mutableStateOf(p2Name) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Nama Pemain (Cari Kata)", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = solo,
                    onValueChange = { solo = it },
                    label = { Text("Pemain Solo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = p1,
                    onValueChange = { p1 = it },
                    label = { Text("Pemain 1 (Mod 2P / Vs Bot)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = p2,
                    onValueChange = { p2 = it },
                    label = { Text("Pemain 2 (Mod 2P)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(solo, p1, p2) },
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

private fun formatSeconds(sec: Int): String {
    val m = sec / 60
    val s = sec % 60
    return String.format(Locale.US, "%02d:%02d", m, s)
}

@Composable
private fun WordProfileTopBar(
    uiState: WordSearchUiState,
    onBackToLobby: () -> Unit
) {
    val activeProfile = uiState.activeProfile
    val rank = activeProfile.rank()
    val hasBadge = uiState.newlyUnlockedCount > 0 || activeProfile.unclaimedAchievementCount > 0

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(GlossyObsidianTop, GlossyObsidianBottom)
                )
            )
            .border(1.dp, GlossySilverBorder.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(CardSurface)
                .border(
                    1.dp,
                    if (hasBadge) GlossyGold else BorderGray,
                    RoundedCornerShape(8.dp)
                )
                .clickable { onBackToLobby() }
                .padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ArrowBack,
                contentDescription = "Lobi Profil",
                tint = PureWhite,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "Profil",
                color = PureWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            if (hasBadge) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "Pencapaian Baru",
                    tint = GlossyGold,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            WordSearchAvatarBadge(avatarId = activeProfile.avatarId, size = 24.dp)
            Text(
                text = "${activeProfile.name} • ${rank.title}",
                color = PureWhite,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
