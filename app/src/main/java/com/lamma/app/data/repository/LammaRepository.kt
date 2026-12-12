package com.lamma.app.data.repository

import com.lamma.app.data.local.LammaDatabase
import com.lamma.app.data.local.entity.AuditLogEntity
import com.lamma.app.data.local.entity.PlayerEntity
import com.lamma.app.data.local.entity.RoundEntity
import com.lamma.app.data.local.entity.SessionEntity
import com.lamma.app.domain.engine.TarneebEngine
import com.lamma.app.domain.engine.TrixEngine
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.RoundCalculationResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class PlayerStatsSummary(
    val name: String,
    val sessionsPlayed: Int,
    val wins: Int,
    val losses: Int,
    val highestScore: Int,
    val lowestScore: Int,
    val totalPoints: Int
)

data class HeadToHeadSummary(
    val playerA: String,
    val playerB: String,
    val matchesTogether: Int,
    val playerAWins: Int,
    val playerBWins: Int
)

data class PartnershipStatsSummary(
    val teamLabel: String,
    val matches: Int,
    val wins: Int
)

data class GameStatsSummary(
    val gameType: GameType,
    val sessionsCount: Int,
    val completedCount: Int
)

data class FullStatisticsReport(
    val totalSessions: Int = 0,
    val completedSessions: Int = 0,
    val topWinner: PlayerStatsSummary? = null,
    val mostLosses: PlayerStatsSummary? = null,
    val highestScoreRecord: Pair<String, Int>? = null,
    val lowestScoreRecord: Pair<String, Int>? = null,
    val leaderboard: List<PlayerStatsSummary> = emptyList(),
    val byGame: List<GameStatsSummary> = emptyList(),
    val headToHead: List<HeadToHeadSummary> = emptyList(),
    val partnerships: List<PartnershipStatsSummary> = emptyList()
)

class LammaRepository(private val db: LammaDatabase) {

    private val json = Json { ignoreUnknownKeys = true }

    fun observePlayers(): Flow<List<PlayerEntity>> = db.playerDao().observeAll()
    fun observeSessions(): Flow<List<SessionEntity>> = db.sessionDao().observeAll()
    fun observeLatestActiveSession(): Flow<SessionEntity?> = db.sessionDao().observeLatestActive()
    fun observeSession(sessionId: Long): Flow<SessionEntity?> = db.sessionDao().observeById(sessionId)
    fun observeRounds(sessionId: Long): Flow<List<RoundEntity>> = db.roundDao().observeForSession(sessionId)
    fun observeAuditLogs(sessionId: Long): Flow<List<AuditLogEntity>> = db.auditLogDao().observeForSession(sessionId)

    suspend fun ensurePlayersSaved(names: List<String>) {
        names.map { it.trim() }.filter { it.isNotEmpty() }.forEach { name ->
            db.playerDao().insertIgnore(PlayerEntity(name = name))
        }
    }

    suspend fun deletePlayer(player: PlayerEntity) = db.playerDao().delete(player)

    suspend fun createSession(
        gameType: GameType,
        rules: GameRulesConfig,
        playerNames: List<String>,
        startingSeat: Int,
        startingKingdom: Int
    ): Long {
        ensurePlayersSaved(playerNames)
        val session = SessionEntity(
            gameType = gameType.name,
            rulesJson = json.encodeToString(rules),
            player0Name = playerNames[0].trim(),
            player1Name = playerNames[1].trim(),
            player2Name = playerNames[2].trim(),
            player3Name = playerNames[3].trim(),
            startingSeat = startingSeat,
            currentKingdom = startingKingdom
        )
        val id = db.sessionDao().insert(session)
        db.auditLogDao().insert(
            AuditLogEntity(sessionId = id, action = "SESSION_CREATED", detail = "Started ${gameType.name}")
        )
        return id
    }

    suspend fun deleteSession(sessionId: Long) {
        db.sessionDao().deleteById(sessionId)
    }

    suspend fun recordRound(
        sessionId: Long,
        kingdomIndex: Int,
        contractOrBidLabel: String,
        payloadJson: String,
        result: RoundCalculationResult,
        isManualOverride: Boolean = false
    ): SessionEntity? {
        val existingRounds = db.roundDao().getForSession(sessionId)
        val nextNumber = (existingRounds.maxOfOrNull { it.roundNumber } ?: 0) + 1
        val round = RoundEntity(
            sessionId = sessionId,
            roundNumber = nextNumber,
            kingdomIndex = kingdomIndex,
            contractOrBidLabel = contractOrBidLabel,
            payloadJson = payloadJson,
            seat0Delta = result.seatDeltas[0],
            seat1Delta = result.seatDeltas[1],
            seat2Delta = result.seatDeltas[2],
            seat3Delta = result.seatDeltas[3],
            teamADelta = result.teamADelta,
            teamBDelta = result.teamBDelta,
            isKaboot = result.isKaboot,
            isManualOverride = isManualOverride
        )
        db.roundDao().insert(round)
        if (isManualOverride) {
            db.auditLogDao().insert(
                AuditLogEntity(
                    sessionId = sessionId,
                    action = "MANUAL_OVERRIDE",
                    detail = "Round $nextNumber saved with manual override: $contractOrBidLabel"
                )
            )
        }
        return recomputeSessionTotals(sessionId)
    }

