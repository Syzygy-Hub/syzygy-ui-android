package com.syzygyhub.ui.android.components.inputs

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.NumberFormat
import java.util.Locale

/** What a currency field should show ([text]) and report ([value], null when there is no amount). */
data class CurrencyInputResult(
    val text: String,
    val value: Double?,
)

/** Number of fraction digits of the [locale]'s currency (2 when the locale has no currency). */
fun currencyFractionDigits(locale: Locale): Int =
    NumberFormat
        .getCurrencyInstance(locale)
        .currency
        ?.defaultFractionDigits
        ?.takeIf { it >= 0 } ?: 2

/**
 * Parses what the user typed into a currency field.
 *
 * The decimal separator follows [locale]; the other of "." and "," is grouping, except that a single
 * such separator followed by one or two digits at the end is a decimal. Digits are never reordered,
 * trailing separators and zeros are kept, and digits beyond [fractionDigits] are dropped.
 */
fun parseCurrencyInput(
    typed: String,
    locale: Locale = Locale.getDefault(),
    fractionDigits: Int = currencyFractionDigits(locale),
): CurrencyInputResult {
    val localeDecimal = DecimalFormatSymbols.getInstance(locale).monetaryDecimalSeparator
    val otherSeparator = if (localeDecimal == ',') '.' else ','
    val kept =
        typed.filterIndexed { index, c ->
            c.isDigit() || c == localeDecimal || c == '.' || c == ',' || (c == '-' && index == 0)
        }

    var decimalIndex = kept.indexOf(localeDecimal)
    if (decimalIndex < 0 && fractionDigits > 0 && kept.count { it == otherSeparator } == 1) {
        val at = kept.indexOf(otherSeparator)
        if (kept.length - at - 1 in 1..2) decimalIndex = at
    }

    val text = StringBuilder()
    val number = StringBuilder()
    var fraction = 0
    kept.forEachIndexed { index, c ->
        when {
            c == '-' -> {
                text.append(c)
                number.append(c)
            }
            c.isDigit() -> {
                val inFraction = decimalIndex in 0 until index
                if (!inFraction || fraction < fractionDigits) {
                    if (inFraction) fraction++
                    text.append(c)
                    number.append(Character.digit(c, 10))
                }
            }
            index == decimalIndex -> {
                text.append(c)
                number.append('.')
            }
            // A repeated decimal separator is dropped; grouping separators stay as typed.
            c != localeDecimal -> text.append(c)
        }
    }

    val value = if (number.any { it.isDigit() }) number.toString().toDoubleOrNull() else null
    return CurrencyInputResult(text.toString(), value)
}

/** Text shown for an amount set by the app. No grouping, so editing it cannot change its meaning. */
internal fun formatCurrencyInput(
    value: Double?,
    locale: Locale,
    fractionDigits: Int = currencyFractionDigits(locale),
): String {
    if (value == null || !value.isFinite()) return ""
    val symbols = DecimalFormatSymbols.getInstance(locale)
    symbols.decimalSeparator = symbols.monetaryDecimalSeparator
    symbols.zeroDigit = '0'
    symbols.minusSign = '-'
    val format = DecimalFormat("0", symbols)
    format.maximumFractionDigits = fractionDigits
    return format.format(value)
}

private const val MAX_PHONE_DIGITS = 15

/** Every Unicode decimal digit in [text] as an ASCII one, in order. Superscripts are not digits. */
internal fun asciiDigits(text: String): String =
    buildString {
        var index = 0
        while (index < text.length) {
            val codePoint = text.codePointAt(index)
            if (Character.isDigit(codePoint)) append(Character.digit(codePoint, 10))
            index += Character.charCount(codePoint)
        }
    }

/** Keeps one leading "+" and up to 15 digits (converted to ASCII). Empty when nothing is left. */
fun sanitizePhoneNumber(typed: String): String {
    val plus = typed.trimStart { !it.isDigit() && it != '+' }.startsWith('+')
    val digits = asciiDigits(typed).take(MAX_PHONE_DIGITS)
    return if (plus) "+$digits" else digits
}

/** Keeps the digits of a typed or pasted one-time code, ignoring anything beyond [length]. */
fun sanitizeOneTimeCode(
    typed: String,
    length: Int = 6,
): String =
    typed
        .filter { it.isDigit() }
        .take(length)
        .map { Character.digit(it, 10) }
        .joinToString("")

/** Like [sanitizeOneTimeCode], but a complete code pasted after partial input replaces it. */
internal fun nextOneTimeCode(
    old: String,
    new: String,
    length: Int,
): String {
    val inserted = if (new.startsWith(old)) sanitizeOneTimeCode(new.substring(old.length), length) else ""
    return if (inserted.length == length) inserted else sanitizeOneTimeCode(new, length)
}
