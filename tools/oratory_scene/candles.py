"""Models and path-traces the ten candles of «Mi oratorio» (Blender's Cycles, as the `bpy` module).

Everything is built here from formulas: no scans, photographs, textures or models of anyone else's.
Wax is a scattering medium, so the flame's light goes through it; glass refracts and colours it; bronze, clay and
stone have their own roughness and relief. One of the oratory's units is 0.01 of Blender's, and the foot of the
flame is the origin, so a picture falls on the page exactly where the drawn flame needs it.

    uv venv v && uv pip install -p v/bin/python bpy==5.1.2 numpy pillow
    v/bin/python tools/oratory_scene/candles.py OUT [--only 0,3] [--scale 2.5] [--samples 56] [--draft]

It leaves OUT/<kind>-{l,r,off,mask}.png, of the page's 380 × 570 frame; `pack.py` turns them into the app's pictures.
"""
import argparse
import math
import os
import sys

import bpy
import numpy as np
from mathutils import Vector, noise

U = 0.01
W, H, FOOT = 380, 570, 294


# ── Shapes ────────────────────────────────────────────────────────────────────────────────────────────────────
def fbm(x, y, z, octaves=4):
    return noise.fractal(Vector((x, y, z)), 1.0, 2.0, octaves)


def mesh(name, verts, faces, material, smooth=True, **attributes):
    m = bpy.data.meshes.new(name)
    m.from_pydata([tuple(c * U for c in v) for v in verts], [], faces)
    for key, values in attributes.items():
        m.attributes.new(key, "FLOAT", "POINT").data.foreach_set("value", np.asarray(values, dtype=np.float32))
    m.validate()
    if smooth:
        m.polygons.foreach_set("use_smooth", [True] * len(m.polygons))
    m.update()
    o = bpy.data.objects.new(name, m)
    bpy.context.collection.objects.link(o)
    m.materials.append(material)
    return o


def turned(name, rings, material, n=360, cap=True, smooth=True, **attributes):
    """A closed skin through `rings`: each a function of the angle giving (radius, height, …attributes)."""
    keys = list(attributes)
    verts, faces, extra = [], [], {k: [] for k in keys}
    for ring in rings:
        for i in range(n):
            a = 2 * math.pi * i / n
            r, z, *more = ring(a)
            verts.append((r * math.cos(a), r * math.sin(a), z))
            for k, value in zip(keys, more + [0.0] * len(keys)):
                extra[k].append(value)
    for j in range(len(rings) - 1):
        for i in range(n):
            k = (i + 1) % n
            faces.append((j * n + i, j * n + k, (j + 1) * n + k, (j + 1) * n + i))
    if cap:
        faces.append(tuple(reversed(range(n))))
        faces.append(tuple((len(rings) - 1) * n + i for i in range(n)))
    return mesh(name, verts, faces, material, smooth, **extra)


def lathe(name, profile, material, n=180, steps=10, smooth=True):
    """Turns a profile of (radius, height) points, rounded by a Catmull-Rom curve."""
    p = [profile[0]] + list(profile) + [profile[-1]]
    pts = []
    for i in range(1, len(p) - 2):
        for s in range(steps):
            t = s / steps
            pts.append(tuple(0.5 * (2 * p[i][c] + (p[i + 1][c] - p[i - 1][c]) * t
                                    + (2 * p[i - 1][c] - 5 * p[i][c] + 4 * p[i + 1][c] - p[i + 2][c]) * t * t
                                    + (3 * p[i][c] - p[i - 1][c] - 3 * p[i + 1][c] + p[i + 2][c]) * t ** 3) for c in (0, 1)))
    pts.append(profile[-1])
    return turned(name, [lambda a, r=max(r, .05), z=z: (r, z) for r, z in pts], material, n, smooth=smooth)


def smoothstep(a, b, x):
    t = min(1.0, max(0.0, (x - a) / (b - a)))
    return t * t * (3 - 2 * t)


