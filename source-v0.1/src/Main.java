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
 LinearLayout root,bar; WebView web; EditText q; TextView title,action,status;
 String results="",script; View full; WebChromeClient.CustomViewCallback callback;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(String s,int size){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(0xff252737);v.setGravity(17);v.setPadding(dp(10),0,dp(10),0);return v;
 }
 void round(View v,int color){GradientDrawable d=new GradientDrawable();d.setCornerRadius(dp(16));d.setColor(color);v.setBackground(d);}
 public void onCreate(Bundle b){
  super.onCreate(b);
  try(Scanner s=new Scanner(getAssets().open("focus.js"),"UTF-8")){script=s.useDelimiter("\\A").next();}catch(Exception e){throw new RuntimeException(e);}
  root=new LinearLayout(this);root.setOrientation(1);root.setBackgroundColor(-1);setContentView(root);
  root.setOnApplyWindowInsetsListener((v,i)->{v.setPadding(0,i.getSystemWindowInsetTop(),0,i.getSystemWindowInsetBottom());return i;});
  action=label("登录 B 站",15);action.setOnClickListener(v->{if(web.getVisibility()==0)home();else open("https://passport.bilibili.com/login");});
  LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(-2,dp(48));a.gravity=5;root.addView(action,a);
  title=label("只搜",38);title.setTextColor(0xffed507e);title.setTypeface(null,1);root.addView(title,-1,dp(154));
  bar=new LinearLayout(this);bar.setPadding(dp(14),0,dp(14),dp(10));root.addView(bar,-1,dp(62));
  q=new EditText(this);q.setSingleLine();q.setHint("搜索 B 站视频");q.setTextSize(16);q.setPadding(dp(16),0,dp(8),0);round(q,0xfff4f5f8);
  q.setImeOptions(3);q.setOnEditorActionListener((v,id,event)->{search(1);return true;});
  bar.addView(q,new LinearLayout.LayoutParams(0,-1,1));
  TextView go=label("搜索",16);round(go,0xffed507e);go.setTextColor(-1);go.setOnClickListener(v->search(1));
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(dp(72),-1);p.leftMargin=dp(8);bar.addView(go,p);
  status=label("正在加载…",14);root.addView(status,-1,dp(48));
  web=new WebView(this);root.addView(web,-1,-1);
  WebSettings w=web.getSettings();w.setJavaScriptEnabled(true);w.setDomStorageEnabled(true);w.setAllowFileAccess(false);w.setAllowContentAccess(false);
  w.setUserAgentString("Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36");
  w.setUseWideViewPort(true);w.setLoadWithOverviewMode(true);w.setBuiltInZoomControls(true);w.setDisplayZoomControls(false);
  web.setWebChromeClient(new WebChromeClient(){
   public void onShowCustomView(View v,CustomViewCallback c){full=v;callback=c;addContentView(v,new ViewGroup.LayoutParams(-1,-1));root.setVisibility(8);}
   public void onHideCustomView(){leaveFull();}
  });
  web.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest r){
    if(!r.isForMainFrame())return false;
    Uri u=r.getUrl();String h=u.getHost();
    if("https".equals(u.getScheme())&&"search.bilibili.com".equals(h)&&"/video".equals(u.getPath()))results=u.toString();
    if(!"https".equals(u.getScheme())||h==null)return true;
    if(h.equals("www.bilibili.com")&&"/".equals(u.getPath())){home();return true;}
    return !(h.equals("bilibili.com")||h.endsWith(".bilibili.com"));
   }
   public void onPageFinished(WebView v,String url){
    if(url.equals("about:blank")||v.getVisibility()!=0||!url.equals(v.getUrl()))return;
    CookieManager.getInstance().flush();
    v.evaluateJavascript(script,x->{if(v.getVisibility()==0&&url.equals(v.getUrl())){status.setVisibility(8);v.setAlpha(1);}});
   }
   public void onReceivedError(WebView v,WebResourceRequest r,WebResourceError e){if(r.isForMainFrame()&&v.getVisibility()==0)status.setText("加载失败，请检查网络后重试");}
  });home();
 }
 void leaveFull(){if(full==null)return;((ViewGroup)full.getParent()).removeView(full);full=null;root.setVisibility(0);callback.onCustomViewHidden();}
 void home(){web.stopLoading();web.setVisibility(8);web.loadUrl("about:blank");status.setVisibility(8);title.setVisibility(0);action.setText("登录 B 站");results="";}
 void search(int page){String k=q.getText().toString().trim();if(k.isEmpty())return;
  results="https://search.bilibili.com/video?keyword="+Uri.encode(k)+"&page="+page;open(results);}
 void open(String url){
  ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(q.getWindowToken(),0);
  q.clearFocus();title.setVisibility(8);action.setText("返回首页");status.setText("正在加载…");status.setVisibility(0);web.setAlpha(0);web.setVisibility(0);web.loadUrl(url);
 }
 public void onBackPressed(){if(full!=null)leaveFull();else if(web.getVisibility()!=0)finish();else if(!results.isEmpty()&&String.valueOf(web.getUrl()).contains("/video/BV"))open(results);else home();}
 protected void onPause(){web.onPause();super.onPause();}
 protected void onResume(){super.onResume();web.onResume();}
 protected void onDestroy(){root.removeView(web);web.destroy();super.onDestroy();}
}
