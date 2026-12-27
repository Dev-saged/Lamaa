# repo-map — Lamma (لَمَّة)

> أول ما تفتح: هذا الملف ثم `.claude/session-handoff.md`. ابحث عن الرموز بـ `Grep` في `docs/code-index.md` (يُولَّد تلقائياً) ولا تقرأ ملفاً فوق 300 سطر كاملاً.
> بلا قيد حجم وبلا كود؛ حدّثه بعد كل تغيير.

## Quick index (ميزة → ملف → ابحث بـ)
كل المسارات تحت `app/src/main/java/com/lamma/app/`.
- التنقل وفحص التحديث وبدء تنزيل الصوت → `ui/LammaApp.kt` → `LammaApp`
- الرئيسية → `ui/screens/HomeScreen.kt` → `ActiveSessionCard`, `GameModeCard`
- إعداد الجلسة → `ui/screens/SessionSetupScreen.kt` + `ui/components/SeatTable.kt` → `SeatTable`, `RulesCard`
- لوحة النتائج → `ui/screens/ScoreboardScreen.kt` → `ScoreTile`, `Ledger`, `triggerAudioAndCommentary`
- تسجيل الجولة → `ui/components/FastEntrySheets.kt` → `FastRoundEntrySheet`, `ScoreSlot`, `CompactStepper`
- الجلسات والإحصائيات → `ui/screens/SessionsScreen.kt`, `StatsScreen.kt`؛ الحساب → `data/repository/LammaRepository.kt` → `computeStatistics`
- الإعدادات → `ui/screens/SettingsScreen.kt`؛ المعلّق بصوتك → `VoiceStudioSheet.kt`
- الثيمات والألوان والخط → `ui/theme/Theme.kt` → `lammaPalette`
- قواعد اللعب → `domain/engine/TrixEngine.kt`, `TarneebEngine.kt`, `SmartScoreBalancer.kt`
- عبارات المعلّق → `domain/commentary/PalestinianCommentaryEngine.kt`؛ التشغيل → `audio/LammaAudioManager.kt`
- حزمة الصوت: التنزيل → `audio/VoicePackManager.kt`، التحقق والفك → `VoicePackInstaller.kt`، الإصدار والبصمة → `VoicePackSpec.kt`
- توليد الصوت → `voice/lines.json`, `scripts/voice_pack.py`, `.github/workflows/voice-pack.yml`
- اختيار لحظة الجولة → `domain/commentary/MatchDirector.kt` → `MatchDirector.read`؛ الختم على الشاشة → `ui/components/MomentStamp.kt`
- طرنيب الشراكة: الإعداد → `ui/components/TeamSetup.kt`؛ اللوحة → `TeamBoard.kt`؛ التسجيل والتعديل → `TeamBidEntry.kt`؛ أسماء الفرق → `domain/model/Teams.kt` (`teamLabel` للتخزين، `teamTitle` للعرض، `bidsAsTeam` لتحديد اللعبة)
- شريط الممالك → `ui/components/KingdomStrip.kt`؛ إعلان المملكة → `ScoreboardScreen.announceKingdom`؛ كلام +20 → `CommentaryIntensity.NO_LIMITS` و`UserSettings.spokenIntensity`
- المؤثرات والإيقاعات `res/raw/sfx_*.ogg` → `scripts/sound_kit.py` (توليد حسابي بلا عيّنات)
- أيقونة التطبيق → `res/drawable/ic_launcher_{background,foreground,monochrome}.xml`
- مهلة الجولة → `ui/components/RoundClock.kt`؛ حلقة التنبيه في `ScoreboardScreen`؛ القيمة `UserSettings.roundLimitMinutes`
- نداء الأسماء → `NameBank.kt` (مولّد من `scripts/name_bank.py`) و`ArabicNameNormalizer`؛ شاشة السماع والتسجيل → `NameVoiceSheet.kt`
- نسخة المتجر → `app/build.gradle.kts` (`-Pstore=play`) و`app/src/play/`؛ النصوص والخطوات `docs/play-store.md`، الصور `store/`
- حدود النظام → `ui/components/SystemBarsFrame.kt` (الإطار، `LocalFrameBars`، `sheetWindowInsets`)؛ ألوان الحزام `LammaExtendedColors.statusBand`؛ أيقونات النظام في `MainActivity`
- فحص الحدود: قسم system-bars في `tools/ui_audit.py` (قبل الإصلاح 15 هامشاً متفرقاً و8 أوراق، بعده 0)

