package com.muzrc.caturmy.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Handshake
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.SportsMma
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.muzrc.caturmy.BuildConfig
import com.muzrc.caturmy.bot.BotDifficulty
import com.muzrc.caturmy.chess.ChessPiece
import com.muzrc.caturmy.chess.ChessScreenPhase
import com.muzrc.caturmy.chess.GameStatus
import com.muzrc.caturmy.chess.PieceColor
import com.muzrc.caturmy.chess.PieceType
import com.muzrc.caturmy.dam.DamGameScreen
import com.muzrc.caturmy.dam.DamProfileLobbyScreen
import com.muzrc.caturmy.dam.DamProfileSelectScreen
import com.muzrc.caturmy.dam.DamScreenPhase
import com.muzrc.caturmy.dam.DamUiState
import com.muzrc.caturmy.dam.DamViewModel
import com.muzrc.caturmy.data.AppPreferences
import com.muzrc.caturmy.data.AppSettings
import com.muzrc.caturmy.data.GameTypes
import com.muzrc.caturmy.data.MatchRecord
import com.muzrc.caturmy.fighting.StickmanGameScreen
import com.muzrc.caturmy.fighting.StickmanViewModel
import com.muzrc.caturmy.mario.MarioGameScreen
import com.muzrc.caturmy.mario.MarioViewModel
import com.muzrc.caturmy.math.MathGameScreen
import com.muzrc.caturmy.math.MathViewModel
import com.muzrc.caturmy.snakes.SnakesGameScreen
import com.muzrc.caturmy.snakes.SnakesProfileLobbyScreen
import com.muzrc.caturmy.snakes.SnakesProfileSelectScreen
import com.muzrc.caturmy.snakes.SnakesScreenPhase
import com.muzrc.caturmy.snakes.SnakesUiState
import com.muzrc.caturmy.snakes.SnakesViewModel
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
import com.muzrc.caturmy.updater.UpdateManager
import com.muzrc.caturmy.wordsearch.WordSearchGameScreen
import com.muzrc.caturmy.wordsearch.WordSearchViewModel
import com.muzrc.caturmy.wordsearch.WordSearchProfileLobbyScreen
import com.muzrc.caturmy.wordsearch.WordSearchProfileSelectScreen
import com.muzrc.caturmy.wordsearch.WordSearchScreenPhase
import com.muzrc.caturmy.wordsearch.WordSearchUiState
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class ActiveGame {
    CHESS,
    DAM,
    SNAKES,
    WORD_SEARCH,
    STICKMAN,
    MARIO,
    MATH
}

@Composable
fun CaturMyApp(
    viewModel: ChessViewModel = viewModel(),
    damViewModel: DamViewModel = viewModel(),
    snakesViewModel: SnakesViewModel = viewModel(),
    wordSearchViewModel: WordSearchViewModel = viewModel(),
    stickmanViewModel: StickmanViewModel = viewModel(),
    marioViewModel: MarioViewModel = viewModel(),
    mathViewModel: MathViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val damState by damViewModel.uiState.collectAsState()
    val snakesState by snakesViewModel.uiState.collectAsState()
    val wordState by wordSearchViewModel.uiState.collectAsState()
    val stickmanState by stickmanViewModel.uiState.collectAsState()
    val marioState by marioViewModel.uiState.collectAsState()
    val mathState by mathViewModel.uiState.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeGame by remember { mutableStateOf(ActiveGame.CHESS) }
    var historyList by remember { mutableStateOf(uiState.matchHistory) }

    LaunchedEffect(
        selectedTab,
        uiState.matchHistory,
        damState.snapshot.status,
        snakesState.winnerIndex,
        wordState.isCompleted,
        stickmanState.isMatchOver,
        marioState.isGameOver,
        marioState.isAllCleared,
        mathState.phase
    ) {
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
                    icon = { Icon(Icons.Default.Apps, contentDescription = "Permainan") },
                    label = { Text("Permainan", fontSize = 11.sp) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Main") },
                    label = { Text("Main", fontSize = 11.sp) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.History, contentDescription = "Sejarah") },
                    label = { Text("Sejarah", fontSize = 11.sp) },
                    colors = navColors
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.Settings, contentDescription = "Tetapan") },
                    label = { Text("Tetapan", fontSize = 11.sp) },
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
                0 -> GamesLobbyScreen(
                    activeGame = activeGame,
                    onSelectGame = { chosen ->
                        activeGame = chosen
                        when (chosen) {
                            ActiveGame.CHESS -> viewModel.openProfileSelector()
                            ActiveGame.DAM -> damViewModel.openProfileSelector()
                            ActiveGame.SNAKES -> snakesViewModel.openProfileSelector()
                            ActiveGame.WORD_SEARCH -> wordSearchViewModel.openProfileSelector()
                            else -> Unit
                        }
                        selectedTab = 1
                    }
                )
                1 -> when (activeGame) {
                    ActiveGame.CHESS -> ChessModuleHost(uiState = uiState, viewModel = viewModel)
                    ActiveGame.DAM -> DamModuleHost(uiState = damState, viewModel = damViewModel)
                    ActiveGame.SNAKES -> SnakesModuleHost(uiState = snakesState, viewModel = snakesViewModel)
                    ActiveGame.WORD_SEARCH -> WordSearchModuleHost(
                        uiState = wordState,
                        viewModel = wordSearchViewModel
                    )
                    ActiveGame.STICKMAN -> StickmanGameScreen(
                        uiState = stickmanState,
                        viewModel = stickmanViewModel
                    )
                    ActiveGame.MARIO -> MarioGameScreen(
                        uiState = marioState,
                        viewModel = marioViewModel
                    )
                    ActiveGame.MATH -> MathGameScreen(
                        uiState = mathState,
                        viewModel = mathViewModel
                    )
                }
                2 -> HistoryScreen(
                    records = historyList,
                    onClearGame = { gameType ->
                        viewModel.clearHistoryForGame(gameType)
                        historyList = AppPreferences(context).loadHistory()
                    }
                )
                3 -> SettingsScreen(
                    settings = uiState.settings,
                    onSave = { newSettings ->
                        viewModel.updateSettings(newSettings)
                    }
                )
            }
        }
    }
}

