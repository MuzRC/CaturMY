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

val BoardLightSquare = Color(0xFFEAEAEA)
val BoardDarkSquare = Color(0xFF3D3D3D)
val BoardSelectedSquare = Color(0xFF8C8C8C)
val BoardLastMoveLight = Color(0xFFCFCFCF)
val BoardLastMoveDark = Color(0xFF5A5A5A)
val CheckHighlight = Color(0xFFB71C1C)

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
