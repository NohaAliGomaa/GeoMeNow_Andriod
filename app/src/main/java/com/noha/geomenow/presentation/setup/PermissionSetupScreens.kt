package com.noha.geomenow.presentation.setup

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import com.noha.geoarlearning.R
import com.noha.geoarlearning.data.repository.LocationRepository
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoSecondaryButton
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import kotlinx.coroutines.launch

@Composable
internal fun CameraPermissionSetup(onContinue: () -> Unit, onBack: () -> Unit) {
    RuntimePermissionPage(
        step = 1,
        label = R.string.perm_camera_label,
        art = R.drawable.setup_art_camera,
        badge = R.string.perm_camera_badge,
        title = R.string.perm_camera_title,
        body = R.string.perm_camera_body,
        unlockTitle = R.string.setup_what_you_unlock,
        unlock1 = R.string.perm_camera_unlock_1 to GeoIcons.ViewInAr,
        unlock2 = R.string.perm_camera_unlock_2 to GeoIcons.Budget,
        howTitle = R.string.setup_how_camera,
        how = listOf(
            Triple(GeoIcons.Camera, R.string.perm_camera_how_1_title, R.string.perm_camera_how_1_body),
            Triple(GeoIcons.VisibilityOff, R.string.perm_camera_how_2_title, R.string.perm_camera_how_2_body)
        ),
        privacy = R.string.perm_camera_privacy,
        allowLabel = R.string.perm_allow_camera,
        allowIcon = GeoIcons.Camera,
        permission = Manifest.permission.CAMERA,
        isLocation = false,
        onContinue = onContinue,
        onBack = onBack
    )
}

@Composable
internal fun LocationPermissionSetup(onContinue: () -> Unit, onBack: () -> Unit) {
    RuntimePermissionPage(
        step = 2,
        label = R.string.perm_location_label,
        art = R.drawable.setup_art_gps,
        badge = R.string.perm_location_badge,
        title = R.string.perm_location_title,
        body = R.string.perm_location_body,
        unlockTitle = R.string.setup_what_you_unlock,
        unlock1 = R.string.perm_location_unlock_1 to GeoIcons.Home,
        unlock2 = R.string.perm_location_unlock_2 to GeoIcons.Navigate,
        howTitle = R.string.setup_how_location,
        how = listOf(
            Triple(GeoIcons.Place, R.string.perm_location_how_1_title, R.string.perm_location_how_1_body),
            Triple(GeoIcons.ViewInAr, R.string.perm_location_how_2_title, R.string.perm_location_how_2_body)
        ),
        privacy = R.string.perm_location_privacy,
        allowLabel = R.string.perm_allow_location,
        allowIcon = GeoIcons.Location,
        permission = Manifest.permission.ACCESS_FINE_LOCATION,
        isLocation = true,
        onContinue = onContinue,
        onBack = onBack
    )
}

@Composable
internal fun VpsPermissionSetup(onContinue: () -> Unit, onBack: () -> Unit) {
    PermissionPageChrome(
        step = 3,
        label = stringResource(R.string.perm_vps_label),
        art = R.drawable.setup_art_vps,
        badge = stringResource(R.string.perm_vps_badge),
        title = stringResource(R.string.perm_vps_title),
        body = stringResource(R.string.perm_vps_body),
        error = null,
        primary = stringResource(R.string.perm_next),
        primaryIcon = GeoIcons.Forward,
        onPrimary = onContinue
    ) {
        UnlockRow(
            stringResource(R.string.setup_what_you_unlock),
            stringResource(R.string.perm_vps_unlock_1) to GeoIcons.ViewInAr,
            stringResource(R.string.perm_vps_unlock_2) to GeoIcons.Apartment
        )
        HowList(
            stringResource(R.string.setup_how_vps),
            listOf(
                Triple("1", stringResource(R.string.perm_vps_how_1_title), stringResource(R.string.perm_vps_how_1_body)),
                Triple("2", stringResource(R.string.perm_vps_how_2_title), stringResource(R.string.perm_vps_how_2_body)),
                Triple("3", stringResource(R.string.perm_vps_how_3_title), stringResource(R.string.perm_vps_how_3_body))
            )
        )
        PrivacyBanner(stringResource(R.string.perm_vps_privacy_title) + " " + stringResource(R.string.perm_vps_privacy_body))
    }
}

