package com.noha.geoarlearning.presentation.navigation.chrome

import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.noha.geoarlearning.ui.theme.AppDimens

/**
 * Premium solid-black navigation control used to end map / AR navigation.
 * High-contrast for outdoor visibility in both light and dark themes.
 */
@Composable
fun EndNavigationButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    text: String = "End Navigation"
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .heightIn(min = AppDimens.touchTarget)
            .semantics { contentDescription = text },
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.Black,
            contentColor = Color.White,
            disabledContainerColor = Color.Black.copy(alpha = 0.55f),
            disabledContentColor = Color.White.copy(alpha = 0.7f)
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 6.dp,
            pressedElevation = 2.dp,
            focusedElevation = 6.dp,
            hoveredElevation = 8.dp
        )
    ) {
        Text(
            text = text,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
