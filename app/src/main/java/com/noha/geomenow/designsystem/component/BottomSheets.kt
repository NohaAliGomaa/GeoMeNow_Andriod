package com.noha.geomenow.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowType

/**
 * Drag handle matching Figma bottom sheet containers (Radius L top corners).
 */
@Composable
fun GeoBottomSheetHandle(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = GeoMeNowSpacing.Sp2),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .width(GeoMeNowSpacing.BottomSheetHandleWidth)
                .height(GeoMeNowSpacing.BottomSheetHandleHeight)
                .clip(GeoMeNowShapes.Pill)
                .background(GeoMeNowColors.Neutral300)
        )
    }
}

/**
 * Modal bottom sheet shell — property preview / filters / AR range.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GeoModalBottomSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    sheetState: SheetState = rememberModalBottomSheetState(skipPartiallyExpanded = false),
    containerColor: Color = GeoMeNowColors.White,
    dragHandle: (@Composable () -> Unit)? = { GeoBottomSheetHandle() },
    contentPadding: PaddingValues = PaddingValues(
        start = GeoMeNowSpacing.ScreenHorizontal,
        end = GeoMeNowSpacing.ScreenHorizontal,
        bottom = GeoMeNowSpacing.Sp6
    ),
    content: @Composable ColumnScope.() -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        sheetState = sheetState,
        shape = GeoMeNowShapes.BottomSheet,
        containerColor = containerColor,
        tonalElevation = 0.dp,
        scrimColor = GeoMeNowColors.Scrim,
        dragHandle = dragHandle,
        content = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
                content = content
            )
        }
    )
}

/**
 * Bottom sheet header row — title + optional subtitle.
 */
@Composable
fun GeoBottomSheetHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(text = title, style = GeoMeNowType.HeadingM, color = GeoMeNowColors.Neutral900)
        if (subtitle != null) {
            Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp1))
            Text(text = subtitle, style = GeoMeNowType.Body, color = GeoMeNowColors.Neutral600)
        }
    }
}

/** Defaults for peek / expanded sheet heights used by AR property preview. */
object GeoBottomSheetDefaults {
    val PeekHeight = 180.dp
    val HalfExpandedFraction = 0.55f
    val Scrim = GeoMeNowColors.Scrim
    val HandleColor = GeoMeNowColors.Neutral300

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun colors() = BottomSheetDefaults
}
