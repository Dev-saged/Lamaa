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
    val targetNames: List<String> = emptyList()
) {
    val audioKey: String get() = id

    /** الطقطقة العامة موجّهة للطاولة كلها فلا يُنادى فيها لاعب. */
    val callsPlayer: Boolean
        get() = category != CommentaryCategory.RANDOM_BANTER && category != CommentaryCategory.IDLE_SLEEPY
}

object ArabicNameNormalizer {
    private val tashkeelRegex = Regex("[\u064B-\u065F\u0670]")
    private val spacesRegex = Regex("\\s+")

    fun normalize(raw: String): String {
        return raw.trim()
            .replace(tashkeelRegex, "")
            .replace('أ', 'ا')
            .replace('إ', 'ا')
            .replace('آ', 'ا')
            .replace('ة', 'ه')
            .replace('ى', 'ي')
            .replace(spacesRegex, " ")
            .lowercase()
    }

    val bundledNameKeys: Map<String, String> = mapOf(
        "ساجد" to "sajed",
        "محمد" to "mohammad",
        "احمد" to "ahmad",
        "محمود" to "mahmoud",
        "شادي" to "shadi",
        "خالد" to "khaled",
        "عمر" to "omar",
        "علي" to "ali",
        "حسن" to "hasan",
        "حسين" to "hussein",
        "يوسف" to "yousef",
        "ابراهيم" to "ibrahim",
        "عبدالله" to "abdullah",
        "عبد" to "abed",
        "طارق" to "tareq",
        "رامي" to "rami",
        "سامي" to "sami",
        "فادي" to "fadi",
        "هاني" to "hani",
        "كريم" to "kareem",
        "زياد" to "ziad",
        "مصطفي" to "mustafa",
        "اسلام" to "islam",
        "بلال" to "bilal",
        "انس" to "anas",
        "يزن" to "yazan",
        "حمزه" to "hamza",
        "معاذ" to "moath",
        "عبدالرحمن" to "abdulrahman",
        "البرو" to "alpro",
        "وسيم" to "wasim",
        "نديم" to "nadeem",
        "تامر" to "tamer",
        "ايمن" to "ayman",
        "باسل" to "basel",
        "مؤمن" to "momen",
        "معتز" to "moataz",
        "صالح" to "saleh",
        "سعيد" to "saeed",
        "ناصر" to "nasser",
        "جمال" to "jamal",
        "كمال" to "kamal",
        "علاء" to "alaa",
        "بهاء" to "bahaa",
        "ضياء" to "diyaa",
        "وليد" to "waleed",
        "ماجد" to "majed",
        "رائد" to "raed",
        "عادل" to "adel",
        "نبيل" to "nabil",
        "سالم" to "salem",
        "مازن" to "mazen",
        "فارس" to "fares",
        "مراد" to "murad",
        "عصام" to "issam",
        "حسام" to "hussam",
        "بشار" to "bashar",
        "نضال" to "nidal",
        "جهاد" to "jihad",
        "اسامه" to "osama",
        "قاسم" to "qasem",
        "هيثم" to "haitham",
        "اياد" to "iyad",
        "عماد" to "imad",
        "اشرف" to "ashraf",
        "اكرم" to "akram",
        "منذر" to "munther",
        "توفيق" to "tawfiq",
        "رفيق" to "rafiq",
        "صلاح" to "salah",
        "ياسر" to "yasser",
        "تيسير" to "tayseer",
        "سمير" to "samir",
        "منير" to "munir",
        "شريف" to "sharif",
        "مهدي" to "mahdi",
        "راشد" to "rashed",
        "سيف" to "saif",
        "ليث" to "laith",
        "غيث" to "ghaith",
        "زيد" to "zaid",
        "ادم" to "adam",
        "نور" to "noor",
        "سراج" to "siraj",
        "حازم" to "hazem",
        "حاتم" to "hatem",
        "يحيي" to "yahya",
        "زكريا" to "zakaria",
        "موسي" to "mousa",
        "عيسي" to "issa",
        "داود" to "dawoud",
        "سليمان" to "sulaiman",
        "فهد" to "fahad",
        "امجد" to "amjad",
        "مروان" to "marwan",
        "غسان" to "ghassan",
        "عدنان" to "adnan",
        "فراس" to "firas",
        "يزيد" to "ziyad2",
        "عباده" to "obada",
        "عمار" to "ammar",
        "براء" to "baraa",
        "حمودي" to "hamoudi",
        "عبود" to "abood",
        "سوسو" to "soso",
        "ميدو" to "mido",
        "ابو العبد" to "abo_abed",
        "ابو محمد" to "abo_mohammad",
        "ابو احمد" to "abo_ahmad",
        "ابو علي" to "abo_ali",
        "ابو خالد" to "abo_khaled",
        "ابو عمر" to "abo_omar",
        "ابو يوسف" to "abo_yousef",
        "ابو حسن" to "abo_hasan",
        "ابو طارق" to "abo_tareq",
        "ابو شادي" to "abo_shadi",
        "ابو محمود" to "abo_mahmoud",
        "ابو ساجد" to "abo_sajed",
        "ابو العز" to "abo_ezz",
        "ابو السعيد" to "abo_saeed",
        "كبير" to "ya_kbeer",
        "البطل" to "al_batal"
    )

