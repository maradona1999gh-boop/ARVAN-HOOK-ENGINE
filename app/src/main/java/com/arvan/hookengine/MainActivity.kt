package com.arvan.hookengine

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.*
import kotlin.math.roundToInt

private val Space = Color(0xFF080B20)
private val Panel = Color(0xFF171D3D)
private val Purple = Color(0xFF9B55FF)
private val Blue = Color(0xFF328BFF)
private val Cyan = Color(0xFF29E5E5)
private val Gold = Color(0xFFFFCC67)
private val White = Color(0xFFF5F4FF)
private val Muted = Color(0xFFB5B9D2)
private val LightBg = Color(0xFFF1F2FA)
private val LightPanel = Color(0xFFFFFFFF)
private val LightText = Color(0xFF171A32)
private val LightMuted = Color(0xFF656B83)

data class Lesson(val title: String, val goal: String, val body: String, val example: String, val exercise: String)
data class Formula(val title: String, val structure: String, val use: String, val example: String)
private data class HookResult(val text: String, val angle: String, val score: Int, val originality: Int)

val legacyLessons = listOf(
 Lesson("روان‌شناسی توجه و اثرگذاری","چرا مخاطب مکث می‌کند","مخاطب در شروع محتوا دنبال یک دلیل شخصی برای ادامه‌دادن است. شروع مؤثر به مسئله، خواسته یا تجربه‌ای وصل می‌شود که برای او مهم است. توجه با اغراق ساخته نمی‌شود؛ با ارتباط و تازگی ساخته می‌شود.","به‌جای «می‌خوای فروشت رو زیاد کنی؟» بگو: «چرا بعضی مشتری‌ها تا مرحله پرداخت می‌رسن اما ناگهان ناپدید می‌شن؟»","سه موقعیت واقعی بنویس که مخاطب هنگام خرید محصولت در آن مکث می‌کند."),
 Lesson("شناخت عمیق آواتار مخاطب","مخاطب را فراتر از سن و جنسیت بشناس","آواتار یعنی فردی با موقعیت، هدف، ترس، تجربه قبلی، مانع و زبان مشخص. به‌جای «صاحبان پیج»، موقعیت رفتاری تعریف کن.","«فروشنده‌ای که هر روز استوری می‌گذارد اما بیشتر سفارش‌ها فقط از تخفیف می‌آیند» یک آواتار قابل استفاده است.","یک مخاطب را در یک روز کاری واقعی توصیف کن."),
 Lesson("استخراج دردهای آشکار و پنهان","از شکایت سطحی به ریشه مسئله برس","درد آشکار چیزی است که مخاطب بیان می‌کند؛ درد پنهان پیامد احساسی یا عملی آن است. با پرسش «این مشکل چه چیزی را از او می‌گیرد؟» به ریشه نزدیک شو. درد را از تجربه مشتری استخراج کن.","درد آشکار: بازدید استوری کم است. پیامد: فروشنده نمی‌داند تلاش روزانه‌اش به سفارش تبدیل می‌شود یا نه.","برای یک محصول پنج درد و پیامد واقعی هرکدام را بنویس."),
 Lesson("استخراج خواسته و نتیجه مطلوب","نتیجه‌ای را بفروش که مخاطب واقعاً می‌خواهد","خواسته فقط ویژگی محصول نیست. مخاطب ممکن است محصولی بخواهد تا زمان آزاد کند، ریسک را کم کند یا کارش را ساده‌تر کند. خواسته را قابل مشاهده بنویس.","به‌جای «آموزش کامل تولید محتوا»، بگو: «بدانی فردا چه استوری‌ای منتشر کنی که به سؤال مشتری جواب بدهد.»","سه نتیجه ملموس بعد از استفاده از محصول بنویس."),
 Lesson("زاویه‌سازی خلاقانه","یک مسئله را از نگاه غیرمنتظره ببین","زاویه برداشت تازه‌ای از مسئله است؛ نه عوض‌کردن چند کلمه. از تضاد، علت پنهان، هزینه نادیده‌گرفته‌شده، نشانه غیرعادی و باور اشتباه استفاده کن.","زاویه تازه: «شاید مشکل کمبود محتوا نیست؛ شاید هر روز همان سؤال بی‌جواب مشتری را تکرار می‌کنی.»","برای یک درد پنج زاویه متفاوت بنویس."),
 Lesson("قلاب درد و مسئله","درد را ملموس کن، نه کلیشه‌ای","قلاب درد باید موقعیت، اصطکاک یا پیامد مشخصی نشان دهد. از عبارت‌های کلی فاصله بگیر. جزئیات کوچک زندگی مخاطب حس واقعی‌بودن می‌سازند.","«سه بار قیمت رو برای مشتری فرستادی؛ هر سه بار پیام رو دید و دیگه جواب نداد؟»","یک درد کلیشه‌ای را به سه موقعیت قابل تصور تبدیل کن."),
 Lesson("قلاب کنجکاوی و شکاف اطلاعاتی","سؤال مشخصی بساز که پاسخ آن ارزشمند باشد","کنجکاوی زمانی شکل می‌گیرد که مخاطب یک فاصله اطلاعاتی معنادار ببیند. سؤال مبهم یا وعده توخالی کافی نیست. سرنخ بده و پاسخ را در ادامه محتوا ارائه کن.","«یک جمله در توضیحات محصولت هست که ممکنه مشتری رو قبل از پرسیدن قیمت منصرف کنه؛ کدوم جمله؟»","سه سؤال بنویس که پاسخشان در ادامه محتوا داده شود."),
 Lesson("قلاب تضاد و غافلگیری","باور رایج را با دلیل به چالش بکش","تضاد زمانی مؤثر است که دو برداشت متفاوت کنار هم قرار بگیرند و مخاطب دلیل تفاوت را بخواهد. صرفاً خلاف‌گویی نکن؛ توضیح مستند لازم است.","«بیشتر استوری گذاشتن همیشه به معنی فروش بیشتر نیست؛ گاهی فقط خستگی مخاطب رو بیشتر می‌کنه.»","یک توصیه رایج را پیدا کن و یک استثنای واقعی برای آن بنویس."),
 Lesson("قلاب داستانی و همزادپنداری","مخاطب را وارد یک لحظه واقعی کن","داستان را از لحظه‌ای شروع کن که تنش یا تصمیم وجود دارد. جزئیات صحنه، زمان، گفت‌وگو و انتخاب شخصیت به همزادپنداری کمک می‌کنند.","«ساعت یازده شب بود؛ سفارش فردا هنوز آماده نبود و تازه فهمیدم ابزار اشتباهی انتخاب کرده‌ام.»","یک تجربه واقعی مشتری را در سه جمله روایت کن."),
 Lesson("مهندسی جمله و زبان طبیعی","جمله را کوتاه، روشن و گفتاری کن","قلاب باید با صدای طبیعی گفته شود. یک جمله را با چند ایده سنگین نکن. کلمات تخصصی را فقط وقتی استفاده کن که آواتار آن‌ها را می‌شناسد.","نسخه سنگین: «بهینه‌سازی فرآیند تبدیل». نسخه طبیعی: «چطور کاری کنیم کسی که سؤال می‌پرسه راحت‌تر سفارش بده؟»","یک قلاب رسمی را مثل گفت‌وگو با دوستت بازنویسی کن."),
 Lesson("ضدکلیشه و اصالت","از الگو استفاده کن، نه از جمله آماده","عبارت‌هایی مثل «فقط افراد باهوش می‌دانند» یا «این راز را هیچ‌کس نمی‌گوید» بدون دلیل اعتماد را کم می‌کنند. اصالت از جزئیات واقعی و زاویه مشخص می‌آید.","به‌جای «این اشتباه نابودت می‌کنه»، بگو: «وقتی مشتری هنوز تفاوت دو مدل رو نفهمیده، فرستادن لینک پرداخت معمولاً زوده.»","سه شروع کلیشه‌ای را با مشاهده واقعی جایگزین کن."),
 Lesson("قلاب در زنجیره کمپین","شروع را به مسیر متقاعدسازی وصل کن","قلاب روز اول نباید وعده‌ای بدهد که روزهای بعد رها شود. هر روز یک باور، مانع یا سؤال را جلو می‌برد. بکوب مسئله را روشن می‌کند، امید امکان حل را نشان می‌دهد، پل مسیر را معرفی می‌کند و CTA اقدام بعدی را مشخص می‌کند.","روز اول مسئله؛ روز دوم مانع ذهنی؛ روز سوم راه اصلاح؛ روز چهارم نمونه و اعتماد؛ روز پنجم پیشنهاد و رفع ابهام.","برای محصولت یک زنجیره چهارروزه بنویس."),
 Lesson("تحلیل عملکرد و بهبود","قلاب را با داده واقعی اصلاح کن","بازدید به‌تنهایی معیار کافی نیست. نرخ نگهداشت، پاسخ، کلیک، دایرکت و تبدیل را کنار هم ببین. یک متغیر را در هر آزمایش تغییر بده. امتیاز داخلی موتور پیش‌بینی قطعی فروش نیست.","اگر شروعی بازدید خوبی دارد اما پاسخ کمی می‌گیرد، شاید کنجکاوی ساخته ولی دعوت یا ارتباط کافی نداشته است.","برای سه استوری اخیر بازدید، پاسخ و اقدام را ثبت کن.")
)

