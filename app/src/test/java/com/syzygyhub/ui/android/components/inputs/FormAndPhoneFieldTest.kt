package com.syzygyhub.ui.android.components.inputs

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.syzygyhub.foundation.primitives.validation.ValidationResult
import com.syzygyhub.foundation.primitives.validation.ValidationRule
import com.syzygyhub.ui.android.editableText
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

private class Check(
    private val message: String,
    private val passes: (String) -> Boolean,
) : ValidationRule<String> {
    override fun validate(value: String): ValidationResult =
        if (passes(value)) ValidationResult.Valid else ValidationResult.Invalid(listOf(message))
}

@RunWith(AndroidJUnit4::class)
class FormAndPhoneFieldTest {
    @get:Rule
    val compose = createComposeRule()

    private val rules =
        listOf(Check("Required") { it.isNotEmpty() }, Check("Needs an @") { "@" in it })

    private var value by mutableStateOf("")
    private var showErrors by mutableStateOf(false)
    private var error by mutableStateOf<String?>(null)

    private fun form() =
        compose.setContent {
            FormField("Email", value, rules, showErrors = showErrors, error = error, helperText = "Help") {
                Text("field")
            }
        }

    @Test
    fun everyMessageIsReturnedInRuleOrder() {
        assertEquals(listOf("Required", "Needs an @"), validationMessages("", rules))
        assertEquals(emptyList<String>(), validationMessages("a@b", rules))
    }

    @Test
    fun aMessageAppearsOnceTheValueChanges() {
        form()
        compose.onNodeWithText("Help").assertIsDisplayed()
        compose.onNodeWithText("Required").assertDoesNotExist()

        value = "a"
        compose.onNodeWithText("Needs an @").assertIsDisplayed()

        value = ""
        compose.onNodeWithText("Required").assertIsDisplayed()

        value = "a@b"
        compose.onNodeWithText("Help").assertIsDisplayed()
    }

    @Test
    fun showErrorsRevealsTheFirstMessageAtOnceAndAnExplicitErrorWins() {
        form()

        showErrors = true
        compose.onNodeWithText("Required").assertIsDisplayed()
        compose.onNodeWithText("Needs an @").assertDoesNotExist()

        error = ""
        compose.onNodeWithText("Required").assertIsDisplayed()

        error = "Taken"
        compose.onNodeWithText("Taken").assertIsDisplayed()
        compose.onNodeWithText("Required").assertDoesNotExist()
    }

    @Test
    fun thePhoneFieldGroupsTheNumberOnlyWhileItIsNotFocused() {
        compose.setContent {
            PhoneInput(DefaultPhoneCountries.first { it.dialCode == "+91" }, "9876543210", {}, {})
        }
        val field =
            compose.onNode(
                hasSetTextAction() and
                    androidx.compose.ui.test
                        .hasText("Phone number")
            )

        assertEquals("98765 43210", field.editableText())
        field.performClick()
        assertEquals("9876543210", field.editableText())
        compose.onNodeWithContentDescription("Country code, India +91").assertIsDisplayed()
    }
}
