// The flame of «Mi oratorio»: a column of glowing gas whose tip remembers the air that moved its foot a moment
// before. No DOM here. The app draws the same one beside its prayers: ui/components/OratoryFlame.kt, same numbers.
(function(root){
 'use strict';
 // Ways of burning. h and w scale the flame, air how much a draught moves it and pace how fast; breath makes it
 // grow and shrink as someone at rest breathes, dance swings it and sparks throws a few.
 const STYLES=[
  {id:'natural',h:1,w:1,air:1,pace:1},
  {id:'quiet',h:.72,w:.94,air:.28,pace:.55},
  {id:'breath',h:.94,w:1,air:.34,pace:.6,breath:1},
  {id:'dance',h:1.03,w:.97,air:1.3,pace:1.12,dance:10},
  {id:'tall',h:1.27,w:1.09,air:1.12,pace:1.2},
  {id:'sparks',h:1.04,w:1.02,air:1.08,pace:1.05,sparks:6}
 ];
 const COLS=208,ROWS=304;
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
 // The light that reaches the eye from each height (rows) and distance from the axis (columns, 160 = the edge):
 // soot glowing by its temperature through the depth of the flame, a dark cone rich in wax vapour round the wick,
 // a blue cup below and a thin veil outside. A film's curve turns that light into colour, so the heart nearly whitens.
 function light(){
  const lut=new Uint8ClampedArray(256*256*4);
  for(let j=0;j<256;j++){
   const y=j/255;
   for(let i=0;i<256;i++){
    const r=i/160,k=(j*256+i)*4;
    const depth=Math.sqrt(Math.max(0,1-r*r)),shell=Math.exp(-(((r-.86)/.15)**2));
    const rise=smooth((y-.05)/.40),fall=1-.62*smooth((y-.55)/.45);
    const dark=1-.80*Math.exp(-(((y-.10)/.15)**2))*Math.exp(-((r/.62)**2));
    const veil=Math.exp(-(((r-.92)/.24)**2))*(r>.92?1:0);
    const heat=(2.5*depth*rise*fall+.42*shell*smooth((y-.03)/.2)*(1-.8*y))*dark+.20*veil*rise*(1-.5*y);
    const tip=smooth((1-y)/.10);
    const blue=.62*Math.exp(-(((y-.055)/.060)**2))*(.22+.78*shell)*smooth(y/.03)*(r<1.2?1:0);
    const red=(1-Math.exp(-heat*5.2))*tip+.16*blue,green=(1-Math.exp(-heat*2.15))*tip+.36*blue,cold=(1-Math.exp(-heat*.62))*tip+blue;
    const a=clamp(Math.max(red,green,cold));
    if(a<.004)continue;
    lut[k]=255*clamp(red/a);lut[k+1]=255*clamp(green/a);lut[k+2]=255*clamp(cold/a);lut[k+3]=255*a;
   }
  }
  return new Uint32Array(lut.buffer);
 }
 // Four seconds in and six out.
 function breathing(t){const p=(t/10)%1;return p<.4?smooth(p/.4):1-smooth((p-.4)/.6)}
 // Draws one moment into words (COLS×ROWS, two points a unit, the flame's foot on the last row but one) and says how
 // tall it is, where its middle leans and how bright it burns. breeze(t) is what a finger or a gust adds.
 function burn(words,ramp,o){
  const s=STYLES[o.style]||STYLES[0],still=!!o.still;
  const real=o.t,t=real*s.pace,air=still?0:o.air*s.air,rise=o.rise===undefined?1:o.rise,lean=o.lean||0;
  const breeze=o.breeze||(()=>0);
  const eddy=air*(.28+1.72*smooth((noise(t*.77+48)+.22)/1.12));
  const pressure=noise(t*2.2+66)*.66+noise(t*5.35+159)*.26+noise(t*12.8+900)*.08;
  const draft=breeze(real-.08);
  let pop=0;
  const sparks=[];
  if(s.sparks&&!still)for(let i=0;i<s.sparks;i++){
   const every=2.1+.47*i,at=real+i*1.37,n=Math.floor(at/every),age=at-n*every,life=.55+.35*Math.abs(hash(n*31+i*977));
   if(hash(n*57+i*331)<-.15)continue;
   pop+=.10*Math.exp(-age*16);
   if(age<life)sparks.push({x:5*hash(n*13+i*71)+(58*hash(n*7+i*191))*age,y:58+(170+40*hash(n*3+i*41))*age-70*age*age,
    tx:58*hash(n*7+i*191)*.035,ty:(170-140*age)*.035,a:(1-age/life)**1.5});
  }
  const lungs=s.breath&&!still?breathing(real)-.5:0;
  const energy=air*pressure+.19*eddy*noise(t*8+333);
  const h=Math.min(149,(((o.tall?105:88)+energy*13-eddy*3)*s.h*(1+.34*lungs)-Math.abs(draft)*.43-Math.abs(lean)*.3)*(.34+.66*rise));
  const radius=12.9*s.w*(1-energy*.086+.045*noise(t*4+105)*eddy)*(1+.10*lungs)*(.5+.5*rise);
  const brightness=clamp(o.light*(.94+energy*.11+.04*eddy*noise(t*9)+.20*lungs+pop))*(.22+.78*rise);
  words.fill(0);
  let center=0;
  for(let row=0;row<h*2;row++){
   const u=row/(h*2),time=t-.155*u;
   const sway=air*(10*noise(time*1.39+53)+4*noise(time*3.15+143))+(s.dance&&!still?s.dance*Math.sin(2*Math.PI*(real/3.4-.30*u))*Math.min(1,o.air*1.6):0);
   const ripple=eddy*(6*noise(time*5.3+92)+2*noise(time*12+58));
   const x=-1+u*(sway+breeze(real-.155*u))+u*u*(ripple+1.6)+lean*Math.pow(u,1.4);
   if(u<.59)center=x;
   // Broad at a quarter of its height, then drawn up to a point.
   const w=radius*1.24*Math.pow(1-u,.54)*(1-.34*smooth((u-.38)/.62))*Math.pow(smooth((u+.012)/.30),.27)*
    (1+.057*eddy*noise(time*9+106)+.032*noise(time*4+77)*air);
   if(w<.04)continue;
   const c=104+x*2,width=w*2,base=(302-row)*COLS;
   const level=Math.round(255*clamp(u+.02*eddy*noise(time*7+700)*Math.sin(u*Math.PI)))*256;
   // Clamped to the buffer's row, so a strong lean never spills into the next row.
   for(let k=Math.max(0,Math.floor(c-width*1.55)),end=Math.min(COLS-1,c+width*1.55);k<=end;k++){
    const f=Math.abs(k-c)/width;
    if(f<1.55)words[base+k]=ramp[level+Math.floor(160*f)];
   }
  }
  return {h,center,brightness,sparks};
 }
 // How far each of the candle's pictures shows (unlit below, lit from the left, lit from the right) for a flame this
 // bright whose middle leans this much.
 function layers(brightness,center){
  const b=clamp(brightness*1.12),m=smooth(.5+center/22),r=b*m;
  return [b*(1-m)/Math.max(.001,1-r),r];
 }
 const api={STYLES,COLS,ROWS,light,burn,layers,noise,smooth,hash,clamp};
 if(typeof module==='object'&&module.exports)module.exports=api;
 root.OratoryFlame=api;
})(typeof window==='object'?window:globalThis);