@Composable
private fun ChessModuleHost(uiState: ChessUiState, viewModel: ChessViewModel) {
    when (uiState.screenPhase) {
        ChessScreenPhase.SELECT_PROFILE -> ChessProfileSelectScreen(
            uiState = uiState,
            onSelectProfile = { viewModel.selectProfile(it) },
            onCreateProfile = { name, avatarId -> viewModel.createProfile(name, avatarId, openLobbyImmediately = true) },
            onUpdateProfile = { id, name, avatarId -> viewModel.updateProfile(id, name, avatarId) },
            onDeleteProfile = { viewModel.deleteProfile(it) }
        )
        ChessScreenPhase.PROFILE_LOBBY -> ChessProfileLobbyScreen(
            uiState = uiState,
            onBackToProfiles = { viewModel.openProfileSelector() },
            onUpdateProfile = { id, name, avatarId -> viewModel.updateProfile(id, name, avatarId) },
            onUpdateSettings = { viewModel.updateSettings(it) },
            onStartNewGame = { viewModel.startFreshMatchFromLobby() },
            onResumeGame = { viewModel.resumeMatchFromLobby() },
            onClaimAchievement = { viewModel.claimAchievement(it) }
        )
        ChessScreenPhase.PLAYING -> GameScreen(
            uiState = uiState,
            viewModel = viewModel
        )
    }
}

@Composable
private fun DamModuleHost(uiState: DamUiState, viewModel: DamViewModel) {
    when (uiState.screenPhase) {
        DamScreenPhase.SELECT_PROFILE -> DamProfileSelectScreen(
            uiState = uiState,
            onSelectProfile = { viewModel.selectProfile(it) },
            onCreateProfile = { name, avatarId -> viewModel.createProfile(name, avatarId, openLobbyImmediately = true) },
            onUpdateProfile = { id, name, avatarId -> viewModel.updateProfile(id, name, avatarId) },
            onDeleteProfile = { viewModel.deleteProfile(it) }
        )
        DamScreenPhase.PROFILE_LOBBY -> DamProfileLobbyScreen(
            uiState = uiState,
            onBackToProfiles = { viewModel.openProfileSelector() },
            onUpdateProfile = { id, name, avatarId -> viewModel.updateProfile(id, name, avatarId) },
            onUpdateDamOptions = { size, flying, tabletop, hints, bot, diff ->
                viewModel.updateDamOptions(size, flying, tabletop, hints, bot, diff)
            },
            onSaveBlackName = { black -> viewModel.savePlayerNames(uiState.activeProfile.name, black) },
            onStartNewGame = { viewModel.startFreshMatchFromLobby() },
            onResumeGame = { viewModel.resumeMatchFromLobby() },
            onClaimAchievement = { viewModel.claimAchievement(it) }
        )
        DamScreenPhase.PLAYING -> DamGameScreen(
            uiState = uiState,
            viewModel = viewModel
        )
    }
}

