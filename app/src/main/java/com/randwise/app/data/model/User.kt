package com.randwise.app.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a registered user in the RandWise app.
 * Passwords are stored as BCrypt hashes — never plain text.
 * Author: RandWise
 * Reference: Android Room documentation https://developer.android.com/training/data-storage/room
 */
@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class User(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** Unique username chosen at registration */
    val username: String,

    /** BCrypt hash of the user's password */
    val passwordHash: String,

    /** Display name shown in the UI */
    val displayName: String,

    /** Timestamp when the account was created (epoch ms) */
    val createdAt: Long = System.currentTimeMillis()
)
