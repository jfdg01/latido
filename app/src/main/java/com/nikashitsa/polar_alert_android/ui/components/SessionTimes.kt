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
        LabeledValue(stringResource(R.string.time_in_range), DateUtils.formatElapsedTime(inRangeSeconds), Modifier.weight(1f))
        LabeledValue(stringResource(R.string.time_total), DateUtils.formatElapsedTime(totalSeconds), Modifier.weight(1f))
    }
}

@Composable
fun LabeledValue(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = Fonts.textMd, textAlign = TextAlign.Center)
        Text(value, style = Fonts.textXlBold)
    }
}
