#!/usr/bin/env python3
"""مؤثرات لَمَّة: طبلة ورِق وكفّ وعود مولّدة بالكامل بالحساب، بلا أي عيّنة خارجية ولا حقوق لأحد.

python3 scripts/sound_kit.py --out app/src/main/res/raw
"""
import argparse
import pathlib
import subprocess
import tempfile

import numpy as np
from scipy.io import wavfile
from scipy.signal import butter, fftconvolve, lfilter, sosfilt

SR = 44100
rng = np.random.default_rng(1948)


def t(sec):
    return np.arange(int(sec * SR)) / SR


def band(x, lo=None, hi=None, order=2):
    if lo and hi:
        sos = butter(order, [lo, hi], "bandpass", fs=SR, output="sos")
    elif lo:
        sos = butter(order, lo, "highpass", fs=SR, output="sos")
    else:
        sos = butter(order, hi, "lowpass", fs=SR, output="sos")
    return sosfilt(sos, x)


def doum(gain=1.0, pitch=1.0):
    x = t(0.55)
    f = (78 + 62 * np.exp(-x * 38)) * pitch
    body = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-x * 8.5)
    second = 0.5 * np.sin(2 * np.pi * np.cumsum(f * 1.83) / SR) * np.exp(-x * 17)
    knock = 0.42 * np.sin(2 * np.pi * 318 * pitch * x) * np.exp(-x * 26)
    slap = band(rng.normal(size=x.size), 700, 3800) * np.exp(-x * 170) * 0.7
    return gain * np.tanh(1.7 * (body + second + knock + slap))


def tek(gain=1.0, pitch=1.0):
    x = t(0.24)
    out = np.zeros(x.size)
    for f, a, d in ((415, 0.55, 34), (870, 0.7, 42), (1490, 0.5, 55), (2330, 0.35, 72), (3560, 0.2, 95)):
        out += a * np.sin(2 * np.pi * f * pitch * x + rng.uniform(0, 6.28)) * np.exp(-x * d)
    snap = band(rng.normal(size=x.size), 1800, 9000) * np.exp(-x * 120) * 0.9
    return gain * 0.75 * np.tanh(1.3 * (out + snap))


def ka(gain=1.0):
    return tek(gain * 0.55, 0.86)


def riq(gain=1.0, length=0.16):
    x = t(length * 2.2)
    out = band(rng.normal(size=x.size), 6500, 15000) * 0.6
    for f in (5210, 6740, 8130, 9870, 11600):
        out += 0.22 * np.sin(2 * np.pi * f * rng.uniform(0.99, 1.01) * x + rng.uniform(0, 6.28))
    return gain * 0.4 * out * np.exp(-x / length * 3.2)


def clap(gain=1.0, people=7):
    x = t(0.3)
    out = np.zeros(x.size)
    for _ in range(people):
        start = int(abs(rng.normal(0, 0.009)) * SR)
        n = x.size - start
        tone = rng.uniform(900, 1700)
        burst = band(rng.normal(size=n), tone * 0.7, tone * 2.2) * np.exp(-x[:n] * rng.uniform(55, 95))
        out[start:] += burst
    return gain * 1.5 * out / np.sqrt(people)


def oud(freq, length=0.9, gain=1.0, bend=0.0):
    """وتر منقور (Karplus-Strong) مع رنين صندوق خشبي."""
    n = int(length * SR)
    period = SR / freq
    size = int(period)
    pluck = band(rng.uniform(-1, 1, size * 2), hi=4200)[size:]
    pluck -= pluck.mean()
    source = np.zeros(n)
    source[:size] = pluck
    frac = period - size
    a = np.zeros(size + 3)
    a[0] = 1
    loss = 0.9965 ** (440 / max(freq, 110)) * 0.998
    a[size - 1] -= loss * 0.25 * (1 - frac)
    a[size] -= loss * (0.5 * (1 - frac) + 0.25 * frac)
    a[size + 1] -= loss * (0.25 * (1 - frac) + 0.5 * frac)
    a[size + 2] -= loss * 0.25 * frac
    s = lfilter([1.0], a, source)
    if bend:
        x = np.arange(n) / SR
        pos = np.cumsum(2 ** (bend * np.minimum(1, x / (length * 0.7)) / 12))
        s = np.interp(np.minimum(pos, n - 1), np.arange(n), s)
    s = s + 0.5 * band(s, 180, 320) + 0.35 * band(s, 90, 150)
    s *= np.minimum(1, (n - np.arange(n)) / (0.06 * SR))
    return gain * s / (np.abs(s).max() + 1e-9)


