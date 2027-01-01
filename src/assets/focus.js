(()=>{
if(location.hostname==='passport.bilibili.com'){
 const m=document.querySelector('meta[name=viewport]');
 if(m)m.content='width=device-width,initial-scale=1,maximum-scale=5,user-scalable=yes';
 return;
}
if(!document.body||/验证码|安全验证/.test(document.title))return;
if(document.getElementById('zsPanel'))return 'zsWatch';
if(window.focusReady&&document.getElementById('focusList'))return;
function fitMobile(){
 const root=document.documentElement,body=document.body;
 let meta=document.querySelector('meta[name=viewport]')||document.head.appendChild(document.createElement('meta'));
 meta.name='viewport';meta.content='width=device-width,initial-scale=1';
 const css=document.createElement('style');
 css.textContent=`
 html,body{box-sizing:border-box!important;position:fixed!important;inset:0!important;min-width:0!important;max-width:100vw!important;width:100vw!important;height:100%!important;margin:0!important;padding:0!important;overflow:hidden!important;overflow:clip!important;transform:none!important;zoom:1!important;overscroll-behavior-x:none!important}
 #zsPanel,#zsShelf,#focusList{box-sizing:border-box!important;position:fixed!important;inset:0 auto auto 0!important;min-width:0!important;width:var(--zs-width)!important;max-width:100vw!important;height:100%!important;margin:0!important;overflow-x:hidden!important;transform:none!important;overscroll-behavior-x:none}
 #zsPanel #zsStage,#zsPanel #zsControls,#zsPanel #zsInfo,#zsPanel #zsUploads{width:100%!important;min-width:0!important;max-width:100%!important;margin:0!important;overflow-x:hidden!important}
 #zsPanel #zsInfo strong,#zsPanel #zsDesc,#zsPanel #zsBy{min-width:0!important;max-width:100%!important;overflow-wrap:anywhere}
 #zsPanel #zsBy p{min-width:0!important}
 html body video.zsVideo{width:var(--zs-width)!important;left:0!important;min-width:0!important;max-width:100vw!important;margin:0!important}
 html body .zsPath{translate:none!important;scale:none!important;rotate:none!important;zoom:1!important}
 `;
 document.head.append(css);
 function fit(){
  const width=Math.min(innerWidth,window.visualViewport?.width||innerWidth);
  if(width>0)root.style.setProperty('--zs-width',width+'px');
  if(window.scrollX)window.scrollTo(0,0);
  for(const el of [root,body,document.querySelector('#zsPanel')])if(el?.scrollLeft)el.scrollLeft=0
 }
 fit();requestAnimationFrame(fit);
 window.addEventListener('resize',fit);window.visualViewport?.addEventListener('resize',fit);
 document.addEventListener('fullscreenchange',()=>requestAnimationFrame(fit));
 window.addEventListener('pageshow',fit);
}
function playNumber(raw){
 const m=String(raw??'').replace(/[,，]/g,'').match(/(-?\d+(?:\.\d+)?)\s*([千亿万wk]?)/i);
 if(!m)return NaN;
 return Number(m[1])*({千:1000,k:1000,万:10000,w:10000,亿:1e8}[m[2].toLowerCase()]||1)
}
function shortPlays(raw){
 const n=playNumber(raw);
 if(!Number.isFinite(n)||n<0)return '';
 return (n<1000?String(Math.round(n)):Math.round(n/100)/10+'k')+'次播放'
}
const cookie=k=>document.cookie.split(/;\s*/).find(t=>t.startsWith(k+'='))?.slice(k.length+1);
const uid=cookie('DedeUserID');
async function api(path,body){
 const r=await fetch('https://api.bilibili.com/x/'+path,{credentials:'include',method:body?'POST':'GET',body,signal:AbortSignal.timeout?.(12000)});
 const json=await r.json();
 if(json.code!==0)throw Object.assign(Error(json.message||'请求失败'),{server:true});
 return json.data
}
async function folders(aid){
 if(!uid)throw Error('请先登录 B 站');
 const data=await api('v3/fav/folder/created/list-all?up_mid='+encodeURIComponent(uid)+(aid?'&type=2&rid='+aid:''));
 if(!data)throw Error('无法读取收藏夹');
 return data.list||[]
}
const item=(tag,text,parent)=>{const el=document.createElement(tag);el.textContent=text;parent.append(el);return el};
if(location.hostname==='api.bilibili.com'&&['/zs-folders/','/zs-watch/'].includes(location.pathname)||location.hostname==='space.bilibili.com'&&location.pathname.includes('/favlist')){
 if(window.focusReady)return;
 window.focusReady=true;
 fitMobile();const wrap=document.createElement('div');wrap.id='zsShelf';document.body.append(wrap);
 const shadow=wrap.attachShadow({mode:'open'});
 item('style',`:host{box-sizing:border-box!important;overflow-x:hidden!important;position:fixed!important;inset:0!important;background:white!important;z-index:2147483647!important;overflow-y:auto!important;font:15px/1.45 system-ui,sans-serif!important;color:#232631!important;padding:0 17px 30px!important}
 *{box-sizing:border-box;min-width:0;overflow-wrap:anywhere}
 button,a{display:flex;align-items:center;gap:12px;border:0;background:none;color:inherit;text-decoration:none;text-align:left;padding:12px 0;font:inherit;cursor:pointer}
 button{color:#bd3561;flex-shrink:0;font-size:14px}[hidden]{display:none!important}button:disabled{opacity:.55}
 section,a{display:flex;justify-content:space-between;align-items:center;gap:12px;border-bottom:1px solid #eff0f3}
 section>button:first-child,span{flex:1;color:#262a35;font-size:16px;min-width:0}
 i{display:block;width:35px;height:26px;background:#ffe7ef;border-radius:5px;flex:none;position:relative}
 i:before{content:'';position:absolute;top:-4px;width:16px;height:6px;border-radius:4px;background:#ffe7ef}
 img{width:38%;aspect-ratio:16/9;object-fit:cover;border-radius:8px}small{display:block;color:#767b87;margin-top:5px;font-size:12px}h2{font-size:21px;margin:15px 0}p{color:#737988;font-size:14px}
 label{display:block;margin:18px 0;color:#535866}input,textarea{font:16px system-ui;border:none;border-radius:12px;padding:13px;background:#f6f7fa;width:100%;margin-top:6px;color:#222}input[type=checkbox]{width:19px;height:19px;accent-color:#cb3e6e;vertical-align:middle;margin:0 8px 0 0}
 .primary{background:#ffeef4;color:#bd3561;padding:9px 15px;border-radius:20px;font-weight:600}
 `,shadow);
 const main=item('main','',shadow),key='zsFolder:'+uid;
 let back=null,seq=0,busy=false;
 const begin=fn=>{back=fn;main.replaceChildren();wrap.scrollTop=0;return ++seq};
 window.zsBack=()=>{if(busy)return true;if(!back)return false;back();return true};
 const btn=(parent,t,fn,primary=false)=>{let b=item('button',t,parent);b.onclick=fn;if(primary)b.className='primary';return b};
 const remember=data=>{try{sessionStorage.setItem(key,JSON.stringify(data))}catch{}};
 if(location.pathname==='/zs-watch/'){
  item('h2','观看历史',main);
  const rows=item('div','',main),seen=new Set();
  let cursor='',busy=false;
  const next=btn(main,'加载中…',load);
  async function load(){
   if(busy)return;
   busy=true;next.disabled=true;next.textContent='加载中…';
   try{
    const data=await api('web-interface/history/cursor?type=archive&ps=30'+cursor);
    if(!Array.isArray(data?.list))throw Error();
    for(const m of data.list){
     const h=m.history||{},id=h.bvid;
     if(!/^BV\w+$/.test(id)||seen.has(id+'-'+h.page))continue;
     seen.add(id+'-'+h.page);
     const link=item('a','',rows);
     link.href='https://www.bilibili.com/video/'+id+'/?p='+(Number(h.page)||1)+(m.progress>0?'&t='+Number(m.progress):'');
     if(m.cover){const image=item('img','',link);image.loading='lazy';image.src=m.cover.replace(/^http:/,'https:')}
     const t=item('span',m.title,link);
     item('small',[m.author_name,m.view_at?new Date(m.view_at*1000).toLocaleDateString('zh-CN'):'',m.progress<0?'已看完':m.progress>0?'看到 '+Math.floor(m.progress/60)+':'+String(m.progress%60).padStart(2,'0'):''].filter(Boolean).join(' · '),t)
    }
    const c=data.cursor;
    const after=c?'&'+new URLSearchParams({max:c.max,view_at:c.view_at,business:c.business||'archive'}):'';
    const end=!data.list.length||!after||after===cursor||!Number(c.max);
    cursor=after;next.disabled=end;next.textContent=end?(seen.size?'没有更多记录':'暂无视频观看记录'):'加载更早的记录'
   }catch(e){next.disabled=false;next.textContent='读取失败，请检查登录后点此重试'}
   finally{busy=false}
  }
  load();return
 }
 const error=(fn)=>{item('p','暂时无法读取，请检查网络和登录状态。',main);btn(main,'重试',fn)};
 const detail=id=>api('v3/fav/folder/info?media_id='+id);
 const privacy=f=>f.privacy!=null?Number(f.privacy):Number.isInteger(f.attr)?f.attr&1:null;
 async function edit(f,exit){
  const n=begin(exit);item('h2',f?'编辑收藏夹':'新建收藏夹',main);
  let old={title:'',intro:'',privacy:1};
  if(f){
   const wait=item('p','正在读取收藏夹资料…',main);
   try{old=await detail(f.id);if(seq!==n)return;
    if(!old||String(old.id)!==String(f.id)||![0,1].includes(privacy(old))||typeof old.intro!=='string')throw Error();
    wait.remove()
   }catch{if(n===seq){wait.remove();error(()=>edit(f,exit));btn(main,'返回',exit)}return}
  }
  const name=item('input','',item('label','名称',main));name.value=old.title;
  const intro=item('textarea','',item('label','简介',main));intro.rows=4;intro.value=old.intro;
  const label=item('label','',main),box=item('input','',label);box.type='checkbox';box.checked=privacy(old)===1;item('span','仅自己可见',label);
  const message=item('p','',main);
  const warn=()=>message.textContent=box.checked?'私密收藏夹':'公开后，其他人可以看到这个收藏夹。';
  box.onchange=warn;warn();
  const row=item('section','',main),cancel=btn(row,'取消',exit);
  const save=btn(row,'保存到 B 站',async()=>{
   const csrf=cookie('bili_jct'),title=name.value.trim(),text=intro.value,pr=Number(box.checked);
   if(!title){message.textContent='请填写名称';return}
   if(!uid||uid!==cookie('DedeUserID')||!csrf){message.textContent='请重新登录';return}
   if(busy)return;
   const fields=[save,cancel,name,intro,box];fields.forEach(el=>el.disabled=true);busy=true;
   let sent=false;
   try{
    const body=new URLSearchParams({title,intro:text,privacy:pr,csrf});
    if(f){
     const fresh=await detail(f.id);
     if(fresh.title!==old.title||fresh.intro!==old.intro||privacy(fresh)!==privacy(old)){message.textContent='收藏夹已变化，请返回后重新编辑';return}
     body.set('media_id',f.id);if(fresh.cover)body.set('cover',fresh.cover)
    }
    message.textContent='正在保存…';sent=true;
    const result=await api('v3/fav/folder/'+(f?'edit':'add'),body);
    const id=f?.id||result?.id;if(!id)throw Error();
    const check=await detail(id);
    if(check.title!==title||check.intro!==text||privacy(check)!==pr)throw Error();
    start(null,'已同步到 B 站')
   }catch(e){
    message.textContent=e.server?'B 站提示：'+e.message:sent?'未能确认保存结果，请返回列表核对后再操作。':'读取失败，请重试';
    if(sent&&!e.server)save.hidden=true
   }finally{busy=false;fields.forEach(el=>el.disabled=false)}
  },true)
 }
 async function start(resume=null,msg=''){
  const n=begin(null);remember(null);
  const head=item('section','',main);item('h2','我的收藏夹',head);btn(head,'＋ 新建',()=>edit(null,()=>start()),true);
  if(msg)item('p',msg,main);
  const wait=item('p','正在加载…',main);
  try{
   const list=await folders();if(n!==seq)return;wait.remove();
   const match=resume&&list.find(f=>f.id===resume.id);
   if(match){show(match,resume.page,resume.scroll);return}
   if(!list.length)item('p','还没有收藏夹，点右上角新建。',main);
   for(const f of list){
    const row=item('section','',main),b=btn(row,'',()=>show(f,1));item('i','',b);
    const t=item('span',f.title,b);item('small',(f.media_count||0)+' 项'+(privacy(f)===1?'  ·  私密':''),t);
    btn(row,'编辑',()=>edit(f,()=>start()))
   }
  }catch{if(n===seq){wait.remove();error(()=>start())}}
 }
 async function show(f,page,scroll=0){
  const n=begin(()=>start());remember({id:f.id,page,scroll});
  const header=item('section','',main);btn(header,'‹ 全部收藏夹',()=>start());btn(header,'编辑',()=>edit(f,()=>show(f,page)));
  item('h2',f.title,main);
  const wait=item('p','正在加载…',main);
  try{
   const data=await api('v3/fav/resource/list?media_id='+f.id+'&pn='+page+'&ps=20&order=mtime&platform=web');
   if(n!==seq)return;wait.remove();
   let count=0;
   for(const m of data.medias||[]){
    const bv=m.bvid||m.bv_id;if(!/^BV\w+$/.test(bv))continue;
    count++;
    const a=item('a','',main);a.href='https://www.bilibili.com/video/'+bv+'/';
    a.onclick=()=>remember({id:f.id,page,scroll:wrap.scrollTop});
    if(m.cover){const img=item('img','',a);img.src=m.cover.replace(/^http:/,'https:')}
    const span=item('span',m.title,a);item('small',m.upper?.name||'',span)
   }
   if(!count)item('p','本页暂无可播放视频',main);
   const nav=item('section','',main);
   if(page>1)btn(nav,'上一页',()=>show(f,page-1));
   item('p','第 '+page+' 页',nav);
   if(data.has_more)btn(nav,'下一页',()=>show(f,page+1));
   wrap.scrollTop=scroll
  }catch{if(n===seq){wait.remove();error(()=>show(f,page))}}
 }
 let resume;try{resume=JSON.parse(sessionStorage.getItem(key))}catch{}
 start(resume);return;
}
if(location.hostname==='search.bilibili.com'&&new URLSearchParams(location.search).get('zs_raw')==='1')return;
const search=location.hostname==='search.bilibili.com'&&location.pathname==='/video';
const params=new URLSearchParams(location.search);
const valid=x=>/^(BV[a-zA-Z0-9]+|av\d+)$/.test(x||'')?x:'';
const direct=valid(location.pathname.match(/^\/video\/([^/]+)/)?.[1]);
const fromArgs=valid(params.get('bvid'))||valid(params.get('bv_id'))||valid('av'+(params.get('aid')||params.get('avid')));
const requested=valid(window.zsRequested);
const thematic=/^\/(festival|blackboard|activity|list|medialist|s\/video)(\/|$)/.test(location.pathname);
const state=window.__INITIAL_STATE__?.videoData;
const identity=direct||requested||fromArgs||valid(state?.bvid);
const supported=['www.bilibili.com','m.bilibili.com','activity.bilibili.com','bilibili.com'].includes(location.hostname);
if(!search&&!(supported&&(direct||thematic||fromArgs||requested)))return;
window.focusReady=true;
if(!search)fitMobile();
let meta=document.querySelector('meta[name=viewport]')||document.head.appendChild(document.createElement('meta'));
meta.name='viewport';meta.content='width=device-width,initial-scale=1';
let style=document.head.appendChild(document.createElement('style'));
style.textContent=`
html,body{min-width:0!important;margin:0!important;width:100%!important}
body:has(>#focusList)>*:not(#focusList){visibility:hidden!important}
#focusList{position:fixed;inset:0;overflow:auto;background:white;z-index:2147483647;color:#252737;font:16px/1.5 sans-serif;padding:14px;box-sizing:border-box}
#focusList a{display:flex;gap:12px;align-items:center;text-decoration:none;color:inherit;padding:12px 0;border-bottom:1px solid #eee}
#focusList img{display:block;width:100%;aspect-ratio:16/9;object-fit:cover;border-radius:10px}
#focusList figure{margin:0;flex:0 0 39%;background:#f3f4f7;border-radius:10px;position:relative;aspect-ratio:16/9}
#focusList em{position:absolute;bottom:4px;right:5px;color:white;font:12px sans-serif;background:#000a;padding:2px 4px;border-radius:4px}
#focusList b{display:-webkit-box;-webkit-line-clamp:2;-webkit-box-orient:vertical;overflow:hidden;font-weight:500;word-break:break-word}
#focusList small{display:block;color:#717782;font-size:13px;line-height:20px;margin-top:3px}
#focusList header{font-size:13px;color:#717782;padding:3px 0 8px}
html,body{max-width:100vw!important;overflow:hidden!important;margin:0!important;padding:0!important}
#focusList{width:100vw!important;overflow-x:hidden!important;touch-action:pan-y;padding:8px 14px;font:15px/1.4 sans-serif}
#focusList *{min-width:0!important;box-sizing:border-box;max-width:100%}
#focusList>a{display:grid!important;grid-template-columns:minmax(0,40%) minmax(0,1fr);gap:12px;width:100%;padding:12px 0;border-color:#f2f3f6}
#focusList figure{width:100%!important;overflow:hidden;border-radius:8px}
#focusList img{position:absolute;inset:0;height:100%!important;width:100%!important}
#focusList small{white-space:nowrap;text-overflow:ellipsis;overflow:hidden;font-size:12px;line-height:17px}
#focusList header{color:#878a94;padding:7px 0 1px;font-size:12px}
#focusList nav{display:flex;justify-content:space-around;color:#ed507e}
`;
if(search){
 const list=document.createElement('section');list.id='focusList';document.body.append(list);
 list.textContent='正在整理搜索结果…';
 const url=new URL(location.href),page=Number(url.searchParams.get('page'))||1;
 let restore=0;
 try{restore=Number(sessionStorage.getItem('zs'+location.search))||0}catch{}
 list.addEventListener('click',()=>{try{sessionStorage.setItem('zs'+location.search,list.scrollTop)}catch{}});
 const norm=s=>String(s||'').normalize('NFKC').toLowerCase();
 const words=s=>norm(s).match(/[a-z0-9]+|[\u3400-\u9fff]+|[^\x00-\x7f\s\p{P}\p{S}]+/gu)||[];
 const compact=s=>words(s).join('');
 const raw=url.searchParams.get('keyword')||'',query=compact(raw);
 const terms=[...new Set(words(raw))];
 const has=(text,t)=>/^[a-z0-9]+$/.test(t)?new RegExp('(?:^|[^a-z0-9])'+t+'(?![a-z0-9])').test(text):text.includes(t);
 const cn=/^[\u3400-\u9fff]+$/;
 const splits=[];
 if(cn.test(query)&&query.length>=4&&query.length<=32){
  for(let i=2;i<=query.length-2;i++)splits.push([query.slice(0,i),query.slice(i)]);
  splits.sort((a,b)=>Math.abs(a[0].length-a[1].length)-Math.abs(b[0].length-b[1].length))
 }
 let alternate='';
 if(splits.length&&terms.length===1){
  alternate=splits[0].join(' ');
  if(query.length!==8&&Intl.Segmenter){
   const parts=[...new Intl.Segmenter('zh',{granularity:'word'}).segment(query)].map(x=>x.segment);
   if(parts.length>=2&&parts.every(x=>x.length>=2)){alternate=parts.join(' ');splits.unshift(parts)}
  }
 }else if(splits.length)alternate=query;
 function closeWord(a,b){
  if(a.length<4||a.length>32||/^\d+$/.test(a)||Math.abs(b.length-a.length)>1)return false;
  let i=0;while(i<a.length&&a[i]===b[i])i++;
  if(a.length===b.length)return a.slice(i+1)===b.slice(i+1)||(a[i]===b[i+1]&&a[i+1]===b[i]&&a.slice(i+2)===b.slice(i+2));
  return a.length>b.length?a.slice(i+1)===b.slice(i):a.slice(i)===b.slice(i+1)
 }
 function similar(text,k){
  if(k.length<4||k.length>32)return false;
  if(!cn.test(k))return words(text).some(w=>closeWord(k,w));
  const str=compact(text);
  for(let i=0;i<=str.length-k.length+1;i++){
   if(str[i]!==k[0]&&str[i]!==k[1]&&str[i+1]!==k[0])continue;
   for(const n of [k.length,k.length+1,k.length-1])if(i+n<=str.length&&closeWord(k,str.slice(i,i+n)))return true
  }
  return false
 }
 const memo=new WeakMap();
 function rank(row){
  const old=memo.get(row);
  if(old&&old.desc===row[6]&&old.tags===row[7])return old.value;
  const value=calculate(row);memo.set(row,{desc:row[6],tags:row[7],value});return value
 }
 function calculate([name,,author,,,,desc,tags=[]]){
  const title=norm(name),d=norm(desc),t=compact(title),labels=tags.map(norm);
  if(!query)return title.includes(norm(raw))?[6,'标题匹配']:null;
  const sets=[terms,...splits];
  if(cn.test(query)&&t.includes(query))return t===query?[6,'标题完全一致']:[5,'标题连续匹配'];
  let best=null;
  for(const parts of sets){
   const missing=parts.filter(k=>!has(title,k));
   if(!missing.length){
    if(t===query)return [6,'标题完全一致'];
    if(t.includes(query))return [5,'标题连续匹配'];
    return [4,'标题含全部词']
   }
   const tagHits=tags.filter((tag,i)=>missing.some(k=>has(labels[i],k)));
   const absent=missing.filter(k=>!has(d,k)&&!labels.some(tag=>has(tag,k)));
   let match;
   if(!absent.length){
    if(tagHits.length)match=[missing.length<parts.length?3.5:2.5,'标签命中 · '+tagHits.join(' / ')];
    else match=missing.length<parts.length?[3,'标题和简介匹配',true]:[compact(d).includes(query)?2:1,'简介匹配',true];
   }else if(absent.length===1&&(parts===terms||parts===splits[0])){
    const key=absent[0],tag=tags.find(x=>similar(norm(x),key));
    if(similar(title,key))match=[0.8,'模糊匹配 · 标题'];
    else if(tag)match=[0.7,'模糊匹配 · 标签 '+tag];
    else if(similar(d.slice(0,600),key))match=[0.5,'模糊匹配 · 简介',true];
   }
   if(match&&(!best||match[0]>best[0]))best=match
  }
  if(!best&&terms.length>=3){
   const unique=terms.filter(x=>has(title,x)||labels.some(label=>has(label,x)));
   if(unique.length===terms.length-1&&unique.join('').length>=query.length*.75&&unique.some(x=>has(title,x))&&!terms.some(x=>/^\d+$/.test(x)&&!unique.includes(x)))best=[.3,'模糊匹配 · '+unique.length+'/'+terms.length+' 词']
  }
  return best
 }
 const tagsById=new Map();
 function tagsOf(value){
  const tags=Array.isArray(value)?value:typeof value==='string'?value.split(/[,，]/):[];
  return [...new Set(tags.map(v=>typeof v==='string'?v:v?.tag_name||v?.name||'').map(t=>String(t).trim()).filter(Boolean))]
 }
 const descriptions=new Map(),dataRows=new Map();let seen=new WeakSet(),budget=0;
 function index(o,depth=0){
  if(!o||typeof o!=='object'||depth>12||seen.has(o)||++budget>12000)return;
  seen.add(o);
  if(o.bvid&&(o.tag||o.tags))tagsById.set(o.bvid,tagsOf(o.tag||o.tags));
  if(o.bvid&&typeof (o.description||o.desc)==='string')descriptions.set(o.bvid,(o.description||o.desc).replace(/<[^>]*>/g,''));
  if(/^BV[a-zA-Z0-9]+$/.test(o.bvid)&&typeof o.title==='string'&&typeof o.author==='string'){
   dataRows.set(o.bvid,[o.title.replace(/<[^>]*>/g,''),String(o.pic||'').replace(/^\/\//,'https://'),o.author,String(o.duration||''),String(o.play??''),dateText(o.pubdate),descriptions.get(o.bvid)||'',tagsById.get(o.bvid)||[]])
  }
  for(const x of Object.values(o))index(x,depth+1)
 }
 index(window.__INITIAL_STATE__);index(window.__NUXT__);index(window.__pinia);
 function extract(doc,publicOnly){
 if(!publicOnly){
  seen=new WeakSet();budget=0;index(window.__INITIAL_STATE__);index(window.__NUXT__);index(window.__pinia)
 }
 const cards=publicOnly?new Map():new Map(dataRows);
 for(let a of doc.querySelectorAll('a[href*="/video/BV"]')){
 if(list.contains(a)||a.closest('aside,footer,.recommend-list,.ad-report,.bili-video-card__ad'))continue;
 const id=a.href.match(/\/video\/(BV\w+)/)?.[1];if(!id)continue;
 const box=a.closest('.bili-video-card,.video-item,.video-list-item')||a.parentElement;
 const name=box.querySelector('h3,.title')?.textContent.trim()||a.title||a.querySelector('img')?.alt;
 const pic=box.querySelector('img');
 const img=pic?.dataset.src||pic?.getAttribute('src')||box.querySelector('source')?.getAttribute('srcset')?.split(' ')[0];
 const read=sel=>box.querySelector(sel)?.textContent.trim()||'';
 let authorName=read('.bili-video-card__info--author,.up-name,.upname');
 if(!authorName){
   const owner=box.querySelector('.bili-video-card__info--owner,a[href*="space.bilibili.com"]')?.cloneNode(true);
   owner?.querySelectorAll('.bili-video-card__info--date,.pubdate').forEach(el=>el.remove());
   authorName=owner?.textContent.trim().replace(/·$/,'').trim()
 }
 if(name&&(!cards.has(id)||box.matches('.bili-video-card,.video-item,.video-list-item')))cards.set(id,[name,img?.replace(/^\/\//,'https://'),authorName||cards.get(id)?.[2]||'',read('.bili-video-card__stats__duration,.duration'),read('.bili-video-card__stats--item,.play-count')||cards.get(id)?.[4]||'',read('.bili-video-card__info--date,.pubdate')||cards.get(id)?.[5]||'',(!publicOnly&&descriptions.get(id))||read('.bili-video-card__info--desc,.desc,.description')||box.querySelector('[data-description]')?.dataset.description,tagsById.get(id)||tagsOf(box.dataset.tags||box.dataset.tag||[...box.querySelectorAll('.video-tag,.tag-name')].map(el=>el.textContent))]);
 }
 return cards;
 }
 const clock=Date.now();
 function timestamp(value){
  if(typeof value==='number')return value<1e12?value*1000:value;
  const text=String(value||'').trim().replace(/^·\s*/,'');
  const ago=text.match(/(\d+)\s*(分钟|小时|天|周|个月|年)前/);
  if(ago)return clock-Number(ago[1])*86400000*({'分钟':1/1440,'小时':1/24,'天':1,'周':7,'个月':30,'年':365}[ago[2]]);
  if(/今天|刚刚/.test(text))return clock;
  if(text.includes('昨天'))return clock-86400000;
  const parts=text.match(/(?:(\d{4})[-年/.])?(\d{1,2})[-月/.](\d{1,2})/);
  if(!parts)return 0;
  const d=new Date(Number(parts[1]||new Date().getFullYear()),Number(parts[2])-1,Number(parts[3]));
  if(!parts[1]&&+d>clock)d.setFullYear(d.getFullYear()-1);
  return +d
 }
 function popularity(row){
  const plays=Math.max(0,playNumber(row[4])||0);
  const date=timestamp(row[5]);
  return .6*Math.min(1,Math.log10(1+plays)/8)+.4*(date?Math.pow(.5,Math.max(0,clock-date)/86400000/180):0)
 }
 function dateText(sec){return sec?new Date(sec*1000).toLocaleDateString('zh-CN'):''}
 let parkedY=null;
 list.addEventListener('click',e=>{if(e.target.closest('a[data-id]'))parkedY=list.scrollTop});
 window.zsRestore=()=>requestAnimationFrame(()=>{if(parkedY!==null)list.scrollTop=parkedY;parkedY=null;if(done)supplement()});
 const merged=new Map(),checked=new Set();
 let fromPublic=false,pages=0,loading=true,scanning=false,done=false,failed=false;
 let unfiltered=false;const status=document.createElement('header');
 const moreTime=20000;
 let deadline=Date.now()+moreTime,fetching=false,stop='',nextPage=page,scrollStart=0;
 const countMatches=()=>unfiltered?merged.size:[...merged.values()].filter(row=>rank(row)).length;
 const batches=new Map();
 let topBatch=0,lastBatch=0,queued='',pull=false,down=false,startX=0;
 function requestMore(mode){
  if(loading||fetching){if(mode==='fresh'||!queued)queued=mode;return}
  if(stop==='本轮搜索已超时'||stop==='加载失败，上滑重试')stop='';
  if(stop){status.textContent=stop;return}
  extend(false,mode==='fresh')
 }
 function drain(){
  if(!queued)return;
  const mode=queued;queued='';
  if(mode==='fresh'||list.scrollHeight-list.scrollTop-list.clientHeight<240)requestMore(mode)
 }
 async function extend(auto=false,fresh=false){
  if(fetching||loading||stop||parkedY!==null||document.hidden)return;
  fetching=true;
  if(!auto)deadline=Date.now()+moreTime;
  const was=countMatches(),prior=new Set(merged.keys());
  const batch=fresh?--topBatch:++lastBatch;
  if(fresh)status.textContent='正在换一批…';
  else if(list.lastElementChild?.tagName==='HEADER')list.lastElementChild.textContent='正在查找更多视频…';
  let duplicates=0;
  try{
   while(!stop&&!document.hidden&&parkedY===null){
    if(Date.now()>=deadline){stop='本轮搜索已超时';break}
    await delay(700);
    if(countMatches()>was||parkedY!==null||document.hidden)break;
    if(Date.now()>=deadline){stop='本轮搜索已超时';break}
    const cards=await getPage(nextPage);
    if(!cards&&!stop){stop='加载失败，上滑重试';break}
    if(stop)break;
    if(cards){
     nextPage++;
     if(!merge(cards)){if(++duplicates>=2){stop='没有更多不同的视频';break}}
     else {
      duplicates=0;
      for(const id of cards.keys())if(!prior.has(id))batches.set(id,batch);
      supplement()
     }
    }
    if(countMatches()>was)break
   }
  }finally{
   fetching=false;
   if(stop)settling=false;
   if(fresh){restore=0;list.scrollTop=0}
   paint();saveCache();
   if(fresh){list.scrollTop=0;if(stop)status.textContent=stop}
   drain()
  }
 }
 function bottom(){
  if(list.scrollHeight-list.scrollTop-list.clientHeight<240)requestMore('more')
 }
 let previousY=0;
 list.addEventListener('scroll',()=>{
  const y=list.scrollTop;
  if(y>previousY&&!stop&&!fetching)bottom();
  previousY=y
 },{passive:true});
 list.style.overscrollBehaviorY='contain';
 list.addEventListener('touchstart',e=>{
  const t=e.touches[0];scrollStart=t.clientY;startX=t.clientX;
  down=list.scrollTop<=1;pull=false
 },{passive:true});
 list.addEventListener('touchmove',e=>{
  const t=e.touches[0],dy=t.clientY-scrollStart;
  if(e.touches.length!==1||Math.abs(t.clientX-startX)>Math.abs(dy)){pull=false;return}
  if(down&&list.scrollTop<=1&&dy>0){
   pull=dy>=72;status.textContent=pull?'松开换一批':'下拉换一批'
  }else{
   pull=false;
   if(dy< -25&&!fetching){down=false;bottom()}
  }
 },{passive:true});
 list.addEventListener('touchend',()=>{
  if(pull&&list.scrollTop<=1)requestMore('fresh');else if(down)note();
  pull=down=false
 },{passive:true});
 list.addEventListener('touchcancel',()=>{pull=down=false;note()},{passive:true});
 list.addEventListener('wheel',e=>{if(e.deltaY>0&&!fetching)bottom()},{passive:true});
 let settling=true;
 setTimeout(()=>{settling=false;if(!list.querySelector(':scope>a'))paint()},12000);
 function pendingResults(){return !stop&&(loading||scanning||fetching||!done||settling&&!fromPublic)}
 function note(){
  if(!list.querySelector(':scope>a')){status.textContent=pendingResults()?'正在搜索…':'搜索结果';return}
  status.textContent=(refresh?(loading?'近期结果':'近期结果 · 刷新失败'):fromPublic?'未携带登录凭据 · '+pages+' 页':'当前网页候选')+' · 相关结果 '+list.querySelectorAll(':scope>a').length+' 条'+(loading?' · 正在合并':scanning?' · 核对标签和简介':failed?' · 部分标签或简介未读取':'');
 }
 function paint(){
  if(parkedY!==null&&document.hidden)return;
  const pos=restore||list.scrollTop;
  const anchor=[...list.querySelectorAll(':scope>a')].find(a=>a.offsetTop+a.offsetHeight>list.scrollTop);
  const delta=anchor?anchor.offsetTop-list.scrollTop:0;
  const ranked=[];
  for(const [id,row] of merged){let match=rank(row)||(unfiltered?[0,'原始候选']:null);if(match)ranked.push({id,row,match,weight:popularity(row)})}
  ranked.sort((a,b)=>(batches.get(a.id)||0)-(batches.get(b.id)||0)||b.match[0]-a.match[0]||b.weight-a.weight||a.row[0].length-b.row[0].length||a.id.localeCompare(b.id));
  list.replaceChildren(status);
  if(!ranked.length){
  const waiting=pendingResults();
  if(!waiting)item('p',stop||(!merged.size?'暂时没有读取到 B 站视频，请重试或查看原网页。':'已读取 '+merged.size+' 个视频，暂未匹配到全部关键词。'),list);
  if(!waiting){
   const tools=item('nav','',list);
   const retry=item('a','重新加载',tools),rawLink=item('a','查看 B 站原搜索页',tools);
   const u=new URL(url);u.searchParams.set('zs_retry',Date.now());retry.href=u.href;
   u.searchParams.set('zs_raw','1');rawLink.href=u.href;
   if(merged.size){
    const show=item('button','展开本页未匹配的视频',list);
    show.style.cssText='background:#fff0f6;border:none;border-radius:12px;padding:12px;color:#bd3561';
    show.onclick=()=>{unfiltered=true;paint()}
   }
  }
 }
  for(const {id,row:[name,img,author,duration,count,date,desc],match} of ranked){
 let a=document.createElement('a');a.href='https://www.bilibili.com/video/'+id+'/';
 let f=document.createElement('figure');a.append(f);
 if(img&&img.startsWith('https://')){let i=new Image();i.loading='lazy';i.decoding='async';i.src=img;f.append(i)}
 if(duration){let d=document.createElement('em');d.textContent=duration;f.append(d)}
 let t=document.createElement('span'),n=document.createElement('b');n.textContent=name;t.append(n);
 const when=date.replace(/^·/,'').trim();
 let up=author||'';
 if(when&&up.endsWith(when)&&/·\s*$/.test(up.slice(0,-when.length)))up=up.slice(0,-when.length).replace(/\s*·\s*$/,'');
 for(let line of [up,[shortPlays(count),when].filter(Boolean).join(' · ')])if(line){let el=document.createElement('small');el.textContent=line;t.append(el)}
 const hit=item('small',match[1],t);hit.style.color='#c93968';
 if(match[2]&&desc){
  const term=terms.find(k=>!has(norm(name),k)),at=Math.max(0,norm(desc).indexOf(term));
  const snippet=item('small',(at>7?'…':'')+desc.slice(Math.max(0,at-7),at+28),t);
  snippet.style.whiteSpace='normal';snippet.style.maxHeight='34px'
 }
 a.dataset.id=id;a.append(t);list.append(a);
 }
 if(!ranked.length&&pendingResults()){note();return}
 if(ranked.length){
  const footer=item('header',stop||(loading||fetching?'正在查找更多视频…':'上滑查看更多'),list);
  footer.style.textAlign='center'
 }
 note();
 const replacement=anchor&&pos>0&&list.querySelector('[data-id="'+anchor.dataset.id+'"]');
 list.scrollTop=replacement?replacement.offsetTop-delta:pos;
 if(list.scrollTop>=restore-1)restore=0
 }
 const cacheKey='zsPublicPagesV4';
 function loadCache(){
  try{
   const cache=JSON.parse(sessionStorage.getItem(cacheKey)||'[]');
   return cache.filter(x=>Date.now()-x.time<120000)
  }catch{return []}
 }
 function saveCache(){
  if(!fromPublic||!pages||![...merged.values()].some(row=>rank(row)))return;
  try{
   const old=loadCache().filter(x=>x.key!==location.search).slice(0,4);
   sessionStorage.setItem(cacheKey,JSON.stringify([{key:location.search,time:Date.now(),pages,rows:[...merged]},...old]))
  }catch{}
 }
 const cached=loadCache().find(x=>x.key===location.search);
 if(window.zsFast&&!cached){const target=new URL(location.href);target.searchParams.set('zs_retry',Date.now());location.replace(target.href);return}
 let refresh=false;
 if(cached&&Array.isArray(cached.rows)){
  for(const [id,row] of cached.rows)if(/^BV\w+$/.test(id)&&Array.isArray(row)&&typeof row[0]==='string')merged.set(id,row);
  if(merged.size){fromPublic=true;pages=cached.pages;refresh=true;paint()}
 }
 let observer,scheduled=false;
 function local(){
  if(fromPublic&&(!done||[...merged.values()].some(row=>rank(row))))return;
  let changed=false;
  for(const [id,row] of extract(document,false)){
   const old=merged.get(id);
   if(old&&!row[7]?.length)row[7]=old[7]||[];
   if(old&&!row[6])row[6]=old[6];
   if(!old||(!old[2]&&row[2])||old[0]!==row[0]||(!old[6]&&row[6])||(!old[1]&&row[1])){merged.set(id,row);changed=true}
  }
  if(changed){paint();if(done)supplement()}
 }
 {
  local();
  observer=new MutationObserver(ms=>{
   if(!list.isConnected){if(!window.focusReady||document.getElementById("focusList")){observer.disconnect();return}document.body.append(list)}
   if(scheduled||!ms.some(m=>!list.contains(m.target)&&m.addedNodes.length))return;
   scheduled=true;setTimeout(()=>{scheduled=false;local()},16)
  });
  observer.observe(document.body,{childList:true,subtree:true});
  setTimeout(()=>observer.disconnect(),30000)
 }
 const delay=n=>new Promise(resolve=>setTimeout(resolve,n));
 async function fetchPublic(target,limit=3500){
  const abort=new AbortController(),timer=setTimeout(()=>abort.abort(),limit);
  try{
   const response=await fetch(target,{credentials:'omit',cache:'no-store',referrerPolicy:'no-referrer',signal:abort.signal});
   if(!response.ok){if([403,412,429].includes(response.status)&&String(target).includes("search.bilibili.com"))stop="B 站暂时限制请求，请稍后重试";throw Error()}
   return await response.text()
  }finally{clearTimeout(timer)}
 }
 let errors=0;
 async function supplement(){
  if(scanning||errors>=2||checked.size>=20)return;
  scanning=true;note();
  async function worker(){
   while(!stop&&parkedY===null&&!document.hidden&&errors<2&&checked.size<20){
    const entry=[...merged].find(([id,row])=>!checked.has(id)&&!row[8]&&(!row[6]||!row[7]?.length)&&(rank(row)?.[0]??0)<1);
    if(!entry)break;
    const [id,row]=entry;checked.add(id);
    try{
     const data=JSON.parse(await fetchPublic('https://api.bilibili.com/x/web-interface/view/detail?bvid='+id));
     if(data.code!==0){errors=2;failed=true;break}
     const detail=data.data;
     row[2]=row[2]||detail.View?.owner?.name||detail.owner?.name||"";
     row[6]=detail.View?.desc||detail.desc||row[6]||'';
     row[7]=tagsOf([...(row[7]||[]),...tagsOf(detail.Tags||detail.tags||detail.View?.tag)]);
     row[8]=Array.isArray(detail.Tags)||Array.isArray(detail.tags);
     if(!row[8])failed=true;
     if(rank(row))paint()
    }catch{errors++;failed=true}
    await delay(300)
   }
  }
  await Promise.all([worker(),worker()]);
  scanning=false;
  failed=failed||checked.size>=20&&[...merged.values()].some(row=>!row[8]&&!rank(row));
  if(done){paint();if(!refresh)saveCache()}else note()
 }
 async function getPage(n,kw){
  try{
   const target=new URL(url);target.searchParams.set('page',n);if(kw)target.searchParams.set('keyword',kw);
   const html=await fetchPublic(target,Math.max(100,Math.min(4500,deadline-Date.now())));
   const doc=new DOMParser().parseFromString(html,'text/html');
   if(/验证码|安全验证/.test(doc.title)){if(!kw)stop='需要先在 B 站原搜索页完成验证';return null}
   if(!kw&&doc.querySelector('.search-empty,.no-result,.empty-state'))stop='没有更多搜索结果';
   const cards=extract(doc,true);return cards.size?cards:null
  }catch{return null}
 }
 function merge(cards){
  if(!cards)return false;
  const before=merged.size;
  for(const [id,row] of cards)if(!merged.has(id))merged.set(id,row);
  if(merged.size===before)return false;
  pages++;return true
 }
 async function collect(){
  const other=alternate?getPage(page,alternate):null;
  const earlySecond=other?null:getPage(page+1);
  const first=await getPage(page);
  const priorMatches=[...merged].filter(([id,row])=>rank(row));
  if(first){
   
   const stale=refresh?new Map(merged):null;
   if(stale)for(const [id,row] of first)if(stale.has(id)){const old=stale.get(id);row[6] ||=old[6];if(!row[7]?.length)row[7]=old[7];row[8]=old[8]}
   merged.clear();fromPublic=true;pages=0;merge(first);
   if(!refresh&&(!priorMatches.length||[...merged.values()].some(row=>rank(row))))paint();
   const second=earlySecond||getPage(page+1),third=getPage(page+2);
   if(!refresh)supplement();
   merge(await second);{
    if(!refresh&&(!priorMatches.length||[...merged.values()].some(row=>rank(row))))paint();
    merge(await third)
   }
   if(stale)for(const [id,row] of merged)if(stale.has(id)){const old=stale.get(id);row[6] ||=old[6];if(!row[7]?.length)row[7]=old[7];row[8]=old[8]}
   refresh=false;saveCache()
  }
  if(other){
   const extra=await other;
   if(extra){
    if(!fromPublic){fromPublic=true;merged.clear();pages=1}
    for(const [id,row] of extra)if(!merged.has(id))merged.set(id,row)
   }
  }
  if(fromPublic&&![...merged.values()].some(row=>rank(row))){
   for(const [id,row] of [...priorMatches,...extract(document,false)])if(rank(row))merged.set(id,row)
  }
  nextPage=first?page+3:page+1;
  loading=false;done=true;if(!fromPublic)local();supplement();
  paint();
  if(queued)drain();else if(!countMatches())extend(true)
 }
 collect();
}else{
 const panel=document.createElement('section');panel.id='zsPanel';
 panel.innerHTML=` <div id="zsInfo"><strong></strong><div id="zsStats"></div><div id="zsBy"><p></p><button id="zsFav">＋ 收藏</button></div><div id="zsPick" hidden></div><details id="zsSeason" hidden></details><details id="zsParts" hidden></details><div id="zsDesc"></div><button id="zsMore">展开简介</button></div>`;
 document.body.append(panel);
 style.textContent+=`
 html,body{background:white!important;overflow:hidden!important}
 #zsPanel{color:#242633;font:15px/1.5 system-ui}
 #zsPanel *{box-sizing:border-box}
 #zsPanel button{background:none;border:none;min-height:38px}
 #zsPanel #zsInfo{height:100%;overflow:auto}
 #zsPanel strong{font:600 17px/1.5 system-ui}
 #zsPanel #zsInfo{padding:16px;color:#242633;font:16px/1.5 sans-serif;overflow-wrap:anywhere;min-height:40vh}
 #zsBy{display:flex;align-items:center;justify-content:space-between;margin:8px 0}
 #zsBy p{margin:0;flex:1}
 #zsPanel #zsFav,#zsPanel #zsPick button{background:#fff0f5;color:#c93165;border-radius:18px;font-size:14px;height:36px;padding:0 16px}
 #zsDesc{color:#555a65;font-size:14px;line-height:22px;white-space:pre-line;display:-webkit-box;-webkit-box-orient:vertical;-webkit-line-clamp:2;overflow:hidden}
 #zsDesc.expanded{display:block}
 #zsPanel #zsMore{padding:0;color:#bd3661;font-size:13px}
 #zsPick{background:#f6f7f9;padding:14px;border-radius:12px;font-size:14px;margin-bottom:12px}
 #zsPick label{display:flex;align-items:center;gap:10px;padding:10px 0}
 #zsPick input{accent-color:#e84f80;width:18px;height:18px}
 #zsPanel [hidden]{display:none!important}
 #zsPanel{font:16px/1.45 system-ui,sans-serif}
 #zsPanel button{background:transparent;color:inherit;font:inherit;border:0;padding:0 10px;height:46px;min-width:48px;touch-action:manipulation}
 #zsPanel #zsInfo{position:absolute;inset:0;min-height:0;overflow:auto;padding:18px 18px 42px;background:white;color:#1c2028}
 #zsInfo strong{display:block;font:600 17px/1.55 system-ui;letter-spacing:.1px}
 #zsInfo #zsBy{padding:14px 0 16px;margin:0 0 15px;border-bottom:1px solid #eef0f4}
 #zsBy p{font:500 14px system-ui;color:#464b56}
 #zsPanel #zsFav{font-weight:600;padding:0 18px;font-size:13px;color:#ca3463;background:#fff0f5}
 #zsInfo #zsDesc{font:14px/1.75 system-ui;color:#636975}
 #zsOptions{margin-top:18px;border-top:1px solid #eee;font:14px system-ui;color:#545763}
 #zsOptions summary{padding:14px 0;cursor:pointer}
 #zsOptions label{display:grid;grid-template-columns:75px 1fr 46px;gap:10px;padding:10px 0;align-items:center}
 #zsOptions input{width:100%;min-width:0;accent-color:#ef597e}

 `;
 const $=id=>panel.querySelector(id);
 function notice(text){fav.title=text}
 const desc=$('#zsDesc'),pick=$('#zsPick'),fav=$('#zsFav');
 const bv=identity;
 let info=state&&(!identity||state.bvid===identity||'av'+state.aid===identity)?state:{},aid=info.aid;
 if(!bv&&!aid)fav.hidden=true;
 const creator=$('#zsBy p'),drawer=item('section','',panel);
 drawer.id='zsUploads';drawer.hidden=true;
 const bar=item('header','',drawer),closeList=item('button','‹ 返回视频',bar),person=item('b','',bar);
 const rows=item('div','',drawer),more=item('button','加载更多',drawer);
 let mid='',opened='',source='',pageNum=1,cursor='',busyList=false,resume=false;
 const locate=item('button','定位当前视频',bar);
 locate.id='zsLocate';locate.style.marginLeft='auto';
 let locating=false,run=0;
 const jump=()=>{
  const current=rows.querySelector('[aria-current]');
  if(!current)return false;
  drawer.scrollTop=Math.max(0,current.offsetTop-drawer.clientHeight/2+current.offsetHeight/2);
  current.style.background='#ffedf3';return true
 };
 locate.onclick=async()=>{
  const ticket=++run;
  if(locating){locating=false;locate.textContent='定位当前视频';return}
  locating=true;locate.textContent='定位中 · 停止';
  const end=Date.now()+20000;
  while(ticket===run&&!drawer.hidden){
   if(jump()){locate.textContent='定位当前视频';break}
   if(Date.now()>end||(!busyList&&!canLoad)){
    locate.textContent=Date.now()>end?'超时 · 继续定位':'未找到 · 重试';
    if(!busyList&&!canLoad&&!more.disabled)more.click();
    break
   }
   if(!busyList)nextUploads();
   await new Promise(resolve=>setTimeout(resolve,450))
  }
  if(ticket===run)locating=false
 };
 const displayed=new Set();
 style.textContent+=`
 #zsPanel #zsBy p{cursor:pointer;min-width:0;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;padding:10px 0}
 #zsBy p::after{content:'  ·  其他投稿 ›';color:#c93968;font-size:13px}
 #zsPanel #zsUploads{position:absolute;inset:0;background:white;color:#232633;overflow:auto;z-index:10;padding:0 15px 24px;font:15px/1.45 system-ui}
 #zsUploads header{position:sticky;top:0;display:flex;align-items:center;gap:14px;background:white;border-bottom:1px solid #eee;z-index:1}
 #zsUploads header b{white-space:nowrap;overflow:hidden;text-overflow:ellipsis}
 #zsPanel #zsUploads button{color:#c93968;flex:none;padding:0;font-size:14px}
 #zsUploads>button{width:100%}
 #zsUploads a{display:grid;grid-template-columns:39% minmax(0,1fr);align-items:center;gap:12px;padding:13px 0;border-bottom:1px solid #eee;text-decoration:none;color:inherit}
 #zsUploads img{width:100%;aspect-ratio:16/9;border-radius:8px;object-fit:cover;background:#f5f5f7}
 #zsUploads span{overflow-wrap:anywhere}
 #zsUploads small{display:block;margin-top:6px;color:#777e89}
 `;
 function authorId(){
   const link=document.querySelector('a.up-name[href],.up-info-container a[href*="space.bilibili.com"],.up-info a[href*="space.bilibili.com"]');
   const id=String(info?.owner?.mid||link?.href.match(/space\.bilibili\.com\/(\d+)/)?.[1]||'');
   return /^[1-9]\d*$/.test(id)?id:''
 }
 let canLoad=false,originY=null;
 function nearBottom(){
  if(!locating&&!drawer.hidden&&canLoad&&!busyList&&drawer.scrollHeight-drawer.scrollTop-drawer.clientHeight<200)nextUploads()
 }
 drawer.addEventListener('scroll',nearBottom,{passive:true});
 drawer.addEventListener('touchstart',e=>{originY=e.touches[0]?.clientY},{passive:true});
 drawer.addEventListener('touchmove',e=>{
  if(originY!=null&&originY-e.touches[0]?.clientY>24){originY=null;nearBottom()}
 },{passive:true});
 drawer.addEventListener('wheel',e=>{if(e.deltaY>0)nearBottom()},{passive:true});
 async function nextUploads(){
  if(busyList)return;
  busyList=true;canLoad=false;more.disabled=true;more.textContent='正在加载…';
  try{
   if(!mid){await loadInfo();mid=authorId();if(!mid)throw Error()}
   person.textContent=creator.textContent||'其他投稿';
   let items,hasMore;
   if(source!=='feed'){
    try{
     const data=await api('space/arc/search?mid='+mid+'&pn='+pageNum+'&ps=30&order=pubdate');
     if(!Array.isArray(data?.list?.vlist))throw Error();
     items=data.list.vlist;source='arc';
     hasMore=data.page?.count!=null?pageNum*30<data.page.count:items.length===30;
     pageNum++
    }catch(e){if(source==='arc')throw e;source='feed'}
   }
   if(source==='feed'){
    const feed=await api('polymer/web-dynamic/v1/feed/space?host_mid='+mid+'&offset='+encodeURIComponent(cursor));
    if(!Array.isArray(feed?.items))throw Error();
    items=feed.items.filter(x=>x.type==='DYNAMIC_TYPE_AV'&&String(x.modules?.module_author?.mid)===mid).map(x=>{
     const a=x.modules.module_dynamic?.major?.archive;
     return {bvid:a?.bvid,title:a?.title,pic:a?.cover,created:x.modules.module_author.pub_ts,mid}
    });
    hasMore=feed.has_more&&feed.offset&&cursor!==String(feed.offset);cursor=String(feed.offset||'')
   }
   for(const m of items){
    const id=m.bvid;
    if(String(m.mid)!==mid||!/^BV[a-zA-Z0-9]+$/.test(id)||displayed.has(id))continue;
    displayed.add(id);
    const a=item('a','',rows);a.href='https://www.bilibili.com/video/'+id+'/';
    if(id===bv||id===info.bvid||(aid&&Number(m.aid)===Number(aid))){
     a.setAttribute('aria-current','true');a.style.background='#fff1f6';
     a.onclick=e=>{e.preventDefault();window.zsCloseUploads()};
     m.title='当前视频 · '+(m.title||id)
    }
    const img=item('img','',a);img.loading='lazy';img.alt='';
    if(m.pic)img.src=m.pic.replace(/^http:/,'https:');
    const t=item('span',m.title||id,a);
    item('small',[m.created?new Date(m.created*1000).toLocaleDateString('zh-CN'):'',m.length].filter(Boolean).join(' · '),t)
   }
   canLoad=!!hasMore;more.disabled=true;more.style.color='#818692';
   more.textContent=hasMore?'上滑加载更早的投稿':displayed.size?'已显示可读取的投稿':'暂无其他可读取的视频'
  }catch(e){canLoad=false;more.style.color='#c93968';more.disabled=false;more.textContent='读取失败，点此重试'}
  finally{busyList=false}
 }
 more.onclick=nextUploads;
 window.zsCloseUploads=()=>{
   if(drawer.hidden)return false;
   drawer.hidden=true;run++;locating=false;locate.textContent="定位当前视频";
   
   return true
 };
 closeList.onclick=window.zsCloseUploads;
 creator.setAttribute('role','button');creator.tabIndex=0;
 creator.onclick=()=>{


   drawer.hidden=false;
   if(!opened){opened='yes';mid=authorId();nextUploads()}
 };
 creator.onkeydown=e=>{if(e.key==='Enter')creator.click()};
 const stats=$('#zsStats'),parts=$('#zsParts');
 let rendered='';
 style.textContent+=`
 #zsStats{color:#797e89;margin-top:7px;font:13px/1.6 system-ui}
 #zsParts{margin:0 0 14px;padding:12px;background:#f7f8fa;border-radius:14px;font:14px system-ui}
 #zsParts summary{cursor:pointer;font-weight:600;color:#31323a}
 #zsParts div{max-height:245px;overflow:auto;margin-top:8px}
 #zsParts a{display:flex;gap:10px;padding:12px 4px;text-decoration:none;color:#383c47;border-top:1px solid #e8e9ef;align-items:center}
 #zsParts a[aria-current]{color:#ca3765;font-weight:600}
 #zsParts span{flex:1;min-width:0;overflow-wrap:anywhere}#zsParts small{color:#747985}
 #zsSeason{margin:0 0 14px;padding:12px;background:#f7f8fa;border-radius:14px;font:14px system-ui}
 #zsSeason summary{cursor:pointer;font-weight:600;color:#31323a}
 #zsSeason div{max-height:245px;overflow:auto;margin-top:8px}
 #zsSeason a{display:flex;gap:10px;padding:12px 4px;text-decoration:none;color:#383c47;border-top:1px solid #e8e9ef;align-items:center}
 #zsSeason a[aria-current]{color:#ca3765;font-weight:600}
 #zsSeason span{flex:1;min-width:0;overflow-wrap:anywhere}#zsSeason small{color:#747985}
 #zsSeason div{position:relative}
 #zsSeason b{display:block;padding:12px 0 6px;color:#717684;font-size:12px}
 #zsSeason summary{overflow-wrap:anywhere}
 `;
 const seasonBox=$('#zsSeason');
 let seasonDone=false,seasonPending=false;
 function renderSeason(season){
   if(!season||seasonDone)return;
   const sections=Array.isArray(season.sections)&&season.sections.length?season.sections:[season];
   const episodes=[],seen=new Set();
   const part=Number(params.get('p'))||1;
   for(const section of sections){
     if(!Array.isArray(section?.episodes))continue;
     for(const ep of section.episodes){
       if(!ep)continue;
       const av=String(ep.aid||ep.arc?.aid||'');
       const id=valid(ep.bvid)||valid(ep.arc?.bvid)||valid('av'+av);
       if(!id)continue;
       const same=id===bv||id===info.bvid||(av&&av===String(info.aid));
       const sub=Number(ep.page?.page)||1;
       const key=(av||id)+'-'+sub;
       if(seen.has(key))continue;
       seen.add(key);
       episodes.push({id,same,sub,section,title:ep.title||ep.arc?.title||ep.page?.part||id,len:ep.arc?.duration||ep.page?.duration||ep.duration});
     }
   }
   if(!episodes.length)return;
   seasonDone=true;
   let active=episodes.findIndex(e=>e.same&&e.sub===part);
   if(active<0)active=episodes.findIndex(e=>e.same);
   seasonBox.hidden=false;seasonBox.replaceChildren();
   item('summary','合集  '+(active<0?'共 '+episodes.length+' 集':(active+1)+' / '+episodes.length)+'  ·  '+(season.title||'视频合集'),seasonBox);
   const list=item('div','',seasonBox);
   let current=null;
   seasonBox.ontoggle=()=>{
     if(!seasonBox.open)return;
     if(!list.childElementCount){
       let last=null;
       episodes.forEach((e,i)=>{
         if(sections.length>1&&last!==e.section&&e.section.title)item('b',e.section.title,list);
         last=e.section;
         const a=item('a',String(i+1),list);
         a.href='https://www.bilibili.com/video/'+e.id+'/?p='+e.sub+'&zs_season=1';
         item('span',e.title,a);
         if(Number(e.len)>0)item('small',Math.floor(e.len/60)+':'+String(Math.floor(e.len%60)).padStart(2,'0'),a);
         if(i===active){current=a;a.setAttribute('aria-current','page');a.onclick=ev=>ev.preventDefault()}
       });
     }
     if(current)list.scrollTop=Math.max(0,current.offsetTop-list.clientHeight/3)
   }
 }
 function showCollection(){
   renderSeason(info.ugc_season);
   if(seasonDone||seasonPending||!Number(info.season_id||info.ugc_season?.id)||!aid)return;
   seasonPending=true;
   seasonBox.hidden=false;seasonBox.textContent='正在读取合集…';
   api('web-interface/view/detail?aid='+encodeURIComponent(aid)).then(x=>renderSeason(x?.View?.ugc_season||x?.ugc_season)).catch(()=>{}).finally(()=>{
     seasonPending=false;
     if(!seasonDone){
       seasonBox.replaceChildren();
       item('summary','合集  ·  '+(info.ugc_season?.title||'视频合集'),seasonBox);
       item('button','目录暂时不可用，点此重试',seasonBox).onclick=showCollection
     }
   })
 }
 function renderParts(){
  const when=Number(info.pubdate),views=info.stat?.view;
  const date=when?new Date(when*1000).toLocaleString('zh-CN',{year:'numeric',month:'2-digit',day:'2-digit',hour:'2-digit',minute:'2-digit',hour12:false}):document.querySelector('.pubdate,.pubdate-ip-text')?.textContent.trim();
  const count=shortPlays(views??document.querySelector('.view-text,.video-data-list .view')?.textContent);
  stats.textContent=[count,date].filter(Boolean).join('   ·   ');
  const pages=info.pages||[];
  if(pages.length<2)return;
  const current=Number(new URL(location.href).searchParams.get('p'))||1;
  const key=bv+'-'+current+'-'+pages.length;
  if(rendered===key)return;
  rendered=key;parts.hidden=false;parts.replaceChildren();
  const active=pages.find(x=>x.page===current)||pages[current-1];
  item('summary',(seasonBox.hidden?'选集  ':'分 P  ')+current+' / '+pages.length+'  ·  '+(active?.part||''),parts);
  const box=item('div','',parts);
  pages.forEach((ep,i)=>{
   const n=ep.page||i+1,a=item('a','P'+n,box);
   a.href='https://www.bilibili.com/video/'+(info.bvid||bv)+'/?p='+n;
   item('span',ep.part||'第 '+n+' 集',a);
   if(ep.duration)item('small',Math.floor(ep.duration/60)+':'+String(ep.duration%60).padStart(2,'0'),a);
   if(n===current){a.setAttribute('aria-current','page');a.onclick=e=>e.preventDefault()}
   else a.onclick=e=>{e.preventDefault();e.stopPropagation();location.assign(a.href)}
  });
  parts.ontoggle=()=>{if(parts.open){const a=box.querySelector('[aria-current]');if(a)box.scrollTop=a.offsetTop-box.firstChild.offsetTop}}
 }
 function renderInfo(){
  showCollection();renderParts();
  $('strong').textContent=info.title||document.querySelector('h1')?.textContent.trim()||document.title.split('_哔哩')[0];
  $('p').textContent=info.owner?.name||document.querySelector('.up-name,.username')?.textContent.trim()||'UP 主';
  desc.textContent=info.desc||document.querySelector('#v_desc .desc-info-text,.basic-desc-info')?.textContent.trim()||'暂无简介';
  $('#zsMore').hidden=desc.textContent==='暂无简介'||(desc.scrollHeight<=desc.clientHeight+1&&!desc.classList.contains('expanded'));
 }
 $('#zsMore').onclick=()=>{$('#zsMore').textContent=desc.classList.toggle('expanded')?'收起':'展开简介'};
 renderInfo();
 const isFav=f=>Number(f.fav_state)===1;
 const updateFav=fs=>{fav.textContent=fs.some(isFav)?'已收藏':'＋ 收藏'};
 async function loadInfo(){
  try{
   if(!aid||!info.title||info.desc==null||!info.owner?.mid||!info.pubdate||info.stat?.view==null||!Array.isArray(info.pages)){
    if(!bv)return;info={...info,...await api('web-interface/view?'+(bv.startsWith('av')?'aid='+bv.slice(2):'bvid='+bv))};aid=info.aid;
   }
   renderInfo();
   if(uid&&aid)updateFav(await folders(aid))
  }catch(e){renderInfo()}
 }
 loadInfo();
 fav.onclick=async()=>{
  if(!pick.hidden){pick.hidden=true;return}
  pick.hidden=false;pick.textContent='正在读取…';
  if(!uid){const a=item('a','登录 B 站后收藏',pick);a.href='https://passport.bilibili.com/';return}
  try{
   if(!aid)await loadInfo();
   if(!aid)throw Error();
   const fs=await folders(aid);updateFav(fs);
   pick.replaceChildren();item('b','选择 B 站收藏夹',pick);
   if(!fs.length){item('div','请先在 B 站创建收藏夹',pick);return}
   const inputs=fs.map(f=>{
    const row=item('label','',pick),box=item('input','',row);
    box.type='checkbox';box.checked=isFav(f);item('span',f.title,row);return box
   });
   const save=item('button','保存',pick),status=item('div','',pick);
   save.onclick=async()=>{
    const add=[],del=[];
    fs.forEach((f,i)=>{if(inputs[i].checked!==isFav(f))(inputs[i].checked?add:del).push(f.id)});
    if(!add.length&&!del.length){pick.hidden=true;return}
    const csrf=cookie('bili_jct');
    if(!csrf||cookie('DedeUserID')!==uid){status.textContent='登录状态已变化，请重新登录';return}
    save.disabled=fav.disabled=true;inputs.forEach(i=>i.disabled=true);status.textContent='保存中…';
    try{
     await api('v3/fav/resource/deal',new URLSearchParams({rid:aid,type:2,add_media_ids:add.join(','),del_media_ids:del.join(','),csrf}));
     const after=await folders(aid);
     updateFav(after);
     if(!fs.every((f,i)=>after.some(x=>String(x.id)===String(f.id)&&isFav(x)===inputs[i].checked)))throw Error();
     pick.hidden=true;notice('已同步到 B 站')
    }catch(e){status.textContent='未能确认结果，请关闭后重新查看';save.hidden=true}
    finally{fav.disabled=false}
   };
   pick.scrollIntoView({block:'nearest'})
  }catch(e){pick.textContent='无法读取收藏夹，请检查登录后重试'}
 };
 const opts=item('details','',$('#zsInfo'));
 opts.id='zsOptions';
 item('summary','弹幕设置',opts);
 const ranges=[];
 const config=[['small','小窗字号',30,120,60],['full','全屏字号',40,150,100],['opacity','不透明度',10,100,85],['area','显示区域',20,100,100]];
 let queued=false;
 function apply(){
   queued=false;
   window.ZsOptions?.settings(...ranges.map(x=>Number(x.value)))
 }
 for(const [i,[key,title,min,max,initial]] of config.entries()){
   const row=item('label',title,opts),range=item('input','',row),value=item('span','',row);
   range.type='range';range.min=min;range.max=max;range.step=5;
   range.value=window.zsDefaults?.[i]??initial;
   try{range.value=localStorage.getItem('zsDM_'+key)||range.value}catch{}
   ranges.push(range);value.textContent=range.value+'%';
   range.oninput=()=>{value.textContent=range.value+'%';if(!queued){queued=true;requestAnimationFrame(apply)}};
   range.onchange=()=>{try{localStorage.setItem('zsDM_'+key,range.value)}catch{}};
 }
 apply();
 return 'zsWatch';
}
})()
