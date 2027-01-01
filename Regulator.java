package in.aurawear.lab;

import java.nio.ByteBuffer;

/**
 * Four ten-position indicators. The stacked A9504 clock selects two glyphs
 * for hours and two for minutes. Only their alpha is replaced. No wall clock
 * is ever drawn into the loop. This is separate from classic analog hands.
 */
final class Regulator {
 static final int[] W={73,36,66,69,77,69,71,70,72,71};
 static final int[] H={111,107,109,109,107,109,109,108,111,109};
 private static final class Masks {
  static final int[][] all=new int[10][];
  static { for(int i=0;i<10;i++)all[i]=draw(i); }
 }
 static int[] pixels(int d,int w,int h){
  if(d<0||d>=10||W[d]!=w||H[d]!=h)throw new IllegalArgumentException("Stacked indicators only");
  return Masks.all[d];
 }
 // Signed distances in physical pixels retain subpixel edges even on the narrow 1.
 private static int[] draw(int d){
  int w=W[d],h=H[d];
  double rx=Math.min(29,w*.5-3),ry=29;
  double[] xs=new double[10],ys=new double[10];
  for(int k=0;k<10;k++){
   xs[k]=rx*Math.sin(k*Math.PI/5);ys[k]=-ry*Math.cos(k*Math.PI/5);
  }
  double hx=xs[d]*.82,hy=ys[d]*.82,sq=hx*hx+hy*hy;
  int[] rgba=new int[w*h];
  for(int y=0;y<h;y++)for(int x=0;x<w;x++){
   double u=x+.5-w*.5,v=y+.5-h*.5;
   double f=Math.max(-.16,Math.min(1,(u*hx+v*hy)/sq));
   double a=u-hx*f,b=v-hy*f;
   double ink=Math.max(4.2-Math.sqrt(u*u+v*v),2.75-1.25*f-Math.sqrt(a*a+b*b));
   // A faint track and a wider north marker separate the pointer from the scale.
   double track=Math.abs(Math.hypot(u/rx,v/ry)-1)*Math.min(rx,ry);
   ink=Math.max(ink,Math.min(-.11,1.2-track));
   if(v<-ry+1&&v>-ry-6)ink=Math.max(ink,1.6-Math.abs(u));
   for(int k=0;k<10;k++){
    a=u-xs[k];b=v-ys[k];
    if(Math.abs(a)>4||Math.abs(b)>4)continue;
    ink=Math.max(ink,(k==0?2.9:k==5?2.35:1.65)-Math.sqrt(a*a+b*b));
   }
   int alpha=(int)Math.round(14*Math.max(0,Math.min(1,ink+.5)));
   rgba[y*w+x]=((alpha*255+7)/14<<24)|0xffffff;
  }
  return rgba;
 }
 static boolean matches(byte[] data){
  if(data==null||!A9504.isMotion(data))return false;
  try{
   ByteBuffer b=A9504.buffer(data);
   if(b.getShort(46)!=5||b.getInt(92)!=b.getInt(112)||b.getShort(96)!=0x504||b.getShort(116)!=0x604)return false;
   for(int d=0;d<10;d++){
    int p=A9504.record(data,d);
    int[] px=pixels(d,data[p+2]&255,data[p+3]&255);
    for(int i=0;i<px.length;i++){
     int coverage=(data[p+6+i/2]>>>((i&1)*4))&15;
     if(coverage!=((px[i]>>>24)*14+127)/255)return false;
    }
   }
   return true;
  }catch(IllegalArgumentException|IndexOutOfBoundsException invalid){return false;}
 }
}
