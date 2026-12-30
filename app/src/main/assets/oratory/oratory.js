// Mi oratorio: the candle, the screen and the controls. Backdrops, ambiences and the timer
// live in backdrops.js, ambiences.js and silence.js; pure state in model.js; sound in audio.js.
const M=window.OratoryModel,A=window.OratoryAudio;
// The app serves its assets under /assets/, and this page lives in oratory/.
const CANDLES='../candles/';
const $=id=>document.getElementById(id);
const query=new URLSearchParams(location.search);
const lang=['es','en','pt'].includes(query.get('lang'))?query.get('lang'):'es';
const tr=(es,en,pt)=>lang==='en'?en:lang==='pt'?pt:es;
const T={
 ambient:['Ambiente','Settings','Ambiente'],done:['Listo','Done','Pronto'],
 keepOn:['Mantener la pantalla encendida','Keep the screen on','Manter a tela ligada'],
 keepOnNote:['También sin temporizador. Se apaga al pausar, terminar, apagar la vela o salir.','Also without a timer. It turns off when you pause, finish, put out the candle or leave.','Também sem temporizador. Desliga ao pausar, terminar, apagar a vela ou sair.'],
 candleTitle:['Vela','Candle','Vela'],candle:['Vela','Candle','Vela'],
 amber:['Ámbar','Amber','Âmbar'],ivory:['Marfil','Ivory','Marfim'],beeswax:['Cera de abeja','Beeswax','Cera de abelha'],ruby:['Votiva rubí','Ruby votive','Votiva rubi'],pillar:['Cirio blanco','White pillar','Círio branco'],
 paschal:['Cirio pascual','Paschal candle','Círio pascal'],blue:['Votiva azul','Blue votive','Votiva azul'],stick:['Candelero de bronce','Bronze candlestick','Castiçal de bronze'],clay:['Lámpara de barro','Clay oil lamp','Lamparina de barro'],crystal:['Cristal tallado','Cut crystal','Cristal lapidado'],
 flame:['Llama','Flame','Chama'],
 flameNatural:['Natural','Natural','Natural'],flameQuiet:['Recogida','Quiet','Recolhida'],flameBreath:['Respiración pausada','Slow breathing','Respiração lenta'],flameDance:['Danzante','Dancing','Dançante'],flameTall:['Viva','Tall','Viva'],flameSparks:['Chispeante','Sparkling','Faiscante'],
 flameNote:['Con «Respiración pausada», la llama crece cuatro segundos y baja seis: puedes orar a su ritmo.','With “Slow breathing” the flame rises for four seconds and falls for six: you can pray at its pace.','Com «Respiração lenta», a chama cresce por quatro segundos e baixa por seis: você pode orar no ritmo dela.'],
 moreCandle:['Más ajustes de la vela','More candle settings','Mais ajustes da vela'],
 light:['Luz','Light','Luz'],size:['Tamaño','Size','Tamanho'],air:['Brisa','Breeze','Brisa'],still:['Llama quieta','Still flame','Chama imóvel'],
 motion:['Responder al movimiento','Respond to motion','Responder ao movimento'],
 blow:['Apagar soplando','Blow to put out','Apagar soprando'],
 blowNote:['Usa el micrófono solo para detectar el soplido; no se graba nada.','Uses the microphone only to detect a blow; nothing is recorded.','Usa o microfone só para detectar o sopro; nada é gravado.'],
 resetPos:['Restablecer posición','Reset position','Redefinir posição'],
 favs:['Favoritos','Favourites','Favoritos'],custom:['Personalizar','Customize','Personalizar'],
 bgTitle:['Fondo','Backdrop','Fundo'],change:['Cambiar fondo','Change backdrop','Trocar fundo'],
 moreBg:['Ajustar el fondo','Adjust the backdrop','Ajustar o fundo'],
 dark:['Oscuridad','Darkness','Escuridão'],blur:['Desenfoque','Blur','Desfoque'],bright:['Brillo','Brightness','Brilho'],
 sx:['Encuadre horizontal','Horizontal framing','Enquadramento horizontal'],sy:['Encuadre vertical','Vertical framing','Enquadramento vertical'],
 protect:['Proteger rostros','Protect faces','Proteger rostos'],
 protectNote:['Mantiene a la figura principal por encima de la vela, en vertical y en horizontal.','Keeps the main figure clear of the candle, upright and sideways.','Mantém a figura principal acima da vela, na vertical e na horizontal.'],
 reframe:['Restablecer encuadre','Reset framing','Restaurar enquadramento'],
 voiceTitle:['Amplificador de voz','Voice amplifier','Amplificador de voz'],
 voiceHear:['Escuchar mi voz','Hear my voice','Ouvir minha voz'],
 voiceGain:['Ganancia','Gain','Ganho'],
 phoneMic:['Usar el micrófono del teléfono','Use the phone’s microphone','Usar o microfone do celular'],
 phoneNote:['Para auriculares sin micrófono. Deja el teléfono cerca y no lo uses con un altavoz: puede pitar.','For headphones without a microphone. Keep the phone close, and do not use it with a speaker: it can squeal.','Para fones sem microfone. Deixe o celular por perto e não use com uma caixa de som: pode apitar.'],
 voiceNote:['Usa auriculares y empieza con el volumen bajo. Tu voz se escucha en directo, sin guardarse ni enviarse. «Apagar soplando» se pausa mientras tanto.','Use headphones and start at low volume. Your voice plays live without being saved or sent. Blow detection pauses while you listen.','Use fones e comece com o volume baixo. Sua voz é reproduzida ao vivo, sem ser salva ou enviada. A detecção de sopro fica pausada.'],
 soundTitle:['Sonido','Sound','Som'],
 soundNote:['Cada visita empieza en silencio. Los dos sonidos pueden sonar juntos.','Every visit starts in silence. Both sounds can play together.','Cada visita começa em silêncio. Os dois sons podem tocar juntos.'],
 soundNoteApp:['Los dos sonidos pueden sonar juntos y siguen mientras usas la app.','Both sounds can play together, and they go on while you use the app.','Os dois sons podem tocar juntos e continuam enquanto você usa o app.'],
 soundResume:['En pausa · Continuar','Paused · Resume','Em pausa · Continuar'],
 miniTitle:['Vela fuera del oratorio','Candle outside the oratory','Vela fora do oratório'],
 mini:['Mostrar la vela en el encabezado','Show the candle in the header','Mostrar a vela no cabeçalho'],
 miniNote:['Te acompaña mientras hay sonido. Tócala para pausarlo, cambiarlo o apagarlo.','It stays with you while there is sound. Tap it to pause, change or turn it off.','Acompanha você enquanto há som. Toque nela para pausar, mudar ou desligar.'],
 company:['Al rezar','When praying','Ao rezar'],
 companyHeader:['Vela en el encabezado','Candle in the header','Vela no cabeçalho'],
 companyLight:['A la luz de la vela','By candlelight','À luz da vela'],
 companyNote:['A la luz de la vela, la pantalla queda en penumbra: solo la imagen, la vela y el texto.','By candlelight the screen darkens: only the image, the candle and the text.','À luz da vela, a tela fica na penumbra: só a imagem, a vela e o texto.'],
 candleSounds:['Sonidos de vela','Candle sounds','Sons de vela'],music:['Música de fondo','Background music','Música de fundo'],
 none:['Ninguno','None','Nenhum'],noneF:['Ninguna','None','Nenhuma'],
 trackCandle:['Vela encendida','Burning candle','Vela acesa'],trackEmbers:['Brasas suaves','Soft embers','Brasas suaves'],
 trackOrgan:['Órgano sereno','Serene organ','Órgão sereno'],trackDrone:['Bordón contemplativo','Contemplative drone','Bordão contemplativo'],trackPsalm:['Salmodia modal','Modal psalmody','Salmodia modal'],
 trackIncense:['Incienso','Incense','Incenso'],trackHarp:['El arpa del salmista','The psalmist’s harp','A harpa do salmista'],trackCloister:['Claustro','Cloister','Claustro'],trackBells:['Campanas lejanas','Distant bells','Sinos distantes'],trackLamp:['La lámpara del Sagrario','Sanctuary lamp','A lâmpada do Sacrário'],
 trackThanks:['Gracias, Señor','Thank you, Lord','Graças, Senhor'],trackGladness:['Alegría serena','Quiet joy','Alegria serena'],trackMorning:['Cántico de la mañana','Morning canticle','Cântico da manhã'],
 groupChant:['Canto gregoriano','Gregorian chant','Canto gregoriano'],groupStill:['Para contemplar','For contemplation','Para contemplar'],groupThanks:['Para dar gracias','For giving thanks','Para dar graças'],
 on:['Activado','On','Ativado'],volume:['Volumen','Volume','Volume'],
 ambTitle:['Mis ambientes','My ambiences','Meus ambientes'],
 ambNote:['Guarda juntos la vela, el fondo, la luz y los dos sonidos. Los favoritos, en cambio, solo marcan fondos.','Saves the candle, backdrop, light and both sounds together. Favourites only mark backdrops.','Guarda juntos a vela, o fundo, a luz e os dois sons. Os favoritos só marcam fundos.'],
 save:['Guardar','Save','Salvar'],credits:['Arte y créditos','Art and credits','Arte e créditos'],
 galleryTitle:['Elegir fondo','Choose a backdrop','Escolher fundo'],
 soundError:['No se pudo reproducir el sonido.','Unable to play sound.','Não foi possível reproduzir o som.'],
 soundOn:['Sonido activado','Sound on','Som ativado'],soundOff:['Silenciar','Mute','Silenciar'],sound:['Sonido','Sound','Som']
};
const t=k=>tr(...T[k]);
document.documentElement.lang=lang;
document.querySelectorAll('[data-t]').forEach(el=>{if(T[el.dataset.t])el[el.tagName==='OPTGROUP'?'label':'textContent']=t(el.dataset.t)});
const title=tr('Mi oratorio','My oratory','Meu oratório');
document.querySelector('#top span').textContent=$('optionsTitle').textContent=title;
document.title=title+' · Catholic1';
$('exit').setAttribute('aria-label',tr('Salir','Exit','Sair'));
$('swap').setAttribute('aria-label',tr('Cambiar vela','Change candle','Trocar vela'));
$('candleTrack').setAttribute('aria-label',t('candleSounds'));
$('musicTrack').setAttribute('aria-label',t('music'));
$('warning').textContent=t('soundError');
const reduced=query.get('still')==='true'||matchMedia('(prefers-reduced-motion: reduce)').matches;
// Preferences persist; backdrop ids are checked again once the catalog has loaded (backdrops.js).
// The app's own copy, if there is one, comes first: a restored backup may be newer than this page's storage.
let prefs=M.saved(query.get('saved'))?M.join(localStorage,query.get('saved'),M.LEGACY)||M.load(M.saved(query.get('saved')),null,M.LEGACY):M.load(localStorage,null,M.LEGACY);
// A backup brings no photo: «Mi imagen» exists only while its file (this is its time) is on this phone.
if(query.has('photo'))prefs.custom=Number(query.get('photo'))?prefs.custom||Number(query.get('photo')):0;
const LOOK_INPUTS=['light','size','air','still','dark','blur','bright','sx','sy','protect','keepOn','motion','blow'];
function showPrefs(){
 $('kind').selectedIndex=prefs.kind;$('flame').selectedIndex=prefs.flame;
 for(const id of LOOK_INPUTS){const el=$(id);if(el.type==='checkbox')el.checked=prefs[id];else el.value=prefs[id]}
 if(reduced)$('still').checked=true;
 $('motion').disabled=reduced||$('still').checked;
}
function readPrefs(){
 prefs.kind=$('kind').selectedIndex;prefs.flame=$('flame').selectedIndex;
 for(const id of LOOK_INPUTS){const el=$(id);prefs[id]=el.type==='checkbox'?el.checked:Number(el.value)}
 if(reduced)prefs.still=prefs.still&&!$('still').disabled;
}
function commit(){prefs=M.clean(prefs,window.backdropIds||null);M.save(localStorage,prefs);keepCopy()}
let copied='';
function keepCopy(){
 const json=JSON.stringify(prefs);
 if(window.OratoryStore&&json!==copied){copied=json;window.OratoryStore.postMessage(json)}
}
let lit=true,kind=0,ctx,seed,raf,hide;
const fire=$('fire').getContext('2d'),fumes=$('smoke').getContext('2d');
function gradient(g,colors){colors.forEach(([n,c])=>g.addColorStop(n,c));return g}
function horizontal(x,w,c){return gradient(ctx.createLinearGradient(x-w,0,x+w,0),c)}
function radial(x,y,r,c){return gradient(ctx.createRadialGradient(x,y,0,x,y,r),c)}
function ellipse(x,y,w,h,color){ctx.beginPath();ctx.ellipse(x,y,w,h,0,0,7);ctx.fillStyle=color;ctx.fill()}
function path(s,c){let p=new Path2D(s);ctx.fillStyle=c;ctx.fill(p);return p}
function line(s,c,w){ctx.lineCap='round';ctx.lineWidth=w;ctx.strokeStyle=c;ctx.stroke(new Path2D(s))}
// The candle itself is path-traced beforehand (tools/oratory_scene), so its wax, glass and metal take the light as real
// ones do. Three pictures: unlit, and lit by a flame that leans to each side; the living flame says how far each shows.
const F=window.OratoryFlame,WAX=['off','l','r'].map(v=>$('wax-'+v));
let dressed=-1;
function dress(){
 if(dressed===kind)return;
 dressed=kind;
 WAX.forEach((im,i)=>{im.src=candlePicture(kind,i)});
}
function candlePicture(k,i){return CANDLES+k+'-'+['off','l','r'][i]+'.webp'}
const {clamp,smooth,hash,noise}=F;
let gusts=[],spark=-10000;
function breeze(t){
 let v=0;
 for(const g of gusts){
  const dt=t-g.time;
  if(dt>0)v+=g.force*smooth(dt/.115)*Math.sin(10*dt)*Math.exp(-4.6*dt);
 }
 return 31*Math.tanh(v/31);
}
const buffer=document.createElement('canvas');
buffer.width=F.COLS;buffer.height=F.ROWS;
const pen=buffer.getContext('2d'),imageData=pen.createImageData(F.COLS,F.ROWS);
const words=new Uint32Array(imageData.data.buffer),ramp=F.light();
// What a lens adds round something this bright: light that falls off with the square of the distance, not a disc.
function bloom(x,y,size,reach,color,strength){
 const stops=[];
 for(let i=0;i<=10;i++){const d=i/10;stops.push([d,color+Math.round(255*strength*(1/(1+(d*reach/size)**2)-1/(1+(reach/size)**2))).toString(16).padStart(2,'0')])}
 ellipse(x,y,reach,reach,radial(x,y,reach,stops));
}
function frame(ms){
 const t=ms/1000,still=$('still').checked;
 if(!lit){WAX[1].style.opacity=WAX[2].style.opacity=0;$('cast').style.opacity=0;ctx=fire;ctx.setTransform(2,0,0,2,380,0);ctx.clearRect(-190,0,380,570);return}
 gusts=gusts.filter(g=>t-g.time<1.6);
 const f=F.burn(words,ramp,{t,style:prefs.flame,still,air:Number($('air').value)/100,lean:still?0:stepLean(ms),light:Number($('light').value)/100,
  rise:still?1:smooth((ms-spark)/490),tall:kind===0,breeze});
 const {h,center,brightness}=f;
 pen.putImageData(imageData,0,0);
 // The wax: the living flame decides how much light goes through it, and from which side.
 F.layers(brightness,center).forEach((a,i)=>{WAX[i+1].style.opacity=a.toFixed(3)});
 $('cast').style.opacity=(brightness*.95).toFixed(3);
 ctx=fire;ctx.setTransform(2,0,0,2,380,0);ctx.clearRect(-190,0,380,570);
 const cy=287-h*.47;
 ctx.save();
 ctx.globalCompositeOperation='lighter';
 ctx.globalAlpha=brightness;
 bloom(center,cy,62,188,'#ff9a3c',.52);
 ctx.save();ctx.translate(center,cy);ctx.scale(.62,1.12);bloom(0,0,22,82,'#ffb75a',.80);ctx.restore();
 motes(t,still,center,cy);
 ctx.restore();
 // A soft copy first, so its edge melts into the air as it does through a lens.
 ctx.globalAlpha=.55*brightness;ctx.filter='blur(3px)';ctx.drawImage(buffer,-52,135,104,152);ctx.filter='none';
 ctx.globalAlpha=1;
 wick(1);
 ctx.drawImage(buffer,-52,135,104,152);
 wick(.62);
 ctx.save();ctx.globalCompositeOperation='lighter';
 const glow=.8+.2*noise(t*3.1+20);
 ellipse(-3.2,266.4,4.6,4.6,radial(-3.2,266.4,4.6,[[0,'#ff7a22'+(Math.round(150*glow)).toString(16).padStart(2,'0')],[1,'#ff3c0000']]));
 ellipse(-3.2,266.2,1.25,1.5,'#ffbe6ad0');
 for(const s of f.sparks){
  ctx.globalAlpha=s.a;
  line('M'+(center+s.x)+' '+(294-s.y)+'l'+(-s.tx)+' '+s.ty,'#ffb347',1.1);
  ellipse(center+s.x,294-s.y,.95,.95,'#fff0c4');
 }
 ctx.restore();
}
// The charred cotton seen through the thin foot of the flame.
const WICK_PATH=new Path2D('M.8 295 Q.9 286 -.6 279 Q-2 273 -3.3 266');
function wick(alpha){
 ctx.save();ctx.globalAlpha=alpha;ctx.lineCap='round';ctx.lineWidth=2.7;ctx.strokeStyle='#1a0d08';ctx.stroke(WICK_PATH);
 ctx.globalAlpha=alpha*.55;ctx.lineWidth=.6;ctx.strokeStyle='#a4521f';ctx.translate(.8,0);ctx.stroke(WICK_PATH);ctx.restore();
}
// A few specks of dust that drift through the light and vanish outside it.
function motes(t,still,x,y){
 if(still)return;
 for(let i=0;i<11;i++){
  const life=13+5*hash(i*17),at=t/life+i*.37,n=Math.floor(at),p=at-n;
  const mx=150*hash(n*19+i*101)+16*noise(t*.21+i*9),my=60+130*hash(n*23+i*61)-46*p+9*noise(t*.17+i*31);
  const near=1/(1+((mx-x)**2+(my+90-y)**2)/4200);
  ellipse(mx,my+90,.55+.35*Math.abs(hash(i*7)),.55,'rgba(255,205,140,'+(.55*near*Math.sin(Math.PI*p)).toFixed(3)+')');
 }
}
let lastFrame=-Infinity;
// ?stats=1, for us: what each frame costs. The candle's pictures cost nothing here, only their opacity changes.
const stats=query.get('stats')==='1'&&(()=>{
 const el=document.body.appendChild(document.createElement('pre'));
 el.style.cssText='position:fixed;right:8px;top:64px;margin:0;font:12px monospace;color:#9f9;pointer-events:none';
 let work=0,wait=0,worst=0,n=0;
 return (ms,gap)=>{
  if(!Number.isFinite(gap))return;
  work+=ms;wait+=gap;worst=Math.max(worst,ms);
  if(++n<30)return;
  el.textContent=(1000*n/wait).toFixed(0)+' fps · '+(work/n).toFixed(2)+' ms · max '+worst.toFixed(1);work=wait=worst=n=0;
 };
})();
function animate(t){
 if(t-lastFrame>=1000/30-1){const from=stats&&performance.now();frame(t);if(stats)stats(performance.now()-from,t-lastFrame);lastFrame=t}
 if(lit&&!$('still').checked&&!document.hidden)raf=requestAnimationFrame(animate);
}
function refresh(){
 if($('still').checked||!lit)gusts=[];
 cancelAnimationFrame(raf);lastFrame=-Infinity;kind=Math.max(0,$('kind').selectedIndex);dress();animate($('still').checked?0:performance.now());
 if(window.paintBackdrop)paintBackdrop();
 $('lamp').style.transform='translateX(-50%) scale('+$('size').value/100+')';
 placeLamp(prefs.pos);
 $('flameNote').hidden=prefs.flame!==2||reduced||$('still').checked;
 if(window.paintCast)paintCast();
 $('motion').disabled=reduced||$('still').checked;
 $('toggle').textContent=lit?tr('Apagar','Extinguish','Apagar'):tr('Encender','Light','Acender');
 $('lamp').ariaLabel=$('toggle').textContent+tr(' vela',' candle',' vela');
 if(!lit||document.hidden)stopVoice();
 showVoice();
 if(mixer.app)mixer.setAudible(lit);
 else mixer.setAudible(lit&&!document.hidden,document.hidden,!document.hidden);
 if(window.syncAwake)syncAwake();
 syncSensors();
}
function wake(){
 document.body.classList.remove('rest');clearTimeout(hide);
 hide=setTimeout(()=>document.body.classList.add('rest'),3200);
 // Any touch, or Android resuming the activity, means the oratory is in use again.
 scenePaused=false;syncSensors();
 if(mic&&mic.ac&&mic.ac.state==='suspended')mic.ac.resume().catch(()=>{});
}
// Back closes the panel on top (the backdrop picker before the settings); with none open Android leaves.
window.oratoryBack=()=>{
 const open=[...document.querySelectorAll('dialog[open]')];
 if(!open.length)return false;
 open[open.length-1].close();return true;
};
$('choose').onclick=()=>$('options').showModal();
$('ok').onclick=()=>$('options').close();
$('options').onclose=wake;
$('options').addEventListener('input',e=>{
 if(!LOOK_INPUTS.includes(e.target.id)&&!['kind','flame'].includes(e.target.id))return;
 readPrefs();refresh();
});
$('options').addEventListener('change',e=>{if(LOOK_INPUTS.includes(e.target.id)||['kind','flame'].includes(e.target.id))commit()});
$('toggle').onclick=()=>{lit=!lit;if(lit){spark=performance.now();stopSmoke()}else startSmoke();refresh();wake()};
$('lamp').onclick=e=>{
 if(e.detail&&dragged)return;
 const x=e.offsetX/$('lamp').clientWidth-.5;
 if(!e.detail||x>-.19&&x<(kind===8?.45:.19)&&e.offsetY/$('lamp').clientHeight>.28)$('toggle').click();
};
const ARROWS={ArrowLeft:[-1,0],ArrowRight:[1,0],ArrowUp:[0,-1],ArrowDown:[0,1]};
$('lamp').onkeydown=e=>{
 if(['Enter',' '].includes(e.key)){e.preventDefault();$('toggle').click();return}
 const d=ARROWS[e.key];if(!d)return;
 // Arrow keys move the candle, as a finger does; Shift takes longer steps.
 e.preventDefault();
 const step=e.shiftKey?.1:.03,[x,y]=lampAnchor();
 prefs.pos=placeLamp([x/innerWidth+d[0]*step,y/innerHeight+d[1]*step]);commit();
};
let startX=null,lastX=null,dragged=false,press=null;
$('lamp').onpointerdown=e=>{
 startX=lastX=e.clientX;dragged=false;
 // A press on the candle itself may become a drag; elsewhere in the box it stays a breeze.
 const r=$('lamp').getBoundingClientRect(),fx=(e.clientX-r.left)/r.width,fy=(e.clientY-r.top)/r.height,V=M.visible(kind);
 press=fx>=V.x0&&fx<=V.x1&&fy>=V.y0&&fy<=V.y1?{id:e.pointerId,x:e.clientX,y:e.clientY,from:lampAnchor(),moving:false}:null;
 if(press)try{$('lamp').setPointerCapture(e.pointerId)}catch(_){}
};
function endPress(e){
 if(!press||(e&&e.pointerId!==press.id))return;
 if(press.moving){document.body.classList.remove('moving');commit()}
 press=null;
}
$('lamp').onpointerup=endPress;
$('lamp').onpointercancel=endPress;
$('lamp').onpointermove=e=>{
 if(press&&e.pointerId===press.id){
  const dx=e.clientX-press.x,dy=e.clientY-press.y;
  if(!press.moving&&M.isDrag(dx,dy)){press.moving=true;dragged=true;document.body.classList.add('moving')}
  if(press.moving){
   const [bx]=lampAnchor();
   prefs.pos=placeLamp([(press.from[0]+dx)/innerWidth,(press.from[1]+dy)/innerHeight]);
   if(window.paintCast)paintCast();
   // The flame lags behind the moving wick, then springs back.
   kickLean(lampAnchor()[0]-bx);
  }
  lastX=e.clientX;return;
 }
 if(!lit||$('still').checked)return;
 const dx=e.clientX-(lastX===null?e.clientX:lastX);lastX=e.clientX;
 if(e.buttons&&startX!==null&&Math.abs(e.clientX-startX)>6)dragged=true;
 const box=$('lamp').getBoundingClientRect();
 if(!dx||Math.abs(e.clientY-box.top-box.height*.42)>box.height*.23)return;
 gusts.push({time:performance.now()/1000,force:Math.max(-19,Math.min(19,dx*.64))});
 if(gusts.length>40)gusts.shift();
};
$('lamp').onpointerleave=()=>{lastX=null};
document.addEventListener('pointerdown',wake);
document.addEventListener('pointerup',()=>setTimeout(()=>{if($('controls').contains(document.activeElement))document.activeElement.blur()},100));
document.addEventListener('visibilitychange',refresh);
$('swap').onclick=()=>{$('kind').selectedIndex=(kind+1)%$('kind').length;readPrefs();commit();refresh();wake()};

