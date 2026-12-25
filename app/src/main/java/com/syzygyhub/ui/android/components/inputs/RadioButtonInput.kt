package com.syzygyhub.ui.android.components.inputs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.selection.selectable
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

private val MinTouchTarget = 48.dp

/**
 * A single labeled radio option. Compose several with shared parent state to
 * build a radio group. Named `RadioButtonInput` (not `RadioButton`) to avoid
 * colliding with `androidx.compose.material3.RadioButton`.
 */
@Composable
fun RadioButtonInput(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        Row(
            modifier =
                modifier
                    .defaultMinSize(minHeight = MinTouchTarget)
                    .selectable(selected = selected, onClick = onClick, role = Role.RadioButton),
            horizontalArrangement = Arrangement.spacedBy(theme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = selected, onClick = null)
            Text(text = label)
        }
    }
}
