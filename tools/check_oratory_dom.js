// Wiring checks of Mi oratorio's page in jsdom (no real browser, canvas or sound): every control,
// the backdrop picker (category list, Favourites switch, «Mi imagen»), favourites, «Mis ambientes», both
// sound channels, Back, the timer, the screen-on rule, moving the candle, smoke and «Apagar soplando»
// with a fake microphone. It complements tools/check_oratory.py, which needs Chromium and takes screenshots.
// Usage: NODE_PATH=/path/to/node_modules node tools/check_oratory_dom.js   (needs the jsdom package)
'use strict';
const assert=require('assert');
const fs=require('fs');
const path=require('path');
const {JSDOM,VirtualConsole,ResourceLoader}=require('jsdom');
const dir=path.join(__dirname,'../app/src/main/assets/oratory');
const assets=path.join(dir,'..');
const html=fs.readFileSync(path.join(dir,'index.html'),'utf8');

class Disk extends ResourceLoader{
 fetch(url){
  const file=path.join(assets,decodeURIComponent(new URL(url).pathname).replace(/^\/assets\//,''));
  return Promise.resolve(fs.readFileSync(file));
 }
}
function fakeAudio(window,log){
 window.AudioContext=class{
  constructor(){this.currentTime=0;this.destination={};this.state='suspended'}
  async resume(){this.state='running'}
  async suspend(){this.state='suspended'}
  createGain(){const p={value:1,setTargetAtTime(v){this.value=v},cancelScheduledValues(){},setValueAtTime(v){this.value=v},linearRampToValueAtTime(v){this.value=v}};return{gain:p,connect:t=>t}}
  async decodeAudioData(){this.last=(this.last||0)+1;return this.buffer(2,4000,100)}
  createBuffer(c,l,r){return this.buffer(c,l,r)}
  buffer(c,l,r){const d=[...Array(c)].map(()=>new Float32Array(l));return{numberOfChannels:c,length:l,sampleRate:r,getChannelData:i=>d[i]}}
  createBufferSource(){const s={connect:t=>t,start(){log.push('start')},stop(){log.push('stop')}};return s}
  get sampleRate(){return 48000}
  async close(){this.state='closed'}
  createMediaStreamSource(){return{connect:t=>t}}
  // The fake microphone: window.__mic says what the analyser hears (see micFake).
  createAnalyser(){
   const an={fftSize:2048,smoothingTimeConstant:.8,
    get frequencyBinCount(){return this.fftSize/2},
    getFloatTimeDomainData(a){const v=window.__mic.level;for(let i=0;i<a.length;i++)a[i]=i%2?v:-v},
    getFloatFrequencyData(a){const bin=48000/an.fftSize;for(let i=0;i<a.length;i++)a[i]=window.__mic.db(i*bin)}};
   return an;
  }
 };
}
// getUserMedia that records each request and the tracks it hands out; 'deny' refuses like a NotAllowedError.
function micFake(window,mode){
 const mic={asked:[],tracks:[],level:.002,db:()=>-110,
  quiet(){mic.level=.002;mic.db=()=>-110},
  blow(){mic.level=.3;mic.db=f=>f<1000?-25:-35},
  live(){return mic.tracks.filter(t=>!t.stopped).length}};
 window.__mic=mic;
 if(!mode)return mic;
 Object.defineProperty(window.navigator,'mediaDevices',{configurable:true,value:{getUserMedia:async c=>{
  mic.asked.push(JSON.parse(JSON.stringify(c)));
  if(mode==='deny')throw new window.DOMException('denied','NotAllowedError');
  const track={stopped:false,stop(){track.stopped=true}};mic.tracks.push(track);
  return{getTracks:()=>[track]};
 }}});
 return mic;
}
async function open(opts){
 opts=opts||{};
 const errors=[];
 const vc=new VirtualConsole();
 vc.on('jsdomError',e=>errors.push(e.message+' '+((e.detail&&e.detail.stack)||'').split('\n').slice(0,3).join(' / ')));
 const log=[];
 const dom=new JSDOM(html,{
  url:'http://127.0.0.1/assets/oratory/index.html?lang='+(opts.lang||'es')+(opts.still?'&still=true':'')+(opts.query||''),
  runScripts:'dangerously',resources:new Disk(),pretendToBeVisual:true,virtualConsole:vc,
  beforeParse(window){
   if(opts.voice)window.OratoryVoice={postMessage:cmd=>opts.voice.push(cmd)};
   if(opts.store)window.OratoryStore={postMessage:json=>opts.store.push(json)};
   window.onerror=(m)=>{errors.push(String(m))};
   for(const [k,v] of Object.entries(opts.storage||{}))window.localStorage.setItem(k,v);
   const noop=new Proxy(function(){},{get:(t,k)=>k==='canvas'?{}:noop,apply:()=>noop,set:()=>true});
   window.HTMLCanvasElement.prototype.getContext=()=>noop;
   window.Path2D=function(){};
   window.HTMLImageElement.prototype.decode=()=>Promise.resolve();
   window.matchMedia=q=>({matches:/landscape/.test(q)?!!opts.landscape:false,addEventListener(){}});
   window.HTMLDialogElement.prototype.showModal=function(){this.open=true};
   window.HTMLDialogElement.prototype.close=function(){if(this.open){this.open=false;this.dispatchEvent(new window.Event('close'))}};
   window.fetch=async file=>{
    const data=fs.readFileSync(path.join(dir,file));
    return{ok:true,json:async()=>JSON.parse(data),arrayBuffer:async()=>data};
   };
   fakeAudio(window,log);
   micFake(window,opts.mic);
  }
 });
 const w=dom.window;
 await new Promise(r=>w.addEventListener('load',r));
 await settle(w);
 return {w,$:id=>w.document.getElementById(id),errors,log,mic:w.__mic,run:code=>w.eval(code)};
}
const settle=async w=>{for(let i=0;i<8;i++)await new Promise(r=>w.setTimeout(r,5))};
function click(p,el){el.dispatchEvent(new p.w.MouseEvent('click',{bubbles:true}))}
function change(p,el,value){
 if(el.type==='checkbox')el.checked=value;else el.value=value;
 el.dispatchEvent(new p.w.Event('input',{bubbles:true}));
 el.dispatchEvent(new p.w.Event('change',{bubbles:true}));
}
const visible=p=>[...p.$('grid').children].filter(c=>!c.hidden);

(async()=>{
 // Spanish, fresh install.
 let p=await open();
 assert.deepStrictEqual(p.errors,[]);
 assert.strictEqual(p.w.document.documentElement.lang,'es');
 assert.strictEqual(p.$('ok').textContent,'Listo');
 assert.strictEqual(p.$('grid').children.length,261,'every backdrop has a card');
 assert.strictEqual(p.run('prefs.bg'),'devotion:inmaculada_concepcion');
 assert(!p.w.document.querySelector('[data-t]:empty'),'no label left empty');
 // Starts silent; nothing about novenas in the URL is needed any more.
 assert(!p.run('mixer.anyOn()'));assert.strictEqual(p.$('sound').getAttribute('aria-pressed'),'false');
 assert(!p.w.document.querySelector('script[src="novena.js"]'));

 // Backdrop picker row: a category list with «Todos» first, a Favourites switch and «Personalizar».
 assert(!p.$('chips'),'the old chip ribbon is gone');
 const cat=p.$('cat');
 assert.strictEqual(cat.tagName,'SELECT');
 assert.strictEqual(cat.options[0].value,'all');assert.strictEqual(cat.options[0].textContent,'Todos');
 assert.deepStrictEqual([...cat.options].map(o=>o.value),['all','black','trinity','jesus','mary','joseph','novena','saints','calm'],
  'every category with backdrops, and favourites only as the switch');
 assert.strictEqual(cat.value,'all');assert(cat.getAttribute('aria-label'));
 assert.strictEqual(p.$('favs').getAttribute('aria-pressed'),'false');
 assert(/Favoritos/.test(p.$('favs').textContent));
 assert.strictEqual(p.$('custom').textContent,'Personalizar');assert(/galería/.test(p.$('custom').getAttribute('aria-label')));
 assert(p.$('cat').parentElement===p.$('favs').parentElement&&p.$('favs').nextElementSibling===p.$('custom'),'one row');
 // Outside Android there is no photo picker: the scene says so and stays where it is.
 const here=p.w.location.href;click(p,p.$('custom'));
 assert.strictEqual(p.w.location.href,here);assert(/app/.test(p.$('notice').textContent));

 // Candle settings: motion on, blow off, both labelled, with the privacy note and the reset.
 assert(p.$('motion').checked&&!p.$('motion').disabled&&!p.$('blow').checked);
 assert.strictEqual(p.$('motion').previousElementSibling.textContent,'Responder al movimiento');
 assert.strictEqual(p.$('blow').previousElementSibling.textContent,'Apagar soplando');
 assert(/no se graba nada/.test(p.w.document.querySelector('[data-t=blowNote]').textContent));
 assert.strictEqual(p.$('resetPos').textContent,'Restablecer posición');
 assert.strictEqual(p.$('lamp').getAttribute('aria-describedby'),'lampHelp');assert(/flechas/.test(p.$('lampHelp').textContent));
 assert(!p.run('mic'),'no microphone unless asked');
 // Arrow keys move the candle (kept), «Restablecer posición» puts it back.
 p.$('lamp').dispatchEvent(new p.w.KeyboardEvent('keydown',{key:'ArrowLeft',bubbles:true}));
 assert(Array.isArray(p.run('prefs.pos')),'arrow keys move the candle');
 assert(Array.isArray(JSON.parse(p.w.localStorage.getItem('oratory2')).pos));
 assert(p.$('lamp').style.left.endsWith('%'));
 click(p,p.$('resetPos'));
 assert.strictEqual(p.run('prefs.pos'),null);assert.strictEqual(p.$('lamp').style.left,'');
 assert.strictEqual(JSON.parse(p.w.localStorage.getItem('oratory2')).pos,null);
 // «Llama quieta» sets motion aside.
 change(p,p.$('still'),true);assert(p.$('motion').disabled);change(p,p.$('still'),false);assert(!p.$('motion').disabled);
 // Putting the candle out leaves smoke that stops when it is lit again.
 click(p,p.$('toggle'));assert(!p.run('lit')&&p.run('smoke!==null&&!smoke.soft'),'smoke rises');
 click(p,p.$('toggle'));assert(p.run('lit')&&p.run('smoke===null'),'lighting clears the smoke');

 // Back closes the picker, then the settings, then lets Android leave.
 click(p,p.$('choose'));click(p,p.$('current'));
 assert(p.$('options').open&&p.$('gallery').open);
 assert.strictEqual(p.run('oratoryBack()'),true);assert(p.$('options').open&&!p.$('gallery').open);
 assert.strictEqual(p.run('oratoryBack()'),true);assert(!p.$('options').open);
 assert.strictEqual(p.run('oratoryBack()'),false);

 // Search, the category list, choosing Santa Rita and keeping her as a favourite.
 click(p,p.$('choose'));click(p,p.$('current'));
 change(p,p.$('find'),'santa rita');
 const rita=visible(p).find(c=>/Rita/.test(c.textContent));
 assert(rita,'Santa Rita appears in the search');
 assert(/Novena .*Rita/.test(rita.textContent),'shows her novena');
 click(p,rita.querySelector('.fav'));
 assert.strictEqual(rita.querySelector('.fav').getAttribute('aria-pressed'),'true');
 click(p,rita.querySelector('.pick'));
 assert(!p.$('gallery').open,'choosing closes the picker');
 const ritaId=p.run('prefs.bg');
 assert(/rita/.test(ritaId));
 assert(/Rita/.test(p.$('currentName').textContent));
 assert(/rita_of_cascia|rita/.test(p.$('art').style.backgroundImage));
 assert(p.$('bgCredit').textContent.length>10,'credit of the chosen backdrop');
 assert.strictEqual(p.$('favCurrent').getAttribute('aria-pressed'),'true');
 click(p,p.$('current'));change(p,p.$('find'),'');
 click(p,p.$('favs'));
 assert.strictEqual(p.$('favs').getAttribute('aria-pressed'),'true');assert(p.$('cat').classList.contains('dim'));
 assert.strictEqual(visible(p).length,1,'favourites only');
 change(p,p.$('cat'),'trinity');
 assert.strictEqual(p.$('favs').getAttribute('aria-pressed'),'false','choosing a category turns favourites off');
 assert(!p.$('cat').classList.contains('dim'));
 assert.strictEqual(visible(p).length,4,'four Trinity backdrops');
 change(p,p.$('cat'),'black');
 assert.strictEqual(visible(p).length,1);
 click(p,p.$('favs'));assert(/Rita/.test(visible(p)[0].textContent),'the switch wins over the category');
 click(p,p.$('favs'));assert.strictEqual(p.$('cat').value,'black');
 change(p,p.$('cat'),'all');assert.strictEqual(visible(p).length,261);
 p.run("$('gallery').close()");

 // Backdrop adjustments are applied and kept.
 change(p,p.$('bright'),'120');change(p,p.$('blur'),'5');change(p,p.$('dark'),'10');
 assert(/blur\(5px\) brightness\(120%\)/.test(p.$('art').style.filter));
 change(p,p.$('sy'),'30');assert.strictEqual(p.run('prefs.sy'),30);
 click(p,p.$('reframe'));assert.strictEqual(p.run('prefs.sy'),0);
 const stored=JSON.parse(p.w.localStorage.getItem('oratory2'));
 assert.strictEqual(stored.bg,ritaId);assert.deepStrictEqual(stored.favs,[ritaId]);assert.strictEqual(stored.bright,120);

 // Two channels: the four combinations, then changes on one leave the other alone.
 const playing=()=>[p.run("mixer.playing('candle')"),p.run("mixer.playing('music')")];
 change(p,p.$('candleOn'),true);await settle(p.w);
 assert.deepStrictEqual(playing(),['candle',null]);
 change(p,p.$('musicTrack'),'organ');await settle(p.w);
 assert.deepStrictEqual(playing(),['candle','organ'],'both together');
 change(p,p.$('candleOn'),false);await settle(p.w);
 assert.deepStrictEqual(playing(),[null,'organ'],'music alone');
 change(p,p.$('musicOn'),false);await settle(p.w);
 assert.deepStrictEqual(playing(),[null,null],'none');
 change(p,p.$('candleOn'),true);change(p,p.$('musicOn'),true);await settle(p.w);
 const before=p.log.length;
 change(p,p.$('musicTrack'),'psalm');change(p,p.$('musicVolume'),'20');change(p,p.$('candleVolume'),'80');await settle(p.w);
 assert.deepStrictEqual(playing(),['candle','psalm']);
 assert.strictEqual(p.log.slice(before).filter(e=>e==='start').length,1,'only the music source restarts');
 assert.strictEqual(p.run('mixer.state.candle.volume'),80);assert.strictEqual(p.run('mixer.state.music.volume'),20);
 assert.strictEqual(p.$('sound').getAttribute('aria-pressed'),'true');

 // «Mis ambientes» saves the mix and brings it back when chosen.
 p.$('kind').selectedIndex=3;p.$('kind').dispatchEvent(new p.w.Event('input',{bubbles:true}));p.$('kind').dispatchEvent(new p.w.Event('change',{bubbles:true}));
 p.$('ambName').value='Noche';click(p,p.$('ambSave'));
 assert.strictEqual(p.$('amb').children.length,1);
 click(p,p.$('sound'));await settle(p.w);
 assert.deepStrictEqual(playing(),[null,null],'quick button silences both');
 change(p,p.$('musicTrack'),'drone');change(p,p.$('musicOn'),false);
 p.$('kind').selectedIndex=0;p.$('kind').dispatchEvent(new p.w.Event('change',{bubbles:true}));
 click(p,p.$('amb').querySelector('.use'));await settle(p.w);
 assert.deepStrictEqual(playing(),['candle','psalm'],'ambience restores the mix');
 assert.strictEqual(p.$('kind').selectedIndex,3);
 assert.strictEqual(p.$('musicVolume').value,'20');
 // Deleting takes two taps.
 click(p,p.$('amb').querySelector('.del'));assert.strictEqual(p.$('amb').children.length,1);
 click(p,p.$('amb').querySelector('.del'));assert.strictEqual(p.$('amb').children.length,0);
 p.$('ambName').value='Noche';click(p,p.$('ambSave'));
 // UI-03: a default name is always free, and saving over an existing name takes two taps.
 const names=()=>p.run('prefs.ambiences.map(a=>a.name).join()');
 click(p,p.$('ambSave'));click(p,p.$('ambSave'));assert.strictEqual(names(),'Ambiente 2,Ambiente 1,Noche');
 click(p,p.$('amb').children[1].querySelector('.del'));click(p,p.$('amb').children[1].querySelector('.del'));
 assert.strictEqual(p.$('ambName').placeholder,'Ambiente 1');
 click(p,p.$('ambSave'));assert.strictEqual(names(),'Ambiente 1,Ambiente 2,Noche','the deleted number is used again and nothing is replaced');
 const nightKind=p.run("prefs.ambiences[2].kind");
 p.$('kind').selectedIndex=1;p.$('kind').dispatchEvent(new p.w.Event('change',{bubbles:true}));
 p.$('ambName').value='noche';click(p,p.$('ambSave'));
 assert.strictEqual(p.run("prefs.ambiences[2].kind"),nightKind,'the first tap only asks');
 assert.strictEqual(p.$('ambSave').textContent,'Reemplazar');assert(/Ya existe/.test(p.$('notice').textContent)&&!p.$('ambAsk').hidden);
 p.$('ambName').value='noche 2';p.$('ambName').dispatchEvent(new p.w.Event('input',{bubbles:true}));
 assert.strictEqual(p.$('ambSave').textContent,'Guardar','another name disarms it');
 p.$('ambName').value='noche';click(p,p.$('ambSave'));click(p,p.$('ambSave'));
 assert.strictEqual(p.run("prefs.ambiences[2].kind"),1,'the second tap replaces');assert.strictEqual(p.$('ambSave').textContent,'Guardar');
 for(let i=0;i<2;i++){click(p,p.$('amb').children[0].querySelector('.del'));click(p,p.$('amb').children[0].querySelector('.del'))}
 p.$('kind').selectedIndex=nightKind;p.$('kind').dispatchEvent(new p.w.Event('change',{bubbles:true}));
 // PRIV-07: the app's copy wins over the page's storage; a damaged one is ignored; no photo file, no «Mi imagen».
 {
  const saved=JSON.stringify({v:2,kind:4,bg:'custom',custom:5,ambiences:[{name:'Copia',bg:'custom'}]}),sent=[];
  const q=await open({storage:{oratory2:JSON.stringify({v:2,kind:1})},query:'&photo=0&saved='+encodeURIComponent(saved),store:sent});
  assert.strictEqual(q.run('prefs.kind'),4);assert.strictEqual(q.run('prefs.bg'),'black');assert.strictEqual(q.run('prefs.custom'),0);
  assert.strictEqual(q.run('prefs.ambiences[0].bg'),'black');assert.deepStrictEqual(q.errors,[]);
  assert.strictEqual(JSON.parse(sent[sent.length-1]).ambiences[0].name,'Copia','the page hands its settings to the app');
  const r=await open({storage:{oratory2:JSON.stringify({v:2,kind:1})},query:'&photo=0&saved=%7Broto'});
  assert.strictEqual(r.run('prefs.kind'),1,'a damaged copy leaves the page as it was');
  // Combined before this page was ever opened by 2.7.8: its own settings stay and the backup's ambiences are added.
  const own=JSON.stringify({v:2,kind:1,ambiences:[{name:'Mía'}]}),marked=JSON.stringify({...JSON.parse(saved),join:true});
  const j=await open({storage:{oratory2:own},query:'&photo=0&saved='+encodeURIComponent(marked)});
  assert.strictEqual(j.run('prefs.kind'),1);assert.strictEqual(j.run('prefs.ambiences.map(a=>a.name).join()'),'Mía,Copia');assert.strictEqual(j.run('prefs.join'),undefined);
  const f=await open({query:'&photo=0&saved='+encodeURIComponent(marked)});assert.strictEqual(f.run('prefs.kind'),4,'a new phone takes the copy as it is');
  const g=await open({query:'&photo=1766000000000&saved='+encodeURIComponent(JSON.stringify({v:2,custom:0}))});
  assert.strictEqual(g.run('prefs.custom'),1766000000000,"this phone's photo outlives a copy without one");
 }

 // Putting the candle out silences; Android's pause turns sound off for the next visit.
 click(p,p.$('toggle'));await settle(p.w);assert.deepStrictEqual(playing(),[null,'psalm'],'putting the candle out keeps the music');
 click(p,p.$('toggle'));await settle(p.w);assert.deepStrictEqual(playing(),['candle','psalm']);
 p.run('pauseOratory()');await settle(p.w);
 assert.deepStrictEqual(playing(),[null,null]);assert(!p.run('mixer.anyOn()'));
 // The pause lets every decoded buffer go and, once the fades are over, puts the audio to sleep.
 assert.strictEqual(p.run("Object.keys(OratoryAudio.TRACKS).filter(t=>mixer.loaded(t)).join()"),'','no buffer kept after a pause');
 await new Promise(r=>p.w.setTimeout(r,800));
 assert.strictEqual(p.run('mixer.audioState()'),'suspended');

 // Screen on: free mode only with the option; timer always; released on pause, end and extinguish.
 assert.strictEqual(p.run('awakeNow'),false);
 change(p,p.$('keepOn'),true);assert.strictEqual(p.run('awakeNow'),true,'free mode keeps the screen on');
 click(p,p.$('toggle'));assert.strictEqual(p.run('awakeNow'),false,'released when the candle goes out');
 click(p,p.$('toggle'));assert.strictEqual(p.run('awakeNow'),true);
 change(p,p.$('keepOn'),false);assert.strictEqual(p.run('awakeNow'),false);
 click(p,p.$('choose'));p.$('minutes').value='1';click(p,p.$('begin'));
 assert.strictEqual(p.run('awakeNow'),true,'timer keeps it on');
 click(p,p.$('choose'));click(p,p.$('begin'));
 assert.strictEqual(p.run('awakeNow'),false,'released on pause');
 click(p,p.$('begin'));change(p,p.$('candleOn'),true);await settle(p.w);
 p.run('deadline=performance.now()-1;tick()');await settle(p.w);
 assert(!p.run('lit')&&!p.run('remaining')&&!p.run('mixer.anyOn()'),'silent end');
 assert.strictEqual(p.run('awakeNow'),false,'released at the end');
 assert.deepStrictEqual(p.errors,[]);
 const keep=Object.fromEntries(Object.keys(p.w.localStorage).map(k=>[k,p.w.localStorage.getItem(k)]));

 // A new visit: preferences and ambiences return, sound does not.
 p=await open({storage:keep});
 assert.strictEqual(p.run('prefs.bg'),ritaId);assert.strictEqual(p.$('amb').children.length,1);
 assert(!p.run('mixer.anyOn()'));assert.strictEqual(p.$('musicTrack').value,'psalm');

 // Phase 1–2 store migrates by position to the stable ids.
 p=await open({storage:{oratory1:JSON.stringify({kind:2,scene:4,volume:'30',dark:'50'})}});
 assert.strictEqual(p.run('prefs.bg'),'saint:joseph_spouse_of_mary');assert.strictEqual(p.$('kind').selectedIndex,2);
 assert.strictEqual(p.$('candleVolume').value,'30');

 // English and Portuguese labels; reduced motion locks the flame still.
 p=await open({lang:'en',still:true});
 assert.strictEqual(p.$('ok').textContent,'Done');assert.strictEqual(p.$('galleryTitle').textContent,'Choose a backdrop');
 assert(p.$('still').checked&&p.$('still').disabled);
 assert(p.$('motion').disabled,'reduced motion sets motion aside');
 assert.strictEqual(p.$('motion').previousElementSibling.textContent,'Respond to motion');
 assert.strictEqual(p.$('blow').previousElementSibling.textContent,'Blow to put out');
 assert.strictEqual(p.$('resetPos').textContent,'Reset position');
 assert.strictEqual(p.$('custom').textContent,'Customize');assert.strictEqual(p.$('cat').options[0].textContent,'All');
 assert(/nothing is recorded/.test(p.w.document.querySelector('[data-t=blowNote]').textContent));
 click(p,p.$('toggle'));assert(p.run('smoke&&smoke.soft'),'reduced motion: a soft haze instead of rising smoke');
 p=await open({lang:'pt',landscape:true});
 assert.strictEqual(p.$('ok').textContent,'Pronto');
 assert(/Rita/.test([...p.$('grid').children].map(c=>c.textContent).join()));
 assert.strictEqual(p.$('motion').previousElementSibling.textContent,'Responder ao movimento');
 assert.strictEqual(p.$('blow').previousElementSibling.textContent,'Apagar soprando');
 assert.strictEqual(p.$('resetPos').textContent,'Redefinir posição');
 assert.strictEqual(p.$('custom').textContent,'Personalizar');assert(/Favoritos/.test(p.$('favs').textContent));
 assert(/nada é gravado/.test(p.w.document.querySelector('[data-t=blowNote]').textContent));
 assert.deepStrictEqual(p.errors,[]);

 // «Mi imagen»: Android saves the photo and calls onCustomBackdrop; it shows first, is chosen,
 // takes the framing sliders, survives a new visit, and removing it falls back to black.
 p=await open();
 p.run('onCustomBackdrop(1766000000000)');
 assert.strictEqual(p.run('prefs.bg'),'custom');assert.strictEqual(p.run('prefs.custom'),1766000000000);
 assert.strictEqual(p.$('grid').children.length,262);
 const mine=p.$('grid').firstElementChild;
 assert(/Mi imagen/.test(mine.textContent)&&mine.querySelector('.drop')&&!mine.querySelector('.fav'));
 assert(/\/custom\/custom\.jpg\?v=1766000000000/.test(p.$('art').style.backgroundImage),p.$('art').style.backgroundImage);
 assert(/Mi imagen/.test(p.$('currentName').textContent));
 change(p,p.$('sx'),'12');assert.strictEqual(p.run('prefs.sx'),12);
 p.$('ambName').value='Mía';click(p,p.$('ambSave'));
 const kept=Object.fromEntries(Object.keys(p.w.localStorage).map(k=>[k,p.w.localStorage.getItem(k)]));
 p=await open({storage:kept});
 assert.strictEqual(p.run('prefs.bg'),'custom','kept for the next visit');
 assert.strictEqual(p.$('grid').children.length,262);
 click(p,p.$('choose'));click(p,p.$('current'));
 const drop=p.$('grid').firstElementChild.querySelector('.drop');
 click(p,drop);assert(p.run('prefs.custom')>0&&drop.dataset.armed,'the first tap only arms');
 click(p,drop);
 assert.strictEqual(p.run('prefs.custom'),0);assert.strictEqual(p.run('prefs.bg'),'black');
 assert.strictEqual(p.$('grid').children.length,261);
 assert.strictEqual(p.run("prefs.ambiences.find(a=>a.name==='Mía').bg"),'black','ambiences that used it fall back to black');
 assert.strictEqual(JSON.parse(p.w.localStorage.getItem('oratory2')).bg,'black');
 assert.deepStrictEqual(p.errors,[]);

 // The native bridge only sees controls, never ambient track settings or audio data.
 assert(p.$('voiceOn').disabled);
 for(const lang of ['es','en','pt']){
  const voice=[];
  p=await open({lang,voice,mic:'allow'});
  assert(!p.$('voiceOn').checked&&!p.$('voiceOn').disabled);
  assert.deepStrictEqual(voice,[]);
  change(p,p.$('blow'),true);await settle(p.w);
  assert.strictEqual(p.mic.live(),1);
  change(p,p.$('musicOn'),true);change(p,p.$('candleOn'),true);
  change(p,p.$('voiceOn'),true);
  assert.strictEqual(p.mic.live(),0);assert(p.$('blow').disabled);
  p.w.voiceStatus('active');
  change(p,p.$('voiceGain'),5);
  assert.deepStrictEqual(voice,['start:2','gain:5']);
  assert(p.$('musicOn').checked&&p.$('candleOn').checked);
  change(p,p.$('voiceOn'),false);await settle(p.w);
  assert.strictEqual(p.mic.live(),1);assert.strictEqual(voice.at(-1),'stop');
  assert(p.$('musicOn').checked&&p.$('candleOn').checked);
  change(p,p.$('blow'),false);
  for(const status of ['headset','permission','granted','busy','unavailable']){
   change(p,p.$('voiceOn'),true);p.w.voiceStatus(status);
   assert(!p.$('voiceOn').checked&&!p.$('voiceMsg').hidden);
  }
  // Headphones without a microphone: the phone's own, only by choice; switching stops the voice.
  assert(!p.$('phoneMic').checked&&!p.$('phoneMic').disabled);
  change(p,p.$('phoneMic'),true);change(p,p.$('voiceOn'),true);
  assert.strictEqual(voice.at(-1),'start:5:phone');
  p.w.voiceStatus('delay');assert(p.$('voiceOn').checked&&!p.$('voiceMsg').hidden);
  change(p,p.$('phoneMic'),false);
  assert.strictEqual(voice.at(-1),'stop');assert(!p.$('voiceOn').checked);
  change(p,p.$('voiceOn'),true);p.w.voiceStatus('phones');
  assert(!p.$('voiceOn').checked&&!p.$('voiceMsg').hidden);
  change(p,p.$('voiceOn'),true);click(p,p.$('sound'));
  assert.strictEqual(voice.at(-1),'stop');assert(!p.$('voiceOn').checked&&!p.run('mixer.anyOn()'));
  change(p,p.$('voiceOn'),true);click(p,p.$('toggle'));
  assert(p.$('voiceOn').disabled&&!p.$('voiceOn').checked);
  click(p,p.$('toggle'));assert(!p.$('voiceOn').checked);
  change(p,p.$('voiceOn'),true);p.run('pauseOratory();wake()');p.w.voiceStatus('active');
  assert(!p.$('voiceOn').checked);assert.strictEqual(voice.at(-1),'stop');
  assert(!p.w.localStorage.getItem('oratory2').includes('voice'));
  assert.deepStrictEqual(p.errors,[]);
  p.w.close();
 }

 // «Apagar soplando» with a fake microphone: opened only while lit and in use, closed on pause,
 // and a sustained blow puts the candle out like the button does.
 p=await open({mic:'allow'});
 change(p,p.$('blow'),true);await settle(p.w);
 assert.strictEqual(p.mic.asked.length,1);
 assert.deepStrictEqual(p.mic.asked[0],{audio:{echoCancellation:false,noiseSuppression:false,autoGainControl:false}});
 assert.strictEqual(p.mic.live(),1);assert(JSON.parse(p.w.localStorage.getItem('oratory2')).blow);
 await new Promise(r=>p.w.setTimeout(r,400));
 assert(p.run('lit'),'a quiet room never puts it out');
 p.run('pauseOratory()');assert.strictEqual(p.mic.live(),0,'pause closes the microphone');
 p.run('wake()');await settle(p.w);assert.strictEqual(p.mic.live(),1,'coming back opens it again');
 Object.defineProperty(p.w.document,'hidden',{configurable:true,get:()=>true});
 p.w.document.dispatchEvent(new p.w.Event('visibilitychange'));
 assert.strictEqual(p.mic.live(),0,'a hidden page closes it');
 delete p.w.document.hidden;p.w.document.dispatchEvent(new p.w.Event('visibilitychange'));await settle(p.w);
 assert.strictEqual(p.mic.live(),1);
 p.mic.blow();
 await new Promise(r=>p.w.setTimeout(r,700));
 assert(!p.run('lit'),'a blow puts the candle out');
 assert.strictEqual(p.mic.live(),0,'and closes the microphone');
 assert(p.run('smoke!==null'),'with smoke');assert(/soplido/.test(p.$('notice').textContent));
 assert.strictEqual(p.$('toggle').textContent,'Encender');
 p.mic.quiet();click(p,p.$('toggle'));await settle(p.w);
 assert.strictEqual(p.mic.live(),1,'lit again, listening again');
 change(p,p.$('blow'),false);assert.strictEqual(p.mic.live(),0,'turning the option off closes it');
 assert.deepStrictEqual(p.errors,[]);
 // Refused: the option turns itself off and says why.
 p=await open({mic:'deny'});
 change(p,p.$('blow'),true);await settle(p.w);
 assert(!p.$('blow').checked&&!p.run('prefs.blow'));
 assert(!p.$('blowMsg').hidden&&/micrófono/.test(p.$('blowMsg').textContent));
 assert.strictEqual(JSON.parse(p.w.localStorage.getItem('oratory2')).blow,false);
 assert.deepStrictEqual(p.errors,[]);
 console.log('Oratory page checks passed');
 process.exit(0);
})().catch(e=>{console.error(e);process.exit(1)});
