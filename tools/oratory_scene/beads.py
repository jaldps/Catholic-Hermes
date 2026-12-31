"""Models and path-traces the rosary's beads for candlelight, with the candles' own tools and nothing of anyone else's.

Every piece hangs above the flame, so it is lit from below: straight, from half aside and from far aside; the app
mirrors those for the other half of the thread. The fourth picture is by day, for the prayer's own page. `clear` is a
white bead that the app stains for the devotions whose beads have a colour of their own; the cups come apart from the
beads, so that any bead goes with gold or with silver.

    v/bin/python tools/oratory_scene/beads.py OUT [--only small,large] [--sides 0,1,2] [--size 160] [--samples 160]

It leaves OUT/<piece>-<side>.png, each of a frame 48 units wide and high; `pack_beads.py` makes the app's sheet.
"""
import argparse
import math
import os
import sys

import bpy
import numpy as np
from mathutils import Matrix, Vector

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from candles import U, Mat, fbm, lathe, light, mesh, smoothstep  # noqa: E402

FRAME = 48
SIDES = (0.0, 40.0, 68.0)
DAY = 3


def brass(dark=0.0):
    m = Mat("brass", Base_Color=(0.95 - dark, 0.62 - dark * .8, 0.25 - dark * .3), Metallic=1.0, Roughness=0.27)
    m.grain(55, 0.10, 4, roughness=(0.2, 0.42))
    return m.m


def wood(dark=(0.17, 0.058, 0.018), pale=(0.52, 0.22, 0.075), wax=1.0):
    """Olive wood, turned and waxed: its veins run along the bead."""
    m = Mat("olive", Roughness=0.34, Coat_Weight=0.6 * wax, Coat_Roughness=0.10, Specular_IOR_Level=0.1 + 0.4 * wax,
            Subsurface_Weight=0.12, Subsurface_Radius=(1.0, 0.35, 0.12), Subsurface_Scale=0.03)
    m.grain(17, 0.06, 7, roughness=(0.26, 0.44), colour=(dark, pale), stretch=(0.35, 1.5, 1.5))
    return m.m


def clear(shine):
    m = Mat("clear", Base_Color=(0.86, 0.86, 0.86), Roughness=0.10 if shine else 1.0, Specular_IOR_Level=0.6 if shine else 0.0,
            Coat_Weight=0.7 if shine else 0.0, Coat_Roughness=0.05, Subsurface_Weight=1.0, Subsurface_Radius=(1, 1, 1), Subsurface_Scale=0.075)
    return m.m


def across(o):
    """A turned piece stands; on the thread it lies."""
    o.rotation_euler = (0, math.pi / 2, 0)
    return o


def round_bead(r, material, long=0.94, wobble=0.0):
    p = [(r * math.sin(a) ** 0.92 if 0 < a < math.pi else 1.6, -r * long * math.cos(a)) for a in np.linspace(0.16, math.pi - 0.16, 15)]
    o = lathe("bead", p, material, n=160, steps=6)
    if wobble:
        for v in o.data.vertices:
            v.co *= 1 + wobble * fbm(*(v.co * 26), 3)
    return across(o)


def caps(r, at, material, petals=0):
    """The two small cups a bead sits between."""
    for side in (-1, 1):
        p = [(1.0, at + 2.3), (2.4, at + 2.2), (3.2, at + 1.2), (r * 0.44, at + 0.2), (r * 0.62, at - 1.9), (r * 0.60, at - 2.2), (r * 0.4, at - 0.7), (1.0, at + 0.5)]
        o = lathe("cap", [(a, side * z) for a, z in p], material, n=144, steps=5)
        if petals:
            for v in o.data.vertices:
                far = math.hypot(v.co.x, v.co.y) / U
                bend = smoothstep(r * 0.36, r * 0.62, far)
                s = 1 + 0.13 * bend * math.cos(petals * math.atan2(v.co.y, v.co.x))
                v.co.x *= s
                v.co.y *= s
        across(o)


def tube(path, r, material, closed=False, sides=20):
    c = bpy.data.curves.new("wire", "CURVE")
    c.dimensions, c.bevel_depth, c.bevel_resolution, c.resolution_u = "3D", r * U, sides // 4, 8
    s = c.splines.new("NURBS")
    s.points.add(len(path) - 1)
    for p, q in zip(s.points, path):
        p.co = (*(x * U for x in q), 1)
    s.use_cyclic_u, s.use_endpoint_u, s.order_u = closed, not closed, 4
    o = bpy.data.objects.new("wire", c)
    bpy.context.collection.objects.link(o)
    c.materials.append(material)
    return o


