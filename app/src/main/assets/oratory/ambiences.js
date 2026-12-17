// «Mis ambientes»: saved combinations of candle, backdrop, light and both sound channels.
// Choosing one is explicit, so it may switch on the channels it was saved with.
const ambList=$('amb'),ambName=$('ambName');
function ambDefault(){return tr('Ambiente ','Ambience ','Ambiente ')+(prefs.ambiences.length+1)}
function renderAmbiences(){
 ambList.textContent='';
 prefs.ambiences.forEach((a,i)=>{
  const li=document.createElement('li');
  const use=document.createElement('button');use.className='use';use.textContent=a.name;
  use.setAttribute('aria-label',tr('Activar ambiente: ','Use ambience: ','Ativar ambiente: ')+a.name);
  use.onclick=()=>activate(i);
  const del=document.createElement('button');del.className='del';del.textContent='×';
  const ask=tr('Borrar ambiente: ','Delete ambience: ','Apagar ambiente: ')+a.name;
  del.setAttribute('aria-label',ask);
  // Two taps, since the WebView shows no confirm dialog: the first arms, the second deletes.
  del.onclick=()=>{
   if(del.dataset.armed){
    prefs.ambiences.splice(i,1);commit();renderAmbiences();
    $('notice').textContent=tr('Ambiente borrado','Ambience deleted','Ambiente apagado');return;
   }
   del.dataset.armed='1';del.textContent=tr('Borrar','Delete','Apagar');del.style.width='auto';del.style.padding='0 14px';
   del.setAttribute('aria-label',tr('Toca otra vez para borrar: ','Tap again to delete: ','Toque de novo para apagar: ')+a.name);
   setTimeout(()=>{if(del.isConnected)renderAmbiences()},4000);
  };
  li.append(use,del);ambList.append(li);
 });
 ambName.placeholder=ambDefault();
 ambName.setAttribute('aria-label',tr('Nombre del ambiente','Ambience name','Nome do ambiente'));
 $('ambSave').setAttribute('aria-label',tr('Guardar el ambiente actual','Save the current ambience','Salvar o ambiente atual'));
}
function activate(i){
 const a=prefs.ambiences[i];if(!a)return;
 const {prefs:next,on}=M.apply(prefs,a);
 prefs=next;commit();showPrefs();
 mixer.set('candle',{track:prefs.candle.track,volume:prefs.candle.volume,on:on.candle});
 mixer.set('music',{track:prefs.music.track,volume:prefs.music.volume,on:on.music});
 $('warning').hidden=true;
 if(!lit){lit=true;spark=performance.now()}
 showSound();if(window.showCurrent)showCurrent();refresh();
 $('notice').textContent=tr('Ambiente activado: ','Ambience in use: ','Ambiente ativado: ')+a.name;
}
$('ambSave').onclick=()=>{
 readPrefs();
 const name=ambName.value.trim()||ambDefault();
 const a=M.pack(prefs,name,{candle:mixer.state.candle.on,music:mixer.state.music.on});
 prefs.candle={track:mixer.state.candle.track,volume:mixer.state.candle.volume};
 prefs.music={track:mixer.state.music.track,volume:mixer.state.music.volume};
 a.candle={...prefs.candle,on:a.candle.on};a.music={...prefs.music,on:a.music.on};
 prefs=M.addAmbience(prefs,a);commit();
 ambName.value='';renderAmbiences();
 $('notice').textContent=tr('Ambiente guardado: ','Ambience saved: ','Ambiente salvo: ')+name;
};
ambName.addEventListener('keydown',e=>{if(e.key==='Enter'){e.preventDefault();$('ambSave').click()}});
window.renderAmbiences=renderAmbiences;
renderAmbiences();
