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
PALE = (1, 4, 5)  # white wax shows the least speck of colour
GLASS = (6, 9)  # what stands behind them is seen through their dark parts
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


def clean(rgb, mask, r=9):
    """Path tracing leaves faint specks of colour in the wax: the light stays as it is and the hue is smoothed."""
    v = rgb.astype(np.float32)
    light = v @ np.array([.299, .587, .114], np.float32)
    hue = (v + 2) / (light[..., None] + 2)
    weight = mask * np.minimum(light, 60) + 1e-3
    smoothed = lambda w: np.dstack([blur(hue[..., c] * w, r) / blur(w, r) for c in range(3)])
    # Not where the hue really changes: a cross, an edge, a reflection. Nor does that colour spill round it.
    differs = lambda even: smooth((np.abs(np.dstack([blur(hue[..., c] - even[..., c], 2) for c in range(3)])).max(-1) - .13) / .12)
    even = smoothed(weight * (1 - .999 * differs(smoothed(weight))))
    real = differs(even)[..., None]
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
    looks = {n: clean(np.asarray(Image.open(src / f"{kind}-{n}.png").convert("RGB").crop(box)), mask, 26 if kind in PALE else 9) for n in ("off", "l", "r")}
    body = through = mask
    if kind in GLASS:
        # Path-traced before black: what the glass itself sends to the eye stays, and the rest lets the room through.
        bright = blur(np.maximum(looks["l"], looks["r"]).max(-1), 2)
        solid = smooth(bright / 105)
        # The app lays two or three of these pictures one on another, so each one hides less than the glass does.
        body, through = mask * (.3 + .7 * solid), mask * (.2 + .8 * solid)
        alpha = np.maximum(through, table)
    for name in ("off", "l", "r"):
        rgb = np.round(looks[name])
        if kind in PUDDLE:
            # The body shades its own puddle and leaves it only the blue of the window: give it back a little of the wax.
            warm = smooth((y - PUDDLE[kind] + 5) / 9)[..., None] * smooth((mask - .3) / .5)[..., None]
            rgb = np.clip(rgb * (1 + warm * (np.array([1.08, 1.0, .84] if name == "off" else [1.42, 1.24, .88]) - 1)), 0, 255)
        if name != "off":  # the wood returns the colour of the flame
            rgb = rgb * (1 - (1 - mask[..., None]) * np.array([0, .12, .34]))
        else:
            rgb = rgb * DIM  # put out, the room is darker than the studio light that shows its shape
        if kind in GLASS:
            rgb = np.clip(rgb * (1 + mask * (1 / np.maximum(alpha, .2) - 1))[..., None], 0, 255)
        rgb = np.where(alpha[..., None] < 1 / 255, 0, rgb)
        Image.fromarray(np.dstack([rgb, np.round(alpha * 255)]).astype(np.uint8)).save(out / f"{kind}-{name}.webp", quality=86, method=6, alpha_quality=100)
    for name, rgb in (("off", looks["off"] * DIM), ("on", (looks["l"] + looks["r"]) / 2)):
        a = Image.fromarray(np.dstack([np.minimum(rgb * mask[..., None], body[..., None] * 255), body * 255]).round().astype(np.uint8), "RGBA").resize((round((RIGHT - LEFT) * 1.2), round((BOTTOM - TOP) * 1.2)), Image.LANCZOS)
        small = np.asarray(a, np.float32)
        small[..., :3] = np.where(small[..., 3:] > 0, small[..., :3] * 255 / np.maximum(small[..., 3:], 1), 0)
        Image.fromarray(np.clip(small, 0, 255).astype(np.uint8)).save(out / f"{kind}-s-{name}.webp", quality=84, method=6)
    ys, xs = np.nonzero(mask > .5)
    print(kind, "frame", round(xs.min() / k + LEFT), round(ys.min() / k + TOP), round(xs.max() / k + LEFT), round(ys.max() / k + TOP),
          sum(f.stat().st_size for f in out.glob(f"{kind}-*.webp")) // 1024, "KB")


for kind in range(10):
    if (src / f"{kind}-mask.png").exists():
        pack(kind)
