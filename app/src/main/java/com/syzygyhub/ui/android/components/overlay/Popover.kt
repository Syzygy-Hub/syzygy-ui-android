package com.syzygyhub.ui.android.components.overlay

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/**
 * An anchored floating content bubble, typically triggered by a tap on the caller's
 * anchor composable. Compose has no true native popover primitive (unlike SwiftUI), so
 * this wraps [Popup] and styles it with this library's surface/radius/elevation tokens.
 */
@Composable
fun Popover(
    isVisible: Boolean,
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    offset: IntOffset = IntOffset(0, 0),
    theme: SyzygyTheme? = null,
    content: @Composable () -> Unit,
) {
    Themed(theme) { theme ->
        if (isVisible) {
            Popup(
                offset = offset,
                onDismissRequest = onDismissRequest,
                properties = PopupProperties(focusable = true),
            ) {
                Surface(
                    modifier = modifier.clip(RoundedCornerShape(theme.radius.md)),
                    shape = RoundedCornerShape(theme.radius.md),
                    tonalElevation = theme.elevation.md,
                    shadowElevation = theme.elevation.md,
                    color = theme.colors.surface,
                    contentColor = theme.colors.textPrimary,
                ) {
                    Box(modifier = Modifier.padding(theme.spacing.md)) {
                        content()
                    }
                }
            }
        }
    }
}