// ── Moving the candle ────────────────────────────────────────────────────────────────────────
// prefs.pos holds the candle's centre and bottom as fractions of the screen (null: the layout's own
// place). It is clamped against the current screen each time, so it survives rotation.
function lampAnchor(){const r=$('lamp').getBoundingClientRect();return [r.left+r.width/2,r.bottom]}
function placeLamp(pos){
 const l=$('lamp');
 if(!pos){l.style.left='';l.style.bottom='';return null}
 const p=M.clampPos(pos,{vw:innerWidth,vh:innerHeight,w:l.offsetWidth,h:l.offsetHeight,s:Number($('size').value)/100,seen:M.visible(kind)});
 l.style.left=(p[0]*100).toFixed(3)+'%';l.style.bottom=((1-p[1])*100).toFixed(3)+'%';
 return p;
}
window.addEventListener('resize',()=>{placeLamp(prefs.pos);if(window.paintCast)paintCast()});
$('resetPos').onclick=()=>{prefs.pos=null;commit();placeLamp(null);$('notice').textContent=tr('Vela en su lugar','Candle back in place','Vela no lugar')};
$('lampHelp').textContent=tr('Arrastra la vela o usa las flechas para moverla.','Drag the candle, or use the arrow keys, to move it.','Arraste a vela ou use as setas para movê-la.');

