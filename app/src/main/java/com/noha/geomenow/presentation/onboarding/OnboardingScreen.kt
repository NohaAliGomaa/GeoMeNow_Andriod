package com.noha.geomenow.presentation.onboarding

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.border
import androidx.compose.foundation.text.ClickableText
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.noha.geoarlearning.R
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoSecondaryButton
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import com.noha.geomenow.designsystem.theme.GeoMeNowShapes
import com.noha.geomenow.designsystem.theme.GeoMeNowSpacing
import com.noha.geomenow.designsystem.theme.GeoMeNowTheme
import com.noha.geomenow.designsystem.theme.GeoMeNowType

@Immutable
data class OnboardingFeatureUi(
    @param:StringRes val titleRes: Int,
    @param:StringRes val bodyRes: Int,
    val icon: ImageVector
)

@Immutable
data class OnboardingStepUi(
    val step: Int,
    @param:StringRes val titleRes: Int,
    @param:StringRes val bodyRes: Int,
    @param:DrawableRes val artworkRes: Int,
    val artworkHeight: Dp,
    val squareFeatureIcons: Boolean = false,
    val features: List<OnboardingFeatureUi>
) {
    val progress: Float = step / ONBOARDING_TOTAL_STEPS.toFloat()
    val progressPercent: Int = (progress * 100).toInt()
}

private const val ONBOARDING_TOTAL_STEPS = 4

private val onboardingSteps = listOf(
    OnboardingStepUi(
        step = 1,
        titleRes = R.string.onboarding_1_title,
        bodyRes = R.string.onboarding_1_body,
        artworkRes = R.drawable.onboarding_art_1,
        artworkHeight = 249.dp,
        features = listOf(
            OnboardingFeatureUi(
                titleRes = R.string.onboarding_1_feature_1_title,
                bodyRes = R.string.onboarding_1_feature_1_body,
                icon = GeoIcons.ViewInAr
            ),
            OnboardingFeatureUi(
                titleRes = R.string.onboarding_1_feature_2_title,
                bodyRes = R.string.onboarding_1_feature_2_body,
                icon = GeoIcons.Location
            )
        )
    ),
    OnboardingStepUi(
        step = 2,
        titleRes = R.string.onboarding_2_title,
        bodyRes = R.string.onboarding_2_body,
        artworkRes = R.drawable.onboarding_art_2,
        artworkHeight = 268.dp,
        features = listOf(
            OnboardingFeatureUi(
                titleRes = R.string.onboarding_2_feature_1_title,
                bodyRes = R.string.onboarding_2_feature_1_body,
                icon = GeoIcons.Filter
            ),
            OnboardingFeatureUi(
                titleRes = R.string.onboarding_2_feature_2_title,
                bodyRes = R.string.onboarding_2_feature_2_body,
                icon = GeoIcons.Map
            )
        )
    ),
    OnboardingStepUi(
        step = 3,
        titleRes = R.string.onboarding_3_title,
        bodyRes = R.string.onboarding_3_body,
        artworkRes = R.drawable.onboarding_art_3,
        artworkHeight = 306.dp,
        features = listOf(
            OnboardingFeatureUi(
                titleRes = R.string.onboarding_3_feature_1_title,
                bodyRes = R.string.onboarding_3_feature_1_body,
                icon = GeoIcons.Chat
            ),
            OnboardingFeatureUi(
                titleRes = R.string.onboarding_3_feature_2_title,
                bodyRes = R.string.onboarding_3_feature_2_body,
                icon = GeoIcons.Success
            ),
            OnboardingFeatureUi(
                titleRes = R.string.onboarding_3_feature_3_title,
                bodyRes = R.string.onboarding_3_feature_3_body,
                icon = GeoIcons.Favorite
            )
        )
    ),
    OnboardingStepUi(
        step = 4,
        titleRes = R.string.onboarding_4_title,
        bodyRes = R.string.onboarding_4_body,
        artworkRes = R.drawable.onboarding_art_4,
        artworkHeight = 228.dp,
        squareFeatureIcons = true,
        features = listOf(
            OnboardingFeatureUi(
                titleRes = R.string.onboarding_4_feature_1_title,
                bodyRes = R.string.onboarding_4_feature_1_body,
                icon = GeoIcons.ViewInAr
            ),
            OnboardingFeatureUi(
                titleRes = R.string.onboarding_4_feature_2_title,
                bodyRes = R.string.onboarding_4_feature_2_body,
                icon = GeoIcons.Refresh
            ),
            OnboardingFeatureUi(
                titleRes = R.string.onboarding_4_feature_3_title,
                bodyRes = R.string.onboarding_4_feature_3_body,
                icon = GeoIcons.Navigate
            )
        )
    )
)

@Composable
fun OnboardingRoute(
    step: Int,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    val page = onboardingSteps.firstOrNull { it.step == step } ?: onboardingSteps.first()
    OnboardingScreen(
        page = page,
        onNext = onNext,
        onSkip = onSkip,
        onSignIn = onSignIn,
        modifier = modifier
    )
}

@Composable
fun OnboardingScreen(
    page: OnboardingStepUi,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    onSignIn: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            OnboardingBottomBar(
                isLastStep = page.step == ONBOARDING_TOTAL_STEPS,
                onNext = onNext,
                onSignIn = onSignIn
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .windowInsetsPadding(WindowInsets.statusBars)
                .padding(horizontal = GeoMeNowSpacing.Sp4),
            verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4)
        ) {
            OnboardingHeader(
                step = page.step,
                progressPercent = page.progressPercent,
                showSkip = page.step != ONBOARDING_TOTAL_STEPS,
                onSkip = onSkip
            )
            OnboardingArtwork(page = page)
            OnboardingCopy(page = page)
            OnboardingFeatureList(
                features = page.features,
                squareIcons = page.squareFeatureIcons
            )
            Spacer(modifier = Modifier.height(GeoMeNowSpacing.Sp6))
        }
    }
}

