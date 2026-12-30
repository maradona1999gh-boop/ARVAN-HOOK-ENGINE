package com.arvan.hookengine

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun CreativeLabPage(panel:Color,ink:Color,muted:Color,back:()->Unit){
 val ctx=LocalContext.current
 var tab by remember{mutableIntStateOf(0)}
 var product by remember{mutableStateOf("")}
 var audience by remember{mutableStateOf("")}
 var pain by remember{mutableStateOf("")}
 var desire by remember{mutableStateOf("")}
 var hook by remember{mutableStateOf("")}
 var ready by remember{mutableStateOf(false)}
 Column(Modifier.fillMaxWidth()){
  PageHeader("کارگاه خلاقیت قلاب","ARVAN ANTI-CLICHÉ CREATIVE LAB",back,ink)
  Text("هدف این کارگاه، عوض‌کردن زاویه فکر است؛ نه جابه‌جایی چند کلمه در یک جمله تکراری.",color=muted,fontSize=12.sp,lineHeight=21.sp)
  SavedCampaignProjectPicker(ink,muted){project->
   product=project.product.name
   audience=project.avatars.joinToString("، "){it.label}
   pain=project.avatars.flatMap{it.pains}.distinct().joinToString("، ")
   desire=project.avatars.flatMap{it.desires}.distinct().joinToString("، ")
   hook=""
   ready=false
  }
  Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){listOf("آموزش","تشخیص کلیشه","موتور خلاقیت").forEachIndexed{i,s->FilterChip(selected=tab==i,onClick={tab=i;ready=false},label={Text(s,fontSize=10.sp)})}}
  if(tab==0){
   CreativeCard("۱. مشاهده قبل از نوشتن","به‌جای شروع از عبارت آماده، یک لحظه واقعی از روز مخاطب پیدا کن: زمان، مکان، رفتار، گفت‌وگو و پیامد. جزئیات باید واقعی یا به‌عنوان فرضیه مشخص باشند.",panel,ink)
   CreativeCard("۲. وارونه‌سازی فرض‌ها","یک باور رایج درباره محصول یا مشکل را بنویس. بپرس در چه شرایطی درست نیست و چه مدرکی این استثنا را نشان می‌دهد. خلاف‌گویی بدون دلیل خلاقیت نیست.",panel,ink)
   CreativeCard("۳. روش SCAMPER","جایگزین‌کردن، ترکیب‌کردن، سازگارکردن، تغییر اندازه، کاربرد تازه، حذف و وارونه‌سازی را روی پیام یا تجربه محصول امتحان کن.",panel,ink)
   CreativeCard("۴. تداعی اجباری","موضوع را به یک شیء، صحنه یا تجربه دیگر وصل کن؛ سپس شباهت واقعی پیدا کن. اگر نتوانی ارتباط را توضیح بدهی، تداعی فقط عجیب است.",panel,ink)
   CreativeCard("۵. تفکر واگرا","قبل از انتخاب، حداقل ۱۰ زاویه متفاوت بساز. سپس بر اساس تازگی، ارتباط با آواتار، قابلیت اثبات و امکان اجرا غربال کن.",panel,ink)
   CreativeCard("۶. چک‌لیست ضدکلیشه","آیا جمله را می‌توان برای هر محصولی گفت؟ آیا موقعیت مشخص دارد؟ آیا فقط چند کلمه عوض شده؟ آیا زاویه تازه به درد واقعی وصل است؟ آیا ادامه محتوا وعده را پاسخ می‌دهد؟",panel,ink)
  }else{
   CreativeField("محصول یا موضوع",product,{product=it},ink)
   CreativeField("آواتار دقیق مخاطب",audience,{audience=it},ink)
   CreativeField("درد یا مانع واقعی",pain,{pain=it},ink)
   CreativeField("نتیجه مطلوب (اختیاری)",desire,{desire=it},ink)
   if(tab==1)CreativeField("قلاب فعلی",hook,{hook=it},ink)
   Button(onClick={ready=product.isNotBlank()&&audience.isNotBlank()&&pain.isNotBlank()&&(tab==2||hook.isNotBlank());if(!ready)Toast.makeText(ctx,"اطلاعات اصلی را کامل کن",Toast.LENGTH_SHORT).show()},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF9B55FF))){Text(if(tab==1)"بررسی قلاب" else "کشف زاویه و تولید قلاب",color=Color.White)}
   if(ready&&tab==1){
    val report=HookQualityEngineCore.analyze(hook,audience,pain)
    val audienceStatus=if(report.audienceFit)"تأیید اولیه" else "نیازمند اصلاح"
    val painStatus=if(report.painRelevance)"تأیید اولیه" else "نیازمند اصلاح"
    val detailStatus=if(report.specificity)"دارد" else "ضعیف یا عمومی"
    val clicheStatus=if(report.detectedCliches.isEmpty())"موردی پیدا نشد" else report.detectedCliches.joinToString("، ")
    val reportText="امتیاز چک‌لیست: "+report.score+"/100"+
     "\nتناسب با آواتار: "+audienceStatus+
     "\nارتباط با درد: "+painStatus+
     "\nجزئیات مشخص: "+detailStatus+
     "\nعبارت‌های کلیشه‌ای: "+clicheStatus+
     "\n\nپیشنهادهای اصلاح:\n"+report.recommendations.joinToString("\n")+
     "\n\nبازنویسی پیشنهادی برای بررسی انسانی: «برای "+audience+"، وقتی "+pain+" اتفاق می‌افتد، کدام جزئیات کوچک نشان می‌دهد روش فعلی جواب نمی‌دهد؟»"+
     "\n\nاین امتیاز یک چک‌لیست قاعده‌محور آفلاین است؛ تضمین عملکرد یا پیش‌بینی فروش نیست."
    CreativeCard("گزارش ارزیابی قلاب",reportText,panel,ink)
   }
   if(ready&&tab==2){
    val angles=listOf("درد ملموس" to "یک لحظه واقعی که "+audience+" با "+pain+" روبه‌رو می‌شود را روایت کن.","هزینه پنهان" to "ادامه "+pain+" چه زمان، پول یا فرصتی را از "+audience+" می‌گیرد؟","لذت و آینده" to "بعد از رسیدن به "+desire+" کدام کار روزمره ساده‌تر می‌شود؟","باور شکنی" to "کدام باور رایج درباره "+product+" در بعضی شرایط درست نیست؟","لحظه تصمیم" to "چه ابهامی درست پیش از خرید "+product+" تصمیم را متوقف می‌کند؟","مقایسه معیارمحور" to "کدام معیار واقعی از ظاهر یا قیمت برای انتخاب مهم‌تر است؟","داستان واقعی" to "چه تجربه واقعی نشان می‌دهد چرا "+pain+" اهمیت دارد؟","ریشه پنهان" to "آیا نشانه‌ای که مخاطب می‌بیند علت اصلی "+pain+" است؟","ضدانتخاب" to "برای چه کسی یا چه شرایطی "+product+" مناسب نیست؟","تداعی غیرمنتظره" to "محصول را به یک موقعیت روزمره نامرتبط وصل کن و شباهت واقعی را پیدا کن.")
    angles.forEachIndexed{i,a->CreativeCard((i+1).toString()+". "+a.first,a.second+"\n\nنمونه شروع: "+a.second+" از یک صحنه واقعی و قابل مشاهده شروع کن.",panel,ink)}
   }
  }
  Text("نسخه فعلی آفلاین و قاعده‌محور است؛ برای ادعای بازار باید با مشتری، داده و شواهد واقعی اعتبارسنجی شود.",color=muted,fontSize=10.sp,lineHeight=17.sp)
 }
}
@Composable private fun CreativeField(label:String,value:String,change:(String)->Unit,ink:Color){OutlinedTextField(value=value,onValueChange=change,label={Text(label)},modifier=Modifier.fillMaxWidth().padding(vertical=4.dp),shape=RoundedCornerShape(13.dp),colors=OutlinedTextFieldDefaults.colors(focusedTextColor=ink,unfocusedTextColor=ink,focusedBorderColor=Color(0xFF29E5E5)))}
@Composable private fun CreativeCard(title:String,body:String,panel:Color,ink:Color){Column(Modifier.fillMaxWidth().padding(vertical=5.dp).background(panel,RoundedCornerShape(15.dp)).border(1.dp,Color(0xFF9B55FF).copy(alpha=.3f),RoundedCornerShape(15.dp)).padding(13.dp)){Text(title,color=Color(0xFFFFD166),fontSize=12.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(6.dp));Text(body,color=ink,fontSize=12.sp,lineHeight=21.sp)}}
