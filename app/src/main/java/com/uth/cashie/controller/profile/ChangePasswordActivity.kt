package com.uth.cashie.controller.profile

import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.uth.cashie.R
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.databinding.ActivityChangePasswordBinding
import com.uth.cashie.model.repository.AuthRepository
import com.uth.cashie.util.ThemeManager
import kotlinx.coroutines.launch

class ChangePasswordActivity : BaseActivity() {

    private lateinit var binding: ActivityChangePasswordBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChangePasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyTheme()
        binding.btnBack.setOnClickListener { finish() }
        binding.btnChangePassword.setOnClickListener { attemptChangePassword() }
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
    }

    private fun applyTheme() {
        ThemeManager.applyThemeToWindow(this, binding.appBarLayout,
            binding.tvToolbarTitle, binding.btnBack)
        ThemeManager.applyToButton(binding.btnChangePassword)
        ThemeManager.applyToTextInput(binding.tilCurrentPassword)
        ThemeManager.applyToTextInput(binding.tilNewPassword)
        ThemeManager.applyToTextInput(binding.tilConfirmNewPassword)
    }

    private fun attemptChangePassword() {
        val current = binding.etCurrentPassword.text?.toString() ?: ""
        val newPw   = binding.etNewPassword.text?.toString() ?: ""
        val confirm = binding.etConfirmNewPassword.text?.toString() ?: ""

        binding.tilCurrentPassword.error    = null
        binding.tilNewPassword.error        = null
        binding.tilConfirmNewPassword.error = null

        if (current.isEmpty()) {
            binding.tilCurrentPassword.error = getString(R.string.error_current_password_empty)
            return
        }
        if (newPw.length < 6) {
            binding.tilNewPassword.error = getString(R.string.error_password_too_short)
            return
        }
        if (newPw != confirm) {
            binding.tilConfirmNewPassword.error = getString(R.string.error_password_mismatch)
            return
        }

        binding.btnChangePassword.isEnabled = false
        lifecycleScope.launch {
            try {
                AuthRepository.changePassword(current, newPw)
                Toast.makeText(
                    this@ChangePasswordActivity,
                    getString(R.string.toast_password_changed),
                    Toast.LENGTH_SHORT
                ).show()
                finish()
            } catch (e: FirebaseAuthInvalidCredentialsException) {
                binding.tilCurrentPassword.error = getString(R.string.error_wrong_password)
            } catch (e: Exception) {
                Toast.makeText(
                    this@ChangePasswordActivity,
                    "Lỗi đổi mật khẩu: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                binding.btnChangePassword.isEnabled = true
            }
        }
    }
}