    fun resolveBundledNameKey(playerName: String): String? {
        val norm = normalize(playerName)
        bundledNameKeys[norm]?.let { return it }
        // "عبد الله" و"عبد الرحمن" تُكتب مفصولة كثيراً
        if (norm.startsWith("عبد ")) {
            return bundledNameKeys["عبد" + norm.removePrefix("عبد ").substringBefore(" ")]
        }
        // Try first word if user typed full name (e.g., "ساجد المصري" -> "ساجد")
        val firstWord = norm.substringBefore(" ")
        return bundledNameKeys[firstWord]
    }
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
        CommentaryPhrase("tr_1", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.MILD, "ولا يهمّك، الجولات الجاية إلك!"),
        CommentaryPhrase("tr_2", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "شكلها الليلة مش ليلتك بالمرّة!"),
        CommentaryPhrase("tr_3", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "قوم اشربلك كاسة شاي وراجع حساباتك!"),
        CommentaryPhrase("tr_4", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "إنت شو بتعمل بحالك؟ صحصح معنا!"),
        CommentaryPhrase("tr_5", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "جاي تلعب شدّة ولا جاي تتبرّع بالنقاط؟"),
        CommentaryPhrase("tr_6", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "الظاهر إنك بتلعب مع الفريق التاني!"),
        CommentaryPhrase("tr_7", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "فوق معنا، ورقك مسحور ولا إنت مش مركّز؟"),
        CommentaryPhrase("bl_1", CommentaryCategory.BIG_LOSS, CommentaryIntensity.MILD, "الله يعينك على هالنتيجة، بتتعوّض!"),
        CommentaryPhrase("bl_2", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "أوف أوف أوف، هالجولة كسرت الظهر كسر!"),
        CommentaryPhrase("bl_3", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "شو اللي صار معك؟ نزل عليك السقف مرّة وحدة!"),
        CommentaryPhrase("bl_4", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "خسارة من العيار التقيل، بدها قهوة سادة!"),
        CommentaryPhrase("bl_5", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "لو سكتت وما دبّلت كان أسترلك!"),
        CommentaryPhrase("bl_6", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "يا ساتر، هاد زلزال عالطاولة مش سكور!"),
        CommentaryPhrase("cf_1", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.MILD, "يا سلام على هالقلبة، رجعت بقوّة!"),
        CommentaryPhrase("cf_2", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.BALANCED, "قلبت الطاولة عليهم كلهم، يا عيني عالريمونتادا!"),
        CommentaryPhrase("cf_3", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.HEAVY_ROAST, "شوف شوف، اللي كان يضحك قبل شوي بلّش يتعرّق!"),
        CommentaryPhrase("cf_4", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.BALANCED, "انقلبت الموازين لصالحك، الطاولة ولعت نار!"),
        CommentaryPhrase("nw_1", CommentaryCategory.NEAR_WIN, CommentaryIntensity.MILD, "ضايل تكّة وحدة وتخلص السهرة إلك!"),
        CommentaryPhrase("nw_2", CommentaryCategory.NEAR_WIN, CommentaryIntensity.BALANCED, "عالباب، خطوة وحدة وبتسكّر الطاولة!"),
        CommentaryPhrase("nw_3", CommentaryCategory.NEAR_WIN, CommentaryIntensity.HEAVY_ROAST, "جهّزوا الكاس يا شباب، شكله بده ينهيها بدري!"),
        CommentaryPhrase("nw_4", CommentaryCategory.NEAR_WIN, CommentaryIntensity.BALANCED, "دقّت ساعة الحسم، جولة وحدة وبتصير بطل اللمّة!"),
        CommentaryPhrase("kb_1", CommentaryCategory.KABOOT, CommentaryIntensity.MILD, "كبوت عالمي، ما خلّيتلهم ولا لطش!"),
        CommentaryPhrase("kb_2", CommentaryCategory.KABOOT, CommentaryIntensity.BALANCED, "كبوت ناري، مسحت فيهم الطاولة مسح!"),
        CommentaryPhrase("kb_3", CommentaryCategory.KABOOT, CommentaryIntensity.HEAVY_ROAST, "كبوت من الآخر، خلص لمّوا الورق وروحوا ناموا!"),
        CommentaryPhrase("kb_4", CommentaryCategory.KABOOT, CommentaryIntensity.HEAVY_ROAST, "الله محيّيك، هاد كبوت للتاريخ!"),
        CommentaryPhrase("wn_1", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.MILD, "ألف مبروك الفوز يا أبطال الطاولة!"),
        CommentaryPhrase("wn_2", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.BALANCED, "انتهت السهرة رسمي، والكبير بضلّه كبير!"),
        CommentaryPhrase("wn_3", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.HEAVY_ROAST, "فوز ساحق، والخسران عليه الشاي والكنافة!"),
        CommentaryPhrase("wn_4", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.BALANCED, "ارفع الكاس، الليلة ليلتك والكل بشهدلك!"),
        CommentaryPhrase("rb_1", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.MILD, "خلّوا اللعب حامي يا شباب، السهرة لسا بأوّلها!"),
        CommentaryPhrase("rb_2", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.BALANCED, "ركّز بورقك وسيبك من الكلام، الطاولة ما بترحم!"),
        CommentaryPhrase("rb_3", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.HEAVY_ROAST, "بلا حركات من تحت الطاولة، كل شي مسجّل ومحسوب!"),
        CommentaryPhrase("rb_4", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.HEAVY_ROAST, "يا شباب هدّوا اللعب شوي، الجيران سمعوا صراخكم!"),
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
        CommentaryPhrase("id_20", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "خلص يا عمي! إذا ما لعبتوا هسّا رح أحسبكم كلكم خسرانين!")
    )

    fun pickPhrase(
        category: CommentaryCategory,
        intensity: CommentaryIntensity,
        targetNames: List<String> = emptyList()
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

    fun pickIdlePhrase(intensity: CommentaryIntensity): CommentaryPhrase {
        return pickPhrase(CommentaryCategory.IDLE_SLEEPY, intensity, emptyList())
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
