package com.example.mvvmdemo

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

data class Quote(
    val crypto: String,
    val fiat: String,
    val price: Double,
    val timestamp: String
) {
    fun formattedPrice(): String {
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = ' '
        }
        val pattern = if (price >= 1.0) "#,##0.00" else "#,##0.######"
        val formatted = DecimalFormat(pattern, symbols).format(price)
        return "$formatted $fiat"
    }

    fun formattedPair(): String = "$crypto ↔ $fiat"
}
