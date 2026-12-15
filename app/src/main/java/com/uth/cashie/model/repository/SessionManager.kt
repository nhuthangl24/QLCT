package com.uth.cashie.model.repository

import android.content.Context
import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth

/**
 * Quản lý phiên đăng nhập và cài đặt nhanh cục bộ (SharedPreferences),
 * kết hợp cùng FirebaseAuth.currentUser.
 */
object SessionManager {

    private const val PREF_NAME              = "cashie_session"
    private const val KEY_REMEMBER           = "remember_login"
    private const val KEY_CURRENCY           = "current_currency"
    private const val KEY_SAVED_USERNAMES    = "saved_usernames"
    private const val KEY_REMEMBERED_USER    = "remembered_username"
    private const val DEFAULT_CURRENCY       = "VND"

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun getCurrentUserId(): String =
        FirebaseAuth.getInstance().currentUser?.uid ?: ""

    fun isLoggedIn(): Boolean =
        FirebaseAuth.getInstance().currentUser != null

    fun setRememberLogin(value: Boolean) {
        prefs.edit().putBoolean(KEY_REMEMBER, value).apply()
    }

    fun isRememberLogin(): Boolean =
        prefs.getBoolean(KEY_REMEMBER, false)

    fun setCurrency(currency: String) {
        prefs.edit().putString(KEY_CURRENCY, currency).apply()
    }

    fun getCurrency(): String =
        prefs.getString(KEY_CURRENCY, DEFAULT_CURRENCY) ?: DEFAULT_CURRENCY

    // ── Gợi ý tài khoản đã đăng nhập trên thiết bị ──────────────────────────

    fun addSavedUsername(username: String, remember: Boolean) {
        val current = getSavedUsernames().toMutableSet()
        current.add(username)
        val editor = prefs.edit().putStringSet(KEY_SAVED_USERNAMES, current)
        if (remember) {
            editor.putString(KEY_REMEMBERED_USER, username)
        } else {
            editor.remove(KEY_REMEMBERED_USER)
        }
        editor.apply()
    }

    fun getSavedUsernames(): List<String> =
        prefs.getStringSet(KEY_SAVED_USERNAMES, emptySet())?.toList()?.sorted() ?: emptyList()

    fun getRememberedUsername(): String? =
        prefs.getString(KEY_REMEMBERED_USER, null)

    fun logout() {
        FirebaseAuth.getInstance().signOut()
        prefs.edit()
            .remove(KEY_REMEMBER)
            .apply()
    }
}
