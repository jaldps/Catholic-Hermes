#!/usr/bin/env python3
"""Resume una traza Perfetto de Catholic1: N, P50, P95 (rango superior), máximo por etapa.

Uso: python3 tools/perf/resumen.py TRAZA.perfetto-trace
Necesita trace_processor_shell de Perfetto en el PATH (o en la variable TP). Lee solo la
traza local. Las cifras son eventos de la app: el inicio de MediaPlayer y el callback de
Android son aproximaciones del primer sonido, no una medida acústica.
"""
import csv
import io
import math
import os
import subprocess
import sys
from collections import defaultdict

AQUI = os.path.dirname(os.path.abspath(__file__))


def consulta(traza, sql_file):
    tp = os.environ.get("TP", "trace_processor_shell")
    salida = subprocess.run([tp, "-q", os.path.join(AQUI, sql_file), traza],
                            check=True, capture_output=True, text=True).stdout
    return leer_csv(salida)


def leer_csv(texto):
    lineas = [l for l in texto.splitlines() if l.startswith('"')]
    return list(csv.DictReader(io.StringIO("\n".join(lineas))))


def percentil_superior(valores, p):
    """Percentil por rango superior (nearest-rank), como pide 04-validacion.md."""
    orden = sorted(valores)
    return orden[max(0, math.ceil(p / 100 * len(orden)) - 1)]


def resumen_etapas(filas):
    grupos = defaultdict(list)
    for f in filas:
        if f["dur"] not in ("", "-1"):
            grupos[(f["etapa"], f["proceso"])].append(int(f["dur"]) / 1e6)
    lineas = ["| Etapa | Proceso | N | P50 ms | P95 ms | Máx ms |", "|---|---|---:|---:|---:|---:|"]
    for (etapa, proceso), v in sorted(grupos.items()):
        lineas.append(f"| {etapa} | {proceso} | {len(v)} | {percentil_superior(v, 50):.1f} | "
                      f"{percentil_superior(v, 95):.1f} | {max(v):.1f} |")
    return "\n".join(lineas)


def resumen_contadores(filas):
    ultimo = {}
    for f in filas:
        ultimo[(f["contador"], f["proceso"])] = int(f["valor"])
    lineas = ["| Contador | Proceso | Valor final |", "|---|---|---:|"]
    for (nombre, proceso), v in sorted(ultimo.items()):
        lineas.append(f"| {nombre} | {proceso} | {v} |")
    return "\n".join(lineas)


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    print(resumen_etapas(consulta(sys.argv[1], "c1-etapas.sql")))
    print()
    print(resumen_contadores(consulta(sys.argv[1], "c1-contadores.sql")))
