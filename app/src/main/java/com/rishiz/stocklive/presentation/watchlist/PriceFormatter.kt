package com.rishiz.stocklive.presentation.watchlist

import java.util.Locale
import kotlin.math.abs

internal object PriceFormatter {
    fun price(value: Double): String = "$" + plain(value)

    /** Price without the currency sign, for the trade tape. */
    fun plain(value: Double): String =
        if (value >= 1.0) String.format(Locale.US, "%,.2f", value)
        else String.format(Locale.US, "%.4f", value)

    /** Compact label for the chart's price tag. */
    fun tag(value: Double): String =
        if (value >= 1_000.0) String.format(Locale.US, "%,.1f", value) else plain(value)

    fun change(percent: Double?): String =
        percent?.let { String.format(Locale.US, "%+.2f%%", it) } ?: "\u2014"

    fun delta(delta: Double): String {
        val sign = if (delta >= 0) "+" else "\u2212"
        val a = abs(delta)
        return sign + if (a >= 1.0) String.format(Locale.US, "%.2f", a) else String.format(Locale.US, "%.4f", a)
    }

    fun quantity(value: Double): String =
        if (value < 10.0) String.format(Locale.US, "%.3f", value) else String.format(Locale.US, "%.1f", value)
}
