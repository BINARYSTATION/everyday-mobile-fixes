# 08 - Quantity Field

A "Quantity" field for a tea box order. It worked when I typed 3. Then I tried the 11 other inputs a tester would, and
the version that reads the text with `text.toInt()` handled 2 of the 12.

This small app recreates that version on purpose and shows the fix next to it. A switch at the top flips between the
two, and a row of chips types the awkward inputs into the field for you. The order and the tea are made up.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `OutlinedTextField`, `KeyboardOptions`, `String.toInt`, `BigInteger` |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The rule and the 12 inputs

The rule: a whole number from 1 to 99. Nothing may crash.

```kotlin
@Composable
fun QuantityField() {
    var text by remember { mutableStateOf("3") }
    val qty = text.toInt()
    OutlinedTextField(
        value = text,
        onValueChange = { text = it },
        label = { Text("Quantity") },
    )
    Text("Ordering $qty boxes")
}
```

The snippet is shortened; the app's `QuantityFieldBuggy` also sets `KeyboardType.Number` and a test tag.

| # | Input | What `text.toInt()` does | Rule says |
|---|---|---|---|
| 1 | `"3"` | 3 | 3 (right) |
| 2 | `"007"` | 7 | 7 (right) |
| 3 | `""` (empty) | crash: `NumberFormatException` | Empty |
| 4 | `"-"` | crash | Not a number |
| 5 | `"0"` | accepts 0 | Too small |
| 6 | `"-2"` | accepts -2 | Too small |
| 7 | `"100"` | accepts 100 | Too big |
| 8 | `"1.5"` | crash | Not a number |
| 9 | `"1,5"` | crash | Not a number |
| 10 | `"1e2"` | crash | Not a number |
| 11 | `" 4"` (a leading space) | crash | 4 (spaces around the number are ignored) |
| 12 | `"99999999999"` (11 digits) | crash (too big for an `Int`) | Too big |

## The cause

`text.toInt()` trusts the text. It throws `NumberFormatException` for anything that is not a plain `Int` (an empty
string, a minus sign alone, a decimal point or comma, an exponent, a space), and it accepts every `Int`, including 0,
negatives and numbers above 99. In a composable the call runs on every recomposition, so clearing the field stops the
app on the next frame.

The demo's log, after tapping the "empty" chip in BEFORE mode on the emulator:

```
java.lang.NumberFormatException: For input string: ""
    at java.lang.Integer.parseInt(Integer.java:789)
    at io.github.binarystation.quantityfield.QuantityKt.parseQuantityNaive(Quantity.kt:50)
    at io.github.binarystation.quantityfield.QuantityScreenKt.QuantityFieldBuggy(QuantityScreen.kt:101)
```

## The fix

Keep the text as text, and read it in one place. `parseQuantity` returns a result for every possible input and never
throws:

```kotlin
fun parseQuantity(text: String): QuantityResult {
    val t = text.trim()
    if (t.isEmpty()) return Empty
    if (!t.matches(WHOLE)) return NotANumber
    val n = t.toBigInteger()
    return when {
        n < LOW -> TooSmall
        n > HIGH -> TooBig
        else -> Valid(n.toInt())
    }
}
```

`WHOLE` is `-?[0-9]+` (ASCII digits only), so `"-"`, `"1.5"`, `"1,5"` and `"1e2"` are "not a number". `BigInteger` makes
11 digits "too big" instead of an overflow. The field shows the reason under it:

```kotlin
val result = parseQuantity(text)
OutlinedTextField(
    value = text,
    onValueChange = { text = it },
    label = { Text("Quantity") },
    isError = result !is Valid,
    supportingText = { Text(message(result)) },
)
```

The snippet is shortened: the app maps each result to a string resource (`Enter a quantity`, `Use digits only, like 3`,
`The minimum is 1`, `The maximum is 99`).

## The twist: the number keyboard is a hint

Both versions set `keyboardType = KeyboardType.Number`. That does not stop the text from being anything. The reference
says: "Soft keyboards make best-effort attempts to comply with the options provided here. Key layouts and flag behaviors
are ultimately determined by the active IME implementation." So the parser has to handle every input, whatever keyboard
is on screen.

## How to see it

1. Install the debug build and open the app. The switch is off (BEFORE, `text.toInt()`).
2. Tap the chips: `0`, `-2` and `100` each order a wrong number of boxes. `empty` stops the app.
3. Flip the switch to AFTER (this starts a fresh screen) and tap the same chips: each one shows its reason, and the app
   keeps running. `space 4` orders 4 boxes.

To start in AFTER with a given text from a script:

```
adb shell am start -n io.github.binarystation.quantityfield/.MainActivity --ez fixed true --es text 0
```

## Measured

| | BEFORE (`text.toInt()`) | AFTER (`parseQuantity`) |
|---|---|---|
| Unit test: inputs handled right, of 12 | 2 | 12 |
| Unit test: inputs that throw, of 12 | 7 | 0 |
| Unit test: inputs accepted that the rule rejects, of 12 | 3 | 0 |

- The unit tests run on the JVM with no UI: `QuantityCasesTest` runs both versions on the 12 inputs and counts. For the
  naive version, "right" means it returns the number the rule expects, "crash" means `NumberFormatException`, and "wrong"
  means it returns a number the rule rejects.
- The crash log above and the screenshots of the app come from an Android 17 (API 37) arm64 emulator, not a phone. There
  are no UI tests in this folder.

## Where to look

- `Quantity.kt`: `parseQuantity` (the fix), `QuantityResult` (the five results) and `parseQuantityNaive` (the version
  recreated on purpose).
- `QuantityScreen.kt`: the screen, the BEFORE / AFTER switch, `QuantityFieldBuggy`, `QuantityFieldFixed` and the chips.
- `QuantityCasesTest.kt` (unit): the 12-input table, run against both versions, plus boundaries, spaces, non-ASCII digits
  and the minus sign.

## Build and test

```
./gradlew testDebugUnitTest            # 9 unit tests
./gradlew assembleDebug                # app/build/outputs/apk/debug/app-debug.apk
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Notes

- Same build setup and pins as `05-wish-star`, `06-draft-saver` and `07-packing-list`. The app only uses stable APIs.
- The field is the string-based `OutlinedTextField(value, onValueChange)`. The state-based `TextFieldState` overloads
  can filter input as it is typed (`InputTransformation`), which is a good addition; the parser would still be the
  place that decides what the text means, because paste, hardware keyboards and saved state can all bring in text.
- Rules chosen for this demo: spaces around the number are ignored, leading zeros are fine, only ASCII digits count
  (an Arabic-Indic or full-width digit is "not a number"), and `-0` is "too small". Your app may want other rules; the
  point is that every input maps to one answer.
- The text lives in `rememberSaveable`, so it survives rotation. The chips only type into the field.

## Documentation

- [KeyboardOptions (API reference): the keyboard type is a best-effort hint](https://developer.android.com/reference/kotlin/androidx/compose/foundation/text/KeyboardOptions)
