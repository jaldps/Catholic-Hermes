"""Render the HTML design and check that inline references never resize the passage."""
import os
from pathlib import Path
from playwright.sync_api import sync_playwright

root = Path(__file__).resolve().parent
out = root / 'renders'
out.mkdir(exist_ok=True)
from http.server import SimpleHTTPRequestHandler, ThreadingHTTPServer
from threading import Thread
from functools import partial
server = ThreadingHTTPServer(("127.0.0.1",0), partial(SimpleHTTPRequestHandler,directory=str(root)))
Thread(target=server.serve_forever,daemon=True).start()
with sync_playwright() as pw:
    browser = pw.chromium.launch(
        executable_path=os.getenv("CHROMIUM_PATH", "/usr/lib/chromium/chromium"),
        args=["--disable-gpu", "--disable-background-networking", "--allow-file-access-from-files"]
    )
    for width, height in [(891, 411), (800, 360), (640, 360)]:
        page = browser.new_page(viewport={"width": width, "height": 665}, device_scale_factor=1.5)
        page.goto(f'http://127.0.0.1:{server.server_port}/biblia.html')
        page.evaluate("document.fonts.ready")
        page.wait_for_function("Array.from(document.images).every(i => i.complete && i.naturalWidth)")
        device = page.locator('#reader')
        assert device.bounding_box()['height'] == height
        verse = page.locator('[data-n="8"]')
        def fit():
            return page.evaluate("""() => {
              const el = document.querySelector('[data-n="8"]');
              const col = el.lastElementChild;
              const box = col.getBoundingClientRect();
              return [box.x,box.width,box.height,getComputedStyle(col).fontSize];
            }""")

        def shoot(stem):
            if width == 891:
                device.screenshot(path=out / f'{stem}.png', animations='disabled',timeout=9000)

        for scale in (1, 1.3):
            if scale > 1:
                page.locator('#size').click()
                page.locator('#theme').click()
            page.evaluate("jumpTo(document.querySelector('[data-n=\"4\"]'))")
            assert page.locator('.concordances').count() == 0
            if scale == 1:
                shoot('biblia')
            verse.evaluate("el => el.scrollIntoView({block:'nearest'})")
            start = page.locator('article').evaluate("a => a.scrollTop")
            before = fit()
            verse.click()
            assert before == fit()
            assert page.locator('.ref').count() == 2
            assert page.locator('.more').inner_text() == 'Ver las 24'
            assert page.evaluate("""() => ['.bar','article','#verses','.concordances'].every(
                key => { const el = document.querySelector(key); return el.scrollWidth <= el.clientWidth; })""")
            assert page.locator('.verse').evaluate_all("els => els.every(el => el.offsetHeight >= 44)")
            if scale == 1:
                shoot('biblia-concordancias')
            page.locator('.more').click()
            assert page.locator('.extra span').count() == 22
            page.keyboard.press('Escape')
            assert page.locator('article').evaluate("a => a.scrollTop") == start
            assert before == fit()
            verse.click()
            page.locator('.dismiss').click()
            assert page.locator('article').evaluate("a => a.scrollTop") == start
            print(width,height,scale,before,"toggle + close + scroll OK",flush=True)
        page.close()
    browser.close()
