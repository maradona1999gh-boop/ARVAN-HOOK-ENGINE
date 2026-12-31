package com.arvan.hookengine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CampaignDayPlanFactoryTest {
    @Test fun mapsWarmUpWithoutOfferLeak() {
        val plan = CampaignDayPlanFactory.create(1, "وارم‌آپ: موقعیت واقعی", "روایت مسئله.\nCTA: نظرسنجی")
        assertEquals(CampaignStage.WARM_UP, plan.stage)
        assertFalse(plan.referencesProductOffer)
        assertEquals("نظرسنجی", plan.callToAction)
    }

    @Test fun mapsObjectionHandlingSeparatelyFromTrustBuilding() {
        assertEquals(CampaignStage.OBJECTION_HANDLING, CampaignDayPlanFactory.stageFor("استراتژی: رفع اعتراض"))
        assertEquals(CampaignStage.TRUST_BUILDING, CampaignDayPlanFactory.stageFor("استراتژی: نمایش مدرک"))
    }

    @Test fun mapsPreparationSalesAndFollowUp() {
        assertEquals(CampaignStage.PRE_LAUNCH, CampaignDayPlanFactory.stageFor("آماده‌سازی خرید | مسیر اقدام"))
        val sale = CampaignDayPlanFactory.create(6, "روز فروش | پیشنهاد و اقدام", "قیمت و شرایط.\nCTA: ارسال سفارش")
        assertEquals(CampaignStage.SALES, sale.stage)
        assertTrue(sale.referencesProductOffer)
        assertEquals("ارسال سفارش", sale.callToAction)
        assertEquals(CampaignStage.FOLLOW_UP, CampaignDayPlanFactory.stageFor("پیگیری | پاسخ به تردیدها"))
        assertEquals(CampaignStage.FOLLOW_UP, CampaignDayPlanFactory.stageFor("تحلیل و پس از فروش | یادگیری"))
    }

    @Test fun strategyDoesNotRegressAfterObjectionHandling() {\n        val objection = CampaignDayPlanFactory.create(7, "استراتژی: رفع اعتراض", "پاسخ به تردید")\n        val next = CampaignDayPlanFactory.create(8, "استراتژی: ارزش پیشنهاد", "شرح ارزش")\n        val continued = CampaignDayPlanFactory.create(9, "استراتژی: زاویه تازه", "توضیح مسئله", objection.stage)\n        assertEquals(CampaignStage.OBJECTION_HANDLING, objection.stage)\n        assertEquals(CampaignStage.OBJECTION_HANDLING, CampaignDayPlanFactory.stageFor("استراتژی: ارزش پیشنهاد", objection.stage))\n        assertEquals(CampaignStage.OBJECTION_HANDLING, continued.stage)\n    }\n\n    @Test fun providesSafeFallbackCtasWhenEngineOmitsCtaLine() {
        val warm = CampaignDayPlanFactory.create(1, "وارم‌آپ: آموزش", "یک نکته آموزشی")
        assertFalse(warm.callToAction.contains("خرید"))
        assertFalse(warm.referencesProductOffer)
    }
}
