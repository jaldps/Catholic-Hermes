#!/usr/bin/env python3
"""Inspección de los APK de laboratorio de F3 (A, B, C) y paridad de la compilación normal.

Uso en CI (.github/workflows/perf-build.yml):
  python3 -I tools/perf-lab/inspect_apks.py candidates DIR      # DIR con A.apk, B.apk, C.apk
  python3 -I tools/perf-lab/inspect_apks.py parity BASE.apk HEAD.apk

Necesita ANDROID_SDK_ROOT con build-tools 36.1.0 (apksigner, aapt2) y cmdline-tools (apkanalyzer).
Lo que falte se anota como «falta herramienta». Escribe la tabla en el registro y, si existe,
en GITHUB_STEP_SUMMARY. Sale con error si una comprobación de integridad falla.
"""
import glob
import hashlib
import os
import re
import shutil
import subprocess
import sys
import xml.etree.ElementTree as ET
import zipfile

PRODUCTION_CERT = 'b634b6b8a98206f9f5a7251b892103e5ddc504ef38a7cc84a0330e4e612c83d9'
LAB_PACKAGE = 'com.aistudio.sanctafides.qvmrpx.perflab'
ANDROID_NS = '{http://schemas.android.com/apk/res/android}'
HERE = os.path.dirname(os.path.abspath(__file__))
SDK = os.environ.get('ANDROID_SDK_ROOT') or os.environ.get('ANDROID_HOME') or '/usr/local/lib/android/sdk'
BT = os.path.join(SDK, 'build-tools', '36.1.0')


def tool(name):
    for candidate in [os.path.join(BT, name)] + sorted(glob.glob(os.path.join(SDK, 'cmdline-tools', '*', 'bin', name)), reverse=True):
        if os.path.exists(candidate):
            return candidate
    return shutil.which(name)


APKSIGNER, AAPT2, APKANALYZER = tool('apksigner'), tool('aapt2'), tool('apkanalyzer')
failures, summary = [], []


def out(line=''):
    print(line)
    summary.append(line)


def fail(message):
    failures.append(message)
    out(f'**FALLO** {message}')


def run(cmd):
    p = subprocess.run(cmd, stdout=subprocess.PIPE, stderr=subprocess.STDOUT, text=True)
    return p.returncode, p.stdout


def sha256(path):
    h = hashlib.sha256()
    with open(path, 'rb') as f:
        for block in iter(lambda: f.read(1 << 20), b''):
            h.update(block)
    return h.hexdigest()


def inspect(path):
    """Runs the commands of 03-compilacion.md and gathers the figures for one APK."""
    info = {'path': path, 'bytes': os.path.getsize(path), 'sha256': sha256(path)}
    name = os.path.basename(path)
    print(f'\n===== {name} =====')
    if APKSIGNER:
        code, text = run([APKSIGNER, 'verify', '--verbose', '--print-certs', path])
        print(text.strip())
        info['verified'] = code == 0 and 'Verifies' in text
        m = re.search(r'Signer #1 certificate SHA-256 digest: ([0-9a-f]+)', text)
        info['cert'] = m.group(1) if m else '?'
        info['schemes'] = ','.join(s for s in ('v1', 'v2', 'v3', 'v3.1', 'v4')
                                   if re.search(rf'Verified using {re.escape(s)} scheme[^:]*: true', text))
    else:
        info['verified'], info['cert'], info['schemes'] = None, 'falta apksigner', ''
    if AAPT2:
        code, text = run([AAPT2, 'dump', 'badging', path])
        lines = text.splitlines()
        info['badging'] = lines[0] if lines else ''
        print(info['badging'])
        info['label'] = next((l for l in lines if l.startswith('application-label:')), '')
        info['badging_debuggable'] = 'application-debuggable' in lines
    else:
        info['badging'] = info['label'] = 'falta aapt2'
    if APKANALYZER:
        code, text = run([APKANALYZER, 'manifest', 'debuggable', path])
        info['apkanalyzer_debuggable'] = text.strip()
        print(f'apkanalyzer manifest debuggable: {text.strip()}')
        code, text = run([APKANALYZER, 'manifest', 'print', path])
        info['manifest'] = text if code == 0 else ''
        code, text = run([APKANALYZER, 'dex', 'references', path])
        info['dex_refs'] = sum(int(x) for x in re.findall(r'\s(\d+)\s*$', text, re.M)) if code == 0 else None
    else:
        info['apkanalyzer_debuggable'], info['manifest'], info['dex_refs'] = 'falta apkanalyzer', '', None
    code, text = run(['unzip', '-t', path])
    info['unzip'] = text.strip().splitlines()[-1] if text.strip() else '?'
    print(f'unzip -t: {info["unzip"]}')
    with zipfile.ZipFile(path) as z:
        entries = z.infolist()
    info['entries'] = {e.filename: (e.CRC, e.file_size, e.compress_size) for e in entries}
    dex = [e for e in entries if re.fullmatch(r'classes\d*\.dex', e.filename)]
    info['res_count'] = sum(1 for e in entries if e.filename.startswith('res/'))
    info['res_content'] = sorted((e.CRC, e.file_size) for e in entries if e.filename.startswith('res/'))
    skip = re.compile(r'(res/|META-INF/|assets/dexopt/|classes\d*\.dex$|resources\.arsc$|AndroidManifest\.xml$)')
    info['strict'] = {e.filename: (e.CRC, e.file_size) for e in entries if not skip.match(e.filename)}
    info['res_table'] = None
    if AAPT2:
        code, text = run([AAPT2, 'dump', 'resources', path])
        info['res_table'] = sorted(set(re.findall(r'^\s*resource (0x[0-9a-f]+) (\S+)', text, re.M))) if code == 0 else None
    info['dex_files'] = len(dex)
    info['dex_bytes'] = sum(e.file_size for e in dex)
    info['dex_zip'] = sum(e.compress_size for e in dex)
    lib = [e for e in entries if e.filename.startswith('lib/')]
    info['lib_bytes'] = sum(e.file_size for e in lib)
    info['abis'] = sorted({e.filename.split('/')[1] for e in lib if e.filename.count('/') >= 2})
    for prefix in ('lib/', 'assets/dexopt/', 'assets/piper/', 'assets/oratory/sound/'):
        group = [e for e in entries if e.filename.startswith(prefix)]
        info['count:' + prefix] = len(group)
        print(f'{prefix:24} {len(group):5} entradas {sum(e.file_size for e in group):12} bytes')
    print(f'sha256 {info["sha256"]}  {name}')
    parse_manifest(info)
    return info


