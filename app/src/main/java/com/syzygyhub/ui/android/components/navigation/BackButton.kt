package com.syzygyhub.ui.android.components.navigation

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.syzygyhub.foundation.contracts.analytics.AnalyticsProvider
import com.syzygyhub.foundation.contracts.logging.LoggerProtocol
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import com.syzygyhub.ui.android.tracking.tracked

private val MinTouchTarget = 48.dp

@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        IconButton(
            onClick = onClick,
            modifier = modifier.size(MinTouchTarget),
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = contentDescription ?: theme.strings.navigateBack,
            )
        }
    }
}

/** [BackButton] that records each tap as [trackingName] with the [logger] and [analytics] you pass. */
@Composable
fun BackButton(
    onClick: () -> Unit,
    trackingName: String?,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    logger: LoggerProtocol? = null,
    analytics: AnalyticsProvider? = null,
    theme: SyzygyTheme? = null,
) {
    BackButton(
        onClick = tracked(trackingName, logger, analytics, onClick),
        modifier = modifier,
        contentDescription = contentDescription,
        theme = theme,
    )
}
