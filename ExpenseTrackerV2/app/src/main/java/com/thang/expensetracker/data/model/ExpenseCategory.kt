package com.thang.expensetracker.data.model

/**
 * Predefined categories for expense classification.
 *
 * Each entry carries a human-readable [displayName] that is shown in the UI
 * dropdown and stored as a plain [String] in the Room database.
 */
enum class ExpenseCategory(val displayName: String) {
    FOOD("Food"),
    TRANSPORTATION("Transportation"),
    UTILITIES("Utilities"),
    ENTERTAINMENT("Entertainment"),
    HEALTH("Health"),
    EDUCATION("Education"),
    OTHER("Other");

    companion object {
        /** Safely converts a stored display name back to an enum value. */
        fun fromDisplayName(name: String): ExpenseCategory {
            return entries.firstOrNull { it.displayName == name } ?: OTHER
        }
    }
}
