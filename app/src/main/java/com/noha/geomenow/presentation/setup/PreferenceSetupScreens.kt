package com.noha.geomenow.presentation.setup

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.noha.geoarlearning.R
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.designsystem.component.GeoPrimaryButton
import com.noha.geomenow.designsystem.component.GeoTextField
import com.noha.geomenow.designsystem.icon.GeoIcons
import com.noha.geomenow.designsystem.theme.GeoMeNowColors

private data class BudgetPreset(
    @param:StringRes val label: Int,
    val min: Double,
    val max: Double
)

private val buyPresets = listOf(
    BudgetPreset(R.string.setup_preset_under_500k, 0.0, 500_000.0),
    BudgetPreset(R.string.setup_preset_500k_1m, 500_000.0, 1_000_000.0),
    BudgetPreset(R.string.setup_preset_1m_2m, 1_000_000.0, 2_000_000.0),
    BudgetPreset(R.string.setup_preset_2m_plus, 2_000_000.0, 10_000_000.0)
)

private val rentPresets = listOf(
    BudgetPreset(R.string.setup_preset_under_2k, 0.0, 2_000.0),
    BudgetPreset(R.string.setup_preset_2k_4k, 2_000.0, 4_000.0),
    BudgetPreset(R.string.setup_preset_4k_8k, 4_000.0, 8_000.0),
    BudgetPreset(R.string.setup_preset_8k_plus, 8_000.0, 20_000.0)
)

private val areaKeys = listOf(
    R.string.setup_area_downtown_dubai,
    R.string.setup_area_business_bay,
    R.string.setup_area_jvc,
    R.string.setup_area_palm,
    R.string.setup_area_difc,
    R.string.setup_area_ranches,
    R.string.setup_area_city_walk,
    R.string.setup_area_al_barsha,
    R.string.setup_area_mirdif,
    R.string.setup_area_dubai_hills
)

@Composable
internal fun PreferencesSetup(onContinue: () -> Unit, onSkip: (() -> Unit)?) {
    val context = LocalContext.current
    val session = remember(context) { GeoMeNowSession(context) }
    val draft = session.draftTransactionModes
    var intent by remember {
        mutableStateOf(
            when {
                draft.contains("BUY") && draft.contains("RENT") -> "BOTH"
                draft.contains("BUY") -> "BUY"
                else -> "RENT"
            }
        )
    }
    PreferenceChrome(
        step = 1,
        onSkip = onSkip,
        tip = stringResource(R.string.setup_change_later),
        primary = stringResource(R.string.setup_continue),
        onPrimary = {
            val modes = when (intent) {
                "BUY" -> listOf("BUY")
                "BOTH" -> listOf("BUY", "RENT")
                else -> listOf("RENT")
            }
            session.saveSetupDraft(transactionModes = modes)
            onContinue()
        }
    ) {
        PreferenceCard(
            icon = GeoIcons.Home,
            title = stringResource(R.string.setup_looking_for),
            subtitle = stringResource(R.string.setup_looking_for_sub)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                IntentCard("BUY", stringResource(R.string.setup_intent_buy), GeoIcons.Key, intent == "BUY", Modifier.weight(1f)) { intent = "BUY" }
                IntentCard("RENT", stringResource(R.string.setup_intent_rent), GeoIcons.Apartment, intent == "RENT", Modifier.weight(1f)) { intent = "RENT" }
                IntentCard("BOTH", stringResource(R.string.setup_intent_both), GeoIcons.Explore, intent == "BOTH", Modifier.weight(1f)) { intent = "BOTH" }
            }
        }
    }
}

