#!/usr/bin/env python3
"""
Generates enthusiastic Levantine/Palestinian-accent offline MP3 voice files
for Lamma during GitHub Actions build using Microsoft Neural Arabic voices (edge-tts).
Primary voice: ar-JO-TaimNeural (Levantine/Jordanian-Palestinian enthusiastic male).
Fallbacks: ar-SY-LaithNeural, ar-LB-RamiNeural.
"""
import asyncio
import os
import sys

OUT_DIR = os.path.join("app", "src", "main", "assets", "palestinian_voices")
VOICES = ["ar-JO-TaimNeural", "ar-SY-LaithNeural", "ar-LB-RamiNeural"]

PHRASES = {
    "lp_1": "يا عيني عليك! مين قدّك الليلة!",
    "lp_2": "يا كبير الطاولة، أبدعت والله أبدعت!",
    "lp_3": "شو هاللعب المرتّب هاد! ما شاء الله عليك يا وحش!",
    "lp_4": "الليلة طاولتك ولعبتك، والباقي قاعدين يتفرجوا!",
    "lp_5": "قاعد تدرّسهم أصول الشدّة درس بدرس، يا زلمة ارحمهم شوي!",
    "lp_6": "ولّعها يا معلم! الصدارة إلك عن جدارة واقتدار!",
    "tr_1": "ولا يهمّك يا غالي، الجولات الجاية إلك إن شاء الله!",
    "tr_2": "شكلها الليلة مش ليلتك بالمرّة، شدّ حيلك!",
    "tr_3": "قوم اشربلك كاسة شاي بالنعنع وراجع حساباتك!",
    "tr_4": "يا زلمة إنت شو بتعمل بحالك؟ صحصح معنا!",
    "tr_5": "إنت جاي تلعب شدّة ولا جاي تتبرّع بالنقاط للشباب؟",
    "tr_6": "الظاهر إنك بتلعب مع الفريق التاني وإحنا مش عارفين!",
    "tr_7": "يا عمي ورقك مسحور ولا إنت اللي مش مركز؟ ركز يا بطل!",
    "bl_1": "الله يعينك على هالنتيجة! بتتعوّض إن شاء الله!",
    "bl_2": "أوف أوف أوف! هالجولة قصمت الظهر قصم!",
    "bl_3": "شو اللي صار؟ نزل عليك السقف مرّة وحدة!",
    "bl_4": "خسارة من العيار الثقيل! بدها فنجان قهوة سادة عشان تصحصح!",
    "bl_5": "لو سكتت وما طلبت كان أسترلك يا غالي! راحت عليك!",
    "bl_6": "يا ساتر يا رب! هاد مش سكور، هاد زلزال عالطاولة!",
    "cf_1": "يا سلام على الانقلاب! رجعت للمنافسة بقوّة!",
    "cf_2": "قلب الطاولة عليهم كلهم! يا عيني على الريمونتادا النارية!",
    "cf_3": "اللي كان يضحك قبل شوي، هسّا بلّش يتعرّق!",
    "cf_4": "انقلبت الموازين يا جماعة! الطاولة ولعت نار!",
    "nw_1": "ضايل تكّة وحدة وتخلص السهرة لصالحك!",
    "nw_2": "عالباب يا بطل! خطوة وحدة وبتسكّر الطاولة!",
    "nw_3": "جهّزوا الكاس! شكله بدّه ينهيها بدري الليلة!",
    "nw_4": "دقّت ساعة الحسم! جولة وحدة وبتصير بطل اللمّة!",
    "kb_1": "كبوت عالمي! ما خلّيتلهم ولا لطش!",
    "kb_2": "كبووت ناري! مسحت فيهم الطاولة مسح!",
    "kb_3": "كبووت من الآخر! خلص لمّوا الورق وروحوا ناموا!",
    "kb_4": "الله حيّو! كبووت للتاريخ يا كبير الشدّة!",
    "wn_1": "ألف مبروك الفوز يا بطل الطاولة!",
    "wn_2": "انتهت السهرة رسمياً، والكبير بضلّه كبير!",
    "wn_3": "فوز ساحق ماحق! والخسران عليه الشاي والكنافة النابلسية!",
    "wn_4": "ارفع الكاس يا معلم! الليلة ليلتك والكل بشهدلك!",
    "rb_1": "خلّوا اللعب حامي، السهرة لسا بأوّلها!",
    "rb_2": "ركّز بورقك وسيبك من الكلام، الطاولة ما بترحم!",
    "rb_3": "بلا حركات من تحت الطاولة، كل شي مسجّل ومحسوب بالملّي!",
    "rb_4": "الورق بحكي لحاله! ورجونا مين قدّ التحدي!",
    "rb_5": "يا شباب هدّوا اللعب شوي، الجيران سمعوا صراخكم!",
}

async def synth_one(edge_tts, key, text, voice):
    out_path = os.path.join(OUT_DIR, f"{key}.mp3")
    if os.path.exists(out_path) and os.path.getsize(out_path) > 1000:
        return True
    comm = edge_tts.Communicate(text=text, voice=voice, rate="+10%", pitch="+3Hz")
    await comm.save(out_path)
    return os.path.exists(out_path) and os.path.getsize(out_path) > 500

async def main():
    try:
        import edge_tts
    except ImportError:
        print("edge-tts not installed; skipping MP3 voice generation.")
        return 0

    os.makedirs(OUT_DIR, exist_ok=True)
    active_voice = VOICES[0]

    for v in VOICES:
        try:
            ok = await synth_one(edge_tts, "lp_1", PHRASES["lp_1"], v)
            if ok:
                active_voice = v
                print(f"Using enthusiastic Levantine neural voice: {active_voice}")
                break
        except Exception as e:
            print(f"Voice {v} unavailable: {e}")

    generated = 0
    for key, text in PHRASES.items():
        try:
            if await synth_one(edge_tts, key, text, active_voice):
                generated += 1
        except Exception as e:
            print(f"Warning: failed to generate {key}: {e}")

    print(f"Offline Palestinian voice pack ready: {generated}/{len(PHRASES)} MP3 clips.")
    return 0

if __name__ == "__main__":
    sys.exit(asyncio.run(main()))
