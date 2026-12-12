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
    val voiceActor: String = "taim",
    val hasNameSlot: Boolean = false,
    val hasPart2: Boolean = false,
    val targetNames: List<String> = emptyList()
)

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
        // Try first word if user typed full name (e.g., "ساجد المصري" -> "ساجد")
        val firstWord = norm.substringBefore(" ")
        return bundledNameKeys[firstWord]
    }
}

class PalestinianCommentaryEngine {

    private val recentIds = ArrayDeque<String>()
    private val maxHistory = 12

    val catalog: List<CommentaryPhrase> = listOf(
        CommentaryPhrase("lp_1", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "والله إنك وحش يا {name}!", "lp_1", "taim", hasNameSlot = true, hasPart2 = false),
        CommentaryPhrase("lp_2", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "بشوف فاتحة معك اليوم يا {name}، اللهم صلّي عالنبي!", "lp_2", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("lp_3", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.MILD, "يا عيني عليك يا {name}، مين قدّك الليلة!", "lp_3", "rami", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("lp_4", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.BALANCED, "يا كبير الطاولة يا {name}، أبدعت والله أبدعت!", "lp_4", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("lp_5", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.BALANCED, "الليلة طاولتك ولعبتك يا {name}، والباقي بيتفرجوا!", "lp_5", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("lp_6", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.HEAVY_ROAST, "ارحمهم شوي يا {name}، قاعد تدرّسهم أصول الشدّة!", "lp_6", "rami", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("lp_7", CommentaryCategory.LEADER_PRAISE, CommentaryIntensity.HEAVY_ROAST, "ولّعها يا {name}، الصدارة إلك عن جدارة!", "lp_7", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("tr_1", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.MILD, "ولا يهمّك يا {name}، الجولات الجاية إلك!", "tr_1", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("tr_2", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "شكلها الليلة مش ليلتك بالمرّة يا {name}!", "tr_2", "rami", hasNameSlot = true, hasPart2 = false),
        CommentaryPhrase("tr_3", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.BALANCED, "قوم اشربلك كاسة شاي وراجع حساباتك يا {name}!", "tr_3", "laith", hasNameSlot = true, hasPart2 = false),
        CommentaryPhrase("tr_4", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "يا {name}، إنت شو بتعمل بحالك؟ صحصح معنا!", "tr_4", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("tr_5", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "يا {name}، جاي تلعب شدّة ولا جاي تتبرّع بالنقاط؟", "tr_5", "rami", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("tr_6", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "الظاهر يا {name} إنك بتلعب مع الفريق التاني!", "tr_6", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("tr_7", CommentaryCategory.TRAILER_ROAST, CommentaryIntensity.HEAVY_ROAST, "فوق معنا يا {name}، ورقك مسحور ولا إنت مش مركز؟", "tr_7", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("bl_1", CommentaryCategory.BIG_LOSS, CommentaryIntensity.MILD, "الله يعينك على هالنتيجة يا {name}، بتتعوّض!", "bl_1", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("bl_2", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "أوف أوف أوف يا {name}، هالجولة قصمت الظهر قصم!", "bl_2", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("bl_3", CommentaryCategory.BIG_LOSS, CommentaryIntensity.BALANCED, "شو اللي صار معك يا {name}؟ نزل عليك السقف مرّة وحدة!", "bl_3", "rami", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("bl_4", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "خسارة من العيار الثقيل يا {name}، بدها قهوة سادة!", "bl_4", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("bl_5", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "لو سكتت وما دبّلت يا {name} كان أسترلك!", "bl_5", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("bl_6", CommentaryCategory.BIG_LOSS, CommentaryIntensity.HEAVY_ROAST, "يا ساتر يا {name}، هاد مش سكور هاد زلزال عالطاولة!", "bl_6", "rami", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("cf_1", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.MILD, "يا سلام على الانقلاب يا {name}، رجعت بقوّة!", "cf_1", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("cf_2", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.BALANCED, "قلب الطاولة عليهم كلهم يا {name}، يا عيني عالريمونتادا!", "cf_2", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("cf_3", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.HEAVY_ROAST, "شوف يا {name}، اللي كان يضحك قبل شوي بلّش يتعرّق!", "cf_3", "rami", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("cf_4", CommentaryCategory.COMEBACK_FLIP, CommentaryIntensity.BALANCED, "انقلبت الموازين لصالحك يا {name}، الطاولة ولعت نار!", "cf_4", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("nw_1", CommentaryCategory.NEAR_WIN, CommentaryIntensity.MILD, "ضايل تكّة وحدة وتخلص السهرة إلك يا {name}!", "nw_1", "taim", hasNameSlot = true, hasPart2 = false),
        CommentaryPhrase("nw_2", CommentaryCategory.NEAR_WIN, CommentaryIntensity.BALANCED, "عالباب يا {name}، خطوة وحدة وبتسكّر الطاولة!", "nw_2", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("nw_3", CommentaryCategory.NEAR_WIN, CommentaryIntensity.HEAVY_ROAST, "جهّزوا الكاس يا شباب، شكله {name} بده ينهيها بدري!", "nw_3", "rami", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("nw_4", CommentaryCategory.NEAR_WIN, CommentaryIntensity.BALANCED, "دقّت ساعة الحسم يا {name}، جولة وحدة وبتصير بطل اللمّة!", "nw_4", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("kb_1", CommentaryCategory.KABOOT, CommentaryIntensity.MILD, "كبوت عالمي يا {name}، ما خلّيتلهم ولا لطش!", "kb_1", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("kb_2", CommentaryCategory.KABOOT, CommentaryIntensity.BALANCED, "كبووت ناري يا {name}، مسحت فيهم الطاولة مسح!", "kb_2", "taim", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("kb_3", CommentaryCategory.KABOOT, CommentaryIntensity.HEAVY_ROAST, "كبووت من الآخر يا {name}، خلص لمّوا الورق وروحوا ناموا!", "kb_3", "rami", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("kb_4", CommentaryCategory.KABOOT, CommentaryIntensity.HEAVY_ROAST, "الله حيّو يا {name}، كبووت للتاريخ!", "kb_4", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("wn_1", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.MILD, "ألف مبروك الفوز يا {name}، أبطال الطاولة!", "wn_1", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("wn_2", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.BALANCED, "انتهت السهرة رسمياً، والكبير بضلّه كبير يا {name}!", "wn_2", "taim", hasNameSlot = true, hasPart2 = false),
        CommentaryPhrase("wn_3", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.HEAVY_ROAST, "فوز ساحق يا {name}، والخسران عليه الشاي والكنافة!", "wn_3", "rami", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("wn_4", CommentaryCategory.WINNER_ANNOUNCE, CommentaryIntensity.BALANCED, "ارفع الكاس يا {name}، الليلة ليلتك والكل بشهدلك!", "wn_4", "laith", hasNameSlot = true, hasPart2 = true),
        CommentaryPhrase("rb_1", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.MILD, "خلّوا اللعب حامي يا شباب، السهرة لسا بأوّلها!", "rb_1", "taim", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("rb_2", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.BALANCED, "ركّز بورقك وسيبك من الكلام، الطاولة ما بترحم!", "rb_2", "laith", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("rb_3", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.HEAVY_ROAST, "بلا حركات من تحت الطاولة، كل شي مسجّل ومحسوب!", "rb_3", "rami", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("rb_4", CommentaryCategory.RANDOM_BANTER, CommentaryIntensity.HEAVY_ROAST, "يا شباب هدّوا اللعب شوي، الجيران سمعوا صراخكم!", "rb_4", "rami", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_1", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "إيش ننام؟ مالكو نعسانين اليوم!", "id_1", "taim", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_2", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "يا شباب الورق نشف بإيديكو، إرمي الورقة وخلّصنا!", "id_2", "rami", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_3", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "ألوو؟ حدا صاحي عالطاولة ولا أروح أجيب مخدّات؟", "id_3", "laith", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_4", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "شو قصتكم مطوّلين؟ بتخطّطوا لتحرير العالم ولا بتلعبوا شدّة؟", "id_4", "taim", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_5", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "طوّلت المملكة يا جماعة! الشاي برد والقهوة صارت ميّة!", "id_5", "rami", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_6", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "حرّكوا حالكم شوي! السهرة رح تخلص وإحنا بنفس الجولة!", "id_6", "laith", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_7", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "يا عمي إرمي أي ورقة، ما رح يتغيّر شي بالنتيجة!", "id_7", "taim", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_8", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "البطارية رح تخلص وإنتو لسا بتفكروا بالورقة!", "id_8", "rami", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_9", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "يلا يا أبطال، السرعة سرعة! مش قاعدين نلعب شطرنج!", "id_9", "laith", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_10", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "أوعى تكونوا نمتوا وإحنا بنستنى السكور!", "id_10", "taim", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_11", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "شكله في واحد قاعد يعدّ الورق على أصابعه!", "id_11", "rami", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_12", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "يا زلمة لو بدك تخترع صاروخ كان خلّصت أسرع من هيك!", "id_12", "laith", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_13", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "الهدوء هاد مش طبيعي، أكيد في تدبيلة مرتّبة عالطريق!", "id_13", "taim", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_14", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "قوموا اعملوا قهوة عشان تصحصحوا، هيك ما بمشي الحال!", "id_14", "rami", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_15", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "صارلنا ساعة بهالجولة! شو بتلعبوا بالعرض البطيء؟", "id_15", "laith", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_16", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "يلا سجّلوا النتيجة وخلّينا نولّع الجولة اللي بعدها!", "id_16", "taim", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_17", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "يا ساتر! أبطأ طاولة شدّة شفتها بحياتي!", "id_17", "rami", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_18", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.MILD, "يا شباب شدّوا الهمّة، الليل طويل واللعب حلاوته بالحماس!", "id_18", "laith", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_19", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.BALANCED, "مين اللي ماسك الدور ونايم؟ صحّوه يا جماعة!", "id_19", "taim", hasNameSlot = false, hasPart2 = false),
        CommentaryPhrase("id_20", CommentaryCategory.IDLE_SLEEPY, CommentaryIntensity.HEAVY_ROAST, "خلص يا عمي! إذا ما لعبتوا هسّا رح أحسبكم كلكم خسرانين!", "id_20", "rami", hasNameSlot = false, hasPart2 = false)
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

        val cleanedNames = targetNames.map { it.trim() }.filter { it.isNotEmpty() }
        val joinedNames = cleanedNames.joinToString(" و ")
        val renderedText = if (chosen.hasNameSlot) {
            if (joinedNames.isNotBlank()) {
                chosen.arabicText.replace("{name}", joinedNames)
            } else {
                chosen.arabicText.replace("يا {name}", "يا بطل").replace("{name}", "البطل")
            }
        } else {
            chosen.arabicText
        }

        return chosen.copy(
            arabicText = renderedText,
            targetNames = cleanedNames
        )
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
