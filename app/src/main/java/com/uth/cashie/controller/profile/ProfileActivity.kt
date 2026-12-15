package com.uth.cashie.controller.profile

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.controller.auth.LoginActivity
import com.uth.cashie.controller.transaction.MainActivity
import com.uth.cashie.model.MonthlyBalance
import com.uth.cashie.model.repository.AuthRepository
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.model.repository.TransactionRepository
import com.uth.cashie.model.repository.UserRepository
import com.uth.cashie.model.repository.WalletRepository
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.components.NavTab
import com.uth.cashie.view.components.navigateToBottomTab
import com.uth.cashie.view.screen.ProfileScreen
import com.uth.cashie.view.screen.ProfileUiState
import com.uth.cashie.view.screen.WalletTransferSnapshot
import com.uth.cashie.view.theme.CashieTheme
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Controller màn hình Hồ sơ & Cài đặt (màu chủ đạo, ngôn ngữ, tiền tệ, chuyển tiền ví, đăng xuất).
 */
class ProfileActivity : BaseActivity() {

    private var uiState by mutableStateOf(
        ProfileUiState(currency = SessionManager.getCurrency())
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToBottomTab(this@ProfileActivity, NavTab.HOME, NavTab.PROFILE)
            }
        })

        setContent {
            CashieTheme {
                ProfileScreen(
                    state = uiState,
                    onEditProfile = { startActivity(Intent(this, EditProfileActivity::class.java)) },
                    onChangePassword = { startActivity(Intent(this, ChangePasswordActivity::class.java)) },
                    onAbout = { startActivity(Intent(this, AboutActivity::class.java)) },
                    onSelectCurrency = { code -> updateCurrency(code) },
                    onOpenTransferDialog = { loadTransferSnapshot() },
                    onDismissTransferDialog = { uiState = uiState.copy(transferSnapshot = null) },
                    onConfirmTransfer = { fromIsCash, amount -> performTransfer(fromIsCash, amount) },
                    onSelectThemeColor = { hex -> updateThemeColor(hex) },
                    onSelectLanguage = { lang -> updateLanguage(lang) },
                    onConfirmLogout = { performLogout() },
                    onNavigateTab = { tab -> navigateToBottomTab(this, tab, NavTab.PROFILE) }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        loadProfileAndStats()
    }

    private fun loadProfileAndStats() {
        lifecycleScope.launch {
            val profile = runCatching { UserRepository.getProfile() }.getOrNull()
            val cal = Calendar.getInstance()
            val m = cal.get(Calendar.MONTH) + 1
            val y = cal.get(Calendar.YEAR)
            val txs = runCatching { TransactionRepository.getByMonth(m, y) }.getOrDefault(emptyList())
            val income = txs.sumOf { if (it.isIncome) it.amount else 0L }
            val expense = txs.sumOf { if (!it.isIncome) -it.amount else 0L }

            uiState = uiState.copy(
                profile = profile,
                currency = profile?.currency ?: SessionManager.getCurrency(),
                monthIncome = income,
                monthExpense = expense,
                monthTxCount = txs.size
            )
        }
    }

    private fun updateCurrency(code: String) {
        lifecycleScope.launch {
            runCatching { UserRepository.updateCurrency(currency = code) }
            SessionManager.setCurrency(code)
            uiState = uiState.copy(currency = code)
            Toast.makeText(this@ProfileActivity, AppStrings.currentNonComposable().toastSaved, Toast.LENGTH_SHORT).show()
            loadProfileAndStats()
        }
    }

    private fun updateThemeColor(hex: String) {
        ThemeManager.setThemeColor(hex)
        Toast.makeText(this, AppStrings.currentNonComposable().toastThemeApplied, Toast.LENGTH_SHORT).show()
        lifecycleScope.launch {
            runCatching { UserRepository.updateThemeColor(hexColor = hex) }
        }
    }

    private fun updateLanguage(lang: String) {
        ThemeManager.setLanguage(lang)
        lifecycleScope.launch {
            runCatching { UserRepository.updateLanguage(lang = lang) }
            val intent = Intent(this@ProfileActivity, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }

    private fun loadTransferSnapshot() {
        lifecycleScope.launch {
            val cal = Calendar.getInstance()
            val m = cal.get(Calendar.MONTH) + 1
            val y = cal.get(Calendar.YEAR)
            val wallets = runCatching { WalletRepository.getAllWallets() }.getOrDefault(emptyList())
            val cashW = wallets.firstOrNull { it.type == "cash" }
            val bankW = wallets.firstOrNull { it.type == "bank" }
            val mb = runCatching { WalletRepository.getMonthlyBalance(m, y) }.getOrNull()
            val txs = runCatching { TransactionRepository.getByMonth(m, y) }.getOrDefault(emptyList())

            val cashOpening = mb?.cashBalance ?: 0L
            val bankOpening = mb?.accountBalance ?: 0L
            val cashNet = txs.filter { it.walletId == cashW?.id }.sumOf { it.amount }
            val bankNet = txs.filter { it.walletId == bankW?.id }.sumOf { it.amount }

            uiState = uiState.copy(
                transferSnapshot = WalletTransferSnapshot(
                    cashName = cashW?.name ?: "Tiền mặt",
                    cashEmoji = cashW?.iconEmoji?.ifEmpty { "💵" } ?: "💵",
                    cashOpening = cashOpening,
                    cashBalance = cashOpening + cashNet,
                    bankName = bankW?.name ?: "Tài khoản NH",
                    bankEmoji = bankW?.iconEmoji?.ifEmpty { "🏦" } ?: "🏦",
                    bankOpening = bankOpening,
                    bankBalance = bankOpening + bankNet
                )
            )
        }
    }

    private fun performTransfer(fromIsCash: Boolean, amount: Long) {
        val strings = AppStrings.currentNonComposable()
        val snap = uiState.transferSnapshot ?: return
        if (amount <= 0L) {
            Toast.makeText(this, strings.transferErrAmount, Toast.LENGTH_SHORT).show()
            return
        }
        val currentFromBal = if (fromIsCash) snap.cashBalance else snap.bankBalance
        if (amount > currentFromBal) {
            Toast.makeText(this, strings.transferErrInsufficient, Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                val cal = Calendar.getInstance()
                val m = cal.get(Calendar.MONTH) + 1
                val y = cal.get(Calendar.YEAR)
                val newCash = if (fromIsCash) snap.cashOpening - amount else snap.cashOpening + amount
                val newBank = if (fromIsCash) snap.bankOpening + amount else snap.bankOpening - amount
                WalletRepository.upsertMonthlyBalance(MonthlyBalance(m, y, newCash, newBank))
                uiState = uiState.copy(transferSnapshot = null)
                Toast.makeText(this@ProfileActivity, strings.transferSuccess, Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@ProfileActivity, "Lỗi chuyển tiền: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun performLogout() {
        AuthRepository.logout()
        val intent = Intent(this, LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        finish()
    }
}