def wax_body(material, radius, bottom, rim, pool=0.62, seed=0.0, lumps=1.6, drips=(), skin=None, wall=9.0, lean=0.0, n=420):
    """
    A burnt candle in one skin: its foot, its wall, the lip the flame has melted (`rim`, a height for each angle), the
    hollow behind it and the pool of liquid wax. A drip is (angle, width, length, thickness).
    """
    def outside(z):
        def ring(a):
            top = rim(a)
            y = bottom + (top - bottom) * z
            r = radius + lumps * fbm(math.cos(a) * 1.7 + seed, math.sin(a) * 1.7, y * 0.017 + seed)
            r += lumps * 0.32 * fbm(math.cos(a) * 6 + seed, math.sin(a) * 6, y * 0.055)
            for at, wide, long, thick in drips:
                d = math.atan2(math.sin(a - at), math.cos(a - at)) * radius
                d += 1.6 * math.sin(y * 0.045 + at * 7)
                down = (top - y) / long
                if down < 1.12:
                    body = math.exp(-(d / wide) ** 2)
                    bead = math.exp(-((down - 0.97) / 0.10) ** 2)
                    r += thick * body * (smoothstep(1.1, 1.0, down) * (0.55 + 0.25 * math.sin(down * 9 + at)) + 0.75 * bead)
            if skin:
                r += skin(a, y)
            r -= 5.0 * smoothstep(8, 0, y - bottom) ** 2
            return r + lean * (y / radius), y, 0.0
        return ring

    def over(k):  # the rounded lip
        def ring(a):
            top = rim(a)
            b = math.pi * k
            r0, _, _ = outside(1.0)(a)
            half = wall * (0.5 + 0.12 * fbm(math.cos(a) * 3, math.sin(a) * 3, seed + 4))
            return r0 - half + half * math.cos(b), top + half * 0.75 * math.sin(b), 0.25 * k
        return ring

    def inside(k):  # down the hollow to the pool, and to the wick across it
        def ring(a):
            top = rim(a)
            r0, _, _ = outside(1.0)(a)
            start = r0 - wall
            edge = radius * pool
            if k <= 1:
                bend = k * k * (3 - 2 * k)
                ripple = 2.2 * fbm(math.cos(a) * 4 + 9, math.sin(a) * 4, k * 3 + seed) * math.sin(math.pi * k)
                return start + (edge - start) * bend ** 0.8 + ripple, top + (0.4 - top) * bend, 0.25 + 0.75 * smoothstep(0.7, 1, k)
            r = max(edge * (2 - k), 0.4)
            return r, 0.4 - 1.4 * smoothstep(1, 1.12, k) + 1.6 * math.exp(-(r / 4) ** 2), 1.0
        return ring

    rings = [outside(z) for z in np.linspace(0, 1, 260)]
    rings += [over(k) for k in np.linspace(0.06, 1, 12)]
    rings += [inside(k) for k in np.concatenate([np.linspace(0.04, 1, 36), np.linspace(1.04, 2, 24)])]
    return turned("wax", rings, material, n, wet=None)


# ── Materials ─────────────────────────────────────────────────────────────────────────────────────────────────
class Mat:
    """A principled surface and the few nodes that give it grain."""
    def __init__(self, name, **inputs):
        self.m = bpy.data.materials.new(name)
        self.m.use_nodes = True
        self.t = self.m.node_tree
        self.b = self.t.nodes["Principled BSDF"]
        self.set(**inputs)

    def set(self, **inputs):
        for k, v in inputs.items():
            socket = self.b.inputs[k.replace("_", " ")]
            socket.default_value = (*v, 1) if isinstance(v, tuple) and len(socket.default_value) == 4 else v
        return self

    def node(self, kind, **props):
        n = self.t.nodes.new(kind)
        for k, v in props.items():
            if k in n.inputs:
                n.inputs[k].default_value = v
            else:
                setattr(n, k, v)
        return n

    def link(self, a, out, b, into):
        self.t.links.new(a.outputs[out], b.inputs[into])

    def grain(self, scale, height, detail=6.0, roughness=None, colour=None, stretch=(1, 1, 1)):
        """Noise as relief; optionally also from one roughness to another and from one colour to another."""
        where = self.node("ShaderNodeTexCoord")
        mapping = self.node("ShaderNodeMapping")
        mapping.inputs["Scale"].default_value = stretch
        self.link(where, "Object", mapping, "Vector")
        n = self.node("ShaderNodeTexNoise", Scale=scale, Detail=detail)
        self.link(mapping, "Vector", n, "Vector")
        bump = self.node("ShaderNodeBump", Strength=height, Distance=0.01)
        old = self.b.inputs["Normal"].links
        if old:
            self.t.links.new(old[0].from_socket, bump.inputs["Normal"])
        self.link(n, "Fac" if "Fac" in n.outputs else 0, bump, "Height")
        self.link(bump, "Normal", self.b, "Normal")
        for target, ends in (("Roughness", roughness), ("Base Color", colour)):
            if ends:
                ramp = self.node("ShaderNodeValToRGB")
                e = ramp.color_ramp.elements
                e[0].position, e[1].position = 0.36, 0.66
                for i in (0, 1):
                    c = ends[i]
                    e[i].color = (*c, 1) if isinstance(c, tuple) else (c, c, c, 1)
                self.link(n, "Fac" if "Fac" in n.outputs else 0, ramp, "Fac" if "Fac" in ramp.inputs else 0)
                self.link(ramp, "Color", self.b, target)
        return self


