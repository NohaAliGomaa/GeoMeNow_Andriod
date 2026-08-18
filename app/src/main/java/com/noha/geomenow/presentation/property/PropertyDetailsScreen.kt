package com.noha.geomenow.presentation.property

import android.content.Intent
import androidx.compose.ui.platform.LocalContext

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.common.GeoLocation
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.property.Property
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyAiInsight
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyAiMetric
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyBadge
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyMedia
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.model.property.PropertyType
import com.noha.geomenow.designsystem.component.GeoIconButton
import com.noha.geomenow.designsystem.component.GeoIconButtonVariant
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoPullToRefresh
import com.noha.geomenow.designsystem.component.GeoSecondaryButton
import com.noha.geomenow.designsystem.component.GeoStatusChip
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoChipTone
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowTheme
import com.noha.geomenow.designsystem.theme.GeoMeNowType
import com.noha.geomenow.presentation.common.PropertyImageResolver
import coil.compose.AsyncImage
import java.text.NumberFormat
import java.util.Locale

@Composable
fun PropertyDetailsRoute(
    onBack: () -> Unit,
    onBackToAr: () -> Unit,
    onNavigate: (String) -> Unit,
    onOpenProperty: (String) -> Unit,
    onContactAgent: (String) -> Unit,
    onScheduleViewing: (String) -> Unit,
    viewModel: PropertyDetailsViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    PropertyDetailsScreen(
        state = state,
        onBack = onBack,
        onBackToAr = onBackToAr,
        onNavigate = onNavigate,
        onOpenProperty = onOpenProperty,
        onContactAgent = onContactAgent,
        onScheduleViewing = onScheduleViewing,
        onSave = viewModel::toggleSaved,
        onRetry = viewModel::load
    )
}

@Composable
fun PropertyDetailsScreen(
    state: PropertyDetailsUiState,
    onBack: () -> Unit,
    onBackToAr: () -> Unit,
    onNavigate: (String) -> Unit,
    onOpenProperty: (String) -> Unit,
    onContactAgent: (String) -> Unit,
    onScheduleViewing: (String) -> Unit,
    onSave: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val property = state.property
    val context = LocalContext.current
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (property != null) {
                PropertyBottomBar(
                    property = property,
                    onBackToAr = onBackToAr,
                    onNavigate = { onNavigate(property.id) },
                    onContactAgent = { onContactAgent(property.id) }
                )
            }
        }
    ) { padding ->
        GeoPullToRefresh(
            isRefreshing = state.isLoading && property != null,
            onRefresh = onRetry,
            modifier = Modifier.padding(padding)
        ) {
        when {
            state.isLoading && property == null -> PropertyLoading()
            state.errorMessage != null && property == null -> PropertyError(
                message = state.errorMessage,
                onRetry = onRetry
            )
            property == null -> PropertyEmpty()
            else -> PropertyContent(
                property = property,
                similarProperties = state.similarProperties,
                onBack = onBack,
                onShare = {
                    val shareText = "${property.title} — ${property.address}\nhttps://geomenow.app/property/${property.id}"
                    context.startActivity(
                        Intent.createChooser(
                            Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            },
                            context.getString(R.string.property_details_share)
                        )
                    )
                },
                onSave = onSave,
                onScheduleViewing = { onScheduleViewing(property.id) },
                onOpenProperty = onOpenProperty,
                onNavigate = onNavigate,
                onBackToAr = onBackToAr
            )
        }
        }
    }
}