def parse_manifest(info):
    info.update(package='?', version='?', min_sdk='?', target_sdk='?', debuggable=None, profileable=None,
                permissions=[], exported=[], components=[])
    text = info.get('manifest')
    if not text:
        return
    root = ET.fromstring(text)
    info['package'] = root.get('package')
    info['version'] = f'{root.get(ANDROID_NS + "versionCode")}/{root.get(ANDROID_NS + "versionName")}'
    sdk = root.find('uses-sdk')
    if sdk is not None:
        info['min_sdk'], info['target_sdk'] = sdk.get(ANDROID_NS + 'minSdkVersion'), sdk.get(ANDROID_NS + 'targetSdkVersion')
    info['permissions'] = sorted(p.get(ANDROID_NS + 'name') for p in root.iter('uses-permission'))
    app = root.find('application')
    info['debuggable'] = app.get(ANDROID_NS + 'debuggable') == 'true'
    prof = app.find('profileable')
    info['profileable'] = prof is not None and prof.get(ANDROID_NS + 'shell') == 'true'
    for kind in ('activity', 'service', 'receiver', 'provider'):
        for c in app.iter(kind):
            cname = c.get(ANDROID_NS + 'name')
            info['components'].append((kind, cname, c.get(ANDROID_NS + 'process')))
            if c.get(ANDROID_NS + 'exported') == 'true':
                info['exported'].append(f'{kind}:{cname}')
    info['exported'].sort()


def dex_symbols(path):
    """Defined classes and their fields/methods as named in the DEX (no mapping applied)."""
    code, text = run([APKANALYZER, 'dex', 'packages', '--defined-only', path])
    classes = {}
    for line in text.splitlines():
        parts = line.split(None, 5)
        if len(parts) < 6 or parts[1] != 'd':
            continue
        kind, rest = parts[0], parts[5]
        if kind == 'C':
            classes.setdefault(rest.strip(), set())
        elif kind in ('F', 'M'):
            owner, _, member = rest.partition(' ')
            classes.setdefault(owner, set()).add(kind + ' ' + member.strip())
    return classes


