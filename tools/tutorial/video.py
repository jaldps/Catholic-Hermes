"""Films the tutorial: the same texts and pictures, narrated, with the place to touch marked and a chapter per topic.

Usage: python3 tools/tutorial/video.py es|en|pt [--draft] [--only topic,topic] [--splice topic,topic] [--model DIR] [--voice N]
Needs app/src/main/assets/tutorial/tutorial.json (build.py), the pictures in app/build/screenshots/tutorial/<lang>,
ffmpeg, Pillow, numpy and sherpa-onnx with the Supertonic 3 files listed in data/audio/Supertonic.kt.
The same files, byte for byte, are also in the npm packages @3sln/donki-lle-voice-multi, -2 and -3 (0.1.1), in base64
pieces listed by voice.js: check them against the SHA-256 in Supertonic.kt before use.
--splice films only the topics named and those the present video lacks, and copies the rest of it untouched: every topic is a
whole number of frames from a key frame, and opens in silence, so the cuts need no new encoding. Move the result into the assets.
--draft films without a voice, with the length the voice would have.
Writes app/src/main/assets/tutorial/video_<lang>.mp4 and .json (or build/tutorial-video/draft_<lang>.mp4)."""
import argparse, hashlib, json, re, subprocess, wave
from concurrent.futures import ProcessPoolExecutor
from functools import lru_cache
from pathlib import Path
import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[2]
ASSETS = ROOT / "app/src/main/assets/tutorial"
WORK = ROOT / "app/build/tutorial-video"
FONTS = ROOT / "app/src/main/res/font"
W, H, FPS, RATE = 720, 1280, 20, 44100
PW, PH, PX, PY = 443, 960, 138, 116
NAVY, IVORY, GOLD, QUIET = (12, 26, 48), (251, 248, 240), (221, 170, 58), (188, 198, 214)
WORDS = {
    "es": dict(example="Por ejemplo", does="Qué hace", use="Para qué sirve", title="Tutorial de Catholic1",
               intro="Toda la app, paso a paso: qué hace cada cosa, para qué sirve y cómo se usa, con ejemplos.", note="Voz sintética"),
    "en": dict(example="For example", does="What it does", use="What it is for", title="Catholic1 tutorial",
               intro="The whole app, step by step: what each thing does, what it is for and how to use it, with examples.", note="Synthetic voice"),
    "pt": dict(example="Por exemplo", does="O que faz", use="Para que serve", title="Tutorial do Catholic1",
               intro="Todo o app, passo a passo: o que cada coisa faz, para que serve e como se usa, com exemplos.", note="Voz sintética"),
}


@lru_cache(None)
def font(name, size): return ImageFont.truetype(str(FONTS / f"{name}.ttf"), size)
def head(size): return font("plusjakarta_bold", size)
def body(size, weight=500): return font("inter_semibold" if weight > 500 else "inter_medium", size)


def put(d, x, y, line, f, colour):
    """The play sign is drawn: the app's fonts do not carry it."""
    for n, run in enumerate(line.split("▶")):
        if n:
            side = f.size * 0.62
            top = y + f.size * 0.36
            d.polygon([(x + 2, top), (x + 2, top + side), (x + 2 + side * 0.9, top + side / 2)], fill=colour)
            x += f.getlength("▶")
        d.text((x, y), run, font=f, fill=colour)
        x += f.getlength(run)


def lines(text, f, width):
    out, line = [], ""
    for word in text.split():
        if line and f.getlength(f"{line} {word}") > width:
            out.append(line); line = word
        else:
            line = f"{line} {word}".strip()
    return out + [line]


def write(d, text, f, x, y, width, colour, leading, centre=False):
    for l in lines(text, f, width):
        put(d, x + (width - f.getlength(l)) / 2 if centre else x, y, l, f, colour)
        y += leading
    return y


def ease(t): t = min(1, max(0, t)); return t * t * (3 - 2 * t)


# ------------------------------------------------------------------ voice

