package com.arvan.hookengine

import org.junit.Assert.*
import org.junit.Test

class CampaignModelsTest {
    private val product = ProductBrief(
        name = "دوره آموزش فروش",
        description = "آموزش فروش با استوری",
        features = listOf("تمرین عملی"),
        benefits = listOf("بهبود فرایند فروش")
    )
    private val avatar = AvatarProfile(
        id = "shop-owner",
        label = "صاحب آنلاین‌شاپ",
        context = "فروش از اینستاگرام",
        pains = listOf("بازدید بدون سفارش"),
        desires = listOf("فروش منظم")
    )

    @Test
    fun acceptsValidOfflineCampaignProject() {
        val project = CampaignProject(
            id = "campaign-1",
            name = "کمپین فروش زمستان",
            product = product,
            avatars = listOf(avatar),
            goal = CampaignGoal.SALES,
            durationDays = 7
        )
        assertEquals(7, project.durationDays)
        assertEquals(CampaignGoal.SALES, project.goal)
    }

    @Test
    fun rejectsCampaignWithoutTargetAvatar() {
        assertThrows(IllegalArgumentException::class.java) {
            CampaignProject("campaign-1", "کمپین", product, emptyList(), CampaignGoal.SALES, 7)
        }
    }

    @Test
    fun rejectsInvalidCampaignDuration() {
        assertThrows(IllegalArgumentException::class.java) {
            CampaignProject("campaign-1", "کمپین", product, listOf(avatar), CampaignGoal.SALES, 0)
        }
    }

    @Test
    fun warmUpCannotContainDirectProductOffer() {
        assertThrows(IllegalArgumentException::class.java) {
            CampaignDayPlan(
                dayNumber = 1,
                stage = CampaignStage.WARM_UP,
                objective = "آگاهی",
                coreMessage = "آموزش",
                callToAction = "نظر بده",
                referencesProductOffer = true
            )
        }
    }

    @Test
    fun verifiedEvidenceRetainsItsVerificationState() {
        val evidence = CampaignEvidence(
            title = "نمونه واقعی",
            description = "گزارش نتیجه مستند",
            evidenceType = EvidenceType.CASE_STUDY,
            isVerified = true
        )
        assertTrue(evidence.isVerified)
    }
}