val legacyFormulas = listOf(
 Formula("درد + پیامد پنهان","وقتی [موقعیت واقعی] اتفاق می‌افتد، [پیامد ناخواسته] را تجربه می‌کنی؟","برای مخاطبی که مسئله را می‌شناسد اما هزینه ادامه آن را کامل ندیده است.","وقتی مشتری فقط قیمت می‌پرسه و می‌ره، شاید مسئله فقط قیمت نباشه؛ شاید هنوز دلیل انتخاب تو رو ندیده."),
 Formula("کنجکاوی با سرنخ","یک [جزئیات مشخص] وجود دارد که باعث [نتیجه] می‌شود؛ آن چیست؟","وقتی پاسخ در ادامه محتوا ارائه می‌شود و سرنخ واقعی داری.","یک بخش از صفحه محصولت هست که قبل از دایرکت، اعتماد مشتری رو کم می‌کنه؛ کجاست؟"),
 Formula("باور رایج + تضاد","همه فکر می‌کنند [باور رایج]؛ اما در موقعیت [شرط واقعی]، [برداشت دقیق‌تر].","برای اصلاح یک باور اشتباه با توضیح و مثال معتبر.","همیشه استوری بیشتر جواب نمی‌ده؛ وقتی پیام هر روز تکراریه، تعداد بیشتر فقط تکرار رو زیاد می‌کنه."),
 Formula("شروع از لحظه داستان","ساعت/روز [زمان] بود؛ [اتفاق ملموس] و من تازه فهمیدم [کشف].","برای روایت تجربه واقعی، کیس مشتری و محتوای همزادپندارانه.","ساعت تحویل سفارش بود؛ بسته‌بندی آماده بود اما یک قطعه کوچک نبود و کل ارسال عقب افتاد."),
 Formula("اشتباه + هزینه","اگر هنگام [کار مشخص] این اشتباه را انجام بدهی، [هزینه واقعی] را می‌پردازی.","برای آموزش، هشدار و نشان‌دادن هزینه یک رفتار قابل اصلاح.","اگر قبل از فهمیدن نیاز مشتری فقط کاتالوگ بفرستی، ممکنه مکالمه رو خودت متوقف کنی."),
 Formula("نشانه غیرمنتظره","اگر [نشانه مشخص] را می‌بینی، شاید علت اصلی [فرض متفاوت] باشد.","برای مطرح‌کردن علت پنهان بدون ادعای قطعی.","اگر مخاطب استوری رو می‌بینه اما دایرکت نمی‌ده، شاید هنوز سؤال اصلیش بی‌جواب مونده."),
 Formula("قبل و بعد ملموس","از [وضعیت فعلی قابل مشاهده] به [نتیجه ملموس]؛ با تغییر [عامل مشخص].","برای نمایش نتیجه واقعی و قابل اثبات؛ نه وعده تضمینی.","از توضیح‌های پراکنده به یک پاسخ روشن برای سؤال‌های پرتکرار مشتری؛ با مرتب‌کردن محتوای محصول."),
 Formula("سؤال انتخابی","وقتی بین [گزینه الف] و [گزینه ب] گیر می‌کنی، کدام معیار باید تصمیم را روشن کند؟","برای آموزش تصمیم‌گیری و درگیرکردن مخاطب در انتخاب.","برای خرید کفش دویدن، ظاهر مهم‌تره یا ثبات پا در مسیر؟ معیار درست به نوع استفاده بستگی داره."),
 Formula("هزینه پنهان تعویق","عقب‌انداختن [اقدام] فقط [هزینه ظاهری] نیست؛ ممکن است [پیامد واقعی] را هم بسازد.","برای فوریت منطقی، فقط وقتی پیامد قابل دفاع است.","عقب‌انداختن پاسخ به مشتری فقط یک پیام بی‌جواب نیست؛ ممکنه فرصت فهمیدن دلیل تردیدش رو هم از دست بدی."),
 Formula("آزمایش و مشاهده","برای [مدت/تعداد]، [روش] را امتحان کردم؛ چیزی که دیدم [مشاهده واقعی] بود.","برای محتوای تجربه‌محور؛ نتیجه باید واقعی و قابل تکرار باشد.","در سه استوری، یک بار ویژگی محصول و یک بار کاربرد واقعی رو توضیح دادم؛ تفاوت پاسخ‌ها ارزش بررسی داشت.")
)
private val campaignDays = listOf("روز ۱ | بکوب: مسئله و درد","روز ۲ | امید: امکان تغییر","روز ۳ | پل: معرفی مسیر","روز ۴ | اعتماد و اثبات","روز ۵ | رفع ابهام و آماده‌سازی خرید","روز ۶ | فروش و اقدام")

class MainActivity : ComponentActivity() {
 override fun onCreate(savedInstanceState: Bundle?) {
  super.onCreate(savedInstanceState)
  setContent { CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) { ArvanApp() } }
 }
}

@Composable
private fun ArvanApp() {
 val context = LocalContext.current
 val prefs = remember { context.getSharedPreferences("arvan_engine", Context.MODE_PRIVATE) }
 var page by remember { mutableStateOf("home") }
 var light by remember { mutableStateOf(prefs.getBoolean("light_mode", false)) }
 var lessonIndex by remember { mutableIntStateOf(-1) }
 var formulaIndex by remember { mutableIntStateOf(-1) }
 var completed by remember { mutableStateOf(prefs.getStringSet("completed_lessons", emptySet())?.toSet() ?: emptySet()) }
 var history by remember { mutableStateOf(prefs.getString("hook_history", "") ?: "") }
 // Handle the Android system Back button according to the in-app navigation stack.
 // Detail screens return to their parent section; top-level sections return home.
 BackHandler(enabled = page != "home" || lessonIndex >= 0 || formulaIndex >= 0) {
  when {
   lessonIndex >= 0 -> lessonIndex = -1
   formulaIndex >= 0 -> formulaIndex = -1
   page != "home" -> page = "home"
  }
 }
 val panel = if (light) LightPanel else Panel
 val ink = if (light) LightText else White
 val muted = if (light) LightMuted else Muted
 MaterialTheme(colorScheme = if (light) lightColorScheme(primary = Purple, background = LightBg, surface = panel) else darkColorScheme(primary = Purple, background = Space, surface = panel)) {
  Box(Modifier.fillMaxSize().background(Brush.verticalGradient(if (light) listOf(Color(0xFFF7F7FF), LightBg) else listOf(Color(0xFF050817), Color(0xFF10112D), Color(0xFF070B1D))))) {
   if (!light) {
    Canvas(Modifier.fillMaxSize()) {
     drawCircle(Brush.radialGradient(listOf(Purple.copy(alpha=.19f), Color.Transparent)),radius=230.dp.toPx(),center=androidx.compose.ui.geometry.Offset(size.width*.94f,size.height*.12f))
     drawCircle(Brush.radialGradient(listOf(Cyan.copy(alpha=.11f), Color.Transparent)),radius=190.dp.toPx(),center=androidx.compose.ui.geometry.Offset(size.width*.02f,size.height*.48f))
     drawCircle(Brush.radialGradient(listOf(Blue.copy(alpha=.12f), Color.Transparent)),radius=250.dp.toPx(),center=androidx.compose.ui.geometry.Offset(size.width*.88f,size.height*.83f))
    }
   }
   Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 17.dp)) {
    Spacer(Modifier.height(18.dp))
    Header(light, ink, muted) { light = !light; prefs.edit().putBoolean("light_mode", light).apply() }
    Spacer(Modifier.height(18.dp))
    when (page) {
     "home" -> HomePage(panel, ink, muted, completed.size, history.lineSequence().count { it.isNotBlank() }) { page = it }
     "engine" -> HookEngine(panel, ink, muted, history, onSave = { value ->
      val updated = (value + "\n" + history).lineSequence().filter { it.isNotBlank() }.distinct().take(80).joinToString("\n")
      history = updated
      prefs.edit().putString("hook_history", updated).apply()
     }, onBack = { page = "home" })
     "academy" -> if (lessonIndex >= 0) LessonDetail(lessons[lessonIndex], lessonIndex, panel, ink, muted, completed.contains(lessonIndex.toString()), complete = {
      completed = completed + lessonIndex.toString()
      prefs.edit().putStringSet("completed_lessons", completed).apply()
     }, back = { lessonIndex = -1 }) else AcademyPage(panel, ink, muted, completed, { lessonIndex = it }, { page = "home" })
     "formulas" -> if (formulaIndex >= 0) FormulaDetail(formulas[formulaIndex], panel, ink, muted, context, { formulaIndex = -1 }) else FormulaPage(panel, ink, muted, { formulaIndex = it }, { page = "home" })
     "campaign" -> CampaignPage(panel, ink, muted, context, { page = "home" })
     "scenario" -> ScenarioStudioPage(panel, ink, muted, { page = "home" })
     "scenarioBank" -> ScenarioBankPage(panel, ink, muted, { page = "home" })
     "story" -> StoryStudioPage(panel, ink, muted, { page = "home" })
     "creativeLab" -> CreativeLabPage(panel, ink, muted, { page = "home" })
     "ideaLab" -> CampaignIdeaLabPage(panel, ink, muted, { page = "home" })
     "history" -> HistoryPage(panel, ink, muted, history, { history = ""; prefs.edit().putString("hook_history", "").apply() }, context, { page = "home" })
    }
    Spacer(Modifier.height(26.dp))
    Footer(muted)
    Spacer(Modifier.height(20.dp))
   }
  }
 }
}

