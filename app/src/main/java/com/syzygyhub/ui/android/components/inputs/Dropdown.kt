package com.syzygyhub.ui.android.components.inputs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.syzygyhub.ui.android.components.layout.FieldLabel
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/**
 * A labeled dropdown / picker, selecting from a fixed list of options. A null [selection] shows an
 * empty field. With [searchable] the field can be typed in to filter the options.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> Dropdown(
    label: String,
    selection: T?,
    options: List<T>,
    onSelectionChange: (T) -> Unit,
    optionTitle: (T) -> String,
    modifier: Modifier = Modifier,
    searchable: Boolean = false,
    placeholder: String? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        var expanded by remember { mutableStateOf(false) }
        var query by remember { mutableStateOf("") }
        val shownOptions =
            if (searchable && query.isNotBlank()) {
                options.filter { optionTitle(it).contains(query, ignoreCase = true) }
            } else {
                options
            }
        val hint = placeholder ?: if (searchable) theme.strings.searchOptionsPlaceholder else null

        fun setExpanded(open: Boolean) {
            expanded = open
            if (!open) query = ""
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { setExpanded(it) },
            modifier = modifier.fillMaxWidth(),
        ) {
            OutlinedTextField(
                value = if (searchable && expanded) query else selection?.let(optionTitle).orEmpty(),
                onValueChange = {
                    if (searchable) {
                        query = it
                        expanded = true
                    }
                },
                readOnly = !searchable,
                label = { FieldLabel(label) },
                placeholder = hint?.let { { Text(it) } },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            if (searchable) {
                                ExposedDropdownMenuAnchorType.PrimaryEditable
                            } else {
                                ExposedDropdownMenuAnchorType.PrimaryNotEditable
                            },
                        ),
            )
            ExposedDropdownMenu(expanded = expanded, onDismissRequest = { setExpanded(false) }) {
                shownOptions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(optionTitle(option)) },
                        onClick = {
                            onSelectionChange(option)
                            setExpanded(false)
                        },
                    )
                }
            }
        }
    }
}
