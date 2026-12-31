package com.syzygyhub.ui.android.components.display

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.syzygyhub.foundation.primitives.time.DateFormatting
import com.syzygyhub.foundation.primitives.time.SyzygyDateStyle
import com.syzygyhub.foundation.primitives.time.SyzygyTimestamp
import com.syzygyhub.ui.android.dates.SyzygyDateFormatter
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/**
 * [timestamp] written by [formatter] in [style]. [now] is what relative text is measured from; leave
 * it null for the current time (the text does not tick on its own).
 */
@Composable
fun FormattedDateText(
    timestamp: SyzygyTimestamp,
    modifier: Modifier = Modifier,
    formatter: DateFormatting = SyzygyDateFormatter(),
    style: SyzygyDateStyle = SyzygyDateStyle.MEDIUM,
    now: SyzygyTimestamp? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { _ ->
        Text(text = formatter.format(timestamp, style, now ?: SyzygyTimestamp.now()), modifier = modifier)
    }
}