@Composable
internal fun BudgetSetup(onContinue: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val session = remember(context) { GeoMeNowSession(context) }
    var buyMode by remember { mutableStateOf(session.draftTransactionModes.firstOrNull() != "RENT") }
    val presets = if (buyMode) buyPresets else rentPresets
    var min by remember { mutableStateOf(session.draftBudgetMin.takeIf { it > 0 } ?: presets.first().min) }
    var max by remember { mutableStateOf(if (session.draftBudgetMax > 0) session.draftBudgetMax else presets.first().max) }
    val matches = remember(min, max) { (142 + ((max - min) / 50_000).toInt()).coerceIn(18, 480) }

    PreferenceChrome(
        step = 2,
        onSkip = null,
        tip = stringResource(R.string.setup_budget_tip),
        primary = stringResource(R.string.setup_continue),
        onPrimary = {
            val modes = session.draftTransactionModes.ifEmpty { if (buyMode) listOf("BUY") else listOf("RENT") }
            session.saveSetupDraft(transactionModes = modes, budgetMin = min, budgetMax = max)
            onContinue()
        },
        onBack = onBack
    ) {
        PreferenceCard(
            icon = GeoIcons.Budget,
            title = stringResource(R.string.setup_budget_title),
            subtitle = stringResource(R.string.setup_budget_sub),
            trailing = {
                Row(
                    Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(GeoMeNowColors.Neutral100)
                        .padding(4.dp)
                ) {
                    ModePill(stringResource(R.string.setup_intent_rent), !buyMode) {
                        buyMode = false
                        min = rentPresets.first().min
                        max = rentPresets.first().max
                    }
                    ModePill(stringResource(R.string.setup_intent_buy), buyMode) {
                        buyMode = true
                        min = buyPresets.first().min
                        max = buyPresets.first().max
                    }
                }
            }
        ) {
            Text(stringResource(R.string.setup_quick_presets), color = GeoMeNowColors.Neutral500, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                presets.forEach { preset ->
                    val selected = min == preset.min && max == preset.max
                    PresetChip(stringResource(preset.label), selected) {
                        min = preset.min
                        max = preset.max
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            OrManualDivider()
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BudgetField(stringResource(R.string.setup_min_budget), min, Modifier.weight(1f)) { min = it }
                BudgetField(stringResource(R.string.setup_max_budget), max, Modifier.weight(1f)) { max = it }
            }
            Spacer(Modifier.height(14.dp))
            AiBanner(stringResource(R.string.setup_ai_matches, matches))
        }
    }
}

@Composable
internal fun LifestyleSetup(onContinue: () -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val session = remember(context) { GeoMeNowSession(context) }
    val labels = areaKeys.map { stringResource(it) }
    val selected = remember {
        mutableStateListOf<String>().apply {
            addAll(session.draftPreferredAreas.ifEmpty { listOf(labels.first()) })
        }
    }
    var query by remember { mutableStateOf("") }
    var useLocation by remember { mutableStateOf(false) }
    val filtered = labels.filter { it.contains(query, ignoreCase = true) }
    val matches = (120 + selected.size * 90).coerceAtMost(481)

    PreferenceChrome(
        step = 3,
        heroTitle = stringResource(R.string.setup_search_where),
        heroSubtitle = stringResource(R.string.setup_search_where_sub),
        heroEyebrow = stringResource(R.string.setup_search_almost),
        onSkip = null,
        tip = stringResource(R.string.setup_areas_tip),
        primary = stringResource(R.string.setup_start_exploring),
        onPrimary = {
            session.saveSetupDraft(preferredAreas = selected.toList())
            onContinue()
        },
        onBack = onBack,
        footer = stringResource(R.string.setup_prefs_footer)
    ) {
        PreferenceCard(
            icon = GeoIcons.Map,
            title = stringResource(R.string.setup_search_where),
            subtitle = stringResource(R.string.setup_search_hint)
        ) {
            GeoTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = stringResource(R.string.setup_search_placeholder),
                leadingIcon = GeoIcons.Search,
                trailingIcon = GeoIcons.Mic
            )
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, GeoMeNowColors.Neutral200, RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(36.dp).clip(CircleShape).background(GeoMeNowColors.Teal50),
                    contentAlignment = Alignment.Center
                ) {
                    androidx.compose.material3.Icon(GeoIcons.Location, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(18.dp))
                }
                Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                    Text(stringResource(R.string.setup_use_location), fontWeight = FontWeight.SemiBold, color = GeoMeNowColors.Neutral900, fontSize = 14.sp)
                    Text(stringResource(R.string.setup_use_location_sub), color = GeoMeNowColors.Neutral500, fontSize = 12.sp)
                }
                Switch(
                    checked = useLocation,
                    onCheckedChange = {
                        useLocation = it
                        val near = context.getString(R.string.profile_edit_near_me)
                        if (it && !selected.contains(near)) selected.add(near)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = GeoMeNowColors.Teal500)
                )
            }
            Spacer(Modifier.height(14.dp))
            @OptIn(ExperimentalLayoutApi::class)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filtered.forEach { area ->
                    PresetChip(area, selected.contains(area)) {
                        if (selected.contains(area)) selected.remove(area) else selected.add(area)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            AiBanner(stringResource(R.string.setup_ai_area_matches, matches))
        }
    }
}

