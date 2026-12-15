package com.uth.cashie

import android.app.Application
import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.uth.cashie.model.repository.SessionManager
import com.uth.cashie.util.ThemeManager

/**
 * Application class – khởi tạo Firebase, SessionManager và ThemeManager khi app khởi động.
 */
class CashieApp : Application() {

    override fun attachBaseContext(base: Context) {
        super.attachBaseContext(ThemeManager.wrapContext(base))
    }

    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)

        // Bật offline cache của Firestore để app vẫn mượt khi mạng chập chờn
        val firestoreSettings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        FirebaseFirestore.getInstance().firestoreSettings = firestoreSettings

        SessionManager.init(this)
        ThemeManager.init(this)
    }
}
