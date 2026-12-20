const mobilityTabs=[
 {button:document.querySelector('#rent-tab'),panel:document.querySelector('#rent-panel'),hash:'#rent'},
 {button:document.querySelector('#sharing-tab'),panel:document.querySelector('#sharing-panel'),hash:'#car-sharing'}
];
function selectMobility(hash,updateUrl=true){
 const index=hash==='#car-sharing'?1:0;
 mobilityTabs.forEach((tab,i)=>{tab.button.setAttribute('aria-selected',String(i===index));tab.panel.hidden=i!==index;});
 if(updateUrl)history.replaceState(null,'',location.pathname+location.search+mobilityTabs[index].hash);
}
mobilityTabs.forEach(tab=>tab.button.addEventListener('click',()=>selectMobility(tab.hash)));
window.addEventListener('hashchange',()=>selectMobility(location.hash,false));
selectMobility(location.hash,false);
