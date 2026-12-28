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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File
import kotlin.math.roundToInt

private data class StoryFontChoice(val title:String,val family:String,val weight:Int=Typeface.NORMAL)
private val storyFonts=listOf(StoryFontChoice("ساده","sans-serif"),StoryFontChoice("مدرن","sans-serif-medium",Typeface.BOLD),StoryFontChoice("ضخیم","sans-serif-black",Typeface.BOLD),StoryFontChoice("فشرده","sans-serif-condensed",Typeface.BOLD),StoryFontChoice("رسمی","serif"),StoryFontChoice("کلاسیک","serif-monospace"),StoryFontChoice("دست‌نویس","cursive"))
private val storyColors=listOf(0xFFFFFFFF,0xFF111827,0xFFFFD166,0xFF29E5E5,0xFFFF6B9A,0xFFB68CFF,0xFF7CFFB2,0xFFFF8A45)
private val storyStickers=listOf("✦","✧","♡","➜","❝","❞","★","✓","!","☼","●","◆")

@Composable
fun StoryStudioPage(panel:Color,ink:Color,muted:Color,back:()->Unit) {
 val context=LocalContext.current
 var source by remember { mutableStateOf<Bitmap?>(null) }
 var text by remember { mutableStateOf("متن استوری خودت را اینجا بنویس") }
 var secondaryText by remember { mutableStateOf("") }
 var position by remember { mutableFloatStateOf(50f) }
 var sticker by remember { mutableStateOf("✦") }
 var color by remember { mutableLongStateOf(storyColors[0]) }
 var font by remember { mutableStateOf(storyFonts.first()) }
 var size by remember { mutableFloatStateOf(58f) }
 var frame by remember { mutableIntStateOf(0) }
 var textBox by remember { mutableIntStateOf(1) }
 var importedTypeface by remember { mutableStateOf<Typeface?>(null) }
 var importedFontName by remember { mutableStateOf("") }
 var exportBitmap by remember { mutableStateOf<Bitmap?>(null) }
 val photoPicker=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri -> if(uri!=null) try { context.contentResolver.openInputStream(uri)?.use { source=BitmapFactory.decodeStream(it) } } catch (_:Exception) { Toast.makeText(context,"خواندن عکس ممکن نشد",Toast.LENGTH_SHORT).show() } }
 val fontPicker=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if(uri!=null) try { val file=File(context.cacheDir,"arvan_font_"+System.currentTimeMillis()+".ttf"); context.contentResolver.openInputStream(uri)?.use { input->file.outputStream().use{input.copyTo(it)} }; importedTypeface=Typeface.createFromFile(file); importedFontName="فونت دلخواه"; Toast.makeText(context,"فونت وارد شد",Toast.LENGTH_SHORT).show() } catch (_:Exception) { Toast.makeText(context,"فایل فونت معتبر نیست",Toast.LENGTH_SHORT).show() } }
 val savePicker=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("image/png")) { uri -> val bmp=exportBitmap; if(uri!=null&&bmp!=null) try { context.contentResolver.openOutputStream(uri)?.use{bmp.compress(Bitmap.CompressFormat.PNG,100,it)}; Toast.makeText(context,"استوری ذخیره شد",Toast.LENGTH_LONG).show() } catch (_:Exception) { Toast.makeText(context,"ذخیره‌سازی ناموفق بود",Toast.LENGTH_SHORT).show() } }
 Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
  PageHeader("استودیو طراحی استوری","ARVAN STORY DESIGN STUDIO",back,ink)
  Text("عکس را از گالری خودت انتخاب کن؛ متن، فونت، رنگ، کادر و المان‌ها را روی همان عکس بچین و خروجی بگیر.",color=muted,fontSize=12.sp,lineHeight=21.sp)
  Spacer(Modifier.height(12.dp))
  Button(onClick={photoPicker.launch("image/*")},modifier=Modifier.fillMaxWidth(),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF9B55FF)),shape=RoundedCornerShape(14.dp)){Text(if(source==null)"＋ انتخاب عکس از گوشی" else "تغییر عکس",color=Color.White,fontWeight=FontWeight.Bold)}
  Spacer(Modifier.height(13.dp))
  Box(Modifier.fillMaxWidth(),contentAlignment=Alignment.Center) {
   Box(Modifier.widthIn(max=340.dp).fillMaxWidth(.86f).aspectRatio(9f/16f).clip(RoundedCornerShape(18.dp)).background(Color(0xFF10152C)).border(1.dp,Color(0xFF29E5E5).copy(alpha=.5f),RoundedCornerShape(18.dp)),contentAlignment=Alignment.Center) {
    if(source!=null) Image(source!!.asImageBitmap(),null,Modifier.fillMaxSize(),contentScale=ContentScale.Crop) else Column(horizontalAlignment=Alignment.CenterHorizontally){Text("ARVAN STORY CANVAS",color=Color(0xFF29E5E5),fontSize=10.sp,fontWeight=FontWeight.Bold);Text("عکس خودت را انتخاب کن",color=Color.White,fontSize=16.sp,fontWeight=FontWeight.Bold);Text("بدون عکس آماده؛ طراحی روی تصویر تو",color=Color.LightGray,fontSize=10.sp)}
    if(frame>0) Box(Modifier.fillMaxSize().padding((if(frame==1)10 else if(frame==2)19 else 28).dp).border((if(frame==3)5 else 2).dp,when(frame){1->Color(0xFFFFD166);2->Color(0xFF29E5E5);else->Color(0xFFB68CFF)},RoundedCornerShape(if(frame==3)2.dp else 12.dp)))
    Column(Modifier.fillMaxWidth().align(Alignment.Center).padding(horizontal=20.dp).offset(y=((position-50f)*2.2f).dp),horizontalAlignment=Alignment.CenterHorizontally) {
     if(sticker.isNotBlank()) Text(sticker,color=Color(color),fontSize=34.sp,fontWeight=FontWeight.Bold)
     if(textBox>0) Box(Modifier.clip(RoundedCornerShape(if(textBox==2)2.dp else 12.dp)).background(when(textBox){1->Color.Black.copy(alpha=.55f);2->Color.White.copy(alpha=.86f);3->Color(0xFF9B55FF).copy(alpha=.72f);else->Color.Transparent}).padding(horizontal=13.dp,vertical=9.dp)){Text(text,color=if(textBox==2)Color(0xFF111827) else Color(color),fontSize=(size/3.2f).sp,fontWeight=FontWeight.Bold,fontFamily=when(font.family){"serif"->FontFamily.Serif;"cursive"->FontFamily.Cursive;"serif-monospace"->FontFamily.Monospace;else->FontFamily.SansSerif},textAlign=TextAlign.Center,lineHeight=(size/3.2f*1.25f).sp)} else Text(text,color=if(textBox==2)Color(0xFF111827) else Color(color),fontSize=(size/3.2f).sp,fontWeight=FontWeight.Bold,fontFamily=when(font.family){"serif"->FontFamily.Serif;"cursive"->FontFamily.Cursive;"serif-monospace"->FontFamily.Monospace;else->FontFamily.SansSerif},textAlign=TextAlign.Center,lineHeight=(size/3.2f*1.25f).sp)
     if(secondaryText.isNotBlank()) Text(secondaryText,color=if(textBox==2)Color(0xFF111827) else Color(color),fontSize=(size/4.8f).sp,fontWeight=FontWeight.Medium,fontFamily=FontFamily.SansSerif,textAlign=TextAlign.Center)
    }
    Text("پیش‌نمایش ۹:۱۶",Modifier.align(Alignment.BottomCenter).padding(bottom=7.dp),color=Color.White.copy(alpha=.7f),fontSize=8.sp)
   }
  }
  Spacer(Modifier.height(16.dp))
  Text("متن اصلی",color=ink,fontSize=14.sp,fontWeight=FontWeight.Bold)
  OutlinedTextField(value=text,onValueChange={text=it},modifier=Modifier.fillMaxWidth().padding(top=6.dp),minLines=2,maxLines=5,shape=RoundedCornerShape(14.dp),colors=OutlinedTextFieldDefaults.colors(focusedBorderColor=Color(0xFF29E5E5),unfocusedBorderColor=Color(0xFF9B55FF).copy(alpha=.4f),focusedTextColor=ink,unfocusedTextColor=ink))
  Spacer(Modifier.height(13.dp))
  Text("فونت فارسی و انگلیسی",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  storyFonts.chunked(3).forEach { group->Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){group.forEach{item->FilterChip(selected=font==item,onClick={font=item;importedTypeface=null},label={Text(item.title,fontSize=10.sp)})}} }
  OutlinedButton(onClick={fontPicker.launch(arrayOf("font/ttf","font/otf","application/octet-stream"))},modifier=Modifier.fillMaxWidth()){Text(if(importedFontName.isBlank())"＋ واردکردن فونت TTF / OTF از گوشی" else "فونت دلخواه انتخاب شده ✓",color=ink,fontSize=11.sp)}
  Text("اندازه متن • "+size.roundToInt(),color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  Slider(value=size,onValueChange={size=it},valueRange=30f..110f)
  Text("موقعیت عمودی متن",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)\n  Slider(value=position,onValueChange={position=it},valueRange=10f..90f)\n  Text("رنگ متن",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  Row(Modifier.fillMaxWidth().padding(vertical=8.dp),horizontalArrangement=Arrangement.spacedBy(9.dp)){storyColors.forEach{c->Surface(onClick={color=c},shape=RoundedCornerShape(50),color=Color(c),modifier=Modifier.size(31.dp),border=BorderStroke(if(color==c)3.dp else 1.dp,if(color==c)Color(0xFF29E5E5) else muted.copy(alpha=.4f))){} }}
  Text("کادر و پس‌زمینه متن",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){listOf("بدون کادر","تیره","روشن","بنفش").forEachIndexed{i,label->FilterChip(selected=textBox==i,onClick={textBox=i},label={Text(label,fontSize=10.sp)})}}
  Text("قاب عکس",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){listOf("بدون قاب","طلایی","فیروزه‌ای","نئونی").forEachIndexed{i,label->FilterChip(selected=frame==i,onClick={frame=i},label={Text(label,fontSize=10.sp)})}}
  Text("استیکر و المان",color=ink,fontSize=13.sp,fontWeight=FontWeight.Bold)
  storyStickers.chunked(6).forEach{group->Row(horizontalArrangement=Arrangement.spacedBy(5.dp)){group.forEach{s->OutlinedButton(onClick={sticker=s},contentPadding=PaddingValues(7.dp)){Text(s,color=ink,fontSize=17.sp)}}}}
  TextButton(onClick={sticker=""}){Text("حذف استیکر",color=muted)}
  Button(onClick={if(source==null)Toast.makeText(context,"اول عکس خودت را انتخاب کن",Toast.LENGTH_SHORT).show() else {exportBitmap=renderArvanStory(source!!,text,secondaryText,sticker,color.toInt(),size,position,font,importedTypeface,frame,textBox);savePicker.launch("ARVAN-Story-"+System.currentTimeMillis()+".png")}},modifier=Modifier.fillMaxWidth().height(52.dp),colors=ButtonDefaults.buttonColors(containerColor=Color(0xFF29E5E5)),shape=RoundedCornerShape(15.dp)){Text("ذخیره خروجی PNG باکیفیت",color=Color(0xFF061326),fontWeight=FontWeight.ExtraBold)}
  Text("عکس فقط از گالری خودت انتخاب می‌شود. فونت‌های سیستمی و فایل TTF/OTF دلخواه قابل استفاده‌اند؛ از فونت‌های دارای مجوز استفاده کن.",color=muted,fontSize=10.sp,lineHeight=17.sp)
 }
}

