package io.github.binarystation.packinglist

/**
 * What the "Add item" button packs next: the same suggestions in the same order, so every tap
 * is predictable and a run can be compared with the next one.
 *
 * Plain Kotlin with no Android or Compose types, so it is unit tested on the JVM.
 */
object Suggestions {

    val all: List<String> = listOf(
        "Passport",
        "Charger",
        "Sunscreen",
        "Snacks",
        "Umbrella",
        "Sandals",
        "Camera",
        "Toothbrush",
    )

    /** The suggestion for a list that already holds [packedCount] items. Wraps around at the end. */
    fun at(packedCount: Int): String = all[packedCount % all.size]
}
