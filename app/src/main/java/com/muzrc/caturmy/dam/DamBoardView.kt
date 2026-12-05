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
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import com.muzrc.caturmy.ui.theme.GlossyGold
import com.muzrc.caturmy.ui.theme.GlossyObsidianBottom
import com.muzrc.caturmy.ui.theme.GlossyObsidianTop
import com.muzrc.caturmy.ui.theme.GlossySilverBorder
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite

// Palet Papan & Buah Dam Merah Delima / Hitam Obsidian Glossy
private val DamRubyTop = Color(0xFFB52626)
private val DamRubyMid = Color(0xFF841414)
private val DamRubyBottom = Color(0xFF4C0909)

private val DamObsidianTop = Color(0xFF2F343D)
private val DamObsidianMid = Color(0xFF191C22)
private val DamObsidianBottom = Color(0xFF080A0D)

private val DamSelectedTop = Color(0xFF6B7B91)
private val DamSelectedBottom = Color(0xFF3A4658)
private val DamLastMoveTop = Color(0xFF424B5B)
private val DamLastMoveBottom = Color(0xFF242B35)

private val DamPieceRedAccent = Color(0xFFE53935)
private val DamCrownGold = Color(0xFFFFD54F)
private val DamCrownDeepGold = Color(0xFFC68A00)

