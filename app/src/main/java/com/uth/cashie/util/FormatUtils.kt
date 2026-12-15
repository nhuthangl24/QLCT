package com.uth.cashie.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Locale
import kotlin.math.abs

/**
 * Tiện ích định dạng tiền tệ, ngày tháng và trục biểu đồ.
 */
object FormatUtils {

    private val symbols = DecimalFormatSymbols(Locale.US).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    fun formatVND(amount: Long, currency: String = "VND"): String {
        val formatter = DecimalFormat("#,###", symbols)
        val suffix = if (currency == "USD") "$" else "đ"
        val formatted = formatter.format(abs(amount))
        return if (amount < 0) "-$formatted$suffix" else "$formatted$suffix"
    }

    fun formatSigned(amount: Long, currency: String = "VND"): String {
        val formatter = DecimalFormat("#,###", symbols)
        val suffix = if (currency == "USD") "$" else "đ"
        val formatted = formatter.format(abs(amount))
        return when {
            amount > 0 -> "+$formatted$suffix"
            amount < 0 -> "-$formatted$suffix"
            else -> "0$suffix"
        }
    }

    fun formatCompactAxis(value: Float): String = when {
        value >= 1_000_000f -> {
            val m = value / 1_000_000f
            if (m % 1f == 0f) "${m.toInt()}M" else String.format(Locale.US, "%.1fM", m)
        }
        value >= 1_000f -> "${(value / 1_000f).toInt()}K"
        else -> value.toInt().toString()
    }

    fun formatDateDisplay(yyyyMmDd: String): String = try {
        val input = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val output = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val parsed = input.parse(yyyyMmDd)
        if (parsed != null) output.format(parsed) else yyyyMmDd
    } catch (_: Exception) {
        yyyyMmDd
    }
}
