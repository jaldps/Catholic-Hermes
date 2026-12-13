const icons = {
  home:'M3 10l9-7 9 7v10h-6v-6H9v6H3z',
  pray:'M9 19l3 2 3-2m-9-1V9l3-6 2 1-1 9m8 5V9l-3-6-2 1 1 9M12 4v11',
  read:'M12 5C8 3 6 3 3 4v14c3-1 6-1 9 1 3-2 6-2 9-1V4c-3-1-5-1-9 1zm0 0v14',
  path:'M6 5a2 2 0 1 0 0 .1V14a5 5 0 0 0 10 0V9m0 0a2 2 0 1 0 0 .1',
  grid:'M4 4h6v6H4zm10 0h6v6h-6zM4 14h6v6H4zm10 0h6v6h-6z',
  back:'M14 5l-7 7 7 7',
  arrow:'M5 12h14m-6-6 6 6-6 6',
  play:'M8 5l12 7-12 7z',
  pause:'M9 5v14m6-14v14',
  clock:'M12 7v5l3 2m6-2a9 9 0 1 1-18 0 9 9 0 0 1 18 0',
  pin:'M19 10c0 5-7 10-7 10S5 15 5 10a7 7 0 0 1 14 0zm-7 2a2 2 0 1 0 0-4 2 2 0 0 0 0 4z',
  check:'M5 12l4 4L19 6',
  ellipsis:'M5 12h1m5 0h1m5 0h1',
  prev:'M5 6v12m13-11L8 12l10 5z',
  next:'M19 6v12M6 7l10 5-10 5z',
  cross:'M12 3v18M6 9h12',
};
const icon = (name) => `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.7" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="${icons[name]}"/></svg>`;
const scenes = [
  {key:'inicio', label:'Inicio', subtitle:'La acción del momento y la liturgia se ven juntas.', priority:'La jornada de un vistazo', points:['El saludo reúne fecha, tiempo litúrgico y precepto si corresponde.','En horizontal, «Oración del momento» queda a la izquierda y «Hoy en la Iglesia» a la derecha.','Mis prácticas y el inicio guiado siguen disponibles según el estado de la persona.']},
  {key:'novena', label:'Novena', subtitle:'El texto recibe toda la altura disponible.', priority:'Volver a la jornada cuesta un toque', points:['El índice de días acompaña al encabezado. En horizontal va en el panel izquierdo.','La oración empieza arriba a la derecha. La barra inferior deja siempre a mano Escuchar, Aa y la confirmación manual.','Los avisos editoriales previos conservan su posición antes de la oración.']},
  {key:'rosario', label:'Rosario', subtitle:'La imagen orienta y la oración cabe en la primera vista.', priority:'Rezar sin perder el paso', points:['El arte y el misterio comparten una fila en vertical y una columna de contexto en horizontal.','La curva suave de las cuentas muestra el avance. El rombo rubí identifica la cuenta grande.','Siguiente queda al alcance del pulgar y la barra concentra anterior, audio y siguiente.']},
  {key:'coronilla', label:'Coronilla', subtitle:'La misma lógica de lectura con su propia devoción.', priority:'Lectura y repetición en una sola vista', points:['La imagen de Jesús y la decena acompañan la oración, con los roles V. y R. bien diferenciados.','Un contador muestra la repetición sin convertirla en otra fila de navegación.','Se conservan las sesiones, reglas de avance y vibraciones propias de cada devoción.']},
];
const navLabels = [['home','Inicio'],['pray','Orar'],['read','Leer'],['path','Mi camino'],['grid','Explorar']];
const nav = (active, cls='dock') => `<nav class="${cls}" aria-label="Destinos">${navLabels.map(([key,label])=>`<span class="${key===active?'selected':''}">${icon(key)}<small>${label}</small></span>`).join('')}</nav>`;
const status = () => `<div class="status"><span>10:10</span><span class="right-status">◒ &nbsp; 5G &nbsp; ▰</span></div>`;
const brand = (kind, landscape) => `<div class="brand ${kind==='inicio'?'home-brand':''}">${status()}<div class="brand-inner">${kind!=='inicio'?'<span class="back" aria-label="Volver">'+icon('back')+'</span>':''}<img class="wordmark" src="assets/logo.webp" alt="Catholic1"><img class="madonna" src="assets/mary.webp" alt=""></div></div>`;
const primary = (text, glyph='arrow')=>`<button class="primary">${text}${icon(glyph)}</button>`;
const row = (image,label,detail)=>`<div class="row"><span class="row-art">${image}</span><div><strong>${label}</strong><small>${detail}</small></div>${icon('arrow')}</div>`;
const home = () => `<div class="home-layout">
  <section class="welcome"><div class="eyebrow">Domingo, 13 de diciembre</div><h2>Bienvenido</h2><span class="liturgical">III domingo de Adviento</span><div class="notice">${icon('cross')} <span>Misa de precepto hoy</span></div></section>
  <section class="moment"><h3>Oración del momento</h3><div class="feature"><small>AHORA</small><h4>Ritual de la mañana</h4><p>Da gracias y ofrece tu día.</p>${primary('Comenzar')}</div><div class="next-up">${icon('clock')}<span>Después · Ángelus</span><strong>12:00</strong></div></section>
  <section class="church"><h3>Hoy en la Iglesia</h3><div class="rows">${row('<img src="assets/mass.webp" alt="">','Liturgia del día','Domingo de Adviento')}${row(icon('pin'),'Parroquias cerca de ti','Encuentra dónde ir a Misa')}</div><button class="quiet">Más para hoy ${icon('arrow')}</button></section>
  <section class="practice">${icon('path')}<div><strong>Mis prácticas</strong><small>Hábitos y tentaciones</small></div>${icon('arrow')}</section>
</div>`;
const crossPrayer = 'En el nombre del Padre, y del Hijo, y del Espíritu Santo. Amén.';
const novena = () => `<div class="novena-layout">
  <aside class="novena-context"><div class="subject"><img class="art" src="assets/knots.webp" alt="María Desatanudos"><div><small class="eyebrow">Novena</small><h2>María Desatanudos</h2><p class="day-label">Día 1 de 9 <span aria-hidden="true">⌄</span></p></div></div>
  <div class="days-wrap"><div class="days" aria-label="Jornadas">${Array.from({length:9},(_,i)=>`<span class="${i===0?'current':''}">${i+1}</span>`).join('')}</div><span class="day-overflow" aria-hidden="true">›</span></div></aside>
  <section class="reading novena-reading"><header class="reading-header"><div><div class="eyebrow">Oración del día</div><h3>Acto de contrición</h3></div></header>
  <p>${crossPrayer}</p><p>Dios mío, me arrepiento de todo corazón de haberte ofendido. Detesto todos mis pecados porque temo la pérdida del Cielo y las penas del Infierno.</p><p>Pero sobre todo, porque te ofendí a Ti, Dios mío, que eres todo bondad y mereces todo mi amor. Propongo firmemente, con la ayuda de tu gracia, confesar mis pecados, hacer penitencia y enmendar mi vida. Amén.</p></section>
</div><div class="tools novena-tools"><button>${icon('play')} Escuchar</button><button aria-label="Ajustar texto">Aa</button>${primary('Marcar como rezado','check')}</div>`;
const guided = {
  rosario:{kind:'Santo Rosario',art:'baptism',series:'Misterios luminosos',title:'El Bautismo de Jesús en el Jordán',brief:'Fruto · Fidelidad a las promesas bautismales',step:12,total:85,segment:'Misterio 1 de 5',count:'3 de 10',prayer:'Ave María',v:'Dios te salve, María, llena eres de gracia. El Señor es contigo. Bendita tú eres entre todas las mujeres, y bendito es el fruto de tu vientre, Jesús.',r:'Santa María, Madre de Dios, ruega por nosotros, pecadores, ahora y en la hora de nuestra muerte. Amén.'},
  coronilla:{kind:'Divina Misericordia',art:'mercy',series:'Coronilla',title:'Divina Misericordia',brief:'Segunda decena',step:27,total:null,segment:'Decena 2 de 5',count:'4 de 10',prayer:'Por su dolorosa Pasión',v:'Por su dolorosa Pasión,',r:'ten misericordia de nosotros y del mundo entero.'}
};
const reel = () => `<div class="reel" aria-hidden="true">${Array.from({length:13},(_,i)=>`<span class="${i===3?'ruby':i===6?'active':i<6?'done':''}" style="--dip:${Math.round(10-((i-6)*(i-6))/4)}px"></span>`).join('')}</div>`;
const guide = (key) => {
  const s = guided[key];
  return `<div class="guide-layout"><aside class="guide-context">
    <div class="subject"><img class="art" src="assets/${s.art}.webp" alt=""><div><div class="eyebrow">${s.series}</div><h2>${s.title}</h2><p>${s.brief}</p></div></div>
    <div class="guide-progress">${reel()}<div class="step"><span>Paso ${s.step}${s.total?' de '+s.total:''}</span><span>${s.segment}</span></div></div>
    <div class="guide-linked">${key === 'rosario' ? icon('read')+'<span>Mateo 3, 16–17</span>' : icon('read')+'<span>Guía de la Coronilla</span>'}${icon('arrow')}</div>
  </aside><div class="guide-main"><section class="reading guided-reading"><header class="reading-header"><h3>${s.prayer}</h3><span class="count">${s.count}</span></header>
  <p><b>V.</b><span>${s.v}</span></p><p><b>R.</b><span>${s.r}</span></p></section>
  <div class="tools transport"><button aria-label="Más opciones">${icon('ellipsis')}</button><button aria-label="Anterior">${icon('prev')}</button><button>${icon('play')} <span>Escuchar</span></button>${primary('Siguiente','next')}</div></div></div>`;
};
const device = (key, landscape) => {
  const screen = key==='inicio'?home():key==='novena'?novena():guide(key);
  return `<div class="device ${landscape?'horizontal':'vertical'} ${key}"><div class="screen">${brand(key,landscape)}${landscape&&key==='inicio'?nav('home','rail'):''}
  <div class="body">${screen}</div>${!landscape?nav(key==='inicio'?'home':'pray'):''}<span class="gesture"></span></div></div>`;
};
const params = new URLSearchParams(location.search);
if (params.get("tam") === "compacto") document.body.classList.add("compact-preview");
const scene = scenes.find(x=>x.key===params.get('vista')) ?? scenes[0];
const navTarget = document.getElementById('scenes');
navTarget.innerHTML=scenes.map(x=>`<a href="?vista=${x.key}" ${x.key===scene.key?'aria-current="page"':''}>${x.label}</a>`).join('');
document.getElementById('board').innerHTML=`
  <section class="board"><div class="portrait-side"><div class="format"><b>Vertical</b><span>390 × 760 dp</span></div>${device(scene.key,false)}</div>
  <div class="landscape-side"><div class="format"><b>Horizontal</b><span>${params.get("tam") === "compacto" ? "800 × 360 dp" : "891 × 411 dp"}</span></div>${device(scene.key,true)}
  <section class="rationale"><div><h2>${scene.priority}</h2><p>${scene.subtitle}</p></div><ul>${scene.points.map(x=>`<li>${x}</li>`).join('')}</ul></section></div></section>`;