@Composable
private fun OnboardingHeader(
    step: Int,
    progressPercent: Int,
    showSkip: Boolean,
    onSkip: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp5)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(R.drawable.geomenow_logo),
                contentDescription = stringResource(R.string.onboarding_logo_content_description),
                modifier = Modifier
                    .padding(top = GeoMeNowSpacing.Sp4)
                    .height(48.dp),
                contentScale = ContentScale.Fit
            )
            if (showSkip) {
                TextButton(onClick = onSkip) {
                    Text(
                        text = stringResource(R.string.onboarding_skip),
                        style = GeoMeNowType.BodyEmphasized,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp2)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(
                        R.string.onboarding_step_of,
                        step,
                        ONBOARDING_TOTAL_STEPS
                    ),
                    style = GeoMeNowType.Label,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.onboarding_progress_percent, progressPercent),
                    style = GeoMeNowType.Label,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            SegmentedProgress(step = step)
        }
    }
}

@Composable
private fun SegmentedProgress(step: Int) {
    val progressDescription = stringResource(R.string.onboarding_progress_content_description)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .semantics {
                contentDescription = progressDescription
                progressBarRangeInfo = ProgressBarRangeInfo(
                    current = step.toFloat(),
                    range = 0f..ONBOARDING_TOTAL_STEPS.toFloat()
                )
            },
        horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1)
    ) {
        repeat(ONBOARDING_TOTAL_STEPS) { index ->
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(5.dp)
                    .clip(GeoMeNowShapes.Pill)
                    .background(
                        if (index < step) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    )
            )
        }
    }
}

@Composable
private fun OnboardingArtwork(page: OnboardingStepUi) {
    Image(
        painter = painterResource(page.artworkRes),
        contentDescription = stringResource(R.string.onboarding_illustration_content_description),
        modifier = Modifier
            .fillMaxWidth()
            .height(page.artworkHeight)
            .clip(RoundedCornerShape(20.dp))
            .background(GeoMeNowColors.Teal50),
        contentScale = ContentScale.Crop
    )
}

@Composable
private fun OnboardingCopy(page: OnboardingStepUi) {
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)) {
        Text(
            text = stringResource(page.titleRes),
            style = GeoMeNowType.Display,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = stringResource(page.bodyRes),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun OnboardingFeatureList(
    features: List<OnboardingFeatureUi>,
    squareIcons: Boolean
) {
    Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)) {
        features.forEach { feature ->
            OnboardingFeatureCard(feature = feature, squareIcon = squareIcons)
        }
    }
}

@Composable
private fun OnboardingFeatureCard(
    feature: OnboardingFeatureUi,
    squareIcon: Boolean
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GeoMeNowColors.Neutral200, GeoMeNowShapes.Large),
        shape = GeoMeNowShapes.Large,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier.padding(
                horizontal = GeoMeNowSpacing.Sp5,
                vertical = GeoMeNowSpacing.Sp4
            ),
            horizontalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp4),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(if (squareIcon) RoundedCornerShape(10.dp) else GeoMeNowShapes.Circle)
                    .background(GeoMeNowColors.Teal50),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = feature.icon,
                    contentDescription = null,
                    tint = GeoMeNowColors.Teal500,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp1)) {
                Text(
                    text = stringResource(feature.titleRes),
                    style = GeoMeNowType.HeadingS,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(feature.bodyRes),
                    style = GeoMeNowType.Caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun OnboardingBottomBar(
    isLastStep: Boolean,
    onNext: () -> Unit,
    onSignIn: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.background,
        shadowElevation = 0.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            HorizontalDivider(
                thickness = DividerDefaults.Thickness,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Column(
                modifier = Modifier.padding(
                    horizontal = GeoMeNowSpacing.Sp4,
                    vertical = GeoMeNowSpacing.Sp5
                ),
                verticalArrangement = Arrangement.spacedBy(GeoMeNowSpacing.Sp3)
            ) {
                GeoPrimaryButton(
                    text = stringResource(
                        if (isLastStep) {
                            R.string.onboarding_get_started
                        } else {
                            R.string.onboarding_next
                        }
                    ),
                    onClick = onNext,
                    trailingIcon = if (isLastStep) null else GeoIcons.Forward
                )
                if (isLastStep) {
                    GeoSecondaryButton(
                        text = stringResource(R.string.onboarding_sign_in),
                        onClick = onSignIn
                    )
                    OnboardingTermsFooter()
                }
            }
        }
    }
}

@Composable
private fun OnboardingTermsFooter() {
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
    val bodyStyle = SpanStyle(color = GeoMeNowColors.Neutral600)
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
        style = GeoMeNowType.Caption.copy(textAlign = TextAlign.Center),
        modifier = Modifier.fillMaxWidth(),
        onClick = { /* GET /content/legal/{doc} */ }
    )
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun OnboardingScreenPreview() {
    GeoMeNowTheme(darkTheme = false) {
        OnboardingScreen(
            page = onboardingSteps.first(),
            onNext = {},
            onSkip = {},
            onSignIn = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 375, heightDp = 812)
@Composable
private fun OnboardingScreenDarkPreview() {
    GeoMeNowTheme(darkTheme = true) {
        OnboardingScreen(
            page = onboardingSteps.last(),
            onNext = {},
            onSkip = {},
            onSignIn = {}
        )
    }
}
