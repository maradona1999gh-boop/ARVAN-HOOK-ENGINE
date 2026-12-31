package com.arvan.hookengine

/**
 * Converts the strategy engine's Persian phase labels into validated domain plans.
 * Kept independent of Compose so phase mapping and CTA extraction can be unit-tested.
 */
object CampaignDayPlanFactory {
    fun stageFor(phaseLabel: String, previousStage: CampaignStage? = null): CampaignStage {
        val label = normalize(phaseLabel)
        return when {
            label.startsWith("وارم") -> CampaignStage.WARM_UP
            label.startsWith("آماده") -> CampaignStage.PRE_LAUNCH
            label.startsWith("روز فروش") -> CampaignStage.SALES
            label.startsWith("پیگیری") || label.startsWith("تحلیل و پس از فروش") -> CampaignStage.FOLLOW_UP
            label.contains("اعتراض") || (label.startsWith("استراتژی") && previousStage == CampaignStage.OBJECTION_HANDLING) -> CampaignStage.OBJECTION_HANDLING
            else -> CampaignStage.TRUST_BUILDING
        }
    }

    fun create(dayNumber: Int, phaseLabel: String, phaseContent: String, previousStage: CampaignStage? = null): CampaignDayPlan {
        val stage = stageFor(phaseLabel, previousStage)
        val cta = Regex("(?im)^CTA\\s*[:：]\\s*(.+)$")
            .find(phaseContent)?.groupValues?.get(1)?.trim()
            ?.takeIf { it.isNotBlank() }
            ?: when (stage) {
                CampaignStage.WARM_UP -> "دعوت به تعامل یا بیان تجربه؛ بدون دعوت به خرید."
                CampaignStage.TRUST_BUILDING -> "دعوت به طرح سؤال یا درخواست جزئیات."
                CampaignStage.OBJECTION_HANDLING -> "دعوت به مطرح‌کردن تردید برای پاسخ مستند."
                CampaignStage.PRE_LAUNCH -> "دعوت به پرسیدن شرایط و مراحل اقدام؛ بدون خرید."
                CampaignStage.SALES -> "دعوت به اقدام مشخص طبق شرایط واقعی پیشنهاد."
                CampaignStage.FOLLOW_UP -> "دعوت آزادانه به طرح سؤال و تصمیم‌گیری آگاهانه."
            }
        return CampaignDayPlan(
            dayNumber = dayNumber,
            stage = stage,
            objective = phaseLabel.trim().ifBlank { "هدف روز $dayNumber" },
            coreMessage = phaseContent.trim().ifBlank { phaseLabel.trim() },
            callToAction = cta,
            referencesProductOffer = stage == CampaignStage.SALES
        )
    }

    private fun normalize(value: String): String = value
        .replace('ي', 'ی').replace('ك', 'ک')
        .replace(Regex("\\s+"), " ").trim()
}
