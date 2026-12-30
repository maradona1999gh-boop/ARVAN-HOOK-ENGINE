package com.arvan.hookengine

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CampaignProjectBackupInstrumentedTest {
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

    private fun project(id: String, name: String) = CampaignProject(
        id = id,
        name = name,
        product = ProductBrief("محصول", "شرح", listOf("ویژگی"), listOf("مزیت")),
        avatars = listOf(
            AvatarProfile("avatar-$id", "مخاطب", "زمینه", listOf("درد"), listOf("خواسته"))
        ),
        goal = CampaignGoal.SALES,
        durationDays = 7,
        constraints = listOf("بدون ادعای غیرمستند")
    )

    @Test
    fun exportsAndRestoresProjectsWithoutNetwork() {
        val first = project("p1", "پروژه اول")
        val second = project("p2", "پروژه دوم")
        repository.save(first)
        repository.save(second)
        val backup = repository.exportBackupJson()

        repository.delete("p1")
        repository.delete("p2")
        assertEquals(2, repository.restoreBackupJson(backup))
        assertEquals(first, repository.get("p1"))
        assertEquals(second, repository.get("p2"))
    }

    @Test
    fun restoreMergesByIdAndPreservesUnrelatedProjects() {
        repository.save(project("keep", "پروژه باقی‌مانده"))
        val source = CampaignProjectRepository(context)
        try {
            source.save(project("incoming", "پروژه واردشونده"))
            val backup = source.exportBackupJson()
            assertEquals(1, repository.restoreBackupJson(backup))
        } finally {
            source.close()
        }
        assertNotNull(repository.get("keep"))
        assertNotNull(repository.get("incoming"))
    }

    @Test
    fun replaceRestoreRemovesProjectsNotPresentInBackup() {
        repository.save(project("old", "پروژه قدیمی"))
        val source = CampaignProjectRepository(context)
        try {
            source.save(project("new", "پروژه جدید"))
            val backup = source.exportBackupJson()
            assertEquals(1, repository.restoreBackupJson(backup, replaceExisting = true))
        } finally {
            source.close()
        }
        assertNull(repository.get("old"))
        assertNotNull(repository.get("new"))
    }

    @Test
    fun invalidBackupDoesNotModifyExistingProjects() {
        repository.save(project("safe", "پروژه امن"))
        val before = repository.getAll()
        try {
            repository.restoreBackupJson("""{"format":"arvan-campaign-backup","schemaVersion":1,"projects":[{"broken":true}]}""")
            fail("Invalid backup should be rejected.")
        } catch (_: IllegalArgumentException) {
            // Expected: validation happens before the transaction begins.
        }
        assertEquals(before, repository.getAll())
    }

    @Test
    fun rejectsUnknownBackupFormatAndVersion() {
        assertThrows(IllegalArgumentException::class.java) {
            repository.restoreBackupJson("""{"format":"other","schemaVersion":1,"projects":[]}""")
        }
        assertThrows(IllegalArgumentException::class.java) {
            repository.restoreBackupJson("""{"format":"arvan-campaign-backup","schemaVersion":99,"projects":[]}""")
        }
    }
}
