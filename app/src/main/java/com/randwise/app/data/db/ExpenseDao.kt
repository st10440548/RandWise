package com.randwise.app.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.randwise.app.data.model.CategorySpend
import com.randwise.app.data.model.Expense

/**
 * Data Access Object for Expense operations.
 * Supports date-range queries for the expense list and reports screens.
 * Author: RandWise
 */
@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(expense: Expense): Long

    @Update
    suspend fun update(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    /**
     * Observe all expenses for a user within a date range.
     * Used on the Expense List screen with the period filter.
     * [fromMillis] and [toMillis] are epoch ms for the start and end of the selected period.
     */
    @Query("""
        SELECT * FROM expenses 
        WHERE userId = :userId 
          AND dateMillis >= :fromMillis 
          AND dateMillis <= :toMillis 
        ORDER BY dateMillis DESC, createdAt DESC
    """)
    fun observeByPeriod(userId: Long, fromMillis: Long, toMillis: Long): LiveData<List<Expense>>

    /**
     * One-shot query — same as above but suspendable (used for exports / tests).
     */
    @Query("""
        SELECT * FROM expenses 
        WHERE userId = :userId 
          AND dateMillis >= :fromMillis 
          AND dateMillis <= :toMillis 
        ORDER BY dateMillis DESC
    """)
    suspend fun getByPeriod(userId: Long, fromMillis: Long, toMillis: Long): List<Expense>

    /**
     * Aggregate total spent per category for a given period.
     * Used on the Reports screen to build the donut chart and category table.
     */
    @Query("""
        SELECT e.categoryId, 
               COALESCE(c.name, 'Uncategorised') AS categoryName,
               COALESCE(c.colour, '#9E9E9E')     AS categoryColour,
               SUM(e.amountCents)                AS totalCents
        FROM expenses e
        LEFT JOIN categories c ON e.categoryId = c.id
        WHERE e.userId = :userId
          AND e.dateMillis >= :fromMillis
          AND e.dateMillis <= :toMillis
        GROUP BY e.categoryId
        ORDER BY totalCents DESC
    """)
    suspend fun getCategorySpends(
        userId: Long, fromMillis: Long, toMillis: Long
    ): List<CategorySpend>

    /**
     * Total amount spent in a period — used for the budget progress bar.
     */
    @Query("""
        SELECT COALESCE(SUM(amountCents), 0) FROM expenses
        WHERE userId = :userId
          AND dateMillis >= :fromMillis
          AND dateMillis <= :toMillis
    """)
    suspend fun getTotalCents(userId: Long, fromMillis: Long, toMillis: Long): Long

    /** LiveData total so the dashboard header updates in real time */
    @Query("""
        SELECT COALESCE(SUM(amountCents), 0) FROM expenses
        WHERE userId = :userId
          AND dateMillis >= :fromMillis
          AND dateMillis <= :toMillis
    """)
    fun observeTotalCents(userId: Long, fromMillis: Long, toMillis: Long): LiveData<Long>

    @Query("SELECT * FROM expenses WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Expense?
}
