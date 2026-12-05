package com.muzrc.caturmy.dam

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.Undo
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.muzrc.caturmy.bot.BotDifficulty
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.DeepSurface
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite

private val DamBoardRedSquare = Color(0xFF8B1E1E)
private val DamBoardDarkSquare = Color(0xFF1F1F1F)
private val DamBoardSelectedSquare = Color(0xFF4E4E4E)
private val DamBoardLastMoveSquare = Color(0xFF333333)
private val DamPieceRedFill = Color(0xFFD92626)
private val DamPieceRedInner = Color(0xFFA61717)
private val DamPieceBlackFill = Color(0xFF121212)
private val DamPieceBlackInner = Color(0xFF2B2B2B)
private val DamCrownGold = Color(0xFFFFD54F)

@Composable
fun DamGameScreen(
    uiState: DamUiState,
    viewModel: DamViewModel
) {
    val snap = uiState.snapshot
    var showNameDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val redLeft = remember(snap.board) { DamEngine.countPieces(snap.board, DamColor.RED) }
    val blackLeft = remember(snap.board) { DamEngine.countPieces(snap.board, DamColor.BLACK) }
    val blackDisplayName = if (uiState.vsBot) "Bot (${uiState.botDifficulty.labelBm})" else uiState.blackPlayerName

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(10.dp)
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
                    DamBoardGrid(
                        uiState = uiState,
                        onSquareClick = { viewModel.onSquareClicked(it) },
                        modifier = Modifier.fillMaxHeight()
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.75f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    DamPlayerBanner(
                        name = blackDisplayName,
                        color = DamColor.BLACK,
                        isBot = uiState.vsBot,
                        isActiveTurn = snap.turn == DamColor.BLACK && !snap.status.isGameOver(),
                        piecesRemaining = blackLeft,
                        capturedCount = snap.capturedByBlack,
                        rotate180 = false,
                        onEditName = { if (uiState.vsBot) showSettingsDialog = true else showNameDialog = true }
                    )

                    DamInfoCard(uiState = uiState)

                    DamActionButtonsRow(
                        canUndo = uiState.canUndo && !uiState.isBotThinking,
                        isGameOver = snap.status.isGameOver(),
                        onUndo = { viewModel.undoLastMove() },
                        onDraw = { viewModel.declareDraw() },
                        onResign = { viewModel.resignCurrentPlayer() },
                        onSettings = { showSettingsDialog = true },
                        onNewGame = { viewModel.newGame() }
                    )

                    DamPlayerBanner(
                        name = uiState.redPlayerName,
                        color = DamColor.RED,
                        isBot = false,
                        isActiveTurn = snap.turn == DamColor.RED && !snap.status.isGameOver(),
                        piecesRemaining = redLeft,
                        capturedCount = snap.capturedByRed,
                        rotate180 = false,
                        onEditName = { showNameDialog = true }
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                DamPlayerBanner(
                    name = blackDisplayName,
                    color = DamColor.BLACK,
                    isBot = uiState.vsBot,
                    isActiveTurn = snap.turn == DamColor.BLACK && !snap.status.isGameOver(),
                    piecesRemaining = blackLeft,
                    capturedCount = snap.capturedByBlack,
                    rotate180 = uiState.tabletopMode && !uiState.vsBot,
                    onEditName = { if (uiState.vsBot) showSettingsDialog = true else showNameDialog = true }
                )

                DamStatusText(uiState = uiState)

                DamBoardGrid(
                    uiState = uiState,
                    onSquareClick = { viewModel.onSquareClicked(it) },
                    modifier = Modifier.fillMaxWidth()
                )

                DamPlayerBanner(
                    name = uiState.redPlayerName,
                    color = DamColor.RED,
                    isBot = false,
                    isActiveTurn = snap.turn == DamColor.RED && !snap.status.isGameOver(),
                    piecesRemaining = redLeft,
                    capturedCount = snap.capturedByRed,
                    rotate180 = false,
                    onEditName = { showNameDialog = true }
                )

                DamActionButtonsRow(
                    canUndo = uiState.canUndo && !uiState.isBotThinking,
                    isGameOver = snap.status.isGameOver(),
                    onUndo = { viewModel.undoLastMove() },
                    onDraw = { viewModel.declareDraw() },
                    onResign = { viewModel.resignCurrentPlayer() },
                    onSettings = { showSettingsDialog = true },
                    onNewGame = { viewModel.newGame() }
                )
            }
        }
    }

    if (showNameDialog) {
        DamNamesDialog(
            redName = uiState.redPlayerName,
            blackName = uiState.blackPlayerName,
            onDismiss = { showNameDialog = false },
            onSave = { r, b ->
                viewModel.savePlayerNames(r, b)
                showNameDialog = false
            }
        )
    }

    if (showSettingsDialog) {
        DamSettingsDialog(
            boardSize = uiState.boardSize,
            flyingKing = uiState.flyingKing,
            tabletopMode = uiState.tabletopMode,
            showLegalHints = uiState.showLegalHints,
            vsBot = uiState.vsBot,
            botDifficulty = uiState.botDifficulty,
            onDismiss = { showSettingsDialog = false },
            onUpdate = { size, flying, tabletop, hints, bot, diff ->
                viewModel.updateDamOptions(size, flying, tabletop, hints, bot, diff)
            }
        )
    }
}