def wax(name, colour, depth=0.42, reach=(1.0, 0.46, 0.16), rough=0.42, tint=None):
    """Scattering wax, cloudy and scratched where it is cold, wet and mirror-like where it is melted."""
    m = Mat(name, Base_Color=colour, Subsurface_Weight=1.0, Subsurface_Radius=reach, Subsurface_Scale=depth * 1.7,
            Roughness=rough, IOR=1.44, Coat_Weight=0.0, Coat_Roughness=0.03)
    m.b.subsurface_method = "RANDOM_WALK"
    m.grain(7, 0.10, 8).grain(60, 0.05, 4)
    wet = m.node("ShaderNodeAttribute", attribute_name="wet")
    dry = m.node("ShaderNodeTexNoise", Scale=11.0, Detail=7.0)
    mixed = m.node("ShaderNodeMapRange")
    m.link(dry, 0, mixed, 0)
    mixed.inputs["From Min"].default_value, mixed.inputs["From Max"].default_value = 0.3, 0.7
    mixed.inputs["To Min"].default_value, mixed.inputs["To Max"].default_value = rough - 0.1, rough + 0.16
    end = m.node("ShaderNodeMix")
    m.link(wet, "Fac", end, 0)
    m.t.links.new(mixed.outputs[0], end.inputs[2])
    end.inputs[3].default_value = 0.035
    m.t.links.new(end.outputs[0], m.b.inputs["Roughness"])
    m.link(wet, "Fac", m.b, "Coat Weight")
    if tint:  # cloudiness: a second colour in soft patches
        cloud = m.node("ShaderNodeTexNoise", Scale=2.6, Detail=5.0)
        mix = m.node("ShaderNodeMix", data_type="RGBA")
        m.link(cloud, 0, mix, 0)
        mix.inputs[6].default_value, mix.inputs[7].default_value = (*colour, 1), (*tint, 1)
        m.t.links.new(mix.outputs[2], m.b.inputs["Base Color"])
    return m.m


def glass(name, colour, density, rough=0.015, relief=0.0, glow=None):
    """Solid coloured glass: the light is dyed by how much of it it crosses, so rims and feet are darker."""
    m = Mat(name, Base_Color=(1, 1, 1), Transmission_Weight=1.0, Roughness=rough, IOR=1.5)
    if relief:
        m.grain(4, relief, 3)
    v = m.node("ShaderNodeVolumeAbsorption", Density=density)
    v.inputs["Color"].default_value = (*colour, 1)
    end = m.t.nodes["Material Output"]
    m.t.links.new(v.outputs[0], end.inputs["Volume"])
    if glow:  # pressed glass is a little cloudy: it keeps some of the light and shines with it
        cloud, mix = m.node("ShaderNodeBsdfTranslucent"), m.node("ShaderNodeMixShader")
        cloud.inputs["Color"].default_value = (*glow, 1)
        mix.inputs[0].default_value = 0.30
        m.t.links.new(m.b.outputs[0], mix.inputs[1])
        m.t.links.new(cloud.outputs[0], mix.inputs[2])
        m.t.links.new(mix.outputs[0], end.inputs["Surface"])
    return m.m


def gold():
    return Mat("gold", Base_Color=(1.0, 0.68, 0.27), Metallic=1.0, Roughness=0.36).grain(40, 0.12, 4, roughness=(0.28, 0.48)).m


def bronze():
    m = Mat("bronze", Base_Color=(0.62, 0.36, 0.13), Metallic=1.0, Roughness=0.3, Anisotropic=0.55, Coat_Weight=0.12, Coat_Roughness=0.2)
    return m.grain(5, 0.10, 9, roughness=(0.18, 0.46), colour=((0.30, 0.15, 0.055), (0.78, 0.49, 0.19))).grain(150, 0.05, 3, stretch=(0.02, 0.02, 1)).m


def clay():
    m = Mat("clay", Base_Color=(0.52, 0.2, 0.09), Roughness=0.82, Subsurface_Weight=0.05, Subsurface_Radius=(1, .4, .2), Subsurface_Scale=0.05)
    return m.grain(3.2, 0.25, 9, roughness=(0.66, 0.95), colour=((0.27, 0.10, 0.048), (0.62, 0.27, 0.125))).grain(48, 0.42, 8).m


def table_top():
    """An old waxed wooden altar: long grain, worn varnish."""
    m = Mat("wood", Roughness=0.32, Coat_Weight=0.35, Coat_Roughness=0.14, Specular_IOR_Level=0.45)
    m.grain(2.2, 0.10, 10, roughness=(0.24, 0.5), colour=((0.045, 0.019, 0.008), (0.17, 0.078, 0.032)), stretch=(0.55, 7.0, 1))
    return m.grain(26, 0.14, 6, stretch=(0.2, 5, 1)).m


# ── The ten candles ───────────────────────────────────────────────────────────────────────────────────────────
BASE = -192.0


def rim_of(front, back, wobble, seed, sharp=1.0):
    """The lip: `front` high towards the eye and `back` behind the flame, melted unevenly."""
    def z(a):
        toward = (1 - math.sin(a)) / 2  # 1 in front (−y)
        base = front + (back - front) * (1 - toward) ** sharp
        return base + wobble * (0.75 * math.sin(2 * a + seed) + 0.5 * math.sin(3 * a + 2.1 * seed) + 0.4 * math.sin(5 * a + 0.7 * seed)
                                + 1.1 * fbm(math.cos(a) * 2.2 + seed, math.sin(a) * 2.2, seed))
    return z


