# 17 - Double Order

A pretend duck shop with one basket and one Pay button. Tap Pay twice, quickly, and two orders are placed.

This small app recreates the problem on purpose (the BEFORE switch), shows the usual half fix (BUTTON), and the full fix
(AFTER). The shop, the ducks and the money are made up. Nothing is sent anywhere; the payment is a 1-second wait.

| | |
|---|---|
| Language / UI | Kotlin 2.2, Jetpack Compose 1.13 (BOM 2026.11.01, Material 3), one Activity |
| APIs | `ViewModel`, `viewModelScope`, `StateFlow`, `Button(enabled = ...)` |
| Min / target / compile SDK | 26 / 37 / 37.1 |
| Build | Gradle 9.7.1 wrapper, AGP 9.4 |

## The problem

Every tap starts its own order, and the screen shows nothing while the payment runs:

```kotlin
// BEFORE
private fun payNoGuard() {
    scope.launch { placeOrder() }
}
```

A button that seems to do nothing invites a second tap.

## The half fix: disable the button

```kotlin
// BUTTON
Button(onClick = onPay, enabled = !paying)
```

This is good for the person using the app, and it is usually enough. It is not a guard on its own: the first tap changes
the state, but the button on the screen is only disabled at the next recomposition. If the second tap is already waiting
in the queue, it arrives first and starts a second order.

## The fix: check where the order starts

```kotlin
// AFTER
private fun payGuarded() {
    if (paying) return
    startPayment()
}

private fun startPayment() {
    paying = true // before launch
    scope.launch {
        try { placeOrder() }
        finally { paying = false }
    }
}
```

- The check reads the current value, not what the screen last showed.
- The flag is set before `launch` and before any suspend call. Set it later, and a second tap can pass the check first.
- `finally` clears the flag when the payment fails too, so a new try is possible. A real app also has to catch the error
  and show it; the pretend payment here never fails.
- Click listeners run on the main thread, one after the other, so a plain check is enough here. Code that is called from
  several threads needs a `Mutex` or an atomic `compareAndSet`.
- Keep the disabled button as well. People need to see that something is happening.

## The app cannot do this alone

If the connection is lost after the order is sent, the app does not know whether it went through. A retry can then place
a second order, and no check in the app can prevent that. A real server needs its own protection: the app creates one key
per order attempt and sends the same key with every retry, and the server places only one order per key. This demo has no
server, so that part is not shown here.

## How to see it

1. Install the debug build and open the app. The switch starts on BEFORE.
2. Tap "Pay $12" twice, quickly. After about a second there are two orders.
3. Open the app again, choose AFTER, and tap twice again. There is one order.

BUTTON gives the same result as AFTER while the app is idle; the difference shows when the app is busy, see the tests.

To open the app in one mode: `adb shell am start -n io.github.binarystation.doubleorder/.MainActivity --es mode Guarded`
(`NoGuard`, `ButtonOnly` or `Guarded`).

## Tested

Two taps, 120 ms apart, sent as real touch events on an Android emulator (API 37). "Busy" means the test blocks the main
thread for 600 ms on purpose, so both taps wait in the queue:

| | App is idle | App is busy |
|---|---|---|
| BEFORE: no guard | 2 orders | 2 orders |
| BUTTON: only `enabled = !paying` | 1 order | **2 orders** |
| AFTER: the check in `Checkout` | 1 order | 1 order |

8 unit tests (`CheckoutTest`, JVM, virtual time):

- two calls give 2 orders without a guard, 2 with only the button flag, and 1 with the check
- ten calls during one payment give 1 order; a new order works afterwards
- a failed payment places no order and clears the flag
- a flag that is set after a suspend call is too late: 2 orders

9 emulator tests:

- `RealTouchTest` (6 tests): the table above, with the app's normal frames.
- `PayButtonTest` (3 tests): two taps with no frame between them, in the Compose test rule. BEFORE 2, BUTTON 2, AFTER 1.

These are results from one emulator. They show that the second tap can get in, not how often it happens to people.

## Where to look

- `Checkout.kt`: the three versions of "pay", in a plain Kotlin class.
- `CheckoutViewModel.kt`: runs it in `viewModelScope` with the pretend payment.
- `CheckoutScreen.kt`: the basket, the Pay button and the list of orders.

## Build and test

```
./gradlew testDebugUnitTest          # 8 unit tests, no phone needed
./gradlew connectedDebugAndroidTest  # 9 emulator tests, needs a running emulator or phone
./gradlew assembleDebug              # app/build/outputs/apk/debug/app-debug.apk
```

Needs the Android SDK with platform 37.1, `local.properties` with `sdk.dir`, and JDK 17 or newer.

## Documentation

- [UI events (Android guide)](https://developer.android.com/topic/architecture/ui-layer/events): the ViewModel handles
  business logic, "for example, making a payment"
- [Thinking in Compose, recomposition](https://developer.android.com/develop/ui/compose/mental-model#recomposition)
