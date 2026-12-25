package com.syzygyhub.ui.android.components.navigation

import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.Themed
import kotlinx.coroutines.flow.drop

/**
 * A themed wrapper around Material 3's `ModalNavigationDrawer`/`ModalDrawerSheet`
 * (also known as Drawer). Driven by a simple [isOpen]/[onClose] boolean pair rather
 * than requiring the caller to manage `DrawerState` directly — chosen because most
 * consumers just need "is it open", and this matches the value+onValueChange state
 * hoisting convention used by the rest of this library rather than exposing a
 * Compose-specific state object as the public API surface.
 */
@Composable
fun SideMenu(
    isOpen: Boolean,
    onClose: () -> Unit,
    drawerContent: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    theme: SyzygyTheme? = null,
    content: @Composable () -> Unit,
) {
    Themed(theme) { theme ->
        val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

        LaunchedEffect(isOpen) {
            if (isOpen) drawerState.open() else drawerState.close()
        }
        // Reports a close made by the user (swipe, scrim, back). The initial closed state is skipped, so
        // a menu that starts open is not dismissed straight away.
        val latestIsOpen by rememberUpdatedState(isOpen)
        val latestOnClose by rememberUpdatedState(onClose)
        LaunchedEffect(drawerState) {
            snapshotFlow { drawerState.currentValue }
                .drop(1)
                .collect { if (it == DrawerValue.Closed && latestIsOpen) latestOnClose() }
        }

        ModalNavigationDrawer(
            modifier = modifier,
            drawerState = drawerState,
            drawerContent = {
                ModalDrawerSheet(
                    drawerState = drawerState,
                    drawerContainerColor = theme.colors.surface,
                ) {
                    drawerContent()
                }
            },
            gesturesEnabled = isOpen,
            scrimColor = theme.colors.scrim.copy(alpha = theme.colors.overlayAlpha),
            content = content,
        )
    }
}
