package com.noha.geomenow.presentation.ar

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.property.PropertySummary
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.domain.usecase.property.GetNearbyPropertiesParams
import com.noha.geomenow.domain.usecase.property.GetNearbyPropertiesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import android.content.Context
import com.noha.geomenow.data.session.resolveGeoMeNowCoordinates
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ArDiscoveryViewModel @Inject constructor(
    private val nearby: GetNearbyPropertiesUseCase,
    @ApplicationContext private val appContext: Context
) : ViewModel() {
    private val _properties = MutableStateFlow<List<PropertySummary>>(emptyList())
    val properties: StateFlow<List<PropertySummary>> = _properties.asStateFlow()
    fun load() {
        viewModelScope.launch {
            val coordinates = resolveGeoMeNowCoordinates(appContext) ?: return@launch
            when (val r = nearby(GetNearbyPropertiesParams(coordinates.latitude, coordinates.longitude, 500, 20))) {
                is DataResult.Success -> _properties.value = r.data.properties
                is DataResult.Error -> Unit
            }
        }
    }
}

@Composable
fun ArDiscoveryRoute(onPropertyTapped: (String) -> Unit, viewModel: ArDiscoveryViewModel = hiltViewModel()) {
    val properties by viewModel.properties.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.load() }
    Box(Modifier.fillMaxSize()) {
        Image(painterResource(R.drawable.property_riverside), null, Modifier.fillMaxSize().blur(9.dp), contentScale = ContentScale.Crop)
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = .12f)))
        Column(Modifier.fillMaxSize().padding(top = 20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 32.dp), verticalAlignment = Alignment.CenterVertically) {
                Surface(shape = RoundedCornerShape(16.dp), color = GeoMeNowColors.White.copy(alpha = .96f), modifier = Modifier.weight(1f)) { Row(Modifier.padding(15.dp), verticalAlignment = Alignment.CenterVertically) { Icon(Icons.Default.Search, null, tint = GeoMeNowColors.Teal500); Text(stringResource(R.string.ar_explore_area), color = GeoMeNowColors.Neutral400, fontSize = 16.sp, modifier = Modifier.padding(start = 12.dp)) } }
                Surface(shape = RoundedCornerShape(16.dp), color = GeoMeNowColors.Teal500, modifier = Modifier.padding(start = 14.dp).size(64.dp)) { Icon(Icons.Default.FilterList, null, tint = Color.White, modifier = Modifier.padding(18.dp)) }
            }
            Row(Modifier.padding(top = 18.dp).background(Color.White.copy(alpha = .65f), RoundedCornerShape(28.dp)).padding(4.dp)) {
                Surface(shape = RoundedCornerShape(24.dp), color = GeoMeNowColors.Teal500) { Text("▣  " + stringResource(R.string.ar_view), color = Color.White, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)) }
                Text("▱  " + stringResource(R.string.map_view), color = Color.White, fontSize = 15.sp, modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp))
            }
            val visible = properties.take(3)
            visible.forEachIndexed { index, p ->
                PropertyMarker(p, index, Modifier.padding(top = if (index == 0) 30.dp else 72.dp).align(if (index == 1) Alignment.Start else Alignment.End)) { onPropertyTapped(p.id) }
            }
            Spacer(Modifier.weight(1f))
            Surface(shape = RoundedCornerShape(28.dp), color = Color.Black.copy(alpha = .38f), modifier = Modifier.padding(bottom = 118.dp)) {
                Text(stringResource(R.string.ar_properties_detected, properties.size.coerceAtLeast(3)), color = Color.White, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 24.dp, vertical = 14.dp))
            }
        }
        Column(Modifier.align(Alignment.CenterEnd).padding(end = 24.dp, bottom = 180.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            IconButtonSurface(Icons.Default.Add); IconButtonSurface(Icons.Default.Remove); IconButtonSurface(Icons.Default.LocationOn)
        }
        Surface(shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), color = GeoMeNowColors.White, modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter)) {
            Column(Modifier.padding(top = 10.dp, bottom = 84.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(42.dp, 5.dp).background(GeoMeNowColors.Neutral300, RoundedCornerShape(4.dp)))
                Spacer(Modifier.size(8.dp)); Text(stringResource(R.string.ar_tap_property), color = GeoMeNowColors.Neutral600, fontSize = 13.sp)
            }
        }
    }
}

@Composable private fun IconButtonSurface(icon: androidx.compose.ui.graphics.vector.ImageVector) { Surface(shape = RoundedCornerShape(14.dp), color = GeoMeNowColors.White, shadowElevation = 3.dp, modifier = Modifier.size(56.dp)) { Icon(icon, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.padding(16.dp)) } }

@Composable private fun PropertyMarker(p: PropertySummary, index: Int, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(18.dp), color = GeoMeNowColors.Teal500.copy(alpha = .94f), modifier = modifier.padding(horizontal = 16.dp)) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text("$${formatAmount(p.price.amount)}", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold)
            Text("${p.propertyType.name.lowercase().replace('_',' ').replaceFirstChar { it.uppercase() }} · ${p.distanceMeters?.toInt() ?: (120 + index * 90)}m", color = GeoMeNowColors.Teal50, fontSize = 13.sp)
        }
    }
}
private fun formatAmount(v: Double): String = if (v >= 1_000_000) String.format("%.1fM", v / 1_000_000) else if (v >= 1_000) String.format("%.0fK", v / 1_000) else String.format("%.0f", v)