def amber():
    m = wax("amber", (0.99, 0.55, 0.13), 0.52, (1.0, 0.42, 0.09), 0.38, tint=(0.97, 0.42, 0.075))
    wax_body(m, 96, BASE, rim_of(8, 66, 6, 1.3, 1.3), pool=0.55, seed=2.0, lumps=2.2, wall=13,
             drips=((-0.7, 9, 88, 6), (-2.35, 7, 60, 5), (0.25, 10, 120, 6)))


def ivory():
    m = wax("ivory", (0.93, 0.84, 0.66), 0.42, (1.0, 0.56, 0.27), 0.4, tint=(0.97, 0.90, 0.76))
    drips = [(-0.95, 7, 172, 10), (-1.5, 5.5, 96, 8), (-2.2, 8, 150, 11), (-0.35, 6, 118, 9), (-2.75, 6, 70, 8), (0.3, 8, 160, 10), (2.7, 7, 130, 9)]
    wax_body(m, 45, BASE, rim_of(4, 27, 6, 4.0, 1.2), pool=0.5, seed=7.0, lumps=2.6, wall=8, drips=drips)
    # What has run down and set around the foot.
    turned("puddle", [lambda a, k=k: ((56 + 13 * noise.noise(Vector((math.cos(a) * 1.3 + 3, math.sin(a) * 1.3, 1))) + 4) * math.cos(k) ** 0.6,
                                      BASE + (8 + 2 * noise.noise(Vector((math.cos(a) * 2, math.sin(a) * 2, 5)))) * math.sin(k), 0) for k in np.linspace(0, 1.45, 16)], m, 260, wet=None)


def beeswax():
    m = wax("beeswax", (0.90, 0.56, 0.14), 0.30, (1.0, 0.42, 0.10), 0.46, tint=(0.80, 0.44, 0.08))
    side = 12.6  # the pressed cell
    around = 2 * math.pi * 46
    side = around / round(around / (side * math.sqrt(3))) / math.sqrt(3)

    def cells(a, y):
        x = a * 46
        best = 9e9
        w, h = side * math.sqrt(3), side * 3
        for ox, oy in ((0, 0), (w / 2, h / 2)):
            dx = (x - ox + w / 2) % w - w / 2
            dy = (y - oy + h / 2) % h - h / 2
            dx, dy = abs(dx), abs(dy)
            best = min(best, max(dx, dx / 2 + dy * math.sqrt(3) / 2))
        d = best / (w / 2)
        return 2.6 * smoothstep(0.72, 0.98, d) - 0.7 * (1 - d) * (d < 0.72)

    # The edge of the rolled sheet, a step that runs along it.
    def sheet(a, y):
        d = math.atan2(math.sin(a + 1.02), math.cos(a + 1.02)) * 46
        return cells(a, y) + (3.4 * smoothstep(0, 1.2, d) * math.exp(-max(d, 0) / 22))
    wax_body(m, 45, BASE, rim_of(4, 17, 3.2, 2.0), pool=0.6, seed=4.0, lumps=0.8, wall=7, skin=sheet, n=900)


def white():
    m = wax("white", (0.95, 0.90, 0.80), 0.5, (1.0, 0.62, 0.36), 0.42, tint=(0.97, 0.94, 0.87))
    wax_body(m, 72, BASE, rim_of(7, 36, 4, 0.4), pool=0.58, seed=5.0, lumps=1.1, wall=11, drips=((-2.5, 6, 46, 4),))
    metal = gold()
    curved_plate(cross_outline(16, 30, 50, 5.2), 72.5, -66, metal, 2.6)


def cross_outline(arm, up, down, w):
    f = w * 1.5
    def flare(x, y, dx, dy):  # the end of each arm opens a little
        px, py = -dy, dx
        return [(x - px * f / 1.0, y - py * f / 1.0), (x + px * f / 1.0, y + py * f / 1.0)]
    return [(-w, -w), (-w * .75, -down * .6), *flare(0, -down, 0, -1)[::1], (w * .75, -down * .6), (w, -w),
            *flare(arm + w, 0, 1, 0)[::1], (w, w), *flare(0, up, 0, 1)[::1], (-w, w), *flare(-arm - w, 0, -1, 0)[::1]]


def curved_plate(outline, radius, height, material, thick, turn=0.0):
    """A flat figure laid on the wall of the candle, towards the eye."""
    curve = bpy.data.curves.new("plate", "CURVE")
    curve.dimensions, curve.fill_mode = "2D", "BOTH"
    s = curve.splines.new("POLY")
    s.points.add(len(outline) - 1)
    for p, (x, y) in zip(s.points, outline):
        p.co = (x * U, y * U, 0, 1)
    s.use_cyclic_u = True
    curve.extrude, curve.bevel_depth, curve.bevel_resolution = thick * 0.5 * U, 0.8 * U, 3
    wrap(curve, radius, height, material, turn)


