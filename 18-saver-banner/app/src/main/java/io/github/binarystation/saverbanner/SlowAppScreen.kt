package io.github.binarystation.saverbanner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun SlowAppScreen(
    state: BannerState,
    onDismiss: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 16.dp),
    ) {
        AnimatedVisibility(visible = state.visible) { SaverBanner(onDismiss) }
        Text(
            text = stringResource(R.string.title),
            color = MaterialTheme.colorScheme.onBackground,
            fontSize = 40.sp,
            fontWeight = FontWeight.Bold,
        )
        Text(
            text = stringResource(R.string.subtitle),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 18.sp,
        )
        Spacer(Modifier.height(24.dp))
        StatusCard(saverOn = state.saverOn)
        Spacer(Modifier.height(24.dp))
        Button(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth().height(56.dp)) {
            Text(stringResource(R.string.open_settings), fontSize = 18.sp)
        }
        Spacer(Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.footer),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 14.sp,
        )
    }
}

@Composable
private fun SaverBanner(onDismiss: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 24.dp)
            .background(Amber, RoundedCornerShape(20.dp))
            .padding(start = 20.dp, top = 14.dp, end = 8.dp, bottom = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.banner_title),
                color = Night,
                fontSize = 21.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(text = stringResource(R.string.banner_text), color = Night, fontSize = 17.sp)
        }
        TextButton(onClick = onDismiss) {
            Text(
                text = stringResource(R.string.banner_dismiss),
                color = Night,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
private fun StatusCard(saverOn: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(24.dp))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(R.string.status_label),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontSize = 18.sp,
        )
        Text(
            text = stringResource(if (saverOn) R.string.status_on else R.string.status_off),
            color = if (saverOn) Amber else Mint,
            fontSize = 72.sp,
            fontWeight = FontWeight.Black,
        )
        Text(
            text = stringResource(if (saverOn) R.string.hint_on else R.string.hint_off),
            color = MaterialTheme.colorScheme.onSurface,
            fontSize = 18.sp,
        )
    }
}

@Preview
@Composable
private fun SaverOnPreview() {
    SaverBannerTheme {
        SlowAppScreen(BannerState(saverOn = true), onDismiss = {}, onOpenSettings = {})
    }
}
