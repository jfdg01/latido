package com.nikashitsa.polar_alert_android.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.nikashitsa.polar_alert_android.R

private const val DEMO_TAPS = 5
private const val DEMO_TAP_GAP_MS = 1000L

@Composable
fun Brand(onDemo: () -> Unit) {
    var taps by remember { mutableIntStateOf(0) }
    var lastTapAt by remember { mutableLongStateOf(0L) }
    Image(
        painter = painterResource(R.drawable.brand),
        contentDescription = stringResource(R.string.app_name),
        modifier = Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null,
        ) {
            val now = System.currentTimeMillis()
            taps = if (now - lastTapAt <= DEMO_TAP_GAP_MS) taps + 1 else 1
            lastTapAt = now
            if (taps >= DEMO_TAPS) {
                taps = 0
                onDemo()
            }
        },
    )
}
