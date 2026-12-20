const languageSelect = document.querySelector('#language-select');
let serverMessages = {};
window.siteText = (key, fallback = key) => serverMessages[key] || fallback;
window.siteFetch = (url, options = {}) => {
  const headers = new Headers(options.headers || {});
  headers.set('Accept-Language', document.documentElement.lang || 'en');
  return fetch(url, { ...options, headers });
};
async function loadUiMessages(language) {
  try {
    const response = await fetch('/api/v1/ui-messages?lang=' + encodeURIComponent(language));
    if (!response.ok) return;
    const messages = await response.json();
    if (document.documentElement.lang !== language) return;
    serverMessages = messages;
    document.querySelectorAll('[data-i18n]').forEach(el => { if (messages[el.dataset.i18n]) el.textContent = messages[el.dataset.i18n]; });
    document.querySelectorAll('[data-i18n-placeholder]').forEach(el => { if (messages[el.dataset.i18nPlaceholder]) el.placeholder = messages[el.dataset.i18nPlaceholder]; });
    document.dispatchEvent(new CustomEvent('site:messages'));
  } catch { /* Existing page translations remain available while offline. */ }
}
const themeButton = document.querySelector('.theme-toggle');
const menuButton = document.querySelector('.menu-toggle');
const nav = document.querySelector('.main-nav');
nav?.querySelectorAll('a').forEach(link=>{
  const target=new URL(link.href,location.href);
  const currentPage=target.pathname===location.pathname&&(!target.hash||target.hash===location.hash);
  const listingDetail=target.pathname==='/marketplace.html'&&location.pathname==='/listing.html';
  if(currentPage||listingDetail) link.setAttribute('aria-current','page');
});
document.querySelectorAll('.footer-copy').forEach(el=>el.dataset.i18n='footerNote');
document.querySelectorAll('.skip-link').forEach(el=>el.dataset.i18n='skipLink');
function applyLanguage(language) {
  if (!['en','ru','ky'].includes(language)) language='en';
  document.documentElement.lang=language;
  localStorage.setItem('mb-language',language);
  loadUiMessages(language);
}
languageSelect.value=localStorage.getItem('mb-language') || 'en';
applyLanguage(languageSelect.value);
languageSelect.addEventListener('change',event=>applyLanguage(event.target.value));
function applyTheme(theme) {
  document.documentElement.dataset.theme = theme;
  themeButton.setAttribute('aria-label', window.siteText(theme === 'dark' ? 'themeLight' : 'themeDark', theme === 'dark' ? 'Switch to light mode' : 'Switch to dark mode'));
  localStorage.setItem('mb-theme', theme);
}

