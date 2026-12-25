package com.lamma.app.domain.engine

import com.lamma.app.domain.model.teamLabel
import com.lamma.app.domain.model.GameRulesConfig
import com.lamma.app.domain.model.GameType
import com.lamma.app.domain.model.GameWinStatus
import com.lamma.app.domain.model.RoundCalculationResult
import com.lamma.app.domain.model.TrixContract
import com.lamma.app.domain.model.TrixRoundInput
import com.lamma.app.domain.model.ValidationErrorCode
import com.lamma.app.domain.model.ValidationIssue

/** موقع اللعب بين الممالك. [passed] ممالك انتهت (0..3)، و[round] الجولة القادمة داخل المملكة. */
data class KingdomStatus(val index: Int, val passed: Int, val ownerSeat: Int, val round: Int, val rounds: Int) {
    val isLast: Boolean get() = passed == 3
}

object TrixEngine {

    fun isComplexMode(gameType: GameType): Boolean {
        return gameType == GameType.TRIX_COMPLEX || gameType == GameType.TRIX_COMPLEX_PARTNERSHIP
    }

    fun validate(
        gameType: GameType,
        input: TrixRoundInput,
        rules: GameRulesConfig,
        usedContractsInKingdom: Set<TrixContract> = emptySet()
    ): List<ValidationIssue> {
        val issues = mutableListOf<ValidationIssue>()

        // Palestinian Complex Mode: Players are completely FREE to play Complex (-500 + open doubling)
        // every single round without ever being locked or forced into +500 Trix.
        if (!isComplexMode(gameType) && input.contract in usedContractsInKingdom) {
            issues += ValidationIssue(
                code = ValidationErrorCode.CONTRACT_ALREADY_USED,
                technicalDetail = "Contract ${input.contract} already played in kingdom ${input.kingdomIndex + 1}"
            )
        }

        fun checkKing() {
            if (input.kingHolderSeat !in 0..3) {
                issues += ValidationIssue(
                    code = ValidationErrorCode.KING_HOLDER_MISSING,
                    actualValue = input.kingHolderSeat,
                    expectedMin = 0,
                    expectedMax = 3,
                    technicalDetail = "King of Hearts holder must be seat 0..3"
                )
            }
        }

        fun checkDiamonds() {
            if (input.diamondsBySeat.size != 4 || input.diamondsBySeat.any { it < 0 }) {
                issues += ValidationIssue(ValidationErrorCode.NEGATIVE_COUNT, technicalDetail = "Diamonds count negative")
            } else {
                val sum = input.diamondsBySeat.sum()
                if (sum != 13) {
                    issues += ValidationIssue(
                        code = ValidationErrorCode.DIAMONDS_SUM_INVALID,
                        actualValue = sum,
                        expectedMin = 13,
                        expectedMax = 13,
                        technicalDetail = "Diamonds sum is $sum instead of 13"
                    )
                }
            }
        }

        fun checkQueens() {
            if (input.queensBySeat.size != 4 || input.queensBySeat.any { it < 0 } ||
                input.doubledQueensTakenBySeat.any { it < 0 } ||
                input.doubledQueensCreditBySeat.any { it < 0 }
            ) {
                issues += ValidationIssue(ValidationErrorCode.NEGATIVE_COUNT, technicalDetail = "Queens count negative")
            } else {
                val sum = input.queensBySeat.sum()
                if (sum != 4) {
                    issues += ValidationIssue(
                        code = ValidationErrorCode.QUEENS_SUM_INVALID,
                        actualValue = sum,
                        expectedMin = 4,
                        expectedMax = 4,
                        technicalDetail = "Queens sum is $sum instead of 4"
                    )
                }
            }
        }

        fun checkCollections() {
            if (input.collectionsBySeat.size != 4 || input.collectionsBySeat.any { it < 0 }) {
                issues += ValidationIssue(ValidationErrorCode.NEGATIVE_COUNT, technicalDetail = "Collections count negative")
            } else {
                val sum = input.collectionsBySeat.sum()
                if (sum != 13) {
                    issues += ValidationIssue(
                        code = ValidationErrorCode.COLLECTIONS_SUM_INVALID,
                        actualValue = sum,
                        expectedMin = 13,
                        expectedMax = 13,
                        technicalDetail = "Collections sum is $sum instead of 13"
                    )
                }
            }
        }

        fun checkTrixOrder() {
            val order = input.trixFinishOrderSeats
            if (order.size != 4 || order.toSet() != setOf(0, 1, 2, 3)) {
                issues += ValidationIssue(
                    code = ValidationErrorCode.TRIX_ORDER_INVALID,
                    technicalDetail = "Trix finish order must contain unique seats 0,1,2,3"
                )
            }
        }

        when (input.contract) {
            TrixContract.KING_OF_HEARTS -> checkKing()
            TrixContract.DIAMONDS -> checkDiamonds()
            TrixContract.QUEENS -> checkQueens()
            TrixContract.COLLECTIONS -> checkCollections()
            TrixContract.TRIX -> checkTrixOrder()
            TrixContract.COMPLEX -> {
                checkKing()
                checkDiamonds()
                checkQueens()
                checkCollections()
            }
        }
        return issues
    }

