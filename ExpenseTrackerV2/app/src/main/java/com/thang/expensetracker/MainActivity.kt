package com.thang.expensetracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.thang.expensetracker.ui.screen.ExpenseScreen
import com.thang.expensetracker.ui.theme.ExpenseTrackerTheme
import com.thang.expensetracker.ui.viewmodel.ExpenseViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ExpenseTrackerTheme {
                val expenseViewModel: ExpenseViewModel = viewModel()
                ExpenseScreen(viewModel = expenseViewModel)
            }
        }
    }
}