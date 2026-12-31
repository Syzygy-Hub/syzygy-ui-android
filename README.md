# syzygy-ui-android

[![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Platform](https://img.shields.io/badge/Android-API%2029%2B-3DDC84?logo=android&logoColor=white)](https://developer.android.com)
[![Version](https://img.shields.io/badge/Version-3.5.7-blue.svg)](CHANGELOG.md)
[![JitPack](https://jitpack.io/v/Syzygy-Hub/syzygy-ui-android.svg)](https://jitpack.io/#Syzygy-Hub/syzygy-ui-android)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](LICENSE)
[![CI](https://github.com/Syzygy-Hub/syzygy-ui-android/actions/workflows/ci.yml/badge.svg)](https://github.com/Syzygy-Hub/syzygy-ui-android/actions/workflows/ci.yml)

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="https://raw.githubusercontent.com/Syzygy-Hub/.github/main/brand/assets/banners/syzygy-banner-dark-2400.png">
  <img src="https://raw.githubusercontent.com/Syzygy-Hub/.github/main/brand/assets/banners/syzygy-banner-light-2400.png" alt="Syzygy" width="500">
</picture>

The cross-platform design system layer of the Syzygy ecosystem — providing SyzygyTheme, runtime theme switching, and UI components across iOS, Android, React Native and Flutter.

Production-ready Jetpack Compose component library with Material 3 design tokens, Dark Mode, and no third-party libraries beyond Jetpack.

## About

syzygy-ui-android is the design system for Syzygy Android apps: themes with light, dark and high-contrast variants, design tokens and ready-made components. It depends on Foundation only and is usable without adopting Core, Services or AI.

### Ecosystem

`syzygy-ui-android` is the design system layer. It depends on Syzygy Foundation only (3.5.7 or later) and is usable without adopting Core, Services or AI.

Full ecosystem architecture: [ecosystem-fragment.md](https://github.com/Syzygy-Hub/.github/blob/main/docs/ecosystem-fragment.md)

## Platforms

| Platform | Min Version | Package Manager | Status |
|---|---|---|---|
| Android | API 29+ | JitPack | ✅ Supported |

## Requirements

- Android API 29+
- Kotlin 2.2+
- Jetpack Compose

## Installation

### Step 1 — Add JitPack to your project
In your root `settings.gradle.kts`:
```kotlin
dependencyResolutionManagement {
    repositories {
        maven { url = uri("https://jitpack.io") }
    }
}
```

### Step 2 — Add the dependency
In your app's `build.gradle.kts`:
```kotlin
dependencies {
    implementation("com.github.Syzygy-Hub:syzygy-ui-android:3.5.7")
}
```

## Architecture

**Module structure:**

- `app` — the library module (`com.syzygyhub.ui.android`): `components`, `theme`, `tokens`, `transitions`, `dates`, `tracking`

**Depends on:** syzygy-foundation-android

**Used by:** apps, such as syzygy-base-android

## Components

Components by category:

- **Buttons:** PrimaryButton (with `isLoading`), SecondaryButton, DestructiveButton, GhostButton, IconButton, AppFloatingActionButton
- **Cards:** CardView
- **Badges:** Badge
- **Inputs:** TextInput (with optional character counter via `maxLength`), SecureInput, SearchInput (debounced, with clear button), ToggleSwitch, CheckboxInput, RadioButtonInput, SliderInput, Dropdown (with `searchable` to filter by typing), SegmentedControl (single or multi select), QuantityStepper, TextArea, OTPInput, TagInput, DatePickerField, TimePickerField, FormField, PasswordStrengthIndicator, PhoneInput (country-code prefix selector + numeric keyboard), CurrencyInput (locale-formatted, via JDK `NumberFormat`)
- **Display:** Avatar, DividerLine, Chip, ListRow, SectionHeader, LazyImageView, StarRatingView (display or input), CountBadge, AvatarGroup, StatsCard (aka MetricCard), PageControl (aka DotIndicator; syncs with `PagerView`), Accordion (one or more expandable sections), Timeline (aka ActivityFeed), ColorSwatch
- **Feedback:** LoadingView, EmptyStateView, ToastView, ProgressBar, PullToRefresh, ErrorStateView, SkeletonView (shimmering placeholder), CircularProgress, InlineAlert (aka Banner), AppSnackbar, NetworkStatusBanner (`ConnectivityManager`-driven, auto-dismissing), ConfirmDialog (preset confirm/cancel `ModalDialog`)
- **Overlay:** ModalDialog, BottomSheet, ActionSheet, Popover, Tooltip
- **Navigation:** BackButton, TabBar, FloatingTabBar (with or without labels), AppBar, SideMenu (aka Drawer), StepIndicator (aka WizardSteps), Breadcrumbs
- **Layout:** KeyboardAvoidingScrollView, PagerView (presentational paged content — distinct from navigation chrome like TabBar/FloatingTabBar), AdaptiveStack, FlowLayout, StickyHeader, SafeAreaWrapper (native `WindowInsets.safeDrawing` handling), LabeledDivider (`DividerLine` with a centered/leading/trailing text label)
- **Transitions:** `NavigationTransitions.slideTransition(_)`, `.crossFadeTransition()`, `.slideVerticalTransition(_)`, `.modalPresentationTransition()`, `.scaleTransition()`, `.fadeThroughTransition()`

### Design tokens

All tokens live under `tokens/` and are consumed as object members — e.g. `Spacing.md`, `Radius.sm`. Color/typography tokens are layered on top of Material 3's own `ColorScheme`/`Typography` as extension properties.

**Colors**

Every color comes from Syzygy's shared token file, generated into the library (`SyzygyColorTokens`); read them from `syzygyTheme().colors`. The extensions in `Colors` (for example `MaterialTheme.colorScheme.success`) return the active theme's values. To regenerate:

```sh
python3 -I <syzygy .github>/engineering/tooling/tokens/generate.py android \
  app/src/main/java/com/syzygyhub/ui/android/theme/SyzygyColorTokens.kt com.syzygyhub.ui.android.theme
```

**Typography (`AppTypography`)**

| Token | Maps to |
|---|---|
| `display` | `displayLarge` |
| `headline` | `headlineSmall` |
| `title` | `titleMedium` |
| `body` | `bodyMedium` |
| `label` | `labelMedium` |
| `caption` | `labelSmall` |
| `largeTitle` | `displayLarge` at 34sp, bold |

```kotlin
Text(text = "Hello", style = MaterialTheme.typography.title)
```

**Spacing (`Spacing`)**

| Token | Value |
|---|---|
| `xxs` | 2.dp |
| `xs` | 4.dp |
| `sm` | 8.dp |
| `md` | 16.dp |
| `lg` | 24.dp |
| `xl` | 32.dp |
| `xxl` | 48.dp |
| `xxxl` | 64.dp |

**Corner Radius (`Radius`)**

| Token | Value |
|---|---|
| `xs` | 2.dp |
| `sm` | 4.dp |
| `md` | 8.dp |
| `lg` | 16.dp |
| `xl` | 24.dp |
| `full` | 9999.dp (pill/capsule shapes) |

**Elevation (`Elevation`)**

| Token | Value |
|---|---|
| `none` | 0.dp |
| `sm` | 1.dp |
| `md` | 4.dp |
| `lg` | 8.dp |

**Opacity (`Opacity`)**

| Token | Value |
|---|---|
| `disabled` | 0.38f |
| `secondary` | 0.60f |
| `overlay` | 0.54f |

**Border Width (`BorderWidth`)**

| Token | Value |
|---|---|
| `thin` | 0.5.dp |
| `regular` | 1.dp |
| `thick` | 2.dp |

**Icon Size (`IconSize`)**

| Token | Value |
|---|---|
| `sm` | 16.dp |
| `md` | 20.dp |
| `lg` | 24.dp |
| `xl` | 32.dp |

**Animation (`Animation`)**

| Duration | Value |
|---|---|
| `fast` | 150ms |
| `normal` | 300ms |
| `slow` | 500ms |

| Easing | Maps to |
|---|---|
| `standard` | `FastOutSlowInEasing` |
| `decelerate` | `LinearOutSlowInEasing` |
| `accelerate` | `FastOutLinearInEasing` |
| `spring()` | `spring()` `AnimationSpec` factory (not an `Easing` — springs are physically modeled) |

## Usage

### Basics

```kotlin
import com.syzygyhub.ui.android.components.buttons.PrimaryButton
import com.syzygyhub.ui.android.components.inputs.TextInput
import com.syzygyhub.ui.android.theme.SyzygyThemeProvider

SyzygyThemeProvider {
    PrimaryButton(text = "Get Started", onClick = { /* handle click */ })
    TextInput(label = "Email", value = email, onValueChange = { email = it })
}
```

### Theming

`SyzygyThemeProvider` supplies a `SyzygyTheme` and maps it onto Material 3's `MaterialTheme`, so Material controls, dialogs and sheets use the same colors.

```kotlin
import com.syzygyhub.ui.android.theme.SyzygyThemeProvider

SyzygyThemeProvider {
    PrimaryButton(text = "Hello", onClick = {})
}
```

By default the theme follows the system light/dark setting and updates live. Components used without a provider do the same.

**Your own brand colors**

Give the provider your own light and dark themes with `lightTheme` and `darkTheme`; it still switches with the system. Change the brand colors with `copy`:

```kotlin
import com.syzygyhub.ui.android.theme.SyzygyColors
import com.syzygyhub.ui.android.theme.SyzygyTheme

val light = SyzygyTheme.default.copy(
    colors = SyzygyColors.default.copy(
        primary = Color(0xFF006B5B),
        onPrimary = Color.White,
        primaryMuted = Color(0xFFD5EFE9),
        link = Color(0xFF006B5B),
        focus = Color(0xFF006B5B),
    ),
)
val dark = SyzygyTheme.dark.copy(
    colors = SyzygyColors.dark.copy(
        primary = Color(0xFF70DBC5),
        onPrimary = Color(0xFF00201A),
        primaryMuted = Color(0xFF12413A),
        link = Color(0xFF70DBC5),
        focus = Color(0xFF70DBC5),
    ),
)

SyzygyThemeProvider(lightTheme = light, darkTheme = dark) {
    PrimaryButton(text = "Hello", onClick = {})
}
```

The library checks contrast for its own colors only; check yours.

**A fixed theme**

Pass `theme` to ignore the system setting. It wins over `lightTheme` and `darkTheme`.

| Name | Description |
|------|-------------|
| `SyzygyTheme.default` | Light |
| `SyzygyTheme.dark` | Dark |
| `SyzygyTheme.highContrast` | High-contrast colors, sharp corners, heavier font weights |

Every component also takes an optional `theme` parameter that overrides the theme for that component only.

Read the active theme with `syzygyTheme()` (or `LocalSyzygyTheme.current`).

**Text**

All built-in English text lives in `SyzygyStrings`. Override what you need; the theme keeps following the system.

```kotlin
SyzygyThemeProvider(strings = SyzygyStrings(retry = "Nochmal", cancel = "Abbrechen")) { App() }
```

### Forms, screens and paging

| Need | Use |
|---|---|
| Form checks | `FormField(label, value, rules, showErrors = submitted) { ... }` with any Foundation `ValidationRule` |
| Loading, empty and error screens | `LoadStateView(state, retry = ::load) { value -> ... }`, `ErrorStateView(error, onRetryClick = ::load)` |
| Paged lists | `PagedList(state, loadNext, retry) { item -> ... }`; join pages with Foundation `appendPage` |
| Offline banner | `NetworkStatusBanner(provider)` with a Foundation `ConnectivityProvider` |

- The load-state view shows loading, empty, error or content; an error over a kept value shows a small notice above it. Retry is offered only for errors Foundation calls retryable.
- The paged list asks for the next page once for each page value it is given, and again for a new one, also after a reload. Join pages with Foundation `appendPage`.
- The form field shows a rule's first message once the value changes, or at once when you set its show-errors flag. An explicit error wins; `""` counts as none.

### Dates

| Need | Use |
|---|---|
| Dates | `SyzygyDateFormatter(locale, zone)`, `FormattedDateText(timestamp)`, `DatePickerField(..., formatter = ...)` |

Relative dates say "now" under one minute ("just now" from `SyzygyStrings`), then count whole minutes, hours and days.

### Logging and tracking

| Need | Use |
|---|---|
| Button tracking | `PrimaryButton(text, onClick, trackingName = "buy", logger = ..., analytics = ...)` |

Nothing is logged or tracked unless you pass a logger or an analytics provider. A button records only when it has a tracking name that is not empty or only white space; its title is never used.

### Images

`LazyImageView(url, logger = ..., analytics = ...)`.

`LazyImageView` loads `http` and `https` addresses that have a host and no leading white space, within 15 seconds and up to 10 MB, following up to 5 redirects. Any 2xx status is success and an HTTP status error is not retried. A logged failure carries the `host` and the `reason`, never the full address.

The reported `reason` is one of `unsupported_address`, `redirect`, `too_large`, `timeout`, `http_status`, `invalid_image` or `network`.

### Inputs

- `CurrencyInput` uses `parseCurrencyInput(typed, locale)`: the decimal separator follows the locale, the other of "." and "," is grouping unless it is a single one followed by one or two digits at the end. Fraction digits are limited to the currency's.
- `PhoneInput` reports `sanitizePhoneNumber(...)`: one leading "+" and up to 15 digits. While not focused it shows the number through `formatPhoneNumber(number, dialCode)`.
- Any Unicode decimal digit counts and is shown as ASCII; superscripts are not digits. `formatPhoneNumber` returns the text unchanged when it starts with "+" or the full-width plus (ignoring white space and "(") and gives an empty string when there are no digits.
- `OTPInput` supports SMS autofill and pasting; see `sanitizeOneTimeCode`.

### Large text

Components follow the user's text size. Where a word would no longer fit in very large text, it shrinks, but never below its normal size, and `SectionHeader` and `PhoneInput` stack their parts. Snapshots at double text size are in `app/src/test/snapshots/large_text_*.png`.

## Platform Notes

The library declares `android.permission.ACCESS_NETWORK_STATE` for `NetworkStatusBanner`. `LazyImageView` needs your app to declare `INTERNET`.

**PagerView — placement note**: PagerView is a presentational paged-content component, not a navigation element. It is listed under **Layout** for that reason — observe its `PagerState.currentPage` from your own navigator if you want navigation semantics.

**NetworkStatusBanner**: reads connectivity itself; pass `isOnline` to drive it from your own network state.

## Contributing

Contributions are welcome. Please follow the [Syzygy engineering standards](https://github.com/Syzygy-Hub/.github/tree/main/engineering/standards) when submitting pull requests.

### Tests

```sh
./gradlew :app:build
./gradlew :app:ktlintCheck
./gradlew :app:test
./gradlew :app:lint
./gradlew :app:connectedDebugAndroidTest
```

Snapshot images are in `app/src/test/snapshots`. After an intended visual change, record them again with `./gradlew :app:testDebugUnitTest -Proborazzi.record` and review the images.

## Releases

1. Set the same version in `syzygy.yml` and `app/build.gradle.kts`, and add a `## [x.y.z]` section to `CHANGELOG.md`.
2. Merge to `main` and wait for CI to pass.
3. Push a tag with the bare version (no `v`), for example `3.5.0`. The release workflow checks CI and the version, then creates the GitHub release. JitPack builds from the tag.

See the [Syzygy Release Standard](https://github.com/Syzygy-Hub/.github/blob/main/engineering/standards/release-standard.md).

### Upgrading to 3.5.0

3.5.0 has breaking changes (colours, system dark mode, removed components). See the migration notes in [CHANGELOG.md](CHANGELOG.md).

## License

MIT, [Ayush Kumar Sethi](https://github.com/aks5686). See [LICENSE](LICENSE).
