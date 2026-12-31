// Backdrops: the catalog (catalog.json, built by tools/build_oratory_catalog.py), the visual
// picker (a category list, a Favourites switch, search, and «Personalizar» for a photo of the
// person's own), and the framing that keeps faces clear of the candle.
const CAT_LABEL={
 all:['Todos','All','Todos'],favs:['Favoritos','Favourites','Favoritos'],
 black:['Negro OLED','OLED black','Preto OLED'],trinity:['Santísima Trinidad','Holy Trinity','Santíssima Trindade'],
 jesus:['Jesús y advocaciones','Jesus','Jesus e invocações'],mary:['María y advocaciones','Mary','Maria e invocações'],
 joseph:['San José','St Joseph','São José'],novena:['Santos de novena','Novena saints','Santos de novena'],
 saints:['Santoral','Saints','Santoral'],calm:['Contemplativos','Contemplative','Contemplativos'],
 custom:['De tu galería','From your gallery','Da sua galeria']
};
const catLabel=c=>tr(...CAT_LABEL[c]);
let catalog={legacy:M.LEGACY,novenas:{},items:[{id:'black',cat:'black',name:{es:'Negro absoluto (OLED)',en:'Pure black (OLED)',pt:'Preto absoluto (OLED)'}}]};
let byId=new Map(catalog.items.map(i=>[i.id,i])),galleryCat='all',favOnly=false,catalogReady=false;
// «Mi imagen»: a photo the person picked, saved by OratoryActivity in its private files and served at
// https://oratory.invalid/custom/ (same origin, so the CSP's img-src 'self' covers it). prefs.custom
// is the time it was saved, used as the version in its address; 0 means there is none.
const MY_IMAGE={es:'Mi imagen',en:'My image',pt:'Minha imagem'};
const onAndroid=location.hostname==='oratory.invalid';
function customItem(){
 return prefs.custom?{id:'custom',cat:'custom',img:new URL('/custom/custom.jpg?v='+prefs.custom,location.href).href,focus:[.5,.35],name:MY_IMAGE}:null;
}
function allItems(){const c=customItem();return c?[c,...catalog.items]:catalog.items}
function index(){
 byId=new Map(allItems().map(i=>[i.id,i]));
 if(catalogReady)window.backdropIds=new Set(byId.keys());
}
index();
const art=$('art'),images=new Map(),cards=new Map();
const nameOf=it=>M.label(it.name,lang);
function novenaOf(it){
 const n=(it.novenas||[])[0];
 return n?M.label(catalog.novenas[n],lang).split(' - ')[0]:'';
}
function imageFor(src){
 if(!images.has(src)){
  const im=new Image();im.decoding='async';im.onload=()=>window.paintBackdrop();
  // A photo of the person's own that can no longer be read is forgotten, as if they had removed it.
  im.onerror=()=>{const c=customItem();if(c&&c.img===src)window.onCustomBackdrop(0)};
  im.src=src;images.set(src,im);
 }
 return images.get(src);
}
function paintArt(){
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
window.paintBackdrop=()=>{paintArt();paintCast()};
// What the candle lights of the picture behind it: the same picture, warm and only near the flame. It is painted once
// and the living flame then says how strongly it shows (oratory.js, frame).
function paintCast(){
 const c=$('cast'),it=byId.get(prefs.bg)||byId.get('black'),im=it.img&&imageFor(it.img);
 const k=.5,w=c.width=Math.round(innerWidth*k),h=c.height=Math.round(innerHeight*k),g=c.getContext('2d');
 if(!im||!im.naturalWidth||!art.clientWidth)return;
 const lamp=$('lamp').getBoundingClientRect(),box=art.getBoundingClientRect(),s=box.width/art.clientWidth;
 const x=(lamp.left+lamp.width/2)*k,y=(lamp.top+lamp.height*.44)*k,reach=Math.max(lamp.width,$('lamp').offsetWidth)*1.25*k;
 const [px,py]=art.style.backgroundPosition.split(' ').map(parseFloat),[pw,ph]=art.style.backgroundSize.split(' ').map(parseFloat);
 if(!(pw&&ph))return;
 const tall=innerHeight>=innerWidth;
 g.save();g.beginPath();g.rect(box.left*k,box.top*k,box.width*k,box.height*k);g.clip();
 // Seen by candlelight the colours wake: brighter than the picture in the dark, and warm.
 g.filter='brightness('+Math.max(1.55,1.45*prefs.bright/100)+') saturate(1.08)'+(prefs.blur?' blur('+prefs.blur*k+'px)':'');
 g.drawImage(im,(box.left+px*s)*k,(box.top+py*s)*k,pw*s*k,ph*s*k);g.restore();
 const cover=(mode,fill)=>{g.globalCompositeOperation=mode;g.fillStyle=fill;g.fillRect(0,0,w,h)};
 cover('multiply','#ffd092');
 // Light falls off with the square of the distance; the candle hides from it what lies below, so more of it climbs.
 const strength=.97*(1-prefs.dark/260),near=g.createRadialGradient(x,y,0,x,y-reach*.14,reach),far=1/(1+2.7**2);
 for(let i=0;i<=16;i++){const d=i/16;near.addColorStop(d,'rgba(0,0,0,'+(strength*(1/(1+(d*2.7)**2)-far)/(1-far)).toFixed(4)+')')}
 cover('destination-in',near);
 if(!tall){
  // Sideways the picture fades out at its edges; so does its light.
  const edge=g.createLinearGradient(box.left*k,0,box.right*k,0);
  [[0,0],[.28,1],[.62,1],[1,0]].forEach(([d,a])=>edge.addColorStop(d,'rgba(0,0,0,'+a+')'));cover('destination-in',edge);
 }
 g.globalCompositeOperation='source-over';
}
window.paintCast=paintCast;
window.addEventListener('resize',()=>window.paintBackdrop());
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
 $('favCurrent').hidden=it.id==='custom';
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
 const b=card&&card.querySelector('.fav');
 if(b)setFav(b,prefs.favs.includes(id),nameOf(byId.get(id)));
 showCurrent();
 if(favOnly)filterGallery();
}
function choose(id){
 prefs.bg=id;prefs.sx=0;prefs.sy=0;commit();showPrefs();showCurrent();refresh();
 $('notice').textContent=tr('Fondo: ','Backdrop: ','Fundo: ')+nameOf(byId.get(id));
 $('gallery').close();
}
// One row: the category list («Todos» first, then every category that has backdrops),
// the Favourites switch and «Personalizar». Favourites set aside the category until one is chosen.
function showFilters(){
 $('favs').setAttribute('aria-pressed',String(favOnly));
 $('cat').classList.toggle('dim',favOnly);
}
function buildGallery(){
 const sel=$('cat'),grid=$('grid');
 sel.textContent='';grid.textContent='';cards.clear();
 for(const cat of M.CATS){
  if(cat==='favs'||cat!=='all'&&!catalog.items.some(i=>i.cat===cat))continue;
  sel.add(new Option(catLabel(cat),cat));
 }
 if(![...sel.options].some(o=>o.value===galleryCat))galleryCat='all';
 sel.value=galleryCat;showFilters();
 for(const it of allItems()){
  const li=document.createElement('li');li.className='card';
  const pick=document.createElement('button');pick.className='pick';
  if(it.img){const im=document.createElement('img');im.loading='lazy';im.decoding='async';im.alt='';im.src=it.img;pick.append(im)}
  else{const s=document.createElement('div');s.className='swatch';pick.append(s)}
  const label=document.createElement('span');label.textContent=nameOf(it);
  const meta=document.createElement('small');meta.textContent=novenaOf(it)||catLabel(it.cat);
  label.append(meta);pick.append(label);
  pick.onclick=()=>choose(it.id);
  li.append(pick,it.id==='custom'?dropButton():favButton(it));grid.append(li);cards.set(it.id,li);
 }
 filterGallery();showCurrent();
}
function favButton(it){
 const fav=document.createElement('button');fav.className='fav';
 setFav(fav,prefs.favs.includes(it.id),nameOf(it));
 fav.onclick=()=>toggleFav(it.id);
 return fav;
}
// «Quitar mi imagen» takes two taps, like deleting an ambience: the first arms, the second removes.
function dropButton(){
 const drop=document.createElement('button');drop.className='drop';
 const idle=()=>{delete drop.dataset.armed;drop.textContent='×';drop.setAttribute('aria-label',tr('Quitar mi imagen','Remove my image','Remover minha imagem'))};
 idle();
 drop.onclick=()=>{
  if(!drop.dataset.armed){
   drop.dataset.armed='1';drop.textContent=tr('Quitar','Remove','Remover');
   drop.setAttribute('aria-label',tr('Toca otra vez para quitar tu imagen','Tap again to remove your image','Toque de novo para remover sua imagem'));
   setTimeout(()=>{if(drop.isConnected)idle()},4000);return;
  }
  window.onCustomBackdrop(0);
  if(onAndroid)location.href='oratory://remove-image';
 };
 return drop;
}
// Android calls this after saving a picked photo (with the time it was saved) or removing it (0).
window.onCustomBackdrop=v=>{
 v=Math.round(Number(v))||0;
 if(v>0){
  prefs.custom=v;index();buildGallery();choose('custom');
  return;
 }
 if(!prefs.custom&&prefs.bg!=='custom')return;
 prefs.custom=0;
 if(prefs.bg==='custom')prefs.bg='black';
 index();commit();buildGallery();refresh();
 if(window.renderAmbiences)renderAmbiences();
 $('notice').textContent=tr('Imagen quitada','Image removed','Imagem removida');
};
window.onCustomBackdropError=()=>{
 $('notice').textContent=tr('No se pudo usar esa imagen.','That image could not be used.','Não foi possível usar essa imagem.');
};
function filterGallery(){
 const list=M.filter(allItems(),{cat:favOnly?'favs':galleryCat,q:$('find').value,favs:prefs.favs,novenas:catalog.novenas});
 const shown=new Set(list.map(i=>i.id)),grid=$('grid');
 for(const it of list)grid.append(cards.get(it.id));
 for(const [id,card] of cards)card.hidden=!shown.has(id);
 $('count').textContent=list.length?tr(list.length+' fondos',list.length+' backdrops',list.length+' fundos'):
  favOnly&&!$('find').value.trim()?tr('Aún no tienes fondos favoritos. Toca ☆ en un fondo para guardarlo aquí.','No favourite backdrops yet. Tap ☆ on a backdrop to keep it here.','Você ainda não tem fundos favoritos. Toque em ☆ num fundo para guardá-lo aqui.'):
  tr('Ningún fondo coincide con la búsqueda.','No backdrop matches your search.','Nenhum fundo corresponde à busca.');
}
$('find').setAttribute('placeholder',tr('Buscar: Santa Rita, Guadalupe, Trinidad…','Search: St Rita, Guadalupe, Trinity…','Buscar: Santa Rita, Guadalupe, Trindade…'));
$('find').setAttribute('aria-label',tr('Buscar fondo','Search backdrops','Buscar fundo'));
$('find').addEventListener('input',filterGallery);
$('cat').setAttribute('aria-label',tr('Categoría','Category','Categoria'));
$('cat').addEventListener('change',()=>{galleryCat=$('cat').value;favOnly=false;showFilters();filterGallery();$('grid').scrollTop=0});
$('favs').onclick=()=>{favOnly=!favOnly;showFilters();filterGallery();$('grid').scrollTop=0};
// The photo picker is Android's own (no storage permission); in a plain browser there is none.
$('custom').onclick=()=>{
 if(onAndroid)location.href='oratory://pick-image';
 else $('notice').textContent=tr('Elegir una imagen propia solo funciona en la app.','Choosing your own image only works in the app.','Escolher uma imagem própria só funciona no app.');
};
$('custom').setAttribute('aria-label',tr('Personalizar: elegir una imagen de tu galería','Customize: choose an image from your gallery','Personalizar: escolher uma imagem da sua galeria'));
$('current').onclick=()=>{$('gallery').showModal();filterGallery()};
$('galleryClose').onclick=()=>$('gallery').close();
$('favCurrent').onclick=()=>toggleFav(prefs.bg);
$('reframe').onclick=()=>{prefs.sx=0;prefs.sy=0;prefs.protect=true;commit();showPrefs();refresh()};
fetch('catalog.json').then(r=>{if(!r.ok)throw new Error(String(r.status));return r.json()}).then(data=>{
 catalog=data;catalogReady=true;index();
 commit();showPrefs();buildGallery();refresh();
 if(window.renderAmbiences)renderAmbiences();
}).catch(()=>{buildGallery();refresh()});
buildGallery();
