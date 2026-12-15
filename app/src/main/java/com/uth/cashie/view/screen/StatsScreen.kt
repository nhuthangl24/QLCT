package com.uth.cashie.view.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.model.CategoryStat
import com.uth.cashie.model.MonthlyTrend
import com.uth.cashie.model.StatsResult
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.FormatUtils
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.components.BubbleBottomNav
import com.uth.cashie.view.components.CleanTopHeader
import com.uth.cashie.view.components.MonthPickerDialog
import com.uth.cashie.view.components.MonthSelectorPill
import com.uth.cashie.view.components.NavTab
import com.uth.cashie.view.theme.CashieColors
import java.util.Locale
import kotlin.math.max

@Composable
fun StatsScreen(
    month: Int,
    year: Int,
    currency: String,
    isLoading: Boolean,
    stats: StatsResult?,
    onPrevMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit,
    onNavigateTab: (NavTab) -> Unit
) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    var showMonthPicker by remember { mutableStateOf(false) }
    var showingIncome by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            CleanTopHeader(
                title = strings.statsTitle,
                trailing = {
                    MonthSelectorPill(
                        month = month,
                        year = year,
                        onPrev = onPrevMonth,
                        onNext = onNextMonth,
                        onPick = { showMonthPicker = true }
                    )
                }
            )

            if (isLoading && stats == null) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = themeColor)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 112.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // Card 1: Monthly Overview
                    item(key = "overview") {
                        MonthlyOverviewCard(
                            stats = stats,
                            currency = currency,
                            themeColor = themeColor
                        )
                    }

                    // Row 2: 2 Key Insight Cards
                    item(key = "insights") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            InsightCard(
                                emoji = "💸",
                                value = FormatUtils.formatVND(stats?.summary?.highestExpense ?: 0L, currency),
                                valueColor = CashieColors.ExpenseRed,
                                label = strings.statsHighestExpense,
                                modifier = Modifier.weight(1f)
                            )
                            InsightCard(
                                emoji = "📅",
                                value = FormatUtils.formatVND(stats?.summary?.avgDailyExpense ?: 0L, currency),
                                valueColor = CashieColors.TextPrimary,
                                label = strings.statsAvgDailyExpense,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Card 3: Tabbed Category Breakdown
                    item(key = "cat_breakdown") {
                        CategoryBreakdownCard(
                            stats = stats,
                            showingIncome = showingIncome,
                            currency = currency,
                            themeColor = themeColor,
                            onSelectIncome = { showingIncome = it }
                        )
                    }

                    // Card 4: 12-Month Grouped BarChart (Pure Compose Canvas)
                    item(key = "bar_chart") {
                        MonthlyBarChartCard(
                            trends = stats?.monthlyTrends.orEmpty(),
                            themeColor = themeColor
                        )
                    }
                }
            }
        }

        if (isLoading && stats != null) {
            CircularProgressIndicator(
                color = themeColor,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 68.dp, end = 24.dp)
                    .size(22.dp),
                strokeWidth = 2.5.dp
            )
        }

        BubbleBottomNav(
            selectedTab = NavTab.STATS,
            onSelect = onNavigateTab,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showMonthPicker) {
        MonthPickerDialog(
            initialMonth = month,
            initialYear = year,
            minYear = 2020,
            maxYear = 2030,
            onDismiss = { showMonthPicker = false },
            onConfirm = { m, y ->
                showMonthPicker = false
                onSelectMonthYear(m, y)
            }
        )
    }
}

