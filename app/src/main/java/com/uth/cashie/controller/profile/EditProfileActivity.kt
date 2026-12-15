package com.uth.cashie.controller.profile

import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.model.repository.UserRepository
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.AvatarUtils
import com.uth.cashie.view.screen.EditProfileScreen
import com.uth.cashie.view.screen.EditProfileUiState
import com.uth.cashie.view.theme.CashieTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Controller chỉnh sửa hồ sơ cá nhân.
 */
class EditProfileActivity : BaseActivity() {

    private var uiState by mutableStateOf(EditProfileUiState())
    private var newAvatarBase64: String? = null

    private val pickImage = registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            lifecycleScope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    AvatarUtils.uriToBase64(contentResolver, uri)
                }
                if (encoded != null) {
                    newAvatarBase64 = encoded
                    uiState = uiState.copy(avatarBase64 = encoded)
                }
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            CashieTheme {
                EditProfileScreen(
                    state = uiState,
                    onBack = { finish() },
                    onChangePhoto = { pickImage.launch("image/*") },
                    onFullNameChange = { uiState = uiState.copy(fullName = it, fullNameError = null) },
                    onEmailChange = { uiState = uiState.copy(email = it) },
                    onCurrencyChange = { uiState = uiState.copy(currency = it) },
                    onSave = { saveProfile() }
                )
            }
        }

        lifecycleScope.launch {
            val profile = runCatching { UserRepository.getProfile() }.getOrNull()
            if (profile != null) {
                uiState = EditProfileUiState(
                    fullName = profile.fullName,
                    username = profile.username,
                    email = profile.email,
                    currency = profile.currency,
                    avatarBase64 = profile.avatarBase64
                )
            }
        }
    }

    private fun saveProfile() {
        val strings = AppStrings.currentNonComposable()
        val name = uiState.fullName.trim()
        if (name.isEmpty()) {
            uiState = uiState.copy(fullNameError = strings.errFullNameEmpty)
            return
        }
        uiState = uiState.copy(isSaving = true)
        lifecycleScope.launch {
            try {
                UserRepository.updateProfileInfo(
                    fullName = name,
                    email = uiState.email.trim(),
                    currency = uiState.currency,
                    newAvatarBase64 = newAvatarBase64
                )
                SessionManager.setCurrency(uiState.currency)
                Toast.makeText(this@EditProfileActivity, strings.toastSaved, Toast.LENGTH_SHORT).show()
                finish()
            } catch (e: Exception) {
                uiState = uiState.copy(isSaving = false)
                Toast.makeText(this@EditProfileActivity, "Lỗi lưu hồ sơ: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }
}
