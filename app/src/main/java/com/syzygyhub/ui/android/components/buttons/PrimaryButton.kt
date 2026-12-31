package com.syzygyhub.ui.android.components.buttons

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.syzygyhub.foundation.contracts.analytics.AnalyticsProvider
import com.syzygyhub.foundation.contracts.logging.LoggerProtocol
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import com.syzygyhub.ui.android.tracking.tracked

private val MinTouchTarget = 48.dp

/** The main call-to-action. While [isLoading] it is disabled and shows a spinner over its label. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    isLoading: Boolean = false,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val loading = theme.strings.loading
        Button(
            onClick = onClick,
            modifier =
                modifier
                    .defaultMinSize(minHeight = MinTouchTarget)
                    .semantics {
                        contentDescription?.let { this.contentDescription = it }
                        if (isLoading) stateDescription = loading
                    },
            enabled = enabled && !isLoading,
            shape = RoundedCornerShape(theme.radius.md),
            colors = ButtonDefaults.buttonColors(),
        ) {
            Box(contentAlignment = Alignment.Center) {
                // The label keeps its space while loading so the button does not change size.
                Text(text = text, modifier = Modifier.alpha(if (isLoading) 0f else 1f))
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = LocalContentColor.current,
                        strokeWidth = 2.dp,
                    )
                }
            }
        }
    }
}

/** [PrimaryButton] that records each tap as [trackingName] with the [logger] and [analytics] you pass. */
@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    trackingName: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    contentDescription: String? = null,
    isLoading: Boolean = false,
    logger: LoggerProtocol? = null,
    analytics: AnalyticsProvider? = null,
    theme: SyzygyTheme? = null,
) {
    PrimaryButton(
        text = text,
        onClick = tracked(trackingName, logger, analytics, onClick),
        modifier = modifier,
        enabled = enabled,
        contentDescription = contentDescription,
        isLoading = isLoading,
        theme = theme,
    )
}
