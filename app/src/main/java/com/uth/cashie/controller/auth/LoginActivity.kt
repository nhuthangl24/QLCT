package com.uth.cashie.controller.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.controller.transaction.MainActivity
import com.uth.cashie.model.repository.AuthRepository
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.screen.LoginScreen
import com.uth.cashie.view.theme.CashieTheme
import kotlinx.coroutines.launch

/**
 * Controller màn hình Đăng nhập.
 */
class LoginActivity : BaseActivity() {

    private var isLoading by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val remembered = SessionManager.getRememberedUsername().orEmpty()
        val savedUsernames = SessionManager.getSavedUsernames()

        setContent {
            CashieTheme {
                LoginScreen(
                    initialUsername = remembered,
                    initialRemember = remembered.isNotBlank(),
                    savedUsernames = savedUsernames,
                    isLoading = isLoading,
                    onLogin = { username, password, rememberMe ->
                        performLogin(username, password, rememberMe)
                    },
                    onRegisterClick = {
                        startActivity(Intent(this, RegisterActivity::class.java))
                    }
                )
            }
        }
    }

    private fun performLogin(username: String, password: String, rememberMe: Boolean) {
        if (username.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập tài khoản", Toast.LENGTH_SHORT).show()
            return
        }
        if (password.isEmpty()) {
            Toast.makeText(this, "Vui lòng nhập mật khẩu", Toast.LENGTH_SHORT).show()
            return
        }

        isLoading = true
        lifecycleScope.launch {
            try {
                val profile = AuthRepository.login(username, password)
                SessionManager.setRememberLogin(rememberMe)
                SessionManager.setCurrency(profile.currency)
                SessionManager.addSavedUsername(username, rememberMe)
                ThemeManager.setThemeColor(profile.themeColor)
                ThemeManager.setLanguage(profile.language)

                Toast.makeText(
                    this@LoginActivity,
                    AppStrings.currentNonComposable().toastLoginSuccess,
                    Toast.LENGTH_SHORT
                ).show()

                val intent = Intent(this@LoginActivity, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                }
                startActivity(intent)
                finish()
            } catch (_: FirebaseAuthInvalidUserException) {
                Toast.makeText(this@LoginActivity, "Không tìm thấy tài khoản", Toast.LENGTH_SHORT).show()
            } catch (_: FirebaseAuthInvalidCredentialsException) {
                Toast.makeText(this@LoginActivity, "Sai tài khoản hoặc mật khẩu", Toast.LENGTH_SHORT).show()
            } catch (e: Exception) {
                Toast.makeText(this@LoginActivity, "Lỗi đăng nhập: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                isLoading = false
            }
        }
    }
}