@Composable
private fun MonthlyOverviewCard(
    stats: StatsResult?,
    currency: String,
    themeColor: Color
) {
    val strings = AppStrings.current()
    val summary = stats?.summary
    val comp = stats?.comparison
    val balance = summary?.balance ?: 0L

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CashieColors.BgCard,
        border = BorderStroke(1.dp, CashieColors.CardStroke)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.statsMonthlySummary, fontSize = 12.sp, color = CashieColors.TextMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = FormatUtils.formatVND(balance, currency),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (balance < 0) CashieColors.ExpenseRed else themeColor
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = CashieColors.BgSubtle
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = (summary?.totalTransactions ?: 0).toString(),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CashieColors.TextPrimary
                        )
                        Text(
                            text = strings.statTransactionsLabel,
                            fontSize = 10.sp,
                            color = CashieColors.TextMuted
                        )
                    }
                }
            }

            HorizontalDivider(color = CashieColors.CardStroke, modifier = Modifier.padding(vertical = 14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.labelIncome, fontSize = 12.sp, color = CashieColors.TextMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = FormatUtils.formatVND(summary?.totalIncome ?: 0L, currency),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = themeColor
                    )
                    if (comp != null) {
                        val sign = if (comp.incomeChange >= 0) "+" else ""
                        val pct = String.format(Locale.US, "%s%.1f%% %s", sign, comp.incomeChangePercent, strings.statsVsLastMonth)
                        Text(
                            text = pct,
                            fontSize = 11.sp,
                            color = if (comp.incomeChange >= 0) CashieColors.IncomeGreen else CashieColors.ExpenseRed
                        )
                    }
                }
                VerticalDivider(
                    color = CashieColors.CardStroke,
                    modifier = Modifier.height(46.dp).padding(horizontal = 12.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.labelExpense, fontSize = 12.sp, color = CashieColors.TextMuted)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = FormatUtils.formatVND(summary?.totalExpense ?: 0L, currency),
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = CashieColors.ExpenseRed
                    )
                    if (comp != null) {
                        val sign = if (comp.expenseChange >= 0) "+" else ""
                        val pct = String.format(Locale.US, "%s%.1f%% %s", sign, comp.expenseChangePercent, strings.statsVsLastMonth)
                        Text(
                            text = pct,
                            fontSize = 11.sp,
                            color = if (comp.expenseChange > 0) CashieColors.ExpenseRed else CashieColors.IncomeGreen
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun InsightCard(
    emoji: String,
    value: String,
    valueColor: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = CashieColors.BgCard,
        border = BorderStroke(1.dp, CashieColors.CardStroke)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(CashieColors.BgSubtle),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 16.sp)
            }
            Spacer(Modifier.height(10.dp))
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
}

@Composable
private fun CategoryBreakdownCard(
    stats: StatsResult?,
    showingIncome: Boolean,
    currency: String,
    themeColor: Color,
    onSelectIncome: (Boolean) -> Unit
) {
    val strings = AppStrings.current()
    val list: List<CategoryStat> = if (showingIncome) {
        stats?.incomeByCategory.orEmpty()
    } else {
        stats?.expenseByCategory.orEmpty()
    }
    val accent = if (showingIncome) themeColor else CashieColors.ExpenseRed
    val track = if (showingIncome) ThemeManager.getSolidContainerColor(themeColor) else CashieColors.ExpenseTrack

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CashieColors.BgCard,
        border = BorderStroke(1.dp, CashieColors.CardStroke)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = CashieColors.BgSubtle,
                modifier = Modifier.fillMaxWidth().height(40.dp)
            ) {
                Row(modifier = Modifier.fillMaxSize().padding(3.dp)) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (!showingIncome) CashieColors.ExpenseRed else Color.Transparent)
                            .clickable { onSelectIncome(false) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.labelExpense,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (!showingIncome) Color.White else CashieColors.TextMuted
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (showingIncome) themeColor else Color.Transparent)
                            .clickable { onSelectIncome(true) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = strings.labelIncome,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (showingIncome) Color.White else CashieColors.TextMuted
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (list.isEmpty()) {
                Text(
                    text = strings.statsNoData,
                    fontSize = 14.sp,
                    color = CashieColors.TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    list.forEach { stat ->
                        CategoryStatRow(
                            stat = stat,
                            currency = currency,
                            accent = accent,
                            track = track
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryStatRow(
    stat: CategoryStat,
    currency: String,
    accent: Color,
    track: Color
) {
    val ratio = (stat.percentage / 100f).coerceIn(0.03f, 1f)
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(track),
            contentAlignment = Alignment.Center
        ) {
            Text(stat.emoji.ifEmpty { "💡" }, fontSize = 17.sp)
        }
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stat.categoryName,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = CashieColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = FormatUtils.formatVND(stat.totalAmount, currency),
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = String.format(Locale.US, "%.1f%%", stat.percentage),
                    fontSize = 11.sp,
                    color = CashieColors.TextMuted,
                    textAlign = TextAlign.End,
                    modifier = Modifier.width(42.dp)
                )
            }
            Spacer(Modifier.height(5.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(track)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(ratio)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(accent)
                )
            }
        }
    }
}

