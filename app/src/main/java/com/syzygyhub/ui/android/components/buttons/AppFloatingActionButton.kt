package com.syzygyhub.ui.android.components.buttons

import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import com.syzygyhub.foundation.contracts.analytics.AnalyticsProvider
import com.syzygyhub.foundation.contracts.logging.LoggerProtocol
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import com.syzygyhub.ui.android.tracking.tracked

/**
 * A circular, elevated primary-action button, themed with this library's tokens.
 * Named `AppFloatingActionButton` to avoid colliding with Material 3's own
 * `FloatingActionButton` composable.
 */
@Composable
fun AppFloatingActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        FloatingActionButton(
            onClick = onClick,
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription)
        }
    }
}

/** [AppFloatingActionButton] that records each tap as [trackingName] with the [logger] and [analytics] you pass. */
@Composable
fun AppFloatingActionButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    trackingName: String?,
    modifier: Modifier = Modifier,
    logger: LoggerProtocol? = null,
    analytics: AnalyticsProvider? = null,
    theme: SyzygyTheme? = null,
) {
    AppFloatingActionButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = tracked(trackingName, logger, analytics, onClick),
        modifier = modifier,
        theme = theme,
    )
}