@Composable
private fun Header(light: Boolean, ink: Color, muted: Color, toggle: () -> Unit) {
 Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
  Row(verticalAlignment = Alignment.CenterVertically) {
   Box(Modifier.size(49.dp).clip(RoundedCornerShape(17.dp)).background(Brush.linearGradient(listOf(Purple, Blue, Color(0xFF252052)))).border(1.dp, Gold, RoundedCornerShape(17.dp)), contentAlignment = Alignment.Center) {
    Text("A", color = Color.White, fontSize = 31.sp, fontWeight = FontWeight.Black)
    Box(Modifier.size(8.dp).align(Alignment.TopEnd).offset((-5).dp, 5.dp).background(Gold, CircleShape))
   }
   Spacer(Modifier.width(10.dp))
   Column {
    Text("ARVAN", color = Gold, fontSize = 22.sp, fontWeight = FontWeight.Black, letterSpacing = 2.sp)
    Text("HOOK ENGINE", color = ink, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp)
    Text("CREATE • ANALYZE • GROW", color = muted, fontSize = 8.sp, letterSpacing = 1.2.sp)
   }
  }
  Surface(onClick = toggle, shape = CircleShape, color = if (light) Color(0xFFE5E1F7) else Color(0xFF29234B), border = BorderStroke(1.dp, Purple.copy(alpha = .6f))) {
   Text(if (light) "☾" else "☼", Modifier.padding(horizontal = 14.dp, vertical = 10.dp), color = Gold, fontSize = 20.sp)
  }
 }
}

@Composable
private fun HomePage(panel: Color, ink: Color, muted: Color, done: Int, saved: Int, go: (String) -> Unit) {
 Box(Modifier.fillMaxWidth().height(205.dp).shadow(22.dp,RoundedCornerShape(30.dp)).clip(RoundedCornerShape(30.dp)).background(Brush.linearGradient(listOf(Color(0xFF34205E),Color(0xFF1B2857),Color(0xFF07506A)))).border(1.dp,Brush.linearGradient(listOf(Cyan.copy(alpha=.9f),Purple,Gold.copy(alpha=.6f))),RoundedCornerShape(30.dp))) {
  Box(Modifier.size(150.dp).align(Alignment.TopEnd).offset(45.dp,(-55).dp).clip(CircleShape).background(Brush.radialGradient(listOf(Cyan.copy(alpha=.27f),Color.Transparent))))
  Box(Modifier.size(95.dp).align(Alignment.BottomEnd).offset((-18).dp,28.dp).clip(CircleShape).background(Brush.radialGradient(listOf(Purple.copy(alpha=.3f),Color.Transparent))))
  Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).background(Brush.horizontalGradient(listOf(Color.Transparent,Cyan.copy(alpha=.8f),Purple,Color.Transparent))))
  Column(Modifier.fillMaxSize().padding(20.dp),verticalArrangement=Arrangement.SpaceBetween) {
   Row(verticalAlignment=Alignment.CenterVertically) {
    Box(Modifier.size(31.dp).shadow(8.dp,CircleShape).clip(CircleShape).background(Brush.linearGradient(listOf(Cyan,Purple))),contentAlignment=Alignment.Center){Text("✦",color=White,fontSize=18.sp)}
    Spacer(Modifier.width(9.dp))
    Text("ARVAN  /  INTELLIGENCE CORE",color=Cyan,fontSize=9.sp,fontWeight=FontWeight.ExtraBold,letterSpacing=1.5.sp)
    Spacer(Modifier.weight(1f))
    Pill("EXPERT MODE",Gold)
   }
   Column {
    Text("فرماندهی دنیای",color=White,fontSize=15.sp,fontWeight=FontWeight.Medium)
    Text("قلاب‌نویسی",color=White,fontSize=31.sp,fontWeight=FontWeight.Black,letterSpacing=(-.5).sp)
    Text("از شناخت مخاطب تا طراحی مسیر متقاعدسازی",color=Color(0xFFD8D8F2),fontSize=11.sp)
   }
   Row(verticalAlignment=Alignment.CenterVertically) {
    Box(Modifier.size(7.dp).background(Cyan,CircleShape))
    Spacer(Modifier.width(7.dp))
    Text("ENGINE READY  •  OFFLINE",color=Cyan,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.sp)
    Spacer(Modifier.weight(1f))
    Text("V 3.0  /  ARVAN",color=Color(0xFFCFB9FF),fontSize=8.sp,fontWeight=FontWeight.Bold)
   }
  }
 }
 Spacer(Modifier.height(22.dp))
 Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically) {
  Column(Modifier.weight(1f)) {
   Text("مرکز فرماندهی",color=ink,fontSize=21.sp,fontWeight=FontWeight.ExtraBold)
   Text("ابزارهای اصلی آروان",color=muted,fontSize=11.sp)
  }
  Pill("۷ ماژول تخصصی",Cyan)
 }
 Spacer(Modifier.height(13.dp))
 Row(horizontalArrangement=Arrangement.spacedBy(11.dp)) {
  DashCard("موتور تولید قلاب","۲۰ زاویه تخصصی","✦",Purple,Modifier.weight(1f)){go("engine")}
  DashCard("آکادمی آموزش","۲۹ درس تخصصی","◈",Blue,Modifier.weight(1f)){go("academy")}
 }
 Spacer(Modifier.height(11.dp))
 Row(horizontalArrangement=Arrangement.spacedBy(11.dp)) {
  DashCard("بانک فرمول‌ها","۲۸ ساختار قلاب","✧",Gold,Modifier.weight(1f)){go("formulas")}
  DashCard("کارگاه کمپین","۷ تا ۲۱ روز","⌘",Cyan,Modifier.weight(1f)){go("campaign")}
 }
 Spacer(Modifier.height(11.dp))
 Row(horizontalArrangement=Arrangement.spacedBy(11.dp)) {
  DashCard("موتور سناریونویسی","ساخت سناریوی زنجیره‌ای","✎",Purple,Modifier.weight(1f)){go("scenario")}
  DashCard("بانک الگوهای سناریو","۲۰ الگوی روزمحور","▤",Gold,Modifier.weight(1f)){go("scenarioBank")}
 }
 Spacer(Modifier.height(11.dp))
 DashCard("استودیو طراحی استوری","ویرایشگر متن و تصویر","▧",Cyan,Modifier.fillMaxWidth().height(112.dp)){go("story")}
 Spacer(Modifier.height(10.dp))
 Row(horizontalArrangement=Arrangement.spacedBy(11.dp)) {
  DashCard("کارگاه خلاقیت قلاب","آموزش و ضدکلیشه","✧",Purple,Modifier.weight(1f)){go("creativeLab")}
  DashCard("ایده‌پردازی کمپین","کشف زاویه و ایده مرکزی","⌘",Blue,Modifier.weight(1f)){go("ideaLab")}
 }
 Spacer(Modifier.height(11.dp))
 DashCard("تاریخچه قلاب‌ها","$saved خروجی ذخیره‌شده","▤",Purple,Modifier.fillMaxWidth().height(112.dp)){go("history")}
 Spacer(Modifier.height(17.dp))
 Row(horizontalArrangement=Arrangement.spacedBy(10.dp)) {
  Stat("پیشرفت آکادمی","$done / 29",panel,ink,muted,Modifier.weight(1f))
  Stat("زاویه‌های تولید","۲۰ مسیر",panel,ink,muted,Modifier.weight(1f))
 }
 Spacer(Modifier.height(18.dp))
 Box(Modifier.fillMaxWidth().shadow(12.dp,RoundedCornerShape(22.dp)).clip(RoundedCornerShape(22.dp)).background(Brush.horizontalGradient(listOf(Color(0xFF38235D),Color(0xFF18334E)))).border(1.dp,Purple.copy(alpha=.55f),RoundedCornerShape(22.dp)).padding(17.dp)) {
  Column {
   Text("THE ARVAN PRINCIPLE",color=Gold,fontSize=10.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
   Spacer(Modifier.height(7.dp))
   Text("قلاب خوب فقط یک جمله نیست؛ شروع یک مسیر متقاعدسازی است.",color=White,fontSize=15.sp,fontWeight=FontWeight.Bold,lineHeight=24.sp)
  }
 }
}

