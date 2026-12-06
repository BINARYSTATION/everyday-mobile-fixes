package io.github.binarystation.nightlogo

import androidx.compose.foundation.Image
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource

/** The store logo. The store name sits next to it, so the image itself needs no description. */
@Composable
fun StoreLogo(fixed: Boolean, modifier: Modifier = Modifier) {
    if (!fixed) {
        // BEFORE: the logo is always #1C1B1F
        Image(painterResource(R.drawable.logo), null, modifier)
    } else {
        // AFTER: the theme picks the logo color
        Image(
            painterResource(R.drawable.logo), null, modifier,
            colorFilter = ColorFilter.tint(
                MaterialTheme.colorScheme.onSurface
            ),
        )
    }
}
