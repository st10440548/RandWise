package com.randwise.app.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.randwise.app.data.model.User

/**
 * Data Access Object for User operations.
 * Provides insert and lookup methods used during registration and login.
 * Author: RandWise
 * Reference: https://developer.android.com/reference/androidx/room/Dao
 */
@Dao
interface UserDao {

    /**
     * Insert a new user. Returns the generated row ID, or -1 on conflict.
     */
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: User): Long

    /**
     * Fetch a user by their username (used during login).
     * Returns null if no match is found.
     */
    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun findByUsername(username: String): User?

    /**
     * Fetch a user by their primary key ID.
     */
    @Query("SELECT * FROM users WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): User?

    /**
     * Check whether a username is already taken (registration validation).
     */
    @Query("SELECT COUNT(*) FROM users WHERE username = :username")
    suspend fun countByUsername(username: String): Int
}
