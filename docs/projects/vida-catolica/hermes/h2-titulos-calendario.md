# Encargo para Hermes · H2 · Dos títulos del calendario (C01, paso 3)

Lee primero `docs/projects/vida-catolica/hermes/README.md` (reglas comunes). Rama: `ext/vida-c01-titulos` desde `ext/vida-catolica`.

## Problema

`app/src/main/java/com/example/data/liturgy/GeneralRomanSanctoral.kt` es un archivo **generado** por
`tools/import-general-roman.py` a partir de Romcal (commit fijado en el script). Tiene dos errores:

- Línea con `"thomas_aquinas_priest"` (28 de enero): en español dice «Santo Tomás de Aquino, **obispo** y doctor de la
  Iglesia». Santo Tomás era presbítero. Debe decir «Santo Tomás de Aquino, presbítero y doctor de la Iglesia».
  EN y PT ya están bien.
- Línea con `"fabian_i_pope"` (20 de enero): en portugués dice «São Fabiano, **pap** e mártir». Debe decir
  «São Fabiano, papa e mártir». ES y EN ya están bien.

## Qué cambiar

1. En `tools/import-general-roman.py`, añade un diccionario de correcciones explícitas, aplicado después de leer
   `names` y antes de construir las filas. Ejemplo de forma (respeta el estilo compacto del script):
   ```python
   # Correcciones reproducibles sobre las cadenas de Romcal (clave, idioma): (texto, motivo)
   CORRECTIONS={('thomas_aquinas_priest','es'):('Santo Tomás de Aquino, presbítero y doctor de la Iglesia','Romcal es dice «obispo»; era presbítero (memoria del 28-I).'),
                ('fabian_i_pope','pt-br'):('São Fabiano, papa e mártir','Romcal pt-br dice «pap», errata.')}
   for (k,l),(t,_) in CORRECTIONS.items(): assert k in names[l]; names[l][k]=t
   ```
   Comprueba la clave exacta que usa Romcal para cada santo en el script (`key` dentro del bucle); si no es la misma
   que la clave interna, usa la de Romcal y anótalo.
2. Aplica las **mismas dos cadenas** en `GeneralRomanSanctoral.kt`. Si puedes clonar Romcal en el commit fijado
   (`git clone https://github.com/romcal/romcal` y `git checkout 0671305334e0a5ae7eec8f50a46c7a21e3e40347`) y correr
   `python3 tools/import-general-roman.py /ruta/a/romcal` desde la raíz, hazlo y comprueba con `git diff` que
   **solo cambian esas dos líneas**. Si cambia algo más, no lo subas: deshazlo, edita a mano solo las dos líneas y
   explícalo en el informe. No actualices Romcal a otra versión.
3. No toques nada más del calendario.

## Prueba

En `app/src/test/java/com/example/LiturgicalCalendarTest.kt` (o una clase nueva `SanctoralTitlesTest.kt` si prefieres
no tocar la existente), añade una prueba que busque en `GeneralRomanSanctoral` las dos claves y compruebe:
el título ES de `thomas_aquinas_priest` contiene «presbítero» y no «obispo»; el título PT de `fabian_i_pope`
contiene «papa e mártir». Añade `docs/projects/vida-catolica/ci/pruebas/c01-titulos.txt` con la clase que uses.

## Informe

`docs/projects/vida-catolica/informes/C01-titulos.md`: el diff de las dos líneas, si pudiste regenerar o no, y una
lista de **otros títulos que te parezcan dudosos** (solo anotados, sin cambiarlos).
