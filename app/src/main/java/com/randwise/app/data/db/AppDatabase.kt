package com.randwise.app.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.randwise.app.data.model.BudgetGoal
import com.randwise.app.data.model.Category
import com.randwise.app.data.model.Expense
import com.randwise.app.data.model.User

/**
 * RandWise Room database.
 * Single-instance (singleton) accessed via [getInstance].
 *
 * Version history:
 *   1 — initial schema
 *
 * Author: RandWise
 * Reference: https://developer.android.com/training/data-storage/room
 */
@Database(
    entities = [User::class, Category::class, Expense::class, BudgetGoal::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun categoryDao(): CategoryDao
    abstract fun expenseDao(): ExpenseDao
    abstract fun budgetGoalDao(): BudgetGoalDao

    companion object {
        // Volatile ensures the value is always read from main memory, not a thread's cache
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Returns the singleton database instance, creating it on first call.
         * Uses double-checked locking to prevent duplicate creation on multiple threads.
         */
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "randwise.db"
                )
                    .fallbackToDestructiveMigration() // acceptable for prototype; use proper migrations in production
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
