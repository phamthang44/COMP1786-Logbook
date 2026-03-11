package com.thang.expensetracker

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen() {
    // ── State ──────────────────────────────────────────────────
    val expenses = remember { mutableStateListOf<Expense>() }
    var showDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }

    // Form fields
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }

    // Validation errors
    var nameError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }

    // ── Helper functions ───────────────────────────────────────
    fun resetForm() {
        name = ""
        amount = ""
        date = ""
        nameError = null
        amountError = null
        dateError = null
        editingExpense = null
    }

    fun openAddDialog() {
        resetForm()
        showDialog = true
    }

    fun openEditDialog(expense: Expense) {
        name = expense.name
        amount = expense.amount.toString()
        date = expense.date
        nameError = null
        amountError = null
        dateError = null
        editingExpense = expense
        showDialog = true
    }

    fun isValidDate(dateStr: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            sdf.isLenient = false
            sdf.parse(dateStr)
            true
        } catch (e: Exception) {
            false
        }
    }

    fun validateAndSave() {
        var hasError = false

        // Validate name
        if (name.isBlank()) {
            nameError = "Name cannot be empty"
            hasError = true
        } else {
            nameError = null
        }

        // Validate amount
        val parsedAmount = amount.toDoubleOrNull()
        if (parsedAmount == null || parsedAmount <= 0) {
            amountError = "Enter a valid positive number"
            hasError = true
        } else {
            amountError = null
        }

        // Validate date
        if (!isValidDate(date)) {
            dateError = "Enter a valid date (dd/MM/yyyy)"
            hasError = true
        } else {
            dateError = null
        }

        if (hasError) return

        if (editingExpense != null) {
            // Update existing expense
            val index = expenses.indexOfFirst { it.id == editingExpense!!.id }
            if (index != -1) {
                expenses[index] = editingExpense!!.copy(
                    name = name,
                    amount = parsedAmount!!,
                    date = date
                )
            }
        } else {
            // Add new expense
            expenses.add(
                Expense(
                    name = name,
                    amount = parsedAmount!!,
                    date = date
                )
            )
        }
        showDialog = false
        resetForm()
    }

    // ── UI ─────────────────────────────────────────────────────
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Expense Tracker") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { openAddDialog() }) {
                Icon(Icons.Default.Add, contentDescription = "Add expense")
            }
        }
    ) { innerPadding ->
        if (expenses.isEmpty()) {
            // Empty state
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No expenses yet.\nTap + to add one!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                verticalArrangement = Arrangement.spacedBy(0.dp)
            ) {
                items(expenses, key = { it.id }) { expense ->
                    ExpenseItem(
                        expense = expense,
                        onEdit = { openEditDialog(it) },
                        onDelete = { expenses.remove(it) }
                    )
                }
            }
        }
    }

    // ── Add / Edit Dialog ─────────────────────────────────────
    if (showDialog) {
        AlertDialog(
            onDismissRequest = {
                showDialog = false
                resetForm()
            },
            title = {
                Text(if (editingExpense != null) "Edit Expense" else "Add Expense")
            },
            text = {
                Column {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            nameError = null
                        },
                        label = { Text("Name") },
                        isError = nameError != null,
                        supportingText = nameError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = amount,
                        onValueChange = {
                            amount = it
                            amountError = null
                        },
                        label = { Text("Amount") },
                        isError = amountError != null,
                        supportingText = amountError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = date,
                        onValueChange = {
                            date = it
                            dateError = null
                        },
                        label = { Text("Date (dd/MM/yyyy)") },
                        isError = dateError != null,
                        supportingText = dateError?.let { { Text(it) } },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { validateAndSave() }) {
                    Text(if (editingExpense != null) "Update" else "Add")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDialog = false
                    resetForm()
                }) {
                    Text("Cancel")
                }
            }
        )
    }
}
