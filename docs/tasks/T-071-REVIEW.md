# T-071 · Revisión 1 (crítico independiente, 29-nov · `ext/T-071` @ `a472385`, entrega parcial)

**Veredicto: CAMBIOS** en Rosario y Coronilla. Los iconos de T-073 (con M7), el *Shared fix* `optionTags` y el catálogo de «Otras coronillas» están bien. El detalle completo, con la evidencia, está en [`T-071-CRITICA-1.md`](T-071-CRITICA-1.md).

**Bien resuelto:**
- contenido religioso intacto;
- ningún `testTag` perdido;
- arrastre, TalkBack, voces V/R, guía y sesión conservados;
- el transporte, con un único círculo dorado de 64 dp y etiquetas en una línea;
- la tarjeta de oración opaca con V./R. en `accent`;
- la tira de cuentas plana;
- el catálogo.

## Para Chaty

1. **H1 · Lectura primero.** Al entrar no se ven ni la oración ni las cuentas, y el `scrollTo(0)` las vuelve a esconder en cada década.
   - Opción recomendada, que se aplica salvo que Jose diga otra cosa: la **imagen del misterio va después de la tarjeta de oración**, con un enlace «Ver el misterio ›» bajo el título.
   - El selector de misterio pasa a ser un enlace «Misterios Gozosos ›» en la línea del antetítulo.
   - Así, el título, el contador, las cuentas y el principio de la oración caben en la primera vista.
   - **No vuelvas arriba en cada década:** conserva la posición de lectura.
2. **M1.** Al conservar el scroll, descuenta la barra de estado más la barra compacta: `prayerStartPx - (statusBarHeight() + 52.dp + 8.dp)`.
3. **M2.** El título de la barra compacta: `AppInlineTitle(…)` con «Coronilla» o el nombre de la coronilla, no «Rosario».
4. **M3.** Quita la pulsación de la fila «Paso N de M» y deja solo su semántica de progreso. «Avance» pasa a llamarse **«Opciones»**, con un icono.
5. **M4.** Accesibilidad:
   - el nombre accesible contiene la etiqueta visible: «Guía, instrucciones» y «Aa, tamaño y fuente del texto»;
   - «Otras ▾» se lee como «Otras»;
   - «Guía» como `Role.Switch` con su estado.
6. **M5.** La barra «Guía · Aa · Opciones» va en `caption` con icono de 20 dp en `textSecondary`, a 44 dp de alto. La guía activa se marca con el icono relleno, no con negrita.
7. **M6 · Un solo oro de Noche.** Opción recomendada, que se aplica salvo que Jose diga otra cosa:
   - V. y R. en `accent` como texto, que ya lo son;
   - la cuenta actual en `brand` (marfil de Noche) con un anillo dorado fino, sin relleno de oro;
   - el único relleno dorado es «Siguiente».
8. **M7.** Los iconos:
   - el libro relleno, con el mismo trazado que el contorno y `fill`;
   - el halo con `ry 1,8`, centro en `y 3,6` y la cabeza en `y 11`, dentro del margen de 2 dp;
   - captura del dock con Leer activo e inactivo, y de Santos, de Día y de Noche.
9. **L:** los que puedas del informe del crítico:
   - el ancho fijo de la marca V./R.;
   - `remember` para la medida;
   - el crédito en `footnote`;
   - los enlaces con el estilo `link` y «›».

**H2** (la barra compacta se queda puesta con un `scrollTo` programático) **es de la capa compartida y lo corrige el coordinador**: la visibilidad de la barra se calculará desde la posición del banner.

Después sigue con el resto de T-071: la raíz de Orar, el lector de oración, el día de novena y Noche, un push por pantalla y capturas al 60 %.

---

# Revisión 2 (crítico, 29-nov · `ext/T-071` @ `e8f3282`)

**APROBADO CON CAMBIOS. INTEGRADO en `CatholicGPT`** (Catholic1 2.2.0): Rosario, Coronilla, «Otras coronillas», raíz de Orar, iconos y *Shared fix*.

- **Resueltos:** H1 (lectura primero), M1–M7 y casi todos los L. Orar cumple el §3.
- **H2** (la barra compacta) quedó resuelto en `CatholicGPT`. Vuelve a capturar Rosario y Coronilla con la base nueva.

**Para Chaty, antes de seguir con los lectores:**
1. **Icono de Básicas:** usa las manos juntas, que es el icono de Orar en el dock. Elige otro, por ejemplo una cruz.
2. **«Ver el misterio ›» y «Sobre esta coronilla ›»:**
   - área táctil de 48 dp (hoy 36);
   - más aire antes del segmentado;
   - el mismo peso de letra que el enlace del antetítulo.
3. **Accesibilidad:**
   - «Guía» se anuncia como interruptor (activada o desactivada), no como expandida o contraída;
   - en Coronilla y en las otras coronillas, «Opciones» no debe decir «del rosario».
4. **Capturas:**
   - una coronilla de «Otras» con el título compacto y el crédito;
   - el crédito de la pintura del Rosario;
   - el último paso;
   - 320 dp al 130 %.
5. **Menores:**
   - 8 dp sobre el círculo de «Siguiente»;
   - anillo de 1,5–2 dp en la cuenta actual de Noche;
   - etiqueta «Cambiar misterios» para TalkBack en el enlace del antetítulo.
6. **Los lectores que faltan** (oración, día de novena y Noche) usan la **`AppReadingBar`** de T-074, con hueco para «Marcar» (T-076).
