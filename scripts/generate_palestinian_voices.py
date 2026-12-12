#!/usr/bin/env python3
"""
Lamma v4.0 Studio-Mastered Expressive Palestinian Voice Pack Generator.
Priority order (zero destructive pitch warping, warm broadcast EQ + loudness mastering):
  1) OpenAI Expressive TTS (gpt-4o-mini-tts) if OPENAI_API_KEY secret is set (full emotional Palestinian acting)
  2) ElevenLabs Multilingual v2 if ELEVENLABS_API_KEY secret is set (hyper-realistic human delivery)
  3) Microsoft Edge Neural HD (edge-tts) — 100% FREE default with 4 authentic Levantine/Arabic HD voices
     (ar-JO-TaimNeural, ar-SY-LaithNeural, ar-LB-RamiNeural, ar-EG-ShakirNeural)
  4) Piper local ONNX (ar_JO-kareem-medium) — clean fallback ONLY if cloud Edge-TTS is unreachable.
"""
import asyncio
import json
import os
import subprocess
import sys
import urllib.request

OUT_DIR = os.path.join("app", "src", "main", "assets", "palestinian_voices")
NAMES_DIR = os.path.join(OUT_DIR, "names")
MODEL_DIR = os.path.join(os.environ.get("RUNNER_TEMP", "/tmp"), "piper_ar_jo")

ONNX_URL = "https://huggingface.co/rhasspy/piper-voices/resolve/main/ar/ar_JO/kareem/medium/ar_JO-kareem-medium.onnx"
JSON_URL = "https://huggingface.co/rhasspy/piper-voices/resolve/main/ar/ar_JO/kareem/medium/ar_JO-kareem-medium.onnx.json"

# Studio broadcast vocal mastering (warm bass chest, crisp vocal presence, punchy compression, clean trim, NO chipmunk pitch warp!)
STUDIO_FILTER = (
    "highpass=f=85,"
    "equalizer=f=220:t=q:w=1.2:g=2.5,"
    "equalizer=f=3200:t=q:w=1.2:g=3.2,"
    "acompressor=threshold=-18dB:ratio=3.2:attack=5:release=60,"
    "silenceremove=start_periods=1:start_threshold=-42dB:stop_periods=-1:stop_duration=0.09:stop_threshold=-42dB,"
    "loudnorm=I=-14:TP=-1.2"
)
SAFE_STUDIO_FILTER = (
    "highpass=f=85,"
    "equalizer=f=3000:t=q:w=1.2:g=2.8,"
    "acompressor=threshold=-18dB:ratio=3:attack=5:release=60,"
    "loudnorm=I=-14:TP=-1.2"
)

EDGE_VOICES = {
    "taim":  ("ar-JO-TaimNeural",  "+11%", "+3Hz"),
    "laith": ("ar-SY-LaithNeural", "+8%",  "+0Hz"),
    "rami":  ("ar-LB-RamiNeural",  "+10%", "+2Hz"),
}
EDGE_NAME_VOICE = ("ar-JO-TaimNeural", "+9%", "+1Hz")

OPENAI_VOICES = {
    "taim": "ash",
    "laith": "onyx",
    "rami": "echo",
}

OPENAI_STYLE_BY_PREFIX = {
    "lp_": "Speak in an excited, joyful, energetic Palestinian Levantine accent, cheering loudly and warmly for a friend winning a card game!",
    "tr_": "Speak in a playful, cheeky, teasing Palestinian Levantine accent, laughing and roasting a friend losing at a card table!",
    "bl_": "Speak in a dramatic, shocked, comedic Palestinian Levantine accent reacting to a huge card game loss!",
    "cf_": "Speak like an ecstatic Palestinian sports commentator witnessing an unbelievable comeback at a card game!",
    "nw_": "Speak with thrilling suspense and high excitement in a Palestinian Levantine accent — almost winning!",
    "kb_": "Shout with explosive celebration and hype in a Palestinian Levantine accent for an epic Kaboot sweep!",
    "wn_": "Speak like a grand triumphant Palestinian host crowning the champion of the night!",
    "rb_": "Speak in a lively, charismatic Palestinian Levantine accent hyping up friends around a card table!",
    "id_": "Speak in a hilarious, impatient, teasing Palestinian Levantine accent waking up sleepy friends taking too long to play!",
    "name": "Speak clearly, warmly, and naturally in a Palestinian Levantine accent.",
}

