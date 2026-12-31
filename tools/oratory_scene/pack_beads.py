"""Packs the renders of `beads.py` into `assets/beads/<piece>.webp`: the four pictures of each piece side by side, with
the flame below, half aside and far aside, and by day.

The clear beads come out as two files: their body, which the app stains, and their shine, which it adds over it.

    v/bin/python tools/oratory_scene/pack_beads.py RENDERS
"""
import glob
import os
import sys

import numpy as np
from PIL import Image

CELL, DAY, OUT = 160, 3, "app/src/main/assets/beads"


def read(name, side):
    im = Image.open(f"{sys.argv[1]}/{name}-{side}.png").convert("RGBA").convert("RGBa").resize((CELL, CELL), Image.LANCZOS)
    p = np.asarray(im.convert("RGBA")).astype(float) / 255
    c = p[..., :3]
    if side == DAY and ("pearl" in name or "clear" in name or "matt" in name):
        c = np.clip(c * 1.13 - .01, 0, 1)
        if "pearl" in name:  # nacre keeps its colour by day
            c = np.clip(c.mean(axis=2, keepdims=True) + (c - c.mean(axis=2, keepdims=True)) * 1.35, 0, 1)
    if name.startswith(("medalblue", "medalsea")):  # royal blue, as fired enamel is
        blue = np.clip((c[..., 2:] - c[..., :1]) / np.maximum(c[..., 2:], .02) * 3.2, 0, 1)
        c = c * (1 - blue) + c * np.array([.30, .42, .95] if side == DAY else [.45, .60, 1.15]) * blue
    return np.concatenate([np.clip(c, 0, 1), p[..., 3:]], axis=2)


def save(name, cells):
    sheet = Image.fromarray((np.concatenate(cells, axis=1) * 255 + .5).astype(np.uint8), "RGBA")
    sheet.save(f"{OUT}/{name}.webp", quality=88, method=6, alpha_quality=95)


os.makedirs(OUT, exist_ok=True)
names = sorted({os.path.basename(p).rsplit("-", 1)[0] for p in glob.glob(f"{sys.argv[1]}/*.png")})
for name in names:
    if name.endswith("clear"):
        continue
    if not name.endswith("matt"):
        save(name, [read(name, side) for side in range(4)])
        continue
    big = name[:-4]
    save(big + "clear", [read(name, side) for side in range(4)])
    shines = []
    for side in range(4):
        p, body = read(big + "clear", side), read(name, side)
        shine = np.clip(p[..., :3] * p[..., 3:] - body[..., :3] * body[..., 3:], 0, 1)
        a = shine.max(axis=2, keepdims=True)
        shines.append(np.concatenate([shine / np.maximum(a, 1e-4), a], axis=2))
    save(big + "shine", shines)
print(len(names), sum(os.path.getsize(p) for p in glob.glob(f"{OUT}/*.webp")))