applyTheme(localStorage.getItem('mb-theme') || 'dark');
themeButton.addEventListener('click', () => applyTheme(document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark'));
document.addEventListener('site:messages',()=>applyTheme(document.documentElement.dataset.theme));

if (menuButton && nav) {
  menuButton.addEventListener('click', () => {
    const isOpen = nav.classList.toggle('open');
    menuButton.setAttribute('aria-expanded', String(isOpen));
    menuButton.setAttribute('aria-label', window.siteText(isOpen ? 'menuClose' : 'menuOpen',isOpen ? 'Close menu' : 'Open menu'));
  });
  nav.querySelectorAll('a').forEach((link) => link.addEventListener('click', () => {
    nav.classList.remove('open');
    menuButton.setAttribute('aria-expanded', 'false');
  }));
}
const profileToggle=document.querySelector('.profile-toggle'),profileMenu=document.querySelector('.profile-menu');
const adminLink=document.querySelector('[data-admin-link]');
window.siteFetch('/api/v1/auth/me').then(r=>r.json()).then(me=>{if(adminLink&&me.authenticated&&me.account?.role==='ADMIN')adminLink.hidden=false;}).catch(()=>{});
profileToggle?.addEventListener('click',()=>{const open=profileMenu.hidden;profileMenu.hidden=!open;profileToggle.setAttribute('aria-expanded',String(open));});
document.addEventListener('click',event=>{if(profileMenu&&!event.target.closest('.profile-control')){profileMenu.hidden=true;profileToggle?.setAttribute('aria-expanded','false');}});

const assistantWords={en:{button:'Ask Mercedes',title:'Mercedes-Benz assistant',note:'Your message is sent to the configured AI service. Do not include sensitive information.',placeholder:'Ask about models or the site…',send:'Send',ready:'Ask me about Mercedes vehicles, marketplace listings or rentals.',error:'The assistant could not answer right now.'},ru:{button:'Спросить',title:'Ассистент Mercedes-Benz',note:'Сообщение отправляется настроенному ИИ-сервису. Не вводите личные данные.',placeholder:'Спросите о моделях или сайте…',send:'Отправить',ready:'Спросите об автомобилях Mercedes, продаже или аренде.',error:'Ассистент сейчас не может ответить.'},ky:{button:'Суроо берүү',title:'Mercedes-Benz жардамчысы',note:'Билдирүү жөндөлгөн AI кызматына жөнөтүлөт. Жеке маалыматты киргизбеңиз.',placeholder:'Моделдер же сайт тууралуу сураңыз…',send:'Жөнөтүү',ready:'Mercedes унаалары, базар же ижара тууралуу сураңыз.',error:'Жардамчы азыр жооп бере албайт.'}};
const assistantRoot=document.createElement('aside');assistantRoot.className='assistant-widget';assistantRoot.innerHTML='<button class="assistant-launch" type="button" aria-expanded="false"></button><section class="assistant-panel" hidden><header></header><p class="assistant-note"></p><div class="assistant-thread" aria-live="polite"></div><form><textarea name="message" maxlength="1200" required rows="2"></textarea><button class="button" type="submit"></button></form></section>';document.body.append(assistantRoot);
const assistantPanel=assistantRoot.querySelector('.assistant-panel'),assistantLaunch=assistantRoot.querySelector('.assistant-launch'),assistantThread=assistantRoot.querySelector('.assistant-thread');
const assistantStorageKey='mb-assistant-history',assistantOpenKey='mb-assistant-open';
let assistantHistory=[];
try{assistantHistory=JSON.parse(sessionStorage.getItem(assistantStorageKey)||'[]');if(!Array.isArray(assistantHistory))assistantHistory=[];}catch{assistantHistory=[];}
function setAssistantLanguage(){const w=assistantWords[document.documentElement.lang]||assistantWords.en;assistantLaunch.textContent=`✦ ${w.button}`;assistantPanel.querySelector('header').textContent=w.title;assistantPanel.querySelector('.assistant-note').textContent=w.note;assistantPanel.querySelector('textarea').placeholder=w.placeholder;assistantPanel.querySelector('form button').textContent=w.send;if(!assistantThread.childElementCount){const p=document.createElement('p');p.textContent=w.ready;assistantThread.append(p);}}
languageSelect.addEventListener('change',setAssistantLanguage);setAssistantLanguage();
assistantHistory.slice(-10).forEach(turn=>{const p=document.createElement('p');p.className=turn.role==='user'?'assistant-user':'assistant-answer';p.textContent=turn.content;assistantThread.append(p);});
const wasAssistantOpen=sessionStorage.getItem(assistantOpenKey)==='true';assistantPanel.hidden=!wasAssistantOpen;assistantLaunch.setAttribute('aria-expanded',String(wasAssistantOpen));
assistantLaunch.addEventListener('click',()=>{const open=assistantPanel.hidden;assistantPanel.hidden=!open;assistantLaunch.setAttribute('aria-expanded',String(open));sessionStorage.setItem(assistantOpenKey,String(open));});
const headerAsk=document.querySelector('.home-ask');
if(headerAsk){
  headerAsk.setAttribute('aria-expanded',String(!assistantPanel.hidden));
  const toggleAssistant=()=>{assistantLaunch.click();headerAsk.setAttribute('aria-expanded',String(!assistantPanel.hidden));};
  headerAsk.addEventListener('click',toggleAssistant);
  document.addEventListener('site:messages',()=>headerAsk.setAttribute('aria-label',window.siteText('headerAsk','Ask Mercedes-Benz')));
  document.addEventListener('keydown',event=>{if(event.key==='Escape'&&!assistantPanel.hidden){toggleAssistant();headerAsk.focus();}});
}
assistantPanel.querySelector('form').addEventListener('submit',async event=>{
  event.preventDefault();
  const form=event.currentTarget, field=form.elements.message, value=field.value.trim();
  if(!value)return;
  const question=document.createElement('p');question.className='assistant-user';question.textContent=value;assistantThread.append(question);field.value='';
  const answer=document.createElement('p');answer.className='assistant-answer';answer.textContent='…';assistantThread.append(answer);assistantThread.scrollTop=assistantThread.scrollHeight;
  form.querySelector('button').disabled=true;
  try {
    const csrf=await window.siteFetch('/api/v1/auth/csrf').then(r=>r.json());
    const routeContext=`path=${location.pathname}${location.hash}; language=${document.documentElement.lang}; section=${location.pathname.includes('car-sharing')?'car sharing':location.pathname.includes('marketplace')?'buy marketplace':location.pathname.includes('admin')?'admin':location.pathname.includes('account')?'account':location.pathname.includes('listing')?'vehicle listing':'home'}`;
    const response=await window.siteFetch('/api/v1/assistant/messages',{method:'POST',headers:{'Content-Type':'application/json','X-XSRF-TOKEN':csrf.token},body:JSON.stringify({message:value,history:assistantHistory.slice(-10),pageContext:routeContext})});
    const data=await response.json();if(!response.ok)throw new Error();
    answer.textContent=data.reply;assistantHistory.push({role:'user',content:value},{role:'assistant',content:data.reply.slice(0,2000)});sessionStorage.setItem(assistantStorageKey,JSON.stringify(assistantHistory.slice(-10)));
  } catch { answer.textContent=assistantWords[document.documentElement.lang]?.error||assistantWords.en.error; }
  finally {form.querySelector('button').disabled=false;assistantThread.scrollTop=assistantThread.scrollHeight;}
});