def bell(freq, length=1.6, gain=1.0):
    x = t(length)
    out = np.zeros(x.size)
    for r, a, d in ((1, 1, 2.6), (2.0, 0.5, 3.6), (2.76, 0.42, 4.6), (5.4, 0.22, 8), (8.93, 0.12, 13)):
        out += a * np.sin(2 * np.pi * freq * r * x) * np.exp(-x * d)
    return gain * 0.5 * out * np.minimum(1, x / 0.002)


def boom(gain=1.0, length=1.5):
    x = t(length)
    f = 41 + 75 * np.exp(-x * 15)
    low = np.sin(2 * np.pi * np.cumsum(f) / SR) * np.exp(-x * 3.0)
    air = band(rng.normal(size=x.size), 120, 1100) * np.exp(-x * 9) * 0.9
    return gain * np.tanh(2.2 * (low + air))


def crash(gain=1.0, length=1.8):
    x = t(length)
    return gain * 0.5 * band(rng.normal(size=x.size), 3800, 14500) * np.exp(-x * 2.7) * np.minimum(1, x / 0.003)


def riser(length=1.0, gain=1.0):
    x = t(length)
    k = x / length
    noise = rng.normal(size=x.size)
    sweep = np.zeros(x.size)
    for i, (lo, hi) in enumerate(((250, 700), (700, 1800), (1800, 4500), (4500, 11000))):
        sweep += band(noise, lo, hi) * np.exp(-((k - (i + 0.8) / 4) ** 2) / 0.05)
    tone = np.sin(2 * np.pi * np.cumsum(110 * 2 ** (2 * k)) / SR) * 0.25
    return gain * (sweep + tone) * k ** 2.2


def applause(length, gain=1.0, density=130):
    out = np.zeros(int((length + 0.3) * SR))
    for start in np.sort(rng.uniform(0, length, int(length * density))):
        put(out, clap(rng.uniform(0.25, 0.7), 1), start)
    n = out.size
    shape = np.minimum(1, np.arange(n) / (0.35 * SR)) * np.minimum(1, (n - np.arange(n)) / (0.45 * length * SR))
    return gain * 0.4 * out * shape


def put(buffer, sound, at, gain=1.0):
    start = int(at * SR)
    if start >= buffer.size:
        return
    n = min(sound.size, buffer.size - start)
    buffer[start:start + n] += gain * sound[:n]


# مقامات بالهرتز على درجة ري
D = 146.83
HIJAZ = [0, 1, 4, 5, 7, 8, 10, 12, 13, 16, 17, 19]
BAYATI = [0, 1.5, 3, 5, 7, 8, 10, 12, 13.5, 15, 17]


def note(scale, degree):
    return D * 2 ** (scale[degree] / 12)


# ثُمنيات: د دُم، ت تَك، ك كا، . سكتة
MAQSUM = "dt.td.t."
DABKE = "d.td.dt."
MALFUF = "d..t..t."


def groove(out, start, bpm, pattern, bars, gain=1.0, jingles=True, claps=False, fills=True):
    step = 60 / bpm / 2
    for bar in range(bars):
        for i, hit in enumerate(pattern):
            at = start + (bar * 8 + i) * step + rng.uniform(0, 0.005)
            accent = rng.uniform(0.9, 1.05)
            if hit == "d":
                put(out, doum(gain * accent), at)
            elif hit == "t":
                put(out, tek(gain * 0.85 * accent), at)
            elif fills:
                put(out, ka(gain * 0.5 * accent), at)
            if fills and i in (3, 6):
                put(out, ka(gain * 0.42), at + step / 2)
            if jingles:
                put(out, riq(gain * (0.75 if i % 2 == 0 else 0.42)), at)
            if claps and i in (2, 6):
                put(out, clap(gain * 0.62), at)
    return start + bars * 8 * step


def roll(out, start, length, gain=1.0):
    at, k = 0.0, 0
    while at < length:
        p = at / length
        put(out, tek(gain * (0.25 + 0.75 * p), 0.92 + 0.12 * (k % 2)), start + at)
        at += 0.098 - 0.045 * p
        k += 1


def buf(sec):
    return np.zeros(int(sec * SR))


def room(x, wet=0.16, size=0.55):
    """غرفة قصيرة، مع قناتين مختلفتين قليلاً لاتساع طبيعي."""
    n = int(size * SR)
    k = np.arange(n) / SR
    sides = []
    for _ in range(2):
        ir = band(rng.normal(size=n) * np.exp(-k * 7 / size), 250, 7000)
        ir /= np.sqrt(np.sum(ir ** 2))
        sides.append(x + wet * fftconvolve(x, ir)[: x.size])
    return np.stack(sides, 1)


def fade(x, sec):
    n = int(sec * SR)
    x[-n:] *= np.linspace(1, 0, n)[:, None] ** 1.5
    return x


