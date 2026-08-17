package com.noha.geomenow.designsystem.theme

import androidx.compose.ui.graphics.Color

/**
 * GeoMeNow color tokens from Figma `SystemDesign/Design System - Atoms.png`.
 *
 * Primary teal brand + AI purple semantic + status + neutral greys.
 */
object GeoMeNowColors {
    // Primary — Teal Brand
    val Teal50 = Color(0xFFE0F2F7)
    val Teal100 = Color(0xFFB2E0EB)
    val Teal300 = Color(0xFF76D6EC)
    val Teal500 = Color(0xFF007C91)
    val Teal700 = Color(0xFF005670)
    val Teal900 = Color(0xFF002D3A)

    // Semantic — Status
    val Success = Color(0xFF00C853)
    val SuccessContainer = Color(0xFFE8F5E9)
    val OnSuccess = Color(0xFF006E2E)
    val Warning = Color(0xFFFFAB00)
    val WarningContainer = Color(0xFFFFF8E1)
    val OnWarning = Color(0xFF7A5100)
    val Error = Color(0xFFFF5252)
    val ErrorContainer = Color(0xFFFFEBEE)
    val OnError = Color(0xFFB71C1C)

    // Semantic — AI
    val AiPurple = Color(0xFF7C4DFF)
    val AiSurface = Color(0xFFF3E5F5)
    val AiBorder = Color(0xFFE1BEE7)
    val OnAi = Color(0xFF4A148C)

    // Neutrals — Gray Scale (Material-aligned, per Figma atoms)
    val Neutral50 = Color(0xFFFFFFFF)
    val Neutral100 = Color(0xFFF5F5F5)
    val Neutral200 = Color(0xFFEEEEEE)
    val Neutral300 = Color(0xFFE0E0E0)
    val Neutral400 = Color(0xFFBDBDBD)
    val Neutral500 = Color(0xFF9E9E9E)
    val Neutral600 = Color(0xFF757575)
    val Neutral700 = Color(0xFF616161)
    val Neutral800 = Color(0xFF424242)
    val Neutral900 = Color(0xFF212121)

    val White = Color(0xFFFFFFFF)
    val Black = Color(0xFF000000)
    val Scrim = Color(0x99000000)

    // Field / surface helpers from Input Field & Search Field states
    val FieldDefault = Color(0xFFF4F5F7)
    val FieldFocused = White
    val FocusGlow = Color(0xFF76D6EC)
    val Outline = Neutral300
    val OutlineSubtle = Color(0xFFE5E7EB)

    // Dark surfaces (for dark theme)
    val DarkBackground = Color(0xFF0B151A)
    val DarkSurface = Color(0xFF1A2A33)
    val DarkSurfaceVariant = Color(0xFF243440)
}

/**
 * Semantic chip / badge color pairs (Status Chip palette).
 */
enum class GeoChipTone {
    Neutral,
    Teal,
    Success,
    Warning,
    Error,
    Ai
}

data class GeoToneColors(
    val container: Color,
    val content: Color,
    val border: Color = Color.Transparent
)

fun GeoChipTone.colors(): GeoToneColors = when (this) {
    GeoChipTone.Neutral -> GeoToneColors(
        container = GeoMeNowColors.Neutral100,
        content = GeoMeNowColors.Neutral800
    )
    GeoChipTone.Teal -> GeoToneColors(
        container = GeoMeNowColors.Teal50,
        content = GeoMeNowColors.Teal700
    )
    GeoChipTone.Success -> GeoToneColors(
        container = GeoMeNowColors.SuccessContainer,
        content = GeoMeNowColors.OnSuccess
    )
    GeoChipTone.Warning -> GeoToneColors(
        container = GeoMeNowColors.WarningContainer,
        content = GeoMeNowColors.OnWarning
    )
    GeoChipTone.Error -> GeoToneColors(
        container = GeoMeNowColors.ErrorContainer,
        content = GeoMeNowColors.OnError
    )
    GeoChipTone.Ai -> GeoToneColors(
        container = GeoMeNowColors.AiSurface,
        content = GeoMeNowColors.OnAi,
        border = GeoMeNowColors.AiBorder
    )
}
