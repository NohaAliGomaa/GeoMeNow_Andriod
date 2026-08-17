package com.noha.geomenow.presentation.schedule

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.agent.Agent
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyBadge
import com.noha.geomenow.designsystem.component.GeoIconButton
import com.noha.geomenow.designsystem.component.GeoIconButtonVariant
import com.noha.geomenow.designsystem.component.GeoProgressBar
import com.noha.geomenow.designsystem.component.GeoStatusChip
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoChipTone
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowType

@Composable
internal fun ScheduleTopBar(
    title: String,
    subtitle: String,
    onBack: () -> Unit,
    onMore: () -> Unit = {}
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GeoMeNowSpacing.Sp2, vertical = GeoMeNowSpacing.Sp2),
        verticalAlignment = Alignment.CenterVertically
    ) {
        GeoIconButton(
            icon = GeoIcons.Back,
            contentDescription = stringResource(R.string.schedule_back),
            onClick = onBack,
            variant = GeoIconButtonVariant.Neutral
        )
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = GeoMeNowSpacing.Sp2),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = GeoMeNowType.HeadingS,
                color = GeoMeNowColors.Neutral900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = GeoMeNowType.Caption,
                color = GeoMeNowColors.Neutral600,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        GeoIconButton(
            icon = GeoIcons.More,
            contentDescription = stringResource(R.string.schedule_more),
            onClick = onMore,
            variant = GeoIconButtonVariant.Neutral
        )
    }
}

@Composable
internal fun ScheduleStepProgress(
    step: Int,
    stepLabel: String
) {
    val progress = step / 3f
    val percent = (progress * 100).toInt()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = GeoMeNowSpacing.ScreenHorizontal)
            .padding(bottom = GeoMeNowSpacing.Sp3),
        verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.schedule_step_of, step, 3, stepLabel),
                style = GeoMeNowType.Caption,
                color = GeoMeNowColors.Neutral600
            )
            Text(
                text = stringResource(R.string.schedule_progress_percent, percent),
                style = GeoMeNowType.Caption,
                color = GeoMeNowColors.Teal500
            )
        }
        GeoProgressBar(progress = progress)
    }
}

@Composable
internal fun ScheduleSectionCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.PropertyCard,
        color = GeoMeNowColors.White,
        shadowElevation = 1.dp,
        content = {
            Column(
                modifier = Modifier.padding(GeoMeNowSpacing.Sp4),
                content = content
            )
        }
    )
}

@Composable
internal fun ScheduleSectionHeader(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Surface(
            shape = CircleShape,
            color = GeoMeNowColors.Teal50,
            modifier = Modifier.size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(36.dp)) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = GeoMeNowColors.Teal500,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = GeoMeNowType.HeadingS,
                color = GeoMeNowColors.Neutral900
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.Neutral600
                )
            }
        }
        trailing?.invoke()
    }
}

@Composable
internal fun SchedulePropertyCard(
    property: Property,
    @DrawableRes imageRes: Int,
    compact: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = stringResource(
                R.string.schedule_property_image_cd,
                property.title
            ),
            modifier = Modifier
                .size(if (compact) 72.dp else 96.dp)
                .clip(GeoMeNowShapes.PropertyCard),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = property.title,
                style = GeoMeNowType.HeadingS,
                color = GeoMeNowColors.Neutral900,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = property.address,
                style = GeoMeNowType.Caption,
                color = GeoMeNowColors.Neutral600,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = ScheduleFormatters.formatMoney(property.price),
                style = GeoMeNowType.BodyEmphasized,
                color = GeoMeNowColors.Teal500
            )
            if (!compact) {
                val specs = listOfNotNull(
                    property.beds?.let { stringResource(R.string.schedule_beds, it) },
                    property.baths?.let { stringResource(R.string.schedule_baths, it) },
                    property.sqft?.let {
                        stringResource(R.string.schedule_sqft, "%,d".format(it))
                    }
                ).joinToString(" · ")
                if (specs.isNotBlank()) {
                    Text(
                        text = specs,
                        style = GeoMeNowType.Caption,
                        color = GeoMeNowColors.Neutral600
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (property.verified || property.badges.contains(PropertyBadge.VERIFIED)) {
                    GeoStatusChip(
                        label = stringResource(R.string.schedule_badge_verified),
                        tone = GeoChipTone.Teal,
                        leadingIcon = GeoIcons.Check
                    )
                }
                if (property.arReady || property.badges.contains(PropertyBadge.AR_READY)) {
                    GeoStatusChip(
                        label = stringResource(R.string.schedule_badge_ar_ready),
                        tone = GeoChipTone.Ai,
                        leadingIcon = GeoIcons.ViewInAr
                    )
                }
            }
        }
    }
}

@Composable
internal fun AgentAvatar(
    agent: Agent?,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 44.dp
) {
    val initials = agent?.name
        ?.split(" ")
        ?.filter { it.isNotBlank() }
        ?.take(2)
        ?.joinToString("") { it.first().uppercaseChar().toString() }
        ?: "?"
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(GeoMeNowColors.Teal100),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = GeoMeNowType.Label,
            color = GeoMeNowColors.Teal700
        )
        if (!agent?.avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = agent?.avatarUrl,
                contentDescription = agent?.name,
                modifier = Modifier.size(size),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
internal fun SelectedSlotSummaryBar(
    label: String,
    summary: String,
    badge: String? = null
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.PropertyCard,
        color = GeoMeNowColors.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, GeoMeNowColors.OutlineSubtle)
    ) {
        Row(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = GeoMeNowShapes.Small,
                color = GeoMeNowColors.Teal50,
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = GeoIcons.Calendar,
                        contentDescription = null,
                        tint = GeoMeNowColors.Teal500,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = GeoMeNowType.Caption,
                    color = GeoMeNowColors.Neutral600
                )
                Text(
                    text = summary,
                    style = GeoMeNowType.BodyEmphasized,
                    color = GeoMeNowColors.Neutral900,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (badge != null) {
                GeoStatusChip(label = badge, tone = GeoChipTone.Teal)
            }
        }
    }
}

@Composable
internal fun ScheduleGhostLink(
    text: String,
    onClick: () -> Unit,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    color: Color = GeoMeNowColors.Teal500
) {
    TextButton(onClick = onClick) {
        if (leadingIcon != null) {
            Icon(
                imageVector = leadingIcon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
        }
        Text(text = text, style = GeoMeNowType.Label, color = color)
        if (trailingIcon != null) {
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = trailingIcon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@DrawableRes
internal fun schedulePropertyImage(propertyId: String): Int = when {
    propertyId.contains("marina", ignoreCase = true) -> R.drawable.property_maple
    propertyId.contains("garden", ignoreCase = true) -> R.drawable.property_garden_loft
    propertyId.contains("maple", ignoreCase = true) -> R.drawable.property_maple
    else -> R.drawable.property_riverside
}

@Composable
internal fun durationHint(minutes: Int): String = when (minutes) {
    30 -> stringResource(R.string.schedule_duration_hint_30)
    45 -> stringResource(R.string.schedule_duration_hint_45)
    60 -> stringResource(R.string.schedule_duration_hint_60)
    else -> stringResource(R.string.schedule_duration_hint_generic)
}
