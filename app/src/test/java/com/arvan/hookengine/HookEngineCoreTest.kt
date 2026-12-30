package com.arvan.hookengine

import org.junit.Assert.*
import org.junit.Test

class HookEngineCoreTest {
    private val product = "دوره آموزش فروش با استوری"
    private val audience = "صاحب آنلاین‌شاپ"
    private val pain = "بازدید استوری هست اما سفارش ثبت نمی‌شود"
    private val desire = "فروش منظم و قابل پیش‌بینی"

    @Test
    fun generatesRequestedNumberOfNonBlankCandidates() {
        val result = HookEngineCore.generateHooks(product, audience, pain, desire, 20)
        assertEquals(20, result.size)
        assertTrue(result.all { it.text.isNotBlank() && it.angle.isNotBlank() })
    }

    @Test
    fun scoresStayInsideDocumentedRange() {
        val result = HookEngineCore.generateHooks(product, audience, pain, desire, 20)
        assertTrue(result.all { it.score in 30..96 })
        assertTrue(result.all { it.originality in 35..100 })
    }

    @Test
    fun candidatesAreNotExactDuplicates() {
        val result = HookEngineCore.generateHooks(product, audience, pain, desire, 20)
        assertEquals(result.size, result.map { it.text }.distinct().size)
    }

    @Test
    fun generatedAnglesHaveMeaningfulCoverage() {
        val result = HookEngineCore.generateHooks(product, audience, pain, desire, 20)
        assertTrue("Expected at least 10 angle labels, got ${result.map { it.angle }.distinct().size}",
            result.map { it.angle }.distinct().size >= 10)
    }

    @Test
    fun generationIsDeterministicAndOffline() {
        val first = HookEngineCore.generateHooks(product, audience, pain, desire, 20)
        val second = HookEngineCore.generateHooks(product, audience, pain, desire, 20)
        assertEquals(first, second)
    }
    @Test
    fun rejectsBlankRequiredInputs() {
        assertThrows(IllegalArgumentException::class.java) {
            HookEngineCore.generateHooks(" ", audience, pain, desire, 10)
        }
        assertThrows(IllegalArgumentException::class.java) {
            HookEngineCore.generateHooks(product, " ", pain, desire, 10)
        }
        assertThrows(IllegalArgumentException::class.java) {
            HookEngineCore.generateHooks(product, audience, " ", desire, 10)
        }
    }

    @Test
    fun rejectsUnsupportedOutputCounts() {
        assertThrows(IllegalArgumentException::class.java) {
            HookEngineCore.generateHooks(product, audience, pain, desire, 0)
        }
        assertThrows(IllegalArgumentException::class.java) {
            HookEngineCore.generateHooks(product, audience, pain, desire, 21)
        }
    }

    @Test
    fun trimsUserInputsBeforeGeneration() {
        val clean = HookEngineCore.generateHooks(product, audience, pain, desire, 5)
        val padded = HookEngineCore.generateHooks("  $product  ", "  $audience  ", "  $pain  ", "  $desire  ", 5)
        assertEquals(clean, padded)
    }

    @Test
    fun awarenessStageChangesTheOpeningAngles() {
        val unaware = HookEngineCore.generateHooks(
            product, audience, pain, desire, 5, AwarenessLevel.UNAWARE
        )
        val productAware = HookEngineCore.generateHooks(
            product, audience, pain, desire, 5, AwarenessLevel.PRODUCT_AWARE,
            objection = "نمی‌دانم برای من مناسب است یا نه"
        )
        assertNotEquals(unaware.take(3).map { it.text }, productAware.take(3).map { it.text })
        assertTrue(productAware.first().text.contains("نمی‌دانم برای من مناسب است یا نه"))
        assertTrue(unaware.first().angle.contains("نشانه"))
    }

    @Test
    fun projectAndAvatarOverloadUsesAvatarContextAndAwareness() {
        val avatar = AvatarProfile(
            id = "shop-owner",
            label = audience,
            context = "بعد از انتشار استوری و هنگام پاسخ به دایرکت",
            pains = listOf(pain),
            desires = listOf(desire),
            objections = listOf("وقت اجرای روش جدید را ندارم"),
            awarenessLevel = AwarenessLevel.PRODUCT_AWARE
        )
        val project = CampaignProject(
            id = "hook-test",
            name = "پروژه آزمایشی",
            product = ProductBrief(
                name = product,
                description = "آموزش فروش با استوری",
                features = listOf("تمرین عملی"),
                benefits = listOf(desire)
            ),
            avatars = listOf(avatar),
            goal = CampaignGoal.SALES,
            durationDays = 7
        )
        val result = HookEngineCore.generateHooks(project, avatar, 10)
        assertEquals(10, result.size)
        assertTrue(result.first().text.contains(avatar.objections.first()))
        assertTrue(result.first().text.contains(avatar.label))
    }

    @Test
    fun rejectsAvatarNotBelongingToProject() {
        val projectAvatar = AvatarProfile(
            id = "known", label = audience, context = "context",
            pains = listOf(pain), desires = listOf(desire)
        )
        val foreignAvatar = projectAvatar.copy(id = "foreign")
        val project = CampaignProject(
            id = "hook-test", name = "پروژه آزمایشی",
            product = ProductBrief(product, "توضیح", emptyList(), emptyList()),
            avatars = listOf(projectAvatar), goal = CampaignGoal.SALES, durationDays = 7
        )
        assertThrows(IllegalArgumentException::class.java) {
            HookEngineCore.generateHooks(project, foreignAvatar, 5)
        }
    }

}