// ── The flame answers the phone's movement ───────────────────────────────────────────────────
// devicemotion needs no permission in Android's WebView. The flame leans against the movement on a
// damped spring (model.js) and settles back. Off with «Llama quieta» or reduced motion.
let spring={x:0,v:0},leanAt=0,accelX=0,gravity=null,motionOn=false,scenePaused=false;
function stepLean(ms){
 const dt=leanAt?(ms-leanAt)/1000:0;leanAt=ms;
 spring=M.springStep(spring,motionOn?accelX:0,dt);
 return spring.x;
}
function kickLean(px){
 if($('still').checked||!px)return;
 const units=380/Math.max(1,$('lamp').getBoundingClientRect().width);
 spring.x=Math.max(-M.LEAN.max,Math.min(M.LEAN.max,spring.x-px*units*.5));
}
function onMotion(e){
 let ax,ay;const a=e.acceleration,g=e.accelerationIncludingGravity;
 if(a&&Number.isFinite(a.x)&&Number.isFinite(a.y)){ax=a.x;ay=a.y}
 else if(g&&Number.isFinite(g.x)&&Number.isFinite(g.y)){
  // Without linear acceleration, take away a slowly following estimate of gravity.
  gravity=gravity?[gravity[0]*.9+g.x*.1,gravity[1]*.9+g.y*.1]:[g.x,g.y];
  ax=g.x-gravity[0];ay=g.y-gravity[1];
 }else return;
 const angle=(screen.orientation&&screen.orientation.angle)||Number(window.orientation)||0;
 accelX=M.screenAxes(ax,ay,angle)[0];
}
function syncMotion(){
 const want=prefs.motion&&!reduced&&!$('still').checked&&!document.hidden&&!scenePaused&&(lit||!!smoke);
 if(want===motionOn)return;
 motionOn=want;
 if(want)window.addEventListener('devicemotion',onMotion);
 else{window.removeEventListener('devicemotion',onMotion);accelX=0;gravity=null}
}

