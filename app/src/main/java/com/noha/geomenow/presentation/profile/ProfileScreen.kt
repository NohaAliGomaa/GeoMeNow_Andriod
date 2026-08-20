package com.noha.geomenow.presentation.profile

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.user.BudgetRange
import com.noha.geoarlearning.domain.geomenow.model.user.Membership
import com.noha.geoarlearning.domain.geomenow.model.user.PermissionStatus
import com.noha.geoarlearning.domain.geomenow.model.user.TransactionMode
import com.noha.geoarlearning.domain.geomenow.model.user.User
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geomenow.designsystem.component.GeoCard
import com.noha.geomenow.designsystem.component.GeoPullToRefresh
import com.noha.geomenow.designsystem.component.GeoStatusChip
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoChipTone
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowTheme
import com.noha.geomenow.designsystem.theme.GeoMeNowType
import com.noha.geomenow.presentation.common.PropertyImageResolver
import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

@Composable
fun ProfileRoute(
    onOpenSaved: () -> Unit,
    onOpenArHistory: () -> Unit,
    onEditPreferences: () -> Unit,
    onOpenBudget: () -> Unit,
    onOpenAreas: () -> Unit,
    onOpenInterests: () -> Unit,
    onLoggedOut: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenPrivacy: () -> Unit = {},
    onOpenHelp: () -> Unit = {},
    onOpenContact: () -> Unit = {},
    viewModel: ProfileViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showLanguage by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showEditName by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    var showAvatarActions by androidx.compose.runtime.remember { androidx.compose.runtime.mutableStateOf(false) }
    val snackbarHostState = androidx.compose.runtime.remember { SnackbarHostState() }
    val context = LocalContext.current
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val resolver = context.contentResolver
        val mimeType = resolver.getType(uri)
        val name = resolver.query(uri, null, null, null, null)?.use { cursor ->
            val index = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            if (cursor.moveToFirst() && index >= 0) cursor.getString(index) else null
        } ?: "avatar"
        val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return@rememberLauncherForActivityResult
        viewModel.uploadAvatar(name, bytes, mimeType)
    }

    LaunchedEffect(state.loggedOut) {
        if (state.loggedOut) onLoggedOut()
    }

    LaunchedEffect(state.errorMessage, state.user) {
        val message = state.errorMessage
        if (!message.isNullOrBlank() && state.user != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.consumeError()
        }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.refreshCounts()
        onPauseOrDispose { }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ProfileScreen(
            state = state,
            onRetry = viewModel::load,
            onEditAvatar = { showAvatarActions = true },
            onEditPreferences = onEditPreferences,
            onOpenBudget = onOpenBudget,
            onOpenAreas = onOpenAreas,
            onOpenInterests = onOpenInterests,
            onOpenSaved = onOpenSaved,
            onOpenArHistory = onOpenArHistory,
            onOpenLanguage = { showLanguage = true },
            onEditName = { showEditName = true },
            onOpenPrivacy = onOpenPrivacy,
            onOpenHelp = onOpenHelp,
            onOpenContact = onOpenContact,
            onLogout = viewModel::onLogout,
            onOpenNotifications = onOpenNotifications
        )
        if (state.isSavingProfile) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = GeoMeNowColors.Teal500)
            }
        }
        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
    }

    if (showLanguage) {
        AlertDialog(
            onDismissRequest = { showLanguage = false },
            title = { Text(stringResource(R.string.profile_language)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    TextButton(onClick = {
                        viewModel.onLanguageSelected("en-US")
                        showLanguage = false
                    }) { Text(stringResource(R.string.profile_language_english)) }
                    TextButton(onClick = {
                        viewModel.onLanguageSelected("ar")
                        showLanguage = false
                    }) { Text(stringResource(R.string.profile_language_arabic)) }
                }
            },
            confirmButton = { TextButton(onClick = { showLanguage = false }) { Text(stringResource(android.R.string.cancel)) } }
        )
    }

    if (showEditName && state.user != null && !state.isGuest) {
        var draftName by androidx.compose.runtime.remember(state.user?.fullName) {
            androidx.compose.runtime.mutableStateOf(state.user?.fullName.orEmpty())
        }
        AlertDialog(
            onDismissRequest = { showEditName = false },
            title = { Text(stringResource(R.string.profile_edit_name_title)) },
            text = {
                OutlinedTextField(
                    value = draftName,
                    onValueChange = { draftName = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.profile_name_label)) }
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.saveDisplayName(draftName)
                        showEditName = false
                    },
                    enabled = draftName.trim().isNotEmpty() && !state.isSavingProfile
                ) {
                    Text(stringResource(R.string.profile_edit_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditName = false }) {
                    Text(stringResource(R.string.profile_edit_cancel))
                }
            }
        )
    }

    val avatarUser = state.user
    if (showAvatarActions && avatarUser != null && !state.isGuest) {
        AlertDialog(
            onDismissRequest = { showAvatarActions = false },
            title = { Text(stringResource(R.string.profile_edit_avatar)) },
            text = { Text(stringResource(R.string.profile_avatar_actions_body)) },
            confirmButton = {
                TextButton(onClick = {
                    showAvatarActions = false
                    avatarPicker.launch(arrayOf("image/jpeg", "image/png", "image/webp"))
                }) {
                    Text(stringResource(R.string.profile_upload_photo))
                }
            },
            dismissButton = {
                Column {
                    if (!avatarUser.avatarUrl.isNullOrBlank()) {
                        TextButton(onClick = {
                            showAvatarActions = false
                            viewModel.removeAvatar()
                        }) {
                            Text(stringResource(R.string.profile_remove_photo))
                        }
                    }
                    TextButton(onClick = { showAvatarActions = false }) {
                        Text(stringResource(R.string.profile_edit_cancel))
                    }
                }
            }
        )
    }
}

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onRetry: () -> Unit,
    onEditAvatar: () -> Unit,
    onEditPreferences: () -> Unit,
    onOpenBudget: () -> Unit,
    onOpenAreas: () -> Unit,
    onOpenInterests: () -> Unit,
    onOpenSaved: () -> Unit,
    onOpenArHistory: () -> Unit,
    onOpenLanguage: () -> Unit,
    onEditName: () -> Unit,
    onOpenPrivacy: () -> Unit,
    onOpenHelp: () -> Unit,
    onOpenContact: () -> Unit,
    onLogout: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val packageName = context.packageName
    val user = state.user

    GeoPullToRefresh(
        isRefreshing = state.isLoading && user != null,
        onRefresh = onRetry,
        modifier = modifier.background(GeoMeNowColors.Neutral100)
    ) {
    if (state.isLoading && user == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = GeoMeNowColors.Teal500)
        }
        return@GeoPullToRefresh
    }

    if (user == null) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            ProfileError(
                message = state.errorMessage
                    ?: stringResource(R.string.profile_error_generic),
                onRetry = onRetry
            )
        }
        return@GeoPullToRefresh
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        ProfileHero(
            user = user,
            isGuest = state.isGuest,
            gpsActive = state.gpsActive,
            onEditAvatar = onEditAvatar,
            onEditName = onEditName,
            onSignIn = onLogout
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = GeoMeNowSpacing.ScreenHorizontal)
                .padding(top = GeoMeNowSpacing.Sp5, bottom = GeoMeNowSpacing.Sp8),
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4)
        ) {
            if (!state.isCorporatePortal) {
                PreferencesSection(
                    preferences = state.preferences,
                    onEdit = onEditPreferences,
                    onOpenBudget = onOpenBudget,
                    onOpenAreas = onOpenAreas,
                    onOpenInterests = onOpenInterests
                )
            }
            QuickAccessSection(
                savedCount = state.savedCount,
                arSessionsCount = state.arSessionsCount,
                onOpenSaved = onOpenSaved,
                onOpenArHistory = onOpenArHistory,
                onOpenNotifications = onOpenNotifications
            )
            PermissionsSection(
                permissions = state.permissions,
                onOpenSystemSettings = {
                    context.startActivity(
                        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", packageName, null)
                        }
                    )
                }
            )
            AppSettingsSection(
                locale = state.locale,
                onOpenLanguage = onOpenLanguage,
                onOpenPrivacy = onOpenPrivacy
            )
            SupportSection(
                onOpenHelp = onOpenHelp,
                onOpenContact = onOpenContact
            )
            GeoCard(
                contentPadding = PaddingValues(vertical = GeoMeNowSpacing.Sp1),
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                ProfileRow(
                    icon = if (state.isGuest) GeoIcons.Person else GeoIcons.Logout,
                    title = stringResource(
                        if (state.isGuest) R.string.auth_sign_in else R.string.profile_logout
                    ),
                    subtitle = stringResource(
                        if (state.isGuest) R.string.profile_sign_in_cta else R.string.profile_logout_subtitle
                    ),
                    onClick = onLogout,
                    titleColor = if (state.isGuest) GeoMeNowColors.Teal700 else GeoMeNowColors.Error,
                    iconTint = if (state.isGuest) GeoMeNowColors.Teal500 else GeoMeNowColors.Error,
                    enabled = !state.isLoggingOut,
                    showChevron = false
                )
            }
            Text(
                text = stringResource(R.string.profile_version_footer),
                style = GeoMeNowType.Caption,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = GeoMeNowSpacing.Sp2),
                textAlign = TextAlign.Center
            )
        }
    }
    }
}

