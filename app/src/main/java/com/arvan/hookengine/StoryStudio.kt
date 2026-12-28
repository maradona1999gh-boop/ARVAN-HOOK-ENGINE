package com.arvan.hookengine

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as NativeCanvas
import android.graphics.Color as NativeColor
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextDirectionHeuristics
import android.text.TextPaint
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.Font
import androidx.core.content.res.ResourcesCompat
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import kotlin.math.roundToInt

private data class StoryFontChoice(val title:String,val family:String,val weight:Int=Typeface.NORMAL)
private val storyFonts=listOf(StoryFontChoice("وزیرمتن","vazirmatn"),StoryFontChoice("استعداد","estedad"),StoryFontChoice("لاله‌زار","lalezar"),StoryFontChoice("شبنم","shabnam"),StoryFontChoice("ساحل","sahel"),StoryFontChoice("صمیم","samim"),StoryFontChoice("گندم","gandom"),StoryFontChoice("ساده","sans-serif"),StoryFontChoice("مدرن","sans-serif-medium",Typeface.BOLD),StoryFontChoice("ضخیم","sans-serif-black",Typeface.BOLD),StoryFontChoice("فشرده","sans-serif-condensed",Typeface.BOLD),StoryFontChoice("رسمی","serif"),StoryFontChoice("کلاسیک","serif-monospace"),StoryFontChoice("دست‌نویس","cursive"))
private val storyColors=listOf(0xFFFFFFFF,0xFF111827,0xFFFFD166,0xFF29E5E5,0xFFFF6B9A,0xFFB68CFF,0xFF7CFFB2,0xFFFF8A45,0xFFEF4444,0xFFF97316,0xFFEAB308,0xFF84CC16,0xFF22C55E,0xFF14B8A6,0xFF06B6D4,0xFF0EA5E9,0xFF3B82F6,0xFF6366F1,0xFF8B5CF6,0xFFA855F7,0xFFD946EF,0xFFEC4899,0xFFF43F5E,0xFF7F1D1D,0xFF78350F,0xFF713F12,0xFF365314,0xFF14532D,0xFF134E4A,0xFF164E63,0xFF1E3A8A,0xFF312E81,0xFF581C87,0xFF701A75,0xFF831843,0xFF374151)
private val storyStickers=listOf("✦","✧","♡","➜","❝","❞","★","✓","!","☼","●","◆")

