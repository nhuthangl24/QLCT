package com.uth.cashie.view.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CurrencyExchange
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.model.UserProfile
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.FormatUtils
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.components.AvatarCircle
import com.uth.cashie.view.components.BubbleBottomNav
import com.uth.cashie.view.components.CleanTopHeader
import com.uth.cashie.view.components.NavTab
import com.uth.cashie.view.theme.CashieColors
import com.uth.cashie.view.theme.gradientCardBrush

data class WalletTransferSnapshot(
    val cashName: String = "Tiền mặt",
    val cashEmoji: String = "💵",
    val cashOpening: Long = 0L,
    val cashBalance: Long = 0L,
    val bankName: String = "Tài khoản NH",
    val bankEmoji: String = "🏦",
    val bankOpening: Long = 0L,
    val bankBalance: Long = 0L
)

data class ProfileUiState(
    val profile: UserProfile? = null,
    val currency: String = "VND",
    val monthIncome: Long = 0L,
    val monthExpense: Long = 0L,
    val monthTxCount: Int = 0,
    val transferSnapshot: WalletTransferSnapshot? = null
)

@Composable
fun ProfileScreen(
    state: ProfileUiState,
    onEditProfile: () -> Unit,
    onChangePassword: () -> Unit,
    onAbout: () -> Unit,
    onSelectCurrency: (String) -> Unit,
    onOpenTransferDialog: () -> Unit,
    onDismissTransferDialog: () -> Unit,
    onConfirmTransfer: (fromIsCash: Boolean, amount: Long) -> Unit,
    onSelectThemeColor: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onConfirmLogout: () -> Unit,
    onNavigateTab: (NavTab) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    val containerColor = ThemeManager.getSolidContainerColor(themeColor)
    val selectedColorHex = ThemeManager.themeColorState.value
    val currentLang = ThemeManager.languageState.value

    var showCurrencyDialog by remember { mutableStateOf(false) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CleanTopHeader(title = strings.profileTitle)

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp)
            ) {
                // 1. Hero Profile Card
                item(key = "hero") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(3.dp, RoundedCornerShape(24.dp))
                            .clip(RoundedCornerShape(24.dp))
                            .background(gradientCardBrush(themeColor))
                            .padding(18.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AvatarCircle(
                                avatarBase64 = state.profile?.avatarBase64,
                                size = 58.dp,
                                defaultBg = Color(0x37FFFFFF),
                                defaultIconTint = Color.White
                            )
                            Spacer(Modifier.width(14.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = state.profile?.fullName?.ifBlank { "Người dùng" } ?: "Người dùng",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "@${state.profile?.username.orEmpty()}",
                                        fontSize = 13.sp,
                                        color = Color(0xE6FFFFFF),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(20.dp),
                                        color = Color(0x33FFFFFF),
                                        border = BorderStroke(1.dp, Color(0xAAFFFFFF))
                                    ) {
                                        Text(
                                            text = state.currency,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                            }
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0x33FFFFFF))
                                    .clickable(onClick = onEditProfile),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Edit,
                                    contentDescription = strings.menuEditInfo,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                // 2. Quick Monthly Snapshot Card
                item(key = "snapshot") {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CashieColors.BgCard,
                        border = BorderStroke(1.dp, CashieColors.CardStroke)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp, horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SnapshotStatCol(
                                value = FormatUtils.formatVND(state.monthIncome, state.currency),
                                label = strings.labelIncome,
                                valueColor = themeColor,
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(color = CashieColors.CardStroke, modifier = Modifier.height(32.dp))
                            SnapshotStatCol(
                                value = FormatUtils.formatVND(state.monthExpense, state.currency),
                                label = strings.labelExpense,
                                valueColor = CashieColors.ExpenseRed,
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(color = CashieColors.CardStroke, modifier = Modifier.height(32.dp))
                            SnapshotStatCol(
                                value = state.monthTxCount.toString(),
                                label = strings.statTransactionsLabel,
                                valueColor = CashieColors.TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // 3. Account & Wallet Section
                item(key = "account_section") {
                    SectionLabel(strings.sectionAccount)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CashieColors.BgCard,
                        border = BorderStroke(1.dp, CashieColors.CardStroke)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            ProfileMenuRow(
                                icon = Icons.Rounded.Person,
                                title = strings.menuEditInfo,
                                iconBg = containerColor,
                                iconTint = themeColor,
                                onClick = onEditProfile
                            )
                            InsetMenuDivider()
                            ProfileMenuRow(
                                icon = Icons.Rounded.Lock,
                                title = strings.menuChangePassword,
                                iconBg = containerColor,
                                iconTint = themeColor,
                                onClick = onChangePassword
                            )
                            InsetMenuDivider()
                            ProfileMenuRow(
                                icon = Icons.Rounded.CurrencyExchange,
                                title = strings.menuCurrency,
                                iconBg = containerColor,
                                iconTint = themeColor,
                                trailingBadge = state.currency,
                                onClick = { showCurrencyDialog = true }
                            )
                            InsetMenuDivider()
                            ProfileMenuRow(
                                icon = Icons.Rounded.SwapHoriz,
                                title = strings.menuConverter,
                                iconBg = containerColor,
                                iconTint = themeColor,
                                onClick = onOpenTransferDialog
                            )
                        }
                    }
                }

                // 4. Appearance & Settings Section
                item(key = "appearance_section") {
                    SectionLabel(strings.sectionAppearance)
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CashieColors.BgCard,
                        border = BorderStroke(1.dp, CashieColors.CardStroke)
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = strings.menuThemeColor,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CashieColors.TextPrimary
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    ThemeManager.THEME_COLORS.forEach { hex ->
                                        val c = ThemeManager.parseComposeColor(hex)
                                        val isSel = selectedColorHex.equals(hex, ignoreCase = true)
                                        Box(
                                            modifier = Modifier
                                                .size(40.dp)
                                                .clip(CircleShape)
                                                .then(
                                                    if (isSel) Modifier.border(2.5.dp, c, CircleShape)
                                                    else Modifier
                                                )
                                                .clickable { onSelectThemeColor(hex) },
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .clip(CircleShape)
                                                    .background(c)
                                            )
                                        }
                                    }
                                }
                            }

                            HorizontalDivider(
                                color = CashieColors.CardStroke,
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )

                            ProfileEmojiRow(
                                emoji = "🌐",
                                title = strings.menuLanguage,
                                iconBg = containerColor,
                                trailingBadge = if (currentLang == "en") "EN" else "VI",
                                badgeColor = themeColor,
                                onClick = { showLanguageDialog = true }
                            )
                            InsetMenuDivider()
                            ProfileEmojiRow(
                                emoji = "ℹ️",
                                title = strings.menuAbout,
                                iconBg = containerColor,
                                trailingBadge = null,
                                badgeColor = themeColor,
                                onClick = onAbout
                            )
                        }
                    }
                }

                // 5. Logout Card
                item(key = "logout") {
                    Spacer(Modifier.height(14.dp))
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CashieColors.BgCard,
                        border = BorderStroke(1.dp, CashieColors.CardStroke),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { showLogoutDialog = true }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(CashieColors.ExpenseContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Logout,
                                    contentDescription = strings.menuLogout,
                                    tint = CashieColors.ExpenseRed,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                            Spacer(Modifier.width(14.dp))
                            Text(
                                text = strings.menuLogout,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = CashieColors.ExpenseRed
                            )
                        }
                    }
                }
            }
        }

        BubbleBottomNav(
            selectedTab = NavTab.PROFILE,
            onSelect = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    // Currency Dialog
    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            containerColor = CashieColors.BgCard,
            title = { Text(strings.menuCurrency, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("VND" to strings.setupCurrencyVnd, "USD" to strings.setupCurrencyUsd).forEach { (code, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    showCurrencyDialog = false
                                    onSelectCurrency(code)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = state.currency == code,
                                onClick = {
                                    showCurrencyDialog = false
                                    onSelectCurrency(code)
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = themeColor)
                            )
                            Text(label, fontSize = 15.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showCurrencyDialog = false }) {
                    Text(strings.btnCancel, color = themeColor)
                }
            }
        )
    }

    // Language Dialog
    if (showLanguageDialog) {
        AlertDialog(
            onDismissRequest = { showLanguageDialog = false },
            containerColor = CashieColors.BgCard,
            title = { Text(strings.menuLanguage, fontWeight = FontWeight.Bold) },
            text = {
                Column {
                    listOf("vi" to strings.langVi, "en" to strings.langEn).forEach { (code, label) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    showLanguageDialog = false
                                    if (code != currentLang) onSelectLanguage(code)
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = currentLang == code,
                                onClick = {
                                    showLanguageDialog = false
                                    if (code != currentLang) onSelectLanguage(code)
                                },
                                colors = RadioButtonDefaults.colors(selectedColor = themeColor)
                            )
                            Text(label, fontSize = 15.sp)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showLanguageDialog = false }) {
                    Text(strings.btnCancel, color = themeColor)
                }
            }
        )
    }

    // Wallet Transfer Dialog
    val snap = state.transferSnapshot
    if (snap != null) {
        WalletTransferDialog(
            snapshot = snap,
            currency = state.currency,
            onDismiss = onDismissTransferDialog,
            onConfirm = onConfirmTransfer
        )
    }

    // Logout Confirm Dialog
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = CashieColors.BgCard,
            title = { Text(strings.logoutConfirmTitle, fontWeight = FontWeight.Bold) },
            text = { Text(strings.logoutConfirmMsg) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onConfirmLogout()
                }) {
                    Text(strings.logoutConfirmYes, color = CashieColors.ExpenseRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(strings.logoutConfirmNo, color = themeColor)
                }
            }
        )
    }
}

