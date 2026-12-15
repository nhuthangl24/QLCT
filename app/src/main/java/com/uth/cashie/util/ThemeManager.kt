package com.uth.cashie.util

import android.content.Context
import android.content.SharedPreferences
import android.content.res.Configuration
import android.graphics.Color as AndroidColor
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import java.util.Locale

/**
 * Quản lý màu chủ đạo & ngôn ngữ (thuần Kotlin + Compose State).
 */
object ThemeManager {

    private const val PREFS_NAME = "cashie_theme"
    private const val KEY_THEME_COLOR = "theme_color"
    private const val KEY_LANGUAGE = "language"

    const val DEFAULT_COLOR = "#10B981"
    const val DEFAULT_LANGUAGE = "vi"

    val THEME_COLORS = listOf(
        "#10B981", // Emerald (mặc định)
        "#2563EB", // Ocean Blue
        "#4F46E5", // Royal Indigo
        "#F59E0B", // Warm Amber
        "#E11D48", // Modern Rose
        "#1E293B"  // Obsidian Slate
    )

    private var prefs: SharedPreferences? = null

    private val _themeColorState = mutableStateOf(DEFAULT_COLOR)
    val themeColorState: State<String> get() = _themeColorState

    private val _languageState = mutableStateOf(DEFAULT_LANGUAGE)
    val languageState: State<String> get() = _languageState

    fun init(context: Context) {
        val p = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = p
        var saved = p.getString(KEY_THEME_COLOR, DEFAULT_COLOR) ?: DEFAULT_COLOR
        if (saved == "#F5F5F5" || saved == "#22CC00") {
            saved = DEFAULT_COLOR
            p.edit().putString(KEY_THEME_COLOR, saved).apply()
        }
        _themeColorState.value = saved
        _languageState.value = p.getString(KEY_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE
    }

    fun wrapContext(context: Context): Context {
        val lang = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LANGUAGE, DEFAULT_LANGUAGE) ?: DEFAULT_LANGUAGE
        val locale = Locale(lang)
        Locale.setDefault(locale)
        val config = Configuration(context.resources.configuration)
        config.setLocale(locale)
        return context.createConfigurationContext(config)
    }

    fun getThemeColor(): String = _themeColorState.value

    fun setThemeColor(hexColor: String) {
        val safe = if (hexColor.isBlank()) DEFAULT_COLOR else hexColor
        _themeColorState.value = safe
        prefs?.edit()?.putString(KEY_THEME_COLOR, safe)?.apply()
    }

    fun getLanguage(): String = _languageState.value

    fun setLanguage(lang: String) {
        val safe = if (lang == "en") "en" else "vi"
        _languageState.value = safe
        prefs?.edit()?.putString(KEY_LANGUAGE, safe)?.apply()
    }

    fun parseColorInt(hex: String, fallback: Int = AndroidColor.parseColor(DEFAULT_COLOR)): Int =
        runCatching { AndroidColor.parseColor(hex) }.getOrDefault(fallback)

    fun parseComposeColor(hex: String, fallback: Color = Color(0xFF10B981)): Color =
        runCatching { Color(AndroidColor.parseColor(hex)) }.getOrDefault(fallback)

    fun getThemeColorInt(): Int = parseColorInt(getThemeColor())

    fun getThemeComposeColor(): Color = parseComposeColor(getThemeColor())

    fun getDarkComposeColor(base: Color = getThemeComposeColor()): Color = Color(
        red = (base.red * 0.72f).coerceIn(0f, 1f),
        green = (base.green * 0.72f).coerceIn(0f, 1f),
        blue = (base.blue * 0.72f).coerceIn(0f, 1f),
        alpha = 1f
    )

    fun getLightComposeColor(base: Color = getThemeComposeColor()): Color = Color(
        red = (base.red * 1.18f).coerceIn(0f, 1f),
        green = (base.green * 1.18f).coerceIn(0f, 1f),
        blue = (base.blue * 1.18f).coerceIn(0f, 1f),
        alpha = 1f
    )

    fun getSolidContainerColor(base: Color = getThemeComposeColor()): Color = Color(
        red = base.red * 0.12f + 0.88f,
        green = base.green * 0.12f + 0.88f,
        blue = base.blue * 0.12f + 0.88f,
        alpha = 1f
    )

    fun getOnThemeComposeColor(base: Color = getThemeComposeColor()): Color {
        val lum = 0.299f * base.red + 0.587f * base.green + 0.114f * base.blue
        return if (lum > 0.55f) Color(0xFF111827) else Color.White
    }
}