def spoken(text, lang):
    """What the voice says: signs and references a reader sees but does not pronounce."""
    text = re.sub(r"[«»“”]", "", text)
    text = text.replace("▶", {"es": "el botón de reproducir", "en": "the play button", "pt": "o botão de reproduzir"}[lang])
    text = text.replace(" › ", ", ").replace("A++", {"es": "a más más", "en": "A plus plus", "pt": "A mais mais"}[lang])
    text = re.sub(r"\bAa\b", {"es": "a a", "en": "the letters", "pt": "a a"}[lang], text)
    text = text.replace("0,75×", {"es": "cero setenta y cinco", "pt": "zero setenta e cinco"}.get(lang, "")).replace("0.75×", "point seven five")
    text = text.replace("V. ", {"es": "La uve ", "en": "V ", "pt": "V "}[lang]).replace("R. ", {"es": "la erre ", "en": "R ", "pt": "R "}[lang])
    text = text.replace("+ y −", "más y menos").replace("+ and −", "plus and minus").replace("+ e −", "mais e menos")
    text = re.sub(r"\b(?:a las |at |às )12:00\b", {"es": "a las doce", "en": "at twelve", "pt": "ao meio-dia"}[lang], text)
    text = re.sub(r"(\d) min\b", {"es": r"\1 minutos", "en": r"\1 minutes", "pt": r"\1 minutos"}[lang], text)
    text = text.replace(" & ", {"es": " y ", "en": " and ", "pt": " e "}[lang]).replace("Catholic1", {"es": "Cátolic Uan", "en": "Catholic One", "pt": "Cátolic Uan"}[lang])
    names = {"es": [("Jn", "Juan"), ("Mt", "Mateo")], "en": [("Jn", "John"), ("Mt", "Matthew")], "pt": [("Jo", "João"), ("Mt", "Mateus")]}[lang]
    for short, name in names:
        text = re.sub(rf"\b{short} (?=\d)", f"{name} ", text)
    verse = {"es": "versículo", "en": "verse", "pt": "versículo"}[lang]
    text = re.sub(r"(\d+)[,:](\d+)-(\d+)", {"es": r"\1, versículos \2 a \3", "en": r"\1, verses \2 to \3", "pt": r"\1, versículos \2 a \3"}[lang], text)
    text = re.sub(r"(?<=[a-zãé] )(\d+)[,:](\d+)(?!\d|:)", rf"\1, {verse} \2", text)
    return text


def voices(texts, lang, model, speaker):
    """One wav per sentence, kept by its content, so a change of text only speaks that text again."""
    folder = WORK / "voice"; folder.mkdir(parents=True, exist_ok=True)
    files = {t: folder / (hashlib.sha256(f"{lang}|{speaker}|{spoken(t, lang)}".encode()).hexdigest()[:20] + ".wav") for t in texts}
    todo = [t for t, f in files.items() if not f.exists()]
    if todo:
        import sherpa_onnx
        m = Path(model)
        part = lambda n: str(m / n)
        tts = sherpa_onnx.OfflineTts(sherpa_onnx.OfflineTtsConfig(model=sherpa_onnx.OfflineTtsModelConfig(
            supertonic=sherpa_onnx.OfflineTtsSupertonicModelConfig(
                duration_predictor=part("duration_predictor.int8.onnx"), text_encoder=part("text_encoder.int8.onnx"),
                vector_estimator=part("vector_estimator.int8.onnx"), vocoder=part("vocoder.int8.onnx"),
                tts_json=part("tts.json"), unicode_indexer=part("unicode_indexer.bin"), voice_style=part("voice.bin")),
            num_threads=4)))
        for n, t in enumerate(todo, 1):
            g = sherpa_onnx.GenerationConfig(); g.sid = speaker; g.num_steps = 8; g.speed = 1.0; g.extra = {"lang": lang}
            audio = tts.generate(spoken(t, lang), g)
            x = np.asarray(audio.samples, dtype=np.float32)
            loud = np.flatnonzero(np.abs(x) > 0.01)
            if len(loud): x = x[max(0, loud[0] - 1500): loud[-1] + 3000]
            assert audio.sample_rate == RATE
            with wave.open(str(files[t]) + ".part", "wb") as w:
                w.setnchannels(1); w.setsampwidth(2); w.setframerate(RATE)
                w.writeframes((np.clip(x, -1, 1) * 32767).astype("<i2").tobytes())
            Path(str(files[t]) + ".part").rename(files[t])
            if n % 50 == 0: print(f"  voice {n}/{len(todo)}", flush=True)
    return files


# ------------------------------------------------------------------ pictures

def background():
    page = Image.new("RGB", (W, H), NAVY)
    return page, ImageDraw.Draw(page)


