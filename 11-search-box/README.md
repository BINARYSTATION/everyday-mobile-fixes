# 11 - Search Box

A "find a dish" screen with two search boxes. Type "pizza" in both: the first box sends 5 searches (p, pi, piz,
pizz, pizza), the second sends 1. Both show the same results.

This small app recreates the bug on purpose (the BEFORE box) and shows the fix next to it (the AFTER box). The
"server" is a fake inside the app that counts every request; the menu is made up and nothing is sent anywhere.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `MutableStateFlow`, `debounce`, `distinctUntilChanged`, `mapLatest`, `kotlinx-coroutines-test` (virtual time) |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The bug

```kotlin
// Called on every key press
fun onType(text: String) {
    scope.launch {
        _results.value = search(text)
    }
}
```

Every key press starts a new request. Four of the five are for words nobody wanted, each one costs a network call,
and with a real server a slow answer for "pi" can arrive after the answer for "pizza" and show the wrong list.

## The fix

```kotlin
init {
    query
        .map { it.trim() }
        .debounce(PAUSE_MS) // 300 ms
        .distinctUntilChanged()
        .mapLatest { search(it) }
        .onEach { _results.value = it }
        .launchIn(scope)
}
fun onType(text: String) {
    query.value = text
}
```

- `debounce` lets a value through only after no new value came for 300 ms, so the search runs when typing stops.
- `distinctUntilChanged` skips a search for the same text again (type, backspace, same letter again).
- `mapLatest` cancels a search that is still running when a newer word arrives, so an old answer never wins.

300 ms is a common choice, not a rule; pick what feels right for your users and your server.

## How to see it

1. Install the debug build and open the app.
2. Type "pizza" in the BEFORE box, then in the AFTER box.
3. The counters show `Searches sent: 5` and `Searches sent: 1`.

## Tested

- `SearchBoxTest` (6 JVM unit tests) types with virtual time (100 ms between key presses): every-key mode sends
  p, pi, piz, pizz, pizza; pause mode sends only "pizza"; a real pause mid-word sends 2; the same text again sends
  nothing new; spaces only never reach the server; `findDishes` ignores case and spaces.
- `TypingSearchTest` (1 instrumented UI test) types "pizza" into both boxes on the test clock and checks the counters
  show 5 and 1. It passed on an Android 17 (API 37) emulator.
- The screenshot in the post was taken on the same emulator, not a phone.

## Where to look

- `SearchBox.kt`: both modes; `FakeSearchServer.kt`: the counting fake server and the made-up menu.
- `SearchScreen.kt`: the two cards; each has its own server, so each counter is its own.
- `SearchBoxTest.kt` (test) and `TypingSearchTest.kt` (androidTest).

## Build and test

```
./gradlew testDebugUnitTest            # 6 unit tests
./gradlew assembleDebug                # app/build/outputs/apk/debug/app-debug.apk
./gradlew connectedDebugAndroidTest    # 1 UI test, needs an emulator or a device
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Documentation

- [Kotlin flows on Android](https://developer.android.com/kotlin/flow)
- [debounce (kotlinx.coroutines)](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.flow/debounce.html)
- [Test Kotlin coroutines on Android](https://developer.android.com/kotlin/coroutines/test)
