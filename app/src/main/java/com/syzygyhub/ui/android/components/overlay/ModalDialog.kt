package com.syzygyhub.ui.android.components.overlay

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

private val MaxDialogWidth = 560.dp

/**
 * A centered dialog card over the theme's translucent scrim. Named `ModalDialog` (not `Dialog`) to
 * avoid colliding with `androidx.compose.ui.window.Dialog`. It is shown in its own window, so it is
 * centered on the screen wherever it is called from.
 */
@Composable
fun ModalDialog(
    onDismissRequest: () -> Unit,
    theme: SyzygyTheme? = null,
    content: @Composable () -> Unit,
) {
    Themed(theme) { theme ->
        Dialog(
            onDismissRequest = onDismissRequest,
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            val window = (LocalView.current.parent as? DialogWindowProvider)?.window
            SideEffect { window?.setDimAmount(theme.colors.overlayAlpha) }
            Surface(
                shape = MaterialTheme.shapes.large,
                color = theme.colors.surface,
                contentColor = theme.colors.textPrimary,
                modifier = Modifier.padding(theme.spacing.lg).widthIn(max = MaxDialogWidth),
            ) {
                Column(modifier = Modifier.padding(theme.spacing.lg)) {
                    content()
                }
            }
        }
    }
}