@Composable
private fun DashCard(title:String,subtitle:String,symbol:String,accent:Color,modifier:Modifier=Modifier,click:()->Unit) {
 Surface(onClick=click,modifier=modifier.height(142.dp).shadow(15.dp,RoundedCornerShape(23.dp)),shape=RoundedCornerShape(23.dp),color=Color(0xFF141A35),border=BorderStroke(1.dp,Brush.linearGradient(listOf(accent.copy(alpha=.9f),accent.copy(alpha=.15f),Color.White.copy(alpha=.08f)))),shadowElevation=0.dp) {
  Box(Modifier.fillMaxSize().background(Brush.linearGradient(listOf(accent.copy(alpha=.2f),Color(0xFF19203F),Color(0xFF0D122A))))) {
   Box(Modifier.size(95.dp).align(Alignment.TopEnd).offset(35.dp,(-38).dp).clip(CircleShape).background(Brush.radialGradient(listOf(accent.copy(alpha=.25f),Color.Transparent))))
   Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).background(Brush.horizontalGradient(listOf(Color.Transparent,accent.copy(alpha=.8f),Color.Transparent))))
   Column(Modifier.fillMaxSize().padding(13.dp),verticalArrangement=Arrangement.SpaceBetween) {
    Box(Modifier.size(47.dp).shadow(9.dp,RoundedCornerShape(15.dp)).clip(RoundedCornerShape(15.dp)).background(Brush.linearGradient(listOf(accent.copy(alpha=.55f),accent.copy(alpha=.13f)))).border(1.dp,accent.copy(alpha=.85f),RoundedCornerShape(15.dp)),contentAlignment=Alignment.Center) {
     Text(symbol,color=White,fontSize=25.sp,fontWeight=FontWeight.Bold)
    }
    Column {
     Text(title,color=White,fontSize=13.sp,fontWeight=FontWeight.Bold)
     Spacer(Modifier.height(4.dp))
     Text(subtitle,color=accent.copy(alpha=.95f),fontSize=10.sp,fontWeight=FontWeight.SemiBold)
    }
   }
  }
 }
}

@Composable
private fun Stat(title:String,value:String,panel:Color,ink:Color,muted:Color,modifier:Modifier) {
 Surface(modifier=modifier.shadow(8.dp,RoundedCornerShape(18.dp)),shape=RoundedCornerShape(18.dp),color=panel,border=BorderStroke(1.dp,Purple.copy(alpha=.32f))) {
  Column(Modifier.background(Brush.linearGradient(listOf(Purple.copy(alpha=.10f),panel,Blue.copy(alpha=.06f)))).padding(14.dp)) {
   Text(title,color=muted,fontSize=10.sp)
   Spacer(Modifier.height(6.dp))
   Text(value,color=ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
  }
 }
}

@Composable
private fun HookEngine(panel: Color, ink: Color, muted: Color, history: String, onSave: (String) -> Unit, onBack: () -> Unit) {
 val context = LocalContext.current
 var product by remember { mutableStateOf("") }
 var audience by remember { mutableStateOf("") }
 var pain by remember { mutableStateOf("") }
 var desire by remember { mutableStateOf("") }
 var count by remember { mutableIntStateOf(10) }
 var results by remember { mutableStateOf(emptyList<HookResult>()) }
 var message by remember { mutableStateOf("") }
 PageHeader("موتور تولید قلاب","EXPERT HOOK GENERATOR",onBack,ink)
 Text("اطلاعات واقعی محصول و مخاطب را وارد کن تا خروجی‌ها زاویه‌های متفاوت داشته باشند.",color=muted,fontSize=12.sp,lineHeight=21.sp)
 Spacer(Modifier.height(13.dp))
 InputField("محصول یا خدمت",product,{product=it},panel,ink)
 InputField("آواتار دقیق مخاطب",audience,{audience=it},panel,ink)
 InputField("درد یا مانع اصلی",pain,{pain=it},panel,ink)
 InputField("خواسته یا نتیجه مطلوب (اختیاری)",desire,{desire=it},panel,ink)
 Spacer(Modifier.height(8.dp))
 Text("تعداد خروجی",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
 Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
  listOf(5,10,15,20).forEach { n -> FilterChip(selected=count==n,onClick={count=n},label={Text("$n")},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Purple,selectedLabelColor=White)) }
 }
 Spacer(Modifier.height(10.dp))
 Button(onClick={
  if(product.isBlank()||audience.isBlank()||pain.isBlank()) { message="برای تولید دقیق، محصول، مخاطب و درد را کامل کن."; results=emptyList() }
  else { results=generateHooks(product.trim(),audience.trim(),pain.trim(),desire.trim(),count,history); message="خروجی‌ها با ۱۲ زاویه ساخته شدند. امتیازها معیار داخلی کیفیت و اصالت‌اند." }
 },modifier=Modifier.fillMaxWidth().height(52.dp),colors=ButtonDefaults.buttonColors(containerColor=Purple),shape=RoundedCornerShape(15.dp)) { Text("✦  تولید $count قلاب تخصصی",color=White,fontWeight=FontWeight.Bold,fontSize=15.sp) }
 if(message.isNotBlank()) { Spacer(Modifier.height(8.dp)); Text(message,color=if(results.isEmpty()) Color(0xFFFF8A8A) else Cyan,fontSize=11.sp) }
 if(results.isNotEmpty()) {
  Spacer(Modifier.height(17.dp))
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween,verticalAlignment=Alignment.CenterVertically) {
   Text("نتایج مهندسی‌شده",color=ink,fontSize=18.sp,fontWeight=FontWeight.ExtraBold)
   Text(results.size.toString()+" قلاب",color=Gold,fontSize=11.sp)
  }
  results.forEachIndexed { index,item ->
   HookCard(index+1,item,panel,ink,onCopy={copyText(context,item.text)},onSave={onSave(item.text);Toast.makeText(context,"در تاریخچه ذخیره شد",Toast.LENGTH_SHORT).show()})
  }
 }
 Spacer(Modifier.height(10.dp))
 Text("محدودیت علمی: این نسخه موتور قاعده‌محور آفلاین است؛ امتیازها پیش‌بینی قطعی فروش یا جایگزین داده واقعی نیستند.",color=muted,fontSize=10.sp,lineHeight=17.sp)
}

