# 10 - Sideways Form

A delivery address screen with two boxes. Type the same address in both, turn the phone sideways, and the first box
is empty again while the second one still has the text. Switching dark mode does the same to the first box.

This small app recreates the bug on purpose (the BEFORE box) and shows the fix next to it (the AFTER box). The
address is made up and nothing is sent anywhere.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `remember`, `rememberSaveable`, `StateRestorationTester` (UI test) |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The bug

```kotlin
var before by remember {
    mutableStateOf("")
}
```

Turning the phone is a configuration change. By default Android destroys the Activity and creates a new one, and
Compose builds the screen again. `remember` keeps a value only while the composition is alive, so the new screen starts
from `""`. Dark mode, font size and language changes also recreate the Activity.

## The fix

```kotlin
var after by rememberSaveable {
    mutableStateOf("")
}
```

`rememberSaveable` also writes the value into the saved instance state (a `Bundle`) when the Activity is destroyed,
and reads it back when the new one is created. A `String` can go in a `Bundle` as it is; a custom class needs a
`Saver` or `@Parcelize`. The same saved state also brings the text back after the system ends the app in the
background to free memory.

For data that belongs to the screen's logic rather than to one text box, a `ViewModel` (with `SavedStateHandle`) is
the usual home. A short text box like this one is what `rememberSaveable` is for.

## How to see it

1. Install the debug build and open the app.
2. Type an address in both boxes, then close the keyboard.
3. Turn the phone (or the emulator) to landscape. The BEFORE box is empty, the AFTER box keeps the text.

On an emulator with auto-rotate off:

```
adb shell settings put system user_rotation 1   # landscape
adb shell settings put system user_rotation 0   # back to portrait
adb shell cmd uimode night yes                  # dark mode on: also recreates the Activity
```

## Tested

- `AddressInputTest` (6 JVM unit tests, no UI) checks `cleanAddress`: normal text, empty text, line breaks, the
  80-character limit and a bad limit.
- `RotationRestoreTest` (1 instrumented UI test) types into both boxes, then uses `StateRestorationTester` to save and
  restore the state the way a rotation does. The BEFORE box must be empty and the AFTER box must keep "Flat 4B".
  It passed on an Android 17 (API 37) emulator.
- The video was recorded on the same emulator, not a phone.

## Where to look

- `AddressScreen.kt`: the two boxes; `before` uses `remember`, `after` uses `rememberSaveable`.
- `AddressInput.kt`: `cleanAddress`, used by both boxes so they differ only in how they keep the text.
- `RotationRestoreTest.kt` (androidTest) and `AddressInputTest.kt` (test).

## Build and test

```
./gradlew testDebugUnitTest            # 6 unit tests
./gradlew assembleDebug                # app/build/outputs/apk/debug/app-debug.apk
./gradlew connectedDebugAndroidTest    # 1 UI test, needs an emulator or a device
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Notes

- Same build setup and pins as `05-wish-star` to `09-due-today`.
- The manifest has no `android:configChanges` on purpose. Adding it to stop the recreation hides this bug for rotation
  only; the state is still lost when the system ends the app in the background.

## Documentation

- [Save UI state in Compose](https://developer.android.com/develop/ui/compose/state-saving)
- [Handle configuration changes](https://developer.android.com/guide/topics/resources/runtime-changes)
