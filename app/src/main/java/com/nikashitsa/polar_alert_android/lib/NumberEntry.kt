package com.nikashitsa.polar_alert_android.lib

fun numberIn(range: IntRange, text: String): Int? = text.toIntOrNull()?.takeIf { it in range }

fun isWrongNumber(text: String, range: IntRange, editing: Boolean): Boolean =
    text.isNotEmpty() && numberIn(range, text) == null &&
        (!editing || range.none { it.toString().startsWith(text) })
