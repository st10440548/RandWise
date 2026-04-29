package com.randwise.app.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Stores the user's monthly budget goals.
 * Supports both a minimum (target to reach) and maximum (ceiling not to exceed) goal,
 * per month/year combination.
 * Author: RandWise
 */
@Entity(
    tableName = "budget_goals",
    foreignKeys = [ForeignKey(
        entity = User::class,
        parentColumns = ["id"],
        childColumns = ["userId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("userId")]
)
data class BudgetGoal(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val userId: Long,

    /** Calendar month (1–12) this goal applies to */
    val month: Int,

    /** Calendar year this goal applies to */
    val year: Int,

    /** Minimum spending goal in ZAR cents (e.g. essential expenses floor) */
    val minGoalCents: Long,

    /** Maximum spending goal in ZAR cents (budget ceiling) */
    val maxGoalCents: Long
)
