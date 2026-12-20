# Encargo para Hermes · H3 · «Rezar el Padrenuestro» abre el Padrenuestro (A01, parte 1)

Lee primero `docs/projects/vida-catolica/hermes/README.md` (reglas comunes). Rama: `ext/vida-a01` desde `ext/vida-catolica`.

## Problema

En Inicio, «Para ti hoy» (y su hoja «Ver todas») muestra sugerencias de `app/src/main/assets/onboarding/profiles.json`.
Las sugerencias `exploring_our_father` y `returning_our_father` dicen «Rezar el Padrenuestro», pero al tocarlas se abre
Orar en general, no la oración. Motivo: `MainApp.openSuggestion(destination)` (en
`app/src/main/java/com/example/ui/MainApp.kt`, cerca de la línea 447) pone `prayersInitialPrayerId = null`.
La búsqueda ya sabe abrir una oración concreta: mira `openFromSearch`, rama `SearchTarget.Prayer`, justo debajo.
La oración tiene el id `our_father` (ya se usa así en `MainApp.kt` y `DoctrineMoral.kt`).

## Qué cambiar

1. `profiles.json`: añade a esas dos sugerencias un campo nuevo `"prayer": "our_father"`. No cambies nada más del archivo.
2. `app/src/main/java/com/example/data/repository/OnboardingCatalog.kt`: añade `val prayer: String? = null` al final de
   `OnboardingSuggestion` y de `RawOnboardingSuggestion`, y cópialo al construir la sugerencia. Si el campo falta, queda null.
3. Haz que el toque lleve la sugerencia, no solo el destino:
   - `ForYouToday.kt`: `onOpen` recibe el `ForYouItem` completo (hoy recibe `item.destination`).
   - `HomeScreen.kt`: `onOpenSuggestion` pasa a ser `(AppDestination, String?) -> Unit` (destino y oración). En la lambda
     local `openSuggestion` conserva el caso `HOME` (desplazarse arriba) y pasa `item.suggestion.prayer` en los demás.
   - `MainApp.kt`: `openSuggestion(destination: AppDestination, prayerId: String? = null)`. En la rama `PRAYERS`, si
     `prayerId` no es null, haz lo mismo que `openFromSearch` hace con `SearchTarget.Prayer` **pero usando `go(...)`
     como hace hoy `openSuggestion`**, para que Atrás vuelva a Inicio; si es null, deja el comportamiento actual.
4. No cambies las sugerencias que ya abren donde dicen. No toques la de Evangelio (`BIBLE`): esa parte la hace el coordinador.

## Inventario (obligatorio)

En el informe, una tabla con **las 19 sugerencias** de `profiles.json`: id, título ES, `destination`, a dónde llega hoy
al tocarla (léelo en el código) y si promete algo más concreto que lo que abre (por ejemplo «Evangelio de hoy» → ¿abre el
Evangelio o la página del día?). Solo anota; no arregles otras.

## Pruebas

- `app/src/test/java/com/example/OnboardingCatalogTest.kt`: añade un caso que cargue el catálogo real y compruebe que
  `exploring_our_father` y `returning_our_father` tienen `prayer == "our_father"`, y que **toda** sugerencia con `prayer`
  apunta a un id de oración que existe (busca cómo otras pruebas obtienen la lista de oraciones, por ejemplo con
  `grep -rn "our_father" app/src/test`). Las demás sugerencias deben tener `prayer == null`.
- Si `WelcomePersonalizationTest.kt` o alguna otra prueba llama a `onOpenSuggestion` / `onOpen` con la firma antigua,
  adáptala sin cambiar lo que comprueba.
- Añade `docs/projects/vida-catolica/ci/pruebas/a01.txt` con `com.example.OnboardingCatalogTest` y
  `com.example.WelcomePersonalizationTest`.

## Informe

`docs/projects/vida-catolica/informes/A01-padre-nuestro.md` con el inventario, los archivos cambiados y las pruebas.