PHRASES = {
    "lp_1": ("taim", "وَاللَّه إِنَّك وَحِش يَا", ""),
    "lp_2": ("laith", "بْشُوف فَاتْحِة مَعَك الْيُوم يَا", "اللَّهُمَّ صَلِّي عَالنَّبِي!"),
    "lp_3": ("rami", "يَا عَيْنِي عَلَيْك يَا", "مِين قَدَّك اللَّيْلِة!"),
    "lp_4": ("laith", "يَا كْبِير الطَّاوْلِة يَا", "أَبْدَعْت وَاللَّه أَبْدَعْت!"),
    "lp_5": ("taim", "اللَّيْلِة طَاوِلْتَك وْلِعْبْتَك يَا", "وِالْبَاقِي بْيِتْفَرَّجُو!"),
    "lp_6": ("rami", "إِرْحَمْهُم شْوَي يَا", "قَاعِد تْدَرِّسْهُم أُصُول الشَّدِّه!"),
    "lp_7": ("taim", "وَلِّعْهَا يَا", "الصَّدَارِة إِلَك عَنْ جَدَارِة!"),
    "tr_1": ("taim", "وَلَا يْهِمَّك يَا", "الْجَوْلَات الْجَايِة إِلَك!"),
    "tr_2": ("rami", "شِكِلْهَا اللَّيْلِة مِش لَيْلْتَك بِالْمَرَّة يَا", ""),
    "tr_3": ("laith", "قُوم إِشْرَبْلَك كَاسِت شَاي وْرَاجِع حْسَابَاتَك يَا", ""),
    "tr_4": ("taim", "يَا", "إِنْتَ شُو بِتْسَاوِي بْحَالَك؟ صَحْصِح مَعْنَا!"),
    "tr_5": ("rami", "يَا", "جَاي تِلْعَب شَدِّه وَلَّا جَاي تِتْبَرَّع بِالنِّقَاط؟"),
    "tr_6": ("laith", "الظَّاهِر يَا", "إِنَّك بِتِلْعَب مَع الْفَرِيق التَّانِي!"),
    "tr_7": ("taim", "فُوق مَعْنَا يَا", "وَرَقَك مَسْحُور وَلَّا إِنْتَ مِش مْرَكِّز؟"),
    "bl_1": ("laith", "اللَّه يْعِينَك عَلَى هَالنَّتِيجِة يَا", "بْتِتْعَوَّض!"),
    "bl_2": ("taim", "أُوف أُوف أُوف يَا", "هَالْجَوْلِة قَصْمَت الظَّهِر قَصِم!"),
    "bl_3": ("rami", "شُو اللِّي صَار مَعَك يَا", "نِزِل عَلَيْك السَّقِف مَرَّة وَحْدِة!"),
    "bl_4": ("laith", "خَسَارِة مِن الْعِيَار التَّقِيل يَا", "بِدْهَا قَهْوِة سَادِة!"),
    "bl_5": ("taim", "لَوْ سَكَتِّت وْمَا دَبَّلْت يَا", "كَان أَسْتَرْلَك!"),
    "bl_6": ("rami", "يَا سَاتِر يَا", "هَاد مِش سْكُور هَاد زِلْزَال عَالطَّاوْلِة!"),
    "cf_1": ("taim", "يَا سَلَام عَلَى الْإِنْقِلَاب يَا", "رْجِعْت بْقُوَّة!"),
    "cf_2": ("laith", "قَلَب الطَّاوْلِة عَلَيْهُم كُلْهُم يَا", "يَا عَيْنِي عَالرِّيمُونْتَادَا!"),
    "cf_3": ("rami", "شُوف يَا", "اللِّي كَان يِضْحَك قَبِل شْوَي بَلَّش يِتْعَرَّق!"),
    "cf_4": ("taim", "إِنْقَلَبَت الْمَوَازِين لَصَالْحَك يَا", "الطَّاوْلِة وَلَّعَت نَار!"),
    "nw_1": ("taim", "ضَايِل تَكِّه وَحْدِة وْتِخْلَص السَّهْرِة إِلَك يَا", ""),
    "nw_2": ("laith", "عَالْبَاب يَا", "خُطْوِة وَحْدِة وْبِتْسَكِّر الطَّاوْلِة!"),
    "nw_3": ("rami", "جَهِّزُو الْكَاس يَا شَبَاب، شِكْلُو", "بِدُّو يِنْهِيهَا بَدْرِي!"),
    "nw_4": ("taim", "دَقَّت سَاعِت الْحَسِم يَا", "جَوْلِة وَحْدِة وْبِتْصِير بَطَل اللَّمِّه!"),
    "kb_1": ("laith", "كَبُّوت عَالَمِي يَا", "مَا خَلَّيْتِلْهُم وَلَا لَطِش!"),
    "kb_2": ("taim", "كَبُّوت نَارِي يَا", "مَسَحْت فِيهُم الطَّاوْلِة مَسِح!"),
    "kb_3": ("rami", "كَبُّوت مِن الْآخِر يَا", "خَلَص لِمُّو الْوَرَق وْرُوحُو نَامُو!"),
    "kb_4": ("laith", "اللَّه حَيُّو يَا", "كَبُّوت لِلتَّارِيخ!"),
    "wn_1": ("laith", "أَلْف مَبْرُوك الْفَوْز يَا", "أَبْطَال الطَّاوْلِة!"),
    "wn_2": ("taim", "إِنْتَهَت السَّهْرِة رَسْمِيّاً، وِالْكْبِير بْضَلُّو كْبِير يَا", ""),
    "wn_3": ("rami", "فَوْز سَاحِق يَا", "وِالْخَسْرَان عَلَيْه الشَّاي وِالْكْنَافِة!"),
    "wn_4": ("laith", "إِرْفَع الْكَاس يَا", "اللَّيْلِة لَيْلْتَك وِالْكُل بِشْهَدْلَك!"),
    "rb_1": ("taim", "خَلُّو اللِّعِب حَامِي يَا شَبَاب، السَّهْرِة لِسَّا بْأَوَّلْهَا!", ""),
    "rb_2": ("laith", "رَكِّز بْوَرَقَك وْسِيبَك مِن الْكَلَام، الطَّاوْلِة مَا بْتِرْحَم!", ""),
    "rb_3": ("rami", "بَلَا حَرَكَات مِن تَحِت الطَّاوْلِة، كُل شِي مْسَجَّل وْمَحْسُوب!", ""),
    "rb_4": ("rami", "يَا شَبَاب هَدُّو اللِّعِب شْوَي، الْجِيرَان سِمْعُو صْرَاخْكُم!", ""),
    "id_1": ("taim", "إِيش نْنَام؟ مَالْكُو نَعْسَانِين الْيُوم!", ""),
    "id_2": ("rami", "يَا شَبَاب الْوَرَق نِشِف بْإِيدَيْكُو، إِرْمِي الْوَرَقَة وْخَلِّصْنَا!", ""),
    "id_3": ("laith", "أَلُو؟ حَدَا صَاحِي عَالطَّاوْلِة وَلَّا أَرُوح أَجِيب مْخَدَّات؟", ""),
    "id_4": ("taim", "شُو قِصِّتْكُم مْطَوِّلِين؟ بْتْخَطِّطُو لَتَحْرِير الْعَالَم وَلَّا بْتِلْعَبُو شَدِّه؟", ""),
    "id_5": ("rami", "طَوَّلَت الْمَمْلَكِة يَا جَمَاعِة! الشَّاي بَرَد وِالْقَهْوِة صَارَت مَيِّه!", ""),
    "id_6": ("laith", "حَرِّكُو حَالْكُم شْوَي! السَّهْرِة رَح تِخْلَص وِإِحْنَا بْنَفْس الْجَوْلِة!", ""),
    "id_7": ("taim", "يَا عَمِّي إِرْمِي أَي وَرَقَة، مَا رَح يِتْغَيَّر شِي بِالنَّتِيجِة!", ""),
    "id_8": ("rami", "الْبَطَّارِيِّه رَح تِخْلَص وِإِنْتُو لِسَّا بْتْفَكِّرُو بِالْوَرَقَة!", ""),
    "id_9": ("laith", "يَلَّا يَا أَبْطَال، السُّرْعَة سُرْعَة! مِش قَاعْدِين نِلْعَب شَطْرَنْج!", ""),
    "id_10": ("taim", "أُوعَى تْكُونُو نِمْتُو وِإِحْنَا بْنِسْتَنَّى السْكُور!", ""),
    "id_11": ("rami", "شِكْلُو فِي وَاحَد قَاعِد يْعِدّ الْوَرَق عَلَى أَصَابْعُو!", ""),
    "id_12": ("laith", "يَا زَلَمِة لَوْ بِدَّك تِخْتِرِع صَارُوخ كَان خَلَّصْت أَسْرَع مِن هَيْك!", ""),
    "id_13": ("taim", "الْهُدُوء هَاد مِش طَبِيعِي، أَكِيد فِي تَدْبِيلِة مْرَتَّبِة عَالطَّرِيق!", ""),
    "id_14": ("rami", "قُومُو إِعْمَلُو قَهْوِة عَشَان تْصَحْصِحُو، هَيْك مَا بِمْشِي الْحَال!", ""),
    "id_15": ("laith", "صَارِلْنَا سَاعِة بْهَالْجَوْلِة! شُو بْتِلْعَبُو بِالْعَرْض الْبَطِيء؟", ""),
    "id_16": ("taim", "يَلَّا سَجِّلُو النَّتِيجِة وْخَلِّينَا نْوَلِّع الْجَوْلِة اللِّي بَعْدْهَا!", ""),
    "id_17": ("rami", "يَا سَاتِر! أَبْطَأ طَاوْلِت شَدِّه شُفْتْهَا بْحَيَاتِي!", ""),
    "id_18": ("laith", "يَا شَبَاب شِدُّو الْهِمِّه، اللَّيْل طَوِيل وِاللِّعِب حَلَاوْتُو بِالْحَمَاس!", ""),
    "id_19": ("taim", "مِين اللِّي مَاسِك الدَّوْر وْنَايِم؟ صَحُّوه يَا جَمَاعِة!", ""),
    "id_20": ("rami", "خَلَص يَا عَمِّي! إِذَا مَا لْعِبْتُو هَسَّا رَح أَحْسِبْكُم كُلْكُم خَسْرَانِين!", ""),
}

