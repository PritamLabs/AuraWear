package in.aurawear.lab;

import java.nio.ByteBuffer;
import java.util.Objects;

/**
 * Build one 466px WF from the display geometry, without a source file.
 * All image pixels come from the caller. Digit masks come from the app.
 * The unused calendar slots are transparent, including the fallback glyph.
 */
final class OfflineFace {
 private OfflineFace(){}
 private static final int[][] CLOCK={
  {0,54,0,30},{0,288,0,40},{233,90,64,0},{233,340,64,0},{466,45,128,40},{0,284,128,40}
 };
 private static final int[] DATE_Y={170,250,174,274,164,254,378};
 private static final int[][] TOP={{33,35,33,35,35,35,35,34,33,33},{53,55,53,55,55,55,55,54,53,53}};
 private static final int[] LEFT={2,20,5,4,0,4,3,3,2,3};
 private static final int[] SMALL_W={50,25,44,47,51,47,47,47,49,47};
 private static final int[] SMALL_H={72,69,71,70,69,70,70,70,72,71};
 private static final int[][] DATE_W={
  {19,10,17,18,20,18,18,18,19,18,24,20,22,22,17,16,23,22,4,15,21,16,27,22,25,19,25,20,20,19,22,24,35,22,23,21},
  {24,13,22,23,25,23,24,23,25,24,32,26,29,30,22,21,30,29,5,19,28,21,36,29,32,25,32,27,26,25,29,31,46,29,30,27}
 };
 private static void entry(ByteBuffer b,int at,int bank,int kind,int x,int y,int align,int pad){
  b.putInt(at,bank).putShort(at+4,(short)kind).putShort(at+6,(short)1);
  b.putShort(at+8,(short)x).putShort(at+10,(short)y).putShort(at+12,(short)align).putShort(at+14,(short)pad);
 }
 private static void image(ByteBuffer b,int at,int end,int width,int[] px){
  b.putShort(at,(short)0x4150).putShort(at+4,(short)width).putShort(at+6,(short)width);
  b.putShort(at+8,(short)512).putShort(at+10,(short)(width==466?298:174));
  A9504.paint(b,at,end,px);
 }
 // 24-bit relative pointers. Code point 128 is the missing-glyph entry.
 private static int glyph(ByteBuffer b,int bank,int cursor,int code,int x,int y,int w,int h){
  int table=bank+80+3*(code-(b.getShort(bank+64)&65535));
  b.putShort(table,(short)cursor).put(table+2,(byte)(cursor>>>16));
  int p=bank+cursor;
  b.put(p,(byte)x).put(p+1,(byte)y).put(p+2,(byte)w).put(p+3,(byte)h);
  return cursor+6+(w*h+1)/2;
 }
 private static void font(ByteBuffer b,int bank,int end,boolean date,boolean big){
  int size=date?(big?48:37):(big?133:79),line=date?(big?57:44):(big?168:108);
  b.putInt(bank,0x544e4f46).putInt(bank+4,end-bank).putInt(bank+8,64).putShort(bank+12,(short)2);
  b.put(bank+14,(byte)size).put(bank+15,(byte)line).put(bank+16,(byte)4);
  b.put(bank+17,(byte)(date?(big?34:27):size)).put(bank+18,(byte)(date?(big?54:42):line));
  if(!date&&big)b.put(bank+19,(byte)77);
  b.putInt(bank+20,1).putShort(bank+64,(short)(date?32:46)).putShort(bank+66,(short)127);
  b.putInt(bank+68,80).putInt(bank+72,0x53e353e3).putInt(bank+76,date?368:326);
  int cur=(date?368:326)+3,i=big?1:0;
  if(date){
   cur=glyph(b,bank,cur,32,big?13:10,0,1,1);
   cur=glyph(b,bank,cur,46,2,big?46:36,big?6:5,big?7:5);
   for(int k=0;k<36;k++){
    int ch=k<10?'0'+k:'A'+k-10;
    int h=(big?35:27)+("03568CGJOSU".indexOf(ch)>=0?1:0);
    if(ch=='Q')h=big?40:31;
    cur=glyph(b,bank,cur,ch,2,big?17:13,DATE_W[i][k],h);
   }
   cur=glyph(b,bank,cur,127,2,big?7:6,big?32:24,big?34:26);
   cur=glyph(b,bank,cur,128,0,big?16:13,big?34:27,big?38:29);
  }else{
   cur=glyph(b,bank,cur,46,2,big?148:93,big?16:13,big?16:12);
   for(int d=0;d<10;d++)cur=glyph(b,bank,cur,'0'+d,big?LEFT[d]:2,TOP[i][d],
    big?Regulator.W[d]:SMALL_W[d],big?Regulator.H[d]:SMALL_H[d]);
   if(!big){
    // Draw our own pair of anti-aliased dots into a 4-bit coverage plane.
    int start=bank+cur+6;
    cur=glyph(b,bank,cur,58,2,56,13,49);
    for(int k=0;k<13*49;k++){
     int x=k%13-6,y=Math.abs(k/13-24)-18;
     int a=(int)Math.round(14*Math.min(1,Math.max(0,6.15-Math.sqrt(x*x+y*y))));
     int p=start+k/2;b.put(p,(byte)(b.get(p)|(a<<((k&1)*4))));
    }
   }
   cur=glyph(b,bank,cur,127,2,big?23:15,big?98:64,big?106:68);
   cur=glyph(b,bank,cur,128,big?27:9,big?53:33,big?106:70,big?115:75);
  }
  if(cur!=end-bank)throw new IllegalStateException("Typeface dimensions");
 }
 static byte[] make(int layout,int[] pixels,int[] thumbnail,A9504.Raster digits){
  if(layout<0||layout>6)throw new IllegalArgumentException("Unsupported clock position");
  Objects.requireNonNull(digits);
  boolean big=layout==6;
  int art=big?152:132,thumb=art+140294,time=thumb+46468,calendar=time+(big?48557:21609);
  byte[] file=new byte[calendar+(big?18537:11227)];
  ByteBuffer b=A9504.buffer(file);
  b.putInt(0,0x02e84657).putShort(8,(short)3072).putShort(10,(short)262).putShort(12,(short)262);
  b.put(14,(byte)1).putInt(15,-1).putShort(40,(short)(big?7:1)).putShort(42,(short)466).putShort(44,(short)466);
  b.putShort(46,(short)(big?5:4)).putInt(48,file.length);
  entry(b,52,art,0x1002,233,233,0,0);
  entry(b,72,thumb,0x1102,233,233,0,0);
  if(big){
   entry(b,92,time,0x0504,233,110,64,0);
   entry(b,112,time,0x0604,233,250,64,0);
  }else{
   int[] spec=CLOCK[layout];
   entry(b,92,time,0xff04,spec[0],spec[1],0x8500+spec[2],spec[3]);
  }
  entry(b,art-20,calendar,0xff04,big?233:CLOCK[layout][0],DATE_Y[layout],
    0x8100+(big?64:CLOCK[layout][2]),big?0:CLOCK[layout][3]);
  image(b,art,thumb,466,pixels);
  image(b,thumb,time,262,thumbnail);
  font(b,time,calendar,false,big);
  font(b,calendar,file.length,true,big);
  b.putInt(4,A9504.sum(file));
  return A9504.clock(file,-1,digits);
 }
}
