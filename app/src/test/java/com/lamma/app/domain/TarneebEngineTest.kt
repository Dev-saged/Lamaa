package com.lamma.app.domain

import com.lamma.app.domain.engine.TarneebEngine
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.Multiplier
import com.lamma.app.domain.model.TarneebRoundInput
import com.lamma.app.domain.model.ValidationErrorCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TarneebEngineTest {

    @Test
    fun classicTarneeb_successFailAndKaboot() {
        val rules = GameRulesConfig.defaultFor(GameType.TARNEEB_CLASSIC)

        val success = TarneebEngine.calculateRound(
            GameType.TARNEEB_CLASSIC,
            TarneebRoundInput(biddingTeam = 0, teamBid = 8, teamATricks = 10, teamBTricks = 3),
            rules
        )
        assertTrue(success.isValid)
        assertEquals(10, success.teamADelta)
        assertEquals(0, success.teamBDelta)

        val fail = TarneebEngine.calculateRound(
            GameType.TARNEEB_CLASSIC,
            TarneebRoundInput(biddingTeam = 0, teamBid = 9, teamATricks = 7, teamBTricks = 6),
            rules
        )
        assertTrue(fail.isValid)
        assertEquals(-9, fail.teamADelta)
        assertEquals(6, fail.teamBDelta)

        val kabootDeclared = TarneebEngine.calculateRound(
            GameType.TARNEEB_CLASSIC,
            TarneebRoundInput(biddingTeam = 1, teamBid = 13, teamATricks = 0, teamBTricks = 13, kabootDeclared = true),
            rules
        )
        assertTrue(kabootDeclared.isValid)
        assertTrue(kabootDeclared.isKaboot)
        assertEquals(26, kabootDeclared.teamBDelta)
    }

    @Test
    fun egyptianTarneeb_doubleAndRedouble() {
        val rules = GameRulesConfig.defaultFor(GameType.TARNEEB_EGYPTIAN)
        val doubledFail = TarneebEngine.calculateRound(
            GameType.TARNEEB_EGYPTIAN,
            TarneebRoundInput(
                biddingTeam = 0,
                teamBid = 8,
                teamATricks = 7,
                teamBTricks = 6,
                multiplier = Multiplier.DOUBLE
            ),
            rules
        )
        assertTrue(doubledFail.isValid)
        assertEquals(-16, doubledFail.teamADelta)
        assertEquals(12, doubledFail.teamBDelta)

        val redoubledWin = TarneebEngine.calculateRound(
            GameType.TARNEEB_EGYPTIAN,
            TarneebRoundInput(
                biddingTeam = 1,
                teamBid = 7,
                teamATricks = 5,
                teamBTricks = 8,
                multiplier = Multiplier.REDOUBLE
            ),
            rules
        )
        assertTrue(redoubledWin.isValid)
        assertEquals(32, redoubledWin.teamBDelta)
    }

    @Test
    fun syrian41_individualBidsAndEscalatingMinimum() {
        val rules = GameRulesConfig.defaultFor(GameType.TARNEEB_SYRIAN_41)
        val ok = TarneebEngine.calculateRound(
            GameType.TARNEEB_SYRIAN_41,
            TarneebRoundInput(
                individualBids = listOf(4, 3, 2, 2),
                individualTricks = listOf(5, 2, 3, 3)
            ),
            rules
        )
        assertTrue(ok.isValid)
        assertEquals(listOf(4, -3, 2, 2), ok.seatDeltas)

        val lowAt30 = TarneebEngine.calculateRound(
            GameType.TARNEEB_SYRIAN_41,
            TarneebRoundInput(
                individualBids = listOf(3, 3, 3, 2), // sum 11, needs 12 at >=30
                individualTricks = listOf(4, 3, 3, 3)
            ),
            rules,
            currentSeatTotals = listOf(32, 10, 5, -4)
        )
        assertFalse(lowAt30.isValid)
        assertTrue(lowAt30.issues.any { it.code == ValidationErrorCode.BID_SUM_TOO_LOW })
    }

    @Test
    fun tarneeb400_tieredMultipliersAndPartnerNonNegativeWinCondition() {
        val rules = GameRulesConfig.defaultFor(GameType.TARNEEB_400)
        val round = TarneebEngine.calculateRound(
            GameType.TARNEEB_400,
            TarneebRoundInput(
                individualBids = listOf(5, 3, 2, 2), // 5->10, 3->3, 2->2, 2->2
                individualTricks = listOf(5, 2, 3, 3)
            ),
            rules
        )
        assertTrue(round.isValid)
        assertEquals(listOf(10, -3, 2, 2), round.seatDeltas)
        assertEquals(12, round.teamADelta)
        assertEquals(-1, round.teamBDelta)

        val blockedWin = TarneebEngine.checkWinStatus(
            gameType = GameType.TARNEEB_400,
            rules = rules,
            seatTotals = listOf(45, 10, -2, 12), // Team A = 43 >= 41 but partner is -2
            teamATotal = 43,
            teamBTotal = 22,
            playerNames = listOf("A", "B", "C", "D")
        )
        assertFalse(blockedWin.isFinished)

        val validWin = TarneebEngine.checkWinStatus(
            gameType = GameType.TARNEEB_400,
            rules = rules,
            seatTotals = listOf(40, 10, 2, 12),
            teamATotal = 42,
            teamBTotal = 22,
            playerNames = listOf("A", "B", "C", "D")
        )
        assertTrue(validWin.isFinished)
    }

    @Test
    fun invalidTricksSum_rejected() {
        val rules = GameRulesConfig.defaultFor(GameType.TARNEEB_CLASSIC)
        val bad = TarneebEngine.calculateRound(
            GameType.TARNEEB_CLASSIC,
            TarneebRoundInput(biddingTeam = 0, teamBid = 7, teamATricks = 8, teamBTricks = 8),
            rules
        )
        assertFalse(bad.isValid)
        assertTrue(bad.issues.any { it.code == ValidationErrorCode.TRICKS_SUM_INVALID })
    }
}