@Composable
private fun DamBoardGrid(
    uiState: DamUiState,
    onSquareClick: (DamSquare) -> Unit,
    modifier: Modifier = Modifier
) {
    val snap = uiState.snapshot
    val n = snap.boardSize
    val legalTargets = remember(uiState.legalMovesForSelected) {
        uiState.legalMovesForSelected.map { it.to }.toSet()
    }

    BoxWithConstraints(
        modifier = modifier
            .aspectRatio(1f)
            .border(2.dp, PureWhite, RoundedCornerShape(4.dp))
            .background(PureBlack)
    ) {
        val squareSize = maxWidth / n

        Column(modifier = Modifier.fillMaxSize()) {
            for (row in 0 until n) {
                Row(modifier = Modifier.weight(1f)) {
                    for (col in 0 until n) {
                        val sq = DamSquare(row, col)
                        val isPlayable = (row + col) % 2 == 1
                        val isSelected = uiState.selectedSquare == sq
                        val isLastMove = snap.lastMove?.from == sq || snap.lastMove?.to == sq
                        val isLegalTarget = uiState.showLegalHints && legalTargets.contains(sq)
                        val isMandatoryPiece = uiState.showLegalHints && uiState.mandatoryCaptureSquares.contains(sq)
                        val piece = snap.board[row][col]

                        val bgColor = when {
                            !isPlayable -> DamBoardRedSquare
                            isSelected -> DamBoardSelectedSquare
                            isLastMove -> DamBoardLastMoveSquare
                            else -> DamBoardDarkSquare
                        }

                        Box(
                            modifier = Modifier
                                .size(squareSize)
                                .background(bgColor)
                                .clickable(enabled = isPlayable && !uiState.isBotThinking) { onSquareClick(sq) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isMandatoryPiece && !isSelected) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawRect(
                                        color = Color(0x88FFD54F),
                                        style = Stroke(width = (size.minDimension * 0.08f).coerceAtLeast(2f))
                                    )
                                }
                            }

                            if (isLegalTarget) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    drawCircle(
                                        color = Color(0xAAFFFFFF),
                                        radius = size.minDimension * 0.18f
                                    )
                                }
                            }

                            if (piece != null) {
                                val rot = if (uiState.tabletopMode && !uiState.vsBot && piece.color == DamColor.BLACK) 180f else 0f
                                DamPieceView(
                                    piece = piece,
                                    isSelected = isSelected,
                                    modifier = Modifier
                                        .fillMaxSize(0.84f)
                                        .rotate(rot)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DamPieceView(
    piece: DamPiece,
    isSelected: Boolean,
    modifier: Modifier = Modifier
) {
    val bodyColor = if (piece.color == DamColor.RED) DamPieceRedFill else DamPieceBlackFill
    val innerColor = if (piece.color == DamColor.RED) DamPieceRedInner else DamPieceBlackInner

    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val borderWidth = (size.minDimension * 0.085f).coerceAtLeast(2.2f)

        drawCircle(color = Color(0x66000000), radius = r * 0.96f, center = center + Offset(1.5f, 2f))
        drawCircle(color = bodyColor, radius = r * 0.92f, center = center)
        drawCircle(color = innerColor, radius = r * 0.66f, center = center)
        drawCircle(
            color = Color(0x44FFFFFF),
            radius = r * 0.66f,
            center = center,
            style = Stroke(width = (borderWidth * 0.45f).coerceAtLeast(1f))
        )
        drawCircle(
            color = if (isSelected) DamCrownGold else PureWhite,
            radius = r * 0.92f,
            center = center,
            style = Stroke(width = if (isSelected) borderWidth * 1.25f else borderWidth)
        )

        if (piece.isKing) {
            val w = size.width
            val h = size.height
            val crownPath = Path().apply {
                moveTo(w * 0.28f, h * 0.66f)
                lineTo(w * 0.24f, h * 0.38f)
                lineTo(w * 0.39f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.31f)
                lineTo(w * 0.61f, h * 0.50f)
                lineTo(w * 0.76f, h * 0.38f)
                lineTo(w * 0.72f, h * 0.66f)
                close()
            }
            drawPath(crownPath, DamCrownGold, style = Fill)
            drawPath(
                crownPath,
                PureBlack,
                style = Stroke(
                    width = (w * 0.03f).coerceAtLeast(1f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

@Composable
private fun DamPlayerBanner(
    name: String,
    color: DamColor,
    isBot: Boolean,
    isActiveTurn: Boolean,
    piecesRemaining: Int,
    capturedCount: Int,
    rotate180: Boolean,
    onEditName: () -> Unit
) {
    val borderColor = if (isActiveTurn) {
        if (color == DamColor.RED) DamPieceRedFill else PureWhite
    } else {
        BorderGray
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .rotate(if (rotate180) 180f else 0f)
            .clickable { onEditName() },
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(if (isActiveTurn) 2.dp else 1.dp, borderColor),
        shape = RoundedCornerShape(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .background(
                            if (color == DamColor.RED) DamPieceRedFill else DamPieceBlackFill,
                            CircleShape
                        )
                        .border(1.5.dp, PureWhite, CircleShape)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (isBot) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = "Bot",
                                tint = DamCrownGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                        }
                        Text(
                            text = name,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = if (isBot) Icons.Default.Settings else Icons.Default.Edit,
                            contentDescription = "Sunting",
                            tint = MutedText,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Text(
                        text = "Baki: $piecesRemaining  •  Dimakan: $capturedCount",
                        color = MutedText,
                        fontSize = 11.sp
                    )
                }
            }

            if (isActiveTurn) {
                Box(
                    modifier = Modifier
                        .background(
                            if (color == DamColor.RED) DamPieceRedFill else PureWhite,
                            RoundedCornerShape(6.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = if (isBot) "BOT" else "GILIRAN",
                        color = if (color == DamColor.RED) PureWhite else PureBlack,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun DamStatusText(uiState: DamUiState) {
    val snap = uiState.snapshot
    val text = buildStatusLabel(uiState)
    val highlight = uiState.isBotThinking || snap.lockedJumpSquare != null || uiState.mandatoryCaptureSquares.isNotEmpty()

    Text(
        text = text,
        color = if (highlight && !snap.status.isGameOver()) DamCrownGold else PureWhite,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier.padding(vertical = 3.dp)
    )
}

@Composable
private fun DamInfoCard(uiState: DamUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DeepSurface),
        border = BorderStroke(1.dp, BorderGray),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Dam ${uiState.boardSize}x${uiState.boardSize} • ${if (uiState.flyingKing) "Haji Jauh" else "Haji 1 Petak"}",
                color = MutedText,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            DamStatusText(uiState = uiState)
            Text(
                text = if (uiState.vsBot) "Mod: Lawan Bot (${uiState.botDifficulty.labelBm})" else "Mod: 2 Pemain • Wajib Makan Aktif",
                color = MutedText,
                fontSize = 11.sp
            )
        }
    }
}

private fun buildStatusLabel(uiState: DamUiState): String {
    val snap = uiState.snapshot
    val blackLabel = if (uiState.vsBot) "Bot (${uiState.botDifficulty.labelBm})" else uiState.blackPlayerName
    val activeName = if (snap.turn == DamColor.RED) uiState.redPlayerName else blackLabel
    return when (snap.status) {
        DamStatus.PLAYING -> when {
            uiState.isBotThinking -> "Bot sedang fikir langkah..."
            snap.lockedJumpSquare != null -> "SAMBUNG MAKAN! Giliran $activeName"
            uiState.mandatoryCaptureSquares.isNotEmpty() -> "WAJIB MAKAN! Giliran $activeName"
            else -> "Giliran: $activeName (${uiState.boardSize}x${uiState.boardSize})"
        }
        DamStatus.RED_WINS -> "TAMAT! ${uiState.redPlayerName} Menang"
        DamStatus.BLACK_WINS -> "TAMAT! $blackLabel Menang"
        DamStatus.RESIGN_RED_WINS -> "${uiState.redPlayerName} Menang (Lawan Menyerah)"
        DamStatus.RESIGN_BLACK_WINS -> "$blackLabel Menang (Lawan Menyerah)"
        DamStatus.DRAW_AGREEMENT -> "SERI (Persetujuan)"
        DamStatus.DRAW_NO_PROGRESS -> "SERI (60 Langkah Tanpa Makan)"
    }
}

@Composable
private fun DamActionButtonsRow(
    canUndo: Boolean,
    isGameOver: Boolean,
    onUndo: () -> Unit,
    onDraw: () -> Unit,
    onResign: () -> Unit,
    onSettings: () -> Unit,
    onNewGame: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedButton(
            onClick = onUndo,
            enabled = canUndo,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(0.dp),
            border = BorderStroke(1.dp, BorderGray),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Undo, contentDescription = "Undur", modifier = Modifier.size(18.dp))
        }
        OutlinedButton(
            onClick = onDraw,
            enabled = !isGameOver,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(0.dp),
            border = BorderStroke(1.dp, BorderGray),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Handshake, contentDescription = "Seri", modifier = Modifier.size(18.dp))
        }
        OutlinedButton(
            onClick = onResign,
            enabled = !isGameOver,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(0.dp),
            border = BorderStroke(1.dp, BorderGray),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Flag, contentDescription = "Menyerah", modifier = Modifier.size(18.dp))
        }
        OutlinedButton(
            onClick = onSettings,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(0.dp),
            border = BorderStroke(1.dp, BorderGray),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Settings, contentDescription = "Tetapan Dam", modifier = Modifier.size(18.dp))
        }
        Button(
            onClick = onNewGame,
            modifier = Modifier.weight(1.1f),
            contentPadding = PaddingValues(0.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = "Baru", modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun DamNamesDialog(
    redName: String,
    blackName: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var red by remember { mutableStateOf(redName) }
    var black by remember { mutableStateOf(blackName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Nama Pemain (Dam)", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = red,
                    onValueChange = { red = it },
                    label = { Text("Pemain Merah") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = black,
                    onValueChange = { black = it },
                    label = { Text("Pemain Hitam") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(red, black) },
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
private fun DamSettingsDialog(
    boardSize: Int,
    flyingKing: Boolean,
    tabletopMode: Boolean,
    showLegalHints: Boolean,
    vsBot: Boolean,
    botDifficulty: BotDifficulty,
    onDismiss: () -> Unit,
    onUpdate: (Int, Boolean, Boolean, Boolean, Boolean, BotDifficulty) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Tetapan Dam", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Suis Lawan Bot Offline
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.SmartToy, contentDescription = null, tint = DamCrownGold, modifier = Modifier.size(18.dp))
                        Text("Lawan Bot (Offline)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Switch(
                        checked = vsBot,
                        onCheckedChange = { onUpdate(boardSize, flyingKing, tabletopMode, showLegalHints, it, botDifficulty) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureBlack,
                            checkedTrackColor = PureWhite,
                            uncheckedThumbColor = MutedText,
                            uncheckedTrackColor = DeepSurface
                        )
                    )
                }

                if (vsBot) {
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
                                    .clickable { onUpdate(boardSize, flyingKing, tabletopMode, showLegalHints, vsBot, diff) }
                                    .padding(vertical = 7.dp),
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

                // Saiz Papan
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Saiz Papan (Tukar = Mula Baru)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(8 to "8x8", 10 to "10x10", 12 to "12x12").forEach { (sz, label) ->
                            val selected = boardSize == sz
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selected) PureWhite else DeepSurface, RoundedCornerShape(6.dp))
                                    .border(1.dp, BorderGray, RoundedCornerShape(6.dp))
                                    .clickable { onUpdate(sz, flyingKing, tabletopMode, showLegalHints, vsBot, botDifficulty) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }
                }

                // Gerak Haji
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Gerak Buah Haji (King)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(true to "Meluncur Jauh", false to "1 Petak").forEach { (isFlying, label) ->
                            val selected = flyingKing == isFlying
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selected) PureWhite else DeepSurface, RoundedCornerShape(6.dp))
                                    .border(1.dp, BorderGray, RoundedCornerShape(6.dp))
                                    .clickable { onUpdate(boardSize, isFlying, tabletopMode, showLegalHints, vsBot, botDifficulty) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = BorderGray)

                DamToggleRow("Mod Meja 180°", tabletopMode) {
                    onUpdate(boardSize, flyingKing, it, showLegalHints, vsBot, botDifficulty)
                }
                DamToggleRow("Petunjuk Langkah & Wajib Makan", showLegalHints) {
                    onUpdate(boardSize, flyingKing, tabletopMode, it, vsBot, botDifficulty)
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

@Composable
private fun DamToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = PureWhite, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PureBlack,
                checkedTrackColor = PureWhite,
                uncheckedThumbColor = MutedText,
                uncheckedTrackColor = DeepSurface
            )
        )
    }
}
