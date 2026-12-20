const copy={
 en:{eyebrow:'Your journey, your way',title:'A Mercedes for the moments ahead.',intro:'Choose one of three curated vehicles and request the dates that work for you. Rates are indicative; the rental team confirms availability and final terms.',bookings:'Your bookings',signInBookings:'Sign in to view your booking requests.',perDay:'per day',perWeek:'per week',perMonth:'per month',from:'Pick-up date',to:'Return date',request:'Request booking',requested:'Requested',confirmed:'Confirmed',cancel:'Cancel request',empty:'No rental vehicles are currently available.',sent:'Booking request submitted. The team will confirm availability.',failed:'Could not complete the request.',signin:'Sign in to book a vehicle.',total:'Estimated total',specs:'Vehicle details',conditions:'Rental conditions',contact:'Contact',photoPending:'A verified photograph of this custom conversion is not available.',availability:'Unavailable dates are checked when you submit your request.',unavailable:'These dates overlap an existing request or confirmed booking.'},
 ru:{eyebrow:'Ваше путешествие',title:'Mercedes для важных моментов.',intro:'Выберите один из трёх автомобилей и даты. Цены ориентировочные; команда подтвердит наличие и окончательные условия.',bookings:'Ваши бронирования',signInBookings:'Войдите, чтобы увидеть заявки.',perDay:'в день',perWeek:'в неделю',perMonth:'в месяц',from:'Дата получения',to:'Дата возврата',request:'Запросить бронирование',requested:'Запрошено',confirmed:'Подтверждено',cancel:'Отменить запрос',empty:'Сейчас нет доступных автомобилей.',sent:'Заявка отправлена. Команда подтвердит наличие.',failed:'Не удалось выполнить запрос.',signin:'Войдите, чтобы арендовать автомобиль.',total:'Ориентировочная сумма',specs:'Данные автомобиля',conditions:'Условия аренды',contact:'Контакт',photoPending:'Проверенная фотография этой индивидуальной переделки недоступна.',availability:'Недоступные даты проверяются при отправке заявки.',unavailable:'Даты пересекаются с другой заявкой или подтверждённым бронированием.'},
 ky:{eyebrow:'Сиздин сапарыңыз',title:'Маанилүү учурларга Mercedes.',intro:'Үч унаанын бирин жана даталарды тандаңыз. Баалар болжолдуу; ижара тобу жеткиликтүүлүктү жана акыркы шарттарды ырастайт.',bookings:'Брондоолоруңуз',signInBookings:'Өтүнүчтөрдү көрүү үчүн кириңиз.',perDay:'күнүнө',perWeek:'жумасына',perMonth:'айына',from:'Алуу күнү',to:'Кайтаруу күнү',request:'Брондоо өтүнүчү',requested:'Суранды',confirmed:'Ырасталды',cancel:'Өтүнүчтү жокко чыгаруу',empty:'Азыр ижарага унаа жок.',sent:'Өтүнүч жөнөтүлдү. Команда ырастайт.',failed:'Өтүнүч аткарылган жок.',signin:'Ижарага алуу үчүн кириңиз.',total:'Болжолдуу сумма',specs:'Унаа тууралуу',conditions:'Ижара шарттары',contact:'Байланыш',photoPending:'Бул жеке өзгөртүүнүн текшерилген сүрөтү жок.',availability:'Бош эмес даталар өтүнүч жөнөтүлгөндө текшерилет.',unavailable:'Даталар башка өтүнүч же ырасталган брондоо менен дал келет.'}
};
const tr=()=>copy[document.documentElement.lang]||copy.en,grid=document.querySelector('#rental-grid'),bookingList=document.querySelector('#booking-list');let vehicles=[];
const t=key=>window.siteText(key);
function localize(){const x=tr();document.querySelector('#rent-eyebrow').textContent=x.eyebrow;document.querySelector('#rent-title').textContent=x.title;document.querySelector('#rent-intro').textContent=x.intro;document.querySelector('#bookings-heading').textContent=x.bookings;}
const el=(tag,cls,text)=>{const node=document.createElement(tag);if(cls)node.className=cls;if(text!==undefined)node.textContent=text;return node;};
const money=(n,currency)=>`${Number(n).toLocaleString()} ${currency}`;
async function token(){return window.siteFetch('/api/v1/auth/csrf').then(r=>r.json()).then(v=>v.token);}
async function priceQuote(vehicle,days){let total=Math.floor(days/30)*Number(vehicle.monthlyRate),rest=days%30;total+=Math.floor(rest/7)*Number(vehicle.weeklyRate)+(rest%7)*Number(vehicle.dailyRate);return total;}
async function renderVehicles(){grid.replaceChildren();if(!vehicles.length){grid.append(el('p','inventory-state',tr().empty));return;}
 for(const vehicle of vehicles){
  const card=el('article','inventory-card listing-card rental-card'),photo=el('div','inventory-card-photo rental-photo');card.id='rental-'+vehicle.id;
  if(vehicle.imageUrl){photo.style.backgroundImage=`url("${vehicle.imageUrl}")`;photo.setAttribute('role','img');photo.setAttribute('aria-label',`${vehicle.modelName} ${vehicle.generation}`);}else{photo.classList.add('inventory-photo-missing');photo.textContent=tr().photoPending;}
  const body=el('div','inventory-card-body');body.append(el('p','inventory-card-category',`${vehicle.city} · ${vehicle.generation}`),el('h2','',vehicle.modelName),el('p','rental-edition-note',vehicle.editionNote));
  if(vehicle.imageCredit&&vehicle.imageSourceUrl){const credit=el('a','photo-credit',vehicle.imageCredit);credit.href=vehicle.imageSourceUrl;credit.target='_blank';credit.rel='noopener';body.append(credit);}
  const rates=el('div','rental-rates');rates.append(el('p','listing-price',`${money(vehicle.dailyRate,vehicle.currency)} ${tr().perDay}`),el('p','',`${money(vehicle.weeklyRate,vehicle.currency)} ${tr().perWeek}`),el('p','',`${money(vehicle.monthlyRate,vehicle.currency)} ${tr().perMonth}`));body.append(rates);
  const details=el('details','rental-details');details.append(el('summary','',tr().specs),el('p','',vehicle.specifications));const conditions=el('details','rental-details');conditions.append(el('summary','',tr().conditions),el('p','',vehicle.rentalConditions));const contact=el('p','rental-contact',`${tr().contact}: ${vehicle.contactInformation}`);body.append(details,conditions,contact);
  const form=el('form','rental-form');form.innerHTML='<label></label><input name="startDate" type="date" required><label></label><input name="endDate" type="date" required><p class="availability-note"></p><p class="rental-total"></p><button class="button account-submit" type="submit"></button><p class="form-message" aria-live="polite"></p>';
  const textLabels=form.querySelectorAll('label');textLabels[0].textContent=tr().from;textLabels[1].textContent=tr().to;form.querySelector('.availability-note').textContent=tr().availability;form.querySelector('button').textContent=tr().request;
  const start=form.elements.startDate,end=form.elements.endDate,today=new Date();today.setMinutes(today.getMinutes()-today.getTimezoneOffset());const min=today.toISOString().slice(0,10);start.min=min;end.min=min;
  const delivery=el('label','delivery-choice');const checkbox=el('input');checkbox.type='checkbox';delivery.append(checkbox,el('span','',`${t('delivery')} · ${money(vehicle.deliveryFee,vehicle.currency)}`));form.querySelector('.rental-total').before(delivery);
  const busy=await window.siteFetch(`/api/v1/rentals/vehicles/${vehicle.id}/unavailable`).then(r=>r.ok?r.json():[]).catch(()=>[]);
  const calendar=el('details','rental-details');calendar.append(el('summary','',t('unavailableDates')));body.append(calendar);
  mountCalendar(calendar,busy,start,end,updateTotal);
  function conflict(){if(!start.value||!end.value)return false;return busy.some(period=>start.value<period.endDate&&end.value>period.startDate);}
  async function updateTotal(){const days=(Date.parse(end.value)-Date.parse(start.value))/86400000;form.querySelector('.rental-total').textContent=days>0?`${tr().total}: ${money(await priceQuote(vehicle,days)+(checkbox.checked?Number(vehicle.deliveryFee):0),vehicle.currency)}`:'';if(conflict())form.querySelector('.form-message').textContent=tr().unavailable;else form.querySelector('.form-message').textContent='';}
  start.addEventListener('change',()=>{end.min=start.value||min;updateTotal();});end.addEventListener('change',updateTotal);checkbox.addEventListener('change',updateTotal);
  form.addEventListener('submit',async event=>{event.preventDefault();const status=form.querySelector('.form-message');if(conflict()){status.textContent=tr().unavailable;return;}try{const response=await window.siteFetch('/api/v1/rentals/bookings',{method:'POST',headers:{'Content-Type':'application/json','X-XSRF-TOKEN':await token()},body:JSON.stringify({vehicleId:vehicle.id,startDate:start.value,endDate:end.value,deliveryRequested:checkbox.checked})});if(response.status===403)throw new Error('signin');if(!response.ok)throw new Error();status.textContent=tr().sent;form.reset();updateTotal();await loadBookings();}catch(error){status.textContent=error.message==='signin'?tr().signin:tr().failed;}});
  body.append(form);card.append(photo,body);grid.append(card);loadReviews(vehicle,body);
 }
}
async function loadBookings(){try{const user=await window.siteFetch('/api/v1/auth/me').then(r=>r.json());if(!user.authenticated){bookingList.replaceChildren(el('p','',tr().signInBookings));return;}const response=await window.siteFetch('/api/v1/rentals/bookings');if(!response.ok)throw new Error();const rows=await response.json();bookingList.replaceChildren();if(!rows.length){bookingList.append(el('p','',tr().signInBookings));return;}for(const b of rows){const row=el('p','booking-row',`${b.modelName} · ${b.startDate} – ${b.endDate} · ${b.status} · ${money(b.totalPrice,b.currency)}`);if(b.status==='REQUESTED'){const button=el('button','booking-cancel',tr().cancel);button.type='button';button.addEventListener('click',async()=>{await window.siteFetch(`/api/v1/rentals/bookings/${b.id}`,{method:'DELETE',headers:{'X-XSRF-TOKEN':await token()}});loadBookings();});row.append(' ',button);}bookingList.append(row);}}catch{bookingList.replaceChildren(el('p','',tr().failed));}}
let linkedRentalShown=false;
async function init(){try{vehicles=await window.siteFetch('/api/v1/rentals/vehicles').then(r=>{if(!r.ok)throw new Error();return r.json();});await renderVehicles();if(!linkedRentalShown&&location.hash.startsWith('#rental-')){document.getElementById(location.hash.slice(1))?.scrollIntoView();linkedRentalShown=true;}}catch{grid.replaceChildren(el('p','inventory-state',tr().failed));}loadBookings();}
document.querySelector('#language-select').addEventListener('change',()=>{localize();init();});document.addEventListener('site:messages',()=>{localize();renderVehicles();});localize();init();
async function loadReviews(vehicle,body) {
 const section=el('details','rental-details');section.append(el('summary','',t('reviews')));const list=el('div');section.append(list);body.append(section);
 async function refresh(){
  const response=await window.siteFetch('/api/v1/rentals/vehicles/'+vehicle.id+'/reviews');if(!response.ok)throw new Error();
  const rows=await response.json();list.replaceChildren();
  if(!rows.length)list.append(el('p','',t('noReviews')));
  else {list.append(el('p','',t('rating')+': '+(rows.reduce((n,r)=>n+r.rating,0)/rows.length).toFixed(1)+' / 5'));
   for(const r of rows)list.append(el('p','','★'.repeat(r.rating)+' · '+r.authorName+' · '+new Date(r.createdAt).toLocaleDateString()+' — '+r.comment));}
 }
 const form=el('form','inquiry-form'),rating=el('select');rating.setAttribute('aria-label',t('rating'));
 for(let i=5;i>=1;i--)rating.add(new Option('★'.repeat(i),i));
 const comment=el('textarea');comment.required=true;comment.minLength=10;comment.maxLength=2000;comment.placeholder=t('reviewComment');
 const button=el('button','button',t('submitReview'));button.type='submit';const status=el('p','form-message');form.append(rating,comment,button,status);section.append(form);
 form.onsubmit=async e=>{e.preventDefault();try{
  const response=await window.siteFetch('/api/v1/rentals/vehicles/'+vehicle.id+'/reviews',{method:'POST',headers:{'Content-Type':'application/json','X-XSRF-TOKEN':await token()},body:JSON.stringify({rating:Number(rating.value),comment:comment.value})});
  if(!response.ok)throw new Error();status.textContent=t('reviewPending');form.reset();await refresh();
 }catch{status.textContent=t('operationFailed');}};
 try{await refresh();}catch{list.textContent=t('operationFailed');}
}
function mountCalendar(container,busy,start,end,updateTotal) {
 const now=new Date();let month=new Date(Date.UTC(now.getFullYear(),now.getMonth(),1));
 const root=el('div','availability-calendar');container.append(root);
 const iso=date=>date.toISOString().slice(0,10);
 function draw(){
  root.replaceChildren();const head=el('div','calendar-head');
  const prev=el('button','calendar-nav','‹'),next=el('button','calendar-nav','›');prev.type=next.type='button';
  prev.setAttribute('aria-label',t('previousMonth'));next.setAttribute('aria-label',t('nextMonth'));
  const title=el('strong','',new Intl.DateTimeFormat(document.documentElement.lang,{month:'long',year:'numeric',timeZone:'UTC'}).format(month));
  prev.onclick=()=>{month=new Date(Date.UTC(month.getUTCFullYear(),month.getUTCMonth()-1,1));draw();};
  next.onclick=()=>{month=new Date(Date.UTC(month.getUTCFullYear(),month.getUTCMonth()+1,1));draw();};head.append(prev,title,next);root.append(head);
  const days=el('div','calendar-days'),weekday=new Intl.DateTimeFormat(document.documentElement.lang,{weekday:'short',timeZone:'UTC'});
  for(let i=0;i<7;i++)days.append(el('span','calendar-weekday',weekday.format(new Date(Date.UTC(2024,0,1+i)))));
  const offset=(month.getUTCDay()+6)%7;
  for(let i=0;i<offset;i++)days.append(el('span'));
  const count=new Date(Date.UTC(month.getUTCFullYear(),month.getUTCMonth()+1,0)).getUTCDate();
  for(let i=1;i<=count;i++){
   const date=iso(new Date(Date.UTC(month.getUTCFullYear(),month.getUTCMonth(),i))),button=el('button','calendar-day',i);button.type='button';
   const blocked=busy.some(p=>date>=p.startDate&&date<p.endDate);button.disabled=blocked||date<start.min;
   button.classList.toggle('selected',date===start.value||date===end.value);
   button.setAttribute('aria-label',date+(blocked?' · '+t('unavailableDates'):''));
   button.onclick=()=>{if(!start.value||end.value||date<=start.value){start.value=date;end.value='';end.min=date;}else{end.value=date;}updateTotal();draw();};days.append(button);
  }
  root.append(days,el('p','availability-note',t('calendarHint')));
 }
 start.addEventListener('change',draw);end.addEventListener('change',draw);draw();
}