## Decisions
- لا محتوى تحت أشرطة النظام: حزامان صلبان في الجذر، والأوراق السفلية كاملة الفتح بهوامش `sheetWindowInsets`.
- نسخة Google Play بمعرّف `com.devsaged.lamma` لأن `com.lamma.app` محجوز على المتجر. الصوت داخلها، وبلا إنترنت ولا تحديث ذاتي.
- الصوت يمر بمعالجة «المذيع» عند التجميع في `voice_pack.py assemble` مرة واحدة لكل مقطع. الحزم المبنية فوق v4 تعالج الجديد فقط، و`--raw-base` لما قبلها.
- لا نطق آلي في التطبيق: إن غاب المقطع يظهر النص فقط. السبب: صوت محرك الجهاز كان أصل الشكوى.
- الجملة كاملة في مقطع واحد، والاسم نداء مستقل قبلها («يا ساجد!»). السبب: لصق الاسم داخل الجملة هو ما جعل الصوت آلياً.
- `voice/lines.json` هو مصدر النصوص، واختبار `catalogMatchesVoiceLines` يفشل إن خالفه الكود.
- نبرة الصوت من Arabic Speech Corpus (CC BY 4.0). لم يُستخدم المقطع المرجعي المرفق مع نموذج لهجتنا لأنه تسجيل لشخص لا تُعرف موافقته. OmniVoice مستبعد لأن رخصته غير تجارية.
- الحزمة ملف في `voice/dist/` ينزّله التطبيق من main ببصمة ثابتة. حزمة جديدة = ملف برقم جديد + `VoicePackSpec`، والملفات القديمة تبقى.
- الأرقام لاتينية في كل الشاشات، وتمر من `number`/`signed` في `ScoreFormat.kt` لعزل الإشارة.
- طاولة المقاعد في الإعداد هي التفاعل المميز للتطبيق.
- كل مقطع صوت يُقرأ آلياً ويُقارن بنصه؛ حزمة v1 متوسطها 0.989 على 182 مقطعاً، وجديد v2 متوسطه قرابة 0.97 على 53 مقطعاً.
- حزمة جديدة = `since` في `voice/lines.json` + `PACK` في `voice-pack.yml` + `VoicePackSpec`. يُولَّد الجديد فقط ويُركَّب فوق الحزمة السابقة، والقديمة تعمل في الهاتف حتى تجهز الجديدة.
- الإيقاع تحت المعلّق بمستوى 0.26 والمؤثر ينخفض إلى 0.3 أثناء الكلام. النكتة بلا إيقاع لأن ضربتها في آخرها.
- المؤثرات مولّدة بالكود: لا حقوق لأحد ولا ذكر مصدر.
- `ui_audit` قبل ← بعد: شاشات بلا حركة 6 ← 3، ارتفاعات ثابتة 33 ← 13، حزمة الحركة غير مثبتة ← موجودة.

- الأيقونات عائلة واحدة: شبكة 24، خط 1.8 بأطراف دائرية، وتعبئة ثانية بشفافية 0.24. أي أيقونة جديدة بنفس المواصفات.
- `Modifier.felt` (`ui/components/Felt.kt`) للأهم فقط: الجلسة الجارية، المتصدر، الفائز، الطاولة، الشريط السفلي. `Emblem` لمربع الأيقونة.

## Solved bugs (never reintroduce)
- قاعدة ساجد لطرنيب الشراكة: من نجح يأخذ لمّاته والثاني صفر، ومن خسر يُخصم طلبه والثاني يأخذ لمّاته. الطلب 13 = كبوت. الشريك بلا اسم يُخزَّن فارغاً وتتجاهله الإحصائيات والأسماء.
- جولة الطرنيب تُفتح للتعديل من `payloadJson` فقط إن طابق حسابه النقاط المخزّنة، وإلا فالتعديل باليد.
- مراجع التصميم (وصف فقط، لم تُشاهَد الشاشات): Spades Scorer (الطلب ثم اللمّات خطوتان) و500 Scoreboard (إدخال الطلب واللمّات والتطبيق يحسب) وLittle Scorekeeper (شاشة مقسومة نصفين).
- المملكة ثابتة في الكمبلكس: `contractsPerKingdom` كانت 4. الصواب جولتان لكل لاعب و8 للعبة. الموقع كله من `TrixEngine.kingdomStatus` ويُحسب من عدد الجولات لا من القيمة المخزّنة، فتُصحَّح الجلسات الجارية وحدها.
- المعلّق يتكلم والتطبيق في الخلفية: مؤقت الطقطقة كان في `LaunchedEffect` بلا دورة حياة. الإصلاح: `repeatOnLifecycle(RESUMED)` وإيقاف الصوت عند `ON_STOP`.
- الملف الصوتي المستورد لا يعمل: كان يُحفظ باسم `clip_<وقت>` الذي لا تبحث عنه أي عبارة. الإصلاح: الاستيراد لعبارة محددة بمفتاحها.
- المملكة الابتدائية تضيع بعد أول جولة: كانت تُحسب من عدد الجولات فقط. الإصلاح: `TrixEngine.kingdomAfter` من مملكة أول جولة.
- إنهاء 400 يدوياً بمقياس 400 أو بشريك سالب بلا فائز: كان الهدف `MIN_VALUE` يُضرب في 10 ويفيض إلى صفر. الإصلاح: `TarneebEngine.evaluateLeader`.
- الإحصائيات: جلسة منتهية يدوياً = خسارة للجميع، والجلسة الجارية تُعد خسارة، وشريك التركس الثاني نتيجته صفر. الإصلاح في `computeStatistics` مع `StatisticsTest`.
- وميض المظهر واللغة عند الفتح: الرسم كان يبدأ بإعدادات افتراضية. الإصلاح: لا رسم قبل قراءة الإعدادات، و`autoStoreLocales`.
- «25-» بدل «-25» في النص العربي: لا تكتب رقماً موقّعاً بلا `signed`.
- نقرتان سريعتان على «تراجع» كانتا تضاعفان الجولة عند «إعادة»: زر واحد في كل مرة عبر `changingRounds`.
- لمس طلب 13 ثم تغييره كان يُبقي «كبوت مطلوبة» مفعّلة وتُخصم 26: الكبوت يتبع الطلب المختار.
- تعليق الخسارة الكبيرة كان ينادي الأخير في المجموع لا خاسر الجولة: الاسم من فرق الجولة.
- CI: بناء الفرع كان يسحب كود main، وأي push على فرع كان يعيد نشر إصدار. الإصلاح في `build.yml`.

## Open issues
- انظر `.claude/session-handoff.md`.
