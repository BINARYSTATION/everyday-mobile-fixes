package io.github.binarystation.saverbanner

/**
 * When to show the Battery Saver banner. Plain Kotlin, so it is tested without a phone.
 * "Got it" hides the banner only until Battery Saver is switched off and on again.
 */
data class BannerState(
    val saverOn: Boolean,
    val dismissed: Boolean = false,
) {
    val visible: Boolean get() = saverOn && !dismissed

    fun onSaverChanged(on: Boolean): BannerState =
        if (on == saverOn) this else BannerState(saverOn = on)

    fun onDismiss(): BannerState = copy(dismissed = true)
}
