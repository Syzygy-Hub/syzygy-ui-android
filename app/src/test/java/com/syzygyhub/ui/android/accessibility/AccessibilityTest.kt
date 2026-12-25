package com.syzygyhub.ui.android.accessibility

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.components.buttons.GhostButton
import com.syzygyhub.ui.android.components.buttons.IconButton
import com.syzygyhub.ui.android.components.buttons.PrimaryButton
import com.syzygyhub.ui.android.components.display.Accordion
import com.syzygyhub.ui.android.components.display.AccordionSection
import com.syzygyhub.ui.android.components.display.Avatar
import com.syzygyhub.ui.android.components.display.Chip
import com.syzygyhub.ui.android.components.display.ListRow
import com.syzygyhub.ui.android.components.inputs.CheckboxInput
import com.syzygyhub.ui.android.components.inputs.QuantityStepper
import com.syzygyhub.ui.android.components.inputs.RadioButtonInput
import com.syzygyhub.ui.android.components.inputs.SegmentedControl
import com.syzygyhub.ui.android.components.inputs.ToggleSwitch
import com.syzygyhub.ui.android.components.navigation.Breadcrumbs
import com.syzygyhub.ui.android.components.navigation.StepIndicator
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class AccessibilityTest {
    @get:Rule
    val compose = createComposeRule()

    @Test
    fun every_tappable_node_is_at_least_48dp() {
        compose.setContent {
            Column {
                PrimaryButton(text = "a", onClick = {})
                GhostButton(text = "b", onClick = {})
                IconButton(icon = Icons.Filled.Home, contentDescription = "Home", onClick = {})
                Chip(text = "c", onRemove = {})
                ListRow(title = "d", onClick = {})
                CheckboxInput(label = "e", checked = true, onCheckedChange = {})
                RadioButtonInput(label = "f", selected = true, onClick = {})
                ToggleSwitch(label = "g", checked = true, onCheckedChange = {})
                QuantityStepper(value = 1, onValueChange = {})
                SegmentedControl(listOf("h", "i"), "h", {}, { it })
                Accordion(listOf(AccordionSection("j") {}))
                Breadcrumbs(listOf("k" to {}, "l" to {}))
            }
        }
        val nodes = compose.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.OnClick)).fetchSemanticsNodes()
        assertTrue(nodes.size >= 13)
        val minimum = with(compose.density) { 48.dp.toPx() }
        nodes.forEach {
            val bounds = it.touchBoundsInRoot
            assertTrue("${it.config}: $bounds", bounds.height >= minimum - 1 && bounds.width >= minimum - 1)
        }
    }

    @Test
    fun avatar_grows_with_large_text() {
        compose.setContent {
            val density = LocalDensity.current
            androidx.compose.runtime.CompositionLocalProvider(
                LocalDensity provides Density(density.density, fontScale = 2f),
            ) { Avatar(initials = "AK") }
        }
        val node = compose.onNodeWithContentDescription("AK").fetchSemanticsNode()
        assertTrue(node.size.height >= with(compose.density) { 88.dp.roundToPx() })
    }

    @Test
    fun step_indicator_says_where_you_are() {
        compose.setContent { StepIndicator(steps = listOf("Cart", "Pay"), currentStep = 1) }
        compose.onNodeWithContentDescription("Step 2 of 2: Pay").assertExists()
    }

    @Test
    fun list_row_reads_title_and_subtitle_as_one_item() {
        compose.setContent { ListRow(title = "Wifi", subtitle = "Connected") }
        compose.onNodeWithText("Wifi").fetchSemanticsNode().config.toString().let {
            assertTrue(it, it.contains("Connected"))
        }
    }
}