// ── Smoke when the candle goes out ───────────────────────────────────────────────────────────
// Thin grey wisps rise from the wick, curl, widen and fade for about five seconds; then the loop
// stops. With reduced motion, a soft haze fades in place instead.
let smoke=null;
const SMOKE_MS=5200,HAZE_MS=1500,WICK=[-3.2,265];
function startSmoke(){
 stopSmoke();
 if(document.hidden)return;
 smoke={start:performance.now(),last:0,strands:[[],[]],made:0,soft:reduced};
 smoke.raf=requestAnimationFrame(smokeFrame);
 syncMotion();
}
function stopSmoke(){
 if(smoke)cancelAnimationFrame(smoke.raf);
 smoke=null;
 fumes.setTransform(1,0,0,1,0,0);fumes.clearRect(0,0,760,1140);
 syncMotion();
}
function smokeFrame(now){
 const s=smoke;if(!s)return;
 if(lit||document.hidden){stopSmoke();return}
 const age=Math.max(0,(now-s.start)/1000);
 ctx=fumes;ctx.setTransform(2,0,0,2,380,0);ctx.clearRect(-190,0,380,570);
 if(s.soft){
  if(age*1000>=HAZE_MS){stopSmoke();return}
  const a=.2*(1-age*1000/HAZE_MS);
  ellipse(WICK[0],WICK[1]-26,18,30,radial(WICK[0],WICK[1]-26,30,[[0,'rgba(196,196,204,'+a+')'],[1,'rgba(196,196,204,0)']]));
  s.raf=requestAnimationFrame(smokeFrame);return;
 }
 if(age*1000>=SMOKE_MS){stopSmoke();return}
 const dt=s.last?Math.min(.05,(now-s.last)/1000):0;s.last=now;
 const lean=$('still').checked?0:stepLean(now);
 // The wick keeps a dying ember for a moment.
 if(age<1.1){
  ctx.save();ctx.shadowColor='#ff4a00';ctx.shadowBlur=6*(1-age/1.1);
  ellipse(WICK[0],WICK[1]+1,1.3,1.1,'rgba(255,120,40,'+(.85*(1-age/1.1))+')');ctx.restore();
 }
 // Emission thins out over three seconds; each puff lives about two.
 const want=age<3?Math.floor(age*48):s.made;
 while(s.made<want){
  const te=s.made/48,strength=Math.exp(-te/1.3);
  s.strands.forEach((list,k)=>list.push({x:WICK[0]+(k?.6:-.3),y:WICK[1]-1,age:0,life:1.7+.7*Math.random(),
   phase:te*(k?2.6:2.1)+k*1.7,curl:(k?5:7)*(.7+.6*Math.random()),alpha:strength*(k?.22:.34)}));
  s.made++;
 }
 for(const list of s.strands){
  for(const p of list){
   p.age+=dt;
   p.y-=(18+28*p.age)*dt;
   p.x+=(Math.sin(p.phase+p.age*3.1)*p.curl*(.35+p.age)+lean*1.4+noise(p.phase+p.age)*3)*dt;
  }
  while(list.length&&list[0].age>=list[0].life)list.shift();
  ctx.lineCap='round';
  for(let i=1;i<list.length;i++){
   const p=list[i-1],q=list[i],fade=Math.pow(1-p.age/p.life,1.6);
   if(fade<=0)continue;
   ctx.strokeStyle='rgba(205,205,212,'+(p.alpha*fade).toFixed(3)+')';
   ctx.lineWidth=.7+p.age*4.2;
   ctx.beginPath();ctx.moveTo(p.x,p.y);ctx.lineTo(q.x,q.y);ctx.stroke();
  }
 }
 if(age>3&&s.strands.every(l=>l.length<2)){stopSmoke();return}
 s.raf=requestAnimationFrame(smokeFrame);
}

