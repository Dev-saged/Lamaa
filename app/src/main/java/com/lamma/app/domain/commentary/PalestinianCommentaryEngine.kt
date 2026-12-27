package com.lamma.app.domain.commentary

import kotlinx.serialization.Serializable
import kotlin.random.Random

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
    IDLE_SLEEPY,
    GAME_START,
    STREAK,
    CLOSE_RACE,
    TRIX_FIRST,
    LAST_KINGDOM,
    BIG_BID,
    BID_FAIL,
    FIRST_KINGDOM,
    NEXT_KINGDOM,
    ROLL_CALL,
    TIME_WARNING,
    TIME_UP,
    RIVAL_JAB,
    WINNER_CHANT,
    SCORE_FIX,
    SCORE_ERROR
}

@Serializable
enum class CommentaryIntensity {
    MILD,
    BALANCED,
    HEAVY_ROAST,

    /** كلام حامٍ لمن فعّله من الإعدادات فقط. */
    NO_LIMITS
}

data class CommentaryPhrase(
    val id: String,
    val category: CommentaryCategory,
    val minIntensity: CommentaryIntensity,
    val arabicText: String,
    val targetNames: List<String> = emptyList()
) {
    val audioKey: String get() = id

    val callsPlayer: Boolean get() = category !in TABLE_TALK

    /** لحظة كبيرة: يُنادى الاسم قبل الجملة وبعدها. */
    val callsTwice: Boolean get() = category in HEADLINES

    private companion object {
        val HEADLINES = setOf(
            CommentaryCategory.WINNER_ANNOUNCE,
            CommentaryCategory.KABOOT,
            CommentaryCategory.COMEBACK_FLIP,
            CommentaryCategory.STREAK
        )

        /** كلام موجّه للطاولة كلها فلا يُنادى فيه لاعب. */
        val TABLE_TALK = setOf(
            CommentaryCategory.RANDOM_BANTER,
            CommentaryCategory.IDLE_SLEEPY,
            CommentaryCategory.GAME_START
        )
    }
}

object ArabicNameNormalizer {
    private val tashkeelRegex = Regex("[\u064B-\u065F\u0670\u0640]")
    private val spacesRegex = Regex("\\s+")
    private val compoundStarts = setOf("عبد", "ابو", "ام", "ابن")

    fun normalize(raw: String): String = raw.trim()
        .replace(tashkeelRegex, "")
        .replace('أ', 'ا')
        .replace('إ', 'ا')
        .replace('آ', 'ا')
        .replace('ة', 'ه')
        .replace('ى', 'ي')
        .replace('ؤ', 'و')
        .replace('ئ', 'ي')
        .replace("ء", "")
        .replace(spacesRegex, " ")
        .lowercase()

    private fun joined(text: String) = normalize(text).replace(" ", "")

    val bundledNameKeys: Map<String, String> = NAME_BANK.trim().split('|', '\n')
        .associate { entry -> joined(entry.substringBefore(':')) to entry.substringAfter(':').trim() }

    /** نداء عام حين لا يعرف المعلّق الاسم، فلا يمرّ دور لاعب بصمت. */
    val genericCallKeys = listOf("generic_1", "generic_2", "generic_3", "generic_4")

    private val latinKeys = bundledNameKeys.values.toSet()
    private val latinAliases = mapOf(
        "mohammed" to "mohammad", "mohamed" to "mohammad", "muhammad" to "mohammad", "mohamad" to "mohammad",
        "ahmed" to "ahmad", "youssef" to "yousef", "yusuf" to "yousef", "hassan" to "hasan", "sajid" to "sajed",
        "khalid" to "khaled", "mahmood" to "mahmoud", "osamah" to "osama", "karim" to "kareem", "tarek" to "tareq"
    )

    fun resolveBundledNameKey(playerName: String): String? {
        val words = normalize(playerName).split(" ").filter { it.isNotEmpty() }
        if (words.isEmpty()) return null
        lookup(words.joinToString(""))?.let { return it }
        // "عبد الله خالد" و"أبو سامي المصري": الكلمتان الأوليان اسم واحد
        if (words.size > 1 && words[0] in compoundStarts) return lookup(words[0] + words[1])
        return lookup(words[0])
    }

    private fun lookup(name: String): String? = bundledNameKeys[name]
        ?: bundledNameKeys["ال$name"]
        ?: name.removePrefix("ال").takeIf { it != name && it.length > 2 }?.let { bundledNameKeys[it] }
        ?: latinAliases[name]
        ?: name.takeIf { it in latinKeys }

    /** اسم ملف النداء الذي سجّله المستخدم لهذا اللاعب. */
    fun customClipKey(playerName: String): String =
        "name_" + joined(playerName).toByteArray().joinToString("") { "%02x".format(it) }.takeLast(120)
}

/** يا ساجد ويا محمد، <الجملة> */
fun CommentaryPhrase.addressedTo(names: List<String>): CommentaryPhrase {
    if (names.isEmpty()) return copy(targetNames = emptyList())
    val call = names.joinToString(" و") { "يا $it" }
    return copy(arabicText = "$call، $arabicText", targetNames = names)
}

class PalestinianCommentaryEngine {

