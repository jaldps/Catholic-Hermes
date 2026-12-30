"""Listens with numbers to the pieces of tools/oratory_scene/music.py, as the app loops them (numpy and ffmpeg).

For each: how exactly what follows the end repeats the beginning (the piece is a circle, so it should be the same sound but
for the codec), the jump at the seam against the largest anywhere else, its level, its crests and the longest near silence.
"""
import re
import subprocess
import sys
from pathlib import Path

import numpy as np

ROOT = Path(__file__).resolve().parents[1] / "app/src/main/assets/oratory"
SR = 48000
table = dict(re.findall(r"(\w+):\{file:'(sound/\w+\.\w+)',offset:2", (ROOT / "audio.js").read_text()))
period = {k: float(re.search(rf"\b{k}:\{{file:.*?period:([\d.]+)", (ROOT / "audio.js").read_text())[1]) for k in table}
fades = {k: float(re.search(rf"\b{k}:\{{file:.*?fade:([\d.]+)", (ROOT / "audio.js").read_text())[1]) for k in table}
bad = 0


for name in sys.argv[1:] or [k for k in table if k not in ("embers",)]:
    raw = subprocess.run(["ffmpeg", "-loglevel", "error", "-i", str(ROOT / table[name]), "-f", "f32le", "-ac", "2", "-ar", str(SR), "-"], capture_output=True, check=True).stdout
    x = np.frombuffer(raw, "<f4").reshape(-1, 2).astype(float)
    off, n, fade = 2 * SR, round(period[name] * SR), round(fades[name] * SR)
    assert len(x) >= off + n, (name, len(x) / SR, period[name])
    loop = x[off:off + n].copy()
    w = np.linspace(0, 1, fade)[:, None]
    loop[-fade:] = loop[-fade:] * (1 - w) + x[off - fade:off] * w
    twice = np.concatenate([loop[-3 * SR:], loop[:3 * SR]]).mean(1)
    mono = loop.mean(1)
    m = round(1.4 * SR)
    first, again = x[off:off + m], x[off + n:off + n + m]
    same = 10 * np.log10((first ** 2).sum() / ((first - again) ** 2).sum())
    jump = abs(twice[3 * SR] - twice[3 * SR - 1]) / np.abs(np.diff(mono)).max()
    level = np.sqrt((mono[:n // 2400 * 2400].reshape(-1, 2400) ** 2).mean(1))
    rms = 20 * np.log10(np.sqrt((loop ** 2).mean()))
    quiet = level < level.mean() * .08
    run = max((len(r) for r in "".join("1" if q else "0" for q in quiet).split("0")), default=0) * .05
    ok = same > 12 and jump < 1 and np.abs(x).max() < .99 and run < 2.5
    bad += not ok
    print(f"{name:9s} {period[name]:7.2f} s  level {rms:6.1f} dB  crest {np.abs(x).max():.2f}  repeats to {same:4.1f} dB  jump {jump:.3f}  quiet {run:.1f} s  {'ok' if ok else 'BAD'}")
sys.exit(bad)
