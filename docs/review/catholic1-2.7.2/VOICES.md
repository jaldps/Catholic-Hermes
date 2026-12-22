# Voces sin conexión · 6 opciones por idioma

Encargo añadido por el propietario: seis voces descargables, libres de derechos y expresivas por idioma (ES, EN, PT-BR),
preferiblemente tres masculinas y tres femeninas, que se puedan usar en la app. Investigación completa con citas de cada
licencia: [notas/voces.md](notas/voces.md). **Nadie ha escuchado todavía estas voces en esta auditoría**: las muestras se
generaron en CI para que las escuche el propietario.

## Motor actual y qué cabe en él

- La app ejecuta hoy solo modelos **Piper/VITS** con sherpa-onnx 2.0.3 y su propio fonemizador (eSpeak NG por piper-phonemize).
- sherpa-onnx 2.0.3 ya incluye **Kokoro** y **Supertonic**. Kokoro acepta los fonemas que la app ya produce, así que no hace
  falta un motor nuevo: basta una rama `kokoro` en `engineFor` y una descarga por partes con SHA-256, como la que Codex ya
  escribió para Supertonic en `ext/oratorio-bt-latencia` (commit 54b8691).
- Ninguna voz va dentro de la APK: todas se descargan y se verifican con longitud y SHA-256. Impacto en la APK: 0 bytes.

## Licencias, en una frase cada una

- **Kokoro-82M:** Apache-2.0. Libre, uso comercial permitido, atribución recomendada. Una descarga de 132 353 410 bytes cubre los tres idiomas (54 locutores).
- **Piper davefx (ES), faber y jeff (PT-BR):** datos CC0. Libres.
- **Supertonic 3 (rama de Codex):** BigScience OpenRAIL-M. Sin regalías y con uso comercial, **pero con restricciones de
  uso** que deben figurar en las condiciones de la app y obligación de indicar que el audio es sintético. No es «libre de
  derechos» en sentido estricto. Acento portugués (BR o PT) no documentado.
- **Descartadas:** voces no comerciales (Laura, Miro y Dii, que **hoy están en el catálogo**: hallazgo VOZ-01), MMS de Meta,
  hfc y ryan; lessac (datos solo para investigación) y sus derivadas.

## Propuesta

| Idioma | Femeninas | Masculinas | Con licencia sin restricciones |
|---|---|---|---|
| Inglés | Kokoro af_heart (A), af_bella (A−), bf_emma (B−, británica) | Kokoro am_fenrir, am_michael, am_puck (C+) | **Sí, las 6** (Apache-2.0) |
| Español | Kokoro ef_dora · Supertonic F (2, por escucha) | Kokoro em_alex · Supertonic M · Piper davefx | 3 de 6; con solo licencias libres hay 2 femeninas (ef_dora y la actual Sharvard F) |
| Portugués de Brasil | Kokoro pf_dora · Supertonic F (2) | Kokoro pm_alex · Supertonic M · Piper faber | 3 de 6; con solo licencias libres hay 1 femenina (pf_dora) |

Las notas (A, A−, B−, C+) son las que publica el autor de Kokoro en VOICES.md, no escucha propia. El autor advierte que las
voces que no son inglesas pueden ser débiles. **Respuesta honesta al encargo:** en inglés hay seis voces limpias; en español y
portugués de Brasil no existen hoy tres femeninas expresivas con licencia sin restricciones. Para completar seis hay que
aceptar Supertonic con sus condiciones o quedarse con menos voces.

## Muestras para escuchar y huellas

Generadas en GitHub Actions con el mismo texto en cada idioma (señal de la cruz y una fórmula de proclamación), con
sherpa-onnx 1.13.8 y su eSpeak NG incluido: **[voces-muestras/](voces-muestras/)** (17 archivos MP3, 1,1 MB).
Incluyen, para comparar, las dos voces actuales de Sharvard (`piper_es_ES-sharvard-medium_sid0/1`).
Las muestras de Supertonic ya estaban en la rama de Codex
(`docs/projects/rendimiento/escucha/supertonic/es.mp3`, `en.mp3` y `pt.mp3`).

