const reader = document.getElementById('reader');
const page = document.querySelector('article');
const verses = document.getElementById('verses');
const study = document.getElementById('study');
const icon = id => '<svg class="icon" aria-hidden="true"><use href="#' + id + '"/></svg>';
let selected = null;
let position = 0;

function jumpTo(el) {
  page.scrollTop += el.getBoundingClientRect().top - page.getBoundingClientRect().top - 10;
}

function closeNote() {
  if (!selected) return;
  selected.nextElementSibling.remove();
  selected.setAttribute('aria-expanded', 'false');
  selected.focus({preventScroll: true});
  selected = null;
  study.setAttribute('aria-expanded', 'false');
  page.scrollTop = position;
}

function showNote(verse) {
  hint.hidden = true;
  const same = selected === verse;
  if (selected) closeNote();
  if (same) return;
  position = page.scrollTop;
  selected = verse;
  const n = verse.dataset.n;
  const refs = passage[n].refs;
  const summary = refs.slice(0, 2).map(([name, text]) =>
    '<div class="ref"><span class="citation">' + name + '</span><span class="ref-text">' + text + '</span></div>'
  ).join('');
  const note = document.createElement('section');
  note.className = 'concordances';
  note.setAttribute('aria-label', 'Concordancias de Mateo 5,' + n);
  note.innerHTML = '<div class="panel-title">' + icon('link') +
    '<strong>Concordancias · Mt 5,' + n + '</strong>' +
    (refs.length > 2 ? '<button class="more" aria-expanded="false" aria-controls="rest"></button>' : '') +
    '<button class="dismiss" aria-label="Cerrar concordancias">' + icon('close') + '</button></div>' +
    (summary || '<p>Sin referencias en el índice de esta edición.</p>') +
    '<div class="extra" id="rest" hidden></div>';
  verse.after(note);
  const more = note.querySelector('.more');
  if (more) {
    const extra = note.querySelector('.extra');
    const label = 'Ver las ' + refs.length;
    more.innerHTML = label + icon('chevron');
    more.onclick = () => {
      extra.hidden = !extra.hidden;
      more.setAttribute('aria-expanded', String(!extra.hidden));
      more.innerHTML = (extra.hidden ? label : 'Ver menos') + icon('chevron');
      extra.innerHTML = refs.slice(2).map(([name]) => '<span>' + name + '</span>').join('');
      if (!extra.hidden) extra.scrollIntoView({block: 'nearest'});
    };
  }
  const close = note.querySelector('.dismiss');
  close.onclick = closeNote;
  verse.setAttribute('aria-expanded', 'true');
  study.setAttribute('aria-expanded', 'true');
  jumpTo(verse);
  close.focus({preventScroll: true});
}

for (const [n, entry] of Object.entries(passage)) {
  const verse = document.createElement('button');
  verse.className = 'verse';
  verse.dataset.n = n;
  verse.setAttribute('aria-expanded','false');
  verse.innerHTML = '<span class="number">' + n + '</span><span>' + entry.text + '</span>';
  verse.onclick = () => showNote(verse);
  verses.append(verse);
}
const hint = document.createElement('div');
hint.setAttribute('role','status');
hint.className = 'prompt';
hint.hidden = true;
hint.textContent = 'Toca el versículo que quieras consultar.';
page.before(hint);
study.onclick = () => {
  if (selected) return closeNote();
  hint.hidden = !hint.hidden;
  study.setAttribute('aria-expanded',String(!hint.hidden));
};
document.getElementById('return').onclick = () => {
  if (!hint.hidden) study.click();
  else if (selected) closeNote();
  else page.scrollTop = 0;
};
document.addEventListener('keydown', e => { if (e.key === 'Escape') { if (!hint.hidden) study.click(); else closeNote(); } });
document.getElementById('size').onclick = () => {
  const enlarged = reader.style.getPropertyValue('--extra') === '1.3';
  reader.style.setProperty('--extra', enlarged ? '1' : '1.3');
  if (selected) jumpTo(selected);
};
document.getElementById('theme').onclick = e => {
  const dark = reader.classList.toggle('night');
  e.currentTarget.textContent = dark ? 'Ver de día' : 'Ver de noche';
};
document.fonts.ready.then(() => {
  jumpTo(verses.querySelector('[data-n="4"]'));
  if (location.hash === '#concordancias') showNote(verses.querySelector('[data-n="8"]'));
});