@Composable
private fun SnakesModuleHost(uiState: SnakesUiState, viewModel: SnakesViewModel) {
    when (uiState.screenPhase) {
        SnakesScreenPhase.SELECT_PROFILE -> SnakesProfileSelectScreen(
            uiState = uiState,
            onSelectProfile = { viewModel.selectProfile(it) },
            onCreateProfile = { name, avatarId -> viewModel.createProfile(name, avatarId, openLobbyImmediately = true) },
            onUpdateProfile = { id, name, avatarId -> viewModel.updateProfile(id, name, avatarId) },
            onDeleteProfile = { viewModel.deleteProfile(it) }
        )
        SnakesScreenPhase.PROFILE_LOBBY -> SnakesProfileLobbyScreen(
            uiState = uiState,
            storedNames = viewModel.getStoredNames(),
            onBackToProfiles = { viewModel.openProfileSelector() },
            onUpdateProfile = { id, name, avatarId -> viewModel.updateProfile(id, name, avatarId) },
            onChangePlayerCount = { viewModel.updateLobbyPlayerCount(it) },
            onToggleQuickBot = { viewModel.toggleQuickBotMode() },
            onSaveNamesAndBots = { p1, p2, p3, p4, mask ->
                viewModel.saveNamesAndBots(p1, p2, p3, p4, mask)
            },
            onStartNewGame = { viewModel.startFreshMatchFromLobby() },
            onResumeGame = { viewModel.resumeMatchFromLobby() },
            onClaimAchievement = { viewModel.claimAchievement(it) }
        )
        SnakesScreenPhase.PLAYING -> SnakesGameScreen(
            uiState = uiState,
            storedNames = viewModel.getStoredNames(),
            onBackToLobby = { viewModel.openProfileLobby() },
            onRollDice = { viewModel.rollDiceFromUser() },
            onChangePlayerCount = { viewModel.startNewGame(it) },
            onToggleQuickBot = { viewModel.toggleQuickBotMode() },
            onSaveNamesAndBots = { p1, p2, p3, p4, mask ->
                viewModel.saveNamesAndBots(p1, p2, p3, p4, mask)
            },
            onNewGame = { viewModel.startNewGame() }
        )
    }
}

@Composable
private fun GamesLobbyScreen(
    activeGame: ActiveGame,
    onSelectGame: (ActiveGame) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("RetroMY", color = PureWhite, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold)
        Text(
            text = "Pilih permainan offline (Pass & Play atau Lawan Bot).",
            color = MutedText,
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(4.dp))

        GameLobbyCard(
            title = "Catur Klasik",
            subtitle = "Profil, Pingat & Pencapaian • Papan Hitam/Putih Glossy • 2P & Bot",
            badge = "2P / Bot",
            icon = Icons.Default.GridView,
            accentColor = PureWhite,
            isActive = activeGame == ActiveGame.CHESS,
            onClick = { onSelectGame(ActiveGame.CHESS) }
        )

        GameLobbyCard(
            title = "Dam Merah & Hitam",
            subtitle = "Profil, Pingat & Pencapaian • Papan Merah/Hitam Glossy • 8x8 / 10x10 / 12x12",
            badge = "2P / Bot",
            icon = Icons.Default.RadioButtonChecked,
            accentColor = Color(0xFFD92626),
            isActive = activeGame == ActiveGame.DAM,
            onClick = { onSelectGame(ActiveGame.DAM) }
        )

        GameLobbyCard(
            title = "Dam Ular Berwarna",
            subtitle = "Profil, Pingat & Pencapaian • Papan 10x10 Glossy 3D • 2-4P & Bot",
            badge = "2-4P / Bot",
            icon = Icons.Default.Casino,
            accentColor = Color(0xFF43A047),
            isActive = activeGame == ActiveGame.SNAKES,
            onClick = { onSelectGame(ActiveGame.SNAKES) }
        )

        GameLobbyCard(
            title = "Cari Kata / Word Search",
            subtitle = "Profil, Pingat & Pencapaian • Solo, 2P & Bot • Dwibahasa BM/EN",
            badge = "1-2P / Bot",
            icon = Icons.Default.Search,
            accentColor = PureWhite,
            isActive = activeGame == ActiveGame.WORD_SEARCH,
            onClick = { onSelectGame(ActiveGame.WORD_SEARCH) }
        )

        GameLobbyCard(
            title = "Laga Lidi / Stickman Fight",
            subtitle = "1P Vs Bot • Joystick 4 Arah • 3 Arena Berwarna & Kuasa Khas ⚡",
            badge = "1P / Bot",
            icon = Icons.Default.SportsMma,
            accentColor = Color(0xFF00E5FF),
            isActive = activeGame == ActiveGame.STICKMAN,
            onClick = { onSelectGame(ActiveGame.STICKMAN) }
        )

        GameLobbyCard(
            title = "Super Mario HD",
            subtitle = "Menu Utama, Select Level, Save Game • 3 World Berwarna & Kuasa Api",
            badge = "1P HD",
            icon = Icons.Default.SportsEsports,
            accentColor = Color(0xFFE52521),
            isActive = activeGame == ActiveGame.MARIO,
            onClick = { onSelectGame(ActiveGame.MARIO) }
        )

        GameLobbyCard(
            title = "Cabaran Matematik",
            subtitle = "Lumba 60s & Santai • 4 Jawapan Ceria • 16 Piala, Rank Gelaran & Profil",
            badge = "1P / Kuiz",
            icon = Icons.Default.Calculate,
            accentColor = Color(0xFFFFCA28),
            isActive = activeGame == ActiveGame.MATH,
            onClick = { onSelectGame(ActiveGame.MATH) }
        )
    }
}

