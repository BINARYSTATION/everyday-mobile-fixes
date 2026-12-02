package io.github.binarystation.quantityfield

import io.github.binarystation.quantityfield.QuantityResult.Empty
import io.github.binarystation.quantityfield.QuantityResult.NotANumber
import io.github.binarystation.quantityfield.QuantityResult.TooBig
import io.github.binarystation.quantityfield.QuantityResult.TooSmall
import io.github.binarystation.quantityfield.QuantityResult.Valid
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * The twelve inputs a tester would try on a Quantity field, run against both versions:
 * the naive text.toInt() and parseQuantity(). The post's numbers (2 right, 7 crashes,
 * 3 wrongly accepted, then 12 of 12) come from the totals asserted here.
 */
class QuantityCasesTest {

    private data class Case(val input: String, val expected: QuantityResult)

    private enum class Verdict { RIGHT, CRASH, WRONG }

    private val cases = listOf(
        Case("3", Valid(3)),
        Case("007", Valid(7)),
        Case("", Empty),
        Case("-", NotANumber),
        Case("0", TooSmall),
        Case("-2", TooSmall),
        Case("100", TooBig),
        Case("1.5", NotANumber),
        Case("1,5", NotANumber),
        Case("1e2", NotANumber),
        Case(" 4", Valid(4)),
        Case("99999999999", TooBig),
    )

    /** CRASH when toInt() throws, RIGHT when its number is what the rule expects, else WRONG. */
    private fun naiveVerdict(case: Case): Verdict {
        val number = try {
            parseQuantityNaive(case.input)
        } catch (e: NumberFormatException) {
            return Verdict.CRASH
        }
        return if (case.expected == Valid(number)) Verdict.RIGHT else Verdict.WRONG
    }

    @Test
    fun theTableHasTwelveDistinctInputs() {
        assertEquals(12, cases.size)
        assertEquals(12, cases.map { it.input }.toSet().size)
    }

    @Test
    fun naiveVersionPerCase() {
        val verdicts = cases.associate { it.input to naiveVerdict(it) }
        val expected = mapOf(
            "3" to Verdict.RIGHT,
            "007" to Verdict.RIGHT,
            "" to Verdict.CRASH,
            "-" to Verdict.CRASH,
            "0" to Verdict.WRONG,
            "-2" to Verdict.WRONG,
            "100" to Verdict.WRONG,
            "1.5" to Verdict.CRASH,
            "1,5" to Verdict.CRASH,
            "1e2" to Verdict.CRASH,
            " 4" to Verdict.CRASH,
            "99999999999" to Verdict.CRASH,
        )
        assertEquals(expected, verdicts)
    }

    @Test
    fun naiveVersionTotals() {
        val counts = cases.map(::naiveVerdict).groupingBy { it }.eachCount()
        assertEquals(2, counts[Verdict.RIGHT])
        assertEquals(7, counts[Verdict.CRASH])
        assertEquals(3, counts[Verdict.WRONG])
    }

    @Test
    fun fixedVersionHandlesAllTwelve() {
        cases.forEach { case ->
            assertEquals("input '${case.input}'", case.expected, parseQuantity(case.input))
        }
    }

    @Test
    fun clearingTheFieldThrowsInTheNaiveVersionOnly() {
        assertThrows(NumberFormatException::class.java) { parseQuantityNaive("") }
        assertEquals(Empty, parseQuantity(""))
    }

    @Test
    fun boundariesAreInclusive() {
        assertEquals(TooSmall, parseQuantity("0"))
        assertEquals(Valid(MIN_QUANTITY), parseQuantity("1"))
        assertEquals(Valid(MAX_QUANTITY), parseQuantity("99"))
        assertEquals(TooBig, parseQuantity("100"))
    }

    @Test
    fun spacesAroundTheNumberAreIgnoredButNotInsideIt() {
        assertEquals(Valid(4), parseQuantity("  4  "))
        assertEquals(NotANumber, parseQuantity("4 4"))
        assertEquals(Empty, parseQuantity("   "))
    }

    @Test
    fun digitsOtherThanAsciiAreNotANumber() {
        // Arabic-Indic three and a full-width three: this demo accepts ASCII digits only.
        assertEquals(NotANumber, parseQuantity("٣"))
        assertEquals(NotANumber, parseQuantity("３"))
    }

    @Test
    fun aMinusSignAloneOrMisplacedIsNotANumber() {
        assertEquals(NotANumber, parseQuantity("-"))
        assertEquals(NotANumber, parseQuantity("3-"))
        assertEquals(NotANumber, parseQuantity("--3"))
        assertEquals(TooSmall, parseQuantity("-0"))
    }
}
