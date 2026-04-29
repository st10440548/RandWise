package com.randwise.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a single expense entry logged by a user.
 * Stores date, start/end times, description, amount, category, and an optional photo path.
 * Amounts are stored as ZAR cents (Long) to avoid floating-point precision errors.
 * Author: RandWise
 * Reference: Room entity documentation https://developer.android.com/reference/androidx/room/Entity
 */
@Entity(
    tableName = "expenses",
    foreignKeys = [
        ForeignKey(
            entity = User::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Category::class,
            parentColumns = ["id"],
            childColumns = ["categoryId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("userId"), Index("categoryId"), Index("dateMillis")]
)
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** Owning user */
    val userId: Long,

    /** Category this expense belongs to (nullable — may be "uncategorised") */
    val categoryId: Long?,

    /** Short description of the expense */
    val description: String,

    /** Date of the expense, stored as epoch ms (midnight of the day) */
    val dateMillis: Long,

    /** Start time stored as "HH:mm" string */
    val startTime: String,

    /** End time stored as "HH:mm" string */
    val endTime: String,

    /** Amount in ZAR cents — e.g. R 245.50 is stored as 24550 */
    val amountCents: Long,

    /** Absolute path to the receipt photo on device storage, or null */
    val photoPath: String? = null,

    /** Creation timestamp for sorting */
    val createdAt: Long = System.currentTimeMillis()
)
