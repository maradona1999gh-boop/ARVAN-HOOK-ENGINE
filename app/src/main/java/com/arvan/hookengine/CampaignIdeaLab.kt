package com.arvan.hookengine

import android.content.ClipData
import android.content.ClipboardManager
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
fun CampaignIdeaLabPage(panel:Color,ink:Color,muted:Color,back:()->Unit){
 val ctx=LocalContext.current
 val projectRepository=remember(ctx){CampaignProjectRepository(ctx)}
 var savedCount by remember{mutableIntStateOf(projectRepository.getAll().size)}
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
   val lenses=listOf("درد روزمره" to "کدام لحظه تکراری بیشترین اصطکاک را ایجاد می‌کند؟","هزینه پنهان" to "این مشکل چه زمان، پول، انرژی یا فرصتی را می‌گیرد؟","لذت و هویت" to "مخاطب بعد از حل مسئله چه تجربه‌ای می‌خواهد؟","باور شکنی" to "کدام باور رایج درباره این دسته محصول ناقص است؟","لحظه انتخاب" to "مشتری بین چه گزینه‌هایی و با چه تردیدی تصمیم می‌گیرد؟","داستان بنیان‌گذار" to "چرا محصول ساخته شد و چه مسئله‌ای را حل می‌کند؟","اثبات و شفافیت" to "چه چیزی را می‌توان نشان داد، نه فقط ادعا کرد؟","ضدانتخاب" to "چه کسی یا چه شرایطی برای این محصول مناسب نیست؟","مناسبت و موقعیت" to "چه زمانی نیاز به محصول فعال می‌شود؟","جایگزین‌ها" to "مخاطب امروز به‌جای محصول از چه چیزی استفاده می‌کند؟","ارزش افزوده" to "چه مکملی تجربه استفاده را کامل می‌کند؟","جامعه و تعلق" to "مخاطب می‌خواهد عضو چه گروهی باشد؟")
   lenses.forEachIndexed{i,l->IdeaCard((i+1).toString()+". "+l.first,l.second+"\n\nکانسپت اولیه: "+audience+" از زاویه «"+l.first+"» به "+product+" نگاه می‌کند؛ بررسی کن چه نمونه واقعی این زاویه را ثابت می‌کند.",panel,ink)}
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
    savedCount=projectRepository.getAll().size
    Toast.makeText(ctx,"پروژه به‌صورت آفلاین ذخیره شد",Toast.LENGTH_SHORT).show()
   },modifier=Modifier.fillMaxWidth().padding(vertical=5.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF3454A4))){
    Text("ذخیره پروژه به‌صورت آفلاین • $savedCount پروژه",color=Color.White,fontWeight=FontWeight.Bold)
   }
   Button(onClick={val all="ARVAN CAMPAIGN IDEA LAB\nمحصول: "+product+"\nمخاطب: "+audience+"\nهدف: "+goal+"\n"+lenses.joinToString("\n"){it.first+": "+it.second};val cm=ctx.getSystemService(android.content.Context.CLIPBOARD_SERVICE) as ClipboardManager;cm.setPrimaryClip(ClipData.newPlainText("ARVAN Campaign Ideas",all));Toast.makeText(ctx,"نقشه ایده‌ها کپی شد",Toast.LENGTH_SHORT).show()},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF29BFCB))){Text("کپی نقشه ایده‌پردازی",color=Color(0xFF071525),fontWeight=FontWeight.Bold)}
  }
  Text("این موتور چارچوب آفلاین و قاعده‌محور است؛ ادعای تحقیق زنده بازار یا تحلیل رقبا ندارد. ایده‌ها باید با داده مشتری و شواهد واقعی اعتبارسنجی شوند.",color=muted,fontSize=10.sp,lineHeight=17.sp)
 }
}
@Composable private fun IdeaField(label:String,value:String,change:(String)->Unit,ink:Color){OutlinedTextField(value=value,onValueChange=change,label={Text(label)},modifier=Modifier.fillMaxWidth().padding(vertical=4.dp),shape=RoundedCornerShape(13.dp),colors=OutlinedTextFieldDefaults.colors(focusedTextColor=ink,unfocusedTextColor=ink,focusedBorderColor=Color(0xFF29E5E5)))}
@Composable private fun IdeaCard(title:String,body:String,panel:Color,ink:Color){Column(Modifier.fillMaxWidth().padding(vertical=5.dp).background(panel,RoundedCornerShape(15.dp)).border(1.dp,Color(0xFF328BFF).copy(alpha=.3f),RoundedCornerShape(15.dp)).padding(13.dp)){Text(title,color=Color(0xFFFFD166),fontSize=12.sp,fontWeight=FontWeight.Bold);Spacer(Modifier.height(6.dp));Text(body,color=ink,fontSize=12.sp,lineHeight=21.sp)}}
