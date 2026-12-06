package com.example.domain

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.roundToInt

object DateUtils {
    private val witaZone: TimeZone = TimeZone.getTimeZone("Asia/Makassar")
    private val idLocale = Locale("id", "ID")

    private fun dateFormat(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
            timeZone = witaZone
        }
    }

    fun getTodayWita(): String {
        return dateFormat().format(Calendar.getInstance(witaZone).time)
    }

    fun addDays(dateStr: String, days: Int): String {
        return try {
            val fmt = dateFormat()
            val parsed = fmt.parse(dateStr) ?: return dateStr
            val cal = Calendar.getInstance(witaZone).apply {
                time = parsed
                add(Calendar.DAY_OF_YEAR, days)
            }
            fmt.format(cal.time)
        } catch (_: Exception) {
            dateStr
        }
    }

    fun diffDays(date1Str: String, date2Str: String): Int {
        return try {
            val fmt = dateFormat()
            val d1 = fmt.parse(date1Str)?.time ?: return 0
            val d2 = fmt.parse(date2Str)?.time ?: return 0
            ((d1 - d2).toDouble() / (1000.0 * 60.0 * 60.0 * 24.0)).roundToInt()
        } catch (_: Exception) {
            0
        }
    }

    fun formatIndonesianDay(dateStr: String, index: Int): String {
        if (index == 0) return "Hari Ini"
        return try {
            val fmt = dateFormat()
            val parsed = fmt.parse(dateStr) ?: return dateStr
            val displayFmt = SimpleDateFormat("EEEE, d MMM", idLocale).apply {
                timeZone = witaZone
            }
            displayFmt.format(parsed)
        } catch (_: Exception) {
            dateStr
        }
    }
}
