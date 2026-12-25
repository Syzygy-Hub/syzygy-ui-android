package com.syzygyhub.ui.android.components.display

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** A single titled, expandable section within an [Accordion]. */
data class AccordionSection(
    val title: String,
    val content: @Composable () -> Unit,
)

/**
 * A vertically stacked list of expandable/collapsible sections, each with a
 * tappable header — with open/closed state coordinated
 * across the group. For one expandable section, pass a single [AccordionSection]. By default only one section is
 * open at a time; pass `allowsMultipleOpen = true` to let several sections
 * stay open simultaneously.
 */
@Composable
fun Accordion(
    sections: List<AccordionSection>,
    modifier: Modifier = Modifier,
    allowsMultipleOpen: Boolean = false,
    initiallyOpenIndices: Set<Int> = emptySet(),
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        var openIndices by remember { mutableStateOf(initiallyOpenIndices) }

        Column(modifier = modifier) {
            sections.forEachIndexed { index, section ->
                val isExpanded = index in openIndices
                ExpandableSection(
                    title = section.title,
                    isExpanded = isExpanded,
                    onToggle = {
                        openIndices =
                            when {
                                isExpanded -> openIndices - index
                                allowsMultipleOpen -> openIndices + index
                                else -> setOf(index)
                            }
                    },
                    theme = theme,
                    content = section.content,
                )
            }
        }
    }
}

private val MinTouchTarget = 48.dp

/** Header and animated body of one section. */
@Composable
private fun ExpandableSection(
    title: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    theme: SyzygyTheme,
    content: @Composable () -> Unit,
) {
    val rotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "chevronRotation",
    )
    val state = if (isExpanded) theme.strings.expanded else theme.strings.collapsed

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = MinTouchTarget)
                .clickable(role = Role.Button, onClick = onToggle)
                .padding(horizontal = theme.spacing.md)
                .semantics { stateDescription = state },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Icon(
            imageVector = Icons.Filled.ExpandMore,
            contentDescription = null,
            modifier = Modifier.rotate(rotation),
        )
    }
    AnimatedVisibility(
        visible = isExpanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        Column(modifier = Modifier.padding(horizontal = theme.spacing.md, vertical = theme.spacing.sm)) {
            content()
        }
    }
}
