package com.uth.cashie.view.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.components.AvatarCircle
import com.uth.cashie.view.components.BackTopBar
import com.uth.cashie.view.theme.CashieColors

data class EditProfileUiState(
    val fullName: String = "",
    val username: String = "",
    val email: String = "",
    val currency: String = "VND",
    val avatarBase64: String? = null,
    val fullNameError: String? = null,
    val isSaving: Boolean = false
)

@Composable
fun EditProfileScreen(
    state: EditProfileUiState,
    onBack: () -> Unit,
    onChangePhoto: () -> Unit,
    onFullNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onCurrencyChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    val containerColor = ThemeManager.getSolidContainerColor(themeColor)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
            .imePadding()
    ) {
        BackTopBar(title = strings.editProfileTitle, onBack = onBack, filledTheme = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(6.dp))
            AvatarCircle(
                avatarBase64 = state.avatarBase64,
                size = 92.dp,
                defaultBg = themeColor
            )
            Button(
                onClick = onChangePhoto,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor)
            ) {
                Text(strings.editProfileChangePhoto, color = Color.White, fontWeight = FontWeight.SemiBold)
            }

            // Form Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    OutlinedTextField(
                        value = state.fullName,
                        onValueChange = onFullNameChange,
                        label = { Text(strings.hintFullName) },
                        leadingIcon = { Icon(Icons.Rounded.Person, null) },
                        isError = state.fullNameError != null,
                        supportingText = state.fullNameError?.let { { Text(it) } },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeColor,
                            focusedLabelColor = themeColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = state.username,
                        onValueChange = {},
                        enabled = false,
                        label = { Text(strings.hintUsername) },
                        leadingIcon = { Icon(Icons.Rounded.Person, null) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = strings.editUsernameReadonly,
                        fontSize = 11.sp,
                        color = CashieColors.TextMuted,
                        modifier = Modifier.padding(start = 4.dp, top = 4.dp, bottom = 10.dp)
                    )
                    OutlinedTextField(
                        value = state.email,
                        onValueChange = onEmailChange,
                        label = { Text("Email") },
                        leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = themeColor,
                            focusedLabelColor = themeColor
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Currency Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(strings.editSectionCurrency, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(10.dp))
                    listOf("VND" to strings.setupCurrencyVnd, "USD" to strings.setupCurrencyUsd).forEach { (code, label) ->
                        val isSel = state.currency == code
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSel) containerColor else CashieColors.BgCard,
                            border = BorderStroke(if (isSel) 2.dp else 1.dp, if (isSel) themeColor else CashieColors.Divider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onCurrencyChange(code) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = isSel,
                                    onClick = { onCurrencyChange(code) },
                                    colors = RadioButtonDefaults.colors(selectedColor = themeColor)
                                )
                                Text(label, fontSize = 15.sp, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onSave,
                enabled = !state.isSaving,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                } else {
                    Text(strings.btnSaveChanges, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
        }
    }
}
