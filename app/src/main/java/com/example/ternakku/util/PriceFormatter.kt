package com.example.ternakku.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object PriceFormatter {
    fun rupiah(value: Long): String {
        val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
        format.currency = Currency.getInstance("IDR")
        return format.format(value)
    }
}
