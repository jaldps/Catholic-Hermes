#!/usr/bin/env python3
"""Lists the Kotlin classes that Moshi reads or writes by reflection (KotlinJsonAdapterFactory).

The app builds no Moshi adapters with code generation: every catalogue, the backup file and a few
stored values go through KotlinJsonAdapterFactory, which needs the original property names (they
are the JSON keys) and the Kotlin metadata of each class. With R8 those classes must keep their
names and members. This script finds the root types handed to Moshi and follows the types of
their properties, so the keep rules for candidate C name each class instead of keeping a whole
package.

    python3 tools/perf-lab/moshi_keep.py            # prints the rules
    python3 tools/perf-lab/moshi_keep.py --check tools/perf-lab/r8-moshi.pro
"""
import os
import re
import sys

ROOT = os.path.join(os.path.dirname(__file__), '..', '..', 'app', 'src', 'main', 'java')
DECL = re.compile(r'\b((?:(?:data|enum|sealed|open|abstract|internal|private|public|value|annotation|inner)\s+)*)class\s+([A-Z][A-Za-z0-9_]*)')
ROOT_PATTERNS = [
    re.compile(r'\.adapter\(\s*([A-Z][A-Za-z0-9_]*)::class\.java'),
    re.compile(r'newParameterizedType\(\s*List::class\.java\s*,\s*([A-Z][A-Za-z0-9_]*)::class\.java'),
    re.compile(r'\bread<([A-Z][A-Za-z0-9_]*)>\('),
    re.compile(r'\bread\("[^"]*",\s*([A-Z][A-Za-z0-9_]*)::class\.java'),
]
BUILTIN = {'String', 'Int', 'Long', 'Boolean', 'Double', 'Float', 'Short', 'Byte', 'Char', 'Any',
           'List', 'MutableList', 'Map', 'MutableMap', 'Set', 'MutableSet', 'Array', 'Unit', 'T'}


def strip(src):
    """Blanks comments and string contents, keeping offsets."""
    out, i, n = [], 0, len(src)
    while i < n:
        c = src[i]
        if src.startswith('//', i):
            j = src.find('\n', i)
            j = n if j < 0 else j
            out.append(' ' * (j - i)); i = j
        elif src.startswith('/*', i):
            j = src.find('*/', i + 2)
            j = n if j < 0 else j + 2
            out.append(re.sub(r'[^\n]', ' ', src[i:j])); i = j
        elif src.startswith('"""', i):
            j = src.find('"""', i + 3)
            j = n if j < 0 else j + 3
            out.append('"' + re.sub(r'[^\n]', ' ', src[i + 1:j - 1]) + '"'); i = j
        elif c == '"':
            j = i + 1
            while j < n and src[j] != '"':
                j += 2 if src[j] == '\\' else 1
            out.append('"' + ' ' * (j - i - 1) + '"'); i = j + 1
        elif c == "'" and i + 2 < n:
            j = src.find("'", i + 1 + (1 if src[i + 1] == '\\' else 0))
            if 0 < j - i <= 8:
                out.append(' ' * (j - i + 1)); i = j + 1
            else:
                out.append(c); i += 1
        else:
            out.append(c); i += 1
    return ''.join(out)


def matching(text, start, open_c, close_c):
    depth = 0
    for k in range(start, len(text)):
        if text[k] == open_c:
            depth += 1
        elif text[k] == close_c:
            depth -= 1
            if depth == 0:
                return k
    return len(text) - 1


def scan():
    decls = {}   # simple name -> list of dicts
    roots = []   # (simple name, file)
    for base, _, files in os.walk(ROOT):
        for f in files:
            if not f.endswith('.kt'):
                continue
            path = os.path.join(base, f)
            raw = open(path, encoding='utf-8').read()
            text = strip(raw)
            pkg = re.search(r'^\s*package\s+([\w.]+)', text, re.M).group(1)
            imports = dict((m.group(1).split('.')[-1], m.group(1)) for m in re.finditer(r'^\s*import\s+([\w.]+)', text, re.M))
            # Brace stack of enclosing class names to build binary names (Outer$Inner).
            events = [(m.start(), 'decl', m) for m in DECL.finditer(text)]
            events += [(k, ch, None) for k, ch in enumerate(text) if ch in '{}']
            events.sort(key=lambda e: e[0])
            stack, pending = [], None
            for pos, kind, m in events:
                if kind == 'decl':
                    mods, name = m.group(1), m.group(2)
                    after = m.end()
                    while after < len(text) and text[after] in ' \t':
                        after += 1
                    if after < len(text) and text[after] == '<':
                        after = matching(text, after, '<', '>') + 1
                    ctor = ''
                    rest = text[after:after + 200]
                    cm = re.match(r'\s*(?:(?:private|internal|public|protected)\s+)?(?:constructor\s*)?\(', rest)
                    if cm:
                        p = after + cm.end() - 1
                        ctor = text[p + 1:matching(text, p, '(', ')')]
                    outer = [s for s in stack if s]
                    binary = pkg + '.' + '$'.join(outer + [name])
                    d = dict(name=name, binary=binary, file=path, pkg=pkg, imports=imports,
                             enum='enum' in mods.split(), ctor=ctor, body='')
                    decls.setdefault(name, []).append(d)
                    pending = d
                elif kind == '{':
                    if pending is not None:
                        end = matching(text, pos, '{', '}')
                        pending['body'] = text[pos + 1:end]
                        stack.append(pending['name'])
                        pending = None
                    else:
                        stack.append(None)
                else:
                    if stack:
                        stack.pop()
                    pending = None
            for pat in ROOT_PATTERNS:
                for m in pat.finditer(text):
                    roots.append((m.group(1), path, pkg, imports))
    return decls, roots


