"""Focused smoke checks of the bundled scene. Requires Python Playwright and Chromium."""
import os
import shutil
from functools import partial
from http.server import ThreadingHTTPServer, SimpleHTTPRequestHandler
from pathlib import Path
from threading import Thread

from playwright.sync_api import sync_playwright

assets = Path(__file__).resolve().parents[1] / "app/src/main/assets"
shots = Path(os.environ.get("ORATORY_SHOTS", "app/build/screenshots/oratory"))
shots.mkdir(parents=True, exist_ok=True)
server = ThreadingHTTPServer(("127.0.0.1", 0), partial(SimpleHTTPRequestHandler, directory=str(assets)))
Thread(target=server.serve_forever, daemon=True).start()
url = f"http://127.0.0.1:{server.server_port}/oratory/index.html"
errors = []
with sync_playwright() as playwright:
    browser = playwright.chromium.launch(executable_path=shutil.which("chromium"))
    page = browser.new_page()
    page.on("pageerror", lambda error: errors.append(error))
    page.on("response", lambda r: errors.append(r.url) if r.status >= 400 else None)
    page.set_default_timeout(5000)
    for language, width in [("es", 380), ("en", 320), ("pt", 390)]:
        page.set_viewport_size(dict(width=width, height=740))
        page.goto(f"{url}?lang={language}")
        assert page.evaluate("document.documentElement.lang") == language
        page.evaluate("Promise.all(candles.map(c=>c.decode()))")
        page.click("#sound")
        page.locator('#sound[aria-pressed="true"]').wait_for()
        assert page.evaluate("async()=>{await track;return source.loop && source.buffer.duration>43}")
        page.click("#toggle")
        assert page.evaluate("!source")
        page.click("#toggle")
        page.evaluate("pauseOratory();refresh();wake()")
        assert page.evaluate("!source && !enabled")
        for index in range(5):
            assert page.evaluate("kind") == index
            page.click("#swap")
        page.click("#swap")
        page.reload()
        page.evaluate("Promise.all(candles.map(c=>c.decode()))")
        assert page.evaluate("kind===1 && !enabled")
        page.wait_for_timeout(600)
        page.screenshot(path=shots / f"{language}.jpg")
        page.click("#choose")
        page.screenshot(path=shots / f"{language}-settings.jpg")
        for index in range(5):
            page.select_option("#scene", index=index)
        page.select_option("#scene", index=2)
        page.select_option("#kind", index=0)
        page.click("#ok")
        page.set_viewport_size(dict(width=740, height=360))
        page.screenshot(path=shots / f"{language}-landscape.jpg")
    page.goto(url+"?still=true")
    assert page.evaluate("document.body.classList.contains('reduced') && $('still').checked && $('still').disabled")
    browser.close()
server.shutdown()
assert not errors, errors
print("Oratory checks passed")