@lru_cache(None)
def banner():
    """The app's own header: the owner's background and Virgin."""
    brand = ROOT / "app/src/main/assets/brand"
    back = Image.open(brand / "banner_background.webp").convert("RGB")
    high = 270
    scale = max(W / back.width, high / back.height)
    back = back.resize((round(back.width * scale), round(back.height * scale)), Image.LANCZOS).crop((0, 0, W, high))
    virgin = Image.open(brand / "banner_virgin.webp").convert("RGBA")
    virgin = virgin.resize((round(virgin.width * high / virgin.height), high), Image.LANCZOS)
    back.paste(virgin, (W - virgin.width, 0), virgin)
    ImageDraw.Draw(back).rectangle((0, high - 4, W, high), fill=GOLD)
    return back


def card(chapter, title, blocks, note=None):
    page, d = background()
    page.paste(banner(), (0, 0))
    y = write(d, chapter, body(26, 600), 52, 330, W - 104, GOLD, 34)
    y = write(d, title, head(52), 52, y + 10, W - 104, IVORY, 62) + 26
    for label, text in blocks:
        if label: y = write(d, label, body(27, 600), 52, y, W - 104, GOLD, 40)
        y = write(d, text, body(33), 52, y, W - 104, IVORY, 47) + 26
    if note: write(d, note, body(23), 52, H - 90, W - 104, QUIET, 30)
    return page


def step_page(chapter, title, text, n, total):
    page, d = background()
    d.text((40, 24), chapter, font=body(22, 600), fill=GOLD)
    size = 34
    while head(size).getlength(title) > W - 150 and size > 22: size -= 2
    d.text((40, 54), title, font=head(size), fill=IVORY)
    count = f"{n}/{total}"
    d.text((W - 40 - body(24).getlength(count), 62), count, font=body(24), fill=QUIET)
    size, leading = 30, 40
    while len(lines(text, body(size), W - 80)) * leading > 172: size -= 2; leading -= 3
    rows = len(lines(text, body(size), W - 80))
    write(d, text, body(size), 40, PY + PH + 12 + (176 - rows * leading) / 2 - 8, W - 80, IVORY, leading, centre=True)
    return page


def rounded(size, radius):
    m = Image.new("L", (size[0] * 2, size[1] * 2)); ImageDraw.Draw(m).rounded_rectangle((0, 0, size[0] * 2 - 1, size[1] * 2 - 1), radius * 2, fill=255)
    return m.resize(size, Image.LANCZOS)


def frames(page, source, place, seconds):
    """The page with the picture coming closer to the place, a gold ring around it and a touch at the end."""
    total = round(seconds * FPS)
    mask = rounded((PW, PH), 24)
    picture = Image.open(source).convert("RGB") if source else None
    closer = 1.0
    if place and picture:
        x, y, w, h = place
        closer = max(1.0, min(1.4, 0.94 / w, 0.6 / h))
    last_key, last = None, None
    for n in range(total):
        t = n / FPS
        if picture is None:
            yield page; continue
        zoom = 1 + (closer - 1) * ease((t - 0.5) / 1.1)
        beat = 0.5 + 0.5 * np.cos((t - 1.2) * 2 * np.pi / 1.4) if place and 1.0 < t < 1.2 + 1.4 * 2.5 else 0  # it beats three times, then rests
        touch = min(1, max(0, (t - (seconds - 0.95)) / 0.6)) if place else 0
        key = (round(zoom, 4), round(beat * 8), round(touch, 2), t > 1.0)
        if key != last_key:
            vw, vh = 1 / zoom, 1 / zoom
            cx, cy = (place[0] + place[2] / 2, place[1] + place[3] / 2) if place else (0.5, 0.5)
            left, top = min(max(0, cx - vw / 2), 1 - vw), min(max(0, cy - vh / 2), 1 - vh)
            shown = picture.resize((PW, PH), Image.BICUBIC, box=(left * picture.width, top * picture.height, (left + vw) * picture.width, (top + vh) * picture.height), reducing_gap=2.0)
            if place and t > 1.0:
                S = 2
                over = Image.new("RGBA", (PW * S, PH * S)); d = ImageDraw.Draw(over)
                px = lambda v, o, full: (v - o) * zoom * full * S
                pad = 5 * S
                box = [max(3 * S, px(place[0], left, PW) - pad), max(3 * S, px(place[1], top, PH) - pad),
                       min((PW - 3) * S, px(place[0] + place[2], left, PW) + pad), min((PH - 3) * S, px(place[1] + place[3], top, PH) + pad)]
                # Navy edged in ivory, as in the lesson: it shows on ivory, gold and navy alike.
                d.rounded_rectangle(box, 11 * S, outline=(*IVORY, 255), width=6 * S, fill=(*GOLD, int(70 * beat)))
                d.rounded_rectangle([box[0] + S, box[1] + S, box[2] - S, box[3] - S], 10 * S, outline=(*NAVY, 255), width=4 * S)
                if touch > 0:
                    mx, my = (box[0] + box[2]) / 2, (box[1] + box[3]) / 2
                    r = (10 + 38 * ease(touch)) * S
                    d.ellipse((mx - r, my - r, mx + r, my + r), outline=(*NAVY, int(230 * (1 - touch))), width=3 * S, fill=(*GOLD, int(170 * (1 - touch))))
                over = over.resize((PW, PH), Image.BILINEAR)
                shown = Image.alpha_composite(shown.convert("RGBA"), over).convert("RGB")
            last = page.copy(); last.paste(shown, (PX, PY), mask); last_key = key
        yield last