    suspend fun updateRound(round: RoundEntity, auditNote: String): SessionEntity? {
        db.roundDao().update(round)
        db.auditLogDao().insert(
            AuditLogEntity(
                sessionId = round.sessionId,
                action = "ROUND_EDITED",
                detail = "Round ${round.roundNumber}: $auditNote"
            )
        )
        return recomputeSessionTotals(round.sessionId)
    }

    suspend fun deleteRound(round: RoundEntity): SessionEntity? {
        db.roundDao().delete(round)
        db.auditLogDao().insert(
            AuditLogEntity(
                sessionId = round.sessionId,
                action = "ROUND_UNDO",
                detail = "Removed round ${round.roundNumber}"
            )
        )
        return recomputeSessionTotals(round.sessionId)
    }

    suspend fun recomputeSessionTotals(sessionId: Long): SessionEntity? {
        val session = db.sessionDao().getById(sessionId) ?: return null
        val rounds = db.roundDao().getForSession(sessionId)
        val gameType = runCatching { GameType.valueOf(session.gameType) }.getOrDefault(GameType.TRIX_CLASSIC)
        val rules = runCatching { json.decodeFromString<GameRulesConfig>(session.rulesJson) }
            .getOrDefault(GameRulesConfig.defaultFor(gameType))

        val s0 = rounds.sumOf { it.seat0Delta }
        val s1 = rounds.sumOf { it.seat1Delta }
        val s2 = rounds.sumOf { it.seat2Delta }
        val s3 = rounds.sumOf { it.seat3Delta }
        val teamA = rounds.sumOf { it.teamADelta }
        val teamB = rounds.sumOf { it.teamBDelta }

        val seatTotals = listOf(s0, s1, s2, s3)
        val contractsPerKingdom = when {
            !gameType.isTrix -> 1
            TrixEngine.isComplexMode(gameType) -> 4
            else -> 5
        }
        val nextKingdom = if (gameType.isTrix) {
            (rounds.size / contractsPerKingdom).coerceIn(0, 3)
        } else {
            0
        }

        val winStatus = if (gameType.isTrix) {
            TrixEngine.checkWinStatus(gameType, rounds.size, seatTotals, session.playerNames(), teamA, teamB)
        } else {
            TarneebEngine.checkWinStatus(gameType, rules, seatTotals, teamA, teamB, session.playerNames())
        }

        val updated = session.copy(
            currentKingdom = nextKingdom,
            seat0Total = s0,
            seat1Total = s1,
            seat2Total = s2,
            seat3Total = s3,
            teamATotal = teamA,
            teamBTotal = teamB,
            isFinished = winStatus.isFinished,
            winnerLabel = winStatus.winnerLabel,
            updatedAt = System.currentTimeMillis()
        )
        db.sessionDao().update(updated)
        return updated
    }

    suspend fun finishSessionManually(sessionId: Long): SessionEntity? {
        val session = db.sessionDao().getById(sessionId) ?: return null
        val gameType = runCatching { GameType.valueOf(session.gameType) }.getOrDefault(GameType.TRIX_CLASSIC)
        val rules = runCatching { json.decodeFromString<GameRulesConfig>(session.rulesJson) }
            .getOrDefault(GameRulesConfig.defaultFor(gameType))
        val winStatus = if (gameType.isTrix) {
            TrixEngine.evaluateWinner(gameType, session.seatTotals(), session.teamATotal, session.teamBTotal, session.playerNames())
        } else {
            TarneebEngine.checkWinStatus(gameType, rules.copy(targetScore = Int.MIN_VALUE), session.seatTotals(), session.teamATotal, session.teamBTotal, session.playerNames())
        }
        val updated = session.copy(
            isFinished = true,
            winnerLabel = winStatus.winnerLabel,
            updatedAt = System.currentTimeMillis()
        )
        db.sessionDao().update(updated)
        db.auditLogDao().insert(
            AuditLogEntity(sessionId = sessionId, action = "SESSION_FINISHED", detail = "Winner: ${winStatus.winnerLabel}")
        )
        return updated
    }

    fun observeStatistics(): Flow<FullStatisticsReport> {
        return combine(db.sessionDao().observeAll(), db.playerDao().observeAll()) { sessions, _ ->
            computeStatistics(sessions)
        }
    }