@Composable
fun DamGameScreen(
    uiState: DamUiState,
    viewModel: DamViewModel
) {
    val snap = uiState.snapshot
    val activeProfile = uiState.activeProfile
    var showNameDialog by remember { mutableStateOf(false) }
    var showSettingsDialog by remember { mutableStateOf(false) }

    val redLeft = remember(snap.board) { DamEngine.countPieces(snap.board, DamColor.RED) }
    val blackLeft = remember(snap.board) { DamEngine.countPieces(snap.board, DamColor.BLACK) }
    val blackDisplayName = if (uiState.vsBot) "Bot (${uiState.botDifficulty.labelBm})" else uiState.blackPlayerName

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF1A1012), PureBlack, Color(0xFF07080B))
                )
            )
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
                        avatarId = null,
                        onEditName = { if (uiState.vsBot) showSettingsDialog = true else showNameDialog = true }
                    )

                    DamStatusAndLobbyBar(
                        uiState = uiState,
                        onBackToLobby = { viewModel.openProfileLobby() }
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
                        avatarId = activeProfile.avatarId,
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
                    avatarId = null,
                    onEditName = { if (uiState.vsBot) showSettingsDialog = true else showNameDialog = true }
                )

                DamStatusAndLobbyBar(
                    uiState = uiState,
                    onBackToLobby = { viewModel.openProfileLobby() }
                )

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
                    avatarId = activeProfile.avatarId,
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
private fun DamStatusAndLobbyBar(
    uiState: DamUiState,
    onBackToLobby: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF1E1416))
                .border(
                    1.dp,
                    if (uiState.newlyUnlockedCount > 0) GlossyGold else Color(0xFF8C3B3B),
                    RoundedCornerShape(8.dp)
                )
                .clickable { onBackToLobby() }
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Lobi Profil", tint = PureWhite, modifier = Modifier.size(14.dp))
            Text("Profil", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            if (uiState.newlyUnlockedCount > 0) {
                Icon(Icons.Default.EmojiEvents, contentDescription = "Pencapaian Baru", tint = GlossyGold, modifier = Modifier.size(13.dp))
            }
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            DamStatusText(uiState = uiState)
        }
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

    val outerShape = RoundedCornerShape(12.dp)
    val innerShape = RoundedCornerShape(6.dp)

    // Bingkai papan glossy gelap dengan trim merah-perak berkilat
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .clip(outerShape)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        Color(0xFF471C1E),
                        Color(0xFF141519),
                        Color(0xFF2B1416)
                    )
                )
            )
            .border(1.5.dp, Color(0xFFB75454), outerShape)
            .padding(5.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clip(innerShape)
                .border(1.dp, Color(0x66FFFFFF), innerShape)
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

                            val squareBrush = when {
                                !isPlayable -> Brush.linearGradient(
                                    colors = listOf(DamRubyTop, DamRubyMid, DamRubyBottom)
                                )
                                isSelected -> Brush.linearGradient(
                                    colors = listOf(DamSelectedTop, DamSelectedBottom)
                                )
                                isLastMove -> Brush.linearGradient(
                                    colors = listOf(DamLastMoveTop, DamLastMoveBottom)
                                )
                                else -> Brush.linearGradient(
                                    colors = listOf(DamObsidianTop, DamObsidianMid, DamObsidianBottom)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .size(squareSize)
                                    .background(squareBrush)
                                    .clickable(enabled = isPlayable && !uiState.isBotThinking) { onSquareClick(sq) },
                                contentAlignment = Alignment.Center
                            ) {
                                // Lapisan kilauan kaca (glossy sheen) + bevel halus
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val glossH = size.height * 0.46f
                                    drawRect(
                                        brush = Brush.verticalGradient(
                                            colors = if (!isPlayable) {
                                                listOf(Color(0x36FFFFFF), Color(0x00FFFFFF))
                                            } else {
                                                listOf(Color(0x26FFFFFF), Color(0x00FFFFFF))
                                            },
                                            startY = 0f,
                                            endY = glossH
                                        ),
                                        size = Size(size.width, glossH)
                                    )

                                    drawLine(
                                        color = Color(0x38000000),
                                        start = Offset(0f, size.height - 0.8f),
                                        end = Offset(size.width, size.height - 0.8f),
                                        strokeWidth = 1.1f
                                    )

                                    if (isSelected) {
                                        drawRect(
                                            color = Color(0xDDFFD54F),
                                            style = Stroke(width = (size.minDimension * 0.07f).coerceAtLeast(1.8f))
                                        )
                                    } else if (isMandatoryPiece) {
                                        drawRect(
                                            color = Color(0xBBFFD54F),
                                            style = Stroke(width = (size.minDimension * 0.08f).coerceAtLeast(2.0f))
                                        )
                                    } else if (isLastMove && isPlayable) {
                                        drawRect(
                                            color = Color(0x44FFFFFF),
                                            style = Stroke(width = (size.minDimension * 0.04f).coerceAtLeast(1.0f))
                                        )
                                    }
                                }

                                // Titik langkah sah berkilat
                                if (isLegalTarget) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawCircle(
                                            color = Color(0xCCFFFFFF),
                                            radius = size.minDimension * 0.18f
                                        )
                                        drawCircle(
                                            color = Color(0x88FFD54F),
                                            radius = size.minDimension * 0.25f,
                                            style = Stroke(width = (size.minDimension * 0.05f).coerceAtLeast(1.2f))
                                        )
                                    }
                                }

                                // Buah Dam 3D Glossy
                                if (piece != null) {
                                    val rot = if (uiState.tabletopMode && !uiState.vsBot && piece.color == DamColor.BLACK) 180f else 0f
                                    DamPieceView(
                                        piece = piece,
                                        isSelected = isSelected,
                                        modifier = Modifier
                                            .fillMaxSize(0.86f)
                                            .rotate(rot)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Kilauan pepenjuru kaca halus merentasi keseluruhan papan
            Canvas(modifier = Modifier.fillMaxSize()) {
                val sheenPath = Path().apply {
                    moveTo(0f, 0f)
                    lineTo(size.width * 0.60f, 0f)
                    lineTo(0f, size.height * 0.60f)
                    close()
                }
                drawPath(
                    path = sheenPath,
                    brush = Brush.linearGradient(
                        colors = listOf(Color(0x16FFFFFF), Color(0x04FFFFFF), Color.Transparent),
                        start = Offset.Zero,
                        end = Offset(size.width * 0.45f, size.height * 0.45f)
                    )
                )
            }
        }
    }
}

