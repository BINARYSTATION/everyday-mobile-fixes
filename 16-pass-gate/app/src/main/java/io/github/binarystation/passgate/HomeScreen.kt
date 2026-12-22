package io.github.binarystation.passgate

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HomeScreen(name: String, fixed: Boolean) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .testTag("home_screen"),
    ) {
        Text(
            text = stringResource(R.string.home_title),
            fontSize = 56.sp,
            fontWeight = FontWeight.Black,
            color = Pine,
        )
        Spacer(Modifier.height(12.dp))
        PassCard(name = name)
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.home_hint),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = Pine,
        )
        Text(
            text = stringResource(if (fixed) R.string.mode_after else R.string.mode_before),
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = if (fixed) Pine else Bad,
        )
    }
}

@Composable
private fun PassCard(name: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Pine)
            .padding(24.dp),
    ) {
        Text(stringResource(R.string.gym_name), fontSize = 18.sp, color = Color.White)
        Text(
            text = stringResource(R.string.pass_kind),
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            color = Lime,
        )
        Spacer(Modifier.height(16.dp))
        Text(name, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = Color.White)
        Spacer(Modifier.height(16.dp))
        Barcode()
        Text(stringResource(R.string.pass_number), fontSize = 16.sp, color = Color.White)
    }
}

/** Decoration only: it does not encode anything. */
@Composable
private fun Barcode() {
    val widths = listOf(3, 1, 2, 1, 1, 3, 2, 1, 3, 1, 2, 2, 1, 3, 1, 1, 2, 3, 1, 2)
    Canvas(
        Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .height(56.dp)
            .background(Color.White)
            .padding(8.dp),
    ) {
        // Every bar is followed by a gap of one unit.
        val unit = size.width / (widths.sum() + widths.size - 1)
        var x = 0f
        widths.forEach { width ->
            drawRect(Color.Black, topLeft = Offset(x, 0f), size = Size(width * unit, size.height))
            x += (width + 1) * unit
        }
    }
}
