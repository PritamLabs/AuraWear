package in.aurawear.lab;

import java.nio.*;
import java.util.*;
import java.security.*;

/** Synthetic watch, no BLE or hardware claims. Read the WF from its own public fields. */
public final class MotionTransferTest {
 static DialFlow prepare(byte[] file,byte[] list,int mtu){
  DialFlow f=new DialFlow(file,mtu);
  DialTest.profile(f,true);
  inventory(f,list);
  return f;
 }
 static void inventory(DialFlow f,byte[] list){
  assert Arrays.equals(f.next(),new byte[]{14,2});
  f.written();assert f.reply(false,list);
 }
 static void command(DialFlow f,int op){
  byte[] wire=f.next();
  ByteBuffer b=ByteBuffer.wrap(wire).order(ByteOrder.LITTLE_ENDIAN);
  assert wire.length==16&&b.get()==3&&(b.get()&255)==228&&b.get()==op;
  assert b.getInt()==f.target&&b.get()==1&&b.getInt()==f.file.length&&b.getInt()==0;
 }
 static void invalid(byte[] file,int at,int value){
  byte[] bad=file.clone();
  ByteBuffer b=ByteBuffer.wrap(bad).order(ByteOrder.LITTLE_ENDIAN);
  b.putInt(at,value);
  b.putInt(4,A9504.sum(bad));
  try{A9504.check(bad);throw new AssertionError("Accepted corruption at "+at);}catch(IllegalArgumentException expected){}
  try{new DialFlow(bad,247);throw new AssertionError("Could send invalid motion");}catch(IllegalArgumentException expected){}
 }
 static String after(DialFlow completed,byte[] first,byte[] second){
  DialFlow f=new DialFlow();f.doubleCheck=true;
  DialTest.profile(f,true);inventory(f,first);inventory(f,second);
  assert f.ended()&&f.next()==null;
  return f.compare(completed);
 }
 static DialFlow send(byte[] file,byte[] list,int mtu,int verify,int finish)throws Exception{
  DialFlow f=prepare(file,list,mtu);
  assert f.motion&&f.stage==DialFlow.Stage.CHOOSE&&!f.waiting()&&!f.photoReplacement();
  for(int i=0;i<f.installed;i++)assert !f.eligible(i)&&!f.choose(i);
  assert f.add()&&f.target==5;
  inventory(f,list);
  command(f,1);DialTest.ok(f,3,228,1);
  byte[] header=f.next();
  assert ByteBuffer.wrap(header).order(ByteOrder.LITTLE_ENDIAN).getInt(3)==file.length;
  DialTest.ok(f,209,1,0);f.next();DialTest.ok(f,209,5,10);
  int pos=0,sum=0;
  byte[] received=new byte[file.length];
  while(f.stage==DialFlow.Stage.DATA){
   byte[] packet=f.next();assert packet.length<=mtu-3;
   for(int i=3;i<packet.length;i++){received[pos++]=packet[i];sum+=packet[i]&255;}
   f.written();
   if(pos==file.length)assert f.inWindow==10&&f.lastData()&&f.next()==null&&f.confirmed<pos;
   if(f.waitReply)assert f.receive("27F7",DialFlow.frame(11,209,2).put((byte)0).putInt(sum).putInt(pos).array());
  }
  assert Arrays.equals(file,received)&&pos==file.length&&f.confirmed==pos;
  MotionFixture.read(received);
  byte[] v=f.next();assert v.length==38&&(v[0]&255)==209&&v[1]==3;
  assert ByteBuffer.wrap(v).order(ByteOrder.LITTLE_ENDIAN).getInt(2)==sum;
  StringBuilder md5=new StringBuilder();
  for(byte b:MessageDigest.getInstance("MD5").digest(received))md5.append(String.format(Locale.ROOT,"%02x",b&255));
  assert new String(v,6,32,java.nio.charset.StandardCharsets.US_ASCII).equals(md5.toString());
  DialTest.ok(f,209,3,verify);
  if(verify==0){command(f,3);DialTest.ok(f,3,228,finish);}
  assert f.ended()&&f.next()==null&&!f.removeSent&&!f.removed;
  assert f.verifyCode==verify&&f.finishCode==(verify==0?finish:-1);
  assert f.receipt().contains("Motion")&&f.receipt().contains("OPEN 1");
  assert (f.stage==DialFlow.Stage.DONE)==(verify==0&&finish==1);
  return f;
 }
 public static void main(String[] args)throws Exception{
  byte[] still=MotionFixture.still(),copy=still.clone();
  byte[] file=A9504.motion(still,k->{int[] p=new int[466*466];Arrays.fill(p,k<<20);return p;});
  assert Arrays.equals(still,copy)&&!A9504.isMotion(still);
  assert Arrays.equals(Arrays.copyOfRange(still,15,still.length),Arrays.copyOfRange(file,15,still.length));
  int base=still.length;
  MotionFixture.read(file);A9504.check(file);
  invalid(file,48,file.length); // 0.1.56 / .57 wrote the EOF instead of the extension offset.
  invalid(file,48,Integer.MAX_VALUE);invalid(file,48,base-8);
  invalid(file,base,file.length-base-1);invalid(file,base+4,0);
  invalid(file,base+24,65);invalid(file,base+60,64);
  invalid(file,92,-1);invalid(file,112,Integer.MAX_VALUE);invalid(file,14,1);
  invalid(file,base+64,0);invalid(file,base+8,1);
  byte[] list=Arrays.copyOf(DialTest.inventory(),23);
  list[2]=4;list[7]=15; // Active photo, with one remaining slot.
  DialFlow full=prepare(file,DialTest.inventory(),247);
  assert full.stage==DialFlow.Stage.CHOOSE&&!full.confirmMotionReplacement(1)&&!full.add()&&!full.choose(4)&&!full.removeSent&&full.next()==null;
  DialFlow legacy=new DialFlow(file,247);DialTest.profile(legacy,false);
  assert legacy.ended()&&legacy.next()==null;
  DialFlow raced=prepare(file,list,247);assert raced.add();
  inventory(raced,DialTest.inventory());assert raced.ended()&&!raced.removeSent&&raced.next()==null;
  byte[] unknown=list.clone();unknown[7]|=16;assert prepare(file,unknown,247).ended();
  DialFlow rejected=prepare(file,list,247);assert rejected.add();inventory(rejected,list);
  command(rejected,1);DialTest.ok(rejected,3,228,6);
  assert rejected.ended()&&rejected.next()==null&&!rejected.removeSent&&rejected.openCode==6;
  DialFlow complete=send(file,list,247,0,1);
  byte[] result=Arrays.copyOf(list,28);result[2]=5;result[23]=5;result[27]=5;
  assert after(complete,result,result).contains("check playback");
  assert after(complete,list,list).contains("absent");
  assert after(complete,result,list).contains("unconfirmed");
  result[27]=13;assert after(complete,result,result).contains("type unconfirmed");
  list[7]=2;list[12]=13; // Inactive photo, still never eligible for removal.
  send(file,list,185,0,6);send(file,list,41,7,-1);
  System.out.println("Motion WF offsets, legacy rejection, active/inactive photo protection, 3 MTUs and post-install checks passed");
 }
}
