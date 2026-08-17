package com.noha.geomenow.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.noha.geoarlearning.R

/**
 * GeoMeNow type scale (Figma tokens) + Material 3 [Typography] mapping.
 *
 * Figma:
 * - Display 28 / 700
 * - Heading L 24 / 700
 * - Heading M 20 / 600
 * - Heading S 16 / 600
 * - Body 14 / 400–600
 * - Caption 12 / 500
 * - Label 12 / 600
 */
object GeoMeNowType {
    /**
     * Inter type family from Figma Design System Atoms.
     * Weights used in product: 300–900 (Light → Black).
     */
    private val InterFontFamily = FontFamily(
        Font(R.font.inter_light, FontWeight.Light),
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_medium, FontWeight.Medium),
        Font(R.font.inter_semibold, FontWeight.SemiBold),
        Font(R.font.inter_bold, FontWeight.Bold),
        Font(R.font.inter_extrabold, FontWeight.ExtraBold),
        Font(R.font.inter_black, FontWeight.Black)
    )

    val Display = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 28.sp,
        lineHeight = 34.sp,
        letterSpacing = (-0.2).sp
    )
    val HeadingL = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.15).sp
    )
    val HeadingM = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 20.sp,
        lineHeight = 26.sp
    )
    val HeadingS = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp
    )
    val Body = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
    val BodyEmphasized = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp
    )
    val Caption = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
    val Label = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    )
    /** Auth field labels — uppercase per Sign In / Create Account. */
    val FieldLabel = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.8.sp
    )
    val Button = TextStyle(
        fontFamily = InterFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 20.sp
    )
}

val GeoMeNowTypography = Typography(
    displayLarge = GeoMeNowType.Display,
    displayMedium = GeoMeNowType.Display,
    displaySmall = GeoMeNowType.HeadingL,
    headlineLarge = GeoMeNowType.HeadingL,
    headlineMedium = GeoMeNowType.HeadingM,
    headlineSmall = GeoMeNowType.HeadingS,
    titleLarge = GeoMeNowType.HeadingM,
    titleMedium = GeoMeNowType.HeadingS,
    titleSmall = GeoMeNowType.BodyEmphasized,
    bodyLarge = GeoMeNowType.Body.copy(fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = GeoMeNowType.Body,
    bodySmall = GeoMeNowType.Caption,
    labelLarge = GeoMeNowType.Button,
    labelMedium = GeoMeNowType.Label,
    labelSmall = GeoMeNowType.Caption
)
