package com.uth.cashie.controller.category

import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.model.Category
import com.uth.cashie.model.TransactionGroup
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.model.repository.TransactionRepository
import com.uth.cashie.util.AppStrings
import com.uth.cashie.view.components.NavTab
import com.uth.cashie.view.components.navigateToBottomTab
import com.uth.cashie.view.screen.CategoryMainScreen
import com.uth.cashie.view.screen.CategorySubScreen
import com.uth.cashie.view.theme.CashieTheme
import kotlinx.coroutines.launch

/**
 * Controller màn hình Danh mục (Danh sách, Thêm mới, Chi tiết danh mục).
 */
class CategoryMainActivity : BaseActivity() {

    private lateinit var controller: CategoryController

    private var subScreen by mutableStateOf<CategorySubScreen>(CategorySubScreen.List)
    private var currentTab by mutableStateOf("expense")
    private var categories by mutableStateOf<List<Category>>(emptyList())
    private var detailGroups by mutableStateOf<List<TransactionGroup>>(emptyList())
    private var isSaving by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        controller = CategoryController()

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (subScreen != CategorySubScreen.List) {
                    subScreen = CategorySubScreen.List
                    reloadCategories()
                } else {
                    navigateToBottomTab(this@CategoryMainActivity, NavTab.HOME, NavTab.CATEGORIES)
                }
            }
        })

        setContent {
            CashieTheme {
                CategoryMainScreen(
                    subScreen = subScreen,
                    currentTab = currentTab,
                    categories = categories,
                    detailGroups = detailGroups,
                    currency = SessionManager.getCurrency(),
                    isSavingCategory = isSaving,
                    onSwitchTab = { type ->
                        currentTab = type
                        controller.switchTab(type, lifecycleScope) { list ->
                            categories = list
                        }
                    },
                    onOpenAdd = {
                        subScreen = CategorySubScreen.Add
                    },
                    onOpenDetail = { cat ->
                        detailGroups = emptyList()
                        subScreen = CategorySubScreen.Detail(cat)
                        loadDetailTransactions(cat)
                    },
                    onBackToList = {
                        subScreen = CategorySubScreen.List
                        reloadCategories()
                    },
                    onAddCategory = { name, emoji, type, colorHex ->
                        saveCategory(name, emoji, type, colorHex)
                    },
                    onDeleteCategory = { cat ->
                        controller.deleteCategory(cat.id, lifecycleScope) { updated ->
                            categories = updated
                        }
                    },
                    onAttemptDeleteDefault = {
                        Toast.makeText(
                            this,
                            AppStrings.currentNonComposable().toastCannotDeleteDefaultCat,
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    onNavigateTab = { tab ->
                        navigateToBottomTab(this, tab, NavTab.CATEGORIES)
                    }
                )
            }
        }

        reloadCategories()
    }

    override fun onResume() {
        super.onResume()
        if (subScreen == CategorySubScreen.List) {
            reloadCategories()
        }
    }

    private fun reloadCategories() {
        controller.loadCategories(lifecycleScope) { list ->
            categories = list
        }
    }

    private fun loadDetailTransactions(cat: Category) {
        lifecycleScope.launch {
            val txs = runCatching {
                TransactionRepository.getByCategory(cat.id, cat.name)
            }.getOrDefault(emptyList())
            detailGroups = TransactionRepository.getGroupedByDate(txs)
        }
    }

    private fun saveCategory(name: String, emoji: String, type: String, colorHex: String) {
        val strings = AppStrings.currentNonComposable()
        if (name.isEmpty()) {
            Toast.makeText(this, strings.errCatNameEmpty, Toast.LENGTH_SHORT).show()
            return
        }
        isSaving = true
        lifecycleScope.launch {
            try {
                controller.addCategory(name, emoji, type, colorHex)
                Toast.makeText(this@CategoryMainActivity, strings.toastCatAdded, Toast.LENGTH_SHORT).show()
                currentTab = type
                subScreen = CategorySubScreen.List
                controller.switchTab(type, lifecycleScope) { list ->
                    categories = list
                }
            } catch (e: Exception) {
                Toast.makeText(this@CategoryMainActivity, "Lỗi: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                isSaving = false
            }
        }
    }
}
