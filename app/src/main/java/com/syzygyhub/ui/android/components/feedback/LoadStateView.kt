package com.syzygyhub.ui.android.components.feedback

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.syzygyhub.foundation.errors.isRetryable
import com.syzygyhub.foundation.primitives.state.LoadState
import com.syzygyhub.ui.android.components.buttons.SecondaryButton
import com.syzygyhub.ui.android.theme.LocalSyzygyStateStrings
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/**
 * Shows a Foundation [LoadState]. Without a value: [LoadingView] while loading, [empty] (by default
 * an [EmptyStateView]) when empty and the [ErrorStateView] when failed. With a value: [content],
 * with a small error notice above it if the last load failed. [retry] is offered on the error view,
 * and under the notice, when the error is retryable.
 */
@Composable
fun <T : Any> LoadStateView(
    state: LoadState<T>,
    modifier: Modifier = Modifier,
    retry: (() -> Unit)? = null,
    empty: (@Composable () -> Unit)? = null,
    theme: SyzygyTheme? = null,
    content: @Composable (T) -> Unit,
) {
    Themed(theme) { theme ->
        val value = state.value
        val error = state.error
        Column(modifier = modifier.fillMaxWidth()) {
            if (value != null) {
                if (error != null) {
                    InlineAlert(error.message, InlineAlertVariant.ERROR, Modifier.fillMaxWidth())
                    if (retry != null && error.isRetryable) {
                        SecondaryButton(
                            text = theme.strings.retry,
                            onClick = retry,
                            modifier = Modifier.align(Alignment.CenterHorizontally),
                        )
                    }
                }
                content(value)
            } else if (error != null) {
                ErrorStateView(error = error, onRetryClick = retry)
            } else if (state.isLoading) {
                LoadingView()
            } else if (empty != null) {
                empty()
            } else {
                DefaultEmptyView()
            }
        }
    }
}

@Composable
internal fun DefaultEmptyView() {
    val strings = LocalSyzygyStateStrings.current
    EmptyStateView(icon = Icons.Filled.Inbox, title = strings.emptyTitle, subtitle = strings.emptyMessage)
}
