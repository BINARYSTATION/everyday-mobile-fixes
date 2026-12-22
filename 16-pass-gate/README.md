# 16 - Pass Gate

A made-up gym pass with two screens: Login and Home. Log in, press Back, and the app shows the login screen again.

This small app recreates the bug on purpose (the BEFORE switch) and shows the fix right next to it (the AFTER switch).
The gym, the member and the pass number are made up. There is no real account and no password.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | Navigation Compose 2.10.2 with type-safe routes, `popUpTo`, `inclusive` |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The bug

The "Log in" button navigates to Home:

```kotlin
// BEFORE: Login stays on the back stack, under Home
navController.navigate(Home)
```

`navigate()` pushes Home on top of the back stack. Login is still underneath, so Back pops Home and Login comes back.

## The fix

Pop Login as part of the same call:

```kotlin
// AFTER: Login is popped on the way to Home
navController.navigate(Home) {
    popUpTo<Login> { inclusive = true }
}
```

- `popUpTo<Login>` removes the destinations above Login before going to Home.
- `inclusive = true` removes Login too. Home is then the only destination, so Back leaves the app.
- Logout is the mirror case: when you navigate to Login, pop Home the same way, so Back cannot return to it.
- Navigation Compose is in maintenance mode (critical fixes only). This fix is for apps that use it;
  [04-notice-board](../04-notice-board) uses Navigation 3.

## How to see it

1. Install the debug build and open the app. The switch starts on BEFORE.
2. Tap "Log in", then press Back. The login screen is shown again.
3. Open the app again, choose AFTER, tap "Log in", then press Back. The app is left and the home screen shows.

To open it directly in the fixed mode:
`adb shell am start -n io.github.binarystation.passgate/.MainActivity --es mode after`.

## Tested

4 Compose UI tests, all passing on an Android emulator (API 37):

- `BackFromHomeTest` (2 tests, the real Activity and the system Back key): in BEFORE mode the login screen is shown
  again; in AFTER mode the Activity is no longer in the resumed state.
- `BackStackTest` (2 tests): after "Log in", BEFORE still has Login under Home; AFTER has nothing under Home.

There are no plain unit tests: the app has no logic of its own to test outside the screens and navigation.

## Where to look

- `OpenHome.kt`: the BEFORE and AFTER navigation calls.
- `PassGateApp.kt`: the `NavHost` with the two destinations.
- `LoginScreen.kt` and `HomeScreen.kt`: the two screens.

## Build and test

```
./gradlew connectedDebugAndroidTest  # 4 emulator tests, needs a running emulator or phone
./gradlew assembleDebug              # app/build/outputs/apk/debug/app-debug.apk
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Documentation

- [Navigation and the back stack (Android guide)](https://developer.android.com/guide/navigation/backstack)
- [Navigation release notes](https://developer.android.com/jetpack/androidx/releases/navigation)
