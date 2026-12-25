package com.syzygyhub.ui.android.components.inputs

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import com.syzygyhub.ui.android.tokens.BorderWidth

/**
 * A one-time-code (OTP/PIN) field drawn as [length] boxes. It is a single text field underneath, so
 * SMS autofill, pasting a whole code and backspace work. [onCodeChange] receives digits only.
 */
@Composable
fun OTPInput(
    code: String,
    onCodeChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    length: Int = 6,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val digits = sanitizeOneTimeCode(code, length)
        var focused by remember { mutableStateOf(false) }
        BasicTextField(
            value = TextFieldValue(digits, selection = TextRange(digits.length)),
            onValueChange = { typed ->
                val next = nextOneTimeCode(digits, typed.text, length)
                if (next != digits) onCodeChange(next)
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier =
                modifier
                    .onFocusChanged { focused = it.isFocused }
                    .semantics {
                        contentType = ContentType.SmsOtpCode
                        contentDescription = theme.strings.oneTimeCode
                        stateDescription = theme.strings.digitsEntered(digits.length, length)
                    },
            decorationBox = { innerTextField ->
                Box {
                    Box(modifier = Modifier.matchParentSize().alpha(0f)) { innerTextField() }
                    Row(
                        modifier = Modifier.clearAndSetSemantics {},
                        horizontalArrangement = Arrangement.spacedBy(theme.spacing.sm),
                    ) {
                        repeat(length) { index ->
                            val active = focused && index == digits.length.coerceAtMost(length - 1)
                            Box(
                                modifier =
                                    Modifier
                                        .weight(1f, fill = false)
                                        .widthIn(min = 48.dp, max = 56.dp)
                                        .heightIn(min = 56.dp)
                                        .border(
                                            width = if (active) BorderWidth.thick else BorderWidth.regular,
                                            color = if (active) theme.colors.focus else theme.colors.textTertiary,
                                            shape = RoundedCornerShape(theme.radius.md),
                                        ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(
                                    text = digits.getOrNull(index)?.toString().orEmpty(),
                                    style = MaterialTheme.typography.titleLarge,
                                )
                            }
                        }
                    }
                }
            },
        )
    }
}
