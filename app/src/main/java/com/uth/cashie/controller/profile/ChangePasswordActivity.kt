package com.uth.cashie.controller.profile

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.model.repository.AuthRepository
import com.uth.cashie.util.AppStrings
import com.uth.cashie.view.screen.ChangePasswordScreen
import com.uth.cashie.view.theme.CashieTheme
import kotlinx.coroutines.launch

/**
 * Controller đổi mật khẩu tài khoản Firebase Auth.
 */
class ChangePasswordActivity : BaseActivity() {

    private var serverError by mutableStateOf<String?>(null)
    private var isSaving by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CashieTheme {
                ChangePasswordScreen(
                    currentPwServerError = serverError,
                    isSaving = isSaving,
                    onBack = { finish() },
                    onClearServerError = { serverError = null },
                    onSubmit = { current, newPw -> changePassword(current, newPw) }
                )
            }
        }
    }

    private fun changePassword(current: String, newPw: String) {
        val strings = AppStrings.currentNonComposable()
        isSaving = true
        serverError = null
        lifecycleScope.launch {
            try {
                AuthRepository.changePassword(current, newPw)
                Toast.makeText(this@ChangePasswordActivity, strings.toastPwChanged, Toast.LENGTH_SHORT).show()
                finish()
            } catch (_: FirebaseAuthInvalidCredentialsException) {
                serverError = strings.errWrongPw
            } catch (e: Exception) {
                Toast.makeText(this@ChangePasswordActivity, "Lỗi đổi mật khẩu: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            } finally {
                isSaving = false
            }
        }
    }
}