def letter(text, size, radius, height, material, thick=1.4, turn=0.0):
    curve = bpy.data.curves.new("letter", "FONT")
    curve.body, curve.size, curve.align_x, curve.align_y = text, size * U, "CENTER", "CENTER"
    font = "/usr/share/fonts/truetype/dejavu/DejaVuSerif-Bold.ttf"
    if os.path.exists(font):
        curve.font = bpy.data.fonts.load(font, check_existing=True)
    curve.extrude, curve.bevel_depth, curve.bevel_resolution = thick * 0.5 * U, 0.5 * U, 2
    wrap(curve, radius, height, material, turn)


def wrap(curve, radius, height, material, turn=0.0):
    o = bpy.data.objects.new("flat", curve)
    bpy.context.collection.objects.link(o)
    deps = bpy.context.evaluated_depsgraph_get()
    m = bpy.data.meshes.new_from_object(o.evaluated_get(deps))
    bpy.data.objects.remove(o)
    import bmesh
    b = bmesh.new()
    b.from_mesh(m)
    bmesh.ops.subdivide_edges(b, edges=[e for e in b.edges if e.calc_length() > 3 * U], cuts=6, use_grid_fill=True)
    for v in b.verts:
        a = v.co.x / (radius * U) - math.pi / 2 + turn
        r = radius * U + v.co.z
        v.co = Vector((r * math.cos(a), r * math.sin(a), v.co.y + height * U))
    b.to_mesh(m)
    b.free()
    o = bpy.data.objects.new("relief", m)
    m.materials.clear()
    m.materials.append(material)
    bpy.context.collection.objects.link(o)
    return o


def ball(x, y, z, r, material, squash=1.0):
    bpy.ops.mesh.primitive_uv_sphere_add(segments=40, ring_count=20, radius=r * U, location=(x * U, y * U, z * U))
    o = bpy.context.object
    o.scale.z = squash
    bpy.ops.object.shade_smooth()
    o.data.materials.append(material)
    return o


def paschal():
    m = wax("paschal", (0.95, 0.88, 0.73), 0.46, (1.0, 0.58, 0.30), 0.42, tint=(0.97, 0.91, 0.79))
    r = 66
    wax_body(m, r, BASE, rim_of(6, 32, 3.5, 3.1), pool=0.58, seed=8.0, lumps=0.9, wall=10, drips=((0.35, 6, 50, 4),))
    red = wax("red", (0.62, 0.022, 0.022), 0.10, (1.0, 0.18, 0.10), 0.36)
    metal = gold()
    x, up, down, w, y = 27, 31, 47, 4.6, -92
    curved_plate([(-w, -w), (-w, -down), (w, -down), (w, -w), (x, -w), (x, w), (w, w), (w, up), (-w, up), (-w, w), (-x, w), (-x, -w)], r + .8, y, red, 3)
    letter("\u0391", 27, r + 0.8, y + up + 21, metal)
    letter("\u03a9", 27, r + 0.8, y - down - 19, metal)
    for gx, gz in ((0, 0), (0, up - 6), (0, -down + 7), (x - 6, 0), (-x + 6, 0)):  # the five grains of incense
        a = gx / r - math.pi / 2
        ball((r + 3.6) * math.cos(a), (r + 3.6) * math.sin(a), y + gz, 4.3, metal)


def tealight(material, radius, bottom, skin=None):
    wax_body(material, radius, bottom, rim_of(1.5, 3.4, 0.7, 1.0), pool=0.86, seed=1.0, lumps=0.3, skin=skin, wall=3.5, n=240)


def tumbler(material, foot, mouth, bottom, top, wall, floor, bulge=0.0, facets=0, n=360, twist=0.0):
    """A glass: outside, lip, inside and a thick floor. With `facets`, cut as crystal is."""
    def shape(t, inner):
        def ring(a):
            z = (bottom + (top - bottom) * t) if not inner else (top - (top - bottom - floor) * t)
            k = (z - bottom) / (top - bottom)
            r = foot + (mouth - foot) * k + bulge * math.sin(math.pi * min(1, max(0, k)) ** 0.8)
            if inner:
                r -= wall
                r *= 1 - 0.16 * smoothstep(0.86, 1, t)
            elif facets:
                # Two crossed families of cuts leave diamonds between them, and flutes near the foot.
                if k < 0.86:
                    p = facets * a / (2 * math.pi)
                    q = k * 5.0
                    d = max(abs(((p + q) % 1) - 0.5), abs(((p - q) % 1) - 0.5)) * 2
                    r -= 7.5 * d * smoothstep(0.86, 0.80, k) * smoothstep(0.02, 0.08, k)
            if not inner:
                r -= 3.0 * smoothstep(0.03, 0, k)
            return r, z
        return ring

    def lip(k):
        def ring(a):
            r = mouth - wall / 2 + wall / 2 * math.cos(math.pi * k)
            return r, top + wall * 0.45 * math.sin(math.pi * k)
        return ring
    rings = [shape(t, False) for t in np.linspace(0, 1, 150)] + [lip(k) for k in np.linspace(0.08, 0.92, 9)]
    rings += [shape(t, True) for t in np.linspace(0, 1, 90)]
    o = turned("glass", rings, material, n)
    if facets:
        o.data.polygons.foreach_set("use_smooth", [True] * len(o.data.polygons))
    return o


