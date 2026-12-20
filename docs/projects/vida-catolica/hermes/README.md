# Encargos para Hermes

Cuatro encargos pequeños del [plan de vida católica](../README.md). Cada uno es independiente: pega en Hermes
**solo un archivo a la vez**, espera su rama y pasa al siguiente.

| Archivo | ID del plan | Rama que crea Hermes |
|---|---|---|
| [h1-santuarios.md](h1-santuarios.md) | F01 | `ext/vida-f01` |
| [h2-titulos-calendario.md](h2-titulos-calendario.md) | C01, paso 3 | `ext/vida-c01-titulos` |
| [h3-padre-nuestro.md](h3-padre-nuestro.md) | A01, solo Padre Nuestro | `ext/vida-a01` |
| [h4-busqueda-patronazgos.md](h4-busqueda-patronazgos.md) | F03, paso 1 | `ext/vida-f03-busqueda` |

## Reglas comunes (valen para los cuatro)

- Repositorio `jaldps/Catholic-Hermes`. Parte de la rama **`ext/vida-catolica`** (no de CatholicGPT) y crea la rama
  indicada. Al terminar, haz push de la rama. Si puedes, abre un pull request en borrador hacia `ext/vida-catolica`.
- **No fusiones, no cambies la versión, no toques `dist/`, `tools/hermes-preview.gradle`, la firma ni los workflows.**
- Lee `AGENTS.md`. **Nunca** ejecutes la batería completa de pruebas. Si tienes el entorno Android, compila con
  `:app:compileDebugKotlin` y corre solo las clases del encargo. Si no lo tienes, no pasa nada: al hacer push,
  GitHub Actions («Vida check») compila, corre las clases de `docs/projects/vida-catolica/ci/pruebas/*.txt` y genera
  un APK de prueba.
- Cada encargo añade su propio archivo `docs/projects/vida-catolica/ci/pruebas/<id>.txt` con sus clases de prueba,
  una por línea, con paquete completo (`com.example.NombreTest`). No edites los archivos de otros encargos.
- Siempre los tres idiomas: español, inglés y portugués de Brasil. No inventes textos litúrgicos, oraciones,
  citas, fechas ni concesiones. Si dudas, deja el texto como está y anótalo en el informe.
- No cambies identificadores, claves de datos, etiquetas de prueba (`testTag`) que ya existan, ni el esquema de la base de datos.
- Entrega un informe corto en `docs/projects/vida-catolica/informes/<ID>.md`: qué cambiaste (archivos y líneas),
  qué pruebas añadiste, qué corriste y el resultado, y qué quedó pendiente. Commits pequeños con mensaje claro.
- Si algo del encargo no coincide con el código que encuentras, **para y explícalo en el informe** en lugar de improvisar.