def candidates(directory):
    names = ['A', 'B', 'C']
    infos = {n: inspect(os.path.join(directory, f'{n}.apk')) for n in names}
    out('\n## Candidatos A/B/C de laboratorio (F3)\n')
    out('| | A · modo actual | B · no depurable | C · R8 código |')
    out('|---|---:|---:|---:|')
    def row(label, fn):
        out(f'| {label} | ' + ' | '.join(str(fn(infos[n])) for n in names) + ' |')
    row('APK (bytes)', lambda i: f'{i["bytes"]:,}')
    row('DEX sin comprimir (bytes)', lambda i: f'{i["dex_bytes"]:,}')
    row('DEX comprimido en APK (bytes)', lambda i: f'{i["dex_zip"]:,}')
    row('Archivos DEX', lambda i: i['dex_files'])
    row('Referencias a métodos (apkanalyzer)', lambda i: f'{i["dex_refs"]:,}' if i['dex_refs'] is not None else 'falta apkanalyzer')
    row('lib/ (bytes) · ABI', lambda i: f'{i["lib_bytes"]:,} · {"/".join(i["abis"])}')
    row('assets/piper · assets/oratory/sound · assets/dexopt', lambda i: f'{i["count:assets/piper/"]} · {i["count:assets/oratory/sound/"]} · {i["count:assets/dexopt/"]}')
    row('Paquete', lambda i: i['package'])
    row('Versión (código/nombre) · minSdk/targetSdk', lambda i: f'{i["version"]} · {i["min_sdk"]}/{i["target_sdk"]}')
    row('Depurable (manifiesto · apkanalyzer)', lambda i: f'{i["debuggable"]} · {i["apkanalyzer_debuggable"]}')
    row('Perfilable por shell', lambda i: i['profileable'])
    row('Firma verificada · esquemas', lambda i: f'{i["verified"]} · {i["schemes"]}')
    row('Certificado SHA-256 (prefijo)', lambda i: i['cert'][:16])
    row('APK SHA-256 (prefijo)', lambda i: i['sha256'][:16])
    row('Etiqueta', lambda i: i['label'].replace('application-label:', ''))

    for n, i in infos.items():
        if i['cert'] == PRODUCTION_CERT:
            fail(f'{n} está firmado con el certificado de publicación')
        if i['verified'] is False:
            fail(f'{n}: apksigner no verifica la firma')
        if i['package'] != LAB_PACKAGE:
            fail(f'{n}: paquete {i["package"]}, se esperaba {LAB_PACKAGE}')
        if 'No errors detected' not in i['unzip']:
            fail(f'{n}: unzip -t informa errores')
    if len({i['cert'] for i in infos.values()}) != 1:
        fail('A, B y C no comparten la misma clave de laboratorio')
    if infos['A']['debuggable'] is not True:
        fail('A debería ser depurable (modo actual)')
    for n in ('B', 'C'):
        if infos[n]['debuggable'] is not False:
            fail(f'{n} no debería ser depurable')
        if infos[n]['profileable'] is not True:
            fail(f'{n} debería ser perfilable por shell')
    for key in ('permissions', 'exported', 'components', 'version', 'min_sdk', 'target_sdk', 'abis'):
        if not (infos['A'][key] == infos['B'][key] == infos['C'][key]):
            fail(f'{key} difiere entre A, B y C')

    # Recursos y assets: C no reduce recursos. Al dejar de ser depurable, AGP acorta las rutas de
    # res/ dentro del APK (aapt2 optimize) y añade el perfil de las bibliotecas en assets/dexopt;
    # se compara por contenido y por la tabla de recursos, no por nombre de entrada.
    out('\n### Recursos, assets y bibliotecas nativas frente a A\n')
    out('| | A | B | C |')
    out('|---|---:|---:|---:|')
    row('Archivos en res/', lambda i: i['res_count'])
    row('Contenido de res/ igual que A (CRC y tamaño)', lambda i: i['res_content'] == infos['A']['res_content'])
    row('Entradas de la tabla de recursos (aapt2)', lambda i: f'{len(i["res_table"]):,}' if i['res_table'] is not None else 'falta aapt2')
    row('Tabla de recursos igual que A (id y nombre)', lambda i: i['res_table'] == infos['A']['res_table'])
    row('assets/ (sin dexopt) y lib/ iguales que A', lambda i: i['strict'] == infos['A']['strict'])
    row('Rutas de res/ acortadas', lambda i: any(re.fullmatch(r'res/[^/]+', k) for k in i['entries']))
    for n in ('B', 'C'):
        if infos[n]['strict'] != infos['A']['strict']:
            a, b = infos['A']['strict'], infos[n]['strict']
            diff = sorted(k for k in set(a) | set(b) if a.get(k) != b.get(k))
            fail(f'{n} cambia assets, bibliotecas nativas u otros archivos: {diff[:10]}')
        if infos[n]['res_table'] != infos['A']['res_table']:
            fail(f'{n} cambia la tabla de recursos (recursos quitados o renombrados)')
        if infos[n]['res_count'] != infos['A']['res_count']:
            fail(f'{n} cambia el número de archivos de res/')
    meta = sorted(k for k in infos['C']['entries'] if k.startswith('META-INF/') and k not in infos['A']['entries'])
    out(f'\n- META-INF reescritos por R8 en C (servicios y módulos Kotlin): {len(meta)}' + (': ' + ', '.join(meta[:12]) if meta else ''))
    others = sorted({c[1] for i in infos.values() for c in i['components'] if c[1] and not c[1].startswith('com.example.')})
    out('- Componentes de bibliotecas en el manifiesto: ' + ', '.join(others))

    if APKANALYZER:
        check_r8(infos)
    else:
        out('\nComprobación de símbolos de C omitida: falta apkanalyzer.')