def resolve(name, path, pkg, imports, decls):
    cands = decls.get(name, [])
    if not cands:
        return None
    same = [d for d in cands if d['file'] == path]
    if same:
        return same[0]
    if name in imports:
        hit = [d for d in cands if d['binary'].replace('$', '.') == imports[name]]
        if hit:
            return hit[0]
    same_pkg = [d for d in cands if d['pkg'] == pkg and '$' not in d['binary']]
    if same_pkg:
        return same_pkg[0]
    public = [d for d in cands if '$' not in d['binary']]
    if len(public) == 1:
        return public[0]
    raise SystemExit(f'Ambiguous type {name} referenced from {path}: {[d["binary"] for d in cands]}')


def split_top(text, seps):
    """Splits at separators outside <>, () and []."""
    depth, cur, out = 0, [], []
    for ch in text:
        if ch in '<([':
            depth += 1
        elif ch in '>)]':
            depth -= 1
        if depth == 0 and ch in seps:
            out.append(''.join(cur)); cur = []
        else:
            cur.append(ch)
    out.append(''.join(cur))
    return out


def declared_type(chunk):
    """Type of `val|var name: Type = default`, or None."""
    m = re.match(r'\s*(?:@[\w.]+(?:\([^)]*\))?\s*)*(?:(?:private|internal|public|protected|override|open|lateinit|const)\s+)*(?:val|var)\s+\w+\s*:', chunk)
    if not m:
        return None
    return split_top(chunk[m.end():], '=')[0]


def property_types(d):
    chunks = split_top(d['ctor'], ',')
    # Body properties at the first level only (mutable ones are serialised too).
    depth, line = 0, []
    for ch in d['body']:
        if ch == '{':
            depth += 1
        elif ch == '}':
            depth -= 1
        elif depth == 0:
            line.append(ch)
    chunks += ''.join(line).split('\n')
    types = set()
    for chunk in chunks:
        t = declared_type(chunk)
        if t:
            types.update(re.findall(r'\b([A-Z][A-Za-z0-9_]*)\b', t))
    return types - BUILTIN


def closure():
    decls, roots = scan()
    seen, order = {}, []
    work = []
    for name, path, pkg, imports in roots:
        d = resolve(name, path, pkg, imports, decls)
        if d is None:
            if name not in BUILTIN:
                raise SystemExit(f'Root type {name} in {path} not declared in the app')
            continue
        work.append(d)
    while work:
        d = work.pop()
        if d['binary'] in seen:
            continue
        seen[d['binary']] = d
        order.append(d)
        for t in sorted(property_types(d)):
            r = resolve(t, d['file'], d['pkg'], d['imports'], decls)
            if r is not None:
                work.append(r)
    return sorted(order, key=lambda d: d['binary'])


def rules():
    lines = ['# Generated by tools/perf-lab/moshi_keep.py. Do not edit by hand: regenerate and commit.',
             '# Classes read or written by Moshi through KotlinJsonAdapterFactory (catalogues, backup,',
             '# restore journal, stored results). Their property names are JSON keys and their Kotlin',
             '# metadata drives the reflective adapter, so names and members stay.']
    for d in closure():
        kind = 'enum' if d['enum'] else 'class'
        lines.append(f'-keep {kind} {d["binary"]} {{ *; }}')
    return '\n'.join(lines) + '\n'


if __name__ == '__main__':
    out = rules()
    if len(sys.argv) == 3 and sys.argv[1] == '--check':
        current = open(sys.argv[2], encoding='utf-8').read()
        if current != out:
            sys.stderr.write('Moshi keep rules are out of date. Regenerate with tools/perf-lab/moshi_keep.py\n')
            import difflib
            sys.stderr.writelines(difflib.unified_diff(current.splitlines(True), out.splitlines(True), 'committed', 'generated'))
            sys.exit(1)
        print(f'Moshi keep rules up to date ({out.count(chr(10)) - 4} classes)')
    else:
        sys.stdout.write(out)
