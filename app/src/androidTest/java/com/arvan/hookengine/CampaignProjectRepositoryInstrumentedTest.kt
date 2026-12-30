package com.arvan.hookengine

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CampaignProjectRepositoryInstrumentedTest {
    private val context get() = InstrumentationRegistry.getInstrumentation().targetContext
    private lateinit var repository: CampaignProjectRepository

    @Before
    fun setUp() {
        context.deleteDatabase("arvan_campaign_projects.db")
        repository = CampaignProjectRepository(context)
    }

    @After
    fun tearDown() {
        repository.close()
        context.deleteDatabase("arvan_campaign_projects.db")
    }

    @Test
    fun savesLoadsListsAndDeletesProjectAcrossDatabaseReads() {
        val project = CampaignProject(
            id = "offline-project-1",
            name = "کمپین فروش آزمایشی",
            product = ProductBrief(
                name = "دوره آموزش فروش",
                description = "آموزش عملی",
                features = listOf("تمرین", "بازخورد"),
                benefits = listOf("فروش منظم"),
                priceDescription = "قیمت ثبت‌شده",
                positioning = "آموزشی",
                differentiators = listOf("پروژه‌محور")
            ),
            avatars = listOf(
                AvatarProfile(
                    id = "shop-owner",
                    label = "صاحب آنلاین‌شاپ",
                    context = "فروش اینستاگرامی",
                    pains = listOf("بازدید بدون سفارش"),
                    desires = listOf("فروش منظم"),
                    objections = listOf("نگرانی از هزینه"),
                    awarenessLevel = AwarenessLevel.SOLUTION_AWARE
                )
            ),
            goal = CampaignGoal.SALES,
            durationDays = 10,
            evidence = listOf(
                CampaignEvidence("نمونه", "نتیجه مستند", EvidenceType.CASE_STUDY, true)
            ),
            constraints = listOf("بدون تخفیف ساختگی")
        )

        repository.save(project)

        assertEquals(project, repository.get(project.id))
        assertEquals(1, repository.getAll().size)
        assertTrue(repository.delete(project.id))
        assertNull(repository.get(project.id))
        assertTrue(repository.getAll().isEmpty())
    }

    @Test
    fun savingSameIdReplacesExistingProject() {
        val original = CampaignProject(
            id = "same-id",
            name = "نسخه اول",
            product = ProductBrief("محصول", "", emptyList(), emptyList()),
            avatars = listOf(AvatarProfile("a1", "مخاطب", "", emptyList(), emptyList())),
            goal = CampaignGoal.SALES,
            durationDays = 7
        )
        val updated = original.copy(name = "نسخه دوم")

        repository.save(original)
        repository.save(updated)

        assertEquals("نسخه دوم", repository.get("same-id")?.name)
        assertEquals(1, repository.getAll().size)
    }
}
