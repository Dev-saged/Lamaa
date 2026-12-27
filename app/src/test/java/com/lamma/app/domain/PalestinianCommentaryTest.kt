package com.lamma.app.domain

import com.lamma.app.domain.commentary.ArabicNameNormalizer
import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.CommentaryIntensity
import com.lamma.app.domain.commentary.PalestinianCommentaryEngine
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class PalestinianCommentaryTest {

    @Test
    fun commentaryInjectsPlayerNameInNaturalPositionWithoutRepetition() {
        val engine = PalestinianCommentaryEngine()
        for (category in CommentaryCategory.entries) {
            val phrase = engine.pickPhrase(category, CommentaryIntensity.HEAVY_ROAST, listOf("ساجد"))
            assertEquals(phrase.callsPlayer, phrase.arabicText.startsWith("يا ساجد، "))
        }
        val first = engine.pickPhrase(CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, listOf("ساجد"))
        val second = engine.pickPhrase(CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, listOf("ساجد"))
        assertTrue(first.id != second.id)
    }

    @Test
    fun arabicNameNormalizer_matchesCommonPalestinianNames() {
        assertEquals("sajed", ArabicNameNormalizer.resolveBundledNameKey("ساجد"))
        assertEquals("ahmad", ArabicNameNormalizer.resolveBundledNameKey("أحمد"))
        assertEquals("ahmad", ArabicNameNormalizer.resolveBundledNameKey("احمد"))
        assertEquals("mohammad", ArabicNameNormalizer.resolveBundledNameKey("محمد علي"))
        assertEquals("alpro", ArabicNameNormalizer.resolveBundledNameKey("البرو"))
    }

    @Test
    fun hotLinesAreHeardOnlyWhenEnabled() {
        val engine = PalestinianCommentaryEngine()
        for (category in CommentaryCategory.entries) {
            repeat(60) {
                val calm = engine.pickPhrase(category, CommentaryIntensity.HEAVY_ROAST)
                assertTrue(calm.id, calm.minIntensity != CommentaryIntensity.NO_LIMITS)
            }
        }
        val hot = List(60) { engine.pickPhrase(CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.NO_LIMITS) }
        assertTrue(hot.count { it.minIntensity == CommentaryIntensity.NO_LIMITS } > 20)
    }

    @Test
    fun partnersAreBothCalled() {
        val phrase = PalestinianCommentaryEngine()
            .pickPhrase(CommentaryCategory.KABOOT, CommentaryIntensity.MILD, "ساجد & محمد")
        assertTrue(phrase.arabicText.startsWith("يا ساجد ويا محمد، "))
        assertEquals(listOf("ساجد", "محمد"), phrase.targetNames)
    }

    @Test
    fun compoundNamesAreNotCutToTheirFirstWord() {
        assertEquals("abdullah", ArabicNameNormalizer.resolveBundledNameKey("عبد الله"))
        assertEquals("abdulrahman", ArabicNameNormalizer.resolveBundledNameKey("عبد الرحمن خالد"))
        assertEquals("abdulqader", ArabicNameNormalizer.resolveBundledNameKey("عبد القادر"))
        assertEquals("abo_sami", ArabicNameNormalizer.resolveBundledNameKey("أبو سامي المصري"))
        assertEquals("alpro", ArabicNameNormalizer.resolveBundledNameKey("برو"))
        assertEquals("loay", ArabicNameNormalizer.resolveBundledNameKey("لؤي"))
        assertEquals("diyaa", ArabicNameNormalizer.resolveBundledNameKey("ضيا"))
        assertEquals("sajed", ArabicNameNormalizer.resolveBundledNameKey("Sajed"))
        assertEquals("mohammad", ArabicNameNormalizer.resolveBundledNameKey("Mohammed Ali"))
        // كنية لا نعرفها لا تُنادى باسم خاطئ
        assertEquals(null, ArabicNameNormalizer.resolveBundledNameKey("أبو قلم"))
        assertEquals(null, ArabicNameNormalizer.resolveBundledNameKey("زعبور"))
        assertEquals("abed", ArabicNameNormalizer.resolveBundledNameKey("عبد"))
    }

    /** ما يُقرأ على الشاشة هو نفسه ما يُسمع: الكود وملف توليد الصوت لهما نص واحد. */
    @Test
    fun catalogMatchesVoiceLines() {
        val root = Json.parseToJsonElement(File("../voice/lines.json").readText()).jsonObject
        fun lines(kind: String) = root.getValue(kind).jsonArray.map { it.jsonObject }
            .associate { it.getValue("key").jsonPrimitive.content to it.getValue("text").jsonPrimitive.content }
        assertEquals(lines("phrases"), PalestinianCommentaryEngine().catalog.associate { it.audioKey to it.arabicText })
        assertEquals(lines("names").keys, ArabicNameNormalizer.bundledNameKeys.values.toSet() + ArabicNameNormalizer.genericCallKeys)
    }
}
