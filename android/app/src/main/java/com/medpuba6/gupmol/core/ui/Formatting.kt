package com.medpuba6.gupmol.core.ui

fun formatScore(value: Int): String {
    val raw = value.toString()
    if (raw.length <= 3) return raw
    val builder = StringBuilder()
    var count = 0
    for (index in raw.length - 1 downTo 0) {
        builder.append(raw[index])
        count++
        if (count % 3 == 0 && index > 0) {
            builder.append(',')
        }
    }
    return builder.reverse().toString()
}

fun formatPadded(value: Int, width: Int): String {
    val raw = value.toString()
    if (raw.length >= width) return raw
    return "0".repeat(width - raw.length) + raw
}