| Archivo | Voz |
|---|---|
| kokoro_ef_dora_sid28_es · kokoro_em_alex_sid29_es · kokoro_em_santa_sid53_es | Kokoro, español (F, M, M) |
| kokoro_pf_dora_sid42_pt · kokoro_pm_alex_sid43_pt · kokoro_pm_santa_sid44_pt | Kokoro, portugués de Brasil (F, M, M) |
| kokoro_af_heart, af_bella, bf_emma, am_fenrir, am_michael, am_puck | Kokoro, inglés (3 F, 3 M) |
| piper_es_ES-davefx-medium_sid0 | Piper davefx, español (género no documentado) |
| piper_pt_BR-faber-medium_sid0 · piper_pt_BR-jeff-medium_sid0 | Piper, portugués de Brasil (género no documentado) |
| piper_es_ES-sharvard-medium_sid0 · sid1 | voces actuales, como referencia |

El fonemizador de las muestras es el de sherpa-onnx en Python, no el de la app: la pronunciación puede variar un poco.
Una primera tanda con sherpa-onnx 2.0.4, que ya no trae eSpeak, generaba audios en español y portugués un 40 % más cortos
(palabras omitidas) y se retiró. Esto confirma VOZ-04: con Kokoro hay que pasar siempre los fonemas de la app.

Huellas SHA-256 calculadas en CI (desde los servidores oficiales) en `hashes.json`, listas para el catálogo:

| Archivo | Bytes | SHA-256 (inicio) |
|---|---|---|
| kokoro-int8-multi-lang-v1_0.tar.bz2 (release oficial sherpa-onnx) | 132 353 410 | 72c347230107ef8a… |
| es_ES-davefx-medium.onnx (rhasspy/piper-voices @97f21836) | 63 221 984 | d2c9224e122321aa… |
| pt_BR-faber-medium.onnx (ídem) | 63 221 984 | 75e913eb463db0b6… |
| pt_BR-jeff-medium.onnx (ídem) | 63 221 984 | 82ddcdb01a0342f0… |

## Hallazgos

| ID | Sev. | Área | Hallazgo | Ficha |
|---|---|---|---|---|
| VOZ-01 | P2 | Voces sin conexión | Tres voces del catálogo actual tienen licencia no comercial o sin derivados (Laura, Miro, Dii) | [ficha](notas/voces.md) |
| VOZ-02 | P3 | Voces sin conexión | Rama Supertonic: la voz no se identifica como sintética, como exige OpenRAIL-M (Anexo A e) | [ficha](notas/voces.md) |
| VOZ-03 | P3 | Voces sin conexión | Rama Supertonic: falta el aviso de copyright y licencia en NOTICE | [ficha](notas/voces.md) |
| VOZ-04 | P3 | Voces sin conexión | Kokoro en inglés por lexicón omitiría en silencio palabras desconocidas (nombres bíblicos) | [ficha](notas/voces.md) |

La prueba `VoiceLicencePolicyTest` se ejecutó en CI y **falla en 2.7.2** con `pt_BR-miro-high, es_MX-laura-high, pt_BR-dii`.

## Siguiente paso recomendado

1. El propietario escucha las muestras y elige.
2. Retirar o sustituir Laura, Miro y Dii (VOZ-01), o confirmar por escrito con sus autores que su uso está permitido.
3. Implementar Kokoro como paquete compartido (una descarga, tres idiomas), con prueba de pronunciación de nombres bíblicos.
4. Si se acepta Supertonic: añadir sus restricciones de uso a las condiciones, la etiqueta «voz sintética» y el aviso en NOTICE (VOZ-02, VOZ-03).

Esto es una revisión asistida por IA, no asesoría jurídica.
