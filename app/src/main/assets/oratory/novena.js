// Explicit local correspondences. Never infer a patron from a substring or remote URL.
const patronArt = {
 'a-san-antonio-de-padua':'anthony_of_padua_priest',
 'a-san-benito-de-nursia':'benedict_of_nursia_abbot',
 'a-san-francisco-de-asis':'francis_of_assisi',
 'a-san-jose-obrero':'joseph_the_worker',
 'a-santa-josefina-bakhita':'josephine_bakhita_virgin',
 'a-santa-rita':'rita_of_cascia_religious',
 'a-santa-teresita-del-nino-jesus':'therese_of_the_child_jesus_and_the_holy_face_of_lisieux_virgin',
 'a-padre-pio':'pius_francesco_forgione_priest',
 'a-san-agustin':'augustine_of_hippo_bishop',
 'a-san-ignacio-de-loyola':'ignatius_of_loyola_priest',
 'a-san-juan-pablo-ii':'john_paul_ii_pope',
 'a-santa-catalina-de-alejandria':'catherine_of_alexandria_virgin',
 'a-santa-catalina-de-siena':'catherine_of_siena_virgin',
 'a-santa-clara-de-asis':'clare_of_assisi_virgin',
 'a-santa-faustina':'faustina_kowalska_virgin',
 'a-santa-lucia':'lucy_of_syracuse_virgin',
 'a-santa-maria-goretti':'maria_goretti_virgin',
 'a-santa-monica':'monica_of_hippo',
 'a-santo-tomas-becket':'thomas_becket_bishop',
 'a-santo-tomas-de-aquino':'thomas_aquinas_priest'
};
async function applyNovena(id){
 if(!id || !id.startsWith('novena-'))return;
 const key=id.slice(7);
 const existing=new Map([
  ['a-la-inmaculada-concepcion',2],['al-corazon-sagrado-de-jesus',3],
  ['a-san-jose',4],['de-30-dias-a-san-jose',4],
  ['de-los-siete-dolores-y-gozos-de-san-jose',4],['del-santo-manto-de-san-jose',4]
 ]);
 if(existing.has(key)){
  $('scene').selectedIndex=existing.get(key);
  return;
 }
 const asset=patronArt[key];
 if(typeof asset!=='string')return;
 try{
  const data=await fetch('../saints/images/credits.json').then(r=>r.json());
  const art=data.images.find(item=>item.id===asset && !item.referential);
  if(!art)return;
  const photo=new Image();
  photo.src='../saints/images/'+asset+'.jpg';
  await photo.decode();
  const name=tr('Imagen de la novena','Novena artwork','Imagem da novena');
  images.push({name,img:photo.src,pos:22});
  $('scene').add(new Option(name));
  if(!sceneChanged)$('scene').selectedIndex=images.length;
  const p=document.createElement('p'),a=document.createElement('a');
  a.href=art.url;a.textContent=art.title;
  p.append(a,art.author?' · '+art.author:'',' · '+art.license);
  $('credits').append(p);
 }catch{ /* Keep the preferred backdrop when local art is unavailable. */ }
}
