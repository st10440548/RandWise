package com.randwise.app.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.randwise.app.data.model.BudgetGoal

/**
 * Data Access Object for BudgetGoal operations.
 * Author: RandWise
 */
@Dao
interface BudgetGoalDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: BudgetGoal): Long

    @Update
    suspend fun update(goal: BudgetGoal)

    /** Fetch the goal for a specific user/month/year — returns null if not set */
    @Query("""
        SELECT * FROM budget_goals 
        WHERE userId = :userId AND month = :month AND year = :year 
        LIMIT 1
    """)
    suspend fun getForMonth(userId: Long, month: Int, year: Int): BudgetGoal?

    /** Observe the current month's goal for reactive UI updates */
    @Query("""
        SELECT * FROM budget_goals 
        WHERE userId = :userId AND month = :month AND year = :year 
        LIMIT 1
    """)
    fun observeForMonth(userId: Long, month: Int, year: Int): LiveData<BudgetGoal?>
}
