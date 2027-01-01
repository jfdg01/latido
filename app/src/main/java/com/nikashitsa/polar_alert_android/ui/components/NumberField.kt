package com.nikashitsa.polar_alert_android.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.nikashitsa.polar_alert_android.lib.isWrongNumber
import com.nikashitsa.polar_alert_android.lib.numberIn
import com.nikashitsa.polar_alert_android.ui.theme.Colors

class NumberEntry(private val range: IntRange, typed: String? = null) {
    var typed by mutableStateOf(typed)
    var focused by mutableStateOf(false)
    val focusRequester = FocusRequester()

    val isWrong get() = typed?.let { isWrongNumber(it, range, focused) } ?: false

    fun text(saved: Int?) = typed ?: saved?.toString().orEmpty()
    fun number(saved: Int?) = numberIn(range, text(saved))
}

@Composable
fun rememberNumberEntry(range: IntRange): NumberEntry =
    rememberSaveable(saver = Saver({ it.typed }, { NumberEntry(range, it) })) { NumberEntry(range) }

fun Modifier.fitText(text: String) =
    width(IntrinsicSize.Max).widthIn(min = if (text.isEmpty()) 56.dp else 0.dp)

@Composable
fun NumberField(
    entry: NumberEntry,
    saved: Int?,
    label: String,
    onType: () -> Unit,
    warn: Boolean = entry.isWrong,
    placeholder: String = "",
) {
    val text = entry.text(saved)
    var field by remember { mutableStateOf(TextFieldValue(text)) }
    LaunchedEffect(entry.focused) {
        if (entry.focused) field = TextFieldValue(text, selection = TextRange(0, text.length))
    }
    val focusManager = LocalFocusManager.current
    val color = if (warn) Colors.Warning else Colors.White
    val style = LocalTextStyle.current.copy(color = color)

    Column(modifier = Modifier.fitText(text)) {
        BasicTextField(
            value = field.copy(text = text),
            onValueChange = { new ->
                field = new
                if (new.text != entry.text(saved)) {
                    entry.typed = new.text.take(3)
                    onType()
                }
            },
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(Colors.White),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            decorationBox = { innerTextField ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    if (text.isEmpty()) Text(placeholder, style = style.copy(color = Colors.Muted))
                    innerTextField()
                }
            },
            modifier = Modifier
                .semantics { contentDescription = label }
                .focusRequester(entry.focusRequester)
                .onFocusChanged {
                    if (entry.focused && !it.isFocused && entry.typed?.isEmpty() == true) entry.typed = null
                    entry.focused = it.isFocused
                },
        )
        HorizontalDivider(color = color)
    }
}
