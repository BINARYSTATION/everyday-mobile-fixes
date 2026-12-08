# 13 - Cart Count

A cart screen with a plus and minus button. Put one item in the cart and the top line says "1 items in your cart".

This small app recreates the bug on purpose (the BEFORE card) and shows the fix right under it (the AFTER card). The
cart and its items are made up.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `pluralStringResource`, `<plurals>` string resource, `stringResource`, `rememberSaveable` |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The bug

The word "items" is glued to the number in code:

```kotlin
// BEFORE: right for 2, wrong for 1
Text("$count items in your cart")
```

## The fix

Put both forms in `res/values/strings.xml` and let Android pick one:

```xml
<plurals name="cart_items">
    <item quantity="one">%d item in your cart</item>
    <item quantity="other">%d items in your cart</item>
</plurals>
```

```kotlin
// AFTER: Android picks "item" or "items"
Text(pluralStringResource(R.plurals.cart_items, count, count))
```

The first `count` picks the form, the second fills in `%d`.

- English has only two forms, "one" and "other". 0 uses "other", so it shows "0 items in your cart". Android ignores a
  `quantity="zero"` item in English, so an empty cart needs its own string. Here, `CartMessage.of(count)` returns
  `Empty` for 0 and the screen shows "Your cart is empty".
- Other languages have more forms (for example "few" and "many"). A translator adds them to that language's
  `strings.xml`; the Kotlin code does not change.

## How to see it

1. Install the debug build and open the app. It starts with 1 item.
2. The BEFORE card says "1 items in your cart", the AFTER card "1 item in your cart".
3. Tap minus: BEFORE says "0 items in your cart", AFTER "Your cart is empty". Tap plus twice: both say "2 items".

To open it with a given count: `adb shell am start -n io.github.binarystation.cartcount/.MainActivity --ei count 0`.

## Tested

- `CartMessageTest` (7 JVM unit tests): the BEFORE text really says "1 items"; 0 and negative counts are `Empty`;
  1, 2 and 100 keep their count; the stepper adds one and never goes below 0.
- `CartPluralsTest` (3 instrumented tests, run on the emulator): the real plurals resource in English gives
  "1 item", "2 items" and "21 items", and 0 gives "0 items", which is why the empty cart has its own string.
- The screenshots in the post were taken on an Android 17 (API 37) emulator, not a phone.

## Where to look

- `CartMessage.kt`: the BEFORE text, the empty check and the stepper, in plain Kotlin.
- `CartLine.kt`: the AFTER text with `pluralStringResource`.
- `res/values/strings.xml`: the `cart_items` plurals and the empty-cart string.
- `CartCountScreen.kt`: the stepper and the two cards.

## Build and test

```
./gradlew testDebugUnitTest          # 7 unit tests
./gradlew connectedDebugAndroidTest  # 3 instrumented tests, needs a running emulator or phone
./gradlew assembleDebug              # app/build/outputs/apk/debug/app-debug.apk
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Documentation

- [Quantity strings (plurals)](https://developer.android.com/guide/topics/resources/string-resource#Plurals)
- [Resources in Compose: plurals](https://developer.android.com/develop/ui/compose/resources#string-plurals)
