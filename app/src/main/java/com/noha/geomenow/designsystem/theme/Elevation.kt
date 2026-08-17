package com.noha.geomenow.designsystem.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Elevation levels for GeoMeNow.
 *
 * Figma relies mostly on tinted surfaces; elevation is soft and reserved for
 * floating cards, bottom sheets, and dialogs.
 */
@Immutable
object GeoMeNowElevation {
    val Level0: Dp = 0.dp
    /** Subtle card lift (property cards). */
    val Level1: Dp = 1.dp
    /** Raised panels / floating chips on imagery. */
    val Level2: Dp = 3.dp
    /** Bottom sheets. */
    val Level3: Dp = 6.dp
    /** Centered dialogs / confirmation modals. */
    val Level4: Dp = 8.dp
    /** Navigation / sticky CTAs. */
    val Level5: Dp = 12.dp
}
