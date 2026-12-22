"""Minimal uiautomator driver for the critic's emulator probe. Taps by visible text or content
description in Spanish, English or Portuguese and saves screenshots. Synthetic first-run data only."""
import os, re, subprocess, sys, time, xml.etree.ElementTree as ET

OUT = sys.argv[1]
PKG = 'com.aistudio.sanctafides.qvmrpx'
SHOTS = os.path.join(OUT, 'shots'); os.makedirs(SHOTS, exist_ok=True)

def sh(*a, check=False):
    r = subprocess.run(['adb', 'shell', *a], capture_output=True, text=True, timeout=120)
    return r.stdout

def shot(name):
    with open(os.path.join(SHOTS, name + '.png'), 'wb') as f:
        f.write(subprocess.run(['adb', 'exec-out', 'screencap', '-p'], capture_output=True, timeout=60).stdout)
    print('shot', name, flush=True)

def nodes():
    sh('uiautomator', 'dump', '/sdcard/u.xml')
    raw = subprocess.run(['adb', 'exec-out', 'cat', '/sdcard/u.xml'], capture_output=True, timeout=60).stdout
    try:
        root = ET.fromstring(raw)
    except ET.ParseError:
        return []
    res = []
    for n in root.iter('node'):
        b = re.findall(r'\d+', n.get('bounds', ''))
        if len(b) == 4:
            res.append((n.get('text', ''), n.get('content-desc', ''), [int(x) for x in b], n.get('clickable')))
    return res

def tap(pattern, wait=2.0):
    rx = re.compile(pattern, re.I)
    for text, desc, b, _ in nodes():
        if rx.search(text) or rx.search(desc):
            x, y = (b[0] + b[2]) // 2, (b[1] + b[3]) // 2
            sh('input', 'tap', str(x), str(y)); time.sleep(wait)
            print('tap', pattern, '->', text or desc, b, flush=True)
            return True
    print('miss', pattern, flush=True)
    return False

def dump_bounds(name):
    with open(os.path.join(OUT, name + '_nodes.tsv'), 'w') as f:
        for text, desc, b, c in nodes():
            f.write(f"{text}\t{desc}\t{b}\t{c}\n")

def launch():
    sh('am', 'start', '-S', '-n', PKG + '/com.example.MainActivity'); time.sleep(6)
    for _ in range(6):  # first-run screens
        if not tap(r'^(omitir|saltar|skip|pular|continuar|continue|empezar|comenzar|start|começar|ahora no|not now|agora não|entendido|got it|aceptar|ok)$', 1.5):
            break

def nav_bar(mode):
    pkg = {'gesture': 'com.android.internal.systemui.navbar.gestural',
           'threebutton': 'com.android.internal.systemui.navbar.threebutton'}[mode]
    sh('cmd', 'overlay', 'enable-exclusive', '--category', pkg); time.sleep(3)

def path_and_oratory(tag):
    shot(f'{tag}_home'); dump_bounds(f'{tag}_home')
    if tap(r'^(path|camino|caminho|mi camino|my path|meu caminho)$'):
        shot(f'{tag}_my_path'); dump_bounds(f'{tag}_my_path')
        sh('input', 'swipe', '540', '1800', '540', '700', '400'); time.sleep(1.5)
        shot(f'{tag}_my_path_scrolled'); dump_bounds(f'{tag}_my_path_scrolled')
        sh('input', 'swipe', '540', '700', '540', '1800', '400'); time.sleep(1)
        if tap(r'(oratory|oratorio|oratório)', 5):
            shot(f'{tag}_oratory'); dump_bounds(f'{tag}_oratory')
            top = sh('top', '-b', '-n', '3', '-d', '2')
            with open(os.path.join(OUT, f'{tag}_oratory_top.txt'), 'w') as f:
                f.write('\n'.join(l for l in top.splitlines() if PKG[:15] in l or 'PID' in l))
            sh('input', 'keyevent', 'KEYCODE_BACK'); time.sleep(2)
    if tap(r'^(leer|read|ler)$'):
        shot(f'{tag}_read'); dump_bounds(f'{tag}_read')
        if tap(r'^(misa|mass|missa)$', 4):
            shot(f'{tag}_mass'); dump_bounds(f'{tag}_mass')
            for i in (1, 2, 3):
                sh('input', 'swipe', '540', '1500', '540', '800', '500'); time.sleep(1.5)
                shot(f'{tag}_mass_scroll{i}'); dump_bounds(f'{tag}_mass_scroll{i}')
            if tag == 'nav_threebutton' and tap(r'(follow.*mass|seguir la misa|acompanhar a missa|how to follow|cómo seguir|como acompanhar)', 3):
                shot(f'{tag}_mass_guide'); dump_bounds(f'{tag}_mass_guide')
                if tap(r'(step by step|paso a paso|passo a passo)', 3):
                    shot(f'{tag}_mass_steps'); dump_bounds(f'{tag}_mass_steps')

launch()
for mode in ('gesture', 'threebutton'):
    nav_bar(mode); launch(); path_and_oratory(f'nav_{mode}')
nav_bar('gesture')
sh('cmd', 'uimode', 'night', 'yes'); launch(); path_and_oratory('night'); sh('cmd', 'uimode', 'night', 'no')
for scale in ('1.3', '2.0'):
    sh('settings', 'put', 'system', 'font_scale', scale); launch(); path_and_oratory('font' + scale.replace('.', ''))
sh('settings', 'put', 'system', 'font_scale', '1.0')
# Landscape
sh('settings', 'put', 'system', 'accelerometer_rotation', '0'); sh('settings', 'put', 'system', 'user_rotation', '1')
launch(); path_and_oratory('land')
sh('settings', 'put', 'system', 'user_rotation', '0')
# Scrolling smoothness on Home (software rendering: relative only)
launch(); sh('dumpsys', 'gfxinfo', PKG, 'reset')
for _ in range(6):
    sh('input', 'swipe', '540', '1800', '540', '600', '300'); time.sleep(0.6)
    sh('input', 'swipe', '540', '600', '540', '1800', '300'); time.sleep(0.6)
open(os.path.join(OUT, 'gfxinfo_home.txt'), 'w').write(sh('dumpsys', 'gfxinfo', PKG))
