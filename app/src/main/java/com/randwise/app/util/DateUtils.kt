package com.randwise.app.util

import java.text.SimpleDateFormat
import java.util.*

/**
 * Date and period helper utilities.
 * All methods use Calendar to compute epoch-ms boundaries for Room queries.
 * Author: RandWise
 */
object DateUtils {

    val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
    val timeFormat    = SimpleDateFormat("HH:mm", Locale.getDefault())
    val dbFormat      = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    /** Returns epoch ms for midnight (00:00:00.000) on the given date */
    fun startOfDay(cal: Calendar): Long {
        return cal.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    /** Returns epoch ms for 23:59:59.999 on the given date */
    fun endOfDay(cal: Calendar): Long {
        return cal.apply {
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    /** Start of the current month */
    fun startOfMonth(year: Int = -1, month: Int = -1): Long {
        val cal = Calendar.getInstance().apply {
            if (year > 0) set(Calendar.YEAR, year)
            if (month > 0) set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, 1)
        }
        return startOfDay(cal)
    }

    /** End of the current month */
    fun endOfMonth(year: Int = -1, month: Int = -1): Long {
        val cal = Calendar.getInstance().apply {
            if (year > 0) set(Calendar.YEAR, year)
            if (month > 0) set(Calendar.MONTH, month - 1)
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
        }
        return endOfDay(cal)
    }

    fun currentMonth(): Int = Calendar.getInstance().get(Calendar.MONTH) + 1
    fun currentYear(): Int  = Calendar.getInstance().get(Calendar.YEAR)

    /** Format epoch ms to a human-readable date string */
    fun formatDate(millis: Long): String = displayFormat.format(Date(millis))

    /** Format epoch ms to a day+month label for charts (e.g. "15 Mar") */
    fun formatShortDate(millis: Long): String =
        SimpleDateFormat("dd MMM", Locale.getDefault()).format(Date(millis))
}
