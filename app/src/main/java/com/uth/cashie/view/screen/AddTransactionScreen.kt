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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.model.EmojiCategory
import com.uth.cashie.model.Wallet
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.FormatUtils
import com.uth.cashie.view.components.BackTopBar
import com.uth.cashie.view.theme.CashieColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class WalletPickerItem(
    val wallet: Wallet,
    val balance: Long
)

data class AddTxUiState(
    val isEditMode: Boolean = false,
    val isIncome: Boolean = false,
    val amountText: String = "",
    val noteText: String = "",
    val selectedDateMillis: Long = System.currentTimeMillis(),
    val categories: List<EmojiCategory> = emptyList(),
    val selectedCategory: EmojiCategory? = null,
    val selectedWalletId: String? = null,
    val selectedWalletName: String = "",
    val walletOptions: List<WalletPickerItem> = emptyList(),
    val currency: String = "VND",
    val isSaving: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    state: AddTxUiState,
    onBack: () -> Unit,
    onSwitchType: (Boolean) -> Unit,
    onAmountChange: (String) -> Unit,
    onSelectCategory: (EmojiCategory) -> Unit,
    onSelectDateMillis: (Long) -> Unit,
    onOpenWalletPicker: () -> Unit,
    onSelectWallet: (Wallet) -> Unit,
    onNoteChange: (String) -> Unit,
    onSave: () -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    var showDatePicker by remember { mutableStateOf(false) }
    var showWalletDialog by remember { mutableStateOf(false) }

    val formattedDate = remember(state.selectedDateMillis, strings.isEn) {
        val pattern = if (strings.isEn) "MMM dd, yyyy" else "dd 'tháng' MM, yyyy"
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(state.selectedDateMillis))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
            .imePadding()
    ) {
        BackTopBar(
            title = if (state.isEditMode) strings.editTransactionTitle else strings.addTransactionTitle,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Card 1: Type Toggle + Hero Amount
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = CashieColors.BgSubtle,
                        modifier = Modifier.fillMaxWidth().height(46.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                            ToggleSegment(
                                text = strings.typeExpensePill,
                                selected = !state.isIncome,
                                activeColor = themeColor,
                                modifier = Modifier.weight(1f),
                                onClick = { if (state.isIncome) onSwitchType(false) }
                            )
                            ToggleSegment(
                                text = strings.typeIncomePill,
                                selected = state.isIncome,
                                activeColor = themeColor,
                                modifier = Modifier.weight(1f),
                                onClick = { if (!state.isIncome) onSwitchType(true) }
                            )
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = strings.amountLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = CashieColors.TextMuted
                    )
                    Spacer(Modifier.height(6.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (state.currency == "USD") "$" else "đ",
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = CashieColors.TextMuted
                        )
                        Spacer(Modifier.width(10.dp))
                        BasicTextField(
                            value = state.amountText,
                            onValueChange = { raw -> onAmountChange(raw.filter { it.isDigit() }) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            textStyle = TextStyle(
                                fontSize = 32.sp,
                                fontWeight = FontWeight.Bold,
                                color = CashieColors.TextPrimary
                            ),
                            cursorBrush = SolidColor(themeColor),
                            decorationBox = { inner ->
                                if (state.amountText.isEmpty()) {
                                    Text(
                                        text = "0",
                                        fontSize = 32.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CashieColors.TextHint
                                    )
                                }
                                inner()
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            // Card 2: Category 5-column Grid
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = strings.categoryLabel,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = CashieColors.TextMuted
                    )
                    Spacer(Modifier.height(12.dp))

                    val rows = state.categories.chunked(5)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        rows.forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                rowItems.forEach { cat ->
                                    val isSel = state.selectedCategory?.name == cat.name
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onSelectCategory(cat) }
                                            .padding(vertical = 4.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(if (isSel) themeColor else Color(0x1E000000)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(cat.emoji, fontSize = 20.sp)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = cat.name,
                                            fontSize = 10.sp,
                                            fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSel) themeColor else CashieColors.TextMuted,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                                repeat(5 - rowItems.size) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Card 3: Unified Details (Date, Wallet, Note)
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    DetailPickerRow(
                        emoji = "📅",
                        label = strings.dateLabel,
                        value = formattedDate,
                        onClick = { showDatePicker = true }
                    )
                    HorizontalDivider(color = CashieColors.CardStroke, modifier = Modifier.padding(start = 64.dp))
                    DetailPickerRow(
                        emoji = "💳",
                        label = strings.walletLabel,
                        value = state.selectedWalletName.ifBlank { strings.walletCash },
                        onClick = {
                            onOpenWalletPicker()
                            showWalletDialog = true
                        }
                    )
                    HorizontalDivider(color = CashieColors.CardStroke, modifier = Modifier.padding(start = 64.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(CashieColors.BgSubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📝", fontSize = 16.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.noteLabel, fontSize = 11.sp, color = CashieColors.TextMuted)
                            Spacer(Modifier.height(4.dp))
                            BasicTextField(
                                value = state.noteText,
                                onValueChange = onNoteChange,
                                maxLines = 3,
                                textStyle = TextStyle(fontSize = 15.sp, color = CashieColors.TextPrimary),
                                cursorBrush = SolidColor(themeColor),
                                decorationBox = { inner ->
                                    if (state.noteText.isEmpty()) {
                                        Text(strings.noteHint, fontSize = 14.sp, color = CashieColors.TextHint)
                                    }
                                    inner()
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }

            Button(
                onClick = onSave,
                enabled = !state.isSaving,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(22.dp))
                } else {
                    Text(strings.saveTransactionBtn, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = state.selectedDateMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { onSelectDateMillis(it) }
                    showDatePicker = false
                }) {
                    Text(strings.ok, color = themeColor, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(strings.btnCancel, color = CashieColors.TextMuted)
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showWalletDialog) {
        AlertDialog(
            onDismissRequest = { showWalletDialog = false },
            containerColor = CashieColors.BgCard,
            title = { Text(strings.pickWalletTitle, fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(state.walletOptions) { item ->
                        val isSel = item.wallet.id == state.selectedWalletId
                        val isLow = item.balance < 200_000L
                        val typeLabel = when (item.wallet.type) {
                            "cash" -> strings.walletCash
                            "bank" -> strings.walletBank
                            else -> strings.walletOther
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSel) themeColor.copy(alpha = 0.08f) else CashieColors.BgCard,
                            border = BorderStroke(1.5.dp, if (isSel) themeColor else CashieColors.Divider),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable {
                                    onSelectWallet(item.wallet)
                                    showWalletDialog = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(themeColor.copy(alpha = 0.12f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(item.wallet.iconEmoji.ifEmpty { "💵" }, fontSize = 20.sp)
                                }
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.wallet.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(typeLabel, fontSize = 12.sp, color = CashieColors.TextMuted)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = FormatUtils.formatVND(item.balance, state.currency),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = if (isLow || item.balance < 0) CashieColors.ExpenseRed else themeColor
                                    )
                                    if (isLow) {
                                        Text(
                                            text = strings.lowBalanceWarning,
                                            fontSize = 10.sp,
                                            color = CashieColors.ExpenseRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showWalletDialog = false }) {
                    Text(strings.btnCancel, color = themeColor)
                }
            }
        )
    }
}

@Composable
private fun ToggleSegment(
    text: String,
    selected: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) activeColor else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = if (selected) Color.White else CashieColors.TextMuted,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun DetailPickerRow(
    emoji: String,
    label: String,
    value: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(CashieColors.BgSubtle),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 16.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, fontSize = 11.sp, color = CashieColors.TextMuted)
            Spacer(Modifier.height(2.dp))
            Text(value, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = CashieColors.TextPrimary)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = CashieColors.TextHint)
    }
}
