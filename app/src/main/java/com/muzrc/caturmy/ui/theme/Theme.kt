package com.muzrc.caturmy.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val PureBlack = Color(0xFF0A0A0A)
val DeepSurface = Color(0xFF141414)
val CardSurface = Color(0xFF1D1D1D)
val BorderGray = Color(0xFF333333)
val MutedText = Color(0xFFAAAAAA)
val PureWhite = Color(0xFFFFFFFF)

// Palet Papan Catur Hitam/Putih Glossy
val BoardLightSquare = Color(0xFFF4F6F9)
val BoardLightSquareBottom = Color(0xFFD5DCE4)
val BoardDarkSquare = Color(0xFF23272E)
val BoardDarkSquareBottom = Color(0xFF090A0D)

val BoardSelectedSquare = Color(0xFFB8C7D9)
val BoardSelectedDarkSquare = Color(0xFF475569)
val BoardLastMoveLight = Color(0xFFDCE6F2)
val BoardLastMoveDark = Color(0xFF2D3746)
val CheckHighlight = Color(0xFFD32F2F)
val CheckHighlightDark = Color(0xFF7F0000)

// Palet Glossy UI Profil & Pingat
val GlossyObsidianTop = Color(0xFF22252B)
val GlossyObsidianMid = Color(0xFF131519)
val GlossyObsidianBottom = Color(0xFF0A0B0E)
val GlossySilverBorder = Color(0xFF5A6270)
val GlossyHighlightSheen = Color(0x28FFFFFF)
val GlossyGold = Color(0xFFFFD54F)

private val MonochromeScheme = darkColorScheme(
    primary = PureWhite,
    onPrimary = PureBlack,
    secondary = Color(0xFFCCCCCC),
    onSecondary = PureBlack,
    background = PureBlack,
    onBackground = PureWhite,
    surface = DeepSurface,
    onSurface = PureWhite,
    surfaceVariant = CardSurface,
    onSurfaceVariant = MutedText,
    outline = BorderGray
)

@Composable
fun CaturMyTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MonochromeScheme,
        content = content
    )
}
