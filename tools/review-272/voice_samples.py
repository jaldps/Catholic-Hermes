"""Critic 2.7.2 · listening samples and hashes for the proposed offline voices (docs/review/catholic1-2.7.2/VOICES.md).
Runs on a GitHub runner: downloads official sherpa-onnx release archives and pinned Piper files, records
bytes and SHA-256, and synthesises the same short texts with each candidate voice. The phonemiser here is
sherpa-onnx's own (Python wheel), not the app's piper-phonemize program, so pronunciation can differ slightly."""
import hashlib, json, os, subprocess, sys, tarfile, time, urllib.request

OUT = sys.argv[1]; os.makedirs(OUT, exist_ok=True)
WORK = os.path.join(os.environ.get('RUNNER_TEMP', '/tmp'), 'voices'); os.makedirs(WORK, exist_ok=True)
REL = 'https://github.com/k2-fsa/sherpa-onnx/releases/download/tts-models/'
TEXT = {
    'es': 'En el nombre del Padre, y del Hijo, y del Espíritu Santo. Amén. Lectura del libro del profeta Isaías. Palabra de Dios.',
    'en': 'In the name of the Father, and of the Son, and of the Holy Spirit. Amen. A reading from the Book of the Prophet Isaiah. The word of the Lord.',
    'pt': 'Em nome do Pai, e do Filho, e do Espírito Santo. Amém. Leitura do livro do profeta Isaías. Palavra do Senhor.',
}
log = open(os.path.join(OUT, 'voices.log'), 'w')
def say(*a):
    print(*a, flush=True); print(*a, file=log, flush=True)

def fetch(url, dest):
    if not os.path.exists(dest):
        for i in range(3):
            try:
                urllib.request.urlretrieve(url, dest); break
            except Exception as e:
                say('retry', url, e); time.sleep(5 * (i + 1))
    h = hashlib.sha256(open(dest, 'rb').read()).hexdigest()
    return os.path.getsize(dest), h

hashes = []
def archive(name):
    path = os.path.join(WORK, name + '.tar.bz2')
    size, sha = fetch(REL + name + '.tar.bz2', path)
    hashes.append(dict(file=name + '.tar.bz2', url=REL + name + '.tar.bz2', bytes=size, sha256=sha))
    d = os.path.join(WORK, name)
    if not os.path.isdir(d):
        with tarfile.open(path) as t:
            t.extractall(WORK, filter='data')
    return d

# Pinned files the app itself would download for Piper voices (Hugging Face).
try:
    rev = json.load(urllib.request.urlopen('https://huggingface.co/api/models/rhasspy/piper-voices'))['sha']
    for p in ['es/es_ES/davefx/medium/es_ES-davefx-medium', 'pt/pt_BR/faber/medium/pt_BR-faber-medium', 'pt/pt_BR/jeff/medium/pt_BR-jeff-medium']:
        for ext in ('.onnx', '.onnx.json'):
            url = f'https://huggingface.co/rhasspy/piper-voices/resolve/{rev}/{p}{ext}'
            dest = os.path.join(WORK, os.path.basename(p) + ext)
            size, sha = fetch(url, dest)
            hashes.append(dict(file=os.path.basename(p) + ext, url=url, bytes=size, sha256=sha, revision=rev))
except Exception as e:
    say('piper-hf failed', e)

import numpy as np, soundfile as sf, sherpa_onnx
say('sherpa_onnx', getattr(sherpa_onnx, '__version__', '?'))

def save(name, audio):
    if audio.sample_rate <= 0 or len(audio.samples) == 0:
        say('empty audio', name); return
    wav = os.path.join(WORK, name + '.wav')
    sf.write(wav, np.array(audio.samples, dtype=np.float32), audio.sample_rate)
    mp3 = os.path.join(OUT, name + '.mp3')
    subprocess.run(['ffmpeg', '-loglevel', 'error', '-y', '-i', wav, '-ac', '1', '-b:a', '64k', mp3], check=True)
    say('wrote', name, audio.sample_rate, len(audio.samples) / audio.sample_rate)

# Piper (VITS), same family the app runs today.
for lang, name in [('es', 'vits-piper-es_ES-davefx-medium'), ('pt', 'vits-piper-pt_BR-faber-medium'),
                   ('pt', 'vits-piper-pt_BR-jeff-medium'), ('es', 'vits-piper-es_ES-sharvard-medium')]:
    try:
        d = archive(name)
        onnx = [f for f in os.listdir(d) if f.endswith('.onnx')][0]
        cfg = sherpa_onnx.OfflineTtsConfig(model=sherpa_onnx.OfflineTtsModelConfig(
            vits=sherpa_onnx.OfflineTtsVitsModelConfig(model=os.path.join(d, onnx), tokens=os.path.join(d, 'tokens.txt'),
                                                       data_dir=os.path.join(d, 'espeak-ng-data')), num_threads=2))
        tts = sherpa_onnx.OfflineTts(cfg)
        for sid in range(min(tts.num_speakers, 2)):
            save(f'piper_{name.replace("vits-piper-", "")}_sid{sid}', tts.generate(TEXT[lang], sid=sid, speed=1.0))
    except Exception as e:
        say('piper failed', name, repr(e))

# Kokoro-82M v1.0 multi-language int8 (Apache-2.0).
KOKORO = [('es', 28, 'ef_dora'), ('es', 29, 'em_alex'), ('es', 53, 'em_santa'),
          ('pt', 42, 'pf_dora'), ('pt', 43, 'pm_alex'), ('pt', 44, 'pm_santa'),
          ('en', 3, 'af_heart'), ('en', 2, 'af_bella'), ('en', 21, 'bf_emma'),
          ('en', 14, 'am_fenrir'), ('en', 16, 'am_michael'), ('en', 18, 'am_puck')]
LANG = {'es': 'es', 'pt': 'pt-br', 'en': 'en-us'}
try:
    d = archive('kokoro-int8-multi-lang-v1_0')
    lex = ','.join(os.path.join(d, f) for f in ('lexicon-us-en.txt', 'lexicon-zh.txt') if os.path.exists(os.path.join(d, f)))
    def engine(lang):
        k = dict(model=os.path.join(d, 'model.int8.onnx'), voices=os.path.join(d, 'voices.bin'), tokens=os.path.join(d, 'tokens.txt'),
                 data_dir=os.path.join(d, 'espeak-ng-data'), dict_dir=os.path.join(d, 'dict'), lexicon=lex)
        try:
            kc = sherpa_onnx.OfflineTtsKokoroModelConfig(lang=LANG[lang], **k)
        except TypeError:
            kc = sherpa_onnx.OfflineTtsKokoroModelConfig(**k)
        return sherpa_onnx.OfflineTts(sherpa_onnx.OfflineTtsConfig(model=sherpa_onnx.OfflineTtsModelConfig(kokoro=kc, num_threads=2)))
    engines = {}
    for lang, sid, voice in KOKORO:
        try:
            tts = engines.setdefault(lang, engine(lang))
            if lang == 'es' and sid == 28: say('kokoro speakers', tts.num_speakers)
            save(f'kokoro_{voice}_sid{sid}_{lang}', tts.generate(TEXT[lang], sid=sid, speed=1.0))
        except Exception as e:
            say('kokoro failed', voice, repr(e))
except Exception as e:
    say('kokoro archive failed', repr(e))

json.dump(hashes, open(os.path.join(OUT, 'hashes.json'), 'w'), indent=1)
say('done')
