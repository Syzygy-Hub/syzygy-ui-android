package com.syzygyhub.ui.android.components.buttons

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.syzygyhub.foundation.contracts.analytics.AnalyticsProvider
import com.syzygyhub.foundation.contracts.logging.LoggerProtocol
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import com.syzygyhub.ui.android.tracking.tracked
import androidx.compose.material3.IconButton as Material3IconButton

private val MinTouchTarget = 48.dp

@Composable
fun IconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        Material3IconButton(
            onClick = onClick,
            modifier = modifier.size(MinTouchTarget),
            enabled = enabled,
            colors = IconButtonDefaults.iconButtonColors(),
        ) {
            Icon(imageVector = icon, contentDescription = contentDescription)
        }
    }
}

/** [IconButton] that records each tap as [trackingName] with the [logger] and [analytics] you pass. */
@Composable
fun IconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    trackingName: String?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    logger: LoggerProtocol? = null,
    analytics: AnalyticsProvider? = null,
    theme: SyzygyTheme? = null,
) {
    IconButton(
        icon = icon,
        contentDescription = contentDescription,
        onClick = tracked(trackingName, logger, analytics, onClick),
        modifier = modifier,
        enabled = enabled,
        theme = theme,
    )
}