def loop(x, long, high, r, material, turn=0.0):
    a = np.linspace(0, 2 * math.pi, 20, endpoint=False)
    return tube([(x + long * math.cos(t), high * math.sin(t) * math.sin(turn), high * math.sin(t) * math.cos(turn)) for t in a], r, material, True)


def ring_above(z, material, r=2.4):
    a = np.linspace(0, 2 * math.pi, 20, endpoint=False)
    tube([(r * math.cos(t), 0, z + r * math.sin(t)) for t in a], 0.62, material, True)


def slab(outline, thick, material, bevel=0.8, holes=()):
    c = bpy.data.curves.new("slab", "CURVE")
    c.dimensions, c.fill_mode, c.extrude, c.bevel_depth, c.bevel_resolution = "2D", "BOTH", thick / 2 * U, bevel * U, 4
    for line in (outline, *holes):
        s = c.splines.new("POLY")
        s.points.add(len(line) - 1)
        for p, (x, z) in zip(s.points, line):
            p.co = (x * U, z * U, 0, 1)
        s.use_cyclic_u = True
    o = bpy.data.objects.new("slab", c)
    o.rotation_euler = (math.pi / 2, 0, 0)
    bpy.context.collection.objects.link(o)
    c.materials.append(material)
    return o


def limb(a, b, ra, rb):
    """Rounded, from one point to another, as metal for the figure's voxels to melt together."""
    out = []
    for t in np.linspace(0, 1, 14):
        out.append((tuple(a[i] + (b[i] - a[i]) * t for i in range(3)), ra + (rb - ra) * t))
    return out


def corpus(material, size=1.0, out=0.0):
    """Christ on the cross, as small as on a rosary: a figure of soft volumes, not a portrait."""
    y = -3.0
    parts = limb((0.3, y, 10.6), (0.8, y - .3, 12.0), 0.95, 1.55)                                  # head, bowed
    parts += limb((0, y, 8.9), (0, y, 3.4), 1.75, 1.35)                                           # chest
    parts += limb((0, y, 2.6), (0.2, y, 0.4), 1.75, 1.7)                                          # cloth
    parts += limb((-1.3, y, 9.2), (-5.0, y + .4, 9.9), 0.85, 0.7) + limb((-5.0, y + .4, 9.9), (-8.8, y + .9, 11.0), 0.7, 0.55)
    parts += limb((1.3, y, 9.2), (5.0, y + .4, 9.9), 0.85, 0.7) + limb((5.0, y + .4, 9.9), (8.8, y + .9, 11.0), 0.7, 0.55)
    parts += limb((-.7, y, 0.2), (-.5, y - .9, -4.6), 1.05, 0.85) + limb((-.5, y - .9, -4.6), (0, y + .5, -9.6), 0.85, 0.6)
    parts += limb((.8, y, 0.2), (.8, y - .8, -4.6), 1.05, 0.85) + limb((.8, y - .8, -4.6), (.2, y + .2, -9.6), 0.85, 0.6)
    b = bpy.data.metaballs.new("corpus")
    b.resolution = b.render_resolution = 0.45 * U
    b.threshold = 0.12
    for where, r in parts:
        e = b.elements.new()
        e.co, e.radius, e.stiffness = tuple(c * U for c in where), r * 1.35 * U, 2.0
    o = bpy.data.objects.new("corpus", b)
    bpy.context.collection.objects.link(o)
    o.scale, o.location = (size, size, size), (0, out * U, 10 * (1 - size) * U)
    b.materials.append(material)


def cross(w, arm, up, down):
    return [(-w, up), (w, up), (w, w + 10), (arm, w + 10), (arm, 10 - w), (w, 10 - w), (w, -down), (-w, -down), (-w, 10 - w), (-arm, 10 - w), (-arm, w + 10), (-w, w + 10)]


def crucifix():
    metal = brass()
    slab(cross(2.9, 11.6, 18.4, 18.0), 2.4, brass(0.12), 0.7)
    o = slab(cross(1.9, 10.6, 17.4, 17.0), 2.4, wood((0.05, 0.016, 0.006), (0.20, 0.075, 0.026), wax=0.0), 0.3)
    o.location.y = -1.0 * U
    corpus(metal)
    ring_above(21.0, metal)


def oval(a, b, n=96):
    return [(a * math.cos(2 * math.pi * i / n), b * math.sin(2 * math.pi * i / n)) for i in range(n)]