@Composable
private fun PreferenceChrome(
    step: Int,
    onSkip: (() -> Unit)?,
    tip: String,
    primary: String,
    onPrimary: () -> Unit,
    onBack: (() -> Unit)? = null,
    heroTitle: String = stringResource(R.string.setup_personalize_title),
    heroSubtitle: String = stringResource(R.string.setup_personalize_subtitle),
    heroEyebrow: String = stringResource(R.string.setup_quick_setup),
    footer: String? = null,
    content: @Composable () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(GeoMeNowColors.Neutral100)
    ) {
        Row(
            Modifier.fillMaxWidth().background(GeoMeNowColors.White).padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painterResource(R.drawable.geomenow_logo),
                stringResource(R.string.home_logo_content_description),
                Modifier.height(44.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(Modifier.weight(1f))
            if (onSkip != null) {
                TextButton(onClick = onSkip) {
                    Text(stringResource(R.string.setup_skip_for_now), color = GeoMeNowColors.Neutral500, fontSize = 13.sp)
                }
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(GeoMeNowColors.Teal500, RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
                    .padding(horizontal = 20.dp, vertical = 22.dp)
            ) {
                Column {
                    Text(heroEyebrow, color = GeoMeNowColors.White.copy(alpha = 0.85f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(44.dp).clip(RoundedCornerShape(12.dp)).background(GeoMeNowColors.White),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.Icon(GeoIcons.Star, null, tint = GeoMeNowColors.Teal500)
                        }
                        Spacer(Modifier.size(12.dp))
                        Column {
                            Text(heroTitle, color = GeoMeNowColors.White, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, lineHeight = 26.sp)
                            Text(heroSubtitle, color = GeoMeNowColors.White.copy(alpha = 0.9f), fontSize = 13.sp)
                        }
                    }
                }
            }
            Column(Modifier.padding(horizontal = 16.dp, vertical = 16.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(stringResource(R.string.setup_step_of_3, step), color = GeoMeNowColors.Teal700, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(stringResource(R.string.setup_step_percent, step * 33 + if (step == 3) 1 else 0), color = GeoMeNowColors.Teal700, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                    repeat(3) { index ->
                        Box(
                            Modifier
                                .weight(1f)
                                .height(5.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(if (index < step) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral200)
                        )
                    }
                }
                Spacer(Modifier.height(14.dp))
                content()
            }
        }
        Column(Modifier.background(GeoMeNowColors.White).padding(horizontal = 16.dp, vertical = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.Icon(GeoIcons.Lightbulb, null, tint = GeoMeNowColors.Warning, modifier = Modifier.size(16.dp))
                Text(tip, color = GeoMeNowColors.Neutral500, fontSize = 12.sp, modifier = Modifier.padding(start = 6.dp))
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    Box(
                        Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(1.dp, GeoMeNowColors.Neutral200, RoundedCornerShape(16.dp))
                            .clickable(onClick = onBack),
                        contentAlignment = Alignment.Center
                    ) {
                        androidx.compose.material3.Icon(GeoIcons.Back, stringResource(R.string.setup_back), tint = GeoMeNowColors.Teal500)
                    }
                }
                GeoPrimaryButton(text = primary, onClick = onPrimary, trailingIcon = GeoIcons.Forward, modifier = Modifier.weight(1f))
            }
            if (footer != null) {
                Text(footer, color = GeoMeNowColors.Neutral500, fontSize = 11.sp, modifier = Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
private fun PreferenceCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(GeoMeNowColors.White)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(GeoMeNowColors.Teal50),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material3.Icon(icon, null, tint = GeoMeNowColors.Teal500, modifier = Modifier.size(18.dp))
            }
            Column(Modifier.weight(1f).padding(horizontal = 10.dp)) {
                Text(title, fontWeight = FontWeight.Bold, color = GeoMeNowColors.Neutral900, fontSize = 16.sp)
                Text(subtitle, color = GeoMeNowColors.Neutral500, fontSize = 12.sp)
            }
            trailing?.invoke()
        }
        Spacer(Modifier.height(16.dp))
        content()
    }
}

@Composable
private fun IntentCard(
    key: String,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) GeoMeNowColors.Teal50 else GeoMeNowColors.White)
            .border(1.5.dp, if (selected) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral200, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier.size(40.dp).clip(CircleShape).background(if (selected) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral100),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.material3.Icon(icon, null, tint = if (selected) GeoMeNowColors.White else GeoMeNowColors.Neutral600, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.height(8.dp))
        Text(label, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = GeoMeNowColors.Neutral900)
    }
}

@Composable
private fun ModePill(label: String, selected: Boolean, onClick: () -> Unit) {
    Text(
        label,
        color = if (selected) GeoMeNowColors.White else GeoMeNowColors.Neutral600,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp,
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) GeoMeNowColors.Teal500 else GeoMeNowColors.White)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 6.dp)
    )
}

