package com.uth.cashie.view.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.model.Transaction
import com.uth.cashie.model.TransactionGroup
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.FormatUtils
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.components.BubbleBottomNav
import com.uth.cashie.view.components.CleanTopHeader
import com.uth.cashie.view.components.MonthPickerDialog
import com.uth.cashie.view.components.MonthSelectorPill
import com.uth.cashie.view.components.NavTab
import com.uth.cashie.view.components.transactionGroupsItems
import com.uth.cashie.view.theme.CashieColors
import com.uth.cashie.view.theme.gradientCardBrush

enum class TxFilter { ALL, INCOME, EXPENSE }

data class MainUiState(
    val month: Int,
    val year: Int,
    val currency: String = "VND",
    val balance: Long = 0L,
    val totalIncome: Long = 0L,
    val totalExpense: Long = 0L,
    val groups: List<TransactionGroup> = emptyList(),
    val selectedTx: Transaction? = null
)

data class EditBalanceSnapshot(
    val cashOpening: Long,
    val bankOpening: Long,
    val cashNet: Long,
    val bankNet: Long
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    state: MainUiState,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit,
    onLoadBalanceSnapshot: suspend (Int, Int) -> EditBalanceSnapshot,
    onSaveMonthlyBalance: (month: Int, year: Int, cash: Long, account: Long) -> Unit,
    onAddClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onDismissDetail: () -> Unit,
    onEditTransaction: (String) -> Unit,
    onDeleteTransaction: (String) -> Unit,
    onNavigateTab: (NavTab) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary

    var filter by remember { mutableStateOf(TxFilter.ALL) }
    var showMonthPicker by remember { mutableStateOf(false) }
    var showEditBalance by remember { mutableStateOf(false) }

    val filteredGroups = remember(state.groups, filter) {
        when (filter) {
            TxFilter.ALL -> state.groups
            TxFilter.INCOME -> state.groups.mapNotNull { g ->
                val list = g.transactions.filter { it.isIncome }
                if (list.isEmpty()) null else g.copy(transactions = list, dayNet = list.sumOf { it.amount })
            }
            TxFilter.EXPENSE -> state.groups.mapNotNull { g ->
                val list = g.transactions.filter { !it.isIncome }
                if (list.isEmpty()) null else g.copy(transactions = list, dayNet = list.sumOf { it.amount })
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CleanTopHeader(
                title = strings.appName,
                trailing = {
                    MonthSelectorPill(
                        month = state.month,
                        year = state.year,
                        onPrev = onPrevMonth,
                        onNext = onNextMonth,
                        onPick = { showMonthPicker = true }
                    )
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 160.dp)
            ) {
                item(key = "hero_card") {
                    HeroBalanceCard(
                        balance = state.balance,
                        income = state.totalIncome,
                        expense = state.totalExpense,
                        currency = state.currency,
                        themeColor = themeColor,
                        onEditBalance = { showEditBalance = true }
                    )
                }

                item(key = "filter_chips") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterPillChip(
                            label = strings.filterAll,
                            selected = filter == TxFilter.ALL,
                            themeColor = themeColor,
                            onClick = { filter = TxFilter.ALL }
                        )
                        FilterPillChip(
                            label = strings.labelIncome,
                            selected = filter == TxFilter.INCOME,
                            themeColor = themeColor,
                            onClick = { filter = TxFilter.INCOME }
                        )
                        FilterPillChip(
                            label = strings.labelExpense,
                            selected = filter == TxFilter.EXPENSE,
                            themeColor = themeColor,
                            onClick = { filter = TxFilter.EXPENSE }
                        )
                    }
                }

                if (filteredGroups.isEmpty()) {
                    item(key = "empty_state") {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 48.dp, bottom = 32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(text = "🧾", fontSize = 38.sp)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = strings.emptyTransactions,
                                fontSize = 14.sp,
                                color = CashieColors.TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else {
                    transactionGroupsItems(
                        groups = filteredGroups,
                        currency = state.currency,
                        themeColor = themeColor,
                        onTransactionClick = onTransactionClick
                    )
                }
            }
        }

        FloatingActionButton(
            onClick = onAddClick,
            containerColor = themeColor,
            contentColor = Color.White,
            shape = CircleShape,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .navigationBarsPadding()
                .padding(end = 20.dp, bottom = 84.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = strings.addTransactionTitle)
        }

        BubbleBottomNav(
            selectedTab = NavTab.HOME,
            onSelect = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showMonthPicker) {
        MonthPickerDialog(
            initialMonth = state.month,
            initialYear = state.year,
            minYear = 2020,
            maxYear = 2030,
            onDismiss = { showMonthPicker = false },
            onConfirm = { m, y ->
                showMonthPicker = false
                onSelectMonthYear(m, y)
            }
        )
    }

    if (showEditBalance) {
        EditBalanceDialog(
            initialMonth = state.month,
            initialYear = state.year,
            currency = state.currency,
            onLoadSnapshot = onLoadBalanceSnapshot,
            onDismiss = { showEditBalance = false },
            onSave = { m, y, cash, acc ->
                showEditBalance = false
                onSaveMonthlyBalance(m, y, cash, acc)
            }
        )
    }

    val detailTx = state.selectedTx
    if (detailTx != null) {
        TransactionDetailBottomSheet(
            tx = detailTx,
            currency = state.currency,
            onDismiss = onDismissDetail,
            onEdit = {
                onDismissDetail()
                onEditTransaction(detailTx.id)
            },
            onDelete = {
                onDeleteTransaction(detailTx.id)
            }
        )
    }
}

@Composable
private fun HeroBalanceCard(
    balance: Long,
    income: Long,
    expense: Long,
    currency: String,
    themeColor: Color,
    onEditBalance: () -> Unit
) {
    val strings = AppStrings.current()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .shadow(4.dp, RoundedCornerShape(24.dp))
            .clip(RoundedCornerShape(24.dp))
            .background(gradientCardBrush(themeColor))
            .padding(horizontal = 20.dp, vertical = 18.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.labelCurrentBalance,
                    fontSize = 13.sp,
                    color = Color(0xD9FFFFFF)
                )
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0x2EFFFFFF))
                        .clickable(onClick = onEditBalance),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = strings.editBalanceTitle,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = FormatUtils.formatVND(balance, currency),
                fontSize = 31.sp,
                fontWeight = FontWeight.Bold,
                color = if (balance >= 0) Color.White else Color(0xFFFFE4E6)
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GlassMetricPill(
                    arrow = "↑",
                    arrowColor = Color.White,
                    label = strings.labelIncome,
                    amount = FormatUtils.formatVND(income, currency),
                    amountColor = Color.White,
                    modifier = Modifier.weight(1f)
                )
                GlassMetricPill(
                    arrow = "↓",
                    arrowColor = Color(0xFFFFE4E6),
                    label = strings.labelExpense,
                    amount = FormatUtils.formatVND(expense, currency),
                    amountColor = Color(0xFFFFF1F2),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun GlassMetricPill(
    arrow: String,
    arrowColor: Color,
    label: String,
    amount: String,
    amountColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = Color(0x29FFFFFF),
        border = BorderStroke(1.dp, Color(0x3DFFFFFF))
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(Color(0x2EFFFFFF)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(arrow, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = arrowColor)
                }
                Spacer(Modifier.width(6.dp))
                Text(label, fontSize = 11.sp, color = Color(0xE6FFFFFF))
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = amount,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = amountColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun FilterPillChip(
    label: String,
    selected: Boolean,
    themeColor: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) themeColor else CashieColors.BgCard,
        border = BorderStroke(1.dp, if (selected) themeColor else CashieColors.Divider),
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else CashieColors.TextMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

@Composable
private fun EditBalanceDialog(
    initialMonth: Int,
    initialYear: Int,
    currency: String,
    onLoadSnapshot: suspend (Int, Int) -> EditBalanceSnapshot,
    onDismiss: () -> Unit,
    onSave: (month: Int, year: Int, cash: Long, account: Long) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary

    var selMonth by remember { mutableIntStateOf(initialMonth) }
    var selYear by remember { mutableIntStateOf(initialYear) }
    var cashInput by remember { mutableStateOf("") }
    var bankInput by remember { mutableStateOf("") }
    var cashNet by remember { mutableLongStateOf(0L) }
    var bankNet by remember { mutableLongStateOf(0L) }

    LaunchedEffect(selMonth, selYear) {
        val snap = onLoadSnapshot(selMonth, selYear)
        cashInput = if (snap.cashOpening == 0L) "" else snap.cashOpening.toString()
        bankInput = if (snap.bankOpening == 0L) "" else snap.bankOpening.toString()
        cashNet = snap.cashNet
        bankNet = snap.bankNet
    }

    val cashOpenVal = cashInput.toLongOrNull() ?: 0L
    val bankOpenVal = bankInput.toLongOrNull() ?: 0L
    val cashFinal = cashOpenVal + cashNet
    val bankFinal = bankOpenVal + bankNet

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CashieColors.BgCard,
        title = {
            Text(strings.editBalanceTitle, fontWeight = FontWeight.Bold, color = CashieColors.TextPrimary)
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = {
                        if (selMonth > 1) selMonth-- else if (selYear > 2020) {
                            selMonth = 12; selYear--
                        }
                    }) {
                        Icon(Icons.Rounded.ChevronLeft, null)
                    }
                    Text(
                        text = strings.formatMonthYear(selMonth, selYear),
                        fontWeight = FontWeight.Bold,
                        color = themeColor,
                        fontSize = 15.sp
                    )
                    IconButton(onClick = {
                        if (selMonth < 12) selMonth++ else if (selYear < 2035) {
                            selMonth = 1; selYear++
                        }
                    }) {
                        Icon(Icons.Rounded.ChevronRight, null)
                    }
                }

                HorizontalDivider(color = CashieColors.Divider, modifier = Modifier.padding(vertical = 8.dp))

                Text(strings.labelCashBalance, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = cashInput,
                    onValueChange = { cashInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text(strings.hintOpeningBalance) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                BalanceSummaryRow(strings.labelTransactionsMonth, FormatUtils.formatSigned(cashNet, currency),
                    if (cashNet >= 0) CashieColors.IncomeGreen else CashieColors.ExpenseRed)
                BalanceSummaryRow(strings.labelClosingBalance, FormatUtils.formatVND(cashFinal, currency),
                    if (cashFinal < 0) CashieColors.ExpenseRed else CashieColors.TextPrimary)

                HorizontalDivider(color = CashieColors.Divider, modifier = Modifier.padding(vertical = 10.dp))

                Text(strings.labelAccountBalance, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Spacer(Modifier.height(6.dp))
                OutlinedTextField(
                    value = bankInput,
                    onValueChange = { bankInput = it.filter { ch -> ch.isDigit() } },
                    label = { Text(strings.hintOpeningBalance) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(6.dp))
                BalanceSummaryRow(strings.labelTransactionsMonth, FormatUtils.formatSigned(bankNet, currency),
                    if (bankNet >= 0) CashieColors.IncomeGreen else CashieColors.ExpenseRed)
                BalanceSummaryRow(strings.labelClosingBalance, FormatUtils.formatVND(bankFinal, currency),
                    if (bankFinal < 0) CashieColors.ExpenseRed else CashieColors.TextPrimary)
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selMonth, selYear, cashOpenVal, bankOpenVal) }) {
                Text(strings.btnSave, color = themeColor, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.btnCancel, color = CashieColors.TextMuted)
            }
        }
    )
}

@Composable
private fun BalanceSummaryRow(label: String, value: String, valueColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = CashieColors.TextMuted)
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionDetailBottomSheet(
    tx: Transaction,
    currency: String,
    onDismiss: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    val accentColor = if (tx.isIncome) themeColor else CashieColors.ExpenseRed
    val iconTint = remember(tx.iconColorHex, themeColor) {
        ThemeManager.parseComposeColor(tx.iconColorHex, themeColor)
    }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = CashieColors.BgCard
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(strings.detailTitle, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = CashieColors.TextPrimary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = CashieColors.TextMuted)
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(iconTint.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(tx.emoji.ifEmpty { "💡" }, fontSize = 32.sp)
                }
                Spacer(Modifier.height(10.dp))
                Surface(shape = RoundedCornerShape(20.dp), color = accentColor) {
                    Text(
                        text = if (tx.isIncome) strings.badgeIncome else strings.badgeExpense,
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp)
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    text = FormatUtils.formatSigned(tx.amount, currency),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = tx.title.ifBlank { tx.category },
                    fontSize = 15.sp,
                    color = CashieColors.TextMuted
                )
            }

            HorizontalDivider(color = CashieColors.CardStroke, modifier = Modifier.padding(vertical = 10.dp))

            DetailRow(strings.detailCategory, "${tx.emoji}  ${tx.category}")
            DetailRow(strings.detailDate, FormatUtils.formatDateDisplay(tx.date))
            DetailRow(strings.detailTime, tx.time)
            if (!tx.walletName.isNullOrBlank()) {
                DetailRow(strings.walletLabel, tx.walletName)
            }
            if (tx.title.isNotBlank() && tx.title != tx.category) {
                DetailRow(strings.detailNote, tx.title)
            }

            HorizontalDivider(color = CashieColors.CardStroke, modifier = Modifier.padding(vertical = 12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onEdit,
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, themeColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = themeColor),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(strings.btnEdit, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    shape = RoundedCornerShape(24.dp),
                    border = BorderStroke(1.5.dp, CashieColors.ExpenseRed),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CashieColors.ExpenseRed),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Text(strings.btnDelete, fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = CashieColors.BgCard,
            title = { Text(strings.confirmDeleteTxTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.confirmDeleteTxMsg) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) {
                    Text(strings.btnConfirm, color = CashieColors.ExpenseRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.btnCancel, color = CashieColors.TextMuted)
                }
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(label, fontSize = 14.sp, color = CashieColors.TextMuted, modifier = Modifier.width(110.dp))
        Text(value, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = CashieColors.TextPrimary)
    }
}
