package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val NkosiColorScheme = lightColorScheme(
    primary = EmeraldFelt,
    onPrimary = Color.White,
    primaryContainer = WoodBoardSurface,
    onPrimaryContainer = TileInkDark,
    secondary = WoodFrameMid,
    onSecondary = SoftCream,
    secondaryContainer = TileFaceTop,
    onSecondaryContainer = TileInkDark,
    tertiary = GoldCoin,
    onTertiary = TileInkDark,
    background = EmeraldDeep,
    onBackground = SoftCream,
    surface = SoftCream,
    onSurface = TileInkDark,
    surfaceVariant = Color(0xFFF3E2C3),
    onSurfaceVariant = WoodFrameDark,
    outline = WoodFrameLight,
    error = ErrorCoral,
    onError = Color.White
)

@Composable
fun NkosiWordsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = NkosiColorScheme,
        typography = NkosiTypography,
        content = content
    )
}
