package com.syzygyhub.ui.android.components.display

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

private val MinTouchTarget = 48.dp

/**
 * A star rating. Pass [onRatingChanged] to make it an input with one button per star; omit it for a
 * read-only display.
 */
@Composable
fun StarRatingView(
    rating: Int,
    modifier: Modifier = Modifier,
    maxRating: Int = 5,
    onRatingChanged: ((Int) -> Unit)? = null,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val description = theme.strings.rating(rating, maxRating)
        val semantics =
            if (onRatingChanged == null) {
                modifier.clearAndSetSemantics { contentDescription = description }
            } else {
                modifier.semantics { contentDescription = description }
            }
        Row(modifier = semantics) {
            for (star in 1..maxRating) {
                val icon = if (star <= rating) Icons.Filled.Star else Icons.Filled.StarBorder
                if (onRatingChanged == null) {
                    Icon(imageVector = icon, contentDescription = null, tint = theme.colors.primary)
                } else {
                    IconButton(
                        onClick = { onRatingChanged(star) },
                        modifier = Modifier.size(MinTouchTarget).semantics { selected = star == rating },
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = theme.strings.star(star),
                            tint = theme.colors.primary,
                        )
                    }
                }
            }
        }
    }
}
