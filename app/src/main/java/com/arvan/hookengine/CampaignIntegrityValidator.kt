package com.arvan.hookengine

enum class CampaignFindingSeverity { WARNING, ERROR }

enum class CampaignFindingCode {
    UNVERIFIED_EVIDENCE_USED,
    UNSUPPORTED_PROOF_CLAIM,
    UNSUPPORTED_SCARCITY,
    SALES_CTA_OUTSIDE_SALES,
    WARM_UP_OFFER_LEAK,
    STAGE_REGRESSION,
    POSSIBLE_NARRATIVE_GAP
}

data class CampaignIntegrityFinding(
    val code: CampaignFindingCode,
    val severity: CampaignFindingSeverity,
    val dayNumber: Int?,
    val message: String
)

/**
 * Deterministic offline guardrails. This validator detects explicit risk signals;
 * it cannot establish whether a real-world claim is true or replace human review.
 */
object CampaignIntegrityValidator {
    // Prefer concrete, outcome-related claims over generic words such as "success" or "percent".
    private val proofTerms = listOf(
        "رضایت مشتری", "تجربه مشتری", "نتیجه تضمینی", "افزایش فروش",
        "رشد فروش", "فروش تضمینی", "موفقیت تضمینی", "توصیه مشتری"
    )
    private val scarcityTerms = listOf("نفر باقی", "آخرین فرصت", "تمدید نمی", "امشب تمام", "تا امشب", "تا فردا", "ظرفیت محدود", "مهلت محدود", "تعداد محدود", "محدود باقی")
    private val salesTerms = listOf("خرید", "سفارش", "ثبت نام", "ثبت‌نام", "پرداخت", "واریز", "تهیه کن")
    private val warmUpOfferTerms = listOf("قیمت", "تخفیف", "بونوس", "هدیه", "پکیج", "پیشنهاد ویژه")
    private val stopWords = setOf("برای", "این", "آن", "است", "شود", "کنید", "کردن", "مخاطب", "مخاطبان", "روز", "مرحله", "هدف", "باید", "اما", "اگر", "یک", "های", "هایش", "روی", "بعد", "هم", "را", "با", "از", "به", "در", "تا")

    fun validate(project: CampaignProject, plans: List<CampaignDayPlan>): List<CampaignIntegrityFinding> {
        if (plans.isEmpty()) return emptyList()
        val findings = mutableListOf<CampaignIntegrityFinding>()
        val ordered = plans.sortedBy { it.dayNumber }
        val verified = project.evidence.filter { it.isVerified }
        val unverified = project.evidence.filterNot { it.isVerified }
        val verifiedCapacitySources = project.constraints + verified.map { it.description }

        ordered.forEach { plan ->
            val content = listOf(plan.objective, plan.coreMessage, plan.callToAction).joinToString(" ")
            val normalized = normalize(content)
            unverified.filter { evidenceMentioned(it, normalized) }
                .forEach {
                    findings += finding(CampaignFindingCode.UNVERIFIED_EVIDENCE_USED, plan,
                        "در روز ${plan.dayNumber} به مدرک تأییدنشده «${it.title}» اشاره شده است.")
                }

            if (proofTerms.any { normalize(it) in normalized } && verified.none {
                    evidenceMentioned(it, normalized)
                }) {
                findings += finding(CampaignFindingCode.UNSUPPORTED_PROOF_CLAIM, plan,
                    "ادعای مرتبط با نتیجه یا رضایت دیده شد، اما مدرک تأییدشده مشخصی در متن ارجاع نشده است.")
            }

            val claimLimitNumbers = extractLimitNumbers(normalized)
            val hasScarcityClaim = claimLimitNumbers.isNotEmpty() || scarcityTerms.any { normalize(it) in normalized }
            val hasMatchingVerifiedLimit = verifiedCapacitySources.any { source ->
                val sourceNumbers = extractLimitNumbers(normalize(source))
                sourceNumbers.isNotEmpty() && sourceNumbers.any { it in claimLimitNumbers }
            }
            if (hasScarcityClaim && !hasMatchingVerifiedLimit) {
                findings += finding(CampaignFindingCode.UNSUPPORTED_SCARCITY, plan,
                    "فوریت یا کمیابی مطرح شده، اما عدد همان ظرفیت/مهلت در محدودیت‌ها یا شواهد تأییدشده پشتیبانی نمی‌شود.")
            }

            if (plan.stage != CampaignStage.SALES && salesTerms.any { normalize(it) in normalized }) {
                findings += finding(CampaignFindingCode.SALES_CTA_OUTSIDE_SALES, plan,
                    "دعوت مستقیم به خرید یا پرداخت در مرحله غیر از فروش دیده شد.")
            }

            if (plan.stage == CampaignStage.WARM_UP &&
                (plan.referencesProductOffer || warmUpOfferTerms.any { normalize(it) in normalized })) {
                findings += finding(CampaignFindingCode.WARM_UP_OFFER_LEAK, plan,
                    "وارم‌آپ نباید قیمت، تخفیف، هدیه یا پیشنهاد فروش را وارد پیام کند.")
            }
        }

        ordered.zipWithNext().forEach { (previous, current) ->
            if (stageRank(current.stage) < stageRank(previous.stage)) {
                findings += CampaignIntegrityFinding(
                    CampaignFindingCode.STAGE_REGRESSION, CampaignFindingSeverity.ERROR,
                    current.dayNumber, "ترتیب مراحل از روز ${previous.dayNumber} به ${current.dayNumber} به عقب برگشته است."
                )
            }
            val previousTokens = meaningfulTokens(previous.coreMessage + " " + previous.objective)
            val currentTokens = meaningfulTokens(current.coreMessage + " " + current.objective)
            if (previousTokens.isNotEmpty() && currentTokens.isNotEmpty() &&
                previousTokens.intersect(currentTokens).isEmpty()) {
                findings += CampaignIntegrityFinding(
                    CampaignFindingCode.POSSIBLE_NARRATIVE_GAP, CampaignFindingSeverity.WARNING,
                    current.dayNumber, "بین پیام روز ${previous.dayNumber} و روز ${current.dayNumber} پیوند واژگانی روشنی پیدا نشد؛ اتصال روایی را بازبینی کن."
                )
            }
        }
        return findings.distinctBy { Triple(it.code, it.dayNumber, it.message) }
    }

