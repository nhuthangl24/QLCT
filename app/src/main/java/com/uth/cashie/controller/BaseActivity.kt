package com.uth.cashie.controller

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.uth.cashie.util.ThemeManager

abstract class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(ThemeManager.wrapContext(newBase))
    }
}
