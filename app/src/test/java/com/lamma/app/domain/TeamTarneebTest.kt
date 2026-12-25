package com.lamma.app.domain

import com.lamma.app.data.local.entity.SessionEntity
import com.lamma.app.data.repository.computeStatistics
import com.lamma.app.domain.engine.TarneebEngine
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.TarneebRoundInput
import com.lamma.app.domain.model.bidsAsTeam
import com.lamma.app.domain.model.teamLabel
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TeamTarneebTest {
    private val type = GameType.TARNEEB_CLASSIC
    private val rules = GameRulesConfig.defaultFor(type)

    private fun play(team: Int, bid: Int, bidderTricks: Int): List<Int> {
        val a = if (team == 0) bidderTricks else 13 - bidderTricks
        val input = TarneebRoundInput(
            biddingTeam = team, teamBid = bid, teamATricks = a, teamBTricks = 13 - a, kabootDeclared = bid == 13
        )
        return TarneebEngine.calculateRound(type, input, rules).let { listOf(it.teamADelta, it.teamBDelta) }
    }

    @Test
    fun madeBidScoresForTheBidderAndLeavesTheOtherTeamAtZero() {
        assertEquals(listOf(10, 0), play(team = 0, bid = 10, bidderTricks = 10))
        assertEquals(listOf(0, 7), play(team = 1, bid = 7, bidderTricks = 7))
    }

    @Test
    fun failedBidIsDeductedAndTheOtherTeamGetsItsTricks() {
        assertEquals(listOf(-7, 8), play(team = 0, bid = 7, bidderTricks = 5))
        assertEquals(listOf(4, -10), play(team = 1, bid = 10, bidderTricks = 9))
        assertEquals(listOf(-26, 1), play(team = 0, bid = 13, bidderTricks = 12))
    }

    @Test
    fun onlyOneNamePerTeamIsNeeded() {
        val names = listOf("ساجد", "محمود", "", "")
        assertEquals("ساجد", teamLabel(names, 0))
        assertEquals("محمود", TarneebEngine.checkWinStatus(type, rules, listOf(0, 0, 0, 0), 12, 33, names).winnerLabel)
        val report = computeStatistics(
            listOf(
                SessionEntity(
                    id = 1, gameType = type.name, rulesJson = Json.encodeToString(rules),
                    player0Name = "ساجد", player1Name = "محمود", player2Name = "", player3Name = "",
                    teamATotal = 12, teamBTotal = 33, isFinished = true, winnerLabel = "محمود"
                )
            )
        )
        assertEquals(setOf("ساجد", "محمود"), report.leaderboard.map { it.name }.toSet())
        assertEquals(1, report.headToHead.size)
        assertTrue(report.partnerships.isEmpty())
    }

    @Test
    fun onlySharedBidsUseTheTeamSheet() {
        assertTrue(rules.bidsAsTeam(type))
        assertTrue(GameRulesConfig.defaultFor(GameType.TARNEEB_EGYPTIAN).bidsAsTeam(GameType.TARNEEB_EGYPTIAN))
        for (other in listOf(GameType.TARNEEB_400, GameType.TARNEEB_SYRIAN_41, GameType.TRIX_PARTNERSHIP)) {
            assertFalse(GameRulesConfig.defaultFor(other).bidsAsTeam(other))
        }
    }
}
