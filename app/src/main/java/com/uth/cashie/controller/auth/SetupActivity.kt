package com.uth.cashie.controller.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.controller.transaction.MainActivity
import com.uth.cashie.model.MonthlyBalance
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.model.repository.UserRepository
import com.uth.cashie.model.repository.WalletRepository
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.screen.SetupScreen
import com.uth.cashie.view.theme.CashieTheme
import kotlinx.coroutines.launch
import java.util.Calendar

/**
 * Controller màn hình Thiết lập ban đầu sau khi đăng ký.
 */
class SetupActivity : BaseActivity() {

    private var isLoading by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val fullName = intent.getStringExtra("fullName").orEmpty()

        setContent {
            CashieTheme {
                SetupScreen(
                    fullName = fullName,
                    isLoading = isLoading,
                    onConfirmSetup = { currency, language, balance ->
                        saveSetup(currency, language, balance)
                    }
                )
            }
        }
    }

    private fun saveSetup(currency: String, language: String, balance: Double) {
        isLoading = true
        lifecycleScope.launch {
            try {
                val uid = SessionManager.getCurrentUserId()
                UserRepository.updateSetup(uid, currency, balance, language)
                WalletRepository.updateDefaultCashBalance(uid, balance)
                val cal = Calendar.getInstance()
                WalletRepository.upsertMonthlyBalance(
                    balance = MonthlyBalance(
                        month = cal.get(Calendar.MONTH) + 1,
                        year = cal.get(Calendar.YEAR),
                        cashBalance = balance.toLong(),
                        accountBalance = 0L
                    ),
                    uid = uid
                )
                ThemeManager.setLanguage(language)
                SessionManager.setCurrency(currency)

                val intent = Intent(this@SetupActivity, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                Toast.makeText(
                    this@SetupActivity,
                    "Lỗi lưu thiết lập: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                isLoading = false
            }
        }
    }
}
