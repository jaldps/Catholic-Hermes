// Pure state for Mi oratorio: catalog filtering, preferences, migration and saved ambiences.
// No DOM here, so tools/check_oratory_model.js can test it in Node.
(function(root){
 'use strict';
 const KEY='oratory2',OLD='oratory1';
 // Backdrops in the order phase 1–2 stored them (0 was black). Must match catalog.json «legacy».
 const LEGACY=['black','chaplet:santisima-trinidad-coronilla','devotion:inmaculada_concepcion','devotion:sacred_heart_jesus','saint:joseph_spouse_of_mary'];
 const CATS=['all','favs','black','trinity','jesus','mary','joseph','novena','saints','calm'];
 const CANDLE_TRACKS=['none','candle','embers'];
 const MUSIC_TRACKS=['none','vidi','sicut','organ','drone','psalm'];
 const DEFAULTS={
  v:2,kind:0,bg:'devotion:inmaculada_concepcion',
  dark:39,blur:2,bright:100,sx:0,sy:0,protect:true,
  size:100,light:86,air:58,still:false,keepOn:false,
  candle:{track:'candle',volume:60},music:{track:'none',volume:45},
  favs:[],ambiences:[]
 };
 const clone=x=>JSON.parse(JSON.stringify(x));
 const num=(v,lo,hi,d)=>{v=Number(v);return Number.isFinite(v)?Math.min(hi,Math.max(lo,Math.round(v))):d};
 function fold(s){return String(s||'').normalize('NFD').replace(/[\u0300-\u036f]/g,'').toLowerCase()}
 function channel(c,d,tracks){
  c=c&&typeof c==='object'?c:{};
  return {track:tracks.includes(c.track)?c.track:d.track,volume:num(c.volume,0,100,d.volume)};
 }
 // Every value is checked, so a damaged or hand-edited store cannot break the scene.
 function clean(p,ids){
  p=p&&typeof p==='object'?p:{};
  const d=DEFAULTS,has=id=>!ids||ids.has(id);
  return {
   v:2,kind:num(p.kind,0,4,d.kind),
   bg:typeof p.bg==='string'&&has(p.bg)?p.bg:d.bg,
   dark:num(p.dark,0,100,d.dark),blur:num(p.blur,0,22,d.blur),bright:num(p.bright,40,130,d.bright),
   sx:num(p.sx,-30,30,d.sx),sy:num(p.sy,-30,30,d.sy),protect:p.protect!==false,
   size:num(p.size,65,118,d.size),light:num(p.light,30,100,d.light),air:num(p.air,0,100,d.air),
   still:p.still===true,keepOn:p.keepOn===true,
   candle:channel(p.candle,d.candle,CANDLE_TRACKS),music:channel(p.music,d.music,MUSIC_TRACKS),
   favs:Array.isArray(p.favs)?[...new Set(p.favs.filter(f=>typeof f==='string'&&has(f)))]:[],
   ambiences:Array.isArray(p.ambiences)?p.ambiences.map(a=>ambience(a,ids)).filter(Boolean).slice(0,24):[]
  };
 }
 // Phase 1–2 kept list positions; position 0 was black and 1–4 the four first backdrops.
 function migrate(old,legacy){
  old=old&&typeof old==='object'?old:{};
  const p={kind:old.kind,size:old.size,dark:old.dark,blur:old.blur,light:old.light,air:old.air,still:old.still};
  const scene=Number(old.scene);
  if(Number.isInteger(scene)&&legacy[scene])p.bg=legacy[scene];
  if('volume' in old)p.candle={track:'candle',volume:old.volume};
  return p;
 }
 function load(storage,ids,legacy){
  let raw=null;
  try{raw=JSON.parse(storage.getItem(KEY)||'null')}catch(e){raw=null}
  if(!raw){
   try{const old=JSON.parse(storage.getItem(OLD)||'null');if(old)raw=migrate(old,legacy||[])}catch(e){raw=null}
  }
  return clean(raw,ids);
 }
 function save(storage,p){try{storage.setItem(KEY,JSON.stringify(p));return true}catch(e){return false}}
 const LOOK=['kind','bg','dark','blur','bright','sx','sy','protect','size','light','air','still'];
 // An ambience keeps candle, backdrop, light and both sound channels, each with its own on/off.
 function pack(p,name,on){
  const a={name:String(name||'').trim().slice(0,40)};
  for(const k of LOOK)a[k]=p[k];
  a.candle={...p.candle,on:!!(on&&on.candle)};
  a.music={...p.music,on:!!(on&&on.music)};
  return a;
 }
 function ambience(a,ids){
  if(!a||typeof a!=='object'||!String(a.name||'').trim())return null;
  const c=clean(a,ids);
  const out={name:String(a.name).trim().slice(0,40)};
  for(const k of LOOK)out[k]=c[k];
  out.candle={...c.candle,on:!!(a.candle&&a.candle.on===true)};
  out.music={...c.music,on:!!(a.music&&a.music.on===true)};
  return out;
 }
 function apply(p,a){
  const next=clone(p);
  for(const k of LOOK)next[k]=a[k];
  next.candle={track:a.candle.track,volume:a.candle.volume};
  next.music={track:a.music.track,volume:a.music.volume};
  return {prefs:next,on:{candle:a.candle.on,music:a.music.on}};
 }
 function addAmbience(p,a){
  const next=clone(p);
  const same=next.ambiences.findIndex(x=>fold(x.name)===fold(a.name));
  if(same>=0)next.ambiences[same]=a;else next.ambiences.unshift(a);
  next.ambiences=next.ambiences.slice(0,24);
  return next;
 }
 function toggleFav(p,id){
  const next=clone(p),i=next.favs.indexOf(id);
  if(i>=0)next.favs.splice(i,1);else next.favs.unshift(id);
  return next;
 }
 function label(map,lang){return map?(map[lang]||map.es||''):''}
 function searchText(item,novenas){
  const parts=[];
  for(const l of ['es','en','pt'])parts.push(label(item.name,l));
  for(const n of item.novenas||[])for(const l of ['es','en','pt'])parts.push(label(novenas&&novenas[n],l));
  if(item.credit)parts.push(item.credit.title||'',item.credit.author||'');
  return fold(parts.join(' '));
 }
 // Category, favourites and accent-insensitive words, all at once.
 function filter(items,opts){
  opts=opts||{};
  const cat=CATS.includes(opts.cat)?opts.cat:'all',favs=new Set(opts.favs||[]);
  const words=fold(opts.q).split(/\s+/).filter(Boolean);
  const list=items.filter(it=>{
   if(cat==='favs'&&!favs.has(it.id))return false;
   if(cat!=='all'&&cat!=='favs'&&it.cat!==cat)return false;
   if(!words.length)return true;
   const text=it._text||(it._text=searchText(it,opts.novenas));
   return words.every(w=>text.includes(w));
  });
  if(cat==='favs')list.sort((a,b)=>opts.favs.indexOf(a.id)-opts.favs.indexOf(b.id));
  return list;
 }
 // Where the backdrop's subject should sit: its recorded focus, moved by the framing sliders.
 // With faces protected the subject never sinks behind the candle (portrait) or off the panel (landscape).
 function target(focus,sx,sy,landscape,protect){
  let x=.5+sx/100,y=(landscape?.42:.3)+sy/100;
  if(protect){
   x=Math.min(.85,Math.max(.15,x));
   y=landscape?Math.min(.8,Math.max(.12,y)):Math.min(.4,Math.max(.08,y));
  }
  return [x,y];
 }
 // Pixel offset that puts focus f of an iw×ih image at point t of a cw×ch box with cover sizing.
 function place(iw,ih,cw,ch,f,t){
  const s=Math.max(cw/iw,ch/ih),dw=iw*s,dh=ih*s;
  const ox=Math.min(0,Math.max(cw-dw,t[0]*cw-f[0]*dw));
  const oy=Math.min(0,Math.max(ch-dh,t[1]*ch-f[1]*dh));
  return [Math.round(ox),Math.round(oy),Math.round(dw),Math.round(dh)];
 }
 const api={KEY,OLD,LEGACY,CATS,CANDLE_TRACKS,MUSIC_TRACKS,DEFAULTS,fold,clean,migrate,load,save,pack,ambience,apply,addAmbience,toggleFav,label,filter,target,place};
 if(typeof module==='object'&&module.exports)module.exports=api;
 root.OratoryModel=api;
})(typeof window==='object'?window:globalThis);
