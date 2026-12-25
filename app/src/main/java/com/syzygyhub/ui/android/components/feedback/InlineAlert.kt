package com.syzygyhub.ui.android.components.feedback

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

enum class InlineAlertVariant { INFO, SUCCESS, WARNING, ERROR }

/** An inline status banner (also known as Banner) with 4 variants, backgrounded by the *Muted color tokens. */
@Composable
fun InlineAlert(
    message: String,
    variant: InlineAlertVariant,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val colors = theme.colors
        val strings = theme.strings
        val style =
            when (variant) {
                InlineAlertVariant.INFO ->
                    AlertStyle(colors.primaryMuted, colors.primary, Icons.Filled.Info, strings.info)
                InlineAlertVariant.SUCCESS ->
                    AlertStyle(colors.successMuted, colors.success, Icons.Filled.CheckCircle, strings.success)
                InlineAlertVariant.WARNING ->
                    AlertStyle(colors.warningMuted, colors.warning, Icons.Filled.Warning, strings.warning)
                InlineAlertVariant.ERROR ->
                    AlertStyle(colors.destructiveMuted, colors.destructive, Icons.Filled.Error, strings.error)
            }

        Row(
            modifier =
                modifier
                    .clip(RoundedCornerShape(theme.radius.md))
                    .background(style.background)
                    .padding(theme.spacing.md)
                    .semantics(mergeDescendants = true) {},
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(imageVector = style.icon, contentDescription = style.label, tint = style.tint)
            Spacer(modifier = Modifier.width(theme.spacing.sm))
            Text(text = message, style = MaterialTheme.typography.bodyMedium, color = colors.textPrimary)
        }
    }
}

private class AlertStyle(
    val background: Color,
    val tint: Color,
    val icon: ImageVector,
    val label: String,
)
