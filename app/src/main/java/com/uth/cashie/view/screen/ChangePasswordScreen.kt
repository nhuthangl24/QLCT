package com.uth.cashie.view.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.util.AppStrings
import com.uth.cashie.view.components.BackTopBar
import com.uth.cashie.view.theme.CashieColors

@Composable
fun ChangePasswordScreen(
    currentPwServerError: String?,
    isSaving: Boolean,
    onBack: () -> Unit,
    onClearServerError: () -> Unit,
    onSubmit: (current: String, newPw: String) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary

    var currentPw by remember { mutableStateOf("") }
    var newPw by remember { mutableStateOf("") }
    var confirmPw by remember { mutableStateOf("") }
    var showCur by remember { mutableStateOf(false) }
    var showNew by remember { mutableStateOf(false) }
    var showConf by remember { mutableStateOf(false) }

    var curErr by remember { mutableStateOf<String?>(null) }
    var newErr by remember { mutableStateOf<String?>(null) }
    var confErr by remember { mutableStateOf<String?>(null) }

    val effectiveCurErr = curErr ?: currentPwServerError

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
            .imePadding()
    ) {
        BackTopBar(title = strings.changePasswordTitle, onBack = onBack, filledTheme = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding()
        ) {
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    PasswordField(
                        value = currentPw,
                        onValueChange = { currentPw = it; curErr = null; onClearServerError() },
                        label = strings.hintCurrentPassword,
                        visible = showCur,
                        onToggleVisible = { showCur = !showCur },
                        error = effectiveCurErr,
                        themeColor = themeColor
                    )
                    Spacer(Modifier.height(10.dp))
                    PasswordField(
                        value = newPw,
                        onValueChange = { newPw = it; newErr = null },
                        label = strings.hintNewPassword,
                        visible = showNew,
                        onToggleVisible = { showNew = !showNew },
                        error = newErr,
                        themeColor = themeColor
                    )
                    Spacer(Modifier.height(10.dp))
                    PasswordField(
                        value = confirmPw,
                        onValueChange = { confirmPw = it; confErr = null },
                        label = strings.hintConfirmNewPassword,
                        visible = showConf,
                        onToggleVisible = { showConf = !showConf },
                        error = confErr,
                        themeColor = themeColor
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            Button(
                onClick = {
                    curErr = null; newErr = null; confErr = null
                    when {
                        currentPw.isEmpty() -> curErr = strings.errCurrentPwEmpty
                        newPw.length < 6 -> newErr = strings.errPwTooShort
                        newPw != confirmPw -> confErr = strings.errPwMismatch
                        else -> onSubmit(currentPw, newPw)
                    }
                },
                enabled = !isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (isSaving) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                } else {
                    Text(strings.btnChangePassword, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun PasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    visible: Boolean,
    onToggleVisible: () -> Unit,
    error: String?,
    themeColor: Color
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        leadingIcon = { Icon(Icons.Rounded.Lock, null) },
        trailingIcon = {
            IconButton(onClick = onToggleVisible) {
                Icon(if (visible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility, null)
            }
        },
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
        isError = error != null,
        supportingText = error?.let { { Text(it) } },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = themeColor,
            focusedLabelColor = themeColor
        ),
        modifier = Modifier.fillMaxWidth()
    )
}