private fun renderArvanStory(source:Bitmap,text:String,secondaryText:String,sticker:String,color:Int,size:Float,position:Float,font:StoryFontChoice,custom:Typeface?,frame:Int,textBox:Int):Bitmap {
 val w=1080;val h=1920;val out=Bitmap.createBitmap(w,h,Bitmap.Config.ARGB_8888);val canvas=NativeCanvas(out)
 val srcRatio=source.width.toFloat()/source.height;val dstRatio=w.toFloat()/h
 val src=if(srcRatio>dstRatio){val crop=(source.height*dstRatio).roundToInt();Rect((source.width-crop)/2,0,(source.width+crop)/2,source.height)}else{val crop=(source.width/dstRatio).roundToInt();Rect(0,(source.height-crop)/2,source.width,(source.height+crop)/2)}
 canvas.drawBitmap(source,src,Rect(0,0,w,h),Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
 if(frame>0){val p=Paint(Paint.ANTI_ALIAS_FLAG).apply{style=Paint.Style.STROKE;strokeWidth=if(frame==3)22f else 12f;this.color=when(frame){1->NativeColor.rgb(255,209,102);2->NativeColor.rgb(41,229,229);else->NativeColor.rgb(182,140,255)}};canvas.drawRoundRect(RectF(30f,30f,1050f,1890f),if(frame==3)4f else 34f,if(frame==3)4f else 34f,p)}
 val typeface=custom?:Typeface.create(font.family,font.weight)
 val paint=TextPaint(Paint.ANTI_ALIAS_FLAG).apply{this.color=color;textSize=size*1.35f;this.typeface=typeface;textAlign=Paint.Align.CENTER;setShadowLayer(5f,1f,3f,NativeColor.BLACK)}
 if(sticker.isNotBlank()){val sp=Paint(Paint.ANTI_ALIAS_FLAG).apply{this.color=color;textSize=100f;textAlign=Paint.Align.CENTER;this.typeface=Typeface.DEFAULT_BOLD;setShadowLayer(7f,1f,3f,NativeColor.BLACK)};canvas.drawText(sticker,w/2f,790f,sp)}
 val layout=StaticLayout.Builder.obtain(text,0,text.length,paint,900).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(TextDirectionHeuristics.RTL).setIncludePad(false).build()
 val left=(w-layout.width)/2f;val top=900f-layout.height/2f+(position-50f)*12f
 if(textBox>0){val bg=Paint(Paint.ANTI_ALIAS_FLAG).apply{this.color=when(textBox){1->NativeColor.argb(155,0,0,0);2->NativeColor.argb(220,255,255,255);else->NativeColor.argb(190,155,85,255)}};canvas.drawRoundRect(RectF(left-35f,top-28f,left+layout.width+35f,top+layout.height+28f),if(textBox==2)4f else 28f,if(textBox==2)4f else 28f,bg);if(textBox==2)paint.color=NativeColor.rgb(20,25,40)}
 canvas.save();canvas.translate(left,top);layout.draw(canvas);canvas.restore()
 if(secondaryText.isNotBlank()){val secondPaint=TextPaint(Paint.ANTI_ALIAS_FLAG).apply{this.color=if(textBox==2)NativeColor.rgb(20,25,40) else color;textSize=size*.72f;this.typeface=typeface;textAlign=Paint.Align.CENTER;setShadowLayer(3f,1f,2f,NativeColor.BLACK)};val second=StaticLayout.Builder.obtain(secondaryText,0,secondaryText.length,secondPaint,900).setAlignment(Layout.Alignment.ALIGN_CENTER).setTextDirection(TextDirectionHeuristics.RTL).setIncludePad(false).build();canvas.save();canvas.translate(left,top+layout.height+50f);second.draw(canvas);canvas.restore()}
 return out
}
