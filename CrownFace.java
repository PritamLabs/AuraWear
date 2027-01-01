package in.aurawear.lab;

import java.io.*;
import java.nio.ByteBuffer;
import java.util.*;
import java.util.zip.*;

/**
 * Reuse three original overlay records. We do not know the manufacturer's
 * rotation opcodes. Their behaviour must be checked on the original watch by
 * the owner. Shape checks alone never constitute approval to send a file.
 */
final class CrownFace {
 static final int MAX=260000, INPUT=4000000;
 private final byte[] source;
 private CrownFace(byte[] file){source=file;}
 static final class Rejected extends IOException {
  Rejected(String message){super(message);}
 }
 static CrownFace read(InputStream stream)throws IOException{
  byte[] file=A9504.read(stream,INPUT);
  if(file.length<4||A9504.buffer(file).getInt(0)!=0x04034b50)return inspect(file);
  CrownFace found=null;
  int entries=0,total=0,digital=0,unknown=0;
  try(ZipInputStream zip=new ZipInputStream(new ByteArrayInputStream(file))){
   for(ZipEntry e;(e=zip.getNextEntry())!=null;){
    if(++entries>64)throw new Rejected("This ZIP has too many entries. Choose a single face.");
    // Bound every entry including skipped images and directory data.
    byte[] bytes=A9504.read(zip,Math.min(1600000,8000000-total));
    total+=bytes.length;
    String name=e.getName().toLowerCase(Locale.ROOT);
    if(e.isDirectory()||!(name.endsWith(".watch")||name.endsWith(".bin")))continue;
    CrownFace next;
    try{next=inspect(bytes);}
    catch(Rejected invalid){if(hasFont(bytes))digital++;else unknown++;continue;}
    if(found!=null)throw new Rejected("Several layouts match. Choose one .watch or .bin file.");
    found=next;
   }
  }
  if(found!=null)return found;
  if(digital>0&&unknown==0)throw new Rejected("Found "+digital+" layouts with fonts. Classic needs a separate three-hand face.");
  throw new Rejected("No compatible three-layer WF in this ZIP. Choose a 466 × 466 Optimus 2 Pro face.");
 }
 static boolean hasFont(byte[] file){
  if(file.length<52)return false;
  ByteBuffer b=A9504.buffer(file);
  if(b.getInt(0)!=0x02e84657)return false;
  int count=b.getShort(46)&65535;
  for(int i=0;i<count&&i<64&&52+i*20<=file.length-20;i++){
   int p=b.getInt(52+i*20);
   if(p>=52&&p<=file.length-4&&b.getInt(p)==0x544e4f46)return true;
  }
  return false;
 }
 static CrownFace inspect(byte[] file)throws Rejected{
  if(file.length<152||A9504.buffer(file).getInt(0)!=0x02e84657)
   throw new Rejected("Unknown format. Choose a WF 744 face made for Optimus 2 Pro.");
  ByteBuffer b=A9504.buffer(file);
  if(b.getShort(42)!=466||b.getShort(44)!=466||b.getShort(10)!=262||b.getShort(12)!=262)
   throw new Rejected("Panel mismatch. This watch needs 466 × 466 with a 262 × 262 preview.");
  if(b.getInt(4)!=A9504.sum(file))throw new Rejected("The WF checksum failed. Choose an intact original.");
  if(hasFont(file))throw new Rejected("This face uses a font. Classic requires three separate hand images.");
  if(file[14]!=1||file.length>MAX||b.getInt(48)!=file.length)
   throw new Rejected("Choose an original still layout under 260 KB with live hands.");
  try{banks(file,file.length);}
  catch(IllegalArgumentException invalid){throw new Rejected("Unsupported overlay layout. Classic needs three separate centre layers and two PA images.");}
  return new CrownFace(file);
 }
 // Narrow subset of row-compressed images. Never transplant a foreign table,
 // copy external pointers, reinterpret tiles, or rewrite a layer descriptor.
 static void banks(byte[] data,int end){
  ByteBuffer b=A9504.buffer(data);
  if(end<152||end>MAX||end>data.length||b.getInt(0)!=0x02e84657||
    b.getShort(8)!=3072||b.getShort(10)!=262||b.getShort(12)!=262||
    b.getShort(42)!=466||b.getShort(44)!=466||b.getShort(46)!=5||b.getInt(48)!=end||
    b.getInt(52)!=152||b.getShort(56)!=0x1002||b.getShort(76)!=0x1102)
   throw new IllegalArgumentException("Crown header");
  Set<Integer> kinds=new HashSet<>();
  for(int i=0;i<5;i++){
   int at=52+20*i,p=b.getInt(at),q=i==4?end:b.getInt(at+20),kind=b.getShort(at+4)&65535;
   if(p<152||q>end||q-p<20||q<=p||kind==0||!kinds.add(kind)||(kind&255)==4||
      b.getShort(at+6)!=1||b.getShort(at+8)!=233||b.getShort(at+10)!=233||
      b.getShort(p)!=0x4150||b.getShort(p+2)!=0||b.getShort(p+8)!=512||
      b.getShort(p+10)<0||b.getInt(p+12)!=0)throw new IllegalArgumentException("Crown layer");
   int w=b.getShort(p+4),h=b.getShort(p+6);
   if(i<2){
    int edge=i==0?466:262,bytes=q-p-18-2*edge;
    if(w!=edge||h!=edge||bytes<45*h||bytes>450*h||bytes%3==1)throw new IllegalArgumentException("Crown art");
   }else if(Math.min(w,h)<1||Math.min(w,h)>80||Math.max(w,h)<60||Math.max(w,h)>466||Math.min(w,h)*2>Math.max(w,h))
    throw new IllegalArgumentException("Crown sprite");
   A9504.checkImage(data,b,p,q,w,h);
  }
 }
 void save(OutputStream out)throws IOException{out.write(source);}
 byte[] animate(int[] art,int[] thumbnail,java.util.function.IntFunction<int[]> render){
  return animate(art,thumbnail,render,A9504.Timing.ORIGINAL);
 }
 byte[] animate(int[] art,int[] thumbnail,java.util.function.IntFunction<int[]> render,A9504.Timing timing){
  byte[] base=source.clone();ByteBuffer b=A9504.buffer(base);
  A9504.paint(b,b.getInt(52),b.getInt(72),art);
  A9504.paint(b,b.getInt(72),b.getInt(92),thumbnail);
  b.putInt(4,A9504.sum(base));
  return A9504.motion(base,render,this,timing);
 }
 void verify(byte[] data,int end){
  if(end!=source.length||data.length<end)throw new IllegalArgumentException("Crown length");
  banks(data,end);
  int p=A9504.buffer(source).getInt(92);
  if(!Arrays.equals(data,0,4,source,0,4)||!Arrays.equals(data,8,14,source,8,14)||
     !Arrays.equals(data,15,152,source,15,152)||!Arrays.equals(data,p,end,source,p,end))
   throw new IllegalArgumentException("Crown resources changed");
 }
}
