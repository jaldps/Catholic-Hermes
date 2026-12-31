"""The two faces of the Miraculous Medal, as heights: the traditional design of 1832, drawn here line by line.

Each face is a sheet of heights over an oval of 21.8 × 30 units and a mask of its plain field, which `beads.py` turns
into struck metal, plain or with enamel in the field. Run by itself it leaves a quick shaded proof:

    v/bin/python tools/oratory_scene/medal.py PROOF.png
"""
import math
import os
import sys

import numpy as np
from PIL import Image, ImageDraw, ImageFont
from scipy import ndimage

A, B = 10.9, 15.0           # the edge
IA, IB = 8.75, 12.7         # where the band of the legend ends and the field begins
S = 40                      # points to a unit while drawing
FONT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "../../app/src/main/res/font/plusjakarta_semibold.ttf")
W, H = int(2 * A * S) + 1, int(2 * B * S) + 1
Z, X = np.meshgrid(np.linspace(B, -B, H), np.linspace(-A, A, W), indexing="ij")


def px(p):
    return [((x + A) * S, (B - z) * S) for x, z in p]


def smooth(points, closed=True, n=14):
    """A Catmull-Rom curve through the points."""
    p = list(points)
    p = [p[-1]] + p + p[:2] if closed else [p[0]] + p + [p[-1]]
    out = []
    for i in range(1, len(p) - 2):
        for k in range(n):
            t = k / n
            out.append(tuple(.5 * (2 * p[i][c] + (p[i + 1][c] - p[i - 1][c]) * t + (2 * p[i - 1][c] - 5 * p[i][c] + 4 * p[i + 1][c] - p[i + 2][c]) * t * t
                                   + (3 * p[i][c] - p[i - 1][c] - 3 * p[i + 1][c] + p[i + 2][c]) * t ** 3) for c in (0, 1)))
    return out if closed else out + [p[-2]]


def filled(points):
    m = Image.new("L", (W, H), 0)
    ImageDraw.Draw(m).polygon(px(points), fill=255)
    return np.asarray(m) > 127


def both(points):
    """From the points of the right side, top to bottom, the whole figure."""
    return points + [(-x, z) for x, z in reversed(points)]


def swell(mask, high, round_):
    """[high] in the middle, coming down roundly over [round_] units at the edge."""
    d = np.clip(ndimage.distance_transform_edt(mask) / S / round_, 0, 1)
    return high * np.sqrt(1 - (1 - d) ** 2) * mask


def lines(paths, wide, soft):
    m = Image.new("L", (W, H), 0)
    d = ImageDraw.Draw(m)
    for p in paths:
        d.line(px(p), fill=255, width=max(1, int(wide * S)), joint="curve")
    return ndimage.gaussian_filter(np.asarray(m).astype(float) / 255, soft * S)


def rope(path, r0, r1, high):
    """A rounded limb along a path, from one thickness to another."""
    h = np.zeros((H, W))
    p = smooth(path, False, 24 if len(path) > 12 else 64)
    for i, (x, z) in enumerate(p):
        r = r0 + (r1 - r0) * i / (len(p) - 1)
        x0, x1 = int((x - r + A) * S), int((x + r + A) * S) + 2
        z0, z1 = int((B - z - r) * S), int((B - z + r) * S) + 2
        s = np.s_[max(z0, 0):max(z1, 0), max(x0, 0):max(x1, 0)]
        q = 1 - ((X[s] - x) ** 2 + (Z[s] - z) ** 2) / r ** 2
        h[s] = np.maximum(h[s], high * np.sqrt(np.clip(q, 0, 1)))
    return h


def pleats(paths, high, r0=.07, r1=.30, side=1.0):
    """Folds of cloth: each a ridge that opens as it falls, with the hollow beside it."""
    h = np.zeros((H, W))
    for p in paths:
        h += rope(p, r0, r1, high)
        h -= .85 * rope([(x + side * (r0 + (r1 - r0) * i / (len(p) - 1)) * 1.55, z) for i, (x, z) in enumerate(p)], r0 * .8, r1 * .75, high)
    return ndimage.gaussian_filter(h, .055 * S)


def dome(x, z, a, b, high):
    return high * np.sqrt(np.clip(1 - ((X - x) / a) ** 2 - ((Z - z) / b) ** 2, 0, 1))


