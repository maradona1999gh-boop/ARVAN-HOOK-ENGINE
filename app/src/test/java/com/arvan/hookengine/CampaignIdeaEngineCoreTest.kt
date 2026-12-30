package com.arvan.hookengine

import org.junit.Assert.*
import org.junit.Test

class CampaignIdeaEngineCoreTest {
    @Test
    fun producesTwelveDistinctIdeationLenses() {
        val angles = CampaignIdeaEngineCore.generateAngles(
            "دوره آموزش فروش", "صاحب آنلاین‌شاپ", "بازدید هست اما سفارش نیست", "فروش منظم"
        )
        assertEquals(12, angles.size)
        assertEquals(12, angles.map { it.title }.distinct().size)
        assertTrue(angles.all { it.diagnosticQuestion.isNotBlank() && it.applicationPrompt.isNotBlank() })
    }

    @Test
    fun anglesUseTheSuppliedProductAndAudienceContext() {
        val angles = CampaignIdeaEngineCore.generateAngles(
            "دوره آموزش فروش", "صاحب آنلاین‌شاپ", "بازدید هست اما سفارش نیست", "فروش منظم"
        )
        assertTrue(angles.all { it.applicationPrompt.contains("دوره آموزش فروش") })
        assertTrue(angles.all { it.applicationPrompt.contains("صاحب آنلاین‌شاپ") })
        assertTrue(angles.all { it.applicationPrompt.contains("بازدید هست اما سفارش نیست") })
    }

    @Test
    fun rejectsMissingRequiredInputs() {
        assertThrows(IllegalArgumentException::class.java) {
            CampaignIdeaEngineCore.generateAngles("", "مخاطب", "درد", "خواسته")
        }
    }
}
