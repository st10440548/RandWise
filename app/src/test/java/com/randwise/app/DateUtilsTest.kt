package com.randwise.app

import com.randwise.app.util.DateUtils
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

/**
 * Unit tests for DateUtils.
 * Author: RandWise
 */
class DateUtilsTest {

    @Test
    fun `startOfDay sets time to midnight`() {
        val cal = Calendar.getInstance().apply {
            set(2025, Calendar.MARCH, 15, 14, 30, 0)
        }
        val start = DateUtils.startOfDay(cal)
        val result = Calendar.getInstance().apply { timeInMillis = start }

        assertEquals(0, result.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, result.get(Calendar.MINUTE))
        assertEquals(0, result.get(Calendar.SECOND))
        assertEquals(0, result.get(Calendar.MILLISECOND))
    }

    @Test
    fun `endOfDay sets time to 23-59-59-999`() {
        val cal = Calendar.getInstance().apply {
            set(2025, Calendar.MARCH, 15, 0, 0, 0)
        }
        val end = DateUtils.endOfDay(cal)
        val result = Calendar.getInstance().apply { timeInMillis = end }

        assertEquals(23, result.get(Calendar.HOUR_OF_DAY))
        assertEquals(59, result.get(Calendar.MINUTE))
        assertEquals(59, result.get(Calendar.SECOND))
        assertEquals(999, result.get(Calendar.MILLISECOND))
    }

    @Test
    fun `startOfMonth is before endOfMonth`() {
        val start = DateUtils.startOfMonth(2025, 3)
        val end   = DateUtils.endOfMonth(2025, 3)
        assertTrue(start < end)
    }

    @Test
    fun `startOfMonth day is 1`() {
        val start = DateUtils.startOfMonth(2025, 3)
        val cal   = Calendar.getInstance().apply { timeInMillis = start }
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `endOfMonth day is last day of month`() {
        val end  = DateUtils.endOfMonth(2025, 2) // Feb 2025 (non-leap)
        val cal  = Calendar.getInstance().apply { timeInMillis = end }
        assertEquals(28, cal.get(Calendar.DAY_OF_MONTH))
    }

    @Test
    fun `currentMonth returns valid month 1-12`() {
        val month = DateUtils.currentMonth()
        assertTrue(month in 1..12)
    }

    @Test
    fun `currentYear returns plausible year`() {
        val year = DateUtils.currentYear()
        assertTrue(year >= 2024)
    }

    @Test
    fun `formatDate returns non-empty string`() {
        val str = DateUtils.formatDate(System.currentTimeMillis())
        assertTrue(str.isNotBlank())
    }
}
