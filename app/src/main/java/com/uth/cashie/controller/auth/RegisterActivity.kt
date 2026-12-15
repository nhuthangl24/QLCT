package com.uth.cashie.controller.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.model.repository.AuthRepository
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.util.AvatarUtils
import com.uth.cashie.view.screen.RegisterScreen
import com.uth.cashie.view.theme.CashieTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Controller màn hình Đăng ký tài khoản.
 */
class RegisterActivity : BaseActivity() {

    private var avatarBase64 by mutableStateOf<String?>(null)
    private var usernameError by mutableStateOf<String?>(null)
    private var isLoading by mutableStateOf(false)

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            lifecycleScope.launch {
                avatarBase64 = withContext(Dispatchers.IO) {
                    AvatarUtils.uriToBase64(contentResolver, uri)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CashieTheme {
                RegisterScreen(
                    avatarBase64 = avatarBase64,
                    usernameServerError = usernameError,
                    isLoading = isLoading,
                    onPickImage = { pickImage.launch("image/*") },
                    onBack = { finish() },
                    onRegisterConfirm = { fullName, username, email, password ->
                        registerUser(fullName, username, email, password)
                    }
                )
            }
        }
    }

    private fun registerUser(fullName: String, username: String, email: String, password: String) {
        isLoading = true
        usernameError = null
        lifecycleScope.launch {
            try {
                AuthRepository.register(
                    username = username,
                    password = password,
                    fullName = fullName,
                    contactEmail = email,
                    avatarBase64 = avatarBase64
                )
                SessionManager.setRememberLogin(true)
                SessionManager.setCurrency("VND")
                SessionManager.addSavedUsername(username, true)

                Toast.makeText(
                    this@RegisterActivity,
                    "Đăng ký thành công! Hãy thiết lập tài khoản.",
                    Toast.LENGTH_SHORT
                ).show()

                val intent = Intent(this@RegisterActivity, SetupActivity::class.java).apply {
                    putExtra("fullName", fullName)
                }
                startActivity(intent)
                finish()
            } catch (_: FirebaseAuthUserCollisionException) {
                usernameError = "Tên đăng nhập đã tồn tại"
            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Lỗi đăng ký: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            } finally {
                isLoading = false
            }
        }
    }
}