def ruby():
    bottom = -84
    tumbler(glass("ruby", (0.93, 0.03, 0.035), 9, 0.02, 0.05, (1.0, 0.045, 0.03)), 62, 100, bottom, 22, 8, 13, bulge=10)
    tealight(wax("inside", (0.95, 0.88, 0.76), 0.5, (1.0, 0.55, 0.3), 0.4), 88, -69,
             lambda a, y: -28 * min(1, max(0, -y / 69)) ** 1.7)  # poured: it fills the bowl


def cobalt():
    bottom = -150
    tumbler(glass("cobalt", (0.07, 0.22, 0.96), 8, 0.02, 0.05, (0.09, 0.24, 1.0)), 66, 74, bottom, 16, 7, 14, bulge=3)
    tealight(wax("inside", (0.96, 0.92, 0.84), 0.6, (1.0, 0.62, 0.40), 0.4), 63, -118)


def candlestick():
    m = wax("altar", (0.95, 0.90, 0.80), 0.42, (1.0, 0.62, 0.36), 0.4, tint=(0.97, 0.94, 0.87))
    wax_body(m, 25, -86, rim_of(3, 11, 2.6, 2.6), pool=0.6, seed=3.0, lumps=0.7, wall=5, drips=((-1.1, 4.5, 58, 4.5), (-2.4, 4, 36, 4)), n=260)
    metal = bronze()
    lathe("stick", [(0.1, -84), (24, -84), (29, -80), (30, -76), (50, -73), (57, -69), (59, -71), (54, -77), (32, -82), (17, -87), (12, -92),
                    (15, -97), (22, -103), (24, -109), (18, -116), (11, -121), (9, -127), (10, -134), (14, -141), (24, -145), (27, -149),
                    (22, -153), (24, -158), (42, -163), (60, -170), (72, -178), (76, -184), (78, -188), (77, BASE), (0.1, BASE)], metal, 200, 9)


def oil_lamp():
    """A clay lamp like those of the first Christians: a round body, its filling hole, a spout and a ring to hold it by."""
    m = clay()
    n, k = 260, 130
    cx, cy = 74, 34  # the body is to one side of the flame and behind it
    bottom, top = -58, 6
    verts, faces = [], []
    toward = math.atan2(-cy, -cx)
    for j in range(k + 1):
        v = j / k
        for i in range(n):
            a = 2 * math.pi * i / n
            d = abs(math.atan2(math.sin(a - toward), math.cos(a - toward)))
            spout = math.exp(-(d / 0.30) ** 2)
            if v < 0.62:  # the belly
                p = v / 0.62
                r = 34 + (66 - 34) * math.sin(p * math.pi / 2) ** 0.8
                z = bottom + (top - bottom) * (1 - math.cos(p * math.pi / 2)) ** 0.92
                r += spout * 27 * p ** 1.3
            elif v < 0.86:  # the shoulder, with its beaded ring
                p = (v - 0.62) / 0.24
                r = 66 - 36 * p + spout * 27 * (1 - p) ** 0.7
                z = top + 5 * math.sin(p * math.pi) - 5 * p + (2.4 * math.exp(-((p - .42) / .10) ** 2)) * (1 + 0.55 * math.sin(a * 34)) * (1 - spout)
            else:  # the hole
                p = (v - 0.86) / 0.14
                r = 30 - 15 * min(1, p * 1.6)
                z = top - 5 - 34 * max(0, p - 0.35)
            q = 1 + 0.012 * fbm(math.cos(a) * 2, math.sin(a) * 2, z * 0.03)
            verts.append((cx + r * q * math.cos(a), cy + r * q * math.sin(a), z))
    for j in range(k):
        for i in range(n):
            h = (i + 1) % n
            faces.append((j * n + i, j * n + h, (j + 1) * n + h, (j + 1) * n + i))
    faces.append(tuple(reversed(range(n))))
    faces.append(tuple(k * n + i for i in range(n)))
    mesh("lamp", verts, faces, m)
    # The mouth of the spout, soaked in oil and blackened.
    soot = Mat("soot", Base_Color=(0.018, 0.012, 0.009), Roughness=0.55).grain(30, 0.4, 6).m
    lathe("mouth", [(17, -8), (18, -2), (15.5, 2.2), (12, 1), (10.5, -5), (0.1, -6)], m, 90, 8)
    oil = Mat("oil", Base_Color=(0.85, 0.55, 0.12), Transmission_Weight=0.85, Roughness=0.02, IOR=1.47).m
    turned("oil", [lambda a, r=r: (r, -1.2 + 0.7 * (r / 11.5) ** 4) for r in (0.1, 4, 8, 10, 11.4)], oil, 60, cap=False)
    turned("burnt", [lambda a, r=r, z=z: (r * (1 + .06 * math.sin(5 * a)), z) for r, z in ((15.2, 2.45), (13.6, 2.6), (12.2, 1.6))], soot, 60, cap=False)
    # The ring at the back.
    bpy.ops.mesh.primitive_torus_add(major_radius=19 * U, minor_radius=6.4 * U, major_segments=80, minor_segments=28,
                                     location=((cx + 78) * U, (cy + 26) * U, -10 * U), rotation=(math.pi / 2, 0, math.atan2(cy, cx) * 0.9))
    bpy.ops.object.shade_smooth()
    bpy.context.object.data.materials.append(m)


