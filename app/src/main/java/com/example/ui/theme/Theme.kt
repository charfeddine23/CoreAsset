package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EquipLightColorScheme = lightColorScheme(
    primary = EquipColors.VioletPrimary,
    onPrimary = Color.White,
    primaryContainer = EquipColors.SoftVioletChip,
    onPrimaryContainer = EquipColors.VioletDeep,
    secondary = EquipColors.RoyalBlueAccent,
    onSecondary = Color.White,
    secondaryContainer = EquipColors.SoftLilacSurface,
    onSecondaryContainer = EquipColors.TextInk,
    tertiary = EquipColors.OperationalFg,
    onTertiary = Color.White,
    background = EquipColors.CanvasBg,
    onBackground = EquipColors.TextInk,
    surface = EquipColors.CardSurface,
    onSurface = EquipColors.TextInk,
    surfaceVariant = EquipColors.SoftLilacSurface,
    onSurfaceVariant = EquipColors.TextMuted,
    outline = EquipColors.CardBorder,
    outlineVariant = EquipColors.CardBorder,
    error = EquipColors.BrokenFg,
    onError = Color.White,
    errorContainer = EquipColors.BrokenBg,
    onErrorContainer = EquipColors.BrokenFg
)

@Composable
fun EquipVaultTheme(
    content: @Composable () -> Unit
) {
    val adaptiveTypography = rememberAdaptiveTypography()
    MaterialTheme(
        colorScheme = EquipLightColorScheme,
        typography = adaptiveTypography,
        shapes = EquipShapes,
        content = content
    )
}
