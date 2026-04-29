package com.randwise.app.data.model

/**
 * Holds aggregated spending data per category for the reports screen.
 * This is not a Room entity — it is a projection returned by a JOIN query.
 * Author: RandWise
 */
data class CategorySpend(
    val categoryId: Long,
    val categoryName: String,
    val categoryColour: String,
    val totalCents: Long
)
