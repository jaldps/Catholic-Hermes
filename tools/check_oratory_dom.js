// Wiring checks of Mi oratorio's page in jsdom (no real browser, canvas or sound): every control,
// the backdrop picker, favourites, «Mis ambientes», both sound channels, Back, the timer and the
// screen-on rule. It complements tools/check_oratory.py, which needs Chromium and takes screenshots.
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
 };
}
async function open(opts){
 opts=opts||{};
 const errors=[];
 const vc=new VirtualConsole();
 vc.on('jsdomError',e=>errors.push(e.message+' '+((e.detail&&e.detail.stack)||'').split('\n').slice(0,3).join(' / ')));
 const log=[];
 const dom=new JSDOM(html,{
  url:'http://127.0.0.1/assets/oratory/index.html?lang='+(opts.lang||'es')+(opts.still?'&still=true':''),
  runScripts:'dangerously',resources:new Disk(),pretendToBeVisual:true,virtualConsole:vc,
  beforeParse(window){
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
  }
 });
 const w=dom.window;
 await new Promise(r=>w.addEventListener('load',r));
 await settle(w);
 return {w,$:id=>w.document.getElementById(id),errors,log,run:code=>w.eval(code)};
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

 // Back closes the picker, then the settings, then lets Android leave.
 click(p,p.$('choose'));click(p,p.$('current'));
 assert(p.$('options').open&&p.$('gallery').open);
 assert.strictEqual(p.run('oratoryBack()'),true);assert(p.$('options').open&&!p.$('gallery').open);
 assert.strictEqual(p.run('oratoryBack()'),true);assert(!p.$('options').open);
 assert.strictEqual(p.run('oratoryBack()'),false);

 // Search, category chips, choosing Santa Rita and keeping her as a favourite.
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
 click(p,[...p.$('chips').children].find(b=>b.dataset.cat==='favs'));
 assert.strictEqual(visible(p).length,1);
 click(p,[...p.$('chips').children].find(b=>b.dataset.cat==='trinity'));
 assert.strictEqual(visible(p).length,4,'four Trinity backdrops');
 click(p,[...p.$('chips').children].find(b=>b.dataset.cat==='black'));
 assert.strictEqual(visible(p).length,1);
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
 p=await open({lang:'pt',landscape:true});
 assert.strictEqual(p.$('ok').textContent,'Pronto');
 assert(/Rita/.test([...p.$('grid').children].map(c=>c.textContent).join()));
 assert.deepStrictEqual(p.errors,[]);
 console.log('Oratory page checks passed');
 process.exit(0);
})().catch(e=>{console.error(e);process.exit(1)});
