package com.arvan.hookengine

import org.junit.Assert.*
import org.junit.Test

class ScenarioEngineCoreTest {
    private fun input(stage: CampaignStage) = ScenarioInput(
        product = "دوره آموزش فروش",
        audience = "صاحب آنلاین‌شاپ",
        pain = "بازدید هست اما سفارش نیست",
        desire = "فروش منظم",
        offer = "قیمت ویژه ۲ میلیون تومان",
        proof = "نمونه واقعی با اجازه انتشار",
        callToAction = "برای خرید پیام بده",
        stage = stage
    )

    @Test
    fun warmUpDoesNotExposeOfferOrSalesCallToAction() {
        val beats = ScenarioEngineCore.generate(input(CampaignStage.WARM_UP))
        val joined = beats.joinToString(" ") { it.body }
        assertFalse(joined.contains("قیمت ویژه"))
        assertFalse(joined.contains("۲ میلیون"))
        assertFalse(joined.contains("برای خرید پیام بده"))
        assertTrue(beats.last().body.contains("نظرسنجی"))
    }

    @Test
    fun salesStageCanPresentOfferAndSalesCallToAction() {
        val beats = ScenarioEngineCore.generate(input(CampaignStage.SALES))
        val joined = beats.joinToString(" ") { it.body }
        assertTrue(joined.contains("قیمت ویژه"))
        assertTrue(joined.contains("برای خرید پیام بده"))
    }

    @Test
    fun outputHasSixOrderedBeats() {
        val beats = ScenarioEngineCore.generate(input(CampaignStage.TRUST_BUILDING))
        assertEquals(6, beats.size)
        assertTrue(beats.first().title.contains("بکوب"))
        assertTrue(beats.last().title.contains("CTA"))
    }

    @Test
    fun nonSalesStagesDoNotReuseSalesCallToAction() {
        val salesCta = "برای خرید پیام بده"
        listOf(
            CampaignStage.TRUST_BUILDING,
            CampaignStage.OBJECTION_HANDLING,
            CampaignStage.PRE_LAUNCH,
            CampaignStage.FOLLOW_UP
        ).forEach { stage ->
            val joined = ScenarioEngineCore.generate(input(stage).copy(callToAction = salesCta))
                .joinToString(" ") { it.body }
            assertFalse("Sales CTA leaked into $stage", joined.contains(salesCta))
        }
    }

    @Test
    fun followUpUsesDecisionSupportRatherThanPurchasePressure() {
        val joined = ScenarioEngineCore.generate(input(CampaignStage.FOLLOW_UP))
            .joinToString(" ") { it.body }
        assertTrue(joined.contains("با اختیار خودت تصمیم بگیر"))
        assertFalse(joined.contains("برای خرید پیام بده"))
    }

    @Test
    fun rejectsMissingRequiredContext() {
        assertThrows(IllegalArgumentException::class.java) {
            ScenarioEngineCore.generate(input(CampaignStage.WARM_UP).copy(audience = " "))
        }
    }
}
