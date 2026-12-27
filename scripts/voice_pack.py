#!/usr/bin/env python3
"""حزمة صوت المعلّق: توليد على دفعات ثم تجميع.

generate --shard I/N --model DIR --out DIR   يولّد كل عبارة كاملة ويعيد المحاولة حتى يفهمها ASR كما كُتبت
assemble --clips DIR --out FILE.zip          يضغط المقاطع ضغطاً ثابتاً ويطبع الحجم والبصمة
"""
import argparse
import hashlib
import json
import logging
import pathlib
import re
import subprocess
import sys
import tempfile
import zipfile
from difflib import SequenceMatcher

ROOT = pathlib.Path(__file__).resolve().parent.parent
LINES = json.loads((ROOT / "voice/lines.json").read_text(encoding="utf-8"))
REFERENCE = ROOT / "voice/reference.flac"
DIALECT = "he"  # خانة اللهجة الفلسطينية في نموذج لهجتنا
SETTINGS = [(1.25, 0.3, 0.8), (1.1, 0.3, 0.8), (1.0, 0.3, 0.7), (0.9, 0.3, 0.7), (0.8, 0.3, 0.7), (0.7, 0.3, 0.6), (0.8, 0.4, 0.7), (0.6, 0.3, 0.6), (0.9, 0.3, 0.8), (0.7, 0.5, 0.6), (0.7, 0.2, 0.6),
            (0.5, 0.4, 0.5)]
GOOD = 0.97
MASTER = (
    "highpass=f=75,equalizer=f=180:t=q:w=1:g=1.5,equalizer=f=3000:t=q:w=1.2:g=2,"
    "acompressor=threshold=-20dB:ratio=2.2:attack=8:release=90,loudnorm=I=-15:TP=-1.5:LRA=9"
)


def items(since=1):
    """الأسطر التي أُضيفت أو تغيّرت منذ إصدار الحزمة المطلوب."""
    for p in LINES["phrases"]:
        if p.get("since", 1) < since:
            continue
        yield "phrases", p["key"], p["text"]
    for n in LINES["names"]:
        if n.get("since", 1) < since:
            continue
        yield "names", n["key"], n.get("say", f"يا {n['text']}!")


def norm(s):
    s = re.sub("[\u064B-\u065F\u0670ـ]", "", s)
    s = re.sub("[أإآ]", "ا", s)
    for a, b in (("ة", "ه"), ("ى", "ي"), ("ث", "ت"), ("ؤ", "و"), ("ئ", "ي")):
        s = s.replace(a, b)
    return re.sub("[^\u0621-\u064A]", "", s)


def best_prefix(words, target):
    """أفضل بداية تطابق النص؛ ما بعدها تكرار من النموذج يُقصّ."""
    best, end, heard = 0.0, None, ""
    for i in range(1, len(words) + 1):
        text = "".join(w.word for w in words[:i])
        score = SequenceMatcher(None, target, norm(text)).ratio()
        if score > best + 1e-6:
            best, end, heard = score, (words[i - 1].end if i < len(words) else None), text.strip()
    return best, end, heard


def cut_tail(wav, rate, end):
    import numpy as np
    start = int(max(0, end - 0.05) * rate)
    window = int(0.02 * rate)
    region = wav[start:start + int(0.35 * rate)]
    if len(region) <= window:
        return wav
    energy = [float(np.sum(region[i:i + window] ** 2)) for i in range(0, len(region) - window, window)]
    return wav[: start + (int(np.argmin(energy)) + 1) * window]


def master(wav, rate, out):
    import librosa
    import numpy as np
    import soundfile as sf
    wav, _ = librosa.effects.trim(wav, top_db=38, frame_length=1024, hop_length=128)
    fade = int(0.012 * rate)
    wav = wav.copy()
    wav[:fade] *= np.linspace(0, 1, fade)
    wav[-fade:] *= np.linspace(1, 0, fade)
    wav = np.concatenate([wav, np.zeros(int(0.09 * rate), dtype=wav.dtype)])
    with tempfile.NamedTemporaryFile(suffix=".wav") as tmp:
        sf.write(tmp.name, wav, rate)
        out.parent.mkdir(parents=True, exist_ok=True)
        subprocess.run(
            ["ffmpeg", "-y", "-loglevel", "error", "-i", tmp.name, "-af", MASTER, "-ar", "24000", "-ac", "1",
             "-codec:a", "libmp3lame", "-b:a", "64k", "-map_metadata", "-1", str(out)], check=True)
    return len(wav) / rate


# صوت مذيع: دفء ووضوح وضغط وتشبّع خفيف وصدى قاعة قصير. يُطبَّق مرة واحدة على كل مقطع عند التجميع
ANNOUNCER = (
    "highpass=f=80,equalizer=f=140:t=q:w=1:g=3,equalizer=f=420:t=q:w=1.2:g=-2,equalizer=f=2800:t=q:w=1:g=3,"
    "treble=g=2.5:f=7000,acompressor=threshold=-24dB:ratio=4:attack=4:release=70:makeup=3,"
    "asoftclip=type=tanh:threshold=0.9,aecho=0.9:0.55:38|67|97:0.13|0.09|0.05,loudnorm=I=-12:TP=-1:LRA=6"
)
# النداء بالاسم أعلى من الجملة بدرجة حتى يخترق ضجة السهرة
CALL = ANNOUNCER + ",volume=2.5dB,alimiter=limit=0.94:level=0"


def announce(kind, data):
    return subprocess.run(
        ["ffmpeg", "-loglevel", "error", "-i", "pipe:0", "-af", CALL if kind == "names" else ANNOUNCER,
         "-ar", "24000", "-ac", "1", "-codec:a", "libmp3lame", "-b:a", "64k", "-map_metadata", "-1", "-f", "mp3", "pipe:1"],
        input=data, capture_output=True, check=True).stdout


