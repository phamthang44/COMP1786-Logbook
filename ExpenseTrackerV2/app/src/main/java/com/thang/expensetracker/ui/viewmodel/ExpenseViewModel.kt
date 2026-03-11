package com.thang.expensetracker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.thang.expensetracker.data.database.ExpenseDatabase
import com.thang.expensetracker.data.model.Expense
import com.thang.expensetracker.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel that bridges the UI layer with the data/repository layer.
 *
 * - Exposes a [StateFlow] of all expenses so the Compose UI recomposes
 *   automatically whenever the database changes.
 * - Provides [addExpense], [updateExpense], and [deleteExpense] functions
 *   that delegate to the repository inside a coroutine scope, keeping
 *   the UI layer free from threading concerns.
 *
 * Follows the **Single Responsibility Principle**: this class only manages
 * the lifecycle-aware flow of expense data — it does NOT contain validation
 * logic or UI state (those live in the composable screen).
 */
class ExpenseViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ExpenseRepository

    /** Observable list of all expenses, updated reactively from Room. */
    val allExpenses: StateFlow<List<Expense>>

    init {
        val dao = ExpenseDatabase.getInstance(application).expenseDao()
        repository = ExpenseRepository(dao)
        allExpenses = repository.allExpenses.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
    }

    // ── Public write operations ──────────────────────────────────

    fun addExpense(name: String, amount: Double, date: String, category: String) {
        viewModelScope.launch {
            repository.insert(
                Expense(
                    name = name,
                    amount = amount,
                    date = date,
                    category = category
                )
            )
        }
    }

    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            repository.update(expense)
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            repository.delete(expense)
        }
    }
}
