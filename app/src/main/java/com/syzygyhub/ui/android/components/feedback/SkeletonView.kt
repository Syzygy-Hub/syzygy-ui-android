package com.syzygyhub.ui.android.components.feedback

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.semantics.hideFromAccessibility
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import com.syzygyhub.ui.android.theme.isReduceMotionEnabled
import com.syzygyhub.ui.android.tokens.Radius

enum class SkeletonShape { RECTANGLE, CIRCLE }

/**
 * A shimmering placeholder that stands in for content while it loads. With no [width] it fills the
 * available width, giving a single text-line row. It does not animate when animations are off.
 */
@Composable
fun SkeletonView(
    modifier: Modifier = Modifier,
    width: Dp? = null,
    height: Dp = 16.dp,
    shape: SkeletonShape = SkeletonShape.RECTANGLE,
    cornerRadius: Dp = Radius.sm,
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { theme ->
        val alpha by shimmerAlpha()
        val base =
            theme.colors.onSurface
                .copy(alpha = alpha * SHIMMER_STRENGTH)
                .compositeOver(theme.colors.surfaceTertiary)
        val clipShape = if (shape == SkeletonShape.CIRCLE) CircleShape else RoundedCornerShape(cornerRadius)

        Box(
            modifier =
                modifier
                    .then(if (width == null) Modifier.fillMaxWidth() else Modifier.width(width))
                    .height(height)
                    .clip(clipShape)
                    .background(base)
                    .semantics { hideFromAccessibility() },
        )
    }
}

private const val SHIMMER_STRENGTH = 0.25f

@Composable
private fun shimmerAlpha() =
    if (isReduceMotionEnabled()) {
        remember { mutableFloatStateOf(0.5f) }
    } else {
        rememberInfiniteTransition(label = "skeleton").animateFloat(
            initialValue = 0.3f,
            targetValue = 0.7f,
            animationSpec =
                infiniteRepeatable(
                    animation = tween(durationMillis = 700, easing = LinearEasing),
                    repeatMode = RepeatMode.Reverse,
                ),
            label = "skeletonAlpha",
        )
    }
