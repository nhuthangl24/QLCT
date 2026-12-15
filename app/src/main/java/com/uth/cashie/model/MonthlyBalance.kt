package com.uth.cashie.model

/**
 * Số dư đầu tháng lưu tại Firestore: users/{uid}/monthly_balances/{year}_{month}
 */
data class MonthlyBalance(
    val month: Int = 1,
    val year: Int = 2026,
    val cashBalance: Long = 0L,
    val accountBalance: Long = 0L
)