def finish(x, wet=0.16, size=0.55, tail=0.12, drive=1.25):
    y = room(x, wet, size)
    y = np.tanh(drive * y / (np.abs(y).max() + 1e-9) * 1.15)
    return fade(y / np.abs(y).max() * 0.89, tail)


def seamless(x, loop, wet=0.1):
    """طبقة تتكرر: ذيل النهاية يُضاف إلى البداية فلا تُسمع نقطة الوصل."""
    n = int(loop * SR)
    y = room(x, wet, 0.4)
    out = y[:n].copy()
    rest = y[n:2 * n]
    out[: rest.shape[0]] += rest
    return np.tanh(1.1 * out / np.abs(out).max()) * 0.89


def round_saved():
    o = buf(1.1)
    for at, s in ((0, doum(0.95)), (0.13, tek(0.55)), (0.2, tek(0.8)), (0.2, riq(0.9, 0.25))):
        put(o, s, at)
    put(o, bell(1174.7, 0.85, 0.32), 0.21)
    put(o, bell(1760.0, 0.75, 0.22), 0.27)
    return finish(o, 0.14)


def game_start():
    o = buf(4.4)
    put(o, riser(0.75, 0.55), 0)
    roll(o, 0.2, 0.55, 0.6)
    put(o, boom(0.95), 0.76)
    put(o, crash(0.5), 0.76)
    end = groove(o, 0.76, 126, DABKE, 1, 0.8, claps=True)
    step = 60 / 126 / 2
    for i, d in ((0, 4), (2, 5), (3, 4), (4, 3), (5, 2), (6, 1), (7, 2)):
        put(o, oud(note(HIJAZ, d) * 2, 0.5, 0.55), 0.76 + i * step)
    put(o, doum(1.0), end)
    put(o, tek(0.8), end)
    put(o, oud(note(HIJAZ, 0) * 2, 1.2, 0.7), end)
    put(o, oud(note(HIJAZ, 0), 1.2, 0.6), end)
    put(o, riq(1.0, 0.5), end)
    return finish(o, 0.18, tail=0.4)


def kingdom():
    o = buf(2.6)
    for at, s in ((0, doum(1.0)), (0.17, tek(0.7)), (0.34, tek(0.8)), (0.51, doum(0.9)), (0.68, tek(0.9)), (0.85, doum(1.0))):
        put(o, s, at)
        put(o, riq(0.6), at)
    for i, d in enumerate((0, 2, 4, 5, 7)):
        put(o, oud(note(HIJAZ, d) * 2, 0.5, 0.6), i * 0.17)
    put(o, oud(note(HIJAZ, 7), 1.4, 0.6), 0.85)
    put(o, clap(0.8), 0.85)
    put(o, crash(0.4, 1.4), 0.85)
    for k, f in enumerate((587.3, 880.0, 1174.7)):
        put(o, bell(f, 1.4, 0.3), 0.87 + k * 0.06)
    return finish(o, 0.18, 0.7, tail=0.5)


def celebration():
    o = buf(7.2)
    put(o, riser(0.55, 0.45), 0)
    put(o, boom(1.0), 0.55)
    put(o, crash(0.7, 2.2), 0.55)
    end = groove(o, 0.55, 132, DABKE, 3, 0.8, claps=True)
    step = 60 / 132 / 2
    tune = [7, None, 6, 5, 4, None, 5, 4, 3, None, 4, 3, 2, 1, 2, None, 4, None, 5, 4, 3, 2, 1, None]
    for i, d in enumerate(tune):
        if d is not None:
            put(o, oud(note(HIJAZ, d) * 2, 0.55, 0.6), 0.55 + i * step)
            if i % 4 == 0:
                put(o, oud(note(HIJAZ, d), 0.6, 0.35), 0.55 + i * step)
    put(o, boom(0.9), end)
    put(o, crash(0.6), end)
    for k, f in enumerate((587.3, 880.0, 1174.7, 1760.0)):
        put(o, bell(f, 1.5, 0.3), end + k * 0.055)
    put(o, applause(6.2, 0.85), 0.75)
    return finish(o, 0.2, 0.8, tail=0.7)


def kaboot():
    o = buf(4.0)
    put(o, riser(0.95, 0.75), 0)
    roll(o, 0.15, 0.8, 0.8)
    for at, g in ((0.98, 1.0), (1.42, 0.7), (1.62, 0.85)):
        put(o, boom(g, 1.4), at)
        put(o, tek(g), at)
    put(o, crash(0.9, 2.4), 0.98)
    put(o, crash(0.5, 1.8), 1.62)
    for i, d in enumerate((7, 5, 4, 3, 0)):
        put(o, oud(note(HIJAZ, d), 0.8, 0.6), 0.98 + i * 0.16)
    put(o, applause(2.1, 0.6), 1.5)
    return finish(o, 0.22, 0.9, tail=0.6, drive=1.5)


