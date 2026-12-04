package io.github.binarystation.sidewaysform

/** Longest address the demo form accepts. */
const val MAX_ADDRESS_LENGTH = 80

/**
 * Cleans what the user typed into the address box before it goes into state:
 * line breaks become spaces (the box is one line) and anything past [max] characters is cut.
 * Both cards use it, so BEFORE and AFTER differ only in how they keep the text.
 */
fun cleanAddress(typed: String, max: Int = MAX_ADDRESS_LENGTH): String {
    require(max >= 0) { "max must be 0 or more, was $max" }
    return typed.replace("\r\n", " ").replace('\n', ' ').replace('\r', ' ').take(max)
}
