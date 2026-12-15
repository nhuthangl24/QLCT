package com.uth.cashie.util

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.core.view.WindowCompat
import com.google.android.material.appbar.AppBarLayout
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputLayout
import java.util.Locale

/**
 * Quản lý màu chủ đề và ngôn ngữ của app.
 */
object ThemeManager {

    private const val PREF_NAME    = "cashie_theme"
    private const val KEY_COLOR    = "theme_color"
    private const val KEY_LANGUAGE = "language"
    const val DEFAULT_COLOR        = "#10B981" // Emerald fintech mặc định
    const val DEFAULT_LANGUAGE     = "vi"

    /** Bảng 6 màu fintech hiện đại — mọi màu đều đảm bảo độ tương phản cao với chữ trắng */
    val THEME_COLORS = listOf(
        "#10B981", // Emerald Green
        "#2563EB", // Ocean Blue
        "#4F46E5", // Royal Indigo
        "#F59E0B", // Warm Amber
        "#E11D48", // Modern Rose
        "#1E293B", // Obsidian Slate
    )

    private lateinit var prefs: SharedPreferences

    fun init(context: Context) {
        prefs = context.applicationContext
            .getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        // Migrate các màu cũ không còn hỗ trợ (như #F5F5F5 làm mất tương phản chữ trắng)
        val saved = prefs.getString(KEY_COLOR, DEFAULT_COLOR) ?: DEFAULT_COLOR
        if (saved.equals("#F5F5F5", ignoreCase = true) || saved.equals("#22CC00", ignoreCase = true)) {
            prefs.edit().putString(KEY_COLOR, DEFAULT_COLOR).apply()
        }
    }

    private fun getPrefs(context: Context): SharedPreferences {
        if (!::prefs.isInitialized) {
            prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        }
        return prefs
    }

    fun wrapContext(context: Context): Context {
        val lang = getPrefs(context).getString(KEY_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    // ── Màu ──────────────────────────────────────────────────────────────────

    fun getThemeColor(): String =
        prefs.getString(KEY_COLOR, DEFAULT_COLOR) ?: DEFAULT_COLOR

    fun setThemeColor(hexColor: String) {
        prefs.edit().putString(KEY_COLOR, hexColor).apply()
    }

    fun getThemeColorInt(): Int = runCatching {
        Color.parseColor(getThemeColor())
    }.getOrDefault(Color.parseColor(DEFAULT_COLOR))

    fun getContainerColor(): Int {
        val base = getThemeColorInt()
        return Color.argb(30, Color.red(base), Color.green(base), Color.blue(base))
    }

    fun getSolidContainerColor(): Int {
        val base = getThemeColorInt()
        val alpha = 0.12f
        return Color.rgb(
            (Color.red(base) * alpha + 255 * (1 - alpha)).toInt().coerceIn(0, 255),
            (Color.green(base) * alpha + 255 * (1 - alpha)).toInt().coerceIn(0, 255),
            (Color.blue(base) * alpha + 255 * (1 - alpha)).toInt().coerceIn(0, 255)
        )
    }

    fun getOnThemeColor(): Int =
        if (isColorLight(getThemeColorInt())) Color.parseColor("#111827") else Color.WHITE

    fun getDarkColor(): Int {
        val base = getThemeColorInt()
        val factor = 0.72f
        return Color.rgb(
            (Color.red(base) * factor).toInt().coerceIn(0, 255),
            (Color.green(base) * factor).toInt().coerceIn(0, 255),
            (Color.blue(base) * factor).toInt().coerceIn(0, 255)
        )
    }

    private fun getLightColor(): Int {
        val base = getThemeColorInt()
        val factor = 1.18f
        return Color.rgb(
            (Color.red(base) * factor).toInt().coerceIn(0, 255),
            (Color.green(base) * factor).toInt().coerceIn(0, 255),
            (Color.blue(base) * factor).toInt().coerceIn(0, 255)
        )
    }

    // ── Ngôn ngữ ─────────────────────────────────────────────────────────────

    fun getLanguage(): String =
        prefs.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE

    fun setLanguage(lang: String) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
    }

    // ── Apply lên View ────────────────────────────────────────────────────────

    fun applyLightStatusBar(activity: Activity, color: Int = Color.WHITE) {
        activity.window.statusBarColor = color
        WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            .isAppearanceLightStatusBars = isColorLight(color)
    }

    fun applyToAppBar(appBar: AppBarLayout) {
        appBar.setBackgroundColor(getThemeColorInt())
    }

    fun applyThemeToWindow(
        activity: Activity,
        appBar: AppBarLayout,
        toolbarTitle: TextView? = null,
        toolbarBack: ImageButton? = null
    ) {
        val color = getThemeColorInt()
        appBar.setBackgroundColor(color)
        activity.window.statusBarColor = color

        val isLight = isColorLight(color)
        WindowCompat.getInsetsController(activity.window, activity.window.decorView)
            .isAppearanceLightStatusBars = isLight

        val onColor = if (isLight) Color.parseColor("#111827") else Color.WHITE
        toolbarTitle?.setTextColor(onColor)
        toolbarBack?.setColorFilter(onColor)
    }

    private fun isColorLight(color: Int): Boolean {
        val r = Color.red(color) / 255.0
        val g = Color.green(color) / 255.0
        val b = Color.blue(color) / 255.0
        val luminance = 0.2126 * r + 0.7152 * g + 0.0722 * b
        return luminance > 0.55
    }

    fun applyToTextInput(til: TextInputLayout) {
        val colorInt = getThemeColorInt()
        val colorList = ColorStateList.valueOf(colorInt)
        val strokeStateList = ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_focused),
                intArrayOf(-android.R.attr.state_focused)
            ),
            intArrayOf(colorInt, Color.parseColor("#D1D5DB"))
        )
        til.setBoxStrokeColorStateList(strokeStateList)
        til.hintTextColor = colorList
        til.defaultHintTextColor = ColorStateList(
            arrayOf(
                intArrayOf(android.R.attr.state_focused),
                intArrayOf()
            ),
            intArrayOf(colorInt, Color.parseColor("#6B7280"))
        )
    }

    fun applyToButton(button: View) {
        val colorInt = getThemeColorInt()
        val colorList = ColorStateList.valueOf(colorInt)
        val bg = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            setColor(colorInt)
            cornerRadius = 14f * button.resources.displayMetrics.density
        }
        button.background = bg
        if (button is MaterialButton) {
            button.backgroundTintList = colorList
        } else if (button is android.widget.Button) {
            button.backgroundTintList = colorList
        }
    }

    fun applyToGradientCard(view: View) {
        val dark  = getDarkColor()
        val main  = getThemeColorInt()
        val light = getLightColor()
        val grad = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(dark, main, light)
        ).apply {
            cornerRadius = 24f * view.resources.displayMetrics.density
        }
        view.background = grad
    }
}
