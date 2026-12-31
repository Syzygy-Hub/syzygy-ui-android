package com.syzygyhub.ui.android.components.inputs

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.syzygyhub.ui.android.components.layout.FieldLabel
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** A multi-line text input, matching [TextInput]'s visual conventions. */
@Composable
fun TextArea(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true,
    minLines: Int = 3,
    maxLines: Int = 6,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { FieldLabel(label) },
            modifier = modifier.fillMaxWidth(),
            enabled = enabled,
            isError = errorMessage != null,
            supportingText = errorMessage?.let { { Text(it) } },
            singleLine = false,
            minLines = minLines,
            maxLines = maxLines,
        )
    }
}