COMMON_NAMES = {
    "sajed": "سَاجِد",
    "mohammad": "مْحَمَّد",
    "ahmad": "أَحْمَد",
    "mahmoud": "مَحْمُود",
    "shadi": "شَادِي",
    "khaled": "خَالِد",
    "omar": "عُمَر",
    "ali": "عَلِي",
    "hasan": "حَسَن",
    "hussein": "حْسَيْن",
    "yousef": "يُوسِف",
    "ibrahim": "إِبْرَاهِيم",
    "abdullah": "عَبْدُاللَّه",
    "abed": "عَبِد",
    "tareq": "طَارِق",
    "rami": "رَامِي",
    "sami": "سَامِي",
    "fadi": "فَادِي",
    "hani": "هَانِي",
    "kareem": "كَرِيم",
    "ziad": "زِيَاد",
    "mustafa": "مُصْطَفَى",
    "islam": "إِسْلَام",
    "bilal": "بِلَال",
    "anas": "أَنَس",
    "yazan": "يَزَن",
    "hamza": "حَمْزِة",
    "moath": "مُعَاذ",
    "abdulrahman": "عَبْدُالرَّحْمٰن",
    "alpro": "الْبْرُو",
    "wasim": "وَسِيم",
    "nadeem": "نَدِيم",
    "tamer": "تَامِر",
    "ayman": "أَيْمَن",
    "basel": "بَاسِل",
    "momen": "مُؤْمِن",
    "moataz": "مُعْتَز",
    "saleh": "صَالِح",
    "saeed": "سَعِيد",
    "nasser": "نَاصِر",
    "jamal": "جَمَال",
    "kamal": "كَمَال",
    "alaa": "عَلَاء",
    "bahaa": "بَهَاء",
    "diyaa": "ضِيَاء",
    "waleed": "وَلِيد",
    "majed": "مَاجِد",
    "raed": "رَائِد",
    "adel": "عَادِل",
    "nabil": "نَبِيل",
    "salem": "سَالِم",
    "mazen": "مَازِن",
    "fares": "فَارِس",
    "murad": "مُرَاد",
    "issam": "عِصَام",
    "hussam": "حُسَام",
    "bashar": "بَشَّار",
    "nidal": "نِضَال",
    "jihad": "جِهَاد",
    "osama": "أُسَامِة",
    "qasem": "قَاسِم",
    "haitham": "هَيْثَم",
    "iyad": "إِيَاد",
    "imad": "عِمَاد",
    "ashraf": "أَشْرَف",
    "akram": "أَكْرَم",
    "munther": "مُنْذِر",
    "tawfiq": "تَوْفِيق",
    "rafiq": "رَفِيق",
    "salah": "صَلَاح",
    "yasser": "يَاسِر",
    "tayseer": "تَيْسِير",
    "samir": "سَمِير",
    "munir": "مُنِير",
    "sharif": "شَرِيف",
    "mahdi": "مَهْدِي",
    "rashed": "رَاشِد",
    "saif": "سَيْف",
    "laith": "لَيْث",
    "ghaith": "غَيْث",
    "zaid": "زَيْد",
    "adam": "آدَم",
    "noor": "نُور",
    "siraj": "سِرَاج",
    "hazem": "حَازِم",
    "hatem": "حَاتِم",
    "yahya": "يَحْيَى",
    "zakaria": "زَكَرِيَّا",
    "mousa": "مُوسَى",
    "issa": "عِيسَى",
    "dawoud": "دَاوُد",
    "sulaiman": "سُلَيْمَان",
    "fahad": "فَهْد",
    "amjad": "أَمْجَد",
    "marwan": "مَرْوَان",
    "ghassan": "غَسَّان",
    "adnan": "عَدْنَان",
    "firas": "فِرَاس",
    "ziyad2": "يَزِيد",
    "obada": "عُبَادِة",
    "ammar": "عَمَّار",
    "baraa": "بَرَاء",
    "hamoudi": "حَمُّودِي",
    "abood": "عَبُّود",
    "soso": "سُوسُو",
    "mido": "مِيدُو",
    "abo_abed": "أَبُو الْعَبِد",
    "abo_mohammad": "أَبُو مْحَمَّد",
    "abo_ahmad": "أَبُو أَحْمَد",
    "abo_ali": "أَبُو عَلِي",
    "abo_khaled": "أَبُو خَالِد",
    "abo_omar": "أَبُو عُمَر",
    "abo_yousef": "أَبُو يُوسِف",
    "abo_hasan": "أَبُو حَسَن",
    "abo_tareq": "أَبُو طَارِق",
    "abo_shadi": "أَبُو شَادِي",
    "abo_mahmoud": "أَبُو مَحْمُود",
    "abo_sajed": "أَبُو سَاجِد",
    "abo_ezz": "أَبُو الْعِز",
    "abo_saeed": "أَبُو السَّعِيد",
    "ya_kbeer": "كْبِير",
    "al_batal": "الْبَطَل",
}

