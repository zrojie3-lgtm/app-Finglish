package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SleekDarkColorScheme = darkColorScheme(
    primary = LuminousTeal,
    onPrimary = DeepTealInk,
    primaryContainer = TealContainerDark,
    onPrimaryContainer = OnTealContainerDark,
    secondary = SoftCyanSecondary,
    onSecondary = DeepCyanInk,
    secondaryContainer = CyanContainerDark,
    onSecondaryContainer = OnCyanContainerDark,
    tertiary = LuminousTeal,
    onTertiary = DeepTealInk,
    background = ObsidianBackground,
    onBackground = CrispWhiteText,
    surface = CharcoalSurface,
    onSurface = CrispWhiteText,
    surfaceVariant = ElevatedSlateSurface,
    onSurfaceVariant = MutedSlateText,
    outline = SubtleBorderDark,
    outlineVariant = HairlineBorderDark,
    error = ErrorRedDark,
    onError = OnErrorRedDark,
    errorContainer = ErrorContainerRedDark,
    onErrorContainer = OnErrorContainerRedDark,
)

private val FinglishShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp),
)

@Composable
fun FinglishTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SleekDarkColorScheme,
        typography = AppTypography,
        shapes = FinglishShapes,
        content = content,
    )
}
