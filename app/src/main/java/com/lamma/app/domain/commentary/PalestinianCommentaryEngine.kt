package com.lamma.app.domain.commentary

import kotlinx.serialization.Serializable

@Serializable
enum class CommentaryCategory {
    LEADER_PRAISE,
    TRAILER_ROAST,
    BIG_LOSS,
    COMEBACK_FLIP,
    NEAR_WIN,
    KABOOT,
    WINNER_ANNOUNCE,
    RANDOM_BANTER
}

@Serializable
enum class CommentaryIntensity {
    MILD,
    BALANCED,
    HEAVY_ROAST
}

data class CommentaryPhrase(
    val id: String,
    val category: CommentaryCategory,
    val minIntensity: CommentaryIntensity,
    val arabicText: String,
    val audioKey: String
)

class PalestinianCommentaryEngine {

    private val recentIds = ArrayDeque<String>()
    private val maxHistory = 6

    val catalog: List<CommentaryPhrase> = listOf(
        // LEADER_PRAISE
        CommentaryPhrase("lp_1", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "يا عيني عليك، مين قدك!", "lp_1"),
        CommentaryPhrase("lp_2", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "يا كبير الطاولة، أبدعت!", "lp_2"),
        CommentaryPhrase("lp_3", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "شو هاللعب المرتب هاد، ما شاء الله عليك!", "lp_3"),
        CommentaryPhrase("lp_4", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.BALANCED, "الليلة طاولتك ولعبتك، والباقي بيتفرجوا!", "lp_4"),
        CommentaryPhrase("lp_5", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.HEAVY_ROAST, "قاعد تدرّسهم أصول الشدّة درس بدرس!", "lp_5"),

        // TRAILER_ROAST
        CommentaryPhrase("tr_1", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.MILD, "ولا يهمك، الجولات الجاية إلك إن شاء الله.", "tr_1"),
        CommentaryPhrase("tr_2", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "شكلها الليلة مش ليلتك بالمرة!", "tr_2"),
        CommentaryPhrase("tr_3", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "قوم اشربلك شاي وراجع حساباتك!", "tr_3"),
        CommentaryPhrase("tr_4", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "يا زلمة إنت شو بتعمل بحالك؟!", "tr_4"),
        CommentaryPhrase("tr_5", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "إنت جاي تلعب شدّة ولا جاي تتبرع بالنقاط؟", "tr_5"),
        CommentaryPhrase("tr_6", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "الظاهر إنك بتلعب مع الفريق التاني وإحنا مش عارفين!", "tr_6"),

        // BIG_LOSS
        CommentaryPhrase("bl_1", CommentaryCategory.BIG_LOSS, CommentaryIntensity.MILD, "الله يعينك على هالنتيجة!", "bl_1"),
        CommentaryPhrase("bl_2", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "أوف أوف، هالجولة قصمت الظهر!", "bl_2"),
        CommentaryPhrase("bl_3", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "شو اللي صار؟ نزل عليك السقف مرة وحدة!", "bl_3"),
        CommentaryPhrase("bl_4", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "خسارة من العيار الثقيل، بدها فنجان قهوة سادة عشان تصحصح!", "bl_4"),
        CommentaryPhrase("bl_5", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "لو سكتت وما طلبت كان أسترلك يا غالي!", "bl_5"),

        // COMEBACK_FLIP
        CommentaryPhrase("cf_1", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.MILD, "يا سلام على الانقلاب! رجعت للمنافسة بقوة!", "cf_1"),
        CommentaryPhrase("cf_2", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.BALANCED, "قلب الطاولة عليهم كلهم، يا عيني على الريمونتادا!", "cf_2"),
        CommentaryPhrase("cf_3", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.HEAVY_ROAST, "اللي كان يضحك قبل شوي، هسا بلش يتعرق!", "cf_3"),

        // NEAR_WIN
        CommentaryPhrase("nw_1", CommentaryCategory.NEAR_WIN, CommentaryIntensity.MILD, "ضايل تكة وحدة وتخلص السهرة لصالحك!", "nw_1"),
        CommentaryPhrase("nw_2", CommentaryCategory.NEAR_WIN, CommentaryIntensity.BALANCED, "عالباب يا بطل، خطوة وحدة وبتسكر الطاولة!", "nw_2"),
        CommentaryPhrase("nw_3", CommentaryCategory.NEAR_WIN, CommentaryIntensity.HEAVY_ROAST, "جهزوا الكاس، شكله بده ينهيها بدري الليلة!", "nw_3"),

        // KABOOT
        CommentaryPhrase("kb_1", CommentaryCategory.KABOOT, CommentaryIntensity.MILD, "كبوت عالمي! ما خلّيتلهم ولا لطش!", "kb_1"),
        CommentaryPhrase("kb_2", CommentaryCategory.KABOOT, CommentaryIntensity.BALANCED, "كبووت! مسحت فيهم الطاولة مسح!", "kb_2"),
        CommentaryPhrase("kb_3", CommentaryCategory.KABOOT, CommentaryIntensity.HEAVY_ROAST, "كبووت من الآخر! خلص لمّوا الورق وروحوا ناموا!", "kb_3"),

        // WINNER_ANNOUNCE
        CommentaryPhrase("wn_1", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.MILD, "ألف مبروك الفوز يا بطل الطاولة!", "wn_1"),
        CommentaryPhrase("wn_2", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.BALANCED, "انتهت السهرة رسمياً، والكبير بضله كبير!", "wn_2"),
        CommentaryPhrase("wn_3", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.HEAVY_ROAST, "فوز ساحق ماحق، والخسران عليه الشاي والكنافة!", "wn_3"),

        // RANDOM_BANTER
        CommentaryPhrase("rb_1", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.MILD, "خلّوا اللعب حامي، السهرة لسا بأولها!", "rb_1"),
        CommentaryPhrase("rb_2", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.BALANCED, "ركّز بورقك وسيبك من الكلام، الطاولة ما بترحم!", "rb_2"),
        CommentaryPhrase("rb_3", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.HEAVY_ROAST, "بلا حركات من تحت الطاولة، كل شي مسجل ومحسوب!", "rb_3")
    )

