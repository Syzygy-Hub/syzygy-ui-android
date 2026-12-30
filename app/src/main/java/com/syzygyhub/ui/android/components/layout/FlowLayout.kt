package com.syzygyhub.ui.android.components.layout

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import com.syzygyhub.ui.android.tokens.Spacing

/**
 * A wrapping row for chips/tags that flows to the next line when full. Wraps
 * Compose Foundation's native `FlowRow` (available in this project's Compose
 * Foundation version) rather than reimplementing wrapping layout from scratch.
 */
@Composable
fun FlowLayout(
    modifier: Modifier = Modifier,
    horizontalSpacing: Dp = Spacing.sm,
    verticalSpacing: Dp = Spacing.sm,
    theme: SyzygyTheme? = null,
    content: @Composable () -> Unit,
) {
    Themed(theme) { _ ->
        FlowRow(
            modifier = modifier,
            horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing),
            // Items of different heights, such as chips with and without a button, share a middle line.
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            content()
        }
    }
}
