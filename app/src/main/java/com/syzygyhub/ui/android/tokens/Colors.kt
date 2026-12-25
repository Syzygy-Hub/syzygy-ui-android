package com.syzygyhub.ui.android.tokens

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import com.syzygyhub.ui.android.theme.LocalSyzygyTheme

/**
 * Semantic color tokens as extensions on the Material 3 [ColorScheme]. They read the active
 * [com.syzygyhub.ui.android.theme.SyzygyTheme], so they follow light, dark and high contrast.
 */
object Colors {
    val ColorScheme.success: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.success

    val ColorScheme.onSuccess: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.onSuccess

    val ColorScheme.warning: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.warning

    val ColorScheme.onWarning: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.onWarning

    val ColorScheme.destructive: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.destructive

    val ColorScheme.onDestructive: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.onDestructive

    val ColorScheme.primaryMuted: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.primaryMuted

    val ColorScheme.primarySubtle: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.primarySubtle

    val ColorScheme.errorMuted: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.errorMuted

    val ColorScheme.destructiveMuted: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.destructiveMuted

    val ColorScheme.successMuted: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.successMuted

    val ColorScheme.warningMuted: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.warningMuted

    val ColorScheme.surfaceSecondary: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.surfaceSecondary

    val ColorScheme.surfaceTertiary: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.surfaceTertiary

    val ColorScheme.textTertiary: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.textTertiary

    val ColorScheme.textDisabled: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.textDisabled

    val ColorScheme.textInverse: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.textInverse

    val ColorScheme.overlay: Color
        @Composable @ReadOnlyComposable
        get() =
            LocalSyzygyTheme.current.colors.overlay
                .copy(alpha = LocalSyzygyTheme.current.colors.overlayAlpha)

    val ColorScheme.link: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.link

    val ColorScheme.focus: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.focus

    val ColorScheme.separator: Color
        @Composable @ReadOnlyComposable
        get() = LocalSyzygyTheme.current.colors.separator
}
