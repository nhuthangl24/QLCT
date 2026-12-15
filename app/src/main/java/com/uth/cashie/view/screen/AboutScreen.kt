package com.uth.cashie.view.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uth.cashie.util.AppStrings
import com.uth.cashie.util.ThemeManager
import com.uth.cashie.view.components.BackTopBar
import com.uth.cashie.view.theme.CashieColors
import com.uth.cashie.view.theme.gradientCardBrush

@Composable
fun AboutScreen(onBack: () -> Unit) {
    val strings = AppStrings.current()
    val themeColor = MaterialTheme.colorScheme.primary
    val containerColor = ThemeManager.getSolidContainerColor(themeColor)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CashieColors.BgScreen)
    ) {
        BackTopBar(title = strings.aboutTitle, onBack = onBack, filledTheme = true)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(gradientCardBrush(themeColor))
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .size(84.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FFFFFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("💰", fontSize = 36.sp)
                    }
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "QLCT · Cashie",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = strings.aboutTagline,
                        fontSize = 13.sp,
                        color = Color(0xDDFFFFFF),
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(14.dp))
                    Surface(shape = RoundedCornerShape(28.dp), color = Color(0xEEFFFFFF)) {
                        Text(
                            text = strings.aboutBadge,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = themeColor,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = CashieColors.BgCard,
                border = BorderStroke(1.dp, CashieColors.Divider)
            ) {
                Column(modifier = Modifier.fillMaxWidth().padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(containerColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📖", fontSize = 16.sp)
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = strings.aboutSectionCourse,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CashieColors.TextPrimary
                        )
                    }
                    Spacer(Modifier.height(14.dp))
                    AboutInfoRow(strings.aboutLabelSubject, strings.aboutValueSubject)
                    AboutInfoRow(strings.aboutLabelStudent, "Lưu Như Thắng — 22NS066", valueColor = themeColor)
                    AboutInfoRow(strings.aboutLabelUniversity, strings.aboutValueUniversity)
                    AboutInfoRow(strings.aboutLabelTech, strings.aboutValueTech)
                }
            }

            Spacer(Modifier.height(6.dp))
            Text(
                text = "Phiên bản 1.2.5  ·  © 2026 Lưu Như Thắng (22NS066)",
                fontSize = 12.sp,
                color = CashieColors.TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun AboutInfoRow(
    label: String,
    value: String,
    valueColor: Color = CashieColors.TextPrimary
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        verticalAlignment = Alignment.Top
    ) {
        Text(label, fontSize = 13.sp, color = CashieColors.TextMuted, modifier = Modifier.width(105.dp))
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = valueColor)
    }
}