@Composable
private fun PropertyContent(
    property: Property,
    similarProperties: List<PropertySummary>,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onScheduleViewing: () -> Unit,
    onOpenProperty: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onBackToAr: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = GeoMeNowSpacing.Sp6),
        verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4)
    ) {
        PropertyHero(property = property, onBack = onBack, onShare = onShare, onSave = onSave, onMap = { onNavigate(property.id) }, onAr = onBackToAr)
        Column(
            modifier = Modifier.padding(horizontal = GeoMeNowSpacing.Sp4),
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4)
        ) {
            PropertyHeader(property = property)
            PropertyStats(property = property)
            property.ai?.let { PropertyAiCard(ai = it) }
            PropertyDescription(property = property)
            property.agent?.let { AgentSection(agent = it) }
            TourCard(property = property)
            GallerySection(property = property)
            AmenitiesSection(property = property)
            NeighborhoodSection(property = property)
            MoreArBuildingsSection(
                properties = similarProperties,
                onOpenProperty = onOpenProperty
            )
            GeoPrimaryButton(
                text = stringResource(R.string.property_details_schedule_viewing),
                onClick = onScheduleViewing,
                leadingIcon = GeoIcons.Calendar
            )
        }
    }
}

@Composable
private fun PropertyHero(
    property: Property,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onSave: () -> Unit,
    onMap: () -> Unit = {},
    onAr: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(260.dp)
    ) {
        val heroUrl = PropertyImageResolver.networkUrlOrNull(
            property.media.images.firstOrNull()?.url
        )
        if (heroUrl != null) {
            AsyncImage(
                model = heroUrl,
                contentDescription = stringResource(
                    R.string.property_details_image_content_description,
                    property.title
                ),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                fallback = painterResource(PropertyImageResolver.drawableResFor(property)),
                error = painterResource(PropertyImageResolver.drawableResFor(property))
            )
        } else {
            Image(
                painter = painterResource(PropertyImageResolver.drawableResFor(property)),
                contentDescription = stringResource(
                    R.string.property_details_image_content_description,
                    property.title
                ),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0x66000000), Color.Transparent, Color(0x66000000))
                    )
                )
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(GeoMeNowSpacing.Sp3),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            GeoIconButton(
                icon = GeoIcons.Back,
                contentDescription = stringResource(R.string.property_details_back_content_description),
                onClick = onBack,
                variant = GeoIconButtonVariant.OnMedia
            )
            Row(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
                GeoIconButton(
                    icon = if (property.isSaved) GeoIcons.FavoriteFilled else GeoIcons.Favorite,
                    contentDescription = stringResource(R.string.property_details_save_content_description),
                    onClick = onSave,
                    variant = GeoIconButtonVariant.OnMedia
                )
                GeoIconButton(
                    icon = GeoIcons.Share,
                    contentDescription = stringResource(R.string.property_details_share_content_description),
                    onClick = onShare,
                    variant = GeoIconButtonVariant.OnMedia
                )
            }
        }
        GeoStatusChip(
            label = stringResource(R.string.property_details_ar_scan_active),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(GeoMeNowSpacing.Sp4),
            tone = GeoChipTone.Teal
        )
        Row(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(GeoMeNowSpacing.Sp4),
            horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)
        ) {
            GeoIconButton(
                icon = GeoIcons.Map,
                contentDescription = stringResource(R.string.property_details_view_map),
                onClick = onMap,
                variant = GeoIconButtonVariant.OnMedia
            )
            GeoIconButton(
                icon = GeoIcons.ArView,
                contentDescription = stringResource(R.string.property_details_ar_ready),
                onClick = onAr,
                variant = GeoIconButtonVariant.OnMedia
            )
        }
    }
}

@Composable
private fun PropertyHeader(property: Property) {
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
        Text(
            text = property.title,
            style = GeoMeNowType.HeadingM,
            color = MaterialTheme.colorScheme.onBackground
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = GeoIcons.Place,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = property.address,
                style = GeoMeNowType.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
            property.distanceMeters?.let {
                GeoStatusChip(
                    label = stringResource(R.string.property_details_distance, oneDecimal(it / 1609.34)),
                    tone = GeoChipTone.Teal,
                    leadingIcon = GeoIcons.Location
                )
            }
            if (property.verified) {
                GeoStatusChip(
                    label = stringResource(R.string.property_details_verified),
                    tone = GeoChipTone.Success,
                    leadingIcon = GeoIcons.Check
                )
            }
            if (property.arReady) {
                GeoStatusChip(
                    label = stringResource(R.string.property_details_ar_ready),
                    tone = GeoChipTone.Teal,
                    leadingIcon = GeoIcons.ArView
                )
            }
        }
    }
}

