package com.noha.geomenow.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Text
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthProvider
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoTextField
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors

@Composable
fun SignInRoute(
    onSignedIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onForgotPassword: () -> Unit,
    onContinueAsGuest: () -> Unit = {},
    viewModel: SignInViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    val googleSignIn = rememberGoogleSignInLauncher(
        onIdToken = { token -> viewModel.completeOAuth(OAuthProvider.GOOGLE, token) },
        onError = { message -> viewModel.setOAuthError(message) }
    )

    LaunchedEffect(Unit) {
        viewModel.resetPortalSelection()
    }

    LaunchedEffect(state.signedIn) {
        if (state.signedIn) onSignedIn()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoMeNowColors.White)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        AuthBrandLogo()
        Spacer(Modifier.height(28.dp))
        Text(
            stringResource(R.string.auth_welcome_back),
            color = GeoMeNowColors.Neutral900,
            fontSize = 29.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.auth_signin_subtitle),
            color = GeoMeNowColors.Neutral600,
            fontSize = 15.sp,
            lineHeight = 21.sp
        )
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = !state.corporatePortal,
                onClick = { viewModel.onCorporatePortalChange(false) },
                label = { Text(stringResource(R.string.auth_portal_consumer)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GeoMeNowColors.Teal500,
                    selectedLabelColor = GeoMeNowColors.White
                )
            )
            FilterChip(
                selected = state.corporatePortal,
                onClick = { viewModel.onCorporatePortalChange(true) },
                label = { Text(stringResource(R.string.auth_portal_company)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = GeoMeNowColors.Teal500,
                    selectedLabelColor = GeoMeNowColors.White
                )
            )
        }
        if (state.corporatePortal) {
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.auth_portal_company_helper),
                color = GeoMeNowColors.Neutral600,
                fontSize = 12.sp
            )
        }
        Spacer(Modifier.height(16.dp))
        GeoTextField(
            value = state.identifier,
            onValueChange = viewModel::onIdentifierChange,
            label = stringResource(R.string.auth_full_name_label),
            placeholder = stringResource(R.string.auth_name_placeholder),
            leadingIcon = GeoIcons.Person
        )
        Spacer(Modifier.height(18.dp))
        GeoTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = stringResource(R.string.auth_password_label),
            placeholder = stringResource(R.string.auth_password_placeholder),
            leadingIcon = GeoIcons.Lock,
            trailingIcon = if (passwordVisible) GeoIcons.VisibilityOff else GeoIcons.Visibility,
            onTrailingClick = { passwordVisible = !passwordVisible },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()
        )
        androidx.compose.material3.TextButton(
            onClick = onForgotPassword,
            modifier = Modifier.align(Alignment.End)
        ) {
            Text(
                stringResource(R.string.auth_forgot_password),
                color = GeoMeNowColors.Teal500,
                fontWeight = FontWeight.SemiBold
            )
        }

        state.errorMessage?.let {
            Text(it, color = GeoMeNowColors.Error, fontSize = 13.sp, modifier = Modifier.padding(bottom = 8.dp))
        }

        GeoPrimaryButton(
            text = if (state.isLoading && state.oauthProvider == null) {
                stringResource(R.string.auth_signing_in)
            } else {
                stringResource(R.string.auth_sign_in)
            },
            onClick = viewModel::signIn,
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(12.dp))
        AuthTealOutlineButton(
            text = stringResource(R.string.auth_create_account),
            onClick = onCreateAccount,
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(8.dp))
        androidx.compose.material3.TextButton(
            onClick = onContinueAsGuest,
            enabled = !state.isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                stringResource(R.string.auth_continue_as_guest),
                color = GeoMeNowColors.Teal700,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }

        Spacer(Modifier.height(26.dp))
        AuthOrDivider()
        Spacer(Modifier.height(18.dp))
        AuthSocialButton(
            mark = "",
            label = if (state.isLoading && state.oauthProvider == OAuthProvider.APPLE) {
                stringResource(R.string.auth_connecting_apple)
            } else {
                stringResource(R.string.auth_continue_apple)
            },
            enabled = !state.isLoading
        ) { viewModel.onAppleSignInClicked() }
        Spacer(Modifier.height(12.dp))
        AuthSocialButton(
            mark = "G",
            label = if (state.isLoading && state.oauthProvider == OAuthProvider.GOOGLE) {
                stringResource(R.string.auth_connecting_google)
            } else {
                stringResource(R.string.auth_continue_google)
            },
            enabled = !state.isLoading
        ) {
            if (googleSignIn != null) {
                googleSignIn.invoke()
            } else {
                viewModel.onGoogleSignInClicked()
            }
        }

        Spacer(Modifier.height(28.dp))
        AuthTermsFooter()
        Spacer(Modifier.height(12.dp))
    }
}
