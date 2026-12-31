package com.syzygyhub.ui.android.components.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.syzygyhub.ui.android.components.layout.FittedText
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed

/** A top navigation bar with a centered title and optional leading/trailing accessories. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppBar(
    title: String,
    modifier: Modifier = Modifier,
    navigationIcon: @Composable () -> Unit = {},
    actions: @Composable () -> Unit = {},
    theme: SyzygyTheme? = null,
) {
    Themed(theme) { _ ->
        CenterAlignedTopAppBar(
            // The bar grows with a title of two lines, so keep them off its edges.
            title = { FittedText(title, Modifier.padding(vertical = 8.dp)) },
            modifier = modifier,
            navigationIcon = navigationIcon,
            actions = { actions() },
        )
    }
}