@Composable
private fun PropertyStats(property: Property) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.Medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp4),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            property.beds?.let { StatItem(GeoIcons.Bed, stringResource(R.string.property_details_beds, it)) }
            property.baths?.let { StatItem(GeoIcons.Bath, stringResource(R.string.property_details_baths, it)) }
            property.sqft?.let { StatItem(GeoIcons.Sqft, stringResource(R.string.property_details_sqft, it)) }
            property.floor?.let { StatItem(GeoIcons.Apartment, stringResource(R.string.property_details_floor, it)) }
        }
    }
}

@Composable
private fun StatItem(icon: ImageVector, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp1))
        Text(text = label, style = GeoMeNowType.Caption, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun PropertyAiCard(ai: PropertyAiInsight) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.Medium,
        color = GeoMeNowColors.AiSurface
    ) {
        Column(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp4),
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBubble(icon = GeoIcons.Chat, container = GeoMeNowColors.AiPurple, tint = GeoMeNowColors.White)
                Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
                Text(
                    text = stringResource(R.string.property_details_ai_deep_dive),
                    style = GeoMeNowType.HeadingS,
                    color = GeoMeNowColors.OnAi,
                    modifier = Modifier.weight(1f)
                )
                GeoStatusChip(
                    label = stringResource(R.string.property_details_ai_match, ai.matchPercent),
                    tone = GeoChipTone.Ai
                )
            }
            ai.summary?.let {
                Text(text = it, style = GeoMeNowType.Body, color = GeoMeNowColors.OnAi)
            }
            if (ai.metrics.isNotEmpty()) {
                Row(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
                    ai.metrics.take(2).forEach { metric ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = GeoMeNowShapes.Small,
                            color = GeoMeNowColors.White
                        ) {
                            Text(
                                text = metric.label,
                                modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
                                style = GeoMeNowType.Caption,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PropertyDescription(property: Property) {
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
        Text(
            text = stringResource(R.string.property_details_description),
            style = GeoMeNowType.HeadingS,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = property.description.orEmpty(),
            style = GeoMeNowType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (property.descriptionFullAvailable) {
            TextButton(onClick = {}) {
                Text(
                    text = stringResource(R.string.property_details_read_full_description),
                    style = GeoMeNowType.Caption,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun TourCard(property: Property) {
    if (property.media.tour3dUrl == null) return
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
        Text(
            text = stringResource(R.string.property_details_3d_tour),
            style = GeoMeNowType.HeadingS,
            color = MaterialTheme.colorScheme.onSurface
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(144.dp)
                .clip(GeoMeNowShapes.Large)
        ) {
            Image(
                painter = painterResource(R.drawable.property_riverside),
                contentDescription = stringResource(R.string.property_details_gallery_image_content_description),
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
            Surface(
                modifier = Modifier.align(Alignment.Center),
                shape = GeoMeNowShapes.Pill,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = GeoMeNowSpacing.Sp4, vertical = GeoMeNowSpacing.Sp2),
                    horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(imageVector = GeoIcons.ViewInAr, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Text(
                        text = stringResource(R.string.property_details_enter_3d_tour),
                        style = GeoMeNowType.Caption,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
private fun GallerySection(property: Property) {
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
        SectionTitle(
            title = stringResource(R.string.property_details_gallery),
            action = stringResource(R.string.property_details_see_all)
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
            items(property.media.images.ifEmpty { listOf(null) }) { image ->
                val networkUrl = image?.let { PropertyImageResolver.networkUrlOrNull(it.url) }
                if (networkUrl != null) {
                    AsyncImage(
                        model = networkUrl,
                        contentDescription = stringResource(R.string.property_details_gallery_image_content_description),
                        modifier = Modifier
                            .size(width = 96.dp, height = 72.dp)
                            .clip(GeoMeNowShapes.Medium),
                        contentScale = ContentScale.Crop,
                        fallback = painterResource(PropertyImageResolver.drawableResFor(property)),
                        error = painterResource(PropertyImageResolver.drawableResFor(property))
                    )
                } else {
                    Image(
                        painter = painterResource(PropertyImageResolver.drawableResFor(property)),
                        contentDescription = stringResource(R.string.property_details_gallery_image_content_description),
                        modifier = Modifier
                            .size(width = 96.dp, height = 72.dp)
                            .clip(GeoMeNowShapes.Medium),
                        contentScale = ContentScale.Crop
                    )
                }
            }
        }
    }
}

@Composable
private fun AmenitiesSection(property: Property) {
    val amenities = (property.buildingAmenities + property.amenities).distinct().take(6)
    if (amenities.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
        Text(
            text = stringResource(R.string.property_details_building_amenities),
            style = GeoMeNowType.HeadingS,
            color = MaterialTheme.colorScheme.onSurface
        )
        amenities.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
                row.forEach { amenity ->
                    AmenityChip(label = amenityLabel(amenity), modifier = Modifier.weight(1f))
                }
                if (row.size == 1) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun AmenityChip(label: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = GeoMeNowShapes.Small,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
            horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = GeoIcons.Check,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                style = GeoMeNowType.Caption,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun AgentSection(agent: com.noha.geoarlearning.domain.geomenow.model.agent.Agent) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = GeoMeNowShapes.Medium,
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(
            modifier = Modifier.padding(GeoMeNowSpacing.Sp4),
            horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val avatarUrl = PropertyImageResolver.networkUrlOrNull(agent.avatarUrl)
            if (avatarUrl != null) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = agent.name,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = agent.name.take(1).uppercase(Locale.getDefault()),
                        style = GeoMeNowType.HeadingS,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = agent.name,
                    style = GeoMeNowType.HeadingS,
                    color = MaterialTheme.colorScheme.onSurface
                )
                agent.title?.let {
                    Text(
                        text = it,
                        style = GeoMeNowType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                agent.rating?.let {
                    Text(
                        text = "★ ${String.format(Locale.US, "%.1f", it)}",
                        style = GeoMeNowType.Caption,
                        color = GeoMeNowColors.Teal500
                    )
                }
            }
        }
    }
}

@Composable
private fun NeighborhoodSection(property: Property) {
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
        SectionTitle(
            title = stringResource(R.string.property_details_neighborhood),
            action = stringResource(R.string.property_details_view_map)
        )
        val propertyLatLng = com.google.android.gms.maps.model.LatLng(
            property.location.latitude,
            property.location.longitude
        )
        val cameraPositionState = com.google.maps.android.compose.rememberCameraPositionState {
            position = com.google.android.gms.maps.model.CameraPosition.fromLatLngZoom(propertyLatLng, 15f)
        }
        com.google.maps.android.compose.GoogleMap(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(GeoMeNowShapes.Large),
            cameraPositionState = cameraPositionState,
            uiSettings = com.google.maps.android.compose.MapUiSettings(
                zoomControlsEnabled = false,
                scrollGesturesEnabled = false,
                zoomGesturesEnabled = false,
                tiltGesturesEnabled = false,
                rotationGesturesEnabled = false
            )
        ) {
            com.google.maps.android.compose.Marker(
                state = com.google.maps.android.compose.MarkerState(position = propertyLatLng),
                title = property.title
            )
        }
        val pois = listOf(
            R.string.property_details_poi_dining to R.string.property_details_poi_dining_meta,
            R.string.property_details_poi_transit to R.string.property_details_poi_transit_meta,
            R.string.property_details_poi_groceries to R.string.property_details_poi_groceries_meta,
            R.string.property_details_poi_parks to R.string.property_details_poi_parks_meta
        )
        Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
            pois.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2), modifier = Modifier.fillMaxWidth()) {
                    row.forEach { (title, meta) ->
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = GeoMeNowShapes.Medium,
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Column(Modifier.padding(GeoMeNowSpacing.Sp3)) {
                                Text(stringResource(title), style = GeoMeNowType.Caption, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
                                Text(stringResource(meta), style = GeoMeNowType.Caption, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MoreArBuildingsSection(
    properties: List<PropertySummary>,
    onOpenProperty: (String) -> Unit
) {
    if (properties.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
        Text(
            text = stringResource(R.string.property_details_more_ar_nearby),
            style = GeoMeNowType.HeadingS,
            color = MaterialTheme.colorScheme.onSurface
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)) {
            items(properties, key = { it.id }) { property ->
                Surface(
                    modifier = Modifier
                        .width(148.dp)
                        .clickable { onOpenProperty(property.id) },
                    shape = GeoMeNowShapes.Large,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 1.dp
                ) {
                    Column {
                        AsyncImage(
                            model = PropertyImageResolver.networkUrlOrNull(property.thumbnailUrl),
                            contentDescription = stringResource(R.string.property_details_gallery_image_content_description),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(92.dp),
                            contentScale = ContentScale.Crop,
                            fallback = painterResource(PropertyImageResolver.drawableResFor(property)),
                            error = painterResource(PropertyImageResolver.drawableResFor(property))
                        )
                        Text(
                            text = property.title,
                            modifier = Modifier.padding(GeoMeNowSpacing.Sp3),
                            style = GeoMeNowType.Caption,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PropertyBottomBar(
    property: Property,
    onBackToAr: () -> Unit,
    onNavigate: () -> Unit,
    onContactAgent: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 8.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(GeoMeNowSpacing.Sp4),
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.property_details_rent_price),
                        style = GeoMeNowType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = priceLabel(property.price, property.priceLabel),
                        style = GeoMeNowType.HeadingM,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                property.priceVsAvgPercent?.let {
                    GeoStatusChip(
                        label = stringResource(
                            R.string.property_details_below_average,
                            oneDecimal(kotlin.math.abs(it))
                        ),
                        tone = GeoChipTone.Success
                    )
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
                GeoPrimaryButton(
                    text = stringResource(R.string.property_details_back_to_ar),
                    onClick = onBackToAr,
                    leadingIcon = GeoIcons.Back,
                    fillMaxWidth = false,
                    modifier = Modifier.weight(1f)
                )
                GeoSecondaryButton(
                    text = stringResource(R.string.property_details_navigate),
                    onClick = onNavigate,
                    leadingIcon = GeoIcons.Navigate,
                    fillMaxWidth = false,
                    modifier = Modifier.weight(0.7f)
                )
                GeoIconButton(
                    icon = GeoIcons.Chat,
                    contentDescription = stringResource(R.string.property_details_contact_agent),
                    onClick = onContactAgent,
                    variant = GeoIconButtonVariant.Neutral
                )
            }
        }
    }
}

@Composable
private fun SectionTitle(title: String, action: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, style = GeoMeNowType.HeadingS, color = MaterialTheme.colorScheme.onSurface)
        TextButton(onClick = {}) {
            Text(text = action, style = GeoMeNowType.Caption, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun IconBubble(
    icon: ImageVector,
    container: Color,
    tint: Color
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(container),
        contentAlignment = Alignment.Center
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = tint, modifier = Modifier.size(22.dp))
    }
}

@Composable
private fun PropertyLoading(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .heightIn(min = 320.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
        Text(
            text = stringResource(R.string.property_details_loading),
            style = GeoMeNowType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PropertyError(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(GeoMeNowSpacing.Sp6),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = message, color = MaterialTheme.colorScheme.error)
        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
        GeoPrimaryButton(text = stringResource(R.string.property_details_retry), onClick = onRetry)
    }
}

@Composable
private fun PropertyEmpty(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(GeoMeNowSpacing.Sp6),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.property_details_empty_title),
            style = GeoMeNowType.HeadingM,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = stringResource(R.string.property_details_empty_body),
            style = GeoMeNowType.Body,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}


@Composable
private fun amenityLabel(key: String): String = when (key.lowercase(Locale.US)) {
    "gym" -> stringResource(R.string.amenity_gym)
    "pool" -> stringResource(R.string.amenity_pool)
    "pet_friendly" -> stringResource(R.string.amenity_pet_friendly)
    "parking" -> stringResource(R.string.amenity_parking)
    "fitness_center" -> stringResource(R.string.amenity_fitness_center)
    "rooftop_pool" -> stringResource(R.string.amenity_rooftop_pool)
    "concierge_24_7" -> stringResource(R.string.amenity_concierge_24_7)
    "pet_spa" -> stringResource(R.string.amenity_pet_spa)
    "high_speed_internet" -> stringResource(R.string.amenity_high_speed_internet)
    else -> key.split('_', '-').joinToString(" ") { word ->
        word.replaceFirstChar { it.titlecase(Locale.getDefault()) }
    }
}

@Composable
private fun priceLabel(price: Money, apiPriceLabel: String? = null): String {
    if (!apiPriceLabel.isNullOrBlank()) return apiPriceLabel
    val amount = NumberFormat.getIntegerInstance(Locale.US).format(price.amount.toLong())
    val symbol = when (price.currency.uppercase(Locale.US)) {
        "USD" -> "$"
        "SAR" -> "SAR "
        "AED" -> "AED "
        "EUR" -> "€"
        "GBP" -> "£"
        else -> if (price.currency.isNotBlank()) "${price.currency} " else "$"
    }
    val periodSuffix = when (price.period?.lowercase(Locale.US)) {
        "month" -> "/mo"
        "year" -> "/yr"
        "week" -> "/wk"
        else -> ""
    }
    return "$symbol$amount$periodSuffix"
}

private fun oneDecimal(value: Double): String = String.format(Locale.US, "%.1f", value)

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun PropertyDetailsPreview() {
    GeoMeNowTheme {
        PropertyDetailsScreen(
            state = PropertyDetailsUiState(property = previewProperty()),
            onBack = {},
            onBackToAr = {},
            onNavigate = {},
            onOpenProperty = {},
            onContactAgent = {},
            onScheduleViewing = {},
            onSave = {},
            onRetry = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun PropertyDetailsDarkPreview() {
    GeoMeNowTheme(darkTheme = true) {
        PropertyDetailsScreen(
            state = PropertyDetailsUiState(property = previewProperty()),
            onBack = {},
            onBackToAr = {},
            onNavigate = {},
            onOpenProperty = {},
            onContactAgent = {},
            onScheduleViewing = {},
            onSave = {},
            onRetry = {}
        )
    }
}

private fun previewProperty() = Property(
    id = "p_riverside_apartment",
    title = "Riverside Apartment",
    address = "124 Water St, Downtown",
    location = GeoLocation(latitude = 40.7061, longitude = -74.0089),
    distanceMeters = 320.0,
    price = Money(amount = 2400.0, currency = "USD", period = "month"),
    priceVsAvgPercent = -2.4,
    beds = 2,
    baths = 1,
    sqft = 860,
    floor = 14,
    verified = true,
    arReady = true,
    description = "Luxury riverside living with Italian cabinetry, oak flooring, and floor-to-ceiling windows overlooking the waterfront.",
    descriptionFullAvailable = true,
    amenities = listOf("gym", "pool", "pet_friendly", "parking"),
    buildingAmenities = listOf("fitness_center", "rooftop_pool", "concierge_24_7", "pet_spa"),
    media = PropertyMedia(imageCount = 12, tour3dUrl = "tour"),
    ai = PropertyAiInsight(
        matchPercent = 92,
        summary = "Great fit! This apartment matches your preference for waterfront views.",
        metrics = listOf(
            PropertyAiMetric("commute", "8 mins to Financial Dist."),
            PropertyAiMetric("connectivity", "Fiber optic up to 200mbps")
        )
    ),
    isSaved = true,
    badges = listOf(PropertyBadge.AR_READY, PropertyBadge.VERIFIED)
)
