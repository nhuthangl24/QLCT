package com.uth.cashie.controller.transaction

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.uth.cashie.R
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.databinding.ActivityAddTransactionBinding
import com.uth.cashie.model.EmojiCategory
import com.uth.cashie.model.Transaction
import com.uth.cashie.model.repository.CategoryRepository
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.model.repository.TransactionRepository
import com.uth.cashie.model.repository.WalletRepository
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.adapter.EmojiCategoryAdapter
import com.uth.cashie.view.adapter.WalletPickerAdapter
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class AddTransactionActivity : BaseActivity() {

    private lateinit var binding: ActivityAddTransactionBinding
    private val categoryAdapter = EmojiCategoryAdapter { cat -> selectedCategory = cat }

    private var isIncome = true
    private var selectedCategory: EmojiCategory? = null
    private var selectedDateMs: Long = System.currentTimeMillis()
    private var selectedWalletId: String? = null
    private var selectedWalletName: String = ""
    private var editingId: String? = null
    private var originalTime: String? = null

    private val storedDateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    private val displayDateFmt = SimpleDateFormat("dd 'tháng' MM, yyyy", Locale.getDefault())
    private val timeFmt = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddTransactionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        editingId = intent.getStringExtra(EXTRA_TRANSACTION_ID)

        applyTheme()
        setupCategoryRecyclerView()
        setupToggle()
        setupDatePicker()
        setupWalletPicker()
        setupSaveButton()
        setupBack()

        if (!editingId.isNullOrBlank()) {
            binding.tvToolbarTitle.text = getString(R.string.edit_transaction_title)
            loadTransactionForEdit()
        } else {
            updateDateDisplay(selectedDateMs)
            switchType(income = false, animate = false)
        }
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
        categoryAdapter.notifyDataSetChanged()
    }

    private fun applyTheme() {
        val themeColor = ThemeManager.getThemeColorInt()
        ThemeManager.applyLightStatusBar(this, android.graphics.Color.WHITE)
        binding.tvToolbarTitle.setTextColor(themeColor)
        binding.btnSaveTransaction.backgroundTintList = android.content.res.ColorStateList.valueOf(themeColor)
        binding.tvCurrencySymbol.text = if (SessionManager.getCurrency() == "USD") "$" else "đ"
    }

    // ── Category grid ──────────────────────────────────────────────────────────

    private fun setupCategoryRecyclerView() {
        binding.rvCategories.layoutManager = GridLayoutManager(this, 5)
        binding.rvCategories.adapter = categoryAdapter
    }

    private fun loadCategories(preselectName: String? = null) {
        lifecycleScope.launch {
            val list = runCatching {
                CategoryRepository.getCategoriesByTypeOrderedByUsage(
                    SessionManager.getCurrentUserId(),
                    if (isIncome) "income" else "expense"
                )
            }.getOrDefault(emptyList())

            categoryAdapter.submitList(list.ifEmpty {
                if (isIncome) EmojiCategory.INCOME else EmojiCategory.EXPENSE
            })
            if (!preselectName.isNullOrBlank()) {
                categoryAdapter.selectByName(preselectName)
            }
        }
    }

    // ── Type toggle ────────────────────────────────────────────────────────────

    private fun setupToggle() {
        binding.btnToggleIncome.setOnClickListener { switchType(income = true) }
        binding.btnToggleExpense.setOnClickListener { switchType(income = false) }
    }

    private fun switchType(income: Boolean, animate: Boolean = true, preselectCategory: String? = null) {
        isIncome = income
        val themeColor = ThemeManager.getThemeColorInt()

        if (income) {
            binding.btnToggleIncome.setBackgroundResource(R.drawable.bg_button_primary)
            binding.btnToggleIncome.backgroundTintList = android.content.res.ColorStateList.valueOf(themeColor)
            binding.btnToggleIncome.setTextColor(getColor(android.R.color.white))
            binding.btnToggleExpense.setBackgroundResource(android.R.color.transparent)
            binding.btnToggleExpense.setTextColor(android.graphics.Color.parseColor("#888888"))
        } else {
            binding.btnToggleExpense.setBackgroundResource(R.drawable.bg_button_primary)
            binding.btnToggleExpense.backgroundTintList = android.content.res.ColorStateList.valueOf(themeColor)
            binding.btnToggleExpense.setTextColor(getColor(android.R.color.white))
            binding.btnToggleIncome.setBackgroundResource(android.R.color.transparent)
            binding.btnToggleIncome.setTextColor(android.graphics.Color.parseColor("#888888"))
        }
        if (preselectCategory == null) selectedCategory = null
        loadCategories(preselectCategory)
    }

    // ── Date picker ────────────────────────────────────────────────────────────

    private fun setupDatePicker() {
        binding.layoutPickDate.setOnClickListener { showDatePicker() }
    }

    private fun showDatePicker() {
        val cal = Calendar.getInstance().apply { timeInMillis = selectedDateMs }
        val themeColor = ThemeManager.getThemeColorInt()
        val dpd = DatePickerDialog(
            this,
            { _, year, month, day ->
                val picked = Calendar.getInstance().apply { set(year, month, day) }
                selectedDateMs = picked.timeInMillis
                updateDateDisplay(selectedDateMs)
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        )
        dpd.setOnShowListener {
            dpd.getButton(android.app.AlertDialog.BUTTON_POSITIVE).setTextColor(themeColor)
            dpd.getButton(android.app.AlertDialog.BUTTON_NEGATIVE).setTextColor(themeColor)
        }
        dpd.show()
    }

    private fun updateDateDisplay(ms: Long) {
        binding.tvSelectedDate.text = displayDateFmt.format(Date(ms))
    }

    // ── Wallet picker ──────────────────────────────────────────────────────────

    private fun setupWalletPicker() {
        loadWallets()
        binding.layoutPickWallet.setOnClickListener {
            showWalletPickerDialog()
        }
    }

    private fun loadWallets() {
        lifecycleScope.launch {
            val wallets = runCatching { WalletRepository.getAllWallets() }.getOrDefault(emptyList())
            if (wallets.isNotEmpty() && selectedWalletId == null) {
                val defaultWallet = wallets.firstOrNull { it.isDefault } ?: wallets.first()
                selectedWalletId = defaultWallet.id
                selectedWalletName = defaultWallet.name
                binding.tvSelectedWallet.text = selectedWalletName
            }
        }
    }

    private fun showWalletPickerDialog() {
        lifecycleScope.launch {
            val wallets = WalletRepository.getAllWallets()
            val cal = Calendar.getInstance()
            val year  = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1

            val monthEntity = WalletRepository.getMonthlyBalance(month, year)
            val monthTxs    = TransactionRepository.getByMonth(month, year)

            val items = wallets.map { wallet ->
                val opening = when (wallet.type) {
                    "cash" -> monthEntity?.cashBalance    ?: 0L
                    "bank" -> monthEntity?.accountBalance ?: 0L
                    else   -> 0L
                }
                val net = monthTxs.filter { it.walletId == wallet.id }.sumOf { it.amount }
                WalletPickerAdapter.WalletItem(wallet, opening + net)
            }

            var dialog: AlertDialog? = null

            val rv = RecyclerView(this@AddTransactionActivity).apply {
                layoutManager = LinearLayoutManager(this@AddTransactionActivity)
                setPadding(40, 16, 40, 16)
                clipToPadding = false
            }

            val adapter = WalletPickerAdapter(items, ThemeManager.getThemeColorInt()) { selected ->
                selectedWalletId   = selected.wallet.id
                selectedWalletName = selected.wallet.name
                binding.tvSelectedWallet.text = selectedWalletName
                dialog?.dismiss()
            }
            adapter.setSelectedId(selectedWalletId)
            rv.adapter = adapter

            dialog = AlertDialog.Builder(this@AddTransactionActivity)
                .setTitle("Chọn ví")
                .setView(rv)
                .setNegativeButton("Hủy", null)
                .show().also { d ->
                    d.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(ThemeManager.getThemeColorInt())
                }
        }
    }

    // ── Save ───────────────────────────────────────────────────────────────────

    private fun setupSaveButton() {
        binding.btnSaveTransaction.setOnClickListener { saveTransaction() }
    }

    private fun saveTransaction() {
        val rawAmount = binding.etAmount.text.toString()
            .replace(",", "").replace(".", "").trim()
        val amountValue = rawAmount.toLongOrNull() ?: 0L

        if (amountValue <= 0L) {
            Toast.makeText(this, getString(R.string.error_amount_empty), Toast.LENGTH_SHORT).show()
            return
        }

        val cat = selectedCategory
        if (cat == null) {
            Toast.makeText(this, getString(R.string.error_category_empty), Toast.LENGTH_SHORT).show()
            return
        }

        val noteText = binding.etNote.text.toString().trim()
        val title = noteText.ifEmpty { cat.name }
        val finalAmount = if (isIncome) amountValue else -amountValue
        val dateStr = storedDateFmt.format(Date(selectedDateMs))
        val editId = editingId
        val timeStr = if (!editId.isNullOrBlank()) originalTime ?: timeFmt.format(Date()) else timeFmt.format(Date())

        binding.btnSaveTransaction.isEnabled = false
        lifecycleScope.launch {
            try {
                if (!editId.isNullOrBlank()) {
                    val updated = Transaction(
                        id           = editId,
                        title        = title,
                        category     = cat.name,
                        emoji        = cat.emoji,
                        iconColorHex = cat.colorHex,
                        amount       = finalAmount,
                        isIncome     = isIncome,
                        time         = timeStr,
                        date         = dateStr,
                        walletId     = selectedWalletId,
                        walletName   = selectedWalletName
                    )
                    TransactionRepository.update(updated)
                    Toast.makeText(this@AddTransactionActivity, getString(R.string.toast_transaction_updated), Toast.LENGTH_SHORT).show()
                } else {
                    val newTx = Transaction(
                        id           = "",
                        title        = title,
                        category     = cat.name,
                        emoji        = cat.emoji,
                        iconColorHex = cat.colorHex,
                        amount       = finalAmount,
                        isIncome     = isIncome,
                        time         = timeStr,
                        date         = dateStr,
                        walletId     = selectedWalletId,
                        walletName   = selectedWalletName
                    )
                    TransactionRepository.add(newTx)
                    Toast.makeText(this@AddTransactionActivity, getString(R.string.toast_transaction_saved), Toast.LENGTH_SHORT).show()
                }

                setResult(RESULT_OK)
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@AddTransactionActivity, "Lỗi lưu giao dịch: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                binding.btnSaveTransaction.isEnabled = true
            }
        }
    }

    // ── Load for edit ──────────────────────────────────────────────────────────

    private fun loadTransactionForEdit() {
        val editId = editingId ?: return
        lifecycleScope.launch {
            val tx = TransactionRepository.getById(editId) ?: run { finish(); return@launch }
            originalTime = tx.time

            selectedCategory = EmojiCategory(tx.category, tx.emoji, tx.iconColorHex)
            switchType(income = tx.isIncome, animate = false, preselectCategory = tx.category)

            val absAmount = if (tx.amount < 0) -tx.amount else tx.amount
            binding.etAmount.setText(absAmount.toString())
            binding.etNote.setText(tx.title)

            runCatching {
                val parsed = storedDateFmt.parse(tx.date)
                if (parsed != null) {
                    selectedDateMs = parsed.time
                    updateDateDisplay(selectedDateMs)
                }
            }

            if (!tx.walletId.isNullOrBlank()) {
                selectedWalletId = tx.walletId
                selectedWalletName = tx.walletName ?: ""
                binding.tvSelectedWallet.text = selectedWalletName
            }
        }
    }

    private fun setupBack() {
        binding.btnBack.setOnClickListener { finish() }
    }

    companion object {
        const val EXTRA_TRANSACTION_ID = "extra_transaction_id"
    }
}
