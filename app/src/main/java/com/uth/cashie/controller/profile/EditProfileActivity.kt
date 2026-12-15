package com.uth.cashie.controller.profile

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.lifecycle.lifecycleScope
import com.uth.cashie.R
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.databinding.ActivityEditProfileBinding
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.model.repository.UserRepository
import com.uth.cashie.util.AvatarUtils
import com.uth.cashie.util.ThemeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class EditProfileActivity : BaseActivity() {

    private lateinit var binding: ActivityEditProfileBinding
    private var selectedCurrency = "VND"
    private var newAvatarBase64: String? = null

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let { uri -> handleImagePicked(uri) }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        applyTheme()
        binding.btnBack.setOnClickListener { finish() }
        binding.btnChangePhoto.setOnClickListener { openGallery() }
        binding.btnSave.setOnClickListener { saveProfile() }

        loadUserData()
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
    }

    private fun applyTheme() {
        val colorInt = ThemeManager.getThemeColorInt()
        val colorList = android.content.res.ColorStateList.valueOf(colorInt)

        val avatarBg = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.OVAL
            setColor(colorInt)
        }
        binding.ivEditAvatar.background = avatarBg

        if (binding.ivEditAvatar.imageTintList != null) {
            binding.ivEditAvatar.imageTintList = android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
            binding.ivEditAvatar.scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
            binding.ivEditAvatar.setPadding(20, 20, 20, 20)
        }

        ThemeManager.applyThemeToWindow(this, binding.appBarLayout,
            binding.tvToolbarTitle, binding.btnBack)
        ThemeManager.applyToButton(binding.btnChangePhoto)
        ThemeManager.applyToButton(binding.btnSave)

        ThemeManager.applyToTextInput(binding.tilFullName)
        ThemeManager.applyToTextInput(binding.tilEmail)

        binding.radioEditVnd.buttonTintList = colorList
        binding.radioEditUsd.buttonTintList = colorList
    }

    private fun loadUserData() {
        lifecycleScope.launch {
            val user = runCatching { UserRepository.getProfile() }.getOrNull() ?: return@launch

            binding.etFullName.setText(user.fullName)
            binding.etUsername.setText(user.username)
            binding.etEmail.setText(user.email)

            selectedCurrency = user.currency
            updateCurrencyUi()

            val bmp = AvatarUtils.base64ToBitmap(user.avatarBase64)
            if (bmp != null) {
                binding.ivEditAvatar.setImageBitmap(bmp)
                binding.ivEditAvatar.imageTintList = null
                binding.ivEditAvatar.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                binding.ivEditAvatar.setPadding(0, 0, 0, 0)
            } else {
                binding.ivEditAvatar.imageTintList =
                    android.content.res.ColorStateList.valueOf(android.graphics.Color.WHITE)
                binding.ivEditAvatar.scaleType = android.widget.ImageView.ScaleType.CENTER_INSIDE
                binding.ivEditAvatar.setPadding(20, 20, 20, 20)
            }
        }

        binding.cardEditVnd.setOnClickListener { selectedCurrency = "VND"; updateCurrencyUi() }
        binding.radioEditVnd.setOnClickListener { selectedCurrency = "VND"; updateCurrencyUi() }
        binding.cardEditUsd.setOnClickListener  { selectedCurrency = "USD"; updateCurrencyUi() }
        binding.radioEditUsd.setOnClickListener { selectedCurrency = "USD"; updateCurrencyUi() }
    }

    private fun updateCurrencyUi() {
        val themeColor = ThemeManager.getThemeColorInt()
        val dp = resources.displayMetrics.density
        val corner = 12f * dp

        fun selectedBg() = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(ThemeManager.getSolidContainerColor())
            setStroke((2 * dp).toInt(), themeColor)
            cornerRadius = corner
        }
        fun defaultBg() = android.graphics.drawable.GradientDrawable().apply {
            shape = android.graphics.drawable.GradientDrawable.RECTANGLE
            setColor(android.graphics.Color.WHITE)
            setStroke((1 * dp).toInt(), android.graphics.Color.parseColor("#E0E0E0"))
            cornerRadius = corner
        }

        if (selectedCurrency == "VND") {
            binding.cardEditVnd.background = selectedBg()
            binding.cardEditUsd.background = defaultBg()
            binding.radioEditVnd.isChecked = true
            binding.radioEditUsd.isChecked = false
        } else {
            binding.cardEditVnd.background = defaultBg()
            binding.cardEditUsd.background = selectedBg()
            binding.radioEditVnd.isChecked = false
            binding.radioEditUsd.isChecked = true
        }
    }

    private fun openGallery() {
        val intent = Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)
        intent.type = "image/*"
        galleryLauncher.launch(intent)
    }

    private fun handleImagePicked(uri: Uri) {
        lifecycleScope.launch {
            val encoded = withContext(Dispatchers.IO) {
                AvatarUtils.uriToBase64(contentResolver, uri)
            }
            encoded?.let { b64 ->
                newAvatarBase64 = b64
                val bmp = AvatarUtils.base64ToBitmap(b64)
                if (bmp != null) {
                    binding.ivEditAvatar.setImageBitmap(bmp)
                    binding.ivEditAvatar.imageTintList = null
                    binding.ivEditAvatar.scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                    binding.ivEditAvatar.setPadding(0, 0, 0, 0)
                }
            }
        }
    }

    private fun saveProfile() {
        val fullName = binding.etFullName.text?.toString()?.trim() ?: ""
        val email = binding.tilEmail.editText!!.text.toString().trim()

        if (fullName.isEmpty()) {
            binding.tilFullName.error = getString(R.string.error_full_name_empty)
            return
        }
        binding.tilFullName.error = null

        binding.btnSave.isEnabled = false
        lifecycleScope.launch {
            try {
                UserRepository.updateProfileInfo(
                    fullName        = fullName,
                    email           = email,
                    currency        = selectedCurrency,
                    newAvatarBase64 = newAvatarBase64
                )
                SessionManager.setCurrency(selectedCurrency)
                Toast.makeText(this@EditProfileActivity, getString(R.string.toast_saved), Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                Toast.makeText(this@EditProfileActivity, "Lỗi lưu hồ sơ: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                binding.btnSave.isEnabled = true
            }
        }
    }
}
