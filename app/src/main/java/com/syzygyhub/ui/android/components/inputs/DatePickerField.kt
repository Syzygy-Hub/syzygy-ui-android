package com.syzygyhub.ui.android.components.inputs

import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.syzygyhub.foundation.primitives.time.DateFormatting
import com.syzygyhub.foundation.primitives.time.SyzygyDateStyle
import com.syzygyhub.foundation.primitives.time.SyzygyTimestamp
import com.syzygyhub.ui.android.dates.SyzygyDateFormatter
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

/** A tappable field that opens Material 3's [DatePickerDialog], showing the formatted [date] when closed. */
@Composable
fun DatePickerField(
    label: String,
    date: LocalDate?,
    onDateChange: (LocalDate) -> Unit,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
) {
    DatePickerContent(
        label = label,
        date = date,
        selectedDateText = date?.format(DateTimeFormatter.ISO_LOCAL_DATE) ?: "",
        onDateChange = onDateChange,
        modifier = modifier,
        theme = theme,
    )
}

/** A [DatePickerField] that shows its value through [formatter] in [style]. */
@Composable
fun DatePickerField(
    label: String,
    date: LocalDate?,
    onDateChange: (LocalDate) -> Unit,
    formatter: DateFormatting,
    modifier: Modifier = Modifier,
    style: SyzygyDateStyle = SyzygyDateStyle.MEDIUM,
    theme: SyzygyTheme? = null,
) {
    DatePickerContent(
        label = label,
        date = date,
        selectedDateText = date?.let { formatDay(it, formatter, style) } ?: "",
        onDateChange = onDateChange,
        modifier = modifier,
        theme = theme,
    )
}

/** Noon in the formatter's zone (the device's for other formatters), so the day cannot shift. */
private fun formatDay(
    date: LocalDate,
    formatter: DateFormatting,
    style: SyzygyDateStyle,
): String {
    val zone = (formatter as? SyzygyDateFormatter)?.zone ?: ZoneId.systemDefault()
    val noon = date.atTime(12, 0).atZone(zone).toInstant()
    return formatter.format(SyzygyTimestamp(noon.toEpochMilli()), style, SyzygyTimestamp.now())
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePickerContent(
    label: String,
    date: LocalDate?,
    selectedDateText: String,
    onDateChange: (LocalDate) -> Unit,
    modifier: Modifier,
    theme: SyzygyTheme?,
) {
    Themed(theme) { theme ->
        var isOpen by remember { mutableStateOf(false) }

        PickerField(
            label = label,
            text = selectedDateText,
            description = theme.strings.datePicker(selectedDateText),
            onClick = { isOpen = true },
            modifier = modifier,
        )

        if (isOpen) {
            val state =
                rememberDatePickerState(
                    initialSelectedDateMillis =
                        date?.atStartOfDay(ZoneOffset.UTC)?.toInstant()?.toEpochMilli(),
                )
            DatePickerDialog(
                onDismissRequest = { isOpen = false },
                confirmButton = {
                    TextButton(onClick = {
                        state.selectedDateMillis?.let { millis ->
                            onDateChange(
                                Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate(),
                            )
                        }
                        isOpen = false
                    }) { Text(theme.strings.ok) }
                },
                dismissButton = {
                    TextButton(onClick = { isOpen = false }) { Text(theme.strings.cancel) }
                },
            ) {
                DatePicker(state = state)
            }
        }
    }
}
