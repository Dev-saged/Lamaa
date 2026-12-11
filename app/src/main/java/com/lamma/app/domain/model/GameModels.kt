package com.lamma.app.domain.model

import kotlinx.serialization.Serializable

@Serializable
enum class GameType(val isTrix: Boolean, val isPartnershipDefault: Boolean) {
    TRIX_CLASSIC(true, false),
    TRIX_COMPLEX(true, false),
    TRIX_PARTNERSHIP(true, true),
    TRIX_COMPLEX_PARTNERSHIP(true, true),
    TARNEEB_CLASSIC(false, true),
    TARNEEB_SYRIAN_41(false, false),
    TARNEEB_EGYPTIAN(false, true),
    TARNEEB_400(false, true),
    TARNEEB_CUSTOM(false, true)
}

@Serializable
enum class TrixContract {
    KING_OF_HEARTS,
    DIAMONDS,
    QUEENS,
    COLLECTIONS,
    TRIX,
    COMPLEX
}

@Serializable
enum class Multiplier(val factor: Int) {
    NORMAL(1),
    DOUBLE(2),
    REDOUBLE(4)
}

@Serializable
data class GameRulesConfig(
    val targetScore: Int = 31,
    val isPartnership: Boolean = false,
    val allowDoubling: Boolean = true,
    val awardActualTricksOnSuccess: Boolean = true,
    val kabootDeclaredBonus: Int = 26,
    val kabootUndeclaredBonus: Int = 16,
    val minBid: Int = 7,
    val maxBid: Int = 13,
    val use400PointScale: Boolean = false,
    val requirePartnerNonNegativeToWin: Boolean = true,
    val kingOfHeartsValue: Int = -75,
    val diamondValue: Int = -10,
    val queenValue: Int = -25,
    val collectionValue: Int = -15,
    val trixFirstPoints: Int = 200,
    val trixSecondPoints: Int = 150,
    val trixThirdPoints: Int = 100,
    val trixFourthPoints: Int = 50
) {
    companion object {
        fun defaultFor(type: GameType): GameRulesConfig = when (type) {
            GameType.TRIX_CLASSIC -> GameRulesConfig(
                targetScore = 0,
                isPartnership = false,
                allowDoubling = true
            )
            GameType.TRIX_COMPLEX -> GameRulesConfig(
                targetScore = 0,
                isPartnership = false,
                allowDoubling = true
            )
            GameType.TRIX_PARTNERSHIP -> GameRulesConfig(
                targetScore = 0,
                isPartnership = true,
                allowDoubling = true
            )
            GameType.TRIX_COMPLEX_PARTNERSHIP -> GameRulesConfig(
                targetScore = 0,
                isPartnership = true,
                allowDoubling = true
            )
            GameType.TARNEEB_CLASSIC -> GameRulesConfig(
                targetScore = 31,
                isPartnership = true,
                awardActualTricksOnSuccess = true,
                kabootDeclaredBonus = 26,
                kabootUndeclaredBonus = 16,
                minBid = 7,
                maxBid = 13
            )
            GameType.TARNEEB_SYRIAN_41 -> GameRulesConfig(
                targetScore = 41,
                isPartnership = false,
                minBid = 2,
                maxBid = 13
            )
            GameType.TARNEEB_EGYPTIAN -> GameRulesConfig(
                targetScore = 31,
                isPartnership = true,
                allowDoubling = true,
                awardActualTricksOnSuccess = true,
                kabootDeclaredBonus = 26,
                kabootUndeclaredBonus = 16,
                minBid = 7,
                maxBid = 13
            )
            GameType.TARNEEB_400 -> GameRulesConfig(
                targetScore = 41,
                isPartnership = true,
                minBid = 2,
                maxBid = 13,
                use400PointScale = false,
                requirePartnerNonNegativeToWin = true
            )
            GameType.TARNEEB_CUSTOM -> GameRulesConfig(
                targetScore = 41,
                isPartnership = true,
                allowDoubling = true,
                awardActualTricksOnSuccess = true,
                kabootDeclaredBonus = 26,
                kabootUndeclaredBonus = 16,
                minBid = 7,
                maxBid = 13
            )
        }
    }
}

@Serializable
data class TrixRoundInput(
    val contract: TrixContract,
    val kingdomIndex: Int = 0, // 0..3
    val kingHolderSeat: Int = -1, // 0..3
    val kingDoublerSeat: Int = -1, // -1 if not doubled
    val diamondsBySeat: List<Int> = listOf(0, 0, 0, 0),
    val queensBySeat: List<Int> = listOf(0, 0, 0, 0),
    val doubledQueensTakenBySeat: List<Int> = listOf(0, 0, 0, 0),
    val doubledQueensCreditBySeat: List<Int> = listOf(0, 0, 0, 0),
    val collectionsBySeat: List<Int> = listOf(0, 0, 0, 0),
    val trixFinishOrderSeats: List<Int> = listOf(0, 1, 2, 3) // index 0 = 1st place seat
)

@Serializable
data class TarneebRoundInput(
    val biddingTeam: Int = 0, // 0 = Team A (seats 0 & 2), 1 = Team B (seats 1 & 3)
    val teamBid: Int = 7,
    val teamATricks: Int = 7,
    val teamBTricks: Int = 6,
    val multiplier: Multiplier = Multiplier.NORMAL,
    val kabootDeclared: Boolean = false,
    val individualBids: List<Int> = listOf(3, 3, 3, 2),
    val individualTricks: List<Int> = listOf(4, 3, 3, 3)
)

enum class ValidationErrorCode {
    NEGATIVE_COUNT,
    TRICKS_SUM_INVALID,
    DIAMONDS_SUM_INVALID,
    QUEENS_SUM_INVALID,
    COLLECTIONS_SUM_INVALID,
    KING_HOLDER_MISSING,
    TRIX_ORDER_INVALID,
    BID_OUT_OF_RANGE,
    BID_SUM_TOO_LOW,
    CONTRACT_ALREADY_USED,
    EXPECTED_SUM_MISMATCH
}

data class ValidationIssue(
    val code: ValidationErrorCode,
    val actualValue: Int = 0,
    val expectedMin: Int = 0,
    val expectedMax: Int = 0,
    val technicalDetail: String = ""
)

data class RoundCalculationResult(
    val seatDeltas: List<Int>, // Always size 4 (seats 0,1,2,3)
    val teamADelta: Int,
    val teamBDelta: Int,
    val isKaboot: Boolean = false,
    val isValid: Boolean = true,
    val issues: List<ValidationIssue> = emptyList(),
    val summaryLabel: String = ""
)

data class GameWinStatus(
    val isFinished: Boolean,
    val winnerLabel: String = "",
    val winningSeatIndices: List<Int> = emptyList()
)