def knot():
    m = Mat("cord", Base_Color=(0.42, 0.24, 0.11), Roughness=0.86, Subsurface_Weight=0.1, Subsurface_Scale=0.02)
    m.grain(150, 0.5, 4)
    path = []
    for t in np.linspace(0, 2 * math.pi, 48, endpoint=False):
        path.append((3.4 * math.sin(3 * t) * 1.15, 2.0 * (math.cos(t) - 2 * math.cos(2 * t)) * .8, 2.0 * (math.sin(t) + 2 * math.sin(2 * t)) * .95))
    tube(path, 1.75, m.m, True)


def link(metal):
    loop(-3.9, 3.3, 1.75, 0.62, metal, 0.25)
    loop(0, 2.7, 1.6, 0.62, metal, 1.35)
    loop(3.9, 3.3, 1.75, 0.62, metal, 0.25)


# ── The precious ones ─────────────────────────────────────────────────────────────────────────────────────────
def silver(dark=0.0):
    m = Mat("silver", Base_Color=(0.90 - dark, 0.89 - dark, 0.87 - dark), Metallic=1.0, Roughness=0.2)
    m.grain(55, 0.06, 4, roughness=(0.14, 0.32))
    return m.m


def gold(dark=0.0):
    m = Mat("gold", Base_Color=(1.0 - dark, 0.64 - dark * .8, 0.20 - dark * .2), Metallic=1.0, Roughness=0.17)
    m.grain(55, 0.05, 4, roughness=(0.12, 0.28))
    return m.m


def pearl(body, edge, coat=0.9):
    """Nacre: one colour in the middle and another toward the edge, under a clear skin."""
    m = Mat("pearl", Roughness=0.24, Specular_IOR_Level=0.6, Coat_Weight=coat, Coat_Roughness=0.07, Subsurface_Weight=0.35,
            Subsurface_Radius=(1.0, 0.8, 0.7), Subsurface_Scale=0.03)
    facing = m.node("ShaderNodeLayerWeight", Blend=0.42)
    ramp = m.node("ShaderNodeValToRGB")
    e = ramp.color_ramp.elements
    e[0].position, e[0].color = 0.05, (*body, 1)
    e[1].position, e[1].color = 0.85, (*edge, 1)
    m.link(facing, "Facing", ramp, "Fac")
    m.link(ramp, "Color", m.b, "Base Color")
    return m.m


def stone(name, colour, ior):
    m = Mat(name, Base_Color=colour, Roughness=0.0, IOR=ior, Transmission_Weight=1.0, Specular_IOR_Level=0.5)
    return m.m


GEMS = {"diamond": ((0.97, 0.985, 1.0), 2.2), "ruby": ((0.90, 0.012, 0.045), 1.77), "emerald": ((0.02, 0.62, 0.20), 1.62),
        "topaz": ((0.13, 0.56, 0.95), 1.66), "amethyst": ((0.50, 0.12, 0.88), 1.60)}


def cut(points, material, where=(0, 0, 0)):
    """A cut stone, its table to the eye: the hull of its corners, every facet flat."""
    import bmesh
    b = bmesh.new()
    for x, z, y in points:
        b.verts.new((x * U, -y * U, z * U))
    bmesh.ops.convex_hull(b, input=b.verts)
    bmesh.ops.dissolve_limit(b, angle_limit=0.02, verts=b.verts, edges=b.edges)
    bmesh.ops.recalc_face_normals(b, faces=b.faces)
    m = bpy.data.meshes.new("stone")
    b.to_mesh(m)
    b.free()
    m.materials.append(material)
    o = bpy.data.objects.new("stone", m)
    o.location = tuple(c * U for c in where)
    bpy.context.collection.objects.link(o)
    return o


def ring_of(n, r, y, turn=0.0, sx=1.0, sz=1.0):
    return [(r * sx * math.cos(2 * math.pi * (i + turn) / n), r * sz * math.sin(2 * math.pi * (i + turn) / n), y) for i in range(n)]


def brilliant(r, sx=1.0, sz=1.0):
    return (ring_of(8, r * .46, r * .36, .5, sx, sz) + ring_of(8, r * .74, r * .25, 0, sx, sz) + ring_of(16, r, r * .04, .5, sx, sz) + ring_of(16, r, -r * .03, .5, sx, sz)
            + ring_of(16, r * .60, -r * .34, 0, sx, sz) + ring_of(8, r * .30, -r * .62, .5, sx, sz) + ring_of(8, r * .05, -r * .80, 0, sx, sz))


def steps(w, h, corner, deep):
    """The emerald's own cut: a cropped rectangle in steps."""
    out = []
    for k, y in ((.60, .34), (.82, .22), (1.0, .05), (1.0, -.04), (.72, -.36), (.40, -.60), (.10, -.74)):
        c = corner * k
        a, b = w * k, h * k
        out += [(x, z, y * deep) for x, z in ((a - c, b), (a, b - c), (a, -b + c), (a - c, -b), (-a + c, -b), (-a, -b + c), (-a, b - c), (-a + c, b))]
    return out


