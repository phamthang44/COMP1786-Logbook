package com.thang.expensetracker.ui.screen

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
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.thang.expensetracker.data.model.Expense
import com.thang.expensetracker.data.model.ExpenseCategory
import com.thang.expensetracker.ui.components.ExpenseItem
import com.thang.expensetracker.ui.viewmodel.ExpenseViewModel
import java.text.SimpleDateFormat
import java.util.Locale

/**
 * Main screen of the Expense Tracker app.
 *
 * Responsibilities:
 * - Observes [ExpenseViewModel.allExpenses] and renders the list.
 * - Provides an Add / Edit dialog with full input validation.
 * - Delegates all database writes to the [viewModel].
 *
 * The screen itself contains **no business logic beyond validation**,
 * keeping it aligned with the **Single Responsibility Principle**.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseScreen(viewModel: ExpenseViewModel) {

    // ── Observed state from ViewModel ───────────────────────────
    val expenses by viewModel.allExpenses.collectAsState()

    // ── Local UI state ──────────────────────────────────────────
    var showDialog by remember { mutableStateOf(false) }
    var editingExpense by remember { mutableStateOf<Expense?>(null) }

    // Form fields
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<ExpenseCategory?>(null) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }

    // Validation errors
    var nameError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var dateError by remember { mutableStateOf<String?>(null) }
    var categoryError by remember { mutableStateOf<String?>(null) }

    // ── Helper functions ────────────────────────────────────────

    fun resetForm() {
        name = ""
        amount = ""
        date = ""
        selectedCategory = null
        nameError = null
        amountError = null
        dateError = null
        categoryError = null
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
        selectedCategory = ExpenseCategory.fromDisplayName(expense.category)
        nameError = null
        amountError = null
        dateError = null
        categoryError = null
        editingExpense = expense
        showDialog = true
    }

    fun isValidDate(dateStr: String): Boolean {
        return try {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            sdf.isLenient = false
            sdf.parse(dateStr)
            true
        } catch (_: Exception) {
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

        // Validate category
        if (selectedCategory == null) {
            categoryError = "Please select a category"
            hasError = true
        } else {
            categoryError = null
        }

        if (hasError) return

        val categoryName = selectedCategory!!.displayName

        if (editingExpense != null) {
            // Update existing expense via ViewModel
            viewModel.updateExpense(
                editingExpense!!.copy(
                    name = name,
                    amount = parsedAmount!!,
                    date = date,
                    category = categoryName
                )
            )
        } else {
            // Add new expense via ViewModel
            viewModel.addExpense(
                name = name,
                amount = parsedAmount!!,
                date = date,
                category = categoryName
            )
        }
        showDialog = false
        resetForm()
    }

    // ── UI ──────────────────────────────────────────────────────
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
                        onDelete = { viewModel.deleteExpense(it) }
                    )
                }
            }
        }
    }

    // ── Add / Edit Dialog ───────────────────────────────────────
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
                    // Name field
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

                    // Amount field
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

                    // Date field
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

                    Spacer(modifier = Modifier.height(8.dp))

                    // Category dropdown
                    ExposedDropdownMenuBox(
                        expanded = categoryDropdownExpanded,
                        onExpandedChange = { categoryDropdownExpanded = it }
                    ) {
                        OutlinedTextField(
                            value = selectedCategory?.displayName ?: "",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Category") },
                            isError = categoryError != null,
                            supportingText = categoryError?.let { { Text(it) } },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(
                                    expanded = categoryDropdownExpanded
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor()
                        )

                        ExposedDropdownMenu(
                            expanded = categoryDropdownExpanded,
                            onDismissRequest = { categoryDropdownExpanded = false }
                        ) {
                            ExpenseCategory.entries.forEach { category ->
                                DropdownMenuItem(
                                    text = { Text(category.displayName) },
                                    onClick = {
                                        selectedCategory = category
                                        categoryError = null
                                        categoryDropdownExpanded = false
                                    }
                                )
                            }
                        }
                    }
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
