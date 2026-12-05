package io.github.binarystation.searchbox

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

/** How long the user must stop typing before the AFTER box searches. */
const val PAUSE_MS = 300L

/** BEFORE searches on every key press; AFTER waits for a pause in typing. */
enum class SearchMode { EVERY_KEY, AFTER_PAUSE }

/**
 * The logic behind one search box, kept out of the UI so plain unit tests can drive it.
 * Call [onType] with the full text after every key press and read [results].
 */
@OptIn(FlowPreview::class, ExperimentalCoroutinesApi::class)
class SearchBox(
    private val scope: CoroutineScope,
    private val server: FakeSearchServer,
    private val mode: SearchMode,
) {
    private val query = MutableStateFlow("")
    private val _results = MutableStateFlow<List<String>>(emptyList())
    val results: StateFlow<List<String>> = _results.asStateFlow()

    init {
        if (mode == SearchMode.AFTER_PAUSE) {
            query
                .map { it.trim() }
                .debounce(PAUSE_MS) // 300 ms
                .distinctUntilChanged()
                .mapLatest { search(it) }
                .onEach { _results.value = it }
                .launchIn(scope)
        }
    }

    fun onType(text: String) {
        when (mode) {
            // BEFORE (the bug): one request per key press.
            // "pizza" = 5 requests: p, pi, piz, pizz, pizza.
            SearchMode.EVERY_KEY -> scope.launch {
                _results.value = search(text)
            }
            // AFTER (the fix): only remember the text; the flow
            // in init searches once the typing stops for PAUSE_MS.
            SearchMode.AFTER_PAUSE -> query.value = text
        }
    }

    /** Trims the text; an empty box never reaches the server. */
    private suspend fun search(text: String): List<String> {
        val q = text.trim()
        return if (q.isEmpty()) emptyList() else server.search(q)
    }
}