private fun generateHooks(product:String,audience:String,pain:String,desire:String,count:Int,history:String):List<HookResult> {
 val outcome=desire.ifBlank{"نتیجه‌ای که دنبالش هستی"}
 val templates=listOf(
  "درد ملموس" to "وقتی $audience برای $product وقت می‌گذاره اما هنوز با «$pain» درگیره، دقیقاً کجای مسیر گیر کرده؟",
  "کنجکاوی" to "یک جزئیات در استفاده از $product هست که می‌تونه تجربه $audience از «$pain» رو تغییر بده؛ اون جزئیات چیه؟",
  "تضاد" to "شاید راه‌حل «$pain» برای $audience، بیشتر کار کردن با $product نباشه؛ شاید اول باید یک چیز رو متفاوت ببینه.",
  "داستان" to "تصور کن $audience درست وسط انجام کار با $product متوجه بشه که «$pain» هنوز حل نشده؛ قدم بعدی چیه؟",
  "اشتباه رایج" to "یکی از اشتباه‌های رایج $audience اینه که موقع روبه‌روشدن با «$pain»، قبل از بررسی علت سراغ راه‌حل بعدی می‌ره.",
  "نشانه پنهان" to "اگر $audience با وجود استفاده از $product هنوز «$pain» رو تجربه می‌کنه، شاید نشانه مهم‌تری رو نادیده گرفته.",
  "لذت و نتیجه" to "اگر $audience بتونه با انتخاب درست $product از درگیری با «$pain» کم کنه، چه چیزی در روزش تغییر می‌کنه؟",
  "همزادپنداری" to "احتمالاً برای $audience آشناست: $product رو آماده کرده، اما درست وقتی کار باید جلو بره، «$pain» دوباره خودش رو نشون می‌ده.",
  "هزینه تعویق" to "نادیده‌گرفتن «$pain» برای $audience فقط یک دردسر کوچک نیست؛ ممکنه رسیدن به $outcome رو هم عقب بندازه.",
  "سؤال چالشی" to "اگر $audience همین امروز بخواد از $product نتیجه بهتری بگیره، اول باید «$pain» رو حل کنه یا روش استفاده‌اش رو تغییر بده؟",
  "آزمایش" to "یک بار به‌جای تکرار روش همیشگی، $product رو با تمرکز روی علت «$pain» بررسی کن؛ چه تفاوتی در نتیجه می‌بینی؟",
  "زاویه غیرمنتظره" to "شاید مسئله $audience خود $product نباشه؛ شاید انتظاریه که بدون توجه به شرایط واقعی ازش داره.",
  "مکالمه واقعی" to "مشتری می‌گه «$pain»؛ اما سؤال مهم اینه که قبل از این جمله، چه چیزی در تجربه‌اش اتفاق افتاده؟",
  "لحظه تصمیم" to "درست لحظه‌ای که $audience باید درباره $product تصمیم بگیره، کدوم ابهام باعث می‌شه مکث کنه؟",
  "جزئیات نادیده" to "یک جزئیات کوچک در استفاده از $product هست که ممکنه تجربه $audience از «$pain» رو تغییر بده؛ کدوم جزئیاته؟",
  "هزینه فرصت" to "وقتی $audience برای حل «$pain» تصمیم رو عقب می‌اندازه، چه فرصت مشخصی رو از دست می‌ده؟",
  "مقایسه معیارمحور" to "برای $audience، انتخاب $product فقط بین ارزون و گرون نیست؛ کدوم معیار واقعاً به حل «$pain» کمک می‌کنه؟",
  "قبل از خرید" to "قبل از اینکه برای حل «$pain» سراغ $product بری، این سه معیار رو بررسی کن تا انتخابت با نیازت هماهنگ باشه.",
  "مخاطب نامناسب" to "اگر $audience انتظار داره $product بدون [شرط لازم] مشکل «$pain» رو حل کنه، شاید این انتخاب مناسبش نباشه.",
  "آزمایش رفتاری" to "این بار وقتی با «$pain» روبه‌رو شدی، به‌جای واکنش همیشگی یک تغییر کوچک در روش استفاده از $product امتحان کن و نتیجه رو ثبت کن."
 )
 val prior=history.lineSequence().filter{it.isNotBlank()}.map{normalize(it)}.toList()
 val chosen=mutableListOf<HookResult>()
 for(i in 0 until count*3) {
  val pair=templates[i%templates.size]
  val shift=i/templates.size
  val text=when(shift){0->pair.second;1->pair.second.replace("شاید","ممکنه").replace("اگر","وقتی");else->pair.second.replace("دقیقاً","واقعاً").replace("تصور کن","فرض کن")}
  val norm=normalize(text)
  val repeated=chosen.any{similarity(normalize(it.text),norm)>.76f}||prior.any{similarity(it,norm)>.82f}
  if(!repeated) {
   val quality=scoreHook(text,audience,pain)
   val originality=(100-(prior.maxOfOrNull{(similarity(it,norm)*100).roundToInt()}?:0)).coerceIn(35,100)
   chosen.add(HookResult(text,pair.first,quality,originality))
  }
  if(chosen.size>=count) break
 }
 if(chosen.size<count) templates.forEach { pair ->
  if(chosen.size<count) {
   val text=pair.second.replace("شاید","در تجربه واقعی، ممکنه")
   if(chosen.none{similarity(normalize(it.text),normalize(text))>.72f}) chosen.add(HookResult(text,pair.first,scoreHook(text,audience,pain),70))
  }
 }
 var extra = 0
 val extraPatterns = listOf(
  "برای $audience، قبل از انتخاب $product یک سؤال مهم وجود داره: علت اصلی «$pain» رو دقیقاً می‌شناسی؟",
  "یک موقعیت آشنا برای $audience: «$pain». آیا روشی که برای $product انتخاب کردی واقعاً با شرایطت سازگاره؟",
  "اگر هدف $outcome هست، اول باید بفهمی «$pain» از کجا شروع می‌شه؛ نه اینکه فقط $product رو عوض کنی.",
  "نقطه شروع متفاوت برای $audience اینه: به‌جای تمرکز روی $product، علت «$pain» رو بررسی کن.",
  "قبل از اینکه $audience سراغ راه‌حل بعدی بره، بهتره این سؤال رو جواب بده: چه چیزی «$pain» رو تکرار می‌کنه؟",
  "گاهی چیزی که $audience از $product انتظار داره با نیاز واقعی‌اش فرق داره؛ همین فاصله می‌تونه «$pain» رو ادامه‌دار کنه.",
  "اگر $audience فقط یک بخش از مسیر رو تغییر بده، کدوم بخش بیشترین اثر رو روی «$pain» می‌ذاره؟",
  "برای رسیدن به $outcome، شاید اولین قدم $audience نه خرید $product، بلکه تشخیص دقیق «$pain» باشه."
 )
 while (chosen.size < count && extra < extraPatterns.size) {
  val text = extraPatterns[extra]
  if (chosen.none { normalize(it.text) == normalize(text) }) {
   chosen.add(HookResult(text, "زاویه تکمیلی", scoreHook(text, audience, pain), 75))
  }
  extra++
 }
 return chosen.take(count)
}
private fun normalize(value:String)=value.lowercase().replace("ي","ی").replace("ك","ک").replace(Regex("[^آ-یa-z0-9 ]")," ").replace(Regex("\\s+")," ").trim()
private fun similarity(a:String,b:String):Float {
 val x=a.split(" ").filter{it.length>2}.toSet(); val y=b.split(" ").filter{it.length>2}.toSet()
 if(x.isEmpty()||y.isEmpty()) return 0f
 return x.intersect(y).size.toFloat()/x.union(y).size.toFloat()
}
private fun scoreHook(text:String,audience:String,pain:String):Int {
 var score=38
 if(text.contains(audience)) score+=14
 if(text.contains(pain)) score+=15
 if(text.length in 65..190) score+=10 else if(text.length in 45..230) score+=5
 if(text.contains("?")||text.contains("؟")) score+=7
 if(listOf("وقتی","مشتری","سفارش","قبل از","لحظه","سه بار","ساعت").any{text.contains(it)}) score+=9
 if(listOf("اما","ولی","به‌جای","درست لحظه‌ای").any{text.contains(it)}) score+=6
 if(listOf("راز مخفی","تضمینی","انفجاری","جادویی","هیچ‌کس نمی‌دونه").any{text.contains(it)}) score-=12
 return score.coerceIn(30,96)
}

@Composable
private fun HookCard(number:Int,item:HookResult,panel:Color,ink:Color,onCopy:()->Unit,onSave:()->Unit) {
 Column(Modifier.fillMaxWidth().padding(top=9.dp).clip(RoundedCornerShape(18.dp)).background(panel).border(1.dp,Purple.copy(alpha=.3f),RoundedCornerShape(18.dp)).padding(14.dp)) {
  Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
   Text("HOOK "+number.toString().padStart(2,'0'),color=Gold,fontSize=10.sp,fontWeight=FontWeight.Bold)
   Text(item.angle,color=Cyan,fontSize=10.sp)
  }
  Spacer(Modifier.height(9.dp))
  Text(item.text,color=ink,fontSize=14.sp,lineHeight=25.sp)
  Spacer(Modifier.height(10.dp))
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) { Pill("کیفیت "+item.score,Purple); Pill("اصالت "+item.originality,Cyan) }
  Spacer(Modifier.height(8.dp))
  Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
   OutlinedButton(onClick=onCopy,modifier=Modifier.weight(1f),border=BorderStroke(1.dp,Blue),contentPadding=PaddingValues(5.dp)){Text("کپی",color=ink,fontSize=11.sp)}
   OutlinedButton(onClick=onSave,modifier=Modifier.weight(1f),border=BorderStroke(1.dp,Gold),contentPadding=PaddingValues(5.dp)){Text("ذخیره",color=ink,fontSize=11.sp)}
  }
 }
}
@Composable private fun Pill(text:String,color:Color) { Box(Modifier.clip(CircleShape).background(color.copy(alpha=.14f)).border(1.dp,color.copy(alpha=.55f),CircleShape).padding(horizontal=10.dp,vertical=5.dp)){Text(text,color=color,fontSize=9.sp,fontWeight=FontWeight.Bold)} }

@Composable
private fun AcademyPage(panel:Color,ink:Color,muted:Color,completed:Set<String>,select:(Int)->Unit,back:()->Unit) {
 PageHeader("آکادمی آموزش","ARVAN KNOWLEDGE ACADEMY",back,ink)
 Text("۲۹ درس جامع از شناخت مخاطب تا طراحی، اجرای کمپین و تحلیل عملکرد.",color=muted,fontSize=12.sp)
 lessons.forEachIndexed { i,item -> ListCard(i.toString().padStart(2,'0'),item.title,if(completed.contains(i.toString())) "تکمیل‌شده ✓" else item.goal,panel,ink,muted,if(completed.contains(i.toString())) Cyan else Purple){select(i)} }
}
@Composable
private fun LessonDetail(item:Lesson,index:Int,panel:Color,ink:Color,muted:Color,done:Boolean,complete:()->Unit,back:()->Unit) {
 val context=LocalContext.current
 var answer by remember(item.title){mutableStateOf("")}
 var selfCheck by remember(item.title){mutableStateOf(false)}
 PageHeader("درس "+(index+1),"ARVAN ACADEMY • LESSON",back,ink)
 Text(item.title,color=Gold,fontSize=21.sp,fontWeight=FontWeight.ExtraBold)
 Spacer(Modifier.height(8.dp))
 Text(item.goal,color=Cyan,fontSize=12.sp)
 ContentPanel("نقشه یادگیری","۱. مفهوم را با زبان ساده بخوان.\n۲. مثال را با موقعیت کسب‌وکار خودت مقایسه کن.\n۳. تمرین را انجام بده و خروجی قابل استفاده بساز.",panel,ink)
 ContentPanel("آموزش",item.body,panel,ink)
 ContentPanel("مثال کاربردی",item.example,panel,ink,action={copyText(context,item.example)})
 ContentPanel("تمرین عملی",item.exercise,panel,ink,action={copyText(context,item.exercise)})
 OutlinedTextField(value=answer,onValueChange={answer=it},label={Text("پاسخ و خروجی تمرین خودت")},modifier=Modifier.fillMaxWidth().padding(vertical=7.dp),minLines=3,shape=RoundedCornerShape(14.dp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Cyan,unfocusedBorderColor=Purple.copy(alpha=.4f),focusedTextColor=ink,unfocusedTextColor=ink))
 OutlinedButton(onClick={if(answer.isBlank())Toast.makeText(context,"اول پاسخ تمرین را بنویس",Toast.LENGTH_SHORT).show() else {copyText(context,answer);Toast.makeText(context,"پاسخ تمرین کپی شد",Toast.LENGTH_SHORT).show()}},modifier=Modifier.fillMaxWidth()){Text("کپی پاسخ تمرین",color=ink)}
 Row(verticalAlignment=Alignment.CenterVertically){Checkbox(checked=selfCheck,onCheckedChange={selfCheck=it});Text("می‌توانم این مفهوم را بدون نگاه‌کردن به درس توضیح بدهم.",color=muted,fontSize=11.sp)}
 Button(onClick={complete();Toast.makeText(context,"پیشرفت درس ثبت شد",Toast.LENGTH_SHORT).show()},modifier=Modifier.fillMaxWidth(),enabled=selfCheck||done,colors=ButtonDefaults.buttonColors(containerColor=if(done)Color(0xFF237B76) else Purple)){Text(if(done)"درس تکمیل شده ✓" else "ثبت تکمیل درس",color=White)}
}

