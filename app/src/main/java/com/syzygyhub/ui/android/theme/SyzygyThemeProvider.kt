package com.syzygyhub.ui.android.theme

import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.compositionLocalWithComputedDefaultOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration

/**
 * The active [SyzygyTheme]. Without a [SyzygyThemeProvider] this is [SyzygyTheme.dark] or
 * [SyzygyTheme.default], following the system setting.
 */
val LocalSyzygyTheme =
    compositionLocalWithComputedDefaultOf {
        val night = LocalConfiguration.currentValue.uiMode and Configuration.UI_MODE_NIGHT_MASK
        if (night == Configuration.UI_MODE_NIGHT_YES) SyzygyTheme.dark else SyzygyTheme.default
    }

/** True once a theme has been mapped onto [MaterialTheme] higher up the tree. */
private val LocalSyzygyThemeApplied = compositionLocalOf { false }

/**
 * Provides a [SyzygyTheme] to the composition tree and maps it onto [MaterialTheme].
 *
 * With no [theme] the provider follows the system light/dark setting and updates live, using
 * [lightTheme] and [darkTheme] (the brand themes unless you supply your own). An explicit [theme] wins
 * over both. A nested provider that sets none of the three keeps the outer theme. [strings] overrides
 * the built-in text without fixing the theme.
 *
 * ```kotlin
 * SyzygyThemeProvider(
 *     lightTheme = SyzygyTheme.default.copy(colors = SyzygyColors.default.copy(primary = brandLight)),
 *     darkTheme = SyzygyTheme.dark.copy(colors = SyzygyColors.dark.copy(primary = brandDark)),
 * ) {
 *     PrimaryButton(text = "Hello", onClick = {})
 * }
 * ```
 */
@Composable
fun SyzygyThemeProvider(
    theme: SyzygyTheme? = null,
    strings: SyzygyStrings? = null,
    lightTheme: SyzygyTheme? = null,
    darkTheme: SyzygyTheme? = null,
    content: @Composable () -> Unit,
) {
    val base =
        when {
            theme != null -> theme
            lightTheme == null && darkTheme == null -> LocalSyzygyTheme.current
            isSystemInDarkTheme() -> darkTheme ?: SyzygyTheme.dark
            else -> lightTheme ?: SyzygyTheme.default
        }
    val resolved = if (strings == null) base else base.copy(strings = strings)
    ApplyTheme(resolved, mapMaterial = true, content = content)
}

/** Convenience accessor. */
@Composable
fun syzygyTheme(): SyzygyTheme = LocalSyzygyTheme.current

/**
 * Root of every component: makes sure Material controls use the Syzygy theme, both when a
 * component-level [theme] override is given and when there is no provider at all.
 */
@Composable
internal fun Themed(
    theme: SyzygyTheme?,
    content: @Composable (SyzygyTheme) -> Unit,
) {
    val ambient = LocalSyzygyTheme.current
    val mapMaterial = theme != null || !LocalSyzygyThemeApplied.current
    val resolved =
        when {
            theme == null -> ambient
            theme.strings == SyzygyStrings() -> theme.copy(strings = ambient.strings)
            else -> theme
        }
    ApplyTheme(resolved, mapMaterial) { content(resolved) }
}

@Composable
private fun ApplyTheme(
    theme: SyzygyTheme,
    mapMaterial: Boolean,
    content: @Composable () -> Unit,
) {
    val outerTextStyle = LocalTextStyle.current
    val outerContentColor = LocalContentColor.current
    val colorScheme = remember(theme.colors) { theme.colors.toColorScheme() }
    val typography = remember(theme.typography) { theme.typography.toMaterial() }
    val shapes = remember(theme.radius) { theme.radius.toShapes() }
    CompositionLocalProvider(LocalSyzygyTheme provides theme, LocalSyzygyThemeApplied provides true) {
        MaterialTheme(
            colorScheme = if (mapMaterial) colorScheme else MaterialTheme.colorScheme,
            typography = if (mapMaterial) typography else MaterialTheme.typography,
            shapes = if (mapMaterial) shapes else MaterialTheme.shapes,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides if (mapMaterial) theme.colors.textPrimary else outerContentColor,
                LocalTextStyle provides if (mapMaterial) LocalTextStyle.current else outerTextStyle,
                content = content,
            )
        }
    }
}