// ── Blowing the candle out ───────────────────────────────────────────────────────────────────
// Only with «Apagar soplando» on, the candle lit and the oratory in view. The microphone feeds an
// analyser on the phone; levels are read every 50 ms and nothing is recorded, kept or sent.
let mic=null,micGen=0;
const LOUD_BLOW={...M.BLOW,rms:M.BLOW.rms*2.5};
// Unlike the two ambient channels, monitoring is always opt-in and never saved.
let voiceOn=false,voiceState='off';
const voiceMessages={
 starting:tr('Conectando…','Connecting…','Conectando…'),
 active:tr('Te escuchas en los auriculares.','Your voice is playing in your headset.','Você se ouve nos fones.'),
 bluetooth:tr('Bluetooth activo. Puede haber retardo o bajar la calidad de la música.','Bluetooth active. You may hear a delay or lower music quality.','Bluetooth ativo. Pode haver atraso ou perda de qualidade na música.'),
 permission:tr('Permite el micrófono en Ajustes para usar tu voz.','Allow microphone access in Settings to hear your voice.','Permita o uso do microfone nos ajustes para ouvir sua voz.'),
 granted:tr('Permiso concedido. Activa el amplificador cuando quieras empezar.','Permission granted. Turn on the amplifier when ready.','Permissão concedida. Ative o amplificador quando quiser começar.'),
 switched:tr('Micrófono cambiado. Vuelve a activar «Escuchar mi voz».','Microphone changed. Turn on “Hear my voice” again.','Microfone alterado. Ative “Ouvir minha voz” de novo.'),
 busy:tr('El micrófono está ocupado.','The microphone is busy.','O microfone está ocupado.'),
 headset:tr('Conecta auriculares con micrófono o usa el del teléfono. Bluetooth requiere Android 12 o posterior y un perfil de llamadas.','Connect a headset with a mic, or use the phone’s. Bluetooth requires Android 12 or later and a call profile.','Conecte fones com microfone ou use o do celular. O Bluetooth exige Android 12 ou posterior e perfil de chamadas.'),
 delay:tr('Te escuchas por Bluetooth, con algo de retardo. Con cable es inmediato.','Your voice is playing over Bluetooth, with some delay. A cable avoids it.','Você se ouve por Bluetooth, com algum atraso. Com cabo é imediato.'),
 phones:tr('Conecta unos auriculares, con cable o Bluetooth.','Connect headphones, wired or Bluetooth.','Conecte fones, com cabo ou Bluetooth.'),
 unavailable:tr('El amplificador no está disponible en este dispositivo.','Voice monitoring is unavailable on this device.','O amplificador não está disponível neste aparelho.')
};
function showVoice(status=voiceState){
 voiceState=status;
 $('voiceOn').checked=voiceOn;
 $('voiceOn').disabled=!window.OratoryVoice||!lit;
 $('phoneMic').disabled=!window.OratoryVoice;
 $('blow').disabled=voiceOn;
 $('voiceMsg').textContent=!window.OratoryVoice?voiceMessages.unavailable:
  !lit?tr('Enciende la vela para empezar.','Light the candle to start.','Acenda a vela para começar.'):voiceMessages[status]||'';
 $('voiceMsg').hidden=!$('voiceMsg').textContent;
}
window.voiceStatus=status=>{
 if(status==='active'||status==='bluetooth'||status==='delay'){
  if(!voiceOn)return;
 }else voiceOn=false;
 showVoice(status);showSound();syncMic();
};
function stopVoice(){
 if(!voiceOn)return;
 voiceOn=false;window.OratoryVoice.postMessage('stop');
 showVoice('off');showSound();
}
// Changing the microphone while listening stops first, so sound never jumps to another device on its own.
$('phoneMic').onchange=()=>{const was=voiceOn;stopVoice();syncMic();if(was)showVoice('switched')};
$('voiceOn').onchange=()=>{
 if(!$('voiceOn').checked){stopVoice();syncMic();return}
 if(!lit||scenePaused||document.hidden||!window.OratoryVoice){showVoice('off');return}
 voiceOn=true;closeMic();showVoice('starting');showSound();
 window.OratoryVoice.postMessage('start:'+$('voiceGain').value+($('phoneMic').checked?':phone':''));
};
$('voiceGain').oninput=()=>{
 const level=$('voiceGain').value;
 $('voiceLevel').textContent=level+'×';
 $('voiceGain').setAttribute('aria-valuetext',level+'×');
 if(voiceOn)window.OratoryVoice.postMessage('gain:'+level);
};
showVoice('off');
const micWanted=()=>!voiceOn&&prefs.blow&&lit&&!document.hidden&&!scenePaused;
function syncMic(){if(micWanted()){if(!mic)openMic()}else if(mic)closeMic()}
function closeMic(){
 micGen++;
 if(mic&&mic.stream){
  clearInterval(mic.timer);
  for(const track of mic.stream.getTracks())track.stop();
  mic.ac.close().catch(()=>{});
 }
 mic=null;
}
function micFailed(){
 prefs.blow=false;$('blow').checked=false;commit();
 const msg=tr('No se pudo usar el micrófono. «Apagar soplando» queda desactivado.','The microphone is not available. «Blow to put out» is off.','Não foi possível usar o microfone. «Apagar soprando» foi desativado.');
 $('blowMsg').textContent=msg;$('blowMsg').hidden=false;
 $('warning').textContent=msg;$('warning').hidden=false;
 setTimeout(()=>{if($('warning').textContent===msg)$('warning').hidden=true},5000);
}
async function openMic(){
 const gen=++micGen;mic={gen};
 const media=navigator.mediaDevices;
 if(!media||!media.getUserMedia||!window.AudioContext){mic=null;micFailed();return}
 let stream;
 try{stream=await media.getUserMedia({audio:{echoCancellation:false,noiseSuppression:false,autoGainControl:false}})}
 catch(e){const refused=e&&(e.name==='NotAllowedError'||e.name==='SecurityError');if(gen===micGen){mic=null;micFailed()}else if(refused)micFailed();return}
 if(gen!==micGen||!micWanted()){
  for(const track of stream.getTracks())track.stop();
  if(gen===micGen)mic=null;
  return;
 }
 $('blowMsg').hidden=true;
 let ac,an;
 try{
  ac=new AudioContext();an=ac.createAnalyser();
  // 4096 points at 48 kHz resolve speech harmonics (about 12 Hz a bin), so voices read as tonal.
  an.fftSize=4096;an.smoothingTimeConstant=0;
  ac.createMediaStreamSource(stream).connect(an);
 }catch(e){
  for(const track of stream.getTracks())track.stop();
  if(ac)ac.close().catch(()=>{});
  mic=null;micFailed();return;
 }
 if(ac.state==='suspended')ac.resume().catch(()=>{});
 const time=new Float32Array(an.fftSize),freq=new Float32Array(an.frequencyBinCount);
 let state={};
 mic={gen,stream,ac,timer:setInterval(()=>{
  an.getFloatTimeDomainData(time);an.getFloatFrequencyData(freq);
  const f=M.audioFeatures(time,freq,ac.sampleRate,an.fftSize);f.dt=50;
  // Without echo cancellation the phone's own speaker reaches the microphone: while any sound
  // plays, only a much louder (closer) blow counts.
  state=M.blowStep(state,f,mixer.anyOn()?LOUD_BLOW:M.BLOW);
  if(state.blown&&lit){
   closeMic();
   $('notice').textContent=tr('Vela apagada con un soplido','Candle blown out','Vela apagada com um sopro');
   $('toggle').click();
  }
 },50)};
}
function syncSensors(){syncMotion();syncMic()}

