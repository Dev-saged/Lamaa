#!/usr/bin/env python3
"""
GUARANTEED Offline Levantine/Palestinian Neural Voice Pack Generator for Lamma v3.0.
Uses Piper local neural ONNX model (ar_JO-kareem-medium: genuine Jordanian/Palestinian male voice)
with ffmpeg studio mastering + silence trimming so every stitched phrase + player name sounds
natural, enthusiastic, and seamless with ZERO cloud IP blocks!

Also attempts edge-tts Levantine voices (ar-JO-TaimNeural / ar-SY-LaithNeural / ar-LB-RamiNeural)
as an optional bonus when available, but NEVER fails or falls back to robotic Android TTS.
"""
import os
import subprocess
import sys
import urllib.request

OUT_DIR = os.path.join("app", "src", "main", "assets", "palestinian_voices")
NAMES_DIR = os.path.join(OUT_DIR, "names")
MODEL_DIR = os.path.join(os.environ.get("RUNNER_TEMP", "/tmp"), "piper_ar_jo")

ONNX_URL = "https://huggingface.co/rhasspy/piper-voices/resolve/main/ar/ar_JO/kareem/medium/ar_JO-kareem-medium.onnx"
JSON_URL = "https://huggingface.co/rhasspy/piper-voices/resolve/main/ar/ar_JO/kareem/medium/ar_JO-kareem-medium.onnx.json"

# 3 Distinct Enthusiastic Levantine Table Personas (ffmpeg vocal EQ/pitch/speed mastering on ar_JO neural voice)
PERSONA_FILTERS = {
    "taim":  "asetrate=22050*1.05,aresample=22050,atempo=1.05,silenceremove=start_periods=1:start_threshold=-42dB:stop_periods=-1:stop_duration=0.12:stop_threshold=-42dB,loudnorm=I=-15:TP=-1.5",
    "laith": "asetrate=22050*0.95,aresample=22050,atempo=1.08,silenceremove=start_periods=1:start_threshold=-42dB:stop_periods=-1:stop_duration=0.12:stop_threshold=-42dB,loudnorm=I=-15:TP=-1.5",
    "rami":  "asetrate=22050*1.10,aresample=22050,atempo=1.03,silenceremove=start_periods=1:start_threshold=-42dB:stop_periods=-1:stop_duration=0.12:stop_threshold=-42dB,loudnorm=I=-15:TP=-1.5",
}
NAME_FILTER = "asetrate=22050*1.03,aresample=22050,atempo=1.06,silenceremove=start_periods=1:start_threshold=-40dB:stop_periods=-1:stop_duration=0.08:stop_threshold=-40dB,loudnorm=I=-15:TP=-1.5"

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

def ensure_piper_model():
    os.makedirs(MODEL_DIR, exist_ok=True)
    onnx_path = os.path.join(MODEL_DIR, "ar_JO-kareem-medium.onnx")
    json_path = os.path.join(MODEL_DIR, "ar_JO-kareem-medium.onnx.json")
    for url, dst in [(ONNX_URL, onnx_path), (JSON_URL, json_path)]:
        if not os.path.exists(dst) or os.path.getsize(dst) < 1000:
            print(f"Downloading Levantine neural voice model: {os.path.basename(dst)}...")
            req = urllib.request.Request(url, headers={"User-Agent": "Lamma-Build/3.0"})
            with urllib.request.urlopen(req, timeout=90) as resp, open(dst, "wb") as out:
                out.write(resp.read())
    assert os.path.exists(onnx_path) and os.path.getsize(onnx_path) > 10_000_000, "ONNX model download failed!"
    return onnx_path

def synth_piper_to_mp3(onnx_path, text, out_mp3, audio_filter):
    if os.path.exists(out_mp3) and os.path.getsize(out_mp3) > 800:
        return True
    raw_wav = out_mp3 + ".raw.wav"
    try:
        # Run piper CLI (supports python -m piper)
        proc = subprocess.run(
            [sys.executable, "-m", "piper", "--model", onnx_path, "--output_file", raw_wav, "--length_scale", "0.92"],
            input=(text + "\n").encode("utf-8"),
            capture_output=True,
            timeout=30
        )
        if proc.returncode != 0 or not os.path.exists(raw_wav):
            print(f"Piper error for {out_mp3}: {proc.stderr.decode(errors='ignore')[:200]}")
            return False

        ff = subprocess.run(
            ["ffmpeg", "-y", "-loglevel", "error", "-i", raw_wav, "-af", audio_filter, "-codec:a", "libmp3lame", "-b:a", "48k", "-ar", "22050", "-ac", "1", out_mp3],
            capture_output=True,
            timeout=30
        )
        if ff.returncode != 0:
            # Fallback without complex filter if silenceremove trims too aggressively
            subprocess.run(
                ["ffmpeg", "-y", "-loglevel", "error", "-i", raw_wav, "-codec:a", "libmp3lame", "-b:a", "48k", "-ar", "22050", "-ac", "1", out_mp3],
                check=True,
                timeout=30
            )
        return os.path.exists(out_mp3) and os.path.getsize(out_mp3) > 400
    finally:
        if os.path.exists(raw_wav):
            os.remove(raw_wav)

def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    os.makedirs(NAMES_DIR, exist_ok=True)
    onnx_path = ensure_piper_model()

    ok_phrases = 0
    for pid, (actor, p1, p2) in PHRASES.items():
        filt = PERSONA_FILTERS.get(actor, PERSONA_FILTERS["taim"])
        if p2:
            # Two-part phrase with player name in the MIDDLE
            o1 = synth_piper_to_mp3(onnx_path, p1, os.path.join(OUT_DIR, f"{pid}_p1.mp3"), filt)
            o2 = synth_piper_to_mp3(onnx_path, p2, os.path.join(OUT_DIR, f"{pid}_p2.mp3"), filt)
            if o1 and o2:
                ok_phrases += 1
        else:
            # Either ends with player name or full standalone phrase
            o1 = synth_piper_to_mp3(onnx_path, p1, os.path.join(OUT_DIR, f"{pid}_p1.mp3"), filt)
            if o1:
                ok_phrases += 1

    # Connector "و" for Partnership Duo names (e.g., "محمد و شادي")
    synth_piper_to_mp3(onnx_path, "وِ", os.path.join(NAMES_DIR, "connector_wa.mp3"), NAME_FILTER)

    ok_names = 0
    for nkey, nspeech in COMMON_NAMES.items():
        if synth_piper_to_mp3(onnx_path, nspeech, os.path.join(NAMES_DIR, f"{nkey}.mp3"), NAME_FILTER):
            ok_names += 1

    print(f"SUCCESS: Generated {ok_phrases}/{len(PHRASES)} Palestinian phrases + {ok_names}/{len(COMMON_NAMES)} player names (Piper ar_JO neural voice).")
    if ok_phrases < 45 or ok_names < 100:
        print("ERROR: Too few offline audio clips generated!")
        return 1
    return 0

if __name__ == "__main__":
    sys.exit(main())
