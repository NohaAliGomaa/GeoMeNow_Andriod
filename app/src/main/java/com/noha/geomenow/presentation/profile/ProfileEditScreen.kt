package com.noha.geomenow.presentation.profile

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.res.stringResource
import com.noha.geoarlearning.R
import androidx.compose.ui.unit.sp
import java.text.NumberFormat
import java.util.Locale
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.noha.geoarlearning.domain.geomenow.model.user.BudgetRange
import com.noha.geoarlearning.domain.geomenow.model.user.TransactionMode
import com.noha.geoarlearning.domain.geomenow.model.user.UserPreferences
import com.noha.geoarlearning.domain.geomenow.repository.UserRepository
import com.noha.geoarlearning.domain.geomenow.result.DataResult
import com.noha.geomenow.data.session.GeoMeNowSession
import com.noha.geomenow.designsystem.component.GeoPullToRefresh
import com.noha.geomenow.designsystem.theme.GeoMeNowColors
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileEditViewModel @Inject constructor(
    private val repository: UserRepository,
    @ApplicationContext context: Context
) : ViewModel() {
    private val session = GeoMeNowSession(context)
    private val _prefs = MutableStateFlow<UserPreferences?>(null)
    val prefs = _prefs.asStateFlow()
    private val _saving = MutableStateFlow(false)
    val saving = _saving.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _loading = MutableStateFlow(false)
    val loading = _loading.asStateFlow()

    fun load() {
        viewModelScope.launch {
            _loading.value = true
            when (val r = repository.getPreferences()) {
                is DataResult.Success -> _prefs.value = r.data
                is DataResult.Error -> {
                    _error.value = r.error.userMessage
                    if (_prefs.value == null) _prefs.value = UserPreferences()
                }
            }
            _loading.value = false
        }
    }

    fun save(prefs: UserPreferences, onDone: () -> Unit) {
        viewModelScope.launch {
            _saving.value = true
            when (val r = repository.updatePreferences(prefs)) {
                is DataResult.Success -> {
                    _prefs.value = r.data
                    session.saveSetupDraft(
                        propertyTypes = r.data.propertyTypes,
                        transactionModes = r.data.transactionModes.map { it.name },
                        preferredAreas = r.data.preferredAreas,
                        interests = r.data.interests,
                        budgetMin = r.data.budget?.min,
                        budgetMax = r.data.budget?.max
                    )
                    _saving.value = false
                    onDone()
                }
                is DataResult.Error -> { _saving.value = false; _error.value = r.error.userMessage }
            }
        }
    }
}

