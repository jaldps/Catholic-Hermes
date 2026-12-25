# Datos del Atlas bíblico

`app/src/main/assets/bible/atlas.json` sale de estos guiones. Todos leen y escriben en una carpeta de trabajo, `ATLAS_WORK`:

- `bd/`: repositorio de datos de Christian Pure, versión 1.5.0 (`bible-places` y `pauls-journeys`), CC BY 4.0. Incluye datos de OpenBible.info (CC BY 4.0) e Itiner-e (CC BY 4.0).
- `mk/`: `ne_10m_land.json`, `ne_10m_lakes.json` y `ne_10m_rivers_lake_centerlines.json` de Natural Earth (dominio público).

```sh
export ATLAS_WORK=/ruta/de/trabajo; mkdir -p $ATLAS_WORK/atl
python3 -I tools/atlas/basemap.py $ATLAS_WORK/mk $ATLAS_WORK/atl/base.json
python3 -I tools/atlas/places/nm2.py         # nombres en las Biblias de la app
python3 -I tools/atlas/places/build1.py      # lugares y versículos
python3 -I tools/atlas/places/build2.py      # correcciones, deuterocanónicos, viajes de Pablo
cp $ATLAS_WORK/atl/atlas.json app/src/main/assets/bible/atlas.json
```

Los nombres salen de las Biblias de la app; los que el texto no resuelve van escritos a mano en `build1.py` y `build2.py`. Los quince lugares de los libros deuterocanónicos (`x-…`) no están en la fuente: su posición la pusimos nosotros.
