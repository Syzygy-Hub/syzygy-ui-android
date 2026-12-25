package com.syzygyhub.ui.android.components.display

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** An overlapping stack of [Avatar]s, showing up to [max] with a "+N" overflow badge. */
@Composable
fun AvatarGroup(
    avatars: List<String>,
    modifier: Modifier = Modifier,
    max: Int = 4,
    size: AvatarSize = AvatarSize.MEDIUM,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val visible = avatars.take(max)
        val overflow = avatars.size - visible.size
        val dimension = size.scaledDimension()

        Row(modifier = modifier, horizontalArrangement = Arrangement.spacedBy(-dimension / 4)) {
            visible.forEach { initials ->
                Avatar(initials = initials, size = size)
            }
            if (overflow > 0) {
                val description = theme.strings.moreAvatars(overflow)
                Box(
                    modifier =
                        Modifier
                            .size(dimension)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clearAndSetSemantics { contentDescription = description },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(text = "+$overflow", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}