@Composable
internal fun SetupCompletionRoute(onLaunchAr: () -> Unit, onGoHome: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val vm: SetupCompletionViewModel = hiltViewModel()
    var error by remember { mutableStateOf<String?>(null) }
    val finish: (() -> Unit) -> Unit = { dest -> vm.save(context, dest) { error = it } }

    PermissionPageChrome(
        step = 4,
        label = stringResource(R.string.perm_ready_label),
        art = R.drawable.setup_art_success,
        badge = stringResource(R.string.perm_ready_badge),
        title = stringResource(R.string.perm_ready_title),
        body = stringResource(R.string.perm_ready_body),
        error = error,
        primary = stringResource(R.string.perm_launch_ar),
        primaryIcon = GeoIcons.ViewInAr,
        onPrimary = { finish(onLaunchAr) },
        secondary = stringResource(R.string.perm_go_home),
        onSecondary = { finish(onGoHome) },
        footer = stringResource(R.string.perm_manage_settings)
    ) {
        Text(stringResource(R.string.perm_checklist), color = GeoMeNowColors.Neutral600, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Column(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(GeoMeNowColors.Neutral50)
                .padding(12.dp)
        ) {
            ChecklistRow(GeoIcons.Camera, R.string.perm_check_camera, R.string.perm_check_camera_sub)
            ChecklistRow(GeoIcons.Location, R.string.perm_check_gps, R.string.perm_check_gps_sub)
            ChecklistRow(GeoIcons.Explore, R.string.perm_check_vps, R.string.perm_check_vps_sub)
            ChecklistRow(GeoIcons.ViewInAr, R.string.perm_check_ar, R.string.perm_check_ar_sub)
            ChecklistRow(GeoIcons.Walk, R.string.perm_check_street, R.string.perm_check_street_sub, last = true)
        }
        Spacer(Modifier.height(12.dp))
        PrivacyBanner(stringResource(R.string.perm_ready_privacy))
    }
}

@Composable
private fun RuntimePermissionPage(
    step: Int,
    @StringRes label: Int,
    @DrawableRes art: Int,
    @StringRes badge: Int,
    @StringRes title: Int,
    @StringRes body: Int,
    @StringRes unlockTitle: Int,
    unlock1: Pair<Int, ImageVector>,
    unlock2: Pair<Int, ImageVector>,
    @StringRes howTitle: Int,
    how: List<Triple<ImageVector, Int, Int>>,
    @StringRes privacy: Int,
    @StringRes allowLabel: Int,
    allowIcon: ImageVector,
    permission: String,
    isLocation: Boolean,
    onContinue: () -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val session = remember(context) { GeoMeNowSession(context) }
    val scope = rememberCoroutineScope()
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED)
    }
    var error by remember { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        val cameraGranted = result[Manifest.permission.CAMERA] == true
        val fineGranted = result[Manifest.permission.ACCESS_FINE_LOCATION] == true
        val coarseGranted = result[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        granted = if (isLocation) fineGranted else cameraGranted
        if (isLocation && !fineGranted && coarseGranted) {
            error = context.getString(R.string.perm_precise_required)
        } else if (!granted) {
            error = context.getString(R.string.setup_permission_required)
        } else {
            error = null
            if (isLocation) scope.launch {
                LocationRepository(context.applicationContext).getCurrentLocation()
                    .onSuccess { session.setLocation(it.point.latitude, it.point.longitude) }
                    .onFailure {
                        error = context.getString(R.string.perm_location_unavailable)
                        granted = false
                    }
            }
        }
    }
    val request = {
        if (isLocation) {
            launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        } else {
            launcher.launch(arrayOf(Manifest.permission.CAMERA))
        }
    }

    PermissionPageChrome(
        step = step,
        label = stringResource(label),
        art = art,
        badge = stringResource(badge),
        title = stringResource(title),
        body = stringResource(body),
        error = error,
        primary = if (granted) stringResource(R.string.setup_continue) else stringResource(allowLabel),
        primaryIcon = if (granted) GeoIcons.Forward else allowIcon,
        onPrimary = { if (granted) onContinue() else request() }
    ) {
        UnlockRow(stringResource(unlockTitle), stringResource(unlock1.first) to unlock1.second, stringResource(unlock2.first) to unlock2.second)
        HowIconList(stringResource(howTitle), how.map { Triple(it.first, stringResource(it.second), stringResource(it.third)) })
        PrivacyBanner(stringResource(privacy))
    }
}

