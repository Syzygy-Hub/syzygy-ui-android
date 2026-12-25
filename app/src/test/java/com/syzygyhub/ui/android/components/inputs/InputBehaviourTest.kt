package com.syzygyhub.ui.android.components.inputs

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import com.syzygyhub.ui.android.components.buttons.PrimaryButton
import com.syzygyhub.ui.android.components.display.StarRatingView
import com.syzygyhub.ui.android.components.navigation.FloatingTabBar
import com.syzygyhub.ui.android.components.navigation.TabBarItem
import com.syzygyhub.ui.android.editableText
import com.syzygyhub.ui.android.theme.SyzygyStrings
import com.syzygyhub.ui.android.theme.SyzygyThemeProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
class InputBehaviourTest {
    @get:Rule
    val compose = createComposeRule()

    private fun field() = compose.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.EditableText))

    @Test
    fun currency_typing_keeps_the_separator_and_reports_each_value() {
        var value by mutableStateOf<Double?>(null)
        compose.setContent {
            CurrencyInput(label = "Price", value = value, onValueChange = { value = it }, locale = Locale.US)
        }

        "12.".forEach { field().performTextInput(it.toString()) }
        assertEquals("12.", field().editableText())
        assertEquals(12.0, value)

        field().performTextInput("5")
        field().performTextInput("0")
        assertEquals("12.50", field().editableText())
        assertEquals(12.5, value)
    }

    @Test
    fun currency_clearing_reports_no_value_and_app_changes_update_the_field() {
        var value by mutableStateOf<Double?>(42.0)
        compose.setContent {
            CurrencyInput(label = "Price", value = value, onValueChange = { value = it }, locale = Locale.US)
        }
        assertEquals("42", field().editableText())

        field().performTextClearance()
        compose.waitForIdle()
        assertEquals(null, value)

        value = 1234.5
        compose.waitForIdle()
        assertEquals("1234.5", field().editableText())

        value = null
        compose.waitForIdle()
        assertEquals("", field().editableText())
    }

    @Test
    fun phone_keeps_international_numbers_and_reports_empty_when_cleared() {
        var number by mutableStateOf("")
        var formatted = "unset"
        compose.setContent {
            PhoneInput(
                country = DefaultPhoneCountries.first { it.isoCode == "IN" },
                rawNumber = number,
                onCountryChange = {},
                onValueChange = { number = it },
                onFormattedChange = { formatted = it },
            )
        }
        val input = compose.onNodeWithText("Phone number")

        input.performTextInput("+91 98765 43210")
        assertEquals("+919876543210", number)
        assertEquals("+919876543210", formatted)

        input.performTextClearance()
        assertEquals("", number)
        assertEquals("", formatted)

        input.performTextInput("98765 43210")
        assertEquals("+91 9876543210", formatted)
    }

    @Test
    fun otp_paste_fills_all_boxes_backspace_removes_and_clearing_resets() {
        var code by mutableStateOf("")
        compose.setContent { OTPInput(code = code, onCodeChange = { code = it }) }
        val input = compose.onNodeWithContentDescription("One-time code")

        input.performClick()
        input.performTextInput("12-34 567")
        assertEquals("123456", code)

        input.performKeyInput { pressKey(Key.Backspace) }
        compose.waitForIdle()
        assertEquals("12345", code)
        input.assert(SemanticsProperties.StateDescription, "5 of 6 digits entered")

        code = ""
        compose.waitForIdle()
        input.assert(SemanticsProperties.StateDescription, "0 of 6 digits entered")
        input.performTextInput("7")
        assertEquals("7", code)
    }

    @Test
    fun otp_offers_sms_code_autofill() {
        compose.setContent { OTPInput(code = "", onCodeChange = {}) }
        compose.onNodeWithContentDescription("One-time code").assertExistsWith(SemanticsProperties.ContentType)
    }

    @Test
    fun search_reports_only_the_latest_text_once_and_never_repeats() {
        val searches = mutableListOf<String>()
        var text by mutableStateOf("")
        compose.mainClock.autoAdvance = false
        compose.setContent {
            SearchInput(value = text, onValueChange = { text = it }, onSearchTextChanged = { searches += it })
        }
        compose.mainClock.advanceTimeBy(1000)
        assertEquals(emptyList<String>(), searches)

        fun type(value: String) {
            compose.runOnUiThread {
                text = value
                Snapshot.sendApplyNotifications()
            }
            compose.mainClock.advanceTimeBy(100)
        }
        type("a")
        type("ab")
        compose.mainClock.advanceTimeBy(400)
        assertEquals(listOf("ab"), searches)

        type("abc")
        type("ab")
        compose.mainClock.advanceTimeBy(400)
        assertEquals(listOf("ab"), searches)

        type("")
        compose.mainClock.advanceTimeBy(400)
        assertEquals(listOf("ab", ""), searches)
    }

    @Test
    fun toggle_checkbox_and_radio_are_one_control_each_with_state() {
        var on by mutableStateOf(false)
        var checked by mutableStateOf(false)
        var selected by mutableStateOf(false)
        compose.setContent {
            SyzygyThemeProvider {
                androidx.compose.foundation.layout.Column {
                    ToggleSwitch(label = "Wifi", checked = on, onCheckedChange = { on = it })
                    CheckboxInput(label = "Agree", checked = checked, onCheckedChange = { checked = it })
                    RadioButtonInput(label = "Pick", selected = selected, onClick = { selected = true })
                }
            }
        }
        compose
            .onNodeWithText("Wifi")
            .assertIsOff()
            .performClick()
            .assertIsOn()
        compose
            .onNodeWithText("Agree")
            .assertIsOff()
            .performClick()
            .assertIsOn()
        compose
            .onNodeWithText("Pick")
            .assertIsNotSelected()
            .performClick()
            .assertIsSelected()
    }

    @Test
    fun segmented_control_single_and_multi_select() {
        var one by mutableStateOf("Day")
        var many by mutableStateOf(setOf("Bold"))
        compose.setContent {
            androidx.compose.foundation.layout.Column {
                SegmentedControl(listOf("Day", "Week"), one, { one = it }, { it })
                SegmentedControl(
                    options = listOf("Bold", "Italic"),
                    selections = many,
                    onSelectionsChange = { many = it },
                    optionTitle = { it },
                )
            }
        }
        compose.onNodeWithText("Week").performClick()
        compose.onNodeWithText("Italic").performClick()
        assertEquals("Week", one)
        assertEquals(setOf("Bold", "Italic"), many)
        compose.onNodeWithText("Bold").performClick()
        assertEquals(setOf("Italic"), many)
    }

    @Test
    fun star_rating_is_an_input_only_with_a_callback() {
        var rating by mutableStateOf(2)
        compose.setContent { StarRatingView(rating = rating, onRatingChanged = { rating = it }) }
        compose.onNodeWithContentDescription("4 stars").performClick()
        assertEquals(4, rating)
        compose.onNodeWithContentDescription("4 stars").assertExists()
        compose.onNodeWithContentDescription("Rating: 4 out of 5 stars").assertExists()
    }

    @Test
    fun floating_tab_bar_without_labels_still_names_and_selects_items() {
        var tab by mutableStateOf("a")
        compose.setContent {
            FloatingTabBar(
                items = listOf(TabBarItem("a", Icons.Filled.Home, "Home"), TabBarItem("b", Icons.Filled.Home, "Box")),
                selection = tab,
                onSelectionChange = { tab = it },
                showLabels = false,
            )
        }
        compose
            .onNodeWithContentDescription("Box")
            .assertIsNotSelected()
            .performClick()
            .assertIsSelected()
        assertEquals("b", tab)
    }

    @Test
    fun loading_button_ignores_taps_and_says_it_is_loading() {
        var taps = 0
        compose.setContent { PrimaryButton(text = "Pay", onClick = { taps++ }, isLoading = true) }
        compose.onNodeWithText("Pay").performClick().assert(SemanticsProperties.StateDescription, "Loading")
        assertEquals(0, taps)
    }

    @Test
    fun slider_exposes_its_value() {
        var value by mutableStateOf(0.25f)
        compose.setContent { SliderInput(label = "Volume", value = value, onValueChange = { value = it }) }
        val slider = compose.onNodeWithContentDescription("Volume")
        slider.assert(SemanticsProperties.ProgressBarRangeInfo, ProgressBarRangeInfo(0.25f, 0f..1f, 0))
        slider.performSemanticsAction(SemanticsActions.SetProgress) { it(0.75f) }
        assertEquals(0.75f, value, 0.001f)
    }

    @Test
    fun tag_input_adds_and_removes_tags() {
        var tags by mutableStateOf(listOf("kotlin"))
        compose.setContent { TagInput(tags = tags, onTagsChange = { tags = it }) }
        compose.onNodeWithText("Add tag").performTextInput(" compose ")
        compose.onNodeWithText("Add tag").performImeAction()
        assertEquals(listOf("kotlin", "compose"), tags)
        compose.onNodeWithContentDescription("Remove kotlin").performClick()
        assertEquals(listOf("compose"), tags)
    }

    @Test
    fun secure_input_toggles_visibility_with_overridable_strings() {
        compose.setContent {
            SyzygyThemeProvider(strings = SyzygyStrings(showPassword = "Anzeigen", hidePassword = "Verbergen")) {
                SecureInput(label = "Password", value = "secret", onValueChange = {})
            }
        }
        compose.onNodeWithContentDescription("Anzeigen").performClick()
        compose.onNodeWithContentDescription("Verbergen").assertExists()
    }

    @Test
    fun date_and_time_fields_open_their_pickers_with_overridable_buttons() {
        compose.setContent {
            SyzygyThemeProvider(strings = SyzygyStrings(cancel = "Abbrechen")) {
                DatePickerField(label = "Birthday", date = LocalDate.of(2026, 1, 2), onDateChange = {})
            }
        }
        compose.onNodeWithContentDescription("Birthday, Date picker: 2026-01-02").performClick()
        compose.onNodeWithText("Abbrechen").performClick()
        compose.onNodeWithText("Abbrechen").assertDoesNotExist()
    }

    @Test
    fun time_field_reports_the_picked_time() {
        var time by mutableStateOf<java.time.LocalTime?>(java.time.LocalTime.of(9, 5))
        compose.setContent { TimePickerField(label = "Reminder", time = time, onTimeChange = { time = it }) }
        compose.onNodeWithContentDescription("Reminder, Time picker: 09:05").performClick()
        compose.onNodeWithText("OK").performClick()
        assertEquals(java.time.LocalTime.of(9, 5), time)
        compose.onNodeWithText("OK").assertDoesNotExist()
    }

    @Test
    fun dropdown_selects_an_option() {
        var choice by mutableStateOf("One")
        compose.setContent { Dropdown("Pick", choice, listOf("One", "Two"), { choice = it }, { it }) }
        compose.onNodeWithText("One").performClick()
        compose.onNodeWithText("Two").performClick()
        assertEquals("Two", choice)
    }

    @Test
    fun searchable_dropdown_filters_selects_and_forgets_the_query() {
        var choice by mutableStateOf<String?>(null)
        compose.setContent {
            Dropdown("Country", choice, listOf("Ireland", "India"), { choice = it }, { it }, searchable = true)
        }
        compose.onNodeWithText("Country").performClick()
        field().performTextInput("Ire")
        compose.onNodeWithText("India").assertDoesNotExist()
        compose.onNodeWithText("Ireland").performClick()
        assertEquals("Ireland", choice)
        compose.onNodeWithText("Country").performClick()
        compose.onNodeWithText("India").assertExists()
    }
}

private fun <T> androidx.compose.ui.test.SemanticsNodeInteraction.assert(
    key: androidx.compose.ui.semantics.SemanticsPropertyKey<T>,
    value: T,
) = apply { assertEquals(value, fetchSemanticsNode().config[key]) }

private fun androidx.compose.ui.test.SemanticsNodeInteraction.assertExistsWith(
    key: androidx.compose.ui.semantics.SemanticsPropertyKey<*>,
) = apply { check(key in fetchSemanticsNode().config) { "missing $key" } }
