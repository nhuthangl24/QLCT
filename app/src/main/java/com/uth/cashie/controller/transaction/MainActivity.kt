package com.uth.cashie.controller.transaction

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.model.MonthlyBalance
import com.uth.cashie.model.repository.FirebaseInitializer
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.model.repository.TransactionRepository
import com.uth.cashie.model.repository.WalletRepository
import com.uth.cashie.util.AppStrings
import com.uth.cashie.view.components.NavTab
import com.uth.cashie.view.components.navigateToBottomTab
import com.uth.cashie.view.screen.EditBalanceSnapshot
import com.uth.cashie.view.screen.MainScreen
import com.uth.cashie.view.screen.MainUiState
import com.uth.cashie.view.theme.CashieTheme
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Controller màn hình Trang chủ – quản lý số dư tháng và danh sách giao dịch.
 */
class MainActivity : BaseActivity() {

    private var uiState by mutableStateOf(
        Calendar.getInstance().let {
            MainUiState(
                month = it.get(Calendar.MONTH) + 1,
                year = it.get(Calendar.YEAR),
                currency = SessionManager.getCurrency()
            )
        }
    )

    private val addTxLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            refreshData()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                moveTaskToBack(true)
            }
        })

        setContent {
            CashieTheme {
                MainScreen(
                    state = uiState,
                    onPrevMonth = {
                        val m = uiState.month
                        val y = uiState.year
                        if (m > 1) {
                            uiState = uiState.copy(month = m - 1)
                            refreshData()
                        } else if (y > 2020) {
                            uiState = uiState.copy(month = 12, year = y - 1)
                            refreshData()
                        }
                    },
                    onNextMonth = {
                        val m = uiState.month
                        val y = uiState.year
                        if (m < 12) {
                            uiState = uiState.copy(month = m + 1)
                        } else {
                            uiState = uiState.copy(month = 1, year = y + 1)
                        }
                        refreshData()
                    },
                    onSelectMonthYear = { m, y ->
                        uiState = uiState.copy(month = m, year = y)
                        refreshData()
                    },
                    onLoadBalanceSnapshot = { m, y ->
                        loadBalanceSnapshot(m, y)
                    },
                    onSaveMonthlyBalance = { m, y, cash, account ->
                        saveMonthlyBalance(m, y, cash, account)
                    },
                    onAddClick = {
                        addTxLauncher.launch(Intent(this, AddTransactionActivity::class.java))
                    },
                    onTransactionClick = { tx ->
                        uiState = uiState.copy(selectedTx = tx)
                    },
                    onDismissDetail = {
                        uiState = uiState.copy(selectedTx = null)
                    },
                    onEditTransaction = { txId ->
                        val intent = Intent(this, AddTransactionActivity::class.java).apply {
                            putExtra(AddTransactionActivity.EXTRA_TRANSACTION_ID, txId)
                        }
                        addTxLauncher.launch(intent)
                    },
                    onDeleteTransaction = { txId ->
                        deleteTransaction(txId)
                    },
                    onNavigateTab = { tab ->
                        navigateToBottomTab(this, tab, NavTab.HOME)
                    }
                )
            }
        }

        lifecycleScope.launch {
            val uid = SessionManager.getCurrentUserId()
            if (uid.isNotBlank()) {
                runCatching { FirebaseInitializer.ensureDatabaseSeeded(uid) }
            }
            refreshData()
        }
    }

    override fun onResume() {
        super.onResume()
        refreshData()
    }

    private fun refreshData() {
        val m = uiState.month
        val y = uiState.year
        lifecycleScope.launch {
            try {
                val txList = TransactionRepository.getByMonth(m, y)
                val groups = TransactionRepository.getGroupedByDate(txList)
                val income = txList.sumOf { if (it.isIncome) it.amount else 0L }
                val expense = txList.sumOf { if (!it.isIncome) -it.amount else 0L }
                val mb = WalletRepository.getMonthlyBalance(m, y)
                val opening = (mb?.cashBalance ?: 0L) + (mb?.accountBalance ?: 0L)
                val balance = opening + income - expense

                uiState = uiState.copy(
                    currency = SessionManager.getCurrency(),
                    balance = balance,
                    totalIncome = income,
                    totalExpense = expense,
                    groups = groups
                )
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Lỗi tải dữ liệu: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun loadBalanceSnapshot(m: Int, y: Int): EditBalanceSnapshot {
        val wallets = WalletRepository.getAllWallets()
        val cashWalletId = wallets.firstOrNull { it.type == "cash" }?.id
        val bankWalletId = wallets.firstOrNull { it.type == "bank" }?.id
        val mb = WalletRepository.getMonthlyBalance(m, y)
        val txs = TransactionRepository.getByMonth(m, y)
        val cashNet = txs.filter { it.walletId == cashWalletId }.sumOf { it.amount }
        val bankNet = txs.filter { it.walletId == bankWalletId }.sumOf { it.amount }
        return EditBalanceSnapshot(
            cashOpening = mb?.cashBalance ?: 0L,
            bankOpening = mb?.accountBalance ?: 0L,
            cashNet = cashNet,
            bankNet = bankNet
        )
    }

    private fun saveMonthlyBalance(m: Int, y: Int, cash: Long, account: Long) {
        lifecycleScope.launch {
            try {
                WalletRepository.upsertMonthlyBalance(MonthlyBalance(m, y, cash, account))
                Toast.makeText(
                    this@MainActivity,
                    AppStrings.currentNonComposable().toastBalanceSaved,
                    Toast.LENGTH_SHORT
                ).show()
                if (m == uiState.month && y == uiState.year) {
                    refreshData()
                }
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Lỗi lưu số dư: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun deleteTransaction(txId: String) {
        lifecycleScope.launch {
            try {
                TransactionRepository.delete(txId)
                uiState = uiState.copy(selectedTx = null)
                Toast.makeText(
                    this@MainActivity,
                    AppStrings.currentNonComposable().toastTxDeleted,
                    Toast.LENGTH_SHORT
                ).show()
                refreshData()
            } catch (e: Exception) {
                Toast.makeText(this@MainActivity, "Lỗi xóa giao dịch: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