@Composable
private fun GameLobbyCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accentColor: Color,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(if (isActive) 2.dp else 1.dp, if (isActive) PureWhite else BorderGray),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .background(DeepSurface, RoundedCornerShape(12.dp))
                    .border(1.dp, accentColor, RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(28.dp))
            }

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        color = PureWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Box(
                        modifier = Modifier
                            .background(DeepSurface, RoundedCornerShape(6.dp))
                            .border(1.dp, BorderGray, RoundedCornerShape(6.dp))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = badge,
                            color = PureWhite,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = subtitle, color = MutedText, fontSize = 12.sp)
            }

            Icon(Icons.Default.PlayArrow, contentDescription = "Main", tint = PureWhite)
        }
    }
}

@Composable
private fun GameScreen(uiState: ChessUiState, viewModel: ChessViewModel) {
    val snap = uiState.snapshot
    val settings = uiState.settings
    val activeProfile = uiState.activeProfile
    var showChessNamesDialog by remember { mutableStateOf(false) }
    var showChessSettingsDialog by remember { mutableStateOf(false) }

    val botDiff = BotDifficulty.fromCode(settings.chessBotLevel)
    val blackDisplayName = if (settings.chessVsBot) "Bot (${botDiff.labelBm})" else settings.chessBlackName

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF14161B), PureBlack, Color(0xFF06070A))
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
                    ChessBoardView(
                        snapshot = snap,
                        selectedSquare = uiState.selectedSquare,
                        legalMoves = uiState.legalMoves,
                        tabletopMode = settings.tabletopMode && !settings.chessVsBot,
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
                        name = blackDisplayName,
                        color = PieceColor.BLACK,
                        isBot = settings.chessVsBot,
                        isActiveTurn = snap.turn == PieceColor.BLACK && !snap.status.isGameOver(),
                        timeMillis = uiState.blackTimeMillis,
                        showClock = settings.timeControlMinutes > 0,
                        captured = snap.capturedByBlack,
                        rotate180 = false,
                        avatarId = null,
                        onEditName = { if (settings.chessVsBot) showChessSettingsDialog = true else showChessNamesDialog = true }
                    )

                    StatusAndLobbyBar(
                        status = snap.status,
                        turn = snap.turn,
                        settings = settings,
                        isBotThinking = uiState.isBotThinking,
                        newlyUnlockedCount = uiState.newlyUnlockedCount,
                        onBackToLobby = { viewModel.openProfileLobby() }
                    )

                    MoveHistoryStrip(
                        moves = snap.moveHistory.map { it.notation },
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 8.dp)
                    )

                    ActionButtonsRow(
                        canUndo = uiState.canUndo && !uiState.isBotThinking,
                        isGameOver = snap.status.isGameOver(),
                        onUndo = { viewModel.undoLastMove() },
                        onDraw = { viewModel.declareDraw() },
                        onResign = { viewModel.resignCurrentPlayer() },
                        onSettings = { showChessSettingsDialog = true },
                        onNewGame = { viewModel.newGame() }
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    PlayerBanner(
                        name = settings.chessWhiteName,
                        color = PieceColor.WHITE,
                        isBot = false,
                        isActiveTurn = snap.turn == PieceColor.WHITE && !snap.status.isGameOver(),
                        timeMillis = uiState.whiteTimeMillis,
                        showClock = settings.timeControlMinutes > 0,
                        captured = snap.capturedByWhite,
                        rotate180 = false,
                        avatarId = activeProfile.avatarId,
                        onEditName = { showChessNamesDialog = true }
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
                    name = blackDisplayName,
                    color = PieceColor.BLACK,
                    isBot = settings.chessVsBot,
                    isActiveTurn = snap.turn == PieceColor.BLACK && !snap.status.isGameOver(),
                    timeMillis = uiState.blackTimeMillis,
                    showClock = settings.timeControlMinutes > 0,
                    captured = snap.capturedByBlack,
                    rotate180 = settings.tabletopMode && !settings.chessVsBot,
                    avatarId = null,
                    onEditName = { if (settings.chessVsBot) showChessSettingsDialog = true else showChessNamesDialog = true }
                )

                StatusAndLobbyBar(
                    status = snap.status,
                    turn = snap.turn,
                    settings = settings,
                    isBotThinking = uiState.isBotThinking,
                    newlyUnlockedCount = uiState.newlyUnlockedCount,
                    onBackToLobby = { viewModel.openProfileLobby() }
                )

                ChessBoardView(
                    snapshot = snap,
                    selectedSquare = uiState.selectedSquare,
                    legalMoves = uiState.legalMoves,
                    tabletopMode = settings.tabletopMode && !settings.chessVsBot,
                    showLegalHints = settings.showLegalHints,
                    showCoordinates = settings.showCoordinates,
                    onSquareClick = { viewModel.onSquareClicked(it) },
                    modifier = Modifier.fillMaxWidth()
                )

                PlayerBanner(
                    name = settings.chessWhiteName,
                    color = PieceColor.WHITE,
                    isBot = false,
                    isActiveTurn = snap.turn == PieceColor.WHITE && !snap.status.isGameOver(),
                    timeMillis = uiState.whiteTimeMillis,
                    showClock = settings.timeControlMinutes > 0,
                    captured = snap.capturedByWhite,
                    rotate180 = false,
                    avatarId = activeProfile.avatarId,
                    onEditName = { showChessNamesDialog = true }
                )

                ActionButtonsRow(
                    canUndo = uiState.canUndo && !uiState.isBotThinking,
                    isGameOver = snap.status.isGameOver(),
                    onUndo = { viewModel.undoLastMove() },
                    onDraw = { viewModel.declareDraw() },
                    onResign = { viewModel.resignCurrentPlayer() },
                    onSettings = { showChessSettingsDialog = true },
                    onNewGame = { viewModel.newGame() }
                )
            }
        }
    }

    if (showChessNamesDialog) {
        ChessNamesDialog(
            whiteName = settings.chessWhiteName,
            blackName = settings.chessBlackName,
            onDismiss = { showChessNamesDialog = false },
            onSave = { w, b ->
                viewModel.saveChessPlayerNames(w, b)
                showChessNamesDialog = false
            }
        )
    }

    if (showChessSettingsDialog) {
        ChessSettingsDialog(
            settings = settings,
            onDismiss = { showChessSettingsDialog = false },
            onUpdate = { viewModel.updateSettings(it) }
        )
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
                                .size(58.dp)
                                .border(1.dp, GlossySilverBorder, RoundedCornerShape(10.dp))
                                .background(DeepSurface, RoundedCornerShape(10.dp))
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
private fun StatusAndLobbyBar(
    status: GameStatus,
    turn: PieceColor,
    settings: AppSettings,
    isBotThinking: Boolean,
    newlyUnlockedCount: Int,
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
                .background(Color(0xFF1A1E26))
                .border(
                    1.dp,
                    if (newlyUnlockedCount > 0) GlossyGold else GlossySilverBorder,
                    RoundedCornerShape(8.dp)
                )
                .clickable { onBackToLobby() }
                .padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Lobi Profil", tint = PureWhite, modifier = Modifier.size(14.dp))
            Text("Profil", color = PureWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            if (newlyUnlockedCount > 0) {
                Icon(Icons.Default.EmojiEvents, contentDescription = "Pencapaian Baru", tint = GlossyGold, modifier = Modifier.size(13.dp))
            }
        }

        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center
        ) {
            StatusCard(status, turn, settings, isBotThinking)
        }
    }
}

