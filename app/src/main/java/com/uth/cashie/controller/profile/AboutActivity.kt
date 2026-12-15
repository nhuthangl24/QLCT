package com.uth.cashie.controller.profile

import android.os.Bundle
import androidx.activity.compose.setContent
import com.uth.cashie.controller.BaseActivity
import com.uth.cashie.view.screen.AboutScreen
import com.uth.cashie.view.theme.CashieTheme

/**
 * Controller màn hình Giới thiệu ứng dụng.
 */
class AboutActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CashieTheme {
                AboutScreen(onBack = { finish() })
            }
        }
    }
}
