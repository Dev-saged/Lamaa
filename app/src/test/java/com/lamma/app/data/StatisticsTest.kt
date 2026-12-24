package com.lamma.app.data

import com.lamma.app.data.local.entity.SessionEntity
import com.lamma.app.data.repository.computeStatistics
import com.lamma.app.domain.engine.TarneebEngine
import com.lamma.app.domain.engine.TrixEngine
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class StatisticsTest {

    private val names = listOf("ساجد", "محمد", "خالد", "عمر")

    private fun session(type: GameType, seats: List<Int>, teamA: Int, teamB: Int, finished: Boolean) = SessionEntity(
        gameType = type.name,
        rulesJson = Json.encodeToString(GameRulesConfig.defaultFor(type)),
        player0Name = names[0], player1Name = names[1], player2Name = names[2], player3Name = names[3],
        seat0Total = seats[0], seat1Total = seats[1], seat2Total = seats[2], seat3Total = seats[3],
        teamATotal = teamA, teamBTotal = teamB, isFinished = finished
    )

    private fun report(vararg sessions: SessionEntity) =
        computeStatistics(sessions.toList()).leaderboard.associateBy { it.name }

    @Test
    fun manuallyFinishedTarneebBelowTargetStillHasWinners() {
        val players = report(session(GameType.TARNEEB_CLASSIC, listOf(20, 9, 20, 9), 20, 9, finished = true))
        assertEquals(1, players.getValue("ساجد").wins)
        assertEquals(1, players.getValue("خالد").wins)
        assertEquals(1, players.getValue("محمد").losses)
        assertEquals(0, players.getValue("محمد").wins)
    }

    @Test
    fun runningSessionIsNotALoss() {
        val players = report(session(GameType.TRIX_COMPLEX, listOf(-100, -50, 25, -375), -75, -425, finished = false))
        assertEquals(listOf(0, 0, 0, 0), names.map { players.getValue(it).losses })
        assertEquals(1, players.getValue("ساجد").sessionsPlayed)
    }

    @Test
    fun trixPartnersShareTheTeamScore() {
        val players = report(session(GameType.TRIX_COMPLEX_PARTNERSHIP, listOf(-200, -300, 0, 0), -200, -300, finished = true))
        assertEquals(-200, players.getValue("خالد").highestScore)
        assertEquals(-300, players.getValue("عمر").highestScore)
        assertEquals(1, players.getValue("خالد").wins)
    }

    @Test
    fun manualFinishOf400DeclaresLeaderEvenWithNegativePartner() {
        val rules = GameRulesConfig.defaultFor(GameType.TARNEEB_400).copy(use400PointScale = true, targetScore = 41)
        val status = TarneebEngine.evaluateLeader(GameType.TARNEEB_400, rules, listOf(30, 5, -4, 6), 26, 11, names)
        assertEquals("ساجد & خالد", status.winnerLabel)
    }

    @Test
    fun kingdomsContinueFromTheChosenOne() {
        assertEquals(2, TrixEngine.kingdomAfter(GameType.TRIX_CLASSIC, 2, 0))
        assertEquals(2, TrixEngine.kingdomAfter(GameType.TRIX_CLASSIC, 2, 4))
        assertEquals(3, TrixEngine.kingdomAfter(GameType.TRIX_CLASSIC, 2, 5))
        assertEquals(0, TrixEngine.kingdomAfter(GameType.TRIX_CLASSIC, 2, 10))
        assertEquals(3, TrixEngine.kingdomAfter(GameType.TRIX_COMPLEX, 0, 8))
    }

    @Test
    fun everyPlayerOwnsTwoComplexRoundsStartingFromTheChosenSeat() {
        val owners = (0 until 8).map { TrixEngine.kingdomStatus(GameType.TRIX_COMPLEX, 2, 0, it) }
        assertEquals(listOf(2, 2, 3, 3, 0, 0, 1, 1), owners.map { it.ownerSeat })
        assertEquals(listOf(1, 2, 1, 2, 1, 2, 1, 2), owners.map { it.round })
        assertEquals(8, TrixEngine.requiredRoundsForCompleteGame(GameType.TRIX_COMPLEX))
        assertEquals(20, TrixEngine.requiredRoundsForCompleteGame(GameType.TRIX_CLASSIC))
    }
}
