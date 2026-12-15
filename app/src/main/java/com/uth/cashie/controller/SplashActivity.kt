package com.uth.cashie.controller

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.lifecycle.lifecycleScope
import com.uth.cashie.controller.auth.LoginActivity
import com.uth.cashie.controller.transaction.MainActivity
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.view.screen.SplashScreen
import com.uth.cashie.view.theme.CashieTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Controller màn hình khởi động – kiểm tra phiên đăng nhập và điều hướng.
 */
class SplashActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SessionManager.init(this)

        setContent {
            CashieTheme {
                SplashScreen()
            }
        }

        lifecycleScope.launch {
            delay(1500L)
            val next = if (SessionManager.isRememberLogin() && SessionManager.isLoggedIn()) {
                MainActivity::class.java
            } else {
                LoginActivity::class.java
            }
            startActivity(Intent(this@SplashActivity, next))
            finish()
        }
    }
}
