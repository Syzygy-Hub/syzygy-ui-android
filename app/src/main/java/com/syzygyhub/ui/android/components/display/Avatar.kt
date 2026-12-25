package com.syzygyhub.ui.android.components.display

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

enum class AvatarSize(
    val dimension: Dp,
) {
    SMALL(32.dp),
    MEDIUM(44.dp),
    LARGE(64.dp),
}

/** A circular avatar showing a fallback initials label. */
@Composable
fun Avatar(
    initials: String,
    modifier: Modifier = Modifier,
    size: AvatarSize = AvatarSize.MEDIUM,
    contentDescription: String = initials,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { _ ->
        val dimension = size.scaledDimension()
        Box(
            modifier =
                modifier
                    .size(dimension)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .clearAndSetSemantics { this.contentDescription = contentDescription },
            contentAlignment = Alignment.Center,
        ) {
            Text(text = initials, color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}

/** Grows with the user's font size so large initials are not clipped. */
@Composable
internal fun AvatarSize.scaledDimension(): Dp = dimension * maxOf(1f, LocalDensity.current.fontScale)