@Composable
private fun PresetChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(if (selected) GeoMeNowColors.Teal500 else GeoMeNowColors.White)
            .border(1.dp, if (selected) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral300, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = if (selected) GeoMeNowColors.White else GeoMeNowColors.Neutral700, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        if (selected) {
            Spacer(Modifier.size(6.dp))
            androidx.compose.material3.Icon(GeoIcons.Check, null, tint = GeoMeNowColors.White, modifier = Modifier.size(14.dp))
        }
    }
}

@Composable
private fun BudgetField(label: String, value: Double, modifier: Modifier, onChange: (Double) -> Unit) {
    var text by remember(value) { mutableStateOf(formatBudget(value)) }
    GeoTextField(
        value = text,
        onValueChange = {
            text = it
            it.replace("$", "").replace(",", "").replace("k", "000", ignoreCase = true).trim()
                .toDoubleOrNull()?.let(onChange)
        },
        modifier = modifier,
        label = label,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
    )
}

@Composable
private fun OrManualDivider() {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Box(Modifier.weight(1f).height(1.dp).background(GeoMeNowColors.Neutral200))
        Text(stringResource(R.string.setup_or_manual), color = GeoMeNowColors.Neutral500, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp))
        Box(Modifier.weight(1f).height(1.dp).background(GeoMeNowColors.Neutral200))
    }
}

@Composable
private fun AiBanner(text: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(GeoMeNowColors.AiSurface)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(28.dp).clip(CircleShape).background(GeoMeNowColors.AiPurple), contentAlignment = Alignment.Center) {
            androidx.compose.material3.Icon(GeoIcons.Lightbulb, null, tint = GeoMeNowColors.White, modifier = Modifier.size(14.dp))
        }
        Text(text, color = GeoMeNowColors.OnAi, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, modifier = Modifier.padding(start = 10.dp))
    }
}

private fun formatBudget(value: Double): String {
    return when {
        value >= 1_000_000 -> "$ ${"%.1f".format(value / 1_000_000).trimEnd('0').trimEnd('.')}M"
        value >= 1_000 -> "$ ${value.toInt() / 1000}k"
        else -> "$ ${value.toInt()}"
    }
}
