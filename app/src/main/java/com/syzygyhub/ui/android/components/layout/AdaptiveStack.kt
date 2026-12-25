package com.syzygyhub.ui.android.components.layout

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/**
 * Arranges [content] horizontally (a [Row]) when available width is at least
 * [breakpoint], and vertically (a [Column]) below it — read via [BoxWithConstraints].
 */
@Composable
fun AdaptiveStack(
    breakpoint: Dp,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
    content: @Composable () -> Unit,
) {
    Themed(theme) { _ ->
        BoxWithConstraints(modifier = modifier) {
            if (maxWidth >= breakpoint) {
                Row { content() }
            } else {
                Column { content() }
            }
        }
    }
}