def setting(outline, metal, claws, deep=4.2):
    """A cup of metal behind the stone, its edge as a cord of grains, and the claws that hold it."""
    # Behind it, a polished foil in folds, as jewellers set under a stone: it gives the light back in pieces.
    foil(max(abs(x) for x, _ in outline), max(abs(z) for _, z in outline), deep + 5.4)
    tube([(x * 1.03, 0.9, z * 1.03) for x, z in outline], 1.15, metal, True)
    tube([(x * 1.12, 2.2, z * 1.12) for x, z in outline], 0.7, metal, True)
    lengths = [math.dist(outline[i], outline[(i + 1) % len(outline)]) for i in range(len(outline))]
    total, n = sum(lengths), 30
    for g in range(n):
        at, i = total * g / n, 0
        while at > lengths[i]:
            at -= lengths[i]
            i += 1
        t = at / lengths[i]
        x, z = (outline[i][c] + (outline[(i + 1) % len(outline)][c] - outline[i][c]) * t for c in (0, 1))
        grain(x * 1.12, 0.9, z * 1.12, 0.78, metal)
    for a in claws:
        x, z = max(outline, key=lambda q: q[0] * math.cos(a) + q[1] * math.sin(a))
        o = grain(x * .95, -1.2, z * .95, 1.5, metal)
        o.scale = (1, .8, 1)


def grain(x, y, z, r, material):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=24, ring_count=14, radius=r * U, location=(x * U, y * U, z * U))
    o = bpy.context.object
    bpy.ops.object.shade_smooth()
    o.data.materials.append(material)
    return o


def foil(w, h, y):
    m = Mat("foil", Base_Color=(0.96, 0.96, 0.97), Metallic=1.0, Roughness=0.06).m
    verts, faces, n = [(0, y + 2.0, 0)], [], 32
    for i in range(n):
        a = 2 * math.pi * i / n
        k = 1.0 if i % 2 else 0.97
        verts.append((w * .5 * math.cos(a), y - (2.4 if i % 2 else -1.0), h * .5 * math.sin(a)))
        verts.append((w * k * math.cos(a), y - (3.0 if i % 2 else 6.5), h * k * math.sin(a)))
    for i in range(n):
        j = (i + 1) % n
        faces += [(0, 1 + 2 * i, 1 + 2 * j), (1 + 2 * i, 2 + 2 * i, 2 + 2 * j), (1 + 2 * i, 2 + 2 * j, 1 + 2 * j)]
    mesh("foil", verts, faces, m, smooth=False)


def ends(at, metal):
    for side in (-1, 1):
        a = np.linspace(0, 2 * math.pi, 20, endpoint=False)
        tube([(side * at + 1.9 * math.cos(t), 1.2, 1.9 * math.sin(t)) for t in a], 0.6, metal, True)


def gem(name):
    colour, ior = GEMS[name]
    m = stone(name, colour, ior)
    q = [math.pi / 4 + k * math.pi / 2 for k in range(4)]
    if name == "emerald":
        w, h, c = 13.6, 10.4, 3.8
        cut(steps(w, h, c, 9.5), m)
        setting([(w - c, h), (w, h - c), (w, -h + c), (w - c, -h), (-w + c, -h), (-w, -h + c), (-w, h - c), (-w + c, h)], gold(), q)
    else:
        sx, sz = {"diamond": (1.24, .98), "ruby": (1.26, .94), "topaz": (1.24, .98), "amethyst": (1.28, .92)}[name]
        n = {"diamond": 48, "ruby": 48, "topaz": 48, "amethyst": 48}[name]
        cut(brilliant(11.2, sx, sz), m)
        setting([(11.2 * sx * math.cos(2 * math.pi * i / n), 11.2 * sz * math.sin(2 * math.pi * i / n)) for i in range(n)], gold(), q)
    ends(17.6, gold())


def enamel(colour=(0.012, 0.055, 0.30)):
    m = Mat("enamel", Base_Color=colour, Roughness=0.40, Metallic=0.0, Specular_IOR_Level=0.25, Coat_Weight=0.25, Coat_Roughness=0.10)
    m.grain(30, 0.05, 3, colour=(tuple(c * .8 for c in colour), tuple(c * 1.5 for c in colour)))
    return m.m


