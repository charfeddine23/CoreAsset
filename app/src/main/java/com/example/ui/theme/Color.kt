package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.example.data.local.EquipmentStatus

object EquipColors {
    // Canvas & Surfaces
    val CanvasBg = Color(0xFFF7F7FC)
    val CardSurface = Color(0xFFFFFFFF)
    val GlassSurface = Color(0xCCFFFFFF) // 80% translucent frosted white
    val GlassHighlight = Color(0xE6FFFFFF)
    val CardBorder = Color(0xFFEAE8F6)
    val GlassBorder = Color(0xB3FFFFFF)
    val SoftLilacSurface = Color(0xFFF1EFFC)
    val InputFill = Color(0xFFF4F3FA)

    // Primary Violet & Indigo Palette
    val VioletPrimary = Color(0xFF6C5CE7)
    val VioletDeep = Color(0xFF5E4AE3)
    val VioletBright = Color(0xFF6750F7)
    val IndigoGradientEnd = Color(0xFF4B3FD6)
    val RoyalBlueAccent = Color(0xFF5B6EF5)
    val SoftVioletChip = Color(0xFFEDEBFE)

    // Aurora Ambient Glow Tints
    val AuroraViolet = Color(0x2E6C5CE7)
    val AuroraIndigo = Color(0x265B6EF5)
    val AuroraLavender = Color(0x38D8D2FF)

    // Typography Colors
    val TextInk = Color(0xFF1E1B3A)
    val TextMuted = Color(0xFF7A7D96)
    val TextOnViolet = Color(0xFFFFFFFF)
    val TextOnVioletMuted = Color(0xFFE2DFFF)

    // Harmonious Status Accents
    val OperationalFg = Color(0xFF059669)
    val OperationalBg = Color(0xFFE6F9F2)

    val MaintenanceFg = Color(0xFFD97706)
    val MaintenanceBg = Color(0xFFFEF5E4)

    val BrokenFg = Color(0xFFE11D48)
    val BrokenBg = Color(0xFFFFEBEF)

    val StockFg = Color(0xFF4F46E5)
    val StockBg = Color(0xFFEEF0FF)

    val OutOfServiceFg = Color(0xFF64748B)
    val OutOfServiceBg = Color(0xFFF1F5F9)

    // Gradients
    val PrimaryGradient = Brush.linearGradient(
        colors = listOf(VioletBright, VioletDeep, IndigoGradientEnd)
    )

    val HeroCardGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF7A6BF9), Color(0xFF624CE8), Color(0xFF4B3FD6))
    )

    val SecondaryBlueVioletGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF6C5CE7), Color(0xFF5B6EF5))
    )

    val GlassCardBorderBrush = Brush.linearGradient(
        colors = listOf(GlassHighlight, CardBorder)
    )
}

fun EquipmentStatus.foregroundColor(): Color = when (this) {
    EquipmentStatus.OPERATIONAL -> EquipColors.OperationalFg
    EquipmentStatus.MAINTENANCE -> EquipColors.MaintenanceFg
    EquipmentStatus.BROKEN -> EquipColors.BrokenFg
    EquipmentStatus.STOCK -> EquipColors.StockFg
    EquipmentStatus.OUT_OF_SERVICE -> EquipColors.OutOfServiceFg
}

fun EquipmentStatus.backgroundColor(): Color = when (this) {
    EquipmentStatus.OPERATIONAL -> EquipColors.OperationalBg
    EquipmentStatus.MAINTENANCE -> EquipColors.MaintenanceBg
    EquipmentStatus.BROKEN -> EquipColors.BrokenBg
    EquipmentStatus.STOCK -> EquipColors.StockBg
    EquipmentStatus.OUT_OF_SERVICE -> EquipColors.OutOfServiceBg
}
