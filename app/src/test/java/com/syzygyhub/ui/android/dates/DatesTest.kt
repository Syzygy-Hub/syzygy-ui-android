package com.syzygyhub.ui.android.dates

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.syzygyhub.foundation.primitives.time.SyzygyDateStyle
import com.syzygyhub.foundation.primitives.time.SyzygyTimestamp
import com.syzygyhub.ui.android.components.display.FormattedDateText
import com.syzygyhub.ui.android.components.inputs.DatePickerField
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZoneOffset
import java.util.Locale

@RunWith(AndroidJUnit4::class)
class DatesTest {
    @get:Rule
    val compose = createComposeRule()

    private val moment = at("2026-01-02T15:04:00Z")
    private val us = SyzygyDateFormatter(Locale.US, ZoneOffset.UTC)

    private fun at(text: String) = SyzygyTimestamp(Instant.parse(text).toEpochMilli())

    private fun relative(seconds: Long) =
        us.format(
            SyzygyTimestamp(moment.millisecondsSinceEpoch + seconds * 1_000),
            SyzygyDateStyle.RELATIVE,
            moment,
        )

    @Test
    fun theLocaleAndTimeZoneAreUsed() {
        assertEquals("1/2/26", us.format(moment, SyzygyDateStyle.SHORT, moment))
        assertEquals("Jan 2, 2026", us.format(moment, SyzygyDateStyle.MEDIUM, moment))
        // Newer JDKs put a narrow no-break space before PM.
        assertEquals("3:04 PM", us.format(moment, SyzygyDateStyle.TIME, moment).replace('\u202f', ' '))
        val german = SyzygyDateFormatter(Locale.GERMANY, ZoneId.of("Pacific/Auckland"))
        assertEquals("03.01.2026", german.format(moment, SyzygyDateStyle.MEDIUM, moment))
    }

    @Test
    fun relativeTextIsMeasuredFromNow() {
        assertEquals("now", relative(-20))
        assertEquals("5 minutes ago", relative(-5 * 60))
        assertEquals("in 2 hours", relative(2 * 3_600))
        assertEquals("3 days ago", relative(-3 * 86_400))
        val french = SyzygyDateFormatter(Locale.FRANCE, ZoneOffset.UTC)
        val text = french.format(at("2026-01-02T14:04:00Z"), SyzygyDateStyle.RELATIVE, moment)
        assertTrue(text, text.startsWith("il y a"))
    }

    @Test
    fun theFieldAndTheTextUseTheFormatter() {
        val farEast = SyzygyDateFormatter(Locale.US, ZoneId.of("Pacific/Kiritimati"))
        compose.setContent {
            androidx.compose.foundation.layout.Column {
                DatePickerField("Birthday", LocalDate.of(2026, 1, 2), {}, formatter = farEast)
                FormattedDateText(moment, formatter = us, style = SyzygyDateStyle.SHORT)
            }
        }

        compose.onNodeWithContentDescription("Birthday, Date picker: Jan 2, 2026").assertIsDisplayed()
        compose.onNodeWithText("1/2/26").assertIsDisplayed()
    }
}
