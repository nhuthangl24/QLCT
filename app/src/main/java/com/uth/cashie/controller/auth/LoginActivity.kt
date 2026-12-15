package com.uth.cashie.controller.auth

import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.uth.cashie.R
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.controller.transaction.MainActivity
import com.uth.cashie.databinding.ActivityLoginBinding
import com.uth.cashie.model.repository.AuthRepository
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.util.ThemeManager
import kotlinx.coroutines.launch

class LoginActivity : BaseActivity() {

    private lateinit var binding: ActivityLoginBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessionManager.init(this)

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyTheme()
        loadSavedAccounts()

        binding.btnLogin.setOnClickListener {
            attemptLogin()
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }
    }

    private fun loadSavedAccounts() {
        val usernames = SessionManager.getSavedUsernames()
        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_dropdown_item_1line,
            usernames
        )
        binding.edtUsername.setAdapter(adapter)

        val remembered = SessionManager.getRememberedUsername()
        if (!remembered.isNullOrBlank()) {
            binding.edtUsername.setText(remembered)
            binding.cbRemember.isChecked = true
        }
    }

    private fun applyTheme() {
        val colorInt = ThemeManager.getThemeColorInt()
        ThemeManager.applyLightStatusBar(this, android.graphics.Color.parseColor("#F5F7FA"))
        binding.ivWallet.imageTintList = android.content.res.ColorStateList.valueOf(colorInt)
        binding.tvAppName.setTextColor(colorInt)
        binding.cbRemember.setTextColor(colorInt)
        binding.cbRemember.buttonTintList = android.content.res.ColorStateList.valueOf(colorInt)
        ThemeManager.applyToButton(binding.btnLogin)
        ThemeManager.applyToTextInput(binding.tilUsername)
        ThemeManager.applyToTextInput(binding.tilPassword)

        val fullText = getString(R.string.login_register_prompt)
        val registerWord = "Đăng ký"
        val start = fullText.indexOf(registerWord)
        if (start >= 0) {
            val spannable = SpannableString(fullText)
            val end = start + registerWord.length
            spannable.setSpan(StyleSpan(Typeface.BOLD), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            spannable.setSpan(ForegroundColorSpan(colorInt), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            binding.tvRegister.text = spannable
        } else {
            binding.tvRegister.setTextColor(colorInt)
        }
    }

    private fun attemptLogin() {
        val username = binding.edtUsername.text.toString().trim()
        val password = binding.edtPassword.text.toString().trim()
        val rememberMe = binding.cbRemember.isChecked

        if (username.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tài khoản", Toast.LENGTH_SHORT).show()
            return
        }

        if (password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show()
            return
        }

        binding.btnLogin.isEnabled = false
        lifecycleScope.launch {
            try {
                val profile = AuthRepository.login(username, password)

                SessionManager.setRememberLogin(rememberMe)
                SessionManager.setCurrency(profile.currency)
                SessionManager.addSavedUsername(username, rememberMe)

                ThemeManager.setThemeColor(profile.themeColor)
                ThemeManager.setLanguage(profile.language)

                Toast.makeText(this@LoginActivity, getString(R.string.toast_login_success), Toast.LENGTH_SHORT).show()
                goToMain()
            } catch (e: FirebaseAuthInvalidUserException) {
                Toast.makeText(this@LoginActivity, "Không tìm thấy tài khoản", Toast.LENGTH_SHORT).show()
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                Toast.makeText(this@LoginActivity, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Lỗi đăng nhập: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
            } finally {
                binding.btnLogin.isEnabled = true
            }
        }
    }

    private fun goToMain() {
        startActivity(
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        )
        finish()
    }
}
