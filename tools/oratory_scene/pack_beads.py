"""Packs the renders of `beads.py` into `assets/candles/beads.webp`: a row for each piece, a column for each side.

The clear beads become two rows each: their body, which the app stains, and their shine, which it adds over it.

    v/bin/python tools/oratory_scene/pack_beads.py RENDERS
"""
import sys

import numpy as np
from PIL import Image

ROWS = ("small", "large", "crucifix", "medal", "spacer", "knot", "link", "matt", "mattlarge", "plain", "plainlarge")
OUT = "app/src/main/assets/candles/beads.webp"


def read(name, side):
    return np.asarray(Image.open(f"{sys.argv[1]}/{name}-{side}.png").convert("RGBA")).astype(float) / 255


rows = []
for name in ROWS:
    row = []
    for side in range(3):
        p = read(name, side)
        if name.startswith("plain"):
            body = read(name.replace("plain", "matt"), side)
            shine = np.clip(p[..., :3] * p[..., 3:] - body[..., :3] * body[..., 3:], 0, 1)
            a = shine.max(axis=2, keepdims=True)
            p = np.concatenate([shine / np.maximum(a, 1e-4), a], axis=2)
        row.append(p)
    rows.append(np.concatenate(row, axis=1))
sheet = Image.fromarray((np.concatenate(rows) * 255 + .5).astype(np.uint8), "RGBA")
sheet.save(OUT, quality=88, method=6, alpha_quality=95)
print(sheet.size)
