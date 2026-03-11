package com.thang.expensetracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity representing a single expense entry.
 *
 * The [category] field stores the [ExpenseCategory.displayName] string so the
 * database stays human-readable and does not require a type converter.
 */
@Entity(tableName = "expenses")
data class Expense(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val amount: Double,
    val date: String,
    val category: String
)
