"""Eight original pieces for «Mi oratorio»: five to be still with, three in a major key to give thanks.

Composed and synthesised here, without samples or recordings and without quoting any existing melody. Each piece is one
exact circle: notes, voices, reverberation and air wrap round its end, so the last chord falls on the first with nothing
to hear between them. No piece closes at its end either: the last bar leaves home and leans, a step away, on the note it
begins with, at the same pace and without a bell; that first half second then grows as the last one fades (`fade` .5). The file holds 2 s of the circle on each side for the codec's sake; see TRACKS in audio.js.

    v/bin/python tools/oratory_scene/music.py [names…]      (numpy, and ffmpeg with libopus)
"""
import json
import re
import subprocess
import sys
import tempfile
import wave
from itertools import product
from pathlib import Path

import numpy as np

SR, PAD = 48000, 2.0
OUT = Path(__file__).resolve().parents[2] / "app/src/main/assets/oratory/sound"
STEPS = dict(C=0, D=2, E=4, F=5, G=7, A=9, B=11)


def midi(name):
    m = re.fullmatch(r"([A-G])([#b]?)(-?\d)", name)
    return 12 * (int(m[3]) + 1) + STEPS[m[1]] + {"#": 1, "b": -1, "": 0}[m[2]]


def hz(m):
    return 440.0 * 2 ** ((m - 69) / 12)


def tune(text):
    """«A4:2 -:1 B4» → [(69, 2), (None, 1), (71, 1)]; bars are only for the eye."""
    out = []
    for word in text.replace("|", " ").split():
        n, _, b = word.partition(":")
        out.append((None if n == "-" else midi(n), float(b or 1)))
    return out


QUALITY = {"": (0, 4, 7), "m": (0, 3, 7), "7": (0, 4, 7, 10), "m7": (0, 3, 7, 10), "maj7": (0, 4, 7, 11), "sus": (0, 5, 7),
           "add9": (0, 2, 4, 7), "m9": (0, 2, 3, 7), "dim": (0, 3, 6)}


def harmony(text):
    """«D:4 G/B:2» → [(pitch classes, bass class, root, beats)]"""
    out = []
    for word in text.replace("|", " ").split():
        n, _, b = word.partition(":")
        n, _, low = n.partition("/")
        m = re.fullmatch(r"([A-G][#b]?)(.*)", n)
        pc = lambda x: (STEPS[x[0]] + (1 if x[1:] == "#" else -1 if x[1:] == "b" else 0)) % 12
        root = pc(m[1])
        out.append((tuple((root + i) % 12 for i in QUALITY[m[2]]), pc(low) if low else root, root, float(b or 4)))
    return out


# ── Four voices ───────────────────────────────────────────────────────────────────────────────────────────────
RANGES = ((60, 81), (53, 74), (47, 67), (36, 60))


def lead(melody, chords, ranges=RANGES):
    """
    Alto, tenor and bass under a melody, chord by chord, by the old rules: near movements, no parallel fifths or octaves,
    no crossing, the third always there and the leading note never doubled. The circle closes: the last goes to the first.
    """
    tops, at, i, left = [], 0.0, 0, 0.0
    starts = np.cumsum([0] + [b for _, b in melody])
    for *_, beats in chords:
        k = max(0, int(np.searchsorted(starts, at + 1e-6) - 1))
        while k > 0 and melody[k][0] is None:
            k -= 1
        tops.append(melody[k][0] or next(m for m, _ in melody if m is not None))
        at += beats

    def options(j):
        tones, bass, root, _ = chords[j]
        top = tops[j]
        out = []
        for b in (x for x in range(*ranges[3]) if x % 12 == bass):
            for t in (x for x in range(*ranges[2]) if x % 12 in tones and b < x):
                for a in (x for x in range(*ranges[1]) if x % 12 in tones and t <= x < max(top, 62)):
                    have = {a % 12, t % 12, b % 12, top % 12}
                    if len(set(tones) - have) > (1 if len(tones) > 3 else 0) or tones[1] not in have:
                        continue
                    if top - a > 12 or a - t > 12 or (top % 12 == a % 12 == t % 12):
                        continue
                    third_twice = sum(v % 12 == (root + 4) % 12 for v in (a, t, b, top)) > 1
                    out.append(((top, a, t, b), 2.5 * third_twice + 0.10 * abs(b - 45) + 0.06 * abs(t - 56)))
        return out

    def step(p, q):
        cost = 0.0
        for v, w in ((1, 1.0), (2, 1.0), (3, 0.42)):
            d = abs(p[v] - q[v])
            cost += w * (d + (3 if d > 7 else 0) + (2 if d == 6 else 0))
        for x in range(4):
            for y in range(x + 1, 4):
                before, after = (p[x] - p[y]) % 12, (q[x] - q[y]) % 12
                if before == after and after in (0, 7) and p[x] != q[x] and p[y] != q[y]:
                    cost += 14
        return cost
    every = [options(j) for j in range(len(chords))]
    assert all(every), [j for j, e in enumerate(every) if not e]
    first = sorted(every[0], key=lambda o: o[1])[:12]
    best = None
    for f in first:
        paths = {f[0]: (f[1], [f[0]])}
        for opts in every[1:]:
            new = {}
            for q, own in opts:
                c, path = min(((c + step(p, q), path) for p, (c, path) in paths.items()), key=lambda z: z[0])
                new[q] = (c + own, path + [q])
            paths = dict(sorted(new.items(), key=lambda z: z[1][0])[:60])
        for p, (c, path) in paths.items():
            c += step(p, f[0])
            if best is None or c < best[0]:
                best = (c, path)
    lines = []
    for v in (1, 2, 3):
        line = []
        for chord, notes in zip(chords, best[1]):
            if line and line[-1][0] == notes[v] and v != 3:
                line[-1] = (notes[v], line[-1][1] + chord[3])
            else:
                line.append((notes[v], chord[3]))
        lines.append(line)
    return lines


