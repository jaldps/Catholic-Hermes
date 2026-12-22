# Rendimiento · Catholic1 2.7.2

**Importante.** Las cifras de esta página proceden de un emulador Android 14 x86_64 en un runner de GitHub con renderizado
por software (swiftshader) o de la JVM del runner. Sirven para comparar ejecuciones y detectar comportamientos, **no** para
predecir la experiencia en un teléfono real, que suele ser bastante más rápido en gráficos.

## Mediciones ejecutadas (emulador, 8 repeticiones)

Ejecutado con `am start -W` en el emulador (API 34, x86_64, perfil pixel_6, swiftshader). Dos ejecuciones independientes:

| Medida | Ejecución 51171494410 | Ejecución 51174183854 |
|---|---|---|
| Arranque en frío, 8 veces (ms): mínimo / mediana / máximo | 3552 / 5020 / 5865 | 5292 / 6373 / 9374 |
| Vuelta a primer plano («HOT»), 7 válidas (ms): mínimo / mediana / máximo | 1657 / 1854 / 2723 | 1114 / 1779 / 1927 |
| Memoria en Inicio (`dumpsys meminfo`, TOTAL PSS) | ~185 MB | 189,5 MB |
| Fotogramas lentos (`gfxinfo`) | 100 % | 100 % |

La primera medida «warm» de cada ejecución salió como UNKNOWN y se descarta. La diferencia entre ejecuciones (mediana 5,0 s
frente a 6,4 s) muestra cuánto varía el runner: no se puede sacar de aquí una cifra de arranque para teléfonos.
El 100 % de fotogramas lentos se debe al renderizado por software y **no** es un hallazgo. En la escena de Mi oratorio el
proceso usó un 83–89 % de CPU sostenido en `top` (renderizado por software de la escena); en un teléfono hay que medirlo con
GPU (HARDWARE-PENDING.md).

Datos: [startup.tsv (1)](evidence/ci/run-51171494410/out-emulator/emulator/startup.tsv),
[startup.tsv (2)](evidence/ci/run-51174183854/out-emulator/emulator/startup.tsv),
[meminfo](evidence/ci/run-51174183854/out-emulator/emulator/meminfo_home.txt),
[gfxinfo](evidence/ci/run-51174183854/out-emulator/emulator/gfxinfo_home.txt).

Coste del procesado de voz en la JVM del runner: 0,8–1,4 µs por bloque de 10 ms (ver AUDIO-LATENCY.md). No es un factor.

## Hallazgos (estáticos y estimaciones)

| ID | Sev. | Área | Hallazgo | Ficha completa (15 campos) |
|---|---|---|---|---|
| PERF-01 | P2 | Privacidad y rendimiento | Variante depurable en la distribución | [ficha](notas/privacidad-rendimiento.md) |
| PERF-02 | P2 | Privacidad y rendimiento | Cuatro ABI en la APK de teléfono | [ficha](notas/privacidad-rendimiento.md) |
| PERF-03 | P2 | Privacidad y rendimiento | Recarga del modelo Piper con dos paquetes en diálogo | [ficha](notas/privacidad-rendimiento.md) |
| PERF-04 | P3 | Privacidad y rendimiento | Recreación costosa de MainActivity | [ficha](notas/privacidad-rendimiento.md) |
| PERF-05 | P3 | Privacidad y rendimiento | Biblia completa en memoria | [ficha](notas/privacidad-rendimiento.md) |
| PERF-06 | P3 | Privacidad y rendimiento | Cachés de bitmaps sin liberar ante presión de memoria | [ficha](notas/privacidad-rendimiento.md) |
| PERF-07 | P3 | Privacidad y rendimiento | Coste gráfico de la vela de Mi oratorio | [ficha](notas/privacidad-rendimiento.md) |

Ficha completa: [notas/privacidad-rendimiento.md](notas/privacidad-rendimiento.md).
