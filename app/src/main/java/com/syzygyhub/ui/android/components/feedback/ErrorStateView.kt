package com.syzygyhub.ui.android.components.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.syzygyhub.foundation.errors.SyzygyError
import com.syzygyhub.foundation.errors.isRetryable
import com.syzygyhub.ui.android.components.buttons.PrimaryButton
import com.syzygyhub.ui.android.theme.LocalSyzygyStateStrings
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/**
 * An icon, title, subtitle, and retry action for error states. Mirrors
 * [EmptyStateView]'s structure with a destructive-tinted icon and a
 * mandatory retry action.
 */
@Composable
fun ErrorStateView(
    title: String,
    subtitle: String,
    onRetryClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Filled.ErrorOutline,
    retryLabel: String? = null,
    theme: SyzygyTheme? = null,
) {
    ErrorContent(title, subtitle, onRetryClick, modifier, icon, retryLabel, theme)
}

/** The layout shared by both error views; there is no button without [onRetryClick]. */
@Composable
private fun ErrorContent(
    title: String,
    subtitle: String,
    onRetryClick: (() -> Unit)?,
    modifier: Modifier,
    icon: ImageVector,
    retryLabel: String?,
    theme: SyzygyTheme?,
) {
    Themed(theme) { theme ->
        Column(
            modifier =
                modifier
                    .fillMaxWidth()
                    .padding(theme.spacing.lg),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(theme.spacing.sm),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(48.dp),
            )
            Text(text = title, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            if (onRetryClick != null) {
                PrimaryButton(
                    text = retryLabel ?: theme.strings.retry,
                    onClick = onRetryClick,
                    modifier = Modifier.padding(top = theme.spacing.sm),
                )
            }
        }
    }
}

/**
 * The error view for a Foundation [SyzygyError]: its message under "Something went wrong". The retry
 * button shows only when the error [isRetryable] and [onRetryClick] is given.
 */
@Composable
fun ErrorStateView(
    error: SyzygyError,
    modifier: Modifier = Modifier,
    onRetryClick: (() -> Unit)? = null,
    icon: ImageVector = Icons.Filled.ErrorOutline,
    retryLabel: String? = null,
    theme: SyzygyTheme? = null,
) {
    ErrorContent(
        title = LocalSyzygyStateStrings.current.somethingWentWrong,
        subtitle = error.message,
        onRetryClick = onRetryClick.takeIf { error.isRetryable },
        modifier = modifier,
        icon = icon,
        retryLabel = retryLabel,
        theme = theme,
    )
}