def star(x, z, r, high, points=6, turn=0.0):
    p = [((r if i % 2 == 0 else r * .40) * math.sin(math.pi * i / points + turn) + x, (r if i % 2 == 0 else r * .40) * math.cos(math.pi * i / points + turn) + z) for i in range(2 * points)]
    m = filled(p)
    d = np.clip(ndimage.distance_transform_edt(m) / S / (r * .42), 0, 1)
    return high * d * m


def oval(a, b):
    return (X / a) ** 2 + (Z / b) ** 2


def letters(text, a, b, start, end, size, high):
    """[text] along an oval, clockwise between two angles (degrees, from the right, up), feet toward the middle."""
    f = ImageFont.truetype(FONT, int(size * S * 1.38))
    t = np.linspace(math.radians(start), math.radians(end), 2400)
    x, z = a * np.cos(t), b * np.sin(t)
    run = np.concatenate([[0], np.cumsum(np.hypot(np.diff(x), np.diff(z)))])
    wide = [f.getlength(c) / S + size * .16 for c in text]
    room = run[-1] / sum(wide)
    sheet, at = np.zeros((H, W)), 0.0
    for c, w in zip(text, wide):
        s = (at + w / 2) * room
        at += w
        if c == " ":
            continue
        k = min(int(np.searchsorted(run, s)), len(t) - 2)
        turn = math.degrees(math.atan2(z[k + 1] - z[k], x[k + 1] - x[k]))
        n = int(size * S * 3)
        g = Image.new("L", (n, n), 0)
        ImageDraw.Draw(g).text((n / 2, n / 2), c, font=f, fill=255, anchor="mm")
        g = np.asarray(g.rotate(turn, resample=Image.BICUBIC)).astype(float) / 255
        cx, cz = int((x[k] + A) * S - n / 2), int((B - z[k]) * S - n / 2)
        x0, z0 = max(cx, 0), max(cz, 0)
        x1, z1 = min(cx + n, W), min(cz + n, H)
        sheet[z0:z1, x0:x1] = np.maximum(sheet[z0:z1, x0:x1], g[z0 - cz:z1 - cz, x0 - cx:x1 - cx])
    return high * ndimage.gaussian_filter(sheet, .035 * S)


def ground():
    """The raised edge, the band inside it and the field, a little sunk."""
    e, i = oval(A, B), oval(IA, IB)
    h = np.where(i > 1, .55, 0.0)
    h += .75 * np.exp(-((np.sqrt(e) - .962) / .022) ** 2) + .30 * np.exp(-((np.sqrt(i) - 1.0) / .017) ** 2)
    return h, i < .985


def grit(seed, fine, high):
    return high * ndimage.gaussian_filter(np.random.default_rng(seed).normal(size=(H, W)), fine * S) * (fine * S * 3.5)


