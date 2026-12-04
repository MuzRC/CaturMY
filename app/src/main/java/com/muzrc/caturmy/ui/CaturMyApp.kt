package com.muzrc.caturmy.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muzrc.caturmy.BuildConfig
import com.muzrc.caturmy.chess.ChessPiece
import com.muzrc.caturmy.chess.GameStatus
import com.muzrc.caturmy.chess.PieceColor
import com.muzrc.caturmy.chess.PieceType
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.AppSettings
import com.muzrc.caturmy.data.MatchRecord
import com.muzrc.caturmy.snakes.SnakesGameScreen
import com.muzrc.caturmy.snakes.SnakesViewModel
import com.muzrc.caturmy.ui.theme.BorderGray
import com.muzrc.caturmy.ui.theme.CardSurface
import com.muzrc.caturmy.ui.theme.DeepSurface
import com.muzrc.caturmy.ui.theme.MutedText
import com.muzrc.caturmy.ui.theme.PureBlack
import com.muzrc.caturmy.ui.theme.PureWhite
import com.muzrc.caturmy.updater.UpdateManager
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CaturMyApp(
    viewModel: ChessViewModel = viewModel(),
    snakesViewModel: SnakesViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val snakesState by snakesViewModel.uiState.collectAsState()
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedGame by remember { mutableIntStateOf(0) } // 0 = Catur, 1 = Dam Ular
    var historyList by remember { mutableStateOf(uiState.matchHistory) }

    LaunchedEffect(selectedTab, uiState.matchHistory, snakesState.winnerIndex) {
        historyList = AppPreferences(context).loadHistory()
    }

    Scaffold(
        containerColor = PureBlack,
        bottomBar = {
            NavigationBar(
                containerColor = DeepSurface,
                tonalElevation = 0.dp
            ) {
                val navColors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PureBlack,
                    selectedTextColor = PureWhite,
                    indicatorColor = PureWhite,
                    unselectedIconColor = MutedText,
                    unselectedTextColor = MutedText
                )
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.GridView, contentDescription = "Main") },
                    label = { Text("Main") },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.History, contentDescription = "Sejarah") },
                    label = { Text("Sejarah") },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Tetapan") },
                    label = { Text("Tetapan") },
                    colors = navColors
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (selectedTab) {
                0 -> Column(modifier = Modifier.fillMaxSize()) {
                    // Penukar Game: Catur (Hitam Putih) | Dam Ular (Berwarna)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(DeepSurface)
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameModePill(
                            label = "Catur",
                            selected = selectedGame == 0,
                            onClick = { selectedGame = 0 },
                            modifier = Modifier.weight(1f)
                        )
                        GameModePill(
                            label = "Dam Ular",
                            selected = selectedGame == 1,
                            onClick = { selectedGame = 1 },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Box(modifier = Modifier.weight(1f)) {
                        if (selectedGame == 0) {
                            GameScreen(uiState = uiState, viewModel = viewModel)
                        } else {
                            SnakesGameScreen(
                                uiState = snakesState,
                                onRollDice = { snakesViewModel.rollDice() },
                                onChangePlayerCount = { snakesViewModel.startNewGame(it) },
                                onNewGame = { snakesViewModel.startNewGame() }
                            )
                        }
                    }
                }
                1 -> HistoryScreen(
                    records = historyList,
                    onClear = {
                        viewModel.clearHistory()
                        historyList = emptyList()
                    }
                )
                2 -> SettingsScreen(
                    settings = uiState.settings,
                    onSave = { newSettings ->
                        viewModel.updateSettings(newSettings)
                        snakesViewModel.refreshPlayerNames(newSettings)
                    }
                )
            }
        }
    }
}