    private val recentIds = ArrayDeque<String>()
    private val maxHistory = 12

    val catalog: List<CommentaryPhrase> = listOf(
        CommentaryPhrase("lp_1", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "والله إنك وحش!"),
        CommentaryPhrase("lp_2", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "بشوف فاتحة معك اليوم، اللهم صلّي عالنبي!"),
        CommentaryPhrase("lp_3", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "يا عيني عليك، مين قدّك الليلة!"),
        CommentaryPhrase("lp_4", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.BALANCED, "يا كبير الطاولة، أبدعت والله أبدعت!"),
        CommentaryPhrase("lp_5", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.BALANCED, "الليلة طاولتك ولعبتك، والباقي بيتفرجوا!"),
        CommentaryPhrase("lp_6", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.HEAVY_ROAST, "ارحمهم شوي، قاعد تدرّسهم أصول الشدّة!"),
        CommentaryPhrase("lp_7", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.HEAVY_ROAST, "ولّعها، الصدارة إلك عن جدارة!"),
        CommentaryPhrase("lp_8", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "الكرسي هاد إلك لحالك، ما حدا يقرّب عليه!"),
        CommentaryPhrase("lp_9", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "شو هالهدوء وشو هاللعب! معلّم!"),
        CommentaryPhrase("hot_lp_1", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.NO_LIMITS, "ولّعت الطاولة تحتهم، وإنت قاعد مبسوط!"),
        CommentaryPhrase("hot_lp_2", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.NO_LIMITS, "إنت بتلعب، وهم بيتعذّبوا قدامك!"),
        CommentaryPhrase("hot_lp_3", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.NO_LIMITS, "دعست عليهم دعسة، والأثر باين على وجوههم!"),
        CommentaryPhrase("lp_10", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "الله الله! هاد لعب معلّمين!"),
        CommentaryPhrase("lp_11", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "ماسك الطاولة بإيدك، والكل بيمشي على كيفك!"),
        CommentaryPhrase("lp_12", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.BALANCED, "اسمك لحاله بيخوّفهم، كمّل عليهم!"),
        CommentaryPhrase("lp_13", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "يا سلام عليك! ولا غلطة من أول السهرة!"),

        CommentaryPhrase("tr_1", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.MILD, "ولا يهمّك، الجولات الجاية إلك!"),
        CommentaryPhrase("tr_2", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "شكلها الليلة مش ليلتك بالمرّة!"),
        CommentaryPhrase("tr_3", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "قوم اشربلك كاسة شاي وراجع حساباتك!"),
        CommentaryPhrase("tr_4", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "إنت شو بتعمل بحالك؟ صحصح معنا!"),
        CommentaryPhrase("tr_5", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "جاي تلعب شدّة ولا جاي تتبرّع بالنقاط؟"),
        CommentaryPhrase("tr_6", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "الظاهر إنك بتلعب مع الفريق التاني!"),
        CommentaryPhrase("tr_7", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "فوق معنا، ورقك مسحور ولا إنت مش مركّز؟"),
        CommentaryPhrase("hot_tr_1", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.NO_LIMITS, "يا زلمة لعبك بيوجع العين، اقلب وجهك عن الطاولة!"),
        CommentaryPhrase("hot_tr_2", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.NO_LIMITS, "إنت مش خسران، إنت فضيحة ماشية على رجلين!"),
        CommentaryPhrase("hot_tr_3", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.NO_LIMITS, "لو الغباء بينحسب نقاط، كان كسبت من أول جولة!"),
        CommentaryPhrase("hot_tr_4", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.NO_LIMITS, "ضبّ ورقك وانضبّ معه، وخلّي الزلام تلعب!"),
        CommentaryPhrase("hot_tr_5", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.NO_LIMITS, "والله الكرسي اللي قاعد عليه بيلعب أحسن منك!"),
        CommentaryPhrase("hot_tr_6", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.NO_LIMITS, "شو هالمسخرة؟ حتى الورق مستحي يضل بإيدك!"),
        CommentaryPhrase("tr_8", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "الكل طلع فوق، وإنت لسا بتدوّر على الدرج!"),
        CommentaryPhrase("tr_9", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "شدّ حالك شوي، النتيجة صارت تحت الصفر!"),
        CommentaryPhrase("tr_10", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "بدنا نحطّلك كرسي احتياط، ريّح حالك!"),

        CommentaryPhrase("bl_1", CommentaryCategory.BIG_LOSS, CommentaryIntensity.MILD, "الله يعينك على هالنتيجة، بتتعوّض!"),
        CommentaryPhrase("bl_2", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "أوف أوف أوف، هالجولة كسرت الظهر كسر!"),
        CommentaryPhrase("bl_3", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "شو صار معك؟ نزل عليك السقف مرّة وحدة!"),
        CommentaryPhrase("bl_4", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "خسارة من العيار التقيل، بدها قهوة سادة!"),
        CommentaryPhrase("bl_5", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "لو سكتت وما دبّلت كان أسترلك!"),
        CommentaryPhrase("bl_6", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "يا ساتر، هاد زلزال عالطاولة مش سكور!"),
        CommentaryPhrase("bl_7", CommentaryCategory.BIG_LOSS, CommentaryIntensity.MILD, "يا ويلي على هالجولة، كنت ماشي منيح!"),
        CommentaryPhrase("bl_8", CommentaryCategory.BIG_LOSS, CommentaryIntensity.MILD, "امسح هالجولة من ذاكرتك وكمّل!"),
        CommentaryPhrase("hot_bl_1", CommentaryCategory.BIG_LOSS, CommentaryIntensity.NO_LIMITS, "أكلتها كاملة، ومسحت الصحن وراها!"),
        CommentaryPhrase("hot_bl_2", CommentaryCategory.BIG_LOSS, CommentaryIntensity.NO_LIMITS, "هاي مش خسارة، هاي بهدلة قدام العالم كله!"),
        CommentaryPhrase("hot_bl_3", CommentaryCategory.BIG_LOSS, CommentaryIntensity.NO_LIMITS, "نشّفوا ريقك وضحكوا عليك، وإنت لسا بتعدّ ورقك!"),
        CommentaryPhrase("bl_9", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "آخ على هالضربة! سمعنا صوتها من آخر الحارة!"),
        CommentaryPhrase("bl_10", CommentaryCategory.BIG_LOSS, CommentaryIntensity.MILD, "راحت النقاط ورا بعض، امسك حالك!"),

        CommentaryPhrase("cf_1", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.MILD, "يا سلام على هالقلبة، رجعت بقوّة!"),
        CommentaryPhrase("cf_2", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.BALANCED, "قلبت الطاولة عليهم كلهم، شو هالريمونتادا!"),
        CommentaryPhrase("cf_3", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.HEAVY_ROAST, "شوف شوف، اللي كان يضحك قبل شوي بلّش يتعرّق!"),
        CommentaryPhrase("cf_4", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.BALANCED, "انقلبت الموازين لصالحك، الطاولة ولعت نار!"),
        CommentaryPhrase("cf_5", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.MILD, "من الآخر للأول! مين كان يصدّق؟"),
        CommentaryPhrase("cf_6", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.MILD, "رجعت من بعيد وسرقت الصدارة!"),
        CommentaryPhrase("cf_7", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.BALANCED, "لا تقولوا خلصت قبل ما تخلص! شايفين شو صار؟"),
        CommentaryPhrase("hot_cf_1", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.NO_LIMITS, "كانوا يتمسخروا عليك، هسّا مين اللي بينضحك عليه؟"),
        CommentaryPhrase("hot_cf_2", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.NO_LIMITS, "رجعت وسكّرت ثمّهم واحد واحد!"),
        CommentaryPhrase("cf_8", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.MILD, "كان آخر واحد وصار أول واحد، شفتوا؟!"),

        CommentaryPhrase("nw_1", CommentaryCategory.NEAR_WIN, CommentaryIntensity.MILD, "ضايل تكّة وحدة وتخلص السهرة إلك!"),
        CommentaryPhrase("nw_2", CommentaryCategory.NEAR_WIN, CommentaryIntensity.BALANCED, "عالباب، خطوة وحدة وبتسكّر الطاولة!"),
        CommentaryPhrase("nw_3", CommentaryCategory.NEAR_WIN, CommentaryIntensity.HEAVY_ROAST, "جهّزوا الكاس يا شباب، شكله بده ينهيها بدري!"),
        CommentaryPhrase("nw_4", CommentaryCategory.NEAR_WIN, CommentaryIntensity.BALANCED, "دقّت ساعة الحسم، جولة وحدة وبتصير بطل اللمّة!"),
        CommentaryPhrase("hot_nw_1", CommentaryCategory.NEAR_WIN, CommentaryIntensity.NO_LIMITS, "جهّزوا المناديل، ريحة الخسارة طالعة من هون!"),
        CommentaryPhrase("nw_8", CommentaryCategory.NEAR_WIN, CommentaryIntensity.MILD, "خطوة وحدة بس وبتصير كبير الليلة!"),

        CommentaryPhrase("kb_1", CommentaryCategory.KABOOT, CommentaryIntensity.MILD, "كبوت عالمي، ما خلّيتلهم ولا لطش!"),
        CommentaryPhrase("kb_2", CommentaryCategory.KABOOT, CommentaryIntensity.BALANCED, "كبوت ناري، مسحت فيهم الطاولة مسح!"),
        CommentaryPhrase("kb_3", CommentaryCategory.KABOOT, CommentaryIntensity.HEAVY_ROAST, "كبوت من الآخر، خلص لمّوا الورق وروحوا ناموا!"),
        CommentaryPhrase("kb_4", CommentaryCategory.KABOOT, CommentaryIntensity.HEAVY_ROAST, "الله محيّيك، هاد كبوت للتاريخ!"),
        CommentaryPhrase("kb_5", CommentaryCategory.KABOOT, CommentaryIntensity.MILD, "كبوت يا شباب! قوموا صفّقوا، هاد اللعب!"),
        CommentaryPhrase("kb_6", CommentaryCategory.KABOOT, CommentaryIntensity.BALANCED, "ما تركت لهم ولا لمّة وحدة، كبوت على الأصول!"),
        CommentaryPhrase("kb_7", CommentaryCategory.KABOOT, CommentaryIntensity.MILD, "سجّل عندك يا تاريخ، هاي الليلة فيها كبوت!"),
        CommentaryPhrase("hot_kb_1", CommentaryCategory.KABOOT, CommentaryIntensity.NO_LIMITS, "كبوت على المكشوف! خلّيتهم يدوّروا على وجوههم!"),
        CommentaryPhrase("hot_kb_2", CommentaryCategory.KABOOT, CommentaryIntensity.NO_LIMITS, "شلّحتهم الورق ورقة ورقة، وطلعوا بإيدين فاضية!"),
        CommentaryPhrase("kb_8", CommentaryCategory.KABOOT, CommentaryIntensity.MILD, "كبوت يا عالم! هاد اللي بينحكى عنه سنين!"),

        CommentaryPhrase("wn_1", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.MILD, "ألف مبروك الفوز يا أبطال الطاولة!"),
        CommentaryPhrase("wn_2", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.BALANCED, "انتهت السهرة رسمي، والكبير بضلّه كبير!"),
        CommentaryPhrase("wn_3", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.HEAVY_ROAST, "فوز ساحق، والخسران عليه الشاي والكنافة!"),
        CommentaryPhrase("wn_4", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.BALANCED, "ارفع الكاس، الليلة ليلتك والكل بشهدلك!"),
        CommentaryPhrase("wn_5", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.MILD, "وعندنا بطل! صفّقوا يا جماعة صفّقوا!"),
        CommentaryPhrase("wn_6", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.MILD, "زفّوه يا شباب، هاد كبير السهرة!"),
        CommentaryPhrase("wn_7", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.MILD, "خلصت الحكاية، وانكتب اسمك على الطاولة!"),
        CommentaryPhrase("wn_8", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.MILD, "مبروك عليك الليلة، وبكرا في سهرة تانية!"),
        CommentaryPhrase("hot_wn_1", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.NO_LIMITS, "خلصت! الكبير كبير، والباقي يروّح ينام مقهور!"),
        CommentaryPhrase("hot_wn_2", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.NO_LIMITS, "مسحت فيهم الطاولة والكراسي، وخلّيتهم عبرة للحارة!"),

        CommentaryPhrase("rb_1", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.MILD, "خلّوا اللعب حامي يا شباب، السهرة لسا بأوّلها!"),
        CommentaryPhrase("rb_2", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.BALANCED, "ركّز بورقك وسيبك من الكلام، الطاولة ما بترحم!"),
        CommentaryPhrase("rb_3", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.HEAVY_ROAST, "بلا حركات من تحت الطاولة، كل شي مسجّل ومحسوب!"),
        CommentaryPhrase("rb_4", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.HEAVY_ROAST, "يا شباب هدّوا اللعب شوي، الجيران سمعوا صراخكم!"),
        CommentaryPhrase("hot_rb_1", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.NO_LIMITS, "شو هاللعب البارد؟ فش فيكم واحد دمه حامي؟"),
        CommentaryPhrase("hot_rb_2", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.NO_LIMITS, "اللي بيزعل بسرعة يروّح من هسّا، الليلة ما في مجاملات!"),
        CommentaryPhrase("hot_rb_3", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.NO_LIMITS, "شايفين وجهه؟ صار أحمر من القهر وبيقول عادي!"),

        CommentaryPhrase("id_1", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "إيش ننام؟ مالكو نعسانين اليوم!"),
        CommentaryPhrase("id_2", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "يا شباب الورق نشف بإيديكو، إرمي الورقة وخلّصنا!"),
        CommentaryPhrase("id_3", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "ألو؟ حدا صاحي عالطاولة ولا أروح أجيب مخدّات؟"),
        CommentaryPhrase("id_4", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "شو قصتكم مطوّلين؟ بتخطّطوا لتحرير العالم ولا بتلعبوا شدّة؟"),
        CommentaryPhrase("id_5", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "طوّلت المملكة يا جماعة! الشاي برد والقهوة صارت ميّة!"),
        CommentaryPhrase("id_6", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "حرّكوا حالكم شوي! السهرة رح تخلص وإحنا بنفس الجولة!"),
        CommentaryPhrase("id_7", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "يا عمي إرمي أي ورقة، ما رح يتغيّر شي بالنتيجة!"),
        CommentaryPhrase("id_8", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "البطارية رح تخلص وإنتو لسا بتفكروا بالورقة!"),
        CommentaryPhrase("id_9", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "يلا يا أبطال، السرعة سرعة! مش قاعدين نلعب شطرنج!"),
        CommentaryPhrase("id_10", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "أوعى تكونوا نمتوا وإحنا بنستنى السكور!"),
        CommentaryPhrase("id_11", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "شكله في واحد قاعد يعدّ الورق على أصابعه!"),
        CommentaryPhrase("id_12", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "يا زلمة لو بدك تخترع صاروخ كان خلّصت أسرع من هيك!"),
        CommentaryPhrase("id_13", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "الهدوء هاد مش طبيعي، أكيد في تدبيلة مرتّبة عالطريق!"),
        CommentaryPhrase("id_14", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "قوموا اعملوا قهوة عشان تصحصحوا، هيك ما بمشي الحال!"),
        CommentaryPhrase("id_15", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "صارلنا ساعة بهالجولة! شو بتلعبوا بالعرض البطيء؟"),
        CommentaryPhrase("id_16", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "يلا سجّلوا النتيجة وخلّينا نولّع الجولة اللي بعدها!"),
        CommentaryPhrase("id_17", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "يا ساتر! أبطأ طاولة شدّة شفتها بحياتي!"),
        CommentaryPhrase("id_18", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "يا شباب شدّوا الهمّة، الليل طويل واللعب حلاوته بالحماس!"),
        CommentaryPhrase("id_19", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "مين اللي ماسك الدور ونايم؟ صحّوه يا جماعة!"),
        CommentaryPhrase("id_20", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "خلص يا عمي! إذا ما لعبتوا هسّا رح أحسبكم كلكم خسرانين!"),
        CommentaryPhrase("hot_id_1", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.NO_LIMITS, "العب يا زلمة! حتى السلحفاة ملّت منك وروّحت!"),
        CommentaryPhrase("hot_id_2", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.NO_LIMITS, "ارمي الورقة وخلّصنا، إنت مش عم تختار عروس!"),

        CommentaryPhrase("gs_1", CommentaryCategory.GAME_START, CommentaryIntensity.MILD, "يلا يا شباب، ولّعنا السهرة! وزّع الورق وخلّينا نشوف!"),
        CommentaryPhrase("gs_2", CommentaryCategory.GAME_START, CommentaryIntensity.MILD, "أهلاً وسهلاً بالأبطال! الليلة الطاولة إلها كبير واحد!"),
        CommentaryPhrase("gs_3", CommentaryCategory.GAME_START, CommentaryIntensity.MILD, "شدّوا حيلكم يا جماعة، بلّشت المعركة!"),
        CommentaryPhrase("gs_4", CommentaryCategory.GAME_START, CommentaryIntensity.MILD, "الشاي على النار والورق عالطاولة، مين اللي مش جاهز؟"),
        CommentaryPhrase("gs_5", CommentaryCategory.GAME_START, CommentaryIntensity.BALANCED, "يا هلا بهاللمّة! اللي بده يخسر، يخسر وهو مبسوط!"),
        CommentaryPhrase("gs_6", CommentaryCategory.GAME_START, CommentaryIntensity.MILD, "يلا نبدا، والشاطر اللي بضحك بالآخر!"),
        CommentaryPhrase("hot_gs_1", CommentaryCategory.GAME_START, CommentaryIntensity.NO_LIMITS, "الليلة ما في رحمة، واللي قلبه ضعيف يقوم من هسّا!"),
        CommentaryPhrase("hot_gs_2", CommentaryCategory.GAME_START, CommentaryIntensity.NO_LIMITS, "ولّعوا السهرة! اليوم في ناس بدها تروّح مكسورة العين!"),

        CommentaryPhrase("st_1", CommentaryCategory.STREAK, CommentaryIntensity.MILD, "ما حدا قادر يوقّفك الليلة!"),
        CommentaryPhrase("st_2", CommentaryCategory.STREAK, CommentaryIntensity.MILD, "جولة ورا جولة، ولا كأنه في حدا قبالك!"),
        CommentaryPhrase("st_3", CommentaryCategory.STREAK, CommentaryIntensity.BALANCED, "ماشي زي القطار، ما بتوقف ولا محطة!"),
        CommentaryPhrase("st_4", CommentaryCategory.STREAK, CommentaryIntensity.HEAVY_ROAST, "خلص يا جماعة، سلّموه المفتاح وروّحوا!"),
        CommentaryPhrase("st_5", CommentaryCategory.STREAK, CommentaryIntensity.MILD, "إيدك اليوم مولّعة، حدا يطفيها!"),
        CommentaryPhrase("st_6", CommentaryCategory.STREAK, CommentaryIntensity.BALANCED, "هيك اللعب ولا بلاش! كمّل وما ترحم حدا!"),
        CommentaryPhrase("hot_st_1", CommentaryCategory.STREAK, CommentaryIntensity.NO_LIMITS, "ماسح فيهم الأرض من أول السهرة، مسحة وتلميع!"),
        CommentaryPhrase("hot_st_2", CommentaryCategory.STREAK, CommentaryIntensity.NO_LIMITS, "كل ما رفعوا راسهم، رجّعتهم على مقاعدهم!"),
        CommentaryPhrase("st_7", CommentaryCategory.STREAK, CommentaryIntensity.MILD, "ولّعت معك! حدا يوقّف هالزلمة!"),

        CommentaryPhrase("cr_1", CommentaryCategory.CLOSE_RACE, CommentaryIntensity.MILD, "ولا أحلى من هيك! النتيجة على الشعرة!"),
        CommentaryPhrase("cr_2", CommentaryCategory.CLOSE_RACE, CommentaryIntensity.MILD, "الفرق ورقة وحدة بس، احبسوا أنفاسكم!"),
        CommentaryPhrase("cr_3", CommentaryCategory.CLOSE_RACE, CommentaryIntensity.MILD, "كتف بكتف يا شباب، مين فيكم بصمد؟"),
        CommentaryPhrase("cr_4", CommentaryCategory.CLOSE_RACE, CommentaryIntensity.MILD, "هاي الجولة بتقلب كل شي، ركّزوا منيح!"),
        CommentaryPhrase("cr_5", CommentaryCategory.CLOSE_RACE, CommentaryIntensity.BALANCED, "قلبي مش متحمّل، مين راح يكسرها؟"),
        CommentaryPhrase("hot_cr_1", CommentaryCategory.CLOSE_RACE, CommentaryIntensity.NO_LIMITS, "في واحد منكم راح ينفضح هسّا، وكلنا عارفين مين هو!"),

        CommentaryPhrase("tx_1", CommentaryCategory.TRIX_FIRST, CommentaryIntensity.MILD, "أول واحد خلّص ورقه! هيك التركس ولا بلاش!"),
        CommentaryPhrase("tx_2", CommentaryCategory.TRIX_FIRST, CommentaryIntensity.MILD, "ميتين نقطة بضربة وحدة، صحتين وعافية!"),
        CommentaryPhrase("tx_3", CommentaryCategory.TRIX_FIRST, CommentaryIntensity.MILD, "فتحت ورقك متل الوردة، والكل قاعد بستنى!"),
        CommentaryPhrase("tx_4", CommentaryCategory.TRIX_FIRST, CommentaryIntensity.BALANCED, "سكّرتها قبل ما يفهموا شو صار!"),
        CommentaryPhrase("tx_5", CommentaryCategory.TRIX_FIRST, CommentaryIntensity.BALANCED, "طلعت الأول، والباقي لسا بيدوّر على ورقه!"),
        CommentaryPhrase("hot_tx_1", CommentaryCategory.TRIX_FIRST, CommentaryIntensity.NO_LIMITS, "خلّصت وقاعد تتفرّج عليهم، وهم غرقانين بورقهم!"),

        CommentaryPhrase("lk_1", CommentaryCategory.LAST_KINGDOM, CommentaryIntensity.MILD, "آخر مملكة يا شباب! هون ببيّن المعدن!"),
        CommentaryPhrase("lk_2", CommentaryCategory.LAST_KINGDOM, CommentaryIntensity.MILD, "وصلنا للآخر، اللي عنده إشي يطلّعه هسّا!"),
        CommentaryPhrase("lk_3", CommentaryCategory.LAST_KINGDOM, CommentaryIntensity.BALANCED, "هاي المملكة الأخيرة، يا بتكسب يا بتعمل القهوة!"),
        CommentaryPhrase("lk_4", CommentaryCategory.LAST_KINGDOM, CommentaryIntensity.MILD, "انتهى المزح! المملكة الأخيرة بلّشت!"),
        CommentaryPhrase("hot_lk_1", CommentaryCategory.LAST_KINGDOM, CommentaryIntensity.NO_LIMITS, "آخر مملكة، وآخر فرصة قبل ما تنفضحوا رسمي!"),

        CommentaryPhrase("bw_1", CommentaryCategory.BIG_BID, CommentaryIntensity.MILD, "قلتها وعملتها، والله إنك قدّها!"),
        CommentaryPhrase("bw_2", CommentaryCategory.BIG_BID, CommentaryIntensity.MILD, "قلت كلمتك ووفّيت فيها، الله يعطيك العافية!"),
        CommentaryPhrase("bw_3", CommentaryCategory.BIG_BID, CommentaryIntensity.MILD, "طلب تقيل وجبته وإنت مبتسم!"),
        CommentaryPhrase("bw_4", CommentaryCategory.BIG_BID, CommentaryIntensity.MILD, "يا سلام على الثقة، طلبت ولعبت وكسبت!"),
        CommentaryPhrase("hot_bw_1", CommentaryCategory.BIG_BID, CommentaryIntensity.NO_LIMITS, "طلبت الكبيرة وأخذتها، وهم بلعوا لسانهم!"),

        CommentaryPhrase("bf_1", CommentaryCategory.BID_FAIL, CommentaryIntensity.MILD, "طلبت كتير يا غالي، والورق ما ساعدك!"),
        CommentaryPhrase("bf_2", CommentaryCategory.BID_FAIL, CommentaryIntensity.HEAVY_ROAST, "كبّرت اللقمة، وعلقت بالزور!"),
        CommentaryPhrase("bf_3", CommentaryCategory.BID_FAIL, CommentaryIntensity.MILD, "الطلب شي، واللعب شي تاني!"),
        CommentaryPhrase("bf_4", CommentaryCategory.BID_FAIL, CommentaryIntensity.MILD, "راح الطلب وراحت النقاط، عوّضها بالجاي!"),
        CommentaryPhrase("bf_5", CommentaryCategory.BID_FAIL, CommentaryIntensity.BALANCED, "مين اللي قلّك تزاود؟ هيك بصير!"),
        CommentaryPhrase("hot_bf_1", CommentaryCategory.BID_FAIL, CommentaryIntensity.NO_LIMITS, "نافخ حالك على الفاضي، وفشّيت من أول لفّة!"),
        CommentaryPhrase("hot_bf_2", CommentaryCategory.BID_FAIL, CommentaryIntensity.NO_LIMITS, "لسانك أطول من لعبك، انضبّ وزاود على قدّك!"),

        CommentaryPhrase("fk_1", CommentaryCategory.FIRST_KINGDOM, CommentaryIntensity.MILD, "البداية من عندك، المملكة الأولى مملكتك!"),
        CommentaryPhrase("fk_2", CommentaryCategory.FIRST_KINGDOM, CommentaryIntensity.MILD, "إنت اللي بتفتح السهرة، والمملكة الأولى إلك!"),

        CommentaryPhrase("nk_1", CommentaryCategory.NEXT_KINGDOM, CommentaryIntensity.MILD, "خلصت المملكة! والمملكة التالية مملكتك!"),
        CommentaryPhrase("nk_2", CommentaryCategory.NEXT_KINGDOM, CommentaryIntensity.MILD, "المملكة التالية إلك، ورجينا شطارتك!"),
        CommentaryPhrase("nk_3", CommentaryCategory.NEXT_KINGDOM, CommentaryIntensity.MILD, "انقلب الدور، والمملكة التالية عندك!"),
        CommentaryPhrase("nk_4", CommentaryCategory.NEXT_KINGDOM, CommentaryIntensity.MILD, "سكّرنا المملكة، والمملكة التالية من عندك!"),
        CommentaryPhrase("nk_5", CommentaryCategory.NEXT_KINGDOM, CommentaryIntensity.BALANCED, "إجا دورك! المملكة التالية بإيدك، لا تفضحنا!"),
        CommentaryPhrase("hot_nk_1", CommentaryCategory.NEXT_KINGDOM, CommentaryIntensity.NO_LIMITS, "المملكة التالية إلك، يا بتكسبها يا بتنفضح قدام الكل!"),

        CommentaryPhrase("rc_1", CommentaryCategory.ROLL_CALL, CommentaryIntensity.MILD, "هدول أبطال الليلة، صفّقولهم يا جماعة!"),
        CommentaryPhrase("rc_2", CommentaryCategory.ROLL_CALL, CommentaryIntensity.MILD, "اكتملت الطاولة، والليلة إلها كبير واحد بس!"),
        CommentaryPhrase("rc_3", CommentaryCategory.ROLL_CALL, CommentaryIntensity.BALANCED, "جاهزين ولا لسا خايفين؟ يلا نولّعها!"),
        CommentaryPhrase("rc_4", CommentaryCategory.ROLL_CALL, CommentaryIntensity.MILD, "الكل حاضر، والورق ناطر، وزّع يا معلّم!"),

        CommentaryPhrase("tw_1", CommentaryCategory.TIME_WARNING, CommentaryIntensity.MILD, "باقي نص دقيقة! خلّصوا الجولة!"),
        CommentaryPhrase("tw_2", CommentaryCategory.TIME_WARNING, CommentaryIntensity.MILD, "الوقت عم يركض، نص دقيقة وبتخلص المهلة!"),
        CommentaryPhrase("tw_3", CommentaryCategory.TIME_WARNING, CommentaryIntensity.BALANCED, "نص دقيقة يا شباب! اللي بإيده ورقة يرميها!"),

        CommentaryPhrase("tu_1", CommentaryCategory.TIME_UP, CommentaryIntensity.MILD, "خلصت المهلة! وين الورقة؟"),
        CommentaryPhrase("tu_2", CommentaryCategory.TIME_UP, CommentaryIntensity.MILD, "الوقت خلص، والطاولة كلها بتستنى فيك!"),
        CommentaryPhrase("tu_3", CommentaryCategory.TIME_UP, CommentaryIntensity.BALANCED, "شو قاعد بتعمل؟ المهلة خلصت من زمان!"),
        CommentaryPhrase("tu_4", CommentaryCategory.TIME_UP, CommentaryIntensity.BALANCED, "حرّك إيدك شوي، الورقة مش رح تلعب لحالها!"),
        CommentaryPhrase("tu_5", CommentaryCategory.TIME_UP, CommentaryIntensity.BALANCED, "صحصح معنا! نسينا شو لون الورق وإحنا نستنى!"),
        CommentaryPhrase("tu_6", CommentaryCategory.TIME_UP, CommentaryIntensity.MILD, "يلا يا بطل، سجّل الجولة وخلّينا نكمّل!"),
        CommentaryPhrase("tu_7", CommentaryCategory.TIME_UP, CommentaryIntensity.HEAVY_ROAST, "بتفكّر بالورقة ولا بتكتب رسالة دكتوراه؟"),
        CommentaryPhrase("tu_8", CommentaryCategory.TIME_UP, CommentaryIntensity.HEAVY_ROAST, "القهوة بردت والسهرة خلصت، وإنت لسا بتفكّر!"),
        CommentaryPhrase("hot_tu_1", CommentaryCategory.TIME_UP, CommentaryIntensity.NO_LIMITS, "ارمي الورقة وخلّصنا، طقّت روحنا من الملل!"),
        CommentaryPhrase("hot_tu_2", CommentaryCategory.TIME_UP, CommentaryIntensity.NO_LIMITS, "كل هالتفكير وبالآخر بترمي أغبى ورقة!"),

        CommentaryPhrase("rj_1", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.MILD, "وين ردّك؟ الكل بيستنى فيك!"),
        CommentaryPhrase("rj_2", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.MILD, "دورك هسّا، ورجينا شو عندك!"),
        CommentaryPhrase("rj_3", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.BALANCED, "سامع هالحكي ولا لسا نايم؟"),
        CommentaryPhrase("rj_4", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.BALANCED, "بدك تسكت على هالشي؟ قوم ردّ عليه!"),
        CommentaryPhrase("rj_5", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.MILD, "لا تستسلم، الجولة الجاي جولتك!"),
        CommentaryPhrase("rj_6", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.BALANCED, "شو رأيك بهالضربة؟ وجعتك شوي؟"),
        CommentaryPhrase("rj_7", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.HEAVY_ROAST, "اكتب عندك، هيك بيلعبوا الكبار!"),
        CommentaryPhrase("rj_8", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.HEAVY_ROAST, "شايفك ساكت، القطة أكلت لسانك؟"),
        CommentaryPhrase("hot_rj_1", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.NO_LIMITS, "لمّ كرامتك عن الطاولة قبل ما ندعس عليها!"),
        CommentaryPhrase("hot_rj_2", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.NO_LIMITS, "روح غسّل وجهك، الخسارة باينة عليك!"),
        CommentaryPhrase("hot_rj_3", CommentaryCategory.RIVAL_JAB, CommentaryIntensity.NO_LIMITS, "بدك منديل ولا بتكمّل لعب وإنت بتبكي؟"),

        CommentaryPhrase("sf_1", CommentaryCategory.SCORE_FIX, CommentaryIntensity.MILD, "رجّعناها! ركّزوا بالحساب هالمرّة!"),
        CommentaryPhrase("sf_2", CommentaryCategory.SCORE_FIX, CommentaryIntensity.MILD, "مسحنا الجولة، ولا كأنه صار إشي!"),
        CommentaryPhrase("sf_3", CommentaryCategory.SCORE_FIX, CommentaryIntensity.BALANCED, "مين اللي غلط بالحساب؟ يلا نعيدها!"),

        CommentaryPhrase("se_1", CommentaryCategory.SCORE_ERROR, CommentaryIntensity.MILD, "الحسبة مش زابطة، راجعوا الأرقام!"),
        CommentaryPhrase("se_2", CommentaryCategory.SCORE_ERROR, CommentaryIntensity.MILD, "في إشي غلط بالأرقام، عدّوا من جديد!"),

        CommentaryPhrase("wc_1", CommentaryCategory.WINNER_CHANT, CommentaryIntensity.MILD, "ارفعوه على الأكتاف، هاد بطل الليلة!"),
        CommentaryPhrase("wc_2", CommentaryCategory.WINNER_CHANT, CommentaryIntensity.MILD, "سمّعوني صوتكم، مين الكبير؟"),
        CommentaryPhrase("wc_3", CommentaryCategory.WINNER_CHANT, CommentaryIntensity.BALANCED, "اللي عنده كلمة يحكيها هسّا، البطل واقف قدامكم!")
    )

