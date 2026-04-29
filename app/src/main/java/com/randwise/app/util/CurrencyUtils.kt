package com.randwise.app.util

import java.text.NumberFormat
import java.util.Locale

/**
 * Utility functions for ZAR currency formatting.
 * All amounts in the database are stored as Long cents to avoid floating-point errors.
 * Author: RandWise
 */
object CurrencyUtils {

    private val zarFormat: NumberFormat by lazy {
        NumberFormat.getCurrencyInstance(Locale("en", "ZA"))
    }

    /** Convert ZAR cents (Long) to a display string e.g. 24550 → "R 245.50" */
    fun formatCents(cents: Long): String {
        val rands = cents / 100.0
        return zarFormat.format(rands)
    }

    /** Convert a rand string input (e.g. "245.50") to cents (24550L) */
    fun randsToCents(rands: String): Long? {
        return try {
            val cleaned = rands.trim().replace(",", ".")
            val value = cleaned.toDouble()
            if (value < 0) null else (value * 100).toLong()
        } catch (e: NumberFormatException) {
            null
        }
    }

    /** Convert cents to a plain rand double for SeekBar / NumberFormat usage */
    fun centsToRands(cents: Long): Double = cents / 100.0
}
