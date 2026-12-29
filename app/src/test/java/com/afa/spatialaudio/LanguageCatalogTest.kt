package com.afa.spatialaudio

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LanguageCatalogTest {
    @Test
    fun includesAllFourWorkRegions() {
        assertEquals(setOf("Nigeria", "India", "Brazil", "South Africa"),
            LanguageCatalog.languages.flatMap { it.regions }.toSet())
    }

    @Test
    fun includesPriorityWorkerLanguages() {
        val tags = LanguageCatalog.languages.map { it.tag }.toSet()
        listOf("en", "ig", "yo", "ha", "pcm", "hi", "bn", "ta", "te",
            "mr", "gu", "kn", "ml", "pa", "ur", "pt", "af", "zu", "xh",
            "st", "nso", "tn", "ss", "ve", "ts", "nr", "sfs").forEach {
            assertTrue("Missing language tag: $it", it in tags)
        }
    }

    @Test
    fun distinguishesTranslationModelCoverageFromCatalogCoverage() {
        assertTrue(LanguageCatalog.byTag("pt")!!.mlKitTranslationSupported)
        assertTrue(LanguageCatalog.byTag("hi")!!.mlKitTranslationSupported)
        assertTrue(LanguageCatalog.byTag("af")!!.mlKitTranslationSupported)
        assertFalse(LanguageCatalog.byTag("ig")!!.mlKitTranslationSupported)
        assertFalse(LanguageCatalog.byTag("zu")!!.mlKitTranslationSupported)
        assertFalse(LanguageCatalog.byTag("pcm")!!.mlKitTranslationSupported)
    }

    @Test
    fun noDuplicateLanguageTags() {
        val tags = LanguageCatalog.languages.map { it.tag }
        assertEquals(tags.size, tags.toSet().size)
    }
}