def crystal():
    bottom = -84
    m = Mat("crystal", Base_Color=(1, 1, 1), Transmission_Weight=1.0, Roughness=0.0, IOR=1.56).m
    tumbler(m, 70, 92, bottom, 22, 13, 20, facets=20, n=720)
    tealight(wax("inside", (0.95, 0.89, 0.78), 0.5, (1.0, 0.58, 0.33), 0.4), 62, -40)


KINDS = [amber, ivory, beeswax, ruby, white, paschal, cobalt, candlestick, oil_lamp, crystal]
FLOOR = {3: -85.0, 6: -151.0, 8: -59.0, 9: -85.0}


# ── The scene ─────────────────────────────────────────────────────────────────────────────────────────────────
def wick(lit):
    """Braided cotton, charred and bent by its own weight; its tip is a live ember."""
    m = Mat("wick", Base_Color=(0.0016, 0.0011, 0.0009), Roughness=1.0, Specular_IOR_Level=0.04).grain(90, 0.8, 5, stretch=(1, 1, 0.4))
    pts = [(0.8, -4), (0.9, 3), (0.2, 11), (-1.6, 19), (-3.4, 25), (-3.2, 28.5)]
    curve = bpy.data.curves.new("wick", "CURVE")
    curve.dimensions, curve.bevel_depth, curve.bevel_resolution = "3D", 1.55 * U, 5
    s = curve.splines.new("NURBS")
    s.points.add(len(pts) - 1)
    for p, (x, z) in zip(s.points, pts):
        p.co, p.radius = (x * U, 0, z * U, 1), 1.12 - 0.012 * z
    s.use_endpoint_u, s.order_u, curve.use_fill_caps = True, 4, True
    o = bpy.data.objects.new("wick", curve)
    bpy.context.collection.objects.link(o)
    curve.materials.append(m.m)
    if lit:
        where = m.node("ShaderNodeTexCoord")
        axis = m.node("ShaderNodeSeparateXYZ")
        m.link(where, "Object", axis, "Vector")
        heat = m.node("ShaderNodeMapRange")
        m.link(axis, "Z", heat, 0)
        heat.inputs["From Min"].default_value, heat.inputs["From Max"].default_value = 0.245, 0.285
        heat.inputs["To Min"].default_value, heat.inputs["To Max"].default_value = 0.0, 5.0
        m.set(Emission_Color=(1.0, 0.16, 0.015))
        m.t.links.new(heat.outputs[0], m.b.inputs["Emission Strength"])


def flame(lean, power):
    """The light itself: a body of glowing gas the eye does not see here, because the app draws it alive."""
    m = bpy.data.materials.new("flame")
    m.use_nodes = True
    t = m.node_tree
    t.nodes.clear()
    out, glow = t.nodes.new("ShaderNodeOutputMaterial"), t.nodes.new("ShaderNodeEmission")
    glow.inputs["Color"].default_value = (1.0, 0.52, 0.17, 1)
    glow.inputs["Strength"].default_value = power
    # Behind the glass the eye would see this body as well: it only lights and is mirrored.
    path, seen, some = t.nodes.new("ShaderNodeLightPath"), t.nodes.new("ShaderNodeMath"), t.nodes.new("ShaderNodeMath")
    t.links.new(path.outputs["Diffuse Depth"], seen.inputs[0])
    t.links.new(path.outputs["Glossy Depth"], seen.inputs[1])
    some.operation, some.inputs[1].default_value, some.inputs[2].default_value = "MULTIPLY_ADD", power, 0.0
    some.use_clamp = False
    limit = t.nodes.new("ShaderNodeClamp")
    t.links.new(seen.outputs[0], limit.inputs[0])
    t.links.new(limit.outputs[0], some.inputs[0])
    t.links.new(some.outputs[0], glow.inputs["Strength"])
    t.links.new(glow.outputs[0], out.inputs["Surface"])
    n, k = 40, 28
    verts, faces = [], []
    for j in range(k + 1):
        u = j / k
        r = 12.5 * (1 - u) ** 0.8 * smoothstep(0, 0.3, u) ** 0.3 + 0.05
        for i in range(n):
            a = 2 * math.pi * i / n
            verts.append((r * math.cos(a) - 1 + lean * u ** 1.4, r * math.sin(a), 13 + 76 * u))
    for j in range(k):
        for i in range(n):
            h = (i + 1) % n
            faces.append((j * n + i, j * n + h, (j + 1) * n + h, (j + 1) * n + i))
    o = mesh("flame", verts, faces, m)
    o.visible_camera = False
    return o


