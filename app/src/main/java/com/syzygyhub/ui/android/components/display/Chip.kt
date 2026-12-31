package com.syzygyhub.ui.android.components.display

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

private val PillHeight = 32.dp

/** A compact tag/chip with an optional trailing remove button. */
@Composable
fun Chip(
    text: String,
    modifier: Modifier = Modifier,
    onRemove: (() -> Unit)? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val fill = MaterialTheme.colorScheme.surfaceVariant
        val pillHeight = PillHeight * maxOf(1f, LocalDensity.current.fontScale)
        Row(
            modifier =
                modifier
                    // Both kinds of chip have a pill of the same height.
                    .heightIn(min = pillHeight)
                    .drawBehind {
                        // A removable chip is 48dp tall for its button, but the pill keeps the usual height.
                        val height = if (onRemove == null) size.height else minOf(size.height, pillHeight.toPx())
                        drawRoundRect(
                            color = fill,
                            topLeft = Offset(0f, (size.height - height) / 2),
                            size = Size(size.width, height),
                            cornerRadius = CornerRadius(height / 2),
                        )
                    }.padding(
                        start = theme.spacing.sm,
                        end = if (onRemove == null) theme.spacing.sm else 0.dp,
                        top = if (onRemove == null) theme.spacing.xs else 0.dp,
                        bottom = if (onRemove == null) theme.spacing.xs else 0.dp,
                    ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = text, style = MaterialTheme.typography.labelMedium)
            if (onRemove != null) {
                IconButton(onClick = onRemove, modifier = Modifier.size(48.dp)) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = theme.strings.remove(text),
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
