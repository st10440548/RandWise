package com.randwise.app.data.repository

import android.content.Context
import android.util.Log
import at.favre.lib.crypto.bcrypt.BCrypt
import com.randwise.app.data.db.AppDatabase
import com.randwise.app.data.model.*

/**
 * Single repository that exposes all database operations to ViewModels.
 * Keeps business logic (hashing, validation) out of the UI layer.
 * Author: RandWise
 * Reference: Android Architecture Components — https://developer.android.com/topic/architecture
 */
class AppRepository(context: Context) {

    private val TAG = "AppRepository"

    private val db           = AppDatabase.getInstance(context)
    private val userDao      = db.userDao()
    private val categoryDao  = db.categoryDao()
    private val expenseDao   = db.expenseDao()
    private val budgetDao    = db.budgetGoalDao()

    // ── User / Auth ───────────────────────────────────────────────────────────

    /**
     * Register a new user. Hashes the password with BCrypt before storage.
     * @return the new user's ID, or -1 if the username is already taken.
     */
    suspend fun registerUser(username: String, password: String, displayName: String): Long {
        Log.d(TAG, "Attempting to register user: $username")
        // Validate uniqueness
        if (userDao.countByUsername(username.trim()) > 0) {
            Log.w(TAG, "Registration failed — username already exists: $username")
            return -1L
        }
        val hash = BCrypt.withDefaults().hashToString(12, password.toCharArray())
        val id = userDao.insert(User(username = username.trim(), passwordHash = hash, displayName = displayName.trim()))
        Log.i(TAG, "Registered user id=$id username=$username")
        seedDefaultCategories(id)
        return id
    }

    /**
     * Attempt login. Verifies BCrypt hash.
     * @return the User on success, null on failure.
     */
    suspend fun login(username: String, password: String): User? {
        Log.d(TAG, "Login attempt for: $username")
        val user = userDao.findByUsername(username.trim()) ?: run {
            Log.w(TAG, "Login failed — user not found: $username")
            return null
        }
        val result = BCrypt.verifyer().verify(password.toCharArray(), user.passwordHash)
        return if (result.verified) {
            Log.i(TAG, "Login successful for userId=${user.id}")
            user
        } else {
            Log.w(TAG, "Login failed — incorrect password for: $username")
            null
        }
    }

    suspend fun getUserById(id: Long): User? = userDao.findById(id)

    // ── Categories ────────────────────────────────────────────────────────────

    /** Seed a set of default categories when a new user registers */
    private suspend fun seedDefaultCategories(userId: Long) {
        val defaults = listOf(
            Category(userId = userId, name = "Groceries",     colour = "#4CAF50", iconName = "ic_cart"),
            Category(userId = userId, name = "Petrol",        colour = "#FF9800", iconName = "ic_local_gas_station"),
            Category(userId = userId, name = "Transport",     colour = "#2196F3", iconName = "ic_directions_car"),
            Category(userId = userId, name = "Entertainment", colour = "#9C27B0", iconName = "ic_movie"),
            Category(userId = userId, name = "Utilities",     colour = "#00BCD4", iconName = "ic_bolt"),
            Category(userId = userId, name = "Dining Out",    colour = "#F44336", iconName = "ic_restaurant"),
            Category(userId = userId, name = "Data / Airtime",colour = "#3F51B5", iconName = "ic_phone"),
            Category(userId = userId, name = "Health",        colour = "#E91E63", iconName = "ic_favorite"),
        )
        defaults.forEach { categoryDao.insert(it) }
        Log.d(TAG, "Seeded ${defaults.size} default categories for userId=$userId")
    }

    fun observeCategories(userId: Long) = categoryDao.observeByUser(userId)
    suspend fun getCategories(userId: Long) = categoryDao.getByUser(userId)
    suspend fun getCategoryById(id: Long) = categoryDao.getById(id)
    suspend fun insertCategory(category: Category) = categoryDao.insert(category)
    suspend fun updateCategory(category: Category) = categoryDao.update(category)
    suspend fun deleteCategory(category: Category) = categoryDao.delete(category)

    // ── Expenses ──────────────────────────────────────────────────────────────

    fun observeExpenses(userId: Long, from: Long, to: Long) =
        expenseDao.observeByPeriod(userId, from, to)

    suspend fun getExpenses(userId: Long, from: Long, to: Long) =
        expenseDao.getByPeriod(userId, from, to)

    suspend fun insertExpense(expense: Expense): Long {
        val id = expenseDao.insert(expense)
        Log.d(TAG, "Inserted expense id=$id amount=${expense.amountCents}c")
        return id
    }

    suspend fun updateExpense(expense: Expense) = expenseDao.update(expense)
    suspend fun deleteExpense(expense: Expense) = expenseDao.delete(expense)
    suspend fun getExpenseById(id: Long) = expenseDao.getById(id)

    suspend fun getCategorySpends(userId: Long, from: Long, to: Long) =
        expenseDao.getCategorySpends(userId, from, to)

    suspend fun getTotalSpent(userId: Long, from: Long, to: Long) =
        expenseDao.getTotalCents(userId, from, to)

    fun observeTotalSpent(userId: Long, from: Long, to: Long) =
        expenseDao.observeTotalCents(userId, from, to)

    // ── Budget Goals ──────────────────────────────────────────────────────────

    suspend fun saveBudgetGoal(goal: BudgetGoal): Long {
        // Upsert: check if one already exists and update if so
        val existing = budgetDao.getForMonth(goal.userId, goal.month, goal.year)
        return if (existing != null) {
            budgetDao.update(goal.copy(id = existing.id))
            existing.id
        } else {
            budgetDao.insert(goal)
        }
    }

    suspend fun getBudgetGoal(userId: Long, month: Int, year: Int) =
        budgetDao.getForMonth(userId, month, year)

    fun observeBudgetGoal(userId: Long, month: Int, year: Int) =
        budgetDao.observeForMonth(userId, month, year)
}