function soundFailed(name){
 if(mixer.app)mixer.state[name].on=false;
 $('warning').textContent=t('soundError');$('warning').hidden=false;showSound();
}
window.soundFailed=soundFailed;
// Sound: two channels that never touch each other. In the app they go on when this page closes; in an
// old WebView (or a browser) they stop with it. Tracks and volumes persist; on/off does not,
// so the app always starts silent. «Mis ambientes» can switch channels on when chosen explicitly.
const mixer=window.OratorySound?A.createAppMixer(text=>window.OratorySound.postMessage(text)):A.createMixer({
 context:()=>new AudioContext(),
 fetch:file=>fetch(file).then(r=>{if(!r.ok)throw new Error(String(r.status));return r.arrayBuffer()}),
 onError:soundFailed
});
for(const name of ['candle','music']){
 Object.assign(mixer.state[name],prefs[name],{on:false});
 const [track,volume]=(mixer.app&&query.get(name)||'').split(':');
 if(A.TRACKS[track]){mixer.adopt(name,track,Number(volume));keepSound(name)}
}
if(mixer.app&&query.get('paused'))mixer.setPaused(true);
window.appSound=(candle,music,paused)=>{mixer.follow('candle',candle);mixer.follow('music',music);mixer.setPaused(paused);showSound()};
$('miniBox').hidden=!mixer.app;
$('mini').checked=query.get('mini')!=='0';
$('company').value=query.get('company')==='candlelight'?'candlelight':'header';
$('company').addEventListener('change',e=>{e.stopPropagation();window.OratorySound.postMessage('company:'+e.target.value)});
$('mini').addEventListener('change',e=>{e.stopPropagation();window.OratorySound.postMessage('mini:'+(e.target.checked?1:0))});
function showSound(){
 for(const name of ['candle','music']){
  const s=mixer.state[name];
  $(name+'Track').value=s.track;$(name+'On').checked=s.on&&s.track!=='none';$(name+'Volume').value=s.volume;
 }
 $('soundResume').hidden=!(mixer.app&&mixer.paused()&&(mixer.state.candle.on||mixer.state.music.on));
 const on=voiceOn||mixer.anyOn();
 $('sound').setAttribute('aria-pressed',String(on));
 $('sound').setAttribute('aria-label',on?t('soundOff'):t('sound'));
 $('sound').title=$('sound').getAttribute('aria-label');
}
$('soundResume').onclick=()=>{mixer.resume();showSound()};
function keepSound(name){prefs[name]={track:mixer.state[name].track,volume:mixer.state[name].volume};commit()}
if(mixer.app)document.querySelector('[data-t=soundNote]').textContent=t('soundNoteApp');
const FIRST={candle:'candle',music:'vidi'};
for(const name of ['candle','music']){
 $(name+'Track').addEventListener('change',e=>{
  const track=e.target.value;$('warning').hidden=true;
  mixer.set(name,{track,on:track!=='none'});keepSound(name);showSound();
 });
 $(name+'On').addEventListener('change',e=>{
  $('warning').hidden=true;
  const patch={on:e.target.checked};
  if(e.target.checked&&mixer.state[name].track==='none')patch.track=FIRST[name];
  mixer.set(name,patch);keepSound(name);showSound();
 });
 $(name+'Volume').addEventListener('input',e=>{e.stopPropagation();mixer.set(name,{volume:Number(e.target.value)})});
 $(name+'Volume').addEventListener('change',()=>keepSound(name));
}
// The quick button silences both channels, or brings back the ones that have a track.
$('sound').onclick=()=>{
 $('warning').hidden=true;
 if(voiceOn||mixer.anyOn()){stopVoice();syncMic();mixer.silenceAll(false)}
 else if(mixer.app&&mixer.paused())mixer.resume();
 else{
  let any=false;
  for(const name of ['candle','music'])if(mixer.state[name].track!=='none'){mixer.set(name,{on:true});any=true}
  if(!any){mixer.set('candle',{track:'candle',on:true});keepSound('candle')}
 }
 showSound();wake();
};
window.addEventListener('pagehide',()=>{stopVoice();if(!mixer.app){mixer.silenceAll(true);showSound()}closeMic()});
window.pauseOratory=()=>{stopVoice();if(!mixer.app)mixer.silenceAll(true);showSound();cancelAnimationFrame(raf);scenePaused=true;syncSensors()};

