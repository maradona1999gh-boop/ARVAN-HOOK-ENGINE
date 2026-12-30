package com.arvan.hookengine

import kotlin.math.roundToInt

data class HookResult(val text: String, val angle: String, val score: Int, val originality: Int)

/**
 * Offline engine foundation — scoring uses Kotlin's standard math utilities.
 * Deterministic, fully offline hook generation and heuristic evaluation.
 *
 * Scores are editorial heuristics, not predictions of attention, conversion, or sales.
 */
object HookEngineCore {
 fun generateHooks(product:String,audience:String,pain:String,desire:String,count:Int):List<HookResult> {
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
   "مخاطب نامناسب" to "اگر $audience انتظار داره $product بدون شناخت نیاز و شرایط استفاده، مشکل «$pain» رو حل کنه، شاید باید اول معیار انتخاب رو روشن کنه.",
   "آزمایش رفتاری" to "این بار وقتی با «$pain» روبه‌رو شدی، به‌جای واکنش همیشگی یک تغییر کوچک در روش استفاده از $product امتحان کن و نتیجه رو ثبت کن."
  )
  val chosen=mutableListOf<HookResult>()
  for(i in 0 until count*3) {
   val pair=templates[i%templates.size]
   val shift=i/templates.size
   val text=when(shift){0->pair.second;1->pair.second.replace("شاید","ممکنه").replace("اگر","وقتی");else->pair.second.replace("دقیقاً","واقعاً").replace("تصور کن","فرض کن")}
   val norm=normalize(text)
   val maxSimilarity=chosen.maxOfOrNull{similarity(normalize(it.text),norm)}?:0f
   val repeated=maxSimilarity>.76f
   if(!repeated) {
    val quality=scoreHook(text,audience,pain)
    val originality=(100-(maxSimilarity*100).roundToInt()).coerceIn(35,100)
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
}
