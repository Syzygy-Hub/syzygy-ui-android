package com.syzygyhub.ui.android.components.buttons

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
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
fun DestructiveButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        Button(
            onClick = onClick,
            modifier =
                modifier
                    .defaultMinSize(minHeight = MinTouchTarget)
                    .semantics { contentDescription?.let { this.contentDescription = it } },
            enabled = enabled,
            shape = RoundedCornerShape(theme.radius.md),
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError,
                ),
        ) {
            Text(text = text)
        }
    }
}

/** [DestructiveButton] that records each tap as [trackingName] with the [logger] and [analytics] you pass. */
@Composable
fun DestructiveButton(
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
    DestructiveButton(
        text = text,
        onClick = tracked(trackingName, logger, analytics, onClick),
        modifier = modifier,
        enabled = enabled,
        contentDescription = contentDescription,
        theme = theme,
    )
}
