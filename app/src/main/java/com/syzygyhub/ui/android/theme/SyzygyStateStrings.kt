package com.syzygyhub.ui.android.theme

import androidx.compose.runtime.staticCompositionLocalOf

/**
 * Built-in English text of the state views. Kept apart from [SyzygyStrings] so that class stays
 * binary compatible. Override with `CompositionLocalProvider(LocalSyzygyStateStrings provides ...)`.
 */
data class SyzygyStateStrings(
    val somethingWentWrong: String = "Something went wrong",
    val emptyTitle: String = "Nothing here yet",
    val emptyMessage: String = "There is nothing to show.",
)

val LocalSyzygyStateStrings = staticCompositionLocalOf { SyzygyStateStrings() }
