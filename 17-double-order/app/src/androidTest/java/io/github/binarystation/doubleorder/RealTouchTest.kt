package io.github.binarystation.doubleorder

import android.content.Intent
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.InputDevice
import android.view.MotionEvent
import android.view.accessibility.AccessibilityNodeInfo
import androidx.activity.viewModels
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Test

/**
 * Real touch events, sent through the system, with the app's normal frames (no Compose test clock).
 *
 * "Busy" tests block the main thread for [BUSY_MS] on purpose. Both taps then wait in the queue, which is what
 * happens when a tap lands while the app is stuck in a slow frame.
 */
class RealTouchTest {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test
    fun busy_before_places_two_orders() = assertEquals(2, ordersAfterDoubleTap(PayMode.NoGuard, busy = true))

    @Test
    fun busy_button_only_places_two_orders() = assertEquals(2, ordersAfterDoubleTap(PayMode.ButtonOnly, busy = true))

    @Test
    fun busy_after_places_one_order() = assertEquals(1, ordersAfterDoubleTap(PayMode.Guarded, busy = true))

    @Test
    fun idle_before_places_two_orders() = assertEquals(2, ordersAfterDoubleTap(PayMode.NoGuard, busy = false))

    @Test
    fun idle_button_only_places_one_order() = assertEquals(1, ordersAfterDoubleTap(PayMode.ButtonOnly, busy = false))

    @Test
    fun idle_after_places_one_order() = assertEquals(1, ordersAfterDoubleTap(PayMode.Guarded, busy = false))

    private fun ordersAfterDoubleTap(mode: PayMode, busy: Boolean): Int {
        val intent = Intent(ApplicationProvider.getApplicationContext(), MainActivity::class.java)
            .putExtra(MainActivity.EXTRA_MODE, mode.name)
        return ActivityScenario.launch<MainActivity>(intent).use { scenario ->
            val button = findPayButton()
            if (busy) {
                Handler(Looper.getMainLooper()).post { Thread.sleep(BUSY_MS) }
                SystemClock.sleep(100) // the main thread is blocked by now
            }
            tap(button)
            SystemClock.sleep(GAP_MS)
            tap(button)
            SystemClock.sleep(3_000) // longer than the 1-second pretend payment

            var orders = -1
            scenario.onActivity { activity ->
                val viewModel: CheckoutViewModel by activity.viewModels()
                orders = viewModel.state.value.orders
            }
            orders
        }
    }

    private fun findPayButton(): Rect {
        repeat(50) {
            val node = instrumentation.uiAutomation.rootInActiveWindow?.findText("Pay $12")
            if (node != null) return Rect().also(node::getBoundsInScreen)
            SystemClock.sleep(100)
        }
        error("Pay button not found")
    }

    private fun AccessibilityNodeInfo.findText(wanted: String): AccessibilityNodeInfo? {
        if (text?.toString() == wanted) return this
        return (0 until childCount).firstNotNullOfOrNull { getChild(it)?.findText(wanted) }
    }

    private fun tap(target: Rect) {
        val down = SystemClock.uptimeMillis()
        send(target, down, MotionEvent.ACTION_DOWN)
        SystemClock.sleep(30)
        send(target, down, MotionEvent.ACTION_UP)
    }

    private fun send(target: Rect, downTime: Long, action: Int) {
        val event = MotionEvent.obtain(
            downTime, SystemClock.uptimeMillis(), action, target.exactCenterX(), target.exactCenterY(), 0,
        )
        event.source = InputDevice.SOURCE_TOUCHSCREEN
        // sync = false: do not wait for the app, a finger does not wait either.
        instrumentation.uiAutomation.injectInputEvent(event, false)
        event.recycle()
    }

    private companion object {
        const val BUSY_MS = 600L
        const val GAP_MS = 120L
    }
}