def master_audio(raw_path, out_mp3):
    ff = subprocess.run(
        ["ffmpeg", "-y", "-loglevel", "error", "-i", raw_path, "-af", STUDIO_FILTER,
         "-codec:a", "libmp3lame", "-b:a", "64k", "-ar", "24000", "-ac", "1", out_mp3],
        capture_output=True, timeout=30
    )
    if ff.returncode != 0 or not os.path.exists(out_mp3) or os.path.getsize(out_mp3) < 400:
        subprocess.run(
            ["ffmpeg", "-y", "-loglevel", "error", "-i", raw_path, "-af", SAFE_STUDIO_FILTER,
             "-codec:a", "libmp3lame", "-b:a", "64k", "-ar", "24000", "-ac", "1", out_mp3],
            check=True, timeout=30
        )
    return os.path.exists(out_mp3) and os.path.getsize(out_mp3) > 400

def synth_openai(api_key, actor, key_prefix, text, out_mp3):
    raw_mp3 = out_mp3 + ".raw.mp3"
    voice = OPENAI_VOICES.get(actor, "ash")
    instructions = OPENAI_STYLE_BY_PREFIX.get(key_prefix, OPENAI_STYLE_BY_PREFIX["rb_"])
    payload = json.dumps({
        "model": "gpt-4o-mini-tts",
        "voice": voice,
        "input": text,
        "instructions": instructions,
        "response_format": "mp3"
    }).encode("utf-8")
    req = urllib.request.Request(
        "https://api.openai.com/v1/audio/speech",
        data=payload,
        headers={
            "Authorization": f"Bearer {api_key}",
            "Content-Type": "application/json",
            "User-Agent": "Lamma-Studio/4.0"
        }
    )
    try:
        with urllib.request.urlopen(req, timeout=40) as resp, open(raw_mp3, "wb") as f:
            f.write(resp.read())
        return master_audio(raw_mp3, out_mp3)
    except Exception as e:
        print(f"OpenAI TTS error ({out_mp3}): {e}")
        return False
    finally:
        if os.path.exists(raw_mp3):
            os.remove(raw_mp3)

