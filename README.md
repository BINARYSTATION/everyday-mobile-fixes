# Everyday Mobile Fixes

Small Android and iOS apps. Each one shows a single problem that real users run into in everyday apps, and the fix.

Every folder is one small app with:
- the problem, and how to see it on a device or emulator
- the cause, in one or two lines
- the fix, with the few lines of code that matter
- a link to the official documentation

Some folders show a brand-new API in a small demo instead of a fix; the table says so.

## Fixes

| # | Problem | Platform | Folder |
|---|---------|----------|--------|
| 01 | Deleting a list row moves its note to the next row | Android (Jetpack Compose) | [01-grocery-notes](01-grocery-notes) |
| 02 | A thumbnail grid decodes full-size photos: 48 MB per tile, 576 MB for 12 | Android (Jetpack Compose) | [02-gallery-grid](02-gallery-grid) |
| 03 | One SwiftUI modifier hides the Send button behind the keyboard | iOS (SwiftUI) | [03-reply-bar](03-reply-bar) |
| 04 | A fast double tap on a list row opens the same detail screen twice | Android (Jetpack Compose, Navigation 3) | [04-notice-board](04-notice-board) |
| 05 | New API demo: a circle morphs into a star while the sky blurs (PolygonShape, progressive blur) | Android (Jetpack Compose 1.13) | [05-wish-star](05-wish-star) |
| 06 | Spot the bug: an autosave runs every 5 s but always saves the first, empty text (LaunchedEffect, rememberUpdatedState) | Android (Jetpack Compose) | [06-draft-saver](06-draft-saver) |
| 07 | Spot the bug: three taps on "Add item" fill the list but the screen stays empty (remember, mutableListOf, mutableStateListOf) | Android (Jetpack Compose) | [07-packing-list](07-packing-list) |
| 08 | Test sheet: 12 inputs for one Quantity field; `text.toInt()` gets 2 right (7 crashes, 3 wrongly accepted), a safe parser gets 12 (KeyboardOptions, sealed result) | Android (Jetpack Compose) | [08-quantity-field](08-quantity-field) |
| 09 | At 1 AM in India a bill due today says "Due tomorrow": days counted as millis / 86,400,000 are UTC days (Clock, LocalDate.now, ChronoUnit) | Android (Jetpack Compose) | [09-due-today](09-due-today) |
| 10 | Turn the phone sideways and a typed address is gone: `remember` keeps it in memory only, `rememberSaveable` brings it back (StateRestorationTester UI test) | Android (Jetpack Compose) | [10-sideways-form](10-sideways-form) |
| 11 | Type "pizza" and the search box sends 5 searches (p, pi, piz, pizz, pizza); waiting for a 300 ms pause sends 1 (Flow debounce, distinctUntilChanged, mapLatest, UI test) | Android (Jetpack Compose) | [11-search-box](11-search-box) |
| 12 | In dark mode a logo with a baked-in near-black color vanishes (1.0 : 1) while the text next to it stays readable; a theme tint brings it back (13.9 : 1) (ColorFilter.tint, colorScheme.onSurface, contrast unit tests) | Android (Jetpack Compose) | [12-night-logo](12-night-logo) |
| 13 | One item in the cart and the screen says "1 items in your cart": the word was glued on in code; a plurals resource says "1 item", and 0 gets "Your cart is empty" (pluralStringResource, unit tests, instrumented test) | Android (Jetpack Compose) | [13-cart-count](13-cart-count) |
| 14 | My coffee bill said "$5.300000000000001": prices summed as Double and glued to "$"; BigDecimal from the price text + NumberFormat.getCurrencyInstance shows "$5.30" (unit tests, UI test) | Android (Jetpack Compose) | [14-bill-total](14-bill-total) |
| 15 | A 12-day plan sorted by title reads Day 1, Day 10, Day 11, Day 12, Day 2 ...: strings compare one character at a time; a collator with numeric collation gives Day 1 to Day 12 (RuleBasedCollator, unit tests, emulator tests) | Android (Jetpack Compose) | [15-day-order](15-day-order) |
| 16 | Log in, press Back, and the login screen is there again: `navigate(Home)` leaves Login on the back stack; popping it on the way makes Back leave the app (Navigation Compose popUpTo, inclusive, UI tests) | Android (Jetpack Compose) | [16-pass-gate](16-pass-gate) |
| 17 | Tap Pay twice, get two orders: a disabled button alone still lets the second tap in while the app is busy; a check where the order starts, set before `launch`, gives one order (ViewModel, StateFlow, unit tests, emulator tests with real touch events) | Android (Jetpack Compose) | [17-double-order](17-double-order) |
| 18 | The app feels slow and the code is fine: the phone is in Battery Saver; the app checks the switch, listens for changes and shows a banner (PowerManager.isPowerSaveMode, ACTION_POWER_SAVE_MODE_CHANGED, unit tests, emulator tests that flip the switch) | Android (Jetpack Compose) | [18-saver-banner](18-saver-banner) |

## Stack

- Android: Kotlin, Jetpack Compose
- iOS: Swift, SwiftUI

## Author

Manish Mewada, Android Developer, Pune, India
