package com.syzygyhub.ui.android.components.inputs

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Locale

/** Cases from Syzygy-Hub/.github engineering/conformance/ui.json, plus the edges around them. */
class InputParsingTest {
    private val us = Locale.US
    private val de = Locale.GERMANY

    private fun usd(typed: String) = parseCurrencyInput(typed, us)

    @Test
    fun `currency dot-locale-grouping`() = assertEquals(1250.0, usd("1,250").value)

    @Test
    fun `currency dot-locale-comma-decimal`() = assertEquals(12.5, usd("12,50").value)

    @Test
    fun `currency comma-locale`() = assertEquals(1250.75, parseCurrencyInput("1.250,75", de).value)

    @Test
    fun `currency trailing-separator`() = assertEquals(CurrencyInputResult("12.", 12.0), usd("12."))

    @Test
    fun `currency order-kept`() {
        var text = ""
        "1234567".forEach { text = usd(text + it).text }
        assertEquals(CurrencyInputResult("1234567", 1234567.0), usd(text))
    }

    @Test
    fun `currency fraction-limit`() = assertEquals(CurrencyInputResult("1.99", 1.99), usd("1.999"))

    @Test
    fun `currency empty-is-none`() {
        assertNull(usd("").value)
        assertNull(usd(".").value)
        assertNull(usd("abc").value)
    }

    @Test
    fun trailing_zeros_survive() = assertEquals(CurrencyInputResult("12.50", 12.5), usd("12.50"))

    @Test
    fun typing_grouped_thousands_one_key_at_a_time() {
        var text = ""
        "1,250,000".forEach { text = usd(text + it).text }
        assertEquals(CurrencyInputResult("1,250,000", 1_250_000.0), usd(text))
    }

    @Test
    fun yen_has_no_fraction_digits_and_never_merges_them_into_the_amount() {
        assertEquals(CurrencyInputResult("12.", 12.0), parseCurrencyInput("12.5", Locale.JAPAN))
        var text = ""
        "1,000".forEach { text = parseCurrencyInput(text + it, Locale.JAPAN).text }
        assertEquals(1000.0, parseCurrencyInput(text, Locale.JAPAN).value)
    }

    @Test
    fun second_decimal_separator_is_dropped() = assertEquals(CurrencyInputResult("1.25", 1.25), usd("1.2.5"))

    @Test
    fun non_breaking_grouping_and_dot_decimal_in_french() {
        assertEquals(1250.5, parseCurrencyInput("1\u202F250,5", Locale.FRANCE).value)
        assertEquals(12.5, parseCurrencyInput("12.5", Locale.FRANCE).value)
    }

    @Test
    fun formatted_app_values_have_no_grouping_and_parse_back() {
        for (locale in listOf(us, de, Locale.FRANCE, Locale("de", "CH"))) {
            val text = formatCurrencyInput(1234567.5, locale)
            assertEquals("$locale $text", 1234567.5, parseCurrencyInput(text, locale).value)
        }
        assertEquals("-50", formatCurrencyInput(-50.0, us))
        assertEquals("", formatCurrencyInput(null, us))
    }

    @Test
    fun `phone international-kept`() = assertEquals("+919876543210", sanitizePhoneNumber("+91 98765 43210"))

    @Test
    fun `phone max-fifteen`() = assertEquals("123456789012345", sanitizePhoneNumber("12345678901234567"))

    @Test
    fun phone_keeps_only_one_leading_plus() {
        assertEquals("+18005550199", sanitizePhoneNumber("(+1) 800+555-0199"))
        assertEquals("12", sanitizePhoneNumber("1+2"))
        assertEquals("+", sanitizePhoneNumber("+"))
        assertEquals("", sanitizePhoneNumber("abc"))
    }

    @Test
    fun `otp paste-strips`() = assertEquals("123456", sanitizeOneTimeCode("12-34 567", 6))

    @Test
    fun otp_full_paste_over_partial_input_replaces_it() {
        assertEquals("987654", nextOneTimeCode("12", "12987654", 6))
        assertEquals("123", nextOneTimeCode("12", "123", 6))
        assertEquals("1", nextOneTimeCode("12", "1", 6))
    }
}
