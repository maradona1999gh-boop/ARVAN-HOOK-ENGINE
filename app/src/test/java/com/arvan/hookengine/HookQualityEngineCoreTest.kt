package com.arvan.hookengine

import org.junit.Assert.*
import org.junit.Test

class HookQualityEngineCoreTest {
    @Test
    fun rewardsAudiencePainAndObservableSpecificity() {
        val report = HookQualityEngineCore.analyze(
            "وقتی صاحب آنلاین‌شاپ در دایرکت قیمت می‌فرستد اما سفارش ثبت نمی‌شود، کجای مسیر قطع شده؟",
            "صاحب آنلاین‌شاپ",
            "سفارش ثبت نمی‌شود"
        )
        assertTrue(report.audienceFit)
        assertTrue(report.painRelevance)
        assertTrue(report.specificity)
        assertTrue(report.score >= 85)
    }

    @Test
    fun recognizesArabicLetterVariantsAndPartialContextOverlap() {
        val report = HookQualityEngineCore.analyze(
            "وقتی صاحب فروشگاه آنلاین قیمت را در دایرکت می‌فرستد اما مشتری سفارش نمی‌دهد؟",
            "صاحب فروشگاه آنلاين",
            "مشتری سفارش نمی‌دهد"
        )
        assertTrue(report.audienceFit)
        assertTrue(report.painRelevance)
    }

    @Test
    fun detectsPhraseClichesAndExplainsHowToImprove() {
        val report = HookQualityEngineCore.analyze(
            "راز موفقیت و بهترین روش برای فروش تضمینی",
            "صاحب آنلاین‌شاپ",
            "بازدید بدون سفارش"
        )
        assertTrue(report.detectedCliches.isNotEmpty())
        assertTrue(report.recommendations.any { it.contains("کلیشه") })
        assertTrue(report.score < 60)
    }

    @Test
    fun detectsStructuralCuriosityBaitAndGenericPromises() {
        val report = HookQualityEngineCore.analyze(
            "راز فروش بیشتر که هیچ کس بهت نمی گوید؛ فقط کافیه این کار را انجام بده تا نتیجه بگیری",
            "فروشنده آنلاین",
            "فروش کم"
        )
        assertTrue(report.detectedCliches.contains("الگوی وعده/کنجکاوی کلی"))
    }

    @Test
    fun doesNotRewardGenericTextWithoutContextOrObservableDetail() {
        val report = HookQualityEngineCore.analyze("یک جمله عمومی برای همه", "", "")
        assertFalse(report.audienceFit)
        assertFalse(report.painRelevance)
        assertFalse(report.specificity)
    }

    @Test
    fun doesNotTreatLengthAloneAsSpecificity() {
        val report = HookQualityEngineCore.analyze(
            "این یک جمله نسبتاً طولانی است که درباره موضوعی عمومی صحبت می‌کند و هیچ زمان یا رفتار مشخصی را نشان نمی‌دهد",
            "فروشنده",
            "مشکل"
        )
        assertFalse(report.specificity)
    }

    @Test
    fun scoringIsDeterministicAndBounded() {
        val hook = "وقتی مشتری در دایرکت قیمت را می‌پرسد و بعد از آن سفارش ثبت نمی‌کند، چه چیزی باعث این مکث شده؟"
        val first = HookQualityEngineCore.analyze(hook, "صاحب آنلاین‌شاپ", "سفارش ثبت نمی‌کند")
        val second = HookQualityEngineCore.analyze(hook, "صاحب آنلاین‌شاپ", "سفارش ثبت نمی‌کند")
        assertEquals(first, second)
        assertTrue(first.score in 0..100)
    }
}
