package com.lamma.app.domain

import com.lamma.app.domain.commentary.CommentaryCategory.BID_FAIL
import com.lamma.app.domain.commentary.CommentaryCategory.BIG_BID
import com.lamma.app.domain.commentary.CommentaryCategory.BIG_LOSS
import com.lamma.app.domain.commentary.CommentaryCategory.CLOSE_RACE
import com.lamma.app.domain.commentary.CommentaryCategory.COMEBACK_FLIP
import com.lamma.app.domain.commentary.CommentaryCategory.KABOOT
import com.lamma.app.domain.commentary.CommentaryCategory.NEAR_WIN
import com.lamma.app.domain.commentary.CommentaryCategory.STREAK
import com.lamma.app.domain.commentary.CommentaryCategory.TRIX_FIRST
import com.lamma.app.domain.commentary.CommentaryCategory.WINNER_ANNOUNCE
import com.lamma.app.domain.commentary.MatchDirector
import com.lamma.app.domain.commentary.MatchMoment
import com.lamma.app.domain.commentary.RoundScene
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class MatchDirectorTest {
    private fun teams(before: List<Int>, deltas: List<Int>, earlier: List<List<Int>> = emptyList()) =
        RoundScene(isTrix = false, targetScore = 31, totalsBefore = before, deltas = deltas, earlierDeltas = earlier)

    private fun trix(before: List<Int>, deltas: List<Int>, earlier: List<List<Int>> = emptyList()) =
        RoundScene(isTrix = true, targetScore = 0, totalsBefore = before, deltas = deltas, earlierDeltas = earlier)

    private fun read(scene: RoundScene) = MatchDirector().read(scene)

    @Test
    fun winBeatsEverythingThenKaboot() {
        val scene = teams(listOf(10, 20), listOf(26, 0), listOf(listOf(10, 20))).copy(isKaboot = true)
        assertEquals(MatchMoment(WINNER_ANNOUNCE, 0), read(scene.copy(isFinished = true)))
        assertEquals(MatchMoment(KABOOT, 0), read(scene))
    }

    @Test
    fun comebackNeedsARealLeadBefore() {
        assertEquals(MatchMoment(COMEBACK_FLIP, 1), read(teams(listOf(9, 7), listOf(0, 8), listOf(listOf(9, 7)))))
        assertNotEquals(COMEBACK_FLIP, read(teams(listOf(0, 0), listOf(0, 8))).category)
        assertNotEquals(COMEBACK_FLIP, read(teams(listOf(7, 7), listOf(0, 8), listOf(listOf(7, 7)))).category)
    }

    @Test
    fun failedBidIsCalledOnTheBidderNotTheLeader() {
        assertEquals(MatchMoment(BID_FAIL, 1), read(teams(listOf(0, 0), listOf(7, -7))))
        assertEquals(MatchMoment(BIG_LOSS, 1), read(teams(listOf(0, 0), listOf(5, -9))))
    }

    @Test
    fun opponentsPointsAfterAFailedBidAreNotABigBid() {
        val director = MatchDirector()
        val scene = teams(listOf(0, 0), listOf(9, -7))
        assertEquals(BID_FAIL, director.read(scene).category)
        assertNotEquals(BIG_BID, director.read(scene).category)
    }

    @Test
    fun bigBidAndNearWin() {
        assertEquals(MatchMoment(BIG_BID, 0), read(teams(listOf(0, 0), listOf(10, 0))))
        assertEquals(MatchMoment(NEAR_WIN, 0), read(teams(listOf(18, 3), listOf(8, 0), listOf(listOf(18, 3)))))
    }

    @Test
    fun trixMoments() {
        val first = trix(listOf(0, 0, 0, 0), listOf(50, 200, 100, 150)).copy(isTrixLayout = true)
        assertEquals(MatchMoment(TRIX_FIRST, 1), read(first))
    }

    @Test
    fun streakNeedsThreeClearRoundsForTheSameSide() {
        val won = listOf(0, -20, -30, -80)
        val before = listOf(200, 100, 50, 0)
        assertEquals(MatchMoment(STREAK, 0), read(trix(before, won, listOf(won, won))))
        assertNotEquals(STREAK, read(trix(before, won, listOf(won, listOf(0, 0, -50, -80)))).category)
    }

    @Test
    fun closeRaceOnlyAfterTheGameHasTakenShape() {
        val earlier = listOf(listOf(7, 0), listOf(0, 8))
        assertEquals(CLOSE_RACE, read(teams(listOf(5, 13), listOf(7, 0), earlier)).category)
        assertNotEquals(CLOSE_RACE, read(teams(listOf(0, 0), listOf(7, 0))).category)
    }

    @Test
    fun smallMomentsAreNotRepeatedInARow() {
        val director = MatchDirector()
        val scene = teams(listOf(0, 0), listOf(7, -7))
        assertNotEquals(director.read(scene).category, director.read(scene).category)
    }

    @Test
    fun rivalAnswersBigMomentsAndEverySecondRound() {
        val director = MatchDirector()
        val kaboot = teams(listOf(0, 0), listOf(26, 0)).copy(isKaboot = true)
        assertEquals(1, director.rivalOf(kaboot, director.read(kaboot)))
        assertEquals(null, director.rivalOf(kaboot.copy(isFinished = true), MatchMoment(WINNER_ANNOUNCE, 0)))
        val quiet = trix(listOf(0, 0, 0, 0), listOf(0, -20, -60, -40))
        assertEquals(null, director.rivalOf(quiet, MatchMoment(TRIX_FIRST, 0)))
        val second = quiet.copy(earlierDeltas = listOf(listOf(0, 0, 0, 0)))
        assertEquals(2, director.rivalOf(second, MatchMoment(TRIX_FIRST, 0)))
    }
}