@Composable
private fun WalletTransferDialog(
    snapshot: WalletTransferSnapshot,
    currency: String,
    onDismiss: () -> Unit,
    onConfirm: (fromIsCash: Boolean, amount: Long) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary

    var fromIsCash by remember { mutableStateOf(true) }
    var amountText by remember { mutableStateOf("") }

    val fromName = if (fromIsCash) snapshot.cashName else snapshot.bankName
    val fromEmoji = if (fromIsCash) snapshot.cashEmoji else snapshot.bankEmoji
    val fromBal = if (fromIsCash) snapshot.cashBalance else snapshot.bankBalance

    val toName = if (fromIsCash) snapshot.bankName else snapshot.cashName
    val toEmoji = if (fromIsCash) snapshot.bankEmoji else snapshot.cashEmoji
    val toBal = if (fromIsCash) snapshot.bankBalance else snapshot.cashBalance

    val amountVal = amountText.toLongOrNull() ?: 0L

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CashieColors.BgCard,
        title = { Text(strings.menuConverter, fontWeight = FontWeight.Bold) },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(strings.transferFrom, fontSize = 12.sp, color = CashieColors.TextMuted)
                Spacer(Modifier.height(4.dp))
                WalletMiniBox(
                    emoji = fromEmoji,
                    name = fromName,
                    balance = fromBal,
                    currency = currency,
                    bgColor = themeColor.copy(alpha = 0.08f),
                    iconBg = themeColor.copy(alpha = 0.16f)
                )

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    IconButton(onClick = { fromIsCash = !fromIsCash }) {
                        Icon(
                            imageVector = Icons.Rounded.SwapVert,
                            contentDescription = "Swap",
                            tint = themeColor
                        )
                    }
                }

                Text(strings.transferTo, fontSize = 12.sp, color = CashieColors.TextMuted)
                Spacer(Modifier.height(4.dp))
                WalletMiniBox(
                    emoji = toEmoji,
                    name = toName,
                    balance = toBal,
                    currency = currency,
                    bgColor = CashieColors.BgSubtle,
                    iconBg = Color(0x1F6B7280)
                )

                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(strings.transferHintAmount) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = themeColor,
                        focusedLabelColor = themeColor
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                if (amountVal > 0L) {
                    Spacer(Modifier.height(10.dp))
                    val afterFrom = fromBal - amountVal
                    val afterTo = toBal + amountVal
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = FormatUtils.formatVND(afterFrom, currency),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (afterFrom >= 0) CashieColors.IncomeGreen else CashieColors.ExpenseRed
                        )
                        Text("  →  ", fontSize = 12.sp, color = CashieColors.TextMuted)
                        Text(
                            text = FormatUtils.formatVND(afterTo, currency),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (afterTo >= 0) CashieColors.IncomeGreen else CashieColors.ExpenseRed
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(fromIsCash, amountVal) }) {
                Text(strings.ok, color = themeColor, fontWeight = FontWeight.Bold)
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
private fun WalletMiniBox(
    emoji: String,
    name: String,
    balance: Long,
    currency: String,
    bgColor: Color,
    iconBg: Color
) {
    Surface(shape = RoundedCornerShape(12.dp), color = bgColor, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(40.dp).clip(CircleShape).background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 18.sp)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = CashieColors.TextPrimary)
                Text(
                    text = FormatUtils.formatVND(balance, currency),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (balance >= 0) CashieColors.IncomeGreen else CashieColors.ExpenseRed
                )
            }
        }
    }
}

