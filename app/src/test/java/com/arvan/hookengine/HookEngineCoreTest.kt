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
}
