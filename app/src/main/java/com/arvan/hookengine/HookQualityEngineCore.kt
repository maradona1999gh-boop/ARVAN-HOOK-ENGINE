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
 * Explainable offline editorial checks.
 *
 * The score is a deterministic heuristic checklist. It is not a prediction
 * of engagement, conversion, or sales, and token overlap is not semantic NLP.
 */
object HookQualityEngineCore {
    private val phraseCliches = listOf(
        "راز موفقیت",
        "راز مخفی",
        "با این روش",
        "فقط کافیه",
        "تضمینی",
        "انفجاری",
        "جادویی",
        "بهترین روش",
        "هیچ کس بهت نمیگه",
        "متفاوت شو",
        "یک شبه",
        "بدون زحمت",
        "معجزه می کند",
        "معجزه می‌کنه",
        "در کمترین زمان"
    )

    private val structuralCliches = listOf(
        Regex("""راز\s+.{2,35}\s+(?:که|را)\s+(?:هیچ\s+کس|کسی)\s+(?:به\s+تو|بهت)?\s*نمی\s*گوید"""),
        Regex("""(?:فقط|تنها)\s+(?:کافیه|کافی\s+است)\s+.{2,45}(?:تا|و)\s+.{2,45}"""),
        Regex("""(?:با|در)\s+\d+\s*(?:روز|ساعت|دقیقه)\s+(?:به|ثروتمند|موفق|فروش)"""),
        Regex("""(?:همه|هر\s+کسی)\s+می\s+توان(?:د|ی)\s+.{2,45}(?:تضمینی|قطعی|حتماً)""")
    )

    private val specificitySignals = listOf(
        Regex("""\b\d+(?:[.,]\d+)?\b"""),
        Regex("""\d+\s*(?:روز|ساعت|دقیقه|هفته|ماه|بار|نفر|تومان|درصد)"""),
        Regex("""(?:وقتی|دیروز|امروز|دیشب|در\s+دایرکت|در\s+استوری|پشت\s+صندوق|سر\s+قرار|قبل\s+از\s+خرید)"""),
        Regex("""(?:می\s+فرستد|پیام\s+می\s+دهد|سبد\s+را\s+رها|قیمت\s+می\s+پرسد|سفارش\s+ثبت\s+نمی\s+شود)"""),
        Regex("""(?:قبل\s+از|بعد\s+از|در\s+لحظه|برای\s+بار\s+اول|سه\s+بار)""")
    )

    fun analyze(hook: String, audience: String, pain: String): HookQualityReport {
        val text = normalize(hook)
        val audienceFit = matchesContext(text, audience, 0.75f)
        val painRelevance = matchesContext(text, pain, 0.60f)

        val detected = buildList {
            phraseCliches.forEach { phrase ->
                if (normalize(phrase) in text) add(phrase)
            }
            structuralCliches.forEachIndexed { index, pattern ->
                if (pattern.containsMatchIn(text) && index !in 0 until phraseCliches.size) {
                    add("الگوی وعده/کنجکاوی کلی")
                }
            }
        }.distinct()

        val specificity = hook.trim().length in 25..220 &&
            specificitySignals.any { it.containsMatchIn(text) }

        var score = 30
        if (audienceFit) score += 18
        if (painRelevance) score += 18
        if (specificity) score += 15
        if (text.contains("?") || text.contains("؟")) score += 5
        if (text.length in 45..190) score += 4
        score -= (detected.size * 8).coerceAtMost(32)

        val recommendations = buildList {
            if (!audienceFit) {
                add("آواتار را با نشانه‌های قابل تشخیص وارد کن؛ صرفاً نام یک گروه کافی نیست.")
            }
            if (!painRelevance) {
                add("درد را به شکل یک اتفاق، رفتار یا مانع واقعی بازنویسی کن؛ نه یک عنوان کلی.")
            }
            if (!specificity) {
                add("یک صحنه قابل مشاهده اضافه کن: زمان، موقعیت، رفتار مشتری، عدد یا اتفاق مشخص.")
            }
            if (detected.isNotEmpty()) {
                add("قلاب از عبارت یا ساختار کلیشه‌ای استفاده می‌کند؛ وعده عمومی را با جزئیات اختصاصی و قابل بررسی جایگزین کن.")
            }
            if (hook.trim().length > 220) {
                add("قلاب طولانی است؛ یک ایده اصلی را نگه دار و توضیحات اضافه را حذف کن.")
            }
            if (isEmpty()) {
                add("ساختار اولیه مناسب است؛ صحت جزئیات و قابلیت اثبات هر ادعا را جداگانه بررسی کن.")
            }
        }

        return HookQualityReport(
            score = score.coerceIn(0, 100),
            audienceFit = audienceFit,
            painRelevance = painRelevance,
            specificity = specificity,
            detectedCliches = detected,
            recommendations = recommendations
        )
    }

    private fun matchesContext(hook: String, context: String, threshold: Float): Boolean {
        val normalized = normalize(context)
        if (normalized.isBlank()) return false
        if (normalized in hook) return true
        val tokens = meaningfulTokens(normalized)
        if (tokens.isEmpty()) return false
        val matched = tokens.count { token -> token in hook }
        return matched.toFloat() / tokens.size >= threshold
    }

    private fun meaningfulTokens(value: String): Set<String> =
        normalize(value).split(' ')
            .filter { it.length >= 2 && it !in setOf("برای", "از", "به", "با", "که", "این", "آن") }
            .toSet()

    private fun normalize(value: String): String =
        value.lowercase()
            .replace('ي', 'ی')
            .replace('ك', 'ک')
            .replace('ۀ', 'ه')
            .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
            .replace(Regex("[^آ-یa-z0-9۰-۹]+"), " ")
            .replace(Regex("\\s+"), " ")
            .trim()
}