@Composable
private fun FormulaPage(panel:Color,ink:Color,muted:Color,select:(Int)->Unit,back:()->Unit) {
 PageHeader("بانک فرمول‌ها","HOOK FORMULA LIBRARY",back,ink)
 Text("هر فرمول یک ساختار فکری است؛ مثال را با واقعیت مخاطب خودت بازنویسی کن.",color=muted,fontSize=12.sp)
 formulas.forEachIndexed{i,f->ListCard(i.toString().padStart(2,'0'),f.title,f.use,panel,ink,muted,Gold){select(i)}}
}
@Composable
private fun FormulaDetail(item:Formula,panel:Color,ink:Color,muted:Color,context:Context,back:()->Unit) {
 PageHeader(item.title,"FORMULA BLUEPRINT",back,ink)
 ContentPanel("ساختار فرمول",item.structure,panel,ink)
 ContentPanel("چه زمانی استفاده شود؟",item.use,panel,ink)
 ContentPanel("مثال",item.example,panel,ink)
 Button(onClick={copyText(context,item.structure);Toast.makeText(context,"ساختار فرمول کپی شد",Toast.LENGTH_SHORT).show()},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Purple)){Text("کپی ساختار فرمول",color=White)}
}

@Composable
private fun CampaignPage(panel:Color,ink:Color,muted:Color,context:Context,back:()->Unit) {
 var product by remember{mutableStateOf("")}
 var audience by remember{mutableStateOf("")}
 var pain by remember{mutableStateOf("")}
 var desire by remember{mutableStateOf("")}
 var offer by remember{mutableStateOf("")}
 var proof by remember{mutableStateOf("")}
 var bonus by remember{mutableStateOf("")}
 var price by remember{mutableStateOf("")}
 var capacity by remember{mutableStateOf("")}
 var duration by remember{mutableIntStateOf(7)}
 var generated by remember{mutableStateOf(false)}
 PageHeader("معمار کمپین حرفه‌ای","ARVAN CAMPAIGN STRATEGY STUDIO",back,ink)
 Text("مدت و مسیر کمپین را متناسب با محصول، مخاطب و پیشنهادت انتخاب کن. این ابزار به‌جای تحمیل یک تقویم ثابت، مراحل را متناسب با طول کمپین تقسیم می‌کند.",color=muted,fontSize=12.sp,lineHeight=21.sp)
 InputField("محصول، خدمت یا دوره",product,{product=it},panel,ink)
 InputField("مخاطب اصلی و موقعیت رفتاری او",audience,{audience=it},panel,ink)
 InputField("درد یا مانع اصلی مخاطب",pain,{pain=it},panel,ink)
 InputField("نتیجه یا لذت مطلوب",desire,{desire=it},panel,ink)
 InputField("پیشنهاد اصلی و ارزش متمایز",offer,{offer=it},panel,ink)
 InputField("مدرک واقعی اعتمادساز (نمونه، تجربه، دمو)",proof,{proof=it},panel,ink)
 InputField("هدیه یا بونوس واقعی",bonus,{bonus=it},panel,ink)
 InputField("قیمت یا شرایط پرداخت",price,{price=it},panel,ink)
 InputField("ظرفیت یا مهلت واقعی",capacity,{capacity=it},panel,ink)
 Text("مدت کمپین",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
 Row(horizontalArrangement=Arrangement.spacedBy(7.dp)) {
  listOf(7,10,14,21).forEach { n -> FilterChip(selected=duration==n,onClick={duration=n;generated=false},label={Text("$n روز")},colors=FilterChipDefaults.filterChipColors(selectedContainerColor=Purple,selectedLabelColor=White)) }
 }
 Text("ساختار: وارم‌آپ بدون فروش مستقیم ← استراتژی و متقاعدسازی ← آماده‌سازی خرید ← روز فروش ← پیگیری و تحلیل.",color=muted,fontSize=10.sp,lineHeight=17.sp)
 Button(onClick={generated=product.isNotBlank()&&audience.isNotBlank()&&pain.isNotBlank()},modifier=Modifier.fillMaxWidth().height(52.dp),colors=ButtonDefaults.buttonColors(containerColor=Purple),shape=RoundedCornerShape(15.dp)){Text("طراحی کمپین $duration روزه",color=White,fontWeight=FontWeight.Bold)}
 if(generated) {
  val warm=(duration*30/100).coerceAtLeast(2)
  val strategy=(duration*40/100).coerceAtLeast(2)
  val prep=if(duration>=14) 2 else 1
  val follow=(duration-warm-strategy-prep-1).coerceAtLeast(1)
  ContentPanel("نقشه کلان کمپین","مدت: $duration روز\nوارم‌آپ: $warm روز\nاستراتژی: $strategy روز\nآماده‌سازی: $prep روز\nروز فروش: ۱ روز\nپیگیری: $follow روز\n\nپیام مرکزی: $audience برای رسیدن به $desire باید مانع «$pain» را بهتر بشناسد و راه‌حل مناسب را ارزیابی کند.",panel,ink)
  for(day in 0 until duration) {
   val phase=campaignPhase(day,duration,product,audience,pain,desire,offer,proof,bonus,price,capacity)
   val full="روز "+(day+1)+" | "+phase.first+"\n\n"+phase.second
   ContentPanel("روز "+(day+1)+" | "+phase.first,phase.second,panel,ink,action={copyText(context,full);Toast.makeText(context,"برنامه روز کپی شد",Toast.LENGTH_SHORT).show()})
   val blueprint=campaignBlueprint(day,duration,product,audience,pain,desire,offer,proof,bonus,price,capacity)
   ContentPanel("فرمول و قالب سناریوی روز "+(day+1),blueprint,panel,ink,action={copyText(context,"روز "+(day+1)+" | "+blueprint);Toast.makeText(context,"فرمول و قالب روز کپی شد",Toast.LENGTH_SHORT).show()})
  }
  ContentPanel("چک‌لیست قبل از انتشار","□ ادعاها و نتایج قابل اثبات‌اند.\n□ نمونه‌ها و رضایت مشتری واقعی و مجاز به انتشارند.\n□ قیمت، شرایط، تحویل و پشتیبانی شفاف‌اند.\n□ ظرفیت و مهلت فقط در صورت واقعی بودن اعلام شده‌اند.\n□ CTA هر روز یک اقدام مشخص دارد.\n□ مسیر دایرکت تا پرداخت آزمایش شده است.\n□ KPI هر مرحله ثبت می‌شود.",panel,ink)
  Text("این خروجی نقشه استراتژیک اولیه است؛ متن نهایی هر استوری باید با اطلاعات واقعی محصول، نمونه‌ها و زبان برند تکمیل شود.",color=muted,fontSize=10.sp,lineHeight=17.sp)
 }
}
private fun campaignPhase(day:Int,total:Int,product:String,audience:String,pain:String,desire:String,offer:String,proof:String,bonus:String,price:String,capacity:String):Pair<String,String> {
 val warm=(total*30/100).coerceAtLeast(2)
 val strategy=(total*40/100).coerceAtLeast(2)
 val prep=if(total>=14) 2 else 1
 val follow=(total-warm-strategy-prep-1).coerceAtLeast(1)
 if(day<warm) {
  val topics=listOf(
   "بکوب | موقعیت واقعی و درد ملموس" to "از یک صحنه مشخص شروع کن: چه زمانی $audience با «$pain» روبه‌رو می‌شود؟ یک لحظه روزمره، جزئیات قابل مشاهده و پیامد نزدیک را روایت کن.\nهدف ذهنی: مخاطب مسئله را در تجربه خودش تشخیص دهد.\nCTA: نظرسنجی یا پاسخ کوتاه درباره تجربه شخصی.",
   "ریشه مسئله | هزینه پنهان بی‌عملی" to "نشان بده «$pain» چه هزینه‌ای در زمان، پول، انرژی یا فرصت ایجاد می‌کند. زنجیره پیامد را واقعی و بدون بزرگ‌نمایی توضیح بده.\nهدف ذهنی: مخاطب اهمیت مسئله را درک کند.\nCTA: سؤال تشخیصی درباره مهم‌ترین پیامد.",
   "باور اشتباه | اصلاح یک برداشت رایج" to "یک باور رایج درباره $product را انتخاب کن و با مثال نشان بده در چه شرایطی ناقص یا گمراه‌کننده است.\nهدف ذهنی: مخاطب نسبت به روش فعلی خود سؤال پیدا کند.\nCTA: انتخاب بین دو دیدگاه.",
   "آموزش کاربردی | یک قدم کوچک" to "یک راهکار مستقل و قابل اجرا برای کاهش بخشی از «$pain» آموزش بده. وارم‌آپ باید واقعاً ارزش بدهد و صرفاً مقدمه فروش نباشد.\nهدف ذهنی: تجربه یک پیشرفت کوچک.\nCTA: اجرای راهکار و اعلام نتیجه.",
   "معیار انتخاب | شناخت راه‌حل درست" to "سه معیار واقعی برای انتخاب راه‌حل مناسب معرفی کن. توضیح بده هر معیار برای چه شرایطی اهمیت دارد.\nهدف ذهنی: مخاطب بتواند گزینه‌ها را آگاهانه مقایسه کند.\nCTA: ذخیره راهنما یا اعلام مهم‌ترین معیار.",
   "تصویر نتیجه | آینده مطلوب" to "نتیجه مطلوب «$desire» را در یک موقعیت واقعی و قابل تصور نمایش بده. نشان بده برای رسیدن به آن چه مهارت، ابزار یا تغییری لازم است.\nهدف ذهنی: شکل‌گیری امید واقع‌بینانه.\nCTA: سؤال درباره مهم‌ترین مانع رسیدن به نتیجه."
  )
  return "وارم‌آپ: "+topics[day%topics.size].first to topics[day%topics.size].second+"\n\nیادآوری: در این مرحله فشار خرید مستقیم وارد نکن. محصول را فقط به اندازه‌ای معرفی کن که شناخت و زمینه ذهنی مخاطب کامل شود."
 }
 if(day<warm+strategy) {
  val index=day-warm
  val topics=listOf(
   "زاویه تازه | علت کمتر دیده‌شده" to "یک علت کمتر دیده‌شده برای «$pain» را توضیح بده. تفاوت نشانه و علت ریشه‌ای را روشن کن.\nهدف: مخاطب مسئله را عمیق‌تر بفهمد.\nCTA: پاسخ به یک سؤال تشخیصی.",
   "امید | امکان تغییر" to "یک مسیر عملی و واقع‌بینانه برای حرکت به سمت «$desire» نشان بده. یک قدم کوچک و قابل انجام را آموزش بده.\nهدف: مخاطب باور کند تغییر ممکن است.\nCTA: اجرای یک قدم.",
   "پل | معرفی راه‌حل" to "توضیح بده $product برای چه کسی و چه مسئله‌ای مناسب است، چگونه کار می‌کند و چه محدودیت‌هایی دارد.\nپیشنهاد: "+(offer.ifBlank{"ارزش اصلی را با زبان نتیجه مشتری توضیح بده."})+"\nCTA: درخواست جزئیات.",
   "اعتماد | نمایش مدرک" to "مدرک واقعی ارائه کن: نمونه کار، فرایند، دموی محصول یا تجربه قابل استناد.\nمدرک: "+(proof.ifBlank{"یک نمونه واقعی آماده کن؛ نتیجه یا رضایت ساختگی منتشر نکن."})+"\nهدف: کاهش تردید درباره ادعا.\nCTA: پرسش درباره فرایند یا نمونه.",
   "رفع اعتراض | پاسخ به مانع خرید" to "یک اعتراض مهم مثل قیمت، زمان، تناسب، اعتماد یا پشتیبانی را انتخاب کن. علت آن را روشن و با اطلاعات واقعی پاسخ بده.\nهدف: کاهش ابهام، نه فشار برای خرید.\nCTA: دعوت به طرح سؤال.",
   "ارزش پیشنهاد | اجزای دریافتی" to "اجزای پیشنهاد و کاربرد هر جزء را توضیح بده. بونوس: "+(bonus.ifBlank{"اگر هدیه‌ای وجود ندارد، چیزی اضافه نکن."})+"\nهدف: روشن‌شدن ارزش واقعی پیشنهاد.\nCTA: درخواست دریافت شرایط کامل."
  )
  val selected=topics[index%topics.size]
  return "استراتژی: "+selected.first to selected.second
 }
 if(day<warm+strategy+prep) {
  return if(day==warm+strategy) "آماده‌سازی خرید | شفاف‌سازی پیشنهاد" to "مخاطب دقیقاً چه چیزی دریافت می‌کند، مناسب چه کسی است، شرایط تحویل و پشتیبانی چیست؟\nپیشنهاد: "+(offer.ifBlank{"ارزش اصلی محصول را شفاف بنویس."})+"\nقیمت: "+(price.ifBlank{"قیمت را فقط وقتی قطعی است اعلام کن."})+"\nهدیه: "+(bonus.ifBlank{"هدیه‌ای اعلام نشده."})+"\nمهلت/ظرفیت: "+(capacity.ifBlank{"محدودیت ویژه‌ای اعلام نشده."})+"\nCTA: هر سؤال درباره شرایط را بپرس."
  else "آماده‌سازی خرید | آموزش مسیر اقدام" to "مرحله‌به‌مرحله نشان بده ثبت سفارش از کجا انجام می‌شود، چه اطلاعاتی لازم است، پرداخت چگونه است، محصول چه زمانی تحویل می‌شود و پشتیبانی کجاست.\nراهنمای تصویری تهیه کن و مسیر را با فردی ناآشنا آزمایش کن.\nCTA: رفع ابهام پیش از بازشدن فروش."
 }
 if(day==warm+strategy+prep) {
  return "روز فروش | پیشنهاد و اقدام" to "پیام اصلی: اگر $audience می‌خواهد برای حل «$pain» به سمت «$desire» حرکت کند، اکنون پیشنهاد را با شرایط روشن بررسی کند.\nپیشنهاد: "+(offer.ifBlank{"محصول و ارزش اصلی آن را معرفی کن."})+"\nقیمت: "+(price.ifBlank{"قیمت و روش پرداخت را شفاف اعلام کن."})+"\nمدرک: "+(proof.ifBlank{"نمونه یا دموی واقعی ارائه کن."})+"\nبونوس: "+(bonus.ifBlank{"بونوس اعلام نشده است."})+"\nمهلت/ظرفیت: "+(capacity.ifBlank{"فوریت یا کمیابی اعلام نکن."})+"\nCTA: یک اقدام مشخص و قابل انجام بنویس؛ مثلاً ارسال کلمه سفارش یا تکمیل فرم."
 }
 val followIndex=day-(warm+strategy+prep+1)
 return if(followIndex==0) "پیگیری | پاسخ به تردیدها" to "به مخاطبانی که سؤال داشته‌اند پاسخ کامل بده. یک اعتراض پرتکرار را با مدرک روشن کن و مسیر اقدام را ساده توضیح بده.\nپیشنهاد: "+(offer.ifBlank{"شرایط پیشنهاد را شفاف کن."})+"\nمهلت واقعی: "+(capacity.ifBlank{"مهلت خاصی ثبت نشده است."})+"\nاز پیام انبوه تکراری یا فشار بی‌وقفه خودداری کن."
 else "تحلیل و پس از فروش | یادگیری کمپین" to "خریداران را با راهنمای شروع و پشتیبانی همراهی کن. برای نخریده‌ها دلیل عدم تصمیم را دسته‌بندی کن: قیمت، اعتماد، تناسب، زمان یا ابهام.\nداده‌ها را ثبت کن: بازدید، پاسخ، دایرکت واجدشرایط، کلیک، خرید و نرخ تبدیل. برای کمپین بعدی سه اصلاح مشخص استخراج کن."
}

private fun campaignBlueprint(day:Int,total:Int,product:String,audience:String,pain:String,desire:String,offer:String,proof:String,bonus:String,price:String,capacity:String):String {
 val warm=(total*30/100).coerceAtLeast(2)
 val strategy=(total*40/100).coerceAtLeast(2)
 val prep=if(total>=14)2 else 1
 val phase=when {
  day<warm -> "وارم‌آپ"
  day<warm+strategy -> "استراتژی"
  day<warm+strategy+prep -> "آماده‌سازی خرید"
  day==warm+strategy+prep -> "روز فروش"
  else -> "پیگیری"
 }
 val formula=when(phase) {
  "وارم‌آپ" -> "موقعیت واقعی + درد مشخص + پیامد ملموس + سؤال تعاملی"
  "استراتژی" -> when((day-warm)%5) {0->"نشانه + علت ریشه‌ای + توضیح";1->"درد + امکان تغییر + قدم کوچک";2->"مسئله + معرفی مسیر + تناسب راه‌حل";3->"ادعا + مدرک واقعی + نتیجه";else->"اعتراض + همدلی + پاسخ مستند"}
  "آماده‌سازی خرید" -> "ابهام مخاطب + پاسخ روشن + مراحل اقدام + CTA پرسش"
  "روز فروش" -> "قلاب + نتیجه مطلوب + ارزش پیشنهاد + مدرک + شرایط + CTA"
  else -> "تردید + پاسخ + مدرک/راهنما + دعوت بدون فشار"
 }
 val template=when(phase) {
  "وارم‌آپ" -> "استوری ۱ (قلاب): «[لحظه واقعی]؛ وقتی $audience با $pain روبه‌رو می‌شود، چه اتفاقی می‌افتد؟»\nاستوری ۲ (بسط): یک پیامد ملموس و واقعی از این موقعیت را نشان بده.\nاستوری ۳ (بینش): چرا این مشکل تکرار می‌شود؟ یک نکته کاربردی بده.\nاستوری ۴ (تعامل): «برای تو کدام بخش سخت‌تر است؟»"
  "استراتژی" -> "استوری ۱ (قلاب): یک نشانه یا باور رایج درباره «$pain» را مطرح کن.\nاستوری ۲ (کشف): علت، مانع یا اعتراض را با مثال توضیح بده.\nاستوری ۳ (امید/اعتماد): مسیر رسیدن به «$desire» را نشان بده؛ مدرک: "+(proof.ifBlank{"نمونه واقعی آماده کن."})+"\nاستوری ۴ (پل): "+(offer.ifBlank{"راه‌حل را معرفی کن."})+"\nاستوری ۵ (CTA): سؤال مرتبط بپرس یا درخواست جزئیات را دعوت کن."
  "آماده‌سازی خرید" -> "استوری ۱: پیشنهاد دقیقاً برای چه کسی مناسب است؟\nاستوری ۲: چه چیزی دریافت می‌کند؟ "+(offer.ifBlank{"اجزای پیشنهاد را بنویس."})+"\nاستوری ۳: قیمت، تحویل و پشتیبانی را شفاف کن: "+(price.ifBlank{"قیمت را درج کن."})+"\nاستوری ۴: هدیه واقعی: "+(bonus.ifBlank{"در صورت وجود معرفی کن."})+"\nاستوری ۵: مسیر خرید را قدم‌به‌قدم آموزش بده؛ مهلت/ظرفیت: "+(capacity.ifBlank{"فقط اگر واقعی است."})
  "روز فروش" -> "استوری ۱: قلاب متصل به درد اصلی مخاطب.\nاستوری ۲: نتیجه و ارزش قابل‌دستیابی را روشن کن.\nاستوری ۳: پیشنهاد و اجزای آن: "+(offer.ifBlank{"پیشنهاد را بنویس."})+"\nاستوری ۴: مدرک واقعی: "+(proof.ifBlank{"دمو یا نمونه ارائه کن."})+"\nاستوری ۵: قیمت و شرایط: "+(price.ifBlank{"قیمت را درج کن."})+"؛ محدودیت واقعی: "+(capacity.ifBlank{"فوریت نساز."})+"\nاستوری ۶: یک CTA روشن و واحد."
  else -> "استوری ۱: تردید پرتکرار را بدون قضاوت نام ببر.\nاستوری ۲: پاسخ کوتاه، دقیق و مستند بده.\nاستوری ۳: مسیر تصمیم یا خرید را دوباره ساده کن.\nاستوری ۴: برای سؤال باقی‌مانده دعوت کن؛ از فشار یا فوریت ساختگی پرهیز کن."
 }
 return "مرحله روز: $phase\nفرمول سناریو: $formula\n\nقالب پیشنهادی استوری‌ها:\n$template\n\nنکته اجرایی: هر استوری فقط یک پیام اصلی داشته باشد؛ استوری اول قلاب مشخص داشته باشد و CTA با مرحله کمپین هماهنگ بماند. ادعاها و کمیابی را فقط با داده واقعی مطرح کن."
}

@Composable
private fun HistoryPage(panel:Color,ink:Color,muted:Color,history:String,clear:()->Unit,context:Context,back:()->Unit) {
 PageHeader("تاریخچه قلاب‌ها","YOUR SAVED HOOKS",back,ink)
 val entries=history.lineSequence().filter{it.isNotBlank()}.toList()
 if(entries.isEmpty()) Text("هنوز قلابی ذخیره نشده است. از موتور تولید قلاب، خروجی‌ها را ذخیره کن.",color=muted,fontSize=13.sp)
 else {
  Text(entries.size.toString()+" مورد ذخیره‌شده",color=Cyan,fontSize=12.sp)
  entries.forEachIndexed{i,s->
   Column(Modifier.fillMaxWidth().padding(top=8.dp).clip(RoundedCornerShape(15.dp)).background(panel).padding(13.dp)){
    Text("HOOK "+(i+1),color=Gold,fontSize=10.sp,fontWeight=FontWeight.Bold)
    Spacer(Modifier.height(7.dp)); Text(s,color=ink,fontSize=13.sp,lineHeight=22.sp)
    TextButton(onClick={copyText(context,s)}){Text("کپی",color=Cyan)}
   }
  }
  OutlinedButton(onClick=clear,modifier=Modifier.fillMaxWidth(),border=BorderStroke(1.dp,Color(0xFFFF7777))){Text("پاک‌کردن تاریخچه",color=Color(0xFFFF7777))}
 }
}

@Composable
fun PageHeader(title:String,subtitle:String,back:()->Unit,ink:Color) {
 TextButton(onClick=back,contentPadding=PaddingValues(horizontal=0.dp,vertical=4.dp)) {
  Text("← بازگشت به مرکز فرماندهی",color=Cyan,fontSize=12.sp,fontWeight=FontWeight.SemiBold)
 }
 Column(
  Modifier.fillMaxWidth()
   .shadow(10.dp,RoundedCornerShape(19.dp))
   .clip(RoundedCornerShape(19.dp))
   .background(Brush.linearGradient(listOf(Color(0xFF25204D),Color(0xFF151B3B),Color(0xFF102A4B))))
   .border(1.dp,Purple.copy(alpha=.55f),RoundedCornerShape(19.dp))
   .padding(18.dp)
 ) {
  Text(subtitle,color=Cyan,fontSize=9.sp,fontWeight=FontWeight.Bold,letterSpacing=1.4.sp)
  Spacer(Modifier.height(7.dp))
  Text(title,color=ink,fontSize=21.sp,fontWeight=FontWeight.ExtraBold)
 }
 Spacer(Modifier.height(12.dp))
}

@Composable
private fun InputField(label:String,value:String,change:(String)->Unit,panel:Color,ink:Color) {
 OutlinedTextField(value=value,onValueChange=change,label={Text(label)},modifier=Modifier.fillMaxWidth().padding(vertical=5.dp).shadow(4.dp,RoundedCornerShape(15.dp)),shape=RoundedCornerShape(15.dp),keyboardOptions=KeyboardOptions(capitalization=KeyboardCapitalization.Sentences),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Cyan,unfocusedBorderColor=Purple.copy(alpha=.4f),focusedLabelColor=Cyan,cursorColor=Cyan,focusedTextColor=ink,unfocusedTextColor=ink,focusedContainerColor=panel.copy(alpha=.75f),unfocusedContainerColor=panel.copy(alpha=.45f)))
}

