"""Renders Mi oratorio's original background pieces and the soft embers loop.

Everything here is composed and synthesised by this script (no samples, no recordings),
so the files carry no third-party rights. Each piece is built as one exact period:
notes, reverb and modulation wrap around, so any window of `period` seconds loops
without a seam. The MP3 holds 2 s of the piece before and after that period because
MP3 encoders add a few milliseconds of silence; the scene cuts one period starting
2 s in (see LOOPS in audio.js).

Usage: python3 tools/render_oratory_music.py   (needs numpy and ffmpeg with libmp3lame)
"""
import json
import subprocess
import tempfile
import wave
from pathlib import Path

import numpy as np

SR = 44100
PAD = 2.0
OUT = Path(__file__).resolve().parents[1] / "app/src/main/assets/oratory/sound"
rng = np.random.default_rng(1)


def hz(m):
    return 440.0 * 2 ** ((m - 69) / 12)


def lock(f, period):
    """Nearest frequency with a whole number of cycles in the period (seamless sustained tones)."""
    return round(f * period) / period


def add(buf, start, sig):
    """Adds sig into the periodic buffer from sample `start`, wrapping round the end."""
    n = len(buf)
    idx = (start + np.arange(len(sig))) % n
    np.add.at(buf, idx, sig)


def envelope(n, attack, release):
    e = np.ones(n)
    a, r = int(attack * SR), int(release * SR)
    e[:a] = np.sin(np.linspace(0, np.pi / 2, a)) ** 2
    e[n - r:] *= np.cos(np.linspace(0, np.pi / 2, r)) ** 2
    return e


def partials(freq, seconds, weights, detune=0.0, vibrato=None):
    t = np.arange(int(seconds * SR)) / SR
    phase = 2 * np.pi * freq * t
    if vibrato:
        rate, depth, onset = vibrato
        ramp = np.clip((t - onset) / 0.6, 0, 1)
        phase = phase + depth * ramp * np.sin(2 * np.pi * rate * t) * freq / rate
    out = np.zeros_like(t)
    for k, w in enumerate(weights, start=1):
        out += w * np.sin(k * phase)
        if detune:
            out += w * 0.6 * np.sin(k * phase * (1 + detune) + 1.3 * k)
    return out


def circular_lowpass(x, cutoff):
    spec = np.fft.rfft(x)
    f = np.fft.rfftfreq(len(x), 1 / SR)
    spec *= 1 / np.sqrt(1 + (f / cutoff) ** 4)
    return np.fft.irfft(spec, len(x))


def reverb(x, seconds, wet, seed):
    """Stereo hall made by circular convolution with a decaying noise burst, so the tail wraps too."""
    r = np.random.default_rng(seed)
    n = int(seconds * SR)
    t = np.arange(n) / SR
    left, right = [], []
    for side in (left, right):
        ir = r.standard_normal(n) * np.exp(-t * 6.9 / seconds)
        ir[: int(0.012 * SR)] = 0
        ir = circular_lowpass(np.pad(ir, (0, len(x) - n)), 3800)[:n]
        ir /= np.sqrt(np.sum(ir ** 2))
        side.append(np.fft.irfft(np.fft.rfft(x) * np.fft.rfft(np.pad(ir, (0, len(x) - n))), len(x)))
    return np.stack([x * (1 - wet) + wet * left[0], x * (1 - wet) + wet * right[0]])


def organ():
    """«Órgano sereno»: eight slow chords in D Dorian on soft flue stops."""
    period, step = 64.0, 8.0
    chords = [
        [38, 50, 57, 62, 65], [36, 48, 55, 60, 64], [41, 53, 57, 60, 65], [43, 55, 59, 62, 67],
        [38, 50, 57, 62, 69], [45, 52, 57, 60, 64], [43, 55, 60, 64, 67], [38, 50, 57, 62, 64],
    ]
    buf = np.zeros(int(period * SR))
    stops = [1, 0.42, 0.2, 0.16, 0.05, 0.06, 0.0, 0.03]
    for i, chord in enumerate(chords):
        for m in chord:
            dur = step + 2.4
            sig = partials(hz(m), dur, stops, detune=0.0011) * envelope(int(dur * SR), 1.8, 2.4)
            sig *= 0.55 if m < 48 else 0.32
            add(buf, int(i * step * SR), sig)
    buf = circular_lowpass(buf, 2400)
    return period, reverb(buf, 3.2, 0.42, 7)


