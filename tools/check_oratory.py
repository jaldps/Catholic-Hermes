"""Focused smoke checks of the bundled scene with screenshots in 3 languages x 2 orientations.
Requires Python Playwright and Chromium. Logic without a browser: tools/check_oratory_model.js."""
import os
import time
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


def wait(expression, timeout=5.0):
    """Polls an expression through evaluate: the scene's CSP forbids the string eval behind wait_for_function."""
    deadline = time.monotonic() + timeout
    while not page.evaluate(expression):
        if time.monotonic() > deadline:
            raise AssertionError(f"timed out waiting for {expression}")
        time.sleep(0.05)


with sync_playwright() as playwright:
    browser = playwright.chromium.launch(executable_path=os.environ.get("ORATORY_CHROMIUM") or None)
    page = browser.new_page()
    page.on("pageerror", lambda error: errors.append(error))
    page.on("response", lambda r: errors.append(r.url) if r.status >= 400 else None)
    page.set_default_timeout(5000)
    for language, width in [("es", 380), ("en", 320), ("pt", 390)]:
        page.set_viewport_size(dict(width=width, height=740))
        page.goto(f"{url}?lang={language}")
        # The catalog load saves cleaned prefs; wait for it so it cannot rewrite them after the clear.
        wait("document.getElementById('grid').children.length > 200")
        page.evaluate("localStorage.clear()")
        page.reload()
        assert page.evaluate("document.documentElement.lang") == language
        wait("document.getElementById('grid').children.length > 200")
        page.evaluate("Promise.all(candles.map(c=>c.decode()))")
        assert page.evaluate("!mixer.anyOn()"), "every visit starts silent"
        # Quick sound button: the burning-candle loop, then silence.
        page.click("#sound")
        wait("mixer.playing('candle')==='candle'")
        assert page.evaluate("async()=>{const b=await mixer.loaded('candle');return b.duration>43}")
        page.click("#toggle")
        wait("!mixer.playing('candle')")
        page.click("#toggle")
        wait("mixer.playing('candle')==='candle'")
        page.evaluate("pauseOratory();refresh();wake()")
        assert page.evaluate("!mixer.anyOn() && !mixer.playing('candle')")
        for index in range(5):
            assert page.evaluate("kind") == index
            page.click("#swap")
        page.click("#swap")
        page.reload()
        page.evaluate("Promise.all(candles.map(c=>c.decode()))")
        assert page.evaluate("kind===1 && !mixer.anyOn()")
        page.wait_for_timeout(600)
        page.screenshot(path=shots / f"{language}.jpg")
        page.click("#choose")
        page.screenshot(path=shots / f"{language}-settings.jpg")
        # The four sound combinations, then changes on one channel with the other playing.
        page.check("#candleOn")
        wait("mixer.playing('candle')")
        # Exercise the shipped Opus files in Web Audio, not just the fake mixer.
        credits = page.locator("#credits")
        assert "Mediae Aetatis Sodalicium" in credits.text_content()
        assert credits.locator('a[href="https://data.mendeley.com/datasets/8pfr827r8d/1"]').count() == 1
        for chant, duration in [("vidi", 113.82), ("sicut", 236.68)]:
            page.select_option("#musicTrack", chant)
            wait(f"mixer.playing('music')==='{chant}' && mixer.playing('candle')==='candle'", timeout=20)
            assert page.evaluate("""async ([id,seconds])=>{
                const b=await mixer.loaded(id);
                if(b.numberOfChannels!==2 || Math.abs(b.duration-seconds)>.05)return false;
                for(let i=0;i<2;i++){
                    const x=b.getChannelData(i);
                    if(Math.abs(x[0]-x[x.length-1])>.001)return false;
                }
                return true;
            }""", [chant, duration]), chant
        # The previous chant stays a few seconds for a quick return, then leaves the cache.
        wait("!mixer.loaded('vidi')", timeout=13)
        page.select_option("#musicTrack", "organ")
        wait("mixer.playing('candle') && mixer.playing('music')==='organ'")
        page.uncheck("#candleOn")
        wait("!mixer.playing('candle') && mixer.playing('music')")
        page.uncheck("#musicOn")
        wait("!mixer.playing('candle') && !mixer.playing('music')")
        page.check("#candleOn")
        page.check("#musicOn")
        wait("mixer.playing('candle') && mixer.playing('music')")
        page.select_option("#musicTrack", "psalm")
        page.fill("#musicVolume", "20")
        page.fill("#candleVolume", "80")
        wait("mixer.playing('candle')==='candle' && mixer.playing('music')==='psalm'")
        page.fill("#ambName", "Noche")
        page.click("#ambSave")
        page.click("#ok")
        page.click("#sound")
        wait("!mixer.anyOn()")
        page.click("#choose")
        page.click("#amb .use")
        wait("mixer.playing('candle')==='candle' && mixer.playing('music')==='psalm'")
        page.evaluate("pauseOratory()")
        # A pause lets every decoded buffer go and the audio context sleeps once the fades end.
        assert page.evaluate("Object.keys(OratoryAudio.TRACKS).every(t=>!mixer.loaded(t))")
        wait("mixer.audioState()==='suspended'", timeout=3)
        # Backdrop picker: search, favourite and choose Santa Rita without opening any novena.
        page.click("#current")
        page.fill("#find", "santa rita")
        card = page.locator("#grid .card:not([hidden])", has_text="Rita").first
        card.locator(".fav").click()
        page.screenshot(path=shots / f"{language}-backdrops.jpg")
        card.locator(".pick").click()
        assert page.evaluate("prefs.bg.includes('rita') && prefs.favs.includes(prefs.bg)")
        page.click("#ok")
        page.set_viewport_size(dict(width=740, height=360))
        page.wait_for_timeout(300)
        page.screenshot(path=shots / f"{language}-landscape.jpg")
        page.click("#choose")
        page.screenshot(path=shots / f"{language}-landscape-settings.jpg")
        page.click("#current")
        page.screenshot(path=shots / f"{language}-landscape-backdrops.jpg")
        assert page.evaluate("oratoryBack() && oratoryBack() && !oratoryBack()")
    page.goto(url)
    wait("document.getElementById('grid').children.length > 200")
    assert page.evaluate("prefs.bg.includes('rita')"), "the chosen backdrop is recovered"
    page.click("#choose")
    page.select_option("#minutes", value="1")
    page.click("#begin")
    page.wait_for_timeout(600)
    page.screenshot(path=shots / "rita.jpg")
    assert page.evaluate("interval!==null && remaining>55000 && awakeNow")
    page.evaluate("pauseOratory()")
    assert page.evaluate("interval===null && remaining>0 && !mixer.anyOn() && !awakeNow && clock.textContent.includes('En pausa')")
    page.click("#choose")
    page.click("#begin")
    page.evaluate("deadline=performance.now()-1;tick()")
    assert page.evaluate("!lit && !remaining && !mixer.anyOn() && !clock.hidden && !awakeNow")
    page.click("#choose")
    page.check("#keepOn")
    assert page.evaluate("!awakeNow"), "the candle is out"
    page.click("#ok")
    page.click("#toggle")
    assert page.evaluate("lit && awakeNow"), "free mode keeps the screen on"
    # The candle: a tap still toggles it, a drag moves it, and the place is kept for the next visit.
    page.set_viewport_size(dict(width=380, height=740))
    page.goto(url)
    wait("document.getElementById('grid').children.length > 200")
    page.evaluate("Promise.all(candles.map(c=>c.decode()))")
    page.evaluate("prefs.pos=null;commit();refresh()")
    box = page.locator("#lamp").bounding_box()
    cx, cy = box["x"] + box["width"] / 2, box["y"] + box["height"] * 0.6
    assert cy < 640, "the candle body is clear of the control bar"
    page.mouse.click(cx, cy)
    assert page.evaluate("!lit && smoke!==null"), "a tap puts the candle out, with smoke"
    started = time.monotonic()
    page.wait_for_timeout(1200)
    page.screenshot(path=shots / "smoke.jpg")
    wait("smoke===null", timeout=7)
    assert time.monotonic() - started < 6.5, "the smoke stops after about five seconds"
    assert page.evaluate("document.getElementById('smoke').getContext('2d').getImageData(0,0,760,1140).data.every(v=>v===0)"), "nothing left drawn"
    page.mouse.click(cx, cy)
    assert page.evaluate("lit && smoke===null")
    page.mouse.move(cx, cy)
    page.mouse.down()
    page.mouse.move(cx - 30, cy - 15, steps=4)
    page.mouse.move(cx - 60, cy - 30, steps=4)
    page.mouse.up()
    assert page.evaluate("lit"), "a drag does not toggle"
    moved = page.evaluate("prefs.pos")
    assert moved and abs(moved[0] * 380 - (cx - 60)) < 2, moved
    assert page.evaluate("JSON.parse(localStorage.getItem('oratory2')).pos") == moved
    page.screenshot(path=shots / "moved.jpg")
    page.reload()
    wait("document.getElementById('grid').children.length > 200")
    wait("document.getElementById('lamp').style.left!==''")
    assert page.evaluate("prefs.pos") == moved, "kept for the next visit"
    after = page.locator("#lamp").bounding_box()
    assert abs(after["x"] + after["width"] / 2 - (cx - 60)) < 2
    page.evaluate("$('resetPos').click()")
    assert page.evaluate("prefs.pos===null && document.getElementById('lamp').style.left===''")
    # Backdrop picker: one row with the category list, Favourites and «Personalizar» on a 360 px phone.
    page.set_viewport_size(dict(width=360, height=740))
    page.evaluate("wake()")
    page.click("#choose")
    page.click("#current")
    tops = [page.locator(sel).bounding_box()["y"] for sel in ("#cat", "#favs", "#custom")]
    assert max(tops) - min(tops) < 2, tops
    assert page.evaluate("document.getElementById('cat').options[0].value") == "all"
    page.click("#favs")
    assert page.get_attribute("#favs", "aria-pressed") == "true"
    page.screenshot(path=shots / "gallery-row.jpg")
    page.select_option("#cat", "trinity")
    assert page.get_attribute("#favs", "aria-pressed") == "false"
    assert page.locator("#grid .card:not([hidden])").count() == 4
    page.click("#custom")  # oratory:// only exists in the app; here it must leave the page as it is
    assert page.url.startswith(url)
    assert page.evaluate("oratoryBack() && oratoryBack() && !oratoryBack()")
    page.goto(url+"?still=true")
    assert page.evaluate("document.body.classList.contains('reduced') && $('still').checked && $('still').disabled")
    browser.close()
server.shutdown()
assert not errors, errors
print("Oratory checks passed")
