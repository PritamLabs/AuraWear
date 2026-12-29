package in.aurawear.lab;

import android.app.*;
import android.os.*;
import android.hardware.Camera;
import android.graphics.*;
import android.view.*;
import android.widget.*;
import android.content.Intent;
import com.google.zxing.*;
import com.google.zxing.common.HybridBinarizer;
import com.google.zxing.qrcode.QRCodeReader;
import java.util.*;

/** Offline scanner. No saved camera frames or external scanner app. */
@SuppressWarnings("deprecation")
public final class ScanCamera extends Activity implements TextureView.SurfaceTextureListener {
 Camera camera;
 TextureView view;
 TextView hint;
 boolean visible;
 int epoch;
 final java.util.concurrent.ExecutorService worker=java.util.concurrent.Executors.newSingleThreadExecutor();
 protected void onCreate(Bundle state){
  super.onCreate(state);
  LinearLayout page=new LinearLayout(this);page.setOrientation(1);page.setPadding(30,40,30,30);
  page.setBackgroundColor(0xff121016);
  hint=new TextView(this);hint.setTextColor(0xffe7d6ff);hint.setTextSize(19);
  hint.setText("Centre the watch QR code\nHold still until it scans.");page.addView(hint);
  view=new TextureView(this);view.setSurfaceTextureListener(this);page.addView(view,-1,0);((LinearLayout.LayoutParams)view.getLayoutParams()).weight=1;
  Button cancel=new Button(this);cancel.setText("Cancel");cancel.setOnClickListener(v->finish());page.addView(cancel,-1,-2);
  setContentView(page);
 }
 protected void onResume(){super.onResume();visible=true;if(view.isAvailable())open();}
 protected void onPause(){visible=false;release();super.onPause();}
 protected void onDestroy(){worker.shutdownNow();super.onDestroy();}
 void release(){
  epoch++;
  if(camera!=null){try{camera.setPreviewCallback(null);camera.stopPreview();}catch(RuntimeException ignored){}camera.release();camera=null;}
 }
 void open(){
  if(!visible||camera!=null)return;
  try{
   camera=Camera.open();
   Camera.Parameters p=camera.getParameters();
   Camera.Size best=null;
   for(Camera.Size size:p.getSupportedPreviewSizes())if(size.width<=1280&&(best==null||size.width>best.width))best=size;
   if(best!=null)p.setPreviewSize(best.width,best.height);
   p.setPreviewFormat(ImageFormat.NV21);
   if(p.getSupportedFocusModes().contains(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE))p.setFocusMode(Camera.Parameters.FOCUS_MODE_CONTINUOUS_PICTURE);
   camera.setParameters(p);camera.setDisplayOrientation(90);camera.setPreviewTexture(view.getSurfaceTexture());
   camera.startPreview();capture(epoch);
  }catch(Exception ex){release();hint.setText("Camera unavailable. Close other camera apps or select a QR image.");}
 }
 void capture(int id){
  if(id!=epoch||camera==null)return;
  camera.setOneShotPreviewCallback((bytes,c)->{
   if(id!=epoch||camera!=c||bytes==null)return;
   Camera.Size s=c.getParameters().getPreviewSize();
   worker.execute(()->{
    String value=decode(new PlanarYUVLuminanceSource(bytes,s.width,s.height,0,0,s.width,s.height,false));
    runOnUiThread(()->{
     if(id!=epoch||!visible)return;
     if(value==null)view.postDelayed(()->capture(id),160);
     else{setResult(RESULT_OK,new Intent().putExtra("code",value));finish();}
    });
   });
  });
 }
 static String decode(LuminanceSource src){
  for(int n=0;n<2;n++)try{
   BinaryBitmap bitmap=new BinaryBitmap(new HybridBinarizer(n==0?src:src.invert()));
   return new QRCodeReader().decode(bitmap,Collections.singletonMap(DecodeHintType.TRY_HARDER,Boolean.TRUE)).getText();
  }catch(ReaderException|RuntimeException ignored){}
  return null;
 }
 static String fromImage(Main a,android.net.Uri uri)throws Exception{
  if(uri==null||!"content".equals(uri.getScheme()))return null;
  Bitmap b=ImageDecoder.decodeBitmap(ImageDecoder.createSource(a.getContentResolver(),uri),(d,info,src)->{
   d.setAllocator(ImageDecoder.ALLOCATOR_SOFTWARE);
   int w=info.getSize().getWidth(),h=info.getSize().getHeight();
   double scale=Math.min(1,1280.0/Math.max(w,h));
   d.setTargetSize(Math.max(1,(int)(w*scale)),Math.max(1,(int)(h*scale)));
  });
  int w=b.getWidth(),h=b.getHeight();int[] pixels=new int[w*h];
  b.getPixels(pixels,0,w,0,0,w,h);b.recycle();
  return decode(new RGBLuminanceSource(w,h,pixels));
 }
 public void onSurfaceTextureAvailable(SurfaceTexture s,int w,int h){open();}
 public boolean onSurfaceTextureDestroyed(SurfaceTexture s){release();return true;}
 public void onSurfaceTextureSizeChanged(SurfaceTexture s,int w,int h){}
 public void onSurfaceTextureUpdated(SurfaceTexture s){}
}
