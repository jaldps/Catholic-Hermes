// Checks Mi oratorio's logic without a browser: catalog, migration, favourites, search,
// «Mis ambientes» and the two independent sound channels (with a recording fake of Web Audio).
// Usage: node tools/check_oratory_model.js
'use strict';
const assert=require('assert');
const fs=require('fs');
const path=require('path');
const dir=path.join(__dirname,'../app/src/main/assets/oratory');
const M=require(path.join(dir,'model.js'));
const A=require(path.join(dir,'audio.js'));
const catalog=JSON.parse(fs.readFileSync(path.join(dir,'catalog.json'),'utf8'));
const ids=new Set(catalog.items.map(i=>i.id));

// Catalog: unique ids, files present, rights recorded, novena correspondences intact.
assert.strictEqual(ids.size,catalog.items.length,'duplicate ids');
assert.deepStrictEqual(catalog.legacy,M.LEGACY,'legacy order differs between catalog and model');
for(const id of M.LEGACY)assert(ids.has(id),'legacy backdrop missing: '+id);
for(const it of catalog.items){
 assert(M.CATS.includes(it.cat),it.id+' has an unknown category');
 for(const l of ['es','en','pt'])assert(it.name[l],it.id+' lacks a '+l+' name');
 if(it.id==='black'){assert(!it.img);continue}
 assert(fs.existsSync(path.join(dir,it.img)),'missing file '+it.img);
 assert(it.credit&&(it.credit.author||/^(Public domain|CC0)$/.test(it.credit.license))&&it.credit.license&&/^https:\/\/commons\.wikimedia\.org\//.test(it.credit.url),it.id+' lacks a credit');
 assert(Array.isArray(it.focus)&&it.focus.every(v=>v>=0&&v<=1),it.id+' focus');
}
const novenas=catalog.items.flatMap(i=>i.novenas||[]);
assert.strictEqual(novenas.length,26,'expected the 26 novena correspondences');
assert.strictEqual(new Set(novenas).size,26);
for(const n of novenas)assert(catalog.novenas[n]&&catalog.novenas[n].es,'novena title missing '+n);
const rita=catalog.items.find(i=>(i.novenas||[]).includes('novena-a-santa-rita'));
assert(rita&&/rita/i.test(rita.img),'Santa Rita backdrop');
for(const c of ['black','trinity','jesus','mary','joseph','novena','saints','calm'])
 assert(catalog.items.some(i=>i.cat===c),'empty category '+c);

// In-memory storage.
function store(init){const m=new Map(Object.entries(init||{}));return{getItem:k=>m.has(k)?m.get(k):null,setItem:(k,v)=>m.set(k,String(v)),map:m}}

// Fresh start and damaged data fall back to defaults; each visit starts silent (no on/off kept).
let p=M.load(store(),ids,M.LEGACY);
assert.strictEqual(p.bg,'devotion:inmaculada_concepcion');
assert.strictEqual(p.candle.track,'candle');assert.strictEqual(p.music.track,'none');
assert(!('on' in p.candle)&&!('on' in p.music));
p=M.load(store({oratory2:'{not json'}),ids,M.LEGACY);
assert.strictEqual(p.bg,'devotion:inmaculada_concepcion');
p=M.load(store({oratory2:JSON.stringify({bg:'saint:nobody',kind:99,flame:99,dark:500,favs:['x','black','black'],candle:{track:'bogus',volume:-4}})}),ids,M.LEGACY);
assert.strictEqual(p.bg,'devotion:inmaculada_concepcion');assert.strictEqual(p.kind,9);assert.strictEqual(p.flame,5);assert.strictEqual(p.dark,100);
assert.strictEqual(M.clean({kind:3}).flame,0,'whoever had a candle keeps its natural flame');
assert.deepStrictEqual(p.favs,['black']);assert.deepStrictEqual(p.candle,{track:'candle',volume:0});

// Migration from phase 1–2 (list positions) to stable ids.
for(const [scene,id] of M.LEGACY.entries()){
 const old={kind:1,scene,size:'90',dark:'20',blur:'4',light:'70',volume:'33',air:'10',still:true};
 const q=M.load(store({oratory1:JSON.stringify(old)}),ids,M.LEGACY);
 assert.strictEqual(q.bg,id);assert.strictEqual(q.kind,1);assert.strictEqual(q.size,90);assert.strictEqual(q.dark,20);
 assert.strictEqual(q.candle.volume,33);assert.strictEqual(q.still,true);
}
const s2=store({oratory1:JSON.stringify({scene:4}),oratory2:JSON.stringify({bg:'black'})});
assert.strictEqual(M.load(s2,ids,M.LEGACY).bg,'black','oratory2 wins over the old store');

// Santa Rita chosen, saved and recovered without opening any novena.
p=M.load(store(),ids,M.LEGACY);p.bg=rita.id;
const s3=store();M.save(s3,p);
assert.strictEqual(M.load(s3,ids,M.LEGACY).bg,rita.id);

// Search folds accents and finds a saint by her novena; categories and favourites filter.
const find=(q,cat,favs)=>M.filter(catalog.items,{q,cat:cat||'all',favs:favs||[],novenas:catalog.novenas}).map(i=>i.id);
assert(find('santa rita').includes(rita.id));
assert(find('SANTA RITA').includes(rita.id));
assert(find('novena a santa rita').includes(rita.id));
assert(find('guadalupe').length>0,'Guadalupe');
assert(find('trinidad').some(i=>catalog.items.find(x=>x.id===i).cat==='trinity'));
assert(find('jose','joseph').length===2);
assert(find('','black').join()==='black');
assert.strictEqual(find('zzzz').length,0);
p=M.toggleFav(p,rita.id);p=M.toggleFav(p,'black');
assert.deepStrictEqual(find('','favs',p.favs),['black',rita.id],'favourites, newest first');
p=M.toggleFav(p,'black');assert.deepStrictEqual(p.favs,[rita.id]);

// «Mis ambientes»: both channels' track, level and on/off are kept separately and restored.
p.kind=3;p.flame=2;p.light=50;p.candle={track:'embers',volume:20};p.music={track:'organ',volume:80};
let a=M.pack(p,'  Noche  ',{candle:false,music:true});
p=M.addAmbience(p,a);
assert.strictEqual(p.ambiences[0].name,'Noche');
const saved=store();M.save(saved,p);
let back=M.load(saved,ids,M.LEGACY);
assert.deepStrictEqual(back.ambiences[0].candle,{track:'embers',volume:20,on:false});
assert.deepStrictEqual(back.ambiences[0].music,{track:'organ',volume:80,on:true});
back.kind=0;back.bg='black';back.candle={track:'candle',volume:60};back.music={track:'none',volume:45};
const used=M.apply(back,back.ambiences[0]);
assert.strictEqual(used.prefs.kind,3);assert.strictEqual(used.prefs.flame,2);assert.strictEqual(used.prefs.bg,rita.id);assert.strictEqual(used.prefs.light,50);
assert.deepStrictEqual(used.prefs.candle,{track:'embers',volume:20});assert.deepStrictEqual(used.on,{candle:false,music:true});
assert.deepStrictEqual(used.prefs.favs,[rita.id],'favourites are not part of an ambience');
p=M.addAmbience(p,M.pack(p,'noche',{}));assert.strictEqual(p.ambiences.length,1,'same name replaces');

for(const track of ['vidi','sicut']){
 const tmp=store(),music={track,volume:37};
 const mix={...p,music};
 M.save(tmp,M.addAmbience(mix,M.pack(mix,'Noche',{music:true,candle:false})));
 const restored=M.load(tmp,ids,M.LEGACY);
 assert.deepStrictEqual(restored.music,music);
 assert.deepStrictEqual(restored.ambiences[0].music,{...music,on:true});
 assert.deepStrictEqual(restored.ambiences[0].candle,{track:'embers',volume:20,on:false});
}

// Framing keeps the subject above the candle in portrait.
const spot=M.target([.5,.2],0,30,false,true);assert(spot[1]<=.4);
assert(M.target([.5,.2],0,30,false,false)[1]>.4);
const [ox,oy,w,h]=M.place(1000,1500,400,800,[.3,.2],[.5,.3]);
assert(ox<=0&&oy<=0&&w>=400&&h>=800&&ox>=400-w&&oy>=800-h);

// New candle options: motion on, blow off, the candle where the layout puts it, no «Mi imagen».
p=M.load(store(),ids,M.LEGACY);
assert.strictEqual(p.motion,true);assert.strictEqual(p.blow,false);assert.strictEqual(p.pos,null);assert.strictEqual(p.custom,0);
p=M.clean({motion:false,blow:true,pos:[.3,.7],custom:1766000000000},ids);
assert.strictEqual(p.motion,false);assert.strictEqual(p.blow,true);assert.deepStrictEqual(p.pos,[.3,.7]);assert.strictEqual(p.custom,1766000000000);
for(const bad of ['x',[1],[NaN,1],{0:1,1:2},[1,2,3]])assert.strictEqual(M.clean({pos:bad},ids).pos,null,'bad position '+JSON.stringify(bad));
assert.deepStrictEqual(M.clean({pos:[-3,9]},ids).pos,[0,1.5],'positions are bounded');
assert.strictEqual(M.clean({custom:-5},ids).custom,0);assert.strictEqual(M.clean({custom:'12'},ids).custom,0);
// «Mi imagen»: kept while it exists; once removed, the backdrop and ambiences that used it fall back to black.
const withMine=new Set([...ids,'custom']);
p=M.clean({bg:'custom',custom:5,favs:['custom']},withMine);assert.strictEqual(p.bg,'custom');assert.deepStrictEqual(p.favs,['custom']);
{
 const mine=M.addAmbience(p,M.pack(p,'Mía',{}));
 const gone=M.clean({...mine,custom:0},ids);
 assert.strictEqual(gone.bg,'black');assert.strictEqual(gone.ambiences[0].bg,'black');assert.deepStrictEqual(gone.favs,[]);
 assert.strictEqual(M.clean({bg:'saint:nobody'},ids).bg,'devotion:inmaculada_concepcion','other unknown backdrops keep the old fallback');
}

// Drag or tap: under 10 px of travel is a tap, from 10 px on a drag, in any direction.
assert(!M.isDrag(0,0)&&!M.isDrag(6,7)&&!M.isDrag(-9.9,0));
assert(M.isDrag(10,0)&&M.isDrag(0,-10)&&M.isDrag(8,8)&&M.isDrag(-30,12));
assert(!M.isDrag(15,0,20)&&M.isDrag(20,0,20),'custom slop');

// Clamping keeps the visible candle on screen, upright and sideways; the default place is valid.
{
 const V=M.VISIBLE;
 const shown=(pos,v)=>{
  const w=v.w*v.s,h=v.h*v.s,x=pos[0]*v.vw,y=pos[1]*v.vh;
  return [x+(V.x0-.5)*w,x+(V.x1-.5)*w,y-(1-V.y0)*h,y-(1-V.y1)*h];
 };
 const portrait={vw:390,vh:740,w:Math.min(390*1.04,740*.61),s:1},landscape={vw:740,vh:360,w:360*.66,s:1};
 for(const v of [portrait,landscape,{...portrait,s:.65},{...portrait,s:1.18},{...landscape,s:1.18}]){
  v.h=v.w*1.5;
  assert.deepStrictEqual(M.clampPos([.5,1],v).map(n=>+n.toFixed(6)),[.5,1],'the layout default stays where it is');
  for(const pos of [[0,0],[1,0],[0,1.5],[1,1.5],[.5,.2],[-1,3],[.9,.95]]){
   const c=M.clampPos(pos,v),[l,r,t,b]=shown(c,v);
   assert(t>=-1e-6&&b<=v.vh+1e-6,'vertically on screen '+JSON.stringify([pos,v]));
   if(v.w*v.s*(V.x1-V.x0)<=v.vw)assert(l>=-1e-6&&r<=v.vw+1e-6,'horizontally on screen '+JSON.stringify([pos,v]));
   else assert(Math.abs(c[0]-.5)<1e-9,'too wide to fit: centred');
   assert.deepStrictEqual(M.clampPos(c,v),c,'clamping twice changes nothing');
  }
 }
 // Rotating keeps the same fractions where they still fit.
 const mid=M.clampPos([.6,.95],portrait);
 assert.deepStrictEqual(M.clampPos(mid,portrait),mid);
 assert(M.clampPos([.3,.9],landscape)[0]===.3,'landscape has room to move sideways');
}

// The clay lamp stays whole on screen too, though it lies to one side of its flame.
{
 const seen=M.visible(8),v={vw:390,vh:740,w:390*1.04,h:390*1.56,s:1,seen};
 for(const x of [0,.5,1]){
  const c=M.clampPos([x,.95],v)[0]*v.vw;
  assert(c+(seen.x0-.5)*v.w>=-1e-6&&c+(seen.x1-.5)*v.w<=v.vw+1e-6,'the whole lamp on screen');
 }
 assert(M.visible(0)===M.VISIBLE);
}

// Phone axes to screen axes for each rotation.
assert.deepStrictEqual(M.screenAxes(1,2,0),[1,2]);
assert.deepStrictEqual(M.screenAxes(1,2,90),[-2,1]);
assert.deepStrictEqual(M.screenAxes(1,2,180),[-1,-2]);
assert.deepStrictEqual(M.screenAxes(1,2,270),[2,-1]);
assert.deepStrictEqual(M.screenAxes(1,2,-90),[2,-1]);

// The flame's spring: leans against the movement, stays bounded, settles back to rest.
{
 let s={x:0,v:0};
 for(let i=0;i<6;i++)s=M.springStep(s,5,1/30);
 assert(s.x<-1,'moving right leans the flame left');
 let peak=0;for(let i=0;i<120;i++){s=M.springStep(s,0,1/30);peak=Math.max(peak,Math.abs(s.x))}
 assert(peak<=M.LEAN.max&&Math.abs(s.x)<.05&&Math.abs(s.v)<.5,'returns to rest within four seconds');
 s={x:0,v:0};for(let i=0;i<200;i++){s=M.springStep(s,i%2?30:-30,1/30);assert(Math.abs(s.x)<=M.LEAN.max)}
 s={x:0,v:0};for(let i=0;i<200;i++){s=M.springStep(s,1e9,1/30);assert(Math.abs(s.x)<=M.LEAN.max&&Number.isFinite(s.v))}
 s={x:20,v:0};for(let i=0;i<100;i++)s=M.springStep(s,NaN,10);
 assert(Number.isFinite(s.x)&&Math.abs(s.x)<1,'huge or missing steps stay stable');
 assert.deepStrictEqual(M.springStep({x:0,v:0},0,1/30),{x:0,v:0},'at rest without movement');
}

// Blow detector, on frames of 50 ms: a sustained broadband, low-heavy blow puts the candle out;
// short spikes, speech, a «shh» and silence do not.
{
 const frames=(n,f)=>Array.from({length:n},()=>({...f,dt:50}));
 const blow={rms:.25,flat:.35,low:.7},speech={rms:.12,flat:.07,low:.4},shh={rms:.09,flat:.55,low:.08},quiet={rms:.004,flat:.6,low:.5};
 assert(M.blown(frames(5,blow)),'250 ms of blowing');
 assert(M.blown(frames(12,blow)));
 assert(!M.blown(frames(4,blow)),'200 ms is too short');
 assert(!M.blown([...frames(2,blow),...frames(3,quiet),...frames(2,blow),...frames(3,quiet),...frames(2,blow)]),'separate spikes (a tap or a knock)');
 assert(M.blown([...frames(3,blow),...frames(1,{rms:.05,flat:.3,low:.6}),...frames(2,blow)]),'one short dip does not restart the count');
 assert(!M.blown(frames(60,speech)),'speech is tonal');
 assert(!M.blown(frames(60,shh)),'a «shh» is high-pitched');
 assert(!M.blown(frames(200,quiet)),'silence');
 assert(!M.blown(frames(60,{...blow,rms:.03})),'distant wind is too quiet');
 const alt=[];for(let i=0;i<40;i++)alt.push({...(i%2?blow:speech),dt:50});
 assert(!M.blown(alt),'speech with loud plosives every other frame');
 // Streaming form, as the scene uses it.
 let st={},fired=-1;
 for(const [i,f] of frames(8,blow).entries()){st=M.blowStep(st,f);if(st.blown&&fired<0)fired=i}
 assert.strictEqual(fired,4,'fires on the fifth frame');
 // Features: a flat spectrum is broadband, a single tone is not; low share counts below 500 Hz.
 const rate=48000,fft=4096,bins=fft/2,bin=rate/fft;
 const flatDb=new Float32Array(bins).fill(-40),toneDb=new Float32Array(bins).fill(-140);
 toneDb[Math.round(220/bin)]=-10;
 const lowDb=new Float32Array(bins).map((_,i)=>i*bin<500?-20:-60);
 const sine=new Float32Array(fft).map((_,i)=>.3*Math.sin(i/5));
 const f1=M.audioFeatures(sine,flatDb,rate,fft),f2=M.audioFeatures(sine,toneDb,rate,fft),f3=M.audioFeatures(sine,lowDb,rate,fft);
 assert(Math.abs(f1.rms-.3/Math.SQRT2)<.01,'RMS');
 assert(f1.flat>.99&&f2.flat<.01,'flatness');
 assert(f3.low>.9&&f1.low<.3,'low share');
 const silent=M.audioFeatures(new Float32Array(fft),new Float32Array(bins).fill(-Infinity),rate,fft);
 assert.strictEqual(silent.rms,0);assert(Number.isFinite(silent.flat)&&Number.isFinite(silent.low));
 assert(!M.blowy(silent));
 // From waveforms, through the analyser's Blackman window: blows (low-passed noise) count; speech,
 // a hummed tune (tonal), a «shh» (high noise) and a quiet room do not.
 let seed=7;const rnd=()=>(seed=seed*16807%2147483647)/2147483647;
 const gauss=()=>Math.sqrt(-2*Math.log(rnd()+1e-12))*Math.cos(2*Math.PI*rnd());
 const top=Math.ceil(4100/bin),win=new Float64Array(fft).map((_,n)=>.42-.5*Math.cos(2*Math.PI*n/fft)+.08*Math.cos(4*Math.PI*n/fft));
 function analyse(x){
  const db=new Float32Array(bins).fill(-160);
  for(let k=1;k<=top;k++){
   let re=0,im=0;const step=2*Math.PI*k/fft;
   for(let n=0;n<fft;n++){const v=x[n]*win[n];re+=v*Math.cos(step*n);im-=v*Math.sin(step*n)}
   db[k]=20*Math.log10(Math.hypot(re,im)/fft+1e-12);
  }
  return M.audioFeatures(x,db,rate,fft);
 }
 function wave(kind){
  const x=new Float32Array(fft),f0=110+60*rnd();let y=0,prev=0;
  const a=Math.exp(-2*Math.PI*(kind==='gust'?800:300)/rate);
  for(let n=0;n<fft;n++){
   const t=n/rate;let s=0;
   if(kind==='speech'||kind==='hum')for(let h=1;h*f0<(kind==='hum'?600:4000);h++)s+=Math.sin(2*Math.PI*h*f0*t+h)/h*(h*f0<900?1:.3);
   if(kind==='speech')x[n]=.15*s+.003*gauss();
   if(kind==='hum')x[n]=.4*s+.003*gauss();
   if(kind==='blow'||kind==='gust'){y=a*y+(1-a)*gauss();x[n]=y*(kind==='gust'?.8:1.2)}
   if(kind==='shh'){const g=gauss();x[n]=.08*(g-prev);prev=g}
   if(kind==='room'){y=a*y+(1-a)*gauss();x[n]=.01*y+.001*gauss()}
  }
  return x;
 }
 for(const kind of ['blow','gust','speech','hum','shh','room'])for(let i=0;i<3;i++){
  const f=analyse(wave(kind)),want=kind==='blow'||kind==='gust';
  assert.strictEqual(M.blowy(f),want,kind+' '+JSON.stringify(f));
 }
 // While sounds play, a louder blow is needed (the speaker reaches the microphone).
 const near={...M.BLOW,rms:M.BLOW.rms*2.5};
 assert(!M.blown(frames(10,{rms:.1,flat:.5,low:.7}),near)&&M.blown(frames(10,{rms:.1,flat:.5,low:.7})));
}

// Loops: the crossfade keeps the candle recording's one-second overlap and the rendered pieces exact.
function fakeBuffer(ch,len,sr){const d=[...Array(ch)].map(()=>new Float32Array(len));return{numberOfChannels:ch,length:len,sampleRate:sr,duration:len/sr,getChannelData:c=>d[c]}}
const raw=fakeBuffer(1,1000,100);raw.getChannelData(0).forEach((_,i,arr)=>{arr[i]=Math.sin(i/7)});
const loop=A.loopify(fakeBuffer,raw,{offset:1.06,tail:.06,fade:1,power:true});
assert.strictEqual(loop.length,1000-2*6-100,'same length as phase 2: raw - 2 margins - 1 s');
// Same samples as phase 2's blend() for the candle recording.
{
 const n=raw.sampleRate,margin=Math.round(.06*n),length=raw.length-2*margin-n,input=raw.getChannelData(0),old=new Float32Array(length);
 old.set(input.subarray(margin+n,margin+n+length));
 for(let i=0;i<n;i++){const angle=i/(n-1)*Math.PI/2;old[length-n+i]=old[length-n+i]*Math.cos(angle)+input[margin+i]*Math.sin(angle)}
 const now=loop.getChannelData(0);
 for(let i=0;i<length;i++)assert(Math.abs(old[i]-now[i])<1e-6,'candle loop differs at '+i);
}
const piece=A.loopify(fakeBuffer,raw,{offset:2,period:5,fade:.04});assert.strictEqual(piece.length,500);

// Mixer: a recording fake of Web Audio. Each source is logged with the track it plays. The clock
// only moves with advance(), which also fires «ended» for sources whose stop time has passed.
function fakeContext(log,nodes){
 nodes=nodes||[];
 const param=v=>({value:v,setTargetAtTime(x){this.value=x},cancelScheduledValues(){},setValueAtTime(x){this.value=x},linearRampToValueAtTime(x){this.value=x}});
 let n=0;const decoded=[];
 const ctx={currentTime:0,destination:{},state:'suspended',
  resume:async()=>{ctx.state='running'},suspend:async()=>{ctx.state='suspended'},
  advance(dt){
   ctx.currentTime+=dt;
   for(const s of nodes)if(s.stopAt!==null&&!s.ended&&s.stopAt<=ctx.currentTime+1e-9){s.ended=true;if(s.onended)s.onended()}
  },
  createGain(){const g={gain:param(1),connected:false,connect(t){g.connected=true;return t},disconnect(){g.connected=false}};return g},
  // Loops are built in the order decodes finish, so tags follow a queue (prepared chants skip it).
  createBuffer(c,l,r){const b=fakeBuffer(c,l,r);b.tag=decoded.shift();return b},
  decodeAudioData:async bytes=>{if(!(A.TRACKS[bytes]||{}).prepared)decoded.push(bytes);const b=fakeBuffer(2,8000,100);b.tag=bytes;return b},
  createBufferSource(){const id=++n;let track=null;const s={id,loop:false,stopAt:null,ended:false,connected:false,onended:null,
   connect(t){s.connected=true;return t},disconnect(){s.connected=false},
   set buffer(b){track=b.tag;s.track=track},get buffer(){return null},
   start(){log.push(['start',track,id])},stop(when){s.stopAt=when===undefined?ctx.currentTime:when;log.push(['stop',track,id])}};
   nodes.push(s);return s}};
 return ctx;
}
(async()=>{
 const log=[];
 const files=Object.fromEntries(Object.entries(A.TRACKS).map(([k,v])=>[v.file,k]));
 for(const v of Object.values(A.TRACKS))assert(fs.existsSync(path.join(dir,v.file)),'missing '+v.file);
 const mixer=A.createMixer({context:()=>fakeContext(log),fetch:async f=>files[f]});
 const source=track=>log.filter(e=>e[0]==='start'&&e[1]===track).map(e=>e[2]).pop();
 await mixer.setAudible(true);
 assert(!mixer.playing('candle')&&!mixer.playing('music'),'starts silent');
 // The four combinations: none, candle only, music only, both.
 for(const [c,m] of [[false,false],[true,false],[false,true],[true,true]]){
  await mixer.set('candle',{track:'candle',on:c});
  await mixer.set('music',{track:'organ',on:m});
  assert.strictEqual(!!mixer.playing('candle'),c,'candle '+c);
  assert.strictEqual(!!mixer.playing('music'),m,'music '+m);
 }
 // Both playing: change the music track, set each volume, mute and unmute music.
 const candle=source('candle'),mark=log.length;
 await mixer.set('music',{track:'psalm'});
 await mixer.set('music',{volume:10});
 await mixer.set('candle',{volume:90});
 await mixer.set('music',{on:false});
 await mixer.set('music',{on:true,track:'drone'});
 assert.strictEqual(mixer.playing('candle'),'candle');assert.strictEqual(mixer.playing('music'),'drone');
 assert.strictEqual(mixer.state.candle.volume,90);assert.strictEqual(mixer.state.music.volume,10);
 assert(!log.slice(mark).some(e=>e[2]===candle),'candle source never stopped or restarted by music changes');
 assert(!log.slice(mark).some(e=>e[0]==='start'&&e[1]==='candle'));
 // Changing the candle track leaves the music source alone.
 const music=source('drone'),mark2=log.length;
 await mixer.set('candle',{track:'embers'});
 assert(!log.slice(mark2).some(e=>e[2]===music),'music source untouched by candle changes');
 assert.strictEqual(mixer.playing('candle'),'embers');
 // Putting the candle out silences only the candle channel; the music source keeps playing.
 const drone=source('drone'),mark3=log.length;
 await mixer.setAudible(false,false,true);
 assert(!mixer.playing('candle')&&mixer.playing('music')==='drone');
 assert(!log.slice(mark3).some(e=>e[2]===drone),'music untouched when the candle goes out');
 // A hidden page silences both but keeps their on/off; coming back brings the mix back.
 await mixer.setAudible(false,true,false);
 assert(!mixer.playing('candle')&&!mixer.playing('music'));
 assert(mixer.state.candle.on&&mixer.state.music.on);
 await mixer.setAudible(true);
 assert.strictEqual(mixer.playing('candle'),'embers');assert.strictEqual(mixer.playing('music'),'drone');
 // Android pause, exit and the end of a timed session turn both off.
 await mixer.silenceAll(true);
 assert(!mixer.anyOn()&&!mixer.playing('candle')&&!mixer.playing('music'));
 // Switching twice while the first recording is decoding must reuse the pending load.
 let release;
 const requests=[];
 const rapid=A.createMixer({context:()=>fakeContext(log),fetch:async f=>{
  requests.push(files[f]);
  if(files[f]==='vidi')await new Promise(resolve=>{release=resolve});
  return files[f];
 }});
 await rapid.setAudible(true);
 const first=rapid.set('music',{track:'vidi',on:true});
 await new Promise(resolve=>setImmediate(resolve));
 const second=rapid.set('music',{track:'sicut'});
 await new Promise(resolve=>setImmediate(resolve));
 await rapid.set('candle',{on:true});
 assert.strictEqual(rapid.playing('candle'),'candle');
 const last=rapid.set('music',{track:'vidi'});
 release();
 await Promise.all([first,second,last]);
 assert.deepStrictEqual(requests,['vidi','candle']);
 assert.strictEqual(rapid.playing('music'),'vidi');
 // A failing file turns only its own channel off and reports it.
 let failed=null;
 const broken=A.createMixer({context:()=>fakeContext([]),fetch:async f=>{if(f.includes('organ'))throw new Error('x');return files[f]},onError:n=>{failed=n}});
 await broken.setAudible(true);
 await broken.set('candle',{on:true});await broken.set('music',{track:'organ',on:true});
 assert.strictEqual(failed,'music');
 assert(broken.playing('candle')&&!broken.playing('music')&&!broken.state.music.on);

 // Lifecycle: each channel keeps only the buffer it plays; a silent channel lets its buffer go
 // (at once on pause, exit or a hidden page, after a short grace otherwise); a pause cuts a
 // fade-out already under way; ended sources are disconnected; a late load neither sounds nor
 // stays in memory; the audio context sleeps while nothing sounds.
 const sleep=ms=>new Promise(resolve=>setTimeout(resolve,ms));
 const held=m=>Object.keys(A.TRACKS).filter(t=>m.loaded(t));
 {
  const nodes=[],trail=[],asked=[];let ctx=null;
  const life=A.createMixer({context:()=>(ctx=fakeContext(trail,nodes)),fetch:async f=>{asked.push(files[f]);return files[f]},releaseAfter:60,keepPrevious:60});
  // Never two live sources on one channel.
  const single=()=>{for(const name of ["candle","music"]){
   const mine=nodes.filter(s=>s.stopAt===null&&(name==='candle')===['candle','embers'].includes(s.track));
   assert(mine.length<=1,'double playback on '+name);
  }};
  await life.setAudible(true);
  await life.set('candle',{track:'candle',on:true});
  for(const t of ['organ','drone','psalm','vidi','sicut','vidi','sicut','organ']){await life.set('music',{track:t,on:true});single()}
  assert.strictEqual(asked.filter(t=>t==='vidi'||t==='sicut').length,2,'going back and forth reuses each chant');
  await sleep(120);
  assert.deepStrictEqual(held(life),['candle','organ'],'tracks switched away from expire; one buffer per channel');
  ctx.advance(1);
  assert(nodes.filter(s=>s.stopAt!==null).every(s=>!s.connected),'ended sources are disconnected');
  // Music off: the candle keeps its sound and buffer; music is kept for a quick return, then let go.
  const candleSource=nodes.find(s=>s.track==='candle'&&s.stopAt===null);
  await life.set('music',{on:false});
  assert(life.loaded('organ'),'kept during the grace period');
  const before=asked.length;
  await life.set('music',{on:true});
  assert.strictEqual(asked.length,before,'a quick return reuses the buffer');
  await life.set('music',{on:false});
  await sleep(120);
  assert.deepStrictEqual(held(life),['candle'],'music buffer released once silent');
  assert(candleSource.stopAt===null&&life.playing('candle')==='candle','the candle never noticed');
  assert.strictEqual(ctx.state,'running','the candle still sounds');
  // Putting the candle out releases only the candle buffer.
  await life.set('music',{track:'sicut',on:true});
  await life.setAudible(false,false,true);
  await sleep(120);
  assert.deepStrictEqual(held(life),['sicut']);assert.strictEqual(life.playing('music'),'sicut');
  await life.setAudible(true);single();
  // A pause during a fade-out cuts it; nothing is held and the context sleeps.
  const chant=nodes.find(s=>s.track==='sicut'&&s.stopAt===null);
  await life.set('music',{on:false});
  ctx.advance(.1);
  assert(chant.stopAt>ctx.currentTime+.3,'a normal fade-out takes its time');
  await life.silenceAll(true);
  assert(chant.stopAt<=ctx.currentTime+.03,'the pause cuts the fade-out under way');
  assert.deepStrictEqual(held(life),[],'nothing held after a pause');
  ctx.advance(1);
  assert(nodes.every(s=>!s.connected||s.stopAt===null)&&nodes.every(s=>s.stopAt!==null),'every source stopped and disconnected');
  await sleep(100);
  assert.strictEqual(ctx.state,'running','not before the longest fade could end');
  await sleep(700);
  assert.strictEqual(ctx.state,'suspended','the context sleeps while nothing sounds');
  // The next sound wakes it, starting from the same silent defaults.
  await life.set('candle',{on:true});
  assert.strictEqual(ctx.state,'running');assert.strictEqual(life.playing('candle'),'candle');single();
  // A hidden page releases at once; coming back restores the mix.
  await life.set('music',{track:'psalm',on:true});
  await life.setAudible(false,true,false);
  assert.deepStrictEqual(held(life),[]);
  await life.setAudible(true);
  assert.strictEqual(life.playing('candle'),'candle');assert.strictEqual(life.playing('music'),'psalm');single();
  await life.silenceAll(true);
 }
 {
  // A chant still decoding when the oratory pauses never plays and is not kept.
  let release;const nodes=[],trail=[];
  const slow=A.createMixer({context:()=>fakeContext(trail,nodes),releaseAfter:60,fetch:async f=>{
   if(files[f]==='sicut')await new Promise(resolve=>{release=resolve});
   return files[f];
  }});
  await slow.setAudible(true);
  const late=slow.set('music',{track:'sicut',on:true});
  await new Promise(resolve=>setImmediate(resolve));
  await slow.silenceAll(true);
  release();await late;
  assert(!slow.playing('music')&&!trail.some(e=>e[0]==='start'),'a late load never sounds');
  assert.deepStrictEqual(held(slow),[],'nor stays in memory');
 }
 {
  // Going back to the chant still playing while another decodes keeps the one that plays.
  let release;
  const back=A.createMixer({context:()=>fakeContext([]),releaseAfter:60,keepPrevious:60,fetch:async f=>{
   if(files[f]==='sicut')await new Promise(resolve=>{release=resolve});
   return files[f];
  }});
  await back.setAudible(true);
  await back.set('music',{track:'vidi',on:true});
  const away=back.set('music',{track:'sicut'});
  await new Promise(resolve=>setImmediate(resolve));
  await back.set('music',{track:'vidi'});
  release();await away;
  assert.strictEqual(back.playing('music'),'vidi');
  await sleep(120);
  assert.deepStrictEqual(held(back),['vidi'],'the abandoned chant does not stay');
  await back.silenceAll(true);
 }
 {
  // releaseAfter and keepPrevious: Infinity keep every buffer and the context awake.
  let ctx=null;
  const keep=A.createMixer({context:()=>(ctx=fakeContext([])),fetch:async f=>files[f],releaseAfter:Infinity,keepPrevious:Infinity});
  await keep.setAudible(true);
  await keep.set('music',{track:'sicut',on:true});
  await keep.silenceAll(true);
  await sleep(800);
  assert.deepStrictEqual(held(keep),['sicut']);assert.strictEqual(ctx.state,'running');
 }
// The flame: every style stays in its frame and lights the wax, still or not; and the app's tables say the same.
{
 const F=require('../app/src/main/assets/oratory/flame.js'),ramp=F.light(),words=new Uint32Array(F.COLS*F.ROWS);
 F.STYLES.forEach((s,style)=>{
  let sparks=0,low=1e9,high=0;
  for(let t=0;t<30;t+=.31){
   const f=F.burn(words,ramp,{t,style,air:.58,light:.86,tall:style%2===0});
   low=Math.min(low,f.h);high=Math.max(high,f.h);sparks+=f.sparks.length;
   const lit=words.filter(w=>w>>>24>128).length;assert(lit>1500&&lit<14000,s.id+' '+lit);
   for(let y=0;y<F.ROWS;y++)assert(!(words[y*F.COLS]>>>24)&&!(words[y*F.COLS+F.COLS-1]>>>24),s.id+' touches its frame');
   for(const a of F.layers(f.brightness,f.center))assert(a>=0&&a<=1);
  }
  assert(high<=149&&low>50,s.id+' '+low+' '+high);assert.strictEqual(sparks>0,s.id==='sparks');
  assert(s.id!=='breath'||high/low>1.25,'the breath is seen');
  const a=F.burn(words,ramp,{t:0,style,still:true,air:.58,light:.86}),first=words.slice();F.burn(words,ramp,{t:0,style,still:true,air:.9,light:.86});
  assert.deepStrictEqual(words,first,s.id+' keeps still');assert.strictEqual(a.sparks.length,0);
 });
 const fs=require('fs'),read=f=>fs.readFileSync(require('path').join(__dirname,'../app/src/main/',f),'utf8');
 const kotlin=read('java/com/example/data/audio/AmbienceLoop.kt'),html=read('assets/oratory/index.html');
 for(const [id,s] of Object.entries(A.TRACKS)){
  assert(fs.existsSync(__dirname+'/../app/src/main/assets/oratory/'+s.file),s.file);
  const line=kotlin.split('\n').find(l=>l.includes('"'+id+'" to'));assert(line&&line.includes('"'+s.file+'"'),id);
  if(s.period)assert(line.includes(String(s.period)),id+' lasts the same in the app');
  assert(html.includes('<option value="'+id+'"'),id+' can be chosen');
 }
 assert.deepStrictEqual([...html.match(/<select id="musicTrack">.*?<\/select>/)[0].matchAll(/<option value="(\w+)"/g)].map(m=>m[1]).sort(),[...M.MUSIC_TRACKS].sort());
 const styles=read('java/com/example/ui/components/OratoryFlame.kt').match(/enum class FlameStyle[^]*?\n}/)[0];
 F.STYLES.forEach((s,i)=>{
  const row=styles.split('\n').filter(l=>/^ {4}[A-Z]+\(/.test(l))[i].match(/[\d.]+/g).map(Number);
  assert.deepStrictEqual(row,[s.h,s.w,s.air,s.pace,...(s.dance?[s.dance]:[]),...(s.sparks?[s.sparks]:[])],s.id);
 });
 for(let k=0;k<10;k++)for(const v of ['off','l','r','s-off','s-on'])assert(fs.existsSync(__dirname+'/../app/src/main/assets/candles/'+k+'-'+v+'.webp'),k+'-'+v);
}

 console.log('Oratory model checks passed:',catalog.items.length,'backdrops,',novenas.length,'novena correspondences');
})().catch(e=>{console.error(e);process.exit(1)});
