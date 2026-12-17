const images=[
  {
    "name": "Santísima Trinidad",
    "author": "Didier Descouens",
    "license": "CC BY-SA 4.0",
    "url": "https://commons.wikimedia.org/wiki/File%3ATrinity_Chapel_Santi_Giovanni_e_Paolo_%28Venice%29_-_Painting_of_the_altarpiece%2C_The_Trinity_by_Leandro_da_Bassano.jpg",
    "pos": 24,
    "img": "../chaplets/images/santisima-trinidad-coronilla.jpg"
  },
  {
    "name": "Inmaculada Concepción",
    "author": "Jl FilpoC",
    "license": "CC BY-SA 4.0",
    "url": "https://commons.wikimedia.org/wiki/File:Inmaculada_Concepción,_la_Colosal_(Bartolomé_Esteban_Murillo).jpg",
    "pos": 20,
    "img": "../devotions/images/inmaculada_concepcion.jpg"
  },
  {
    "name": "Sagrado Corazón",
    "author": "Rodelar",
    "license": "CC BY-SA 4.0",
    "url": "https://commons.wikimedia.org/wiki/File:Sagrado_Corazón_de_Jesús,_Oviedo.jpg",
    "pos": 20,
    "img": "../devotions/images/sacred_heart_jesus.jpg"
  },
  {
    "name": "San José y el Niño",
    "author": "Guido Reni",
    "license": "Public domain",
    "url": "https://commons.wikimedia.org/wiki/File:Guido_Reni_-_Saint_Joseph_and_the_Christ_Child_-_Google_Art_Project.jpg",
    "pos": 26,
    "img": "../saints/images/joseph_spouse_of_mary.jpg"
  }
];
const $=id=>document.getElementById(id);
const query=new URLSearchParams(location.search);
const lang=query.get('lang')||'es';
const tr=(es,en,pt)=>lang==='en'?en:lang==='pt'?pt:es;
document.documentElement.lang=lang;
const title=tr('Mi oratorio','My oratory','Meu oratório');
document.querySelector('#top span').textContent=document.querySelector('h1').textContent=title;
document.title=title+' · Catholic1';
$('exit').setAttribute('aria-label',tr('Salir','Exit','Sair'));
$('swap').setAttribute('aria-label',tr('Cambiar vela','Change candle','Trocar vela'));
$('sound').setAttribute('aria-label',tr('Sonido de la vela','Candle sound','Som da vela'));
$('sound').title=$('sound').getAttribute('aria-label');
$('ok').textContent=tr('Listo','Done','Pronto');
$('choose').lastChild.textContent=tr('Ambiente','Settings','Ambiente');
$('warning').textContent=tr('No se pudo reproducir el sonido.','Unable to play sound.','Não foi possível reproduzir o som.');
document.querySelector('summary').textContent=tr('Arte y créditos','Art and credits','Arte e créditos');
if(lang!=='es'){
 const labels=tr([],['Candle','Backdrop','Darkness','Blur','Size','Light','Volume','Breeze','Still flame'],
 ['Vela','Fundo','Escuridão','Desfoque','Tamanho','Luz','Volume','Brisa','Chama imóvel']);
 document.querySelectorAll('label').forEach((label,i)=>label.firstChild.textContent=labels[i]);
 tr([],['Amber','Ivory','Beeswax','Ruby votive','White pillar'],
 ['Âmbar','Marfim','Cera de abelha','Votiva rubi','Círio branco']).forEach((name,i)=>$('kind').options[i].text=name);
 $('scene').options[0].text=tr('Negro','Black','Preto');
 tr([],['Holy Trinity','Immaculate Conception','Sacred Heart','St Joseph and the Child'],
 ['Santíssima Trindade','Imaculada Conceição','Sagrado Coração','São José e o Menino']).forEach((name,i)=>images[i].name=name);
}

