const detail = document.querySelector('#listing-detail');
const t = key => window.siteText(key);
const node = (tag, cls, text) => { const el = document.createElement(tag); if (cls) el.className=cls; if (text != null) el.textContent=text; return el; };
const id = new URLSearchParams(location.search).get('id');
const money = (n,currency) => new Intl.NumberFormat(document.documentElement.lang,{style:'currency',currency,maximumFractionDigits:0}).format(n);
async function submit(url, data) {
  const token=(await window.siteFetch('/api/v1/auth/csrf').then(r=>r.json())).token;
  const r=await window.siteFetch(url,{method:'POST',headers:{'Content-Type':'application/json','X-XSRF-TOKEN':token},body:JSON.stringify(data)});
  if (!r.ok) throw new Error();
}
function render(row) {
  detail.replaceChildren(); const title=node('h1','listing-detail-title',`${row.year} ${row.modelName}`); detail.append(title,node('p','verified-badge','✓ '+t('statusVERIFIED')));
  const topActions=node('div','sales-detail-actions');
  const favorite=node('button','sales-favorite',t('saveFavorite'));favorite.type='button';favorite.onclick=async()=>{try{const token=(await window.siteFetch('/api/v1/auth/csrf').then(r=>r.json())).token;const r=await window.siteFetch('/api/v1/favorites/listings/'+row.id,{method:favorite.dataset.saved==='true'?'DELETE':'PUT',headers:{'X-XSRF-TOKEN':token}});if(!r.ok)throw new Error();favorite.dataset.saved=String(favorite.dataset.saved!=='true');favorite.textContent=favorite.dataset.saved==='true'?t('removeFavorite'):t('saveFavorite');}catch{favorite.textContent=t('signInRequired');}};topActions.append(favorite);detail.append(topActions);
  const gallery=node('div','listing-gallery'); const photos=[...(row.photoUrls||[]),...(row.imageUrl?[row.imageUrl]:[])];
  for(const url of photos){const img=node('img','');img.src=url;img.alt=row.modelName;gallery.append(img);}
  if(!photos.length)gallery.append(node('p','inventory-state',t('photoPending'))); detail.append(gallery);
  detail.append(node('p','listing-price',money(row.price,row.currency)),node('p','',row.description));
  const specs=node('dl','listing-specs');
  for(const [label,value] of [['listingYear',row.year],['listingMileage',row.mileageKm],['listingEngine',row.engineCc ?? t('unknown')],['listingFuel',t(row.fuelType.toLowerCase())],['listingTransmission',t(row.transmission.toLowerCase())],['listingDrive',t(row.drivetrain.toLowerCase())],['salesCategory',t('sales'+row.bodyType?.charAt(0)+row.bodyType?.slice(1).toLowerCase())],['listingCondition',t(({NEW:'newVehicle',CERTIFIED_PRE_OWNED:'certified'}[row.vehicleCondition]||row.vehicleCondition.toLowerCase()))],['filterCity',row.city],['seller',row.sellerName]]) {
    specs.append(node('dt','',t(label)),node('dd','',String(value)));
  } detail.append(specs);
  window.siteFetch('/api/v1/sellers/'+row.sellerId).then(r=>r.ok?r.json():null).then(profile=>{
    if(!profile)return;const panel=node('section','detail-panel');panel.append(node('h2','',t('sellerProfile')),node('p','',profile.name+' · '+profile.city),node('p','',profile.biography));
    if(profile.publicContact)panel.append(node('p','',profile.publicContact));detail.append(panel);
  }).catch(()=>{});
  const calc=node('section','detail-panel');calc.append(node('h2','',t('calculator')));const label=node('label','',t('extraCosts'));const input=node('input');input.type='number';input.min='0';input.step='0.01';input.value='0';label.append(input);const total=node('p','listing-price');
  const update=()=>{total.textContent=input.checkValidity() && input.value!=='' ? t('estimatedTotal')+': '+money(Number(row.price)+Number(input.value),row.currency) : t('invalidInput');};input.oninput=update;update();calc.append(label,total);detail.append(calc);
  const contact=node('section','detail-panel');contact.append(node('h2','',t('contactSeller')));const form=node('form','inquiry-form');const msg=node('textarea');msg.required=true;msg.minLength=10;msg.maxLength=1200;msg.placeholder=t('sellerMessage');const label2=node('label','email-consent');const check=node('input');check.type='checkbox';check.required=true;label2.append(check,node('span','',t('shareEmail')));const button=node('button','button',t('sendInquiry'));button.type='submit';const status=node('p','form-message');status.setAttribute('role','status');form.append(msg,label2,button,status);
  form.onsubmit=async e=>{e.preventDefault();try{await submit('/api/v1/listings/'+row.id+'/inquiries',{message:msg.value,shareEmail:check.checked});status.textContent=t('inquirySent');form.reset();}catch{status.textContent=t('signInRequired')+' · '+t('operationFailed');}};contact.append(form);detail.append(contact);
  const related=node('section','sales-related');related.append(node('h2','',t('salesSimilar')));window.siteFetch('/api/v1/listings?city='+encodeURIComponent(row.city)).then(r=>r.ok?r.json():[]).then(rows=>{const grid=node('div','sales-related-grid');for(const other of rows.filter(item=>item.id!==row.id).slice(0,3)){const link=node('a','sales-related-card');link.href='/listing.html?id='+encodeURIComponent(other.id);const image=other.photoUrls?.[0]||other.imageUrl;if(image){const img=node('img','');img.src=image;img.alt=other.modelName;img.loading='lazy';link.append(img);}link.append(node('span','',`${other.year} · ${other.modelName}`),node('strong','',money(other.price,other.currency)));grid.append(link);}if(grid.childElementCount)related.append(grid);});detail.append(related);
  window.siteFetch('/api/v1/favorites/listings').then(r=>r.ok?r.json():[]).then(ids=>{if(ids.includes(row.id)){favorite.dataset.saved='true';favorite.textContent=t('removeFavorite');}}).catch(()=>{});
}
let listing;
async function load(){try{if(!id)throw new Error();const r=await window.siteFetch('/api/v1/listings/'+encodeURIComponent(id));if(!r.ok)throw new Error();listing=await r.json();render(listing);}catch{detail.textContent=t('operationFailed');}}
document.addEventListener('site:messages',()=>{if(listing)render(listing);});load();
