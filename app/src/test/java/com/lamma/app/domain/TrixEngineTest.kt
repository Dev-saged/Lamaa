package com.lamma.app.domain

import com.lamma.app.domain.engine.TrixEngine
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.TrixContract
import com.lamma.app.domain.model.TrixRoundInput
import com.lamma.app.domain.model.ValidationErrorCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TrixEngineTest {

    @Test
    fun kingOfHearts_normalAndDoubledAndSelfDoubled() {
        val rules = GameRulesConfig.defaultFor(GameType.TRIX_CLASSIC)

        val normal = TrixEngine.calculateRound(
            GameType.TRIX_CLASSIC,
            TrixRoundInput(contract = TrixContract.KING_OF_HEARTS, kingHolderSeat = 1),
            rules
        )
        assertTrue(normal.isValid)
        assertEquals(listOf(0, -75, 0, 0), normal.seatDeltas)

        val doubledByOther = TrixEngine.calculateRound(
            GameType.TRIX_CLASSIC,
            TrixRoundInput(contract = TrixContract.KING_OF_HEARTS, kingHolderSeat = 1, kingDoublerSeat = 0),
            rules
        )
        assertTrue(doubledByOther.isValid)
        assertEquals(listOf(75, -150, 0, 0), doubledByOther.seatDeltas)
        assertEquals(-75, doubledByOther.seatDeltas.sum())

        val selfDoubled = TrixEngine.calculateRound(
            GameType.TRIX_CLASSIC,
            TrixRoundInput(contract = TrixContract.KING_OF_HEARTS, kingHolderSeat = 2, kingDoublerSeat = 2),
            rules
        )
        assertTrue(selfDoubled.isValid)
        assertEquals(listOf(0, 0, -150, 0), selfDoubled.seatDeltas)
    }

    @Test
    fun diamonds_queens_collections_trix_totalsVerifyZeroKingdom() {
        val rules = GameRulesConfig.defaultFor(GameType.TRIX_CLASSIC)

        val diamonds = TrixEngine.calculateRound(
            GameType.TRIX_CLASSIC,
            TrixRoundInput(contract = TrixContract.DIAMONDS, diamondsBySeat = listOf(4, 3, 3, 3)),
            rules
        )
        assertTrue(diamonds.isValid)
        assertEquals(-130, diamonds.seatDeltas.sum())

        val queens = TrixEngine.calculateRound(
            GameType.TRIX_CLASSIC,
            TrixRoundInput(contract = TrixContract.QUEENS, queensBySeat = listOf(1, 2, 0, 1)),
            rules
        )
        assertTrue(queens.isValid)
        assertEquals(-100, queens.seatDeltas.sum())

        val collections = TrixEngine.calculateRound(
            GameType.TRIX_CLASSIC,
            TrixRoundInput(contract = TrixContract.COLLECTIONS, collectionsBySeat = listOf(5, 3, 2, 3)),
            rules
        )
        assertTrue(collections.isValid)
        assertEquals(-195, collections.seatDeltas.sum())

        val king = TrixEngine.calculateRound(
            GameType.TRIX_CLASSIC,
            TrixRoundInput(contract = TrixContract.KING_OF_HEARTS, kingHolderSeat = 0),
            rules
        )
        val trix = TrixEngine.calculateRound(
            GameType.TRIX_CLASSIC,
            TrixRoundInput(contract = TrixContract.TRIX, trixFinishOrderSeats = listOf(2, 0, 3, 1)),
            rules
        )
        assertTrue(trix.isValid)
        assertEquals(500, trix.seatDeltas.sum())

        val kingdomTotal = diamonds.seatDeltas.sum() + queens.seatDeltas.sum() +
            collections.seatDeltas.sum() + king.seatDeltas.sum() + trix.seatDeltas.sum()
        assertEquals(0, kingdomTotal)
    }

    @Test
    fun complexPartnership_combinesAllNegativesAndTeamsCorrectly() {
        val rules = GameRulesConfig.defaultFor(GameType.TRIX_COMPLEX_PARTNERSHIP)
        val result = TrixEngine.calculateRound(
            GameType.TRIX_COMPLEX_PARTNERSHIP,
            TrixRoundInput(
                contract = TrixContract.COMPLEX,
                kingHolderSeat = 0,
                diamondsBySeat = listOf(3, 4, 3, 3),
                queensBySeat = listOf(1, 1, 1, 1),
                collectionsBySeat = listOf(4, 3, 3, 3)
            ),
            rules
        )
        assertTrue(result.isValid)
        assertEquals(-500, result.seatDeltas.sum())
        assertEquals(result.seatDeltas[0] + result.seatDeltas[2], result.teamADelta)
        assertEquals(result.seatDeltas[1] + result.seatDeltas[3], result.teamBDelta)
    }

    @Test
    fun invalidInputs_rejectedWithClearErrorCodes() {
        val rules = GameRulesConfig.defaultFor(GameType.TRIX_CLASSIC)

        val badDiamonds = TrixEngine.calculateRound(
            GameType.TRIX_CLASSIC,
            TrixRoundInput(contract = TrixContract.DIAMONDS, diamondsBySeat = listOf(5, 5, 5, 0)),
            rules
        )
        assertFalse(badDiamonds.isValid)
        assertTrue(badDiamonds.issues.any { it.code == ValidationErrorCode.DIAMONDS_SUM_INVALID })

        val badTrixOrder = TrixEngine.calculateRound(
            GameType.TRIX_CLASSIC,
            TrixRoundInput(contract = TrixContract.TRIX, trixFinishOrderSeats = listOf(0, 0, 2, 3)),
            rules
        )
        assertFalse(badTrixOrder.isValid)
        assertTrue(badTrixOrder.issues.any { it.code == ValidationErrorCode.TRIX_ORDER_INVALID })
    }
}