    private fun evidenceMentioned(evidence: CampaignEvidence, normalizedContent: String): Boolean {
        val title = normalize(evidence.title)
        val description = normalize(evidence.description)
        return (title.isNotBlank() && title in normalizedContent) ||
            (description.isNotBlank() && description in normalizedContent)
    }

    /** Match scarcity evidence by both quantity and unit/context, not by a coincidental number. */
    private fun extractLimitNumbers(value: String): Set<String> {
        val text = normalize(value)
        val tokens = mutableSetOf<String>()
        Regex("(?:ظرفیت|مهلت)[^0-9۰-۹]{0,16}([0-9۰-۹]+)\\s*(نفر|ساعت|روز)?").findAll(text).forEach { match ->
            val number = normalizeDigits(match.groupValues[1])
            val unit = match.groupValues.getOrNull(2).orEmpty().ifBlank { "unspecified" }
            tokens += "limit:$unit:$number"
        }
        Regex("([0-9۰-۹]+)\\s*(نفر|ساعت|روز)").findAll(text).forEach { match ->
            val number = normalizeDigits(match.groupValues[1])
            val unit = match.groupValues[2]
            tokens += "unit:$unit:$number"
        }
        return tokens
    }

    private fun finding(code: CampaignFindingCode, plan: CampaignDayPlan, message: String) =
        CampaignIntegrityFinding(code, CampaignFindingSeverity.WARNING, plan.dayNumber, message)

    private fun stageRank(stage: CampaignStage) = when (stage) {
        CampaignStage.WARM_UP -> 0
        CampaignStage.TRUST_BUILDING -> 1
        CampaignStage.OBJECTION_HANDLING -> 2
        CampaignStage.PRE_LAUNCH -> 3
        CampaignStage.SALES -> 4
        CampaignStage.FOLLOW_UP -> 5
    }

    private fun normalizeDigits(value: String): String = value
        .replace('۰', '0').replace('۱', '1').replace('۲', '2').replace('۳', '3')
        .replace('۴', '4').replace('۵', '5').replace('۶', '6').replace('۷', '7')
        .replace('۸', '8').replace('۹', '9')

    private fun meaningfulTokens(value: String): Set<String> =
        normalize(value).split(Regex("[^\\p{L}\\p{N}]+"))
            .filter { it.length >= 3 && it !in stopWords }.toSet()

    private fun normalize(value: String): String = value
        .replace('ي', 'ی').replace('ك', 'ک')
        .replace(Regex("[\\u064B-\\u065F\\u0670]"), "")
        .replace(Regex("\\s+"), " ").trim()
}