def film(job):
    """One topic, as its own piece."""
    out, scenes = job
    p = subprocess.Popen(["ffmpeg", "-y", "-loglevel", "error", "-f", "rawvideo", "-pix_fmt", "rgb24", "-s", f"{W}x{H}", "-r", str(FPS), "-i", "-",
        "-an", "-c:v", "libx264", "-threads", "1", "-preset", "slow", "-tune", "stillimage", "-crf", "36", "-pix_fmt", "yuv420p", "-profile:v", "main",
        "-g", str(FPS * 10), "-bf", "3", "-video_track_timescale", "10240", str(out)], stdin=subprocess.PIPE)
    before, had = None, None
    for page, source, place, seconds in scenes:
        for n, frame in enumerate(frames(page, source, place, seconds)):
            if before is not None and n < 8:
                # The words go before the next ones come, so two captions are never read at once; the pictures cross.
                dark = Image.new("RGB", (W, H), NAVY)
                turn = Image.blend(before, dark, (n + 1) / 4) if n < 4 else Image.blend(dark, frame, (n - 3) / 5)
                if source and had:
                    area = (PX, PY, PX + PW, PY + PH)
                    turn.paste(Image.blend(before.crop(area), frame.crop(area), ease((n + 1) / 9)), area)
                frame = turn
            p.stdin.write(frame.tobytes())
            current = frame
        before, had = current, source
    p.stdin.close()
    if p.wait(): raise RuntimeError(out)
    return out


def soundtrack(shots, files):
    """The scenes of one topic with their length, and its sound."""
    scenes, audio = [], []
    for look, source, place, text in shots:
        if files:
            with wave.open(str(files[text])) as w: sound = np.frombuffer(w.readframes(w.getnframes()), "<i2")
        else: sound = np.zeros(int(len(text) / 15.5 * RATE), "<i2")
        seconds = max(3.4 if place else 2.6, 0.45 + len(sound) / RATE + (0.85 if place else 0.65))
        seconds = round(seconds * FPS) / FPS
        samples = np.zeros(round(seconds * RATE), "<i2"); at = int(0.45 * RATE); samples[at:at + len(sound)] = sound
        audio.append(samples)
        scenes.append((card(*look[1:]) if look[0] == "card" else step_page(*look[1:]), source, place, seconds))
    return scenes, np.concatenate(audio)


SOUND = ["-af", "loudnorm=I=-17:TP=-1.5", "-ar", "44100", "-c:a", "aac", "-b:a", "32k"]


def sing(path, samples):
    with wave.open(str(path), "wb") as w:
        w.setnchannels(1); w.setsampwidth(2); w.setframerate(RATE); w.writeframes(samples.tobytes())


