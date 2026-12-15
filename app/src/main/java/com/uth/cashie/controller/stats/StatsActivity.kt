package com.uth.cashie.controller.stats

import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.LinearLayout
import android.widget.NumberPicker
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.uth.cashie.R
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.databinding.ActivityStatsBinding
import com.uth.cashie.model.StatsResult
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.util.onNewIntentBottomNav
import com.uth.cashie.util.setupBottomNav
import com.uth.cashie.view.adapter.CategoryStatAdapter
import com.uth.cashie.view.adapter.TransactionAdapter.Companion.formatVND

class StatsActivity : BaseActivity() {

    private lateinit var binding: ActivityStatsBinding
    private lateinit var controller: StatsController

    private val expenseAdapter = CategoryStatAdapter(isIncomeMode = false)
    private val incomeAdapter  = CategoryStatAdapter(isIncomeMode = true)
    private var showingIncome  = false
    private var lastResult: StatsResult? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStatsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        controller = StatsController(
            scope            = lifecycleScope,
            onMonthChanged   = { month, year -> updateMonthLabel(month, year) },
            onLoadingChanged = { loading ->
                binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            },
            onStatsLoaded    = { result ->
                lastResult = result
                bindSummary(result)
                bindComparison(result)
                bindCategoryList(result)
                bindBarChart(result)
            },
            onError          = { msg ->
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        )

        setupRecyclerView()
        setupCategoryTabs()
        setupBarChart()
        setupMonthNavigation()
        setupBottomNav(binding.bubbleNav, R.id.nav_stats)
        applyTheme()
        controller.init()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        onNewIntentBottomNav(intent, binding.bubbleNav, R.id.nav_stats)
    }

    override fun onResume() {
        super.onResume()
        applyTheme()
        controller.loadStats()
    }

