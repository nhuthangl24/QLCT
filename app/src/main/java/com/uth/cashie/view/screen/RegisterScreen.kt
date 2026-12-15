package com.uth.cashie.view.screen

import android.util.Patterns
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.util.AppStrings
import com.uth.cashie.view.components.AvatarCircle
import com.uth.cashie.view.components.BackTopBar
import com.uth.cashie.view.theme.CashieColors
import com.uth.cashie.view.theme.gradientCardBrush

@Composable
fun RegisterScreen(
    avatarBase64: String?,
    usernameServerError: String?,
    isLoading: Boolean,
    onPickImage: () -> Unit,
    onBack: () -> Unit,
    onRegisterConfirm: (fullName: String, username: String, email: String, password: String) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary

    var fullName by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPw by remember { mutableStateOf(false) }
    var showConfirmPw by remember { mutableStateOf(false) }

    var fullNameErr by remember { mutableStateOf<String?>(null) }
    var usernameErr by remember { mutableStateOf<String?>(null) }
    var emailErr by remember { mutableStateOf<String?>(null) }
    var pwErr by remember { mutableStateOf<String?>(null) }
    var confirmErr by remember { mutableStateOf<String?>(null) }
    var showConfirmDialog by remember { mutableStateOf(false) }

    val effectiveUsernameErr = usernameErr ?: usernameServerError

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = themeColor,
        focusedLabelColor = themeColor,
        unfocusedBorderColor = Color(0xFFD1D5DB),
        focusedContainerColor = CashieColors.BgCard,
        unfocusedContainerColor = CashieColors.BgCard
    )

    fun validate(): Boolean {
        fullNameErr = null
        usernameErr = null
        emailErr = null
        pwErr = null
        confirmErr = null

        val fn = fullName.trim()
        val un = username.trim()
        val em = email.trim()

        if (fn.isEmpty()) {
            fullNameErr = "Vui lòng nhập họ và tên"
            return false
        }
        if (un.isEmpty()) {
            usernameErr = "Vui lòng nhập tên đăng nhập"
            return false
        }
        if (un.length < 4) {
            usernameErr = "Tên đăng nhập phải từ 4 ký tự"
            return false
        }
        if (!Regex("^[a-zA-Z0-9._-]+$").matches(un)) {
            usernameErr = "Tên đăng nhập chỉ gồm chữ, số, '.', '_', '-'"
            return false
        }
        if (em.isNotEmpty() && !Patterns.EMAIL_ADDRESS.matcher(em).matches()) {
            emailErr = "Email không hợp lệ"
            return false
        }
        if (password.length < 6) {
            pwErr = "Mật khẩu phải từ 6 ký tự"
            return false
        }
        if (password != confirmPassword) {
            confirmErr = "Mật khẩu xác nhận không khớp"
            return false
        }
        return true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
            .imePadding()
    ) {
        BackTopBar(title = strings.registerTitle, onBack = onBack, filledTheme = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(gradientCardBrush(themeColor)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = strings.appName,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.registerTagline,
                        fontSize = 13.sp,
                        color = Color(0xDDFFFFFF)
                    )
                }
            }

            Spacer(Modifier.height(22.dp))

            AvatarCircle(
                avatarBase64 = avatarBase64,
                size = 110.dp,
                defaultBg = themeColor
            )
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = onPickImage,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor)
            ) {
                Text(strings.btnChoosePhoto, color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it; fullNameErr = null },
                label = { Text(strings.hintFullName) },
                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                isError = fullNameErr != null,
                supportingText = fullNameErr?.let { { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = username,
                onValueChange = { username = it; usernameErr = null },
                label = { Text(strings.hintUsername) },
                leadingIcon = { Icon(Icons.Rounded.Person, contentDescription = null) },
                isError = effectiveUsernameErr != null,
                supportingText = effectiveUsernameErr?.let { { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it; emailErr = null },
                label = { Text("Email") },
                leadingIcon = { Icon(Icons.Rounded.Email, contentDescription = null) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                isError = emailErr != null,
                supportingText = emailErr?.let { { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = password,
                onValueChange = { password = it; pwErr = null },
                label = { Text(strings.hintPassword) },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showPw = !showPw }) {
                        Icon(if (showPw) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null)
                    }
                },
                visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = pwErr != null,
                supportingText = pwErr?.let { { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))

            OutlinedTextField(
                value = confirmPassword,
                onValueChange = { confirmPassword = it; confirmErr = null },
                label = { Text(strings.hintConfirmPassword) },
                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                trailingIcon = {
                    IconButton(onClick = { showConfirmPw = !showConfirmPw }) {
                        Icon(if (showConfirmPw) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null)
                    }
                },
                visualTransformation = if (showConfirmPw) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                isError = confirmErr != null,
                supportingText = confirmErr?.let { { Text(it) } },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = fieldColors,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(18.dp))

            Button(
                onClick = {
                    if (validate()) showConfirmDialog = true
                },
                enabled = !isLoading,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                } else {
                    Text(strings.btnRegister, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.Center) {
                Text(strings.registerAlreadyHaveAccount, color = CashieColors.TextMuted, fontSize = 14.sp)
                Text(
                    text = strings.registerLoginLink,
                    color = themeColor,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onBack)
                )
            }

            Spacer(Modifier.height(28.dp))
        }
    }

    if (showConfirmDialog) {
        val emDisplay = email.trim().ifEmpty { "(không nhập)" }
        val avDisplay = if (avatarBase64 != null) "Đã chọn ảnh" else "(không chọn)"
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            containerColor = CashieColors.BgCard,
            title = { Text("Xác nhận thông tin đăng ký", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Họ tên: ${fullName.trim()}\n\n" +
                        "Tên đăng nhập: ${username.trim()}\n\n" +
                        "Email: $emDisplay\n\n" +
                        "Ảnh đại diện: $avDisplay\n\n" +
                        "Bạn có chắc muốn tạo tài khoản?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirmDialog = false
                    onRegisterConfirm(fullName.trim(), username.trim(), email.trim(), password)
                }) {
                    Text("Xác nhận", color = themeColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text(strings.btnCancel, color = CashieColors.TextMuted)
                }
            }
        )
    }
}
