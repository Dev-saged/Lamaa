package com.lamma.app.domain

import com.lamma.app.domain.commentary.ArabicNameNormalizer
import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.CommentaryIntensity
import com.lamma.app.domain.commentary.PalestinianCommentaryEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PalestinianCommentaryTest {

    @Test
    fun commentaryInjectsPlayerNameInNaturalPositionWithoutRepetition() {
        val engine = PalestinianCommentaryEngine()
        for (category in CommentaryCategory.entries) {
            val phrase = engine.pickPhrase(category, CommentaryIntensity.HEAVY_ROAST, listOf("ساجد"))
            if (phrase.hasNameSlot) {
                assertTrue("Expected player name inside phrase: ${phrase.arabicText}", phrase.arabicText.contains("ساجد"))
                assertTrue(!phrase.arabicText.contains("{name}"))
            }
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
    fun contextCategoryPrioritizesWinAndKaboot() {
        val engine = PalestinianCommentaryEngine()
        assertEquals(
            CommentaryCategory.WINNER_ANNOUNCE,
            engine.selectContextCategory(true, true, true, -200, true, true, 5)
        )
        assertEquals(
            CommentaryCategory.KABOOT,
            engine.selectContextCategory(false, true, false, 0, false, false, 3)
        )
    }
}
