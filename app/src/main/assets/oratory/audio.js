// Two independent sound channels: candle sounds and background music.
// Each channel has its own track, on/off and volume, its own gain node and its own source,
// so changing, muting or adjusting one never stops, restarts or re-levels the other.
// Nothing plays until the person turns a channel on; in an old WebView, Android pauses and exits silence both.
// Otherwise the app itself plays (createAppMixer), and the sound goes on in its other screens.
// Memory: a decoded buffer lives only while its channel needs it. A track the channel switched
// away from is kept KEEP_PREVIOUS, so going back and forth reuses it instead of decoding it again
// (the garbage of repeated decodes outlives them until the next collection). A silent channel lets
// its buffers go at once on pause, exit or a hidden page, and after RELEASE_AFTER otherwise. With
// every channel silent the audio context is suspended until the next sound.
(function(root){
 'use strict';
 // Where each loop sits in its file. The candle recording crossfades its last second into its
 // first (equal power); the pieces rendered by tools/render_oratory_music.py are exact periods.
 const TRACKS={
  candle:{file:'candle.mp3',offset:1.06,tail:.06,fade:1,power:true,gain:4},
  embers:{file:'sound/embers.mp3',offset:2,period:24,fade:.04,gain:2},
  // Stereo chants have a pre-rendered loop and codec guards. Avoid a second PCM copy.
  vidi:{file:'sound/vidi.ogg',prepared:true,gain:1.45},
  sicut:{file:'sound/sicut.ogg',prepared:true,gain:1.45},
  organ:{file:'sound/organ.mp3',offset:2,period:64,fade:.04,gain:2},
  drone:{file:'sound/drone.mp3',offset:2,period:48,fade:.04,gain:2},
  psalm:{file:'sound/psalm.mp3',offset:2,period:36.98,fade:.04,gain:2},
  // Exact circles too, by tools/oratory_scene/music.py: five to be still with and three in a major key to give thanks.
  // Their last half second goes down while the first, the same notes, comes up.
  incense:{file:'sound/incense.ogg',offset:2,period:93.133125,fade:.5,gain:2},
  harp:{file:'sound/harp.ogg',offset:2,period:86.292812,fade:.5,gain:2},
  cloister:{file:'sound/cloister.ogg',offset:2,period:116.90175,fade:.5,gain:2},
  bells:{file:'sound/bells.ogg',offset:2,period:103.929479,fade:.5,gain:2},
  lamp:{file:'sound/lamp.ogg',offset:2,period:82.384292,fade:.5,gain:2},
  thanks:{file:'sound/thanks.ogg',offset:2,period:84.264479,fade:.5,gain:2},
  gladness:{file:'sound/gladness.ogg',offset:2,period:70.533375,fade:.5,gain:2},
  morning:{file:'sound/morning.ogg',offset:2,period:88.094688,fade:.5,gain:2}
 };
 const RELEASE_AFTER=30000,KEEP_PREVIOUS=10000;
 const channelOf=track=>track==='candle'||track==='embers'?'candle':'music';
 function loopify(make,raw,spec){
  if(spec.prepared)return raw;
  const sr=raw.sampleRate,off=Math.round(spec.offset*sr),n=Math.max(2,Math.round(spec.fade*sr));
  const length=spec.period?Math.round(spec.period*sr):raw.length-off-Math.round(spec.tail*sr);
  const out=make(raw.numberOfChannels,length,sr);
  for(let c=0;c<raw.numberOfChannels;c++){
   const input=raw.getChannelData(c),o=out.getChannelData(c);
   o.set(input.subarray(off,off+length));
   for(let i=0;i<n;i++){
    const w=i/(n-1),a=spec.power?Math.cos(w*Math.PI/2):1-w,b=spec.power?Math.sin(w*Math.PI/2):w;
    o[length-n+i]=o[length-n+i]*a+input[off-n+i]*b;
   }
  }
  return out;
 }
 function createMixer(deps){
  const state={candle:{track:'candle',volume:60,on:false},music:{track:'none',volume:45,on:false}};
  const ch={candle:{gain:null,src:null,playing:null,rev:0,fading:new Set(),timer:null},
   music:{gain:null,src:null,playing:null,rev:0,fading:new Set(),timer:null}};
  const cache=new Map();
  const releaseAfter=deps.releaseAfter===undefined?RELEASE_AFTER:deps.releaseAfter;
  const keepPrevious=deps.keepPrevious===undefined?KEEP_PREVIOUS:deps.keepPrevious;
  const expiry=new Map();
  let ac=null,sleep=null;const audible={candle:false,music:false};
  const wants=name=>audible[name]&&state[name].on&&!!TRACKS[state[name].track];
  function level(name){
   const s=state[name],t=TRACKS[s.track];
   return t?t.gain*Math.pow(s.volume/100,1.5):0;
  }
  function setLevel(name){
   const c=ch[name];
   if(c.gain)c.gain.gain.setTargetAtTime(level(name),ac.currentTime,.05);
  }
  // The longer chant can occupy ~87 MiB decoded. Other tracks of the channel expire shortly.
  function current(track){
   clearTimeout(expiry.get(track));expiry.delete(track);
   for(const id of [...cache.keys()])if(id!==track&&channelOf(id)===channelOf(track)&&!expiry.has(id)){
    if(keepPrevious<=0)forget(id);
    else if(keepPrevious<Infinity)expiry.set(id,setTimeout(()=>forget(id),keepPrevious));
   }
  }
  function buffer(track){
   current(track);
   if(!cache.has(track)){
    const spec=TRACKS[track];
    const pending=deps.fetch(spec.file).then(bytes=>ac.decodeAudioData(bytes))
     .then(raw=>loopify((n,l,r)=>ac.createBuffer(n,l,r),raw,spec))
     .catch(err=>{if(cache.get(track)===pending)forget(track);throw err});
    cache.set(track,pending);
   }
   return cache.get(track);
  }
  function forget(id){clearTimeout(expiry.get(id));expiry.delete(id);cache.delete(id)}
  function cut(src,immediate){
   const t=ac.currentTime,{node,fade}=src;
   fade.gain.cancelScheduledValues(t);
   fade.gain.setValueAtTime(immediate?0:fade.gain.value,t);
   fade.gain.linearRampToValueAtTime(0,t+(immediate?.01:.6));
   // A second stop() replaces the first; very old WebViews threw instead, and the gain is 0 by then.
   try{node.stop(t+(immediate?.02:.65))}catch(e){}
  }
  function fadeOut(c,immediate){
   // A pause or exit also cuts any fade-out still under way on this channel.
   if(immediate)for(const src of c.fading)cut(src,true);
   if(!c.src)return;
   cut(c.src,immediate);c.fading.add(c.src);
   c.src=null;c.playing=null;
  }
  // Drops the buffers of a channel that is still silent, then lets the context sleep if
  // neither channel sounds.
  function release(name){
   const c=ch[name];
   clearTimeout(c.timer);c.timer=null;
   if(c.src||wants(name))return;
   for(const id of [...cache.keys()])if(channelOf(id)===name)forget(id);
   rest();
  }
  function hold(name){clearTimeout(ch[name].timer);ch[name].timer=null;clearTimeout(sleep);sleep=null}
  function letGo(name,immediate){
   hold(name);
   if(!(releaseAfter<Infinity))return;
   if(immediate||releaseAfter<=0)release(name);
   else ch[name].timer=setTimeout(()=>release(name),releaseAfter);
  }
  function rest(){
   // Waits past the longest fade (0.65 s) so the last sources end and disconnect first.
   clearTimeout(sleep);sleep=null;
   if(!ac||!ac.suspend||ch.candle.src||ch.music.src||wants('candle')||wants('music'))return;
   sleep=setTimeout(()=>{
    sleep=null;
    if(ch.candle.src||ch.music.src||wants('candle')||wants('music'))return;
    ac.suspend().catch(()=>{});
   },700);
  }
  async function sync(name,immediate){
   const s=state[name],c=ch[name],rev=++c.rev;
   const want=wants(name);
   if(!want){if(ac)fadeOut(c,immediate);letGo(name,immediate);return}
   hold(name);
   if(c.playing===s.track){current(s.track);setLevel(name);return}
   try{
    if(!ac)ac=deps.context();
    await ac.resume();
    if(rev!==c.rev)return;
    if(!c.gain){c.gain=ac.createGain();c.gain.gain.value=level(name);c.gain.connect(ac.destination)}
    // Serialize loads per channel. While decoding a long chant, discard superseded
    // selections before they allocate a buffer. The candle never waits for music.
    if(c.loading){
     await c.loading;
     if(rev!==c.rev)return;
    }
    const track=s.track,pending=buffer(track);
    c.loading=pending.then(()=>{},()=>{});
    let buf;
    try{buf=await pending}finally{c.loading=null}
    if(rev!==c.rev)return;
    fadeOut(c,false);
    const node=ac.createBufferSource(),fade=ac.createGain();
    node.buffer=buf;node.loop=true;fade.gain.value=0;
    node.connect(fade);fade.connect(c.gain);
    // Once stopped and ended, detach the source so its buffer is not kept by the graph.
    const src={node,fade};
    node.onended=()=>{c.fading.delete(src);try{node.disconnect();fade.disconnect()}catch(e){}};
    node.start();fade.gain.setTargetAtTime(1,ac.currentTime,.2);
    c.src=src;c.playing=track;setLevel(name);
   }catch(err){
    if(rev!==c.rev)return;
    s.on=false;if(ac)fadeOut(c,true);letGo(name,true);
    if(deps.onError)deps.onError(name,err);
   }
  }
  return {
   state,
   get:name=>({...state[name]}),
   // Changes one channel and syncs only that channel.
   set(name,patch){
    const s=state[name],before=s.track;
    for(const k of ['track','volume','on'])if(k in patch)s[k]=patch[k];
    if(!TRACKS[s.track])s.track='none';
    if(!('track' in patch)&&!('on' in patch)&&s.track===before&&ch[name].src){setLevel(name);return Promise.resolve()}
    return sync(name,false);
   },
   // The candle channel follows the lit candle; music follows visibility only.
   setAudible(on,immediate,music=on){audible.candle=!!on;audible.music=!!music;return Promise.all([sync('candle',immediate),sync('music',immediate)])},
   anyOn:()=>(state.candle.on&&state.candle.track!=='none')||(state.music.on&&state.music.track!=='none'),
   playing:name=>ch[name].playing,
   silenceAll(immediate){state.candle.on=false;state.music.on=false;return Promise.all([sync('candle',immediate),sync('music',immediate)])},
   loaded:track=>cache.get(track),
   // For checks: the audio context's state, or null before the first sound.
   audioState:()=>ac?ac.state:null
  };
 }
 // The same mixer kept by the app: the sound outlives this page. post() receives «channel:track:volume:0|1».
 function createAppMixer(post){
  const state={candle:{track:'candle',volume:60,on:false},music:{track:'none',volume:45,on:false}};
  const audible={candle:true,music:true},sent={},last={};
  let paused=false;
  function send(name){
   const s=state[name],on=s.on&&audible[name]&&!!TRACKS[s.track];
   const text=[name,s.track,s.volume,on?1:0].join(':');
   if((on||sent[name])&&text!==last[name])post(text);
   sent[name]=on;last[name]=text;
   return Promise.resolve();
  }
  const api={
   state,app:true,
   get:name=>({...state[name]}),
   set(name,patch){
    const s=state[name];
    for(const k of ['track','volume','on'])if(k in patch)s[k]=patch[k];
    if(!TRACKS[s.track])s.track='none';
    const done=send(name);
    if(patch.on)api.resume();
    return done;
   },
   setAudible(on){audible.candle=!!on;return send('candle')},
   anyOn:()=>!paused&&['candle','music'].some(name=>state[name].on&&state[name].track!=='none'),
   playing:name=>sent[name]&&!paused?state[name].track:null,
   silenceAll(){state.candle.on=false;state.music.on=false;return Promise.all([send('candle'),send('music')])},
   paused:()=>paused,
   resume(){if(paused){paused=false;post('resume')}},
   // What the app really plays. A channel is on or off there without this page having asked.
   follow(name,on){if(!!sent[name]===on)return;state[name].on=on;sent[name]=on;last[name]=''},
   setPaused(on){paused=on},
   // The app already plays these when the page opens.
   adopt(name,track,volume){Object.assign(state[name],{track,volume});api.follow(name,true)},
   loaded:()=>undefined,audioState:()=>null
  };
  return api;
 }
 const api={TRACKS,createAppMixer,RELEASE_AFTER,KEEP_PREVIOUS,loopify,createMixer};
 if(typeof module==='object'&&module.exports)module.exports=api;
 root.OratoryAudio=api;
})(typeof window==='object'?window:globalThis);
