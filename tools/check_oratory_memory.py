"""Memory walk of Mi oratorio's sound in desktop Chromium (Linux), for comparing two versions of
audio.js on the same assets. It is not a phone measurement: Android WebView, its sample rate and
its allocator differ, so the figures only show the shape (what is held when) and the difference.

Steps: page open and silent; candle plus Sicut cervus; ten switches between Vidi aquam and Sicut
cervus (peak sampled every 100 ms); music off (at once and after the release grace); pause; leave.
At each step a full garbage collection runs through the DevTools protocol before reading the
proportional set size (Pss from /proc/PID/smaps_rollup) of every renderer process.

Usage: python tools/check_oratory_memory.py [--audio OTHER_audio.js] [--label NAME] [--grace S]
Requires Python Playwright and Chromium, like tools/check_oratory.py. Linux only (/proc)."""
import argparse
import os
import threading
import time
from functools import partial
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from pathlib import Path

from playwright.sync_api import sync_playwright

parser = argparse.ArgumentParser()
parser.add_argument("--audio", help="serve this file as oratory/audio.js")
parser.add_argument("--label", default="branch")
parser.add_argument("--grace", type=float, default=32.0, help="seconds to wait after music off")
parser.add_argument("--gc-each-switch", action="store_true", help="force a garbage collection after each switch")
args = parser.parse_args()

assets = Path(__file__).resolve().parents[1] / "app/src/main/assets"
replacement = Path(args.audio).read_bytes() if args.audio else None


class Handler(SimpleHTTPRequestHandler):
    def do_GET(self):
        if replacement is not None and self.path.split("?")[0] == "/oratory/audio.js":
            self.send_response(200)
            self.send_header("Content-Type", "text/javascript")
            self.send_header("Content-Length", str(len(replacement)))
            self.end_headers()
            self.wfile.write(replacement)
            return
        super().do_GET()

    def log_message(self, *a):
        pass


server = ThreadingHTTPServer(("127.0.0.1", 0), partial(Handler, directory=str(assets)))
threading.Thread(target=server.serve_forever, daemon=True).start()
url = f"http://127.0.0.1:{server.server_port}/oratory/index.html?lang=es"
MiB = 1024 * 1024


def renderers():
    found = []
    for pid in os.listdir("/proc"):
        if not pid.isdigit():
            continue
        try:
            cmd = Path(f"/proc/{pid}/cmdline").read_bytes()
        except OSError:
            continue
        if b"--type=renderer" in cmd:
            found.append(pid)
    return found


def pss():
    total = 0
    for pid in renderers():
        try:
            for line in Path(f"/proc/{pid}/smaps_rollup").read_text().splitlines():
                if line.startswith("Pss:"):
                    total += int(line.split()[1]) * 1024
        except OSError:
            pass
    return total


def wait(page, expression, timeout=30.0):
    deadline = time.monotonic() + timeout
    while not page.evaluate(expression):
        if time.monotonic() > deadline:
            raise AssertionError(f"timed out waiting for {expression}")
        time.sleep(0.05)


rows = []
with sync_playwright() as playwright:
    browser = playwright.chromium.launch(executable_path=os.environ.get("ORATORY_CHROMIUM") or None)
    page = browser.new_page()
    cdp = page.context.new_cdp_session(page)
    cdp.send("Performance.enable")

    def held():
        return page.evaluate("Object.keys(OratoryAudio.TRACKS).filter(t=>mixer.loaded(t)).join(' ') || '—'")

    def state():
        return page.evaluate("mixer.audioState ? String(mixer.audioState()) : 'n/d'")

    def measure(step, peak=None, settle=1.0):
        for _ in range(2):
            cdp.send("HeapProfiler.collectGarbage")
        time.sleep(settle)
        heap = {m["name"]: m["value"] for m in cdp.send("Performance.getMetrics")["metrics"]}["JSHeapUsedSize"]
        rows.append((step, pss() / MiB, None if peak is None else peak / MiB, heap / MiB, held(), state()))

    page.goto(url)
    wait(page, "document.getElementById('grid').children.length > 200")
    page.evaluate("localStorage.clear()")
    page.reload()
    wait(page, "document.getElementById('grid').children.length > 200")
    measure("1 entrada, en silencio")
    page.click("#choose")
    page.check("#candleOn")
    wait(page, "mixer.playing('candle')==='candle'")
    page.select_option("#musicTrack", "sicut")
    wait(page, "mixer.playing('music')==='sicut'")
    time.sleep(2)
    measure("2 vela + Sicut cervus")
    top = [0]
    stop = threading.Event()

    def sample():
        while not stop.is_set():
            top[0] = max(top[0], pss())
            time.sleep(0.1)

    sampler = threading.Thread(target=sample)
    sampler.start()
    series = []
    started = time.monotonic()
    for i in range(10):
        chant = "vidi" if i % 2 == 0 else "sicut"
        page.select_option("#musicTrack", chant)
        wait(page, f"mixer.playing('music')==='{chant}'")
        time.sleep(0.8)
        if args.gc_each_switch:
            cdp.send("HeapProfiler.collectGarbage")
        series.append(pss() / MiB)
    elapsed = time.monotonic() - started
    stop.set()
    sampler.join()
    rows.append(("3a justo tras el 10.º cambio, antes de recolectar", pss() / MiB, None, None, held(), state()))
    measure("3 tras 10 cambios (termina en Sicut)", peak=top[0])
    page.uncheck("#musicOn")
    wait(page, "!mixer.playing('music') && mixer.playing('candle')==='candle'")
    measure("4a música apagada (2 s)", settle=2.0)
    time.sleep(args.grace)
    measure(f"4b música apagada (+{args.grace:.0f} s)")
    page.evaluate("pauseOratory()")
    measure("5 pausa (2 s)", settle=2.0)
    page.goto("about:blank")
    time.sleep(2)
    rows.append(("6 salida (about:blank)", pss() / MiB, None, None, "—", "—"))
    version = browser.version
    browser.close()
server.shutdown()

mode = " · GC tras cada cambio" if args.gc_each_switch else ""
print(f"\n### Memoria en Chromium {version} · {args.label}{mode}\n")
print("| Paso | PSS renderizadores (MiB) | Pico (MiB) | Montón JS (MiB) | Búferes en caché | AudioContext |")
print("|---|---:|---:|---:|---|---|")
for step, p, peak, heap, cached, st in rows:
    print(f"| {step} | {p:.1f} | {'' if peak is None else f'{peak:.1f}'} | {'' if heap is None else f'{heap:.1f}'} | {cached} | {st} |")
print(f"\nPSS tras cada cambio (MiB, {elapsed:.1f} s en total): " + ", ".join(f"{v:.0f}" for v in series))
