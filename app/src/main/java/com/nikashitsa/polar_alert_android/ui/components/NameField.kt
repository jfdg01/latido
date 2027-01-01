package com.nikashitsa.polar_alert_android.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.nikashitsa.polar_alert_android.ui.theme.Colors

@Composable
fun NameField(
    value: String,
    setValue: (String) -> Unit,
    label: String,
    maxLength: Int,
    placeholder: String = "",
    selectOnFocus: Boolean = false,
    textAlign: TextAlign = TextAlign.End,
    modifier: Modifier = Modifier.width(150.dp),
) {
    var focused by remember { mutableStateOf(false) }
    var field by remember { mutableStateOf(TextFieldValue(value)) }
    LaunchedEffect(value, focused) {
        if (!focused) field = TextFieldValue(value)
    }
    LaunchedEffect(focused) {
        if (focused && selectOnFocus) field = field.copy(selection = TextRange(0, field.text.length))
    }
    val focusManager = LocalFocusManager.current
    val style = LocalTextStyle.current.copy(color = Colors.White, textAlign = textAlign)

    Column(modifier = modifier) {
        BasicTextField(
            value = field,
            onValueChange = { new ->
                val changed = new.text != field.text
                field = new.copy(text = new.text.take(maxLength))
                if (changed) setValue(field.text)
            },
            singleLine = true,
            textStyle = style,
            cursorBrush = SolidColor(Colors.White),
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            decorationBox = { innerTextField ->
                Box(Modifier.fillMaxWidth(), propagateMinConstraints = true) {
                    if (field.text.isEmpty()) Text(placeholder, style = style.copy(color = Colors.White.copy(alpha = 0.4f)))
                    innerTextField()
                }
            },
            modifier = Modifier
                .semantics { contentDescription = label }
                .onFocusChanged { focused = it.isFocused },
        )
        HorizontalDivider(color = Colors.White)
    }
}
