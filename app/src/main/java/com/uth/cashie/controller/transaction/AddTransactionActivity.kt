package com.uth.cashie.controller.transaction

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.model.EmojiCategory
import com.uth.cashie.model.Transaction
import com.uth.cashie.model.repository.CategoryRepository
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.model.repository.TransactionRepository
import com.uth.cashie.model.repository.WalletRepository
import com.uth.cashie.util.AppStrings
import com.uth.cashie.view.screen.AddTransactionScreen
import com.uth.cashie.view.screen.AddTxUiState
import com.uth.cashie.view.screen.WalletPickerItem
import com.uth.cashie.view.theme.CashieTheme
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

/**
 * Controller thêm mới hoặc chỉnh sửa giao dịch.
 */
class AddTransactionActivity : BaseActivity() {

    companion object {
        const val EXTRA_TRANSACTION_ID = "extra_transaction_id"
    }

    private var editId: String? = null
    private var originalTime: String? = null

    private var uiState by mutableStateOf(
        AddTxUiState(currency = SessionManager.getCurrency())
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        editId = intent.getStringExtra(EXTRA_TRANSACTION_ID)?.takeIf { it.isNotBlank() }

        setContent {
            CashieTheme {
                AddTransactionScreen(
                    state = uiState,
                    onBack = { finish() },
                    onSwitchType = { income -> switchType(income) },
                    onAmountChange = { uiState = uiState.copy(amountText = it) },
                    onSelectCategory = { uiState = uiState.copy(selectedCategory = it) },
                    onSelectDateMillis = { uiState = uiState.copy(selectedDateMillis = it) },
                    onOpenWalletPicker = { loadWalletOptions() },
                    onSelectWallet = { w ->
                        uiState = uiState.copy(selectedWalletId = w.id, selectedWalletName = w.name)
                    },
                    onNoteChange = { uiState = uiState.copy(noteText = it) },
                    onSave = { saveTransaction() }
                )
            }
        }

        if (editId != null) {
            uiState = uiState.copy(isEditMode = true)
            loadForEdit(editId!!)
        } else {
            loadDefaultWallet()
            switchType(false)
        }
    }

    private fun switchType(isIncome: Boolean, preselectName: String? = null) {
        uiState = uiState.copy(isIncome = isIncome, selectedCategory = null)
        lifecycleScope.launch {
            val uid = SessionManager.getCurrentUserId()
            val typeStr = if (isIncome) "income" else "expense"
            val fetched = runCatching {
                CategoryRepository.getCategoriesByTypeOrderedByUsage(uid, typeStr)
            }.getOrDefault(emptyList())
            val list = fetched.ifEmpty {
                if (isIncome) EmojiCategory.INCOME else EmojiCategory.EXPENSE
            }
            val matched = preselectName?.let { name -> list.firstOrNull { it.name == name } }
            uiState = uiState.copy(categories = list, selectedCategory = matched)
        }
    }

    private fun loadDefaultWallet() {
        lifecycleScope.launch {
            val wallets = runCatching { WalletRepository.getAllWallets() }.getOrDefault(emptyList())
            val def = wallets.firstOrNull { it.isDefault } ?: wallets.firstOrNull()
            if (def != null) {
                uiState = uiState.copy(selectedWalletId = def.id, selectedWalletName = def.name)
            }
        }
    }

    private fun loadWalletOptions() {
        lifecycleScope.launch {
            val cal = Calendar.getInstance()
            val month = cal.get(Calendar.MONTH) + 1
            val year = cal.get(Calendar.YEAR)
            val wallets = runCatching { WalletRepository.getAllWallets() }.getOrDefault(emptyList())
            val mb = runCatching { WalletRepository.getMonthlyBalance(month, year) }.getOrNull()
            val txs = runCatching { TransactionRepository.getByMonth(month, year) }.getOrDefault(emptyList())
            val options = wallets.map { w ->
                val opening = when (w.type) {
                    "cash" -> mb?.cashBalance ?: 0L
                    "bank" -> mb?.accountBalance ?: 0L
                    else -> 0L
                }
                val net = txs.filter { it.walletId == w.id }.sumOf { it.amount }
                WalletPickerItem(wallet = w, balance = opening + net)
            }
            uiState = uiState.copy(walletOptions = options)
        }
    }

    private fun loadForEdit(id: String) {
        lifecycleScope.launch {
            val tx = runCatching { TransactionRepository.getById(id) }.getOrNull()
            if (tx == null) {
                finish()
                return@launch
            }
            originalTime = tx.time
            val parsedMillis = runCatching {
                SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(tx.date)?.time
            }.getOrNull() ?: System.currentTimeMillis()

            uiState = uiState.copy(
                isEditMode = true,
                isIncome = tx.isIncome,
                amountText = abs(tx.amount).toString(),
                noteText = tx.title,
                selectedDateMillis = parsedMillis,
                selectedWalletId = tx.walletId,
                selectedWalletName = tx.walletName.orEmpty()
            )
            switchType(tx.isIncome, preselectName = tx.category)
        }
    }

    private fun saveTransaction() {
        val strings = AppStrings.currentNonComposable()
        val amountVal = uiState.amountText.replace(",", "").replace(".", "").toLongOrNull() ?: 0L
        if (amountVal <= 0L) {
            Toast.makeText(this, strings.errAmountEmpty, Toast.LENGTH_SHORT).show()
            return
        }
        val cat = uiState.selectedCategory
        if (cat == null) {
            Toast.makeText(this, strings.errCategoryEmpty, Toast.LENGTH_SHORT).show()
            return
        }

        val note = uiState.noteText.trim()
        val title = note.ifEmpty { cat.name }
        val finalAmount = if (uiState.isIncome) amountVal else -amountVal
        val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(uiState.selectedDateMillis))
        val timeStr = originalTime ?: SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())

        val tx = Transaction(
            id = editId.orEmpty(),
            title = title,
            category = cat.name,
            emoji = cat.emoji,
            iconColorHex = cat.colorHex,
            amount = finalAmount,
            isIncome = uiState.isIncome,
            time = timeStr,
            date = dateStr,
            walletId = uiState.selectedWalletId,
            walletName = uiState.selectedWalletName.ifBlank { null }
        )

        uiState = uiState.copy(isSaving = true)
        lifecycleScope.launch {
            try {
                if (editId != null) {
                    TransactionRepository.update(tx)
                    Toast.makeText(this@AddTransactionActivity, strings.toastTxUpdated, Toast.LENGTH_SHORT).show()
                } else {
                    TransactionRepository.add(tx)
                    Toast.makeText(this@AddTransactionActivity, strings.toastTxSaved, Toast.LENGTH_SHORT).show()
                }
                setResult(RESULT_OK)
                finish()
            } catch (e: Exception) {
                uiState = uiState.copy(isSaving = false)
                Toast.makeText(this@AddTransactionActivity, "Lỗi lưu giao dịch: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