def front():
    h, field = ground()
    band = ~field
    h += letters("O MARIE CONÇUE SANS PÉCHÉ PRIEZ POUR NOUS QUI AVONS RECOURS À VOUS", 9.62, 13.62, 236, -56, .98, .42) * band
    plain = field.copy()
    f = np.zeros((H, W))

    def put(layer):
        nonlocal f
        f = np.maximum(f, layer)

    # The rays from her hands, to the edge of the field.
    for side in (-1, 1):
        for k in range(9):
            a = math.radians(-82 + k * 9.2)
            x0, z0 = side * 4.35, .1
            far = 10.0
            d = (side * math.cos(a), math.sin(a))
            n = (-d[1], d[0])
            w = .17 if k % 2 == 0 else .10
            m = filled([(x0 + d[0] * .5, z0 + d[1] * .5), (x0 + d[0] * far + n[0] * w, z0 + d[1] * far + n[1] * w), (x0 + d[0] * far - n[0] * w, z0 + d[1] * far - n[1] * w)])
            put(ndimage.gaussian_filter(m * .30, .03 * S))
    # The globe, the year and the serpent.
    globe = dome(0, -15.4, 6.6, 5.9, 1.5)
    put(globe)
    # The mantle: it falls from the shoulders over the arms and opens to both sides.
    mantle = smooth(both([(0, 9.7), (1.0, 9.5), (1.5, 8.6), (1.55, 7.4), (2.25, 6.2), (3.15, 5.0), (3.75, 3.2), (4.35, 1.4), (4.75, .5), (4.3, -.7), (4.75, -2.4), (4.35, -3.7), (4.85, -5.3), (4.3, -6.6), (4.55, -8.0), (3.5, -8.7), (2.6, -8.3), (1.6, -9.3), (0, -9.5)]))
    m = filled(mantle)
    cloth = swell(m, .95, .8)
    for q in (-1, 1):
        cloth += pleats([[(q * x0, 3.6), (q * (x0 + .30), .4), (q * (x0 + .12), -3.4), (q * (x0 + dx), -8.6)] for x0, dx in ((2.3, .2), (2.95, .42), (3.55, .55))], .50, .06, .27, q) * m
    hem = [smooth([(s * 4.45, .2), (s * 3.75, -1.0), (s * 4.55, -2.5), (s * 3.8, -3.8), (s * 4.6, -5.3), (s * 3.75, -6.6), (s * 4.4, -8.0)], False) for s in (-1, 1)]
    cloth += .75 * lines(hem, .16, .08) * m
    put(cloth)
    # The robe: girdled, one knee forward, its folds going down from it.
    robe = smooth(both([(0, 6.5), (1.35, 6.2), (1.95, 5.2), (1.75, 4.0), (1.42, 2.75), (1.75, 1.2), (2.25, -1.6), (2.35, -5.0), (2.85, -8.9), (1.5, -9.7), (0, -9.5)]))
    m = filled(robe)
    body = swell(m, 1.75, 1.7)
    body += ndimage.gaussian_filter(dome(-.80, -2.8, 1.05, 3.2, .55) + dome(0, 4.6, 1.5, 1.5, .22), .18 * S)
    body += pleats([[(.95, 2.2), (1.35, -1), (1.30, -5), (1.75, -9.4)], [(.35, 2.2), (.72, -1), (.55, -5), (.95, -9.5)], [(-.15, 2.2), (.12, -1.5), (.0, -5.5), (.15, -9.6)],
                    [(1.35, 1.6), (1.92, -2), (1.92, -6), (2.45, -9.1)]], .55) * m
    body += pleats([[(-.7, 2.1), (-1.75, -1.4), (-1.75, -5.5), (-2.15, -9.2)], [(-.6, -3.9), (-1.0, -6.4), (-1.3, -9.4)], [(-.25, .6), (-.32, -4), (-.55, -9.5)]], .48, .05, .28, -1) * m
    body += pleats([[(1.0, 6.0), (.62, 4.7), (.55, 3.0)], [(.35, 5.7), (.22, 4.5), (.18, 3.0)]], .26, .10, .08) * m + pleats([[(-1.0, 6.0), (-.62, 4.7), (-.55, 3.0)], [(-.35, 5.7), (-.22, 4.5), (-.18, 3.0)]], .26, .10, .08, -1) * m
    body += (.45 * lines([smooth([(-1.5, 2.85), (0, 2.62), (1.5, 2.85)], False)], .34, .06) - .45 * lines([smooth([(-1.5, 2.45), (0, 2.22), (1.5, 2.45)], False)], .12, .06)) * m
    put(body)
    # Arms, their wide sleeves and the open hands.
    for s in (-1, 1):
        arm = rope([(s * 1.75, 5.3), (s * 2.75, 3.4), (s * 3.6, 1.7), (s * 4.0, 1.0)], 1.0, .98, 1.75)
        arm += pleats([[(s * (1.75 + k * .50), 4.9 - k * 1.0), (s * (2.45 + k * .46), 4.0 - k * 1.0), (s * (2.95 + k * .40), 2.7 - k * .9)] for k in range(3)], .36, .07, .19, s) * (arm > .1)
        put(arm)
        put(rope([(s * 3.95, 1.1), (s * 4.45, .45)], .42, .46, 1.45))
        for k, a in enumerate((-78, -58, -38, -16)):
            a = math.radians(a)
            put(rope([(s * 4.45, .4), (s * (4.45 + .95 * math.cos(a)), .4 + .95 * math.sin(a))], .17, .11, 1.15))
        put(rope([(s * 4.35, .6), (s * 4.95, .75)], .15, .10, 1.2))
    # Veil, hair and face.
    veil = filled(smooth(both([(0, 9.95), (.95, 9.7), (1.45, 8.8), (1.5, 7.5), (2.0, 6.3), (1.2, 5.9), (.75, 6.4), (0, 6.3)])))
    cover = swell(veil, 1.7, .75)
    fall = [smooth([(s * .85, 9.2), (s * 1.18, 8.0), (s * 1.2, 6.9), (s * 1.6, 6.2)], False) for s in (-1, 1)]
    cover += (.35 * lines(fall, .13, .06) - .4 * lines([[(x * .84, z) for x, z in p] for p in fall], .12, .06)) * veil
    put(cover)
    put(rope([(0, 7.3), (0, 6.35)], .46, .52, 1.75))
    put(ndimage.gaussian_filter(filled(smooth(both([(0, 6.75), (.75, 6.7), (1.15, 6.25), (.7, 5.95), (0, 5.75)]))) * 1.95, .10 * S))
    hair = dome(0, 8.42, 1.02, 1.20, 2.15)
    hair -= .25 * lines([smooth([(s * .12, 9.45), (s * .6, 9.0), (s * .82, 8.2)], False) for s in (-1, 1)] + [[(0, 9.6), (0, 9.0)]], .06, .03) * (hair > 0)
    put(hair)
    jaw = np.where(Z < 8.1, 1 - .20 * np.clip((8.1 - Z) / 1.0, 0, 1) ** 2, 1.0)
    face = 2.45 * np.sqrt(np.clip(1 - (X / (.80 * jaw)) ** 2 - ((Z - 8.12) / 1.0) ** 2, 0, 1))
    face += .22 * lines([[(0, 8.45), (0, 7.95)]], .10, .05) + .12 * lines([[(-.14, 7.55), (.14, 7.55)]], .09, .035) + .10 * lines([[(-.42, 8.52), (-.16, 8.52)], [(.16, 8.52), (.42, 8.52)]], .07, .04)
    face -= .30 * lines([[(-.38, 8.33), (-.18, 8.32)], [(.18, 8.32), (.38, 8.33)]], .10, .045) + .13 * lines([[(-.16, 7.66), (.16, 7.66)]], .05, .03)
    put(face * (face > .3))
    put(rope([(-1.9, -9.6), (-.9, -9.25), (.3, -9.75), (1.3, -9.3), (2.2, -9.8), (3.0, -9.5)], .20, .30, 1.95))
    put(rope([(-1.9, -9.6), (-2.7, -10.0), (-2.2, -10.4)], .20, .07, 1.75))
    for s in (-1, 1):
        put(dome(s * .62, -9.55, .38, .55, 2.1))
    f = f * field
    d = Image.new("L", (W, H), 0)
    ImageDraw.Draw(d).text(px([(0, -11.35)])[0], "1830", font=ImageFont.truetype(FONT, int(1.45 * S)), fill=255, anchor="mm")
    f += .32 * ndimage.gaussian_filter(np.asarray(d).astype(float) / 255, .03 * S) * field
    for i in range(12):
        a = math.radians(-26 + i * 232 / 11)
        put(star(3.25 * math.cos(a), 8.35 + 3.05 * math.sin(a), .52, .75))
    f *= field
    plain &= f < .06
    return h + f + grit(3, .10, .012) * plain, plain