@Composable
private fun ListCard(number:String,title:String,subtitle:String,panel:Color,ink:Color,muted:Color,accent:Color,click:()->Unit) {
 Surface(onClick=click,modifier=Modifier.fillMaxWidth().padding(vertical=5.dp).shadow(7.dp,RoundedCornerShape(17.dp)),shape=RoundedCornerShape(17.dp),color=panel,border=BorderStroke(1.dp,accent.copy(alpha=.34f))) {
  Row(Modifier.background(Brush.horizontalGradient(listOf(accent.copy(alpha=.09f),panel))).padding(14.dp),verticalAlignment=Alignment.CenterVertically) {
   Box(Modifier.size(42.dp).shadow(5.dp,RoundedCornerShape(13.dp)).clip(RoundedCornerShape(13.dp)).background(Brush.linearGradient(listOf(accent.copy(alpha=.3f),accent.copy(alpha=.08f)))).border(1.dp,accent.copy(alpha=.5f),RoundedCornerShape(13.dp)),contentAlignment=Alignment.Center){Text(number,color=accent,fontSize=13.sp,fontWeight=FontWeight.ExtraBold)}
   Spacer(Modifier.width(11.dp))
   Column(Modifier.weight(1f)){Text(title,color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(3.dp));Text(subtitle,color=muted,fontSize=10.sp,lineHeight=16.sp)}
   Text("‹",color=accent,fontSize=23.sp,fontWeight=FontWeight.Bold)
  }
 }
}

