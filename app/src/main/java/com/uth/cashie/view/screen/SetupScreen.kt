package com.uth.cashie.view.screen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.FormatUtils
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.theme.CashieColors
import com.uth.cashie.view.theme.gradientCardBrush

@Composable
fun SetupScreen(
    fullName: String,
    isLoading: Boolean,
    onConfirmSetup: (currency: String, language: String, balance: Double) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    val containerColor = ThemeManager.getSolidContainerColor(themeColor)

    var selectedCurrency by remember { mutableStateOf("VND") }
    var selectedLanguage by remember { mutableStateOf("vi") }
    var balanceInput by remember { mutableStateOf("") }
    var showConfirm by remember { mutableStateOf(false) }

    val welcomeTitle = if (fullName.isNotBlank()) "Chào mừng, $fullName!" else strings.setupWelcome

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
            .imePadding()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradientCardBrush(themeColor))
                .statusBarsPadding()
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Rounded.AccountBalanceWallet,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(52.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = welcomeTitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.setupDescription,
                    fontSize = 13.sp,
                    color = Color(0xDDFFFFFF),
                    textAlign = TextAlign.Center
                )
            }
        }

        Spacer(Modifier.height(20.dp))

        // Card 1: Currency & Language
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = CashieColors.BgCard,
            border = BorderStroke(1.dp, CashieColors.CardStroke)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = strings.setupCurrencySection,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CashieColors.TextPrimary
                )
                Spacer(Modifier.height(12.dp))

                CurrencyOptionRow(
                    label = strings.setupCurrencyVnd,
                    symbol = "đ",
                    selected = selectedCurrency == "VND",
                    themeColor = themeColor,
                    selectedBg = containerColor,
                    onClick = { selectedCurrency = "VND" }
                )
                Spacer(Modifier.height(10.dp))
                CurrencyOptionRow(
                    label = strings.setupCurrencyUsd,
                    symbol = "$",
                    selected = selectedCurrency == "USD",
                    themeColor = themeColor,
                    selectedBg = containerColor,
                    onClick = { selectedCurrency = "USD" }
                )

                Spacer(Modifier.height(18.dp))
                Text(
                    text = strings.setupLanguageSection,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CashieColors.TextPrimary
                )
                Spacer(Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedLanguage = "vi" }
                ) {
                    RadioButton(
                        selected = selectedLanguage == "vi",
                        onClick = { selectedLanguage = "vi" },
                        colors = RadioButtonDefaults.colors(selectedColor = themeColor)
                    )
                    Text(strings.langVi, fontSize = 15.sp, color = CashieColors.TextPrimary)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { selectedLanguage = "en" }
                ) {
                    RadioButton(
                        selected = selectedLanguage == "en",
                        onClick = { selectedLanguage = "en" },
                        colors = RadioButtonDefaults.colors(selectedColor = themeColor)
                    )
                    Text(strings.langEn, fontSize = 15.sp, color = CashieColors.TextPrimary)
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // Card 2: Initial Balance
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp),
            color = CashieColors.BgCard,
            border = BorderStroke(1.dp, CashieColors.CardStroke)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = strings.setupBalanceSection,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CashieColors.TextPrimary
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = balanceInput,
                    onValueChange = { input -> balanceInput = input.filter { it.isDigit() || it == '.' } },
                    label = { Text(strings.setupBalanceHint) },
                    suffix = {
                        Text(
                            text = if (selectedCurrency == "USD") "$" else "đ",
                            color = themeColor,
                            fontWeight = FontWeight.Bold
                        )
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = strings.setupBalanceNote,
                    fontSize = 12.sp,
                    color = CashieColors.TextMuted
                )
            }
        }

        Spacer(Modifier.height(22.dp))

        Button(
            onClick = { showConfirm = true },
            enabled = !isLoading,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .height(52.dp)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
            } else {
                Text(strings.btnStartUsing, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }

        Spacer(Modifier.height(28.dp))
    }

    if (showConfirm) {
        val balanceVal = balanceInput.replace(",", "").toDoubleOrNull() ?: 0.0
        val langDisplay = if (selectedLanguage == "en") "English" else "Tiếng Việt"
        val balDisplay = FormatUtils.formatVND(balanceVal.toLong(), selectedCurrency)

        AlertDialog(
            onDismissRequest = { showConfirm = false },
            containerColor = CashieColors.BgCard,
            title = { Text("Xác nhận thiết lập", fontWeight = FontWeight.Bold) },
            text = {
                Text(
                    "Tiền tệ: $selectedCurrency\n\n" +
                        "Ngôn ngữ: $langDisplay\n\n" +
                        "Số dư ban đầu: $balDisplay\n\n" +
                        "Bạn có muốn bắt đầu sử dụng Cashie?"
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    onConfirmSetup(selectedCurrency, selectedLanguage, balanceVal)
                }) {
                    Text("Bắt đầu", color = themeColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) {
                    Text("Chỉnh sửa lại", color = CashieColors.TextMuted)
                }
            }
        )
    }
}

@Composable
private fun CurrencyOptionRow(
    label: String,
    symbol: String,
    selected: Boolean,
    themeColor: Color,
    selectedBg: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) selectedBg else CashieColors.BgCard,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) themeColor else CashieColors.Divider)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = selected,
                    onClick = onClick,
                    colors = RadioButtonDefaults.colors(selectedColor = themeColor)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = label,
                    fontSize = 15.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    color = CashieColors.TextPrimary
                )
            }
            Text(
                text = symbol,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) themeColor else CashieColors.TextMuted
            )
        }
    }
}
