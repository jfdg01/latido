package com.nikashitsa.polar_alert_android.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.ButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp

object Colors {
    val White = Color(0xFFFEFFFF)
    val Black = Color(0xFF121212)
    val Gray = Color(0xFF242424)
    val Red = Color(0xFFFF0000)
    val Connected = Color(0xFF5FD38D)
    val Disconnected = Color(0xFFFF7070)
    val Warning = Color(0xFFFFAB5E)
    val Muted = Color(0xFFB9B9B9)

    val Zones = listOf(
        Color(0xFF3987E5),
        Color(0xFF0F8A5F),
        Color(0xFFBD9A00),
        Color(0xFFC94A1A),
        Color(0xFFA83AC0),
    )
    val NoZone = Color(0xFF6B6B6B)

    val Transparent = Color.Transparent

    val Button = ButtonColors(
        containerColor = Colors.White,
        disabledContainerColor = Colors.White,
        contentColor = Colors.Black,
        disabledContentColor = Colors.Black
    )
    val TransparentButton = ButtonColors(
        containerColor = Colors.Transparent,
        disabledContainerColor = Colors.Transparent,
        contentColor = Colors.Transparent,
        disabledContentColor = Colors.Transparent
    )
    var LinkButton = ButtonColors(
        containerColor = Colors.Transparent,
        disabledContainerColor = Colors.Transparent,
        contentColor = Colors.White,
        disabledContentColor = Colors.White
    )
}

@Preview
@Composable
fun ColorsPreview() {
    val rect: @Composable (Color) -> Unit = { color ->
        Box(
            modifier = Modifier
                .size(50.dp)
                .background(color)
        )
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Colors.Black)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(all = 16.dp),
    ) {
        rect(Colors.White)
        rect(Colors.Black)
        rect(Colors.Gray)
        rect(Colors.Red)
    }
}