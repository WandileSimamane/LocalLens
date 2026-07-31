package com.example.locallens.util

import android.os.Build
import androidx.annotation.RequiresApi
import java.time.LocalDate
import java.time.format.DateTimeFormatter

object DateFormatter {
    @RequiresApi(Build.VERSION_CODES.O)
    fun getDynamicEarliestDate(daysAgo: Long = 7): String {
        val date = LocalDate.now().minusDays(daysAgo)
        return date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"))
    }
}