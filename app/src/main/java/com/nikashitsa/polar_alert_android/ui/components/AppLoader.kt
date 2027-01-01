package com.nikashitsa.polar_alert_android.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.nikashitsa.polar_alert_android.ui.theme.Colors

@Composable
fun AppLoader() {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(56.dp)) {
        CircularProgressIndicator(
            modifier = Modifier.size(32.dp),
            color = Colors.White,
            strokeWidth = 2.dp,
        )
    }
}

@Preview
@Composable
fun AppLoaderPreview() {
    AppLoader()
}
