package com.tintcheck.app

import android.content.ContextWrapper
import com.tintcheck.app.ai.DemoTintAnalysisEngine
import com.tintcheck.app.ai.LiteRtTintAnalysisEngine
import com.tintcheck.app.ai.VltClassifier
import com.tintcheck.app.data.entity.AnalysisEntity
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun testVltClassificationExactTpScale() {
        // 70 à 100 % : Très claire
        assertTrue(VltClassifier.classify(100f).startsWith("Très claire"))
        assertTrue(VltClassifier.classify(70f).startsWith("Très claire"))
        assertTrue(VltClassifier.classify(85.5f).startsWith("Très claire"))

        // 50 à 69 % : Légèrement teintée
        assertTrue(VltClassifier.classify(69.9f).startsWith("Légèrement teintée"))
        assertTrue(VltClassifier.classify(50f).startsWith("Légèrement teintée"))
        assertTrue(VltClassifier.classify(55f).startsWith("Légèrement teintée"))

        // 30 à 49 % : Moyennement teintée
        assertTrue(VltClassifier.classify(49.9f).startsWith("Moyennement teintée"))
        assertTrue(VltClassifier.classify(30f).startsWith("Moyennement teintée"))
        assertTrue(VltClassifier.classify(35f).startsWith("Moyennement teintée"))

        // 15 à 29 % : Fortement teintée
        assertTrue(VltClassifier.classify(29.9f).startsWith("Fortement teintée"))
        assertTrue(VltClassifier.classify(15f).startsWith("Fortement teintée"))
        assertTrue(VltClassifier.classify(20f).startsWith("Fortement teintée"))

        // 0 à 14 % : Très fortement teintée
        assertTrue(VltClassifier.classify(14.9f).startsWith("Très fortement teintée"))
        assertTrue(VltClassifier.classify(0f).startsWith("Très fortement teintée"))
        assertTrue(VltClassifier.classify(5f).startsWith("Très fortement teintée"))
    }

    @Test
    fun testVltClassifierBoundaryValues() {
        assertEquals("Très claire (70–100 %)", VltClassifier.classify(70f))
        assertEquals("Légèrement teintée (50–69 %)", VltClassifier.classify(69.99f))
        assertEquals("Légèrement teintée (50–69 %)", VltClassifier.classify(50f))
        assertEquals("Moyennement teintée (30–49 %)", VltClassifier.classify(49.99f))
        assertEquals("Moyennement teintée (30–49 %)", VltClassifier.classify(30f))
        assertEquals("Fortement teintée (15–29 %)", VltClassifier.classify(29.99f))
        assertEquals("Fortement teintée (15–29 %)", VltClassifier.classify(15f))
        assertEquals("Très fortement teintée (0–14 %)", VltClassifier.classify(14.99f))
        assertEquals("Très fortement teintée (0–14 %)", VltClassifier.classify(0f))
    }

    @Test
    fun testAccentColorsMatchScale() {
        assertEquals(0xFF4CAF50L, VltClassifier.accentColor(85f))
        assertEquals(0xFF8BC34AL, VltClassifier.accentColor(60f))
        assertEquals(0xFFFFC107L, VltClassifier.accentColor(40f))
        assertEquals(0xFFFF9800L, VltClassifier.accentColor(20f))
        assertEquals(0xFFF44336L, VltClassifier.accentColor(10f))
    }

    @Test
    fun testDemoEngineFallbackAndRanges() = runBlocking {
        val engine = DemoTintAnalysisEngine()
        val result = engine.analyze(ContextWrapper(null), null)
        assertNotNull(result)
        assertTrue(result.isDemo)
        assertTrue(result.vltPercentage in 0f..100f)
        assertNull(result.confidence) // No fabricated confidence in demo mode
        assertEquals("DEMO MODE", result.engineLabel)
        assertNotNull(result.tintCategory)
        assertTrue(result.notes.contains("DEMO MODE"))
        assertTrue(result.notes.contains("tintcheck_model.tflite"))
    }

    @Test
    fun testLiteRtEngineModelUnavailableBehavior() = runBlocking {
        val engine = LiteRtTintAnalysisEngine(ContextWrapper(null))
        val result = engine.analyze(ContextWrapper(null), null)
        assertNotNull(result)
        assertTrue(result.isDemo)
        assertTrue(result.notes.contains("DEMO MODE"))
    }

    @Test
    fun testAnalysisEntityDataClass() {
        val entity = AnalysisEntity(
            id = 42L,
            imageUri = "file:///data/user/0/com.tintcheck.app/files/VitraScan/test.jpg",
            timestamp = 1700000000000L,
            vltPercentage = 35.0f,
            tintCategory = "Moyennement teintée (30–49 %)",
            confidence = 0.92f,
            isDemo = false,
            notes = "Test notes"
        )
        assertEquals(42L, entity.id)
        assertEquals(35.0f, entity.vltPercentage, 0.01f)
        assertEquals("Moyennement teintée (30–49 %)", entity.tintCategory)
        assertFalse(entity.isDemo)
        assertEquals(0.92f, entity.confidence, 0.01f)
    }
}
