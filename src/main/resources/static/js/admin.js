const t=key=>window.siteText(key), message=document.querySelector('#admin-message'), content=document.querySelector('#admin-content');
const el=(tag,cls,text)=>{const n=document.createElement(tag);if(cls)n.className=cls;if(text!=null)n.textContent=text;return n;};
async function request(path,method='GET',body) {
  const headers={};
  if(method!=='GET')headers['X-XSRF-TOKEN']=(await window.siteFetch('/api/v1/auth/csrf').then(r=>r.json())).token;
  if(body)headers['Content-Type']='application/json';
  const r=await window.siteFetch('/api/v1/admin/'+path,{method,headers,body:body?JSON.stringify(body):undefined});
  if(!r.ok)throw new Error();return r.status===204||!r.headers.get('content-type')?.includes('json')?null:r.json();
}
function action(label,fn){const b=el('button','button',t(label));b.type='button';b.onclick=async()=>{try{b.disabled=true;await fn();message.textContent='';await load();}catch{message.textContent=t('operationFailed');}finally{b.disabled=false;}};return b;}
function queue(selector,rows,kind){
  const root=document.querySelector(selector);root.replaceChildren();if(!rows.length){root.append(el('p','',t('emptyQueue')));return;}
  for(const row of rows){
    const card=el('article','review-card');card.append(el('h3','',kind==='listing'?row.year+' '+row.modelName:kind==='booking'?row.modelName+' · '+row.startDate+' – '+row.endDate:kind==='sharingBooking'?row.modelName+' · '+new Date(row.startAt).toLocaleString()+' – '+new Date(row.endAt).toLocaleString():row.modelName+' · '+row.rating+'/5 · '+row.authorName));
    card.append(el('p','review-comment',kind==='listing'?row.description:kind==='booking'||kind==='sharingBooking'?row.totalPrice+' '+row.currency+(row.pickupLocation?' · '+row.pickupLocation:''):row.comment));
    if(kind==='listing')for(const url of row.photoUrls||[]){const img=el('img','admin-photo');img.src=url;img.alt=row.modelName;card.append(img);}
    const actions=el('div','admin-actions');
    if(kind==='listing')actions.append(action('verify',()=>request('listings/'+row.id+'/verify','POST')),action('reject',()=>request('listings/'+row.id+'/reject','POST')));
    else if(kind==='booking')actions.append(action('confirmBooking',()=>request('rentals/bookings/'+row.id+'/confirm','POST')));
    else if(kind==='sharingBooking')actions.append(action('confirmBooking',()=>request('sharing/bookings/'+row.id+'/confirm','POST')),action('reject',()=>request('sharing/bookings/'+row.id+'/reject','POST')));
    else {const path=kind==='rentalReview'?'rental-reviews/':'reviews/';actions.append(action('publish',()=>request(path+row.id+'/publish','POST')),action('reject',()=>request(path+row.id+'/reject','POST')));}
    card.append(actions);root.append(card);
  }
}
function rentalRates(rows){
  const root=document.querySelector('#rental-rates');root.replaceChildren();
  for(const row of rows){const form=el('form','review-card');form.append(el('h3','',row.modelName));const fields=el('div','listing-fields');
    for(const [key,label] of [['daily','dailyRate'],['weekly','weeklyRate'],['monthly','monthlyRate'],['delivery','deliveryCost']]){const wrap=el('label','',t(label)),input=el('input');input.type='number';input.name=key;input.min=key==='delivery'?'0':'1';input.step='.01';input.required=true;input.value=row[key==='delivery'?'deliveryFee':key+'Rate'];wrap.append(input);fields.append(wrap);}
    const save=el('button','button',t('save'));save.type='submit';form.append(fields,save);
    form.onsubmit=async e=>{e.preventDefault();try{const data=Object.fromEntries(new FormData(form));for(const k in data)data[k]=Number(data[k]);await request('inventory/rentals/'+row.id+'/rates','PUT',data);message.textContent=t('save');await load();}catch{message.textContent=t('operationFailed');}};root.append(form);
  }
}
async function load(){
  try{
    const stats=await request('dashboard');content.hidden=false;
    const root=document.querySelector('#stats');root.replaceChildren();for(const [key,label] of [['verifiedListings','statListings'],['pendingListings','statPending'],['soldListings','statSold'],['rentalRequests','statBookings'],['confirmedBookings','statConfirmed']]){const item=el('article','stat-tile');item.append(el('strong','',stats[key]),el('span','',t(label)));root.append(item);}
    const [listings,rentalReviews,bookings,sharingBookings,rentals,all,users]=await Promise.all(['listings/pending','rental-reviews/pending','rentals/bookings/pending','sharing/bookings/pending','inventory/rentals','inventory/listings','inventory/users'].map(p=>request(p)));
    queue('#pending-listings',listings,'listing');queue('#pending-rental-reviews',rentalReviews,'rentalReview');queue('#pending-bookings',bookings,'booking');queue('#pending-sharing-bookings',sharingBookings,'sharingBooking');
    rentalRates(rentals);
    const sales=document.querySelector('#all-listings');sales.replaceChildren();for(const row of all){const card=el('article','review-card');card.append(el('h3','',row.modelName+' · '+t('status'+row.status)));if(row.status==='VERIFIED')card.append(action('markSold',()=>request('inventory/listings/'+row.id+'/sold','POST')));sales.append(card);}
    const people=document.querySelector('#users');people.replaceChildren();
    for(const user of users){
      const form=el('form','review-card'),name=el('input');name.name='displayName';name.value=user.displayName;name.required=true;name.maxLength=100;
      const label=el('label','',t('nameLabel'));label.append(name);const save=el('button','button',t('save'));save.type='submit';
      form.append(label,el('p','',user.role),save);
      form.onsubmit=async e=>{e.preventDefault();try{await request('inventory/users/'+user.id,'PUT',{displayName:name.value});await load();}catch{message.textContent=t('operationFailed');}};
      people.append(form);
    }
  }catch{content.hidden=true;message.textContent=t('adminRequired');}
}
document.addEventListener('site:messages',load);document.querySelector('#language-select').addEventListener('change',()=>{load();});load();