@Composable
fun StoryStudioPage(panel:Color,ink:Color,muted:Color,back:()->Unit) {
 val context=LocalContext.current
 var source by remember { mutableStateOf<Bitmap?>(null) }
 var text by remember { mutableStateOf("متن استوری خودت را اینجا بنویس") }
 var secondaryText by remember { mutableStateOf("") }
 var position by remember { mutableFloatStateOf(50f) }
 var horizontalPosition by remember { mutableFloatStateOf(50f) }
 var sticker by remember { mutableStateOf("✦") }
 var color by remember { mutableLongStateOf(storyColors[0]) }
 var hue by remember { mutableFloatStateOf(0f) }
 var saturation by remember { mutableFloatStateOf(1f) }
 var brightness by remember { mutableFloatStateOf(1f) }
 var font by remember { mutableStateOf(storyFonts.first()) }
 var size by remember { mutableFloatStateOf(58f) }
 
 var textBox by remember { mutableIntStateOf(1) }
 var importedTypeface by remember { mutableStateOf<Typeface?>(null) }
 var importedFontName by remember { mutableStateOf("") }
 var exportBitmap by remember { mutableStateOf<Bitmap?>(null) }
 val photoPicker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> if(uri!=null) try { context.contentResolver.openInputStream(uri)?.use { source=BitmapFactory.decodeStream(it) } } catch (_:Exception) { Toast.makeText(context,"خواندن عکس ممکن نشد",Toast.LENGTH_SHORT).show() } }
 val fontPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if(uri!=null) try { val file=File(context.cacheDir,"arvan_font_"+System.currentTimeMillis()+".ttf"); context.contentResolver.openInputStream(uri)?.use { input->file.outputStream().use{input.copyTo(it)} }; importedTypeface=Typeface.createFromFile(file); importedFontName="فونت دلخواه"; Toast.makeText(context,"فونت وارد شد",Toast.LENGTH_SHORT).show() } catch (_:Exception) { Toast.makeText(context,"فایل فونت معتبر نیست",Toast.LENGTH_SHORT).show() } }
 val savePicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri -> val bmp=exportBitmap; if(uri!=null&&bmp!=null) try { context.contentResolver.openOutputStream(uri)?.use{bmp.compress(Bitmap.CompressFormat.PNG,100,it)}; Toast.makeText(context,"استوری ذخیره شد",Toast.LENGTH_LONG).show() } catch (_:Exception) { Toast.makeText(context,"ذخیره‌سازی ناموفق بود",Toast.LENGTH_SHORT).show() } }
 Column(Modifier.fillMaxWidth()){
  PageHeader("استودیو طراحی استوری","ARVAN STORY DESIGN STUDIO",back,ink)
  Text("عکس را از گالری خودت انتخاب کن؛ متن، فونت، رنگ، کادر و المان‌ها را روی همان عکس بچین و خروجی بگیر.",color=muted,fontSize=12.sp,lineHeight=21.sp)
  Spacer(Modifier.height(12.dp))
  Button(onClick={photoPicker.launch("image/*")},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF9B55FF)),shape=RoundedCornerShape(14.dp)){Text(if(source==null)"＋ انتخاب عکس از گوشی" else "تغییر عکس",color=Color.White,fontWeight=FontWeight.Bold)}
  Spacer(Modifier.height(13.dp))
  Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center) {
   Box(Modifier.widthIn(max=340.dp).fillMaxWidth(.86f).aspectRatio(9f/16f).clip(RoundedCornerShape(18.dp)).background(Color(0xFF10152C)).border(1.dp,Color(0xFF29E5E5).copy(alpha=.5f),RoundedCornerShape(18.dp)).pointerInput(Unit){detectDragGestures{change,drag->change.consume();horizontalPosition=(horizontalPosition+drag.x/10f).coerceIn(5f,95f);position=(position+drag.y/18f).coerceIn(5f,95f)}},contentAlignment=Alignment.Center) {
    if(source!=null) Image(source!!.asImageBitmap(),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop) else Column(horizontalAlignment=Alignment.CenterHorizontally){Text("ARVAN STORY CANVAS",color=Color(0xFF29E5E5),fontSize=10.sp,fontWeight=FontWeight.Bold);Text("عکس خودت را انتخاب کن",color=Color.White,fontSize=16.sp,fontWeight=FontWeight.Bold);Text("بدون عکس آماده؛ طراحی روی تصویر تو",color=Color.LightGray,fontSize=10.sp)}

    Column(Modifier.fillMaxWidth().align(Alignment.Center).padding(horizontal=20.dp).offset(x=((horizontalPosition-50f)*3.0f).dp,y=((position-50f)*3.33f).dp),horizontalAlignment=Alignment.CenterHorizontally) {
     if(sticker.isNotBlank()) Text(sticker,color=Color(color.toInt()),fontSize=34.sp,fontWeight=FontWeight.Bold)
     if(textBox>0) Box(Modifier.clip(RoundedCornerShape(if(textBox==2)2.dp else 12.dp)).background(when(textBox){1->Color.Black.copy(alpha=.65f);2->Color.White.copy(alpha=.88f);3->Color(0xFF6937BE).copy(alpha=.8f);4->Color(0xFFD2417D).copy(alpha=.8f);5->Color(0xFF1496A0).copy(alpha=.8f);6->Color(0xFFFFCD41).copy(alpha=.9f);7->Color(0xFF192D4B).copy(alpha=.75f);8->Color(0xFF141414).copy(alpha=.88f);9->Color(0xFFF8EED7).copy(alpha=.9f);10->Color(0xFF6E28D2).copy(alpha=.75f);11->Color.White.copy(alpha=.5f);else->Color.Transparent}).padding(horizontal=13.dp,vertical=9.dp)){Text(text,color=if(textBox==2)Color(0xFF111827) else Color(color.toInt()),fontSize=(size/3.2f).sp,fontWeight=FontWeight.Bold,fontFamily=when(font.family){"vazirmatn"->FontFamily(Font(R.font.vazirmatn_regular));"estedad"->FontFamily(Font(R.font.estedad_regular));"lalezar"->FontFamily(Font(R.font.lalezar_regular));"shabnam"->FontFamily(Font(R.font.shabnam_regular));"sahel"->FontFamily(Font(R.font.sahel_regular));"samim"->FontFamily(Font(R.font.samim_regular));"gandom"->FontFamily(Font(R.font.gandom_regular));"vazirmatn"->FontFamily(Font(R.font.vazirmatn_regular));"estedad"->FontFamily(Font(R.font.estedad_regular));"lalezar"->FontFamily(Font(R.font.lalezar_regular));"shabnam"->FontFamily(Font(R.font.shabnam_regular));"sahel"->FontFamily(Font(R.font.sahel_regular));"samim"->FontFamily(Font(R.font.samim_regular));"gandom"->FontFamily(Font(R.font.gandom_regular));"serif"->FontFamily.Serif;"cursive"->FontFamily.Cursive;"serif-monospace"->FontFamily.Monospace;else->FontFamily.SansSerif},textAlign=TextAlign.Center,lineHeight=(size/3.2f*1.25f).sp)} else Text(text,color=if(textBox==2)Color(0xFF111827) else Color(color.toInt()),fontSize=(size/3.2f).sp,fontWeight=FontWeight.Bold,fontFamily=when(font.family){"vazirmatn"->FontFamily(Font(R.font.vazirmatn_regular));"estedad"->FontFamily(Font(R.font.estedad_regular));"lalezar"->FontFamily(Font(R.font.lalezar_regular));"shabnam"->FontFamily(Font(R.font.shabnam_regular));"sahel"->FontFamily(Font(R.font.sahel_regular));"samim"->FontFamily(Font(R.font.samim_regular));"gandom"->FontFamily(Font(R.font.gandom_regular));"serif"->FontFamily.Serif;"cursive"->FontFamily.Cursive;"serif-monospace"->FontFamily.Monospace;else->FontFamily.SansSerif},textAlign=TextAlign.Center,lineHeight=(size/3.2f*1.25f).sp)
     if(secondaryText.isNotBlank()) Text(secondaryText,color=if(textBox==2)Color(0xFF111827) else Color(color.toInt()),fontSize=(size/4.8f).sp,fontWeight=FontWeight.Medium,fontFamily=FontFamily.SansSerif,textAlign=TextAlign.Center)
    }
    Text("پیش‌نمایش ۹:۱۶",Modifier.align(Alignment.BottomCenter).padding(bottom=7.dp),color=Color.White.copy(alpha=.7f),fontSize=8.sp)
   }
  }
  Spacer(Modifier.height(16.dp))
  Text("متن اصلی",color=ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
  OutlinedTextField(value=text,onValueChange={text=it},modifier=Modifier.fillMaxWidth().padding(top=6.dp),minLines=2,maxLines=5,shape=RoundedCornerShape(14.dp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Color(0xFF29E5E5),unfocusedBorderColor=Color(0xFF9B55FF).copy(alpha=.4f),focusedTextColor=ink,unfocusedTextColor=ink))
  Spacer(Modifier.height(13.dp))
  Text("فونت فارسی و انگلیسی",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  storyFonts.chunked(3).forEach { group->Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){group.forEach{item->FilterChip(selected=font==item,onClick={font=item;importedTypeface=when(item.family){"vazirmatn"->ResourcesCompat.getFont(context,R.font.vazirmatn_regular);"estedad"->ResourcesCompat.getFont(context,R.font.estedad_regular);"lalezar"->ResourcesCompat.getFont(context,R.font.lalezar_regular);"shabnam"->ResourcesCompat.getFont(context,R.font.shabnam_regular);"sahel"->ResourcesCompat.getFont(context,R.font.sahel_regular);"samim"->ResourcesCompat.getFont(context,R.font.samim_regular);"gandom"->ResourcesCompat.getFont(context,R.font.gandom_regular);else->null};importedFontName=item.title},label={Text(item.title,fontSize=10.sp)})}} }
  OutlinedButton(onClick={fontPicker.launch(arrayOf("font/ttf","font/otf","application/octet-stream"))},modifier=Modifier.fillMaxWidth()){Text(if(importedFontName.isBlank())"＋ واردکردن فونت TTF / OTF از گوشی" else "فونت دلخواه انتخاب شده ✓",color=ink,fontSize=11.sp)}
  Text("اندازه متن • "+size.roundToInt(),color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  Slider(value=size,onValueChange={size=it},valueRange=30f..110f)
  Text("موقعیت افقی متن",color=ink,fontSize=12.sp,fontWeight=FontWeight.Bold)
  Slider(value=horizontalPosition,onValueChange={horizontalPosition=it},valueRange=5f..95f)
  Text("موقعیت عمودی متن",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  Slider(value=position,onValueChange={position=it},valueRange=10f..90f)
  Text("رنگ متن • انتخاب آزاد در طیف کامل",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  Text("طیف رنگ",color=muted,fontSize=11.sp);Slider(value=hue,onValueChange={hue=it;color=Color.hsv(hue,saturation,brightness).toArgb().toLong()},valueRange=0f..360f)
  Text("اشباع رنگ",color=muted,fontSize=11.sp);Slider(value=saturation,onValueChange={saturation=it;color=Color.hsv(hue,saturation,brightness).toArgb().toLong()},valueRange=0f..1f)
  Text("روشنایی رنگ",color=muted,fontSize=11.sp);Slider(value=brightness,onValueChange={brightness=it;color=Color.hsv(hue,saturation,brightness).toArgb().toLong()},valueRange=0f..1f)
  storyColors.chunked(9).forEach{group->Row(Modifier.fillMaxWidth().padding(vertical=4.dp),horizontalArrangement=Arrangement.spacedBy(7.dp)){group.forEach{c->Surface(onClick={color=c},shape=RoundedCornerShape(50),color=Color(c.toInt()),modifier=Modifier.size(29.dp),border=BorderStroke(if(color==c)3.dp else 1.dp,if(color==c)Color(0xFF29E5E5) else muted.copy(alpha=.4f))){} }}}
  Text("کادر و پس‌زمینه متن",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  val boxStyles=listOf("بدون کادر","تیره مینیمال","روشن","بنفش","صورتی","فیروزه‌ای","زرد تأکیدی","حباب نرم","کپسولی","کاغذی","نئون","شیشه‌ای")
  boxStyles.chunked(3).forEach{group->Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){group.forEach{label->val idx=boxStyles.indexOf(label);FilterChip(selected=textBox==idx,onClick={textBox=idx},label={Text(label,fontSize=9.sp)})}}}
  Text("استیکر و المان",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  storyStickers.chunked(6).forEach{group->Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){group.forEach{s->OutlinedButton(onClick={sticker=s},contentPadding=PaddingValues(7.dp)){Text(s,color=ink,fontSize=17.sp)}}}}
  TextButton(onClick={sticker=""}){Text("حذف استیکر",color=muted)}
  Button(onClick={if(source==null)Toast.makeText(context,"اول عکس خودت را انتخاب کن",Toast.LENGTH_SHORT).show() else {exportBitmap=renderArvanStory(source!!,text,secondaryText,sticker,color.toInt(),size,position,horizontalPosition,font,importedTypeface,textBox);savePicker.launch("ARVAN-Story-"+System.currentTimeMillis()+".png")}},modifier=Modifier.fillMaxWidth().height(52.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF29E5E5)),shape=RoundedCornerShape(15.dp)){Text("ذخیره خروجی PNG باکیفیت",color=Color(0xFF061326),fontWeight=FontWeight.ExtraBold)}
  Text("عکس فقط از گالری خودت انتخاب می‌شود. فونت‌های سیستمی و فایل TTF/OTF دلخواه قابل استفاده‌اند؛ از فونت‌های دارای مجوز استفاده کن.",color=muted,fontSize=10.sp,lineHeight=17.sp)
 }
}

private fun renderArvanStory(source:Bitmap,text:String,secondaryText:String,sticker:String,color:Int,size:Float,position:Float,horizontalPosition:Float,font:StoryFontChoice,custom:Typeface?,textBox:Int):Bitmap {
 val w=1080;val h=1920;val out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);val canvas=NativeCanvas(out)
 val srcRatio=source.width.toFloat()/source.height;val dstRatio=w.toFloat()/h
 val src=if(srcRatio>dstRatio){val crop=(source.height*dstRatio).roundToInt();Rect((source.width-crop)/2,0,(source.width+crop)/2,source.height)}else{val crop=(source.width/dstRatio).roundToInt();Rect(0,(source.height-crop)/2,source.width,(source.height+crop)/2)}
 canvas.drawBitmap(source,src,Rect(0,0,w,h),Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))

 val typeface=custom?:Typeface.create(font.family,font.weight)
 val paint=TextPaint(Paint.ANTI_ALIAS_FLAG).apply{this.color=color;textSize=size*1.35f;this.typeface=typeface;textAlign=Paint.Align.CENTER;setShadowLayer(5f,1f,3f,NativeColor.BLACK)}
 if(sticker.isNotBlank()){val sp=Paint(Paint.ANTI_ALIAS_FLAG).apply{this.color=color;textSize=100f;textAlign=Paint.Align.CENTER;this.typeface=Typeface.DEFAULT_BOLD;setShadowLayer(7f,1f,3f,NativeColor.BLACK)};canvas.drawText(sticker,w/2f,790f,sp)}
 val layout=StaticLayout.Builder.obtain(text,0,text.length,paint,900).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(TextDirectionHeuristics.RTL).setIncludePad(false).build()
 val left=((w-layout.width)/2f)+(horizontalPosition-50f)*10f;val top=900f-layout.height/2f+(position-50f)*12f
 if(textBox>0){val bg=Paint(Paint.ANTI_ALIAS_FLAG).apply{this.color=when(textBox){1->NativeColor.argb(170,0,0,0);2->NativeColor.argb(225,255,255,255);3->NativeColor.argb(205,105,55,190);4->NativeColor.argb(205,210,65,125);5->NativeColor.argb(205,20,150,160);6->NativeColor.argb(225,255,205,65);7->NativeColor.argb(190,25,45,75);8->NativeColor.argb(220,20,20,20);9->NativeColor.argb(225,248,238,215);10->NativeColor.argb(185,110,40,210);11->NativeColor.argb(135,255,255,255);else->NativeColor.TRANSPARENT}};val radius=when(textBox){7->90f;8->65f;9->8f;else->28f};canvas.drawRoundRect(RectF(left-35f,top-28f,left+layout.width+35f,top+layout.height+28f),radius,radius,bg);if(textBox==2||textBox==6||textBox==9)paint.color=NativeColor.rgb(20,25,40)}
 canvas.save();canvas.translate(left,top);layout.draw(canvas);canvas.restore()
 if(secondaryText.isNotBlank()){val secondPaint=TextPaint(Paint.ANTI_ALIAS_FLAG).apply{this.color=if(textBox==2)NativeColor.rgb(20,25,40) else color;textSize=size*.72f;this.typeface=typeface;textAlign=Paint.Align.CENTER;setShadowLayer(3f,1f,2f,NativeColor.BLACK)};val second=StaticLayout.Builder.obtain(secondaryText,0,secondaryText.length,secondPaint,900).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(TextDirectionHeuristics.RTL).setIncludePad(false).build();canvas.save();canvas.translate(left,top+layout.height+50f);second.draw(canvas);canvas.restore()}
 return out
}
