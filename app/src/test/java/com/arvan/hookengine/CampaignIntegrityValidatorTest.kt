package com.arvan.hookengine

import org.junit.Assert.*
import org.junit.Test

class CampaignIntegrityValidatorTest {
    private val project = CampaignProject(
        id = "p1",
        name = "کمپین تست",
        product = ProductBrief("دوره فروش", "آموزش فروش", emptyList(), emptyList()),
        avatars = listOf(AvatarProfile("a1", "فروشنده", "اینستاگرام", listOf("کمبود سفارش"), listOf("فروش بیشتر"))),
        goal = CampaignGoal.SALES,
        durationDays = 7,
        evidence = listOf(CampaignEvidence("نمونه مشتری", "رضایت مشتری از فرایند آموزش", EvidenceType.CUSTOMER_TESTIMONIAL, false))
    )

    private fun plan(day: Int, stage: CampaignStage, message: String) =
        CampaignDayPlan(day, stage, "هدف $message", message, "تجربه‌ات را بگو")

    @Test
    fun flagsUnverifiedProofAndUnsupportedScarcity() {
        val findings = CampaignIntegrityValidator.validate(project, listOf(
            plan(1, CampaignStage.WARM_UP, "رضایت مشتری از فرایند آموزش و ظرفیت فقط ۳ نفر باقی مانده")
        ))
        assertTrue(findings.any { it.code == CampaignFindingCode.UNVERIFIED_EVIDENCE_USED })
        assertTrue(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_PROOF_CLAIM })
        assertTrue(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_SCARCITY })
    }

    @Test
    fun doesNotFlagScarcityWhenNumberedCapacityIsRecorded() {
        val grounded = project.copy(constraints = listOf("ظرفیت واقعی ۳ نفر"))
        val findings = CampaignIntegrityValidator.validate(grounded, listOf(
            plan(1, CampaignStage.SALES, "ظرفیت فقط ۳ نفر باقی مانده")
        ))
        assertFalse(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_SCARCITY })
    }

    @Test
    fun flagsSalesCtaAndOfferLeakOutsideAllowedStage() {
        val findings = CampaignIntegrityValidator.validate(project, listOf(
            plan(1, CampaignStage.WARM_UP, "قیمت و تخفیف دوره را ببین و سفارش بده"),
            plan(2, CampaignStage.TRUST_BUILDING, "برای خرید و پرداخت اقدام کن")
        ))
        assertTrue(findings.any { it.code == CampaignFindingCode.WARM_UP_OFFER_LEAK && it.dayNumber == 1 })
        assertTrue(findings.any { it.code == CampaignFindingCode.SALES_CTA_OUTSIDE_SALES && it.dayNumber == 2 })
    }

    @Test
    fun detectsStageRegressionAndPossibleNarrativeGap() {
        val findings = CampaignIntegrityValidator.validate(project, listOf(
            plan(1, CampaignStage.WARM_UP, "مسئله فروشگاه و سفارش مشتری"),
            plan(2, CampaignStage.SALES, "پیشنهاد سفارش و قیمت محصول"),
            plan(3, CampaignStage.TRUST_BUILDING, "گواهی فنی دستگاه صنعتی")
        ))
        assertTrue(findings.any { it.code == CampaignFindingCode.STAGE_REGRESSION })
        assertTrue(findings.any { it.code == CampaignFindingCode.POSSIBLE_NARRATIVE_GAP })
    }

    @Test
    fun unrelatedVerifiedCapacityDoesNotSupportDifferentScarcityNumber() {
        val grounded = project.copy(constraints = listOf("ظرفیت واقعی ۵ نفر"))
        val findings = CampaignIntegrityValidator.validate(grounded, listOf(
            plan(1, CampaignStage.SALES, "ظرفیت فقط ۳ نفر باقی مانده")
        ))
        assertTrue(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_SCARCITY })
    }

    @Test
    fun ordinaryUseOfOnlyDoesNotTriggerScarcityFinding() {
        val findings = CampaignIntegrityValidator.validate(project, listOf(
            plan(1, CampaignStage.WARM_UP, "فقط می‌خواهم روش پاسخ‌گویی به مشتری را توضیح بدهم")
        ))
        assertFalse(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_SCARCITY })
    }

    @Test
    fun salesPhaseLabelAloneDoesNotTriggerUnsupportedProofClaim() {
        val salesPlan = CampaignDayPlan(
            dayNumber = 5,
            stage = CampaignStage.SALES,
            objective = "روز فروش | پیشنهاد و اقدام",
            coreMessage = "قیمت و شرایط پیشنهاد را شفاف توضیح بده",
            callToAction = "ارسال سفارش",
            referencesProductOffer = true
        )
        val findings = CampaignIntegrityValidator.validate(project.copy(evidence = emptyList()), listOf(salesPlan))
        assertFalse(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_PROOF_CLAIM })
    }

    @Test
    fun explicitSalesGrowthClaimStillRequiresVerifiedProof() {
        val salesPlan = CampaignDayPlan(
            dayNumber = 5,
            stage = CampaignStage.SALES,
            objective = "روز فروش",
            coreMessage = "این روش باعث افزایش فروش ۳۰ درصدی می‌شود",
            callToAction = "ارسال سفارش",
            referencesProductOffer = true
        )
        val findings = CampaignIntegrityValidator.validate(project.copy(evidence = emptyList()), listOf(salesPlan))
        assertTrue(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_PROOF_CLAIM })
    }

    @Test
    fun ordinaryCapacityDescriptionDoesNotTriggerScarcityFinding() {
        val findings = CampaignIntegrityValidator.validate(project.copy(evidence = emptyList()), listOf(
            plan(1, CampaignStage.TRUST_BUILDING, "ظرفیت پردازش این ابزار برای تحلیل داده بالاست")
        ))
        assertFalse(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_SCARCITY })
    }

    @Test
    fun emptyPlanListProducesNoFindings() {
        assertTrue(CampaignIntegrityValidator.validate(project, emptyList()).isEmpty())
    }

    @Test
    fun evidenceModelRejectsBlankTitleOrDescription() {
        assertThrows(IllegalArgumentException::class.java) {
            CampaignEvidence("", "شرح معتبر", EvidenceType.OTHER, false)
        }
        assertThrows(IllegalArgumentException::class.java) {
            CampaignEvidence("عنوان معتبر", "", EvidenceType.OTHER, false)
        }
    }

    @Test
    fun genericPercentAndSuccessWordsDoNotTriggerProofFinding() {
        val findings = CampaignIntegrityValidator.validate(project.copy(evidence = emptyList()), listOf(
            plan(1, CampaignStage.TRUST_BUILDING, "در این تمرین درصد پیشرفت و موفقیت هر مرحله را بررسی می‌کنیم")
        ))
        assertFalse(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_PROOF_CLAIM })
    }

    @Test
    fun unrelatedNumberInMessageDoesNotSupportScarcityClaim() {
        val grounded = project.copy(constraints = listOf("ظرفیت واقعی ۳ نفر"))
        val findings = CampaignIntegrityValidator.validate(grounded, listOf(
            plan(1, CampaignStage.SALES, "در روز ۳، ظرفیت فقط ۵ نفر باقی مانده")
        ))
        assertTrue(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_SCARCITY })
    }

    @Test
    fun matchingLimitNumberStillSupportsScarcityClaim() {
        val grounded = project.copy(constraints = listOf("ظرفیت واقعی ۳ نفر"))
        val findings = CampaignIntegrityValidator.validate(grounded, listOf(
            plan(1, CampaignStage.SALES, "ظرفیت فقط ۳ نفر باقی مانده")
        ))
        assertFalse(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_SCARCITY })
    }

    @Test
    fun sameNumberWithDifferentScarcityUnitDoesNotMatch() {
        val grounded = project.copy(constraints = listOf("ظرفیت واقعی ۳ نفر"))
        val findings = CampaignIntegrityValidator.validate(grounded, listOf(
            plan(1, CampaignStage.SALES, "مهلت ثبت‌نام فقط ۳ ساعت باقی مانده")
        ))
        assertTrue(findings.any { it.code == CampaignFindingCode.UNSUPPORTED_SCARCITY })
    }
}
