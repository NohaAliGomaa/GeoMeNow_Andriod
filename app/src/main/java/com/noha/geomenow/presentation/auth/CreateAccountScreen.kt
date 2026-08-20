package com.noha.geomenow.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.auth.OAuthProvider
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoTextField
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors

@Composable
fun CreateAccountRoute(
    onBackToSignIn: () -> Unit,
    onRegistered: () -> Unit,
    viewModel: CreateAccountViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var confirmVisible by rememberSaveable { mutableStateOf(false) }
    val googleSignIn = rememberGoogleSignInLauncher(
        onIdToken = { token -> viewModel.completeOAuth(OAuthProvider.GOOGLE, token) },
        onError = { message -> viewModel.setOAuthError(message) }
    )
    LaunchedEffect(state.registered) { if (state.registered) onRegistered() }

    val mismatch = state.confirmPassword.isNotEmpty() && state.confirmPassword != state.password

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoMeNowColors.White)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            AuthBackButton(onClick = onBackToSignIn)
            Spacer(Modifier.width(14.dp))
            AuthBrandLogo()
        }
        Spacer(Modifier.height(18.dp))
        Text(
            stringResource(R.string.auth_create_account),
            fontSize = 29.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GeoMeNowColors.Neutral900
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.auth_create_subtitle),
            color = GeoMeNowColors.Neutral600,
            fontSize = 15.sp,
            lineHeight = 21.sp
        )
        Spacer(Modifier.height(24.dp))
        GeoTextField(
            value = state.fullName,
            onValueChange = viewModel::onFullNameChange,
            label = stringResource(R.string.auth_full_name_label),
            placeholder = stringResource(R.string.auth_name_placeholder),
            leadingIcon = GeoIcons.Person
        )
        Spacer(Modifier.height(18.dp))
        GeoTextField(
            value = state.email,
            onValueChange = viewModel::onEmailChange,
            label = stringResource(R.string.auth_email_label),
            placeholder = stringResource(R.string.auth_email_placeholder),
            leadingIcon = GeoIcons.Messages,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        Spacer(Modifier.height(18.dp))
        GeoTextField(
            value = state.password,
            onValueChange = viewModel::onPasswordChange,
            label = stringResource(R.string.auth_create_password_label),
            placeholder = stringResource(R.string.auth_password_placeholder),
            leadingIcon = GeoIcons.Lock,
            trailingIcon = if (passwordVisible) GeoIcons.VisibilityOff else GeoIcons.Visibility,
            onTrailingClick = { passwordVisible = !passwordVisible },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()
        )
        Spacer(Modifier.height(18.dp))
        GeoTextField(
            value = state.confirmPassword,
            onValueChange = viewModel::onConfirmPasswordChange,
            label = stringResource(R.string.auth_confirm_password_label),
            placeholder = stringResource(R.string.auth_password_placeholder),
            leadingIcon = GeoIcons.Lock,
            trailingIcon = if (confirmVisible) GeoIcons.VisibilityOff else GeoIcons.Visibility,
            onTrailingClick = { confirmVisible = !confirmVisible },
            visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = mismatch,
            helperText = if (mismatch) stringResource(R.string.auth_passwords_mismatch) else null
        )
        Spacer(Modifier.height(16.dp))
        AuthTermsAgreement(checked = state.acceptedTerms, onChecked = viewModel::onTermsChanged)
        state.errorMessage?.let {
            Text(it, color = GeoMeNowColors.Error, fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(Modifier.height(20.dp))
        GeoPrimaryButton(
            text = if (state.isLoading && state.oauthProvider == null) {
                stringResource(R.string.auth_creating_account)
            } else {
                stringResource(R.string.auth_create_account)
            },
            onClick = viewModel::register,
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(20.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Spacer(Modifier.weight(1f))
            Text(
                stringResource(R.string.auth_already_account),
                color = GeoMeNowColors.Neutral700,
                fontSize = 14.sp
            )
            androidx.compose.material3.TextButton(onClick = onBackToSignIn) {
                Text(
                    stringResource(R.string.auth_sign_in),
                    color = GeoMeNowColors.Teal500,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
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
        Spacer(Modifier.height(16.dp))
    }
}
