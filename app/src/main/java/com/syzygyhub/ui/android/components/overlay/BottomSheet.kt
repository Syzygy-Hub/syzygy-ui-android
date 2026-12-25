package com.syzygyhub.ui.android.components.overlay

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** A bottom-anchored sheet with a dimmed scrim, wrapping [ModalBottomSheet]. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BottomSheet(
    onDismissRequest: () -> Unit,
    theme: SyzygyTheme? = null,
    content: @Composable () -> Unit,
) {
    Themed(theme) { theme ->
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = rememberModalBottomSheetState(),
            containerColor = theme.colors.surface,
            contentColor = theme.colors.textPrimary,
            scrimColor = theme.colors.scrim.copy(alpha = theme.colors.overlayAlpha),
        ) {
            Column(modifier = Modifier.padding(theme.spacing.lg)) {
                content()
            }
        }
    }
}
