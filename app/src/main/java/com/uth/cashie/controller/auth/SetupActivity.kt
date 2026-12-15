package com.uth.cashie.controller.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.uth.cashie.R
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.controller.transaction.MainActivity
import com.uth.cashie.databinding.ActivitySetupBinding
import com.uth.cashie.model.MonthlyBalance
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.model.repository.UserRepository
import com.uth.cashie.model.repository.WalletRepository
import com.uth.cashie.util.ThemeManager
import kotlinx.coroutines.launch
import java.util.Calendar

class SetupActivity : BaseActivity() {

    private lateinit var binding: ActivitySetupBinding
    private var selectedCurrency = "VND"
    private var selectedLanguage = "vi"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySetupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyTheme()

        val fullName = intent.getStringExtra("fullName") ?: ""
        if (fullName.isNotEmpty()) {
            binding.tvSetupWelcome.text = "Chào mừng, $fullName!"
        }

        setupCurrencySelection()
        setupLanguageSelection()

        binding.btnStartUsing.setOnClickListener { showConfirmSetupDialog() }
    }

    private fun applyTheme() {
        val colorInt = ThemeManager.getThemeColorInt()
        val colorList = android.content.res.ColorStateList.valueOf(colorInt)
        ThemeManager.applyToGradientCard(binding.setupHeaderCard)
        ThemeManager.applyToButton(binding.btnStartUsing)
        binding.radioVnd.buttonTintList = colorList
        binding.radioUsd.buttonTintList = colorList
        binding.rbVietnamese.buttonTintList = colorList
        binding.rbEnglish.buttonTintList = colorList
        binding.tvCurrencySymbolVnd.setTextColor(colorInt)
        ThemeManager.applyToTextInput(binding.tilBalance)
        binding.tilBalance.setSuffixTextColor(colorList)
    }

    private fun setupLanguageSelection() {
        binding.rbVietnamese.isChecked = true
        binding.rgLanguage.setOnCheckedChangeListener { _, checkedId ->
            selectedLanguage = when (checkedId) {
                R.id.rbEnglish -> "en"
                else           -> "vi"
            }
        }
    }

    private fun setupCurrencySelection() {
        updateCurrencyUi()
        binding.cardVnd.setOnClickListener  { selectedCurrency = "VND"; updateCurrencyUi() }
        binding.radioVnd.setOnClickListener { selectedCurrency = "VND"; updateCurrencyUi() }
        binding.cardUsd.setOnClickListener  { selectedCurrency = "USD"; updateCurrencyUi() }
        binding.radioUsd.setOnClickListener { selectedCurrency = "USD"; updateCurrencyUi() }
    }

    private fun updateCurrencyUi() {
        if (selectedCurrency == "VND") {
            binding.cardVnd.setBackgroundResource(R.drawable.bg_currency_card_selected)
            binding.cardUsd.setBackgroundResource(R.drawable.bg_currency_card_default)
            binding.radioVnd.isChecked = true
            binding.radioUsd.isChecked = false
            binding.tilBalance.suffixText = getString(R.string.setup_suffix_vnd)
        } else {
            binding.cardVnd.setBackgroundResource(R.drawable.bg_currency_card_default)
            binding.cardUsd.setBackgroundResource(R.drawable.bg_currency_card_selected)
            binding.radioVnd.isChecked = false
            binding.radioUsd.isChecked = true
            binding.tilBalance.suffixText = getString(R.string.setup_suffix_usd)
        }
    }

    private fun showConfirmSetupDialog() {
        val balanceStr = binding.tilBalance.editText?.text?.toString()?.trim() ?: ""
        val balance    = balanceStr.toDoubleOrNull() ?: 0.0
        val langDisplay = if (selectedLanguage == "en") "English" else "Tiếng Việt"
        val currencyDisplay = selectedCurrency
        val balanceDisplay = if (balance == 0.0) "0" else balance.toLong().toString()

        AlertDialog.Builder(this)
            .setTitle("Xác nhận thiết lập")
            .setMessage(
                "Tiền tệ: $currencyDisplay\n\n" +
                "Ngôn ngữ: $langDisplay\n\n" +
                "Số dư ban đầu: $balanceDisplay $currencyDisplay\n\n" +
                "Bạn có muốn bắt đầu sử dụng Cashie?"
            )
            .setPositiveButton("Bắt đầu") { _, _ ->
                saveSetup(balance)
            }
            .setNegativeButton("Chỉnh sửa lại", null)
            .show()
    }

    private fun saveSetup(balance: Double) {
        binding.btnStartUsing.isEnabled = false
        lifecycleScope.launch {
            try {
                val uid = SessionManager.getCurrentUserId()
                UserRepository.updateSetup(
                    uid            = uid,
                    currency       = selectedCurrency,
                    initialBalance = balance,
                    language       = selectedLanguage
                )
                WalletRepository.updateDefaultCashBalance(uid, balance)

                val cal = Calendar.getInstance()
                WalletRepository.upsertMonthlyBalance(
                    MonthlyBalance(
                        month          = cal.get(Calendar.MONTH) + 1,
                        year           = cal.get(Calendar.YEAR),
                        cashBalance    = balance.toLong(),
                        accountBalance = 0L
                    ),
                    uid = uid
                )

                ThemeManager.setLanguage(selectedLanguage)
                SessionManager.setCurrency(selectedCurrency)

                startActivity(Intent(this@SetupActivity, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@SetupActivity, "Lỗi lưu thiết lập: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                binding.btnStartUsing.isEnabled = true
            }
        }
    }
}
