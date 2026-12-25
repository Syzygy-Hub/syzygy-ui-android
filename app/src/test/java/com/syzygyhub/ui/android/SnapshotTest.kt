package com.syzygyhub.ui.android

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import com.github.takahirom.roborazzi.ExperimentalRoborazziApi
import com.github.takahirom.roborazzi.RoborazziOptions
import com.github.takahirom.roborazzi.captureRoboImage
import com.github.takahirom.roborazzi.captureScreenRoboImage
import com.syzygyhub.ui.android.components.badges.Badge
import com.syzygyhub.ui.android.components.badges.BadgeVariant
import com.syzygyhub.ui.android.components.buttons.DestructiveButton
import com.syzygyhub.ui.android.components.buttons.GhostButton
import com.syzygyhub.ui.android.components.buttons.PrimaryButton
import com.syzygyhub.ui.android.components.buttons.SecondaryButton
import com.syzygyhub.ui.android.components.cards.CardView
import com.syzygyhub.ui.android.components.display.Accordion
import com.syzygyhub.ui.android.components.display.AccordionSection
import com.syzygyhub.ui.android.components.display.AvatarGroup
import com.syzygyhub.ui.android.components.display.Chip
import com.syzygyhub.ui.android.components.display.ListRow
import com.syzygyhub.ui.android.components.display.PageControl
import com.syzygyhub.ui.android.components.display.SectionHeader
import com.syzygyhub.ui.android.components.display.StarRatingView
import com.syzygyhub.ui.android.components.display.StatsCard
import com.syzygyhub.ui.android.components.display.Timeline
import com.syzygyhub.ui.android.components.display.TimelineItem
import com.syzygyhub.ui.android.components.display.Trend
import com.syzygyhub.ui.android.components.feedback.AppSnackbar
import com.syzygyhub.ui.android.components.feedback.ConfirmDialog
import com.syzygyhub.ui.android.components.feedback.InlineAlert
import com.syzygyhub.ui.android.components.feedback.InlineAlertVariant
import com.syzygyhub.ui.android.components.feedback.NetworkStatusBanner
import com.syzygyhub.ui.android.components.feedback.ProgressBar
import com.syzygyhub.ui.android.components.feedback.SkeletonView
import com.syzygyhub.ui.android.components.feedback.ToastVariant
import com.syzygyhub.ui.android.components.feedback.ToastView
import com.syzygyhub.ui.android.components.inputs.CheckboxInput
import com.syzygyhub.ui.android.components.inputs.CurrencyInput
import com.syzygyhub.ui.android.components.inputs.DatePickerField
import com.syzygyhub.ui.android.components.inputs.DefaultPhoneCountries
import com.syzygyhub.ui.android.components.inputs.Dropdown
import com.syzygyhub.ui.android.components.inputs.OTPInput
import com.syzygyhub.ui.android.components.inputs.PasswordStrengthIndicator
import com.syzygyhub.ui.android.components.inputs.PhoneInput
import com.syzygyhub.ui.android.components.inputs.QuantityStepper
import com.syzygyhub.ui.android.components.inputs.RadioButtonInput
import com.syzygyhub.ui.android.components.inputs.SearchInput
import com.syzygyhub.ui.android.components.inputs.SegmentedControl
import com.syzygyhub.ui.android.components.inputs.SliderInput
import com.syzygyhub.ui.android.components.inputs.TextInput
import com.syzygyhub.ui.android.components.inputs.ToggleSwitch
import com.syzygyhub.ui.android.components.navigation.AppBar
import com.syzygyhub.ui.android.components.navigation.BackButton
import com.syzygyhub.ui.android.components.navigation.Breadcrumbs
import com.syzygyhub.ui.android.components.navigation.FloatingTabBar
import com.syzygyhub.ui.android.components.navigation.StepIndicator
import com.syzygyhub.ui.android.components.navigation.TabBar
import com.syzygyhub.ui.android.components.navigation.TabBarItem
import com.syzygyhub.ui.android.components.overlay.ActionSheet
import com.syzygyhub.ui.android.components.overlay.ActionSheetAction
import com.syzygyhub.ui.android.theme.SyzygyTheme
import com.syzygyhub.ui.android.theme.SyzygyThemeProvider
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate
import java.util.Locale

/**
 * Light and dark golden images in src/test/snapshots. Record with
 * `./gradlew :app:testDebugUnitTest -Proborazzi.record`.
 */
