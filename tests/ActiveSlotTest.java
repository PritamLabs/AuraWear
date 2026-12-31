package in.aurawear.lab;

import java.util.Arrays;
import java.nio.*;

public final class ActiveSlotTest {
 static byte[] face;
 static byte[] list(int... pairs){
  ByteBuffer out=DialFlow.frame(3+5*pairs.length/2,14,2).put((byte)(pairs.length/2));
  for(int i=0;i<pairs.length;i+=2)out.putInt(pairs[i]).put((byte)pairs[i+1]);
  return out.array();
 }
 static DialFlow prepare(byte[] slots){return MotionTransferTest.prepare(face,slots,247);}
 static void check(DialFlow f,byte[] slots){MotionTransferTest.inventory(f,slots);}
 static void blocked(DialFlow f){
  assert f.ended()&&f.next()==null&&!f.removeSent&&f.offset==0;
 }
 static void free(DialFlow f,int id,byte[] remaining){
  assert !f.vacantTarget()&&!f.removeSent&&f.stage==DialFlow.Stage.REMOVE;
  assert Arrays.equals(f.next(),new byte[]{3,(byte)228,2,(byte)id,0,0,0});
  DialTest.ok(f,3,228,1);assert !f.vacantTarget();
  check(f,remaining);
  assert f.vacantTarget()&&f.target==id&&Arrays.equals(f.vacancy,remaining);
 }
 static void complete(DialFlow f,int id,byte[] slots)throws Exception{
  assert f.stage==DialFlow.Stage.OPEN&&f.target==id&&f.replacement==id;
  assert f.removeSent&&f.removed&&f.removeCode==1&&f.vacantTarget();
  MotionTransferTest.command(f,1);DialTest.ok(f,3,228,1);
  f.next();DialTest.ok(f,209,1,0);f.next();DialTest.ok(f,209,5,10);
  int n=0,sum=0;
  while(f.stage==DialFlow.Stage.DATA){
   byte[] packet=f.next();
   for(int i=3;i<packet.length;i++){
    assert packet[i]==face[n++];sum+=packet[i]&255;
   }
   f.written();
   if(f.waitReply)assert f.receive("27F7",DialFlow.frame(11,209,2).put((byte)0).putInt(sum).putInt(n).array());
  }
  assert n==face.length&&f.stage==DialFlow.Stage.VERIFY;
  f.next();DialTest.ok(f,209,3,0);
  MotionTransferTest.command(f,3);DialTest.ok(f,3,228,1);
  assert f.target==id&&f.stage==DialFlow.Stage.DONE&&f.next()==null;
  String report=MotionTransferTest.after(f,slots,slots);
  assert report.contains("Same ID "+id)&&report.contains("verify")&&!report.contains("absent");
 }
 public static void main(String[] args)throws Exception{
  face=A9504.motion(MotionFixture.still(),k->{int[] p=new int[466*466];Arrays.fill(p,k<<20);return p;});
  byte[] original=list(1,1, 2,1, 5,1, 3,7);
  byte[] reordered=list(3,5, 1,3, 5,1, 2,1);
  byte[] full=list(1,1, 2,1, 5,1, 3,7, 4,5);
  byte[] swapped=list(4,7, 3,5, 1,1, 5,1, 2,1);
  DialFlow f=prepare(original);
  assert f.currentTarget()==3&&f.unusedId()==4&&!f.removableMotionTarget(3);
  assert !f.confirmMotionReplacement(3)&&!f.removeSent&&f.next()==null;
  byte[] parked=list(1,3,2,1,5,1,3,5);
  f=prepare(parked);
  assert !f.confirmMotionReplacement(1)&&!f.confirmMotionReplacement(4);
  assert f.confirmMotionReplacement(3)&&!f.confirmMotionReplacement(3)&&!f.add();
  check(f,reordered);free(f,3,list(1,3,5,1,2,1));complete(f,3,parked);
  assert MotionTransferTest.after(f,parked,reordered).contains("Same ID 3");
  assert MotionTransferTest.after(f,original,full).contains("unconfirmed");
  assert MotionTransferTest.after(f,full,full).contains("Unexpected");
  assert MotionTransferTest.after(f,list(1,3,2,1,5,1),list(1,3,2,1,5,1)).contains("missing");
  f=prepare(full);int rev=f.revision;
  assert f.motionPin==3&&!f.refreshMotion(0)&&!f.refreshMotion(4)&&f.refreshMotion(3);check(f,swapped);
  assert f.motionPin==3&&f.revision!=rev&&f.currentTarget()==4&&!f.add();
  assert !f.confirmMotionReplacement(4)&&f.confirmMotionReplacement(3);
  check(f,swapped);free(f,3,list(4,7,1,1,5,1,2,1));complete(f,3,swapped);
  // A refused OPEN after a verified vacancy cannot fall back to a spare ID.
  f=prepare(parked);assert f.confirmMotionReplacement(3);check(f,parked);
  free(f,3,list(1,3,2,1,5,1));MotionTransferTest.command(f,1);DialTest.ok(f,3,228,33);
  assert f.ended()&&f.next()==null&&f.offset==0&&f.error.contains("declined")&&f.openCode==33;
  f=prepare(full);assert f.refreshMotion(3);check(f,swapped);
  assert f.confirmMotionReplacement(3);check(f,full);blocked(f);
  f=prepare(original);assert !f.add()&&f.motionAddition()==0&&!f.removeSent;
  f=prepare(list(1,3,2,1,3,5,4,5,5,1));blocked(f);
  f=prepare(full);assert f.refreshMotion(3);check(f,full);
  assert f.motionSwitch()&&!f.add()&&!f.confirmMotionReplacement(3)&&!f.confirmMotionReplacement(4);
  assert f.refreshMotion(3);check(f,swapped);
  assert !f.motionSwitch()&&f.motionPin==3&&!f.confirmMotionReplacement(4)&&f.next()==null;
  assert f.confirmMotionReplacement(3);check(f,swapped);
  free(f,3,list(1,1,2,1,5,1,4,7));complete(f,3,swapped);
  f=prepare(full);assert f.refreshMotion(3);check(f,swapped);
  assert f.confirmMotionReplacement(3);check(f,full);blocked(f);
  f=prepare(full);assert f.refreshMotion(3);check(f,swapped);
  assert f.confirmMotionReplacement(3);check(f,swapped);f.next();
  DialTest.ok(f,3,228,33);check(f,swapped);
  assert f.ended()&&f.removeSent&&!f.removed&&f.next()==null&&f.offset==0;
  f=prepare(original);assert f.refreshMotion(3);check(f,list(1,3,2,1,5,1,3,4));blocked(f);
  f=prepare(list(1,1,2,1,5,1,3,6));assert !f.confirmMotionReplacement(3);
  assert f.refreshMotion(3);check(f,list(1,3,2,1,5,1,3,5));
  assert f.motionPin==3&&f.removableMotionTarget(f.indexOf(3))&&!f.add();
  for(int flags:new int[]{0,2,3,4,6,7,8,10,11,12,14,15}){
   f=prepare(list(1,1,2,1,5,(flags&2)==0?3:1,3,flags));
   assert !f.confirmMotionReplacement(3)&&!f.removeSent;
  }
  for(byte[] bad:new byte[][]{list(1,7,1,5),list(3,7,4,7),list(3,7,6,1),list(3,5),list(3,23)}){
   f=prepare(bad);blocked(f);assert !f.confirmMotionReplacement(3);
  }
  for(int i=0;i<4;i++)for(int bit=1;bit<256;bit*=2){
   f=prepare(parked);assert f.confirmMotionReplacement(3);
   byte[] changed=parked.clone();changed[7+i*5]^=(byte)bit;check(f,changed);blocked(f);
  }
  System.out.println("Pinned IDs, explicit removal, vacancy, protected slots and refusal passed");
 }
}
