package io.github.binarystation.searchbox

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

const val TAG_BEFORE = "search_before"
const val TAG_AFTER = "search_after"
const val TAG_BEFORE_COUNT = "count_before"
const val TAG_AFTER_COUNT = "count_after"

/** Fake network wait, so the results do not appear instantly. */
private const val FAKE_LATENCY_MS = 200L

/** One screen, two search boxes. Each has its own fake server, so each counter is its own. */
@Composable
fun SearchScreen() {
    Surface(color = MaterialTheme.colorScheme.background, modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Text(
                text = stringResource(R.string.title),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = stringResource(R.string.subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            SearchCard(
                label = stringResource(R.string.before_label),
                accent = SearchColors.Coral,
                mode = SearchMode.EVERY_KEY,
                fieldTag = TAG_BEFORE,
                countTag = TAG_BEFORE_COUNT,
            )
            SearchCard(
                label = stringResource(R.string.after_label),
                accent = SearchColors.Mint,
                mode = SearchMode.AFTER_PAUSE,
                fieldTag = TAG_AFTER,
                countTag = TAG_AFTER_COUNT,
            )
            Text(
                text = stringResource(R.string.footer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SearchCard(
    label: String,
    accent: Color,
    mode: SearchMode,
    fieldTag: String,
    countTag: String,
) {
    val scope = rememberCoroutineScope()
    val server = remember { FakeSearchServer(FAKE_LATENCY_MS) }
    val box = remember { SearchBox(scope, server, mode) }
    var text by remember { mutableStateOf("") }
    val calls by server.calls.collectAsState()
    val results by box.results.collectAsState()

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = label,
                color = accent,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
            OutlinedTextField(
                value = text,
                onValueChange = {
                    text = it
                    box.onType(it)
                },
                singleLine = true,
                placeholder = { Text(stringResource(R.string.field_hint)) },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = accent,
                    cursorColor = accent,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(fieldTag),
            )
            Text(
                text = stringResource(R.string.searches_sent, calls),
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                modifier = Modifier.testTag(countTag),
            )
            Text(
                text = if (results.isEmpty()) {
                    stringResource(R.string.no_results)
                } else {
                    results.joinToString(" · ")
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Preview(widthDp = 360, heightDp = 640)
@Composable
private fun SearchScreenPreview() {
    SearchTheme { SearchScreen() }
}