@Composable
private fun SnapshotStatCol(
    value: String,
    label: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 11.sp, color = CashieColors.TextMuted)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(
        text = text,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = CashieColors.TextMuted,
        modifier = Modifier.padding(start = 4.dp, top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun InsetMenuDivider() {
    HorizontalDivider(
        color = CashieColors.CardStroke,
        modifier = Modifier.padding(start = 66.dp, end = 16.dp)
    )
}

@Composable
private fun ProfileMenuRow(
    icon: ImageVector,
    title: String,
    iconBg: Color,
    iconTint: Color,
    trailingBadge: String? = null,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            fontSize = 15.sp,
            color = CashieColors.TextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (trailingBadge != null) {
            Text(
                text = trailingBadge,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = iconTint,
                modifier = Modifier.padding(end = 6.dp)
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = CashieColors.TextHint, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun ProfileEmojiRow(
    emoji: String,
    title: String,
    iconBg: Color,
    trailingBadge: String?,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.size(36.dp).clip(CircleShape).background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Text(emoji, fontSize = 16.sp)
        }
        Spacer(Modifier.width(14.dp))
        Text(
            text = title,
            fontSize = 15.sp,
            color = CashieColors.TextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (trailingBadge != null) {
            Text(
                text = trailingBadge,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = badgeColor,
                modifier = Modifier.padding(end = 6.dp)
            )
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = CashieColors.TextHint, modifier = Modifier.size(20.dp))
    }
}
