# Respuesta al encargo LOT33 (fuentes para 015, 100 y 114)

**Fecha:** 11-12-2026. Lo entrega el coordinador; lo dirige Chaty. Candidatos documentales: no están en el catálogo activo. Sin merge, sin versión y sin contactar a titulares.

Regla de Jose: una fuente católica sin aviso expreso de derechos es utilizable, citándola.

## 100 San Juan Diego · candidato listo

- **Fuente:** folleto del Saint Michael Center, PDF de 2024, p. 1. El PDF no trae ningún aviso de derechos; el «© 2025» está en la web, no en el PDF.
- **Antecedente:** tarjeta devocional anónima, posterior a la canonización de 2002 (Catholic Company; arte de Fratelli Bonella). No es el Nican Mopohua.
- **Qué se restituye:** «Intercede for me, I pray, that I might have your childlike trust in the Mother of God…», en los 9 días, después de la tilma y antes de la petición.
- **Idiomas:** el texto fuente es inglés; ES y PT son traducción propia.

## 114 San Martín de Tours · candidato listo

- **Fuente:** folleto del Saint Michael Center, PDF de 2024, sin aviso de derechos.
- **Corrección a la matriz:** la súplica «You, noble Saint Martin…» ya está en el cuerpo actual. **No existe un ciclo adicional:** el folleto trae un solo «Say 1».
- **Qué se restituye, en los 9 días y en los 3 idiomas:**
  - Padre nuestro, Avemaría y Gloria;
  - el rótulo «Concluding Prayer»;
  - «(business)»;
  - la frase final «Saint Martin please intercede for me; free and protect all my loved ones and I from all that is evil.».
- **Antecedente:** oración española anónima («Oración a San Martín de Tours»), publicada por EWTN y ACI Prensa con la rúbrica «Rezar el Credo, Padrenuestro…».
- **Pendiente:** decidir si se añade el Credo. No se incorporó porque no figura en el folleto.
- **Búsqueda sin resultado:** ninguna edición histórica completa independiente. La neuvaine francesa de la Communauté Saint-Martin pertenece a otra familia de texto.

## 015 PT Nossa Senhora do Carmo · variante histórica distinta, no restitución

- **Misma familia (Peregrinus/MBC):** no hay edición histórica ni institucional reutilizable. Regina Fidei y Scito Vias Domini publican el mismo texto, con reserva expresa y sin citar fuente. Pistas sin texto digital:
  - BNP, *Novena de N. S. do Monte do Carmo* (1758, reimpresa en 1914);
  - BNP, ediciones de Caravata (1790) e Impressão Régia (1803).
- **Variante hallada:** D. Joana Tereza de Noronha e Nápoles, *Novena da Amabilíssima Senhora do Monte Carmelo* (Lisboa, Of. de Pedro Ferreira, 1747), pp. 5–15. Es dominio público.
  - Ejemplar: BNP https://purl.pt/39662, «Cópia pública», sin aviso.
  - Contenido: nueve días con una oración propia cada uno. Otra familia: sin meditaciones «Consideremos…» y sin letanía. **No se mezcla con la actual.**
- **Candidato documental:** `015-PT-candidate.json`. PT con ortografía modernizada; ES/EN son traducción propia.
- **Lectura incierta:**
  - el ejemplar digital está montado en tiras;
  - la rúbrica «O mais como no primeiro dia» solo se lee en el D2; en D3–9 se aplica por analogía;
  - dudas en «mãço» (leído «manso») y en «lhe assistis».

  Conviene una segunda lectura humana de las imágenes.
- **Familia ES:** tiene testigos históricos de vista completa en Google Books (1778–1849). Los ids están en el informe, §3.
- **Decisión de Chaty:** adoptar la variante de 1747 para PT, declarándola como forma distinta, o mantener 015 PT con su omisión documentada.

## Control

```
c4134ace7e24737f1a156c63941f426ed8328f61edf87cde5c99cf2127f0970b  100-candidate.json
331bc425213e1696bc00895369d5d198f1c4d018b8f272069b5baae767d585b7  114-candidate.json
172b0d7b543b665171479e9c39eefc07cca0103a9706aa7e802c7596633f5f2d  015-PT-candidate.json
```

En ambos candidatos, `meditation` es igual a `prayer`, como en los cuerpos actuales. Detalle en [INFORME-100-114.txt](INFORME-100-114.txt).
