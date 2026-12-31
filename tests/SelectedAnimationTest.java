package in.aurawear.lab;
import static in.aurawear.lab.ActiveSlotTest.list;
import static in.aurawear.lab.MotionTransferTest.*;
/** Selected ID, full inventory, ordering changes and no silent still replacement. */
public final class SelectedAnimationTest {
 public static void main(String[] args)throws Exception{
  byte[] movie=A9504.motion(MotionFixture.still(),RepeatInstallTest::pixels);
  ActiveSlotTest.face=movie;
  for(int type=0;type<16;type++)if((type&2)!=0){
   byte[] initial=list(4,13,2,type,3,1,1,0,5,1);
   DialFlow f=prepare(movie,initial,247);
   assert f.currentTarget()==2&&f.unusedId()==0;
   assert !f.chooseCurrent(3)&&!f.removeSent&&f.next()==null;
   if(type!=3&&type!=7){
    assert !f.canUpdateCurrent()&&!f.chooseCurrent(2)&&!f.removeSent;continue;
   }
   assert f.chooseCurrent(2)&&!f.chooseCurrent(2)&&!f.chooseOther(2,true);
   inventory(f,list(1,0,2,type,3,1,4,13,5,1));
   byte[] after=list(3,1,1,0,2,7,5,1,4,13);
   ActiveSlotTest.complete(f,2,after);
   assert !f.removeSent&&f.liveUpdate;
   assert MotionTransferTest.after(f,list(1,0,2,7,3,1,4,1,5,1),list(1,0,2,7,3,1,4,1,5,1)).contains("Another slot");
   byte[] photo=list(3,1,1,0,2,15,5,1,4,13);
   assert MotionTransferTest.after(f,photo,photo).contains("Animation not confirmed");
   f=prepare(movie,initial,247);assert f.chooseCurrent(2);
   inventory(f,list(4,13,2,type-2,3,3,1,0,5,1));
   assert f.ended()&&f.next()==null&&f.offset==0&&!f.removeSent;
   f=prepare(movie,initial,247);assert f.chooseCurrent(2);inventory(f,initial);
   command(f,1);DialTest.ok(f,3,228,33);
   assert f.ended()&&f.next()==null&&f.offset==0&&!f.removeSent&&f.error.contains("Switch first");
  }
  System.out.println("Current ID updates, changed selection, wrong listing and active refusals passed");
 }
}
