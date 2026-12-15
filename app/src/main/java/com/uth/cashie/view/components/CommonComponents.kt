package com.uth.cashie.view.components

import android.app.Activity
import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.controller.category.CategoryMainActivity
import com.uth.cashie.controller.profile.ProfileActivity
import com.uth.cashie.controller.stats.StatsActivity
import com.uth.cashie.controller.transaction.MainActivity
import com.uth.cashie.model.Transaction
import com.uth.cashie.model.TransactionGroup
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.AvatarUtils
import com.uth.cashie.util.FormatUtils
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.theme.CashieColors

enum class NavTab { HOME, STATS, CATEGORIES, PROFILE }

private var lastNavTapTime = 0L

fun navigateToBottomTab(activity: Activity, target: NavTab, current: NavTab) {
    if (target == current) return
    val now = System.currentTimeMillis()
    if (now - lastNavTapTime < 280L) return
    lastNavTapTime = now

    val cls = when (target) {
        NavTab.HOME -> MainActivity::class.java
        NavTab.STATS -> StatsActivity::class.java
        NavTab.CATEGORIES -> CategoryMainActivity::class.java
        NavTab.PROFILE -> ProfileActivity::class.java
    }
    val intent = Intent(activity, cls).apply {
        addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
    }
    activity.startActivity(intent)
    @Suppress("DEPRECATION")
    activity.overridePendingTransition(0, 0)
}

@Composable
fun BubbleBottomNav(
    selectedTab: NavTab,
    onSelect: (NavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    val items = listOf(
        Triple(NavTab.HOME, Icons.Rounded.Home, strings.navHome),
        Triple(NavTab.STATS, Icons.Rounded.BarChart, strings.navStats),
        Triple(NavTab.CATEGORIES, Icons.Rounded.Category, strings.navCategories),
        Triple(NavTab.PROFILE, Icons.Rounded.Person, strings.navProfile)
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(32.dp)),
            shape = RoundedCornerShape(32.dp),
            color = CashieColors.BgCard,
            border = BorderStroke(1.dp, CashieColors.Divider)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items.forEach { (tab, icon, label) ->
                    val isSelected = tab == selectedTab
                    val weight by animateFloatAsState(
                        targetValue = if (isSelected) 2.2f else 1f,
                        animationSpec = tween(durationMillis = 240),
                        label = "tabWeight"
                    )
                    Row(
                        modifier = Modifier
                            .weight(weight)
                            .height(44.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .background(if (isSelected) themeColor else Color.Transparent)
                            .clickable { onSelect(tab) }
                            .padding(horizontal = if (isSelected) 12.dp else 0.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 24.dp else 40.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) Color.Transparent else CashieColors.BgSubtle),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isSelected) Color.White else Color(0xFF64748B),
                                modifier = Modifier.size(21.dp)
                            )
                        }
                        AnimatedVisibility(
                            visible = isSelected,
                            enter = fadeIn(tween(200)) + expandHorizontally(),
                            exit = fadeOut(tween(150)) + shrinkHorizontally()
                        ) {
                            Row {
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = label,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CleanTopHeader(
    title: String,
    trailing: @Composable (() -> Unit)? = null
) {
    val themeColor = MaterialTheme.colorScheme.primary
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CashieColors.BgCard)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                color = themeColor,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (trailing != null) {
                trailing()
            }
        }
        HorizontalDivider(color = CashieColors.CardStroke, thickness = 1.dp)
    }
}

@Composable
fun BackTopBar(
    title: String,
    onBack: () -> Unit,
    filledTheme: Boolean = false
) {
    val themeColor = MaterialTheme.colorScheme.primary
    val bgColor = if (filledTheme) themeColor else CashieColors.BgCard
    val contentColor = if (filledTheme) ThemeManager.getOnThemeComposeColor(themeColor) else themeColor

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(bgColor)
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = contentColor
                )
            }
            Text(
                text = title,
                color = contentColor,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!filledTheme) {
            HorizontalDivider(color = CashieColors.CardStroke, thickness = 1.dp)
        }
    }
}