def back():
    h, field = ground()
    # A string of grains in place of the legend.
    n = 84
    t = np.linspace(0, 2 * math.pi, 6000)
    run = np.concatenate([[0], np.cumsum(np.hypot(np.diff(9.55 * np.cos(t)), np.diff(13.55 * np.sin(t))))])
    for k in range(n):
        a = t[int(np.searchsorted(run, run[-1] * k / n))]
        h = np.maximum(h, .55 * (oval(IA, IB) > 1) + dome(9.55 * math.cos(a), 13.55 * math.sin(a), .40, .40, .62))
    wide = field | (oval(9.0, 13.0) < 1)
    f = np.zeros((H, W))

    def bar(points, high, hatch=0.0):
        """A flat band with a raised edge, hatched inside as the engravers did."""
        nonlocal f
        m = filled(points)
        d = ndimage.distance_transform_edt(m) / S
        q = high * np.clip(d / .07, 0, 1) - .22 * np.clip((d - .17) / .05, 0, 1)
        if hatch:
            q += .13 * np.clip((d - .22) / .05, 0, 1) * (np.sin((X * math.cos(hatch) + Z * math.sin(hatch)) * 2 * math.pi / .34) > 0)
        f = np.where(m, np.maximum(q, 0) + np.where(f > high, f, 0) * 0, f)

    # The bar, the M over it, and the cross that stands on both.
    bar([(-5.6, 2.55), (5.6, 2.55), (5.6, 1.45), (-5.6, 1.45)], .75, .8)
    for s in (-1, 1):
        bar([(s * 4.85, 4.95), (s * 3.55, 4.95), (s * 3.75, -3.0), (s * 5.05, -3.0)], .95, .8 * s)
        bar([(s * 4.55, 4.95), (s * 3.15, 4.95), (s * -.55, -2.9), (s * .55, -2.9)], 1.05, -.8 * s)
        bar([(s * 3.1, -2.9), (s * 5.65, -2.9), (s * 5.65, -3.35), (s * 3.1, -3.35)], .9)
        bar([(s * 2.9, 5.35), (s * 5.35, 5.35), (s * 5.35, 4.9), (s * 2.9, 4.9)], .9)
    bar([(-.68, 11.0), (.68, 11.0), (.68, 8.75), (3.55, 8.75), (3.55, 7.45), (.68, 7.45), (.68, 2.5), (-.68, 2.5), (-.68, 7.45), (-3.55, 7.45), (-3.55, 8.75), (-.68, 8.75)], 1.2, .8)
    bar([(-1.5, 2.75), (1.5, 2.75), (1.5, 2.2), (-1.5, 2.2)], 1.1)
    # The heart crowned with thorns and the heart the sword goes through, both alight.
    for s in (-1, 1):
        cx, cz = s * 2.75, -6.75
        heart = [(cx + 1.62 * math.sin(t) ** 3, cz + .118 * (13 * math.cos(t) - 5 * math.cos(2 * t) - 2 * math.cos(3 * t) - math.cos(4 * t))) for t in np.linspace(0, 2 * math.pi, 90, endpoint=False)]
        q = swell(filled(heart), 1.5, 1.15)
        for dx, dz, r in ((-.62, 1.35, .26), (-.2, 1.75, .30), (.25, 1.85, .28), (.66, 1.35, .24)):
            f = np.maximum(f, rope([(cx + dx * .55, cz + 1.0), (cx + dx * 1.15, cz + .6 + dz * .55), (cx + dx * .85, cz + .85 + dz * .75)], r, .07, 1.0))
        f = np.maximum(f, q)
        if s < 0:
            for k in range(2):
                ring = [(cx + 1.55 * math.cos(a), cz + .10 + .26 * math.sin(a * 3 + k * math.pi) - .18 * math.sin(a)) for a in np.linspace(math.pi, 2 * math.pi, 24)]
                f = np.maximum(f, rope(ring, .13, .13, 1.85))
            for a in (-1.2, -.7, -.15, .35, .85, 1.3):
                f = np.maximum(f, rope([(cx + a, cz + .2), (cx + a + .16, cz + .62)], .09, .03, 1.75))
        else:
            f = np.maximum(f, rope([(cx - 2.5, cz - 2.35), (cx - 1.05, cz - 1.05)], .05, .22, 1.1))
            f = np.maximum(f, rope([(cx + 1.0, cz + .85), (cx + 1.95, cz + 1.72)], .22, .22, 1.3))
            f = np.maximum(f, rope([(cx + 1.1, cz + 1.75), (cx + 1.95, cz + .9)], .15, .15, 1.45))
            f = np.maximum(f, dome(cx + 2.18, cz + 1.95, .32, .32, 1.5))
    for i in range(12):
        a = math.radians(90 + 15 + i * 30)
        f = np.maximum(f, star(7.25 * math.cos(a), 11.05 * math.sin(a), .72, .85))
    f *= wide
    plain = field & (f < .06)
    return h + f + grit(5, .16, .010) * plain, plain


def shaded(h, plain):
    """A quick proof, lit from the upper left."""
    zx, xx = np.gradient(ndimage.gaussian_filter(h, .8) * S * .8)
    n = np.stack([-xx, zx, np.ones_like(h)], -1)
    n /= np.linalg.norm(n, axis=-1, keepdims=True)
    l = np.array([-.5, .62, .6]) / np.linalg.norm([-.5, .62, .6])
    s = np.clip((n * l).sum(-1), 0, 1)
    c = np.stack([s * 235 + 20, s * 190 + 14, s * 105 + 8], -1)
    c[oval(A, B) > 1] = 16
    return Image.fromarray(np.clip(c, 0, 255).astype(np.uint8))


if __name__ == "__main__":
    a, b = shaded(*front()), shaded(*back())
    o = Image.new("RGB", (a.width * 2 + 40, a.height), (16, 16, 16))
    o.paste(a, (0, 0))
    o.paste(b, (a.width + 40, 0))
    o.save(sys.argv[1])
