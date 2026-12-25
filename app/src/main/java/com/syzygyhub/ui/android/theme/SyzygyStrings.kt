package com.syzygyhub.ui.android.theme

import com.syzygyhub.ui.android.components.badges.BadgeVariant
import com.syzygyhub.ui.android.components.feedback.ToastVariant
import com.syzygyhub.ui.android.components.inputs.PasswordStrength

/**
 * All built-in English text used by the library's components. Override any entry with `copy(...)`
 * and pass the result to [SyzygyThemeProvider] (or set it on a [SyzygyTheme]).
 */
data class SyzygyStrings(
    val search: String = "Search",
    val searchOptionsPlaceholder: String = "Search…",
    val clearSearch: String = "Clear search",
    val showPassword: String = "Show password",
    val hidePassword: String = "Hide password",
    val confirm: String = "Confirm",
    val cancel: String = "Cancel",
    val ok: String = "OK",
    val retry: String = "Retry",
    val noInternetConnection: String = "No internet connection",
    val loading: String = "Loading",
    val progress: String = "Progress",
    val phoneNumber: String = "Phone number",
    val countryCode: (name: String, dialCode: String) -> String = { name, code -> "Country code, $name $code" },
    val addTag: String = "Add tag",
    val remove: (item: String) -> String = { "Remove $it" },
    val quantity: (value: Int) -> String = { "Quantity: $it" },
    val increase: String = "Increase",
    val decrease: String = "Decrease",
    val navigateBack: String = "Navigate back",
    val expanded: String = "Expanded",
    val collapsed: String = "Collapsed",
    val characterCount: (count: Int, max: Int) -> String = { count, max -> "$count of $max characters" },
    val oneTimeCode: String = "One-time code",
    val digitsEntered: (count: Int, length: Int) -> String = { count, length -> "$count of $length digits entered" },
    val datePicker: (value: String) -> String = { "Date picker: $it" },
    val timePicker: (value: String) -> String = { "Time picker: $it" },
    val page: (page: Int, count: Int) -> String = { page, count -> "Page $page of $count" },
    val step: (step: Int, count: Int, name: String) -> String = { step, count, name -> "Step $step of $count: $name" },
    val rating: (rating: Int, max: Int) -> String = { rating, max -> "Rating: $rating out of $max stars" },
    val star: (star: Int) -> String = { "$it star${if (it == 1) "" else "s"}" },
    val unreadCount: (count: Int) -> String = { "$it unread" },
    val newItem: String = "New",
    val moreAvatars: (count: Int) -> String = { "$it more" },
    val badge: (variant: BadgeVariant, text: String) -> String = { variant, text ->
        "${variant.name.lowercase()} badge: $text"
    },
    val toast: (variant: ToastVariant, message: String) -> String = { variant, message ->
        "${variant.name.lowercase()} toast: $message"
    },
    val info: String = "Info",
    val success: String = "Success",
    val warning: String = "Warning",
    val error: String = "Error",
    val trendUp: String = "Up",
    val trendDown: String = "Down",
    val trendNeutral: String = "Neutral",
    val colorSwatch: String = "Color swatch",
    val imageLoadFailed: String = "Image failed to load",
    val passwordStrength: (strength: PasswordStrength) -> String = { it.label },
)