@Composable
private fun ContentPanel(title:String,body:String,panel:Color,ink:Color,action:(()->Unit)?=null) {
 Column(Modifier.fillMaxWidth().padding(vertical=6.dp).shadow(7.dp,RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp)).background(Brush.linearGradient(listOf(Purple.copy(alpha=.09f),panel,Blue.copy(alpha=.04f)))).border(1.dp,Purple.copy(alpha=.27f),RoundedCornerShape(18.dp)).padding(15.dp)) {
  Text(title,color=Gold,fontSize=12.sp,fontWeight=FontWeight.Bold)
  Spacer(Modifier.height(7.dp))
  Text(body,color=ink,fontSize=13.sp,lineHeight=23.sp)
  if(action!=null) TextButton(onClick=action,contentPadding=PaddingValues(0.dp)){Text("کپی متن این بخش  ↗",color=Cyan,fontSize=11.sp,fontWeight=FontWeight.Bold)}
 }
}

private fun copyText(context:Context,text:String) {
 val clipboard=context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
 clipboard.setPrimaryClip(ClipData.newPlainText("ARVAN HOOK ENGINE",text))
}
@Composable
private fun Footer(muted:Color) {
 Column(Modifier.fillMaxWidth(),horizontalAlignment=Alignment.CenterHorizontally){
  Text("✦  ARVAN HOOK ENGINE  ✦",color=Gold,fontSize=10.sp,fontWeight=FontWeight.Bold)
  Spacer(Modifier.height(4.dp));Text("ENGINEER ATTENTION • CREATE IMPACT",color=muted,fontSize=8.sp,letterSpacing=1.sp)
  Spacer(Modifier.height(4.dp));Text("OFFLINE RULE-BASED EDITION",color=muted,fontSize=8.sp)
 }
}