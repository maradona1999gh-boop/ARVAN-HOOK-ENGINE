package com.arvan.hookengine

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class ScenarioPattern(val title:String,val phase:String,val formula:String,val purpose:String,val structure:String,val example:String)
val scenarioPatterns=listOf(
 ScenarioPattern("روایت لحظه بحرانی","وارم‌آپ","صحنه + اصطکاک + کشف","همزادپنداری و ورود به مسئله","زمان و مکان واقعی ← اتفاقی که کار را متوقف کرد ← کشف علت","ساعت تحویل سفارش بود؛ همه‌چیز آماده بود جز همان قطعه‌ای که کل ارسال را عقب انداخت."),
 ScenarioPattern("هزینه پنهان درد","وارم‌آپ","درد آشکار + پیامد + هزینه ادامه","بالابردن اهمیت مسئله بدون اغراق","موقعیت روزمره ← پیامد زمانی/مالی/احساسی ← سؤال تشخیصی","هر بار مشتری جواب نمی‌دهد فقط یک دایرکت از دست نمی‌رود؛ شاید فرصت فهمیدن تردید اصلی‌اش را هم از دست می‌دهی."),
 ScenarioPattern("باور اشتباه","وارم‌آپ","باور رایج + استثنا + دلیل","اصلاح ذهنیت و ایجاد زاویه تازه","باور آشنا ← موقعیتی که در آن جواب نمی‌دهد ← توضیح دقیق","همیشه استوری بیشتر راه‌حل نیست؛ وقتی پیام تکراری است، تعداد بیشتر فقط تکرار را زیاد می‌کند."),
 ScenarioPattern("آموزش یک قدمی","وارم‌آپ","مسئله + اقدام کوچک + نتیجه قابل مشاهده","ارزش‌دهی قبل از فروش","یک مشکل کوچک ← سه مرحله اجرا ← معیار سنجش","قبل از فرستادن قیمت، از مشتری بپرس دقیقاً بین کدام دو ویژگی مردد مانده."),
 ScenarioPattern("آینه مخاطب","وارم‌آپ","موقعیت آشنا + جزئیات + احساس","ساخت همزادپنداری","یک لحظه واقعی از روز مخاطب ← جزئیات حسی/گفت‌وگو ← نام‌گذاری مشکل","سه بار پیام قیمت را فرستادی؛ هر سه بار دیده شد و گفت‌وگو همان‌جا تمام شد."),
 ScenarioPattern("تصویر نتیجه","وارم‌آپ","وضعیت امروز + تغییر لازم + آینده ملموس","ساخت امید واقع‌بینانه","قبل از تغییر ← یک تغییر عملی ← نتیجه قابل مشاهده","تصور کن فردا بدانی هر استوری قرار است به کدام سؤال مشتری جواب بدهد."),
 ScenarioPattern("علت ریشه‌ای","استراتژی","نشانه + علت پنهان + توضیح","تغییر زاویه نگاه","نشانه قابل مشاهده ← فرضیه علت ← مثال یا شواهد","بازدید هست اما سفارش نیست؛ شاید مخاطب هنوز فرق پیشنهاد تو با گزینه‌های دیگر را نفهمیده."),
 ScenarioPattern("شکستن اعتراض","استراتژی","اعتراض + همدلی + پاسخ مستند","کاهش مقاومت ذهنی","اعتراض واقعی ← پذیرفتن منطق نگرانی ← پاسخ و مدرک","اگر از خرید آنلاین می‌ترسی، حق داری؛ این سه مرحله را قبل از پرداخت بررسی کن."),
 ScenarioPattern("قبل و بعد واقعی","استراتژی","وضعیت اولیه + فرایند + نتیجه مستند","اثبات ارزش راه‌حل","شرایط قبل ← اقدام انجام‌شده ← نتیجه قابل اثبات","قبل از مرتب‌کردن پاسخ‌های دایرکت، هر بار از صفر توضیح می‌دادیم؛ حالا مسیر پاسخ روشن‌تر است."),
 ScenarioPattern("دموی محصول","استراتژی","مسئله + نمایش عملکرد + محدودیت","اعتمادسازی با نمایش","مسئله را نشان بده ← محصول را در عمل نمایش بده ← بگو برای چه کسی مناسب نیست","این قابلیت دقیقاً این کار را انجام می‌دهد؛ اما اگر استفاده‌ات مورد دیگری است، این مدل مناسب تو نیست."),
 ScenarioPattern("مقایسه معیارمحور","استراتژی","گزینه A/B + معیار + انتخاب","کمک به تصمیم آگاهانه","دو گزینه واقعی ← معیارهای مقایسه ← جمع‌بندی بر اساس نیاز","برای انتخاب این دو مدل، فقط قیمت را نبین؛ دوام، نوع استفاده و خدمات را هم مقایسه کن."),
 ScenarioPattern("داستان مشتری","استراتژی","قبل + مانع + اقدام + نتیجه","اعتماد اجتماعی با کیس واقعی","موقعیت مشتری با اجازه ← چالش ← اقدام انجام‌شده ← نتیجه مستند","یکی از مشتری‌ها دقیقاً با همین سؤال روبه‌رو بود؛ این مسیر را امتحان کرد و این نتیجه قابل اندازه‌گیری را گرفت."),
 ScenarioPattern("ارزش‌چینی پیشنهاد","استراتژی","اجزا + کاربرد + ارزش","شفاف‌کردن پیشنهاد","هر جزء پیشنهاد ← مسئله‌ای که حل می‌کند ← جمع‌بندی ارزش","این دوره فقط ویدئو نیست؛ تمرین، بازخورد و مسیر اجرا هم دارد."),
 ScenarioPattern("هدیه معنادار","استراتژی","نیاز مکمل + هدیه + کاربرد","افزایش ارزش ادراک‌شده","نیاز مکمل خریدار ← معرفی هدیه واقعی ← توضیح زمان استفاده","برای اینکه بعد از خرید در اجرا تنها نمانی، این چک‌لیست هم همراه محصول است."),
 ScenarioPattern("رفع ابهام خرید","پیش‌فروش","سؤال پرتکرار + پاسخ دقیق + مسیر اقدام","آماده‌کردن مخاطب برای خرید","سؤال درباره پرداخت/تحویل/پشتیبانی ← پاسخ روشن ← CTA پرسش","بعد از ثبت سفارش چه اتفاقی می‌افتد؟ این مسیر از پرداخت تا دریافت محصول است."),
 ScenarioPattern("راهنمای ثبت‌نام","پیش‌فروش","آماده‌سازی + مراحل + تأیید","کاهش اصطکاک خرید","چه چیزی آماده شود ← مراحل ثبت‌نام ← پیام تأیید و پشتیبانی","برای ثبت‌نام فقط این سه مرحله را انجام بده؛ بعد از پرداخت پیام تأیید دریافت می‌کنی."),
 ScenarioPattern("پیشنهاد مستقیم","روز فروش","مخاطب + نتیجه + پیشنهاد + CTA","دعوت شفاف به خرید","چه کسی مناسب است ← چه چیزی دریافت می‌کند ← قیمت و شرایط ← CTA واحد","اگر می‌خواهی این مسیر را اجرا کنی، جزئیات دوره و شرایط ثبت‌نام اینجاست؛ برای شروع کلمه «شروع» را بفرست."),
 ScenarioPattern("فوریت واقعی","روز فروش","مهلت واقعی + دلیل + اقدام","تصمیم‌گیری بدون کمیابی ساختگی","مهلت/ظرفیت واقعی ← دلیل محدودیت ← اقدام تا موعد","ثبت‌نام این گروه تا امشب باز است چون شروع پشتیبانی از فرداست؛ اگر قصد حضور داری فرم را تکمیل کن."),
 ScenarioPattern("پاسخ به تردید نهایی","پیگیری","تردید + مدرک + تصمیم آزادانه","کمک به تصمیم مخاطب مردد","تردید پرتکرار ← پاسخ مستند ← انتخاب آگاهانه","اگر هنوز درباره زمان لازم برای دوره مطمئن نیستی، برنامه هفتگی را ببین و بعد تصمیم بگیر."),
 ScenarioPattern("پس از خرید","پس از فروش","خوشامد + شروع + پشتیبانی","تجربه خوب مشتری و کاهش ریزش","تبریک و خوشامد ← اولین قدم ← محل دریافت کمک","خوش اومدی؛ قدم اولت اینه که درس شروع را ببینی و تمرین اول را ارسال کنی.")
)

