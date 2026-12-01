package com.forma3d.studio;
import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.Color;
import android.net.Uri;
import android.view.*;
import android.webkit.*;
import android.widget.*;

public class MainActivity extends Activity {
 WebView web; LinearLayout root; ValueCallback<Uri[]> chooser;
 static final int PICK=55;
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 TextView label(String s,int size){ TextView t=new TextView(this); t.setText(s);t.setTextSize(size);t.setTextColor(Color.WHITE);return t;}
 Button button(String s){Button b=new Button(this);b.setText(s);b.setAllCaps(false);return b;}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(0xff141322);getWindow().setNavigationBarColor(0xff141322);home();}
 void home(){
  if(web!=null){web.destroy();web=null;}
  root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(20),dp(26),dp(20),dp(20));root.setBackgroundColor(0xff141322);setContentView(root);
  root.addView(label("FORMA / 3D",34));root.addView(label("STUDIO  •  0.2",14));
  TextView desc=label("Transforme imagens em modelos 3D reais. Conecte ao seu motor TripoSR gratuito.",17);desc.setPadding(0,dp(24),0,dp(20));root.addView(desc);
  EditText url=new EditText(this);url.setSingleLine(true);url.setInputType(17);url.setHint("https://…gradio.live");url.setText(getPreferences(0).getString("server",""));root.addView(url);
  Button start=button("Conectar ao motor 3D");root.addView(start);
  start.setOnClickListener(v->{String s=url.getText().toString().trim();Uri u=Uri.parse(s);if(!"https".equals(u.getScheme())||u.getHost()==null||u.getUserInfo()!=null){Toast.makeText(this,"Informe uma URL HTTPS válida.",Toast.LENGTH_LONG).show();return;}getPreferences(0).edit().putString("server",s).apply();studio(s);});
  Button guide=button("Como iniciar o motor gratuito");root.addView(guide);guide.setOnClickListener(v->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://github.com/Mitsuk3/Forma3D#executar-o-motor"))));
  root.addView(label("Imagem → malha 3D • GLB / OBJ • visualização interativa. O servidor precisa estar ativo; o aplicativo não contém os pesos da IA.",15));
 }
 void studio(String s){
  root.removeAllViews();root.setPadding(0,0,0,0);
  LinearLayout bar=new LinearLayout(this);Button back=button("‹ Conexão");bar.addView(back);back.setOnClickListener(v->home());TextView title=label("Forma3D Studio",19);bar.addView(title);root.addView(bar);
  ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);root.addView(progress,new LinearLayout.LayoutParams(-1,dp(4)));
  web=new WebView(this);root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
  WebSettings ws=web.getSettings();ws.setJavaScriptEnabled(true);ws.setDomStorageEnabled(true);ws.setAllowFileAccess(false);ws.setAllowContentAccess(true);ws.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
  web.setWebViewClient(new WebViewClient(){
   @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest req){return !"https".equals(req.getUrl().getScheme());}
   @Override public void onReceivedError(WebView view,WebResourceRequest req,WebResourceError error){if(req.isForMainFrame())Toast.makeText(MainActivity.this,"Servidor indisponível: "+error.getDescription(),Toast.LENGTH_LONG).show();}
  });
  web.setWebChromeClient(new WebChromeClient(){
   @Override public void onProgressChanged(WebView w,int p){progress.setProgress(p);progress.setVisibility(p==100?View.GONE:View.VISIBLE);}
   @Override public boolean onShowFileChooser(WebView w,ValueCallback<Uri[]> cb,FileChooserParams p){if(chooser!=null)chooser.onReceiveValue(null);chooser=cb;try{startActivityForResult(p.createIntent(),PICK);return true;}catch(Exception e){chooser.onReceiveValue(null);chooser=null;return false;}}
  });
  web.setDownloadListener((url,ua,disposition,mime,len)->{
   try{Uri u=Uri.parse(url);if(!"https".equals(u.getScheme()))throw new IllegalArgumentException();
    String name=URLUtil.guessFileName(url,disposition,mime);DownloadManager.Request req=new DownloadManager.Request(u);req.setTitle(name);req.setMimeType(mime);req.addRequestHeader("User-Agent",ua);
    String cookies=CookieManager.getInstance().getCookie(url);if(cookies!=null)req.addRequestHeader("Cookie",cookies);
    req.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);req.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,name);
    ((DownloadManager)getSystemService(DOWNLOAD_SERVICE)).enqueue(req);Toast.makeText(this,"Download iniciado",Toast.LENGTH_SHORT).show();
   }catch(Exception e){Toast.makeText(this,"Não foi possível baixar este arquivo pelo aplicativo.",Toast.LENGTH_LONG).show();}
  });
  web.loadUrl(s);
 }
 @Override protected void onActivityResult(int req,int result,Intent data){super.onActivityResult(req,result,data);if(req==PICK&&chooser!=null){chooser.onReceiveValue(WebChromeClient.FileChooserParams.parseResult(result,data));chooser=null;}}
 @Override public void onBackPressed(){if(web!=null&&web.canGoBack())web.goBack();else if(web!=null)home();else super.onBackPressed();}
}
