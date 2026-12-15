package com.uth.cashie.view.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.uth.cashie.util.ThemeManager

object CashieColors {
    val BgScreen = Color(0xFFF5F7FA)
    val BgCard = Color(0xFFFFFFFF)
    val BgSubtle = Color(0xFFF1F5F9)
    val Divider = Color(0xFFE5E7EB)
    val CardStroke = Color(0xFFECEFF3)
    val TextPrimary = Color(0xFF111827)
    val TextMuted = Color(0xFF6B7280)
    val TextHint = Color(0xFF9CA3AF)
    val IncomeGreen = Color(0xFF10B981)
    val ExpenseRed = Color(0xFFEF4444)
    val ExpenseContainer = Color(0xFFFEF2F2)
    val ExpenseTrack = Color(0xFFFEE2E2)
}

fun gradientCardBrush(themeColor: Color): Brush = Brush.linearGradient(
    colors = listOf(
        ThemeManager.getDarkComposeColor(themeColor),
        themeColor,
        ThemeManager.getLightComposeColor(themeColor)
    )
)

@Composable
fun CashieTheme(content: @Composable () -> Unit) {
    val hex = ThemeManager.themeColorState.value
    val primary = ThemeManager.parseComposeColor(hex)
    val onPrimary = ThemeManager.getOnThemeComposeColor(primary)
    val primaryContainer = ThemeManager.getSolidContainerColor(primary)

    val colorScheme = lightColorScheme(
        primary = primary,
        onPrimary = onPrimary,
        primaryContainer = primaryContainer,
        onPrimaryContainer = primary,
        secondary = ThemeManager.getDarkComposeColor(primary),
        onSecondary = Color.White,
        background = CashieColors.BgScreen,
        onBackground = CashieColors.TextPrimary,
        surface = CashieColors.BgCard,
        onSurface = CashieColors.TextPrimary,
        surfaceVariant = CashieColors.BgSubtle,
        onSurfaceVariant = CashieColors.TextMuted,
        outline = CashieColors.Divider,
        error = CashieColors.ExpenseRed
    )

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
