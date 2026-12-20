const grid = document.querySelector('#listing-grid');
const filters = document.querySelector('#listing-filters');
const form = document.querySelector('#listing-form');
const notice = document.querySelector('#market-message');
const t = key => window.siteText(key);
let editing = null, favoriteIds = new Set(), currentRows = [], uploadedFiles = new Set();
const element = (tag, cls, text) => { const n = document.createElement(tag); if (cls) n.className = cls; if (text != null) n.textContent = text; return n; };
const money = (n, currency = 'KGS') => new Intl.NumberFormat(document.documentElement.lang, {style:'currency', currency, maximumFractionDigits:0}).format(n);
async function csrf() { return (await window.siteFetch('/api/v1/auth/csrf').then(r => r.json())).token; }
async function send(url, method, body) {
  const headers = {'X-XSRF-TOKEN': await csrf()};
  if (body && !(body instanceof FormData)) headers['Content-Type'] = 'application/json';
  const response = await window.siteFetch(url, {method, headers, body: body instanceof FormData ? body : body ? JSON.stringify(body) : undefined});
  if (!response.ok) throw new Error(response.status === 403 ? 'signInRequired' : 'operationFailed');
  return response.status === 204 || !response.headers.get('content-type')?.includes('json') ? null : response.json();
}
async function signedIn() { return (await window.siteFetch('/api/v1/auth/me').then(r => r.json())).authenticated; }
function showError(error) { notice.textContent = t(error.message === 'signInRequired' ? error.message : 'operationFailed'); }
function resetEditor() { editing = null; uploadedFiles.clear(); form.reset(); form.hidden = true; document.querySelector('#cancel-edit').hidden = true; document.querySelector('#listing-form-title').textContent = t('newListing'); document.querySelector('#listing-submit').textContent = t('submitListing'); }
function editListing(row) {
  uploadedFiles.clear(); editing = row.id; form.hidden = false;
  for (const key of ['modelName','year','mileageKm','price','city','description','imageUrl','engineCc','fuelType','transmission','drivetrain','vehicleCondition','bodyType']) form.elements[key].value = row[key] ?? '';
  document.querySelector('#cancel-edit').hidden = false; document.querySelector('#listing-form-title').textContent = t('editListing');
  document.querySelector('#listing-submit').textContent = t('saveChanges'); form.scrollIntoView({behavior:'smooth'});
}
function renderRows() {
  grid.replaceChildren(); document.querySelector('#listing-count').textContent = `${currentRows.length} · ${t('statusVERIFIED')}`;
  if (!currentRows.length) { grid.append(element('p','inventory-state',t('salesNoResults'))); return; }
  for (const row of currentRows) {
    const card = element('article','inventory-card listing-card sales-card');
    const photo = element('a','sales-card-photo'); photo.href = '/listing.html?id=' + encodeURIComponent(row.id);
    const image = row.photoUrls?.[0] || row.imageUrl;
    if (image) { const img=element('img','',null);img.src=image;img.alt=`${row.year} ${row.modelName}`;img.loading='lazy';photo.append(img); }
    else photo.append(element('span','sales-photo-empty',t('photoPending')));
    const imageCount=element('span','sales-photo-count',`${row.photoUrls?.length || (image?1:0)} ${t('salesPhotosShort')}`);photo.append(imageCount);
    const verified=element('span','sales-verified-chip','✓ '+t('salesVerified'));photo.append(verified);
    photo.setAttribute('aria-label', row.modelName);
    const body = element('div','inventory-card-body sales-card-body');
    body.append(element('p','sales-card-kicker',`${row.year}  /  ${row.city}`), element('h2','',row.modelName), element('p','sales-card-price',money(row.price,row.currency)));
    const specs=element('div','sales-card-specs');
    for(const value of [`${Number(row.mileageKm).toLocaleString()} ${t('mileageUnit')}`,row.engineCc?`${row.engineCc.toLocaleString()} cc`:null,t(row.fuelType?.toLowerCase()||'unknown'),t(row.transmission?.toLowerCase()||'unknown'),row.drivetrain==='MATIC'?'4MATIC':row.drivetrain])if(value)specs.append(element('span','',value));
    body.append(specs);
    const actions = element('div','listing-actions sales-card-actions'); const details = element('a','sales-detail-link',t('viewDetails')+' ↗'); details.href = photo.href;
    const favorite = element('button','sales-favorite',favoriteIds.has(row.id) ? '♥' : '♡'); favorite.type = 'button';favorite.setAttribute('aria-label',favoriteIds.has(row.id)?t('removeFavorite'):t('saveFavorite'));favorite.setAttribute('aria-pressed',String(favoriteIds.has(row.id)));
    favorite.addEventListener('click', async () => { try { const saved = favoriteIds.has(row.id); await send('/api/v1/favorites/listings/' + row.id, saved ? 'DELETE' : 'PUT'); saved ? favoriteIds.delete(row.id) : favoriteIds.add(row.id); renderRows(); loadFavoriteShelf(); } catch (e) { showError(e); } });
    actions.append(details, favorite); body.append(actions); card.append(photo,body); grid.append(card);
  }
}
async function loadFavoriteShelf(){
  const shelf=document.querySelector('#favorites-grid'),note=document.querySelector('#favorites-note');
  try{
    if(!await signedIn()){shelf.replaceChildren();return;}
    const ids=await window.siteFetch('/api/v1/favorites/listings').then(r=>r.ok?r.json():[]);
    favoriteIds=new Set(ids);const rows=(await Promise.all(ids.map(id=>window.siteFetch('/api/v1/listings/'+id).then(r=>r.ok?r.json():null).catch(()=>null)))).filter(Boolean);
    note.textContent=rows.length?`${rows.length} ${t('salesSavedVehicles')}`:t('salesNoFavorites');shelf.replaceChildren();
    for(const row of rows){const link=element('a','sales-favorite-saved');link.href='/listing.html?id='+encodeURIComponent(row.id);const image=row.photoUrls?.[0]||row.imageUrl;if(image){const img=element('img','');img.src=image;img.alt=row.modelName;img.loading='lazy';link.append(img);}link.append(element('span','',`${row.year} · ${row.modelName}`),element('strong','',money(row.price,row.currency)));shelf.append(link);}
  }catch{shelf.replaceChildren();}
}
async function loadRows() {
  if (!filters.reportValidity()) return;
  grid.replaceChildren(element('p','inventory-state',t('loading')));
  try { const params = new URLSearchParams(); for (const [k,v] of new FormData(filters)) if (v) params.set(k,v);
    const response = await window.siteFetch('/api/v1/listings?' + params); if (!response.ok) throw new Error();
    currentRows = await response.json(); renderRows();
  } catch { grid.replaceChildren(element('p','inventory-state',t('operationFailed'))); }
}
document.querySelector('#sales-reset').addEventListener('click',()=>{setTimeout(loadRows);});
const activeFilters=document.querySelector('#sales-active-filters');
filters.addEventListener('change',()=>{const labels=[...filters.querySelectorAll('input,select')].filter(x=>x.value&&x.name!=='sort').map(x=>x.value);activeFilters.textContent=labels.length?`${labels.length} ${t('salesFiltersActive')}`:'';});
document.querySelectorAll('[data-sales-collection]').forEach(link=>link.addEventListener('click',()=>{
  const mode=link.dataset.salesCollection;filters.reset();
  if(mode==='electric')filters.elements.fuelType.value='ELECTRIC';
  if(mode==='premium')filters.elements.sort.value='priceDesc';
  if(mode==='recent')filters.elements.sort.value='';
  if(mode==='luxury')filters.elements.sort.value='priceDesc';
  if(mode==='popular')filters.elements.sort.value='popular';
  loadRows();
}));
async function loadMine() {
  try {
    if (!await signedIn()) return;
    document.querySelector('#seller-panel').hidden=false;
    const profileForm=document.querySelector('#seller-profile-form');
    const profile=await window.siteFetch('/api/v1/seller-profile').then(r=>r.text()).then(text=>text?JSON.parse(text):null);
    if(profile)for(const key of ['city','biography','publicContact'])profileForm.elements[key].value=profile[key]||'';
    favoriteIds = new Set(await window.siteFetch('/api/v1/favorites/listings').then(r => r.json())); renderRows();
    const rows = await window.siteFetch('/api/v1/listings/mine').then(r => r.json());
    const panel = document.querySelector('#my-listings'); panel.hidden = false; panel.replaceChildren(element('h2','',t('myListings')));
    if (!rows.length) panel.append(element('p','',t('noListings')));
    for (const row of rows) {
      const line = element('article','inquiry-entry'); line.append(element('strong','',`${row.modelName} · ${t('status' + row.status)}`));
      if (!['ARCHIVED','SOLD'].includes(row.status)) {
        const edit = element('button','button',t('editListing')); edit.type = 'button'; edit.onclick = () => editListing(row);
        const remove = element('button','button',t('deleteListing')); remove.type = 'button'; remove.onclick = async () => { if (!confirm(t('removeConfirm'))) return; try { await send('/api/v1/listings/' + row.id,'DELETE'); notice.textContent=t('listingRemoved'); await Promise.all([loadRows(),loadMine()]); } catch(e) { showError(e); } };
        line.append(edit,remove);
      } panel.append(line);
    }
    const inbox = await window.siteFetch('/api/v1/marketplace/inquiries').then(r => r.json());
    const messages = document.querySelector('#my-inquiries'); messages.hidden = false; messages.replaceChildren(element('h2','',t('myInquiries')));
    if (!inbox.length) messages.append(element('p','',t('noInquiries')));
    for (const item of inbox) { const line = element('article','inquiry-entry'); line.append(element('strong','',`${item.modelName} · ${item.buyerName}`),element('p','',item.message)); const link=element('a','',item.buyerEmail);link.href='mailto:' + item.buyerEmail;line.append(link);messages.append(line); }
  } catch(e) { showError(e); }
}
document.querySelector('#seller-profile-form').onsubmit=async event=>{
  event.preventDefault();const form=event.currentTarget,status=form.querySelector('.form-message');
  try{await send('/api/v1/seller-profile','PUT',Object.fromEntries(new FormData(form)));status.textContent=t('profileSaved');}
  catch(error){status.textContent=t('operationFailed');}
};
async function startSelling(){
  if (!await signedIn()) {
    notice.replaceChildren(element('span','',t('signInRequired')));
    const next=encodeURIComponent('/marketplace.html#sell');
    const login=element('a','',t('sellSignIn'));login.href='/account.html?next='+next+'&mode=login';
    const register=element('a','',t('sellRegister'));register.href='/account.html?next='+next+'&mode=register';
    notice.append(' ',login,' ',register);return;
  }
  document.querySelector('#seller-panel').hidden=false;
  resetEditor();form.hidden=false;form.scrollIntoView({behavior:'smooth',block:'center'});form.elements.modelName.focus();
}
document.querySelector('#sell-button').onclick=startSelling;
document.querySelector('#cancel-edit').onclick = resetEditor;
form.onsubmit = async event => {
  event.preventDefault(); if (!form.reportValidity()) return;
  const data = Object.fromEntries(new FormData(form)); const files = [...form.elements.photos.files]; delete data.photos;
  if (files.length > 8) { notice.textContent=t('salesPhotoLimit'); return; }
  for (const key of ['year','mileageKm','price']) data[key] = Number(data[key]);
  data.engineCc = data.engineCc === '' ? null : Number(data.engineCc); data.imageUrl ||= null;
  try {
    const row = await send('/api/v1/listings' + (editing ? '/' + editing : ''), editing ? 'PUT' : 'POST', data);
    editing=row.id;
    for (const file of files) { const key=file.name+':'+file.size+':'+file.lastModified;if(uploadedFiles.has(key))continue;const upload = new FormData();upload.append('file',file);await send('/api/v1/listings/' + row.id + '/photos','POST',upload);uploadedFiles.add(key); }
    resetEditor(); notice.textContent=t('listingSaved'); await Promise.all([loadRows(),loadMine()]);
  } catch(e) { showError(e); }
};
let timer; filters.addEventListener('input',() => { clearTimeout(timer);timer=setTimeout(loadRows,250); }); filters.onsubmit=e=>{e.preventDefault();loadRows();};
document.addEventListener('site:messages',() => { renderRows(); if (editing) document.querySelector('#listing-form-title').textContent=t('editListing'); loadMine(); loadFavoriteShelf(); });
loadRows(); loadMine();
loadFavoriteShelf();
if(location.hash==='#sell')startSelling();
