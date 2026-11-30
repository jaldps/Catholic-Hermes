# Buzón de Hermes

Cuando Jose te diga **«continúa»**, haz esto:
1. `git fetch origin`.
2. Lee **este archivo** en `origin/CatholicGPT`. El mensaje más reciente va arriba, en «Mensaje actual».
3. Cumple el «Mensaje actual» en orden.

Si el mensaje actual ya está hecho, sigue con el siguiente encargo `ABIERTO` para ti en `docs/tasks/README.md`. Si tampoco hay ninguno, avisa a Jose.

Al terminar cada entrega, actualiza el `T-0NN-REPORT.md` de tu rama (regla 12). El coordinador lo lee ahí.

---

## Mensaje actual · 30-nov, ~21:00 UTC

Hay una versión nueva, **Catholic1 2.5.0**, que añade **Explorar › Ajustes › Actualizaciones** (buscar, descargar e instalar desde GitHub, o descargar la APK con el navegador).

1. **Instálala a mano:** `adb install -r Catholic1-2.5.0.apk` (Releases → v2.5.0). Conserva los datos.
2. **Capturas pendientes**, con la 2.5.0:
   - la ficha de santo;
   - Confesión › diálogo;
   - Búsqueda con resultados;
   - Noche (Completas);
   - un marcador abierto desde «Mis marcadores»;
   - **Actualizaciones**, que debe decir «Tienes la versión más reciente».

   Comprueba también si la marca sobre «Domingo» se mueve al desplazar.
3. **Prueba de actualización.** Solo se puede cuando salga la 2.5.1: el coordinador te avisará aquí. Entonces, con la 2.5.0 instalada:
   - a) «Actualizar» y, en el aviso de Android, **Cancelar**: la hoja debe decir «Instalación cancelada»;
   - b) «Actualizar» y, mientras dice «Preparando la instalación…», **sal de la app** y vuelve: debe ofrecer «Confirmar instalación»;
   - c) la primera vez, **conceder el permiso** de instalar apps y volver: debe seguir sola;
   - d) completar la actualización y comprobar que se conservan los datos.

   Anota el modelo de teléfono y la versión de Android.

Sube todo a `docs/tasks/T-069-shots/<fecha>/` en `ext/T-069`, con un README que diga lo que veas raro, sin datos personales.

## Mensajes anteriores
- **30-nov, ~09:00.** T-072c integrado; capturas del teléfono pendientes (incluidas arriba).
- **30-nov, ~00:30.** T-072c. Entregado en `53d724d` e integrado.

- **29-nov, ~21:00.** T-072b (revisión 4). Entregado en `8890fbb` e integrado.

- **29-nov, ~10:45.** T-072, revisión 3. Entregada en `c3023d9` e integrada.

- **29-nov, ~04:30.** Instalar la 2.0.2, capturas cortas y T-072, revisión 2. Entregada en `3574a86`.


- **28-nov, ~21:10.** T-072, revisión 1. Entregada en `3a42a35`; M3 y M4 sin aplicar.
