package com.syzygyhub.ui.android.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.text.font.FontWeight

/** Maps Syzygy colors onto Material 3. Every role is filled so no Material default palette leaks through. */
internal fun SyzygyColors.toColorScheme(): ColorScheme =
    lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryMuted,
        onPrimaryContainer = textPrimary,
        inversePrimary = primaryMuted,
        secondary = secondary,
        onSecondary = textInverse,
        secondaryContainer = primaryMuted,
        onSecondaryContainer = textPrimary,
        tertiary = warning,
        onTertiary = onWarning,
        tertiaryContainer = warningMuted,
        onTertiaryContainer = textPrimary,
        error = error,
        onError = onError,
        errorContainer = errorMuted,
        onErrorContainer = textPrimary,
        background = background,
        onBackground = textPrimary,
        surface = surface,
        onSurface = onSurface,
        surfaceVariant = surfaceTertiary,
        onSurfaceVariant = textSecondary,
        surfaceTint = surface,
        inverseSurface = textPrimary,
        inverseOnSurface = textInverse,
        outline = textTertiary,
        outlineVariant = separator,
        scrim = scrim,
        surfaceBright = surface,
        surfaceDim = background,
        surfaceContainerLowest = surface,
        surfaceContainerLow = surface,
        surfaceContainer = surfaceSecondary,
        surfaceContainerHigh = surfaceSecondary,
        surfaceContainerHighest = surfaceTertiary,
    )

internal fun SyzygyTypography.toMaterial(): Typography =
    Typography(
        displayLarge = largeTitle,
        displayMedium = display,
        displaySmall = display,
        headlineLarge = display,
        headlineMedium = display,
        headlineSmall = title,
        titleLarge = title,
        titleMedium = headline,
        titleSmall = subheadline.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = body,
        bodyMedium = subheadline,
        bodySmall = footnote,
        labelLarge = subheadline.copy(fontWeight = FontWeight.SemiBold),
        labelMedium = footnote,
        labelSmall = caption,
    )

internal fun SyzygyRadius.toShapes(): Shapes =
    Shapes(
        extraSmall = RoundedCornerShape(sm),
        small = RoundedCornerShape(md),
        medium = RoundedCornerShape(md),
        large = RoundedCornerShape(lg),
        extraLarge = RoundedCornerShape(xl),
    )
