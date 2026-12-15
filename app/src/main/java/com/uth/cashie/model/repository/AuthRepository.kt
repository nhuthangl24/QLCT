package com.uth.cashie.model.repository

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.uth.cashie.model.UserProfile
import com.uth.cashie.util.ThemeManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Repository xác thực người dùng bằng Firebase Authentication.
 *
 * Hỗ trợ đăng nhập bằng Username (tự ánh xạ sang `username@cashie.app`)
 * hoặc Email trực tiếp nếu chuỗi nhập có chứa `@`.
 */
object AuthRepository {

    private const val AUTH_DOMAIN = "cashie.app"

    private val auth: FirebaseAuth
        get() = FirebaseAuth.getInstance()

    fun toAuthEmail(usernameOrEmail: String): String {
        val trimmed = usernameOrEmail.trim().lowercase()
        return if (trimmed.contains("@")) trimmed else "$trimmed@$AUTH_DOMAIN"
    }

    suspend fun login(usernameOrEmail: String, password: String): UserProfile =
        withContext(Dispatchers.IO) {
            val email = toAuthEmail(usernameOrEmail)
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid ?: throw IllegalStateException("Không lấy được UID người dùng")

            // Tải hồ sơ từ Firestore (nếu chưa có doc hoặc subcollection trống thì tự khởi tạo đầy đủ)
            val existing = UserRepository.getProfile(uid)
            val profile = existing ?: UserProfile(
                uid = uid,
                username = usernameOrEmail.trim().substringBefore("@"),
                fullName = usernameOrEmail.trim().substringBefore("@"),
                email = if (usernameOrEmail.contains("@")) usernameOrEmail.trim() else "",
                initialBalance = 5_000_000.0
            ).also { p ->
                UserRepository.saveProfile(p)
            }
            FirebaseInitializer.ensureDatabaseSeeded(uid)
            profile
        }

    suspend fun register(
        username: String,
        password: String,
        fullName: String,
        contactEmail: String,
        avatarBase64: String?
    ): UserProfile = withContext(Dispatchers.IO) {
        val authEmail = toAuthEmail(username)
        val result = auth.createUserWithEmailAndPassword(authEmail, password).await()
        val uid = result.user?.uid ?: throw IllegalStateException("Không tạo được tài khoản Firebase")

        val profile = UserProfile(
            uid            = uid,
            username       = username.trim(),
            fullName       = fullName.trim(),
            email          = contactEmail.trim(),
            avatarBase64   = avatarBase64,
            currency       = "VND",
            initialBalance = 0.0,
            themeColor     = ThemeManager.DEFAULT_COLOR,
            language       = ThemeManager.DEFAULT_LANGUAGE,
            notificationOn = true,
            createdAt      = System.currentTimeMillis()
        )

        UserRepository.saveProfile(profile)
        FirebaseInitializer.setup(uid)
        profile
    }

    suspend fun changePassword(currentPassword: String, newPassword: String) =
        withContext(Dispatchers.IO) {
            val user = auth.currentUser ?: throw IllegalStateException("Chưa đăng nhập")
            val email = user.email ?: throw IllegalStateException("Tài khoản không có email xác thực")
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            user.reauthenticate(credential).await()
            user.updatePassword(newPassword).await()
        }

    fun logout() {
        SessionManager.logout()
    }
}
