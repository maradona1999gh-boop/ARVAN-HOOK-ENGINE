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
 fun generateHooks(
  product: String,
  audience: String,
  pain: String,
  desire: String,
  count: Int,
  awarenessLevel: AwarenessLevel = AwarenessLevel.PROBLEM_AWARE,
  objection: String = "",
  audienceContext: String = "",
  campaignGoal: CampaignGoal? = null,
  verifiedEvidence: List<String> = emptyList()
 ): List<HookResult> {
  require(product.isNotBlank()) { "Product or service must not be blank." }
  require(audience.isNotBlank()) { "Target audience must not be blank." }
  require(pain.isNotBlank()) { "Primary pain point must not be blank." }
  require(count in 1..20) { "Requested hook count must be between 1 and 20." }
  val cleanProduct=product.trim()
  val cleanAudience=audience.trim()
  val cleanPain=pain.trim()
  val outcome=desire.trim().ifBlank{"نتیجه‌ای که دنبالش هستی"}
  val cleanObjection=objection.trim().ifBlank{"ابهام اصلی پیش از تصمیم"}
  val cleanContext=audienceContext.trim().ifBlank{"شرایط روزمره"}
  val awarenessTemplates = when (awarenessLevel) {
   AwarenessLevel.UNAWARE -> listOf(
    "نشانه پیش از آگاهی" to "برای $cleanAudience در $cleanContext، کدام اتفاق کوچک نشان می‌دهد روش فعلی دیگر به‌خوبی جواب نمی‌دهد؟",
    "رفتار نادیده" to "شاید $cleanAudience هنوز مسئله را به زبان نیاورده؛ اما وقتی $cleanPain در $cleanContext تکرار می‌شود، چه چیزی تغییر می‌کند؟",
    "لحظه قابل تشخیص" to "اگر $cleanAudience در $cleanContext با این نشانه روبه‌رو شود، احتمالاً قبل از شناخت علت چه واکنشی نشان می‌دهد؟"
   )
   AwarenessLevel.PROBLEM_AWARE -> listOf(
    "ریشه‌یابی مسئله" to "$cleanAudience می‌داند با «$cleanPain» روبه‌روست؛ اما کدام عامل در $cleanContext باعث تکرار آن می‌شود؟",
    "هزینه ادامه مسئله" to "وقتی «$cleanPain» برای $cleanAudience در $cleanContext ادامه پیدا می‌کند، چه زمان یا فرصتی از دست می‌رود؟",
    "تفکیک نشانه از علت" to "برای $cleanAudience، «$cleanPain» نشانه است یا علت اصلی هنوز در $cleanContext پنهان مانده؟"
   )
   AwarenessLevel.SOLUTION_AWARE -> listOf(
    "معیار انتخاب راه‌حل" to "$cleanAudience برای حل «$cleanPain» با چند راه روبه‌روست؛ در $cleanContext کدام معیار باید اولویت داشته باشد؟",
    "مقایسه روش‌ها" to "قبل از انتخاب راه‌حل برای «$cleanPain»، $cleanAudience باید چه تفاوتی را میان روش‌ها در $cleanContext بررسی کند؟",
    "هزینه انتخاب اشتباه" to "اگر $cleanAudience برای «$cleanPain» فقط بر اساس ظاهر راه‌حل تصمیم بگیرد، چه ریسکی در $cleanContext ایجاد می‌شود؟"
   )
   AwarenessLevel.PRODUCT_AWARE -> listOf(
    "رفع اعتراض محصول" to "$cleanAudience درباره $cleanProduct تردید دارد: «$cleanObjection». چه مدرک مشخصی می‌تواند این ابهام را روشن کند؟",
    "تناسب محصول با شرایط" to "آیا $cleanProduct برای شرایط واقعی $cleanAudience در $cleanContext مناسب است؟ این سه معیار را بررسی کن.",
    "اثبات به‌جای وعده" to "به‌جای تعریف کلی از $cleanProduct، کدام نمونه واقعی می‌تواند نگرانی $cleanAudience درباره «$cleanObjection» را پاسخ دهد؟"
   )
   AwarenessLevel.MOST_AWARE -> listOf(
    "تصمیم آگاهانه" to "$cleanAudience اطلاعات $cleanProduct را دارد؛ پیش از تصمیم نهایی، کدام شرط مهم هنوز باید روشن شود؟",
    "رفع مانع نهایی" to "اگر $cleanProduct با نیاز $cleanAudience هماهنگ است، آیا «$cleanObjection» تنها مانع باقی‌مانده برای اقدام است؟",
    "شفاف‌سازی اقدام" to "قبل از انتخاب $cleanProduct، $cleanAudience باید درباره قیمت، اجرا و پشتیبانی دقیقاً چه چیزی را بداند؟"
   )
  }
  val goalTemplates = when (campaignGoal) {
   CampaignGoal.AUDIENCE_GROWTH -> listOf(
    "رشد مخاطب هدفمند" to "اگر $cleanAudience دنبال محتوای مرتبط با «$cleanPain» است، چه نشانه‌ای کمک می‌کند بفهمد این صفحه برای اوست؟",
    "ارزش دنبال‌کردن" to "چه چیزی باعث می‌شود $cleanAudience به‌جای عبور از محتوای $cleanProduct، برای دریافت نکته بعدی برگردد؟"
   )
   CampaignGoal.LEAD_GENERATION -> listOf(
    "آمادگی برای ارتباط" to "قبل از اینکه $cleanAudience برای حل «$cleanPain» درخواست مشاوره بدهد، چه اطلاعاتی باید روشن باشد؟",
    "مانع ثبت سرنخ" to "چه ابهامی ممکن است باعث شود $cleanAudience با وجود نیاز به $cleanProduct، اطلاعات تماسش را ثبت نکند؟"
   )
   CampaignGoal.SALES -> listOf(
    "معیار تصمیم خرید" to "برای خرید $cleanProduct، $cleanAudience باید کدام معیار را با شرایط واقعی خودش تطبیق دهد؟",
    "تردید پیش از سفارش" to "اگر $cleanAudience هنوز برای سفارش $cleanProduct مکث می‌کند، کدام سؤال درباره نتیجه یا شرایط خرید بی‌پاسخ مانده؟"
   )
   CampaignGoal.REGISTRATION -> listOf(
    "تناسب ثبت‌نام" to "قبل از ثبت‌نام در $cleanProduct، $cleanAudience باید چه چیزی درباره زمان و سطح دوره بداند؟",
    "هزینه تعویق ثبت‌نام" to "اگر $cleanAudience تصمیم ثبت‌نام را عقب بیندازد، چه فرصت یادگیری مرتبط با «$cleanPain» را از دست می‌دهد؟"
   )
   CampaignGoal.RETENTION -> listOf(
    "ادامه استفاده" to "چه مانعی ممکن است باعث شود $cleanAudience استفاده از $cleanProduct را پیش از رسیدن به نتیجه متوقف کند؟",
    "پیشرفت قابل مشاهده" to "برای اینکه $cleanAudience ادامه مسیر با $cleanProduct را منطقی بداند، چه پیشرفت کوچکی باید قابل مشاهده باشد؟"
   )
   CampaignGoal.EDUCATION -> listOf(
    "یادگیری کاربردی" to "برای فهم بهتر «$cleanPain»، $cleanAudience کدام مفهوم را باید اول با یک مثال واقعی یاد بگیرد؟",
    "اصلاح یک برداشت" to "کدام برداشت نادرست درباره «$cleanPain» ممکن است مسیر یادگیری $cleanAudience را دشوار کند؟"
   )
   null -> emptyList()
  }
  val evidenceTemplates = verifiedEvidence
   .filter { it.isNotBlank() }
   .distinct()
   .take(3)
   .mapIndexed { index, evidence ->
    ("پشتوانه واقعی " + (index + 1)) to "در بررسی $cleanProduct، این شاهد ثبت‌شده وجود دارد: «${evidence.trim()}». این شاهد دقیقاً کدام بخش از نگرانی $cleanAudience درباره «$cleanPain» را روشن می‌کند؟"
   }
  val templates=awarenessTemplates+goalTemplates+evidenceTemplates+listOf(
   "درد ملموس" to "وقتی $cleanAudience برای $cleanProduct وقت می‌گذاره اما هنوز با «$cleanPain» درگیره، دقیقاً کجای مسیر گیر کرده؟",
   "کنجکاوی" to "یک جزئیات در استفاده از $cleanProduct هست که می‌تونه تجربه $cleanAudience از «$cleanPain» رو تغییر بده؛ اون جزئیات چیه؟",
   "تضاد" to "شاید راه‌حل «$cleanPain» برای $cleanAudience، بیشتر کار کردن با $cleanProduct نباشه؛ شاید اول باید یک چیز رو متفاوت ببینه.",
   "داستان" to "تصور کن $cleanAudience درست وسط انجام کار با $cleanProduct متوجه بشه که «$cleanPain» هنوز حل نشده؛ قدم بعدی چیه؟",
   "اشتباه رایج" to "یکی از اشتباه‌های رایج $cleanAudience اینه که موقع روبه‌روشدن با «$cleanPain»، قبل از بررسی علت سراغ راه‌حل بعدی می‌ره.",
   "نشانه پنهان" to "اگر $cleanAudience با وجود استفاده از $cleanProduct هنوز «$cleanPain» رو تجربه می‌کنه، شاید نشانه مهم‌تری رو نادیده گرفته.",
   "لذت و نتیجه" to "اگر $cleanAudience بتونه با انتخاب درست $cleanProduct از درگیری با «$cleanPain» کم کنه، چه چیزی در روزش تغییر می‌کنه؟",
   "همزادپنداری" to "احتمالاً برای $cleanAudience آشناست: $cleanProduct رو آماده کرده، اما درست وقتی کار باید جلو بره، «$cleanPain» دوباره خودش رو نشون می‌ده.",
   "هزینه تعویق" to "نادیده‌گرفتن «$cleanPain» برای $cleanAudience فقط یک دردسر کوچک نیست؛ ممکنه رسیدن به $outcome رو هم عقب بندازه.",
   "سؤال چالشی" to "اگر $cleanAudience همین امروز بخواد از $cleanProduct نتیجه بهتری بگیره، اول باید «$cleanPain» رو حل کنه یا روش استفاده‌اش رو تغییر بده؟",
   "آزمایش" to "یک بار به‌جای تکرار روش همیشگی، $cleanProduct رو با تمرکز روی علت «$cleanPain» بررسی کن؛ چه تفاوتی در نتیجه می‌بینی؟",
   "زاویه غیرمنتظره" to "شاید مسئله $cleanAudience خود $cleanProduct نباشه؛ شاید انتظاریه که بدون توجه به شرایط واقعی ازش داره.",
   "مکالمه واقعی" to "مشتری می‌گه «$cleanPain»؛ اما سؤال مهم اینه که قبل از این جمله، چه چیزی در تجربه‌اش اتفاق افتاده؟",
   "لحظه تصمیم" to "درست لحظه‌ای که $cleanAudience باید درباره $cleanProduct تصمیم بگیره، کدوم ابهام باعث می‌شه مکث کنه؟",
   "جزئیات نادیده" to "یک جزئیات کوچک در استفاده از $cleanProduct هست که ممکنه تجربه $cleanAudience از «$cleanPain» رو تغییر بده؛ کدوم جزئیاته؟",
   "هزینه فرصت" to "وقتی $cleanAudience برای حل «$cleanPain» تصمیم رو عقب می‌اندازه، چه فرصت مشخصی رو از دست می‌ده؟",
   "مقایسه معیارمحور" to "برای $cleanAudience، انتخاب $cleanProduct فقط بین ارزون و گرون نیست؛ کدوم معیار واقعاً به حل «$cleanPain» کمک می‌کنه؟",
   "قبل از خرید" to "قبل از اینکه برای حل «$cleanPain» سراغ $cleanProduct بری، این سه معیار رو بررسی کن تا انتخابت با نیازت هماهنگ باشه.",
   "مخاطب نامناسب" to "اگر $cleanAudience انتظار داره $cleanProduct بدون شناخت نیاز و شرایط استفاده، مشکل «$cleanPain» رو حل کنه، شاید باید اول معیار انتخاب رو روشن کنه.",
   "آزمایش رفتاری" to "این بار وقتی با «$cleanPain» روبه‌رو شدی، به‌جای واکنش همیشگی یک تغییر کوچک در روش استفاده از $cleanProduct امتحان کن و نتیجه رو ثبت کن."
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
    val quality=scoreHook(text,cleanAudience,cleanPain)
    val originality=(100-(maxSimilarity*100).roundToInt()).coerceIn(35,100)
    chosen.add(HookResult(text,pair.first,quality,originality))
   }
   if(chosen.size>=count) break
  }
  if(chosen.size<count) templates.forEach { pair ->
   if(chosen.size<count) {
    val text=pair.second.replace("شاید","در تجربه واقعی، ممکنه")
    if(chosen.none{similarity(normalize(it.text),normalize(text))>.72f}) chosen.add(HookResult(text,pair.first,scoreHook(text,cleanAudience,cleanPain),70))
   }
  }
  var extra = 0
  val extraPatterns = listOf(
   "برای $cleanAudience، قبل از انتخاب $cleanProduct یک سؤال مهم وجود داره: علت اصلی «$cleanPain» رو دقیقاً می‌شناسی؟",
   "یک موقعیت آشنا برای $cleanAudience: «$cleanPain». آیا روشی که برای $cleanProduct انتخاب کردی واقعاً با شرایطت سازگاره؟",
   "اگر هدف $outcome هست، اول باید بفهمی «$cleanPain» از کجا شروع می‌شه؛ نه اینکه فقط $cleanProduct رو عوض کنی.",
   "نقطه شروع متفاوت برای $cleanAudience اینه: به‌جای تمرکز روی $cleanProduct، علت «$cleanPain» رو بررسی کن.",
   "قبل از اینکه $cleanAudience سراغ راه‌حل بعدی بره، بهتره این سؤال رو جواب بده: چه چیزی «$cleanPain» رو تکرار می‌کنه؟",
   "گاهی چیزی که $cleanAudience از $cleanProduct انتظار داره با نیاز واقعی‌اش فرق داره؛ همین فاصله می‌تونه «$cleanPain» رو ادامه‌دار کنه.",
   "اگر $cleanAudience فقط یک بخش از مسیر رو تغییر بده، کدوم بخش بیشترین اثر رو روی «$cleanPain» می‌ذاره؟",
   "برای رسیدن به $outcome، شاید اولین قدم $cleanAudience نه خرید $cleanProduct، بلکه تشخیص دقیق «$cleanPain» باشه."
  )
  while (chosen.size < count && extra < extraPatterns.size) {
   val text = extraPatterns[extra]
   if (chosen.none { normalize(it.text) == normalize(text) }) {
    chosen.add(HookResult(text, "زاویه تکمیلی", scoreHook(text, cleanAudience, cleanPain), 75))
   }
   extra++
  }
  return chosen.take(count)
 }
 fun generateHooks(project: CampaignProject, avatar: AvatarProfile, count: Int): List<HookResult> {
  require(project.avatars.any { it.id == avatar.id }) {
   "Selected avatar must belong to the supplied campaign project."
  }
  val pain = avatar.pains.firstOrNull()?.takeIf { it.isNotBlank() }
   ?: project.product.description.takeIf { it.isNotBlank() }
   ?: project.product.name
  val desire = avatar.desires.firstOrNull().orEmpty()
  val objection = avatar.objections.firstOrNull().orEmpty()
  return generateHooks(
   product = project.product.name,
   audience = avatar.label,
   pain = pain,
   desire = desire,
   count = count,
   awarenessLevel = avatar.awarenessLevel,
   objection = objection,
   audienceContext = avatar.context,
   campaignGoal = project.goal,
   verifiedEvidence = project.evidence.filter { it.isVerified }.map { it.description }
  )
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
