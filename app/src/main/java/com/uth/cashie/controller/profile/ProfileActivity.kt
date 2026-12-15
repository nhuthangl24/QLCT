package com.uth.cashie.controller.profile

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import com.uth.cashie.R
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.controller.auth.LoginActivity
import com.uth.cashie.controller.transaction.MainActivity
import com.uth.cashie.databinding.ActivityProfileBinding
import com.uth.cashie.model.MonthlyBalance
import com.uth.cashie.model.repository.AuthRepository
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.model.repository.TransactionRepository
import com.uth.cashie.model.repository.UserRepository
import com.uth.cashie.model.repository.WalletRepository
import com.uth.cashie.util.AvatarUtils
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.util.onNewIntentBottomNav
import com.uth.cashie.util.setupBottomNav
import com.uth.cashie.view.adapter.TransactionAdapter.Companion.formatVND
import kotlinx.coroutines.launch
import java.util.Calendar
import kotlin.math.abs

class ProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityProfileBinding
    private var selectedColor: String = ThemeManager.getThemeColor()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyTheme()
        setupButtons()
        setupBottomNav(binding.bubbleNav, R.id.nav_profile)
        buildColorPicker()
        updateLanguageLabel(ThemeManager.getLanguage())
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        onNewIntentBottomNav(intent, binding.bubbleNav, R.id.nav_profile)
    }

    override fun onResume() {
        super.onResume()
        selectedColor = ThemeManager.getThemeColor()
        applyTheme()
        buildColorPicker()
        loadProfile()
        loadMonthStats()
    }

    // ── Theme ─────────────────────────────────────────────────────────────────

    private fun applyTheme() {
        val colorInt       = ThemeManager.getThemeColorInt()
        val containerBg    = ThemeManager.getSolidContainerColor()
        val colorStateList = ColorStateList.valueOf(colorInt)

        ThemeManager.applyLightStatusBar(this, Color.WHITE)
        binding.tvProfileTitle.setTextColor(colorInt)
        binding.tvCurrentCurrency.setTextColor(colorInt)
        binding.tvCurrentLanguage.setTextColor(colorInt)
        binding.tvStatIncomeValue.setTextColor(colorInt)
        binding.bubbleNav.updateThemeColor(colorInt)

        ThemeManager.applyToGradientCard(binding.profileHeaderCard)

        binding.ivAvatar.background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(Color.argb(55, 255, 255, 255))
        }
        binding.ivAvatar.imageTintList = ColorStateList.valueOf(Color.WHITE)
        binding.ivAvatar.scaleType = ImageView.ScaleType.CENTER_INSIDE
        binding.ivAvatar.setPadding(14, 14, 14, 14)

        listOf(
            binding.iconCircleEditInfo       to binding.iconEditInfo,
            binding.iconCircleChangePassword to binding.iconChangePassword,
            binding.iconCircleCurrency       to binding.iconCurrency,
            binding.iconCircleConverter      to binding.iconConverter
        ).forEach { (circle, icon) ->
            circle.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(containerBg)
            }
            icon.imageTintList = colorStateList
        }

        listOf(binding.iconCircleLanguage, binding.iconCircleAbout).forEach { circle ->
            circle.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(containerBg)
            }
        }
    }

    // ── Inline 6-Color Fintech Theme Picker ───────────────────────────────────

    private fun buildColorPicker() {
        val row  = binding.colorPickerRow
        val dp   = resources.displayMetrics.density
        val size = (40 * dp).toInt()

        row.removeAllViews()

        ThemeManager.THEME_COLORS.forEach { hex ->
            val slot = FrameLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(0, size, 1f)
            }

            val circle = View(this).apply {
                layoutParams = FrameLayout.LayoutParams(
                    (30 * dp).toInt(), (30 * dp).toInt(), Gravity.CENTER
                )
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.parseColor(hex))
                }
            }
            slot.addView(circle)

            val ring = View(this).apply {
                layoutParams = FrameLayout.LayoutParams(size, size, Gravity.CENTER)
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(Color.TRANSPARENT)
                    setStroke((2.5f * dp).toInt(), Color.parseColor(hex))
                }
                visibility = if (hex.equals(selectedColor, ignoreCase = true)) View.VISIBLE else View.INVISIBLE
            }
            slot.addView(ring)

            slot.setOnClickListener {
                selectedColor = hex
                ThemeManager.setThemeColor(hex)
                applyTheme()
                loadProfile()
                refreshColorSelection(row, hex)
                lifecycleScope.launch {
                    runCatching { UserRepository.updateThemeColor(hexColor = hex) }
                }
                Toast.makeText(this, R.string.toast_theme_applied, Toast.LENGTH_SHORT).show()
            }

            row.addView(slot)
        }
    }

    private fun refreshColorSelection(row: LinearLayout, selectedHex: String) {
        ThemeManager.THEME_COLORS.forEachIndexed { i, hex ->
            val slot = row.getChildAt(i) as? FrameLayout ?: return@forEachIndexed
            val ring = slot.getChildAt(1) as? View ?: return@forEachIndexed
            ring.visibility = if (hex.equals(selectedHex, ignoreCase = true)) View.VISIBLE else View.INVISIBLE
        }
    }

    // ── Load User Profile & Monthly Stats ─────────────────────────────────────

    private fun loadProfile() {
        lifecycleScope.launch {
            val user = runCatching { UserRepository.getProfile() }.getOrNull() ?: return@launch

            binding.tvProfileName.text     = user.fullName
            binding.tvProfileUsername.text = "@${user.username}"
            binding.tvCurrencyBadge.text   = user.currency
            binding.tvCurrentCurrency.text = user.currency

            val bmp = AvatarUtils.base64ToBitmap(user.avatarBase64)
            if (bmp != null) {
                binding.ivAvatar.setImageBitmap(bmp)
                binding.ivAvatar.imageTintList = null
                binding.ivAvatar.scaleType = ImageView.ScaleType.CENTER_CROP
                binding.ivAvatar.setPadding(0, 0, 0, 0)
            }
        }
    }

    private fun loadMonthStats() {
        val cal = Calendar.getInstance()
        val month = cal.get(Calendar.MONTH) + 1
        val year  = cal.get(Calendar.YEAR)

        lifecycleScope.launch {
            val txs = runCatching { TransactionRepository.getByMonth(month, year) }.getOrDefault(emptyList())
            val income  = txs.filter { it.isIncome }.sumOf { it.amount }
            val expense = txs.filter { !it.isIncome }.sumOf { abs(it.amount) }
            val count   = txs.size

            val currency = SessionManager.getCurrency()
            binding.tvStatIncomeValue.text       = formatVND(income, currency)
            binding.tvStatExpenseValue.text      = formatVND(expense, currency)
            binding.tvStatTransactionsValue.text = count.toString()
        }
    }

    // ── Buttons & Menus ───────────────────────────────────────────────────────

    private fun setupButtons() {
        binding.btnEdit.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }
        binding.menuEditInfo.setOnClickListener {
            startActivity(Intent(this, EditProfileActivity::class.java))
        }
        binding.menuChangePassword.setOnClickListener {
            startActivity(Intent(this, ChangePasswordActivity::class.java))
        }
        binding.menuCurrency.setOnClickListener { showCurrencyDialog() }
        binding.menuConverter.setOnClickListener { showWalletTransferDialog() }
        binding.menuLanguage.setOnClickListener { showLanguageDialog() }
        binding.menuAbout.setOnClickListener {
            startActivity(Intent(this, AboutActivity::class.java))
        }
        binding.menuLogout.setOnClickListener { showLogoutDialog() }
    }

    private fun updateLanguageLabel(lang: String) {
        binding.tvCurrentLanguage.text = if (lang == "en") "EN" else "VI"
    }

    private fun showLanguageDialog() {
        val options = arrayOf(
            getString(R.string.setting_language_vi),
            getString(R.string.setting_language_en)
        )
        val currentLang = ThemeManager.getLanguage()
        val checkedItem = if (currentLang == "en") 1 else 0

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.setting_language))
            .setSingleChoiceItems(options, checkedItem) { dialog, which ->
                val lang = if (which == 1) "en" else "vi"
                dialog.dismiss()
                if (lang == currentLang) return@setSingleChoiceItems
                ThemeManager.setLanguage(lang)
                updateLanguageLabel(lang)

                lifecycleScope.launch {
                    runCatching { UserRepository.updateLanguage(lang = lang) }
                    startActivity(
                        Intent(this@ProfileActivity, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }
                    )
                }
            }
            .show()
    }

    private fun showCurrencyDialog() {
        lifecycleScope.launch {
            val user = runCatching { UserRepository.getProfile() }.getOrNull() ?: return@launch
            val themeColor = ThemeManager.getThemeColorInt()
            val colorList  = ColorStateList.valueOf(themeColor)
            val current    = if (user.currency == "USD") 1 else 0

            val radioGroup = RadioGroup(this@ProfileActivity).apply {
                orientation = RadioGroup.VERTICAL
                setPadding(64, 24, 64, 8)
            }
            arrayOf("VND — Việt Nam Đồng", "USD — US Dollar").forEachIndexed { idx, label ->
                RadioButton(this@ProfileActivity).apply {
                    text = label
                    id = idx
                    isChecked = idx == current
                    buttonTintList = colorList
                    setPadding(8, 20, 8, 20)
                    radioGroup.addView(this)
                }
            }

            val dialog = AlertDialog.Builder(this@ProfileActivity)
                .setTitle(getString(R.string.profile_menu_currency))
                .setView(radioGroup)
                .show()

            radioGroup.setOnCheckedChangeListener { _, checkedId ->
                val currency = if (checkedId == 1) "USD" else "VND"
                lifecycleScope.launch {
                    runCatching { UserRepository.updateCurrency(currency = currency) }
                }
                SessionManager.setCurrency(currency)
                binding.tvCurrencyBadge.text   = currency
                binding.tvCurrentCurrency.text = currency
                loadMonthStats()
                dialog.dismiss()
                Toast.makeText(this@ProfileActivity, getString(R.string.toast_saved), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun showWalletTransferDialog() {
        val dialogView    = layoutInflater.inflate(R.layout.dialog_wallet_transfer, null)
        val tvFromEmoji   = dialogView.findViewById<TextView>(R.id.tvFromEmoji)
        val tvFromName    = dialogView.findViewById<TextView>(R.id.tvFromName)
        val tvFromBal     = dialogView.findViewById<TextView>(R.id.tvFromBalance)
        val tvToEmoji     = dialogView.findViewById<TextView>(R.id.tvToEmoji)
        val tvToName      = dialogView.findViewById<TextView>(R.id.tvToName)
        val tvToBal       = dialogView.findViewById<TextView>(R.id.tvToBalance)
        val btnSwap       = dialogView.findViewById<ImageButton>(R.id.btnSwapWallet)
        val tilAmount     = dialogView.findViewById<TextInputLayout>(R.id.tilTransferAmount)
        val etAmount      = dialogView.findViewById<TextInputEditText>(R.id.etTransferAmount)
        val layoutPreview = dialogView.findViewById<LinearLayout>(R.id.layoutTransferPreview)
        val tvFromAfter   = dialogView.findViewById<TextView>(R.id.tvFromAfter)
        val tvToAfter     = dialogView.findViewById<TextView>(R.id.tvToAfter)
        val layoutFrom    = dialogView.findViewById<LinearLayout>(R.id.layoutFromWallet)
        val layoutTo      = dialogView.findViewById<LinearLayout>(R.id.layoutToWallet)

        val themeColor = ThemeManager.getThemeColorInt()
        ThemeManager.applyToTextInput(tilAmount)
        btnSwap.imageTintList = ColorStateList.valueOf(themeColor)

        val currency = SessionManager.getCurrency()

        lifecycleScope.launch {
            val cal = Calendar.getInstance()
            val year  = cal.get(Calendar.YEAR)
            val month = cal.get(Calendar.MONTH) + 1

            val wallets = WalletRepository.getAllWallets()
            val cashWallet = wallets.firstOrNull { it.type == "cash" }
            val bankWallet = wallets.firstOrNull { it.type == "bank" }

            val monthEntity = WalletRepository.getMonthlyBalance(month, year)
            val cashOpening = monthEntity?.cashBalance    ?: 0L
            val bankOpening = monthEntity?.accountBalance ?: 0L

            val monthTxs = TransactionRepository.getByMonth(month, year)
            val cashNet = cashWallet?.let { w -> monthTxs.filter { it.walletId == w.id }.sumOf { it.amount } } ?: 0L
            val bankNet = bankWallet?.let { w -> monthTxs.filter { it.walletId == w.id }.sumOf { it.amount } } ?: 0L

            val cashBalance = cashOpening + cashNet
            val bankBalance = bankOpening + bankNet
            var fromIsCash = true

            fun emojiBg(color: Int, alpha: Int = 30) = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color)))
            }

            fun roundedBg(color: Int, alpha: Int = 18, radius: Float = 12f) =
                GradientDrawable().apply {
                    shape = GradientDrawable.RECTANGLE
                    cornerRadius = radius * resources.displayMetrics.density
                    setColor(Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color)))
                }

            val colorGreen = Color.parseColor("#10B981")
            val colorRed   = Color.parseColor("#EF4444")

            fun bindWallets() {
                val fromEmoji = if (fromIsCash) cashWallet?.iconEmoji ?: "💵" else bankWallet?.iconEmoji ?: "🏦"
                val fromName  = if (fromIsCash) cashWallet?.name ?: "Tiền mặt" else bankWallet?.name ?: "Tài khoản NH"
                val fromBal   = if (fromIsCash) cashBalance else bankBalance
                val toEmoji   = if (fromIsCash) bankWallet?.iconEmoji ?: "🏦" else cashWallet?.iconEmoji ?: "💵"
                val toName    = if (fromIsCash) bankWallet?.name ?: "Tài khoản NH" else cashWallet?.name ?: "Tiền mặt"
                val toBal     = if (fromIsCash) bankBalance else cashBalance

                tvFromEmoji.text = fromEmoji
                tvFromName.text  = fromName
                tvFromBal.text   = "Số dư: ${formatVND(fromBal, currency)}"
                tvFromBal.setTextColor(if (fromBal < 0) colorRed else colorGreen)
                tvToEmoji.text   = toEmoji
                tvToName.text    = toName
                tvToBal.text     = "Số dư: ${formatVND(toBal, currency)}"
                tvToBal.setTextColor(if (toBal < 0) colorRed else colorGreen)

                tvFromEmoji.background = emojiBg(themeColor, 35)
                tvToEmoji.background   = emojiBg(Color.GRAY, 25)
                layoutFrom.background  = roundedBg(themeColor, 18)
                layoutTo.background    = roundedBg(Color.GRAY, 8)

                val amount = etAmount.text.toString().toLongOrNull() ?: 0L
                if (amount > 0) {
                    val newFrom = fromBal - amount
                    val newTo   = toBal + amount
                    tvFromAfter.text = formatVND(newFrom, currency)
                    tvFromAfter.setTextColor(if (newFrom < 0) colorRed else colorGreen)
                    tvToAfter.text = formatVND(newTo, currency)
                    tvToAfter.setTextColor(if (newTo < 0) colorRed else colorGreen)
                    layoutPreview.visibility = View.VISIBLE
                } else {
                    layoutPreview.visibility = View.GONE
                }
            }

            bindWallets()

            btnSwap.setOnClickListener {
                fromIsCash = !fromIsCash
                bindWallets()
            }

            etAmount.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) { bindWallets() }
            })

            AlertDialog.Builder(this@ProfileActivity)
                .setTitle(getString(R.string.profile_menu_converter))
                .setView(dialogView)
                .setPositiveButton(android.R.string.ok) { _, _ ->
                    val amount = etAmount.text.toString().toLongOrNull() ?: 0L
                    if (amount <= 0L) {
                        Toast.makeText(this@ProfileActivity, getString(R.string.transfer_error_amount), Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    val currentFromBal = if (fromIsCash) cashBalance else bankBalance
                    if (amount > currentFromBal) {
                        Toast.makeText(this@ProfileActivity, getString(R.string.transfer_error_insufficient), Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }
                    lifecycleScope.launch {
                        val newCash = if (fromIsCash) cashOpening - amount else cashOpening + amount
                        val newBank = if (fromIsCash) bankOpening + amount else bankOpening - amount
                        WalletRepository.upsertMonthlyBalance(
                            MonthlyBalance(
                                month          = month,
                                year           = year,
                                cashBalance    = newCash,
                                accountBalance = newBank
                            )
                        )
                        Toast.makeText(this@ProfileActivity, getString(R.string.transfer_success), Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
                .also { d ->
                    d.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(themeColor)
                    d.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(themeColor)
                }
        }
    }

    private fun showLogoutDialog() {
        val dialog = AlertDialog.Builder(this)
            .setTitle(getString(R.string.setting_logout_confirm_title))
            .setMessage(getString(R.string.setting_logout_confirm_msg))
            .setPositiveButton(getString(R.string.setting_logout_confirm_yes)) { _, _ ->
                AuthRepository.logout()
                val intent = Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
            }
            .setNegativeButton(getString(R.string.setting_logout_confirm_no), null)
            .show()
        val themeColor = ThemeManager.getThemeColorInt()
        dialog.getButton(AlertDialog.BUTTON_POSITIVE)?.setTextColor(themeColor)
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)?.setTextColor(themeColor)
    }
}
