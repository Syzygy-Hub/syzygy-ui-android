package com.syzygyhub.ui.android.components.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

private val MinTouchTarget = 48.dp

/**
 * A floating pill-style navigation bar, a compact inset alternative to the edge-to-edge [TabBar].
 * Set [showLabels] to false for icons only; the labels are still announced.
 */
@Composable
fun <T> FloatingTabBar(
    items: List<TabBarItem<T>>,
    selection: T,
    onSelectionChange: (T) -> Unit,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        Surface(
            modifier = modifier,
            shape = CircleShape,
            color = theme.colors.surface,
            contentColor = theme.colors.textPrimary,
            shadowElevation = theme.elevation.md,
        ) {
            Row(
                modifier =
                    Modifier
                        .selectableGroup()
                        .padding(horizontal = theme.spacing.sm, vertical = theme.spacing.xs),
            ) {
                items.forEach { item ->
                    val selected = item.tag == selection
                    val tint =
                        if (selected) {
                            MaterialTheme.colorScheme.onPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    Column(
                        modifier =
                            Modifier
                                .clip(CircleShape)
                                .background(if (selected) MaterialTheme.colorScheme.primary else Color.Transparent)
                                .selectable(selected = selected, role = Role.Tab) { onSelectionChange(item.tag) }
                                .semantics(mergeDescendants = true) {}
                                .defaultMinSize(minWidth = MinTouchTarget, minHeight = MinTouchTarget)
                                .padding(
                                    horizontal = if (showLabels) theme.spacing.md else 0.dp,
                                    vertical = theme.spacing.xs,
                                ),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = item.icon,
                            contentDescription = if (showLabels) null else item.label,
                            tint = tint,
                        )
                        if (showLabels) {
                            Text(text = item.label, style = MaterialTheme.typography.labelSmall, color = tint)
                        }
                    }
                }
            }
        }
    }
}
