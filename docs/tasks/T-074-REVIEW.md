# T-074 · Revisión (crítico independiente, 29-nov)

- **Ronda 1** (`7e1b6e5`): APROBADO CON CAMBIOS, con 9 M y 17 L.
- **Ronda 2** (`6c479dd`): **APROBADO CON CAMBIOS menores**, sin ningún H ni M abierto. **T-074 queda INTEGRADO** en `CatholicGPT` y entra en la 2.1.0. El detalle está en [`T-074-CRITICA-2.md`](T-074-CRITICA-2.md).

Trabajo:
- **Codex:** la raíz de Leer (`10fe098`).
- **Subagente del coordinador:**
  - los lectores de capítulo y de Misa;
  - el Catecismo, con las citas pulsables;
  - los cursos y la lección;
  - los planes;
  - la capa compartida: `AppReadingBar` (con hueco para «Marcar», T-076), la etiqueta de borrar de `AppSearchBar` localizada y el glifo `MASS` (cáliz).

Decisiones del dueño:
- se quita la fila «Lecturas de la Misa»;
- «Marcar» será **T-076**.

## Retoques L pendientes (no bloquean)

1. **Cáliz:** base más ancha y baja, y tallo más largo, para que a 24 dp no se lea como reloj de arena o trofeo.
2. **Rango en la hoja de la lección:** «14–17» con raya corta también dentro de la hoja.
3. **`AppSearchBar`:** el valor por defecto de `clearLabel` sigue en inglés. Hay que pasarlo en las 6 llamadas restantes, de T-071, T-072 y T-075, o hacerlo obligatorio.
4. **`AppReadingBar`:** exigir las etiquetas de escuchar y pausar cuando hay `onListen`.
5. **Capturas que faltan:** el horizontal de la lección, `VerseSheet`, EN, PT y el 130 %.
6. **Pulido:**
   - «Leído» repetido en el día leído;
   - el pozo del cáliz junto a la imagen de la Misa;
   - la clave de `SaveableStateProvider` por párrafo.
