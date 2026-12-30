package com.arvan.hookengine

import org.junit.Assert.*
import org.junit.Test

class CampaignStrategyEngineCoreTest {
    private fun phase(day: Int, total: Int = 7) =
        CampaignStrategyEngineCore.campaignPhase(
            day, total,
            "دوره آموزش فروش", "صاحب آنلاین‌شاپ", "بازدید هست اما سفارش نیست",
            "فروش منظم", "دوره با تمرین و بازخورد", "نمونه واقعی", "چک‌لیست", "۲ میلیون تومان", "ظرفیت واقعی"
        )

    @Test
    fun sevenDayCampaignHasWarmUpStrategyPreparationSalesAndFollowUp() {
        val phases = (0 until 7).map { phase(it).first }
        assertEquals(2, phases.count { it.startsWith("وارم‌آپ") })
        assertEquals(2, phases.count { it.startsWith("استراتژی") })
        assertEquals(1, phases.count { it.startsWith("آماده‌سازی خرید") })
        assertEquals(1, phases.count { it.startsWith("روز فروش") })
        assertEquals(1, phases.count { it.startsWith("پیگیری") })
    }

    @Test
    fun warmUpDoesNotRevealOfferPriceOrBonus() {
        val warmUp = phase(0).second
        assertFalse(warmUp.contains("دوره با تمرین"))
        assertFalse(warmUp.contains("۲ میلیون تومان"))
        assertFalse(warmUp.contains("چک‌لیست"))
        val blueprint = CampaignStrategyEngineCore.campaignBlueprint(
            0, 7, "دوره آموزش فروش", "صاحب آنلاین‌شاپ", "بازدید هست اما سفارش نیست",
            "فروش منظم", "دوره با تمرین و بازخورد", "نمونه واقعی", "چک‌لیست", "۲ میلیون تومان", "ظرفیت واقعی"
        )
        assertFalse(blueprint.contains("۲ میلیون تومان"))
    }

    @Test
    fun salesDayIncludesSuppliedOfferAndPrice() {
        val sales = phase(5).second
        assertTrue(sales.contains("دوره با تمرین"))
        assertTrue(sales.contains("۲ میلیون تومان"))
    }

    @Test
    fun rejectsOutOfRangeDayAndDuration() {
        assertThrows(IllegalArgumentException::class.java) { phase(7) }
        assertThrows(IllegalArgumentException::class.java) { phase(0, 6) }
    }
}
