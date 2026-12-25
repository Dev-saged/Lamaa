package com.lamma.app.domain.engine

import com.lamma.app.domain.model.teamLabel
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.GameWinStatus
import com.lamma.app.domain.model.Multiplier
import com.lamma.app.domain.model.RoundCalculationResult
import com.lamma.app.domain.model.TarneebRoundInput
import com.lamma.app.domain.model.ValidationErrorCode
import com.lamma.app.domain.model.ValidationIssue

object TarneebEngine {

    fun requiredMinTotalBidForSyrianOr400(currentSeatTotals: List<Int>, is400Scale: Boolean): Int {
        val threshold30 = if (is400Scale) 300 else 30
        val threshold40 = if (is400Scale) 400 else 40
        val maxScore = currentSeatTotals.maxOrNull() ?: 0
        return when {
            maxScore >= threshold40 -> 13
            maxScore >= threshold30 -> 12
            else -> 11
        }
    }

    fun validate(
        gameType: GameType,
        input: TarneebRoundInput,
        rules: GameRulesConfig,
        currentSeatTotals: List<Int> = listOf(0, 0, 0, 0)
    ): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()
        val isIndividualBidding = gameType == GameType.TARNEEB_SYRIAN_41 ||
            gameType == GameType.TARNEEB_400 ||
            (gameType == GameType.TARNEEB_CUSTOM && !rules.isPartnership)

