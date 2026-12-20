# Encargo para Hermes · H1 · Santuarios sin promesa de indulgencia (F01)

Lee primero `docs/projects/vida-catolica/hermes/README.md` (reglas comunes). Rama: `ext/vida-f01` desde `ext/vida-catolica`.

## Problema

En Explorar → Santuarios la app promete algo que sus datos no respaldan:

- `app/src/main/java/com/example/ui/screens/PilgrimageAndHabitsScreen.kt`, item `shrines_intro` (cerca de la línea 455):
  «Lugares santos, su historia y la indulgencia plenaria que ofrecen.» (y EN/PT).
- Mismo archivo, ficha de cada santuario (cerca de la línea 536): tarjeta titulada «Indulgencia plenaria» con
  `icon = Icons.Outlined.Verified` (un sello de verificado).
- Pero los cinco santuarios de `app/src/main/java/com/example/data/repository/PilgrimageAndHabitsData.kt`
  (`rome_vatican`, `holy_sepulchre`, `fatima_sanctuary`, `lourdes_sanctuary`, `santiago_compostela`) usan el mismo
  `indulgenceGuidance`, que dice que la ficha **no documenta ninguna concesión concreta**.

## Qué cambiar (solo esto)

1. Introducción `shrines_intro`, en los tres idiomas:
   - ES «Lugares santos, su historia y orientación para tu peregrinación.»
   - EN «Holy places, their history and guidance for your pilgrimage.»
   - PT «Lugares santos, sua história e orientação para a sua peregrinação.»
2. Tarjeta de la ficha: título «Sobre las indulgencias» / «About indulgences» / «Sobre as indulgências», y cambia
   el icono `Icons.Outlined.Verified` por `Icons.Outlined.Info` (o `Icons.AutoMirrored.Outlined.HelpOutline` si
   `Info` no está disponible en el proyecto). Quita el import de `Verified` si queda sin uso.
3. **No cambies** el texto de `indulgenceGuidance` ni el resto de la ficha. No añadas ninguna concesión, decreto,
   fecha ni número. No digas que un santuario «no tiene» indulgencia.
4. Busca en el mismo archivo y en `app/src/main/res/` cualquier otro texto o `contentDescription` de Santuarios que
   prometa la indulgencia (por ejemplo, la entrada del menú que abre Santuarios). Si lo hay, cámbialo con el mismo
   criterio y menciónalo en el informe. Si no lo hay, dilo en el informe.

## Prueba

Nueva clase `app/src/test/java/com/example/ShrineIndulgenceCopyTest.kt` (prueba JVM normal, sin Robolectric si se
puede): recorre los cinco santuarios de `PilgrimageAndHabitsData` y comprueba que su `plenaryIndulgenceNote` en ES,
EN y PT existe y no está vacío. Si el texto de la introducción y el título de la tarjeta se pueden mover a constantes
o a una función pequeña (por ejemplo `shrinesIntro(language)` y `shrineIndulgenceCardTitle(language)` en el mismo
archivo, `internal`), hazlo y comprueba en la prueba que ninguna de las tres versiones contiene «plenaria»,
«plenary» ni «plenária». Añade `docs/projects/vida-catolica/ci/pruebas/f01.txt` con `com.example.ShrineIndulgenceCopyTest`.

## Informe

`docs/projects/vida-catolica/informes/F01.md` con una tabla de una fila por santuario: id, fuente que ya cita la
ficha, y la decisión «se mantiene la orientación general; la app no acredita una concesión concreta».
