package io.github.binarystation.cartcount

import org.junit.Assert.assertEquals
import org.junit.Test

class CartMessageTest {

    @Test
    fun before_text_says_1_items() {
        // The bug this demo is about.
        assertEquals("1 items in your cart", beforeText(1))
    }

    @Test
    fun before_text_is_right_for_2() {
        assertEquals("2 items in your cart", beforeText(2))
    }

    @Test
    fun zero_is_the_empty_message() {
        assertEquals(CartMessage.Empty, CartMessage.of(0))
    }

    @Test
    fun a_negative_count_is_also_empty() {
        assertEquals(CartMessage.Empty, CartMessage.of(-3))
    }

    @Test
    fun one_and_more_keep_their_count() {
        assertEquals(CartMessage.Items(1), CartMessage.of(1))
        assertEquals(CartMessage.Items(2), CartMessage.of(2))
        assertEquals(CartMessage.Items(100), CartMessage.of(100))
    }

    @Test
    fun stepper_adds_one() {
        assertEquals(1, CartStepper.add(0))
        assertEquals(2, CartStepper.add(1))
    }

    @Test
    fun stepper_never_goes_below_zero() {
        assertEquals(0, CartStepper.remove(1))
        assertEquals(0, CartStepper.remove(0))
    }
}