    fun pickPhrase(
        category: CommentaryCategory,
        intensity: CommentaryIntensity,
        targetNames: List<String> = emptyList(),
        hasVoice: (CommentaryPhrase) -> Boolean = { true }
    ): CommentaryPhrase {
        val allowed = catalog.filter {
            it.category == category && it.minIntensity.ordinal <= intensity.ordinal
        }.let { lines -> lines.filter(hasVoice).ifEmpty { lines } }
            .let { lines ->
                // من فعّل الكلام الحامي يسمعه في أغلب المرات، مع بقاء التنويع
                val hot = lines.filter { it.minIntensity == CommentaryIntensity.NO_LIMITS && it.id !in recentIds.takeLast(3) }
                if (hot.isNotEmpty() && Random.nextInt(3) > 0) hot else lines
            }

        val nonRecent = allowed.filter { it.id !in recentIds }
        val pool = nonRecent.ifEmpty { allowed }
        val chosen = pool.random()

        recentIds.addLast(chosen.id)
        while (recentIds.size > maxHistory) {
            recentIds.removeFirst()
        }

        val names = if (chosen.callsPlayer) {
            targetNames.map { it.trim() }.filter { it.isNotEmpty() }
        } else {
            emptyList()
        }
        return chosen.addressedTo(names)
    }

    fun pickPhrase(
        category: CommentaryCategory,
        intensity: CommentaryIntensity,
        targetLabel: String?
    ): CommentaryPhrase {
        val list = if (targetLabel.isNullOrBlank()) {
            emptyList()
        } else {
            targetLabel.split("&", " و ").map { it.trim() }.filter { it.isNotEmpty() }
        }
        return pickPhrase(category, intensity, list)
    }

    fun pickIdlePhrase(
        intensity: CommentaryIntensity,
        hasVoice: (CommentaryPhrase) -> Boolean = { true }
    ): CommentaryPhrase {
        return pickPhrase(CommentaryCategory.IDLE_SLEEPY, intensity, emptyList(), hasVoice)
    }
}