@Composable
private fun GameModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(if (selected) PureWhite else CardSurface, RoundedCornerShape(8.dp))
            .border(1.dp, if (selected) PureWhite else BorderGray, RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .padding(vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (selected) PureBlack else PureWhite,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}

@Composable
private fun GameScreen(uiState: ChessUiState, viewModel: ChessViewModel) {
    val snap = uiState.snapshot
    val settings = uiState.settings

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
                    ChessBoardView(
                        snapshot = snap,
                        selectedSquare = uiState.selectedSquare,
                        legalMoves = uiState.legalMoves,
                        tabletopMode = settings.tabletopMode,
                        showLegalHints = settings.showLegalHints,
                        showCoordinates = settings.showCoordinates,
                        onSquareClick = { viewModel.onSquareClicked(it) }
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(0.75f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    PlayerBanner(
                        name = settings.blackPlayerName,
                        color = PieceColor.BLACK,
                        isActiveTurn = snap.turn == PieceColor.BLACK && !snap.status.isGameOver(),
                        timeMillis = uiState.blackTimeMillis,
                        showClock = settings.timeControlMinutes > 0,
                        captured = snap.capturedByBlack,
                        rotate180 = false
                    )

                    StatusCard(snap.status, snap.turn, settings)

                    MoveHistoryStrip(
                        moves = snap.moveHistory.map { it.notation },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 8.dp)
                    )

                    ActionButtonsRow(
                        canUndo = uiState.canUndo,
                        isGameOver = snap.status.isGameOver(),
                        onUndo = { viewModel.undoLastMove() },
                        onDraw = { viewModel.declareDraw() },
                        onResign = { viewModel.resignCurrentPlayer() },
                        onNewGame = { viewModel.newGame() }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    PlayerBanner(
                        name = settings.whitePlayerName,
                        color = PieceColor.WHITE,
                        isActiveTurn = snap.turn == PieceColor.WHITE && !snap.status.isGameOver(),
                        timeMillis = uiState.whiteTimeMillis,
                        showClock = settings.timeControlMinutes > 0,
                        captured = snap.capturedByWhite,
                        rotate180 = false
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                PlayerBanner(
                    name = settings.blackPlayerName,
                    color = PieceColor.BLACK,
                    isActiveTurn = snap.turn == PieceColor.BLACK && !snap.status.isGameOver(),
                    timeMillis = uiState.blackTimeMillis,
                    showClock = settings.timeControlMinutes > 0,
                    captured = snap.capturedByBlack,
                    rotate180 = settings.tabletopMode
                )

                StatusCard(snap.status, snap.turn, settings)

                ChessBoardView(
                    snapshot = snap,
                    selectedSquare = uiState.selectedSquare,
                    legalMoves = uiState.legalMoves,
                    tabletopMode = settings.tabletopMode,
                    showLegalHints = settings.showLegalHints,
                    showCoordinates = settings.showCoordinates,
                    onSquareClick = { viewModel.onSquareClicked(it) },
                    modifier = Modifier.fillMaxWidth()
                )

                PlayerBanner(
                    name = settings.whitePlayerName,
                    color = PieceColor.WHITE,
                    isActiveTurn = snap.turn == PieceColor.WHITE && !snap.status.isGameOver(),
                    timeMillis = uiState.whiteTimeMillis,
                    showClock = settings.timeControlMinutes > 0,
                    captured = snap.capturedByWhite,
                    rotate180 = false
                )

                ActionButtonsRow(
                    canUndo = uiState.canUndo,
                    isGameOver = snap.status.isGameOver(),
                    onUndo = { viewModel.undoLastMove() },
                    onDraw = { viewModel.declareDraw() },
                    onResign = { viewModel.resignCurrentPlayer() },
                    onNewGame = { viewModel.newGame() }
                )
            }
        }
    }

    if (uiState.pendingPromotionMove != null) {
        val promoColor = uiState.pendingPromotionMove.piece.color
        AlertDialog(
            onDismissRequest = { viewModel.cancelPromotion() },
            containerColor = CardSurface,
            title = { Text("Pilih Promosi Buah", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    listOf(PieceType.QUEEN, PieceType.ROOK, PieceType.BISHOP, PieceType.KNIGHT).forEach { type ->
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .border(1.dp, BorderGray, RoundedCornerShape(8.dp))
                                .background(DeepSurface, RoundedCornerShape(8.dp))
                                .clickable { viewModel.onPromotionSelected(type) }
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            ChessPieceVector(
                                piece = ChessPiece(type, promoColor),
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            },
            confirmButton = {}
        )
    }
}

@Composable
private fun PlayerBanner(
    name: String,
    color: PieceColor,
    isActiveTurn: Boolean,
    timeMillis: Long,
    showClock: Boolean,
    captured: List<ChessPiece>,
    rotate180: Boolean
) {
    val borderColor = if (isActiveTurn) PureWhite else BorderGray
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .rotate(if (rotate180) 180f else 0f),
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
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .background(
                                if (color == PieceColor.WHITE) PureWhite else PureBlack,
                                RoundedCornerShape(3.dp)
                            )
                            .border(1.dp, PureWhite, RoundedCornerShape(3.dp))
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = name,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                if (captured.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = "Dimakan: ${captured.joinToString(" ") { it.type.symbol.ifEmpty { "P" } }}",
                        color = MutedText,
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            if (showClock) {
                Box(
                    modifier = Modifier
                        .background(
                            if (isActiveTurn) PureWhite else DeepSurface,
                            RoundedCornerShape(6.dp)
                        )
                        .border(1.dp, BorderGray, RoundedCornerShape(6.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = formatClock(timeMillis),
                        color = if (isActiveTurn) PureBlack else PureWhite,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCard(status: GameStatus, turn: PieceColor, settings: AppSettings) {
    val text = when (status) {
        GameStatus.PLAYING -> {
            val activeName = if (turn == PieceColor.WHITE) settings.whitePlayerName else settings.blackPlayerName
            "Giliran: $activeName"
        }
        GameStatus.CHECK -> {
            val activeName = if (turn == PieceColor.WHITE) settings.whitePlayerName else settings.blackPlayerName
            "CHECK! Giliran $activeName"
        }
        GameStatus.CHECKMATE_WHITE_WINS -> "CHECKMATE! ${settings.whitePlayerName} Menang"
        GameStatus.CHECKMATE_BLACK_WINS -> "CHECKMATE! ${settings.blackPlayerName} Menang"
        GameStatus.TIMEOUT_WHITE_WINS -> "MASA TAMAT! ${settings.whitePlayerName} Menang"
        GameStatus.TIMEOUT_BLACK_WINS -> "MASA TAMAT! ${settings.blackPlayerName} Menang"
        GameStatus.RESIGN_WHITE_WINS -> "${settings.whitePlayerName} Menang (Lawan Menyerah)"
        GameStatus.RESIGN_BLACK_WINS -> "${settings.blackPlayerName} Menang (Lawan Menyerah)"
        GameStatus.STALEMATE -> "SERI (Stalemate)"
        GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "SERI (Buah Tidak Mencukupi)"
        GameStatus.DRAW_FIFTY_MOVE -> "SERI (50 Langkah)"
        GameStatus.DRAW_AGREEMENT -> "SERI (Persetujuan)"
    }

    Text(
        text = text,
        color = if (status == GameStatus.CHECK) Color(0xFFFF6E6E) else PureWhite,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        modifier = Modifier.padding(vertical = 4.dp)
    )
}

@Composable
private fun MoveHistoryStrip(moves: List<String>, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = DeepSurface),
        border = BorderStroke(1.dp, BorderGray)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text("Rekod Langkah", color = MutedText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            if (moves.isEmpty()) {
                Text("Belum ada langkah.", color = MutedText, fontSize = 12.sp)
            } else {
                val pairs = moves.chunked(2)
                LazyColumn {
                    items(pairs.indices.toList()) { idx ->
                        val pair = pairs[idx]
                        val wMove = pair.getOrNull(0) ?: ""
                        val bMove = pair.getOrNull(1) ?: ""
                        Text(
                            text = "${idx + 1}. $wMove   $bMove",
                            color = PureWhite,
                            fontFamily = FontFamily.Monospace,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionButtonsRow(
    canUndo: Boolean,
    isGameOver: Boolean,
    onUndo: () -> Unit,
    onDraw: () -> Unit,
    onResign: () -> Unit,
    onNewGame: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = onUndo,
            enabled = canUndo,
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, BorderGray),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Undo, contentDescription = "Undur", modifier = Modifier.size(18.dp))
        }
        OutlinedButton(
            onClick = onDraw,
            enabled = !isGameOver,
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, BorderGray),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Handshake, contentDescription = "Seri", modifier = Modifier.size(18.dp))
        }
        OutlinedButton(
            onClick = onResign,
            enabled = !isGameOver,
            modifier = Modifier.weight(1f),
            border = BorderStroke(1.dp, BorderGray),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
        ) {
            Icon(Icons.Default.Flag, contentDescription = "Menyerah", modifier = Modifier.size(18.dp))
        }
        Button(
            onClick = onNewGame,
            modifier = Modifier.weight(1.2f),
            colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
        ) {
            Icon(Icons.Default.Refresh, contentDescription = "Baru", modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun HistoryScreen(records: List<MatchRecord>, onClear: () -> Unit) {
    val df = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Sejarah Perlawanan", color = PureWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
            if (records.isNotEmpty()) {
                TextButton(onClick = onClear) {
                    Text("Padam Semua", color = MutedText)
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))

        if (records.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Tiada rekod perlawanan lagi.", color = MutedText)
            }
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(records, key = { it.id }) { rec ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        border = BorderStroke(1.dp, BorderGray)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "${rec.whiteName} vs ${rec.blackName}",
                                color = PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = rec.resultText, color = PureWhite, fontSize = 13.sp)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${rec.totalMoves} giliran/langkah  •  ${df.format(Date(rec.timestamp))}",
                                color = MutedText,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(settings: AppSettings, onSave: (AppSettings) -> Unit) {
    val context = LocalContext.current
    val updateState by UpdateManager.state.collectAsState()

    var whiteName by remember(settings.whitePlayerName) { mutableStateOf(settings.whitePlayerName) }
    var blackName by remember(settings.blackPlayerName) { mutableStateOf(settings.blackPlayerName) }
    var p3Name by remember(settings.player3Name) { mutableStateOf(settings.player3Name) }
    var p4Name by remember(settings.player4Name) { mutableStateOf(settings.player4Name) }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        UpdateManager.startCheckAndDownload(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Tetapan CaturMY", color = PureWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)

        // Nama Pemain (1-4)
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Nama Pemain", color = PureWhite, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = whiteName,
                    onValueChange = {
                        whiteName = it
                        onSave(settings.copy(whitePlayerName = it))
                    },
                    label = { Text("Pemain 1 (Putih / Merah)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = blackName,
                    onValueChange = {
                        blackName = it
                        onSave(settings.copy(blackPlayerName = it))
                    },
                    label = { Text("Pemain 2 (Hitam / Biru)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = p3Name,
                    onValueChange = {
                        p3Name = it
                        onSave(settings.copy(player3Name = it))
                    },
                    label = { Text("Pemain 3 (Dam Ular - Hijau)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = p4Name,
                    onValueChange = {
                        p4Name = it
                        onSave(settings.copy(player4Name = it))
                    },
                    label = { Text("Pemain 4 (Dam Ular - Kuning)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Masa Jam Catur
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Jam Catur (Minit)", color = PureWhite, fontWeight = FontWeight.Bold)
                val options = listOf(0, 3, 5, 10, 15, 30)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    options.forEach { mins ->
                        val selected = settings.timeControlMinutes == mins
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .background(
                                    if (selected) PureWhite else DeepSurface,
                                    RoundedCornerShape(6.dp)
                                )
                                .border(1.dp, BorderGray, RoundedCornerShape(6.dp))
                                .clickable { onSave(settings.copy(timeControlMinutes = mins)) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (mins == 0) "Off" else "${mins}m",
                                color = if (selected) PureBlack else PureWhite,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Kawalan Permainan
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Paparan & Audio", color = PureWhite, fontWeight = FontWeight.Bold)
                SettingToggleRow("Mod Meja 180° (Catur)", settings.tabletopMode) {
                    onSave(settings.copy(tabletopMode = it))
                }
                SettingToggleRow("Efek Bunyi", settings.soundEnabled) {
                    onSave(settings.copy(soundEnabled = it))
                }
                SettingToggleRow("Getaran Sentuhan", settings.vibrationEnabled) {
                    onSave(settings.copy(vibrationEnabled = it))
                }
                SettingToggleRow("Petunjuk Langkah Sah (Catur)", settings.showLegalHints) {
                    onSave(settings.copy(showLegalHints = it))
                }
                SettingToggleRow("Koordinat Papan (Catur)", settings.showCoordinates) {
                    onSave(settings.copy(showCoordinates = it))
                }
            }
        }

        // Kemas Kini Manual Latar Belakang
        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Kemas Kini Aplikasi", color = PureWhite, fontWeight = FontWeight.Bold)
                    Text("v${BuildConfig.VERSION_NAME}", color = MutedText, fontSize = 12.sp)
                }

                Text(updateState.statusMessage, color = MutedText, fontSize = 13.sp)

                if (updateState.isDownloading) {
                    LinearProgressIndicator(
                        progress = { updateState.progress / 100f },
                        modifier = Modifier.fillMaxWidth(),
                        color = PureWhite,
                        trackColor = BorderGray
                    )
                }

                if (!updateState.releaseNotes.isNullOrBlank()) {
                    HorizontalDivider(color = BorderGray)
                    Text(
                        text = updateState.releaseNotes ?: "",
                        color = PureWhite,
                        fontSize = 12.sp
                    )
                }

                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
                            !context.packageManager.canRequestPackageInstalls()
                        ) {
                            val intent = Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES).apply {
                                data = Uri.parse("package:${context.packageName}")
                                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            }
                            context.startActivity(intent)
                            return@Button
                        }

                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) != PackageManager.PERMISSION_GRANTED
                        ) {
                            notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            UpdateManager.startCheckAndDownload(context)
                        }
                    },
                    enabled = !updateState.isChecking && !updateState.isDownloading,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
                ) {
                    Icon(Icons.Default.SystemUpdate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (updateState.isDownloading) "Sedang Muat Turun..." else "Semak & Kemas Kini Manual",
                        fontWeight = FontWeight.Bold
                    )
                }

                if (!updateState.downloadedApkPath.isNullOrBlank()) {
                    OutlinedButton(
                        onClick = {
                            UpdateManager.launchInstaller(context, File(updateState.downloadedApkPath!!))
                        },
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, PureWhite),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PureWhite)
                    ) {
                        Text("Pasang APK Sekarang")
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = PureWhite, fontSize = 14.sp)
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

private fun formatClock(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return String.format(Locale.US, "%02d:%02d", min, sec)
}
