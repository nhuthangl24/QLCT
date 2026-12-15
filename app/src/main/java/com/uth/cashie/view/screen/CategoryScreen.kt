package com.uth.cashie.view.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.model.Category
import com.uth.cashie.model.EmojiCategory
import com.uth.cashie.model.TransactionGroup
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.components.BackTopBar
import com.uth.cashie.view.components.BubbleBottomNav
import com.uth.cashie.view.components.CleanTopHeader
import com.uth.cashie.view.components.NavTab
import com.uth.cashie.view.components.transactionGroupsItems
import com.uth.cashie.view.theme.CashieColors

sealed class CategorySubScreen {
    data object List : CategorySubScreen()
    data object Add : CategorySubScreen()
    data class Detail(val category: Category) : CategorySubScreen()
}

private val CATEGORY_COLOR_SWATCHES = listOf(
    "#FF8C00", "#2196F3", "#E91E63", "#FFC107", "#9C27B0", "#F44336",
    "#3F51B5", "#FF5722", "#00BCD4", "#4CAF50", "#607D8B", "#22CC00"
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CategoryMainScreen(
    subScreen: CategorySubScreen,
    currentTab: String,
    categories: List<Category>,
    detailGroups: List<TransactionGroup>,
    currency: String,
    isSavingCategory: Boolean,
    onSwitchTab: (String) -> Unit,
    onOpenAdd: () -> Unit,
    onOpenDetail: (Category) -> Unit,
    onBackToList: () -> Unit,
    onAddCategory: (name: String, emoji: String, type: String, colorHex: String) -> Unit,
    onDeleteCategory: (Category) -> Unit,
    onAttemptDeleteDefault: () -> Unit,
    onNavigateTab: (NavTab) -> Unit
) {
    when (subScreen) {
        CategorySubScreen.List -> CategoryListContent(
            currentTab = currentTab,
            categories = categories,
            onSwitchTab = onSwitchTab,
            onOpenAdd = onOpenAdd,
            onOpenDetail = onOpenDetail,
            onDeleteCategory = onDeleteCategory,
            onAttemptDeleteDefault = onAttemptDeleteDefault,
            onNavigateTab = onNavigateTab
        )
        CategorySubScreen.Add -> AddCategoryContent(
            isSaving = isSavingCategory,
            onBack = onBackToList,
            onSave = onAddCategory
        )
        is CategorySubScreen.Detail -> CategoryDetailContent(
            category = subScreen.category,
            groups = detailGroups,
            currency = currency,
            onBack = onBackToList
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CategoryListContent(
    currentTab: String,
    categories: List<Category>,
    onSwitchTab: (String) -> Unit,
    onOpenAdd: () -> Unit,
    onOpenDetail: (Category) -> Unit,
    onDeleteCategory: (Category) -> Unit,
    onAttemptDeleteDefault: () -> Unit,
    onNavigateTab: (NavTab) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    val containerBg = ThemeManager.getSolidContainerColor(themeColor)
    var pendingDelete by remember { mutableStateOf<Category?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CleanTopHeader(
                title = strings.titleCategories,
                trailing = {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(themeColor)
                            .clickable(onClick = onOpenAdd),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.addCategoryTitle,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            )

            // Segmented Expense / Income Tabs
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = containerBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
                    .height(46.dp)
            ) {
                Row(modifier = Modifier.fillMaxSize().padding(4.dp)) {
                    CategoryTabPill(
                        label = strings.tabExpense,
                        selected = currentTab == "expense",
                        themeColor = themeColor,
                        modifier = Modifier.weight(1f),
                        onClick = { onSwitchTab("expense") }
                    )
                    CategoryTabPill(
                        label = strings.tabIncome,
                        selected = currentTab == "income",
                        themeColor = themeColor,
                        modifier = Modifier.weight(1f),
                        onClick = { onSwitchTab("income") }
                    )
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(4),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 2.dp, bottom = 112.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(categories, key = { it.id }) { cat ->
                    val catColor = remember(cat.colorHex, themeColor) {
                        ThemeManager.parseComposeColor(cat.colorHex, themeColor)
                    }
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CashieColors.BgCard,
                        border = BorderStroke(1.dp, CashieColors.CardStroke),
                        modifier = Modifier
                            .clip(RoundedCornerShape(18.dp))
                            .combinedClickable(
                                onClick = { onOpenDetail(cat) },
                                onLongClick = {
                                    if (cat.isDefault) {
                                        onAttemptDeleteDefault()
                                    } else {
                                        pendingDelete = cat
                                    }
                                }
                            )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(catColor.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(cat.emoji.ifEmpty { "📂" }, fontSize = 22.sp)
                            }
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = cat.name,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = CashieColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        BubbleBottomNav(
            selectedTab = NavTab.CATEGORIES,
            onSelect = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    val target = pendingDelete
    if (target != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            containerColor = CashieColors.BgCard,
            title = { Text(strings.confirmDeleteCatTitle, fontWeight = FontWeight.Bold) },
            text = { Text(String.format(strings.confirmDeleteCatMsg, target.name)) },
            confirmButton = {
                TextButton(onClick = {
                    pendingDelete = null
                    onDeleteCategory(target)
                }) {
                    Text(strings.btnConfirm, color = CashieColors.ExpenseRed, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(strings.btnCancel, color = CashieColors.TextMuted)
                }
            }
        )
    }
}

@Composable
private fun CategoryTabPill(
    label: String,
    selected: Boolean,
    themeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(11.dp))
            .background(if (selected) themeColor else Color.Transparent)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else CashieColors.TextMuted
        )
    }
}

@Composable
private fun AddCategoryContent(
    isSaving: Boolean,
    onBack: () -> Unit,
    onSave: (name: String, emoji: String, type: String, colorHex: String) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary

    var name by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf("expense") }
    var selectedEmoji by remember { mutableStateOf("🍜") }
    var selectedColor by remember { mutableStateOf(CATEGORY_COLOR_SWATCHES.first()) }

    val emojiOptions = remember(selectedType) {
        if (selectedType == "income") EmojiCategory.INCOME else EmojiCategory.EXPENSE
    }
    val previewColor = remember(selectedColor) { ThemeManager.parseComposeColor(selectedColor, themeColor) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
            .imePadding()
    ) {
        BackTopBar(title = strings.addCategoryTitle, onBack = onBack)

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Preview Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(80.dp)
                            .clip(CircleShape)
                            .background(previewColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(selectedEmoji, fontSize = 36.sp)
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        text = name.trim().ifEmpty { strings.addCatPreviewName },
                        fontSize = 15.sp,
                        fontWeight = if (name.isBlank()) FontWeight.Normal else FontWeight.Bold,
                        fontStyle = if (name.isBlank()) FontStyle.Italic else FontStyle.Normal,
                        color = if (name.isBlank()) CashieColors.TextMuted else CashieColors.TextPrimary
                    )
                }
            }

            // Name Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = strings.addCatSectionName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = CashieColors.TextMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        placeholder = { Text(strings.addCatNameHint) },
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

            // Type Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = strings.addCatSectionType,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = CashieColors.TextMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        TypeChoiceButton(
                            label = strings.catTypeExpense,
                            selected = selectedType == "expense",
                            themeColor = themeColor,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedType = "expense"
                                selectedEmoji = EmojiCategory.EXPENSE.first().emoji
                            }
                        )
                        TypeChoiceButton(
                            label = strings.catTypeIncome,
                            selected = selectedType == "income",
                            themeColor = themeColor,
                            modifier = Modifier.weight(1f),
                            onClick = {
                                selectedType = "income"
                                selectedEmoji = EmojiCategory.INCOME.first().emoji
                            }
                        )
                    }
                }
            }

            // Icon Grid Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = strings.addCatSectionIcon,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = CashieColors.TextMuted
                    )
                    Spacer(Modifier.height(10.dp))
                    val rows = emojiOptions.chunked(4)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        rows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { item ->
                                    val isSel = selectedEmoji == item.emoji
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (isSel) themeColor else CashieColors.BgSubtle,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { selectedEmoji = item.emoji }
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(item.emoji, fontSize = 26.sp)
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                text = item.name,
                                                fontSize = 10.sp,
                                                color = if (isSel) Color.White else CashieColors.TextPrimary,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                            }
                        }
                    }
                }
            }

            // Color Picker Card
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.CardStroke)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                    Text(
                        text = strings.addCatSectionColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.8.sp,
                        color = CashieColors.TextMuted
                    )
                    Spacer(Modifier.height(12.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(CATEGORY_COLOR_SWATCHES) { hex ->
                            val c = ThemeManager.parseComposeColor(hex)
                            val isSel = selectedColor.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .shadow(if (isSel) 6.dp else 1.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(c)
                                    .then(
                                        if (isSel) Modifier.border(3.dp, Color.White, CircleShape)
                                        else Modifier
                                    )
                                    .clickable { selectedColor = hex },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSel) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Sticky Bottom Bar
        Surface(
            color = CashieColors.BgCard,
            shadowElevation = 8.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, themeColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = themeColor),
                    modifier = Modifier.weight(1f).height(52.dp)
                ) {
                    Text(strings.btnCancel, fontWeight = FontWeight.Bold)
                }
                Button(
                    onClick = { onSave(name.trim(), selectedEmoji, selectedType, selectedColor) },
                    enabled = !isSaving,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = themeColor),
                    modifier = Modifier.weight(2f).height(52.dp)
                ) {
                    if (isSaving) {
                        CircularProgressIndicator(color = Color.White, strokeWidth = 2.5.dp, modifier = Modifier.size(20.dp))
                    } else {
                        Text(strings.addCatSaveBtn, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
private fun TypeChoiceButton(
    label: String,
    selected: Boolean,
    themeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    if (selected) {
        Button(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = themeColor),
            modifier = modifier.height(46.dp)
        ) {
            Text(label, fontWeight = FontWeight.Bold, color = Color.White)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, themeColor),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = themeColor),
            modifier = modifier.height(46.dp)
        ) {
            Text(label, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun CategoryDetailContent(
    category: Category,
    groups: List<TransactionGroup>,
    currency: String,
    onBack: () -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    val catColor = remember(category.colorHex, themeColor) {
        ThemeManager.parseComposeColor(category.colorHex, themeColor)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
            .navigationBarsPadding()
    ) {
        BackTopBar(title = strings.catDetailTitle, onBack = onBack)

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp)
        ) {
            item(key = "cat_info") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = CashieColors.BgCard,
                    border = BorderStroke(1.dp, CashieColors.CardStroke),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(catColor.copy(alpha = 0.18f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(category.emoji.ifEmpty { "📂" }, fontSize = 34.sp)
                        }
                        Spacer(Modifier.width(16.dp))
                        Column {
                            Text(
                                text = category.name,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = CashieColors.TextPrimary
                            )
                            Spacer(Modifier.height(4.dp))
                            val typeText = if (category.type == "income") strings.catTypeIncome else strings.catTypeExpense
                            Text(
                                text = "${strings.catDetailTypeLabel}: $typeText",
                                fontSize = 13.sp,
                                color = CashieColors.TextMuted
                            )
                            Text(
                                text = "${strings.catDetailColorLabel}: ${category.colorHex}",
                                fontSize = 12.sp,
                                color = CashieColors.TextMuted
                            )
                        }
                    }
                }
            }

            item(key = "tx_hdr") {
                Text(
                    text = strings.catDetailTxList,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = CashieColors.TextPrimary,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                )
            }

            if (groups.isEmpty()) {
                item(key = "empty") {
                    Text(
                        text = strings.catDetailEmpty,
                        fontSize = 14.sp,
                        color = CashieColors.TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth().padding(top = 36.dp, start = 24.dp, end = 24.dp)
                    )
                }
            } else {
                transactionGroupsItems(
                    groups = groups,
                    currency = currency,
                    themeColor = themeColor
                )
            }
        }
    }
}
