"""Builds the tutorial's bundled content from its sources.

  text/*.txt                                   -> app/src/main/assets/tutorial/tutorial.json
  app/build/screenshots/tutorial/<lang>/*.png  -> app/src/main/assets/tutorial/<lang>/<topic>_<n>.webp
  app/src/main/res/drawable*-nodpi/widget_*_preview.png -> the three pictures of «widgets»

Usage: python3 tools/tutorial/build.py [--check] [--only=topic,topic] [es en pt]
--only takes the pictures of those topics and leaves every other topic's pictures and places as they are.
It fails when a step has no picture, a picture has no step, or a text is missing in one language.
Order: TutorialShots*Test for each language, oratory.cjs for each language, then this."""
import json, re, sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
ROOT = HERE.parents[1]
SHOTS = ROOT / "app/build/screenshots"
OUT = ROOT / "app/src/main/assets/tutorial"
LANGS = [a for a in sys.argv[1:] if not a.startswith("-")] or ["es", "en", "pt"]
WIDTH, QUALITY = 480, 72


ONLY = next((set(a[7:].split(",")) for a in sys.argv[1:] if a.startswith("--only=")), None)


def parse():
    chapters, topic = [], None
    for file in sorted((HERE / "text").glob("*.txt")):
        for number, line in enumerate(file.read_text("utf-8").splitlines(), 1):
            if not line.strip() or line.startswith("# "):
                continue
            where = f"{file.name}:{number}"
            if line.startswith("## "):
                ident, *title = [p.strip() for p in line[3:].split(" | ")]
                assert len(title) == 3, where
                chapters.append({"id": ident, "title": title, "topics": []})
            elif line.startswith("@"):
                ident, target = line[1:].split()
                topic = {"id": ident, "open": target, "title": None, "what": None, "why": None, "steps": [], "example": None}
                chapters[-1]["topics"].append(topic)
            else:
                kind, texts = line[0], [p.strip() for p in line[2:].split(" | ")]
                assert len(texts) == 3 and all(texts), f"{where}: three languages expected"
                if kind == "s":
                    topic["steps"].append({"text": texts, "at": [None] * 3})
                else:
                    topic[{"t": "title", "w": "what", "y": "why", "e": "example"}[kind]] = texts
    return chapters


def widgets(lang):
    """Three phone home screens with the real widgets on a plain wallpaper."""
    from PIL import Image
    top, bottom = (0x9F, 0xAF, 0xC8), (0xD8, 0xAC, 0x89)
    folder = SHOTS / "tutorial" / lang
    groups = [["liturgical_day", "my_path"], ["practices", "temptations"], ["clock"]]
    for n, names in enumerate(groups, 1):
        ramp = Image.new("RGB", (1, 1782))
        for y in range(1782):
            ramp.putpixel((0, y), tuple(int(a + (b - a) * y / 1781) for a, b in zip(top, bottom)))
        page, y = ramp.resize((822, 1782)), 330
        for name in names:
            card = Image.open(ROOT / f"app/src/main/res/drawable{dict(es='-es', en='', pt='-pt')[lang]}-nodpi/widget_{name}_preview.png").convert("RGBA")
            width = 700 if card.width > card.height * 1.3 else 420
            card = card.resize((width, round(card.height * width / card.width)), Image.LANCZOS)
            page.paste(card, ((822 - width) // 2, y), card)
            y += card.height + 70
        page.save(folder / f"widgets_{n}.png")
    (folder / "widgets.txt").write_text("-\n-\n-")


def shrink(job):
    from PIL import Image, ImageFilter
    source, file = job
    picture = Image.open(source).convert("RGB")
    if source.stem == "news_2":
        # The day's headlines belong to Vatican News and would be out of date: only their place is shown.
        box = (0, 520, 822, 1600)
        picture.paste(picture.crop(box).filter(ImageFilter.GaussianBlur(14)), box[:2])
    picture = picture.resize((WIDTH, round(picture.height * WIDTH / picture.width)), Image.LANCZOS)
    picture.save(file, quality=QUALITY, method=6)
    return file.stat().st_size


def main():
    chapters, problems, bytes_ = parse(), [], 0
    topics = [t for c in chapters for t in c["topics"]]
    assert len({t["id"] for t in topics}) == len(topics), "repeated topic"
    for t in topics:
        for field in ("title", "what", "why", "example"):
            if not t[field]:
                problems.append(f"{t['id']}: no {field}")
    scenes = set(re.findall(r"^@(\w+)", (HERE / "scenes.txt").read_text("utf-8"), re.M))
    problems += [f"{s}: pictures without text" for s in scenes - {t["id"] for t in topics}]
    if ONLY:
        assert LANGS == ["es", "en", "pt"], "a topic is rebuilt in the three languages at once"
        present = {t["id"]: t for c in json.loads((OUT / "tutorial.json").read_text("utf-8"))["chapters"] for t in c["topics"]}
        for t in topics:
            if t["id"] in ONLY: continue
            same = t["id"] in present and len(present[t["id"]]["steps"]) == len(t["steps"])
            if not same: problems.append(f"{t['id']}: its steps changed, name it in --only")
            else: t["steps"] = [{**s, "at": o["at"]} for s, o in zip(t["steps"], present[t["id"]]["steps"])]
    mine = [t for t in topics if not ONLY or t["id"] in ONLY]
    for lang in LANGS:
        i = ["es", "en", "pt"].index(lang)
        folder = SHOTS / "tutorial" / lang
        if any(t["id"] == "widgets" for t in mine): widgets(lang)
        for t in mine:
            listing = folder / f"{t['id']}.txt"
            marks = listing.read_text().split("\n") if listing.exists() and listing.read_text() else []
            if len(marks) != len(t["steps"]):
                problems.append(f"{lang} {t['id']}: {len(t['steps'])} steps, {len(marks)} pictures")
                continue
            for step, mark in zip(t["steps"], marks):
                if mark != "-":
                    x, y, w, h = map(float, mark.split())
                    x2, y2 = min(1, x + w), min(1, y + h)
                    x, y = max(0, x), max(0, y)
                    step["at"][i] = [round(v, 4) for v in (x, y, x2 - x, y2 - y)]
    print("\n".join(problems) or "every step has its picture", f"\n{len(topics)} topics, {sum(len(t['steps']) for t in topics)} steps")
    if "--check" in sys.argv or (ONLY and problems):
        sys.exit(bool(problems))
    from concurrent.futures import ProcessPoolExecutor
    jobs = []
    for lang in LANGS:
        target = OUT / lang
        target.mkdir(parents=True, exist_ok=True)
        for old in target.glob("*.webp"):
            if not ONLY or old.stem.rsplit("_", 1)[0] in ONLY: old.unlink()
        for t in mine:
            for n in range(1, len(t["steps"]) + 1):
                source = SHOTS / "tutorial" / lang / f"{t['id']}_{n}.png"
                if source.exists():
                    jobs.append((source, target / f"{t['id']}_{n}.webp"))
    with ProcessPoolExecutor() as pool:
        bytes_ = sum(pool.map(shrink, jobs, chunksize=8))
    OUT.mkdir(parents=True, exist_ok=True)
    (OUT / "tutorial.json").write_text(json.dumps({"chapters": chapters}, ensure_ascii=False, separators=(",", ":")), "utf-8")
    print(f"{bytes_ / 1e6:.1f} MB of pictures")
    sys.exit(bool(problems))


if __name__ == "__main__":
    main()
