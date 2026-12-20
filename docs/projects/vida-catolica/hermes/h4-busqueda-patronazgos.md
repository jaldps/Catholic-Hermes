# Encargo para Hermes · H4 · Buscar por patronazgo dentro de Santos (F03, paso 1)

Lee primero `docs/projects/vida-catolica/hermes/README.md` (reglas comunes). Rama: `ext/vida-f03-busqueda` desde `ext/vida-catolica`.

## Problema

La búsqueda general ya encuentra a un santo por su patronazgo (`app/src/main/java/com/example/data/search/SearchSources.kt`,
líneas ~61 y ~67: une biografía y `profile.patronages`). Pero el buscador **dentro** de Santos
(`app/src/main/java/com/example/ui/screens/SaintsScreen.kt`) no mira los patronazgos:

- Santos del mundo: `worldMatches` (cerca de la línea 185) mira nombre, país y biografía.
- Calendario general: el filtro cerca de la línea 266-273 mira título y biografía del perfil.

Así, escribir un patronazgo que ya está en los datos (por ejemplo, uno de `patronages.es` en
`app/src/main/assets/saints/saints-q*.json`) da resultado en la búsqueda general y no en Santos.

## Qué cambiar

1. En los dos filtros de `SaintsScreen.kt`, añade la coincidencia con `profile.patronages.get(language)` (cada elemento
   pasado por la misma función `fold`, que quita acentos y mayúsculas). Para el calendario general, el perfil es
   `profiles[c.key]`; para el mundo, `w.profile`. Si el perfil o la lista faltan, no falla: simplemente no coincide.
2. Si es sencillo, extrae la comprobación a una función `internal` pequeña (por ejemplo
   `saintMatchesQuery(name, extra, bio, patronages, folded)`) para poder probarla sin interfaz.
3. No cambies los datos de santos, ni la búsqueda general, ni el orden de resultados, ni las etiquetas de prueba.
   No añadas patronazgos.

## Pruebas

- Elige **un santo real** de `saints-q*.json` con `patronages.es` no vacío y anota cuál en el informe.
- En `app/src/test/java/com/example/SaintsScreenTest.kt` (o una clase nueva `SaintsPatronageSearchTest.kt`) comprueba:
  buscar ese patronazgo **sin acentos y en minúsculas** encuentra al santo en Santos; buscar el mismo texto en la
  búsqueda general (mira `GlobalSearchIndexTest.kt` para ver cómo se consulta) también lo encuentra; buscar un texto
  inventado («zzzz») no encuentra nada; y buscar por el nombre sigue funcionando.
- Añade `docs/projects/vida-catolica/ci/pruebas/f03-busqueda.txt` con las clases que uses (y `com.example.GlobalSearchIndexTest`).

## Informe

`docs/projects/vida-catolica/informes/F03-busqueda.md`: santo y patronazgo usados, archivos cambiados, pruebas.
Recuerda que las 56 fichas del mundo hoy no tienen patronazgos: eso **no** es un error a corregir aquí.
