package com.syzygyhub.ui.android.components.buttons

import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.syzygyhub.foundation.contracts.analytics.AnalyticsValue
import com.syzygyhub.foundation.contracts.logging.LogLevel
import com.syzygyhub.ui.android.RecordingAnalytics
import com.syzygyhub.ui.android.RecordingLogger
import com.syzygyhub.ui.android.components.navigation.BackButton
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ButtonTrackingTest {
    @get:Rule
    val compose = createComposeRule()

    private val logger = RecordingLogger()
    private val analytics = RecordingAnalytics()
    private var taps = 0

    @Test
    fun everyButtonRecordsItsTrackingName() {
        val tap: () -> Unit = { taps++ }
        compose.setContent {
            Column {
                PrimaryButton("Primary", tap, "primary", logger = logger, analytics = analytics)
                SecondaryButton("Secondary", tap, "secondary", logger = logger, analytics = analytics)
                DestructiveButton("Destructive", tap, "destructive", logger = logger, analytics = analytics)
                GhostButton("Ghost", tap, "ghost", logger = logger, analytics = analytics)
                IconButton(Icons.Filled.Add, "Icon", tap, "icon", logger = logger, analytics = analytics)
                AppFloatingActionButton(Icons.Filled.Add, "Fab", tap, "fab", logger = logger, analytics = analytics)
                BackButton(tap, "back", logger = logger, analytics = analytics)
            }
        }

        listOf("Primary", "Secondary", "Destructive", "Ghost").forEach { compose.onNodeWithText(it).performClick() }
        listOf("Icon", "Fab", "Navigate back").forEach { compose.onNodeWithContentDescription(it).performClick() }

        val names = listOf("primary", "secondary", "destructive", "ghost", "icon", "fab", "back")
        assertEquals(7, taps)
        assertEquals(names, logger.entries.map { it.metadata["button"] })
        assertEquals(
            listOf(LogLevel.INFO to "Button tapped"),
            logger.entries.map { it.level to it.message }.distinct(),
        )
        assertEquals(listOf("button_tap"), analytics.events.map { it.name }.distinct())
        assertEquals(
            names.map { mapOf("button" to AnalyticsValue.of(it)) },
            analytics.events.map { it.properties },
        )
    }

    @Test
    fun nothingIsRecordedWithoutANameOrForATapThatDoesNothing() {
        compose.setContent {
            Column {
                PrimaryButton("Unnamed", { taps++ }, null, logger = logger, analytics = analytics)
                PrimaryButton("Off", { taps++ }, "off", enabled = false, logger = logger, analytics = analytics)
                SecondaryButton("Plain", { taps++ })
                GhostButton("Blank", { taps++ }, "  ", logger = logger, analytics = analytics)
            }
        }

        listOf("Unnamed", "Off", "Plain", "Blank").forEach { compose.onNodeWithText(it).performClick() }

        assertEquals(3, taps)
        assertEquals(0, logger.entries.size)
        assertEquals(0, analytics.events.size)
    }
}
