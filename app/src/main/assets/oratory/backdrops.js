// Backdrops: the catalog (catalog.json, built by tools/build_oratory_catalog.py), the visual
// picker with categories, search and favourites, and the framing that keeps faces clear of the candle.
const CAT_LABEL={
 all:['Todos','All','Todos'],favs:['Favoritos','Favourites','Favoritos'],
 black:['Negro OLED','OLED black','Preto OLED'],trinity:['Santísima Trinidad','Holy Trinity','Santíssima Trindade'],
 jesus:['Jesús y advocaciones','Jesus','Jesus e invocações'],mary:['María y advocaciones','Mary','Maria e invocações'],
 joseph:['San José','St Joseph','São José'],novena:['Santos de novena','Novena saints','Santos de novena'],
 saints:['Santoral','Saints','Santoral'],calm:['Contemplativos','Contemplative','Contemplativos']
};
const catLabel=c=>tr(...CAT_LABEL[c]);
let catalog={legacy:M.LEGACY,novenas:{},items:[{id:'black',cat:'black',name:{es:'Negro absoluto (OLED)',en:'Pure black (OLED)',pt:'Preto absoluto (OLED)'}}]};
let byId=new Map(catalog.items.map(i=>[i.id,i])),galleryCat='all';
const art=$('art'),images=new Map(),cards=new Map();
const nameOf=it=>M.label(it.name,lang);
function novenaOf(it){
 const n=(it.novenas||[])[0];
 return n?M.label(catalog.novenas[n],lang).split(' - ')[0]:'';
}
function imageFor(src){
 if(!images.has(src)){
  const im=new Image();im.decoding='async';im.onload=()=>paintBackdrop();im.src=src;images.set(src,im);
 }
 return images.get(src);
}
function paintBackdrop(){
 const it=byId.get(prefs.bg)||byId.get('black');
 document.body.classList.toggle('paint',!!it.img);
 art.style.opacity=(1-prefs.dark/100)*(lit?1:.42);
 art.style.filter='blur('+prefs.blur+'px) brightness('+prefs.bright+'%)';
 if(!it.img){art.style.backgroundImage='none';return}
 const im=imageFor(it.img),focus=it.focus||[.5,.3];
 art.style.backgroundImage='url("'+it.img+'")';
 if(!im.naturalWidth||!art.clientWidth){
  art.style.backgroundSize='cover';art.style.backgroundPosition=Math.round(focus[0]*100)+'% '+Math.round(focus[1]*100)+'%';return;
 }
 const landscape=matchMedia('(orientation: landscape)').matches;
 const spot=M.target(focus,prefs.sx,prefs.sy,landscape,prefs.protect);
 const [x,y,w,h]=M.place(im.naturalWidth,im.naturalHeight,art.clientWidth,art.clientHeight,focus,spot);
 art.style.backgroundSize=w+'px '+h+'px';
 art.style.backgroundPosition=x+'px '+y+'px';
}
window.paintBackdrop=paintBackdrop;
window.addEventListener('resize',paintBackdrop);
function setFav(button,on,name){
 button.setAttribute('aria-pressed',String(on));
 button.textContent=on?'★':'☆';
 button.setAttribute('aria-label',(on?tr('Quitar de favoritos: ','Remove from favourites: ','Tirar dos favoritos: '):tr('Añadir a favoritos: ','Add to favourites: ','Adicionar aos favoritos: '))+name);
}
function showCurrent(){
 const it=byId.get(prefs.bg)||byId.get('black'),name=nameOf(it);
 const pic=$('currentArt');
 if(it.img)pic.src=it.img;else pic.removeAttribute('src');
 $('currentName').textContent=name;
 $('currentMeta').textContent=novenaOf(it)||catLabel(it.cat);
 $('current').setAttribute('aria-label',t('change')+'. '+name);
 setFav($('favCurrent'),prefs.favs.includes(it.id),name);
 const line=$('bgCredit');line.textContent='';
 if(it.credit){
  line.append(tr('Fondo · ','Backdrop · ','Fundo · '));
  const a=document.createElement('a');a.href=it.credit.url;a.textContent=it.credit.title||name;line.append(a);
  line.append(' · '+[it.credit.author,it.credit.year,it.credit.license].filter(Boolean).join(' · '));
 }
 for(const [id,card] of cards)card.querySelector('.pick').setAttribute('aria-pressed',String(id===prefs.bg));
}
function toggleFav(id){
 prefs=M.toggleFav(prefs,id);commit();
 const card=cards.get(id);
 if(card)setFav(card.querySelector('.fav'),prefs.favs.includes(id),nameOf(byId.get(id)));
 showCurrent();
 if(galleryCat==='favs')filterGallery();
}
function choose(id){
 prefs.bg=id;prefs.sx=0;prefs.sy=0;commit();showPrefs();showCurrent();refresh();
 $('notice').textContent=tr('Fondo: ','Backdrop: ','Fundo: ')+nameOf(byId.get(id));
 $('gallery').close();
}
function buildGallery(){
 const chips=$('chips'),grid=$('grid');
 chips.textContent='';grid.textContent='';cards.clear();
 chips.setAttribute('aria-label',tr('Categorías','Categories','Categorias'));
 for(const cat of M.CATS){
  if(cat!=='all'&&cat!=='favs'&&!catalog.items.some(i=>i.cat===cat))continue;
  const b=document.createElement('button');
  b.textContent=catLabel(cat);b.dataset.cat=cat;b.setAttribute('aria-pressed',String(cat===galleryCat));
  b.onclick=()=>{galleryCat=cat;for(const c of chips.children)c.setAttribute('aria-pressed',String(c===b));filterGallery();grid.scrollTop=0};
  chips.append(b);
 }
 for(const it of catalog.items){
  const li=document.createElement('li');li.className='card';
  const pick=document.createElement('button');pick.className='pick';
  if(it.img){const im=document.createElement('img');im.loading='lazy';im.decoding='async';im.alt='';im.src=it.img;pick.append(im)}
  else{const s=document.createElement('div');s.className='swatch';pick.append(s)}
  const label=document.createElement('span');label.textContent=nameOf(it);
  const meta=document.createElement('small');meta.textContent=novenaOf(it)||catLabel(it.cat);
  label.append(meta);pick.append(label);
  pick.onclick=()=>choose(it.id);
  const fav=document.createElement('button');fav.className='fav';
  setFav(fav,prefs.favs.includes(it.id),nameOf(it));
  fav.onclick=()=>toggleFav(it.id);
  li.append(pick,fav);grid.append(li);cards.set(it.id,li);
 }
 filterGallery();showCurrent();
}
function filterGallery(){
 const list=M.filter(catalog.items,{cat:galleryCat,q:$('find').value,favs:prefs.favs,novenas:catalog.novenas});
 const shown=new Set(list.map(i=>i.id)),grid=$('grid');
 for(const it of list)grid.append(cards.get(it.id));
 for(const [id,card] of cards)card.hidden=!shown.has(id);
 $('count').textContent=list.length?tr(list.length+' fondos',list.length+' backdrops',list.length+' fundos'):
  galleryCat==='favs'&&!$('find').value.trim()?tr('Aún no tienes fondos favoritos. Toca ☆ en un fondo para guardarlo aquí.','No favourite backdrops yet. Tap ☆ on a backdrop to keep it here.','Você ainda não tem fundos favoritos. Toque em ☆ num fundo para guardá-lo aqui.'):
  tr('Ningún fondo coincide con la búsqueda.','No backdrop matches your search.','Nenhum fundo corresponde à busca.');
}
$('find').setAttribute('placeholder',tr('Buscar: Santa Rita, Guadalupe, Trinidad…','Search: St Rita, Guadalupe, Trinity…','Buscar: Santa Rita, Guadalupe, Trindade…'));
$('find').setAttribute('aria-label',tr('Buscar fondo','Search backdrops','Buscar fundo'));
$('find').addEventListener('input',filterGallery);
$('current').onclick=()=>{$('gallery').showModal();filterGallery()};
$('galleryClose').onclick=()=>$('gallery').close();
$('favCurrent').onclick=()=>toggleFav(prefs.bg);
$('reframe').onclick=()=>{prefs.sx=0;prefs.sy=0;prefs.protect=true;commit();showPrefs();refresh()};
fetch('catalog.json').then(r=>{if(!r.ok)throw new Error(String(r.status));return r.json()}).then(data=>{
 catalog=data;byId=new Map(data.items.map(i=>[i.id,i]));
 window.backdropIds=new Set(byId.keys());
 commit();showPrefs();buildGallery();refresh();
 if(window.renderAmbiences)renderAmbiences();
}).catch(()=>{buildGallery();refresh()});
buildGallery();
