package com.uth.cashie.controller.category

import com.uth.cashie.model.Category
import com.uth.cashie.model.repository.CategoryRepository
import com.uth.cashie.model.repository.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Controller cho tính năng Danh mục (CategoryFragment / AddCategoryFragment) theo mô hình MVC.
 *
 * Điều phối các thao tác đọc, thêm, xóa danh mục giữa View và [CategoryRepository] (Cloud Firestore).
 */
class CategoryController(
    private val userId: String = SessionManager.getCurrentUserId()
) {

    var currentTab: String = "expense"
        private set

    fun switchTab(type: String, scope: CoroutineScope, onLoaded: (List<Category>) -> Unit) {
        currentTab = type
        loadCategories(scope, onLoaded)
    }

    fun loadCategories(scope: CoroutineScope, onLoaded: (List<Category>) -> Unit) {
        val type = currentTab
        scope.launch {
            val list = runCatching {
                CategoryRepository.getCategoriesByType(userId, type)
            }.getOrDefault(emptyList())
            onLoaded(list)
        }
    }

    suspend fun addCategory(
        name: String,
        iconEmoji: String,
        type: String,
        color: String
    ): String {
        return CategoryRepository.insertCategory(
            userId    = userId,
            name      = name,
            iconEmoji = iconEmoji,
            type      = type,
            color     = color
        )
    }

    fun deleteCategory(id: String, scope: CoroutineScope, onDeleted: (List<Category>) -> Unit) {
        scope.launch {
            CategoryRepository.deleteCategory(id, userId)
            val updated = CategoryRepository.getCategoriesByType(userId, currentTab)
            onDeleted(updated)
        }
    }
}
