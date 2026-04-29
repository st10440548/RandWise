package com.randwise.app.data.db

import androidx.lifecycle.LiveData
import androidx.room.*
import com.randwise.app.data.model.Category

/**
 * Data Access Object for Category CRUD operations.
 * LiveData return types allow the UI to reactively update when categories change.
 * Author: RandWise
 */
@Dao
interface CategoryDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(category: Category): Long

    @Update
    suspend fun update(category: Category)

    @Delete
    suspend fun delete(category: Category)

    /** Observe all categories for a given user — updates the UI automatically */
    @Query("SELECT * FROM categories WHERE userId = :userId ORDER BY name ASC")
    fun observeByUser(userId: Long): LiveData<List<Category>>

    /** One-shot fetch — used in ViewModels that need a suspend query */
    @Query("SELECT * FROM categories WHERE userId = :userId ORDER BY name ASC")
    suspend fun getByUser(userId: Long): List<Category>

    @Query("SELECT * FROM categories WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): Category?

    /** Count of categories for a user — used to seed defaults on first run */
    @Query("SELECT COUNT(*) FROM categories WHERE userId = :userId")
    suspend fun countByUser(userId: Long): Int
}