def light(name, where, size, power, colour, at=(0, 0, -0.4)):
    d = bpy.data.lights.new(name, "AREA")
    d.shape, d.size, d.size_y, d.energy, d.color = "RECTANGLE", size[0], size[1], power, colour
    o = bpy.data.objects.new(name, d)
    o.location = where
    o.rotation_euler = (Vector(at) - Vector(where)).to_track_quat("-Z", "Y").to_euler()
    bpy.context.collection.objects.link(o)


def scene(kind, variant, scale, samples):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    s = bpy.context.scene
    s.render.engine = "CYCLES"
    c = s.cycles
    c.device, c.samples, c.use_adaptive_sampling, c.adaptive_threshold = "CPU", samples, True, 0.015
    c.use_denoising, c.denoiser = True, "OPENIMAGEDENOISE"
    c.max_bounces, c.transmission_bounces, c.glossy_bounces, c.volume_bounces, c.transparent_max_bounces = 20, 16, 8, 2, 16
    c.caustics_refractive, c.caustics_reflective, c.blur_glossy, c.sample_clamp_indirect = True, True, 0.6, 6.0
    lit = variant in ("l", "r")
    KINDS[kind]()
    wick(lit)
    floor = FLOOR.get(kind, BASE - 0.5)
    mask = variant == "mask"
    if not mask:
        wood = table_top()
        f = mesh("table", [(-900, -1000, floor), (900, -1000, floor), (900, 900, floor), (-900, 900, floor)], [(0, 1, 2, 3)], wood)
        f.name = "table"
    if lit:
        flame(-13 if variant == "l" else 13, 105.0)
    # The room: hardly any light, warm above and cold behind, which draws the far edge of glass, wax and metal.
    world = bpy.data.worlds.new("room")
    s.world = world
    world.use_nodes = True
    sky = world.node_tree.nodes["Background"]
    sky.inputs["Color"].default_value, sky.inputs["Strength"].default_value = (0.35, 0.40, 0.55, 1), 0.012 if lit else 0.05
    k = 1.0 if lit else 1.7
    light("window", (-4.4, 3.6, 3.4), (1.6, 3.4), (70 if lit else 187), (0.72, 0.80, 1.0))
    light("side", (4.6, 1.6, 1.8), (0.9, 3.0), (34 if lit else 102), (0.85, 0.87, 1.0))
    light("room", (1.2, -6.0, 4.4), (4.0, 2.0), 42 * k, (1.0, 0.86, 0.70))
    light("card", (0.8, -9.0, -0.6), (5.0, 3.0), 56 * k, (1.0, 0.76, 0.50))
    # A long lens a little above the flame, as someone who kneels before it sees it.
    cam = bpy.data.cameras.new("eye")
    eye = bpy.data.objects.new("eye", cam)
    bpy.context.collection.objects.link(eye)
    distance, up = 15.0, math.radians(13.5)
    eye.location = (0, -distance * math.cos(up), distance * math.sin(up))
    eye.rotation_euler = (math.pi / 2 - up, 0, 0)
    cam.sensor_fit, cam.sensor_width = "HORIZONTAL", 36
    cam.lens = 36 * distance / (W * U)
    cam.shift_y = (FOOT - H / 2) / W
    s.camera = eye
    s.render.resolution_x, s.render.resolution_y, s.render.resolution_percentage = int(W * scale), int(H * scale), 100
    s.render.film_transparent = mask
    # Nothing but dark above the candle.
    s.render.use_border, s.render.border_min_y, s.render.border_max_y = True, 0.0, 1 - 185 / H
    s.render.border_min_x, s.render.border_max_x = 0.0, 1.0
    s.render.image_settings.file_format, s.render.image_settings.color_mode = "PNG", "RGBA"
    s.view_settings.view_transform = "Filmic"
    s.view_settings.look = "High Contrast"
    s.view_settings.exposure = 0.0 if lit else 0.4
    if mask:
        c.samples, c.use_denoising, c.max_bounces = 16, False, 1


if __name__ == "__main__":
    a = argparse.ArgumentParser()
    a.add_argument("out")
    a.add_argument("--only", default=",".join(map(str, range(len(KINDS)))))
    a.add_argument("--variants", default="l,r,off,mask")
    a.add_argument("--scale", type=float, default=2.5)
    a.add_argument("--samples", type=int, default=56)
    a.add_argument("--draft", action="store_true")
    o = a.parse_args(sys.argv[1:])
    if o.draft:
        o.scale, o.samples = 1, 48
    os.makedirs(o.out, exist_ok=True)
    for kind in map(int, o.only.split(",")):
        for variant in o.variants.split(","):
            scene(kind, variant, o.scale, o.samples)
            bpy.context.scene.render.filepath = os.path.join(os.path.abspath(o.out), f"{kind}-{variant}.png")
            bpy.ops.render.render(write_still=True)
            print("DONE", kind, variant, flush=True)
