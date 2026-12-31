package com.syzygyhub.ui.android.components.inputs

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

private const val NANP_DIGITS = 10
private const val MAX_DIGITS = 15
private const val FULL_WIDTH_PLUS = '\uFF0B'

/**
 * US-style grouping, "(555) 123 - 4567", for up to ten digits. Any Unicode decimal digit counts and
 * is shown as ASCII. A number that starts with "+" (or the full-width plus; white space and "(" before
 * it are ignored) or has more than ten digits is returned unchanged. One with no digits gives an empty
 * string.
 */
fun formatPhoneNumber(number: String): String {
    if (startsWithPlus(number)) return number
    val digits = asciiDigits(number)
    return when (digits.length) {
        0 -> ""
        in 1..3 -> "($digits"
        in 4..6 -> "(${digits.take(3)}) ${digits.drop(3)}"
        in 7..NANP_DIGITS -> "(${digits.take(3)}) ${digits.substring(3, 6)} - ${digits.drop(6)}"
        else -> number
    }
}

/**
 * Groups [number] the way [dialCode]'s country writes it: "+1" as [formatPhoneNumber], "+44" as
 * 2-4-4 for numbers starting "20" and 4-6 otherwise, "+91" as 5-5, and any other code in threes,
 * keeping up to four digits for the last group. Digits are never dropped: a number that starts with
 * "+" or the full-width plus, or is longer than 10 digits ("+1", "+44", "+91") or 15 (others), is
 * returned unchanged. One with no digits gives an empty string.
 */
fun formatPhoneNumber(
    number: String,
    dialCode: String,
): String {
    if (dialCode == "+1") return formatPhoneNumber(number)
    if (startsWithPlus(number)) return number
    val digits = asciiDigits(number)
    val limit = if (dialCode == "+44" || dialCode == "+91") NANP_DIGITS else MAX_DIGITS
    if (digits.length > limit) return number
    val groups =
        when (dialCode) {
            "+44" -> if (digits.startsWith("20")) split(digits, 2, 4) else split(digits, 4)
            "+91" -> split(digits, 5)
            else -> inThrees(digits)
        }
    return groups.joinToString(" ")
}

private fun startsWithPlus(number: String): Boolean {
    val first = number.firstOrNull { !it.isWhitespace() && it != '(' }
    return first == '+' || first == FULL_WIDTH_PLUS
}

/** Cuts [digits] after each of [sizes]; what is left is the last group. */
private fun split(
    digits: String,
    vararg sizes: Int,
): List<String> {
    var rest = digits
    val groups =
        sizes.map { size ->
            rest.take(size).also { rest = rest.drop(size) }
        }
    return (groups + rest).filter { it.isNotEmpty() }
}

private fun inThrees(digits: String): List<String> {
    var rest = digits
    val groups = mutableListOf<String>()
    while (rest.length > 4) {
        groups += rest.take(3)
        rest = rest.drop(3)
    }
    return groups + rest
}

/**
 * Shows a number made only of digits as ASCII digits, grouped for [dialCode] when [grouped]; the
 * value itself is not touched.
 */
internal class PhoneNumberTransformation(
    private val dialCode: String,
    private val grouped: Boolean = true,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        val digits = asciiDigits(original)
        // Where each digit ends in the value; some digits take two UTF-16 units.
        val ends = mutableListOf<Int>()
        var index = 0
        while (index < original.length) {
            val codePoint = original.codePointAt(index)
            index += Character.charCount(codePoint)
            if (!Character.isDigit(codePoint)) return TransformedText(text, OffsetMapping.Identity)
            ends += index
        }
        val formatted = if (grouped) formatPhoneNumber(original, dialCode) else original
        val shown = if (formatted == original) digits else formatted
        if (shown == original) return TransformedText(text, OffsetMapping.Identity)
        // Where each digit ends up; the grouping characters are never digits.
        val positions = shown.indices.filter { shown[it].isDigit() }
        val mapping =
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int =
                    positions.getOrNull(ends.count { it <= offset }) ?: shown.length

                override fun transformedToOriginal(offset: Int): Int {
                    val before = positions.count { it < offset }
                    return if (before == 0) 0 else ends[before - 1]
                }
            }
        return TransformedText(AnnotatedString(shown), mapping)
    }
}
