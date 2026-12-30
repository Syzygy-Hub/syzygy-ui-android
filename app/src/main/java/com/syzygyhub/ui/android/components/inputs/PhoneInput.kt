package com.syzygyhub.ui.android.components.inputs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.components.layout.FieldLabel
import com.syzygyhub.ui.android.components.layout.LARGEST_SCALE_SIDE_BY_SIDE
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** A single selectable country/dial-code entry for [PhoneInput]. */
data class PhoneCountry(
    val name: String,
    val flagEmoji: String,
    val dialCode: String,
    val isoCode: String,
)

/**
 * A deliberately minimal starter set of real countries (name, flag emoji,
 * dial code, ISO code) — 15 entries covering the most commonly needed
 * markets. Not exhaustive; pass your own list via [PhoneInput]'s `countries`
 * param (e.g. a fuller ISO-3166 table) to override without forking this file.
 */
val DefaultPhoneCountries =
    listOf(
        PhoneCountry("United States", "🇺🇸", "+1", "US"),
        PhoneCountry("Canada", "🇨🇦", "+1", "CA"),
        PhoneCountry("United Kingdom", "🇬🇧", "+44", "GB"),
        PhoneCountry("Ireland", "🇮🇪", "+353", "IE"),
        PhoneCountry("Australia", "🇦🇺", "+61", "AU"),
        PhoneCountry("New Zealand", "🇳🇿", "+64", "NZ"),
        PhoneCountry("Germany", "🇩🇪", "+49", "DE"),
        PhoneCountry("France", "🇫🇷", "+33", "FR"),
        PhoneCountry("Spain", "🇪🇸", "+34", "ES"),
        PhoneCountry("Italy", "🇮🇹", "+39", "IT"),
        PhoneCountry("India", "🇮🇳", "+91", "IN"),
        PhoneCountry("Japan", "🇯🇵", "+81", "JP"),
        PhoneCountry("China", "🇨🇳", "+86", "CN"),
        PhoneCountry("Brazil", "🇧🇷", "+55", "BR"),
        PhoneCountry("Mexico", "🇲🇽", "+52", "MX"),
    )

/**
 * A phone number text field with a tappable country-code prefix selector
 * (flag emoji + dial code) and a phone keyboard. [onValueChange] receives the number as cleaned by
 * [sanitizePhoneNumber] (empty when cleared). [onFormattedChange] receives `"{dialCode} {number}"`,
 * the number itself when it already starts with "+", or an empty string. While the field is not
 * focused it shows the number grouped by [formatPhoneNumber] for the chosen country.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PhoneInput(
    country: PhoneCountry,
    rawNumber: String,
    onCountryChange: (PhoneCountry) -> Unit,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    countries: List<PhoneCountry> = DefaultPhoneCountries,
    onFormattedChange: ((String) -> Unit)? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        var expanded by remember { mutableStateOf(false) }
        var numberFocused by remember { mutableStateOf(false) }
        val description = theme.strings.countryCode(country.name, country.dialCode)

        val countryField: @Composable (Modifier) -> Unit = { countryModifier ->
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = it },
                // The number field reserves 8dp above its outline for the label; match it.
                modifier = countryModifier.padding(top = 8.dp),
            ) {
                OutlinedTextField(
                    value = "${country.flagEmoji} ${country.dialCode}",
                    onValueChange = {},
                    readOnly = true,
                    singleLine = true,
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .semantics { contentDescription = description },
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    matchAnchorWidth = false,
                ) {
                    countries.forEach { entry ->
                        DropdownMenuItem(
                            text = { Text("${entry.flagEmoji} ${entry.name} (${entry.dialCode})") },
                            onClick = {
                                onCountryChange(entry)
                                expanded = false
                            },
                        )
                    }
                }
            }
        }
        val numberField: @Composable (Modifier) -> Unit = { numberModifier ->
            OutlinedTextField(
                value = rawNumber,
                onValueChange = { typed ->
                    val number = sanitizePhoneNumber(typed)
                    onValueChange(number)
                    onFormattedChange?.invoke(
                        if (number.isEmpty() || number.startsWith("+")) number else "${country.dialCode} $number",
                    )
                },
                label = { FieldLabel(label ?: theme.strings.phoneNumber) },
                singleLine = true,
                // Grouped for reading when not being edited: regrouping while typing drops keys.
                visualTransformation = PhoneNumberTransformation(country.dialCode, grouped = !numberFocused),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier =
                    numberModifier
                        .defaultMinSize(minHeight = 48.dp)
                        .onFocusChanged { numberFocused = it.isFocused }
                        .semantics { contentType = ContentType.PhoneNumber },
            )
        }
        // Side by side there is no room for the code and the number in very large text.
        if (LocalDensity.current.fontScale > LARGEST_SCALE_SIDE_BY_SIDE) {
            Column(
                modifier = modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                countryField(Modifier.fillMaxWidth())
                numberField(Modifier.fillMaxWidth())
            }
        } else {
            Row(modifier = modifier.fillMaxWidth()) {
                countryField(Modifier.width(128.dp))
                numberField(Modifier.weight(1f).padding(start = 8.dp))
            }
        }
    }
}