@Composable
private fun ProfileHero(
    user: User,
    isGuest: Boolean,
    gpsActive: Boolean,
    onEditAvatar: () -> Unit,
    onEditName: () -> Unit,
    onSignIn: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(GeoMeNowColors.Teal500)
            .padding(horizontal = GeoMeNowSpacing.ScreenHorizontal)
            .padding(top = GeoMeNowSpacing.Sp4, bottom = GeoMeNowSpacing.Sp6)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.geomenow_logo),
                contentDescription = stringResource(R.string.profile_logo_content_description),
                modifier = Modifier.height(36.dp),
                contentScale = ContentScale.Fit
            )
            if (gpsActive) {
                GeoStatusChip(
                    label = stringResource(R.string.profile_gps_active),
                    tone = GeoChipTone.Success,
                    leadingIcon = GeoIcons.Check
                )
            }
        }

        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp5))

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(contentAlignment = Alignment.BottomEnd) {
                ProfileAvatar(
                    name = if (isGuest) stringResource(R.string.profile_guest_name) else user.fullName,
                    avatarUrl = if (isGuest) null else user.avatarUrl,
                    modifier = Modifier.size(96.dp)
                )
                if (!isGuest) {
                    val editAvatarCd = stringResource(R.string.profile_edit_avatar)
                    Surface(
                        onClick = onEditAvatar,
                        shape = CircleShape,
                        color = GeoMeNowColors.Teal700,
                        modifier = Modifier
                            .size(32.dp)
                            .semantics {
                                contentDescription = editAvatarCd
                                role = Role.Button
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                            Icon(
                                imageVector = GeoIcons.Edit,
                                contentDescription = null,
                                tint = GeoMeNowColors.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isGuest) stringResource(R.string.profile_guest_name) else user.fullName,
                    style = GeoMeNowType.HeadingM,
                    color = GeoMeNowColors.White
                )
                if (!isGuest) {
                    Surface(
                        onClick = onEditName,
                        shape = CircleShape,
                        color = Color.Transparent
                    ) {
                        Icon(
                            imageVector = GeoIcons.Edit,
                            contentDescription = stringResource(R.string.profile_edit_name_title),
                            tint = GeoMeNowColors.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
            Text(
                text = if (isGuest) {
                    stringResource(R.string.profile_guest_subtitle)
                } else {
                    user.email
                },
                style = GeoMeNowType.Body,
                color = GeoMeNowColors.White.copy(alpha = 0.9f)
            )

            Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))

            Row(horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
                if (isGuest) {
                    MembershipBadge(
                        label = stringResource(R.string.profile_guest_badge),
                        icon = GeoIcons.Person
                    )
                } else if (user.membership?.tier.equals("premium", ignoreCase = true)) {
                    MembershipBadge(
                        label = stringResource(R.string.profile_premium_member),
                        icon = GeoIcons.Diamond
                    )
                }
                if (!isGuest) {
                    user.membership?.memberSince?.takeIf { it.isNotBlank() }?.let { since ->
                        MembershipBadge(
                            label = stringResource(R.string.profile_member_since, yearFrom(since)),
                            icon = GeoIcons.Calendar
                        )
                    }
                }
            }

            if (isGuest) {
                Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
                Surface(
                    onClick = onSignIn,
                    shape = GeoMeNowShapes.Pill,
                    color = GeoMeNowColors.White
                ) {
                    Text(
                        text = stringResource(R.string.auth_sign_in),
                        color = GeoMeNowColors.Teal700,
                        style = GeoMeNowType.Button,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatar(
    name: String,
    avatarUrl: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val initials = name
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "?" }

    val avatarCd = stringResource(R.string.profile_avatar_content_description, name)
    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(GeoMeNowColors.Teal300)
            .semantics { contentDescription = avatarCd },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = GeoMeNowType.HeadingM,
            color = GeoMeNowColors.Teal900
        )
        if (!avatarUrl.isNullOrBlank()) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(PropertyImageResolver.networkUrlOrNull(avatarUrl) ?: avatarUrl)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
    }
}

@Composable
private fun MembershipBadge(label: String, icon: ImageVector) {
    Surface(
        shape = GeoMeNowShapes.Pill,
        color = GeoMeNowColors.White
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = GeoMeNowColors.Teal500,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = GeoMeNowType.Label,
                color = GeoMeNowColors.Teal500
            )
        }
    }
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun PreferencesSection(
    preferences: UserPreferences?,
    onEdit: () -> Unit,
    onOpenBudget: () -> Unit,
    onOpenAreas: () -> Unit,
    onOpenInterests: () -> Unit
) {
    ProfileSectionCard(
        title = stringResource(R.string.profile_preferences_title),
        subtitle = stringResource(R.string.profile_preferences_subtitle),
        actionLabel = stringResource(R.string.profile_edit),
        onAction = onEdit
    ) {
        ProfileRow(
            icon = GeoIcons.Budget,
            title = stringResource(R.string.profile_budget),
            subtitle = formatBudget(preferences?.budget),
            onClick = onOpenBudget
        )
        ProfileDivider()
        ProfileRow(
            icon = GeoIcons.Map,
            title = stringResource(R.string.profile_preferred_areas),
            onClick = onOpenAreas,
            trailing = {
                androidx.compose.foundation.layout.FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    (preferences?.preferredAreas.orEmpty()).take(3).forEach { area ->
                        AreaChip(preferredAreaLabel(area))
                    }
                }
            }
        )
        ProfileDivider()
        ProfileRow(
            icon = GeoIcons.Handshake,
            title = stringResource(R.string.profile_interested_in),
            subtitle = stringResource(R.string.profile_interested_in_subtitle),
            onClick = onOpenInterests,
            trailing = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    preferences?.transactionModes.orEmpty().forEach { mode ->
                        ModeChip(mode)
                    }
                }
            }
        )
    }
}