def struck(face, metal, blue=False):
    """A face of the medal in metal: polished where it stands out, dark with age in its hollows; [blue], enamel in the field."""
    import medal
    from scipy import ndimage
    h, plain = getattr(medal, face)()
    if blue:  # enamel is poured and lies smooth
        h = h * (1 - ndimage.gaussian_filter(plain.astype(float), 3))
    old = np.clip((ndimage.gaussian_filter(h, .55 * medal.S) - h) / .38, 0, 1)
    # The field is left matt and darker, as on a proof coin, and what stands out of it shines.
    old = np.maximum(old, plain * (.62 if not blue else 0))
    k = 2
    h, plain, old = h[::k, ::k], ndimage.gaussian_filter(plain.astype(float), 1.5)[::k, ::k], ndimage.gaussian_filter(old, 1.2)[::k, ::k]
    x, z = medal.X[::k, ::k], medal.Z[::k, ::k]
    rows, cols = h.shape
    inside = medal.oval(medal.A * .995, medal.B * .995)[::k, ::k] < 1
    at = np.arange(rows * cols).reshape(rows, cols)
    good = inside[:-1, :-1] & inside[1:, :-1] & inside[1:, 1:] & inside[:-1, 1:]
    q = np.stack([at[:-1, :-1][good], at[1:, :-1][good], at[1:, 1:][good], at[:-1, 1:][good]], 1)
    used = np.unique(q)
    new = np.zeros(rows * cols, int)
    new[used] = np.arange(len(used))
    verts = np.stack([x.ravel(), -1.0 - .9 * h.ravel(), z.ravel()], 1)[used]
    base = (1.0, 0.64, 0.20) if metal == "gold" else (0.90, 0.89, 0.87)
    m = Mat(metal, Base_Color=base, Metallic=1.0, Roughness=0.24)
    m.grain(60, 0.03, 3, roughness=(0.18, 0.34))
    aged = m.node("ShaderNodeAttribute", attribute_name="old")
    shade = m.node("ShaderNodeMix", data_type="RGBA")
    colours = [n for n in shade.inputs if n.type == "RGBA"]
    colours[0].default_value, colours[1].default_value = (*base, 1), ((*(c * f for c, f in zip(base, (.20, .15, .10))), 1) if metal == "gold" else (.13, .13, .14, 1))
    m.link(aged, "Fac", shade, 0)
    m.t.links.new([n for n in shade.outputs if n.type == "RGBA"][0], m.b.inputs["Base Color"])
    if blue:
        glaze = enamel()
        out = [n for n in m.t.nodes if n.type == "OUTPUT_MATERIAL"][0]
        b = m.node("ShaderNodeBsdfPrincipled")
        for key in ("Base Color", "Roughness", "Metallic", "Coat Weight", "Coat Roughness"):
            b.inputs[key].default_value = glaze.node_tree.nodes["Principled BSDF"].inputs[key].default_value
        b.inputs["Base Color"].default_value = (0.005, 0.022, 0.18, 1)
        where = m.node("ShaderNodeAttribute", attribute_name="plain")
        mix = m.node("ShaderNodeMixShader")
        m.link(where, "Fac", mix, 0)
        m.t.links.new(m.b.outputs[0], mix.inputs[1])
        m.t.links.new(b.outputs[0], mix.inputs[2])
        m.t.links.new(mix.outputs[0], out.inputs["Surface"])
    mesh("face", [tuple(v) for v in verts], [tuple(int(c) for c in f) for f in new[q]], m.m, old=old.ravel()[used], plain=plain.ravel()[used])
    body = gold() if metal == "gold" else silver()
    slab(oval(10.6, 14.7), 1.8, body, 0.45).location.y = 2.2 * U
    ring_above(17.2, body)


def flared(arm, up, down, w=2.2, wide=4.0):
    """A cross whose arms open toward their ends."""
    def side(x, z):
        return [(x, z)]
    c = 10.0
    return [(-w, c + w), (-wide, up - 1.2), (-wide * .55, up), (wide * .55, up), (wide, up - 1.2), (w, c + w), (arm - 1.2, c + wide), (arm, c + wide * .55), (arm, c - wide * .55), (arm - 1.2, c - wide),
            (w, c - w), (wide, -down + 1.2), (wide * .55, -down), (-wide * .55, -down), (-wide, -down + 1.2), (-w, c - w), (-arm + 1.2, c - wide), (-arm, c - wide * .55), (-arm, c + wide * .55), (-arm + 1.2, c + wide)]