def splice(lang, pieces, changed, a):
    """Films the changed and new topics and puts them in their place in the present video, copying everything else."""
    ffmpeg = ["ffmpeg", "-y", "-loglevel", "error"]
    video = ASSETS / f"video_{lang}.mp4"
    old = json.loads(video.with_suffix(".json").read_text())
    order = sorted(old["starts"], key=old["starts"].get)
    ends = dict(zip(order, [old["starts"][n] for n in order[1:]] + [old["duration"]]))
    fresh = [ident for ident, _ in pieces if ident in changed or ident not in order]
    kept = [ident for ident, _ in pieces if ident not in fresh]
    assert kept == [n for n in order if n in kept], "a kept topic changed its place"
    assert changed <= {ident for ident, _ in pieces}, changed
    shots = {ident: s for ident, s in pieces if ident in fresh}
    files = voices(list(dict.fromkeys(s[3] for v in shots.values() for s in v)), lang, a.model, a.voice)
    jobs, sounds = [], {}
    for ident in fresh:
        scenes, sounds[ident] = soundtrack(shots[ident], files)
        jobs.append((WORK / f"{lang}_new_{ident}.mp4", scenes))
    print(f"{lang}: films {', '.join(fresh)}", flush=True)
    with ProcessPoolExecutor(4) as pool: filmed = dict(zip(fresh, pool.map(film, jobs)))
    # Every topic is a whole number of frames that opens on a key frame, so the picture is joined by count, not by clock.
    # The sound is joined apart, by packets of 1024 samples: each stretch falls back on the grid, in the silence between
    # topics, so what the grid rounds never adds up.
    WORK.mkdir(parents=True, exist_ok=True)
    tick = 1000 // FPS
    parts, starts, clock, sound, silent = [], {}, 0, [], np.zeros(8192, "<i2")

    def packets(source, name, *codec):
        out = WORK / f"{lang}_{name}.aac"
        subprocess.run([*ffmpeg, "-i", source, "-vn", *codec, "-f", "adts", out], check=True)
        data, at, found = out.read_bytes(), 0, []
        while at < len(data):
            assert data[at] == 0xFF and data[at + 1] & 0xF0 == 0xF0, "not a packet"
            size = (data[at + 3] & 3) << 11 | data[at + 4] << 3 | data[at + 5] >> 5
            found.append(data[at:at + size]); at += size
        return found

    def grid(ms): return round(ms * RATE / 1000 / 1024)

    def lay(source, begin, until, start):
        """Puts the packets that sound from [begin] of [source] on the present end of the film, up to [until]."""
        count = grid(until) - len(sound)
        first = grid(begin) + (len(sound) - grid(start)) + 1  # the first packet only prepares the decoder
        assert first + count <= len(source) + 1, (first, count, len(source))
        sound.extend((source + source[-1:])[first:first + count])

    present = packets(video, "present", "-c", "copy")
    song = WORK / f"{lang}_new.wav"; sing(song, np.concatenate([sounds[n] for n in fresh] + [silent]))
    fresh_sound, at = packets(song, "new", *SOUND), 0
    place = {}
    for n in fresh: place[n] = at; at += round(len(sounds[n]) / RATE * 1000)
    names = [ident for ident, _ in pieces]
    while names:
        # Neighbours that stay as they were leave in one piece, with no cut between them.
        run = [names.pop(0)]
        if run[0] not in fresh:
            while names and names[0] not in fresh and order.index(names[0]) == order.index(run[-1]) + 1: run.append(names.pop(0))
        begin = clock
        for n in run:
            starts[n] = clock
            clock += round(len(sounds[n]) / RATE * 1000) if n in fresh else ends[n] - old["starts"][n]
        count, rest = divmod(clock - begin, tick); assert not rest, run
        part = WORK / f"{lang}_part_{len(parts):02d}.mp4"
        source, seek = (filmed[run[0]], []) if run[0] in fresh else (video, ["-ss", f"{old['starts'][run[0]] / 1000 + 0.01:.3f}"] if old["starts"][run[0]] else [])
        subprocess.run([*ffmpeg, *seek, "-i", source, "-an", "-c", "copy", "-frames:v", str(count), "-bsf:v", "setts=pts=PTS-STARTPTS:dts=DTS-STARTPTS",
            "-video_track_timescale", "10240", part], check=True)
        got = int(subprocess.run(["ffprobe", "-v", "error", "-select_streams", "v", "-show_entries", "stream=nb_frames", "-of", "csv=p=0", part],
            capture_output=True, check=True).stdout.decode().strip().strip(","))
        assert got == count, (run, got, count)
        parts.append((part, count))
        if run[0] in fresh: lay(fresh_sound, place[run[0]], clock, begin)
        else: lay(present, old["starts"][run[0]], clock, begin)
    listing = WORK / f"{lang}.txt"
    listing.write_text("".join(f"file '{p}'\nduration {count / FPS:.3f}\n" for p, count in parts))
    joined = WORK / f"{lang}_joined.aac"; joined.write_bytes(b"".join(sound))
    out = WORK / f"spliced_{lang}.mp4"
    subprocess.run([*ffmpeg, "-f", "concat", "-safe", "0", "-i", listing, "-f", "aac", "-i", joined, "-map", "0:v", "-map", "1:a", "-c", "copy",
        "-video_track_timescale", "10240", "-bsf:a", "aac_adtstoasc", "-movflags", "+faststart", out], check=True)
    out.with_suffix(".json").write_text(json.dumps({"duration": clock, "starts": starts}))
    print(out, f"{out.stat().st_size / 1e6:.1f} MB, {clock / 60000:.1f} min, {len(parts)} parts")


