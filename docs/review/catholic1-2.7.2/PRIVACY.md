# Privacidad, datos y regresiones · Catholic1 2.7.2

Método: inspección estática, cálculo y fuentes, más las pruebas ejecutadas que se indican. No se usaron datos del propietario:
todas las pruebas usan datos sintéticos. Ficha completa: [notas/privacidad-rendimiento.md](notas/privacidad-rendimiento.md);
amplificador de voz en [AUDIO-LATENCY.md](AUDIO-LATENCY.md).

## Lo que está bien (PASS)

- Room en versión 5 con migraciones explícitas y sin `fallbackToDestructiveMigration`. Las columnas de las 13 entidades
  coinciden con el esquema exportado. De 2.7.1 a 2.7.2 no cambian datos ni claves de DataStore: la actualización no pone en
  riesgo diario, intenciones, hábitos, novenas ni marcadores.
- Copia de Android excluida, incluida la transferencia entre dispositivos de Android 12+.
- Registros saneados, sin analítica ni SDK de terceros; componentes exportados y FileProvider correctos.
- Avisos sin duplicados y reprogramados al reiniciar, cambiar la hora o actualizar.
- Amplificador de voz: sin archivos, registros ni red; micrófono liberado al salir; revocar el permiso con la app abierta
  termina el proceso (**prueba ejecutada en emulador**).

## Hallazgos

| ID | Sev. | Área | Hallazgo | Ficha completa (15 campos) |
|---|---|---|---|---|
| PRIV-01 | P1 | Privacidad y rendimiento | La APK distribuida es depurable | [ficha](notas/privacidad-rendimiento.md) |
| PRIV-02 | P2 | Privacidad y rendimiento | Girar la pantalla corta la narración fuera del Rosario | [ficha](notas/privacidad-rendimiento.md) |
| PRIV-03 | P2 | Privacidad y rendimiento | Escrituras privadas fuera de la cola segura | [ficha](notas/privacidad-rendimiento.md) |
| PRIV-04 | P3 | Privacidad y rendimiento | Descartar una corrección sin preguntar | [ficha](notas/privacidad-rendimiento.md) |
| PRIV-05 | P3 | Privacidad y rendimiento | Notas de tentaciones en el estado guardado | [ficha](notas/privacidad-rendimiento.md) |
| PRIV-06 | P3 | Privacidad y rendimiento | Coordenadas sin redondear a tres destinos | [ficha](notas/privacidad-rendimiento.md) |
| PRIV-07 | P3 | Privacidad y rendimiento | Mi oratorio fuera de la copia cifrada | [ficha](notas/privacidad-rendimiento.md) |
| PRIV-08 | P3 | Privacidad y rendimiento | Factor de trabajo de la copia cifrada | [ficha](notas/privacidad-rendimiento.md) |
| PRIV-09 | P3 | Privacidad y rendimiento | Cobertura de la protección de capturas | [ficha](notas/privacidad-rendimiento.md) |
| VOZA-01 | P1 | Amplificador | Una llamada que entra mientras se escucha no detiene el amplificador (micrófono abierto, captura silenciada por Android) | [AUDIO-LATENCY.md](AUDIO-LATENCY.md#voza-01--p1--una-llamada-que-entra-mientras-se-escucha-no-detiene-el-amplificador) |
| VOZA-02 | P2 | Amplificador | Las alarmas de desconexión pasan por el hilo principal | [AUDIO-LATENCY.md](AUDIO-LATENCY.md) |
| VOZA-05 | P3 | Amplificador | Captura no marcada como sensible a la privacidad | [AUDIO-LATENCY.md](AUDIO-LATENCY.md) |

## Prioridad

1. **PRIV-01 (P1):** la APK distribuida se compila depurable. Con la depuración USB activa, `run-as` permite extraer la
   base de datos del diario. El cambio está ya probado en el laboratorio F3 (candidato B: no depurable y perfilable), sin
   cambiar paquete ni firma. Es una decisión del propietario porque afecta al flujo de publicación.
2. **PRIV-02 y PRIV-03 (P2):** girar la pantalla corta la narración fuera del Rosario, y algunas escrituras del diario y de
   las victorias no capturan errores ni van por la cola segura.