# ── The circle ────────────────────────────────────────────────────────────────────────────────────────────────
class Piece:
    """A circle of time. Beats become seconds with a breath: phrases yield a little at their end."""
    def __init__(self, beat, bars, metre, phrase=4, yielding=0.07, seed=1):
        self.beats = bars * metre
        pace = np.ones(int(self.beats * 8) + 1)
        at = np.arange(len(pace)) / 8 / metre % phrase
        pace += yielding * np.clip(at - (phrase - 1.2), 0, None) / 1.2 - 0.02 * np.sin(np.pi * at / phrase)
        pace[-int(1.2 * metre * 8) - 1:] = 1.0  # the last phrase runs on into the first
        self.clock = np.concatenate([[0], np.cumsum(pace[:-1] * beat / 8)])
        self.n = int(round(self.clock[-1] * SR))
        self.clock *= self.n / SR / self.clock[-1]
        self.dry = np.zeros((2, self.n))
        self.far = np.zeros((2, self.n))
        self.r = np.random.default_rng(seed)

    def when(self, beat):
        turns, b = divmod(beat, self.beats)
        return turns * self.n / SR + np.interp(b * 8, np.arange(len(self.clock)), self.clock)

    def put(self, seconds, sound, pan=0.0, near=0.5, level=1.0):
        start = int(round(seconds * SR))
        i = (start + np.arange(len(sound))) % self.n
        for side, g in ((0, np.cos((pan + 1) * np.pi / 4)), (1, np.sin((pan + 1) * np.pi / 4))):
            np.add.at(self.dry[side], i, sound * level * g * near)
            np.add.at(self.far[side], i, sound * level * g)

    def play(self, notes, voice, offset=0.0, level=1.0, pan=0.0, near=0.5, jitter=0.012, legato=0.12, shape=None):
        at = offset
        for k, (m, b) in enumerate(notes):
            if m is not None:
                s, e = self.when(at), self.when(at + b)
                g = level * (shape((at % self.beats) / self.beats) if shape else 1) * (1 + 0.05 * self.r.standard_normal())
                self.put(s + jitter * self.r.standard_normal(), voice(self.r, hz(m), e - s + legato), pan, near, g)
            at += b

    def space(self, seconds=4.6, wet=0.8, dark=5200):
        """A stone church: first the walls, then a tail whose highs die before its lows."""
        n = min(self.n, int(seconds * 1.25 * SR))
        f = np.fft.rfftfreq(self.n, 1 / SR)
        t = np.arange(n) / SR
        out = np.zeros_like(self.dry)
        r = np.random.default_rng(99)
        for side in (0, 1):
            ir = np.zeros(self.n)
            for lo, hi, last in ((0, 180, .95), (180, 700, 1.0), (700, 2200, .8), (2200, 5000, .5), (5000, 11000, .27)):
                spec = np.fft.rfft(np.pad(r.standard_normal(n), (0, self.n - n)))
                spec *= ((f >= lo) & (f < hi)) * (1 / np.sqrt(1 + (f / dark) ** 2))
                band = np.fft.irfft(spec, self.n)[:n]
                ir[:n] += band * np.exp(-6.9 * t / (seconds * last)) * (1 - np.exp(-t / 0.035))
            for _ in range(9):
                ir[int((0.017 + 0.075 * r.random()) * SR)] += r.choice((-1, 1)) * np.abs(ir).max() * 1.4 * r.random()
            ir /= np.sqrt((ir ** 2).sum())
            mix = self.far[side] * 0.82 + self.far[1 - side] * 0.18
            out[side] = self.dry[side] + wet * np.fft.irfft(np.fft.rfft(mix) * np.fft.rfft(ir), self.n)
        # Nothing under the lowest pipe and nothing harsh.
        return np.stack([np.fft.irfft(np.fft.rfft(x) * (f / np.sqrt(f ** 2 + 26 ** 2)) / np.sqrt(1 + (f / 9500) ** 4), self.n) for x in out])


