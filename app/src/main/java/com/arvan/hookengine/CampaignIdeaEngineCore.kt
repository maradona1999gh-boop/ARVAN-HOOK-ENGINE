package com.arvan.hookengine

data class CampaignIdeaAngle(val title: String, val diagnosticQuestion: String, val applicationPrompt: String)

/**
 * Offline campaign ideation lenses. These are structured prompts, not market
 * findings; each hypothesis must be validated against customer evidence.
 */
object CampaignIdeaEngineCore {
    fun generateAngles(product: String, audience: String, pain: String, desire: String): List<CampaignIdeaAngle> {
        require(product.isNotBlank()) { "Product must not be blank." }
        require(audience.isNotBlank()) { "Audience must not be blank." }
        require(pain.isNotBlank()) { "Pain point must not be blank." }
        val p = product.trim()
        val a = audience.trim()
        val problem = pain.trim()
        val outcome = desire.trim().ifBlank { "نتیجه مطلوب مخاطب" }
        val prompts = listOf(
            "درد روزمره" to "کدام لحظه تکراری بیشترین اصطکاک را ایجاد می‌کند؟",
            "هزینه پنهان" to "این مشکل چه زمان، پول، انرژی یا فرصتی را می‌گیرد؟",
            "لذت و هویت" to "مخاطب بعد از حل مسئله چه تجربه‌ای می‌خواهد؟",
            "باور شکنی" to "کدام باور رایج درباره این دسته محصول ناقص است؟",
            "لحظه انتخاب" to "مشتری بین چه گزینه‌هایی و با چه تردیدی تصمیم می‌گیرد؟",
            "داستان بنیان‌گذار" to "چرا محصول ساخته شد و چه مسئله‌ای را حل می‌کند؟",
            "اثبات و شفافیت" to "چه چیزی را می‌توان نشان داد، نه فقط ادعا کرد؟",
            "ضدانتخاب" to "چه کسی یا چه شرایطی برای این محصول مناسب نیست؟",
            "مناسبت و موقعیت" to "چه زمانی نیاز به محصول فعال می‌شود؟",
            "جایگزین‌ها" to "مخاطب امروز به‌جای محصول از چه چیزی استفاده می‌کند؟",
            "ارزش افزوده" to "چه مکملی تجربه استفاده را کامل می‌کند؟",
            "جامعه و تعلق" to "مخاطب می‌خواهد عضو چه گروهی باشد؟"
        )
        return prompts.map { (title, question) ->
            CampaignIdeaAngle(
                title = title,
                diagnosticQuestion = question,
                applicationPrompt = "$a از زاویه «$title» به $p نگاه می‌کند؛ بررسی کن چه نمونه واقعی این زاویه را ثابت می‌کند و آیا به مسئله «$problem» وصل است. برای نتیجه «$outcome» چه تغییر قابل مشاهده‌ای باید رخ دهد؟"
            )
        }
    }
}
