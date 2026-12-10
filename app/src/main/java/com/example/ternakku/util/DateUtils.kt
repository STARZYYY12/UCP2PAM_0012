package com.example.ternakku.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateUtils {
    private val longDateFormatter = DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale("id", "ID"))
    private val isoFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    fun format(date: LocalDate?): String {
        return date?.format(longDateFormatter) ?: "-"
    }

    fun parseOrNull(value: String?): LocalDate? {
        if (value.isNullOrBlank()) return null
        return runCatching { LocalDate.parse(value, isoFormatter) }.getOrNull()
    }

    fun isValidIsoDate(value: String): Boolean {
        return runCatching { LocalDate.parse(value, isoFormatter) }.isSuccess
    }
}
