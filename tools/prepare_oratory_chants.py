"""Run with the extracted Mendeley Data v1 directory as argument (NumPy, SciPy, FFmpeg).
Only original Schoeps KFM6 stereo WAVs from doi:10.17632/8pfr827r8d.1 are accepted.
"""
import hashlib
from pathlib import Path
import json
import subprocess
import sys
import numpy as np
from scipy import signal

RATE = 48000
DEST = Path(__file__).resolve().parents[1] / "app/src/main/assets/oratory/sound"
TRACKS = [
    ("Ezekiel_sphere.wav", "vidi", "Vidi aquam", 0.38, 112.2,
     "d4e4549576fb768d97145ed45b37351e8472cb7d1523a6c695343cb0fa65ec19"),
    ("Psalm41_sphere.wav", "sicut", "Sicut cervus", 0.12, 234.8,
     "59d6b3904b6cb5944eae2e5ae185871c5c4ee5933cfb58133389128b5b8b3267"),
]


def room(channel):
    """Short early reflections and a diffuse, damped tail. No sampled impulse response."""
    rng = np.random.default_rng(761 + channel)
    t = np.arange(3 * RATE) / RATE
    tail = rng.standard_normal(t.size) * np.minimum(1, np.maximum(0, (t-.035)/.045))
    ir = np.zeros_like(t)
    for cutoff, rt60, gain in [(6400, 1.6, .20), (2900, 2.65, .32)]:
        band = signal.butter(2, [110, cutoff], 'bandpass', fs=RATE, output='sos')
        decay = signal.sosfilt(band, tail) * 10**(-3*t/rt60)
        ir += gain * decay / np.linalg.norm(decay)
    for ms, gain in [(19, .14), (32, -.10), (46, .08), (63, .06)]:
        ir[round((ms+channel*1.7)*RATE/1000)] += gain
    return ir.astype('float32')


def prepare(root, name, key, title, start, end, digest):
    wav = root / name
    if hashlib.sha256(wav.read_bytes()).hexdigest() != digest:
        raise ValueError(f'Wrong source: {name}')
    raw = subprocess.check_output(['ffmpeg','-v','error','-i',str(wav),'-af',
        f'atrim=start={start}:end={end},highpass=f=60,afade=t=in:d=0.06,afade=t=out:st={end-.09}:d=0.09',
        '-ar',str(RATE),'-f','f32le','-'])
    dry = np.frombuffer(raw, dtype='<f4').reshape(-1,2)
    # Leave a natural breath between phrases. Fold the last second of the room
    # decay under the opening. The loop boundary itself lies before the pickup.
    period = len(dry) + 2*RATE
    mix = np.zeros((period,2), dtype='float32')
    mono = dry.mean(axis=1)
    for ch in range(2):
        wet = signal.oaconvolve(mono, room(ch))
        mix[:,ch] = wet[:period]
        mix[:len(wet)-period,ch] += wet[period:]
    mix[:len(dry)] += dry
    # A small codec guard at the quiet seam, not a fade over the chant.
    n = RATE//100
    mix[:n] *= np.linspace(0,1,n)[:,None]
    mix[-n:] *= np.linspace(1,0,n)[:,None]
    pipe = ['ffmpeg','-hide_banner','-f','f32le','-ar',str(RATE),'-ac','2','-i','-']
    meter = subprocess.run(pipe+['-af','loudnorm=print_format=json','-f','null','-'],
                           input=mix.tobytes(),stderr=subprocess.PIPE,check=True)
    report = meter.stderr.decode()
    stats = json.loads(report[report.rindex("{"):report.rindex("}")+1])
    gain = min(-21.5-float(stats['input_i']), -3-float(stats['input_tp']))
    out = DEST / (key+'.ogg')
    subprocess.run(pipe+['-loglevel','error','-af',f'volume={gain}dB','-c:a','libopus',
        '-b:a','80k','-metadata','title='+title,'-metadata','artist=Mediae Aetatis Sodalicium',
        '-metadata','license=https://creativecommons.org/licenses/by/4.0/',
        '-metadata','comment=Dario D’Orazio, doi:10.17632/8pfr827r8d.1. Trim, EQ, reverb, loop, gain and Opus by Catholic1.',
        '-y',str(out)], input=mix.tobytes(),check=True)
    print(out.name, period/RATE, gain, out.stat().st_size)


if __name__ == '__main__':
    for track in TRACKS:
        prepare(Path(sys.argv[1]), *track)