private fun scenarioCopy(context:Context,value:String){val cm=context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager;cm.setPrimaryClip(ClipData.newPlainText("ARVAN Scenario",value));Toast.makeText(context,"متن کپی شد",Toast.LENGTH_SHORT).show()}

@Composable
fun ScenarioStudioPage(panel:Color,ink:Color,muted:Color,back:()->Unit) {
 val context=LocalContext.current
 var product by remember{mutableStateOf("")};var audience by remember{mutableStateOf("")};var pain by remember{mutableStateOf("")};var desire by remember{mutableStateOf("")};var offer by remember{mutableStateOf("")};var proof by remember{mutableStateOf("")};var cta by remember{mutableStateOf("برای دریافت جزئیات، کلمه «اطلاعات» را بفرست")}
 var phase by remember{mutableStateOf("وارم‌آپ")};var result by remember{mutableStateOf<List<Pair<String,String>>>(emptyList())};var selectedPattern by remember{mutableIntStateOf(0)}
 Column(Modifier.fillMaxWidth()){
  PageHeader("موتور سناریونویسی","ARVAN SCENARIO ENGINE",back,ink)
  Text("سناریو را بر اساس آواتار، مرحله کمپین و هدف همان روز بساز. خروجی به شکل زنجیره استوری است، نه چند متن جدا از هم.",color=muted,fontSize=12.sp,lineHeight=21.sp)
  ScenarioField("محصول یا خدمت",product,{product=it},panel,ink);ScenarioField("آواتار دقیق مخاطب",audience,{audience=it},panel,ink);ScenarioField("درد یا مانع واقعی",pain,{pain=it},panel,ink);ScenarioField("نتیجه مطلوب",desire,{desire=it},panel,ink);ScenarioField("پیشنهاد یا راه‌حل (اختیاری)",offer,{offer=it},panel,ink);ScenarioField("مدرک واقعی اعتمادساز (اختیاری)",proof,{proof=it},panel,ink);ScenarioField("اقدام مورد انتظار / CTA",cta,{cta=it},panel,ink)
  Text("مرحله کمپین",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){listOf("وارم‌آپ","استراتژی","پیش‌فروش","روز فروش","پیگیری").forEach{FilterChip(selected=phase==it,onClick={phase=it},label={Text(it,fontSize=10.sp)})}}
  Text("الگوی پیشنهادی",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  val candidates=scenarioPatterns.withIndex().filter{it.value.phase==phase}.map{it.index}
  var selected by remember(phase){mutableIntStateOf(candidates.firstOrNull()?:0)}
  candidates.forEach{idx->FilterChip(selected=selected==idx,onClick={selected=idx},label={Text(scenarioPatterns[idx].title,fontSize=10.sp)})}
  Button(onClick={
   if(product.isBlank()||audience.isBlank()||pain.isBlank()){Toast.makeText(context,"محصول، مخاطب و درد را کامل کن",Toast.LENGTH_SHORT).show();result=emptyList()}
   else {
    selectedPattern=selected
    val pattern=scenarioPatterns[selected]
    val solution=if(phase=="وارم‌آپ")"یک مسیر آموزشی و قدم عملی برای کاهش «"+pain+"» و نزدیک‌شدن به «"+desire+"»" else offer.ifBlank{"مسیر مناسب برای کاهش «"+pain+"» و نزدیک‌شدن به «"+desire+"»"}
    val evidence=proof.ifBlank{"یک نمونه واقعی، دموی محصول یا تجربه قابل‌استناد آماده کن؛ ادعای بدون مدرک ننویس."}
    val bridge=if(phase=="وارم‌آپ") "مسیر آموزشی: $solution\n\n"+pattern.formula+"\n\nدر وارم‌آپ، پیشنهاد و قیمت را مطرح نکن؛ فقط یک قدم مفید و قابل اجرا نشان بده." else "مسیر پیشنهادی: $solution\n\n"+pattern.formula+"\n\n"+if(offer.isBlank())"راه‌حل را متناسب با واقعیت محصول معرفی کن." else "پیشنهاد: $offer"
    result=listOf(
     "۱ | بکوب • قلاب و مسئله" to "«$audience»؛ تا حالا شده وسط [موقعیت واقعی] با این مشکل روبه‌رو بشی: $pain؟\n\nاین شروع را با یک صحنه واقعی، جزئیات قابل دیدن و زبان خود مخاطب اجرا کن.",
     "۲ | عمیق‌سازی • همزادپنداری" to "این مسئله فقط همان لحظه اذیتت نمی‌کند؛ ممکن است [هزینه زمانی/مالی/احساسی واقعی] را هم به همراه داشته باشد.\n\nیک نمونه یا جزئیات واقعی از تجربه مخاطب اضافه کن؛ از بزرگ‌نمایی پرهیز کن.",
     "۳ | امید • امکان تغییر" to "خبر خوب این است که برای حرکت به سمت «$desire» لازم نیست همه‌چیز را یک‌باره عوض کنی. اولین قدم، شناخت علت و انتخاب مسیر درست است.\n\nیک اقدام کوچک و قابل اجرا آموزش بده.",
     "۴ | پل • معرفی مسیر" to bridge,
     "۵ | اعتماد • مدرک" to "برای اینکه فقط به حرف اکتفا نکنیم: $evidence\n\nمدرک باید واقعی، مرتبط و با اجازه انتشار باشد. نتیجه تضمینی نساز.",
     "۶ | اقدام • CTA" to if(phase=="روز فروش")"شرایط پیشنهاد، قیمت و نحوه دریافت را شفاف بنویس.\n\n$cta" else if(phase=="وارم‌آپ")"اگر این موقعیت را تجربه کردی، تجربه‌ات را بگو یا در نظرسنجی شرکت کن." else "اگر این مسئله برایت آشناست، تجربه‌ات را بگو یا سؤال اصلی‌ات را بپرس.\n\n"+cta
    )
   }
  },modifier=Modifier.fillMaxWidth().height(52.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF9B55FF)),shape=RoundedCornerShape(15.dp)){Text("ساخت سناریوی زنجیره‌ای",color=Color.White,fontWeight=FontWeight.Bold)}
  if(result.isNotEmpty()){
   val p=scenarioPatterns[selectedPattern]
   ScenarioPanel("الگوی استفاده‌شده: "+p.title,"روز مناسب: "+p.phase+"\nفرمول: "+p.formula+"\nهدف: "+p.purpose,panel,ink)
   result.forEach{(title,body)->ScenarioPanel(title,body,panel,ink){scenarioCopy(context,title+"\n\n"+body)}}
   OutlinedButton(onClick={scenarioCopy(context,result.joinToString("\n\n"){it.first+"\n"+it.second})},modifier=Modifier.fillMaxWidth()){Text("کپی کل سناریو",color=ink)}
  }
  Text("قبل از انتشار، جای‌خالی‌ها را با تجربه واقعی، آمار معتبر، مدرک و زبان برند خودت تکمیل کن. این موتور متن پایه می‌سازد؛ جایگزین شناخت محصول و بازبینی انسانی نیست.",color=muted,fontSize=10.sp,lineHeight=17.sp)
 }
}

