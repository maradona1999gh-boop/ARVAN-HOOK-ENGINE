
package com.arvan.hookengine

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val Space = Color(0xFF080B20)
private val Deep = Color(0xFF111633)
private val Purple = Color(0xFF9B55FF)
private val Blue = Color(0xFF328BFF)
private val Cyan = Color(0xFF29E5E5)
private val Gold = Color(0xFFFFCC67)
private val White = Color(0xFFF5F4FF)
private val Muted = Color(0xFFB5B9D2)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            CompositionLocalProvider(
                LocalLayoutDirection provides LayoutDirection.Rtl
            ) {
                ArvanApp()
            }
        }
    }
}

@Composable
fun ArvanApp() {
    var page by remember { mutableStateOf("home") }

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Purple,
            background = Space,
            surface = Deep
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xFF080B20),
                            Color(0xFF11112F),
                            Color(0xFF090D22)
                        )
                    )
                )
        ) {
            // فضاسازی پس زمینه
            Box(
                Modifier
                    .size(260.dp)
                    .offset(x = (-150).dp, y = 100.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Purple.copy(alpha = 0.19f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Box(
                Modifier
                    .size(240.dp)
                    .align(Alignment.BottomEnd)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                Blue.copy(alpha = 0.18f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
            ) {
                Spacer(Modifier.height(18.dp))
                Header()

                Spacer(Modifier.height(25.dp))

                when (page) {
                    "home" -> {
                        HeroSection()

                        Spacer(Modifier.height(25.dp))

                        SectionTitle(
                            "مرکز فرماندهی",
                            "تمام ابزارهای مهندسی قلاب در یکجا"
                        )

                        Spacer(Modifier.height(16.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            NeonCard(
                                "موتور تولید قلاب",
                                "ساخت قلاب تخصصی",
                                "✦",
                                Purple,
                                Modifier.weight(1f)
                            ) { page = "engine" }

                            NeonCard(
                                "آکادمی آموزش",
                                "یادگیری و پیشرفت",
                                "◈",
                                Blue,
                                Modifier.weight(1f)
                            ) { page = "academy" }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            NeonCard(
                                "بانک فرمول‌ها",
                                "الگوهای حرفه‌ای",
                                "✧",
                                Gold,
                                Modifier.weight(1f)
                            ) { page = "formulas" }

                            NeonCard(
                                "کارگاه کمپین",
                                "از قلاب تا فروش",
                                "⌘",
                                Cyan,
                                Modifier.weight(1f)
                            ) { page = "campaign" }
                        }

                        Spacer(Modifier.height(22.dp))
                        PremiumBanner()
                    }

                    "engine" -> HookEngine { page = "home" }

                    "academy" -> InfoPage(
                        "آکادمی آموزش",
                        "مسیر یادگیری مهندسی توجه",
                        listOf(
                            "روان‌شناسی توجه و اثرگذاری",
                            "شناخت عمیق آواتار مخاطب",
                            "استخراج دردها و خواسته‌ها",
                            "زاویه‌سازی خلاقانه",
                            "انواع قلاب و ساختار جمله",
                            "مهندسی قلاب‌های کمپینی",
                            "تحلیل و بهبود عملکرد"
                        )
                    ) { page = "home" }

                    "formulas" -> InfoPage(
                        "بانک فرمول‌ها",
                        "کتابخانه ساخت قلاب",
                        listOf(
                            "قلاب درد و مسئله پنهان",
                            "قلاب کنجکاوی و شکاف اطلاعاتی",
                            "قلاب تضاد و غافلگیری",
                            "قلاب داستانی",
                            "قلاب اشتباه رایج",
                            "قلاب آزمایش و تجربه",
                            "قلاب نتیجه و لذت"
                        )
                    ) { page = "home" }

                    "campaign" -> InfoPage(
                        "کارگاه کمپین",
                        "مهندسی مسیر تبدیل مخاطب",
                        listOf(
                            "بکوب: درد یا سؤال",
                            "امید: امکان حل مسئله",
                            "پل: معرفی مسیر",
                            "اقدام: دعوت به اقدام",
                            "طراحی زنجیره استوری",
                            "ساختار وارم‌آپ و فروش"
                        )
                    ) { page = "home" }
                }

                Spacer(Modifier.height(35.dp))
                Footer()
                Spacer(Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "ARVAN",
                    color = Gold,
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Black
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    "✦",
                    color = Purple,
                    fontSize = 20.sp
                )
            }
            Text(
                "HOOK ENGINE",
                color = White,
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 2.sp
            )
            Text(
                "CREATE • ANALYZE • GROW",
                color = Muted,
                fontSize = 8.sp,
                letterSpacing = 2.sp
            )
        }

        Box(
            modifier = Modifier
                .size(49.dp)
                .border(
                    1.dp,
                    Purple.copy(alpha = 0.7f),
                    RoundedCornerShape(17.dp)
                )
                .background(
                    Brush.linearGradient(
                        listOf(Deep, Purple.copy(alpha = 0.3f))
                    ),
                    RoundedCornerShape(17.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text("✧", color = Gold, fontSize = 27.sp)
        }
    }
}

@Composable
fun HeroSection() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF252052),
                        Color(0xFF151B43),
                        Color(0xFF102C54)
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(Purple, Blue, Cyan.copy(alpha = 0.5f))
                ),
                RoundedCornerShape(28.dp)
            )
            .padding(20.dp)
    ) {
        Column {
            Text(
                "✦  ARVAN INTELLIGENCE",
                color = Cyan,
                fontSize = 10.sp,
                letterSpacing = 2.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(13.dp))
            Text(
                "فرماندهی دنیای قلاب‌نویسی",
                color = White,
                fontSize = 22.sp,
                fontWeight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "اینجا توجه مخاطب مهندسی می‌شود.",
                color = Muted,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(19.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(8.dp)
                        .background(Cyan, RoundedCornerShape(50))
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "HOOK ENGINE READY",
                    color = Cyan,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}

@Composable
fun SectionTitle(title: String, subtitle: String) {
    Column {
        Text(
            title,
            color = White,
            fontSize = 21.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Spacer(Modifier.height(5.dp))
        Text(subtitle, color = Muted, fontSize = 11.sp)
    }
}

@Composable
fun NeonCard(
    title: String,
    subtitle: String,
    symbol: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .height(166.dp)
            .clip(RoundedCornerShape(23.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        accent.copy(alpha = 0.24f),
                        Color(0xFF171B39),
                        Color(0xFF10152B)
                    )
                )
            )
            .border(
                1.dp,
                Brush.linearGradient(
                    listOf(
                        accent.copy(alpha = 0.9f),
                        accent.copy(alpha = 0.15f)
                    )
                ),
                RoundedCornerShape(23.dp)
            )
            .clickable { onClick() }
            .padding(13.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(
                        Brush.radialGradient(
                            listOf(
                                accent.copy(alpha = 0.48f),
                                accent.copy(alpha = 0.08f)
                            )
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .border(
                        1.dp,
                        accent.copy(alpha = 0.7f),
                        RoundedCornerShape(16.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    symbol,
                    color = White,
                    fontSize = 27.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Column {
                Text(
                    title,
                    color = White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    subtitle,
                    color = Muted,
                    fontSize = 10.sp
                )
                Spacer(Modifier.height(7.dp))
                Text(
                    "ورود به بخش  ←",
                    color = accent,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PremiumBanner() {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        Color(0xFF39205C),
                        Color(0xFF172D54)
                    )
                )
            )
            .border(
                1.dp,
                Purple.copy(alpha = 0.5f),
                RoundedCornerShape(20.dp)
            )
            .padding(17.dp)
    ) {
        Column {
            Text(
                "✦  THINK DIFFERENTLY",
                color = Gold,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(8.dp))
            Text(
                "قلاب خوب فقط یک جمله نیست؛",
                color = White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "شروع یک مسیر متقاعدسازی است.",
                color = Muted,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun HookEngine(onBack: () -> Unit) {
    var product by remember { mutableStateOf("") }
    var audience by remember { mutableStateOf("") }
    var pain by remember { mutableStateOf("") }
    var desire by remember { mutableStateOf("") }
    var result by remember { mutableStateOf(listOf<String>()) }
    var error by remember { mutableStateOf(false) }

    PageTop("موتور تولید قلاب", "HOOK GENERATION SYSTEM", onBack)

    Spacer(Modifier.height(15.dp))

    Text(
        "اطلاعات کسب‌وکار و مخاطب را وارد کن.",
        color = Muted,
        fontSize = 13.sp
    )

    Spacer(Modifier.height(15.dp))

    InputField("محصول یا خدمت", product) { product = it }
    InputField("آواتار مخاطب", audience) { audience = it }
    InputField("درد اصلی مخاطب", pain) { pain = it }
    InputField("خواسته یا نتیجه مطلوب", desire) { desire = it }

    Spacer(Modifier.height(15.dp))

    Button(
        onClick = {
            error = product.isBlank() ||
                    audience.isBlank() ||
                    pain.isBlank()

            result = if (!error) {
                listOf(
                    "شاید مشکل $audience این نباشه که $product رو نداره؛ شاید هنوز راه حل «$pain» رو پیدا نکرده.",
                    "اگر $audience از «$pain» خسته شده، وقتشه یک مسیر متفاوت برای رسیدن به ${desire.ifBlank { "نتیجه بهتر" }} ببینه.",
                    "تصور کن بتونی بدون درگیری همیشگی با «$pain»، از $product برای رسیدن به نتیجه دلخواهت استفاده کنی."
                )
            } else emptyList()
        },
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = RoundedCornerShape(17.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = Purple,
            contentColor = White
        )
    ) {
        Text(
            "✦  تولید قلاب",
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }

    if (error) {
        Text(
            "محصول، مخاطب و درد مخاطب را وارد کن.",
            color = Color(0xFFFF7777),
            modifier = Modifier.padding(top = 8.dp)
        )
    }

    if (result.isNotEmpty()) {
        Spacer(Modifier.height(22.dp))
        Text(
            "نتایج تولیدشده",
            color = Gold,
            fontSize = 19.sp,
            fontWeight = FontWeight.Bold
        )

        result.forEachIndexed { index, hook ->
            ResultCard(index + 1, hook)
        }
    }
}

@Composable
fun InputField(
    label: String,
    value: String,
    onChange: (String) -> Unit
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        shape = RoundedCornerShape(15.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Purple,
            unfocusedBorderColor = Muted.copy(alpha = 0.4f),
            focusedLabelColor = Cyan,
            cursorColor = Cyan,
            focusedTextColor = White,
            unfocusedTextColor = White
        )
    )
}

@Composable
fun ResultCard(number: Int, hook: String) {
    Box(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 7.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(
                Brush.linearGradient(
                    listOf(
                        Color(0xFF25204B),
                        Color(0xFF151B38)
                    )
                )
            )
            .border(
                1.dp,
                Purple.copy(alpha = 0.5f),
                RoundedCornerShape(18.dp)
            )
            .padding(16.dp)
    ) {
        Column {
            Text(
                "HOOK 0$number",
                color = Gold,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(9.dp))
            Text(
                hook,
                color = White,
                fontSize = 14.sp,
                lineHeight = 25.sp
            )
        }
    }
}

@Composable
fun InfoPage(
    title: String,
    subtitle: String,
    items: List<String>,
    onBack: () -> Unit
) {
    PageTop(title, "ARVAN KNOWLEDGE CENTER", onBack)

    Spacer(Modifier.height(8.dp))
    Text(subtitle, color = Muted, fontSize = 13.sp)
    Spacer(Modifier.height(18.dp))

    items.forEachIndexed { index, item ->
        Box(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .clip(RoundedCornerShape(17.dp))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color(0xFF24204C),
                            Color(0xFF151B36)
                        )
                    )
                )
                .border(
                    1.dp,
                    Blue.copy(alpha = 0.35f),
                    RoundedCornerShape(17.dp)
                )
                .padding(17.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "%02d".format(index + 1),
                    color = Cyan,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(13.dp))
                Text(
                    item,
                    color = White,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun PageTop(title: String, subtitle: String, onBack: () -> Unit) {
    Column {
        TextButton(onClick = onBack) {
            Text("← بازگشت به مرکز فرماندهی", color = Cyan)
        }
        Text(
            title,
            color = White,
            fontSize = 23.sp,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            subtitle,
            color = Purple,
            fontSize = 9.sp,
            letterSpacing = 2.sp
        )
    }
}

@Composable
fun Footer() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("✦  ARVAN HOOK ENGINE  ✦", color = Gold, fontSize = 10.sp)
        Spacer(Modifier.height(5.dp))
        Text(
            "ENGINEER ATTENTION • CREATE IMPACT",
            color = Muted,
            fontSize = 8.sp,
            letterSpacing = 1.sp
        )
    }
}
