
package com.arvan.hookengine

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.CompositionLocalProvider

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(
                androidx.compose.ui.platform.LocalLayoutDirection provides
                    LayoutDirection.Rtl
            ) {
                ArvanApp()
            }
        }
    }
}

@Composable
fun ArvanApp() {
    val backgroundColor = Color(0xFF10121B)
    val gold = Color(0xFFE5B84B)

    MaterialTheme {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = backgroundColor
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Spacer(modifier = Modifier.height(35.dp))

                Text(
                    text = "ARVAN",
                    color = gold,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "HOOK ENGINE",
                    color = Color.White,
                    fontSize = 30.sp,
                    fontWeight = FontWeight.ExtraBold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "موتور تخصصی مهندسی قلاب",
                    color = Color.LightGray,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(35.dp))

                Text(
                    text = "مرکز فرماندهی",
                    color = Color.White,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(20.dp))

                DashboardCard("موتور تولید قلاب", "تولید قلاب‌های تخصصی با سطح Expert")
                DashboardCard("آکادمی آموزش", "یادگیری علم توجه و مهندسی قلاب")
                DashboardCard("بانک فرمول‌ها", "دسترسی به الگوها و ساختارهای حرفه‌ای")
                DashboardCard("کارگاه کمپین", "اتصال قلاب‌ها به سناریوی کمپین")
            }
        }
    }
}

@Composable
fun DashboardCard(title: String, description: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 13.dp),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFF202433)
        )
    ) {
        Column(modifier = Modifier.padding(19.dp)) {
            Text(
                text = title,
                color = Color(0xFFE5B84B),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(7.dp))
            Text(
                text = description,
                color = Color.LightGray,
                fontSize = 13.sp
            )
        }
    }
}
