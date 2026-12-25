package com.syzygyhub.ui.android.components.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

enum class ToastVariant { SUCCESS, WARNING, ERROR }

@Composable
fun ToastView(
    message: String,
    variant: ToastVariant,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val colors = theme.colors
        val (containerColor, contentColor) =
            when (variant) {
                ToastVariant.SUCCESS -> colors.success to colors.onSuccess
                ToastVariant.WARNING -> colors.warning to colors.onWarning
                ToastVariant.ERROR -> colors.error to colors.onError
            }
        val description = theme.strings.toast(variant, message)

        Text(
            text = message,
            color = contentColor,
            style = MaterialTheme.typography.bodyMedium,
            modifier =
                modifier
                    .fillMaxWidth()
                    .background(color = containerColor, shape = RoundedCornerShape(theme.radius.md))
                    .padding(theme.spacing.md)
                    .semantics {
                        contentDescription = description
                        liveRegion = LiveRegionMode.Polite
                    },
        )
    }
}
