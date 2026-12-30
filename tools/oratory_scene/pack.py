"""Turns the renders of candles.py into the pictures of the app: assets/candles/<kind>-{off,l,r}.webp, all in one frame.

    v/bin/python tools/oratory_scene/pack.py OUT

`off` is the candle unlit; `l` and `r`, lit by a flame that leans to each side, which are laid over it with the strength
of the living flame. The wood it stands on fades away softly. <kind>-s-{off,on}.webp are the candle alone, small, for
the header.
"""
import sys
from pathlib import Path

import numpy as np
from PIL import Image

LEFT, TOP, RIGHT, BOTTOM = -170, -96, 170, 276  # units, from the foot of the flame
W, FOOT = 380, 294
STANDS = {3: 84, 6: 150, 8: 58, 9: 84}  # how far below the flame's foot each one stands
MIDDLE = {8: 62}
DIM = .66
PUDDLE = {1: 180}  # where the wax spilt round the foot begins
src, out = Path(sys.argv[1]), Path(__file__).resolve().parents[2] / "app/src/main/assets/candles"


def smooth(x):
    x = np.clip(x, 0, 1)
    return x * x * (3 - 2 * x)


def blur(x, r=9):
    k = np.exp(-(np.arange(-3 * r, 3 * r + 1) / r) ** 2 / 2)
    for axis in (0, 1):
        x = np.apply_along_axis(np.convolve, axis, x, k / k.sum(), "same")
    return x


def clean(rgb, mask):
    """Path tracing leaves faint specks of colour in the wax: the light stays as it is and the hue is smoothed."""
    v = rgb.astype(np.float32)
    light = v @ np.array([.299, .587, .114], np.float32)
    hue = (v + 2) / (light[..., None] + 2)
    weight = mask * np.minimum(light, 60) + 1e-3
    even = np.dstack([blur(hue[..., c] * weight) / blur(weight) for c in range(3)])
    # Not where the hue really changes: a cross, an edge, a reflection.
    real = smooth((np.abs(hue - even).max(-1) - .22) / .25)[..., None]
    return np.clip((even * (1 - real) + hue * real) * (light[..., None] + 2) - 2, 0, 255)


def pack(kind):
    off = Image.open(src / f"{kind}-off.png").convert("RGB")
    k = off.width / W
    box = tuple(round(v * k) for v in (W / 2 + LEFT, FOOT + TOP, W / 2 + RIGHT, FOOT + BOTTOM))
    mask = np.asarray(Image.open(src / f"{kind}-mask.png").getchannel("A").crop(box), np.float32) / 255
    y, x = np.mgrid[0:mask.shape[0], 0:mask.shape[1]]
    x, y = x / k + LEFT, y / k + TOP
    base = STANDS.get(kind, 192)
    # The table: an oval of light round its foot, longer towards the eye, where the reflections fall.
    dx, dy = x - MIDDLE.get(kind, 0) * .5, y - base
    far = np.hypot(dx / 165, np.where(dy < 0, dy / 52, dy / (128 if base < 160 else 84)))
    table = smooth((1 - far) / .75) * .94
    # Nothing reaches the edge of the frame.
    table *= smooth((RIGHT - np.abs(x)) / 34) * smooth((BOTTOM - y) / 26)
    alpha = np.maximum(mask, table)
    for name in ("off", "l", "r"):
        rgb = np.round(clean(np.asarray(Image.open(src / f"{kind}-{name}.png").convert("RGB").crop(box)), mask))
        if kind in PUDDLE:
            # The body shades its own puddle and leaves it only the blue of the window: give it back a little of the wax.
            warm = smooth((y - PUDDLE[kind] + 5) / 9)[..., None] * smooth((mask - .3) / .5)[..., None]
            rgb = np.clip(rgb * (1 + warm * (np.array([1.08, 1.0, .84] if name == "off" else [1.42, 1.24, .88]) - 1)), 0, 255)
        if name == "off":
            rgb = rgb * DIM  # put out, the room is darker than the studio light that shows its shape
        rgb = np.where(alpha[..., None] < 1 / 255, 0, rgb)
        Image.fromarray(np.dstack([rgb, np.round(alpha * 255)]).astype(np.uint8)).save(out / f"{kind}-{name}.webp", quality=86, method=6, alpha_quality=100)
    lit = (np.asarray(Image.open(src / f"{kind}-l.png").convert("RGB").crop(box), np.float32) + np.asarray(Image.open(src / f"{kind}-r.png").convert("RGB").crop(box), np.float32)) / 2
    for name, rgb in (("off", np.asarray(off.crop(box), np.float32) * DIM), ("on", lit)):
        a = Image.fromarray(np.dstack([rgb * mask[..., None], mask * 255]).round().astype(np.uint8), "RGBA").resize((round((RIGHT - LEFT) * 1.2), round((BOTTOM - TOP) * 1.2)), Image.LANCZOS)
        small = np.asarray(a, np.float32)
        small[..., :3] = np.where(small[..., 3:] > 0, small[..., :3] * 255 / np.maximum(small[..., 3:], 1), 0)
        Image.fromarray(np.clip(small, 0, 255).astype(np.uint8)).save(out / f"{kind}-s-{name}.webp", quality=84, method=6)
    ys, xs = np.nonzero(mask > .5)
    print(kind, "frame", round(xs.min() / k + LEFT), round(ys.min() / k + TOP), round(xs.max() / k + LEFT), round(ys.max() / k + TOP),
          sum(f.stat().st_size for f in out.glob(f"{kind}-*.webp")) // 1024, "KB")


for kind in range(10):
    if (src / f"{kind}-mask.png").exists():
        pack(kind)
