package com.syzygyhub.ui.android.components.feedback

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import kotlinx.coroutines.delay

/**
 * A themed, opinionated snackbar. Named `AppSnackbar` to avoid colliding with Material 3's
 * own `Snackbar` composable. This library favors small, no-hidden-global-state composables
 * (as [com.syzygyhub.ui.android.components.overlay.BottomSheet]/`ModalDialog` do), so rather
 * than wiring into Material 3's `SnackbarHost`/`SnackbarHostState` system, this is a standalone
 * presentational composable: a consumer conditionally shows it in a `Box` with
 * `Modifier.align(Alignment.BottomCenter)`, and it auto-dismisses itself via [LaunchedEffect].
 */
@Composable
fun AppSnackbar(
    message: String,
    isVisible: Boolean,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    durationMillis: Long = 4000,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val latestDismiss by rememberUpdatedState(onDismiss)
        val accessibility = LocalAccessibilityManager.current
        LaunchedEffect(isVisible, message, durationMillis) {
            if (isVisible) {
                // Gives screen reader and switch users the longer time they asked the system for.
                val timeout =
                    accessibility?.calculateRecommendedTimeoutMillis(
                        originalTimeoutMillis = durationMillis,
                        containsText = true,
                    ) ?: durationMillis
                delay(timeout)
                latestDismiss()
            }
        }

        if (isVisible) {
            Surface(
                modifier = modifier.semantics { liveRegion = LiveRegionMode.Polite },
                shape = RoundedCornerShape(theme.radius.md),
                color = theme.colors.textPrimary,
                contentColor = theme.colors.textInverse,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = theme.spacing.md, vertical = theme.spacing.sm),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(text = message, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
}
