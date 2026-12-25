package com.syzygyhub.ui.android.components.inputs

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.material3.MultiChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

private val MinTouchTarget = 48.dp

/**
 * An inline, single-row segmented picker for switching between a small set
 * of content states — distinct from `TabBar`/`FloatingTabBar`, which
 * are for primary app navigation, not in-place content switching.
 */
@Composable
fun <T> SegmentedControl(
    options: List<T>,
    selection: T,
    onSelectionChange: (T) -> Unit,
    optionTitle: (T) -> String,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { _ ->
        SingleChoiceSegmentedButtonRow(modifier = modifier) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = option == selection,
                    onClick = { onSelectionChange(option) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    modifier = Modifier.defaultMinSize(minHeight = MinTouchTarget),
                    label = { Text(optionTitle(option)) },
                )
            }
        }
    }
}

/** Multi-select [SegmentedControl]: any number of [options] can be on at once. */
@Composable
fun <T> SegmentedControl(
    options: List<T>,
    selections: Set<T>,
    onSelectionsChange: (Set<T>) -> Unit,
    optionTitle: (T) -> String,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { _ ->
        MultiChoiceSegmentedButtonRow(modifier = modifier) {
            options.forEachIndexed { index, option ->
                SegmentedButton(
                    checked = option in selections,
                    onCheckedChange = { on ->
                        onSelectionsChange(if (on) selections + option else selections - option)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    modifier = Modifier.defaultMinSize(minHeight = MinTouchTarget),
                    label = { Text(optionTitle(option)) },
                )
            }
        }
    }
}
