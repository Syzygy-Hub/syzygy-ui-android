package com.syzygyhub.ui.android.components.display

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.components.layout.FittedText
import com.syzygyhub.ui.android.components.layout.LARGEST_SCALE_SIDE_BY_SIDE
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** A section title with an optional trailing text action (e.g. "See All"). */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val rowModifier =
            modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 32.dp)
                .padding(horizontal = theme.spacing.md)
        val header: @Composable (Modifier) -> Unit = { titleModifier ->
            FittedText(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                modifier = titleModifier.semantics { heading() },
            )
            if (actionLabel != null && onActionClick != null) {
                TextButton(onClick = onActionClick) {
                    Text(text = actionLabel)
                }
            }
        }
        if (LocalDensity.current.fontScale > LARGEST_SCALE_SIDE_BY_SIDE) {
            // In very large text the action moves below a title it does not fit beside.
            FlowRow(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.SpaceBetween,
                itemVerticalAlignment = Alignment.CenterVertically,
            ) { header(Modifier) }
        } else {
            Row(
                modifier = rowModifier,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) { header(Modifier.weight(1f)) }
        }
    }
}
