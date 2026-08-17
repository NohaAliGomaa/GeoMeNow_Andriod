package com.noha.geomenow.presentation.location

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.noha.geoarlearning.R
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.noha.geoarlearning.data.repository.LocationRepository
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@Composable
fun LocationGateRoute(onLocationReady: () -> Unit) {
    val context = LocalContext.current
    val session = remember(context) { GeoMeNowSession(context) }
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }
    var requesting by remember { mutableStateOf(false) }

    fun resolve() {
        scope.launch {
            requesting = true
            val result = LocationRepository(context.applicationContext).getCurrentLocation()
            result.onSuccess { sample ->
                session.setLocation(sample.point.latitude, sample.point.longitude)
                requesting = false
                error = null
                onLocationReady()
            }.onFailure { e ->
                requesting = false
                error = e.message ?: "Unable to determine your current location."
            }
        }
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
        val fine = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true
        if (fine) resolve() else error = context.getString(R.string.location_gate_error)
    }

    LaunchedEffect(Unit) {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (fine) resolve() else launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }

    Column(Modifier.fillMaxSize().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Icon(Icons.Default.LocationOn, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.padding(bottom = 20.dp).then(Modifier))
        Text(stringResource(R.string.location_gate_title), color = GeoMeNowColors.Neutral900)
        Text(stringResource(R.string.location_gate_body), color = GeoMeNowColors.Neutral600, modifier = Modifier.padding(top = 10.dp, bottom = 20.dp))
        error?.let { Text(it, color = GeoMeNowColors.Error, modifier = Modifier.padding(bottom = 12.dp)) }
        Button(onClick = { launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)) }, enabled = !requesting) {
            Text(if (requesting) stringResource(R.string.location_gate_finding) else stringResource(R.string.location_gate_allow))
        }
    }
}