# ── The voices and the pipes ──────────────────────────────────────────────────────────────────────────────────
def edges(n, attack, release):
    e = np.ones(n)
    a, r = min(n // 2, int(attack * SR)), min(n // 2, int(release * SR))
    e[:a] = np.sin(np.linspace(0, np.pi / 2, a)) ** 2
    e[n - r:] *= np.cos(np.linspace(0, np.pi / 2, r)) ** 2
    return e


def slow(r, n, rate):
    """A wandering line of about `rate` turns a second."""
    k = max(4, int(n / SR * rate * 2) + 4)
    return np.interp(np.linspace(0, k - 1, n), np.arange(k), r.standard_normal(k))


def harmonics(phase, weights):
    z = np.exp(1j * phase)
    out, p = np.zeros(len(phase)), np.ones(len(phase), dtype=complex)
    for w in weights:
        p = p * z
        if w:
            out += w * p.imag
    return out


VOWELS = {"a": ((680, 90, 1.0), (1120, 110, .55), (2600, 170, .13), (3300, 220, .07)),
          "o": ((420, 80, 1.0), (820, 90, .5), (2500, 180, .05), (3200, 220, .03)),
          "u": ((320, 70, 1.0), (700, 90, .28), (2300, 200, .02)),
          "m": ((250, 60, 1.0), (1000, 160, .05), (2200, 260, .012))}


def choir(vowel="a", singers=5, attack=0.32, release=0.5, air=0.012):
    formants = VOWELS[vowel]

    def voice(r, f, seconds):
        n = int((seconds + release * 0.6) * SR)
        t = np.arange(n) / SR
        k = np.arange(1, max(2, int(6500 / f)) + 1)
        colour = sum(g / np.sqrt(1 + ((k * f - c) / (w + 0.04 * c)) ** 2) for c, w, g in formants) + 0.012
        weights = colour * k ** -0.75
        out = np.zeros(n)
        for _ in range(singers):
            rate, depth = r.uniform(4.7, 5.8), r.uniform(0.0030, 0.0062)
            drift = r.normal(0, 0.0022) + 0.0016 * slow(r, n, 0.8)
            settle = -0.006 * np.exp(-t / 0.09)  # the note is found from just below
            vib = depth * np.clip((t - 0.35) / 0.9, 0, 1) * np.sin(2 * np.pi * rate * t + r.uniform(0, 6.28))
            phase = 2 * np.pi * np.cumsum(f * (1 + drift + settle + vib)) / SR + r.uniform(0, 6.28)
            late = int(r.uniform(0, 0.05) * SR)
            one = harmonics(phase, weights * (1 + 0.15 * r.standard_normal(len(weights)))) * edges(n, attack * r.uniform(.8, 1.25), release) * (1 + 0.06 * slow(r, n, 1.5))
            out[late:] += one[:n - late]
        breath = np.diff(r.standard_normal(n + 1)) * edges(n, 0.1, release)
        return (out / np.sqrt(singers) + air * breath * colour[0]) * 0.17
    return voice


def organ(stops=((1, 1.0), (2, .35)), pipe=(1, .22, .10, .05, .03), attack=0.07, release=0.16, chiff=0.05, celeste=0.0):
    """Ranks of pipes (their pitch, their strength), each with its own spit of air at the start."""
    def voice(r, f, seconds):
        n = int((seconds + release) * SR)
        t = np.arange(n) / SR
        out = np.zeros(n)
        wind = 1 + 0.0004 * slow(r, n, 2.0)
        for foot, g in stops:
            for shift in ((0,) if not celeste else (0, celeste)):
                fr = f * foot * (1 + r.normal(0, 0.0005) + shift)
                w = [p * g * (fr * (i + 1) < 9000) for i, p in enumerate(pipe)]
                a = attack * (1.6 if foot < 1 else 1.0)
                out += harmonics(2 * np.pi * fr * np.cumsum(wind) / SR + r.uniform(0, 6.28), w) * edges(n, a, release)
            m = int(0.09 * SR)
            spit = np.sin(2 * np.pi * f * foot * 2.98 * t[:m]) * r.standard_normal(m) * np.exp(-t[:m] / 0.022)
            out[:m] += chiff * g * spit
        return out * 0.13
    return voice


def plucked(decay=2.6, bright=1.0, gut=True):
    """A harp of gut strings, plucked a little away from the middle."""
    def voice(r, f, seconds):
        n = int(max(1.6, decay * (220 / f) ** 0.35 * 1.6) * SR)
        t = np.arange(n) / SR
        out = np.zeros(n)
        for k in range(1, int(min(22, 8000 / f)) + 1):
            fk = f * k * np.sqrt(1 + 0.00022 * k * k)
            g = abs(np.sin(np.pi * k * 0.37)) / k ** (1.55 / bright)
            life = decay * (220 / f) ** 0.35 / (1 + 0.42 * (k - 1) + (0.10 if gut else 0.03) * k * k * 0.3)
            out += g * np.sin(2 * np.pi * fk * (1 + r.normal(0, .0002)) * t + r.uniform(0, 0.5)) * np.exp(-3.2 * t / life)
        m = int(0.02 * SR)
        out[:m] *= np.linspace(0, 1, m) ** 0.35
        out[:m] += 0.05 * r.standard_normal(m) * np.exp(-np.arange(m) / (0.004 * SR))
        out[-m * 4:] *= np.linspace(1, 0, m * 4)
        return out * 0.30
    return voice


def bell(life=9.0, soft=1.0):
    partials = ((.5, .55, 1.0), (1, .8, .62), (1.183, .45, .50), (1.506, .22, .36), (2, .75, .33), (2.514, .20, .20), (2.662, .16, .19), (3.011, .26, .16), (4.166, .16, .10), (5.433, .08, .07))

    def voice(r, f, seconds):
        n = int(life * SR)
        t = np.arange(n) / SR
        out = np.zeros(n)
        for ratio, g, last in partials:
            for beat in (-1, 1):  # no bell is perfectly round
                out += 0.5 * g * soft ** ratio * np.sin(2 * np.pi * (f * ratio + beat * 0.16 * ratio ** .5) * t + r.uniform(0, 6.28)) * np.exp(-5.5 * t / (life * last))
        m = int(0.006 * SR)
        out[:m] *= np.linspace(0, 1, m)
        out[-SR // 2:] *= np.linspace(1, 0, SR // 2)
        return out * 0.16
    return voice


def viols(players=4, attack=0.42, release=0.55, bright=1900.0):
    def voice(r, f, seconds):
        n = int((seconds + release * 0.6) * SR)
        t = np.arange(n) / SR
        k = np.arange(1, int(min(40, 7000 / f)) + 1)
        fk = k * f
        body = 1 + 0.9 * np.exp(-((fk - 290) / 90) ** 2) + 0.7 * np.exp(-((fk - 560) / 150) ** 2) + 0.4 * np.exp(-((fk - 1150) / 300) ** 2)
        weights = body / k / np.sqrt(1 + (fk / bright) ** 2)
        out = np.zeros(n)
        for _ in range(players):
            vib = r.uniform(.0015, .0032) * np.clip((t - .5) / 1.2, 0, 1) * np.sin(2 * np.pi * r.uniform(4.4, 5.3) * t + r.uniform(0, 6.28))
            phase = 2 * np.pi * np.cumsum(f * (1 + r.normal(0, .0016) + .0009 * slow(r, n, 1.2) + vib)) / SR + r.uniform(0, 6.28)
            bow = 1 + 0.10 * slow(r, n, 2.5)
            out += harmonics(phase, weights * (1 + .12 * r.standard_normal(len(k)))) * edges(n, attack * r.uniform(.8, 1.3), release) * bow
        return out / np.sqrt(players) * 0.12
    return voice


def flute(attack=0.09, release=0.14):
    """A wooden flute: hardly any harmonics, and the breath that makes it sound."""
    def voice(r, f, seconds):
        n = int((seconds + release) * SR)
        t = np.arange(n) / SR
        swell = np.clip((t - .4) / 1.0, 0, 1)
        vib = np.sin(2 * np.pi * 4.9 * t + r.uniform(0, 6.28))
        phase = 2 * np.pi * np.cumsum(f * (1 + .0024 * swell * vib - .008 * np.exp(-t / .03) + .0006 * slow(r, n, 1.5))) / SR
        tone = harmonics(phase, (1, .24, .15, .035, .02, .008)) * (1 + .09 * swell * vib)
        air = r.standard_normal(n)
        spec = np.fft.rfft(air)
        fr = np.fft.rfftfreq(n, 1 / SR)
        spec *= np.exp(-((fr - f * 2) / (f * 1.1)) ** 2) + 0.12 * np.exp(-((fr - 3800) / 1600) ** 2)
        air = np.fft.irfft(spec, n)
        air /= np.sqrt((air ** 2).mean()) + 1e-9
        return (tone + air * (.022 + .10 * np.exp(-t / .05))) * edges(n, attack, release) * 0.16
    return voice


def arpeggio(chords, pattern, step, low=43):
    """Breaks each chord as fingers do: `pattern` counts its tones upwards from the bass."""
    out = []
    for tones, bass, root, beats in chords:
        b = next(x for x in range(low, low + 12) if x % 12 == bass)
        rest = [x for x in range(b + 5, b + 44) if x % 12 in tones]
        ladder = [b] + rest
        for i in range(int(round(beats / step))):
            out.append((ladder[pattern[i % len(pattern)]], step))
    return out


def total(notes):
    return sum(b for _, b in notes)


def check(name, beats, *parts):
    for p in parts:
        assert abs(total(p) - beats) < 1e-6, (name, total(p), beats)


def arch(low=0.6, high=1.0, peak=0.6):
    """Louder towards `peak` of the circle, and the same at its two ends."""
    return lambda x: low + (high - low) * (0.5 + 0.5 * np.cos(2 * np.pi * (x - peak)))


# ── The pieces ────────────────────────────────────────────────────────────────────────────────────────────────
def incense():
    """«Incienso»: voices with closed lips that rise and open slowly, over a held pedal. D minor."""
    top = tune("A4:8 | A4:4 Bb4:4 | C5:8 | G4:4 A4:4 | Bb4:8 | D5:6 C5:2 | A4:8 | G4:6 F4:2 | E4:4 F4:4 | G4:8 | A4:4 E4:4 | F4:4 G4:4")
    chords = harmony("Dm:8 | F:4 Bb:4 | F/A:8 | C:4 F:4 | Gm:8 | Bb:8 | Dm/F:8 | Gm:8 | C/E:4 F:4 | Gm7:8 | A:8 | Bb:4 C:4")
    p = Piece(0.98, 24, 4, phrase=8, yielding=0.05, seed=11)
    alto, tenor, bass = lead(top, chords)
    check("incense", 96, top, alto, tenor, bass)
    hum, open_ = choir("m", 5, 0.9, 1.1), choir("u", 5, 0.9, 1.1)
    for line, pan, g in ((top, -.25, 1.0), (alto, .3, .8), (tenor, -.4, .8), (bass, .15, 1.0)):
        p.play(line, hum, level=g * 0.8, pan=pan, near=.18, legato=.5, jitter=.03)
        p.play(line, open_, level=g * 0.95, pan=-pan, near=.14, legato=.5, jitter=.03, shape=arch(.15, 1, .55))
    p.play([(m - 12 if m - 12 >= 33 else m, b) for m, b in bass], organ(((.5, .5), (1, 1.0)), (1, .12, .04), .5, .7, 0), level=.55, near=.3, legato=.4)
    solo = tune("-:32 | D5:3 E5:1 F5:4 | E5:2 D5:2 C5:2 A4:2 | D5:6 C5:2 | Bb4:4 A4:4 | -:32")
    check("incense", 96, solo)
    p.play(solo, choir("a", 1, .35, .6, .02), level=.75, pan=.1, near=.10, legato=.18, jitter=.01)
    return p, p.space(6.0, 0.95, 4200), 0.066


def psalmist():
    """«El arpa del salmista»: a harp that turns quietly round a melody, with viols far behind. A minor."""
    chords = harmony("Am:6 | Em/G:6 | F:6 | C/E:6 | Dm:6 | Am/C:6 | F:6 | E:6 | Am:6 | G:6 | F:6 | C:6 | Dm:6 | F:6 | Esus:6 | E:6 | "
                     "C:6 | G/B:6 | Am:6 | Em:6 | F:6 | C/E:6 | Dm:6 | E:4 E7:2")
    top = tune("E5:4 D5:2 | B4:6 | C5:4 A4:2 | G4:6 | A4:4 F4:2 | E4:4 C5:2 | A4:4 C5:2 | B4:6 | "
               "E5:4 C5:2 | D5:4 B4:2 | C5:4 A4:2 | G4:4 E4:2 | F4:4 A4:2 | C5:4 A4:2 | B4:4 A4:2 | G#4:6 | "
               "G5:4 E5:2 | D5:4 G4:2 | C5:4 E5:2 | B4:6 | A4:4 C5:2 | G4:4 E4:2 | F4:4 A4:2 | G#4:2 B4:2 D5:2")
    p = Piece(0.60, 24, 6, phrase=4, yielding=0.09, seed=21)
    check("psalmist", 144, top)
    harp = plucked(2.8, .9)
    p.play(arpeggio(chords, (0, 2, 3, 4, 3, 2), 1, 40), harp, level=.62, pan=-.12, near=.75, jitter=.010)
    p.play(top, plucked(3.4, 1.15), level=1.15, pan=.18, near=.8, jitter=.012)
    alto, tenor, bass = lead(top, chords, ((60, 81), (52, 72), (45, 65), (36, 57)))
    pad = viols(4, 1.1, 1.2, 1200)
    for line, pan, g in ((alto, .45, .5), (tenor, -.45, .6), (bass, 0, .75)):
        p.play(line, pad, level=g * .55, pan=pan, near=.12, legato=.6, jitter=.03, shape=arch(.35, 1, .7))
    return p, p.space(3.8, 0.62), 0.058


def cloister():
    """«Claustro»: a round without end. Four voices sing one melody, each a phrase behind the last. E phrygian / A minor."""
    # Every phrase lies over the same four bars, so any of them can sound with any other, for ever.
    one = tune("A4:3 B4:1 | C5:2 B4:1 A4:1 | A4:2 G4:1 F4:1 | E4:4")
    two = tune("E4:2 A4:2 | F4:2 G4:1 A4:1 | D5:2 C5:1 A4:1 | B4:3 -:1")
    three = tune("C5:4 | A4:3 C5:1 | F4:2 A4:2 | G#4:3 -:1")
    four = tune("-:1 C4:1 E4:2 | F4:3 E4:1 | D4:4 | E4:3 -:1")
    theme = one + two + three + four
    p = Piece(0.92, 32, 4, phrase=4, yielding=0.04, seed=31)
    check("cloister", 64, theme)
    ah, oh = choir("a", 4, .28, .45), choir("o", 4, .30, .5)
    parts = ((0, ah, 0, -.35, arch(.45, 1, .30)), (16, oh, 0, .35, arch(.35, 1, .52)), (32, oh, -12, -.15, arch(.55, 1.1, .62)), (48, oh, -12, .2, arch(.4, 1.0, .45)))
    for offset, voice, shift, pan, form in parts:
        line = [(None if m is None else m + shift, b) for m, b in theme]
        for turn in (0, 64):
            p.play(line, voice, offset + turn, 1.0, pan, .13, .025, .16, form)
    ground = harmony("Am:4 | F:4 | Dm:4 | E:4")
    bass = [(next(x for x in range(40, 52) if x % 12 == c[1]), c[3]) for c in ground]
    for turn in range(0, 128, 16):
        p.play([(m, b) for m, b in bass], choir("o", 5, .4, .6), turn, 1.05, 0, .15, .02, .3, arch(.7, 1, .5))
        p.play([(m - 12, b) for m, b in bass], organ(((1, 1.0),), (1, .10, .03), .4, .5, 0), turn, .45, 0, .3, .0, .2)
    return p, p.space(6.2, 1.0, 4600), 0.066


def distant_bells():
    """«Campanas lejanas»: three bells across a valley, a flute, and the evening held by the viols. F lydian."""
    chords = harmony("F:8 | C/E:8 | Dm7:8 | G:8 | F:8 | Am:8 | Bb:8 | C:8 | F:8 | G/F:8 | Em7:8 | Am:8 | Dm7:8 | F:8 | Bb:8 | Csus:4 C:4")
    air = tune("F5:5 -:3 | -:8 | A4:3 C5:1 F5:3 E5:1 | D5:6 B4:2 | C5:8 | -:8 | D5:3 F5:1 D5:2 Bb4:2 | C5:6 -:2 | "
               "A4:3 C5:1 F5:4 | G5:3 F5:1 D5:4 | E5:6 D5:2 | C5:4 A4:4 | F4:2 A4:2 D5:2 C5:2 | A4:8 | Bb4:3 D5:1 F5:3 D5:1 | C5:3 D5:1 E5:4")
    p = Piece(0.82, 32, 4, phrase=8, yielding=0.05, seed=41)
    check("bells", 128, air)
    top = [(c, 8.0) for c in map(midi, "A4 G4 A4 B4 A4 C5 Bb4 G4 A4 B4 B4 C5 A4 A4 F4 G4".split())]
    alto, tenor, bass = lead(top, chords)
    pad = viols(4, 1.5, 1.8, 1300)
    for line, pan, g in ((top, -.3, .55), (alto, .45, .55), (tenor, -.5, .6), (bass, .05, .8)):
        p.play(line, pad, level=g * .75, pan=pan, near=.12, legato=1.0, jitter=.04)
    p.play(air, flute(.11, .2), level=.62, pan=.15, near=.16, legato=.05, jitter=.012)
    # Three and three and three, as at the hour of the Angelus, and then a slow peal of the largest.
    toll = bell(10, .72)
    for start in (8, 48, 88):
        for i in range(3):
            p.put(p.when(start + i * 3), toll(p.r, hz(midi("C5")), 1), -.35, .02, .34)
    for start, name in ((20, "F4"), (60, "F4"), (100, "F4"), (108, "C5"), (116, "A4")):
        p.put(p.when(start), bell(13, .66)(p.r, hz(midi(name)), 1), .3, .02, .40)
    return p, p.space(5.4, 0.95, 4200), 0.056


def sanctuary_lamp():
    """«La lámpara del Sagrario»: one viol keeps watch over the softest stops of the organ. G minor, resting in B flat."""
    top = tune("D5:3 C5:1 Bb4:2 | A4:4 G4:2 | Bb4:3 A4:1 G4:2 | F#4:6 | G4:3 A4:1 Bb4:2 | C5:4 Eb5:2 | D5:3 C5:1 Bb4:2 | A4:6 | "
               "Bb4:3 C5:1 D5:2 | F5:4 Eb5:2 | D5:3 C5:1 Bb4:2 | C5:6 | Eb5:3 D5:1 C5:2 | Bb4:4 G4:2 | A4:3 G4:1 F#4:2 | G4:2 A4:2 C5:2")
    chords = harmony("Gm:6 | D/F#:4 Gm:2 | Eb:4 Cm:2 | D:6 | Gm:4 Gm/Bb:2 | Cm:4 Cm/Eb:2 | Gm/D:4 Gm:2 | D:6 | "
                     "Bb:4 Bb/D:2 | Bb/F:4 Eb:2 | Bb/D:4 Gm:2 | F:6 | Cm/Eb:4 F:2 | Gm:4 Eb:2 | D7:6 | Eb:2 D7:4")
    p = Piece(0.86, 16, 6, phrase=4, yielding=0.09, seed=51)
    check("lamp", 96, top)
    alto, tenor, bass = lead(top, chords)
    soft = organ(((1, 1.0), (2, .16)), (1, .13, .06, .015), .16, .34, .02, celeste=.0021)
    for line, pan, g in ((alto, .3, .55), (tenor, -.3, .6)):
        p.play(line, soft, level=g, pan=pan, near=.28, legato=.10, jitter=.006)
    p.play(bass, organ(((.5, .7), (1, .6)), (1, .10, .03), .2, .4, 0), level=.62, near=.32, legato=.10, jitter=.006)
    # The song first alone, and an octave lower it answers itself.
    low = [(m - 12, b) for m, b in top]
    p.play(low, viols(1, .16, .3, 1500), level=1.35, pan=-.12, near=.30, legato=.10, jitter=.012, shape=arch(.75, 1, .55))
    p.play(top, organ(((1, 1.0),), (1, .05, .10, .01), .12, .3, .02), level=.42, pan=.2, near=.2, legato=.05, shape=arch(.0, 1, .68))
    return p, p.space(5.0, 0.8, 4200), 0.062


def thanks():
    """«Gracias, Señor»: a hymn in four voices that opens like hands. D major."""
    top = tune("F#4:2 G4 A4 | B4:3 A4 | B4:2 C#5:2 | D5:3 A4 | B4:2 A4:2 | G4:3 F#4 | E4:4 | F#4:3 -:1 | "
               "F#4:2 B4:2 | A4:3 F#4 | G4:2 D5:2 | A4:4 | B4:2 C#5 D5 | E5:3 D5 | C#5:2 B4 C#5 | A4:3 -:1 | "
               "F#5:2 E5 D5 | C#5:2 A4:2 | D5:2 B4:2 | A4:3 F#4 | G4:2 B4:2 | F#4:2 E4:2 | G4:2 E4:2 | D4:2 E4:2")
    chords = harmony("D:4 | G:4 | G/B:2 A:2 | D:4 | G:2 D/F#:2 | Em:4 | Asus:2 A:2 | D:4 | "
                     "Bm:4 | F#m:4 | G:4 | D/F#:4 | G:2 A/G:2 | A/C#:2 Bm:2 | A:4 | D:4 | "
                     "Bm:4 | F#m:2 A/C#:2 | D:2 G:2 | D/F#:4 | Em:2 G:2 | D/A:2 A:2 | Em/G:2 A7:2 | Bm:2 A:2")
    p = Piece(0.88, 24, 4, phrase=4, yielding=0.08, seed=61)
    alto, tenor, bass = lead(top, chords)
    check("thanks", 96, top, alto, tenor, bass)
    ah = choir("a", 6, .22, .42)
    for line, pan, g in ((top, -.3, 1.05), (alto, .35, .72), (tenor, -.4, .74), (bass, .2, .95)):
        p.play(line, ah, level=g, pan=pan, near=.16, legato=.12, jitter=.022, shape=arch(.62, 1.05, .72))
        p.play(line, organ(((1, 1.0), (2, .4), (4, .10)), (1, .3, .12, .06, .03), .09, .2, .03), level=g * .34, pan=-pan * .6, near=.25, legato=.04, jitter=.005)
    p.play([(m - 12 if m >= 40 else m, b) for m, b in bass], organ(((1, 1.0),), (1, .25, .08), .14, .3, .01), level=.55, near=.35, legato=.05)
    # In the middle verse a harp goes with them.
    harp = arpeggio(chords, (0, 2, 3, 4, 5, 4, 3, 2), .5, 38)
    p.play(harp, plucked(2.4, 1.0), level=.34, pan=.25, near=.4, jitter=.008, shape=lambda x: 0.12 + 0.88 * np.sin(np.pi * min(1, max(0, (x - .28) / .62))) ** 2)
    for beat, name in ((16, "D5"), (48, "A4"), (76, "D5")):
        p.put(p.when(beat), bell(9, .7)(p.r, hz(midi(name)), 1), .1, .03, .20)
    return p, p.space(4.6, 0.82, 5600), 0.074


def gladness():
    """«Alegría serena»: harp and flute, light on its feet, in three. G major."""
    top = tune("B4:2 A4 | A4:2 D5 | G4:2 B4 | E5:3 | D5:2 B4 | C5:2 E5 | C5 B4 A4 | A4:3 | "
               "B4:2 A4 | A4 D5:2 | E5:2 G5 | F#5:3 | E5:2 C5 | D5:2 B4 | A4:2 C5 | B4:2 -:1 | "
               "G5:2 F#5 | F#5:2 D5 | E5:2 C5 | D5:3 | C5 D5 E5 | G5:2 E5 | E5 D5 C5 | D5:2 A4 | "
               "B4:2 A4 | A4:2 D5 | G4:2 B4 | E5:2 G5 | D5:2 B4 | C5 B4 A4 | G4:2 B4 | A4:2 C5")
    chords = harmony("G:3 | D/F#:3 | Em:3 | C:3 | G/B:3 | C:3 | Am7:3 | D:3 | G:3 | D/F#:3 | Em:3 | Bm:3 | C:3 | G/B:3 | D7:3 | G:3 | "
                     "Em:3 | Bm:3 | C:3 | G:3 | Am:3 | Em:3 | C:3 | D:3 | G:3 | D/F#:3 | Em:3 | C:3 | G/D:3 | D7:3 | Em:3 | D7:3")
    p = Piece(0.74, 32, 3, phrase=8, yielding=0.10, seed=71)
    check("gladness", 96, top)
    p.play(arpeggio(chords, (0, 2, 3, 5, 4, 3), .5, 40), plucked(2.2, 1.12), level=.55, pan=-.2, near=.7, jitter=.008)
    p.play([(m + 12 if m else None, b) for m, b in top], plucked(1.8, 1.0), level=.20, pan=.35, near=.5, jitter=.01, shape=arch(.2, 1, .62))
    p.play(top, flute(), level=.95, pan=.08, near=.34, legato=.0, jitter=.010, shape=arch(.78, 1.0, .62))
    alto, tenor, bass = lead(top, chords)
    pad = viols(4, .55, .8, 1800)
    for line, pan, g in ((alto, .45, .55), (tenor, -.45, .6), (bass, 0, .85)):
        p.play(line, pad, level=g * .62, pan=pan, near=.18, legato=.35, jitter=.02, shape=arch(.4, 1, .68))
    return p, p.space(3.2, 0.55, 7000), 0.066


def morning():
    """«Cántico de la mañana»: the great organ, voices above it, and the bells of a feast. F major."""
    top = tune("C5:2 A4 Bb4 | C5:3 G4 | D5:2 C5 Bb4 | A4:4 | Bb4:2 D5:2 | C5:2 F5:2 | E5:2 D5 E5 | C5:4 | "
               "F5:2 E5 D5 | C5:2 A4:2 | Bb4:2 D5:2 | C5:3 A4 | D5:2 F5:2 | E5:2 C5:2 | D5:2 B4:2 | C5:4 | "
               "C5:2 A4 Bb4 | C5:2 F5:2 | F5:2 D5:2 | C5:3 A4 | Bb4:2 G4:2 | A4:2 F5:2 | G4:2 E4:2 | F4:2 G4 Bb4")
    chords = harmony("F:4 | C/E:4 | Bb/D:4 | F:4 | Gm:2 Bb:2 | F/A:2 Dm:2 | C:4 | F/C:2 C:2 | "
                     "Dm:4 | F/A:4 | Gm:2 Bb:2 | F:4 | Bb:4 | C/E:2 Am:2 | Dm7:2 G:2 | C:4 | "
                     "F:4 | F/A:2 Dm:2 | Bb:4 | F/A:4 | Gm:2 C/E:2 | F:2 Bb/D:2 | C:2 C7:2 | Dm:2 C7:2")
    p = Piece(0.92, 24, 4, phrase=4, yielding=0.08, seed=81)
    alto, tenor, bass = lead(top, chords)
    check("morning", 96, top, alto, tenor, bass)
    great = organ(((1, 1.0), (2, .55), (3, .13), (4, .24)), (1, .42, .20, .12, .07, .04), .06, .16, .05)
    for line, pan, g in ((top, -.12, .9), (alto, .25, .62), (tenor, -.25, .64)):
        p.play(line, great, level=g * .62, pan=pan, near=.30, legato=.0, jitter=.004, shape=arch(.78, 1.0, .8))
    p.play([(m - 12 if m >= 40 else m, b) for m, b in bass], organ(((1, 1.0), (2, .5)), (1, .4, .16, .07), .11, .22, .02), level=.66, near=.36, legato=.0, jitter=.004)
    ah = choir("a", 6, .20, .40)
    for line, pan, g in ((top, .3, 1.0), (alto, -.35, .7), (tenor, .4, .7), (bass, -.2, .8)):
        p.play(line, ah, level=g * .85, pan=pan, near=.14, legato=.10, jitter=.022, shape=lambda x: 0.10 + 0.95 * np.sin(np.pi * min(1, max(0, (x - .26) / .74))) ** 1.2)
    peal = [(60, "F5"), (61, "E5"), (62, "D5"), (63, "C5"), (64, "F4"), (76, "A4"), (78, "C5"), (84, "F5"), (85, "C5"), (86, "D5"), (87, "Bb4")]
    for beat, name in peal:
        p.put(p.when(beat), bell(8, .74)(p.r, hz(midi(name)), 1), .35, .04, .20)
    return p, p.space(4.8, 0.72, 6000), 0.074


PIECES = dict(incense=incense, harp=psalmist, cloister=cloister, bells=distant_bells, lamp=sanctuary_lamp, thanks=thanks, gladness=gladness, morning=morning)


def write(name, sound, rms):
    sound = sound - sound.mean(axis=1, keepdims=True)
    sound *= rms / np.sqrt((sound ** 2).mean())
    top = np.abs(sound).max()
    if top > 0.8:  # rounds the few highest crests instead of lowering everything
        sound = np.where(np.abs(sound) > 0.55, np.sign(sound) * (0.55 + 0.3 * np.tanh((np.abs(sound) - 0.55) / 0.3)), sound)
    pad = int(PAD * SR)
    pcm = (np.clip(np.concatenate([sound[:, -pad:], sound, sound[:, :pad]], axis=1), -1, 1) * 32767).astype("<i2").T.copy()
    OUT.mkdir(parents=True, exist_ok=True)
    with tempfile.TemporaryDirectory() as tmp:
        wav = Path(tmp) / "x.wav"
        with wave.open(str(wav), "wb") as w:
            w.setnchannels(2), w.setsampwidth(2), w.setframerate(SR), w.writeframes(pcm.tobytes())
        subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", str(wav), "-c:a", "libopus", "-b:a", "88k", "-vbr", "on", "-map_metadata", "-1", str(OUT / f"{name}.ogg")], check=True)
    return dict(period=round(sound.shape[1] / SR, 6), peak=round(float(np.abs(sound).max()), 3), kb=(OUT / f"{name}.ogg").stat().st_size // 1024)


if __name__ == "__main__":
    for name in sys.argv[1:] or PIECES:
        piece, sound, rms = PIECES[name]()
        print(name, json.dumps(write(name, sound, rms)), flush=True)
