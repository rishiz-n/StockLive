package com.rishiz.stocklive.presentation.watchlist.components

import androidx.compose.ui.graphics.Path

/** Smooth Catmull-Rom curve through the first [count] points, as cubic Béziers. */
internal fun Path.catmullRom(x: FloatArray, y: FloatArray, count: Int) {
    if (count < 2) return
    moveTo(x[0], y[0])
    for (i in 0 until count - 1) {
        val i0 = if (i == 0) 0 else i - 1
        val i3 = if (i + 2 >= count) count - 1 else i + 2
        cubicTo(
            x[i] + (x[i + 1] - x[i0]) / 6f, y[i] + (y[i + 1] - y[i0]) / 6f,
            x[i + 1] - (x[i3] - x[i]) / 6f, y[i + 1] - (y[i3] - y[i]) / 6f,
            x[i + 1], y[i + 1],
        )
    }
}
