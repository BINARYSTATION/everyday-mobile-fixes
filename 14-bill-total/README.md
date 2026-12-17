# 14 - Bill Total

A small cafe order screen: Coffee $3.10, Muffin $2.20, Cookie $0.10. Order one coffee and one muffin and the total says
"$5.300000000000001".

This small app recreates the bug on purpose (the BEFORE card) and shows the fix right under it (the AFTER card). The
menu and prices are made up.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `java.math.BigDecimal`, `String.toBigDecimal()`, `NumberFormat.getCurrencyInstance`, `rememberSaveable` |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The bug

The prices become `Double` and the sum is glued to "$" in code:

```kotlin
// BEFORE: 3.10 + 2.20 shows "$5.300000000000001"
val total = lines.sumOf { it.item.price.toDouble() * it.quantity }
Text("\$$total")
```

A `Double` is stored in binary, and 3.10 or 2.20 have no exact binary form (like 1/3 has no exact decimal form). The
tiny errors add up, and `toString()` prints them: `$5.300000000000001`. Three cookies at $0.10 give
`$0.30000000000000004`, and one coffee gives `$3.1`, because a `Double` knows nothing about cents.

## The fix

Do the money math in `BigDecimal`, built from the price text, and let `NumberFormat` write the amount:

```kotlin
// AFTER: exact sum, then "$5.30"
val total = lines.fold(BigDecimal.ZERO) { sum, line ->
    sum + line.item.price.toBigDecimal() * line.quantity.toBigDecimal()
}
Text(NumberFormat.getCurrencyInstance(Locale.US).format(total))
```

- Build a `BigDecimal` from text (`"3.10".toBigDecimal()` or `BigDecimal("3.10")`). `BigDecimal(3.1)` copies the
  Double's error: it is 3.100000000000000088817841970012523233890533447265625.
- `NumberFormat.getCurrencyInstance` adds the currency sign, the thousands separator and always two decimals
  (`$1,234.50`). Pass the user's locale in a real app; this demo uses `Locale.US` so the tests are stable.
- Compare money with `compareTo`, not `equals`: `BigDecimal("5.3") == BigDecimal("5.30")` is false because the scale differs.
- Another common way is to store whole cents in a `Long` (310 instead of 3.10).

## How to see it

1. Install the debug build and open the app. It starts with one coffee and one muffin.
2. The BEFORE card says "$5.300000000000001", the AFTER card "$5.30".
3. Set Coffee and Muffin to 0 and tap plus on Cookie three times: BEFORE says "$0.30000000000000004", AFTER "$0.30".

To open it with a given order (coffee, muffin, cookie):
`adb shell am start -n io.github.binarystation.billtotal/.MainActivity --es order 0,0,3`.

## Tested

- `BillTest` (10 JVM unit tests): the BEFORE text really says "$5.300000000000001", "$0.30000000000000004" and "$3.1";
  the AFTER total is exactly 5.30 and prints "$5.30", "$0.30", "$3.10", "$0.00", "$1,234.50" and "$540.00" for 300
  items; `BigDecimal(3.1)` keeps the Double error; the stepper never goes below 0; the start-order parser rejects bad input.
- `BillTotalScreenTest` (2 Compose UI tests, run on a device or emulator): the real screen shows both totals, and three
  taps on Cookie's plus give "$0.30000000000000004" before and "$0.30" after.

## Where to look

- `Bill.kt`: the BEFORE total, the AFTER total with `BigDecimal`, `formatMoney` and the stepper, in plain Kotlin.
- `BillTotalScreen.kt`: the menu rows and the two total cards.

## Build and test

```
./gradlew testDebugUnitTest          # 10 unit tests
./gradlew connectedDebugAndroidTest  # 2 UI tests, needs a running emulator or phone
./gradlew assembleDebug              # app/build/outputs/apk/debug/app-debug.apk
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Documentation

- [BigDecimal (Android reference)](https://developer.android.com/reference/java/math/BigDecimal)
- [NumberFormat.getCurrencyInstance (Android reference)](https://developer.android.com/reference/java/text/NumberFormat#getCurrencyInstance(java.util.Locale))