def synth_elevenlabs(api_key, text, out_mp3):
    raw_mp3 = out_mp3 + ".raw.mp3"
    # Adam / Antoni multilingual expressive male voice ID
    voice_id = os.environ.get("ELEVENLABS_VOICE_ID", "pNInz6obpgDQGcFmaJgB")
    payload = json.dumps({
        "text": text,
        "model_id": "eleven_multilingual_v2",
        "voice_settings": {"stability": 0.35, "similarity_boost": 0.80, "style": 0.72, "use_speaker_boost": True}
    }).encode("utf-8")
    req = urllib.request.Request(
        f"https://api.elevenlabs.io/v1/text-to-speech/{voice_id}",
        data=payload,
        headers={
            "xi-api-key": api_key,
            "Content-Type": "application/json",
            "Accept": "audio/mpeg"
        }
    )
    try:
        with urllib.request.urlopen(req, timeout=40) as resp, open(raw_mp3, "wb") as f:
            f.write(resp.read())
        return master_audio(raw_mp3, out_mp3)
    except Exception as e:
        print(f"ElevenLabs error ({out_mp3}): {e}")
        return False
    finally:
        if os.path.exists(raw_mp3):
            os.remove(raw_mp3)

async def synth_edge(edge_tts, sem, actor, text, out_mp3, is_name=False):
    raw_mp3 = out_mp3 + ".raw.mp3"
    voice, rate, pitch = EDGE_NAME_VOICE if is_name else EDGE_VOICES.get(actor, EDGE_VOICES["taim"])
    async with sem:
        for attempt in range(3):
            try:
                use_voice = voice if attempt < 2 else "ar-JO-TaimNeural"
                comm = edge_tts.Communicate(text=text, voice=use_voice, rate=rate, pitch=pitch)
                await comm.save(raw_mp3)
                if os.path.exists(raw_mp3) and os.path.getsize(raw_mp3) > 500:
                    if master_audio(raw_mp3, out_mp3):
                        return True
            except Exception as e:
                print(f"Edge retry {attempt+1} for {os.path.basename(out_mp3)}: {e}")
                await asyncio.sleep(0.9 * (attempt + 1))
            finally:
                if os.path.exists(raw_mp3):
                    os.remove(raw_mp3)
    return False