def drone():
    """«Bordón contemplativo»: a held D and A that breathe slowly, like an ison under chant."""
    period = 48.0
    t = np.arange(int(period * SR)) / SR
    out = np.zeros_like(t)
    for m, w, breath in [(38, 0.5, 0), (45, 0.36, 1.7), (50, 0.28, 3.1), (57, 0.12, 4.4)]:
        f = lock(hz(m), period)
        tone = sum(a * np.sin(2 * np.pi * f * k * t + k) for k, a in enumerate([1, .35, .12, .06], 1))
        swell = 0.78 + 0.22 * np.sin(2 * np.pi * t / 12 + breath)
        out += w * tone * swell
    fifth = 0.5 + 0.5 * np.sin(2 * np.pi * t / 24 - 1.2)
    out *= 0.9 + 0.1 * fifth
    out = circular_lowpass(out, 1500)
    return period, reverb(out, 3.6, 0.38, 11)


def psalm():
    """«Salmodia modal»: an original, unhurried melody in D Dorian over a soft drone."""
    beat = 0.86
    phrase = [
        (62, 1), (64, 1), (65, 1), (67, 1), (69, 2), (69, 1), (69, 1), (67, 1), (69, 1), (71, 1), (69, 2),
        (67, 1), (65, 1), (64, 2), (62, 3), (None, 2),
        (69, 1), (72, 1), (71, 1), (69, 1), (67, 1), (69, 2), (65, 1), (67, 1), (65, 1), (64, 1), (62, 1),
        (64, 2), (62, 4), (None, 3),
    ]
    beats = sum(b for _, b in phrase)
    period = beats * beat
    t = np.arange(int(round(period * SR))) / SR
    period = len(t) / SR
    out = np.zeros_like(t)
    pos = 0.0
    for m, b in phrase:
        if m is not None:
            dur = b * beat + 0.35
            sig = partials(hz(m), dur, [1, .14, .05, .02], vibrato=(4.7, 0.0028, 0.35))
            out_sig = sig * envelope(len(sig), 0.09, 0.42) * 0.3
            add(out, int(pos * SR), out_sig)
        pos += b * beat
    for m, w in [(50, 0.11), (57, 0.07)]:
        f = lock(hz(m), period)
        out += w * (np.sin(2 * np.pi * f * t) + .2 * np.sin(4 * np.pi * f * t))
    out = circular_lowpass(out, 3000)
    return period, reverb(out, 3.0, 0.4, 13)


def embers():
    """«Brasas suaves»: a faint hush of air with the small, irregular ticks of a burning wick."""
    period = 24.0
    n = int(period * SR)
    hush = circular_lowpass(rng.standard_normal(n), 420) * 0.05
    ticks = np.zeros(n)
    count = rng.poisson(1.3 * period)
    for start in rng.integers(0, n, count):
        length = int(rng.uniform(0.004, 0.02) * SR)
        burst = rng.standard_normal(length) * np.exp(-np.arange(length) / (length / 4))
        burst = np.diff(burst, prepend=0) * rng.uniform(0.05, 0.22)
        add(ticks, int(start), burst)
    out = hush + circular_lowpass(ticks, 5200)
    return period, np.stack([out, np.roll(out, int(0.0007 * SR))])


def write(name, period, stereo, rms):
    stereo = stereo / np.sqrt(np.mean(stereo ** 2)) * rms
    peak = np.max(np.abs(stereo))
    if peak > 0.89:
        stereo *= 0.89 / peak
    pad = int(PAD * SR)
    padded = np.concatenate([stereo[:, -pad:], stereo, stereo[:, :pad]], axis=1)
    pcm = (np.clip(padded, -1, 1) * 32767).astype("<i2").T.copy()
    OUT.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        wav = Path(tmp) / "x.wav"
        with wave.open(str(wav), "wb") as w:
            w.setnchannels(2)
            w.setsampwidth(2)
            w.setframerate(SR)
            w.writeframes(pcm.tobytes())
        subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", str(wav), "-codec:a", "libmp3lame",
                        "-b:a", "112k", "-map_metadata", "-1", str(OUT / f"{name}.mp3")], check=True)
    return {"file": f"sound/{name}.mp3", "offset": PAD, "period": round(stereo.shape[1] / SR, 6),
            "peak": round(float(np.max(np.abs(padded))), 3)}


if __name__ == "__main__":
    loops = {}
    for name, fn, rms in [("organ", organ, 0.075), ("drone", drone, 0.07), ("psalm", psalm, 0.06), ("embers", embers, 0.03)]:
        period, sig = fn()
        assert abs(sig.shape[1] - period * SR) < 2
        loops[name] = write(name, period, sig, rms)
    print(json.dumps(loops, indent=1))