def generate(args):
    import librosa
    import numpy as np
    import torch
    from chatterbox import mtl_tts
    from chatterbox.mtl_tts import ChatterboxMultilingualTTS
    from faster_whisper import WhisperModel
    logging.disable(logging.WARNING)
    # رموز التحكم فوق 6560 ليست صوتاً، ومرورها يُسقط التوليد
    keep_between_markers = mtl_tts.drop_invalid_tokens
    mtl_tts.drop_invalid_tokens = lambda t: (lambda k: k[k < 6561])(keep_between_markers(t))
    index, count = map(int, args.shard.split("/"))
    asr = WhisperModel("large-v3-turbo", device="cpu", compute_type="int8")
    tts = ChatterboxMultilingualTTS.from_local(args.model, "cpu")
    out, report = pathlib.Path(args.out), []
    for kind, key, text in [i for i in items(args.since) if not args.only or i[1] in args.only.split(",")][index::count]:
        target, best = norm(text), None
        for attempt, (exaggeration, cfg, temperature) in enumerate(SETTINGS + SETTINGS):
            tts.prepare_conditionals(str(REFERENCE), exaggeration=exaggeration)
            torch.manual_seed(args.seed + attempt)
            try:
                wav = tts.generate(text, DIALECT, exaggeration=exaggeration, cfg_weight=cfg,
                                   temperature=temperature).squeeze().numpy()
            except (IndexError, RuntimeError) as error:  # بعض البذور تعطي رموزاً خارج القاموس
                print(f"{key} attempt {attempt + 1}: {error}", file=sys.stderr)
                continue
            segments, _ = asr.transcribe(librosa.resample(wav, orig_sr=tts.sr, target_sr=16000), language="ar",
                                         beam_size=5, word_timestamps=True, condition_on_previous_text=False)
            score, end, heard = best_prefix([w for s in segments for w in s.words], target)
            if kind == "names" and re.sub("^يا", "ي", norm(heard)) == re.sub("^يا", "ي", target):
                score = 1.0
            if end is not None:
                wav = cut_tail(wav, tts.sr, end)
            if len(wav) / tts.sr > 1.3 + 0.13 * len(target):
                score -= 0.15
            if best is None or score > best[0]:
                best = (score, wav, heard, attempt + 1)
            # الاسم المفرد يصعب على ASR كتابته حرفياً، فيكفيه تطابق أقل
            if score >= (GOOD if kind == "phrases" else 0.97):
                break
        if best is None:
            sys.exit(f"no usable take for {kind}/{key}")
        seconds = master(best[1].astype(np.float32), tts.sr, out / kind / f"{key}.mp3")
        row = {"kind": kind, "key": key, "text": text, "heard": best[2], "score": round(best[0], 3),
               "tries": best[3], "seconds": round(seconds, 2)}
        report.append(row)
        print(json.dumps(row, ensure_ascii=False), flush=True)
    (out / f"report-{index}.json").write_text(json.dumps(report, ensure_ascii=False, indent=1), encoding="utf-8")


def assemble(args):
    clips = pathlib.Path(args.clips)
    if args.base:  # ما لم يتغيّر يبقى كما سُمع في الحزمة السابقة
        fresh = {(k, n) for k, n, _ in items(args.since)}
        with zipfile.ZipFile(args.base) as z:
            for kind, key, _ in items():
                if (kind, key) not in fresh:
                    out = clips / kind / f"{key}.mp3"
                    out.parent.mkdir(parents=True, exist_ok=True)
                    out.write_bytes(z.read(f"{kind}/{key}.mp3"))
    missing = [f"{k}/{n}" for k, n, _ in items() if not (clips / k / f"{n}.mp3").is_file()]
    if missing:
        sys.exit(f"missing clips: {missing}")
    out = pathlib.Path(args.out)
    with zipfile.ZipFile(out, "w", zipfile.ZIP_DEFLATED) as z:
        for kind, key, _ in items():
            info = zipfile.ZipInfo(f"{kind}/{key}.mp3", (2026, 1, 1, 0, 0, 0))
            info.compress_type = zipfile.ZIP_DEFLATED
            data = (clips / kind / f"{key}.mp3").read_bytes()
            raw = args.raw_base or not args.base or (kind, key) in fresh
            z.writestr(info, announce(kind, data) if raw else data)
        z.write(ROOT / "voice/LICENSES.md", "LICENSES.md")
    print("SIZE_BYTES", out.stat().st_size)
    print("SHA256", hashlib.sha256(out.read_bytes()).hexdigest())


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    sub = parser.add_subparsers(required=True)
    g = sub.add_parser("generate")
    g.add_argument("--shard", default="0/1")
    g.add_argument("--only", default="", help="مفاتيح محددة مفصولة بفاصلة لإعادة توليدها")
    g.add_argument("--since", type=int, default=1, help="ولّد الجديد منذ هذا الإصدار فقط")
    g.add_argument("--seed", type=int, default=1000)
    g.add_argument("--model", required=True)
    g.add_argument("--out", required=True)
    g.set_defaults(run=generate)
    a = sub.add_parser("assemble")
    a.add_argument("--clips", required=True)
    a.add_argument("--base", default="", help="الحزمة السابقة")
    a.add_argument("--since", type=int, default=1)
    a.add_argument("--raw-base", action="store_true", help="الحزمة السابقة بلا معالجة المذيع (قبل v4)")
    a.add_argument("--out", required=True)
    a.set_defaults(run=assemble)
    parsed = parser.parse_args()
    parsed.run(parsed)
