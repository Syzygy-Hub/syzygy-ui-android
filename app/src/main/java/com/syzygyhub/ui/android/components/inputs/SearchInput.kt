package com.syzygyhub.ui.android.components.inputs

import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import kotlinx.coroutines.delay

private val MinTouchTarget = 48.dp

/**
 * A search field with a leading icon, trailing clear button, and built-in
 * debounce: [onSearchTextChanged] gets the latest text once typing pauses, and never the same text
 * twice in a row. Cancel any request still running when a new one arrives. Named `SearchInput` (not `SearchBar`) to avoid colliding with
 * `androidx.compose.material3.SearchBar`.
 */
@Composable
fun SearchInput(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    debounceMillis: Long = 300L,
    onSearchTextChanged: ((String) -> Unit)? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val hint = placeholder ?: theme.strings.search
        val latestSearch by rememberUpdatedState(onSearchTextChanged)
        var lastSearched by rememberSaveable { mutableStateOf("") }
        // Restarted on every keystroke, so only the latest text is reported, and never twice in a row.
        LaunchedEffect(value) {
            if (value != lastSearched) {
                delay(debounceMillis)
                lastSearched = value
                latestSearch?.invoke(value)
            }
        }

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = { Text(hint) },
            modifier =
                modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = MinTouchTarget)
                    .semantics { contentDescription = hint },
            singleLine = true,
            leadingIcon = { Icon(imageVector = Icons.Filled.Search, contentDescription = null) },
            trailingIcon =
                if (value.isEmpty()) {
                    null
                } else {
                    {
                        IconButton(
                            onClick = { onValueChange("") },
                            modifier = Modifier.size(MinTouchTarget),
                        ) {
                            Icon(imageVector = Icons.Filled.Clear, contentDescription = theme.strings.clearSearch)
                        }
                    }
                },
        )
    }
}
