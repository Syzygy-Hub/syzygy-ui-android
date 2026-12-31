package com.syzygyhub.ui.android.components.layout

import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.text.modifiers.TextAutoSizeLayoutScope
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.TextUnit
import kotlin.math.ceil

private const val SHRINK_STEP = 0.9f

/** Above this text size, things that normally sit side by side are stacked when they need the room. */
internal const val LARGEST_SCALE_SIDE_BY_SIDE = 1.3f

/**
 * Text for a place of limited width. It follows the user's text size, but shrinks when a word would
 * otherwise be broken in two, or when it needs more than [maxLines]. It never gets smaller than at the
 * normal text size.
 */
@Composable
internal fun FittedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    maxLines: Int = Int.MAX_VALUE,
) {
    val measurer = rememberTextMeasurer()
    Layout(
        content = {
            Text(
                text = text,
                style = style,
                autoSize = WholeWords(style.fontSize),
                maxLines = maxLines,
                overflow = TextOverflow.Ellipsis,
            )
        },
        modifier = modifier,
        measurePolicy = FittedTextPolicy(text, style, maxLines, measurer),
    )
}

/**
 * The label of a text field. Inside an empty field it may wrap; above a value it stays on one line,
 * because a second one would cover the value.
 */
@Composable
internal fun FieldLabel(text: String) {
    // The field gives a raised label a smaller style.
    val isRaised = LocalTextStyle.current.fontSize < MaterialTheme.typography.bodyLarge.fontSize
    if (isRaised) FittedText(text, maxLines = 1) else Text(text)
}

/** The largest size, from [largest] down, at which no word is broken. */
private data class WholeWords(
    val largest: TextUnit
) : TextAutoSize {
    override fun TextAutoSizeLayoutScope.getFontSize(
        constraints: Constraints,
        text: AnnotatedString,
    ): TextUnit = fittedSize(largest) { performLayout(constraints, text, it) }
}

private inline fun Density.fittedSize(
    largest: TextUnit,
    layout: (TextUnit) -> TextLayoutResult,
): TextUnit {
    val smallest = largest / maxOf(1f, fontScale)
    var size = largest
    while (size > smallest && layout(size).let { it.multiParagraph.didExceedMaxLines || it.breaksAWord() }) {
        size = maxOf(smallest.value, size.value * SHRINK_STEP).let { TextUnit(it, largest.type) }
    }
    return size
}

/** Text that sizes itself cannot answer intrinsic questions, which a segmented row asks, so this does. */
private data class FittedTextPolicy(
    private val text: String,
    private val style: TextStyle,
    private val maxLines: Int,
    private val measurer: TextMeasurer,
) : MeasurePolicy {
    override fun MeasureScope.measure(
        measurables: List<Measurable>,
        constraints: Constraints,
    ): MeasureResult {
        val placeable = measurables.single().measure(constraints)
        return layout(placeable.width, placeable.height) { placeable.place(0, 0) }
    }

    private fun IntrinsicMeasureScope.layoutText(
        maxWidth: Int,
        size: TextUnit = style.fontSize,
    ) = measurer.measure(
        text = text,
        style = style.copy(fontSize = size),
        overflow = TextOverflow.Ellipsis,
        maxLines = maxLines,
        constraints = Constraints(maxWidth = maxWidth),
        density = this,
    )

    private fun IntrinsicMeasureScope.fittedHeight(width: Int): Int =
        layoutText(width, fittedSize(style.fontSize) { layoutText(width, it) }).size.height

    override fun IntrinsicMeasureScope.minIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
    ): Int = ceil(layoutText(Constraints.Infinity).multiParagraph.intrinsics.minIntrinsicWidth).toInt()

    override fun IntrinsicMeasureScope.maxIntrinsicWidth(
        measurables: List<IntrinsicMeasurable>,
        height: Int,
    ): Int = ceil(layoutText(Constraints.Infinity).multiParagraph.intrinsics.maxIntrinsicWidth).toInt()

    override fun IntrinsicMeasureScope.minIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int,
    ): Int = fittedHeight(width)

    override fun IntrinsicMeasureScope.maxIntrinsicHeight(
        measurables: List<IntrinsicMeasurable>,
        width: Int,
    ): Int = fittedHeight(width)
}

/** Whether a line ends in the middle of a word. */
internal fun TextLayoutResult.breaksAWord(): Boolean {
    val text = layoutInput.text.text
    return (0 until lineCount - 1).any { line ->
        val end = getLineEnd(line)
        end in 1 until text.length && text[end - 1].isLetterOrDigit() && text[end].isLetterOrDigit()
    }
}
