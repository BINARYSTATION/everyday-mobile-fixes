package io.github.binarystation.cartcount

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource

/** AFTER: Android picks "item" or "items" from res/values/strings.xml for the phone's language. */
@Composable
fun cartLine(count: Int): String =
    when (val message = CartMessage.of(count)) {
        CartMessage.Empty -> stringResource(R.string.cart_empty)
        is CartMessage.Items -> pluralStringResource(
            R.plurals.cart_items, message.count, message.count
        )
    }
