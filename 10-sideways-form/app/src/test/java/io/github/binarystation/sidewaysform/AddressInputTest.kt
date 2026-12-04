package io.github.binarystation.sidewaysform

import org.junit.Assert.assertEquals
import org.junit.Test

class AddressInputTest {

    @Test
    fun keepsNormalTextAsTyped() {
        assertEquals("Flat 4B, near the blue gate", cleanAddress("Flat 4B, near the blue gate"))
    }

    @Test
    fun emptyStaysEmpty() {
        assertEquals("", cleanAddress(""))
    }

    @Test
    fun lineBreaksBecomeSpaces() {
        assertEquals("Flat 4B near the gate", cleanAddress("Flat 4B\nnear\r\nthe\rgate"))
    }

    @Test
    fun cutsAtTheLimit() {
        val long = "a".repeat(MAX_ADDRESS_LENGTH + 5)
        assertEquals(MAX_ADDRESS_LENGTH, cleanAddress(long).length)
    }

    @Test
    fun exactlyAtTheLimitIsKept() {
        val exact = "b".repeat(MAX_ADDRESS_LENGTH)
        assertEquals(exact, cleanAddress(exact))
    }

    @Test(expected = IllegalArgumentException::class)
    fun negativeLimitIsRejected() {
        cleanAddress("x", max = -1)
    }
}
