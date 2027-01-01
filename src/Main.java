package app.focus.bsearch;
import android.app.*;
import android.os.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import android.webkit.*;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import java.util.Scanner;
public class Main extends Activity {
 LinearLayout root,bar,top; TextView prev,favs,watch; final String watched="https://api.bilibili.com/zs-watch/"; java.util.HashSet<String> prior=new java.util.HashSet<>(); WebView web,parked; EditText q; TextView title,action,status,account,retry; boolean login,video; String mobile,desktop;
 final String shelf="https://api.bilibili.com/zs-folders/";
 String results="",script,selected="";
 void remember(Uri u){
  if(!"www.bilibili.com".equals(u.getHost())&&!"m.bilibili.com".equals(u.getHost()))return;
  java.util.regex.Matcher m=java.util.regex.Pattern.compile("^/video/(BV[a-zA-Z0-9]+|av[0-9]+)").matcher(u.getPath()==null?"":u.getPath());
  if(m.find())selected=m.group(1);
 }
 void launch(Uri u){
   startActivityForResult(new android.content.Intent(this,Cinema.class).putExtra("link",u.toString()).putExtra("ua",desktop),24);
 }
 protected void onActivityResult(int code,int result,android.content.Intent data){
   super.onActivityResult(code,result,data);
   if(code==24&&web!=null){
     web.evaluateJavascript("window.zsRestore?.()",null);
     if(result==RESULT_FIRST_USER)account.performClick();
   }
 }
 void adapt(WebView v,String url){
  if(!url.equals(v.getUrl())||v.getVisibility()!=0)return;
  v.evaluateJavascript("window.zsRequested='"+selected+"';"+script,x->{
   if(v.getVisibility()!=0||!url.equals(v.getUrl()))return;
   if(!login)v.scrollTo(0,0);
   v.postVisualStateCallback(loadId,new WebView.VisualStateCallback(){
    public void onComplete(long id){
     if(id!=loadId||!url.equals(v.getUrl())||v.getVisibility()!=0)return;
     status.setVisibility(8);v.setAlpha(1);
    }
   });
  });
 } long loadId; View full; WebChromeClient.CustomViewCallback callback;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(String s,int size){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(0xff252737);v.setGravity(17);v.setPadding(dp(10),0,dp(10),0);return v;
 }
 void round(View v,int color){GradientDrawable d=new GradientDrawable();d.setCornerRadius(dp(16));d.setColor(color);v.setBackground(d);}
 public void onCreate(Bundle b){
  super.onCreate(b);setVolumeControlStream(android.media.AudioManager.STREAM_MUSIC);
  try(Scanner s=new Scanner(getAssets().open("focus.js"),"UTF-8")){script=s.useDelimiter("\\A").next();}catch(Exception e){throw new RuntimeException(e);}
  root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(-1);setContentView(root);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());return i;});
  top=new LinearLayout(this);root.addView(top,-1,dp(42));
  action=label("‹  返回",15);action.setOnClickListener(v->onBackPressed());top.addView(action,-2,-1);
  top.addView(new View(this),new LinearLayout.LayoutParams(0,-1,1));
  watch=label("观看历史",14);top.addView(watch,-2,-1);
  watch.setOnClickListener(v->{if(!signed()){account.performClick();return;}results=watched;open(results);});
  favs=label("收藏夹",15);top.addView(favs,-2,-1);
  favs.setOnClickListener(v->{
   if(!signed()){account.performClick();return;}
   String c=CookieManager.getInstance().getCookie("https://www.bilibili.com/");
   java.util.regex.Matcher m=java.util.regex.Pattern.compile("(?:^|; *)DedeUserID=([0-9]+)").matcher(c);
   if(m.find()){results=shelf;open(results);}
  });
  retry=label("刷新",15);retry.setOnClickListener(v->{if(results.equals(shelf)&&!video)open(shelf);else web.reload();});top.addView(retry,-2,-1);
  account=label("登录 B 站",15);account.setTextColor(0xffd33866);top.addView(account,-2,-1);
  account.setOnClickListener(v->{
    if(login){backToList();return;}
    if(signed())new AlertDialog.Builder(this).setMessage("清除纯净b站中的 B 站登录状态？").setPositiveButton("退出登录",(d,i)->{
      web.stopLoading();home();WebStorage.getInstance().deleteAllData();CookieManager.getInstance().removeAllCookies(x->home());
    }).setNegativeButton("取消",null).show();
    else open("https://passport.bilibili.com/h5-app/passport/login?gourl=https%3A%2F%2Fwww.bilibili.com%2F");
  });
  title=label("纯净B站",38);title.setTextColor(0xffed507e);title.setTypeface(null,1);root.addView(title,-1,dp(154));
  bar=new LinearLayout(this);bar.setPadding(dp(8),dp(8),dp(6),dp(4));root.addView(bar,-1,dp(62));
  prev=label("‹",30);prev.setContentDescription("返回首页");prev.setOnClickListener(v->home());bar.addView(prev,dp(40),-1);
  q=new EditText(this);q.setSingleLine();q.setHint("搜索 B 站视频");q.setTextSize(16);q.setPadding(dp(16),0,dp(8),0);round(q,0xfff4f5f8);
  q.setImeOptions(3);q.setOnEditorActionListener((v,id,event)->{search(1);return true;});
  bar.addView(q,new LinearLayout.LayoutParams(0,-1,1));
  TextView go=label("搜索",16);go.setTextColor(0xffd33866);go.setOnClickListener(v->search(1));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(60),-1);p.leftMargin=0;bar.addView(go,p);
  initHistory();
  status=label("正在加载…",14);root.addView(status,-1,dp(48));
  createBrowser();home();
  if(b==null){
   android.content.Intent in=getIntent();externalLaunch=android.content.Intent.ACTION_VIEW.equals(in.getAction())||android.content.Intent.ACTION_SEND.equals(in.getAction());
   if(android.content.Intent.ACTION_VIEW.equals(in.getAction()))receive(in.getDataString());
   else if(android.content.Intent.ACTION_SEND.equals(in.getAction())){
     CharSequence value=in.getCharSequenceExtra(android.content.Intent.EXTRA_TEXT);
     receive(value==null?null:value.toString());
   }
  }
  title.setOnLongClickListener(v->{
    try{startActivity(new android.content.Intent("android.settings.APP_OPEN_BY_DEFAULT_SETTINGS",Uri.parse("package:"+getPackageName())));}
    catch(Exception e){startActivity(new android.content.Intent("android.settings.APPLICATION_DETAILS_SETTINGS",Uri.parse("package:"+getPackageName())));}
    return true;
  });
 }
 boolean checkClip,externalLaunch;
 public void onWindowFocusChanged(boolean focus){
   super.onWindowFocusChanged(focus);
   if(!focus||!checkClip)return;
   checkClip=false;
   String clip=ClipboardVideo.read(this,login||externalLaunch);
   externalLaunch=false;
   if(clip!=null)ClipboardVideo.ask(this,()->receive(clip));
 }
 int request;
 void receive(String text){
   String url=VideoLink.extract(text);
   if(url==null){Toast.makeText(this,"未找到 B 站视频链接",Toast.LENGTH_SHORT).show();return;}
   int token=++request;
   status.setText("正在打开视频…");status.setVisibility(0);
   new Thread(()->{
     String result=null;
     try{result=VideoLink.resolve(url,desktop);}catch(Exception ignored){}
     final String dest=result;
     runOnUiThread(()->{
       if(isFinishing()||isDestroyed()||token!=request)return;
       status.setVisibility(8);status.setText("正在加载…");
       if(dest!=null)launch(Uri.parse(dest));
       else Toast.makeText(this,"链接无法解析，请粘贴 BV 视频网址重试",Toast.LENGTH_LONG).show();
     });
   }).start();
 }
 void createBrowser(){
  web=new WebView(this){
   @Override protected void onScrollChanged(int x,int y,int oldX,int oldY){
    super.onScrollChanged(x,y,oldX,oldY);
    if(!login&&x!=0)scrollTo(0,y);
   }
  };web.setHorizontalScrollBarEnabled(false);root.addView(web,-1,-1);
  WebSettings w=web.getSettings();w.setJavaScriptEnabled(true);w.setMediaPlaybackRequiresUserGesture(true);w.setDomStorageEnabled(true);w.setAllowFileAccess(false);w.setAllowContentAccess(false);
  mobile=w.getUserAgentString();CookieManager.getInstance().setAcceptCookie(true);
  desktop="Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36";
  w.setUseWideViewPort(true);w.setLoadWithOverviewMode(true);w.setBuiltInZoomControls(true);w.setDisplayZoomControls(false);
  web.setWebChromeClient(new WebChromeClient(){
   public void onShowCustomView(View v,CustomViewCallback c){setRequestedOrientation(6);getWindow().getDecorView().setSystemUiVisibility(5894);full=v;callback=c;addContentView(v,new ViewGroup.LayoutParams(-1,-1));root.setVisibility(8);}
   public void onHideCustomView(){leaveFull();}
  });
  web.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    if(!r.isForMainFrame())return false;
    if(v!=web)return true;
    Uri u=r.getUrl();remember(u);String h=u.getHost();
    if(Cinema.videoId(u)!=null){selected="";launch(u);return true;}
    if("https".equals(u.getScheme())&&"search.bilibili.com".equals(h)&&"/video".equals(u.getPath()))results=u.toString();
    if(!"https".equals(u.getScheme())||h==null)return true;
    if(h.equals("www.bilibili.com")&&"/".equals(u.getPath())){backToList();return true;}
    return !(h.equals("bilibili.com")||h.endsWith(".bilibili.com"));
   }
   public void onPageStarted(WebView v,String url,android.graphics.Bitmap icon){
    if(v!=web)return;if(Cinema.videoId(Uri.parse(url))!=null){v.stopLoading();launch(Uri.parse(url));return;}loadId++;if(!login)v.scrollTo(0,0);
    if(url.startsWith("https://")&&v.getVisibility()==0){remember(Uri.parse(url));video=!selected.isEmpty()&&!url.startsWith("https://search.")&&!url.startsWith("https://space.");account.setVisibility((url.equals(shelf)||url.equals(watched))||video&&signed()?8:0);retry.setVisibility(video||(url.equals(shelf)||url.equals(watched))?8:0);boolean compact=video||login||(url.equals(shelf)||url.equals(watched))||url.startsWith("https://space.bilibili.com/");bar.setVisibility(compact?8:0);top.setVisibility(compact?0:8);prev.setVisibility(0);status.setVisibility(0);v.setAlpha(0);v.postDelayed(()->{if(url.equals(v.getUrl())&&v.getVisibility()==0){adapt(v,url);}},5000);}
   }
   public void onPageCommitVisible(WebView v,String url){
    if((url.equals(shelf)||url.equals(watched))||(video&&url.startsWith("https://"))||url.startsWith("https://search.bilibili.com/video"))adapt(v,url);
   }
   public void onPageFinished(WebView v,String url){
    if(url.equals("about:blank")||v.getVisibility()!=0||!url.equals(v.getUrl()))return;
    CookieManager.getInstance().flush();
    if(login&&signed()){loggedIn();return;}
    adapt(v,url);
   }
   public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()&&v.getVisibility()==0)status.setText("加载失败，请检查网络后重试");}
  });
 }
 boolean loginError;
 void loggedIn(){
   root.removeCallbacks(loginCheck);
   home();
   Toast.makeText(this,"登录成功",Toast.LENGTH_SHORT).show();
 }
 final Runnable loginCheck=new Runnable(){
   public void run(){
     if(!login||isDestroyed()||isFinishing())return;
     if(signed()){loggedIn();return;}
     String url=web.getUrl();
     if(url!=null&&url.startsWith("https://passport.bilibili.com/")){
       web.evaluateJavascript("(()=>{const t=document.body?.innerText||'';return /验证码.{0,6}(错误|不正确|无效|过期|失效)|登录失败|验证失败|操作频繁/.test(t)})()",value->{
         if(!login||isDestroyed()||!url.equals(web.getUrl()))return;
         boolean error="true".equals(value);
         if(error&&!loginError)Toast.makeText(Main.this,"验证未通过，请按页面提示重试",Toast.LENGTH_LONG).show();
         loginError=error;
       });
     }
     root.postDelayed(this,500);
   }
 };
 void leaveFull(){if(full==null)return;((ViewGroup)full.getParent()).removeView(full);full=null;getWindow().getDecorView().setSystemUiVisibility(0);setRequestedOrientation(-1);root.setVisibility(0);callback.onCustomViewHidden();}
 boolean signed(){String c=CookieManager.getInstance().getCookie("https://www.bilibili.com/");return c!=null&&c.matches("(?s).*(^|; *)DedeUserID=[1-9][0-9]*(;.*|$)");}
 void backToList(){CookieManager.getInstance().flush();
  if(parked!=null){
   loadId++;WebView old=web;web=parked;parked=null;selected="";login=video=false;
   old.setVisibility(8);old.stopLoading();root.removeView(old);
   root.post(()->old.destroy());
   top.setVisibility(8);bar.setVisibility(0);prev.setVisibility(0);status.setVisibility(8);
   web.setVisibility(0);web.setAlpha(1);web.onResume();web.evaluateJavascript("window.zsRestore && window.zsRestore()",null);return;
  }
 if(results.isEmpty())home();else open(results);}
 final java.util.ArrayList<String> recent=new java.util.ArrayList<>();
 ScrollView history;
 LinearLayout rows;
 void initHistory(){
  history=new ScrollView(this);rows=new LinearLayout(this);rows.setOrientation(1);
  rows.setPadding(dp(12),dp(12),dp(12),dp(18));history.addView(rows);root.addView(history,new LinearLayout.LayoutParams(-1,0,1));
  try{
   org.json.JSONArray array=new org.json.JSONArray(getPreferences(0).getString("recent","[]"));
   for(int i=0;i<array.length()&&i<30;i++)recent.add(array.getString(i));
  }catch(org.json.JSONException ignored){}
 }
 void persist(){
  getPreferences(0).edit().putString("recent",new org.json.JSONArray(recent).toString()).apply();
 }
 static void record(java.util.ArrayList<String> list,String term){
  for(int i=list.size()-1;i>=0;i--)if(list.get(i).equalsIgnoreCase(term))list.remove(i);
  list.add(0,term);while(list.size()>30)list.remove(list.size()-1);
 }
 void drawHistory(){
  rows.removeAllViews();history.setVisibility(recent.isEmpty()?8:0);
  if(recent.isEmpty())return;
  LinearLayout head=new LinearLayout(this);rows.addView(head,-1,dp(46));
  TextView name=label("搜索历史",15);name.setTypeface(null,1);name.setGravity(19);
  head.addView(name,new LinearLayout.LayoutParams(0,-1,1));
  TextView clear=label("清空",14);clear.setTextColor(0xff777987);head.addView(clear,-2,-1);
  clear.setOnClickListener(v->new AlertDialog.Builder(this).setMessage("清空本机全部搜索历史？").setNegativeButton("取消",null).setPositiveButton("清空",(d,i)->{recent.clear();persist();q.setText("");drawHistory();}).show());
  for(String term:recent){
   LinearLayout row=new LinearLayout(this);rows.addView(row,-1,dp(46));
   TextView text=label(term,15);text.setGravity(19);text.setSingleLine(true);text.setEllipsize(android.text.TextUtils.TruncateAt.END);
   row.addView(text,new LinearLayout.LayoutParams(0,-1,1));
   text.setOnClickListener(v->{q.setText(term);q.setSelection(term.length());search(1);});
   TextView cross=label("×",20);cross.setContentDescription("删除 "+term);cross.setTextColor(0xff90939a);row.addView(cross,dp(48),-1);
   cross.setOnClickListener(v->{recent.remove(term);if(q.getText().toString().trim().equalsIgnoreCase(term))q.setText("");persist();drawHistory();});
  }
 }
 void home(){drawHistory();history.scrollTo(0,0);selected="";account.setVisibility(0);watch.setVisibility(0);favs.setVisibility(0);top.setVisibility(0);prev.setVisibility(8);login=video=false;action.setVisibility(8);retry.setVisibility(8);bar.setVisibility(0);web.stopLoading();web.setVisibility(8);web.loadUrl("about:blank");status.setVisibility(8);title.setVisibility(0);account.setText(signed()?"已登录":"登录 B 站");results="";}
 void search(int page){String k=q.getText().toString().trim();if(k.isEmpty())return;
  if(VideoLink.extract(k)!=null){receive(k);return;}
  record(recent,k);persist();
  results="https://search.bilibili.com/video?keyword="+Uri.encode(k)+"&order=totalrank&page="+page;open(results);}
 void open(String url){request++;loadId++;web.scrollTo(0,0);history.setVisibility(8);selected="";
  ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(q.getWindowToken(),0);
  watch.setVisibility(8);favs.setVisibility(8);q.clearFocus();title.setVisibility(8);login=url.startsWith("https://passport.");video=false;
  web.getSettings().setUseWideViewPort(login);web.getSettings().setLoadWithOverviewMode(login);web.getSettings().setSupportZoom(login);web.getSettings().setUserAgentString(login?mobile:desktop);
  root.removeCallbacks(loginCheck);
  if(login){loginError=false;root.postDelayed(loginCheck,500);}
  account.setText(login?"完成":signed()?"已登录":"登录 B 站");
  action.setVisibility(0);retry.setVisibility(0);bar.setVisibility(login?8:0);status.setText("正在加载…");status.setVisibility(0);web.setAlpha(0);web.setVisibility(0);if((url.equals(shelf)||url.equals(watched))){
    bar.setVisibility(8);top.setVisibility(0);account.setVisibility(8);retry.setVisibility(8);
    web.loadDataWithBaseURL(url,"<!doctype html><html><head><meta charset=utf-8><meta name=viewport content='width=device-width,initial-scale=1'></head><body style='margin:0'><script>"+script+"</script></body></html>","text/html","UTF-8",url);
    web.postDelayed(()->{if(url.equals(web.getUrl())&&web.getAlpha()==0)adapt(web,url);},900);
  }else web.loadUrl(url);
 }
 public void onBackPressed(){if(full!=null)leaveFull();else if(web.getVisibility()!=0)finish();else if(video)web.evaluateJavascript("window.zsCloseUploads && window.zsCloseUploads()",x->{if(!"true".equals(x))backToList();});else if(login||parked!=null)backToList();else if(results.equals(shelf))web.evaluateJavascript("window.zsBack && window.zsBack()",x->{if(!"true".equals(x))home();});else home();}
 protected void onPause(){CookieManager.getInstance().flush();web.onPause();super.onPause();}
 protected void onResume(){super.onResume();web.onResume();checkClip=true;}
 protected void onDestroy(){root.removeCallbacks(loginCheck);if(parked!=null){root.removeView(parked);parked.destroy();}root.removeView(web);web.destroy();super.onDestroy();}
}