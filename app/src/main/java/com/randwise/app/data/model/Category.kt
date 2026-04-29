package com.randwise.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Represents a user-defined expense category (e.g. Groceries, Petrol).
 * Each category belongs to a specific user and has a display colour and icon name.
 * Author: RandWise
 */
@Entity(
    tableName = "categories",
    foreignKeys = [ForeignKey(
        entity = User::class,
        parentColumns = ["id"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("userId")]
)
data class Category(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    /** The owning user's ID */
    val userId: Long,

    /** User-visible name for the category */
    val name: String,

    /** Hex colour string e.g. "#00BCD4" used for charts and badges */
    val colour: String = "#00BCD4",

    /** Material icon name string for display in the UI */
    val iconName: String = "ic_category",

    /** Optional per-category monthly spending limit in ZAR cents (0 = no limit) */
    val monthlyLimitCents: Long = 0L
)
