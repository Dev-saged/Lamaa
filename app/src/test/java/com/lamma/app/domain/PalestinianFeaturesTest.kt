package com.lamma.app.domain

import com.lamma.app.domain.commentary.CommentaryCategory
import com.lamma.app.domain.commentary.CommentaryIntensity
import com.lamma.app.domain.commentary.PalestinianCommentaryEngine
import com.lamma.app.domain.engine.TrixEngine
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.TrixContract
import com.lamma.app.domain.model.TrixRoundInput
import com.lamma.app.update.UpdateVersionParser
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PalestinianFeaturesTest {

    @Test
    fun palestinianComplex_allowsUnlimitedComplexRoundsWithoutLocking() {
        val rules = GameRulesConfig.defaultFor(GameType.TRIX_COMPLEX)
        val used = setOf(TrixContract.COMPLEX)
        val result = TrixEngine.calculateRound(
            gameType = GameType.TRIX_COMPLEX,
            input = TrixRoundInput(
                contract = TrixContract.COMPLEX,
                kingHolderSeat = 0,
                diamondsBySeat = listOf(4, 3, 3, 3),
                queensBySeat = listOf(1, 1, 1, 1),
                collectionsBySeat = listOf(4, 3, 3, 3)
            ),
            rules = rules,
            usedContractsInKingdom = used
        )
        assertTrue(result.isValid)
        assertEquals(-500, result.seatDeltas.sum())
    }

    @Test
    fun idleSleepyBanter_has20DistinctPalestinianPhrases() {
        val engine = PalestinianCommentaryEngine()
        val idleList = engine.catalog.filter {
            it.category == CommentaryCategory.IDLE_SLEEPY && it.minIntensity != CommentaryIntensity.NO_LIMITS
        }
        assertEquals(20, idleList.size)
        assertEquals(20, idleList.map { it.arabicText }.toSet().size)
        val picked = engine.pickIdlePhrase(CommentaryIntensity.HEAVY_ROAST)
        assertTrue(picked.arabicText.isNotBlank())
    }

    @Test
    fun updateVersionParser_detectsNewerBuildNumbers() {
        assertEquals(15, UpdateVersionParser.extractBuildNumber("v2.0.0-b15"))
        assertTrue(UpdateVersionParser.isNewer("v2.0.0-b15", "2.0.0", 14))
        assertFalse(UpdateVersionParser.isNewer("v2.0.0-b14", "2.0.0", 14))
        assertTrue(UpdateVersionParser.isNewer("v2.1.0", "2.0.0", 0))
    }
}
