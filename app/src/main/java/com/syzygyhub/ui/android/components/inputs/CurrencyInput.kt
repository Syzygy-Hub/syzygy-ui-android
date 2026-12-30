package com.syzygyhub.ui.android.components.inputs

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.components.layout.FieldLabel
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import java.text.NumberFormat
import java.util.Locale

private val MinTouchTarget = 48.dp

/**
 * A numeric text field with a currency symbol prefix (or suffix). Typed text is parsed by
 * [parseCurrencyInput]; [onValueChange] receives null when the field has no amount.
 */
@Composable
fun CurrencyInput(
    label: String,
    value: Double?,
    onValueChange: (Double?) -> Unit,
    modifier: Modifier = Modifier,
    locale: Locale = Locale.getDefault(),
    symbolPosition: CurrencySymbolPosition = CurrencySymbolPosition.PREFIX,
    enabled: Boolean = true,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { _ ->
        val currencyFormat = remember(locale) { NumberFormat.getCurrencyInstance(locale) }
        val fractionDigits = remember(locale) { currencyFractionDigits(locale) }
        // Locales without a country have no currency; show no symbol rather than the placeholder one.
        val currencySymbol =
            remember(locale) {
                currencyFormat.currency
                    ?.takeIf { it.currencyCode != "XXX" }
                    ?.getSymbol(locale)
                    .orEmpty()
            }
        val symbol: (@Composable () -> Unit)? =
            if (currencySymbol.isEmpty()) null else ({ Text(currencySymbol) })

        var text by remember(locale) { mutableStateOf(formatCurrencyInput(value, locale)) }
        // Only a new value from the app replaces the text, so "12." and "12.50" survive typing.
        val seen = remember(locale) { arrayOf(value) }
        if (seen[0] != value) {
            seen[0] = value
            if (value != parseCurrencyInput(text, locale, fractionDigits).value) {
                text = formatCurrencyInput(value, locale)
            }
        }

        OutlinedTextField(
            value = text,
            onValueChange = { typed ->
                val result = parseCurrencyInput(typed, locale, fractionDigits)
                text = result.text
                onValueChange(result.value)
            },
            label = { FieldLabel(label) },
            singleLine = true,
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            leadingIcon = if (symbolPosition == CurrencySymbolPosition.PREFIX) symbol else null,
            trailingIcon = if (symbolPosition == CurrencySymbolPosition.SUFFIX) symbol else null,
            modifier =
                modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = MinTouchTarget),
        )
    }
}

/** Where the currency symbol renders relative to a [CurrencyInput]'s numeric field. */
enum class CurrencySymbolPosition { PREFIX, SUFFIX }
