// Pure state for Mi oratorio: catalog filtering, preferences, migration and saved ambiences.
// No DOM here, so tools/check_oratory_model.js can test it in Node.
(function(root){
 'use strict';
 const KEY='oratory2',OLD='oratory1';
 // Backdrops in the order phase 1–2 stored them (0 was black). Must match catalog.json «legacy».
 const LEGACY=['black','chaplet:santisima-trinidad-coronilla','devotion:inmaculada_concepcion','devotion:sacred_heart_jesus','saint:joseph_spouse_of_mary'];
 const CATS=['all','favs','black','trinity','jesus','mary','joseph','novena','saints','calm'];
 const CANDLE_TRACKS=['none','candle','embers'];
 const MUSIC_TRACKS=['none','vidi','sicut','organ','drone','psalm','incense','harp','cloister','bells','lamp','thanks','gladness','morning'];
 const CANDLES=10,FLAMES=6;
 const DEFAULTS={
  v:2,kind:0,flame:0,bg:'devotion:inmaculada_concepcion',
  dark:39,blur:2,bright:100,sx:0,sy:0,protect:true,
  size:100,light:86,air:58,still:false,keepOn:false,
  motion:true,blow:false,pos:null,custom:0,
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
   v:2,kind:num(p.kind,0,CANDLES-1,d.kind),flame:num(p.flame,0,FLAMES-1,d.flame),
   // «Mi imagen» that is gone falls back to black, not to the default artwork.
   bg:typeof p.bg==='string'&&has(p.bg)?p.bg:p.bg==='custom'?'black':d.bg,
   dark:num(p.dark,0,100,d.dark),blur:num(p.blur,0,22,d.blur),bright:num(p.bright,40,130,d.bright),
   sx:num(p.sx,-30,30,d.sx),sy:num(p.sy,-30,30,d.sy),protect:p.protect!==false,
   size:num(p.size,65,118,d.size),light:num(p.light,30,100,d.light),air:num(p.air,0,100,d.air),
   still:p.still===true,keepOn:p.keepOn===true,
   motion:p.motion!==false,blow:p.blow===true,pos:position(p.pos),
   custom:Number.isSafeInteger(p.custom)&&p.custom>0?p.custom:0,
   candle:channel(p.candle,d.candle,CANDLE_TRACKS),music:channel(p.music,d.music,MUSIC_TRACKS),
   favs:Array.isArray(p.favs)?[...new Set(p.favs.filter(f=>typeof f==='string'&&has(f)))]:[],
   ambiences:Array.isArray(p.ambiences)?p.ambiences.map(a=>ambience(a,ids)).filter(Boolean).slice(0,24):[]
  };
 }
 // Where the person put the candle: [centre x, bottom y] as fractions of the screen, or null.
 function position(v){
  if(!Array.isArray(v)||v.length!==2)return null;
  const [x,y]=v.map(Number);
  return Number.isFinite(x)&&Number.isFinite(y)?[Math.min(1,Math.max(0,x)),Math.min(1.5,Math.max(0,y))]:null;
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
 // The app's copy as a read-only storage, or null when there is none or it is damaged.
 function saved(json){
  try{const p=JSON.parse(json||'null');return p&&typeof p==='object'&&!Array.isArray(p)?{getItem:k=>k===KEY?json:null}:null}catch(e){return null}
 }
 // After combining a backup on a phone whose oratory the app had never seen: this page's own settings stay and it
 // gains the ambiences and favourites it lacks. With nothing of its own, the backup's copy is used as it is.
 function join(storage,json,legacy){
  let own=null,marked=false;
  try{marked=JSON.parse(json).join===true}catch(e){}
  if(!marked)return null;
  try{own=storage.getItem(KEY)||storage.getItem(OLD)}catch(e){}
  if(!own)return null;
  let p=load(storage,null,legacy);const more=load({getItem:k=>k===KEY?json:null},null,legacy);
  for(const a of more.ambiences)if(!hasAmbience(p,a.name)&&p.ambiences.length<24)p.ambiences.push(a);
  p.favs=[...new Set([...p.favs,...more.favs])];
  return p;
 }
 function save(storage,p){try{storage.setItem(KEY,JSON.stringify(p));return true}catch(e){return false}}
 const LOOK=['kind','flame','bg','dark','blur','bright','sx','sy','protect','size','light','air','still'];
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
 // As addAmbience compares them: saving under this name would replace one.
 function hasAmbience(p,name){const f=fold(String(name||'').trim().slice(0,40));return p.ambiences.some(x=>fold(x.name)===f)}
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

 // ── The candle you can move ──────────────────────────────────────────────────────────────
 // A press becomes a drag once the finger has travelled DRAG_SLOP px; less is a tap.
 const DRAG_SLOP=10;
 function isDrag(dx,dy,slop){return Math.hypot(dx,dy)>=(slop===undefined?DRAG_SLOP:slop)}
 // Part of the #lamp box the candle and its flame really fill (fractions of its width and height).
 const VISIBLE={x0:.25,x1:.75,y0:.2,y1:.84};
 // The clay lamp is lit at its spout: all of it lies to the right of the flame.
 const visible=kind=>kind===8?{...VISIBLE,x0:.44,x1:.955}:VISIBLE;
 // Clamp [centre x, bottom y] (fractions of a vw×vh screen) so the visible candle stays on screen.
 // v={vw,vh,w,h,s,seen}: the lamp's unscaled box and its scale (transform-origin: bottom centre).
 function clampPos(pos,v){
  const w=v.w*v.s,h=v.h*v.s,R=v.seen||VISIBLE;
  const fit=(x,lo,hi)=>lo>hi?(lo+hi)/2:Math.min(hi,Math.max(lo,x));
  const x=fit(pos[0]*v.vw,(.5-R.x0)*w,v.vw-(R.x1-.5)*w);
  const y=fit(pos[1]*v.vh,(1-R.y0)*h,v.vh+(1-R.y1)*h);
  return [x/v.vw,y/v.vh];
 }
 // Phone axes to screen axes (x right, y up) for screen.orientation.angle 0, 90, 180 or 270.
 function screenAxes(ax,ay,angle){
  switch(((Math.round(angle/90)%4)+4)%4){
   case 1:return [-ay,ax];
   case 2:return [-ax,-ay];
   case 3:return [ay,-ax];
   default:return [ax,ay];
  }
 }
 // The flame's lean: a damped spring pushed opposite to the phone's acceleration (m/s²).
 // Returns the next {x,v}; x is in flame units and never leaves ±LEAN.max.
 const LEAN={k:60,damping:7.5,gain:168,max:28};
 function springStep(s,accel,dt,o){
  o=o||LEAN;dt=Math.min(.05,Math.max(0,dt||0));
  const a=Number.isFinite(accel)?Math.max(-30,Math.min(30,accel)):0;
  let v=s.v+(-o.k*s.x-o.damping*s.v-o.gain*a)*dt;
  let x=s.x+v*dt;
  if(x>o.max){x=o.max;v=Math.min(0,v)}else if(x<-o.max){x=-o.max;v=Math.max(0,v)}
  return {x,v};
 }
 // ── Blowing the candle out ───────────────────────────────────────────────────────────────
 // A blow on a phone microphone is loud, broadband turbulence dominated by low frequencies.
 // Speech is tonal (low flatness), «shh» is high-pitched, rooms are quiet. Frames every ~50 ms.
 const BLOW={rms:.06,flat:.3,low:.3,ms:250,gap:60};
 function blowy(f,o){o=o||BLOW;return f.rms>=o.rms&&f.flat>=o.flat&&f.low>=o.low}
 // Streaming form used by the scene: st={run,gap,dips}; returns the next state and whether it is a blow.
 function blowStep(st,f,o){
  o=o||BLOW;st=st||{};const dt=f.dt||50,run=st.run||0,dips=st.dips||0;
  if(blowy(f,o))return {run:run+dt,gap:0,dips,blown:run+dt>=o.ms};
  // One short dip (a breath catching) does not restart the count; a second one does, so
  // speech with loud plosives every other frame never adds up to a blow.
  if(run&&!st.gap&&dips<1&&dt<=o.gap)return {run,gap:dt,dips:dips+1,blown:false};
  return {run:0,gap:0,dips:0,blown:false};
 }
 function blown(frames,o){let st={};for(const f of frames){st=blowStep(st,f,o);if(st.blown)return true}return false}
 // Features of one analyser frame: RMS of the waveform; spectral flatness (geometric over arithmetic
 // mean of power) averaged over three bands between 150 Hz and 4 kHz, so that the steep slope of wind
 // noise does not hide how smooth it is, while speech harmonics leave deep valleys in every band;
 // weighted by band power, and the share of that power below 1 kHz (a «shh» has almost none). freqDb: getFloatFrequencyData.
 const BANDS=[[150,500],[500,1500],[1500,4000]];
 function audioFeatures(time,freqDb,rate,fft){
  let sq=0;for(let i=0;i<time.length;i++)sq+=time[i]*time[i];
  const rms=Math.sqrt(sq/Math.max(1,time.length)),bin=rate/fft;
  let weighted=0,total=0,low=0;
  for(const [from,to] of BANDS){
   const a=Math.max(1,Math.ceil(from/bin)),b=Math.min(freqDb.length-1,Math.floor(to/bin));
   let logSum=0,sum=0,n=0;
   for(let i=a;i<=b;i++){
    const db=Math.max(-160,Number.isFinite(freqDb[i])?freqDb[i]:-160),p=Math.pow(10,db/10);
    logSum+=db*Math.LN10/10;sum+=p;n++;
    if(i*bin<1000)low+=p;
   }
   // Each band counts by its power, so a band holding only the microphone's hiss weighs nothing.
   if(n&&sum>0){weighted+=Math.exp(logSum/n)/(sum/n)*sum;total+=sum}
  }
  return {rms,flat:total>0?weighted/total:0,low:total>0?low/total:0};
 }
 const api={KEY,OLD,LEGACY,CATS,CANDLE_TRACKS,MUSIC_TRACKS,DEFAULTS,fold,clean,migrate,load,saved,join,save,pack,ambience,apply,hasAmbience,addAmbience,toggleFav,label,filter,target,place,
  position,DRAG_SLOP,isDrag,VISIBLE,visible,clampPos,screenAxes,LEAN,springStep,BLOW,blowy,blowStep,blown,audioFeatures};
 if(typeof module==='object'&&module.exports)module.exports=api;
 root.OratoryModel=api;
})(typeof window==='object'?window:globalThis);
