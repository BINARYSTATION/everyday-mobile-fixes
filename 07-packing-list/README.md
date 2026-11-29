# 07 - Packing List

A packing list for a weekend trip. Tap "Add item" three times: the list holds three items, the screen shows none.

This small app recreates the bug on purpose and shows the fix next to it. A switch at the top flips between the two. A
counter next to the button shows how many taps ran, and it does update, which is the clue. The items are made up.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `remember`, `mutableStateListOf`, `mutableStateOf` (compose-runtime) |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## Spot the bug

```kotlin
@Composable
fun PackingList() {
    val items = remember {
        mutableListOf<String>()
    }
    Column {
        Button(onClick = {
            items.add("Passport")
        }) {
            Text("Add item")
        }
        items.forEach { Text(it) }
    }
}
```

The snippet always adds "Passport" to stay short; the app adds the next suggestion from a fixed list (Passport, Charger,
Sunscreen, ...). Answer below.

## The cause

`remember` keeps the list alive between recompositions, but it does not make it observable. `mutableListOf()` is a plain
`ArrayList`. `add` changes it in place and writes no Compose state, so nothing tells Compose to redraw, and the rows stay
as they were at the first composition: none.

```
tap -> items.add("Passport")   the list holds 1 item
                               State writes: 0  ->  no recomposition  ->  screen still shows 0 rows
```

The documentation's caution describes exactly this: "Mutable objects that are not observable, such as `ArrayList<T>` or
a mutable data class, are not observable by Compose and don't trigger a recomposition when they change."

## The fix

Use a list Compose can observe. `mutableStateListOf` is a `MutableList` that records every change as a state write, so
the composables that read it are recomposed:

```kotlin
val items = remember {
    mutableStateListOf<String>()
}
```

Everything else stays the same, including the `add` call. The reference describes it as "An implementation of
`MutableList` that can be observed and snapshot."

## The twist: five ways to add an item

The docs' own advice is a different shape: "an observable data holder such as `State<List<T>>` and the immutable
`listOf()`". A new list is a new value, so `items = items + item` also works. Wrapping the plain list in `mutableStateOf`
does not, and neither does assigning the same list back: the state compares the old and new value, and the same list
equals itself, so nothing changed.

| Way (3 taps) | Rows on screen |
|---|---|
| `remember { mutableListOf() }` + `items.add(x)` (the bug) | 0 |
| `mutableStateOf(mutableListOf())` + `items.add(x)` | 0 |
| `mutableStateOf(mutableListOf())` + `items.add(x); items = items` | 0 |
| `mutableStateOf(listOf())` + `items = items + x` | 3 |
| `mutableStateListOf()` + `items.add(x)` (the fix) | 3 |

The bug also hides. The "Trip name" field is read by the same composable as the list, so typing a name recomposes the
list and the missing rows suddenly appear. On a real screen, any other state change on the same screen does the same, which
makes the bug look random.

## How to see it

1. Install the debug build and open the app. The switch is off (BEFORE, plain list).
2. Tap "Add item" three times. `Taps:` goes to 3 and the screen still says "Nothing packed yet".
3. Type something in "Trip name": the three rows appear.
4. Flip the switch to AFTER (this starts a fresh screen) and tap again: every tap adds a row at once.

To start straight in AFTER from a script:

```
adb shell am start -n io.github.binarystation.packinglist/.MainActivity --ez fixed true
```

## Measured

| | BEFORE (`mutableListOf`) | AFTER (`mutableStateListOf`) |
|---|---|---|
| UI test: tap 3 times, rows on screen | 0 (the list holds `[Passport, Charger, Sunscreen]`) | 3 |
| Emulator: tap 3 times, 5 cold starts each | 5 of 5: 0 rows, `Taps: 3` | 5 of 5: 3 rows, `Taps: 3` |
| Emulator: then type a trip name | 5 of 5: 3 rows appear | 3 rows |
| Unit test: state objects changed by one `add` | 0 | 1 |

Unit test, one update: `items = items + x` on a `mutableStateOf(listOf())` changes 1 state object; assigning the same
list back changes 0.

- The UI tests run on an Android 17 (API 37) arm64 emulator. They read the real list through a callback and count the
  tagged rows on screen.
- The unit tests run on the JVM with no UI: they take a snapshot, run one change, and count the state objects the apply
  observer reports. Zero changed states means Compose has nothing to recompose.
- `scripts/measure-packing.sh` is the wall-clock check: it taps with `adb shell input tap` 0.7 s apart and reads the
  screen with `uiautomator dump`, one line per run.
- All numbers come from an emulator, not a phone.

## Where to look

- `PackingLists.kt`: `PackingListBuggy` and `PackingListFixed`, the two versions of the list.
- `PackingScreen.kt`: the screen, the BEFORE / AFTER switch, the "Add item" button with its tap counter, the rows.
- `Suggestions.kt`: what each tap packs next, as plain Kotlin.
- `StateObservationTest.kt` (unit): which updates change state and which do not.
- `PackingListTest.kt` (androidTest): the real screen BEFORE and AFTER, the trip-name effect and the five ways table.

## Build and test

```
./gradlew testDebugUnitTest            # 9 unit tests
./gradlew assembleDebug                # app/build/outputs/apk/debug/app-debug.apk
./gradlew connectedDebugAndroidTest    # 4 tests on a device or emulator
```

- `StateObservationTest` (6): a remembered plain list, a plain list in state, assigning the same list back, assigning a
  copy, `mutableStateListOf` once, `mutableStateListOf` three times.
- `SuggestionsTest` (3): the first three taps, wrap-around, no duplicates or blanks.
- `PackingListTest` (4): BEFORE holds three items and shows none; typing a trip name makes them appear; AFTER shows all
  three; the five ways side by side.

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Notes

- Same build setup and pins as `05-wish-star` and `06-draft-saver`. The app only uses stable runtime APIs, so it does not
  need Compose 1.13; the pins are shared so the repo builds one way.
- The list lives in `remember`, so rotating the device resets the screen. A real app would keep it in a `ViewModel` or
  `rememberSaveable`; this demo keeps it small.
- The tap counter reads its state inside its own composable on purpose, so a tap repaints the counter and never the list.
  That is what makes the clue visible.
- `mutableStateListOf` observes changes to the list itself (add, remove, replace). It does not observe changes inside
  an element, such as a field of a mutable data class; this demo does not test that.
- The UI test pins `espresso-core:3.8.0-alpha04`, as in 04, 05 and 06: the default Espresso crashes on an API 37 emulator.

## Documentation

- [State and Jetpack Compose: State in composables (the caution about `ArrayList` and `mutableListOf`)](https://developer.android.com/develop/ui/compose/state#state-in-composables)
- [SnapshotStateList (API reference)](https://developer.android.com/reference/kotlin/androidx/compose/runtime/snapshots/SnapshotStateList)
