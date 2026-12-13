from pathlib import Path
import os
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from functools import partial
from threading import Thread
from playwright.sync_api import sync_playwright
root = Path(__file__).resolve().parent
server = ThreadingHTTPServer(("127.0.0.1", 0), partial(SimpleHTTPRequestHandler, directory=str(root)))
Thread(target=server.serve_forever, daemon=True).start()
with sync_playwright() as pw:
    browser = pw.chromium.launch(executable_path=os.environ.get("CHROMIUM_PATH", "/usr/lib/chromium/chromium"), args=["--no-sandbox","--disable-gpu","--disable-background-networking","--allow-file-access-from-files"])
    page = browser.new_page(viewport={"width": 1370, "height": 880})
    for scene in ("inicio","novena","rosario","coronilla"):
        page.goto(f"http://127.0.0.1:{server.server_port}/index.html?vista={scene}", wait_until="domcontentloaded", timeout=15000)
        page.locator(".device").last.wait_for()
        page.evaluate("document.fonts.ready")
        page.wait_for_function("Array.from(document.images).every(img => img.complete && img.naturalWidth > 0)")
        imgs = page.locator("img").evaluate_all("(images) => images.every(img => img.complete && img.naturalWidth > 0)")
        assert imgs, f"Images missing in {scene}"
        metrics = page.locator(".reading, .home-layout").evaluate_all("(nodes) => nodes.map(n => ({visible:n.clientHeight,full:n.scrollHeight}))")
        print(scene, metrics, flush=True)
        page.screenshot(path=root / "renders" / (scene+".png"), timeout=15000, animations="disabled")
        page.goto(f"http://127.0.0.1:{server.server_port}/index.html?vista={scene}&tam=compacto")
        page.evaluate("document.fonts.ready")
        dimensions = page.locator(".horizontal").evaluate("(n) => [n.offsetWidth,n.offsetHeight]")
        assert dimensions == [800,360], dimensions
        compact = page.locator(".horizontal .reading, .horizontal .home-layout").evaluate(
            "(n) => ({visible:n.clientHeight,full:n.scrollHeight})"
        )
        if scene in ("rosario", "coronilla"):
            assert compact["visible"] == compact["full"], (scene, compact)
        print(scene + " compacto", compact, flush=True)
        page.locator(".vertical").evaluate("(n) => { n.style.width='320px'; n.style.setProperty('--text-scale', '1.3') }")
        page.locator(".horizontal").evaluate("(n) => n.style.setProperty('--text-scale', '1.3')")
        if scene != "inicio":
            large = page.locator(".reading").evaluate_all(
                "(nodes) => nodes.map(n => ({visible:n.clientHeight,full:n.scrollHeight}))"
            )
            print(scene + " texto de lectura 130% a 320/800", large, flush=True)
            toolsVisible = page.locator(".tools .primary").evaluate_all(
                "(nodes) => nodes.every(n => n.getBoundingClientRect().bottom < n.closest('.device').getBoundingClientRect().bottom)"
            )
            assert toolsVisible, scene
    browser.close()
