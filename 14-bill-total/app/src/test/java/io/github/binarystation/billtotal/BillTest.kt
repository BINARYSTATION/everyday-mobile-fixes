package io.github.binarystation.billtotal

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test
import java.math.BigDecimal

class BillTest {

    private val coffee = Menu[0]
    private val muffin = Menu[1]
    private val cookie = Menu[2]

    private fun order(c: Int, m: Int, k: Int) =
        listOf(OrderLine(coffee, c), OrderLine(muffin, m), OrderLine(cookie, k))

    @Test
    fun before_coffee_and_muffin_shows_the_long_tail() {
        // The bug this demo is about.
        assertEquals("$5.300000000000001", beforeTotal(order(1, 1, 0)))
    }

    @Test
    fun before_three_cookies_is_not_30_cents() {
        assertEquals("$0.30000000000000004", beforeTotal(order(0, 0, 3)))
    }

    @Test
    fun before_one_coffee_loses_the_trailing_zero() {
        assertEquals("$3.1", beforeTotal(order(1, 0, 0)))
    }

    @Test
    fun after_coffee_and_muffin_is_exactly_5_30() {
        assertEquals(0, BigDecimal("5.30").compareTo(orderTotal(order(1, 1, 0))))
        assertEquals("$5.30", formatMoney(orderTotal(order(1, 1, 0))))
        // equals() also compares the scale, so money is compared with compareTo().
        assertNotEquals(BigDecimal("5.3"), BigDecimal("5.30"))
    }

    @Test
    fun after_three_cookies_is_30_cents() {
        assertEquals("$0.30", formatMoney(orderTotal(order(0, 0, 3))))
    }

    @Test
    fun after_keeps_two_decimals_and_groups_thousands() {
        assertEquals("$3.10", formatMoney(orderTotal(order(1, 0, 0))))
        assertEquals("$0.00", formatMoney(orderTotal(order(0, 0, 0))))
        assertEquals("$1,234.50", formatMoney(BigDecimal("1234.5")))
    }

    @Test
    fun after_a_big_order_stays_exact() {
        // 100 coffees, 100 muffins, 100 cookies = 310 + 220 + 10.
        assertEquals("$540.00", formatMoney(orderTotal(order(100, 100, 100))))
    }

    @Test
    fun bigdecimal_from_a_double_keeps_the_double_error() {
        // The trap: BigDecimal(3.1) copies the Double's binary value. Build money from text instead.
        assertEquals(
            "3.100000000000000088817841970012523233890533447265625",
            BigDecimal(3.1).toPlainString(),
        )
        assertNotEquals(0, BigDecimal(3.1).compareTo(BigDecimal("3.10")))
    }

    @Test
    fun stepper_adds_one_and_never_goes_below_zero() {
        assertEquals(1, QuantityStepper.add(0))
        assertEquals(0, QuantityStepper.remove(1))
        assertEquals(0, QuantityStepper.remove(0))
    }

    @Test
    fun parse_order_reads_counts_and_falls_back_on_bad_input() {
        assertEquals(listOf(0, 0, 3), parseOrder("0,0,3"))
        assertEquals(listOf(1, 1, 0), parseOrder(null))
        assertEquals(listOf(1, 1, 0), parseOrder("1,x,0"))
        assertEquals(listOf(1, 1, 0), parseOrder("1,-1,0"))
        assertEquals(listOf(1, 1, 0), parseOrder("1,1"))
    }
}
