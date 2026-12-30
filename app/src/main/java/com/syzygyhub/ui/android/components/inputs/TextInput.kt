package com.syzygyhub.ui.android.components.inputs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.components.layout.FieldLabel
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import com.syzygyhub.ui.android.tokens.AppTypography.caption

private val MinTouchTarget = 48.dp

@Composable
fun TextInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    errorMessage: String? = null,
    enabled: Boolean = true,
    contentDescription: String? = null,
    maxLength: Int? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        Column(modifier = modifier) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                label = { FieldLabel(label) },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = MinTouchTarget)
                        .semantics { contentDescription?.let { this.contentDescription = it } },
                enabled = enabled,
                isError = errorMessage != null,
                supportingText = errorMessage?.let { { Text(it) } },
                singleLine = true,
            )
            if (maxLength != null) {
                val characterCount = theme.strings.characterCount(value.length, maxLength)
                Text(
                    text = "${value.length}/$maxLength",
                    style = MaterialTheme.typography.caption,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .semantics { this.contentDescription = characterCount },
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}
