package com.thang.expensetracker.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.thang.expensetracker.data.dao.ExpenseDao
import com.thang.expensetracker.data.model.Expense

/**
 * Room database definition for the Expense Tracker app.
 *
 * Uses the singleton pattern ([getInstance]) so that only one database
 * connection is active at any time, preventing race conditions.
 */
@Database(entities = [Expense::class], version = 1, exportSchema = false)
abstract class ExpenseDatabase : RoomDatabase() {

    /** Provides access to the expense DAO. */
    abstract fun expenseDao(): ExpenseDao

    companion object {
        @Volatile
        private var INSTANCE: ExpenseDatabase? = null

        /**
         * Returns the singleton [ExpenseDatabase] instance, creating it on first call.
         *
         * The double-checked locking pattern ensures thread-safety while
         * avoiding unnecessary synchronization once the instance exists.
         */
        fun getInstance(context: Context): ExpenseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ExpenseDatabase::class.java,
                    "expense_database"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
