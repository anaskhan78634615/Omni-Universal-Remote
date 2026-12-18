const $=id=>document.getElementById(id);
const profiles={LG:['32LM636BPTB','43UR7500PSC','55UR7500PSC'],Samsung:['UA32T4340AKXXL','UA43CU7700KXXL'],Sony:['KD-43X75L','KD-55X80L']};
let saved=[];try{saved=JSON.parse(localStorage.getItem('omniTVs')||'[]');if(!Array.isArray(saved))saved=[];}catch(e){}let active=null;
const ready=typeof NativeRemote!=='undefined'&&NativeRemote.hasIr();$('hardware').textContent=ready?'Built-in IR detected':'No built-in IR detected (preview only)';
function options(el,items){el.replaceChildren(...items.map(v=>{const o=document.createElement('option');o.value=v;o.textContent=v;return o;}));}
options($('brand'),Object.keys(profiles));function models(){options($('model'),[...profiles[$('brand').value],'Other']);$('custom').hidden=true;}$('brand').onchange=models;models();$('model').onchange=()=>{$('custom').hidden=$('model').value!=='Other';};
function persist(){localStorage.setItem('omniTVs',JSON.stringify(saved));}
function render(){ $('saved').replaceChildren();saved.forEach((tv,i)=>{const row=document.createElement('div');row.className='row';const b=document.createElement('button');b.textContent=tv.brand+' · '+tv.model;b.onclick=()=>open(tv);const d=document.createElement('button');d.textContent='Remove';d.onclick=()=>{saved.splice(i,1);persist();render();};row.append(b,d);$('saved').append(row);});}
function open(tv){active=tv;$('manager').hidden=true;$('remote').hidden=false;$('tvBrand').textContent=tv.brand;$('tvModel').textContent=tv.model;$('playback').dataset.key='PLAY';$('playback').textContent='▶ Play';document.querySelectorAll('[data-key=OFF],[data-key=ON],[data-key=POWER]').forEach((b,i)=>{b.hidden=tv.brand!=='LG'&&i===1;b.dataset.key=tv.brand==='LG'?(i===0?'OFF':'ON'):'POWER';b.querySelector('span').textContent=tv.brand==='LG'?(i===0?'OFF':'ON'):'Power';});$('feedback').textContent='';}
$('manage').onclick=()=>{$('manager').hidden=false;$('remote').hidden=true;render();};
function transmit(profile,key){if(!ready)return 'Requires an Android device with built-in IR';try{return NativeRemote.command(profile,key);}catch(e){return 'IR transmission failed';}}
$('test').onclick=()=>{$('testResult').textContent=transmit($('brand').value,$('brand').value==='LG'?'ON':'POWER');};
$('save').onclick=()=>{const tv={brand:$('brand').value,model:$('model').value==='Other'?$('custom').value.trim():$('model').value};if(!tv.model){$('testResult').textContent='Enter model number';return;}if(!saved.some(s=>s.brand===tv.brand&&s.model===tv.model)){saved.push(tv);persist();}open(tv);};render();
for(const n of [1,2,3,4,5,6,7,8,9,0]){const b=document.createElement('button');b.textContent=n;b.dataset.key=n;$('numbers').append(b);}
function send(k){if(!active)return false;const result=transmit(active.brand,k);$('feedback').textContent=result;return result.startsWith('IR sent:');}
document.addEventListener('click',e=>{const b=e.target.closest('[data-key]');if(!b)return;const k=b.dataset.key;if(send(k)&&b.id==='playback'){b.dataset.key=k==='PLAY'?'PAUSE':'PLAY';b.textContent=k==='PLAY'?'Ⅱ Pause':'▶ Play';}});
$('keyboard').onclick=()=>{if(send('ENTER'))$('feedback').textContent='Select a TV search or text field first. OK may open its on-screen keyboard.';};