@Composable
private fun QuickAccessSection(
    savedCount: Int,
    arSessionsCount: Int,
    onOpenSaved: () -> Unit,
    onOpenArHistory: () -> Unit,
    onOpenNotifications: () -> Unit = {}
) {
    ProfileSectionCard(title = stringResource(R.string.profile_quick_access_title)) {
        ProfileRow(
            icon = GeoIcons.FavoriteFilled,
            title = stringResource(R.string.profile_saved_properties),
            subtitle = stringResource(R.string.profile_saved_properties_count, savedCount),
            onClick = onOpenSaved,
            badgeCount = savedCount
        )
        ProfileDivider()
        ProfileRow(
            icon = GeoIcons.Camera,
            title = stringResource(R.string.profile_ar_history),
            subtitle = stringResource(R.string.profile_ar_history_count, arSessionsCount),
            onClick = onOpenArHistory,
            badgeCount = arSessionsCount
        )
        ProfileDivider()
        ProfileRow(
            icon = GeoIcons.Notifications,
            title = stringResource(R.string.notifications_title),
            onClick = onOpenNotifications
        )
    }
}

@Composable
private fun PermissionsSection(
    permissions: ProfilePermissionUi,
    onOpenSystemSettings: () -> Unit
) {
    ProfileSectionCard(title = stringResource(R.string.profile_permissions_title)) {
        ProfileRow(
            icon = GeoIcons.Camera,
            title = stringResource(R.string.profile_camera_access),
            subtitle = stringResource(R.string.profile_camera_access_subtitle),
            onClick = onOpenSystemSettings,
            trailing = {
                StatusLabel(permissionStatusLabel(permissions.cameraStatus))
            },
            showChevron = false
        )
        ProfileDivider()
        ProfileRow(
            icon = GeoIcons.Location,
            title = stringResource(R.string.profile_location_access),
            subtitle = stringResource(R.string.profile_location_access_subtitle),
            onClick = onOpenSystemSettings,
            trailing = {
                StatusLabel(permissionStatusLabel(permissions.locationStatus))
            },
            showChevron = false
        )
    }
}