    private fun computeStatistics(sessions: List<SessionEntity>): FullStatisticsReport {
        if (sessions.isEmpty()) return FullStatisticsReport()

        val completed = sessions.filter { it.isFinished }
        val playerMap = mutableMapOf<String, MutableList<Pair<Int, Boolean>>>() // name -> list of (score, won)
        val partnershipMap = mutableMapOf<String, Pair<Int, Int>>() // teamLabel -> (matches, wins)
        val h2hMap = mutableMapOf<Pair<String, String>, Triple<Int, Int, Int>>() // (A,B) -> (matches, aWins, bWins)

        for (session in sessions) {
            val gameType = runCatching { GameType.valueOf(session.gameType) }.getOrDefault(GameType.TRIX_CLASSIC)
            val rules = runCatching { json.decodeFromString<GameRulesConfig>(session.rulesJson) }
                .getOrDefault(GameRulesConfig.defaultFor(gameType))
            val names = session.playerNames()
            val totals = session.seatTotals()
            val winnerSeats = if (session.isFinished) {
                if (gameType.isTrix) {
                    TrixEngine.checkWinStatus(gameType, 999, totals, names).winningSeatIndices
                } else {
                    TarneebEngine.checkWinStatus(
                        gameType, rules, totals, session.teamATotal, session.teamBTotal, names
                    ).winningSeatIndices
                }
            } else emptyList()

            names.forEachIndexed { idx, name ->
                val list = playerMap.getOrPut(name) { mutableListOf() }
                val score = if (rules.isPartnership && !gameType.isTrix && gameType != GameType.TARNEEB_400) {
                    if (idx == 0 || idx == 2) session.teamATotal else session.teamBTotal
                } else {
                    totals[idx]
                }
                list += Pair(score, idx in winnerSeats)
            }

            if (rules.isPartnership) {
                val teamAKey = listOf(names[0], names[2]).sorted().joinToString(" & ")
                val teamBKey = listOf(names[1], names[3]).sorted().joinToString(" & ")
                val aWon = 0 in winnerSeats
                val bWon = 1 in winnerSeats
                val prevA = partnershipMap[teamAKey] ?: (0 to 0)
                partnershipMap[teamAKey] = (prevA.first + 1) to (prevA.second + if (aWon) 1 else 0)
                val prevB = partnershipMap[teamBKey] ?: (0 to 0)
                partnershipMap[teamBKey] = (prevB.first + 1) to (prevB.second + if (bWon) 1 else 0)
            }

            if (session.isFinished) {
                for (i in 0..3) {
                    for (j in i + 1..3) {
                        val a = names[i]
                        val b = names[j]
                        if (a == b) continue
                        val key = if (a < b) a to b else b to a
                        val cur = h2hMap[key] ?: Triple(0, 0, 0)
                        val firstWon = if (a < b) (i in winnerSeats && j !in winnerSeats) else (j in winnerSeats && i !in winnerSeats)
                        val secondWon = if (a < b) (j in winnerSeats && i !in winnerSeats) else (i in winnerSeats && j !in winnerSeats)
                        h2hMap[key] = Triple(
                            cur.first + 1,
                            cur.second + if (firstWon) 1 else 0,
                            cur.third + if (secondWon) 1 else 0
                        )
                    }
                }
            }
        }

        val leaderboard = playerMap.map { (name, entries) ->
            val wins = entries.count { it.second }
            val losses = entries.size - wins
            PlayerStatsSummary(
                name = name,
                sessionsPlayed = entries.size,
                wins = wins,
                losses = losses,
                highestScore = entries.maxOf { it.first },
                lowestScore = entries.minOf { it.first },
                totalPoints = entries.sumOf { it.first }
            )
        }.sortedWith(compareByDescending<PlayerStatsSummary> { it.wins }.thenByDescending { it.totalPoints })

        val byGame = GameType.entries.mapNotNull { gt ->
            val list = sessions.filter { it.gameType == gt.name }
            if (list.isEmpty()) null else GameStatsSummary(gt, list.size, list.count { it.isFinished })
        }

        val h2h = h2hMap.map { (pair, stats) ->
            HeadToHeadSummary(pair.first, pair.second, stats.first, stats.second, stats.third)
        }.sortedByDescending { it.matchesTogether }.take(10)

        val partnerships = partnershipMap.map { (label, stats) ->
            PartnershipStatsSummary(label, stats.first, stats.second)
        }.sortedByDescending { it.wins }.take(10)

        val highest = leaderboard.maxByOrNull { it.highestScore }?.let { it.name to it.highestScore }
        val lowest = leaderboard.minByOrNull { it.lowestScore }?.let { it.name to it.lowestScore }

        return FullStatisticsReport(
            totalSessions = sessions.size,
            completedSessions = completed.size,
            topWinner = leaderboard.maxByOrNull { it.wins },
            mostLosses = leaderboard.maxByOrNull { it.losses },
            highestScoreRecord = highest,
            lowestScoreRecord = lowest,
            leaderboard = leaderboard,
            byGame = byGame,
            headToHead = h2h,
            partnerships = partnerships
        )
    }
}