_piper_onnx = None
def ensure_piper_model():
    global _piper_onnx
    if _piper_onnx and os.path.exists(_piper_onnx):
        return _piper_onnx
    os.makedirs(MODEL_DIR, exist_ok=True)
    onnx_path = os.path.join(MODEL_DIR, "ar_JO-kareem-medium.onnx")
    json_path = os.path.join(MODEL_DIR, "ar_JO-kareem-medium.onnx.json")
    for url, dst in [(ONNX_URL, onnx_path), (JSON_URL, json_path)]:
        if not os.path.exists(dst) or os.path.getsize(dst) < 1000:
            req = urllib.request.Request(url, headers={"User-Agent": "Lamma-Build/4.0"})
            with urllib.request.urlopen(req, timeout=90) as resp, open(dst, "wb") as out:
                out.write(resp.read())
    _piper_onnx = onnx_path
    return onnx_path

def synth_piper_clean(text, out_mp3):
    raw_wav = out_mp3 + ".raw.wav"
    try:
        onnx_path = ensure_piper_model()
        proc = subprocess.run(
            [sys.executable, "-m", "piper", "--model", onnx_path, "--output_file", raw_wav, "--length_scale", "0.90"],
            input=(text + "\n").encode("utf-8"),
            capture_output=True, timeout=30
        )
        if proc.returncode != 0 or not os.path.exists(raw_wav):
            return False
        return master_audio(raw_wav, out_mp3)
    except Exception as e:
        print(f"Piper error: {e}")
        return False
    finally:
        if os.path.exists(raw_wav):
            os.remove(raw_wav)