@Composable
fun ProfileEditRoute(
    kind: String,
    onBack: () -> Unit,
    viewModel: ProfileEditViewModel = hiltViewModel()
) {
    val prefs by viewModel.prefs.collectAsStateWithLifecycle()
    val saving by viewModel.saving.collectAsStateWithLifecycle()
    val error by viewModel.error.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) { viewModel.load() }

    if (prefs == null) {
        Column(Modifier.fillMaxSize().background(GeoMeNowColors.White), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            CircularProgressIndicator(color = GeoMeNowColors.Teal500)
        }
        return
    }
    val isFullEditor = kind == "preferences"
    val currency = prefs?.budget?.currency?.takeIf { it.isNotBlank() } ?: "SAR"
    var mode by remember(prefs) { mutableStateOf(prefs?.transactionModes?.firstOrNull() ?: TransactionMode.RENT) }
    var modes by remember(prefs) {
        mutableStateOf(
            prefs?.transactionModes?.toSet()?.ifEmpty { setOf(TransactionMode.RENT) }
                ?: setOf(TransactionMode.RENT)
        )
    }
    val rentOnly = if (isFullEditor) {
        TransactionMode.RENT in modes && TransactionMode.BUY !in modes
    } else {
        mode == TransactionMode.RENT
    }
    val sliderRange = if (rentOnly) RENT_BUDGET_RANGE else BUY_BUDGET_RANGE
    var budget by remember(prefs) {
        mutableStateOf(
            (prefs?.budget?.max ?: if (rentOnly) 3_000.0 else 2_500_000.0).toFloat()
        )
    }
    LaunchedEffect(mode, modes) {
        budget = budget.coerceIn(sliderRange.start, sliderRange.endInclusive)
    }
    val areaChoices = listOf(
        "Near me" to stringResource(R.string.profile_edit_near_me),
        "Downtown" to stringResource(R.string.profile_edit_downtown),
        "Quiet neighborhood" to stringResource(R.string.profile_edit_quiet),
        "Near transit" to stringResource(R.string.profile_edit_transit),
        "Waterfront" to stringResource(R.string.profile_edit_waterfront)
    )
    val interestChoices = listOf(
        "Family friendly" to stringResource(R.string.profile_edit_family),
        "Investment" to stringResource(R.string.profile_edit_investment),
        "Modern living" to stringResource(R.string.profile_edit_modern),
        "Outdoor lifestyle" to stringResource(R.string.profile_edit_outdoor),
        "Close to work" to stringResource(R.string.profile_edit_work)
    )
    val typeChoices = listOf(
        "Apartments" to stringResource(R.string.profile_edit_apartments),
        "Houses" to stringResource(R.string.profile_edit_houses),
        "Condos" to stringResource(R.string.profile_edit_condos),
        "Commercial" to stringResource(R.string.profile_edit_commercial),
        "New Projects" to stringResource(R.string.profile_edit_new_projects)
    )
    var areas by remember(prefs) { mutableStateOf(prefs?.preferredAreas?.toSet() ?: emptySet()) }
    var interests by remember(prefs) { mutableStateOf(prefs?.interests?.toSet() ?: emptySet()) }
    var types by remember(prefs) { mutableStateOf(prefs?.propertyTypes?.toSet() ?: emptySet()) }
    var beds by remember(prefs) { mutableIntStateOf(prefs?.bedsMin ?: 0) }
    var baths by remember(prefs) { mutableIntStateOf(prefs?.bathsMin ?: 0) }

    val title = when (kind) {
        "budget" -> stringResource(R.string.profile_edit_budget_title)
        "areas" -> stringResource(R.string.profile_edit_areas_title)
        "interests" -> stringResource(R.string.profile_edit_interests_title)
        "property_types" -> stringResource(R.string.profile_edit_types_title)
        "preferences" -> stringResource(R.string.profile_preferences_title)
        else -> stringResource(R.string.profile_edit_fallback_title)
    }
    val subtitle = if (isFullEditor) {
        stringResource(R.string.profile_preferences_body)
    } else {
        stringResource(R.string.profile_edit_subtitle)
    }

    Column(Modifier.fillMaxSize().background(GeoMeNowColors.White).padding(horizontal = 24.dp, vertical = 22.dp)) {
        Text(title, color = GeoMeNowColors.Neutral900, fontSize = 28.sp, fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, color = GeoMeNowColors.Neutral600, fontSize = 15.sp)
        Spacer(Modifier.height(20.dp))

        GeoPullToRefresh(
            isRefreshing = loading,
            onRefresh = viewModel::load,
            modifier = Modifier.weight(1f)
        ) {
        LazyColumn(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            when (kind) {
                "budget" -> {
                    item {
                        TransactionModeChips(
                            selected = setOf(mode),
                            onToggle = { mode = it }
                        )
                        Spacer(Modifier.height(18.dp))
                        BudgetAmountSlider(
                            currency = currency,
                            rentOnly = mode == TransactionMode.RENT,
                            budget = budget,
                            sliderRange = sliderRange,
                            onBudget = { budget = it }
                        )
                    }
                }
                "areas" -> preferenceChoices(areaChoices, areas) { areas = it }
                "interests" -> preferenceChoices(interestChoices, interests) { interests = it }
                "property_types" -> preferenceChoices(typeChoices, types) { types = it }
                "preferences" -> {
                    item { PreferenceSectionTitle(stringResource(R.string.profile_interested_in)) }
                    item {
                        TransactionModeChips(
                            selected = modes,
                            onToggle = { option ->
                                modes = if (option in modes) {
                                    (modes - option).ifEmpty { modes }
                                } else {
                                    modes + option
                                }
                            }
                        )
                    }
                    item { PreferenceSectionTitle(stringResource(R.string.profile_budget)) }
                    item {
                        BudgetAmountSlider(
                            currency = currency,
                            rentOnly = rentOnly,
                            budget = budget,
                            sliderRange = sliderRange,
                            onBudget = { budget = it }
                        )
                    }
                    item { PreferenceSectionTitle(stringResource(R.string.profile_preferred_areas)) }
                    preferenceChoices(areaChoices, areas) { areas = it }
                    item { PreferenceSectionTitle(stringResource(R.string.profile_edit_types_title)) }
                    preferenceChoices(typeChoices, types) { types = it }
                    item { PreferenceSectionTitle(stringResource(R.string.profile_beds_baths)) }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CountStepper(
                                label = stringResource(R.string.profile_beds_count, beds),
                                value = beds,
                                onChange = { beds = it }
                            )
                            CountStepper(
                                label = stringResource(R.string.profile_baths_count, baths),
                                value = baths,
                                onChange = { baths = it }
                            )
                        }
                    }
                    item { PreferenceSectionTitle(stringResource(R.string.profile_edit_interests_title)) }
                    preferenceChoices(interestChoices, interests) { interests = it }
                }
                else -> {
                    item { Text(stringResource(R.string.profile_edit_setting_hint), color = GeoMeNowColors.Neutral600) }
                }
            }
        }
        }

        error?.let { Text(it, color = GeoMeNowColors.Error, modifier = Modifier.padding(bottom = 8.dp)) }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedButton(onClick = onBack, modifier = Modifier.weight(1f).height(52.dp)) { Text(stringResource(R.string.profile_edit_cancel)) }
            Button(
                onClick = {
                    val old = prefs!!
                    val next = when (kind) {
                        "budget" -> old.copy(
                            transactionModes = listOf(mode),
                            budget = budgetRange(currency, budget, sliderRange, mode == TransactionMode.RENT)
                        )
                        "areas" -> old.copy(preferredAreas = areas.toList())
                        "interests" -> old.copy(interests = interests.toList())
                        "property_types" -> old.copy(propertyTypes = types.toList())
                        "preferences" -> old.copy(
                            transactionModes = modes.toList(),
                            budget = budgetRange(currency, budget, sliderRange, rentOnly),
                            preferredAreas = areas.toList(),
                            propertyTypes = types.toList(),
                            interests = interests.toList(),
                            bedsMin = beds,
                            bathsMin = baths
                        )
                        else -> old
                    }
                    viewModel.save(next, onBack)
                },
                enabled = !saving,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(28.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GeoMeNowColors.Teal500)
            ) { Text(if (saving) stringResource(R.string.profile_edit_saving) else stringResource(R.string.profile_edit_save), fontWeight = androidx.compose.ui.text.font.FontWeight.Bold) }
        }
    }
}

