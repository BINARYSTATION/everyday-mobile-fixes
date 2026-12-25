package io.github.binarystation.doubleorder

/** The three versions of the Pay button in this app. */
enum class PayMode {
    /** Nothing stops a second tap. */
    NoGuard,

    /** The button is disabled while paying, and that is the only protection. */
    ButtonOnly,

    /** The button is disabled while paying, and the code that starts the order checks too. */
    Guarded,
}
