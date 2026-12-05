package io.github.binarystation.searchbox

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Made-up menu that the fake server searches. */
val MENU = listOf(
    "Paneer pizza",
    "Pizza margherita",
    "Pav bhaji",
    "Masala dosa",
    "Plain dosa",
    "Veg biryani",
    "Paneer tikka",
    "Pani puri",
    "Pasta arrabbiata",
    "Chole bhature",
)

/** Dishes whose name contains [query], ignoring case. A blank query finds nothing. */
fun findDishes(query: String, menu: List<String> = MENU): List<String> {
    val q = query.trim()
    if (q.isEmpty()) return emptyList()
    return menu.filter { it.contains(q, ignoreCase = true) }
}

/**
 * Stands in for a real search API. It counts every request, like a server log,
 * so the screen and the tests can see how many searches the box sent.
 */
class FakeSearchServer(private val latencyMs: Long = 0) {
    private val _calls = MutableStateFlow(0)
    val calls: StateFlow<Int> = _calls.asStateFlow()

    /** Every query that reached the server, in order. */
    val log = mutableListOf<String>()

    suspend fun search(query: String): List<String> {
        _calls.value += 1
        log += query
        if (latencyMs > 0) delay(latencyMs)
        return findDishes(query)
    }
}
