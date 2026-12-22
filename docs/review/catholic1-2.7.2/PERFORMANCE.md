# Rendimiento · Catholic1 2.7.2

**Importante.** Las cifras de esta página proceden de un emulador Android 14 x86_64 en un runner de GitHub con renderizado
por software (swiftshader) o de la JVM del runner. Sirven para comparar ejecuciones y detectar comportamientos, **no** para
predecir la experiencia en un teléfono real, que suele ser bastante más rápido en gráficos.

## Mediciones ejecutadas (emulador, 8 repeticiones)

Se rellenan desde `evidence/` en la sección «Datos».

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
