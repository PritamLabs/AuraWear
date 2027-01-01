package in.aurawear.lab;

import java.nio.*;
import java.util.*;

/** Test-only WF banks with the expected panel sizes. Contains no manufacturer artwork. */
final class MotionFixture {
 static byte[] still(){return still(false);}
 static byte[] still(boolean stacked){
  int start=stacked?152:132,thumb=start+140294,digits=thumb+46468;
  int dates=digits+(stacked?48557:21609),end=dates+(stacked?18537:11227);
  ByteBuffer b=ByteBuffer.allocate(end).order(ByteOrder.LITTLE_ENDIAN);
  b.putInt(0,0x02e84657).putShort(8,(short)1200).put(14,(byte)1).putInt(48,end);
  b.putShort(46,(short)(stacked?5:4)).putInt(52,start).putInt(72,thumb).putInt(92,digits);
  if(stacked)b.putInt(112,digits).putShort(96,(short)0x0504).putShort(116,(short)0x0604);
  b.putInt(start-20,dates).putInt(digits,0x544e4f46).putInt(digits+4,dates-digits)
    .putInt(dates,0x544e4f46).putInt(dates+4,end-dates);
  for(int w:new int[]{466,262}){
   int p=w==466?start:thumb,q=w==466?42:10;
   b.putShort(q,(short)w).putShort(q+2,(short)w);
   b.putShort(p,(short)0x4150).putShort(p+4,(short)w).putShort(p+6,(short)w).putShort(p+10,(short)(w==466?298:174));
   A9504.paint(b,p,w==466?thumb:digits,new int[w*w]);
  }
  b.putInt(4,A9504.sum(b.array()));
  return b.array();
 }
 static byte[] withDigits(boolean stacked){
  byte[] raw=still(stacked);
  ByteBuffer b=A9504.buffer(raw);
  b.putInt(15,-1);
  int bank=b.getInt(92),off=320;
  b.putShort(bank+64,(short)46);
  // Native A9504 glyph dimensions, without any of the source pixels.
  int[] widths=stacked?new int[]{73,36,66,69,77,69,71,70,72,71}:new int[]{50,25,44,47,51,47,47,47,49,47};
  int[] heights=stacked?new int[]{111,107,109,109,107,109,109,108,111,109}:new int[]{72,69,71,70,69,70,70,70,72,71};
  for(int d=0;d<10;d++){
   int w=widths[d],h=heights[d];
   int tab=bank+86+d*3;
   for(int k=0;k<3;k++)b.put(tab+k,(byte)(off>>>(8*k)));
   b.put(bank+off+2,(byte)w).put(bank+off+3,(byte)h);
   off+=6+(w*h+1)/2;
  }
  b.putInt(4,A9504.sum(raw));
  return raw;
 }
 // Follow just the on-disk fields, without knowing the original file length
 // or calling the production reader. Check each frame begins at its own PA.
 static void read(byte[] data){
  ByteBuffer b=ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
  int p=b.getInt(48),sum=0;
  for(int i=8;i<data.length;i++)sum+=data[i]&255;
  if(p<112||p>data.length-64||b.getInt(4)!=sum||b.getInt(p)!=data.length-p||b.getInt(p+4)!=0x2468)
   throw new AssertionError("Missing animation at declared WF boundary");
  int flags=b.getInt(p+8),frames=(flags>>>15)&65535;
  if((frames!=10&&frames!=16&&frames!=20)||(flags&32767)!=1||b.getInt(p+12)!=(frames==10?1800:frames==16?1500:1520))throw new AssertionError("Frame metadata");
  int start=24+4*frames;
  Set<Integer> hashes=new HashSet<>();
  for(int i=0;i<frames;i++){
   int off=b.getInt(p+24+i*4);
   if(off!=start||b.getShort(p+off)!=0x4150||b.getShort(p+off+4)!=466||b.getShort(p+off+6)!=466)
    throw new AssertionError("Frame "+i);
   int stride=b.getShort(p+off+10);
   boolean compact=frames==10&&data.length-p==582744;
   if(stride!=(compact?123:frames==10?198:frames==16?123:98))throw new AssertionError("Wrong frame width");
   start+=18+466*(2+stride);
   if(p+start>data.length)throw new AssertionError("Frame truncated");
   hashes.add(Arrays.hashCode(Arrays.copyOfRange(data,p+off,p+start)));
  }
  if(p+start!=data.length||hashes.size()!=frames)throw new AssertionError("Static or trailing bytes");
 }
 // Independently decode the RGB565 rows produced by the motion writer.
 static void decode(byte[] wf,int frame,int[] into){
  ByteBuffer b=ByteBuffer.wrap(wf).order(ByteOrder.LITTLE_ENDIAN);
  int base=b.getInt(48),image=base+b.getInt(base+24+4*frame);
  int w=b.getShort(image+4),rows=image+18+2*w,stride=b.getShort(image+10);
  for(int y=0;y<w;y++){
   int p=rows+y*stride+b.getShort(image+16+y*2),limit=rows+(y+1)*stride+b.getShort(image+18+y*2);
   int x=0;
   while(p<limit){
    int t=wf[p++]&255,run=t&63;
    if(t<128||run<1||x+run>w)throw new AssertionError("RGB565 row");
    int color=0;
    for(int i=0;i<run;i++){
     if(i==0||t>=192){
      int v=b.getShort(p)&65535;p+=2;
      color=0xff000000|((v&0xf800)<<8)|((v&0x07e0)<<5)|((v&31)<<3);
     }
     into[y*w+x++]=color;
    }
   }
   if(x!=w||p!=limit)throw new AssertionError("Incomplete frame "+frame);
  }
 }
}