const credits=$('credits');
function credit(text,href,rest){
 const p=document.createElement('p');
 if(href){const a=document.createElement('a');a.href=href;a.textContent=text;p.append(a)}else p.append(text);
 if(rest)p.append(rest);
 credits.append(p);return p;
}
credits.append(Object.assign(document.createElement('p'),{id:'bgCredit'}));
credit(tr('Las diez velas y sus llamas son de Catholic1: modeladas e iluminadas por ordenador, sin fotografías de terceros.','The ten candles and their flames are by Catholic1: modelled and lit by computer, with no third-party photographs.','As dez velas e suas chamas são do Catholic1: modeladas e iluminadas por computador, sem fotografias de terceiros.'));
const chantCredit=credit('Vidi aquam · Sicut cervus','https://data.mendeley.com/datasets/8pfr827r8d/1',
 tr(' · Canto gregoriano tradicional',' · Traditional Gregorian chant',' · Canto gregoriano tradicional')+
 ' · Mediae Aetatis Sodalicium · Dir. Bruna Caruso · Vidi aquam — Francesca Provezza · Sicut cervus — Carla Cesari. ');
chantCredit.append("Dario D’Orazio, Anechoic recordings of Gregorian Choir, Mendeley Data, V1 (2019) · ",
 Object.assign(document.createElement('a'),{href:'https://creativecommons.org/licenses/by/4.0/',textContent:'CC BY 4.0'}),
 tr('. Catholic1 adaptó las grabaciones con recorte, ecualización, reverberación, ajuste de volumen, bucle y codificación Opus.',
    '. Catholic1 trimmed, equalized, reverberated, levelled, looped and encoded the recordings in Opus.',
    '. Catholic1 adaptou as gravações com corte, equalização, reverberação, ajuste de volume, repetição e codificação Opus.'));
