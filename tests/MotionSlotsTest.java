package in.aurawear.lab;
import static in.aurawear.lab.ActiveSlotTest.list;
import static in.aurawear.lab.MotionTransferTest.*;

public final class MotionSlotsTest {
 public static void main(String[] args)throws Exception{
  byte[] source=MotionFixture.still(),motion=A9504.motion(source,RepeatInstallTest::pixels);
  try{
   A9504.motion(source,k->RepeatInstallTest.pixels(k==9?1:k));
   throw new AssertionError("Duplicate frame accepted");
  }catch(IllegalArgumentException expected){}
  for(int type:new int[]{1,5,9,13}){
   byte[] full=list(3,1,5,0,2,type|2,1,1,4,1);
   byte[] parked=list(5,0,4,3,1,1,2,type,3,1);
   DialFlow f=prepare(motion,full,247);
   assert f.stage==DialFlow.Stage.CHOOSE&&f.id(f.activeFace())==2;
   assert !f.confirmMotionReplacement(2)&&!f.add();
   assert f.refreshMotion(2);inventory(f,full);assert f.motionSwitch();
   assert f.refreshMotion(2);inventory(f,parked);
   assert !f.confirmMotionReplacement(1)&&!f.confirmMotionReplacement(4)&&!f.confirmMotionReplacement(5);
   assert f.confirmMotionReplacement(2);
   inventory(f,parked);
   ActiveSlotTest.free(f,2,list(3,1,4,3,1,1,5,0));
   command(f,1);assert f.target==2;DialTest.ok(f,3,228,6);
   assert f.ended()&&f.next()==null&&f.offset==0;
  }
  byte[] msg=list(5,3,1,1,2,13,3,0,4,1);
  DialFlow f=prepare(motion,msg,247);
  assert !f.refreshMotion(0)&&!f.confirmMotionReplacement(2)&&f.refreshMotion(5);
  inventory(f,list(1,1,5,1,2,15,3,0,4,1));
  assert f.confirmMotionReplacement(5);inventory(f,msg);
  assert f.ended()&&!f.removeSent&&f.next()==null;
  f=prepare(motion,list(1,2,2,0,3,4,4,8,5,12),247);
  for(int i=1;i<=5;i++)assert !f.confirmMotionReplacement(i);
  assert f.next()==null;
  System.out.println("Full watch, pin across reordered switch, protected IDs, stale consent and no still fallback passed");
 }
}