def precious_cross():
    """Gold and rubies: one at each end, small ones down the arms, and a figure of white gold."""
    metal = gold()
    slab(flared(12.6, 19.4, 19.0), 2.4, metal, .8)
    slab(flared(11.4, 18.2, 17.8, 1.3, 2.9), 2.4, satin(), .15).location.y = -.75 * U
    red = stone("ruby", *GEMS["ruby"])
    for x, z, r in ((0, 16.2, 2.15), (-9.6, 10, 2.15), (9.6, 10, 2.15), (0, -15.8, 2.15), (0, -11.6, 1.15), (0, -8.9, .95)):
        cut(brilliant(r), red, (x * U and x, -3.0, z))
        a = np.linspace(0, 2 * math.pi, 16, endpoint=False)
        tube([(x + r * 1.08 * math.cos(t), -2.6, z + r * 1.08 * math.sin(t)) for t in a], .38, metal, True)
        slab([(x + r * math.cos(t), z + r * math.sin(t)) for t in a], .3, metal, .05).location.y = -2.0 * U
    corpus(silver(), .82, -.6)
    ring_above(21.6, metal)


def satin():
    m = Mat("satin", Base_Color=(0.86, 0.50, 0.15), Metallic=1.0, Roughness=0.5)
    m.grain(110, 0.18, 4)
    return m.m


def silver_cross():
    metal = silver()
    slab(cross(2.9, 11.6, 18.4, 18.0), 2.4, metal, 0.7)
    o = slab(cross(1.9, 10.6, 17.4, 17.0), 2.4, ebony(0.0), 0.3)
    o.location.y = -1.0 * U
    corpus(metal)
    ring_above(21.0, metal)


def ebony(wax=1.0):
    return wood((0.006, 0.0045, 0.004), (0.045, 0.028, 0.020), wax)


def lapis():
    m = Mat("lapis", Roughness=0.16, Coat_Weight=0.8, Coat_Roughness=0.05)
    m.grain(24, 0.0, 9, colour=((0.010, 0.025, 0.19), (0.028, 0.085, 0.46)))
    return m.m


def rose():
    m = Mat("rose", Base_Color=(0.93, 0.50, 0.53), Roughness=0.08, Coat_Weight=0.7, Coat_Roughness=0.03, Subsurface_Weight=1.0, Subsurface_Radius=(1.0, .55, .55), Subsurface_Scale=0.09)
    m.grain(12, 0.0, 6, colour=((0.86, 0.38, 0.42), (0.97, 0.66, 0.66)))
    return m.m


# The large beads. In the hand and to the eye they are not the small ones: long instead of round, and of another make.
BIG, LONG = 12.2, 1.27


def big_bead(material, wobble=0.0):
    return round_bead(BIG, material, LONG, wobble)


def big_cups(metal):
    """The cups at its ends and a double band about its middle."""
    caps(11.6, 14.6, metal, 8)
    for x, thick in ((-1.7, .95), (1.7, .95), (0, .6)):
        a = np.linspace(0, 2 * math.pi, 40, endpoint=False)
        tube([(x, (BIG + .1) * math.cos(t), (BIG + .1) * math.sin(t)) for t in a], thick, metal, True)
    for k in range(18):
        a = 2 * math.pi * k / 18
        grain(0, (BIG + .75) * math.cos(a), (BIG + .75) * math.sin(a), .72, metal)


def fluted(metal):
    """Turned metal in ten soft ribs, like a melon."""
    o = round_bead(BIG + .5, metal, LONG - .04)
    for v in o.data.vertices:
        a = math.atan2(v.co.y, v.co.x)
        far = abs(v.co.z) / (BIG * LONG * U)
        s = 1 - .17 * (1 - abs(math.cos(5 * a)) ** .55) * (1 - .55 * far ** 3)
        v.co.x *= s
        v.co.y *= s
    caps(11.6, 14.4, metal_dark(metal), 0)
    for side in (-1, 1):
        a = np.linspace(0, 2 * math.pi, 24, endpoint=False)
        tube([(side * 13.0, 6.6 * math.cos(t), 6.6 * math.sin(t)) for t in a], .8, metal, True)


def filigree(metal):
    """A hollow oval of wire scrolls and grains."""
    r, before = 12.0, set(bpy.data.objects)
    round_bead(r * .86, metal_dark(metal), .92)
    for k in range(8):
        a0 = 2 * math.pi * k / 8
        path = []
        for t in np.linspace(-1.25, 1.25, 26):
            a = a0 + .26 * math.sin(t * 5)
            path.append((r * .95 * math.sin(t), r * math.cos(t) * math.cos(a), r * math.cos(t) * math.sin(a)))
        tube(path, .62, metal)
        for t in (-.62, 0, .62):
            grain(r * .97 * math.sin(t), r * 1.0 * math.cos(t) * math.cos(a0 + .39), r * math.cos(t) * math.sin(a0 + .39), 1.15, metal)
    for o in set(bpy.data.objects) - before:
        o.matrix_world = Matrix.Diagonal((LONG, 1, 1, 1)) @ (Matrix.Translation(o.location) @ o.rotation_euler.to_matrix().to_4x4() @ Matrix.Diagonal((*o.scale, 1)))
    caps(11.6, 14.6, metal, 8)


