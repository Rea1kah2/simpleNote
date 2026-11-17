package com.simplenote.app.data.model

data class BookmarkPreset(
    val id: String,
    val title: String,
    val amount: Long,
    val categoryId: String,
    val categoryName: String,
    val categoryIcon: String,
    val note: String = "",
    val type: String = "expense"
)

data class BudgetConfig(
    val monthlyTotalBudget: Long = 0L,
    val categoryBudgets: Map<String, Long> = emptyMap()
)