@Composable
fun ScenarioBankPage(panel:Color,ink:Color,muted:Color,back:()->Unit){
 val context=LocalContext.current
 var filter by remember{mutableStateOf("همه")}
 Column(Modifier.fillMaxWidth()){
  PageHeader("بانک الگوهای سناریو","ARVAN SCENARIO BLUEPRINTS",back,ink)
  Text("الگوها را بر اساس روز کمپین انتخاب کن. هر الگو فرمول، هدف، زمان مناسب و نمونه دارد.",color=muted,fontSize=12.sp,lineHeight=20.sp)
  Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){listOf("همه","وارم‌آپ","استراتژی","پیش‌فروش","روز فروش","پیگیری","پس از فروش").forEach{FilterChip(selected=filter==it,onClick={filter=it},label={Text(it,fontSize=9.sp)})}}
  scenarioPatterns.filter{filter=="همه"||it.phase==filter}.forEachIndexed{idx,p->
   ScenarioPanel((idx+1).toString().padStart(2,'0')+" • "+p.title,"مرحله مناسب: "+p.phase+"\nفرمول: "+p.formula+"\nهدف: "+p.purpose+"\nساختار اجرا: "+p.structure+"\nنمونه: "+p.example,panel,ink){scenarioCopy(context,p.title+"\nفرمول: "+p.formula+"\nساختار: "+p.structure+"\nنمونه: "+p.example)}
  }
 }
}

@Composable
private fun ScenarioField(label:String,value:String,change:(String)->Unit,panel:Color,ink:Color){OutlinedTextField(value=value,onValueChange=change,label={Text(label)},modifier=Modifier.fillMaxWidth().padding(vertical=4.dp),shape=RoundedCornerShape(13.dp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Color(0xFF29E5E5),unfocusedBorderColor=Color(0xFF9B55FF).copy(alpha=.4f),focusedTextColor=ink,unfocusedTextColor=ink))}
@Composable
private fun ScenarioPanel(title:String,body:String,panel:Color,ink:Color,action:(()->Unit)?=null){Column(Modifier.fillMaxWidth().padding(vertical=6.dp).background(panel,RoundedCornerShape(15.dp)).border(1.dp,Color(0xFF9B55FF).copy(alpha=.3f),RoundedCornerShape(15.dp)).padding(13.dp)){Text(title,color=Color(0xFFFFD166),fontSize=12.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(6.dp));Text(body,color=ink,fontSize=12.sp,lineHeight=21.sp);if(action!=null)TextButton(onClick=action){Text("کپی الگو",color=Color(0xFF29E5E5))}}}
