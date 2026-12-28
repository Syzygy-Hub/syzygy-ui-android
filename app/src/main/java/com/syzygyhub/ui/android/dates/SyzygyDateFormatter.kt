package com.syzygyhub.ui.android.dates

import android.icu.text.RelativeDateTimeFormatter
import android.icu.text.RelativeDateTimeFormatter.AbsoluteUnit
import android.icu.text.RelativeDateTimeFormatter.Direction
import android.icu.text.RelativeDateTimeFormatter.RelativeUnit
import android.icu.util.ULocale
import com.syzygyhub.foundation.primitives.time.DateFormatting
import com.syzygyhub.foundation.primitives.time.SyzygyDateStyle
import com.syzygyhub.foundation.primitives.time.SyzygyTimestamp
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale
import kotlin.math.abs

private const val SECOND = 1_000L
private const val MINUTE = 60 * SECOND
private const val HOUR = 60 * MINUTE
private const val DAY = 24 * HOUR

/** Foundation [DateFormatting] built on the platform's formatters for [locale] and [zone]. */
class SyzygyDateFormatter(
    val locale: Locale = Locale.getDefault(),
    val zone: ZoneId = ZoneId.systemDefault(),
) : DateFormatting {
    override fun format(
        timestamp: SyzygyTimestamp,
        style: SyzygyDateStyle,
        now: SyzygyTimestamp,
    ): String =
        when (style) {
            SyzygyDateStyle.SHORT -> localized(DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT), timestamp)
            SyzygyDateStyle.MEDIUM -> localized(DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM), timestamp)
            SyzygyDateStyle.TIME -> localized(DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT), timestamp)
            SyzygyDateStyle.RELATIVE -> relative(timestamp.millisecondsSinceEpoch - now.millisecondsSinceEpoch)
        }

    private fun localized(
        formatter: DateTimeFormatter,
        timestamp: SyzygyTimestamp,
    ): String = formatter.withLocale(locale).withZone(zone).format(timestamp.toInstant())

    /** Whole minutes, hours or days away; under a minute is "now". */
    private fun relative(offset: Long): String {
        val formatter = RelativeDateTimeFormatter.getInstance(ULocale.forLocale(locale))
        val distance = abs(offset)
        if (distance < MINUTE) return formatter.format(Direction.PLAIN, AbsoluteUnit.NOW)
        val (size, unit) =
            when {
                distance < HOUR -> MINUTE to RelativeUnit.MINUTES
                distance < DAY -> HOUR to RelativeUnit.HOURS
                else -> DAY to RelativeUnit.DAYS
            }
        val direction = if (offset < 0) Direction.LAST else Direction.NEXT
        return formatter.format((distance / size).toDouble(), direction, unit)
    }
}
