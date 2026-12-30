package com.arvan.hookengine

import android.content.ClipData
import android.content.ClipboardManager
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
fun CampaignIdeaLabPage(panel:Color,ink:Color,muted:Color,back:()->Unit){
 val ctx=LocalContext.current
 val projectRepository=remember(ctx){CampaignProjectRepository(ctx)}
 var savedProjects by remember{mutableStateOf(projectRepository.getAll())}
 val exportBackupLauncher = rememberLauncherForActivityResult(
  contract = ActivityResultContracts.CreateDocument("application/json")
 ) { uri ->
  if(uri != null) {
   runCatching {
    ctx.contentResolver.openOutputStream(uri)?.bufferedWriter(Charsets.UTF_8)?.use {
     it.write(projectRepository.exportBackupJson())
    } ?: error("امکان نوشتن فایل وجود ندارد")
   }.onSuccess { Toast.makeText(ctx,"فایل پشتیبان ذخیره شد",Toast.LENGTH_SHORT).show() }
    .onFailure { Toast.makeText(ctx,"ذخیره پشتیبان ناموفق بود: ${it.message}",Toast.LENGTH_LONG).show() }
  }
 }
 val importBackupLauncher = rememberLauncherForActivityResult(
  contract = ActivityResultContracts.OpenDocument()
 ) { uri ->
  if(uri != null) {
   runCatching {
    val json = ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
     ?: error("امکان خواندن فایل وجود ندارد")
    projectRepository.restoreBackupJson(json)
   }.onSuccess { count ->
    savedProjects = projectRepository.getAll()
    Toast.makeText(ctx,"$count پروژه بازیابی شد؛ پروژه‌های قبلی حفظ شدند",Toast.LENGTH_LONG).show()
   }.onFailure { Toast.makeText(ctx,"فایل پشتیبان معتبر نیست یا قابل خواندن نیست: ${it.message}",Toast.LENGTH_LONG).show() }
  }
 }
 var product by remember{mutableStateOf("")};var category by remember{mutableStateOf("")};var audience by remember{mutableStateOf("")};var pain by remember{mutableStateOf("")};var desire by remember{mutableStateOf("")};var features by remember{mutableStateOf("")};var proof by remember{mutableStateOf("")};var offer by remember{mutableStateOf("")};var goal by remember{mutableStateOf("فروش")};var ready by remember{mutableStateOf(false)}
 Column(Modifier.fillMaxWidth()){
  PageHeader("اتاق فرمان ایده‌پردازی کمپین","ARVAN CAMPAIGN IDEA LAB",back,ink)
  Text("قبل از نوشتن استوری، زاویه‌های ورود به ذهن مخاطب و ایده مرکزی کمپین را کشف کن.",color=muted,fontSize=12.sp,lineHeight=21.sp)
  IdeaField("محصول یا خدمت",product,{product=it},ink);IdeaField("دسته محصول و جایگاه",category,{category=it},ink);IdeaField("مخاطب یا آواتارهای هدف",audience,{audience=it},ink);IdeaField("دردها و موانع خرید",pain,{pain=it},ink);IdeaField("خواسته‌ها و نتایج مطلوب",desire,{desire=it},ink);IdeaField("ویژگی‌ها و مزیت‌های واقعی",features,{features=it},ink);IdeaField("مدرک، نمونه یا شواهد",proof,{proof=it},ink);IdeaField("پیشنهاد، قیمت یا بونوس",offer,{offer=it},ink)
  Text("هدف کمپین",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){listOf("فروش","جذب مخاطب","معرفی محصول","اعتمادسازی","ثبت‌نام").forEach{FilterChip(selected=goal==it,onClick={goal=it},label={Text(it,fontSize=10.sp)})}}
  Button(onClick={ready=product.isNotBlank()&&audience.isNotBlank();if(!ready)Toast.makeText(ctx,"محصول و مخاطب را وارد کن",Toast.LENGTH_SHORT).show()},modifier=Modifier.fillMaxWidth().padding(vertical=8.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF9B55FF))){Text("تحلیل محصول و کشف ایده‌ها",color=Color.White,fontWeight=FontWeight.Bold)}
  if(ready){
   val p=pain.ifBlank{"مهم‌ترین مانع یا اصطکاک تجربه مشتری"}
   val d=desire.ifBlank{"نتیجه‌ای که مخاطب واقعاً می‌خواهد"}
   IdeaCard("خلاصه محصول","محصول: "+product+"\nدسته و جایگاه: "+category+"\nمخاطب: "+audience+"\nهدف: "+goal+"\nویژگی‌ها: "+features+"\nشواهد: "+proof+"\nپیشنهاد: "+offer,panel,ink)
   IdeaCard("فرضیه اولیه","درد: "+p+"\nخواسته: "+d+"\nاین‌ها فرضیه‌های ورودی‌اند، نه یافته قطعی بازار. با گفت‌وگو، دایرکت‌ها و داده مشتری اعتبارسنجی کن.",panel,ink)
   val lenses=CampaignIdeaEngineCore.generateAngles(product,audience,p,d)
   lenses.forEachIndexed{i,l->IdeaCard((i+1).toString()+". "+l.title,l.diagnosticQuestion+"\n\nکانسپت اولیه: "+audience+" از زاویه «"+l.title+"» به "+product+" نگاه می‌کند؛ بررسی کن چه نمونه واقعی این زاویه را ثابت می‌کند.",panel,ink)}
   IdeaCard("سه مسیر ایده مرکزی","۱) مسئله: «قبل از جست‌وجوی راه‌حل، لحظه‌ای را پیدا کن که "+p+" شروع می‌شود.»\n\n۲) نتیجه: «"+product+" را از زاویه تغییری معرفی کن که در تجربه روزمره "+audience+" ایجاد می‌کند.»\n\n۳) باورشکنی: «شاید معیار رایج انتخاب این محصول تمام ماجرا نباشد؛ معیار درست را آموزش بده.»",panel,ink)
   IdeaCard("نقشه تبدیل ایده به کمپین","وارم‌آپ: مسئله و موقعیت را بدون فروش مستقیم نشان بده.\nاستراتژی: باور، مانع، علت ریشه‌ای، مقایسه و نتیجه مطلوب را توسعه بده.\nاعتماد: دمو و نمونه واقعی.\nپیش‌فروش: پیشنهاد، قیمت، تحویل و پشتیبانی.\nفروش: ایده مرکزی + پیشنهاد + CTA واحد.\nپس از فروش: راهنمای شروع و تجربه مشتری.",panel,ink)
   IdeaCard("امتیازدهی ایده منتخب","به هر ایده از ۱ تا ۵ امتیاز بده: تازگی، تناسب با آواتار، قدرت روایت، قابلیت اثبات، تمایز و امکان اجرا. ایده‌ای را انتخاب کن که در مجموع قوی است؛ نه صرفاً عجیب‌ترین ایده.",panel,ink)
   Button(onClick={
    val avatarLabels=audience.split(Regex("[,،\n]")).map{it.trim()}.filter{it.isNotBlank()}.ifEmpty{listOf(audience.trim())}
    val featuresList=features.split(Regex("[,،\n]")).map{it.trim()}.filter{it.isNotBlank()}
    val evidenceItems=if(proof.isBlank()) emptyList() else listOf(CampaignEvidence("شواهد واردشده",proof.trim(),EvidenceType.OTHER,false))
    val goalValue=when(goal){
     "جذب مخاطب"->CampaignGoal.AUDIENCE_GROWTH
     "معرفی محصول"->CampaignGoal.EDUCATION
     "اعتمادسازی"->CampaignGoal.LEAD_GENERATION
     "ثبت‌نام"->CampaignGoal.REGISTRATION
     else->CampaignGoal.SALES
    }
    val project=CampaignProject(
     id=java.util.UUID.randomUUID().toString(),
     name=product.trim()+" | "+goal,
     product=ProductBrief(product.trim(),category.trim(),featuresList,if(desire.isBlank()) emptyList() else listOf(desire.trim()),offer.trim(),category.trim()),
     avatars=avatarLabels.mapIndexed{index,label->AvatarProfile("avatar-$index",label,"",if(pain.isBlank()) emptyList() else listOf(pain.trim()),if(desire.isBlank()) emptyList() else listOf(desire.trim()))},
     goal=goalValue,
     durationDays=7,
     evidence=evidenceItems
    )
    projectRepository.save(project)
    savedProjects=projectRepository.getAll()
    Toast.makeText(ctx,"پروژه به‌صورت آفلاین ذخیره شد",Toast.LENGTH_SHORT).show()
   },modifier=Modifier.fillMaxWidth().padding(vertical=5.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF3454A4))){
    Text("ذخیره پروژه به‌صورت آفلاین • ${savedProjects.size} پروژه",color=Color.White,fontWeight=FontWeight.Bold)
   }
   Button(onClick={val all="ARVAN CAMPAIGN IDEA LAB\nمحصول: "+product+"\nمخاطب: "+audience+"\nهدف: "+goal+"\n"+lenses.joinToString("\n"){it.title+": "+it.diagnosticQuestion};val cm=ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager;cm.setPrimaryClip(ClipData.newPlainText("ARVAN Campaign Ideas",all));Toast.makeText(ctx,"نقشه ایده‌ها کپی شد",Toast.LENGTH_SHORT).show()},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF29BFCB))){Text("کپی نقشه ایده‌پردازی",color=Color(0xFF071525),fontWeight=FontWeight.Bold)}
  }
  Column(Modifier.fillMaxWidth().padding(vertical=10.dp)) {
   Text("مدیریت پشتیبان آفلاین",color=ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
   Text("از پروژه‌های ذخیره‌شده فایل پشتیبان بگیر یا نسخه قبلی را بدون حذف پروژه‌های دیگر بازیابی کن.",color=muted,fontSize=11.sp,lineHeight=18.sp)
   Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(8.dp)) {
    OutlinedButton(onClick={exportBackupLauncher.launch("arvan-campaign-backup.json")},modifier=Modifier.weight(1f)) {
     Text("خروجی پشتیبان",color=ink,fontSize=11.sp)
    }
    OutlinedButton(onClick={importBackupLauncher.launch(arrayOf("application/json","text/json","*/*"))},modifier=Modifier.weight(1f)) {
     Text("بازیابی پشتیبان",color=ink,fontSize=11.sp)
    }
   }
  }
  if(savedProjects.isNotEmpty()){
   Spacer(Modifier.height(12.dp))
   Text("پروژه‌های ذخیره‌شده روی دستگاه",color=ink,fontSize=15.sp,fontWeight=FontWeight.Bold)
   savedProjects.forEach{saved->
    val savedGoalLabel=when(saved.goal){CampaignGoal.AUDIENCE_GROWTH->"جذب مخاطب";CampaignGoal.EDUCATION->"معرفی محصول";CampaignGoal.LEAD_GENERATION->"اعتمادسازی";CampaignGoal.REGISTRATION->"ثبت‌نام";CampaignGoal.SALES->"فروش";CampaignGoal.RETENTION->"حفظ مشتری"}
    IdeaCard(saved.name,"محصول: "+saved.product.name+"\nآواتارها: "+saved.avatars.joinToString("، "){it.label}+"\nهدف: "+savedGoalLabel,panel,ink)
    Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
     OutlinedButton(onClick={
      product=saved.product.name
      category=saved.product.positioning
      audience=saved.avatars.joinToString("، "){it.label}
      pain=saved.avatars.flatMap{it.pains}.distinct().joinToString("، ")
      desire=saved.avatars.flatMap{it.desires}.distinct().joinToString("، ")
      features=saved.product.features.joinToString("\n")
      proof=saved.evidence.joinToString("\n"){it.description}
      offer=saved.product.priceDescription
      goal=when(saved.goal){
       CampaignGoal.AUDIENCE_GROWTH->"جذب مخاطب"
       CampaignGoal.EDUCATION->"معرفی محصول"
       CampaignGoal.LEAD_GENERATION->"اعتمادسازی"
       CampaignGoal.REGISTRATION->"ثبت‌نام"
       else->"فروش"
      }
      ready=true
      Toast.makeText(ctx,"اطلاعات پروژه بارگذاری شد",Toast.LENGTH_SHORT).show()
     },modifier=Modifier.weight(1f)){Text("بارگذاری پروژه",color=ink)}
     OutlinedButton(onClick={
      projectRepository.delete(saved.id)
      savedProjects=projectRepository.getAll()
      Toast.makeText(ctx,"پروژه از دستگاه حذف شد",Toast.LENGTH_SHORT).show()
     }){Text("حذف",color=Color(0xFFFF7777))}
    }
   }
  }
  Text("این موتور چارچوب آفلاین و قاعده‌محور است؛ ادعای تحقیق زنده بازار یا تحلیل رقبا ندارد. ایده‌ها باید با داده مشتری و شواهد واقعی اعتبارسنجی شوند.",color=muted,fontSize=10.sp,lineHeight=17.sp)
 }
}
@Composable private fun IdeaField(label:String,value:String,change:(String)->Unit,ink:Color){OutlinedTextField(value=value,onValueChange=change,label={Text(label)},modifier=Modifier.fillMaxWidth().padding(vertical=4.dp),shape=RoundedCornerShape(13.dp),colors=OutlinedTextFieldDefaults.colors(focusedTextColor=ink,unfocusedTextColor=ink,focusedBorderColor=Color(0xFF29E5E5)))}
@Composable private fun IdeaCard(title:String,body:String,panel:Color,ink:Color){Column(Modifier.fillMaxWidth().padding(vertical=5.dp).background(panel,RoundedCornerShape(15.dp)).border(1.dp,Color(0xFF328BFF).copy(alpha=.3f),RoundedCornerShape(15.dp)).padding(13.dp)){Text(title,color=Color(0xFFFFD166),fontSize=12.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(6.dp));Text(body,color=ink,fontSize=12.sp,lineHeight=21.sp)}}
