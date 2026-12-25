package io.github.binarystation.doubleorder

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private const val DUCK_PRICE = 9
private const val HAT_PRICE = 3
private const val TOTAL = DUCK_PRICE + HAT_PRICE

@Composable
fun CheckoutScreen(
    state: CheckoutState,
    mode: PayMode,
    onModeChange: (PayMode) -> Unit,
    onPay: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        ModeSwitch(mode = mode, onModeChange = onModeChange)
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.shop_name),
            fontSize = 18.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = stringResource(R.string.basket_title),
            fontSize = 40.sp,
            fontWeight = FontWeight.Black,
            color = Navy,
        )
        Spacer(Modifier.height(12.dp))
        Basket()
        Spacer(Modifier.height(16.dp))
        PayButton(paying = state.paying, onPay = onPay)
        Spacer(Modifier.height(28.dp))
        Orders(count = state.orders)
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.footer),
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun PayButton(paying: Boolean, onPay: () -> Unit) {
    Button(
        onClick = onPay,
        enabled = !paying,
        shape = RoundedCornerShape(18.dp),
        colors = ButtonDefaults.buttonColors(containerColor = DuckYellow, contentColor = Navy),
        modifier = Modifier.fillMaxWidth().height(72.dp).testTag("pay_button"),
    ) {
        Text(
            text = if (paying) stringResource(R.string.paying) else stringResource(R.string.pay_button, TOTAL),
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
        )
    }
}

@Composable
private fun Basket() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color.White)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PriceRow(stringResource(R.string.item_duck), DUCK_PRICE)
        PriceRow(stringResource(R.string.item_hat), HAT_PRICE)
    }
}

@Composable
private fun PriceRow(label: String, dollars: Int) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, fontSize = 22.sp, color = Navy, modifier = Modifier.weight(1f))
        Text(stringResource(R.string.price, dollars), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
    }
}

/** One card per placed order, so a second order is impossible to miss. */
@Composable
private fun Orders(count: Int) {
    Text(
        text = stringResource(R.string.orders_title, count),
        fontSize = 26.sp,
        fontWeight = FontWeight.Black,
        color = if (count > 1) Bad else Navy,
        modifier = Modifier.testTag("orders_title"),
    )
    Spacer(Modifier.height(10.dp))
    if (count == 0) {
        Text(
            text = stringResource(R.string.orders_empty),
            fontSize = 20.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(count) { index -> OrderCard(number = index + 1) }
    }
}

@Composable
private fun OrderCard(number: Int) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White)
            .border(3.dp, if (number > 1) Bad else Good, shape)
            .padding(horizontal = 16.dp, vertical = 10.dp)
            .testTag("order_$number"),
    ) {
        Image(painterResource(R.drawable.duck), contentDescription = null, modifier = Modifier.size(56.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(stringResource(R.string.order_row, number), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Navy)
            Text(
                text = stringResource(R.string.order_items),
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Text(stringResource(R.string.price, TOTAL), fontSize = 24.sp, fontWeight = FontWeight.Black, color = Navy)
    }
}

/** Picks which version of the Pay button is used. */
@Composable
private fun ModeSwitch(mode: PayMode, onModeChange: (PayMode) -> Unit) {
    val shape = RoundedCornerShape(16.dp)
    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, Navy, shape)
            .padding(4.dp)
            .selectableGroup(),
    ) {
        PayMode.entries.forEach { option ->
            val selected = option == mode
            Text(
                text = stringResource(option.label()),
                color = if (selected) Color.White else Navy,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) option.color() else Color.Transparent)
                    .selectable(selected = selected, role = Role.RadioButton) { onModeChange(option) }
                    .padding(vertical = 10.dp)
                    .testTag("mode_${option.name}"),
            )
        }
    }
}

private fun PayMode.label(): Int = when (this) {
    PayMode.NoGuard -> R.string.mode_no_guard
    PayMode.ButtonOnly -> R.string.mode_button_only
    PayMode.Guarded -> R.string.mode_guarded
}

private fun PayMode.color(): Color = when (this) {
    PayMode.NoGuard -> Bad
    PayMode.ButtonOnly -> Halfway
    PayMode.Guarded -> Good
}