@Composable
fun MonthSelectorPill(
    month: Int,
    year: Int,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onPick: () -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CashieColors.BgSubtle,
        border = BorderStroke(1.dp, CashieColors.CardStroke)
    ) {
        Row(
            modifier = Modifier.height(36.dp).padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onPrev, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ChevronLeft,
                    contentDescription = "Prev",
                    tint = CashieColors.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
            Text(
                text = strings.formatMonthYear(month, year),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = themeColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onPick)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            )
            IconButton(onClick = onNext, modifier = Modifier.size(30.dp)) {
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = "Next",
                    tint = CashieColors.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun MonthPickerDialog(
    initialMonth: Int,
    initialYear: Int,
    minYear: Int = 2020,
    maxYear: Int = 2035,
    onDismiss: () -> Unit,
    onConfirm: (month: Int, year: Int) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    var selectedMonth by remember { mutableIntStateOf(initialMonth) }
    var selectedYear by remember { mutableIntStateOf(initialYear) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CashieColors.BgCard,
        title = {
            Text(
                text = strings.pickMonthTitle,
                fontWeight = FontWeight.Bold,
                color = CashieColors.TextPrimary
            )
        },
        text = {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                ) {
                    IconButton(
                        onClick = { if (selectedYear > minYear) selectedYear-- },
                        enabled = selectedYear > minYear
                    ) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = null)
                    }
                    Text(
                        text = selectedYear.toString(),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColor,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    IconButton(
                        onClick = { if (selectedYear < maxYear) selectedYear++ },
                        enabled = selectedYear < maxYear
                    ) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null)
                    }
                }

                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.height(190.dp)
                ) {
                    itemsIndexed(strings.monthsAbbr) { idx, label ->
                        val m = idx + 1
                        val isSel = m == selectedMonth
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSel) themeColor else CashieColors.BgSubtle,
                            modifier = Modifier
                                .height(40.dp)
                                .clickable { selectedMonth = m }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = label,
                                    color = if (isSel) Color.White else CashieColors.TextPrimary,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedMonth, selectedYear) }) {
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
fun AvatarCircle(
    avatarBase64: String?,
    size: Dp,
    defaultBg: Color,
    defaultIconTint: Color = Color.White,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(avatarBase64) {
        AvatarUtils.base64ToBitmap(avatarBase64)?.asImageBitmap()
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(defaultBg),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Avatar",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Icon(
                imageVector = Icons.Rounded.Person,
                contentDescription = "Avatar",
                tint = defaultIconTint,
                modifier = Modifier.size(size * 0.55f)
            )
        }
    }
}

fun LazyListScope.transactionGroupsItems(
    groups: List<TransactionGroup>,
    currency: String,
    themeColor: Color,
    onTransactionClick: ((Transaction) -> Unit)? = null
) {
    groups.forEach { group ->
        item(key = "hdr_${group.dateLabel}") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = group.dateLabel,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CashieColors.TextMuted
                )
                Text(
                    text = FormatUtils.formatSigned(group.dayNet, currency),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (group.dayNet >= 0) themeColor else CashieColors.ExpenseRed
                )
            }
        }
        items(items = group.transactions, key = { it.id.ifBlank { "${group.dateLabel}_${it.time}_${it.title}_${it.amount}" } }) { tx ->
            TransactionItemCard(
                tx = tx,
                currency = currency,
                themeColor = themeColor,
                onClick = onTransactionClick?.let { cb -> { cb(tx) } }
            )
        }
    }
}

@Composable
fun TransactionItemCard(
    tx: Transaction,
    currency: String,
    themeColor: Color,
    onClick: (() -> Unit)? = null
) {
    val badgeColor = remember(tx.iconColorHex, themeColor) {
        ThemeManager.parseComposeColor(tx.iconColorHex, themeColor)
    }
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(16.dp))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(16.dp),
        color = CashieColors.BgCard,
        border = BorderStroke(1.dp, CashieColors.CardStroke)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(badgeColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = tx.emoji.ifEmpty { "💡" }, fontSize = 20.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = tx.title.ifBlank { tx.category },
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = CashieColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "${tx.category}  ·  ${tx.time}",
                    fontSize = 12.sp,
                    color = CashieColors.TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = FormatUtils.formatSigned(tx.amount, currency),
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = if (tx.isIncome) themeColor else CashieColors.ExpenseRed
            )
        }
    }
}
