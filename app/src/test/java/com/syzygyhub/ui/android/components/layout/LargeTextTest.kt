package com.syzygyhub.ui.android.components.layout

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import com.syzygyhub.ui.android.components.buttons.GhostButton
import com.syzygyhub.ui.android.components.buttons.IconButton
import com.syzygyhub.ui.android.components.display.Chip
import com.syzygyhub.ui.android.components.display.SectionHeader
import com.syzygyhub.ui.android.components.display.Timeline
import com.syzygyhub.ui.android.components.display.TimelineItem
import com.syzygyhub.ui.android.components.inputs.CurrencyInput
import com.syzygyhub.ui.android.components.inputs.DefaultPhoneCountries
import com.syzygyhub.ui.android.components.inputs.PhoneInput
import com.syzygyhub.ui.android.components.inputs.SegmentedControl
import com.syzygyhub.ui.android.components.navigation.AppBar
import com.syzygyhub.ui.android.theme.SyzygyThemeProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

/** Double text size on a narrow phone. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "w360dp-h800dp-xhdpi")
class LargeTextTest {
    @get:Rule
    val compose = createComposeRule()

    private fun show(
        fontScale: Float = 2f,
        content: @Composable () -> Unit,
    ) = compose.setContent {
        CompositionLocalProvider(LocalDensity provides Density(LocalDensity.current.density, fontScale)) { content() }
    }

    private fun layoutOf(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        val node = compose.onNodeWithText(text, useUnmergedTree = true).fetchSemanticsNode()
        node.config[SemanticsActions.GetTextLayoutResult].action?.invoke(results)
        return results.single()
    }

    private fun fontSize(text: String) =
        layoutOf(text)
            .layoutInput.style.fontSize.value

    @Test
    fun a_title_beside_an_action_keeps_its_words_whole() {
        show {
            AppBar(
                title = "Assistant",
                navigationIcon = { IconButton(Icons.Filled.Home, "Home", {}) },
                actions = { GhostButton(text = "Clear chat", onClick = {}) },
            )
        }
        assertFalse(layoutOf("Assistant").breaksAWord())
        assertTrue(fontSize("Assistant") >= 11f)
    }

    @Test
    fun section_headers_and_segments_keep_their_words_whole() {
        show {
            Column {
                SectionHeader(title = "Notifications", actionLabel = "Reset all", onActionClick = {})
                SegmentedControl(listOf("System", "Light", "Dark"), "System", {}, { it })
            }
        }
        listOf("Notifications", "System", "Light", "Dark").forEach { assertFalse(it, layoutOf(it).breaksAWord()) }
    }

    @Test
    fun an_action_moves_below_a_title_it_does_not_fit_beside() {
        show { SectionHeader(title = "Recommendations", actionLabel = "Reset the list", onActionClick = {}) }
        val title = compose.onNodeWithText("Recommendations").getUnclippedBoundsInRoot()
        val action = compose.onNodeWithText("Reset the list").getUnclippedBoundsInRoot()
        assertTrue("$title $action", action.top >= title.bottom)
        assertFalse(layoutOf("Recommendations").breaksAWord())
    }

    @Test
    fun a_segment_is_as_tall_as_its_fitted_text() {
        show { SegmentedControl(listOf("System", "Light", "Dark"), "System", {}, { it }) }
        val heights =
            listOf("System", "Light", "Dark").map {
                compose
                    .onNodeWithText(it)
                    .getUnclippedBoundsInRoot()
                    .height.value
            }
        heights.forEach { assertEquals(heights.first(), it, 1f) }
    }

    @Test
    fun text_that_fits_is_not_made_smaller() {
        show {
            SyzygyThemeProvider {
                Column {
                    SectionHeader(title = "Recent")
                    Text("Same style", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        assertEquals(fontSize("Same style"), fontSize("Recent"))
    }

    @Test
    fun the_country_code_and_number_are_stacked_and_whole() {
        show { PhoneInput(DefaultPhoneCountries.first(), "9876543210", {}, {}) }
        val country = compose.onNodeWithContentDescription("Country code", substring = true).getUnclippedBoundsInRoot()
        assertTrue("$country", country.width > 300.dp)
    }

    @Test
    fun at_normal_size_the_country_code_stays_beside_the_number() {
        show(fontScale = 1f) { PhoneInput(DefaultPhoneCountries.first(), "9876543210", {}, {}) }
        val country = compose.onNodeWithContentDescription("Country code", substring = true).getUnclippedBoundsInRoot()
        assertEquals(128f, country.width.value, 1f)
    }

    @Test
    fun a_long_field_label_stays_on_one_line_above_the_value() {
        val label = "Monthly spending limit for all"
        show { CurrencyInput(label = label, value = 12.0, onValueChange = {}, locale = Locale.US) }
        assertEquals(1, layoutOf(label).lineCount)
    }

    @Test
    fun a_long_label_inside_an_empty_field_is_shown_whole() {
        val label = "Monthly spending limit for this account"
        show { CurrencyInput(label = label, value = null, onValueChange = {}, locale = Locale.US) }
        assertFalse(layoutOf(label).hasVisualOverflow)
        assertTrue(layoutOf(label).lineCount > 1)
    }

    @Test
    fun a_long_divider_label_leaves_room_for_its_lines() {
        val label = "Or continue with another account"
        show { LabeledDivider(label) }
        assertTrue(compose.onNodeWithText(label).getUnclippedBoundsInRoot().width <= 312.dp)
    }

    @Test
    fun chips_with_and_without_a_button_share_a_middle_line() {
        show(fontScale = 1f) {
            FlowLayout {
                Chip("Kotlin", Modifier.testTag("plain"))
                Chip("Compose", Modifier.testTag("removable"), onRemove = {})
            }
        }
        val plain = compose.onNodeWithTag("plain").getUnclippedBoundsInRoot()
        val removable = compose.onNodeWithTag("removable").getUnclippedBoundsInRoot()
        assertEquals(32f, plain.height.value, 0.5f)
        assertEquals((removable.top + removable.bottom).value, (plain.top + plain.bottom).value, 1f)
    }

    @Test
    fun timeline_titles_line_up_with_and_without_icons() {
        show { Timeline(listOf(TimelineItem("Ordered", icon = Icons.Filled.Home), TimelineItem("Shipped"))) }
        val lefts =
            listOf("Ordered", "Shipped").map {
                compose.onNodeWithText(it, useUnmergedTree = true).getUnclippedBoundsInRoot().left
            }
        assertEquals(lefts[0].value, lefts[1].value, 0.5f)
    }
}
