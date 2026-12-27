package com.lamma.app.domain.commentary

/** مولّد من voice/lines.json عبر scripts/name_bank.py، ولا يُعدَّل باليد. */
internal const val NAME_BANK = """
        ساجد:sajed|محمد:mohammad|احمد:ahmad|محمود:mahmoud|شادي:shadi|خالد:khaled
        عمر:omar|علي:ali|حسن:hasan|حسين:hussein|يوسف:yousef|ابراهيم:ibrahim
        عبدالله:abdullah|عبد:abed|طارق:tareq|رامي:rami|سامي:sami|فادي:fadi
        هاني:hani|كريم:kareem|زياد:ziad|مصطفي:mustafa|اسلام:islam|بلال:bilal
        انس:anas|يزن:yazan|حمزه:hamza|معاذ:moath|عبدالرحمن:abdulrahman|البرو:alpro
        وسيم:wasim|نديم:nadeem|تامر:tamer|ايمن:ayman|باسل:basel|مؤمن:momen
        معتز:moataz|صالح:saleh|سعيد:saeed|ناصر:nasser|جمال:jamal|كمال:kamal
        علاء:alaa|بهاء:bahaa|ضياء:diyaa|وليد:waleed|ماجد:majed|رائد:raed
        عادل:adel|نبيل:nabil|سالم:salem|مازن:mazen|فارس:fares|مراد:murad
        عصام:issam|حسام:hussam|بشار:bashar|نضال:nidal|جهاد:jihad|اسامه:osama
        قاسم:qasem|هيثم:haitham|اياد:iyad|عماد:imad|اشرف:ashraf|اكرم:akram
        منذر:munther|توفيق:tawfiq|رفيق:rafiq|صلاح:salah|ياسر:yasser|تيسير:tayseer
        سمير:samir|منير:munir|شريف:sharif|مهدي:mahdi|راشد:rashed|سيف:saif
        ليث:laith|غيث:ghaith|زيد:zaid|ادم:adam|نور:noor|سراج:siraj
        حازم:hazem|حاتم:hatem|يحيي:yahya|زكريا:zakaria|موسي:mousa|عيسي:issa
        داود:dawoud|سليمان:sulaiman|فهد:fahad|امجد:amjad|مروان:marwan|غسان:ghassan
        عدنان:adnan|فراس:firas|يزيد:ziyad2|عباده:obada|عمار:ammar|براء:baraa
        حمودي:hamoudi|عبود:abood|سوسو:soso|ميدو:mido|ابو العبد:abo_abed|ابو محمد:abo_mohammad
        ابو احمد:abo_ahmad|ابو علي:abo_ali|ابو خالد:abo_khaled|ابو عمر:abo_omar|ابو يوسف:abo_yousef|ابو حسن:abo_hasan
        ابو طارق:abo_tareq|ابو شادي:abo_shadi|ابو محمود:abo_mahmoud|ابو ساجد:abo_sajed|ابو العز:abo_ezz|ابو السعيد:abo_saeed
        كبير:ya_kbeer|البطل:al_batal|عبد الكريم:abdulkareem|عبد العزيز:abdulaziz|عبد القادر:abdulqader|عبد السلام:abdulsalam
        عبد الحميد:abdulhamid|عبد المجيد:abdulmajid|عبد الهادي:abdulhadi|عبد الناصر:abdulnasser|عبد الحليم:abdulhalim|عبد الرؤوف:abdulraouf
        رمزي:ramzi|رمضان:ramadan|شعبان:shaaban|رجب:rajab|صابر:saber|صبحي:subhi
        صهيب:suhaib|صقر:saqr|ضرغام:dergham|طلال:talal|طلعت:talaat|طه:taha
        عارف:aref|عاصم:asem|عاطف:atef|عامر:amer|عايد:ayed|عبيدة:obaida
        عثمان:othman|عدي:oday|عرفات:arafat|عزام:azzam|عزت:ezzat|عزيز:aziz
        عطا:ata|عوني:awni|فؤاد:fouad|فايز:fayez|فتحي:fathi|فرج:faraj
        فريد:fareed|فضل:fadel|فوزي:fawzi|فيصل:faisal|قصي:qusai|قيس:qais
        كايد:kayed|كنان:kenan|لؤي:loay|ماهر:maher|مالك:malek|مأمون:mamoun
        مجد:majd|مجدي:majdi|محسن:mohsen|مصعب:musab|مؤيد:moayad|معين:moeen
        مفيد:mufid|ممدوح:mamdouh|منصور:mansour|مهند:mohannad|ناجي:naji|نادر:nader
        ناهض:nahed|نائل:nael|نصر:nasr|نعيم:naeem|نمر:nimer|نوح:nouh
        هادي:hadi|هاشم:hashem|هشام:hisham|همام:hammam|هلال:hilal|وائل:wael
        وجدي:wajdi|وسام:wisam|وفيق:wafiq|يعقوب:yaqoub|يونس:younes|أيهم:ayham
        أيوب:ayoub|إيهاب:ihab|أدهم:adham|أديب:adeeb|أسعد:asaad|إسماعيل:ismail
        إلياس:elias|أمير:ameer|أمين:ameen|أنور:anwar|أوس:aws|أيسر:aysar
        باسم:bassem|بدر:badr|بسام:bassam|بكر:bakr|تميم:tamim|تحسين:tahseen
        ثائر:thaer|جابر:jaber|جاسر:jasser|جبر:jabr|جعفر:jaafar|جميل:jamil
        جواد:jawad|جورج:george|حامد:hamed|حبيب:habib|حذيفة:huthaifa|حربي:harbi
        حمد:hamad|حمدان:hamdan|حمدي:hamdi|حمادة:hamada|حنا:hanna|حيدر:haidar
        خضر:khader|خليل:khalil|خميس:khamis|درويش:darwish|راغب:ragheb|رأفت:raafat
        ربيع:rabee|رجائي:rajai|رشاد:rashad|رشيد:rasheed|رضا:reda|رضوان:radwan
        رياض:riyad|ريان:rayan|زاهر:zaher|زهير:zuhair|زين:zain|ساهر:saher
        سعد:saad|سعدي:saadi|سفيان:sufyan|سلطان:sultan|سلمان:salman|سليم:saleem
        سند:sanad|شاكر:shaker|شاهر:shaher|شوقي:shawqi|جلال:jalal|جمعة:jumaa
        حسني:husni|طاهر:taher|عبدو:abdo|كرم:karam|لقمان:luqman|مصباح:misbah
        مشعل:mishal|نزار:nizar|نواف:nawaf|نايف:nayef|وديع:wadee|يامن:yamen
        يمان:yaman|مؤنس:monis|معن:maan|مهيب:muheeb|ثابت:thabet|عيد:eid
        حكيم:hakeem|شهاب:shihab|رائف:raef|فلاح:falah|مجاهد:mujahed|نعمان:numan
        فاطمة:fatima|مريم:maryam|سارة:sara|آية:aya|أسماء:asmaa|سلمى:salma
        هدى:huda|ريم:reem|رنا:rana|دينا:dina|لينا:lina|ياسمين:yasmin
        هبة:heba|رغد:raghad|شهد:shahd|ملك:malak|جنى:jana|لمى:lama
        سمر:samar|منى:mona|أمل:amal|إيمان:eman|خلود:khulood|رشا:rasha
        سعاد:suad|نادين:nadine|تالا:tala|سما:sama|زيزو:zizo|حمودة:hammouda
        أبو صالح:abo_saleh|المعلم:al_muallem|الكبير:al_kbeer|الحاج:al_haj|أستاذ:ustaz|دكتور:doctor
        أبو سامي:abo_sami|أبو رامي:abo_rami|أبو فادي:abo_fadi|أبو هاني:abo_hani|أبو كريم:abo_kareem|أبو زياد:abo_ziad
        أبو مصطفى:abo_mustafa|أبو إسلام:abo_islam|أبو بلال:abo_bilal|أبو أنس:abo_anas|أبو يزن:abo_yazan|أبو حمزة:abo_hamza
        أبو معاذ:abo_moath|أبو وسيم:abo_wasim|أبو نديم:abo_nadeem|أبو تامر:abo_tamer|أبو أيمن:abo_ayman|أبو باسل:abo_basel
        أبو مؤمن:abo_momen|أبو سعيد:abo_saeed_b|أبو ناصر:abo_nasser|أبو جمال:abo_jamal|أبو كمال:abo_kamal|أبو علاء:abo_alaa
        أبو بهاء:abo_bahaa|أبو ضياء:abo_diyaa|أبو وليد:abo_waleed|أبو ماجد:abo_majed|أبو رائد:abo_raed|أبو عادل:abo_adel
        أبو نبيل:abo_nabil|أبو سالم:abo_salem|أبو مازن:abo_mazen|أبو فارس:abo_fares|أبو مراد:abo_murad|أبو عصام:abo_issam
        أبو حسام:abo_hussam|أبو بشار:abo_bashar|أبو نضال:abo_nidal|أبو جهاد:abo_jihad|أبو أسامة:abo_osama|أبو قاسم:abo_qasem
        أبو هيثم:abo_haitham|أبو إياد:abo_iyad|أبو عماد:abo_imad|أبو أشرف:abo_ashraf|أبو أكرم:abo_akram|أبو صلاح:abo_salah
        أبو ياسر:abo_yasser|أبو سمير:abo_samir|أبو منير:abo_munir|أبو شريف:abo_sharif|أبو سيف:abo_saif|أبو ليث:abo_laith
        أبو غيث:abo_ghaith|أبو زيد:abo_zaid|أبو آدم:abo_adam|أبو حازم:abo_hazem|أبو حاتم:abo_hatem|أبو يحيى:abo_yahya
        أبو موسى:abo_mousa|أبو عيسى:abo_issa|أبو داود:abo_dawoud|أبو سليمان:abo_sulaiman|أبو فهد:abo_fahad|أبو أمجد:abo_amjad
        أبو مروان:abo_marwan|أبو غسان:abo_ghassan|أبو عدنان:abo_adnan|أبو فراس:abo_firas|أبو عمار:abo_ammar|أبو براء:abo_baraa
        أبو حسين:abo_hussein|أبو إبراهيم:abo_ibrahim|أبو رياض:abo_riyad|أبو خليل:abo_khalil|أبو إسماعيل:abo_ismail|أبو أمير:abo_ameer
        أبو كرم:abo_karam|أبو جميل:abo_jamil|أبو وائل:abo_wael|أبو نادر:abo_nader|أبو وسام:abo_wisam|أبو فؤاد:abo_fouad
        أبو صقر:abo_saqr|أبو الأمير:abo_ameer_the|أبو عبد الله:abo_abdullah|أبو عبد الرحمن:abo_abdulrahman|أم محمد:om_mohammad|أم أحمد:om_ahmad
        أم خالد:om_khaled|أم علي:om_ali|أم محمود:om_mahmoud|أم يوسف:om_yousef|أم حسن:om_hasan|أم إبراهيم:om_ibrahim
"""
