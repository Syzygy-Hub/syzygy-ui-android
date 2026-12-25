package com.syzygyhub.ui.android.components.feedback

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** A determinate linear progress indicator, wrapping [LinearProgressIndicator]. */
@Composable
fun ProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val clamped = if (progress.isNaN()) 0f else progress.coerceIn(0f, 1f)
        val label = theme.strings.progress
        LinearProgressIndicator(
            progress = { clamped },
            modifier =
                modifier
                    .fillMaxWidth()
                    .semantics {
                        contentDescription = label
                        progressBarRangeInfo = ProgressBarRangeInfo(clamped, 0f..1f)
                    },
        )
    }
}
