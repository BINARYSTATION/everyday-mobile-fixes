# 18 - Saver Banner

An app feels slow, so you look for the bug in the code. Sometimes the phone is just in Battery Saver.

This small app checks the Battery Saver switch and shows a banner while it is on, so a slow run is not blamed on the
code too early. It does not measure frames and it does not make anything faster.

<img src="screenshot.png" width="270" alt="Demo app on the Android emulator with the banner: Battery Saver is on, frame rate may be limited">

Screenshot: Android emulator, Battery Saver switched on.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `PowerManager.isPowerSaveMode`, `ACTION_POWER_SAVE_MODE_CHANGED` (both API 21) |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The problem

On my OnePlus Nord 2, the same build of a small game I was testing ran at 30 frames a second with Battery Saver on
and at 59 with it off. I looked in the code first.

Those two numbers come from that phone and that game, not from this demo app and not from the emulator. Battery Saver
is one possible cause of a slow app, not always the cause. Android leaves the exact limits to the phone maker, so
another phone can behave differently.

## The fix

Read the switch once, then listen for changes:

```kotlin
var saverOn by remember(power) { mutableStateOf(power.isPowerSaveMode) }

DisposableEffect(context, power) {
    val receiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            saverOn = power.isPowerSaveMode
        }
    }
    // register for PowerManager.ACTION_POWER_SAVE_MODE_CHANGED
    onDispose { context.unregisterReceiver(receiver) }
}
```

- Android sends this broadcast only to receivers registered in code. A receiver in the manifest never gets it.
- The value is read once more right after registering, in case the switch moved in between.
- "Got it" hides the banner until Battery Saver goes off and on again.
- The banner tells the user; it does not try to get around Battery Saver. The user turned it on for a reason.

## How to see it

1. Install the debug build and open the app.
2. Turn Battery Saver on in the quick settings. The banner appears, with no restart. Turn it off and it goes away.

With adb, on an emulator (Battery Saver cannot be on while the phone is charging):

```
adb shell cmd battery unplug
adb shell cmd power set-mode 1     # on
adb shell cmd power set-mode 0     # off
adb shell cmd battery reset        # when you are done
```

## Tested

- `BannerStateTest`: 6 unit tests for when the banner shows, hides and comes back.
- `BatterySaverSwitchTest`: 2 tests on an Android emulator (API 37) that flip the real Battery Saver switch while the
  app is open.

## Where to look

- `PowerSaveMode.kt`: reads the switch and listens for changes.
- `BannerState.kt`: the banner logic, plain Kotlin.
- `SlowAppScreen.kt`: the screen.

## Build and test

```
./gradlew testDebugUnitTest          # 6 unit tests
./gradlew connectedDebugAndroidTest  # 2 tests, use an emulator: they switch Battery Saver on and off
./gradlew assembleDebug              # app/build/outputs/apk/debug/app-debug.apk
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Documentation

- [Battery Saver improvements (Android 9): what it changes, and who decides](https://developer.android.com/about/versions/pie/power)
- [Frame rate: the display refresh rate can be restricted in battery saver mode](https://developer.android.com/media/optimize/performance/frame-rate)
- [PowerManager reference](https://developer.android.com/reference/android/os/PowerManager)
