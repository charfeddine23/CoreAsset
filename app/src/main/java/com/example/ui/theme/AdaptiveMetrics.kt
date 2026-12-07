package com.example.ui.theme

import android.util.TypedValue
import androidx.annotation.DimenRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class AdaptiveWidthClass {
    COMPACT,
    MEDIUM,
    EXPANDED;

    companion object {
        fun fromWidth(width: Dp): AdaptiveWidthClass = when {
            width < 600.dp -> COMPACT
            width < 840.dp -> MEDIUM
            else -> EXPANDED
        }
    }
}

/**
 * Reads an sp-based <dimen> resource without losing exact scalable sp units,
 * so Compose preserves both sw600dp/sw720dp resource scaling and system fontScale.
 */
@Composable
fun spResource(@DimenRes id: Int): TextUnit {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    return remember(id, configuration.smallestScreenWidthDp, configuration.screenLayout) {
        val typedValue = TypedValue()
        context.resources.getValue(id, typedValue, true)
        TypedValue.complexToFloat(typedValue.data).sp
    }
}