@Composable
fun DamPieceView(
    piece: DamPiece,
    isSelected: Boolean = false,
    modifier: Modifier = Modifier
) {
    val isRed = piece.color == DamColor.RED

    Canvas(modifier = modifier) {
        val r = size.minDimension / 2f
        val center = Offset(size.width / 2f, size.height / 2f)
        val borderW = (size.minDimension * 0.065f).coerceAtLeast(1.6f)

        // 1. Bayang 3D lembut di bawah cakera
        drawCircle(
            color = Color(0x70000000),
            radius = r * 0.94f,
            center = center + Offset(r * 0.05f, r * 0.09f)
        )

        // 2. Tapak tepi tebal (efek ketebalan kepingan dam)
        val baseDiscBrush = if (isRed) {
            Brush.linearGradient(
                colors = listOf(Color(0xFFFF5252), Color(0xFFC62828), Color(0xFF5D0808)),
                start = Offset(center.x - r, center.y - r),
                end = Offset(center.x + r, center.y + r)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(Color(0xFF58606E), Color(0xFF1F232A), Color(0xFF050608)),
                start = Offset(center.x - r, center.y - r),
                end = Offset(center.x + r, center.y + r)
            )
        }
        drawCircle(brush = baseDiscBrush, radius = r * 0.91f, center = center)

        // 3. Cincin alur dalaman terukir
        val innerBrush = if (isRed) {
            Brush.radialGradient(
                colors = listOf(Color(0xFFD32F2F), Color(0xFF8E1111)),
                center = Offset(center.x - r * 0.16f, center.y - r * 0.16f),
                radius = r * 0.85f
            )
        } else {
            Brush.radialGradient(
                colors = listOf(Color(0xFF343A46), Color(0xFF0E1014)),
                center = Offset(center.x - r * 0.16f, center.y - r * 0.16f),
                radius = r * 0.85f
            )
        }
        drawCircle(brush = innerBrush, radius = r * 0.68f, center = center)

        // Garis alur dalam berkilat
        drawCircle(
            color = if (isRed) Color(0x55FFCDD2) else Color(0x45E2E8F0),
            radius = r * 0.68f,
            center = center,
            style = Stroke(width = (borderW * 0.48f).coerceAtLeast(1f))
        )
        drawCircle(
            color = Color(0x44000000),
            radius = r * 0.56f,
            center = center,
            style = Stroke(width = (borderW * 0.42f).coerceAtLeast(0.9f))
        )

        // 4. Kilauan kaca melengkung atas cakera (glossy reflection)
        drawOval(
            brush = Brush.verticalGradient(
                colors = listOf(Color(0x70FFFFFF), Color(0x00FFFFFF)),
                startY = center.y - r * 0.84f,
                endY = center.y - r * 0.12f
            ),
            topLeft = Offset(center.x - r * 0.58f, center.y - r * 0.80f),
            size = Size(r * 1.16f, r * 0.58f)
        )

        // 5. Rim luar metalik / emas bila dipilih
        val rimBrush = if (isSelected) {
            Brush.linearGradient(colors = listOf(Color(0xFFFFF59D), DamCrownGold, DamCrownDeepGold))
        } else if (isRed) {
            Brush.linearGradient(colors = listOf(Color(0xFFFFEBEE), Color(0xFFE57373), Color(0xFF8E1111)))
        } else {
            Brush.linearGradient(colors = listOf(Color(0xFFFFFFFF), Color(0xFFB0BEC5), Color(0xFF455A64)))
        }
        drawCircle(
            brush = rimBrush,
            radius = r * 0.91f,
            center = center,
            style = Stroke(width = if (isSelected) borderW * 1.35f else borderW)
        )

        // 6. Mahkota Haji (King) 3D Emas Berkilat
        if (piece.isKing) {
            val w = size.width
            val h = size.height
            val crownPath = Path().apply {
                moveTo(w * 0.27f, h * 0.68f)
                lineTo(w * 0.22f, h * 0.37f)
                lineTo(w * 0.38f, h * 0.50f)
                lineTo(w * 0.50f, h * 0.28f)
                lineTo(w * 0.62f, h * 0.50f)
                lineTo(w * 0.78f, h * 0.37f)
                lineTo(w * 0.73f, h * 0.68f)
                close()
            }
            val crownBrush = Brush.linearGradient(
                colors = listOf(Color(0xFFFFF8E1), DamCrownGold, DamCrownDeepGold),
                start = Offset(w * 0.22f, h * 0.28f),
                end = Offset(w * 0.78f, h * 0.68f)
            )
            drawPath(crownPath, crownBrush, style = Fill)
            drawPath(
                crownPath,
                Color(0xFF2B1B00),
                style = Stroke(
                    width = (w * 0.032f).coerceAtLeast(1.1f),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
            // Mutiara hujung mahkota
            val tips = listOf(
                Offset(w * 0.22f, h * 0.34f),
                Offset(w * 0.50f, h * 0.25f),
                Offset(w * 0.78f, h * 0.34f)
            )
            tips.forEach { pt ->
                drawCircle(Color(0xFFFFF59D), radius = w * 0.038f, center = pt)
                drawCircle(Color(0xFF2B1B00), radius = w * 0.038f, center = pt, style = Stroke(width = (w * 0.02f).coerceAtLeast(0.8f)))
            }
            // Jalur tapak mahkota
            drawLine(
                color = Color(0xFFFFF8E1),
                start = Offset(w * 0.31f, h * 0.62f),
                end = Offset(w * 0.69f, h * 0.62f),
                strokeWidth = (w * 0.028f).coerceAtLeast(1f),
                cap = StrokeCap.Round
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
    avatarId: Int?,
    onEditName: () -> Unit
) {
    val borderColor = if (isActiveTurn) {
        if (color == DamColor.RED) DamPieceRedAccent else PureWhite
    } else {
        GlossySilverBorder
    }
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .rotate(if (rotate180) 180f else 0f)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    colors = listOf(GlossyObsidianTop, GlossyObsidianBottom)
                )
            )
            .border(if (isActiveTurn) 1.8.dp else 1.dp, borderColor, shape)
            .clickable { onEditName() }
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
                horizontalArrangement = Arrangement.spacedBy(9.dp),
                modifier = Modifier.weight(1f)
            ) {
                if (avatarId != null) {
                    DamAvatarBadge(avatarId = avatarId, size = 34.dp, highlighted = isActiveTurn)
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                if (color == DamColor.RED) DamPieceRedAccent else Color(0xFF161920),
                                CircleShape
                            )
                            .border(1.2.dp, PureWhite, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBot) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = "Bot",
                                tint = DamCrownGold,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = name,
                            color = PureWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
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
                            if (color == DamColor.RED) DamPieceRedAccent else PureWhite,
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
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
private fun DamInfoCard(uiState: DamUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = DeepSurface),
        border = BorderStroke(1.dp, GlossySilverBorder),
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
            border = BorderStroke(1.dp, GlossySilverBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Undo, contentDescription = "Undur", modifier = Modifier.size(18.dp))
        }
        OutlinedButton(
            onClick = onDraw,
            enabled = !isGameOver,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(0.dp),
            border = BorderStroke(1.dp, GlossySilverBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Handshake, contentDescription = "Seri", modifier = Modifier.size(18.dp))
        }
        OutlinedButton(
            onClick = onResign,
            enabled = !isGameOver,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(0.dp),
            border = BorderStroke(1.dp, GlossySilverBorder),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Flag, contentDescription = "Menyerah", modifier = Modifier.size(18.dp))
        }
        OutlinedButton(
            onClick = onSettings,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(0.dp),
            border = BorderStroke(1.dp, GlossySilverBorder),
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
