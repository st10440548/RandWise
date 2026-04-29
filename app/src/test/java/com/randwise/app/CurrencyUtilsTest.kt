package com.randwise.app

import com.randwise.app.util.CurrencyUtils
import org.junit.Assert.*
import org.junit.Test

/**
 * Unit tests for CurrencyUtils.
 * These run on the JVM — no Android emulator needed.
 * Author: RandWise
 */
class CurrencyUtilsTest {

    @Test
    fun `randsToCents converts valid string correctly`() {
        val cents = CurrencyUtils.randsToCents("245.50")
        assertEquals(24550L, cents)
    }

    @Test
    fun `randsToCents handles whole rands`() {
        val cents = CurrencyUtils.randsToCents("100")
        assertEquals(10000L, cents)
    }

    @Test
    fun `randsToCents returns null for empty string`() {
        val cents = CurrencyUtils.randsToCents("")
        assertNull(cents)
    }

    @Test
    fun `randsToCents returns null for negative amount`() {
        val cents = CurrencyUtils.randsToCents("-50")
        assertNull(cents)
    }

    @Test
    fun `randsToCents returns null for non-numeric string`() {
        val cents = CurrencyUtils.randsToCents("abc")
        assertNull(cents)
    }

    @Test
    fun `randsToCents handles comma decimal separator`() {
        val cents = CurrencyUtils.randsToCents("150,99")
        assertEquals(15099L, cents)
    }

    @Test
    fun `centsToRands converts correctly`() {
        val rands = CurrencyUtils.centsToRands(24550L)
        assertEquals(245.50, rands, 0.001)
    }

    @Test
    fun `centsToRands handles zero`() {
        val rands = CurrencyUtils.centsToRands(0L)
        assertEquals(0.0, rands, 0.001)
    }

    @Test
    fun `formatCents produces non-empty string`() {
        val formatted = CurrencyUtils.formatCents(10000L)
        assertTrue(formatted.isNotBlank())
        assertTrue(formatted.contains("100"))
    }

    @Test
    fun `randsToCents zero amount`() {
        val cents = CurrencyUtils.randsToCents("0")
        assertEquals(0L, cents)
    }
}
