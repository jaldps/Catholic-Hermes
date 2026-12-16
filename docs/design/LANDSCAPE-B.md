# Catholic1 · Landscape phone, Propuesta B

Owner decision, December 15, 2026: the phone in landscape uses Propuesta B.
Scope is **only** `AppWindowClass.LandscapePhone` (height < 480 dp, width ≥ 600 dp).
Portrait phones, compact phones and tablets must render pixel-identical to before.
This supersedes the phone parts of `LANDSCAPE.md` where they conflict; it changes layout only, never the theme tokens.

## L0 · Shared chrome

1. **Spine rail.**
   - A full-height leading column, 80 dp plus the leading safe inset.
   - It is opaque brand navy (`palette.brand` by day; `#10345C` also by night) with the banner background art at about 35 % opacity, clipped.
   - Its trailing edge is a gold wave stroke (accent gold, 1.5 dp), echoing the banner's wave. The wave is clipped, never patched.
   - The Catholic1 symbol sits at the top, 28 dp, under the status inset.
   - **Root tabs:** the 5 destinations as icon and label (ivory at 72 %). The selected item is a pill: ivory fill with navy content by day, gold fill with navy content by night. Test tags `navigation_rail` and each item's tag are kept.
   - **Readers and details** (dock hidden, or `AppPageKind.Reader`/`Immersive`): the rail stays, holding only the back control (ivory circle with a navy arrow) at the top and the symbol at the bottom. The scaffold's floating back button is then not drawn. The test tag `nav_back` is kept.
2. **No top banner.**
   - `AppHeroHeader`, `AppDetailHeader` and `AppLargeTitleHeader` draw no banner art in landscape phone. The title row starts directly under the status inset: `title1` for roots, `title2` for details.
   - Header actions (search, notifications) sit at the trailing end of the title row.
3. **Status bar.** Glyphs sit over the canvas: dark glyphs by day, light by night. Nothing scrolls under the status strip; it is canvas-coloured.
4. **Width.** The page uses the full width beside the rail. The 680 dp cap is removed. Two-column screens split at about 46/54, with a 20 dp gutter and a visual gap of 24 dp between the columns (one shared value on every screen).
5. **Night prayer surface.** The card that holds the prayer text is navy `#1B2A40`, lighter than the canvas `#0E1A2B`. Behind it sits the devotion image, blurred (30 dp) at 30 % opacity. It is never ivory.

## L1 · Screens (two columns, each scrolls on its own)

- **Inicio.**
  - Left: date, «¡Bienvenido!», the liturgical line and the Precepto chip, then the «Ahora» card with its ring, timeline and a gold Comenzar button.
  - Right: «Hoy en la Iglesia», with the Gospel card showing its real first line and reference, the Santo del día, then Mis prácticas and Parroquias.
  - The columns must end at a similar height: there is no empty right column.
- **Rosario / Coronilla.**
  - Left (232 dp): image, mystery title, decades bar, count, and below it the mystery meditation (with its reference).
  - Centre: the prayer card (the night surface above).
  - Right: a vertical bead strip, 40 dp.
  - The transport sits under the card, with a 56 dp gold Siguiente.
- **Biblia (reader).** A reading column of about 62 ch, a 286 dp references panel on the right, and the reading bar at the bottom.
- **Misa.** Left: the celebration and its list of readings with references. Right: the selected reading.
- **Novena.** Kept minimal until R2 is merged: the art and progress on the left, the text on the right.
- **Mi camino.** Left: Hábitos with the week and the checklist. Right: the sections list.
- **María y Jesús.** Left: the segment, search and region list. Right: a 4-column image grid.
- **Explorar.** Left: search and the Aprender tiles in 3 columns. Right: Iglesia y mundo.

Content, references, progress, accessibility labels and test tags are preserved.