credit(tr('Sonido de vela · ','Candle sound · ','Som de vela · '));
credits.lastChild.append(Object.assign(document.createElement('a'),{href:'https://pixabay.com/sound-effects/film-special-effects-звук-горячей-свечи-339825/',textContent:'Звук горячей свечи'}),' · 13-Lilianna · ',Object.assign(document.createElement('a'),{href:'https://pixabay.com/service/license-summary/',textContent:'Pixabay'}),tr('. Fundido cruzado de un segundo.','. One-second crossfade.','. Transição cruzada de um segundo.'));
credit(tr('«Brasas suaves» y toda la música de «Para contemplar» y «Para dar gracias» son piezas originales de Catholic1, compuestas y sintetizadas sin muestras ni grabaciones de terceros.','«Soft embers» and all the music under «For contemplation» and «For giving thanks» are original Catholic1 pieces, composed and synthesised without third-party samples or recordings.','«Brasas suaves» e toda a música de «Para contemplar» e «Para dar graças» são peças originais do Catholic1, compostas e sintetizadas sem amostras nem gravações de terceiros.'));
showPrefs();showSound();
if(reduced){$('still').checked=true;$('still').disabled=true;document.body.classList.add('reduced')}
kind=prefs.kind;dress();
Promise.all(WAX.map(im=>im.decode?im.decode().catch(()=>{}):0)).then(()=>{refresh();wake()});
