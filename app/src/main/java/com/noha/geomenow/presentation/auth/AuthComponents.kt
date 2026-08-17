package com.noha.geomenow.presentation.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noha.geoarlearning.R
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowType

@Composable
fun AuthBrandLogo(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(R.drawable.geomenow_logo),
        contentDescription = stringResource(R.string.home_logo_content_description),
        modifier = modifier.size(width = 133.dp, height = 56.dp),
        contentScale = ContentScale.Fit
    )
}

@Composable
fun AuthBackButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(
        onClick = onClick,
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(GeoMeNowColors.Neutral100)
    ) {
        Icon(
            imageVector = GeoIcons.Back,
            contentDescription = stringResource(R.string.setup_back),
            tint = GeoMeNowColors.Neutral700
        )
    }
}

@Composable
fun AuthOrDivider() {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(Modifier.weight(1f).height(1.dp).background(GeoMeNowColors.Neutral200))
        Text(
            stringResource(R.string.auth_or),
            color = GeoMeNowColors.Neutral500,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp)
        )
        Box(Modifier.weight(1f).height(1.dp).background(GeoMeNowColors.Neutral200))
    }
}

@Composable
fun AuthSocialButton(mark: String, label: String, enabled: Boolean, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, GeoMeNowColors.Neutral200)
    ) {
        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(mark, color = Color.Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.size(12.dp))
            Text(label, color = GeoMeNowColors.Neutral900, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun AuthTealOutlineButton(text: String, onClick: () -> Unit, enabled: Boolean = true) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, GeoMeNowColors.Teal500)
    ) {
        Text(text, color = GeoMeNowColors.Teal500, fontWeight = FontWeight.Bold)
    }
}

@Composable
fun AuthTermsFooter() {
    val prefix = stringResource(R.string.onboarding_terms_prefix)
    val terms = stringResource(R.string.onboarding_terms_link)
    val and = stringResource(R.string.onboarding_terms_and)
    val privacy = stringResource(R.string.onboarding_privacy_link)
    val suffix = stringResource(R.string.onboarding_terms_suffix)
    val linkStyle = SpanStyle(
        color = GeoMeNowColors.Teal500,
        fontWeight = FontWeight.SemiBold,
        textDecoration = TextDecoration.Underline
    )
    val bodyStyle = SpanStyle(color = GeoMeNowColors.Neutral500, fontSize = 11.sp)
    val annotated = buildAnnotatedString {
        withStyle(bodyStyle) { append(prefix) }
        pushStringAnnotation("terms", "terms")
        withStyle(linkStyle) { append(terms) }
        pop()
        withStyle(bodyStyle) { append(and) }
        pushStringAnnotation("privacy", "privacy")
        withStyle(linkStyle) { append(privacy) }
        pop()
        withStyle(bodyStyle) { append(suffix) }
    }
    ClickableText(
        text = annotated,
        style = GeoMeNowType.Caption.copy(textAlign = TextAlign.Center, fontSize = 11.sp),
        modifier = Modifier.fillMaxWidth(),
        onClick = { /* GET /content/legal/{doc} */ }
    )
}

@Composable
fun AuthTermsAgreement(checked: Boolean, onChecked: (Boolean) -> Unit) {
    val prefix = stringResource(R.string.auth_terms_agree_prefix)
    val terms = stringResource(R.string.onboarding_terms_link)
    val privacy = stringResource(R.string.onboarding_privacy_link)
    val linkStyle = SpanStyle(color = GeoMeNowColors.Teal500, fontWeight = FontWeight.SemiBold)
    val bodyStyle = SpanStyle(color = GeoMeNowColors.Neutral700, fontSize = 13.sp)
    val annotated = buildAnnotatedString {
        withStyle(bodyStyle) { append(prefix) }
        pushStringAnnotation("terms", "terms")
        withStyle(linkStyle) { append(terms) }
        pop()
        withStyle(bodyStyle) { append(" & ") }
        pushStringAnnotation("privacy", "privacy")
        withStyle(linkStyle) { append(privacy) }
        pop()
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.material3.Checkbox(checked = checked, onCheckedChange = onChecked)
        ClickableText(
            text = annotated,
            style = GeoMeNowType.Caption.copy(fontSize = 13.sp, color = GeoMeNowColors.Neutral700),
            onClick = { offset ->
                val link = annotated.getStringAnnotations(offset, offset).firstOrNull()
                if (link == null) onChecked(!checked)
            }
        )
    }
}