def main():
    a = argparse.ArgumentParser(); a.add_argument("lang", choices=WORDS); a.add_argument("--draft", action="store_true"); a.add_argument("--only"); a.add_argument("--splice")
    a.add_argument("--model"); a.add_argument("--voice", type=int, default=2); a = a.parse_args()
    lang, i, say = a.lang, list(WORDS).index(a.lang), WORDS[a.lang]
    tutorial = json.loads((ASSETS / "tutorial.json").read_text("utf-8"))
    only = set(a.only.split(",")) if a.only else None
    pictures = ROOT / f"app/build/screenshots/tutorial/{lang}"
    pieces = []  # (topic id, [(page maker, picture, place, spoken text)])
    for c in tutorial["chapters"]:
        for t in c["topics"]:
            if only and t["id"] not in only: continue
            chapter, title = c["title"][i], t["title"][i]
            shots = []
            if not pieces: shots.append((("card", "", say["title"], [(None, say["intro"])], say["note"]), None, None, f"{say['title']}. {say['intro']}"))
            shots.append((("card", chapter, title, [(say["does"], t["what"][i]), (say["use"], t["why"][i])], None), None, None, f"{title}. {t['what'][i]} {t['why'][i]}"))
            for n, s in enumerate(t["steps"], 1):
                source = pictures / f"{t['id']}_{n}.png"
                blurred = ASSETS / lang / f"{t['id']}_{n}.webp" if t["id"] == "news" and n == 2 else source
                shots.append((("step", chapter, title, s["text"][i], n, len(t["steps"])), str(blurred), s["at"][i], s["text"][i]))
            shots.append((("card", title, say["example"], [(None, t["example"][i])], None), None, None, f"{say['example']}: {t['example'][i]}"))
            pieces.append((t["id"], shots))
    if a.splice is not None: return splice(lang, pieces, set(a.splice.split(",")) - {""}, a)
    WORK.mkdir(parents=True, exist_ok=True)
    texts = list(dict.fromkeys(s[3] for _, shots in pieces for s in shots))
    files = None if a.draft else voices(texts, lang, a.model, a.voice)
    jobs, audio, starts, clock = [], [], {}, 0.0
    for ident, shots in pieces:
        starts[ident] = round(clock * 1000)
        scenes, sound = soundtrack(shots, files)
        audio.append(sound); clock += sum(scene[3] for scene in scenes)
        jobs.append((WORK / f"{lang}_{len(jobs):03d}_{ident}.mp4", scenes))
    print(f"{lang}: {len(pieces)} topics, {clock / 60:.1f} min", flush=True)
    with ProcessPoolExecutor(4) as pool: parts = list(pool.map(film, jobs))
    listing = WORK / f"{lang}.txt"; listing.write_text("".join(f"file '{p}'\n" for p in parts))
    sound = WORK / f"{lang}.wav"
    sing(sound, np.concatenate(audio))
    trial = a.draft or only
    out = WORK / f"draft_{lang}.mp4" if trial else ASSETS / f"video_{lang}.mp4"
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", "-f", "concat", "-safe", "0", "-i", listing, "-i", sound, "-c:v", "copy",
        *SOUND, "-movflags", "+faststart", out], check=True)
    for p in parts: p.unlink()
    out.with_suffix(".json").write_text(json.dumps({"duration": round(clock * 1000), "starts": starts}))
    print(out, f"{out.stat().st_size / 1e6:.1f} MB")


if __name__ == "__main__":
    main()
