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
    RANDOM_BANTER,
    IDLE_SLEEPY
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
    val audioKey: String,
    val voiceActor: String = "taim"
)

class PalestinianCommentaryEngine {

    private val recentIds = ArrayDeque<String>()
    private val maxHistory = 12

    val catalog: List<CommentaryPhrase> = listOf(
        CommentaryPhrase("lp_1", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "يا عيني عليك! مين قدّك الليلة!", "lp_1", "taim"),
        CommentaryPhrase("lp_2", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "يا كبير الطاولة، أبدعت والله أبدعت!", "lp_2", "laith"),
        CommentaryPhrase("lp_3", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "شو هاللعب المرتّب هاد! ما شاء الله عليك يا وحش!", "lp_3", "rami"),
        CommentaryPhrase("lp_4", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.BALANCED, "الليلة طاولتك ولعبتك، والباقي قاعدين يتفرجوا!", "lp_4", "taim"),
        CommentaryPhrase("lp_5", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.HEAVY_ROAST, "قاعد تدرّسهم أصول الشدّة درس بدرس، ارحمهم شوي!", "lp_5", "laith"),
        CommentaryPhrase("lp_6", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.HEAVY_ROAST, "ولّعها يا معلم! الصدارة إلك عن جدارة!", "lp_6", "rami"),
        CommentaryPhrase("tr_1", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.MILD, "ولا يهمّك يا غالي، الجولات الجاية إلك!", "tr_1", "taim"),
        CommentaryPhrase("tr_2", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "شكلها الليلة مش ليلتك بالمرّة، شدّ حيلك!", "tr_2", "rami"),
        CommentaryPhrase("tr_3", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "قوم اشربلك كاسة شاي بالنعنع وراجع حساباتك!", "tr_3", "laith"),
        CommentaryPhrase("tr_4", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "يا زلمة إنت شو بتعمل بحالك؟ صحصح معنا!", "tr_4", "taim"),
        CommentaryPhrase("tr_5", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "إنت جاي تلعب شدّة ولا جاي تتبرّع بالنقاط؟", "tr_5", "rami"),
        CommentaryPhrase("tr_6", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "الظاهر إنك بتلعب مع الفريق التاني وإحنا مش عارفين!", "tr_6", "laith"),
        CommentaryPhrase("tr_7", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "يا عمي ورقك مسحور ولا إنت مش مركز؟ فوق يا بطل!", "tr_7", "taim"),
        CommentaryPhrase("bl_1", CommentaryCategory.BIG_LOSS, CommentaryIntensity.MILD, "الله يعينك على هالنتيجة! بتتعوّض إن شاء الله!", "bl_1", "laith"),
        CommentaryPhrase("bl_2", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "أوف أوف أوف! هالجولة قصمت الظهر قصم!", "bl_2", "taim"),
        CommentaryPhrase("bl_3", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "شو اللي صار؟ نزل عليك السقف مرّة وحدة!", "bl_3", "rami"),
        CommentaryPhrase("bl_4", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "خسارة من العيار الثقيل! بدها فنجان قهوة سادة!", "bl_4", "laith"),
        CommentaryPhrase("bl_5", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "لو سكتت وما دبّلت كان أسترلك يا غالي!", "bl_5", "taim"),
        CommentaryPhrase("bl_6", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "يا ساتر يا رب! هاد مش سكور، هاد زلزال عالطاولة!", "bl_6", "rami"),
        CommentaryPhrase("cf_1", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.MILD, "يا سلام على الانقلاب! رجعت للمنافسة بقوّة!", "cf_1", "taim"),
        CommentaryPhrase("cf_2", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.BALANCED, "قلب الطاولة عليهم كلهم! يا عيني على الريمونتادا!", "cf_2", "laith"),
        CommentaryPhrase("cf_3", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.HEAVY_ROAST, "اللي كان يضحك قبل شوي، هسّا بلّش يتعرّق!", "cf_3", "rami"),
        CommentaryPhrase("cf_4", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.BALANCED, "انقلبت الموازين يا جماعة! الطاولة ولعت نار!", "cf_4", "taim"),
        CommentaryPhrase("nw_1", CommentaryCategory.NEAR_WIN, CommentaryIntensity.MILD, "ضايل تكّة وحدة وتخلص السهرة لصالحك!", "nw_1", "taim"),
        CommentaryPhrase("nw_2", CommentaryCategory.NEAR_WIN, CommentaryIntensity.BALANCED, "عالباب يا بطل! خطوة وحدة وبتسكّر الطاولة!", "nw_2", "laith"),
        CommentaryPhrase("nw_3", CommentaryCategory.NEAR_WIN, CommentaryIntensity.HEAVY_ROAST, "جهّزوا الكاس! شكله بدّه ينهيها بدري الليلة!", "nw_3", "rami"),
        CommentaryPhrase("nw_4", CommentaryCategory.NEAR_WIN, CommentaryIntensity.BALANCED, "دقّت ساعة الحسم! جولة وحدة وبتصير بطل اللمّة!", "nw_4", "taim"),
        CommentaryPhrase("kb_1", CommentaryCategory.KABOOT, CommentaryIntensity.MILD, "كبوت عالمي! ما خلّيتلهم ولا لطش!", "kb_1", "laith"),
        CommentaryPhrase("kb_2", CommentaryCategory.KABOOT, CommentaryIntensity.BALANCED, "كبووت ناري! مسحت فيهم الطاولة مسح!", "kb_2", "taim"),
        CommentaryPhrase("kb_3", CommentaryCategory.KABOOT, CommentaryIntensity.HEAVY_ROAST, "كبووت من الآخر! خلص لمّوا الورق وروحوا ناموا!", "kb_3", "rami"),
        CommentaryPhrase("kb_4", CommentaryCategory.KABOOT, CommentaryIntensity.HEAVY_ROAST, "الله حيّو! كبووت للتاريخ يا كبير الشدّة!", "kb_4", "laith"),
        CommentaryPhrase("wn_1", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.MILD, "ألف مبروك الفوز يا أبطال الطاولة!", "wn_1", "laith"),
        CommentaryPhrase("wn_2", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.BALANCED, "انتهت السهرة رسمياً، والكبير بضلّه كبير!", "wn_2", "taim"),
        CommentaryPhrase("wn_3", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.HEAVY_ROAST, "فوز ساحق ماحق! والخسران عليه الشاي والكنافة النابلسية!", "wn_3", "rami"),
        CommentaryPhrase("wn_4", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.BALANCED, "ارفع الكاس يا معلم! الليلة ليلتك والكل بشهدلك!", "wn_4", "laith"),
        CommentaryPhrase("rb_1", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.MILD, "خلّوا اللعب حامي، السهرة لسا بأوّلها!", "rb_1", "taim"),
        CommentaryPhrase("rb_2", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.BALANCED, "ركّز بورقك وسيبك من الكلام، الطاولة ما بترحم!", "rb_2", "laith"),
        CommentaryPhrase("rb_3", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.HEAVY_ROAST, "بلا حركات من تحت الطاولة، كل شي مسجّل ومحسوب!", "rb_3", "rami"),
        CommentaryPhrase("rb_4", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.BALANCED, "الورق بحكي لحاله! ورجونا مين قدّ التحدي!", "rb_4", "taim"),
        CommentaryPhrase("rb_5", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.HEAVY_ROAST, "يا شباب هدّوا اللعب شوي، الجيران سمعوا صراخكم!", "rb_5", "rami"),
        CommentaryPhrase("id_1", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "إيش ننام؟ مالكو نعسانين اليوم!", "id_1", "taim"),
        CommentaryPhrase("id_2", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "يا شباب الورق نشف بإيديكو، إرمي الورقة وخلّصنا!", "id_2", "rami"),
        CommentaryPhrase("id_3", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "ألوو؟ حدا صاحي عالطاولة ولا أروح أجيب مخدّات؟", "id_3", "laith"),
        CommentaryPhrase("id_4", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "شو قصتكم مطوّلين؟ بتخطّطوا لتحرير العالم ولا بتلعبوا شدّة؟", "id_4", "taim"),
        CommentaryPhrase("id_5", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "طوّلت المملكة يا جماعة! الشاي برد والقهوة صارت ميّة!", "id_5", "rami"),
        CommentaryPhrase("id_6", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "حرّكوا حالكم شوي! السهرة رح تخلص وإحنا بنفس الجولة!", "id_6", "laith"),
        CommentaryPhrase("id_7", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "يا عمي إرمي أي ورقة، ما رح يتغيّر شي بالنتيجة!", "id_7", "taim"),
        CommentaryPhrase("id_8", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "البطارية رح تخلص وإنتو لسا بتفكروا بالورقة!", "id_8", "rami"),
        CommentaryPhrase("id_9", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "يلا يا أبطال، السرعة سرعة! مش قاعدين نلعب شطرنج!", "id_9", "laith"),
        CommentaryPhrase("id_10", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "أوعى تكونوا نمتوا وإحنا بنستنى السكور!", "id_10", "taim"),
        CommentaryPhrase("id_11", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "شكله في واحد قاعد يعدّ الورق على أصابعه!", "id_11", "rami"),
        CommentaryPhrase("id_12", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "يا زلمة لو بدك تخترع صاروخ كان خلّصت أسرع من هيك!", "id_12", "laith"),
        CommentaryPhrase("id_13", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "الهدوء هاد مش طبيعي، أكيد في تدبيلة مرتّبة عالطريق!", "id_13", "taim"),
        CommentaryPhrase("id_14", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "قوموا اعملوا قهوة عشان تصحصحوا، هيك ما بمشي الحال!", "id_14", "rami"),
        CommentaryPhrase("id_15", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "صارلنا ساعة بهالجولة! شو بتلعبوا بالعرض البطيء؟", "id_15", "laith"),
        CommentaryPhrase("id_16", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "يلا سجّلوا النتيجة وخلّينا نولّع الجولة اللي بعدها!", "id_16", "taim"),
        CommentaryPhrase("id_17", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "يا ساتر! أبطأ طاولة شدّة شفتها بحياتي!", "id_17", "rami"),
        CommentaryPhrase("id_18", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "يا شباب شدّوا الهمّة، الليل طويل واللعب حلاوته بالحماس!", "id_18", "laith"),
        CommentaryPhrase("id_19", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "مين اللي ماسك الدور ونايم؟ صحّوه يا جماعة!", "id_19", "taim"),
        CommentaryPhrase("id_20", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "خلص يا عمي! إذا ما لعبتوا هسّا رح أحسبكم كلكم خسرانين!", "id_20", "rami")
    )

    fun pickPhrase(
        category: CommentaryCategory,
        intensity: CommentaryIntensity,
        targetLabel: String? = null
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

        val personalizedText = if (!targetLabel.isNullOrBlank()) {
            "$targetLabel: ${chosen.arabicText}"
        } else {
            chosen.arabicText
        }
        return chosen.copy(arabicText = personalizedText)
    }

    fun pickIdlePhrase(intensity: CommentaryIntensity): CommentaryPhrase {
        return pickPhrase(CommentaryCategory.IDLE_SLEEPY, intensity, null)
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
