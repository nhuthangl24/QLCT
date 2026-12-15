package com.uth.cashie.controller.stats

import com.uth.cashie.model.StatsResult
import com.uth.cashie.model.repository.StatsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * Controller cho màn hình Thống kê (StatsActivity) theo mô hình MVC.
 *
 * Quản lý trạng thái tháng/năm đang xem, gọi [StatsRepository] (Model) để tính toán
 * số liệu trên IO thread rồi trả kết quả trực tiếp về View ([StatsActivity]).
 */
class StatsController(
    private val scope: CoroutineScope,
    private val onMonthChanged: (month: Int, year: Int) -> Unit,
    private val onLoadingChanged: (isLoading: Boolean) -> Unit,
    private val onStatsLoaded: (StatsResult) -> Unit,
    private val onError: (String) -> Unit
) {

    var currentMonth: Int = Calendar.getInstance().get(Calendar.MONTH) + 1
        private set

    var currentYear: Int = Calendar.getInstance().get(Calendar.YEAR)
        private set

    fun init() {
        onMonthChanged(currentMonth, currentYear)
        loadStats()
    }

    fun prevMonth() {
        if (currentMonth == 1) {
            currentMonth = 12
            currentYear -= 1
        } else {
            currentMonth -= 1
        }
        onMonthChanged(currentMonth, currentYear)
        loadStats()
    }

    fun nextMonth() {
        if (currentMonth == 12) {
            currentMonth = 1
            currentYear += 1
        } else {
            currentMonth += 1
        }
        onMonthChanged(currentMonth, currentYear)
        loadStats()
    }

    fun setMonth(month: Int, year: Int) {
        currentMonth = month
        currentYear = year
        onMonthChanged(currentMonth, currentYear)
        loadStats()
    }

    fun loadStats() {
        val m = currentMonth
        val y = currentYear
        onLoadingChanged(true)
        scope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    StatsRepository.getStatsForMonth(m, y)
                }
                onStatsLoaded(result)
            } catch (e: Exception) {
                onError("Lỗi tải dữ liệu: ${e.message}")
            } finally {
                onLoadingChanged(false)
            }
        }
    }
}
