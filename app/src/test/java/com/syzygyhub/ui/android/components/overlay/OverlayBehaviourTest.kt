package com.syzygyhub.ui.android.components.overlay

import android.content.Context
import android.graphics.Bitmap
import android.net.ConnectivityManager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.syzygyhub.ui.android.ImageServer
import com.syzygyhub.ui.android.components.display.Accordion
import com.syzygyhub.ui.android.components.display.AccordionSection
import com.syzygyhub.ui.android.components.display.LazyImageView
import com.syzygyhub.ui.android.components.feedback.AppSnackbar
import com.syzygyhub.ui.android.components.feedback.CircularProgress
import com.syzygyhub.ui.android.components.feedback.ConfirmDialog
import com.syzygyhub.ui.android.components.feedback.NetworkStatusBanner
import com.syzygyhub.ui.android.components.feedback.ProgressBar
import com.syzygyhub.ui.android.components.navigation.PagerView
import com.syzygyhub.ui.android.components.navigation.SideMenu
import com.syzygyhub.ui.android.head
import com.syzygyhub.ui.android.theme.SyzygyStrings
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.SyzygyThemeProvider
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowDialog
import java.io.ByteArrayOutputStream

@RunWith(RobolectricTestRunner::class)
class OverlayBehaviourTest {
    @get:Rule
    val compose = createComposeRule()

    private val context: Context get() = ApplicationProvider.getApplicationContext()

    @Test
    fun dialog_uses_a_translucent_scrim_from_the_theme() {
        compose.setContent {
            ModalDialog(onDismissRequest = {}, theme = SyzygyTheme.dark) { Text("Body") }
        }
        compose.onNodeWithText("Body").assertIsDisplayed()
        compose.waitForIdle()
        val window = ShadowDialog.getLatestDialog().window!!
        assertEquals(SyzygyTheme.dark.colors.overlayAlpha, window.attributes.dimAmount, 0.001f)
    }

    @Test
    fun back_dismisses_the_dialog() {
        var open by mutableStateOf(true)
        compose.setContent { if (open) ModalDialog(onDismissRequest = { open = false }) { Text("Body") } }
        compose.waitForIdle()
        compose.runOnUiThread {
            (ShadowDialog.getLatestDialog() as androidx.activity.ComponentDialog)
                .onBackPressedDispatcher
                .onBackPressed()
        }
        compose.onNodeWithText("Body").assertDoesNotExist()
    }

    @Test
    fun confirm_dialog_reports_each_button_and_uses_overridable_labels() {
        val events = mutableListOf<String>()
        compose.setContent {
            SyzygyThemeProvider(strings = SyzygyStrings(confirm = "Ja", cancel = "Nein")) {
                ConfirmDialog(title = "T", message = "M", onConfirm = { events += "ok" }, onCancel = { events += "no" })
            }
        }
        compose.onNodeWithText("Ja").performClick()
        compose.onNodeWithText("Nein").performClick()
        assertEquals(listOf("ok", "no"), events)
    }

    @Test
    fun bottom_sheet_and_action_sheet_show_content_and_run_actions() {
        val events = mutableListOf<String>()
        compose.setContent {
            ActionSheet(
                actions = listOf(ActionSheetAction("Delete", isDestructive = true) { events += "delete" }),
                onDismissRequest = { events += "dismiss" },
            )
        }
        compose.onNodeWithText("Delete").performClick()
        assertEquals(listOf("delete", "dismiss"), events)
    }

    @Test
    fun bottom_sheet_shows_content() {
        compose.setContent { BottomSheet(onDismissRequest = {}) { Text("Sheet") } }
        compose.onNodeWithText("Sheet").assertIsDisplayed()
    }

    @Test
    fun snackbar_dismisses_after_its_duration_and_restarts_for_a_new_message() {
        var message by mutableStateOf("One")
        var dismissed = 0
        compose.mainClock.autoAdvance = false
        compose.setContent {
            AppSnackbar(message = message, isVisible = true, onDismiss = { dismissed++ }, durationMillis = 1000)
        }
        compose.mainClock.advanceTimeBy(800)
        compose.runOnUiThread {
            message = "Two"
            Snapshot.sendApplyNotifications()
        }
        compose.mainClock.advanceTimeBy(800)
        assertEquals(0, dismissed)
        compose.mainClock.advanceTimeBy(400)
        assertEquals(1, dismissed)
    }

    @Test
    fun popover_and_tooltip_render_their_content() {
        compose.setContent {
            Tooltip(text = "Tip") { Text("Anchor") }
            Popover(isVisible = true, onDismissRequest = {}) { Text("Pop") }
        }
        compose.onNodeWithText("Pop").assertIsDisplayed()
        compose.onNodeWithText("Anchor").assertExists()
    }