async def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    os.makedirs(NAMES_DIR, exist_ok=True)

    openai_key = os.environ.get("OPENAI_API_KEY", "").strip()
    eleven_key = os.environ.get("ELEVENLABS_API_KEY", "").strip()

    edge_tts = None
    try:
        import edge_tts as _et
        edge_tts = _et
    except ImportError:
        pass

    engine_used = "Piper Clean Fallback"
    sem = asyncio.Semaphore(3)

    # Probe primary engine cleanly
    use_openai = bool(openai_key)
    use_eleven = (not use_openai) and bool(eleven_key)
    use_edge = False

    if use_openai:
        engine_used = "OpenAI Expressive Studio (gpt-4o-mini-tts)"
    elif use_eleven:
        engine_used = "ElevenLabs Expressive Studio"
    elif edge_tts is not None:
        probe_path = os.path.join(OUT_DIR, "_probe.mp3")
        if await synth_edge(edge_tts, sem, "taim", "يَا هَلَا!", probe_path):
            use_edge = True
            engine_used = "Edge Neural HD (4 Levantine Voices + Studio EQ)"
        if os.path.exists(probe_path):
            os.remove(probe_path)

    print(f"=== Selected Studio Voice Engine: {engine_used} ===")

    async def generate_clip(actor, key_prefix, text, out_mp3, is_name=False):
        if os.path.exists(out_mp3) and os.path.getsize(out_mp3) > 800:
            return True
        if use_openai:
            if await asyncio.to_thread(synth_openai, openai_key, actor, key_prefix, text, out_mp3):
                return True
        if use_eleven:
            if await asyncio.to_thread(synth_elevenlabs, eleven_key, text, out_mp3):
                return True
        if use_edge and edge_tts is not None:
            if await synth_edge(edge_tts, sem, actor, text, out_mp3, is_name=is_name):
                return True
        return await asyncio.to_thread(synth_piper_clean, text, out_mp3)

    # Generate all 60 phrases (part1 + optional part2)
    phrase_tasks = []
    for pid, (actor, p1, p2) in PHRASES.items():
        prefix = pid.split("_")[0] + "_"
        phrase_tasks.append(generate_clip(actor, prefix, p1, os.path.join(OUT_DIR, f"{pid}_p1.mp3")))
        if p2:
            phrase_tasks.append(generate_clip(actor, prefix, p2, os.path.join(OUT_DIR, f"{pid}_p2.mp3")))

    phrase_results = await asyncio.gather(*phrase_tasks)
    ok_phrase_files = sum(1 for r in phrase_results if r)

    # Connector "وِ"
    await generate_clip("taim", "name", "وِ", os.path.join(NAMES_DIR, "connector_wa.mp3"), is_name=True)

    # Generate all 122 player names
    name_tasks = [
        generate_clip("taim", "name", nspeech, os.path.join(NAMES_DIR, f"{nkey}.mp3"), is_name=True)
        for nkey, nspeech in COMMON_NAMES.items()
    ]
    name_results = await asyncio.gather(*name_tasks)
    ok_names = sum(1 for r in name_results if r)

    # Write transparent metadata JSON for the app Settings screen
    meta = {
        "engine": engine_used,
        "phraseClips": ok_phrase_files,
        "nameClips": ok_names
    }
    with open(os.path.join(OUT_DIR, "voice_pack_meta.json"), "w", encoding="utf-8") as mf:
        json.dump(meta, mf, ensure_ascii=False, indent=2)

    print(f"SUCCESS: {engine_used} -> {ok_phrase_files} phrase clips + {ok_names} player names ready.")
    if ok_phrase_files < 45 or ok_names < 100:
        print("ERROR: Insufficient voice clips generated!")
        return 1
    return 0

if __name__ == "__main__":
    sys.exit(asyncio.run(main()))