    fun calculateRound(
        gameType: GameType,
        input: TrixRoundInput,
        rules: GameRulesConfig,
        usedContractsInKingdom: Set<TrixContract> = emptySet()
    ): RoundCalculationResult {
        val issues = validate(gameType, input, rules, usedContractsInKingdom)
        if (issues.isNotEmpty()) {
            return RoundCalculationResult(
                seatDeltas = listOf(0, 0, 0, 0),
                teamADelta = 0,
                teamBDelta = 0,
                isValid = false,
                issues = issues
            )
        }

        val deltas = MutableList(4) { 0 }

        fun applyKing() {
            val holder = input.kingHolderSeat
            val doubler = if (rules.allowDoubling) input.kingDoublerSeat else -1
            val base = rules.kingOfHeartsValue
            if (doubler in 0..3) {
                if (doubler == holder) {
                    deltas[holder] += base * 2
                } else {
                    deltas[holder] += base * 2
                    deltas[doubler] += -base
                }
            } else {
                deltas[holder] += base
            }
        }

        fun applyDiamonds() {
            for (seat in 0..3) {
                deltas[seat] += input.diamondsBySeat[seat] * rules.diamondValue
            }
        }

        fun applyQueens() {
            val base = rules.queenValue
            for (seat in 0..3) {
                val normalCount = input.queensBySeat[seat]
                deltas[seat] += normalCount * base
                if (rules.allowDoubling) {
                    deltas[seat] += input.doubledQueensTakenBySeat.getOrElse(seat) { 0 } * base
                    deltas[seat] += input.doubledQueensCreditBySeat.getOrElse(seat) { 0 } * (-base)
                }
            }
        }

        fun applyCollections() {
            for (seat in 0..3) {
                deltas[seat] += input.collectionsBySeat[seat] * rules.collectionValue
            }
        }

        fun applyTrix() {
            val rewards = listOf(
                rules.trixFirstPoints,
                rules.trixSecondPoints,
                rules.trixThirdPoints,
                rules.trixFourthPoints
            )
            input.trixFinishOrderSeats.forEachIndexed { rankIndex, seat ->
                deltas[seat] += rewards[rankIndex]
            }
        }

        when (input.contract) {
            TrixContract.KING_OF_HEARTS -> applyKing()
            TrixContract.DIAMONDS -> applyDiamonds()
            TrixContract.QUEENS -> applyQueens()
            TrixContract.COLLECTIONS -> applyCollections()
            TrixContract.TRIX -> applyTrix()
            TrixContract.COMPLEX -> {
                applyKing()
                applyDiamonds()
                applyQueens()
                applyCollections()
            }
        }

        val teamADelta = deltas[0] + deltas[2]
        val teamBDelta = deltas[1] + deltas[3]

        return RoundCalculationResult(
            seatDeltas = deltas.toList(),
            teamADelta = teamADelta,
            teamBDelta = teamBDelta,
            isKaboot = false,
            isValid = true,
            issues = emptyList(),
            summaryLabel = input.contract.name
        )
    }

    fun availableContractsForMode(gameType: GameType): List<TrixContract> {
        return when (gameType) {
            GameType.TRIX_COMPLEX, GameType.TRIX_COMPLEX_PARTNERSHIP -> listOf(
                TrixContract.COMPLEX,
                TrixContract.TRIX
            )
            else -> listOf(
                TrixContract.KING_OF_HEARTS,
                TrixContract.DIAMONDS,
                TrixContract.QUEENS,
                TrixContract.COLLECTIONS,
                TrixContract.TRIX
            )
        }
    }

    /** لكل لاعب مملكة: في الكومبلكس جولتان، وفي العادي خمسة عقود. */
    fun roundsPerKingdom(gameType: GameType): Int = if (isComplexMode(gameType)) 2 else 5

    fun kingdomStatus(gameType: GameType, startingSeat: Int, startingKingdom: Int, roundsPlayed: Int): KingdomStatus {
        val rounds = roundsPerKingdom(gameType)
        val passed = (roundsPlayed / rounds).coerceIn(0, 3)
        return KingdomStatus(
            index = (startingKingdom + passed).mod(4),
            passed = passed,
            ownerSeat = (startingSeat + passed).mod(4),
            round = (roundsPlayed - passed * rounds + 1).coerceAtMost(rounds),
            rounds = rounds
        )
    }

    /** تتقدّم الممالك من المملكة التي اختارها اللاعبون وتدور بعد الرابعة. */
    fun kingdomAfter(gameType: GameType, startingKingdom: Int, roundsPlayed: Int): Int {
        return kingdomStatus(gameType, 0, startingKingdom, roundsPlayed).index
    }

    fun requiredRoundsForCompleteGame(gameType: GameType): Int {
        return roundsPerKingdom(gameType) * 4
    }

    fun evaluateWinner(
        gameType: GameType,
        seatTotals: List<Int>,
        teamATotal: Int,
        teamBTotal: Int,
        playerNames: List<String>
    ): GameWinStatus {
        val isPartnership = gameType == GameType.TRIX_PARTNERSHIP || gameType == GameType.TRIX_COMPLEX_PARTNERSHIP
        return if (isPartnership) {
            if (teamATotal >= teamBTotal) {
                GameWinStatus(true, teamLabel(playerNames, 0), listOf(0, 2))
            } else {
                GameWinStatus(true, teamLabel(playerNames, 1), listOf(1, 3))
            }
        } else {
            val maxScore = seatTotals.maxOrNull() ?: 0
            val winners = seatTotals.mapIndexedNotNull { idx, score -> if (score == maxScore) idx else null }
            GameWinStatus(true, winners.joinToString(" & ") { playerNames[it] }, winners)
        }
    }

    fun checkWinStatus(
        gameType: GameType,
        totalRoundsRecorded: Int,
        seatTotals: List<Int>,
        playerNames: List<String>,
        teamATotal: Int = seatTotals[0] + seatTotals[2],
        teamBTotal: Int = seatTotals[1] + seatTotals[3]
    ): GameWinStatus {
        val required = requiredRoundsForCompleteGame(gameType)
        if (totalRoundsRecorded < required) {
            return GameWinStatus(isFinished = false)
        }
        return evaluateWinner(gameType, seatTotals, teamATotal, teamBTotal, playerNames)
    }
}
