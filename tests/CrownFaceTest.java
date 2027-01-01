package in.aurawear.lab;
import java.io.*;
import java.nio.*;
import java.util.*;
import java.util.zip.*;

/** Synthetic PA stripes and deliberately artificial record tags. No watch opcodes are inferred. */
public final class CrownFaceTest {
 static byte[] fixture(){
  byte[] still=MotionFixture.still(true);
  int start=A9504.buffer(still).getInt(92);
  byte[] raw=Arrays.copyOf(still,start+3*18+5*(110+150+190));
  ByteBuffer b=A9504.buffer(raw);
  b.putShort(8,(short)3072);b.putInt(48,raw.length);
  for(int i=0;i<5;i++){
   int a=52+20*i;
   b.putShort(a+4,(short)(i==0?0x1002:i==1?0x1102:0x7000+i+8));
   b.putShort(a+6,(short)1).putShort(a+8,(short)233).putShort(a+10,(short)233);
   if(i<2){b.putShort(b.getInt(a)+8,(short)512);continue;}
   b.putInt(a,start);
   int h=i*40+30;
   Arrays.fill(raw,start,start+18+5*h,(byte)0);
   b.putShort(start,(short)0x4150).putShort(start+4,(short)6).putShort(start+6,(short)h);
   b.putShort(start+8,(short)512).putShort(start+10,(short)3);
   int q=start+18+2*h;
   for(int y=0;y<h;y++,q+=3)b.put(q,(byte)134).putShort(q+1,(short)(1000*i));
   start=q;
  }
  assert start==raw.length;
  return seal(raw);
 }
 static byte[] seal(byte[] raw){A9504.buffer(raw).putInt(4,A9504.sum(raw));return raw;}
 static byte[] zip(byte[]... files)throws IOException{
  ByteArrayOutputStream out=new ByteArrayOutputStream();
  try(ZipOutputStream stream=new ZipOutputStream(out)){
   int i=0;
   for(byte[] data:files){
    stream.putNextEntry(new ZipEntry("faces/"+(++i)+(i%2==0?".BIN":".watch")));
    stream.write(data);stream.closeEntry();
   }
  }
  return out.toByteArray();
 }
 static CrownFace read(byte[] data)throws IOException{return CrownFace.read(new ByteArrayInputStream(data));}
 static void reject(byte[] data)throws Exception{
  try{read(data);throw new AssertionError("Accepted invalid layout");}catch(IOException expected){}
 }
 static void refuse(Runnable action){
  try{action.run();throw new AssertionError("Missing transfer guard");}catch(IllegalArgumentException expected){}
 }
 public static void main(String[] args)throws Exception{
  byte[] candidate=fixture(),old=candidate.clone(),digital=MotionFixture.still();
  CrownFace c=read(candidate);
  reject(digital);reject(MotionFixture.still(true));reject(zip(digital,digital));reject(zip(old,old));
  reject(new byte[0]);reject(new byte[120]);reject(new byte[4000001]);reject(zip(new byte[1600001]));
  reject(Arrays.copyOf(old,old.length-1));
  byte[] damaged=old.clone();damaged[1000]++;reject(damaged);
  for(int at:new int[]{0,8,10,12,14,42,44,46,48,52,56,72,76,92,98,100,102,112,132,140}){
   byte[] corrupt=old.clone();corrupt[at]^=32;reject(seal(corrupt));
  }
  byte[] oob=old.clone();A9504.buffer(oob).putInt(112,Integer.MAX_VALUE);reject(seal(oob));
  int start=A9504.buffer(old).getInt(92);
  byte[] wrong=old.clone();wrong[start+16]++;reject(seal(wrong));
  byte[] repeated=old.clone();A9504.buffer(repeated).putShort(116,A9504.buffer(old).getShort(96));reject(seal(repeated));
  ByteArrayOutputStream copy=new ByteArrayOutputStream();read(zip(digital,old)).save(copy);
  assert Arrays.equals(copy.toByteArray(),old);
  int[] art=RepeatInstallTest.pixels(0),thumb=new int[262*262];
  byte[] wf=c.animate(art,thumb,RepeatInstallTest::pixels);
  assert Arrays.equals(old,candidate);
  assert !Arrays.equals(wf,152,start,old,152,start);
  assert Arrays.equals(wf,start,old.length,old,start,old.length);
  assert Arrays.equals(wf,52,152,old,52,152);
  assert !Regulator.matches(wf)&&A9504.isMotion(wf);
  MotionFixture.read(wf);
  assert new DialFlow(wf,247,c).requestType()==1;
  refuse(()->new DialFlow(wf,247));refuse(()->new DialFlow(old,247,c));
  refuse(()->new DialFlow(digital,247,c));
  byte[] altered=wf.clone();altered[altered.length-A9504.TRAILER-1]^=32;seal(altered);
  refuse(()->new DialFlow(altered,247,c));
  byte[] fields=wf.clone();fields[108]^=16;seal(fields);refuse(()->new DialFlow(fields,247,c));
  if(args.length>0){
   try{read(java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(args[0])));throw new AssertionError();}
   catch(CrownFace.Rejected e){assert e.getMessage().contains("7 layouts");System.out.println(e.getMessage());}
  }
  System.out.println("Crown synthetic layers, archive bounds, source preservation and transfer isolation passed");
 }
}
