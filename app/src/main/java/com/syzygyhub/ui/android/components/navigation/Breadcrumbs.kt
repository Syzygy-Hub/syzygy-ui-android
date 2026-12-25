package com.syzygyhub.ui.android.components.navigation

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** A horizontal trail of tappable navigation labels, separated by a "/" glyph. */
@Composable
fun Breadcrumbs(
    items: List<Pair<String, () -> Unit>>,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
            items.forEachIndexed { index, (label, onClick) ->
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color =
                        if (index == items.lastIndex) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            MaterialTheme.colorScheme.primary
                        },
                    modifier =
                        if (index == items.lastIndex) {
                            Modifier.semantics { selected = true }
                        } else {
                            Modifier
                                .clickable(role = Role.Button, onClick = onClick)
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .wrapContentSize()
                        },
                )
                if (index != items.lastIndex) {
                    Text(
                        text = " / ",
                        style = MaterialTheme.typography.labelMedium,
                        color = theme.colors.textTertiary,
                        modifier = Modifier.padding(horizontal = theme.spacing.xxs),
                    )
                }
            }
        }
    }
}