images.forEach(i=>{
 $('scene').add(new Option(i.name));
 $('credits').innerHTML+='<p><a href="'+i.url+'">'+i.name+'</a> · '+i.author+' · '+i.license+'</p>';
});
$('credits').innerHTML+='<p>Wikimedia Commons · '+tr('Fondos con encuadre, luz y desenfoque ajustables. Las imágenes con licencia ','Backgrounds with adjustable lighting and blur. Images under ','Fundos com luz e desfoque ajustáveis. Imagens sob ')+'<a href="https://creativecommons.org/licenses/by-sa/4.0/">CC BY-SA 4.0</a>'+tr(' y sus adaptaciones conservan esa licencia.',' and their adaptations retain that license.',' e suas adaptações mantêm essa licença.')+'</p>';
let lit=true,kind=0,ctx,seed,raf,hide;
const wax=$('wax').getContext('2d'),fire=$('fire').getContext('2d');
function gradient(g,colors){colors.forEach(([n,c])=>g.addColorStop(n,c));return g}
function horizontal(x,w,c){return gradient(ctx.createLinearGradient(x-w,0,x+w,0),c)}
function radial(x,y,r,c){return gradient(ctx.createRadialGradient(x,y,0,x,y,r),c)}
function ellipse(x,y,w,h,color){ctx.beginPath();ctx.ellipse(x,y,w,h,0,0,7);ctx.fillStyle=color;ctx.fill()}
function path(s,c){let p=new Path2D(s);ctx.fillStyle=c;ctx.fill(p);return p}
function line(s,c,w){ctx.lineCap='round';ctx.lineWidth=w;ctx.strokeStyle=c;ctx.stroke(new Path2D(s))}
const candles=["foto153.jpg","foto53.jpg","foto217.jpg","foto329.jpg","foto149.jpg"].map(url=>{const im=new Image();im.src=url;return im});
const shapes=[
[480,819,.266,.266,
'M116 748 Q119 573 248 513 Q333 477 439 503 L502 567 Q516 578 546 574 Q580 575 617 599 Q705 543 784 614 Q848 673 830 782 L829 1444 H125 Z'],
[451,896,.39,.39,'M308 840 Q314 810 331 826 Q350 781 359 802 Q375 823 391 825 Q392 863 437 858 Q470 830 506 876 Q508 903 531 916 Q549 959 533 1090 Q524 1111 551 1105 Q574 1072 589 1159 Q608 1182 614 1305 Q670 1330 631 1373 L622 1420 H333 Q350 1207 322 1083 Q304 1045 315 987 Z'],
[461,351,.605,.51,'M390 320 Q391 310 414 317 Q447 333 468 326 Q507 315 517 328 L530 354 L543 706 H407 Z'],
[470,406,.37,.261,'M126 272 C130 -40 792 -56 810 264 L751 474 Q686 665 465 656 Q245 656 184 470 Z'],
[470,675,.21,.285,'M138 681 C135 421 800 399 809 683 L785 1382 H150 Z']
];
function drawWax(){
 const im=candles[kind],[x,y,sx,sy,path]=shapes[kind];
 ctx=wax;ctx.setTransform(2,0,0,2,380,0);ctx.clearRect(-190,0,380,570);
 if(!im.naturalWidth)return;
 ctx.save();ctx.translate(0,294);ctx.scale(sx,sy);ctx.translate(-x,-y);
 ctx.clip(new Path2D(path));ctx.drawImage(im,0,0);
 if(kind===0){
  // The rear lip passes behind the animated flame.
  ctx.save();ctx.beginPath();ctx.moveTo(423,485);ctx.lineTo(525,562);ctx.lineTo(528,798);ctx.lineTo(418,798);ctx.closePath();ctx.clip();
  ctx.drawImage(im,355,484,72,314,410,485,123,316);
  ctx.fillStyle=radial(478,659,160,[[0,'#ffb83bf0'],[1,'#ff910000']]);ctx.fillRect(410,480,120,337);
  ctx.restore();
 }else{
  const [a,b,w,h,src]=[[0],[418,828,60,80,353],[446,304,39,49,406],[452,140,120,340,332],[392,452,122,238,266]][kind];
  ctx.save();
  if(kind===3){
   ctx.beginPath();ctx.rect(451,102,380,373);ctx.clip();
   ctx.translate(451,0);ctx.scale(-1.1,1);ctx.translate(-451,0);ctx.drawImage(im,0,0);
  }else{ctx.translate(a,b);ctx.scale(-1,1);ctx.drawImage(im,src,b,w,h,-w,0,w,h);}ctx.restore();
  if(kind===3) {
   ctx.fillStyle=radial(473,408,148,[[0,'#ff9f38'],[.56,'#ff8a1dc0'],[1,'#ff701000']]);ctx.fillRect(300,240,350,330);
  }
 }
 ctx.restore();
 ctx.globalCompositeOperation='source-atop';
 if(!lit){
  ctx.fillStyle=radial(0,268,155,[[0,'#bbbcd637'],[1,'#20233500']]);
 }else{
  ctx.fillStyle=radial(0,284,kind===3?135:96,[[0,'#ffc14e41'],[.38,'#fead4400'],[1,kind===1?'#250f007a':'#250d002a']]);
 }
 ctx.fillRect(-190,0,380,570);ctx.globalCompositeOperation='source-over';
 if(kind===4){
  ctx.save();ctx.shadowColor='#6a3508';ctx.shadowBlur=3;
  ctx.fillStyle=gradient(ctx.createLinearGradient(-13,326,13,367),[[0,'#8b4a0e'],[.33,'#ffe498'],[.52,'#a1600b'],[.82,'#ffe090'],[1,'#85400c']]);
  ctx.fill(new Path2D('M-3 321H3L2 334L14 333V339L2 338L3 365H-3L-2 338L-14 339V333L-2 334Z'));ctx.restore();
 }
 ctx.globalCompositeOperation='destination-in';
 ctx.fillStyle=gradient(ctx.createLinearGradient(0,305,0,[458,479,473,406,466][kind]),[[0,'#000'],[.58,'#000c'],[1,'#0000']]);ctx.fillRect(-190,0,380,570);
 ctx.globalCompositeOperation='source-over';
 $('wax').style.filter=lit?'brightness(.91) blur(.38px)':'brightness(.32) saturate(.68)';
 line('M1 294 Q0 280 -3 273 Q-4 269 -2 266','#2c1711',3);
}
// Model a buoyant plume in cross sections. Hot gas reaching the tip
// remembers the air that moved it near the wick a fraction of a second ago.
const clamp=x=>Math.max(0,Math.min(1,x));
function smooth(x){x=clamp(x);return x*x*(3-2*x)}
function hash(x){
 x=Math.imul(x^(x>>>16),0x7feb352d);
 x=Math.imul(x^(x>>>15),0x846ca68b);
 return ((x^(x>>>16))>>>0)/2147483648-1;
}
function noise(t){
 const i=Math.floor(t),a=hash(i);
 return a+(hash(i+1)-a)*smooth(t-i);
}
let gusts=[],spark=-10000;
function breeze(t){
 let v=0;
 for(const g of gusts){
  const dt=t-g.time;
  if(dt>0)v+=g.force*smooth(dt/.115)*Math.sin(10*dt)*Math.exp(-4.6*dt);
 }
 return 31*Math.tanh(v/31);
}
// Precompute light integrated through the luminous shell, with a
// fuel-rich dark cone in the middle and a blue reaction zone below it.
const lut=new Uint8ClampedArray(256*256*4);
for(let j=0;j<256;j++){
 const y=j/255;
 for(let i=0;i<256;i++){
  const r=i/160, k=(j*256+i)*4;
  const shell=Math.exp(-((r-.84)**2)/.048);
  const edge=smooth((1.09-r)/.24);
  const depth=Math.sqrt(Math.max(0,1-r*r));
  const tip=smooth((1-y)/.112);
  const burning=smooth((y-.038)/.19);
  const core=smooth((y+.18*r*r-.139)/.186);
  const blue=Math.exp(-((y-.074)**2)/.0065)*(.16+.84*shell)*smooth(y/.06);
  const heat=burning*(.04+.96*core)*(depth+shell*.16)*tip;
  const amber=burning*(.13+core*.87)*(.25+shell*.75)*tip;
  const a=clamp(edge*(.56*blue+heat*3+amber*1.1));
  lut[k]=255*clamp(heat*4.2+amber*1.6+blue*.25);
  lut[k+1]=255*clamp(heat*1.17+amber*.30+blue*.48);
  lut[k+2]=255*clamp(heat**2.5*.90+amber*.11+blue*.93);
  lut[k+3]=255*a;
 }
}
const buffer=document.createElement('canvas');
buffer.width=208;buffer.height=304;
const pen=buffer.getContext('2d'),imageData=pen.createImageData(208,304);
const rgba=imageData.data,words=new Uint32Array(rgba.buffer),ramp=new Uint32Array(lut.buffer);
function frame(ms){
 ctx=fire;ctx.setTransform(2,0,0,2,380,0);ctx.clearRect(-190,0,380,570);
 if(!lit)return;
 const t=ms/1000,still=$('still').checked;
 const air=still?0:Number($('air').value)/100;
 gusts=gusts.filter(g=>t-g.time<1.6);
 const rise=still?1:smooth((ms-spark)/490);
 const eddy=air*(.28+1.72*smooth((noise(t*.77+48)+.22)/1.12));
 const pressure=noise(t*2.2+66)*.66+noise(t*5.35+159)*.26+noise(t*12.8+900)*.08;
 const draft=breeze(t-.08);
 const energy=air*pressure+.19*eddy*noise(t*8+333);
 const h=((kind?88:105)+energy*13-eddy*3-Math.abs(draft)*.43)*(.34+.66*rise);
 const radius=12.9*(1-energy*.086+.045*noise(t*4+105)*eddy)*(.5+.5*rise);
 const brightness=clamp(Number($('light').value)/100*(.94+energy*.11+.04*eddy*noise(t*9)))*(.22+.78*rise);
 words.fill(0);
 let center=0;
 for(let row=0;row<h*2;row++){
  const u=row/(h*2),time=t-.155*u;
  const sway=air*(10*noise(time*1.39+53)+4*noise(time*3.15+143));
  const ripple=eddy*(6*noise(time*5.3+92)+2*noise(time*12+58));
  const x=-1+u*(sway+breeze(time))+u*u*(ripple+1.6);
  if(u<.59)center=x;
  const w=radius*(1-u)**.82*smooth(u/.29)**.205*1.23*
    (1+.057*eddy*noise(time*9+106)+.032*noise(time*4+77)*air);
  if(w<.04)continue;
  const c=104+x*2, width=w*2, base=(302-row)*208;
  const level=Math.round(255*clamp(u+.012*eddy*noise(time*7+700)*Math.sin(u*Math.PI)))*256;
  for(let k=Math.floor(c-width*1.1);k<=c+width*1.1;k++){
   const f=Math.abs(k-c)/width;
   if(f<1.1)words[base+k]=ramp[level+Math.floor(160*f)];
  }
 }
 pen.putImageData(imageData,0,0);
 ctx.save();
 ctx.globalCompositeOperation='lighter';
 ctx.globalAlpha=brightness;
 const cy=286-h*.45;
 ellipse(center,cy,189,189,radial(center,cy,188,[[0,'#ffb851bf'],[.15,'#ff9d3041'],[.37,'#ff8c231b'],[.7,'#ff620408'],[1,'#fb460000']]));
 // Warm transmitted light and a moving reflection in the melt pool.
 const span=kind?74:94;
 ctx.fillStyle=radial(center*.9,285,span,[[0,'#ffa7425a'],[.52,'#fb8a121a'],[1,'#ff5e0000']]);
 if(kind===3){
  ctx.save();ctx.translate(center*.7,326);ctx.scale(1,2.3);
  ellipse(0,0,7,7,radial(0,0,7,[[0,'#fffde9'],[.43,'#ffdb77b0'],[1,'#ff8b0000']]));ctx.restore();
 }
 ctx.fillRect(-span,285-span,span*2,span*2);
 ctx.save();ctx.translate(center*1.12,298);ctx.scale(1,.16);ellipse(0,0,21,21,radial(0,0,21,[[0,'#fffdecdb'],[.45,'#ffdd836a'],[1,'#ff952100']]));ctx.restore();
 ctx.globalAlpha=brightness*.45;
 ctx.shadowColor='#ff9225';ctx.shadowBlur=15;ctx.drawImage(buffer,-52,135,104,152);ctx.shadowBlur=0;
 ctx.globalAlpha=brightness*.64;
 ctx.save();ctx.translate(center,cy);ctx.scale(.57,1);
 ellipse(0,0,h*.65,h*.65,radial(0,0,h*.65,[[0,'#ffb93daa'],[.53,'#ff820e38'],[1,'#ff660000']]));
 ctx.restore();ctx.restore();
 ctx.drawImage(buffer,-52,135,104,152);
 // Charred fibres, glowing tip and reflected light along the wick.
 ellipse(1,294,5,.95,'#97400a88');
 line('M1 294 Q0 280 -3 273 Q-4 269 -2 266','#251613',2.8);
 line('M1.8 293 Q1 282 -2 274','#86431d',.55);
 for(let j=0;j<10;j++){
  const x=.6-j*j*.028,y=292-j*1.85;
  line('M'+(x-1)+' '+y+'l1.8 -1.1','#c671364d',.45);
 }
 ctx.save();ctx.shadowColor='#ff4a00';ctx.shadowBlur=7;
 line('M-3.1 273 Q-4.4 269 -2 266','#e5480c',2.6);
 line('M-3.7 271 Q-3.7 267 -1.6 265.5','#ffab36',1.1);
 ellipse(-2.1,266,1.38,1.15,'#ffcb71');
 ctx.restore();
}
let lastFrame=-Infinity;
function animate(t){
 if(t-lastFrame>=1000/30-1){frame(t);lastFrame=t}
 if(lit&&!$('still').checked&&!document.hidden)raf=requestAnimationFrame(animate);
}
function refresh(){
 if($('still').checked||!lit)gusts=[];
 cancelAnimationFrame(raf);lastFrame=-Infinity;kind=$('kind').selectedIndex;drawWax();animate($('still').checked?0:performance.now());
 const image=images[$('scene').selectedIndex-1];
 document.body.classList.toggle('paint',!!image);
 $('lamp').style.transform='translateX(-50%) scale('+$('size').value/100+')';
 $('art').style.backgroundImage=image?'url('+image.img+')':'none';
 $('art').style.backgroundPosition='center '+(image?image.pos:0)+'%';
 $('art').style.opacity=(1-$('dark').value/100)*(lit?1:.42);
 $('art').style.filter='blur('+$('blur').value+'px)';
 $('toggle').textContent=lit?tr('Apagar','Extinguish','Apagar'):tr('Encender','Light','Acender');
 $('lamp').ariaLabel=$('toggle').textContent+tr(' vela',' candle',' vela');
}
function wake(){
 document.body.classList.remove('rest');clearTimeout(hide);
 hide=setTimeout(()=>document.body.classList.add('rest'),3200);
}
$('still').checked=matchMedia('(prefers-reduced-motion: reduce)').matches;
$('choose').onclick=()=>$('options').showModal();
$('ok').onclick=()=>$('options').close();
$('options').onclose=wake;
$('options').oninput=refresh;
$('toggle').onclick=()=>{lit=!lit;if(lit)spark=performance.now();refresh();wake()};
$('lamp').onclick=e=>{
 if(e.detail&&dragged)return;
 if(!e.detail||Math.abs(e.offsetX/$('lamp').clientWidth-.5)<.19&&e.offsetY/$('lamp').clientHeight>.28)$('toggle').click();
};
$('lamp').onkeydown=e=>{if(['Enter',' '].includes(e.key)){e.preventDefault();$('toggle').click()}};
let startX=null,lastX=null,dragged=false;
$('lamp').onpointerdown=e=>{startX=lastX=e.clientX;dragged=false};
$('lamp').onpointermove=e=>{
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
$('swap').onclick=()=>{$('kind').selectedIndex=(kind+1)%5;refresh();wake()};
$('scene').selectedIndex=2;
$('credits').innerHTML+='<p>'+tr('Texturas fotográficas de Wikimedia Commons, con encuadre, máscara y luz animada.','Wikimedia Commons photographs with cropping, masking and animated light.','Fotografias do Wikimedia Commons com recorte, máscara e luz animada.')+'</p><p><a href="https://commons.wikimedia.org/wiki/File:Kerze2.JPG">Kerze2.JPG</a> · Kintaiyo · <a href="https://creativecommons.org/licenses/by/3.0/">CC BY 3.0</a></p><p><a href="https://commons.wikimedia.org/wiki/File:Candle_-_Geekzilla.jpg">Candle - Geekzilla.jpg · Geekzilla (English Wikipedia)  </a> · <a href="https://creativecommons.org/licenses/by-sa/3.0/">CC BY-SA 3.0</a></p><p><a href="https://commons.wikimedia.org/wiki/File:Wax_candles_lit.jpg">Wax candles lit.jpg · Titus Tscharntke  </a> · '+tr('Dominio público según la ficha','Public domain per source','Domínio público conforme a fonte')+'  </p><p><a href="https://commons.wikimedia.org/wiki/File:Einzelnes_Opferlicht.JPG">Einzelnes Opferlicht.JPG · 3268zauber  </a> · <a href="https://creativecommons.org/licenses/by-sa/3.0/">CC BY-SA 3.0</a></p><p><a href="https://commons.wikimedia.org/wiki/File:Kerze_2007k.JPG">Kerze 2007k.JPG · Duftkerze  </a> · '+tr('Dominio público según la ficha','Public domain per source','Domínio público conforme a fonte')+'  </p><p>'+tr('Las adaptaciones de las imágenes CC BY-SA se comparten con la misma licencia.','Adapted CC BY-SA images retain the same license.','As adaptações das imagens CC BY-SA mantêm a mesma licença.')+'</p>';
// Only visual preferences and volume persist. Each visit starts silent.
let sceneChanged=false;
$('scene').addEventListener('change',()=>{sceneChanged=true});
const prefs=['kind','scene','size','dark','blur','light','volume','air','still'];
function persist(){
 try{
  const values=JSON.parse(localStorage.getItem('oratory1')||'{}');
  for(const id of prefs){
   const el=$(id);
   if(el.disabled||(id==='scene' && query.has('novena')))continue;
   values[id]=el.options?el.selectedIndex:id==='still'?el.checked:el.value;
  }
  localStorage.setItem('oratory1',JSON.stringify(values));
 }catch{}
}
try{
 const saved=JSON.parse(localStorage.getItem('oratory1')||'{}');
 for(const id of prefs){
  const el=$(id);
  if(!(id in saved))continue;
  if(el.options){if(el.options[saved[id]])el.selectedIndex=saved[id]}
  else if(id==='still')el.checked=saved[id]===true;
  else el.value=saved[id];
 }
}catch{}
if(query.get('still')==='true'||matchMedia('(prefers-reduced-motion: reduce)').matches){
 $('still').checked=true;
 $('still').disabled=true;
 document.body.classList.add('reduced');
}
$('options').addEventListener('change',persist);
$('swap').addEventListener('click',persist);

Promise.all([applyNovena(query.get('novena')),...candles.map(im=>im.decode())]).then(()=>{refresh();wake()});
$('credits').innerHTML+='<p>'+tr('Sonido · ','Sound · ','Som · ')+'<a href="https://pixabay.com/sound-effects/film-special-effects-звук-горячей-свечи-339825/">Звук горячей свечи</a> · 13-Lilianna · <a href="https://pixabay.com/service/license-summary/">Pixabay</a>. '+tr('Fundido cruzado de un segundo.','One-second crossfade.','Transição cruzada de um segundo.')+'</p>';
const sound=$('sound'),volume=$('volume');
let ac, track, source, gain, enabled=false, revision=0;
function blend(raw){
 // One second of equal-power overlap per channel, skipping MP3 padding.
 const n=raw.sampleRate, margin=Math.round(.06*n), length=raw.length-2*margin-n;
 const buffer=ac.createBuffer(raw.numberOfChannels,length,n);
 for(let c=0;c<raw.numberOfChannels;c++){
  const input=raw.getChannelData(c), out=buffer.getChannelData(c);
  out.set(input.subarray(margin+n,margin+n+length));
  for(let i=0;i<n;i++){
   const angle=i/(n-1)*Math.PI/2;
   out[length-n+i]=out[length-n+i]*Math.cos(angle)+input[margin+i]*Math.sin(angle);
  }
 }
 return buffer;
}
function silence(immediate){
 if(!source)return;
 const t=ac.currentTime;
 gain.gain.cancelScheduledValues(t);
 gain.gain.setValueAtTime(immediate?0:gain.gain.value,t);
 gain.gain.linearRampToValueAtTime(0,t+.09);
 source.stop(t+(immediate?0:.1));
 source=null;
}
function level(){return 4*(volume.value/100)**1.5}
volume.oninput=e=>{
 e.stopPropagation();
 if(source)gain.gain.setTargetAtTime(level(),ac.currentTime,.04);
};
async function syncSound(immediate=false){
 const request=++revision;
 sound.setAttribute('aria-pressed',String(enabled));
 sound.title=enabled?tr('Silenciar vela','Mute candle','Silenciar vela'):sound.ariaLabel;
 if(!enabled||!lit||document.hidden){silence(immediate);return}
 if(source)return;
 try{
  if(!ac) ac=new AudioContext();
  await ac.resume();
  if(request!==revision)return;
  if(!track) track=fetch('candle.mp3').then(r=>r.arrayBuffer()).then(bytes=>ac.decodeAudioData(bytes)).then(blend);
  const buffer=await track;
  if(request!==revision)return;
  source=ac.createBufferSource();source.buffer=buffer;source.loop=true;
  gain=ac.createGain();gain.gain.value=0;
  source.connect(gain).connect(ac.destination);
  source.start();gain.gain.setTargetAtTime(level(),ac.currentTime,.08);
 }catch(err){
  if(request!==revision)return;
  enabled=false;track=null;syncSound(true);
  $('warning').hidden=false;
 }
}
sound.onclick=()=>{enabled=!enabled;$('warning').hidden=true;syncSound();wake()};
$('toggle').addEventListener('click',()=>syncSound());
document.addEventListener('visibilitychange',()=>syncSound(true));
window.addEventListener('pagehide',()=>{enabled=false;syncSound(true)});
window.pauseOratory=()=>{enabled=false;syncSound(true);cancelAnimationFrame(raf)};