private val BUY_BUDGET_RANGE = 100_000f..10_000_000f
private val RENT_BUDGET_RANGE = 800f..20_000f

private fun budgetRange(
    currency: String,
    budget: Float,
    sliderRange: ClosedFloatingPointRange<Float>,
    rentOnly: Boolean
): BudgetRange = BudgetRange(
    min = sliderRange.start.toDouble(),
    max = budget.toDouble().coerceIn(sliderRange.start.toDouble(), sliderRange.endInclusive.toDouble()),
    currency = currency,
    period = if (rentOnly) "month" else null
)

private fun budgetSymbol(currency: String): String = when (currency.uppercase(Locale.US)) {
    "USD" -> "$"
    "SAR" -> "SAR "
    "AED" -> "AED "
    "EUR" -> "€"
    "GBP" -> "£"
    else -> if (currency.isNotBlank()) "$currency " else "SAR "
}

private fun LazyListScope.preferenceChoices(
    choices: List<Pair<String, String>>,
    selected: Set<String>,
    onChange: (Set<String>) -> Unit
) {
    items(choices) { (value, label) ->
        SelectProfileChoice(label, value in selected) {
            onChange(if (value in selected) selected - value else selected + value)
        }
    }
}

@Composable
private fun PreferenceSectionTitle(title: String) {
    Text(
        title,
        color = GeoMeNowColors.Neutral900,
        fontSize = 16.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun TransactionModeChips(
    selected: Set<TransactionMode>,
    onToggle: (TransactionMode) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(TransactionMode.BUY, TransactionMode.RENT).forEach { option ->
            val isSelected = option in selected
            val optionLabel = when (option) {
                TransactionMode.BUY -> stringResource(R.string.profile_mode_buy)
                TransactionMode.RENT -> stringResource(R.string.profile_mode_rent)
                else -> option.name
            }
            Surface(
                onClick = { onToggle(option) },
                shape = RoundedCornerShape(20.dp),
                color = if (isSelected) GeoMeNowColors.Teal500 else GeoMeNowColors.Neutral100
            ) {
                Text(
                    optionLabel,
                    color = if (isSelected) GeoMeNowColors.White else GeoMeNowColors.Neutral800,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                )
            }
        }
    }
}

@Composable
private fun BudgetAmountSlider(
    currency: String,
    rentOnly: Boolean,
    budget: Float,
    sliderRange: ClosedFloatingPointRange<Float>,
    onBudget: (Float) -> Unit
) {
    val amount = NumberFormat.getIntegerInstance(Locale.US).format(budget.toLong())
    val periodSuffix = if (rentOnly) stringResource(R.string.profile_edit_month) else ""
    Text(
        "${budgetSymbol(currency)}$amount$periodSuffix",
        color = GeoMeNowColors.Teal700,
        fontSize = 30.sp,
        fontWeight = androidx.compose.ui.text.font.FontWeight.ExtraBold
    )
    Slider(
        value = budget.coerceIn(sliderRange.start, sliderRange.endInclusive),
        onValueChange = onBudget,
        valueRange = sliderRange
    )
}

@Composable
private fun CountStepper(label: String, value: Int, onChange: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        OutlinedButton(onClick = { onChange((value - 1).coerceAtLeast(0)) }) { Text("−") }
        Text(label, color = GeoMeNowColors.Neutral900, fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
        OutlinedButton(onClick = { onChange((value + 1).coerceAtMost(6)) }) { Text("+") }
    }
}

@Composable
private fun SelectProfileChoice(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(onClick = onClick, shape = RoundedCornerShape(16.dp), color = if (selected) GeoMeNowColors.Teal50 else GeoMeNowColors.White) {
        Text(label, color = if (selected) GeoMeNowColors.Teal700 else GeoMeNowColors.Neutral900, modifier = Modifier.fillMaxWidth().padding(18.dp), fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold)
    }
}
