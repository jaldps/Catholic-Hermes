// Foreground-only prayer time. No alarms, history, or changes to prayer progress.
// The screen stays on while a timer runs, or in free mode when «Mantener la pantalla encendida» is on;
// it is released on pause, at the end, when the candle goes out and when the oratory is left.
const clock=$('time'),minutes=$('minutes'),begin=$('begin'),cancel=$('cancel');
const quietTitle=tr('Tiempo de silencio','Time for silence','Tempo de silêncio');
$('quietTitle').textContent=quietTitle;
minutes.setAttribute('aria-label',quietTitle);
for(const n of [1,3,5,10,15,20,30])minutes.add(new Option(n+' min',n));
minutes.value='5';
cancel.textContent=tr('Terminar','End','Encerrar');
let remaining=0,deadline=0,interval=null;
let awakeNow=false;
function screenAwake(on){
 if(on===awakeNow)return;
 awakeNow=on;
 if(location.hostname==='oratory.invalid')location.href='oratory://awake?on='+(on?'1':'0');
}
function syncAwake(){
 screenAwake(!document.hidden&&lit&&(interval!==null||(prefs.keepOn&&!remaining)));
}
window.syncAwake=syncAwake;
function renderSession(){
 const running=interval!==null;
 minutes.hidden=remaining>0;
 cancel.hidden=!remaining;
 begin.textContent=running?tr('Pausar','Pause','Pausar'):remaining?
  tr('Continuar','Resume','Retomar'):tr('Empezar','Start','Começar');
 $('hint').textContent=remaining?
  tr('Al terminar, la vela se apagará en silencio.','The candle will go out quietly at the end.','Ao terminar, a vela se apagará em silêncio.'):
  tr('Elige unos minutos para estar con Dios. La vela se apagará al terminar.',
     'Choose a few minutes with God. The candle will go out at the end.',
     'Escolha alguns minutos para estar com Deus. A vela se apagará ao final.');
 clock.classList.toggle('running',running);
 clock.hidden=!remaining;
 if(remaining)renderTime();
 else $('quietTitle').textContent=quietTitle;
}
function tick(){
 remaining=Math.max(0,deadline-performance.now());
 if(!remaining){endSession(true);return}
 renderTime();
}
function renderTime(){
 const seconds=Math.ceil(remaining/1000);
 const stamp=Math.floor(seconds/60)+':'+String(seconds%60).padStart(2,'0');
 const prefix=interval===null?tr('En pausa','Paused','Em pausa')+' · ':'';
 clock.textContent=prefix+stamp;
 $('quietTitle').textContent=(prefix||quietTitle+' · ')+stamp;
}
function stopClock(){
 clearInterval(interval);interval=null;syncAwake();
}
function pauseSession(){
 if(interval===null)return;
 tick();
 if(!remaining)return;
 stopClock();renderSession();
}
// In the app the sound outlives this page, so the app is told when to end it.
function soundUntil(ms){if(mixer.app)window.OratorySound.postMessage('until:'+Math.round(ms))}
function endSession(finished){
 stopClock();soundUntil(0);remaining=0;renderSession();
 $('quietTitle').textContent=quietTitle;
 if(lit)$('toggle').click();
 mixer.silenceAll(false);showSound();
 if(finished){
  clock.textContent=tr('Tiempo cumplido','Time complete','Tempo concluído');
  $('notice').textContent=clock.textContent;
  clock.hidden=false;wake();
 }
}
begin.onclick=()=>{
 if(interval!==null){pauseSession();soundUntil(0);return}
 if(!lit)$('toggle').click();
 if(!remaining)remaining=Number(minutes.value)*60000;
 $('notice').textContent='';
 deadline=performance.now()+remaining;soundUntil(remaining);
 interval=setInterval(tick,250);tick();renderSession();
 $('options').close();syncAwake();
};
cancel.onclick=()=>{endSession(false);$('options').close()};
$('toggle').addEventListener('click',()=>{
 if(!lit&&interval!==null){pauseSession();soundUntil(0)}
 if(!remaining)clock.hidden=true;
});
$('choose').addEventListener('click',()=>{if(interval!==null)tick()});
document.addEventListener('visibilitychange',()=>{if(document.hidden)pauseSession()});
const pauseScene=window.pauseOratory;
// Android calls this on pause; it has already let the screen sleep, so only the record changes here.
window.pauseOratory=()=>{pauseSession();pauseScene();awakeNow=false};
// The time that was running when the oratory was left goes on.
if(mixer.app&&Number(query.get('until'))>0){remaining=Number(query.get('until'));begin.onclick()}
else renderSession();

const panel=$('options');
function scrollCue(){
 panel.classList.toggle('more',panel.scrollHeight-panel.scrollTop>panel.clientHeight+8);
}
panel.addEventListener('scroll',scrollCue);
$('choose').addEventListener('click',scrollCue);
window.addEventListener('resize',scrollCue);
