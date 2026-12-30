package com.arvan.hookengine

data class ScenarioInput(
    val product: String,
    val audience: String,
    val pain: String,
    val desire: String,
    val offer: String = "",
    val proof: String = "",
    val callToAction: String = "",
    val stage: CampaignStage
)

data class ScenarioBeat(val title: String, val body: String)

/**
 * Deterministic offline scenario rules. The warm-up stage deliberately excludes
 * direct offers and sales CTAs, regardless of optional offer fields in the input.
 */
object ScenarioEngineCore {
    fun generate(input: ScenarioInput): List<ScenarioBeat> {
        require(input.product.isNotBlank()) { "Product must not be blank." }
        require(input.audience.isNotBlank()) { "Audience must not be blank." }
        require(input.pain.isNotBlank()) { "Pain point must not be blank." }
        val product = input.product.trim()
        val audience = input.audience.trim()
        val pain = input.pain.trim()
        val desire = input.desire.trim().ifBlank { "نتیجه‌ای که مخاطب می‌خواهد" }
        val offer = input.offer.trim()
        val proof = input.proof.trim().ifBlank {
            "یک نمونه واقعی، دموی محصول یا تجربه قابل‌استناد آماده کن؛ ادعای بدون مدرک ننویس."
        }
        val warmUp = input.stage == CampaignStage.WARM_UP
        val bridge = if (warmUp) {
            "مسیر آموزشی: یک قدم عملی برای شناخت علت «$pain» و نزدیک‌شدن به «$desire» را آموزش بده.\n\nدر وارم‌آپ، پیشنهاد و قیمت را مطرح نکن."
        } else {
            val solution = offer.ifBlank { "مسیر مناسب برای کاهش «$pain» و نزدیک‌شدن به «$desire»" }
            "مسیر پیشنهادی: $solution\n\n" + if (offer.isBlank()) {
                "راه‌حل را متناسب با واقعیت محصول معرفی کن."
            } else {
                "پیشنهاد: $offer"
            }
        }
        val action = when (input.stage) {
            CampaignStage.WARM_UP -> "اگر این موقعیت را تجربه کردی، تجربه‌ات را بگو یا در نظرسنجی شرکت کن."
            CampaignStage.SALES -> "شرایط پیشنهاد، قیمت و نحوه دریافت را شفاف بنویس.\n\n" +
                input.callToAction.ifBlank { "برای دریافت جزئیات اقدام کن." }
            else -> "اگر این مسئله برایت آشناست، تجربه‌ات را بگو یا سؤال اصلی‌ات را بپرس.\n\n" +
                input.callToAction.ifBlank { "برای دریافت اطلاعات بیشتر سؤال بپرس." }
        }
        return listOf(
            ScenarioBeat("۱ | بکوب • قلاب و مسئله",
                "«$audience»؛ تا حالا شده وسط [موقعیت واقعی] با این مشکل روبه‌رو بشی: $pain؟\n\nاین شروع را با یک صحنه واقعی، جزئیات قابل دیدن و زبان خود مخاطب اجرا کن."),
            ScenarioBeat("۲ | عمیق‌سازی • همزادپنداری",
                "این مسئله فقط همان لحظه اذیتت نمی‌کند؛ ممکن است [هزینه زمانی/مالی/احساسی واقعی] را هم به همراه داشته باشد.\n\nیک نمونه یا جزئیات واقعی از تجربه مخاطب اضافه کن؛ از بزرگ‌نمایی پرهیز کن."),
            ScenarioBeat("۳ | امید • امکان تغییر",
                "خبر خوب این است که برای حرکت به سمت «$desire» لازم نیست همه‌چیز را یک‌باره عوض کنی. اولین قدم، شناخت علت و انتخاب مسیر درست است.\n\nیک اقدام کوچک و قابل اجرا آموزش بده."),
            ScenarioBeat("۴ | پل • معرفی مسیر", bridge),
            ScenarioBeat("۵ | اعتماد • مدرک",
                "برای اینکه فقط به حرف اکتفا نکنیم: $proof\n\nمدرک باید واقعی، مرتبط و با اجازه انتشار باشد. نتیجه تضمینی نساز."),
            ScenarioBeat("۶ | اقدام • CTA", action)
        )
    }
}
