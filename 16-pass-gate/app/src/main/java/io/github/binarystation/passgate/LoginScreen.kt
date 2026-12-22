package io.github.binarystation.passgate

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LoginScreen(
    fixed: Boolean,
    onFixedChange: (Boolean) -> Unit,
    name: String,
    onNameChange: (String) -> Unit,
    onLogIn: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .testTag("login_screen"),
    ) {
        ModeSwitch(fixed = fixed, onFixedChange = onFixedChange)
        Spacer(Modifier.height(28.dp))
        Text(
            text = stringResource(R.string.gym_name),
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.login_title),
            fontSize = 64.sp,
            fontWeight = FontWeight.Black,
            color = Pine,
        )
        Spacer(Modifier.height(16.dp))
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text(stringResource(R.string.name_label)) },
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.fillMaxWidth().testTag("name_field"),
        )
        Spacer(Modifier.height(20.dp))
        Button(
            onClick = onLogIn,
            enabled = name.isNotBlank(),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth().height(72.dp).testTag("login_button"),
        ) {
            Text(stringResource(R.string.login_button), fontSize = 26.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(32.dp))
        Text(
            text = stringResource(R.string.footer),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

/** Picks the buggy (BEFORE) or the fixed (AFTER) navigation. */
@Composable
private fun ModeSwitch(fixed: Boolean, onFixedChange: (Boolean) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, Pine, shape)
            .padding(4.dp)
            .selectableGroup(),
    ) {
        listOf(false, true).forEach { option ->
            val selected = option == fixed
            val fill = when {
                !selected -> Color.Transparent
                option -> Pine
                else -> Bad
            }
            Text(
                text = stringResource(if (option) R.string.mode_after else R.string.mode_before),
                color = if (selected) Color.White else Pine,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(fill)
                    .selectable(selected = selected, role = Role.RadioButton) { onFixedChange(option) }
                    .padding(vertical = 10.dp)
                    .testTag(if (option) "mode_after" else "mode_before"),
            )
        }
    }
}
