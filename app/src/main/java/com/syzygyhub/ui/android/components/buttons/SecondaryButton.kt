package com.syzygyhub.ui.android.components.buttons

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.syzygyhub.foundation.contracts.analytics.AnalyticsProvider
import com.syzygyhub.foundation.contracts.logging.LoggerProtocol
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import com.syzygyhub.ui.android.tracking.tracked

private val MinTouchTarget = 48.dp

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        OutlinedButton(
            onClick = onClick,
            modifier =
                modifier
                    .defaultMinSize(minHeight = MinTouchTarget)
                    .semantics { contentDescription?.let { this.contentDescription = it } },
            enabled = enabled,
            shape = RoundedCornerShape(theme.radius.md),
        ) {
            Text(text = text)
        }
    }
}

/** [SecondaryButton] that records each tap as [trackingName] with the [logger] and [analytics] you pass. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    trackingName: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    logger: LoggerProtocol? = null,
    analytics: AnalyticsProvider? = null,
    theme: SyzygyTheme? = null,
) {
    SecondaryButton(
        text = text,
        onClick = tracked(trackingName, logger, analytics, onClick),
        modifier = modifier,
        enabled = enabled,
        contentDescription = contentDescription,
        theme = theme,
    )
}
