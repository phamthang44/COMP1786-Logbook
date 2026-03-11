package com.thang.expensetracker.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.thang.expensetracker.data.model.Expense
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for the [Expense] table.
 *
 * All read operations return a [Flow] so the UI layer is automatically
 * notified whenever the underlying data changes (reactive reads).
 * Write operations are `suspend` functions to be called from a coroutine.
 */
@Dao
interface ExpenseDao {
    /** Observe all expenses ordered by most-recently added first. */
    @Query("SELECT * FROM expenses ORDER BY id DESC")
    fun getAllExpenses(): Flow<List<Expense>>
    /** Insert a new expense; replaces on primary-key conflict. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: Expense)
    /** Update an existing expense matched by its [Expense.id]. */
    @Update
    suspend fun updateExpense(expense: Expense)
    /** Delete the given expense from the database. */
    @Delete
    suspend fun deleteExpense(expense: Expense)
}