    @Test
    fun accordion_sections_report_their_state_and_open_one_at_a_time() {
        compose.setContent {
            androidx.compose.foundation.layout.Column {
                Accordion(listOf(AccordionSection("Details") { Text("Inside") }))
                Accordion(listOf(AccordionSection("A") { Text("a body") }, AccordionSection("B") { Text("b body") }))
            }
        }

        fun state(title: String) =
            compose.onNodeWithText(title).fetchSemanticsNode().config[SemanticsProperties.StateDescription]
        assertEquals("Collapsed", state("Details"))
        compose.onNodeWithText("Details").performClick()
        assertEquals("Expanded", state("Details"))
        compose.onNodeWithText("Inside").assertExists()

        compose.onNodeWithText("A").performClick()
        compose.onNodeWithText("B").performClick()
        compose.onNodeWithText("a body").assertDoesNotExist()
        compose.onNodeWithText("b body").assertExists()
    }

    @Test
    fun side_menu_that_starts_open_is_not_closed_again() {
        var closes = 0
        var open by mutableStateOf(true)
        compose.setContent {
            SideMenu(isOpen = open, onClose = { closes++ }, drawerContent = { Text("Menu") }) { Text("Page") }
        }
        compose.waitForIdle()
        assertEquals(0, closes)
        compose.onNodeWithText("Menu").assertIsDisplayed()
        open = false
        compose.waitForIdle()
        assertEquals(0, closes)
    }

    @Test
    fun pager_honours_its_start_page() {
        compose.setContent {
            PagerView(state = rememberPagerState(initialPage = 2) { 4 }) { page -> Text("Page number $page") }
        }
        compose.onNodeWithText("Page number 2").assertIsDisplayed()
    }

    @Test
    fun progress_components_expose_their_value() {
        compose.setContent {
            androidx.compose.foundation.layout.Column {
                ProgressBar(progress = 0.65f)
                CircularProgress(progress = 0.4f)
            }
        }
        val nodes =
            compose
                .onAllNodes(
                    androidx.compose.ui.test
                        .hasContentDescription("Progress")
                ).fetchSemanticsNodes()
        assertEquals(
            listOf(0.65f, 0.4f),
            nodes.map { it.config[SemanticsProperties.ProgressBarRangeInfo].current },
        )
        assertEquals(ProgressBarRangeInfo(0.4f, 0f..1f), nodes[1].config[SemanticsProperties.ProgressBarRangeInfo])
    }

    @Test
    fun banner_is_shown_when_the_app_is_launched_offline() {
        val manager = context.getSystemService(ConnectivityManager::class.java)
        shadowOf(manager).setActiveNetworkInfo(null)
        shadowOf(manager).setDefaultNetworkActive(false)
        compose.setContent { NetworkStatusBanner() }
        compose.onNodeWithText("No internet connection").assertIsDisplayed()
        assertEquals(1, shadowOf(manager).networkCallbacks.size)
    }

    @Test
    fun banner_follows_an_explicit_online_flag() {
        var online by mutableStateOf(true)
        compose.setContent { NetworkStatusBanner(isOnline = online) }
        compose.onNodeWithText("No internet connection").assertDoesNotExist()
        online = false
        compose.onNodeWithText("No internet connection").assertIsDisplayed()
    }

    @Test
    fun image_loads_after_the_url_changes_from_a_failing_one() {
        val png = ByteArrayOutputStream()
        Bitmap.createBitmap(4, 4, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, png)
        // Only http and https load since 3.5.7, so the images come from a local server.
        val server =
            ImageServer { path, out ->
                if (path == "/good.png") {
                    out.head("200 OK")
                    out.write(png.toByteArray())
                } else {
                    out.head("404 Not Found")
                }
            }
        var url by mutableStateOf("${server.base}/missing.png")
        compose.setContent { LazyImageView(url = url, contentDescription = "Logo") }
        compose.waitUntil(5_000) {
            compose
                .onAllNodes(
                    androidx.compose.ui.test
                        .hasContentDescription("Logo, Image failed to load")
                ).fetchSemanticsNodes()
                .isNotEmpty()
        }
        url = "${server.base}/good.png"
        compose.waitUntil(5_000) {
            compose
                .onAllNodes(
                    androidx.compose.ui.test
                        .hasContentDescription("Logo")
                ).fetchSemanticsNodes()
                .isNotEmpty()
        }
        server.close()
    }
}
