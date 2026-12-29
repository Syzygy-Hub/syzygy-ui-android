package com.syzygyhub.ui.android.components.inputs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.syzygyhub.foundation.primitives.validation.ValidationRule
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import com.syzygyhub.ui.android.tokens.AppTypography.caption

/**
 * A generic label + content-slot wrapper for form fields, with optional
 * [error] (shown in the Material 3 error color) or [helperText] (shown in
 * `onSurfaceVariant` when [error] is null).
 */
@Composable
fun FormField(
    label: String,
    modifier: Modifier = Modifier,
    error: String? = null,
    helperText: String? = null,
    theme: SyzygyTheme? = null,
    content: @Composable () -> Unit,
) {
    Themed(theme) { theme ->
        Column(modifier = modifier) {
            Text(text = label, style = MaterialTheme.typography.labelMedium)
            Spacer(modifier = Modifier.height(theme.spacing.xs))
            content()
            val explicit = error?.ifEmpty { null }
            val message = explicit ?: helperText
            if (message != null) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.caption,
                    color =
                        if (explicit != null) {
                            MaterialTheme.colorScheme.error
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        },
                )
            }
        }
    }
}

/** Every message from every rule in [rules] that [value] fails, in rule order. */
fun <T> validationMessages(
    value: T,
    rules: List<ValidationRule<T>>,
): List<String> = rules.flatMap { it.validate(value).errorMessages }

/**
 * A [FormField] that checks [value] against [rules] and shows the first message once [value] has
 * changed from what it was at first, or at once when [showErrors] is true (set it on submit). An
 * explicit [error] wins over the rules; an empty one counts as none.
 */
@Composable
fun <T> FormField(
    label: String,
    value: T,
    rules: List<ValidationRule<T>>,
    modifier: Modifier = Modifier,
    showErrors: Boolean = false,
    error: String? = null,
    helperText: String? = null,
    theme: SyzygyTheme? = null,
    content: @Composable () -> Unit,
) {
    val initial = remember { value }
    var changedBefore by rememberSaveable { mutableStateOf(false) }
    val changed = changedBefore || value != initial
    SideEffect { changedBefore = changed }
    val ruleMessage = if (showErrors || changed) validationMessages(value, rules).firstOrNull() else null
    FormField(
        label = label,
        modifier = modifier,
        error = error?.ifEmpty { null } ?: ruleMessage,
        helperText = helperText,
        theme = theme,
        content = content,
    )
}
