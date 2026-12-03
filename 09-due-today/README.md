# 09 - Due Today

A bills screen with a "Due today / Due tomorrow" chip on each bill. At 1:00 AM in India, the version that counts days
as `millis / 86,400,000` says the electricity bill due today is "Due tomorrow", and the water bill due yesterday is
"Due today". The phone was in Pune; the date math was on UTC, which in December is London time.

This small app recreates that version on purpose and shows the fix next to it. A switch flips between the two, and a
row of chips sets a demo clock around midnight on 4 Dec 2026. The bills and amounts are made up.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `java.time.Clock`, `LocalDate.now(Clock)`, `ChronoUnit.DAYS.between`, `LocalDate.toEpochDay` |
| Min / target / compile SDK | 26 / 37 / 37.1 (`java.time` is built in from API 26) |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The bug

```kotlin
fun daysLeftUtc(due: LocalDate): Long {
    val today = clock.millis() / DAY_MS   // DAY_MS = 86_400_000L
    return due.toEpochDay() - today
}
```

`clock.millis()` counts milliseconds since 1 Jan 1970 **in UTC**. Dividing by the length of a day gives the number of
whole UTC days, and `toEpochDay()` counts days from the same date, so the subtraction looks right. But the user does
not live on UTC. India is UTC+5:30, so from 12:00 AM to 5:29 AM local time the UTC date is still yesterday:

| Demo clock (IST) | UTC at that moment | `daysLeftUtc` for a bill due 4 Dec | Rule says |
|---|---|---|---|
| Thu 3 Dec, 11:59 PM | 3 Dec, 6:29 PM | 1 (Due tomorrow) | 1 (right) |
| Fri 4 Dec, 12:00 AM | 3 Dec, 6:30 PM | 1 (Due tomorrow) | 0 (Due today) |
| Fri 4 Dec, 1:00 AM | 3 Dec, 7:30 PM | 1 (Due tomorrow) | 0 (Due today) |
| Fri 4 Dec, 5:29 AM | 3 Dec, 11:59 PM | 1 (Due tomorrow) | 0 (Due today) |
| Fri 4 Dec, 5:30 AM | 4 Dec, 12:00 AM | 0 (Due today) | 0 (right) |

West of UTC it goes the other way: in New York (UTC-5 in December) the UTC version already says "Due today" from
7:00 PM the evening before.

## The fix

```kotlin
fun daysLeft(due: LocalDate): Long {
    val today = LocalDate.now(clock)
    return ChronoUnit.DAYS.between(today, due)
}
```

`LocalDate.now(clock)` reads today's date in the clock's time zone. In the app the clock is
`Clock.fixed(demoTime, ZoneId.systemDefault())`, so "today" is the date on the phone's own calendar. Then
`ChronoUnit.DAYS.between` counts calendar days. Taking a `Clock` instead of calling `System.currentTimeMillis()` is
also what makes the code testable: a test can pin any moment in any zone.

## How to see it

1. Install the debug build and open the app. The switch is off (BEFORE, UTC days) and the demo clock is 1:00 AM.
2. Electricity (due Fri 4 Dec) says "Due tomorrow", Water (due Thu 3 Dec) says "Due today".
3. Turn the switch on (AFTER): "Due today" and "Overdue by 1 day". Tap the 5:30 AM chip: both versions agree again.

The AFTER mode uses the phone's time zone; the screenshots come from an emulator set to Asia/Kolkata. To start in a
given mode and time from a script:

```
adb shell am start -n io.github.binarystation.duetoday/.MainActivity --ez fixed true --es time 01:00
```

Times: `23:59` (3 Dec), `00:00`, `01:00`, `05:29`, `05:30`.

## Measured

| | BEFORE (`millis / 86,400,000`) | AFTER (`LocalDate.now(clock)`) |
|---|---|---|
| Minutes of the due day (IST) with the wrong day count, of 1,440 | 330 (12:00 AM to 5:29 AM) | 0 |

- `DueCounterTest` (7 JVM unit tests, no UI) checks every minute of 4 Dec 2026 in Asia/Kolkata, the 5:29 / 5:30
  boundary, an overdue bill, New York in the evening, and that both versions agree when the zone is UTC.
- The screenshots come from an Android 17 (API 37) emulator, not a phone. There are no UI tests in this folder.

## Where to look

- `DueCounter.kt`: `daysLeftUtc` (the version recreated on purpose), `daysLeft` (the fix) and `dueStatus` (days left to
  a chip).
- `DueScreen.kt`: the bills, the demo clock chips and the BEFORE / AFTER switch.
- `DueCounterTest.kt` (unit): the tests above.

## Build and test

```
./gradlew testDebugUnitTest            # 7 unit tests
./gradlew assembleDebug                # app/build/outputs/apk/debug/app-debug.apk
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Notes

- Same build setup and pins as `05-wish-star` to `08-quantity-field`. The app only uses stable APIs.
- The due dates are `LocalDate` values (a date with no time and no zone), which is what a due date is. If a server sends
  a due moment as a timestamp instead, convert it with the user's zone once, at the edge, and keep `LocalDate` inside.
- `ZoneId.systemDefault()` is read once per screen in the demo. A real app that stays open past midnight or across a
  time zone change should read the date again (for example when the screen resumes).

## Documentation

- [LocalDate.now(Clock): obtains the current date from the specified clock](https://developer.android.com/reference/java/time/LocalDate#now(java.time.Clock))
- [ChronoUnit](https://developer.android.com/reference/java/time/temporal/ChronoUnit)
