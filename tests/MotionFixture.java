package in.aurawear.lab;

import java.nio.*;
import java.util.*;

/** Test-only WF banks with the expected panel sizes. Contains no manufacturer artwork. */
final class MotionFixture {
 static byte[] still(){
  int start=112,thumb=start+140294,end=thumb+46468;
  ByteBuffer b=ByteBuffer.allocate(end).order(ByteOrder.LITTLE_ENDIAN);
  b.putInt(0,0x02e84657).putShort(8,(short)1200).put(14,(byte)1).putInt(48,end);
  b.putInt(52,start).putInt(72,thumb).putInt(92,end);
  for(int w:new int[]{466,262}){
   int p=w==466?start:thumb,q=w==466?42:10;
   b.putShort(q,(short)w).putShort(q+2,(short)w);
   b.putShort(p,(short)0x4150).putShort(p+4,(short)w).putShort(p+6,(short)w).putShort(p+10,(short)(w==466?298:174));
   A9504.paint(b,p,w==466?thumb:end,new int[w*w]);
  }
  b.putInt(4,A9504.sum(b.array()));
  return b.array();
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
  if(frames!=10||(flags&32767)!=1||b.getInt(p+12)!=1800)throw new AssertionError("Frame metadata");
  int start=24+4*frames;
  Set<Integer> hashes=new HashSet<>();
  for(int i=0;i<frames;i++){
   int off=b.getInt(p+24+i*4);
   if(off!=start||b.getShort(p+off)!=0x4150||b.getShort(p+off+4)!=466||b.getShort(p+off+6)!=466)
    throw new AssertionError("Frame "+i);
   int stride=b.getShort(p+off+10);
   start+=18+466*(2+stride);
   if(p+start>data.length)throw new AssertionError("Frame truncated");
   hashes.add(Arrays.hashCode(Arrays.copyOfRange(data,p+off,p+start)));
  }
  if(p+start!=data.length||hashes.size()<2)throw new AssertionError("Static or trailing bytes");
 }
}
