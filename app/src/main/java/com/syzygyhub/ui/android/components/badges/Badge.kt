package com.syzygyhub.ui.android.components.badges

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

enum class BadgeVariant { PRIMARY, SUCCESS, WARNING, ERROR }

@Composable
fun Badge(
    text: String,
    variant: BadgeVariant,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val colors = theme.colors
        val (containerColor, contentColor) =
            when (variant) {
                BadgeVariant.PRIMARY -> colors.primary to colors.onPrimary
                BadgeVariant.SUCCESS -> colors.success to colors.onSuccess
                BadgeVariant.WARNING -> colors.warning to colors.onWarning
                BadgeVariant.ERROR -> colors.error to colors.onError
            }
        val description = theme.strings.badge(variant, text)

        Text(
            text = text,
            color = contentColor,
            style = MaterialTheme.typography.labelMedium,
            modifier =
                modifier
                    .background(color = containerColor, shape = RoundedCornerShape(theme.radius.full))
                    .padding(horizontal = theme.spacing.sm, vertical = theme.spacing.xs)
                    .semantics { contentDescription = description },
        )
    }
}
