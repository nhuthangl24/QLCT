package com.uth.cashie.model.repository

import android.graphics.Color
import com.google.firebase.firestore.FirebaseFirestore
import com.uth.cashie.model.Category
import com.uth.cashie.model.EmojiCategory
import com.uth.cashie.util.EmojiToIconMapper
import com.uth.cashie.util.ThemeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Model / Repository quản lý Danh mục trên Cloud Firestore: users/{uid}/categories/{categoryId}
 */
object CategoryRepository {

    private val db: FirebaseFirestore
        get() = FirebaseFirestore.getInstance()

    private fun categoriesCol(uid: String) =
        db.collection("users").document(uid).collection("categories")

    private fun displayName(name: String, nameEn: String?): String =
        if (ThemeManager.getLanguage() == "en" && !nameEn.isNullOrBlank()) nameEn else name

    suspend fun getCategoriesByType(
        userId: String = SessionManager.getCurrentUserId(),
        type: String
    ): List<Category> = withContext(Dispatchers.IO) {
        if (userId.isBlank()) return@withContext emptyList()
        val snap = categoriesCol(userId)
            .whereEqualTo("type", type)
            .get()
            .await()

        snap.documents.map { doc ->
            val rawName = doc.getString("name") ?: ""
            val nameEn = doc.getString("nameEn")
            val emoji = doc.getString("iconEmoji") ?: ""
            val colorHex = doc.getString("color") ?: "#888888"
            val isDefault = doc.getBoolean("isDefault") ?: false
            Category(
                id        = doc.id,
                name      = displayName(rawName, nameEn),
                icon      = EmojiToIconMapper.getIconForEmoji(emoji),
                color     = runCatching { Color.parseColor(colorHex) }.getOrDefault(Color.BLACK),
                emoji     = emoji,
                isDefault = isDefault,
                type      = type,
                nameEn    = nameEn,
                colorHex  = colorHex
            )
        }.sortedWith(compareByDescending<Category> { it.isDefault }.thenBy { it.name })
    }

    suspend fun getCategoriesByTypeOrderedByUsage(
        userId: String = SessionManager.getCurrentUserId(),
        type: String
    ): List<EmojiCategory> = withContext(Dispatchers.IO) {
        if (userId.isBlank()) return@withContext emptyList()
        val categories = getCategoriesByType(userId, type)
        val usageCounts = runCatching {
            TransactionRepository.getAll()
                .filter { (if (it.isIncome) "income" else "expense") == type }
                .groupingBy { it.category }
                .eachCount()
        }.getOrDefault(emptyMap())

        categories
            .sortedWith(
                compareByDescending<Category> { usageCounts[it.name] ?: 0 }
                    .thenByDescending { it.isDefault }
                    .thenBy { it.name }
            )
            .map { cat ->
                EmojiCategory(
                    name     = cat.name,
                    emoji    = cat.emoji.ifEmpty { "💡" },
                    colorHex = cat.colorHex
                )
            }
    }

    suspend fun insertCategory(
        userId: String = SessionManager.getCurrentUserId(),
        name: String,
        iconEmoji: String,
        type: String,
        color: String
    ): String = withContext(Dispatchers.IO) {
        if (userId.isBlank()) throw IllegalStateException("Chưa đăng nhập")
        val data = mapOf(
            "name"      to name,
            "nameEn"    to null,
            "iconEmoji" to iconEmoji,
            "type"      to type,
            "color"     to color,
            "isDefault" to false
        )
        val docRef = categoriesCol(userId).add(data).await()
        docRef.id
    }

    suspend fun deleteCategory(
        id: String,
        userId: String = SessionManager.getCurrentUserId()
    ) = withContext(Dispatchers.IO) {
        if (userId.isBlank() || id.isBlank()) return@withContext
        val docRef = categoriesCol(userId).document(id)
        val snap = docRef.get().await()
        if (snap.exists() && snap.getBoolean("isDefault") != true) {
            docRef.delete().await()
        }
    }
}
