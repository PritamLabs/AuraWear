package in.aurawear.lab;
import static in.aurawear.lab.ActiveSlotTest.*;
import static in.aurawear.lab.MotionTransferTest.*;

/** Replay the reported 5/5, ordinary ID 5 active case with an occupied-ID-rejecting watch. */
public final class SelectedAnimationTest {
 static final byte[] original=list(1,1,2,1,3,1,4,13,5,3);
 static final byte[] switched=list(4,13,5,1,2,1,3,1,1,3);
 static final byte[] released=list(1,3,2,1,3,1,4,13);
 static DialFlow approved(){
  DialFlow f=ActiveSlotTest.prepare(original);
  assert f.motionPin==5&&f.motionSwitch()&&!f.add()&&f.next()==null;
  assert !f.confirmMotionReplacement(5)&&!f.confirmMotionReplacement(4)&&!f.removeSent;
  assert f.refreshMotion(5);inventory(f,switched);
  assert f.next()==null&&f.currentTarget()==1&&f.motionPin==5&&!f.motionSwitch();
  assert !f.confirmMotionReplacement(1)&&!f.confirmMotionReplacement(2)&&!f.confirmMotionReplacement(4);
  assert f.confirmMotionReplacement(5)&&!f.confirmMotionReplacement(5);
  inventory(f,switched);
  assert !f.vacantTarget()&&f.stage==DialFlow.Stage.REMOVE;
  byte[] cmd=f.next();assert cmd[2]==2&&A9504.buffer(cmd).getInt(3)==5;
  return f;
 }
 static void stopped(DialFlow f){
  assert f.ended()&&f.next()==null&&f.openCode==-1&&f.offset==0&&f.vacancy==null&&!f.vacantTarget();
 }
 static void existingAnimation(){
  byte[] active=list(2,1,4,1,1,1,5,1,3,7);
  byte[] off=list(2,1,4,1,1,1,5,3,3,5);
  byte[] emptyTwo=list(1,1,3,5,4,1,5,3);
  for(byte[] state:new byte[][]{active,off,emptyTwo}){
   DialFlow f=ActiveSlotTest.prepare(state);
   f.retryVacancy=2;
   assert f.motionPin==3&&!f.refreshMotion(0)&&!f.refreshMotion(2)&&!f.add();
   assert !f.confirmMotionReplacement(2)&&!f.confirmMotionReplacement(5)&&f.next()==null;
   if(f.motionSwitch()){assert f.refreshMotion(3);inventory(f,off);}
   assert !f.refreshMotion(0)&&!f.confirmMotionReplacement(2)&&f.confirmMotionReplacement(3);
   inventory(f,state==emptyTwo?emptyTwo:off);
   assert f.stage==DialFlow.Stage.REMOVE&&A9504.buffer(f.next()).getInt(3)==3;
  }
  for(byte[] changed:new byte[][]{emptyTwo,list(1,1,2,5,3,1,4,1,5,3),list(1,1,2,1,3,4,4,1,5,3)}){
   DialFlow f=ActiveSlotTest.prepare(active);
   assert f.refreshMotion(3);inventory(f,changed);blocked(f);
  }
  for(int hint:new int[]{-1,0,1,3,4,6,999}){
   byte[] vacant=list(1,3,3,1,4,1,5,1);
   DialFlow f=ActiveSlotTest.prepare(vacant);f.retryVacancy=hint;
   assert f.motionAddition()==2&&!f.confirmMotionReplacement(3)&&f.add();
   inventory(f,vacant);command(f,1);DialTest.ok(f,3,228,6);
   assert f.openCode==6&&f.offset==0&&!f.removeSent&&f.ended()&&f.next()==null;
  }
 }
 public static void main(String[] args)throws Exception{
  face=A9504.motion(MotionFixture.still(),RepeatInstallTest::pixels);
  existingAnimation();
  for(int flag=0;flag<16;flag++)if((flag&2)!=0){
   byte[] initial=list(4,13,2,flag,3,1,1,0,5,1);
   DialFlow f=ActiveSlotTest.prepare(initial);
   assert f.currentTarget()==2&&!f.confirmMotionReplacement(2)&&!f.removeSent&&f.next()==null;
   assert f.refreshMotion(2);inventory(f,list(1,2,2,flag-2,3,1,4,13,5,1));
   if((flag&1)==0){blocked(f);continue;}
   assert !f.motionSwitch()&&f.confirmMotionReplacement(2);
   inventory(f,initial);blocked(f);
  }
  // Delayed removal. Only read-only LISTs may be retried.
  DialFlow f=approved();DialTest.ok(f,3,228,1);
  inventory(f,switched);inventory(f,list(1,3,2,1,3,1,4,13,5,1));
  assert f.unchangedReads==2&&!f.vacantTarget();
  inventory(f,released);
  assert f.vacantTarget()&&f.receipt().contains("vacant verified");
  byte[] after=list(3,1,5,7,4,13,2,1,1,1);complete(f,5,after);
  byte[] photo=list(3,1,5,15,4,13,2,1,1,1);
  assert after(f,photo,photo).contains("Animation not confirmed");
  byte[] other=list(3,1,5,7,4,1,2,1,1,1);
  assert after(f,other,other).contains("Another slot");
  f=approved();DialTest.ok(f,3,228,1);
  for(int i=0;i<3;i++)inventory(f,switched);
  stopped(f);assert f.stillListed;
  for(byte[] bad:new byte[][]{list(1,3,2,1,3,1,5,1),list(1,3,2,1,2,1,4,13),
                             list(1,1,2,3,3,1,4,13),list(1,3,2,1,3,1),original}){
   f=approved();DialTest.ok(f,3,228,1);inventory(f,bad);stopped(f);
  }
  for(int code:new int[]{0,3,33,255}){
   f=approved();DialTest.ok(f,3,228,code);
   if(code==33)inventory(f,released);
   stopped(f);
  }
  f=approved();DialTest.ok(f,3,228,1);inventory(f,released);
  command(f,1);DialTest.ok(f,3,228,3);
  assert f.ended()&&f.next()==null&&f.offset==0&&f.openCode==3&&f.target==5&&f.error.contains("empty ID 5");
  System.out.println("5/5 normal ID 5 switch, vacancy proof, stale replies, wrong ID, OPEN 3 and protected slots passed");
 }
}