@Composable
private fun MonthlyBarChartCard(
    trends: List<MonthlyTrend>,
    themeColor: Color
) {
    val strings = AppStrings.current()
    val hasData = trends.any { it.income > 0L || it.expense > 0L }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = CashieColors.BgCard,
        border = BorderStroke(1.dp, CashieColors.CardStroke)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.statsMonthlyBarTitle,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = CashieColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(themeColor))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.labelIncome, fontSize = 11.sp, color = CashieColors.TextMuted)
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.size(8.dp).clip(CircleShape).background(CashieColors.ExpenseRed))
                    Spacer(Modifier.width(4.dp))
                    Text(strings.labelExpense, fontSize = 11.sp, color = CashieColors.TextMuted)
                }
            }

            Spacer(Modifier.height(14.dp))

            if (!hasData) {
                Text(
                    text = strings.statsNoData,
                    fontSize = 14.sp,
                    color = CashieColors.TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp)
                )
            } else {
                val maxVal = max(
                    trends.maxOfOrNull { max(it.income, it.expense) } ?: 1L,
                    1L
                ).toFloat()

                Row(modifier = Modifier.fillMaxWidth().height(190.dp)) {
                    // Y-axis compact labels
                    Column(
                        modifier = Modifier.fillMaxHeight().padding(bottom = 22.dp, end = 6.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(FormatUtils.formatCompactAxis(maxVal), fontSize = 9.sp, color = CashieColors.TextMuted)
                        Text(FormatUtils.formatCompactAxis(maxVal * 0.5f), fontSize = 9.sp, color = CashieColors.TextMuted)
                        Text("0", fontSize = 9.sp, color = CashieColors.TextMuted)
                    }

                    Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
                        Canvas(
                            modifier = Modifier.fillMaxWidth().weight(1f)
                        ) {
                            val gridColor = Color(0xFFF1F5F9)
                            listOf(0f, 0.5f, 1f).forEach { frac ->
                                val y = size.height * frac
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx()
                                )
                            }

                            val count = trends.size.coerceAtLeast(1)
                            val slotW = size.width / count
                            val barW = (slotW * 0.32f).coerceAtLeast(3.dp.toPx())
                            val gap = (slotW * 0.08f).coerceAtLeast(1.dp.toPx())

                            trends.forEachIndexed { idx, t ->
                                val centerX = slotW * idx + slotW / 2f
                                val incH = (t.income / maxVal) * size.height
                                val expH = (t.expense / maxVal) * size.height

                                if (incH > 0f) {
                                    drawRoundRect(
                                        color = themeColor,
                                        topLeft = Offset(centerX - barW - gap / 2f, size.height - incH),
                                        size = Size(barW, incH),
                                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                    )
                                }
                                if (expH > 0f) {
                                    drawRoundRect(
                                        color = CashieColors.ExpenseRed,
                                        topLeft = Offset(centerX + gap / 2f, size.height - expH),
                                        size = Size(barW, expH),
                                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth()) {
                            trends.forEachIndexed { idx, _ ->
                                Text(
                                    text = strings.monthsAbbr.getOrElse(idx) { "${idx + 1}" },
                                    fontSize = 9.sp,
                                    color = CashieColors.TextMuted,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
