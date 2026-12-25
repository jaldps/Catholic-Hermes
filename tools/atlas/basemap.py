"""Base map of the Bible atlas from Natural Earth 1:10m (public domain).

python3 -I tools/atlas/basemap.py <folder with ne_10m_land.json, ne_10m_lakes.json, ne_10m_rivers_lake_centerlines.json> <out.json>
"""
import json
import math
import sys

WIDE = (-10.0, 9.0, 72.0, 47.0)
NEAR = (33.4, 29.0, 37.6, 34.8)  # the Holy Land, kept with more detail
RIVERS = {"Jordan", "Nile", "Euphrates", "Tigris", "Shatt al Arab", "Al Furat", "Firat", "Dicle", "Fırat", "Orontes", "Bahr el Jebel",
          "White Nile", "Blue Nile", "Damietta Branch", "Rosetta Branch", "Yarmuk", "Litani", "Al Asi"}
LAKES = {"Dead Sea", "Sea of Galilee", "Lake Tiberias", "Van Gölü", "Lake Van", "Lake Urmia", "Tuz Gölü"}


def clip(ring, box):
    """Sutherland-Hodgman: enough for filling, where edges along the frame are never stroked apart."""
    x0, y0, x1, y1 = box
    for inside, cross in (
        (lambda p: p[0] >= x0, lambda a, b: (x0, a[1] + (b[1] - a[1]) * (x0 - a[0]) / (b[0] - a[0]))),
        (lambda p: p[0] <= x1, lambda a, b: (x1, a[1] + (b[1] - a[1]) * (x1 - a[0]) / (b[0] - a[0]))),
        (lambda p: p[1] >= y0, lambda a, b: (a[0] + (b[0] - a[0]) * (y0 - a[1]) / (b[1] - a[1]), y0)),
        (lambda p: p[1] <= y1, lambda a, b: (a[0] + (b[0] - a[0]) * (y1 - a[1]) / (b[1] - a[1]), y1)),
    ):
        out = []
        for i, b in enumerate(ring):
            a = ring[i - 1]
            if inside(b):
                if not inside(a):
                    out.append(cross(a, b))
                out.append(b)
            elif inside(a):
                out.append(cross(a, b))
        ring = out
        if not ring:
            break
    return ring


def simplify(points, tolerance):
    """Douglas-Peucker, without recursion. [tolerance] is a function of the point, so the Holy Land keeps its shape."""
    if len(points) < 3:
        return points
    keep = {0, len(points) - 1}
    stack = [(0, len(points) - 1)]
    while stack:
        a, b = stack.pop()
        (ax, ay), (bx, by) = points[a], points[b]
        length = math.hypot(bx - ax, by - ay)
        best, at = 0.0, None
        for i in range(a + 1, b):
            x, y = points[i]
            d = abs((bx - ax) * (ay - y) - (ax - x) * (by - ay)) / length if length else math.hypot(x - ax, y - ay)
            d /= tolerance(points[i])
            if d > best:
                best, at = d, i
        if best > 1:
            keep.add(at)
            stack += [(a, at), (at, b)]
    return [points[i] for i in sorted(keep)]


def tolerance(p):
    return 0.0015 if NEAR[0] <= p[0] <= NEAR[2] and NEAR[1] <= p[1] <= NEAR[3] else 0.02


def flat(points):
    return [v for x, y in points for v in (round(x, 4), round(y, 4))]


def area(ring):
    return abs(sum(a[0] * b[1] - b[0] * a[1] for a, b in zip(ring, ring[1:] + ring[:1]))) / 2


def rings(name, folder, want=None):
    for f in json.load(open(f"{folder}/{name}", encoding="utf-8"))["features"]:
        if want and not ({f["properties"].get("name"), f["properties"].get("name_en")} & want):
            continue
        g = f["geometry"]
        if not g:
            continue
        for polygon in g["coordinates"] if g["type"] == "MultiPolygon" else [g["coordinates"]]:
            for index, ring in enumerate(polygon):
                yield index, [tuple(p[:2]) for p in ring[:-1]]


def main(folder, out):
    land, holes, lakes, rivers = [], [], [], []
    for index, ring in rings("ne_10m_land.json", folder):
        ring = clip(ring, WIDE)
        if len(ring) < 3 or area(ring) < 0.002:
            continue
        # A closed ring is cut at two far points, so the first and last do not collapse into each other.
        half = len(ring) // 2
        ring = simplify(ring[: half + 1], tolerance)[:-1] + simplify(ring[half:] + ring[:1], tolerance)[:-1]
        if len(ring) >= 3:
            (holes if index else land).append(flat(ring))
    for _, ring in rings("ne_10m_lakes.json", folder, LAKES):
        half = len(ring) // 2
        lakes.append(flat(simplify(ring[: half + 1], tolerance)[:-1] + simplify(ring[half:] + ring[:1], tolerance)[:-1]))
    for f in json.load(open(f"{folder}/ne_10m_rivers_lake_centerlines.json", encoding="utf-8"))["features"]:
        names = {f["properties"].get("name"), f["properties"].get("name_en")}
        if not f["geometry"] or not names & RIVERS:
            continue
        g = f["geometry"]
        for line in g["coordinates"] if g["type"] == "MultiLineString" else [g["coordinates"]]:
            line = [tuple(p[:2]) for p in line]
            if all(WIDE[0] <= x <= WIDE[2] and WIDE[1] <= y <= WIDE[3] for x, y in line):
                rivers.append(flat(simplify(line, tolerance)))
    json.dump({"bounds": WIDE, "land": land, "holes": holes, "lakes": lakes, "rivers": rivers}, open(out, "w"), separators=(",", ":"))
    print({k: (len(v), sum(map(len, v)) // 2) for k, v in (("land", land), ("holes", holes), ("lakes", lakes), ("rivers", rivers))})


if __name__ == "__main__":
    main(*sys.argv[1:])
