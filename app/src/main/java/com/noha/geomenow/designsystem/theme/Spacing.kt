package com.noha.geomenow.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * 8pt spacing system (4px half-step) from Figma Design System Atoms.
 *
 * Touch target minimum: 44×44 dp.
 */
@Immutable
object GeoMeNowSpacing {
    val None: Dp = 0.dp
    val Sp1: Dp = 4.dp
    val Sp2: Dp = 8.dp
    val Sp3: Dp = 12.dp
    val Sp4: Dp = 16.dp
    val Sp5: Dp = 20.dp
    val Sp6: Dp = 24.dp
    val Sp8: Dp = 32.dp
    val Sp10: Dp = 40.dp

    /** Screen horizontal margin (phone). */
    val ScreenHorizontal: Dp = Sp5

    /** Alternate screen margin. */
    val ScreenHorizontalAlt: Dp = Sp6

    /** Standard card / section padding. */
    val CardPadding: Dp = Sp4

    /** Gap between stacked form fields. */
    val FormGap: Dp = Sp4

    /** Label → field gap. */
    val LabelGap: Dp = Sp2

    /** Icon ↔ text gap inside buttons / chips. */
    val IconTextGap: Dp = Sp2

    /** Minimum interactive touch target. */
    val TouchTarget: Dp = 44.dp

    val ButtonHeight: Dp = 52.dp
    val ButtonHeightSmall: Dp = 40.dp
    val TextFieldHeight: Dp = 56.dp
    val SearchFieldHeight: Dp = 52.dp
    val IconButtonLarge: Dp = 48.dp
    val IconButtonMedium: Dp = 40.dp
    val IconButtonSmall: Dp = 32.dp
    val BottomNavHeight: Dp = 64.dp
    val BottomSheetHandleWidth: Dp = 40.dp
    val BottomSheetHandleHeight: Dp = 4.dp
}
