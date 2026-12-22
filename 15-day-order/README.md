# 15 - Day Order

A made-up walking plan with 12 entries: Day 1, Day 2, ... Day 12. Sort the titles with a plain string sort and the list
reads Day 1, Day 10, Day 11, Day 12, Day 2, Day 3 ... Day 9.

This small app recreates the bug on purpose (the BEFORE card) and shows the fix right next to it (the AFTER card). The
plan is made up, and a stepper at the top changes its length (1 to 15 days).

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `android.icu.text.Collator`, `android.icu.text.RuleBasedCollator.numericCollation` (API 24+), `sortedWith` |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The bug

The titles are sorted as plain strings:

```kotlin
// BEFORE: Day 10 lands before Day 2
val before = titles.sorted()
```

Strings compare one character at a time. In "Day 10" and "Day 2" the first different character is `1` against `2`.
`1` is smaller, so "Day 10" comes first, and the comparison never reads the rest of the number. Up to "Day 9" every
number has one digit, so the bug only shows when the plan reaches 10 days. In the 12-day plan, 11 of the 12 entries
end up in the wrong place.

## The fix

Sort with a collator that has numeric collation turned on, so a run of digits is read as one number:

```kotlin
// AFTER: Day 1, Day 2, ... Day 10, Day 11, Day 12
val collator = Collator.getInstance(Locale.US) as RuleBasedCollator
collator.numericCollation = true
val after = titles.sortedWith { a, b -> collator.compare(a, b) }
```

- `android.icu.text.RuleBasedCollator` is part of Android since API 24, so there is no library to add (minSdk here is 26).
- In Kotlin, `numericCollation = true` calls `setNumericCollation(true)`.
- `Collator.getInstance(locale)` also follows the language's sort rules for letters, so the same collator is the right
  tool for names. Pass the user's locale in a real app; this demo uses `Locale.US` so the tests are stable.
- The titles are plain strings here. If the day number is its own `Int` field, `sortedBy { it.day }` is simpler.

## How to see it

1. Install the debug build and open the app. It starts with 12 days.
2. The BEFORE card lists Day 1, Day 10, Day 11, Day 12, Day 2 ... and marks every misplaced entry in red. The AFTER card lists Day 1 to Day 12 in order.
3. Tap minus down to 9 days: both cards match. Tap plus once: Day 10 jumps to second place in BEFORE only.

To open it with a given plan length:
`adb shell am start -n io.github.binarystation.dayorder/.MainActivity --es days 9`.

## Tested

- `DayPlanTest` (9 JVM unit tests): the BEFORE order for 12 days is exactly Day 1, Day 10, Day 11, Day 12, Day 2 ... Day 9;
  10 days already put Day 10 in second place; 9 days sort correctly; the BEFORE result does not depend on the input order;
  11 of 12 entries are misplaced; the stepper stays between 1 and 15; the start-length parser rejects bad input.
- `NaturalOrderTest` (6 emulator tests, because `android.icu` is part of Android and not of the local JVM): the AFTER order
  for 12 days is Day 1 to Day 12, also from a reversed input; 30 days have no misplaced entry; `Locale.US`,
  `Locale.GERMANY` and `Locale.FRANCE` give the same order; "Day 2" sorts before "Day 10".
- `DayOrderScreenTest` (2 Compose UI tests, run on an emulator): the real screen shows Day 10 in second place on the BEFORE
  card and Day 2 in second place on the AFTER card; going from 9 to 10 days changes only the BEFORE card.

## Where to look

- `DayPlan.kt`: the titles, the BEFORE sort, the misplaced count and the stepper, in plain Kotlin.
- `NaturalOrder.kt`: the AFTER collator and sort.
- `DayOrderScreen.kt`: the stepper and the two list cards.

## Build and test

```
./gradlew testDebugUnitTest          # 9 unit tests
./gradlew connectedDebugAndroidTest  # 8 emulator tests, needs a running emulator or phone
./gradlew assembleDebug              # app/build/outputs/apk/debug/app-debug.apk
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Documentation

- [RuleBasedCollator (Android reference)](https://developer.android.com/reference/android/icu/text/RuleBasedCollator)
- [Collator.getInstance (Android reference)](https://developer.android.com/reference/android/icu/text/Collator#getInstance(java.util.Locale))
