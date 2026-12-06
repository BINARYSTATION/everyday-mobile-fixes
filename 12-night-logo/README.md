# 12 - Night Logo

A bakery header card, shown twice. In light mode both logos look fine. Switch the phone to dark mode and the top
logo disappears, while the store name next to it stays readable.

This small app recreates the bug on purpose (the BEFORE card) and shows the fix next to it (the AFTER card). Each
card prints the logo's contrast against the card and a PASS or FAIL. The store and its logo are made up.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `Image`, `painterResource`, `ColorFilter.tint`, `MaterialTheme.colorScheme`, `isSystemInDarkTheme` |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The bug

The logo is a vector drawable with its fill color written into the file (`#FF1C1B1F`, near-black). Text follows the
theme, but this image does not:

```kotlin
// BEFORE: the logo is always #1C1B1F
Image(painterResource(R.drawable.logo), null, modifier)
```

In light mode it sits on a white card (17.1 : 1). In dark mode it sits on a `#1D1B20` card: 1.0 : 1, so it is gone.

## The fix

```kotlin
// AFTER: the theme picks the logo color
Image(
    painterResource(R.drawable.logo), null, modifier,
    colorFilter = ColorFilter.tint(
        MaterialTheme.colorScheme.onSurface
    ),
)
```

The logo now uses the same color as the store name: 17.1 : 1 in light mode, 13.9 : 1 in dark mode.

- A tint works for a one-color logo. A logo with several brand colors needs its own dark version instead, for
  example `res/drawable-night/logo.xml`, which Android picks in dark mode.
- The image has no content description because the store name next to it already says what it is.

## How to see it

1. Install the debug build and open the app.
2. Switch the phone (or emulator) to dark mode: Settings > Display > Dark theme, or
   `adb shell cmd uimode night yes`.
3. The BEFORE card shows `Logo contrast 1.0 : 1  FAIL`, the AFTER card `13.9 : 1  PASS`.

## Tested

- `LogoContrastTest` (7 JVM unit tests): the contrast formula (black on white = 21 : 1, same color = 1 : 1, order
  does not matter); the exported logo passes in light mode and drops under 1.1 : 1 in dark mode; the tinted logo
  reaches at least 3 : 1 in both themes and uses the same color as the store name.
- 3 : 1 is this demo's own bar, borrowed from the WCAG level for UI graphics (WCAG does not require it for logos).
- The screenshots in the post were taken on an Android 17 (API 37) emulator, not a phone.

## Where to look

- `StoreLogo.kt`: the BEFORE and AFTER logo; `res/drawable/logo.xml`: the logo with its baked-in color.
- `Palette.kt`: both color sets as plain numbers; `Contrast.kt` and `LogoColors.kt`: the contrast check.
- `NightLogoScreen.kt`: the two cards; `LogoContrastTest.kt` (test).

## Build and test

```
./gradlew testDebugUnitTest    # 7 unit tests
./gradlew assembleDebug        # app/build/outputs/apk/debug/app-debug.apk
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Documentation

- [Customize an image: tint (Compose)](https://developer.android.com/develop/ui/compose/graphics/images/customize#tint-image)
- [Dark theme](https://developer.android.com/develop/ui/views/theming/darktheme)
