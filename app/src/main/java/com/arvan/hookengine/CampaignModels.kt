package com.arvan.hookengine

/**
 * Shared, offline-first domain models used to pass one consistent campaign brief
 * between the hook, idea, offer, and scenario engines.
 */
data class CampaignProject(
    val id: String,
    val name: String,
    val product: ProductBrief,
    val avatars: List<AvatarProfile>,
    val goal: CampaignGoal,
    val durationDays: Int,
    val evidence: List<CampaignEvidence> = emptyList(),
    val constraints: List<String> = emptyList()
) {
    init {
        require(id.isNotBlank()) { "Project id must not be blank." }
        require(name.isNotBlank()) { "Project name must not be blank." }
        require(avatars.isNotEmpty()) { "At least one target avatar is required." }
        require(durationDays in 1..60) { "Campaign duration must be between 1 and 60 days." }
    }
}

data class ProductBrief(
    val name: String,
    val description: String,
    val features: List<String>,
    val benefits: List<String>,
    val priceDescription: String = "",
    val positioning: String = "",
    val differentiators: List<String> = emptyList()
) {
    init {
        require(name.isNotBlank()) { "Product name must not be blank." }
    }
}

data class AvatarProfile(
    val id: String,
    val label: String,
    val context: String,
    val pains: List<String>,
    val desires: List<String>,
    val objections: List<String> = emptyList(),
    val awarenessLevel: AwarenessLevel = AwarenessLevel.PROBLEM_AWARE
) {
    init {
        require(id.isNotBlank()) { "Avatar id must not be blank." }
        require(label.isNotBlank()) { "Avatar label must not be blank." }
    }
}

enum class AwarenessLevel {
    UNAWARE,
    PROBLEM_AWARE,
    SOLUTION_AWARE,
    PRODUCT_AWARE,
    MOST_AWARE
}

enum class CampaignGoal {
    AUDIENCE_GROWTH,
    LEAD_GENERATION,
    SALES,
    REGISTRATION,
    RETENTION,
    EDUCATION
}

data class CampaignEvidence(
    val title: String,
    val description: String,
    val evidenceType: EvidenceType,
    val isVerified: Boolean
) {
    init {
        require(title.isNotBlank()) { "Evidence title must not be blank." }
        require(description.isNotBlank()) { "Evidence description must not be blank." }
    }
}

enum class EvidenceType {
    CUSTOMER_TESTIMONIAL,
    CASE_STUDY,
    DEMONSTRATION,
    CERTIFICATION,
    DATA,
    OTHER
}

enum class CampaignStage {
    WARM_UP,
    TRUST_BUILDING,
    OBJECTION_HANDLING,
    PRE_LAUNCH,
    SALES,
    FOLLOW_UP
}

data class CampaignDayPlan(
    val dayNumber: Int,
    val stage: CampaignStage,
    val objective: String,
    val coreMessage: String,
    val callToAction: String,
    val referencesProductOffer: Boolean = false
) {
    init {
        require(dayNumber > 0) { "Campaign day number must be positive." }
        require(objective.isNotBlank()) { "Campaign day objective must not be blank." }
        require(coreMessage.isNotBlank()) { "Campaign core message must not be blank." }
        require(callToAction.isNotBlank()) { "Campaign CTA must not be blank." }
        require(stage != CampaignStage.WARM_UP || !referencesProductOffer) {
            "Warm-up content must not present a direct product offer."
        }
    }
}