@OptIn(ExperimentalRoborazziApi::class, ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w411dp-h1100dp-xhdpi")
class SnapshotTest {
    @get:Rule
    val compose = createComposeRule()

    // Small tolerance for font antialiasing differences between operating systems.
    private val options = RoborazziOptions(compareOptions = RoborazziOptions.CompareOptions(changeThreshold = 0.02f))

    private val themes = listOf("light" to SyzygyTheme.default, "dark" to SyzygyTheme.dark)

    private fun gallery(
        name: String,
        content: @Composable () -> Unit,
    ) = themes.forEach { (mode, theme) ->
        captureRoboImage("src/test/snapshots/${name}_$mode.png", options) {
            SyzygyThemeProvider(theme = theme) {
                Column(
                    modifier = Modifier.fillMaxSize().background(theme.colors.background).padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) { content() }
            }
        }
    }

    private val tabs =
        listOf(
            TabBarItem("home", Icons.Filled.Home, "Home"),
            TabBarItem("search", Icons.Filled.Search, "Search"),
            TabBarItem("me", Icons.Filled.Person, "Profile"),
        )

    @Test
    fun buttons_and_badges() =
        gallery("buttons") {
            PrimaryButton(text = "Primary", onClick = {})
            PrimaryButton(text = "Disabled", onClick = {}, enabled = false)
            SecondaryButton(text = "Secondary", onClick = {})
            DestructiveButton(text = "Destructive", onClick = {})
            GhostButton(text = "Ghost", onClick = {})
            SegmentedControl(listOf("Day", "Week", "Month"), "Week", {}, { it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Badge(text = "New", variant = BadgeVariant.PRIMARY)
                Badge(text = "Paid", variant = BadgeVariant.SUCCESS)
                Badge(text = "Due", variant = BadgeVariant.WARNING)
                Badge(text = "Failed", variant = BadgeVariant.ERROR)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Chip(text = "Kotlin")
                Chip(text = "Compose", onRemove = {})
            }
        }

    @Test
    fun inputs() =
        gallery("inputs") {
            TextInput(label = "Email", value = "me@example.com", onValueChange = {}, maxLength = 40)
            TextInput(label = "Email", value = "nope", onValueChange = {}, errorMessage = "Invalid email")
            TextInput(label = "Locked", value = "Disabled text", onValueChange = {}, enabled = false)
            SearchInput(value = "shoes", onValueChange = {})
            CurrencyInput(label = "Price", value = 1234.5, onValueChange = {}, locale = Locale.US)
            PhoneInput(DefaultPhoneCountries.first(), "+919876543210", {}, {})
            OTPInput(code = "1234", onCodeChange = {})
            DatePickerField(label = "Birthday", date = LocalDate.of(2026, 1, 2), onDateChange = {})
            ToggleSwitch(label = "Notifications", checked = true, onCheckedChange = {})
            ToggleSwitch(label = "Offline mode", checked = false, onCheckedChange = {})
            CheckboxInput(label = "Remember me", checked = true, onCheckedChange = {})
            RadioButtonInput(label = "Option A", selected = true, onClick = {})
            SliderInput(label = "Volume", value = 0.4f, onValueChange = {})
            QuantityStepper(value = 2, onValueChange = {})
            PasswordStrengthIndicator(password = "abcDEF1")
            Dropdown("Country", "Ireland", listOf("Ireland", "India"), {}, { it }, searchable = true)
        }

    @Test
    fun feedback_and_display() =
        gallery("feedback") {
            NetworkStatusBanner(isOnline = false)
            InlineAlert("Saved for later.", InlineAlertVariant.INFO)
            InlineAlert("Your changes were saved.", InlineAlertVariant.SUCCESS)
            InlineAlert("Storage almost full.", InlineAlertVariant.WARNING)
            InlineAlert("Upload failed.", InlineAlertVariant.ERROR)
            ToastView("Saved", ToastVariant.SUCCESS)
            ToastView("Check your connection", ToastVariant.WARNING)
            ToastView("Something went wrong", ToastVariant.ERROR)
            AppSnackbar(message = "Copied to clipboard", isVisible = true, onDismiss = {})
            ProgressBar(progress = 0.65f)
            SkeletonView()
            CardView {
                SectionHeader(title = "Recent", actionLabel = "See all", onActionClick = {})
                ListRow(title = "Settings", subtitle = "Manage your preferences", onClick = {})
            }
            StatsCard(label = "Revenue", value = "$12.4k", trend = Trend.UP, trendValue = "+12%")
            StarRatingView(rating = 3)
            AvatarGroup(avatars = listOf("AK", "BC", "DE", "FG", "HI"), max = 3)
            PageControl(pageCount = 4, currentPage = 1)
            Timeline(listOf(TimelineItem("Order placed", timestamp = "9:00"), TimelineItem("Shipped", "By courier")))
            Accordion(listOf(AccordionSection("Shipping") {}), initiallyOpenIndices = setOf(0))
        }

    @Test
    fun navigation() =
        gallery("navigation") {
            AppBar(title = "Settings", navigationIcon = { BackButton(onClick = {}) })
            Breadcrumbs(listOf("Home" to {}, "Settings" to {}, "Profile" to {}))
            StepIndicator(listOf("Cart", "Ship", "Pay", "Done"), currentStep = 1)
            FloatingTabBar(tabs, "search", {})
            FloatingTabBar(tabs, "me", {}, showLabels = false)
            TabBar(tabs, "home", {})
        }

    @Test
    fun dialog_light() = screen("dialog_light", SyzygyTheme.default) { Dialog() }

    @Test
    fun dialog_dark() = screen("dialog_dark", SyzygyTheme.dark) { Dialog() }

    @Test
    fun sheet_light() = screen("sheet_light", SyzygyTheme.default) { Sheet() }

    @Test
    fun sheet_dark() = screen("sheet_dark", SyzygyTheme.dark) { Sheet() }

    @Composable
    private fun Dialog() =
        ConfirmDialog(
            title = "Delete item?",
            message = "This action can't be undone.",
            onConfirm = {},
            onCancel = {},
            isDestructive = true,
        )

    @Composable
    private fun Sheet() =
        ActionSheet(
            actions = listOf(ActionSheetAction("Share") {}, ActionSheetAction("Delete", isDestructive = true) {}),
            onDismissRequest = {},
        )

    /** Overlays live in their own windows, so the whole screen is captured. */
    private fun screen(
        name: String,
        theme: SyzygyTheme,
        overlay: @Composable () -> Unit,
    ) {
        compose.setContent {
            SyzygyThemeProvider(theme = theme) {
                Column(modifier = Modifier.fillMaxSize().background(theme.colors.background).padding(12.dp)) {
                    PrimaryButton(text = "Behind the overlay", onClick = {})
                    ListRow(title = "Settings", subtitle = "Visible through the scrim")
                }
                overlay()
            }
        }
        compose.waitForIdle()
        captureScreenRoboImage("src/test/snapshots/$name.png", options)
    }
}
