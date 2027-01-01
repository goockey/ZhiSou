(()=>{
if(window.focusReady||/验证码|安全验证/.test(document.title))return;
const search=location.hostname==='search.bilibili.com'&&location.pathname==='/video';
if(!search&&!(location.hostname==='www.bilibili.com'&&location.pathname.startsWith('/video/')))return;
window.focusReady=true;
let meta=document.querySelector('meta[name=viewport]')||document.head.appendChild(document.createElement('meta'));
meta.name='viewport';meta.content='width=device-width,initial-scale=1';
let style=document.head.appendChild(document.createElement('style'));
style.textContent=`
html,body{min-width:0!important;margin:0!important;width:100%!important}
body:has(>#focusList)>*:not(#focusList){visibility:hidden!important}
#focusList{position:fixed;inset:0;overflow:auto;background:white;z-index:2147483647;color:#252737;font:16px/1.5 sans-serif;padding:14px;box-sizing:border-box}
#focusList a{display:flex;gap:12px;align-items:center;text-decoration:none;color:inherit;padding:12px 0;border-bottom:1px solid #eee}
#focusList img{width:36%;aspect-ratio:16/10;object-fit:cover;border-radius:10px}
#focusList nav{display:flex;justify-content:space-around;color:#ed507e}
.focusParent>*:not(.focusParent):not(#bilibili-player):not(#playerWrap):not(#player){display:none!important}
.focusParent,#playerWrap,#player,#bilibili-player{width:100%!important;min-width:0!important;margin:0!important;padding:0!important;float:none!important;position:static!important}
#bilibili-player,#playerWrap,#player{height:calc(56.25vw + 50px)!important;max-height:100vh}
.bpx-player-ending-panel,.bpx-player-ending-related,.bpx-player-ending-wrap,.bpx-player-ending-content{display:none!important}
`;
if(search){
 const list=document.createElement('section');list.id='focusList';document.body.append(list);
 list.textContent='正在整理搜索结果…';
 const url=new URL(location.href),page=Number(url.searchParams.get('page'))||1;
 let prev='',tries=0;
 function update(){
 let cards=new Map();
 for(let a of document.querySelectorAll('a[href*="/video/BV"]')){
 if(list.contains(a))continue;
 const id=a.href.match(/\/video\/(BV\w+)/)?.[1];if(!id)continue;
 const box=a.closest('.bili-video-card,.video-item,.video-list-item')||a.parentElement;
 const name=box.querySelector('h3,.title')?.textContent.trim()||a.title||a.querySelector('img')?.alt;
 if(name)cards.set(id,[name,box.querySelector('img')?.src,box.querySelector('.bili-video-card__info--author')?.textContent]);
 }
 if(!cards.size&&++tries<24)return;
 let key=JSON.stringify([...cards]);if(key===prev)return;prev=key;
 list.replaceChildren();
 if(!cards.size)list.textContent='没有读取到视频，请换个关键词或重新搜索。';
 for(let [id,[name,img,author]] of cards){
 let a=document.createElement('a');a.href='https://www.bilibili.com/video/'+id+'/';
 if(img&&img.startsWith('https://')){let i=new Image();i.src=img;a.append(i)}
 let t=document.createElement('span');t.textContent=name;
 if(author){let s=document.createElement('small');s.style.cssText='display:block;color:#777;margin-top:5px';s.textContent=author;t.append(s)}
 a.append(t);list.append(a);
 }
 let nav=document.createElement('nav');list.append(nav);
 for(let d of [-1,1]){if(page+d<1||d>0&&!cards.size)continue;
 let a=document.createElement('a');url.searchParams.set('page',page+d);a.href=url.href;a.textContent=d>0?'下一页':'上一页';nav.append(a)}
 }
 update();let timer=setInterval(update,500);setTimeout(()=>clearInterval(timer),20000);
}else{
 let timer=setInterval(()=>{
 let player=document.querySelector('#bilibili-player')||document.querySelector('#playerWrap,#player');
 if(!player)return;
 for(let el=player.parentElement;el&&el!==document.documentElement;el=el.parentElement)el.classList.add('focusParent');
 clearInterval(timer);
 },200);
 document.addEventListener('ended',e=>{if(e.target.tagName==='VIDEO'){e.stopImmediatePropagation();e.target.pause()}},true);
}
})()
