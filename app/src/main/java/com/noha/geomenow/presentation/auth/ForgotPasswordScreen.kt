package com.noha.geomenow.presentation.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.R
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoTextField
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors

@Composable
fun ForgotPasswordRoute(
    onBackToSignIn: () -> Unit,
    onCreateAccount: () -> Unit,
    onEnterResetCode: (String) -> Unit = {},
    viewModel: SignInViewModel = hiltViewModel()
) {
    var email by rememberSaveable { mutableStateOf("") }
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sent = state.forgotPasswordSent

    androidx.compose.runtime.LaunchedEffect(sent, email) {
        if (sent && email.contains("@")) {
            onEnterResetCode(email.trim())
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GeoMeNowColors.White)
            .imePadding()
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        AuthBrandLogo()
        Spacer(Modifier.height(44.dp))
        Text(
            stringResource(R.string.forgot_password_title),
            color = GeoMeNowColors.Neutral900,
            fontSize = 29.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(8.dp))
        Text(
            stringResource(R.string.forgot_password_body),
            color = GeoMeNowColors.Neutral600,
            fontSize = 15.sp,
            lineHeight = 21.sp
        )
        Spacer(Modifier.height(24.dp))
        GeoTextField(
            value = email,
            onValueChange = { email = it },
            label = stringResource(R.string.forgot_password_email_label),
            placeholder = stringResource(R.string.forgot_password_email_placeholder),
            leadingIcon = GeoIcons.Messages,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
        )
        state.errorMessage?.let { error ->
            Text(
                error,
                color = if (sent) GeoMeNowColors.Teal700 else GeoMeNowColors.Error,
                fontSize = 13.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Spacer(Modifier.height(24.dp))
        GeoPrimaryButton(
            text = if (state.isLoading) {
                stringResource(R.string.forgot_password_sending)
            } else {
                stringResource(R.string.forgot_password_send)
            },
            onClick = {
                viewModel.onIdentifierChange(email)
                viewModel.forgotPassword()
            },
            enabled = !state.isLoading
        )
        Spacer(Modifier.height(12.dp))
        AuthTealOutlineButton(
            text = stringResource(R.string.forgot_password_create_account),
            onClick = onCreateAccount
        )
        Spacer(Modifier.weight(1f))
        RememberedPasswordFooter(onSignIn = onBackToSignIn, modifier = Modifier.align(Alignment.CenterHorizontally))
        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun RememberedPasswordFooter(onSignIn: () -> Unit, modifier: Modifier = Modifier) {
    val remembered = stringResource(R.string.forgot_password_remembered)
    val signIn = stringResource(R.string.forgot_password_sign_in)
    val annotated = buildAnnotatedString {
        withStyle(SpanStyle(color = GeoMeNowColors.Neutral600, fontSize = 14.sp)) {
            append(remembered)
            append(" ")
        }
        pushStringAnnotation("signin", "signin")
        withStyle(
            SpanStyle(
                color = GeoMeNowColors.Teal500,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                textDecoration = TextDecoration.Underline
            )
        ) { append(signIn) }
        pop()
    }
    ClickableText(
        text = annotated,
        style = androidx.compose.ui.text.TextStyle(textAlign = TextAlign.Center),
        modifier = modifier.fillMaxWidth(),
        onClick = { offset ->
            if (annotated.getStringAnnotations("signin", offset, offset).isNotEmpty()) onSignIn()
        }
    )
}