def comeback():
    o = buf(3.2)
    put(o, riser(0.8, 0.6), 0)
    roll(o, 0.1, 0.7, 0.7)
    for i, d in enumerate((0, 2, 4, 5, 7)):
        put(o, oud(note(HIJAZ, d) * 2, 0.4, 0.6), 0.3 + i * 0.1)
    put(o, boom(0.95), 0.82)
    put(o, crash(0.7), 0.82)
    groove(o, 0.82, 138, MALFUF, 1, 0.75, claps=True)
    return finish(o, 0.18, tail=0.4)


def big_loss():
    o = buf(2.3)
    for at, d in ((0, 4), (0.26, 3), (0.52, 1)):
        put(o, oud(note(BAYATI, d), 0.5, 0.75), at)
        put(o, doum(0.55, 0.95), at)
    put(o, oud(note(BAYATI, 0), 1.4, 0.95, bend=-3.5), 0.8)
    put(o, doum(1.0, 0.8), 0.8)
    put(o, boom(0.4, 1.0), 0.8)
    return finish(o, 0.2, tail=0.4)


def roast_sting():
    o = buf(1.5)
    for at, s in ((0, tek(0.7)), (0.12, tek(0.9)), (0.3, doum(1.0)), (0.5, tek(1.0)), (0.5, riq(1.6, 0.6)), (0.5, crash(0.35, 0.9))):
        put(o, s, at)
    return finish(o, 0.14, tail=0.25)


def wake_up():
    o = buf(1.5)
    for at, g in ((0, 0.8), (0.16, 0.9), (0.32, 1.0)):
        put(o, doum(g, 1.7) + 0, at)
        put(o, ka(g), at)
    for i in range(7):
        put(o, riq(0.5 + 0.12 * i, 0.12), 0.55 + i * 0.07)
    return finish(o, 0.12, tail=0.25)


def undo():
    o = buf(0.34)
    r = tek(0.7)[::-1]
    put(o, r[-int(0.12 * SR):], 0)
    put(o, ka(0.9), 0.12)
    return finish(o, 0.08, 0.3, tail=0.08) * 0.7


def error():
    o = buf(0.5)
    put(o, doum(0.9, 1.35), 0)
    put(o, doum(1.0, 1.1), 0.15)
    return finish(o, 0.08, 0.3, tail=0.12) * 0.8


def hype_bed():
    bpm, bars = 120, 4
    loop = bars * 4 * 60 / bpm
    o = buf(loop + 1.2)
    groove(o, 0, bpm, DABKE, bars, 0.8, claps=True)
    step = 60 / bpm / 2
    for bar, d in enumerate((0, 0, 3, 1)):
        for i in (0, 3, 5):
            put(o, oud(note(HIJAZ, d), 0.6, 0.5), (bar * 8 + i) * step)
    return seamless(o, loop)


def tension_bed():
    bpm, bars = 92, 2
    loop = bars * 4 * 60 / bpm
    o = buf(loop + 1.5)
    beat = 60 / bpm
    for i in range(bars * 4):
        put(o, doum(0.95, 0.82), i * beat)
        put(o, doum(0.55, 0.78), i * beat + 0.19)
        for k in range(4):
            put(o, riq(0.32 if k % 2 else 0.5, 0.08), i * beat + k * beat / 4)
    for i, d in ((0, 0), (4, 1)):
        put(o, oud(note(HIJAZ, d), 1.6, 0.42), i * beat)
    return seamless(o, loop, 0.14)


KIT = (round_saved, game_start, celebration, kaboot, comeback, big_loss, roast_sting, wake_up, undo, error,
       hype_bed, tension_bed, kingdom)


def main():
    p = argparse.ArgumentParser()
    p.add_argument("--out", required=True)
    out = pathlib.Path(p.parse_args().out)
    out.mkdir(parents=True, exist_ok=True)
    for make in KIT:
        y = make()
        with tempfile.NamedTemporaryFile(suffix=".wav") as tmp:
            wavfile.write(tmp.name, SR, (np.clip(y, -1, 1) * 32767).astype(np.int16))
            target = out / f"sfx_{make.__name__}.ogg"
            subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-i", tmp.name, "-c:a", "libvorbis", "-q:a", "4",
                            "-map_metadata", "-1", str(target)], check=True)
        print(f"{target.name}: {len(y) / SR:.2f}s peak {np.abs(y).max():.2f} {target.stat().st_size // 1024} KB")


if __name__ == "__main__":
    main()
