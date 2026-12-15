package com.uth.cashie.controller

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import com.uth.cashie.controller.auth.LoginActivity
import com.uth.cashie.controller.transaction.MainActivity
import com.uth.cashie.databinding.ActivitySplashBinding
import com.uth.cashie.model.repository.SessionManager

class SplashActivity : BaseActivity() {

    private lateinit var binding: ActivitySplashBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        SessionManager.init(this)

        Handler(Looper.getMainLooper()).postDelayed({
            if (SessionManager.isRememberLogin() && SessionManager.isLoggedIn()) {
                startActivity(Intent(this, MainActivity::class.java))
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
            }
            finish()
        }, 1500)
    }
}
