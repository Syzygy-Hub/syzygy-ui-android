package com.syzygyhub.ui.android.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.test.junit4.createComposeRule
import com.syzygyhub.ui.android.components.display.Accordion
import com.syzygyhub.ui.android.components.display.AccordionSection
import com.syzygyhub.ui.android.tokens.Colors
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
class ThemeTest {
    @get:Rule
    val compose = createComposeRule()

    /** A library component with a content slot, to read what the theme looks like inside it. */
    @androidx.compose.runtime.Composable
    private fun Expanded(
        theme: SyzygyTheme? = null,
        content: @androidx.compose.runtime.Composable () -> Unit,
    ) = Accordion(listOf(AccordionSection("t", content)), initiallyOpenIndices = setOf(0), theme = theme)

    private fun Color.hex() = "#%06X".format(toArgb() and 0xFFFFFF)

    private fun assertMatchesGenerated(
        colors: SyzygyColors,
        tokens: Any,
    ) {
        val fields = tokens.javaClass.declaredFields.filter { it.type == Long::class.javaPrimitiveType }
        assertEquals(35 - 1, fields.size)
        fields.forEach { field ->
            field.isAccessible = true
            val getter = "get" + field.name.replaceFirstChar { it.uppercase() }
            // Color is a value class, so its getter has a mangled name and returns the packed value.
            val method = colors.javaClass.methods.single { it.name.startsWith("$getter-") }
            val actual = Color((method.invoke(colors) as Long).toULong())
            assertEquals(field.name, Color(field.getLong(null)), actual)
        }
    }

    @Test
    fun every_theme_color_equals_the_generated_token() {
        assertMatchesGenerated(SyzygyTheme.default.colors, SyzygyColorTokens.Light)
        assertMatchesGenerated(SyzygyTheme.dark.colors, SyzygyColorTokens.Dark)
        assertMatchesGenerated(SyzygyTheme.highContrast.colors, SyzygyColorTokens.HighContrast)
        assertEquals(SyzygyColorTokens.Light.overlayAlpha, SyzygyTheme.default.colors.overlayAlpha)
        assertEquals(SyzygyColorTokens.Dark.overlayAlpha, SyzygyTheme.dark.colors.overlayAlpha)
        assertEquals(SyzygyColorTokens.HighContrast.overlayAlpha, SyzygyTheme.highContrast.colors.overlayAlpha)
    }

    @Test
    fun `theme values-from-file`() =
        assertEquals(
            "#5B52C4",
            SyzygyTheme.default.colors.primary
                .hex()
        )

    @Test
    fun `theme dark-values`() =
        assertEquals(
            "#ADA7F0",
            SyzygyTheme.dark.colors.primary
                .hex()
        )

    @Test
    fun without_a_provider_components_get_the_syzygy_material_theme() {
        var scheme: ColorScheme? = null
        compose.setContent {
            Expanded { scheme = MaterialTheme.colorScheme }
        }
        compose.waitForIdle()
        assertEquals(SyzygyTheme.default.colors.primary, scheme?.primary)
    }

    @Test
    @Config(qualifiers = "+night")
    fun follows_system_dark_mode_with_and_without_a_provider() {
        var provided: Color? = null
        var bare: Color? = null
        compose.setContent {
            bare = syzygyTheme().colors.primary
            SyzygyThemeProvider { provided = MaterialTheme.colorScheme.primary }
        }
        compose.waitForIdle()
        assertEquals(SyzygyTheme.dark.colors.primary, bare)
        assertEquals(SyzygyTheme.dark.colors.primary, provided)
    }

    @Test
    fun system_theme_change_updates_live() {
        var primary: Color? = null
        var night by mutableStateOf(false)
        compose.setContent {
            val configuration =
                android.content.res.Configuration(androidx.compose.ui.platform.LocalConfiguration.current)
            if (night) configuration.uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalConfiguration provides configuration,
            ) {
                SyzygyThemeProvider { primary = MaterialTheme.colorScheme.primary }
            }
        }
        compose.waitForIdle()
        assertEquals(SyzygyTheme.default.colors.primary, primary)
        night = true
        compose.waitForIdle()
        assertEquals(SyzygyTheme.dark.colors.primary, primary)
    }

    @Test
    @Config(qualifiers = "+night")
    fun explicit_theme_wins_over_system_and_nested_providers_keep_it() {
        var primary: Color? = null
        compose.setContent {
            SyzygyThemeProvider(theme = SyzygyTheme.highContrast) {
                SyzygyThemeProvider { primary = MaterialTheme.colorScheme.primary }
            }
        }
        compose.waitForIdle()
        assertEquals(SyzygyTheme.highContrast.colors.primary, primary)
    }

    @Test
    fun custom_light_and_dark_themes_follow_the_system_live() {
        val light = SyzygyTheme.default.copy(colors = SyzygyColors.default.copy(primary = Color(0xFF006B5B)))
        val dark = SyzygyTheme.dark.copy(colors = SyzygyColors.dark.copy(primary = Color(0xFF70DBC5)))
        var primary: Color? = null
        var nested: Color? = null
        var forced: Color? = null
        var night by mutableStateOf(false)
        compose.setContent {
            val configuration =
                android.content.res.Configuration(androidx.compose.ui.platform.LocalConfiguration.current)
            if (night) configuration.uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
            androidx.compose.runtime.CompositionLocalProvider(
                androidx.compose.ui.platform.LocalConfiguration provides configuration,
            ) {
                SyzygyThemeProvider(lightTheme = light, darkTheme = dark) {
                    primary = MaterialTheme.colorScheme.primary
                    SyzygyThemeProvider { nested = MaterialTheme.colorScheme.primary }
                }
                SyzygyThemeProvider(theme = SyzygyTheme.highContrast, lightTheme = light, darkTheme = dark) {
                    forced = MaterialTheme.colorScheme.primary
                }
            }
        }
        compose.waitForIdle()
        assertEquals(light.colors.primary, primary)
        assertEquals(light.colors.primary, nested)
        night = true
        compose.waitForIdle()
        assertEquals(dark.colors.primary, primary)
        assertEquals(dark.colors.primary, nested)
        assertEquals(SyzygyTheme.highContrast.colors.primary, forced)
    }

    @Test
    fun component_theme_override_reaches_material_and_keeps_provider_strings() {
        var primary: Color? = null
        var retry: String? = null
        compose.setContent {
            SyzygyThemeProvider(strings = SyzygyStrings(retry = "Nochmal")) {
                Expanded(theme = SyzygyTheme.dark) {
                    primary = MaterialTheme.colorScheme.primary
                    retry = syzygyTheme().strings.retry
                }
            }
        }
        compose.waitForIdle()
        assertEquals(SyzygyTheme.dark.colors.primary, primary)
        assertEquals("Nochmal", retry)
    }

    @Test
    fun legacy_color_extensions_read_the_active_theme() {
        var success: Color? = null
        var overlay: Color? = null
        compose.setContent {
            SyzygyThemeProvider(theme = SyzygyTheme.dark) {
                with(Colors) {
                    success = MaterialTheme.colorScheme.success
                    overlay = MaterialTheme.colorScheme.overlay
                }
                Text("x")
            }
        }
        compose.waitForIdle()
        assertEquals(SyzygyTheme.dark.colors.success, success)
        assertEquals(
            SyzygyTheme.dark.colors.overlay
                .copy(alpha = 0.6f),
            overlay
        )
    }
}
