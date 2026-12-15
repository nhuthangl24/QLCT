package com.uth.cashie.model

/**
 * Thông tin hồ sơ và cài đặt của người dùng lưu tại Firestore: users/{uid}
 */
data class UserProfile(
    val uid: String = "",
    val username: String = "",
    val fullName: String = "",
    val email: String = "",
    val avatarBase64: String? = null,
    val currency: String = "VND",
    val initialBalance: Double = 0.0,
    val themeColor: String = "#10B981",
    val language: String = "vi",
    val notificationOn: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
