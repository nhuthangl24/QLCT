package com.uth.cashie.controller.category

import android.content.Intent
import android.os.Bundle
import androidx.navigation.fragment.NavHostFragment
import com.uth.cashie.R
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.databinding.ActivityCategoryMainBinding
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.util.onNewIntentBottomNav
import com.uth.cashie.util.setupBottomNav

class CategoryMainActivity : BaseActivity() {

    private lateinit var binding: ActivityCategoryMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCategoryMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val navHostFragment = supportFragmentManager
            .findFragmentById(R.id.nav_host_fragment) as NavHostFragment
        // navController available for future in-fragment navigation
        val navController = navHostFragment.navController

        setupBottomNav(binding.bubbleNav, R.id.nav_categories)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        onNewIntentBottomNav(intent, binding.bubbleNav, R.id.nav_categories)
    }

    override fun onResume() {
        super.onResume()
        ThemeManager.applyLightStatusBar(this, android.graphics.Color.WHITE)
        binding.bubbleNav.updateThemeColor(ThemeManager.getThemeColorInt())
    }
}
