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
    fun phasePartitionCoversEveryDayForSupportedDurations() {
        listOf(7, 8, 9, 10, 14, 21, 30, 60).forEach { total ->
            val phases = (0 until total).map { phase(it, total).first }
            assertEquals("Exactly one sales day for $total days", 1, phases.count { it.startsWith("روز فروش") })
            assertEquals("Every day has a phase for $total days", total, phases.size)
            assertTrue("No blank phase for $total days", phases.none { it.isBlank() })
            assertTrue(
                "Campaign ends with a post-sale follow-up/learning phase for $total days",
                phases.last().startsWith("پیگیری") || phases.last().startsWith("تحلیل و پس از فروش")
            )
        }
    }

    @Test
    fun blueprintPhaseMatchesCampaignPhaseForEveryDay() {
        listOf(7, 14, 21, 30).forEach { total ->
            (0 until total).forEach { day ->
                val phaseLabel = phase(day, total).first
                val phaseName = when {
                    phaseLabel.startsWith("وارم‌آپ") -> "وارم‌آپ"
                    phaseLabel.startsWith("استراتژی") -> "استراتژی"
                    phaseLabel.startsWith("آماده‌سازی خرید") -> "آماده‌سازی خرید"
                    phaseLabel.startsWith("روز فروش") -> "روز فروش"
                    else -> "پیگیری"
                }
                val blueprint = CampaignStrategyEngineCore.campaignBlueprint(
                    day, total, "دوره آموزش فروش", "صاحب آنلاین‌شاپ", "بازدید هست اما سفارش نیست",
                    "فروش منظم", "دوره با تمرین و بازخورد", "نمونه واقعی", "چک‌لیست", "۲ میلیون تومان", "ظرفیت واقعی"
                )
                assertTrue("Blueprint phase mismatch at day $day/$total", blueprint.contains("مرحله روز: $phaseName"))
            }
        }
    }

    @Test
    fun rejectsOutOfRangeDayAndDuration() {
        assertThrows(IllegalArgumentException::class.java) { phase(7) }
        assertThrows(IllegalArgumentException::class.java) { phase(0, 6) }
    }
}
