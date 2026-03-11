package com.thang.expensetracker.data.repository

import com.thang.expensetracker.data.dao.ExpenseDao
import com.thang.expensetracker.data.model.Expense
import kotlinx.coroutines.flow.Flow

/**
 * Repository that acts as a single source of truth for expense data.
 *
 * This layer abstracts the data source (Room DAO) from the ViewModel,
 * following the **Dependency Inversion Principle** — the ViewModel depends
 * on the repository interface, not on Room directly.
 */
class ExpenseRepository(private val expenseDao: ExpenseDao) {

    /** Reactive stream of all expenses, automatically updated on DB changes. */
    val allExpenses: Flow<List<Expense>> = expenseDao.getAllExpenses()

    /** Insert a new expense into the database. */
    suspend fun insert(expense: Expense) {
        expenseDao.insertExpense(expense)
    }

    /** Update an existing expense in the database. */
    suspend fun update(expense: Expense) {
        expenseDao.updateExpense(expense)
    }

    /** Delete an expense from the database. */
    suspend fun delete(expense: Expense) {
        expenseDao.deleteExpense(expense)
    }
}
