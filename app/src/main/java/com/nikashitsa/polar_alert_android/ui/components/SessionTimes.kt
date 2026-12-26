package com.nikashitsa.polar_alert_android.ui.components

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.nikashitsa.polar_alert_android.R
import com.nikashitsa.polar_alert_android.ui.theme.Fonts

@Composable
fun SessionTimes(inRangeSeconds: Long, totalSeconds: Long) {
    Row(modifier = Modifier.fillMaxWidth()) {
        LabeledTime(stringResource(R.string.time_in_range), inRangeSeconds, Modifier.weight(1f))
        LabeledTime(stringResource(R.string.time_total), totalSeconds, Modifier.weight(1f))
    }
}

@Composable
private fun LabeledTime(label: String, seconds: Long, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = Fonts.textMd, textAlign = TextAlign.Center)
        Text(DateUtils.formatElapsedTime(seconds), style = Fonts.textXlBold)
    }
}