    private fun setupRecyclerView() {
        binding.rvCategoryStats.apply {
            layoutManager = LinearLayoutManager(this@StatsActivity)
            adapter = expenseAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun setupCategoryTabs() {
        binding.tabCatExpense.setOnClickListener {
            if (showingIncome) {
                showingIncome = false
                updateCategoryTabStyle()
                lastResult?.let { bindCategoryList(it) }
            }
        }
        binding.tabCatIncome.setOnClickListener {
            if (!showingIncome) {
                showingIncome = true
                updateCategoryTabStyle()
                lastResult?.let { bindCategoryList(it) }
            }
        }
    }

    private fun updateCategoryTabStyle() {
        val dp = resources.displayMetrics.density
        val activeColor = if (showingIncome) ThemeManager.getThemeColorInt()
                          else Color.parseColor("#EF4444")
        val activeBg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 18f * dp
            setColor(activeColor)
        }
        if (showingIncome) {
            binding.tabCatIncome.background = activeBg
            binding.tabCatIncome.setTextColor(Color.WHITE)
            binding.tabCatExpense.background = null
            binding.tabCatExpense.setTextColor(Color.parseColor("#6B7280"))
        } else {
            binding.tabCatExpense.background = activeBg
            binding.tabCatExpense.setTextColor(Color.WHITE)
            binding.tabCatIncome.background = null
            binding.tabCatIncome.setTextColor(Color.parseColor("#6B7280"))
        }
    }

    private fun setupBarChart() {
        binding.barChart.apply {
            description.isEnabled = false
            legend.isEnabled      = false
            setDrawGridBackground(false)
            setDrawBarShadow(false)
            setScaleEnabled(false)
            setPinchZoom(false)
            setDrawValueAboveBar(false)
            setNoDataText(getString(R.string.stats_no_data))

            xAxis.apply {
                position    = XAxis.XAxisPosition.BOTTOM
                granularity = 1f
                setDrawGridLines(false)
                textSize    = 10f
                textColor   = Color.parseColor("#6B7280")
            }
            axisLeft.apply {
                setDrawGridLines(true)
                gridColor   = Color.parseColor("#F1F5F9")
                axisMinimum = 0f
                textSize    = 9f
                textColor   = Color.parseColor("#6B7280")
                setValueFormatter(object : ValueFormatter() {
                    override fun getFormattedValue(value: Float): String = when {
                        value >= 1_000_000f -> "${"%.0f".format(value / 1_000_000f)}M"
                        value >= 1_000f     -> "${"%.0f".format(value / 1_000f)}K"
                        else                -> value.toInt().toString()
                    }
                })
            }
            axisRight.isEnabled = false
        }
    }

    private fun setupMonthNavigation() {
        binding.btnPrevMonth.setOnClickListener { controller.prevMonth() }
        binding.btnNextMonth.setOnClickListener { controller.nextMonth() }
        binding.tvCurrentMonth.setOnClickListener { showMonthPickerDialog() }
    }

    private fun showMonthPickerDialog() {
        val monthNames   = resources.getStringArray(R.array.months)
        val currentMonth = controller.currentMonth
        val currentYear  = controller.currentYear

        val monthPicker = NumberPicker(this).apply {
            minValue = 0; maxValue = 11
            displayedValues = monthNames
            value = currentMonth - 1
            wrapSelectorWheel = false
        }

        val yearPicker = NumberPicker(this).apply {
            minValue = 2020; maxValue = 2030
            value = currentYear
            wrapSelectorWheel = false
        }

        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            addView(monthPicker)
            addView(yearPicker)
        }

        AlertDialog.Builder(this)
            .setTitle(getString(R.string.pick_month_title))
            .setView(row)
            .setPositiveButton(android.R.string.ok) { _, _ ->
                controller.setMonth(monthPicker.value + 1, yearPicker.value)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show().also { d ->
                val c = ThemeManager.getThemeColorInt()
                d.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(c)
                d.getButton(AlertDialog.BUTTON_NEGATIVE).setTextColor(c)
            }
    }

    private fun applyTheme() {
        val colorInt  = ThemeManager.getThemeColorInt()
        val colorList = ColorStateList.valueOf(colorInt)

        ThemeManager.applyLightStatusBar(this, Color.WHITE)
        binding.tvStatsTitle.setTextColor(colorInt)
        binding.tvStatsIncome.setTextColor(colorInt)
        binding.progressBar.indeterminateTintList = colorList
        binding.dotIncomeLegend.backgroundTintList = colorList
        binding.bubbleNav.updateThemeColor(colorInt)
        updateCategoryTabStyle()
    }

    private fun bindSummary(result: StatsResult) {
        val s = result.summary
        val currency = SessionManager.getCurrency()
        binding.tvStatsIncome.text       = formatVND(s.totalIncome, currency)
        binding.tvStatsExpense.text      = formatVND(s.totalExpense, currency)
        binding.tvStatsBalance.text      = formatVND(s.balance, currency)
        binding.tvStatsBalance.setTextColor(
            if (s.balance < 0) Color.parseColor("#EF4444") else ThemeManager.getThemeColorInt()
        )
        binding.tvTotalTransactions.text = s.totalTransactions.toString()
        binding.tvHighestExpense.text    = formatVND(s.highestExpense, currency)
        binding.tvAvgDailyExpense.text   = formatVND(s.avgDailyExpense, currency)
    }

    private fun bindComparison(result: StatsResult) {
        result.comparison?.let { cmp ->
            val expSign = if (cmp.expenseChange >= 0) "+" else ""
            val incSign = if (cmp.incomeChange  >= 0) "+" else ""
            binding.tvExpenseChange.text = "$expSign${"%.1f".format(cmp.expenseChangePercent)}% ${getString(R.string.stats_vs_last_month)}"
            binding.tvIncomeChange.text  = "$incSign${"%.1f".format(cmp.incomeChangePercent)}% ${getString(R.string.stats_vs_last_month)}"
            binding.tvExpenseChange.setTextColor(
                if (cmp.expenseChange > 0) Color.parseColor("#EF4444") else Color.parseColor("#10B981")
            )
            binding.tvIncomeChange.setTextColor(
                if (cmp.incomeChange >= 0) Color.parseColor("#10B981") else Color.parseColor("#EF4444")
            )
        } ?: run {
            binding.tvExpenseChange.text = ""
            binding.tvIncomeChange.text  = ""
        }
    }

    private fun bindCategoryList(result: StatsResult) {
        val list = if (showingIncome) result.incomeByCategory else result.expenseByCategory
        if (list.isEmpty()) {
            binding.tvEmptyCategory.visibility = View.VISIBLE
            binding.rvCategoryStats.visibility = View.GONE
        } else {
            binding.tvEmptyCategory.visibility = View.GONE
            binding.rvCategoryStats.visibility = View.VISIBLE
            if (showingIncome) {
                binding.rvCategoryStats.adapter = incomeAdapter
                incomeAdapter.submitList(list)
            } else {
                binding.rvCategoryStats.adapter = expenseAdapter
                expenseAdapter.submitList(list)
            }
        }
    }

    private fun bindBarChart(result: StatsResult) {
        val trends = result.monthlyTrends
        if (trends.isEmpty()) { binding.barChart.clear(); return }

        val labels = resources.getStringArray(R.array.months_abbr).toList()
        val incomeEntries  = trends.mapIndexed { i, t -> BarEntry(i * 2f,        t.income.toFloat()) }
        val expenseEntries = trends.mapIndexed { i, t -> BarEntry(i * 2f + 0.85f, t.expense.toFloat()) }

        val incomeSet = BarDataSet(incomeEntries, getString(R.string.label_income)).apply {
            color = ThemeManager.getThemeColorInt()
            setDrawValues(false)
        }
        val expenseSet = BarDataSet(expenseEntries, getString(R.string.label_expense)).apply {
            color = Color.parseColor("#EF4444")
            setDrawValues(false)
        }

        val xLabels = Array(trends.size * 2) { i ->
            if (i % 2 == 0) labels.getOrElse(i / 2) { "" } else ""
        }

        binding.barChart.apply {
            xAxis.valueFormatter = IndexAxisValueFormatter(xLabels)
            xAxis.labelCount     = xLabels.size
            xAxis.axisMinimum    = -0.5f
            xAxis.axisMaximum    = (trends.size * 2).toFloat() - 0.5f
            data = BarData(incomeSet, expenseSet).apply { barWidth = 0.78f }
            animateY(500)
            invalidate()
        }
    }

    private fun updateMonthLabel(month: Int, year: Int) {
        val months = resources.getStringArray(R.array.months)
        binding.tvCurrentMonth.text =
            getString(R.string.month_year_format, months.getOrElse(month - 1) { "T$month" }, year)
    }
}