@Composable
private fun AppSettingsSection(
    locale: String,
    onOpenLanguage: () -> Unit,
    onOpenPrivacy: () -> Unit
) {
    ProfileSectionCard(title = stringResource(R.string.profile_settings_title)) {
        ProfileRow(
            icon = GeoIcons.Globe,
            title = stringResource(R.string.profile_language),
            subtitle = localeDisplayName(locale),
            onClick = onOpenLanguage
        )
        ProfileDivider()
        ProfileRow(
            icon = GeoIcons.Shield,
            title = stringResource(R.string.profile_privacy),
            subtitle = stringResource(R.string.profile_privacy_subtitle),
            onClick = onOpenPrivacy
        )
    }
}

@Composable
private fun SupportSection(
    onOpenHelp: () -> Unit,
    onOpenContact: () -> Unit
) {
    ProfileSectionCard(title = stringResource(R.string.profile_support_title)) {
        ProfileRow(
            icon = GeoIcons.Help,
            title = stringResource(R.string.profile_help),
            subtitle = stringResource(R.string.profile_help_subtitle),
            onClick = onOpenHelp
        )
        ProfileDivider()
        ProfileRow(
            icon = GeoIcons.Headset,
            title = stringResource(R.string.profile_contact),
            subtitle = stringResource(R.string.profile_contact_subtitle),
            onClick = onOpenContact
        )
    }
}

