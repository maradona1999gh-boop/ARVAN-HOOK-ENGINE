package com.arvan.hookengine

import org.junit.Assert.*
import org.junit.Test

class HookQualityEngineCoreTest {
    @Test
    fun rewardsAudienceAndPainSpecificity() {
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
    fun flagsClichePhrasesAndProvidesRecommendations() {
        val report = HookQualityEngineCore.analyze(
            "راز موفقیت و بهترین روش برای فروش تضمینی",
            "صاحب آنلاین‌شاپ",
            "بازدید بدون سفارش"
        )
        assertTrue(report.detectedCliches.isNotEmpty())
        assertTrue(report.recommendations.isNotEmpty())
        assertTrue(report.score < 60)
    }

    @Test
    fun doesNotClaimQualityWithoutContext() {
        val report = HookQualityEngineCore.analyze("یک جمله عمومی برای همه", "", "")
        assertFalse(report.audienceFit)
        assertFalse(report.painRelevance)
        assertFalse(report.specificity)
    }
}
