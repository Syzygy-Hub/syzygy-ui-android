package com.syzygyhub.ui.android.components.inputs

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneNumberFormatTest {
    @Test
    fun `the shared specification pairs`() {
        listOf(
            Triple("+1", "5551234567", "(555) 123 - 4567"),
            Triple("+44", "7911123456", "7911 123456"),
            Triple("+44", "2079460958", "20 7946 0958"),
            Triple("+91", "9876543210", "98765 43210"),
            Triple("+91", "987654", "98765 4"),
            Triple("+91", "12345678901", "12345678901"),
            Triple("+49", "123", "123"),
            Triple("+49", "1234567", "123 4567"),
            Triple("+49", "12345678", "123 456 78"),
        ).forEach { (dialCode, digits, expected) ->
            assertEquals("$dialCode $digits", expected, formatPhoneNumber(digits, dialCode))
        }
    }

    @Test
    fun `plus one matches the single argument form`() {
        listOf("", "5", "555", "5551", "555123", "5551234", "5551234567", "55512345678", "+15551234567").forEach {
            assertEquals(formatPhoneNumber(it), formatPhoneNumber(it, "+1"))
        }
        assertEquals("(555", formatPhoneNumber("555"))
        assertEquals("(555) 123", formatPhoneNumber("555123"))
    }

    @Test
    fun `digits are never dropped`() {
        assertEquals("+919876543210", formatPhoneNumber("+919876543210", "+91"))
        assertEquals("12345678901", formatPhoneNumber("12345678901", "+44"))
        assertEquals("1234567890123456", formatPhoneNumber("1234567890123456", "+49"))
        assertEquals("123 456 789 012 345", formatPhoneNumber("123456789012345", "+49"))
        for (length in 1..15) {
            val digits = "123456789012345".take(length)
            listOf("+1", "+44", "+91", "+49").forEach { code ->
                assertEquals(digits, formatPhoneNumber(digits, code).filter { it.isDigit() })
            }
        }
        assertEquals("", formatPhoneNumber("", "+91"))
    }

    @Test
    fun `the field transformation keeps the cursor on the same digit`() {
        val shown = PhoneNumberTransformation("+1").filter(AnnotatedString("5551234567"))

        assertEquals("(555) 123 - 4567", shown.text.text)
        for (offset in 0..10) {
            val there = shown.offsetMapping.originalToTransformed(offset)
            assertEquals(offset, shown.offsetMapping.transformedToOriginal(there))
        }
        assertEquals(shown.text.length, shown.offsetMapping.originalToTransformed(10))
        assertEquals("+4420", PhoneNumberTransformation("+44").filter(AnnotatedString("+4420")).text.text)
    }

    @Test
    fun `any decimal digit counts and is shown as ASCII, superscripts do not`() {
        // Full-width, Arabic-Indic and (two UTF-16 units each) mathematical digits.
        listOf("\uFF19\uFF18765\u0664\u0663210", "\uD835\uDFD7\uD835\uDFD6765\u0664\u0663210").forEach {
            assertEquals("98765 43210", formatPhoneNumber(it, "+91"))
            assertEquals("(987) 654 - 3210", formatPhoneNumber(it))
            assertEquals("9876543210", sanitizePhoneNumber(it))
        }
        assertEquals("123 4567", formatPhoneNumber("123\u00B24567", "+49"))
    }

    @Test
    fun `a number starting with a plus is unchanged and one with no digits is empty`() {
        listOf("+44 7911", "  ((+4479", "\uFF0B447911123456", " (\uFF0B1").forEach {
            assertEquals(it, formatPhoneNumber(it, "+44"))
            assertEquals(it, formatPhoneNumber(it))
        }
        assertEquals("+", formatPhoneNumber("+"))
        assertEquals("+", formatPhoneNumber("+", "+91"))
        val arabicIndic = "\u0669\u0668\u0667\u0666\u0665\u0664\u0663\u0662\u0661\u0660"
        assertEquals("(987) 654 - 3210", formatPhoneNumber(arabicIndic))
        listOf("", "abc", "( ) -", "\u00B2").forEach {
            assertEquals("", formatPhoneNumber(it, "+91"))
            assertEquals("", formatPhoneNumber(it))
        }
    }

    @Test
    fun `the field shows other digits as ASCII also while it is focused`() {
        val typed = AnnotatedString("\uD835\uDFD7\uFF18")
        val shown = PhoneNumberTransformation("+91", grouped = false).filter(typed)

        assertEquals("98", shown.text.text)
        assertEquals(1, shown.offsetMapping.originalToTransformed(2))
        assertEquals(2, shown.offsetMapping.originalToTransformed(3))
        assertEquals(2, shown.offsetMapping.transformedToOriginal(1))
        assertEquals(3, shown.offsetMapping.transformedToOriginal(2))
    }
}
