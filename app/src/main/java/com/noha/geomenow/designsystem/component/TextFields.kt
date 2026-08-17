package com.noha.geomenow.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noha.geoarlearning.R
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowType

/**
 * Auth / form text field from Figma `Input Field.png`.
 *
 * Structure: uppercase label → rounded container (leading / value / trailing) → helper/error.
 */
@Composable
fun GeoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String = "",
    helperText: String? = null,
    isError: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    onTrailingClick: (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    val containerColor = when {
        isError -> GeoMeNowColors.ErrorContainer
        focused -> GeoMeNowColors.FieldFocused
        value.isEmpty() && !focused -> GeoMeNowColors.FieldDefault
        else -> GeoMeNowColors.FieldFocused
    }
    val borderColor = when {
        isError -> GeoMeNowColors.Error
        focused -> GeoMeNowColors.FocusGlow
        else -> GeoMeNowColors.OutlineSubtle
    }
    val iconTint = when {
        isError -> GeoMeNowColors.Neutral600
        focused -> GeoMeNowColors.Teal500
        else -> GeoMeNowColors.Neutral500
    }

    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            Text(
                text = label.uppercase(),
                style = GeoMeNowType.FieldLabel,
                color = GeoMeNowColors.Neutral600
            )
            Spacer(Modifier.height(GeoMeNowSpacing.LabelGap))
        }
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            singleLine = singleLine,
            textStyle = GeoMeNowType.Body.copy(
                fontSize = 16.sp,
                color = GeoMeNowColors.Neutral900
            ),
            cursorBrush = SolidColor(GeoMeNowColors.Teal500),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interaction,
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { inner ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(GeoMeNowSpacing.TextFieldHeight)
                        .clip(GeoMeNowShapes.TextField)
                        .background(containerColor)
                        .border(
                            width = if (focused || isError) 1.5.dp else 1.dp,
                            color = borderColor,
                            shape = GeoMeNowShapes.TextField
                        )
                        .padding(horizontal = GeoMeNowSpacing.Sp4),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (leadingIcon != null) {
                        Icon(
                            imageVector = leadingIcon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(GeoMeNowSpacing.Sp3))
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        if (value.isEmpty()) {
                            Text(
                                text = placeholder,
                                style = GeoMeNowType.Body.copy(fontSize = 16.sp),
                                color = GeoMeNowColors.Neutral500
                            )
                        }
                        inner()
                    }
                    if (trailingIcon != null) {
                        if (onTrailingClick != null) {
                            IconButton(
                                onClick = onTrailingClick,
                                modifier = Modifier.size(GeoMeNowSpacing.TouchTarget)
                            ) {
                                Icon(
                                    imageVector = trailingIcon,
                                    contentDescription = null,
                                    tint = iconTint
                                )
                            }
                        } else {
                            Icon(
                                imageVector = trailingIcon,
                                contentDescription = null,
                                tint = iconTint,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        )
        if (helperText != null) {
            Spacer(Modifier.height(GeoMeNowSpacing.Sp1))
            Text(
                text = helperText,
                style = GeoMeNowType.Caption,
                color = if (isError) GeoMeNowColors.Error else GeoMeNowColors.Neutral600
            )
        }
    }
}

/**
 * Pill search field from Figma `Search Field.png`.
 */
@Composable
fun GeoSearchField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "Search",
    isError: Boolean = false,
    enabled: Boolean = true,
    leadingIcon: ImageVector = Icons.Outlined.Search,
    trailingIcon: ImageVector? = Icons.Outlined.Mic,
    onTrailingClick: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()

    val containerColor = when {
        isError -> GeoMeNowColors.ErrorContainer
        else -> GeoMeNowColors.White
    }
    val borderColor = when {
        isError -> GeoMeNowColors.Error
        focused -> GeoMeNowColors.FocusGlow
        else -> Color.Transparent
    }
    val iconTint = if (isError) GeoMeNowColors.Neutral500 else GeoMeNowColors.Teal500

    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        enabled = enabled,
        singleLine = true,
        textStyle = GeoMeNowType.BodyEmphasized.copy(
            color = GeoMeNowColors.Neutral900,
            fontSize = 16.sp
        ),
        cursorBrush = SolidColor(GeoMeNowColors.Teal500),
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        interactionSource = interaction,
        modifier = modifier.fillMaxWidth(),
        decorationBox = { inner ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(GeoMeNowSpacing.SearchFieldHeight)
                    .clip(GeoMeNowShapes.SearchField)
                    .background(containerColor)
                    .border(
                        width = if (focused || isError) 1.5.dp else 0.dp,
                        color = borderColor,
                        shape = GeoMeNowShapes.SearchField
                    )
                    .padding(horizontal = GeoMeNowSpacing.Sp4),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
            ) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
                Box(modifier = Modifier.weight(1f)) {
                    if (value.isEmpty()) {
                        Text(
                            text = placeholder,
                            style = GeoMeNowType.Body.copy(fontSize = 16.sp),
                            color = GeoMeNowColors.Neutral500
                        )
                    }
                    inner()
                }
                if (trailingIcon != null) {
                    IconButton(
                        onClick = { onTrailingClick?.invoke() },
                        enabled = onTrailingClick != null,
                        modifier = Modifier.size(GeoMeNowSpacing.TouchTarget)
                    ) {
                        Icon(
                            imageVector = trailingIcon,
                            contentDescription = stringResource(R.string.saved_voice_search_content_description),
                            tint = iconTint
                        )
                    }
                }
            }
        }
    )
}
