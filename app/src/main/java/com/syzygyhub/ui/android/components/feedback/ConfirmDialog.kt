package com.syzygyhub.ui.android.components.feedback

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import com.syzygyhub.ui.android.components.overlay.ModalDialog
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/**
 * A preset confirm/cancel modal built on top of [ModalDialog]. When [isDestructive] is true the
 * confirm button uses the destructive color.
 */
@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    confirmLabel: String? = null,
    cancelLabel: String? = null,
    isDestructive: Boolean = false,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        ModalDialog(onDismissRequest = onCancel) {
            Column(modifier = modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.padding(bottom = theme.spacing.sm).semantics { heading() },
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(bottom = theme.spacing.lg),
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onCancel) {
                        Text(cancelLabel ?: theme.strings.cancel)
                    }
                    TextButton(
                        onClick = onConfirm,
                        colors =
                            if (isDestructive) {
                                ButtonDefaults.textButtonColors(contentColor = theme.colors.destructive)
                            } else {
                                ButtonDefaults.textButtonColors()
                            },
                    ) {
                        Text(confirmLabel ?: theme.strings.confirm)
                    }
                }
            }
        }
    }
}