        if (isIndividualBidding) {
            if (input.individualTricks.size != 4 || input.individualTricks.any { it < 0 }) {
                issues += ValidationIssue(ValidationErrorCode.NEGATIVE_COUNT, technicalDetail = "Negative tricks")
            } else {
                val sum = input.individualTricks.sum()
                if (sum != 13) {
                    issues += ValidationIssue(
                        code = ValidationErrorCode.TRICKS_SUM_INVALID,
                        actualValue = sum,
                        expectedMin = 13,
                        expectedMax = 13
                    )
                }
            }
            if (input.individualBids.size != 4) {
                issues += ValidationIssue(ValidationErrorCode.BID_OUT_OF_RANGE, technicalDetail = "4 bids required")
            } else {
                input.individualBids.forEach { bid ->
                    if (bid < rules.minBid || bid > rules.maxBid) {
                        issues += ValidationIssue(
                            code = ValidationErrorCode.BID_OUT_OF_RANGE,
                            actualValue = bid,
                            expectedMin = rules.minBid,
                            expectedMax = rules.maxBid
                        )
                    }
                }
                val minTotalBid = if (gameType == GameType.TARNEEB_SYRIAN_41 || gameType == GameType.TARNEEB_400) {
                    requiredMinTotalBidForSyrianOr400(currentSeatTotals, rules.use400PointScale)
                } else {
                    11
                }
                val bidSum = input.individualBids.sum()
                if (bidSum < minTotalBid) {
                    issues += ValidationIssue(
                        code = ValidationErrorCode.BID_SUM_TOO_LOW,
                        actualValue = bidSum,
                        expectedMin = minTotalBid,
                        expectedMax = 52
                    )
                }
            }
        } else {
            if (input.teamATricks < 0 || input.teamBTricks < 0) {
                issues += ValidationIssue(ValidationErrorCode.NEGATIVE_COUNT)
            } else {
                val sum = input.teamATricks + input.teamBTricks
                if (sum != 13) {
                    issues += ValidationIssue(
                        code = ValidationErrorCode.TRICKS_SUM_INVALID,
                        actualValue = sum,
                        expectedMin = 13,
                        expectedMax = 13
                    )
                }
            }
            if (input.teamBid < rules.minBid || input.teamBid > rules.maxBid) {
                issues += ValidationIssue(
                    code = ValidationErrorCode.BID_OUT_OF_RANGE,
                    actualValue = input.teamBid,
                    expectedMin = rules.minBid,
                    expectedMax = rules.maxBid
                )
            }
        }
        return issues
    }

    fun calculateRound(
        gameType: GameType,
        input: TarneebRoundInput,
        rules: GameRulesConfig,
        currentSeatTotals: List<Int> = listOf(0, 0, 0, 0)
    ): RoundCalculationResult {
        val issues = validate(gameType, input, rules, currentSeatTotals)
        if (issues.isNotEmpty()) {
            return RoundCalculationResult(
                seatDeltas = listOf(0, 0, 0, 0),
                teamADelta = 0,
                teamBDelta = 0,
                isValid = false,
                issues = issues
            )
        }

        return when (gameType) {
            GameType.TARNEEB_CLASSIC -> calculatePartnershipTarneeb(input, rules, allowMultiplier = false)
            GameType.TARNEEB_EGYPTIAN -> calculatePartnershipTarneeb(input, rules, allowMultiplier = rules.allowDoubling)
            GameType.TARNEEB_SYRIAN_41 -> calculateSyrian41(input)
            GameType.TARNEEB_400 -> calculateTarneeb400(input, rules)
            GameType.TARNEEB_CUSTOM -> {
                if (rules.isPartnership) {
                    calculatePartnershipTarneeb(input, rules, allowMultiplier = rules.allowDoubling)
                } else {
                    calculateSyrian41(input)
                }
            }
            else -> RoundCalculationResult(listOf(0, 0, 0, 0), 0, 0, isValid = false)
        }
    }

    private fun calculatePartnershipTarneeb(
        input: TarneebRoundInput,
        rules: GameRulesConfig,
        allowMultiplier: Boolean
    ): RoundCalculationResult {
        val factor = if (allowMultiplier) input.multiplier.factor else 1
        val bidderTricks = if (input.biddingTeam == 0) input.teamATricks else input.teamBTricks
        val opponentTricks = if (input.biddingTeam == 0) input.teamBTricks else input.teamATricks

        val isKaboot = bidderTricks == 13
        val succeeded = bidderTricks >= input.teamBid

        val bidderDelta: Int
        val opponentDelta: Int

        if (succeeded) {
            bidderDelta = when {
                isKaboot && (input.kabootDeclared || input.teamBid == 13) -> rules.kabootDeclaredBonus * factor
                isKaboot -> rules.kabootUndeclaredBonus * factor
                rules.awardActualTricksOnSuccess -> bidderTricks * factor
                else -> input.teamBid * factor
            }
            opponentDelta = 0
        } else {
            val penaltyBase = if (input.kabootDeclared || input.teamBid == 13) {
                rules.kabootDeclaredBonus
            } else {
                input.teamBid
            }
            bidderDelta = -penaltyBase * factor
            opponentDelta = opponentTricks * factor
        }

        val teamADelta = if (input.biddingTeam == 0) bidderDelta else opponentDelta
        val teamBDelta = if (input.biddingTeam == 1) bidderDelta else opponentDelta

        // Store team score on both partner seats for display consistency, while teamA/teamB hold exact team delta
        val seatDeltas = listOf(teamADelta, teamBDelta, teamADelta, teamBDelta)
        return RoundCalculationResult(
            seatDeltas = seatDeltas,
            teamADelta = teamADelta,
            teamBDelta = teamBDelta,
            isKaboot = isKaboot,
            isValid = true,
            summaryLabel = "Bid ${input.teamBid} (${if (succeeded) "OK" else "FAIL"})"
        )
    }

    private fun calculateSyrian41(input: TarneebRoundInput): RoundCalculationResult {
        val deltas = List(4) { seat ->
            val bid = input.individualBids[seat]
            val tricks = input.individualTricks[seat]
            if (tricks >= bid) bid else -bid
        }
        val isKaboot = input.individualTricks.any { it == 13 }
        return RoundCalculationResult(
            seatDeltas = deltas,
            teamADelta = deltas[0] + deltas[2],
            teamBDelta = deltas[1] + deltas[3],
            isKaboot = isKaboot,
            isValid = true,
            summaryLabel = "Syrian 41 Bids: ${input.individualBids.joinToString("/")}"
        )
    }

    private fun calculateTarneeb400(input: TarneebRoundInput, rules: GameRulesConfig): RoundCalculationResult {
        val scale = if (rules.use400PointScale) 10 else 1
        val deltas = List(4) { seat ->
            val bid = input.individualBids[seat]
            val tricks = input.individualTricks[seat]
            val points = when {
                bid in 2..4 -> bid * scale
                bid in 5..8 -> bid * 2 * scale
                bid >= 9 -> bid * 3 * scale
                else -> bid * scale
            }
            if (tricks >= bid) points else -points
        }
        val teamADelta = deltas[0] + deltas[2]
        val teamBDelta = deltas[1] + deltas[3]
        val isKaboot = input.individualTricks.any { it == 13 }
        return RoundCalculationResult(
            seatDeltas = deltas,
            teamADelta = teamADelta,
            teamBDelta = teamBDelta,
            isKaboot = isKaboot,
            isValid = true,
            summaryLabel = "400 Bids: ${input.individualBids.joinToString("/")}"
        )
    }

    /** الأعلى رصيداً الآن بغض النظر عن الهدف؛ لإنهاء الجلسة يدوياً. */
    fun evaluateLeader(
        gameType: GameType,
        rules: GameRulesConfig,
        seatTotals: List<Int>,
        teamATotal: Int,
        teamBTotal: Int,
        playerNames: List<String>
    ): GameWinStatus {
        val individual = gameType == GameType.TARNEEB_SYRIAN_41 ||
            (gameType == GameType.TARNEEB_CUSTOM && !rules.isPartnership)
        val winners = when {
            individual -> {
                val best = seatTotals.max()
                seatTotals.indices.filter { seatTotals[it] == best }
            }
            teamATotal >= teamBTotal -> listOf(0, 2)
            else -> listOf(1, 3)
        }
        return GameWinStatus(true, winners.map { playerNames[it] }.filter { it.isNotBlank() }.joinToString(" & "), winners)
    }

    fun targetFor(gameType: GameType, rules: GameRulesConfig): Int =
        if (gameType == GameType.TARNEEB_400 && rules.use400PointScale && rules.targetScore < 100) {
            rules.targetScore * 10
        } else {
            rules.targetScore
        }

    fun checkWinStatus(
        gameType: GameType,
        rules: GameRulesConfig,
        seatTotals: List<Int>,
        teamATotal: Int,
        teamBTotal: Int,
        playerNames: List<String>
    ): GameWinStatus {
        val target = targetFor(gameType, rules)

        return when (gameType) {
            GameType.TARNEEB_SYRIAN_41 -> {
                val maxScore = seatTotals.maxOrNull() ?: 0
                if (maxScore >= target) {
                    val winners = seatTotals.mapIndexedNotNull { i, s -> if (s == maxScore) i else null }
                    GameWinStatus(true, winners.joinToString(" & ") { playerNames[it] }, winners)
                } else {
                    GameWinStatus(false)
                }
            }
            GameType.TARNEEB_400 -> {
                val teamAValid = teamATotal >= target &&
                    (!rules.requirePartnerNonNegativeToWin || (seatTotals[0] >= 0 && seatTotals[2] >= 0))
                val teamBValid = teamBTotal >= target &&
                    (!rules.requirePartnerNonNegativeToWin || (seatTotals[1] >= 0 && seatTotals[3] >= 0))
                when {
                    teamAValid && (!teamBValid || teamATotal >= teamBTotal) ->
                        GameWinStatus(true, teamLabel(playerNames, 0), listOf(0, 2))
                    teamBValid ->
                        GameWinStatus(true, teamLabel(playerNames, 1), listOf(1, 3))
                    else -> GameWinStatus(false)
                }
            }
            GameType.TARNEEB_CUSTOM -> {
                if (!rules.isPartnership) {
                    val maxScore = seatTotals.maxOrNull() ?: 0
                    if (maxScore >= target) {
                        val winners = seatTotals.mapIndexedNotNull { i, s -> if (s == maxScore) i else null }
                        GameWinStatus(true, winners.joinToString(" & ") { playerNames[it] }, winners)
                    } else GameWinStatus(false)
                } else {
                    when {
                        teamATotal >= target && teamATotal >= teamBTotal ->
                            GameWinStatus(true, teamLabel(playerNames, 0), listOf(0, 2))
                        teamBTotal >= target ->
                            GameWinStatus(true, teamLabel(playerNames, 1), listOf(1, 3))
                        else -> GameWinStatus(false)
                    }
                }
            }
            else -> {
                when {
                    teamATotal >= target && teamATotal >= teamBTotal ->
                        GameWinStatus(true, teamLabel(playerNames, 0), listOf(0, 2))
                    teamBTotal >= target ->
                        GameWinStatus(true, teamLabel(playerNames, 1), listOf(1, 3))
                    else -> GameWinStatus(false)
                }
            }
        }
    }
}
