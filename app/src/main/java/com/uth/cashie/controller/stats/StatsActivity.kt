package com.uth.cashie.controller.stats

import android.os.Bundle
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.model.StatsResult
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.view.components.NavTab
import com.uth.cashie.view.components.navigateToBottomTab
import com.uth.cashie.view.screen.StatsScreen
import com.uth.cashie.view.theme.CashieTheme
import java.util.Calendar

/**
 * Controller màn hình Thống kê & Báo cáo tháng/năm.
 */
class StatsActivity : BaseActivity() {

    private lateinit var controller: StatsController

    private var currentMonth by mutableIntStateOf(Calendar.getInstance().get(Calendar.MONTH) + 1)
    private var currentYear by mutableIntStateOf(Calendar.getInstance().get(Calendar.YEAR))
    private var isLoading by mutableStateOf(false)
    private var statsResult by mutableStateOf<StatsResult?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                navigateToBottomTab(this@StatsActivity, NavTab.HOME, NavTab.STATS)
            }
        })

        controller = StatsController(
            scope = lifecycleScope,
            onMonthChanged = { m, y ->
                currentMonth = m
                currentYear = y
            },
            onLoadingChanged = { loading ->
                isLoading = loading
            },
            onStatsLoaded = { result ->
                statsResult = result
            },
            onError = { msg ->
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
            }
        )

        setContent {
            CashieTheme {
                StatsScreen(
                    month = currentMonth,
                    year = currentYear,
                    currency = SessionManager.getCurrency(),
                    isLoading = isLoading,
                    stats = statsResult,
                    onPrevMonth = { controller.prevMonth() },
                    onNextMonth = { controller.nextMonth() },
                    onSelectMonthYear = { m, y -> controller.setMonth(m, y) },
                    onNavigateTab = { tab -> navigateToBottomTab(this, tab, NavTab.STATS) }
                )
            }
        }

        controller.init()
    }

    override fun onResume() {
        super.onResume()
        controller.loadStats()
    }
}
