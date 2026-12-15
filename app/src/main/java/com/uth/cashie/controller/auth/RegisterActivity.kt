package com.uth.cashie.controller.auth

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.databinding.ActivityRegisterBinding
import com.uth.cashie.model.repository.AuthRepository
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.util.AvatarUtils
import com.uth.cashie.util.ThemeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class RegisterActivity : BaseActivity() {

    private var avatarBase64: String? = null
    private lateinit var binding: ActivityRegisterBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyTheme()

        binding.btnBack.setOnClickListener { finish() }
        binding.btnRegister.setOnClickListener { validateAndShowConfirm() }
        binding.tvLoginLink.setOnClickListener { finish() }
        binding.btnChooseImage.setOnClickListener { pickImage.launch("image/*") }
    }

    private val pickImage = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            handleImagePicked(uri)
        }
    }

    private fun handleImagePicked(uri: Uri) {
        lifecycleScope.launch {
            val encoded = withContext(Dispatchers.IO) {
                AvatarUtils.uriToBase64(contentResolver, uri)
            }
            encoded?.let { b64 ->
                avatarBase64 = b64
                val bmp = AvatarUtils.base64ToBitmap(b64)
                if (bmp != null) {
                    binding.imgAvatar.setImageBitmap(bmp)
                    binding.imgAvatar.imageTintList = null
                    binding.imgAvatar.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                    binding.imgAvatar.setPadding(0, 0, 0, 0)
                }
            }
        }
    }

    private fun applyTheme() {
        val colorInt = ThemeManager.getThemeColorInt()
        val colorList = android.content.res.ColorStateList.valueOf(colorInt)

        ThemeManager.applyThemeToWindow(
            this,
            binding.appBarLayout,
            binding.tvToolbarTitle,
            binding.btnBack
        )

        binding.imgAvatar.backgroundTintList = colorList
        binding.imgAvatar.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
        binding.imgAvatar.scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
        binding.imgAvatar.setPadding(24, 24, 24, 24)
        binding.imgAvatar.clipToOutline = true

        ThemeManager.applyToGradientCard(binding.registerHeaderCard)

        binding.btnChooseImage.backgroundTintList = colorList
        binding.btnChooseImage.setTextColor(android.content.res.ColorStateList.valueOf(ThemeManager.getOnThemeColor()))

        ThemeManager.applyToButton(binding.btnRegister)
        binding.tvLoginLink.setTextColor(colorInt)
        listOf(
            binding.edtFullName,
            binding.edtUsername,
            binding.tilEmail,
            binding.edtPassword,
            binding.edtConfirmPassword
        ).forEach { ThemeManager.applyToTextInput(it) }
    }

    private fun validateAndShowConfirm() {
        val fullName = binding.edtFullName.editText?.text.toString().trim()
        val username = binding.edtUsername.editText?.text.toString().trim()
        val password = binding.edtPassword.editText?.text.toString()
        val confirm  = binding.edtConfirmPassword.editText?.text.toString()
        val email    = binding.edtEmail.text.toString().trim()

        binding.edtFullName.error         = null
        binding.edtUsername.error         = null
        binding.tilEmail.error            = null
        binding.edtPassword.error         = null
        binding.edtConfirmPassword.error  = null

        var hasError = false

        if (fullName.isEmpty()) {
            binding.edtFullName.error = "Vui lòng nhập họ và tên"
            hasError = true
        }

        if (username.isEmpty()) {
            binding.edtUsername.error = "Vui lòng nhập tên đăng nhập"
            hasError = true
        } else if (username.length < 4) {
            binding.edtUsername.error = "Tên đăng nhập phải từ 4 ký tự"
            hasError = true
        } else if (!username.matches(Regex("^[a-zA-Z0-9._-]+$"))) {
            binding.edtUsername.error = "Tên đăng nhập chỉ gồm chữ, số, '.', '_', '-'"
            hasError = true
        }

        if (email.isNotEmpty() && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.tilEmail.error = "Email không hợp lệ"
            hasError = true
        }

        if (password.length < 6) {
            binding.edtPassword.error = "Mật khẩu phải từ 6 ký tự"
            hasError = true
        }

        if (password != confirm) {
            binding.edtConfirmPassword.error = "Mật khẩu xác nhận không khớp"
            hasError = true
        }

        if (hasError) return

        showConfirmDialog(fullName, username, email, password)
    }

    private fun showConfirmDialog(
        fullName: String,
        username: String,
        email: String,
        password: String
    ) {
        val emailDisplay = if (email.isEmpty()) "(không nhập)" else email
        val avatarDisplay = if (avatarBase64 != null) "Đã chọn ảnh" else "(không chọn)"

        AlertDialog.Builder(this)
            .setTitle("Xác nhận thông tin đăng ký")
            .setMessage(
                "Họ tên: $fullName\n\n" +
                "Tên đăng nhập: $username\n\n" +
                "Email: $emailDisplay\n\n" +
                "Ảnh đại diện: $avatarDisplay\n\n" +
                "Bạn có chắc muốn tạo tài khoản?"
            )
            .setPositiveButton("Xác nhận") { _, _ ->
                registerUser(fullName, username, email, password)
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun registerUser(
        fullName: String,
        username: String,
        email: String,
        password: String
    ) {
        binding.btnRegister.isEnabled = false
        lifecycleScope.launch {
            try {
                AuthRepository.register(
                    username     = username,
                    password     = password,
                    fullName     = fullName,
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

                startActivity(
                    Intent(this@RegisterActivity, SetupActivity::class.java).apply {
                        putExtra("fullName", fullName)
                    }
                )
                finish()
            } catch (e: FirebaseAuthUserCollisionException) {
                binding.edtUsername.error = "Tên đăng nhập đã tồn tại"
            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Lỗi đăng ký: ${e.localizedMessage}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                binding.btnRegister.isEnabled = true
            }
        }
    }
}
