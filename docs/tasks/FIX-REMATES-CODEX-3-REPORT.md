# Remates de Codex · enlaces, perfil y santos

Rama `ext/fix-remates-codex-3`, desde `CatholicGPT` en `7262405b`. Sigue el mensaje del buzón sobre los remates ya integrados.

- **N2.** Una prueba abre el paso «Tu primera Misa» a 360 dp de ancho con texto al 130 % y comprueba que la descripción accesible de cada enlace incluye su título y el aviso «Se abre en el navegador».
- **N5.** La prueba de Confesión con texto al 130 % comprueba el estado sin preguntas ni notas y añade una nota. En ese estado espera «Aún no hay preguntas marcadas» y la acción de borrar.
- **N4.** El subtítulo de «Tu perfil» habla del momento de fe y el tiempo disponible hoy. Ajusté las versiones en inglés y portugués brasileño.
- **Santos del mundo.** La búsqueda comparte `worldSaintSubtitle` con Santos. La prueba de Pedro Calungsod espera el país y la fecha con sus espacios duros.
- El Credo en inglés queda como está en la rama base, pendiente de la decisión de Jose.

## Validación

- `git diff --check`: correcto.
- `:app:compileDebugUnitTestKotlin` terminó con `BUILD SUCCESSFUL`. Se compiló la app y las pruebas. La ejecución de las pruebas queda pendiente según la regla 11 del protocolo de encargos.