@Composable
private fun ProfileSectionCard(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    GeoCard(
        contentPadding = PaddingValues(vertical = GeoMeNowSpacing.Sp3),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = GeoMeNowSpacing.Sp4)
                .padding(bottom = GeoMeNowSpacing.Sp2),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = GeoMeNowType.HeadingS,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = GeoMeNowType.Caption,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (actionLabel != null && onAction != null) {
                TextButton(onClick = onAction) {
                    Icon(
                        imageVector = GeoIcons.Edit,
                        contentDescription = null,
                        tint = GeoMeNowColors.Teal500,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = actionLabel,
                        style = GeoMeNowType.Label,
                        color = GeoMeNowColors.Teal500
                    )
                }
            }
        }
        content()
    }
}

@Composable
private fun ProfileRow(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    titleColor: Color = GeoMeNowColors.Neutral900,
    iconTint: Color = GeoMeNowColors.Teal500,
    badgeCount: Int? = null,
    trailing: (@Composable () -> Unit)? = null,
    showChevron: Boolean = true,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = GeoMeNowSpacing.Sp4, vertical = GeoMeNowSpacing.Sp3),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = CircleShape,
            color = GeoMeNowColors.Teal50,
            modifier = Modifier.size(40.dp)
        ) {
            Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
        Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp3))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = GeoMeNowType.BodyEmphasized,
                color = titleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = GeoMeNowType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailing != null) {
                Spacer(modifier = Modifier.height(6.dp))
                trailing()
            }
        }
        if (badgeCount != null) {
            Surface(
                shape = GeoMeNowShapes.Pill,
                color = GeoMeNowColors.Teal50
            ) {
                Text(
                    text = badgeCount.toString(),
                    style = GeoMeNowType.Label,
                    color = GeoMeNowColors.Teal500,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
            Spacer(modifier = Modifier.width(GeoMeNowSpacing.Sp2))
        }
        if (showChevron) {
            Icon(
                imageVector = GeoIcons.ChevronRight,
                contentDescription = null,
                tint = GeoMeNowColors.Neutral400,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun ProfileDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(horizontal = GeoMeNowSpacing.Sp4),
        color = MaterialTheme.colorScheme.outlineVariant
    )
}

@Composable
private fun preferredAreaLabel(area: String): String = when (area.lowercase(Locale.US).replace('_', ' ')) {
    "near me" -> stringResource(R.string.profile_edit_near_me)
    "downtown" -> stringResource(R.string.setup_area_downtown_dubai)
    "downtown dubai" -> stringResource(R.string.setup_area_downtown_dubai)
    "al barsha" -> stringResource(R.string.setup_area_al_barsha)
    "palm", "palm jumeirah" -> stringResource(R.string.setup_area_palm)
    "jvc" -> stringResource(R.string.setup_area_jvc)
    "quiet neighborhood", "quiet" -> stringResource(R.string.profile_edit_quiet)
    "near transit", "transit" -> stringResource(R.string.profile_edit_transit)
    "waterfront" -> stringResource(R.string.profile_edit_waterfront)
    else -> area
}

@Composable
private fun AreaChip(label: String) {
    Surface(
        shape = GeoMeNowShapes.Pill,
        color = GeoMeNowColors.Teal50
    ) {
        Text(
            text = label,
            style = GeoMeNowType.Label,
            color = GeoMeNowColors.Teal500,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun ModeChip(mode: TransactionMode) {
    val (label, tone) = when (mode) {
        TransactionMode.BUY -> stringResource(R.string.profile_mode_buy) to GeoChipTone.Teal
        TransactionMode.RENT -> stringResource(R.string.profile_mode_rent) to GeoChipTone.Ai
        TransactionMode.COMMERCIAL -> stringResource(R.string.profile_mode_commercial) to GeoChipTone.Neutral
        TransactionMode.NEW_PROJECTS -> stringResource(R.string.profile_mode_new_projects) to GeoChipTone.Neutral
    }
    GeoStatusChip(label = label, tone = tone)
}

@Composable
private fun StatusLabel(text: String) {
    Text(
        text = text,
        style = GeoMeNowType.Label,
        color = GeoMeNowColors.OnSuccess
    )
}

@Composable
private fun localeDisplayName(locale: String): String = when {
    locale.equals("ar", ignoreCase = true) || locale.startsWith("ar-") ->
        stringResource(R.string.profile_language_arabic)
    locale.startsWith("en", ignoreCase = true) ->
        stringResource(R.string.profile_language_english)
    else -> locale
}

@Composable
private fun ProfileError(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(GeoMeNowSpacing.Sp6),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = message,
            style = GeoMeNowType.Body,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp3))
        TextButton(onClick = onRetry) {
            Text(stringResource(R.string.profile_retry))
        }
    }
}

@Composable
private fun permissionStatusLabel(status: PermissionStatus): String = when (status) {
    PermissionStatus.ALLOWED -> stringResource(R.string.profile_permission_allowed)
    PermissionStatus.ALWAYS -> stringResource(R.string.profile_permission_always)
    PermissionStatus.WHILE_USING -> stringResource(R.string.profile_permission_while_using)
    PermissionStatus.DENIED -> stringResource(R.string.profile_permission_denied)
    PermissionStatus.NOT_DETERMINED -> stringResource(R.string.profile_permission_not_determined)
}

private fun yearFrom(isoDate: String): String =
    isoDate.take(4).ifBlank { isoDate }

@Composable
private fun formatBudget(budget: BudgetRange?): String {
    if (budget == null) return "—"
    val formatter = NumberFormat.getCurrencyInstance(Locale.getDefault()).apply {
        maximumFractionDigits = 0
        try {
            currency = Currency.getInstance(budget.currency)
        } catch (_: Exception) {
            // keep USD default
        }
    }
    val min = formatter.format(budget.min)
    val max = formatter.format(budget.max)
    val period = when (budget.period?.lowercase(Locale.US)) {
        "month", "mo" -> stringResource(R.string.profile_edit_month)
        else -> budget.period?.let { " / $it" }.orEmpty()
    }
    return "$min – $max$period"
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1200)
@Composable
private fun ProfileScreenPreview() {
    GeoMeNowTheme {
        ProfileScreen(
            state = previewProfileState(),
            onRetry = {},
            onEditAvatar = {},
            onEditPreferences = {},
            onOpenBudget = {},
            onOpenAreas = {},
            onOpenInterests = {},
            onOpenSaved = {},
            onOpenArHistory = {},
            onOpenLanguage = {},
            onEditName = {},
            onOpenPrivacy = {},
            onOpenHelp = {},
            onOpenContact = {},
            onLogout = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 1200, uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ProfileScreenDarkPreview() {
    GeoMeNowTheme(darkTheme = true) {
        ProfileScreen(
            state = previewProfileState(),
            onRetry = {},
            onEditAvatar = {},
            onEditPreferences = {},
            onOpenBudget = {},
            onOpenAreas = {},
            onOpenInterests = {},
            onOpenSaved = {},
            onOpenArHistory = {},
            onOpenLanguage = {},
            onEditName = {},
            onOpenPrivacy = {},
            onOpenHelp = {},
            onOpenContact = {},
            onLogout = {}
        )
    }
}

private fun previewProfileState() = ProfileUiState(
    user = User(
        id = "u_noha_ali",
        fullName = "Noha Ali",
        email = "nohagomaa@gmail.com",
        membership = Membership(tier = "premium", memberSince = "2025-01-12"),
        locale = "en-US"
    ),
    preferences = UserPreferences(
        transactionModes = listOf(TransactionMode.BUY, TransactionMode.RENT),
        budget = BudgetRange(min = 1500.0, max = 4500.0, currency = "USD", period = "month"),
        preferredAreas = listOf("Downtown", "Midtown", "JVC")
    ),
    savedCount = 12,
    arSessionsCount = 8
)
