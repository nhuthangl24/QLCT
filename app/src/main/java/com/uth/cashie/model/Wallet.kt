package com.uth.cashie.model

/**
 * Ví tiền của người dùng lưu tại Firestore: users/{uid}/wallets/{walletId}
 */
data class Wallet(
    val id: String = "",
    val name: String = "",
    val type: String = "cash", // "cash", "bank", "other"
    val balance: Double = 0.0,
    val iconEmoji: String = "💵",
    val isDefault: Boolean = false
)
