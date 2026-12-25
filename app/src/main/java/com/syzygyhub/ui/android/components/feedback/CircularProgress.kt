package com.syzygyhub.ui.android.components.feedback

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/**
 * A circular progress indicator supporting both determinate ([progress] non-null,
 * a partial ring) and indeterminate ([progress] null) modes.
 */
@Composable
fun CircularProgress(
    modifier: Modifier = Modifier,
    progress: Float? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val label = if (progress == null) theme.strings.loading else theme.strings.progress
        val described = modifier.semantics { contentDescription = label }
        if (progress != null) {
            CircularProgressIndicator(
                progress = { if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f) },
                modifier = described,
                color = MaterialTheme.colorScheme.primary,
            )
        } else {
            CircularProgressIndicator(
                modifier = described,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
