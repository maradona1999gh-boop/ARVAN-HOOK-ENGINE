package com.arvan.hookengine

data class HookQualityReport(
    val score: Int,
    val audienceFit: Boolean,
    val painRelevance: Boolean,
    val specificity: Boolean,
    val detectedCliches: List<String>,
    val recommendations: List<String>
)

/**
 * Explainable offline editorial checks. The score is a heuristic checklist,
 * not a prediction of engagement, conversion, or sales.
 */
object HookQualityEngineCore {
    private val cliches = listOf(
        "راز موفقیت", "راز مخفی", "با این روش", "فقط کافیه", "تضمینی",
        "انفجاری", "جادویی", "بهترین روش", "هیچ کس بهت نمیگه", "متفاوت شو"
    )

    fun analyze(hook: String, audience: String, pain: String): HookQualityReport {
        val text = hook.trim()
        val audienceFit = audience.isNotBlank() && text.contains(audience.trim(), ignoreCase = true)
        val painRelevance = pain.isNotBlank() && text.contains(pain.trim(), ignoreCase = true)
        val detected = cliches.filter { text.contains(it, ignoreCase = true) }
        val specificity = text.length in 35..190 &&
            listOf("وقتی", "مشتری", "سفارش", "قبل از", "دیروز", "ساعت", "در دایرکت", "در استوری")
                .any { text.contains(it, ignoreCase = true) }
        var score = 45
        if (audienceFit) score += 15
        if (painRelevance) score += 15
        if (specificity) score += 10
        if (text.contains("?") || text.contains("؟")) score += 5
        score -= (detected.size * 10).coerceAtMost(30)
        val recommendations = buildList {
            if (!audienceFit) add("آواتار را دقیق‌تر مشخص کن؛ قلاب باید برای یک گروه قابل تشخیص نوشته شود.")
            if (!painRelevance) add("درد یا مانع واقعی مخاطب را به شکل طبیعی به قلاب وصل کن.")
            if (!specificity) add("یک موقعیت، رفتار، زمان یا جزئیات قابل مشاهده اضافه کن.")
            if (detected.isNotEmpty()) add("عبارت‌های کلیشه‌ای را با جزئیات واقعی و زاویه اختصاصی جایگزین کن.")
            if (isEmpty()) add("ساختار اولیه مناسب است؛ حالا صحت جزئیات و قابلیت اثبات وعده را بررسی کن.")
        }
        return HookQualityReport(score.coerceIn(0, 100), audienceFit, painRelevance, specificity, detected, recommendations)
    }
}