def check_r8(infos):
    out('\n### Símbolos que C debe conservar con su nombre (DEX de C frente a A)\n')
    a_syms, c_syms = dex_symbols(infos['A']['path']), dex_symbols(infos['C']['path'])
    expected = {}
    for line in open(os.path.join(HERE, 'r8-moshi.pro'), encoding='utf-8'):
        m = re.match(r'-keep (?:class|enum) (\S+) \{', line)
        if m:
            expected[m.group(1)] = 'Moshi (nombres = claves JSON)'
    for kind, name, process in infos['C']['components']:
        if name and name.startswith('com.example.'):
            expected[name] = f'manifiesto · {kind}' + (f' ({process})' if process else '')
    sherpa = sorted(k for k in a_syms if k.startswith('com.k2fsa.sherpa.onnx.'))
    for k in sherpa:
        expected[k] = 'JNI Sherpa-ONNX'
    expected['com.example.data.local.SanctaFidesDatabase_Impl'] = 'Room'
    missing, member_diff = [], []
    for cls, why in sorted(expected.items()):
        if cls not in c_syms:
            missing.append(f'{cls} ({why})')
            continue
        if why.startswith(('Moshi', 'JNI')):
            a_fields = {m for m in a_syms.get(cls, set()) if m.startswith('F ')}
            c_fields = {m for m in c_syms[cls] if m.startswith('F ')}
            if a_fields != c_fields:
                member_diff.append(f'{cls}: faltan {sorted(a_fields - c_fields)[:5]}')
    out(f'- Clases comprobadas: {len(expected)} (Moshi {sum(v.startswith("Moshi") for v in expected.values())}, '
        f'manifiesto {sum(v.startswith("manifiesto") for v in expected.values())}, Sherpa {len(sherpa)}, Room 1)')
    out(f'- Clases definidas en el DEX: A {len(a_syms):,} · C {len(c_syms):,}')
    out(f'- Ausentes en C con su nombre: {len(missing)}' + (': ' + '; '.join(missing[:20]) if missing else ''))
    out(f'- Clases con campos renombrados o quitados: {len(member_diff)}' + (': ' + '; '.join(member_diff[:10]) if member_diff else ''))
    a_app = {k for k in a_syms if k.startswith('com.example.')}
    kept = len(a_app & set(c_syms))
    out(f'- Clases de com.example: A {len(a_app):,} · conservan nombre en C {kept:,} · renombradas, fusionadas o quitadas {len(a_app) - kept:,}')
    if missing:
        fail('C no conserva clases que se usan por nombre o reflexión')
    if member_diff:
        fail('C renombra campos de clases leídas por reflexión o JNI')


def parity(base, head):
    b, h = inspect(base), inspect(head)
    out('\n## Paridad de la compilación normal (assembleDebug sin el laboratorio)\n')
    out(f'- Base: `{b["sha256"]}` · {b["bytes"]:,} bytes · {b["badging"]}')
    out(f'- Rama: `{h["sha256"]}` · {h["bytes"]:,} bytes · {h["badging"]}')
    differ = sorted(k for k in set(b['entries']) | set(h['entries']) if b['entries'].get(k) != h['entries'].get(k))
    out(f'- Entradas distintas (CRC/tamaño): {len(differ)}' + (': ' + ', '.join(differ[:30]) if differ else ''))
    out(f'- APK idéntico byte a byte: {b["sha256"] == h["sha256"]}')
    if b['badging'] != h['badging'] or b['manifest'] != h['manifest']:
        fail('El manifiesto o el badging de la compilación normal cambian')
    if any(not re.match(r'META-INF/', k) for k in differ):
        fail('La compilación normal cambia contenido del APK')


def main():
    for t, name in ((APKSIGNER, 'apksigner'), (AAPT2, 'aapt2'), (APKANALYZER, 'apkanalyzer')):
        print(f'{name}: {t or "falta herramienta"}')
    if sys.argv[1] == 'candidates':
        candidates(sys.argv[2])
    elif sys.argv[1] == 'parity':
        parity(sys.argv[2], sys.argv[3])
    else:
        raise SystemExit(__doc__)
    path = os.environ.get('GITHUB_STEP_SUMMARY')
    if path:
        with open(path, 'a', encoding='utf-8') as f:
            f.write('\n'.join(summary) + '\n')
    if failures:
        print(f'\n{len(failures)} comprobaciones fallidas')
        sys.exit(1)


if __name__ == '__main__':
    main()