    fun pickPhrase(
        category: CommentaryCategory,
        intensity: CommentaryIntensity,
        playerName: String? = null
    ): CommentaryPhrase {
        val allowed = catalog.filter {
            it.category == category && it.minIntensity.ordinal <= intensity.ordinal
        }.ifEmpty { catalog.filter { it.category == category } }

        val nonRecent = allowed.filter { it.id !in recentIds }
        val pool = nonRecent.ifEmpty { allowed }
        val chosen = pool.random()

        recentIds.addLast(chosen.id)
        while (recentIds.size > maxHistory) {
            recentIds.removeFirst()
        }

        val personalizedText = if (!playerName.isNullOrBlank()) {
            "$playerName: ${chosen.arabicText}"
        } else {
            chosen.arabicText
        }
        return chosen.copy(arabicText = personalizedText)
    }

    fun selectContextCategory(
        isFinished: Boolean,
        isKaboot: Boolean,
        leadChanged: Boolean,
        biggestNegativeDelta: Int,
        isTrix: Boolean,
        isNearWin: Boolean,
        roundNumber: Int
    ): CommentaryCategory {
        val bigLossThreshold = if (isTrix) -150 else -8
        return when {
            isFinished -> CommentaryCategory.WINNER_ANNOUNCE
            isKaboot -> CommentaryCategory.KABOOT
            leadChanged && roundNumber > 1 -> CommentaryCategory.COMEBACK_FLIP
            isNearWin -> CommentaryCategory.NEAR_WIN
            biggestNegativeDelta <= bigLossThreshold -> CommentaryCategory.BIG_LOSS
            roundNumber % 4 == 0 -> CommentaryCategory.RANDOM_BANTER
            roundNumber % 2 == 0 -> CommentaryCategory.TRAILER_ROAST
            else -> CommentaryCategory.LEADER_PRAISE
        }
    }
}
