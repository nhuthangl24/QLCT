package com.uth.cashie.util

import android.app.ActivityOptions
import android.content.Intent
import android.view.ViewGroup
import android.view.animation.DecelerateInterpolator
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity
import com.uth.cashie.R
import com.uth.cashie.controller.category.CategoryMainActivity
import com.uth.cashie.controller.profile.ProfileActivity
import com.uth.cashie.controller.stats.StatsActivity
import com.uth.cashie.controller.transaction.MainActivity
import com.uth.cashie.view.BubbleBottomNavView

internal const val EXTRA_PREV_NAV_INDEX = "bubble_nav_prev_index"

private val NAV_IDS = listOf(
    R.id.nav_home,
    R.id.nav_stats,
    R.id.nav_categories,
    R.id.nav_profile
)

/**
 * Re-plays bubble nav slide animation on tab revisit when REORDER_TO_FRONT skips onCreate.
 */
fun AppCompatActivity.onNewIntentBottomNav(
    newIntent: Intent,
    bubbleNav: BubbleBottomNavView,
    selectedId: Int
) {
    setIntent(newIntent)
    val selectedIndex = NAV_IDS.indexOf(selectedId).coerceAtLeast(0)
    val prevIndex = newIntent.getIntExtra(EXTRA_PREV_NAV_INDEX, selectedIndex)
    if (prevIndex != selectedIndex) {
        bubbleNav.snapTo(prevIndex)
        bubbleNav.post { bubbleNav.selectItem(selectedIndex) }
    }

    val root = bubbleNav.parent as? ViewGroup ?: return
    for (i in 0 until root.childCount) {
        val child = root.getChildAt(i)
        if (child === bubbleNav) continue
        child.alpha = 0f
        child.animate()
            .alpha(1f)
            .setDuration(160)
            .setInterpolator(DecelerateInterpolator())
            .start()
    }
}

/**
 * Wires up the 4-tab BubbleBottomNavView across main screens:
 * Home · Statistics · Categories · Profile
 */
fun AppCompatActivity.setupBottomNav(bubbleNav: BubbleBottomNavView, selectedId: Int) {
    val navIcons = listOf(
        R.drawable.ic_home,
        R.drawable.ic_bar_chart,
        R.drawable.ic_category,
        R.drawable.ic_person
    )
    val navLabels = listOf(
        getString(R.string.nav_home),
        getString(R.string.nav_stats),
        getString(R.string.nav_categories),
        getString(R.string.nav_profile)
    )

    val selectedIndex = NAV_IDS.indexOf(selectedId).coerceAtLeast(0)
    val items = navIcons.zip(navLabels)
    val prevIndex = intent.getIntExtra(EXTRA_PREV_NAV_INDEX, selectedIndex)

    var lastTapMs = 0L

    bubbleNav.setup(items, prevIndex, ThemeManager.getThemeColorInt()) { clickedIndex ->
        val now = System.currentTimeMillis()
        if (now - lastTapMs < 350L) return@setup
        lastTapMs = now

        val targetId = NAV_IDS[clickedIndex]
        val targetIntent = when (targetId) {
            R.id.nav_home -> Intent(this, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            R.id.nav_stats -> Intent(this, StatsActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            R.id.nav_categories -> Intent(this, CategoryMainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            R.id.nav_profile -> Intent(this, ProfileActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            else -> return@setup
        }
        targetIntent.putExtra(EXTRA_PREV_NAV_INDEX, selectedIndex)

        val opts = ActivityOptions.makeCustomAnimation(this, 0, 0)
        startActivity(targetIntent, opts.toBundle())
    }

    if (prevIndex != selectedIndex) {
        bubbleNav.post { bubbleNav.selectItem(selectedIndex) }
    }

    onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
        override fun handleOnBackPressed() {
            if (selectedId == R.id.nav_home) {
                moveTaskToBack(true)
            } else {
                startActivity(
                    Intent(this@setupBottomNav, MainActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
                        .putExtra(EXTRA_PREV_NAV_INDEX, selectedIndex)
                )
                @Suppress("DEPRECATION")
                overridePendingTransition(0, 0)
            }
        }
    })
}
