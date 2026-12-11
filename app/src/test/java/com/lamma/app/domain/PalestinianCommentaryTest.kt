package com.lamma.app.domain

import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.CommentaryIntensity
import com.lamma.app.domain.commentary.PalestinianCommentaryEngine
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PalestinianCommentaryTest {

    @Test
    fun commentaryCoversAllCategoriesWithoutImmediateRepetition() {
        val engine = PalestinianCommentaryEngine()
        for (category in CommentaryCategory.entries) {
            val phrase = engine.pickPhrase(category, CommentaryIntensity.HEAVY_ROAST, "أحمد")
            assertTrue(phrase.arabicText.contains("أحمد"))
        }
        val first = engine.pickPhrase(CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST)
        val second = engine.pickPhrase(CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST)
        assertTrue(first.id != second.id)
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
