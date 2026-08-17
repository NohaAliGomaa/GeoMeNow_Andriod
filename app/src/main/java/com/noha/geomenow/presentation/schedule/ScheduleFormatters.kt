package com.noha.geomenow.presentation.schedule

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.noha.geoarlearning.R
import com.noha.geoarlearning.domain.geomenow.model.common.Money
import com.noha.geoarlearning.domain.geomenow.model.viewing.ViewingType
import java.text.NumberFormat
import java.time.LocalDate
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import java.util.Currency
import java.util.Locale

internal object ScheduleFormatters {
    private fun locale(): Locale = Locale.getDefault()

    private fun shortDate(): DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEE, MMM d", locale())

    private fun longDate(): DateTimeFormatter =
        DateTimeFormatter.ofPattern("EEEE, MMMM d, yyyy", locale())

    private fun time(): DateTimeFormatter =
        DateTimeFormatter.ofPattern("h:mm a", locale())

    private fun monthYear(): DateTimeFormatter =
        DateTimeFormatter.ofPattern("MMMM yyyy", locale())

    fun formatMoney(price: Money): String {
        val formatter = NumberFormat.getCurrencyInstance(locale()).apply {
            maximumFractionDigits = 0
            try {
                currency = Currency.getInstance(price.currency)
            } catch (_: Exception) {
                // keep default
            }
        }
        val amount = formatter.format(price.amount)
        return price.period?.let { "$amount / $it" } ?: amount
    }

    fun formatSlotTime(iso: String): String =
        runCatching { OffsetDateTime.parse(iso).format(time()) }.getOrDefault(iso)

    fun formatShortDate(date: LocalDate): String = date.format(shortDate())

    fun formatLongDate(date: LocalDate): String = date.format(longDate())

    fun formatLongDateFromSlot(iso: String): String =
        runCatching { OffsetDateTime.parse(iso).toLocalDate().format(longDate()) }.getOrDefault(iso)

    fun formatMonthYear(year: Int, month: Int): String =
        LocalDate.of(year, month, 1).format(monthYear())

    fun agentFirstName(fullName: String): String =
        fullName.split(" ").firstOrNull().orEmpty().ifBlank { fullName }

    fun agentShortName(fullName: String): String {
        val parts = fullName.split(" ").filter { it.isNotBlank() }
        return when {
            parts.size >= 2 -> "${parts[0]} ${parts[1].first()}."
            parts.isNotEmpty() -> parts[0]
            else -> fullName
        }
    }

    @Composable
    fun viewingTypeLabel(type: ViewingType): String = when (type) {
        ViewingType.IN_PERSON -> stringResource(R.string.schedule_type_in_person_short)
        ViewingType.VIRTUAL -> stringResource(R.string.schedule_type_virtual_short)
    }
}
