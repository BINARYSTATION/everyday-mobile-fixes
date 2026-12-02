package io.github.binarystation.quantityfield

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Test tags for the screen. */
object QuantityTags {
    const val QUANTITY_FIELD = "quantity-field"
    const val ORDER_LINE = "order-line"
    const val MODE_SWITCH = "mode-switch"
}

/** One "try this input" chip: the label the chip shows and the text it types into the field. */
private data class TryInput(val label: String, val text: String)

private val TRY_INPUTS = listOf(
    TryInput("empty", ""),
    TryInput("0", "0"),
    TryInput("-2", "-2"),
    TryInput("100", "100"),
    TryInput("1.5", "1.5"),
    TryInput("1,5", "1,5"),
    TryInput("space 4", " 4"),
    TryInput("11 digits", "99999999999"),
)

/**
 * The app: one screen and the BEFORE / AFTER switch. Flipping the switch starts a fresh screen,
 * so each mode begins with the same text.
 */
@Composable
fun QuantityApp(startFixed: Boolean, startText: String) {
    var fixed by rememberSaveable { mutableStateOf(startFixed) }
    key(fixed) {
        QuantityScreen(fixed = fixed, startText = startText, onFixedChange = { fixed = it })
    }
}

@Composable
fun QuantityScreen(fixed: Boolean, startText: String, onFixedChange: (Boolean) -> Unit) {
    var text by rememberSaveable { mutableStateOf(startText) }
    val accent = if (fixed) QuantityColors.Leaf else QuantityColors.Coral
    // Surface also sets the default text color for everything inside it.
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
        contentColor = MaterialTheme.colorScheme.onBackground,
    ) {
        Column(
            modifier = Modifier
                .safeDrawingPadding()
                .padding(horizontal = 16.dp),
        ) {
            Header()
            ModeCard(fixed = fixed, accent = accent, onChange = onFixedChange)
            if (fixed) {
                QuantityFieldFixed(text, onTextChange = { text = it })
            } else {
                QuantityFieldBuggy(text, onTextChange = { text = it })
            }
            TryInputs(onPick = { text = it })
        }
    }
}

/** BEFORE: the text goes straight into toInt(). Clearing the field stops the app. */
@Composable
fun QuantityFieldBuggy(text: String, onTextChange: (String) -> Unit) {
    val quantity = parseQuantityNaive(text)
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        label = { Text(stringResource(R.string.quantity_label)) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .testTag(QuantityTags.QUANTITY_FIELD),
    )
    OrderLine(pluralStringResource(R.plurals.ordering_boxes, quantity, quantity))
}

/** AFTER: the text stays text. parseQuantity says what it means, and the field shows why not. */
@Composable
fun QuantityFieldFixed(text: String, onTextChange: (String) -> Unit) {
    val result = parseQuantity(text)
    OutlinedTextField(
        value = text,
        onValueChange = onTextChange,
        label = { Text(stringResource(R.string.quantity_label)) },
        isError = result !is QuantityResult.Valid,
        supportingText = {
            Text(stringResource(result.messageRes() ?: R.string.quantity_hint))
        },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        singleLine = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .testTag(QuantityTags.QUANTITY_FIELD),
    )
    val order = if (result is QuantityResult.Valid) {
        pluralStringResource(R.plurals.ordering_boxes, result.value, result.value)
    } else {
        stringResource(R.string.nothing_to_order)
    }
    OrderLine(order)
}

/** The message under the field for an invalid result, or null when the text is fine. */
@StringRes
private fun QuantityResult.messageRes(): Int? = when (this) {
    is QuantityResult.Valid -> null
    QuantityResult.Empty -> R.string.error_empty
    QuantityResult.NotANumber -> R.string.error_not_a_number
    QuantityResult.TooSmall -> R.string.error_too_small
    QuantityResult.TooBig -> R.string.error_too_big
}

@Composable
private fun Header() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
    ) {
        Text(
            text = stringResource(R.string.title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Shows which mode is on and lets you flip it. */
@Composable
private fun ModeCard(fixed: Boolean, accent: Color, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(14.dp))
            .padding(horizontal = 14.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(if (fixed) R.string.mode_after else R.string.mode_before),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = accent,
            )
            Text(
                text = stringResource(
                    if (fixed) R.string.mode_after_detail else R.string.mode_before_detail,
                ),
                style = MaterialTheme.typography.titleSmall,
                fontFamily = FontFamily.Monospace,
            )
        }
        Switch(
            checked = fixed,
            onCheckedChange = onChange,
            modifier = Modifier.testTag(QuantityTags.MODE_SWITCH),
        )
    }
}

/** What the order says, so a wrong number is visible and not just rejected silently. */
@Composable
private fun OrderLine(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(QuantityTags.ORDER_LINE),
    )
}

/** Two rows of chips. A tap types that input into the field, the way a tester would. */
@Composable
private fun TryInputs(onPick: (String) -> Unit) {
    Text(
        text = stringResource(R.string.try_these),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 18.dp, bottom = 4.dp),
    )
    TRY_INPUTS.chunked(4).forEach { row ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            row.forEach { input ->
                SuggestionChip(
                    onClick = { onPick(input.text) },
                    label = { Text(input.label, fontSize = 13.sp, maxLines = 1) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}
