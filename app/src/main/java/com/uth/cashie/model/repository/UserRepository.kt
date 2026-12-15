package com.uth.cashie.model.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.uth.cashie.model.UserProfile
import com.uth.cashie.util.ThemeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository quản lý hồ sơ và cài đặt người dùng tại Firestore: users/{uid}
 */
object UserRepository {

    private val db: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    suspend fun getProfile(uid: String = SessionManager.getCurrentUserId()): UserProfile? =
        withContext(Dispatchers.IO) {
            if (uid.isBlank()) return@withContext null
            val snap = userDoc(uid).get().await()
            if (!snap.exists()) return@withContext null
            UserProfile(
                uid            = uid,
                username       = snap.getString("username") ?: "",
                fullName       = snap.getString("fullName") ?: "",
                email          = snap.getString("email") ?: "",
                avatarBase64   = snap.getString("avatarBase64"),
                currency       = snap.getString("currency") ?: "VND",
                initialBalance = snap.getDouble("initialBalance") ?: 0.0,
                themeColor     = snap.getString("themeColor") ?: ThemeManager.DEFAULT_COLOR,
                language       = snap.getString("language") ?: ThemeManager.DEFAULT_LANGUAGE,
                notificationOn = snap.getBoolean("notificationOn") ?: true,
                createdAt      = snap.getLong("createdAt") ?: 0L
            )
        }

    suspend fun saveProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        val data = hashMapOf<String, Any?>(
            "username"       to profile.username,
            "fullName"       to profile.fullName,
            "email"          to profile.email,
            "avatarBase64"   to profile.avatarBase64,
            "currency"       to profile.currency,
            "initialBalance" to profile.initialBalance,
            "themeColor"     to profile.themeColor,
            "language"       to profile.language,
            "notificationOn" to profile.notificationOn,
            "createdAt"      to profile.createdAt
        )
        userDoc(profile.uid).set(data, SetOptions.merge()).await()
    }

    suspend fun updateProfileInfo(
        uid: String = SessionManager.getCurrentUserId(),
        fullName: String,
        email: String,
        currency: String,
        newAvatarBase64: String? = null
    ) = withContext(Dispatchers.IO) {
        if (uid.isBlank()) return@withContext
        val updates = mutableMapOf<String, Any>(
            "fullName" to fullName,
            "email"    to email,
            "currency" to currency
        )
        if (newAvatarBase64 != null) {
            updates["avatarBase64"] = newAvatarBase64
        }
        userDoc(uid).set(updates, SetOptions.merge()).await()
    }

    suspend fun updateSetup(
        uid: String = SessionManager.getCurrentUserId(),
        currency: String,
        initialBalance: Double,
        language: String
    ) = withContext(Dispatchers.IO) {
        if (uid.isBlank()) return@withContext
        val updates = mapOf(
            "currency"       to currency,
            "initialBalance" to initialBalance,
            "language"       to language
        )
        userDoc(uid).set(updates, SetOptions.merge()).await()
    }

    suspend fun updateCurrency(uid: String = SessionManager.getCurrentUserId(), currency: String) =
        withContext(Dispatchers.IO) {
            if (uid.isBlank()) return@withContext
            userDoc(uid).set(mapOf("currency" to currency), SetOptions.merge()).await()
        }

    suspend fun updateThemeColor(uid: String = SessionManager.getCurrentUserId(), hexColor: String) =
        withContext(Dispatchers.IO) {
            if (uid.isBlank()) return@withContext
            userDoc(uid).set(mapOf("themeColor" to hexColor), SetOptions.merge()).await()
        }

    suspend fun updateLanguage(uid: String = SessionManager.getCurrentUserId(), lang: String) =
        withContext(Dispatchers.IO) {
            if (uid.isBlank()) return@withContext
            userDoc(uid).set(mapOf("language" to lang), SetOptions.merge()).await()
        }
}