@Composable
private fun PermissionPageChrome(
    step: Int,
    label: String,
    @DrawableRes art: Int,
    badge: String,
    title: String,
    body: String,
    error: String?,
    primary: String,
    primaryIcon: ImageVector,
    onPrimary: () -> Unit,
    secondary: String? = null,
    onSecondary: (() -> Unit)? = null,
    footer: String? = null,
    extra: @Composable () -> Unit
) {
    Column(Modifier.fillMaxSize().background(GeoMeNowColors.White)) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painterResource(R.drawable.geomenow_logo),
                stringResource(R.string.home_logo_content_description),
                Modifier.height(44.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.perm_step_badge, step),
                color = GeoMeNowColors.Teal700,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(GeoMeNowColors.Teal50)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.perm_step_of, step), color = GeoMeNowColors.Neutral600, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Text(label, color = GeoMeNowColors.Teal500, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                repeat(4) { index ->
                    Box(
                        Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp))
                            .background(if (index < step) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral200)
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Image(
                painterResource(art),
                contentDescription = null,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(188.dp)
                    .clip(RoundedCornerShape(20.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(14.dp))
            Text(
                badge,
                color = GeoMeNowColors.Teal700,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(GeoMeNowColors.Teal50)
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(title, color = GeoMeNowColors.Teal900, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 30.sp)
            Spacer(Modifier.height(8.dp))
            Text(body, color = GeoMeNowColors.Neutral600, fontSize = 14.sp, lineHeight = 20.sp)
            Spacer(Modifier.height(16.dp))
            extra()
            if (error != null) {
                Text(error, color = GeoMeNowColors.Error, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
            }
            Spacer(Modifier.height(12.dp))
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            GeoPrimaryButton(text = primary, onClick = onPrimary, leadingIcon = primaryIcon, trailingIcon = GeoIcons.Forward)
            if (secondary != null && onSecondary != null) {
                Spacer(Modifier.height(8.dp))
                GeoSecondaryButton(text = secondary, onClick = onSecondary, leadingIcon = GeoIcons.Home, trailingIcon = GeoIcons.Forward)
            }
            if (footer != null) {
                Text(footer, color = GeoMeNowColors.Neutral500, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun UnlockRow(title: String, first: Pair<String, ImageVector>, second: Pair<String, ImageVector>) {
    Text(title, color = GeoMeNowColors.Neutral600, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        UnlockCard(first.first, first.second, Modifier.weight(1f))
        UnlockCard(second.first, second.second, Modifier.weight(1f))
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
private fun UnlockCard(label: String, icon: ImageVector, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(14.dp))
            .border(1.dp, GeoMeNowColors.Neutral200, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Box(Modifier.size(32.dp).clip(CircleShape).background(GeoMeNowColors.Teal50), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, fontWeight = FontWeight.SemiBold, color = GeoMeNowColors.Neutral900, fontSize = 13.sp)
    }
}

@Composable
private fun HowIconList(title: String, items: List<Triple<ImageVector, String, String>>) {
    Text(title, color = GeoMeNowColors.Neutral600, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    items.forEachIndexed { index, item ->
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 8.dp)) {
            Box(Modifier.size(32.dp).clip(CircleShape).background(GeoMeNowColors.Teal50), contentAlignment = Alignment.Center) {
                Icon(item.first, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(16.dp))
            }
            Column(Modifier.padding(start = 10.dp)) {
                Text(item.second, fontWeight = FontWeight.Bold, color = GeoMeNowColors.Neutral900, fontSize = 14.sp)
                Text(item.third, color = GeoMeNowColors.Neutral600, fontSize = 13.sp)
            }
        }
        if (index != items.lastIndex) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(GeoMeNowColors.Neutral200))
        }
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun HowList(title: String, items: List<Triple<String, String, String>>) {
    Text(title, color = GeoMeNowColors.Neutral600, fontSize = 11.sp, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    items.forEachIndexed { index, item ->
        Row(verticalAlignment = Alignment.Top, modifier = Modifier.padding(vertical = 8.dp)) {
            Box(
                Modifier.size(24.dp).clip(CircleShape).background(GeoMeNowColors.Teal500),
                contentAlignment = Alignment.Center
            ) {
                Text(item.first, color = GeoMeNowColors.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.padding(start = 10.dp)) {
                Text(item.second, fontWeight = FontWeight.Bold, color = GeoMeNowColors.Neutral900, fontSize = 14.sp)
                Text(item.third, color = GeoMeNowColors.Neutral600, fontSize = 13.sp)
            }
        }
        if (index != items.lastIndex) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(GeoMeNowColors.Neutral200))
        }
    }
    Spacer(Modifier.height(12.dp))
}

@Composable
private fun PrivacyBanner(text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GeoMeNowColors.Teal50)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(GeoIcons.Shield, null, tint = GeoMeNowColors.Teal700, modifier = Modifier.size(20.dp))
        Text(text, color = GeoMeNowColors.Teal900, fontSize = 13.sp, modifier = Modifier.padding(start = 10.dp))
    }
}

@Composable
private fun ChecklistRow(icon: ImageVector, @StringRes title: Int, @StringRes sub: Int, last: Boolean = false) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 8.dp)) {
        Box(Modifier.size(32.dp).clip(CircleShape).background(GeoMeNowColors.Teal50), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(16.dp))
        }
        Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
            Text(stringResource(title), fontWeight = FontWeight.SemiBold, color = GeoMeNowColors.Neutral900, fontSize = 14.sp)
            Text(stringResource(sub), color = GeoMeNowColors.Neutral500, fontSize = 12.sp)
        }
        Icon(GeoIcons.Success, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(20.dp))
    }
    if (!last) Box(Modifier.fillMaxWidth().height(1.dp).background(GeoMeNowColors.Neutral200))
}
