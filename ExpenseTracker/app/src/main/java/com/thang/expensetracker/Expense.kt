package com.thang.expensetracker

import java.util.UUID

data class Expense(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val amount: Double,
    val date: String
)
