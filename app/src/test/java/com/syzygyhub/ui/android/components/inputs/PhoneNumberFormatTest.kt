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
}