@Composable
private fun ChessSettingsDialog(
    settings: AppSettings,
    onDismiss: () -> Unit,
    onUpdate: (AppSettings) -> Unit
) {
    val currentDiff = BotDifficulty.fromCode(settings.chessBotLevel)
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Tetapan Catur", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.SmartToy, contentDescription = null, tint = Color(0xFFFFD54F), modifier = Modifier.size(18.dp))
                        Text("Lawan Bot (Offline)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                    Switch(
                        checked = settings.chessVsBot,
                        onCheckedChange = { onUpdate(settings.copy(chessVsBot = it)) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = PureBlack,
                            checkedTrackColor = PureWhite,
                            uncheckedThumbColor = MutedText,
                            uncheckedTrackColor = DeepSurface
                        )
                    )
                }

                if (settings.chessVsBot) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        BotDifficulty.entries.forEach { diff ->
                            val selected = currentDiff == diff
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (selected) PureWhite else DeepSurface, RoundedCornerShape(6.dp))
                                    .border(1.dp, BorderGray, RoundedCornerShape(6.dp))
                                    .clickable { onUpdate(settings.copy(chessBotLevel = diff.code)) }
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

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Jam Catur (Minit)", color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    val options = listOf(0, 3, 5, 10, 15, 30)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                                    .clickable { onUpdate(settings.copy(timeControlMinutes = mins)) }
                                    .padding(vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (mins == 0) "Off" else "${mins}m",
                                    color = if (selected) PureBlack else PureWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = BorderGray)

                SettingToggleRow("Mod Meja 180°", settings.tabletopMode) {
                    onUpdate(settings.copy(tabletopMode = it))
                }
                SettingToggleRow("Petunjuk Langkah Sah", settings.showLegalHints) {
                    onUpdate(settings.copy(showLegalHints = it))
                }
                SettingToggleRow("Koordinat Papan", settings.showCoordinates) {
                    onUpdate(settings.copy(showCoordinates = it))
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
private fun ChessNamesDialog(
    whiteName: String,
    blackName: String,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var white by remember { mutableStateOf(whiteName) }
    var black by remember { mutableStateOf(blackName) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CardSurface,
        title = { Text("Nama Pemain (Catur)", color = PureWhite, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = white,
                    onValueChange = { white = it },
                    label = { Text("Pemain Putih") },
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
                onClick = { onSave(white, black) },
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
private fun PlayerBanner(
    name: String,
    color: PieceColor,
    isBot: Boolean,
    isActiveTurn: Boolean,
    timeMillis: Long,
    showClock: Boolean,
    captured: List<ChessPiece>,
    rotate180: Boolean,
    avatarId: Int?,
    onEditName: () -> Unit
) {
    val borderColor = if (isActiveTurn) PureWhite else GlossySilverBorder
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
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                if (avatarId != null) {
                    ChessAvatarBadge(avatarId = avatarId, size = 34.dp, highlighted = isActiveTurn)
                } else {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                if (color == PieceColor.WHITE) PureWhite else Color(0xFF15181E),
                                RoundedCornerShape(8.dp)
                            )
                            .border(1.dp, PureWhite, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isBot) {
                            Icon(
                                Icons.Default.SmartToy,
                                contentDescription = "Bot",
                                tint = GlossyGold,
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
                    if (captured.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Dimakan: ${captured.joinToString(" ") { it.type.symbol.ifEmpty { "P" } }}",
                            color = MutedText,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (showClock) {
                Box(
                    modifier = Modifier
                        .background(
                            if (isActiveTurn) PureWhite else DeepSurface,
                            RoundedCornerShape(7.dp)
                        )
                        .border(1.dp, if (isActiveTurn) PureWhite else BorderGray, RoundedCornerShape(7.dp))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = formatClock(timeMillis),
                        color = if (isActiveTurn) PureBlack else PureWhite,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun StatusCard(status: GameStatus, turn: PieceColor, settings: AppSettings, isBotThinking: Boolean) {
    val blackLabel = if (settings.chessVsBot) "Bot (${BotDifficulty.fromCode(settings.chessBotLevel).labelBm})" else settings.chessBlackName
    val text = when {
        isBotThinking -> "Bot sedang fikir langkah..."
        status == GameStatus.PLAYING -> {
            val activeName = if (turn == PieceColor.WHITE) settings.chessWhiteName else blackLabel
            "Giliran: $activeName"
        }
        status == GameStatus.CHECK -> {
            val activeName = if (turn == PieceColor.WHITE) settings.chessWhiteName else blackLabel
            "CHECK! Giliran $activeName"
        }
        status == GameStatus.CHECKMATE_WHITE_WINS -> "CHECKMATE! ${settings.chessWhiteName} Menang"
        status == GameStatus.CHECKMATE_BLACK_WINS -> "CHECKMATE! $blackLabel Menang"
        status == GameStatus.TIMEOUT_WHITE_WINS -> "MASA TAMAT! ${settings.chessWhiteName} Menang"
        status == GameStatus.TIMEOUT_BLACK_WINS -> "MASA TAMAT! $blackLabel Menang"
        status == GameStatus.RESIGN_WHITE_WINS -> "${settings.chessWhiteName} Menang (Lawan Menyerah)"
        status == GameStatus.RESIGN_BLACK_WINS -> "$blackLabel Menang (Lawan Menyerah)"
        status == GameStatus.STALEMATE -> "SERI (Stalemate)"
        status == GameStatus.DRAW_INSUFFICIENT_MATERIAL -> "SERI (Buah Tidak Mencukupi)"
        status == GameStatus.DRAW_FIFTY_MOVE -> "SERI (50 Langkah)"
        else -> "SERI (Persetujuan)"
    }

    Text(
        text = text,
        color = when {
            status == GameStatus.CHECK -> Color(0xFFFF6E6E)
            isBotThinking -> Color(0xFFFFD54F)
            else -> PureWhite
        },
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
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
            Icon(Icons.Default.Settings, contentDescription = "Tetapan Catur", modifier = Modifier.size(18.dp))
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
private fun HistoryScreen(
    records: List<MatchRecord>,
    onClearGame: (String) -> Unit
) {
    val df = remember { SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()) }

    val chessRecords = remember(records) { records.filter { it.gameType == GameTypes.CHESS } }
    val damRecords = remember(records) { records.filter { it.gameType == GameTypes.DAM } }
    val snakesRecords = remember(records) { records.filter { it.gameType == GameTypes.SNAKES } }
    val wordRecords = remember(records) { records.filter { it.gameType == GameTypes.WORD_SEARCH } }
    val stickmanRecords = remember(records) { records.filter { it.gameType == GameTypes.STICKMAN } }
    val marioRecords = remember(records) { records.filter { it.gameType == GameTypes.MARIO } }
    val mathRecords = remember(records) { records.filter { it.gameType == GameTypes.MATH } }

    var expandChess by remember { mutableStateOf(false) }
    var expandDam by remember { mutableStateOf(false) }
    var expandSnakes by remember { mutableStateOf(false) }
    var expandWord by remember { mutableStateOf(false) }
    var expandStickman by remember { mutableStateOf(false) }
    var expandMario by remember { mutableStateOf(false) }
    var expandMath by remember { mutableStateOf(false) }

    var confirmDeleteTarget by remember { mutableStateOf<Pair<String, String>?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PureBlack)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Sejarah Perlawanan", color = PureWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(
            text = "Tekan setiap kategori permainan untuk buka atau padam rekod.",
            color = MutedText,
            fontSize = 12.sp
        )

        HistoryAccordionSection(
            title = "Catur Klasik",
            icon = Icons.Default.GridView,
            accentColor = PureWhite,
            records = chessRecords,
            expanded = expandChess,
            dateFormat = df,
            unitLabel = "langkah",
            onToggle = { expandChess = !expandChess },
            onRequestDelete = { confirmDeleteTarget = GameTypes.CHESS to "Catur Klasik" }
        )

        HistoryAccordionSection(
            title = "Dam Merah & Hitam",
            icon = Icons.Default.RadioButtonChecked,
            accentColor = Color(0xFFD92626),
            records = damRecords,
            expanded = expandDam,
            dateFormat = df,
            unitLabel = "langkah",
            onToggle = { expandDam = !expandDam },
            onRequestDelete = { confirmDeleteTarget = GameTypes.DAM to "Dam Merah & Hitam" }
        )

        HistoryAccordionSection(
            title = "Dam Ular Berwarna",
            icon = Icons.Default.Casino,
            accentColor = Color(0xFF43A047),
            records = snakesRecords,
            expanded = expandSnakes,
            dateFormat = df,
            unitLabel = "giliran",
            onToggle = { expandSnakes = !expandSnakes },
            onRequestDelete = { confirmDeleteTarget = GameTypes.SNAKES to "Dam Ular" }
        )

        HistoryAccordionSection(
            title = "Cari Kata / Word Search",
            icon = Icons.Default.Search,
            accentColor = PureWhite,
            records = wordRecords,
            expanded = expandWord,
            dateFormat = df,
            unitLabel = "kata",
            onToggle = { expandWord = !expandWord },
            onRequestDelete = { confirmDeleteTarget = GameTypes.WORD_SEARCH to "Cari Kata" }
        )

        HistoryAccordionSection(
            title = "Laga Lidi / Stickman Fight",
            icon = Icons.Default.SportsMma,
            accentColor = Color(0xFF00E5FF),
            records = stickmanRecords,
            expanded = expandStickman,
            dateFormat = df,
            unitLabel = "pukulan",
            onToggle = { expandStickman = !expandStickman },
            onRequestDelete = { confirmDeleteTarget = GameTypes.STICKMAN to "Laga Lidi" }
        )

        HistoryAccordionSection(
            title = "Super Mario HD",
            icon = Icons.Default.SportsEsports,
            accentColor = Color(0xFFE52521),
            records = marioRecords,
            expanded = expandMario,
            dateFormat = df,
            unitLabel = "skor",
            onToggle = { expandMario = !expandMario },
            onRequestDelete = { confirmDeleteTarget = GameTypes.MARIO to "Super Mario" }
        )

        HistoryAccordionSection(
            title = "Cabaran Matematik",
            icon = Icons.Default.Calculate,
            accentColor = Color(0xFFFFCA28),
            records = mathRecords,
            expanded = expandMath,
            dateFormat = df,
            unitLabel = "betul",
            onToggle = { expandMath = !expandMath },
            onRequestDelete = { confirmDeleteTarget = GameTypes.MATH to "Cabaran Matematik" }
        )
    }

    confirmDeleteTarget?.let { (type, title) ->
        AlertDialog(
            onDismissRequest = { confirmDeleteTarget = null },
            containerColor = CardSurface,
            title = { Text("Padam Sejarah $title?", color = PureWhite, fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    text = "Semua rekod perlawanan untuk $title akan dipadam. Rekod permainan lain tidak akan terjejas.",
                    color = MutedText,
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearGame(type)
                        confirmDeleteTarget = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PureWhite, contentColor = PureBlack)
                ) {
                    Text("Padam", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteTarget = null }) {
                    Text("Batal", color = MutedText)
                }
            }
        )
    }
}

@Composable
private fun HistoryAccordionSection(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    records: List<MatchRecord>,
    expanded: Boolean,
    dateFormat: SimpleDateFormat,
    unitLabel: String,
    onToggle: () -> Unit,
    onRequestDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = BorderStroke(1.dp, if (expanded) PureWhite else BorderGray),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .background(DeepSurface, RoundedCornerShape(8.dp))
                            .border(1.dp, accentColor, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = title, tint = accentColor, modifier = Modifier.size(18.dp))
                    }
                    Column {
                        Text(text = title, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(text = "${records.size} rekod", color = MutedText, fontSize = 11.sp)
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Tutup" else "Buka",
                    tint = PureWhite
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(DeepSurface)
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (records.isEmpty()) {
                        Text(
                            text = "Belum ada rekod untuk $title.",
                            color = MutedText,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            OutlinedButton(
                                onClick = onRequestDelete,
                                border = BorderStroke(1.dp, BorderGray),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MutedText)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = "Padam", modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Padam Rekod", fontSize = 11.sp)
                            }
                        }

                        records.forEach { rec ->
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = CardSurface),
                                border = BorderStroke(1.dp, BorderGray),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    val header = if (rec.gameType == GameTypes.CHESS || rec.gameType == GameTypes.DAM || rec.gameType == GameTypes.STICKMAN) {
                                        "${rec.whiteName} vs ${rec.blackName}"
                                    } else {
                                        "${rec.whiteName} • ${rec.blackName}"
                                    }
                                    Text(text = header, color = PureWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(text = rec.resultText, color = PureWhite, fontSize = 12.sp)
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${rec.totalMoves} $unitLabel  •  ${dateFormat.format(Date(rec.timestamp))}",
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
    }
}

@Composable
private fun SettingsScreen(settings: AppSettings, onSave: (AppSettings) -> Unit) {
    val context = LocalContext.current
    val updateState by UpdateManager.state.collectAsState()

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
        Text("Tetapan", color = PureWhite, fontSize = 20.sp, fontWeight = FontWeight.Bold)

        Card(
            colors = CardDefaults.cardColors(containerColor = CardSurface),
            border = BorderStroke(1.dp, BorderGray)
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Audio & Getaran", color = PureWhite, fontWeight = FontWeight.Bold)
                SettingToggleRow("Efek Bunyi", settings.soundEnabled) {
                    onSave(settings.copy(soundEnabled = it))
                }
                SettingToggleRow("Getaran Sentuhan", settings.vibrationEnabled) {
                    onSave(settings.copy(vibrationEnabled = it))
                }
            }
        }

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
                    Text(text = updateState.releaseNotes ?: "", color = PureWhite, fontSize = 12.sp)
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

@Composable
private fun WordSearchModuleHost(uiState: WordSearchUiState, viewModel: WordSearchViewModel) {
    when (uiState.screenPhase) {
        WordSearchScreenPhase.SELECT_PROFILE -> WordSearchProfileSelectScreen(
            uiState = uiState,
            onSelectProfile = { viewModel.selectProfile(it) },
            onCreateProfile = { name, avatarId -> viewModel.createProfile(name, avatarId, openLobbyImmediately = true) },
            onUpdateProfile = { id, name, avatarId -> viewModel.updateProfile(id, name, avatarId) },
            onDeleteProfile = { viewModel.deleteProfile(it) }
        )
        WordSearchScreenPhase.PROFILE_LOBBY -> WordSearchProfileLobbyScreen(
            uiState = uiState,
            onBackToProfiles = { viewModel.openProfileSelector() },
            onUpdateProfile = { id, name, avatarId -> viewModel.updateProfile(id, name, avatarId) },
            onLanguage = { viewModel.setLanguage(it) },
            onMode = { viewModel.setMode(it) },
            onCycleBotDifficulty = { viewModel.cycleBotDifficulty() },
            onDifficulty = { viewModel.setDifficulty(it) },
            onCategory = { viewModel.setCategory(it) },
            onSaveOpponentName = { p2 ->
                viewModel.savePlayerNames(uiState.activeProfile.name, uiState.activeProfile.name, p2)
            },
            onStartNewGame = { viewModel.startFreshMatchFromLobby() },
            onResumeGame = { viewModel.resumeMatchFromLobby() },
            onClaimAchievement = { viewModel.claimAchievement(it) }
        )
        WordSearchScreenPhase.PLAYING -> WordSearchGameScreen(
            uiState = uiState,
            viewModel = viewModel,
            onBackToLobby = { viewModel.openProfileLobby() }
        )
    }
}