def metal_dark(metal):
    return gold(.45) if metal.name.startswith("gold") else silver(.5)


def cupped(r, at, metal, petals, core):
    """Only the cups: the bead they hold hides what is behind it."""
    caps(r, at, metal, petals)
    core.is_holdout = True


def big_cupped(metal):
    big_cups(metal)
    big_bead(clear(False)).is_holdout = True


PIECES = {
    "olive": lambda: round_bead(10, wood(), wobble=0.012),
    "ebony": lambda: round_bead(10, ebony(), wobble=0.006),
    "lapis": lambda: round_bead(10, lapis()),
    "rose": lambda: round_bead(10, rose()),
    "pearl1": lambda: round_bead(10, pearl((0.92, 0.84, 0.70), (0.90, 0.58, 0.56)), 1.0),
    "pearl2": lambda: round_bead(9.8, pearl((0.90, 0.64, 0.30), (0.80, 0.42, 0.22)), 1.04, 0.03),
    "pearl3": lambda: round_bead(9.7, pearl((0.92, 0.50, 0.46), (0.74, 0.28, 0.46)), .98, 0.012),
    "pearl4": lambda: round_bead(10, pearl((0.13, 0.15, 0.17), (0.05, 0.17, 0.13)), 1.0),
    "pearl5": lambda: round_bead(9.6, pearl((0.72, 0.80, 0.94), (0.34, 0.42, 0.84)), 1.05, 0.02),
    "bigolive": lambda: big_bead(wood((0.10, 0.028, 0.010), (0.34, 0.11, 0.035)), 0.010),
    "bigebony": lambda: big_bead(ebony(), 0.005),
    "bigpearl": lambda: big_bead(pearl((0.93, 0.85, 0.72), (0.90, 0.58, 0.56)), 0.010),
    "flutedgold": lambda: fluted(gold()), "flutedsilver": lambda: fluted(silver()),
    "biglapis": lambda: big_bead(lapis()),
    "filigreegold": lambda: filigree(gold()), "filigreesilver": lambda: filigree(silver()),
    **{name: (lambda name=name: gem(name)) for name in GEMS},
    "clear": lambda: round_bead(10, clear(True)), "bigclear": lambda: big_bead(clear(True)),
    "matt": lambda: round_bead(10, clear(False)), "bigmatt": lambda: big_bead(clear(False)),
    "capsgold": lambda: cupped(6.4, 9.2, gold(), 0, round_bead(10, clear(False))),
    "capssilver": lambda: cupped(6.4, 9.2, silver(), 0, round_bead(10, clear(False))),
    "bigcapsgold": lambda: big_cupped(gold()), "bigcapssilver": lambda: big_cupped(silver()),
    "linkgold": lambda: link(gold(.05)), "linksilver": lambda: link(silver(.05)),
    "spacergold": lambda: (round_bead(6.4, gold(), 0.8), caps(7.0, 5.2, gold(0.1))),
    "spacersilver": lambda: (round_bead(6.4, silver(), 0.8), caps(7.0, 5.2, silver(0.1))),
    "knot": knot,
    "crossolive": crucifix, "crosssilver": silver_cross, "crossruby": precious_cross,
    "medalgold": lambda: struck("front", "gold"), "medalgoldback": lambda: struck("back", "gold"),
    "medalsilver": lambda: struck("front", "silver"), "medalsilverback": lambda: struck("back", "silver"),
    "medalblue": lambda: struck("front", "gold", True), "medalblueback": lambda: struck("back", "gold", True),
    "medalsea": lambda: struck("front", "silver", True), "medalseaback": lambda: struck("back", "silver", True),
}


