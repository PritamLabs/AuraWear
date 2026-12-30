package in.aurawear.lab;

import android.app.Dialog;
import android.view.*;
import android.webkit.*;
import android.widget.*;
import java.io.*;
import java.nio.charset.StandardCharsets;

/** Local animation gallery. No file access, JS bridge or watch transport. */
final class Signature {
 static void add(Main a, LinearLayout parent) {
  a.button(parent,"Signature  •  100 live previews",()->show(a));
 }
 private static void show(Main a) {
  try(InputStream input=a.getAssets().open("signature.html")) {
   String html=new String(A9504.read(input,256000),StandardCharsets.UTF_8);
   Dialog d=new Dialog(a,android.R.style.Theme_Material_NoActionBar);
   LinearLayout root=new LinearLayout(a);
   root.setOrientation(LinearLayout.VERTICAL);
   root.setBackgroundColor(0xff0e0c14);
   LinearLayout row=a.horizontal(root);
   TextView back=a.txt(row,"‹  Back",17,a.accent);
   back.setGravity(Gravity.CENTER);
   back.setLayoutParams(new LinearLayout.LayoutParams(a.dp(90),a.dp(48)));
   back.setOnClickListener(v->d.dismiss());
   a.txt(row,"Phone preview only",14,a.gray);
   WebView web=new WebView(a);
   WebSettings s=web.getSettings();
   s.setAllowFileAccess(false);
   s.setAllowContentAccess(false);
   s.setBlockNetworkLoads(true);
   s.setJavaScriptEnabled(true);
   web.setBackgroundColor(0xff0e0c14);
   web.setWebViewClient(new WebViewClient(){
    @Override public boolean shouldOverrideUrlLoading(WebView view,WebResourceRequest request){return true;}
   });
   root.addView(web,new LinearLayout.LayoutParams(-1,0,1));
   d.setContentView(root);
   d.setOnDismissListener(x->{root.removeView(web);web.destroy();});
   web.loadDataWithBaseURL("https://appassets.androidplatform.net/",html.replace("/*MOTION*/false",Boolean.toString(!a.motion())),"text/html","utf-8",null);
   d.show();
  } catch(IOException|RuntimeException e) {
   Toast.makeText(a,"Live previews need Android System WebView",Toast.LENGTH_LONG).show();
  }
 }
}
