package com.uth.cashie.view.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.util.AppStrings
import com.uth.cashie.view.theme.CashieColors
import com.uth.cashie.view.theme.gradientCardBrush

@Composable
fun SplashScreen() {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(116.dp)
                .clip(CircleShape)
                .background(gradientCardBrush(themeColor)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.AccountBalanceWallet,
                contentDescription = strings.appName,
                tint = Color.White,
                modifier = Modifier.size(58.dp)
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = strings.appName,
            fontSize = 30.sp,
            fontWeight = FontWeight.Bold,
            color = CashieColors.TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = strings.splashSubtitle,
            fontSize = 13.sp,
            color = CashieColors.TextMuted
        )
        Spacer(Modifier.height(40.dp))
        CircularProgressIndicator(
            color = themeColor,
            strokeWidth = 3.dp,
            modifier = Modifier.size(34.dp)
        )
    }
}
