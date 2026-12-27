package com.lamma.app.domain.commentary

/** ما يحتاجه المعلّق من الجولة. الطرف = لاعب، أو فريق في الشراكة. */
data class RoundScene(
    val isTrix: Boolean,
    val targetScore: Int,
    val totalsBefore: List<Int>,
    val deltas: List<Int>,
    val earlierDeltas: List<List<Int>> = emptyList(),
    val isKaboot: Boolean = false,
    val isFinished: Boolean = false,
    val isTrixLayout: Boolean = false
) {
    val totalsAfter: List<Int> = totalsBefore.zip(deltas) { a, b -> a + b }
}

data class MatchMoment(val category: CommentaryCategory, val side: Int)

/** يقرأ الجولة ويختار أقوى لحظة فيها، ولا يكرر النغمة نفسها جولتين متتاليتين إلا إن كانت لحظة كبيرة. */
class MatchDirector {
    private var lastCategory: CommentaryCategory? = null

    fun read(scene: RoundScene): MatchMoment {
        val moments = moments(scene)
        val chosen = moments.firstOrNull { it.category in HEADLINES || it.category != lastCategory } ?: moments.first()
        lastCategory = chosen.category
        return chosen
    }

    /**
     * الطرف الذي يُوجَّه له الردّ بعد تعليق [moment]: في اللحظات الكبيرة دائماً، وفي غيرها جولة وجولة
     * حتى لا يطول الكلام. لا ردّ عند نهاية اللعبة لأن الفرحة للفائز.
     */
    fun rivalOf(scene: RoundScene, moment: MatchMoment): Int? {
        if (scene.isFinished) return null
        if (moment.category !in HEADLINES && scene.earlierDeltas.size % 2 == 0) return null
        val others = scene.deltas.indices.filter { it != moment.side }
        return if (moment.category in LOSING) others.maxBy { scene.totalsAfter[it] } else others.minBy { scene.deltas[it] }
    }

    private fun moments(scene: RoundScene): List<MatchMoment> = buildList {
        val totals = scene.totalsAfter
        val leader = totals.indexOfMax()
        val best = scene.deltas.indexOfMax()
        val worst = scene.deltas.indexOfMin()
        val played = scene.earlierDeltas.size
        fun say(condition: Boolean, category: CommentaryCategory, side: Int) {
            if (condition) add(MatchMoment(category, side))
        }

        say(scene.isFinished, CommentaryCategory.WINNER_ANNOUNCE, leader)
        say(scene.isKaboot, CommentaryCategory.KABOOT, best)
        say(played > 0 && scene.totalsBefore[leader] < scene.totalsBefore.max(), CommentaryCategory.COMEBACK_FLIP, leader)
        say(isNearWin(scene), CommentaryCategory.NEAR_WIN, leader)
        say(scene.isTrixLayout, CommentaryCategory.TRIX_FIRST, best)
        say(winsInARow(scene, best) >= STREAK, CommentaryCategory.STREAK, best)

        val loss = scene.deltas[worst]
        val heavyLoss = loss <= if (scene.isTrix) TRIX_HEAVY_LOSS else TARNEEB_HEAVY_LOSS
        val failedBid = !scene.isTrix && loss < 0
        // الطلب الفاشل الثقيل يُعلَّق عليه مرة كطلب ومرة كخسارة
        val lossFirst = heavyLoss && played % 2 == 0
        say(lossFirst, CommentaryCategory.BIG_LOSS, worst)
        say(failedBid, CommentaryCategory.BID_FAIL, worst)
        say(heavyLoss && !lossFirst, CommentaryCategory.BIG_LOSS, worst)
        say(!scene.isTrix && !(failedBid && scene.deltas.size == 2) && scene.deltas[best] >= bigBid(scene), CommentaryCategory.BIG_BID, best)
        say(played >= 2 && isClose(scene), CommentaryCategory.CLOSE_RACE, leader)

        add(MatchMoment(if (played % 3 == 1) CommentaryCategory.TRAILER_ROAST else CommentaryCategory.LEADER_PRAISE,
            if (played % 3 == 1) totals.indexOfMin() else leader))
        add(MatchMoment(CommentaryCategory.RANDOM_BANTER, leader))
    }

    private fun isNearWin(scene: RoundScene): Boolean =
        !scene.isTrix && scene.targetScore > 0 && scene.totalsAfter.max() * 5 >= scene.targetScore * 4

    /** الطلب الفردي يُحسب بقيمته، وطلب الفريق يبدأ من سبعة. */
    private fun bigBid(scene: RoundScene): Int = if (scene.deltas.size == 2) 9 else 6

    private fun isClose(scene: RoundScene): Boolean {
        val top = scene.totalsAfter.sortedDescending()
        return if (scene.isTrix) {
            top[0] - top[1] <= 50
        } else {
            top[0] - top[1] <= 3 && top[0] * 3 >= scene.targetScore
        }
    }

    private fun winsInARow(scene: RoundScene, side: Int): Int =
        (scene.earlierDeltas + listOf(scene.deltas)).asReversed().takeWhile { deltas ->
            deltas.withIndex().all { (other, delta) -> other == side || delta < deltas[side] }
        }.size

    private fun List<Int>.indexOfMax() = indexOf(max())
    private fun List<Int>.indexOfMin() = indexOf(min())

    private companion object {
        const val STREAK = 3
        const val TRIX_HEAVY_LOSS = -150
        const val TARNEEB_HEAVY_LOSS = -8
        val LOSING = setOf(CommentaryCategory.BIG_LOSS, CommentaryCategory.BID_FAIL, CommentaryCategory.TRAILER_ROAST)
        val HEADLINES = setOf(
            CommentaryCategory.WINNER_ANNOUNCE,
            CommentaryCategory.KABOOT,
            CommentaryCategory.COMEBACK_FLIP
        )
    }
}