def candlelight(s, side):
    # The flame: below, a little before the thread, tall and narrow, so that it is a flame in what it shines on.
    a = math.radians(SIDES[side])
    far = 78
    m = bpy.data.materials.new("fire")
    m.use_nodes = True
    n = m.node_tree.nodes["Principled BSDF"]
    n.inputs["Base Color"].default_value = (0, 0, 0, 1)
    n.inputs["Emission Color"].default_value, n.inputs["Emission Strength"].default_value = (1.0, 0.56, 0.20, 1), 150
    f = lathe("flame", [(.1, -15), (5.4, -9), (6.2, -3), (3.6, 8), (.1, 19)], m, n=40, steps=4)
    f.location = (far * math.sin(a) * U, -46 * U, -far * math.cos(a) * U)
    f.visible_camera = False
    # The wax and the lit room answer it, softly, from the front; the dark behind draws the edge.
    world = bpy.data.worlds.new("room")
    s.world = world
    world.use_nodes = True
    sky = world.node_tree.nodes["Background"]
    sky.inputs["Color"].default_value, sky.inputs["Strength"].default_value = (0.55, 0.42, 0.34, 1), 0.05
    light("card", (0.4, -5.0, 0.6), (3.2, 2.0), 20, (1.0, 0.74, 0.48))
    light("window", (-2.4, 0.6, 2.6), (1.6, 1.4), 26, (0.86, 0.88, 1.0))
    # Metal and cut stones live on what they reflect: other flames, far off in the dark.
    for x, z, p in ((-3.4, 1.6, 9), (2.8, 2.6, 7), (3.6, -1.2, 9), (-1.6, -3.4, 8), (0.9, 3.8, 6)):
        light("far", (x, -4.6, z), (0.35, 0.5), p, (1.0, 0.72, 0.42), at=(0, 0, 0))


def daylight(s):
    """A bright room: a tall window up to the left, a pale wall behind the eye and darker corners for the metal to show its form."""
    world = bpy.data.worlds.new("room")
    s.world = world
    world.use_nodes = True
    sky = world.node_tree.nodes["Background"]
    sky.inputs["Color"].default_value, sky.inputs["Strength"].default_value = (0.80, 0.86, 1.0, 1), 0.16
    light("window", (-3.2, -4.0, 4.4), (1.7, 2.6), 235, (1.0, 0.97, 0.92), at=(0, 0, 0))
    light("wall", (4.4, -3.4, 0.4), (0.9, 4.0), 46, (0.90, 0.94, 1.0), at=(0, 0, 0))
    light("table", (0.4, -2.0, -4.2), (3.0, 1.0), 30, (1.0, 0.90, 0.78), at=(0, 0, 0))
    # What a cut stone gives back is what stands behind the eye.
    light("before", (0.5, -6.0, 0.7), (3.0, 1.7), 62, (1.0, 0.99, 0.97), at=(0, 0, 0))
    for x, z, p in ((-1.1, 1.3, 10), (1.5, 0.9, 8), (0.6, -1.5, 8), (-1.7, -0.7, 8), (0.1, 2.6, 9), (2.6, 2.4, 9)):
        light("glint", (x, -5.0, z), (0.3, 0.3), p, (1, 1, 1), at=(0, 0, 0))


def scene(piece, side, size, samples):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    s = bpy.context.scene
    s.render.engine = "CYCLES"
    c = s.cycles
    c.device, c.samples, c.use_adaptive_sampling, c.adaptive_threshold = "CPU", samples, True, 0.01
    c.use_denoising, c.denoiser, c.max_bounces, c.sample_clamp_indirect = True, "OPENIMAGEDENOISE", 14, 8.0
    PIECES[piece]()
    daylight(s) if side == DAY else candlelight(s, side)
    cam = bpy.data.cameras.new("eye")
    eye = bpy.data.objects.new("eye", cam)
    bpy.context.collection.objects.link(eye)
    eye.location, eye.rotation_euler = (0, -6, 0), (math.pi / 2, 0, 0)
    cam.type, cam.ortho_scale = "ORTHO", FRAME * U
    s.camera = eye
    s.render.resolution_x = s.render.resolution_y = size
    s.render.film_transparent = True
    s.render.image_settings.file_format, s.render.image_settings.color_mode = "PNG", "RGBA"
    s.view_settings.view_transform, s.view_settings.look = "Filmic", "High Contrast"
    # So near the flame, wood and brass take plenty of it; the clear beads are bright of their own.
    s.view_settings.exposure = (0.25 if side == DAY else 0.0 if "clear" in piece or "matt" in piece or "pearl" in piece else 0.75)


if __name__ == "__main__":
    a = argparse.ArgumentParser()
    a.add_argument("out")
    a.add_argument("--only", default=",".join(PIECES))
    a.add_argument("--sides", default="0,1,2,3")
    a.add_argument("--size", type=int, default=160)
    a.add_argument("--samples", type=int, default=160)
    o = a.parse_args(sys.argv[1:])
    os.makedirs(o.out, exist_ok=True)
    for piece in o.only.split(","):
        for side in map(int, o.sides.split(",")):
            scene(piece, side, o.size, o.samples)
            bpy.context.scene.render.filepath = os.path.join(os.path.abspath(o.out), f"{piece}-{side}.png")
            bpy.ops.render.render(write_still=True)
            print("DONE", piece, side, flush=True)
