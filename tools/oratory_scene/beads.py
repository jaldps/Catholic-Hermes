"""Models and path-traces the rosary's beads for candlelight, with the candles' own tools and nothing of anyone else's.

Every piece hangs above the flame, so it is lit from below: straight, from half aside and from far aside; the app
mirrors those for the other half of the thread. `plain` and `matt` are a clear bead, with and without its shine, which
the app stains for the devotions whose beads have a colour of their own.

    v/bin/python tools/oratory_scene/beads.py OUT [--only small,large] [--sides 0,1,2] [--size 160] [--samples 160]

It leaves OUT/<piece>-<side>.png, each of a frame 48 units wide and high; `pack_beads.py` makes the app's sheet.
"""
import argparse
import math
import os
import sys

import bpy
import numpy as np
from mathutils import Vector

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from candles import U, Mat, fbm, lathe, light, mesh, smoothstep  # noqa: E402

FRAME = 48
SIDES = (0.0, 40.0, 68.0)


def brass(dark=0.0):
    m = Mat("brass", Base_Color=(0.95 - dark, 0.62 - dark * .8, 0.25 - dark * .3), Metallic=1.0, Roughness=0.27)
    m.grain(55, 0.10, 4, roughness=(0.2, 0.42))
    return m.m


def wood(dark=(0.17, 0.058, 0.018), pale=(0.52, 0.22, 0.075)):
    """Olive wood, turned and waxed: its veins run along the bead."""
    m = Mat("olive", Roughness=0.34, Coat_Weight=0.6, Coat_Roughness=0.10, Specular_IOR_Level=0.5,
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


def corpus(material):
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
    b.materials.append(material)


def cross(w, arm, up, down):
    return [(-w, up), (w, up), (w, w + 10), (arm, w + 10), (arm, 10 - w), (w, 10 - w), (w, -down), (-w, -down), (-w, 10 - w), (-arm, 10 - w), (-arm, w + 10), (-w, w + 10)]


def crucifix():
    metal = brass()
    slab(cross(2.9, 11.6, 18.4, 18.0), 2.4, brass(0.12), 0.7)
    o = slab(cross(1.9, 10.6, 17.4, 17.0), 2.4, wood((0.05, 0.016, 0.006), (0.20, 0.075, 0.026)), 0.3)
    o.location.y = -1.0 * U
    corpus(metal)
    ring_above(21.0, metal)


def oval(a, b, n=96):
    return [(a * math.cos(2 * math.pi * i / n), b * math.sin(2 * math.pi * i / n)) for i in range(n)]


def medal():
    metal = brass(0.05)
    slab(oval(11.0, 14.0), 1.6, metal, 0.7)
    a = np.linspace(0, 2 * math.pi, 40, endpoint=False)
    tube([(10.6 * math.cos(t), -1.5, 13.6 * math.sin(t)) for t in a], 0.75, metal, True)
    # The cross over the M of Mary.
    slab([(x * .52, z * .42 + 2.2) for x, z in cross(1.7, 8.0, 17.0, 6.0)], 1.2, metal, 0.35).location.y = -1.6 * U
    tube([(-5.2, -1.9, -7.8), (-4.6, -1.9, -.6), (-4.6, -1.9, -.6), (0, -1.9, -5.6), (0, -1.9, -5.6), (4.6, -1.9, -.6), (4.6, -1.9, -.6), (5.2, -1.9, -7.8)], 0.72, metal)
    tube([(-6.0, -1.9, -.2), (-2, -1.9, -.2), (2, -1.9, -.2), (6.0, -1.9, -.2)], 0.5, metal)
    ring_above(17.0, metal)


def knot():
    m = Mat("cord", Base_Color=(0.42, 0.24, 0.11), Roughness=0.86, Subsurface_Weight=0.1, Subsurface_Scale=0.02)
    m.grain(150, 0.5, 4)
    path = []
    for t in np.linspace(0, 2 * math.pi, 48, endpoint=False):
        path.append((3.4 * math.sin(3 * t) * 1.15, 2.0 * (math.cos(t) - 2 * math.cos(2 * t)) * .8, 2.0 * (math.sin(t) + 2 * math.sin(2 * t)) * .95))
    tube(path, 1.75, m.m, True)


def link():
    metal = brass(0.08)
    loop(-3.9, 3.3, 1.75, 0.62, metal, 0.25)
    loop(0, 2.7, 1.6, 0.62, metal, 1.35)
    loop(3.9, 3.3, 1.75, 0.62, metal, 0.25)


PIECES = {
    "small": lambda: (round_bead(10, wood(), wobble=0.012), caps(6.4, 9.2, brass())),
    "large": lambda: (round_bead(13.4, wood((0.11, 0.030, 0.011), (0.38, 0.125, 0.040)), 0.90, 0.012), caps(12.4, 11.6, brass(), 8)),
    "crucifix": crucifix, "medal": medal,
    "spacer": lambda: (round_bead(6.4, brass(), 0.8), caps(7.0, 5.2, brass(0.1))),
    "knot": knot, "link": link,
    "plain": lambda: (round_bead(10, clear(True)), caps(6.4, 9.2, brass())),
    "matt": lambda: round_bead(10, clear(False)),
    "plainlarge": lambda: (round_bead(13.4, clear(True), 0.90), caps(12.4, 11.6, brass(), 8)),
    "mattlarge": lambda: round_bead(13.4, clear(False), 0.90),
}


def scene(piece, side, size, samples):
    bpy.ops.wm.read_factory_settings(use_empty=True)
    s = bpy.context.scene
    s.render.engine = "CYCLES"
    c = s.cycles
    c.device, c.samples, c.use_adaptive_sampling, c.adaptive_threshold = "CPU", samples, True, 0.01
    c.use_denoising, c.denoiser, c.max_bounces, c.sample_clamp_indirect = True, "OPENIMAGEDENOISE", 10, 6.0
    PIECES[piece]()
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


if __name__ == "__main__":
    a = argparse.ArgumentParser()
    a.add_argument("out")
    a.add_argument("--only", default=",".join(PIECES))
    a.add_argument("--sides", default="0,1,2")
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
