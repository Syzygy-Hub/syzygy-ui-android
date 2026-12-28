package com.syzygyhub.ui.android.components.inputs

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

private const val NANP_DIGITS = 10
private const val MAX_DIGITS = 15

/**
 * US-style grouping, "(555) 123 - 4567", for up to ten digits. A number that starts with "+", is
 * longer than that or has no digits is returned unchanged.
 */
fun formatPhoneNumber(number: String): String {
    val digits = groupableDigits(number, NANP_DIGITS) ?: return number
    return when (digits.length) {
        in 1..3 -> "($digits"
        in 4..6 -> "(${digits.take(3)}) ${digits.drop(3)}"
        else -> "(${digits.take(3)}) ${digits.substring(3, 6)} - ${digits.drop(6)}"
    }
}

/**
 * Groups [number] the way [dialCode]'s country writes it: "+1" as [formatPhoneNumber], "+44" as
 * 2-4-4 for numbers starting "20" and 4-6 otherwise, "+91" as 5-5, and any other code in threes,
 * keeping up to four digits for the last group. Digits are never dropped: a number that starts with
 * "+", or is longer than 10 digits ("+1", "+44", "+91") or 15 (others), is returned unchanged.
 */
fun formatPhoneNumber(
    number: String,
    dialCode: String,
): String {
    if (dialCode == "+1") return formatPhoneNumber(number)
    val limit = if (dialCode == "+44" || dialCode == "+91") NANP_DIGITS else MAX_DIGITS
    val digits = groupableDigits(number, limit) ?: return number
    val groups =
        when (dialCode) {
            "+44" -> if (digits.startsWith("20")) split(digits, 2, 4) else split(digits, 4)
            "+91" -> split(digits, 5)
            else -> inThrees(digits)
        }
    return groups.joinToString(" ")
}

/** The digits of [number] as ASCII, or null when it should be left as it is. */
private fun groupableDigits(
    number: String,
    limit: Int,
): String? {
    if (number.trimStart { !it.isDigit() && it != '+' }.startsWith('+')) return null
    val digits = number.filter { it.isDigit() }.map { Character.digit(it, 10) }.joinToString("")
    return digits.takeIf { it.length in 1..limit }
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

/** Shows a number made only of digits grouped for [dialCode]; the value itself is not touched. */
internal class PhoneNumberTransformation(
    private val dialCode: String,
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        val shown = if (original.all { it.isDigit() }) formatPhoneNumber(original, dialCode) else original
        if (shown == original) return TransformedText(text, OffsetMapping.Identity)
        // Where each digit ends up; the grouping characters are never digits.
        val positions = shown.indices.filter { shown[it].isDigit() }
        val mapping =
            object : OffsetMapping {
                override fun originalToTransformed(offset: Int): Int = positions.getOrNull(offset) ?: shown.length

                override fun transformedToOriginal(offset: Int): Int = positions.count { it < offset }
            }
        return TransformedText(AnnotatedString(shown), mapping)
    }
}
