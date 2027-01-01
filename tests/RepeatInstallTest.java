package in.aurawear.lab;

import java.nio.file.*;
import java.util.*;

/** Optional argument is the owner's locally imported A9504 ZIP. Never committed. */
public final class RepeatInstallTest {
 static int[] pixels(int k){
  int[] row=new int[466*466];Arrays.fill(row,0xff111822);
  for(int y=100;y<340;y++)Arrays.fill(row,y*466+64+25*k,y*466+126+25*k,0xff8442de);
  return row;
 }
 static void verify(byte[] source,boolean stacked)throws Exception{
  byte[] original=source.clone();
  byte[] first=A9504.motion(source,RepeatInstallTest::pixels);
  byte[] second=A9504.motion(source,k->pixels(9-k));
  assert !Arrays.equals(first,second)&&Arrays.equals(source,original);
  assert second.length==(stacked?1186252:1151974);
  MotionFixture.read(first);MotionFixture.read(second);
  byte[] inventory=ActiveSlotTest.list(1,3,2,1,3,1,4,13);
  DialFlow added=MotionTransferTest.send(first,inventory,247,0,1);
  byte[] live=ActiveSlotTest.list(1,1,2,1,3,1,4,13,5,7);
  String result=MotionTransferTest.after(added,live,live);
  assert result.contains("• active")&&result.contains("check playback");
  DialFlow update=MotionTransferTest.prepare(second,live,185);
  assert !update.add()&&!update.confirmMotionReplacement(5);
  assert update.refreshMotion(5);
  byte[] parked=ActiveSlotTest.list(5,5,4,13,3,1,2,1,1,3);
  MotionTransferTest.inventory(update,parked);
  assert update.motionPin==5&&update.confirmMotionReplacement(5);
  MotionTransferTest.inventory(update,parked);
  ActiveSlotTest.free(update,5,inventory);
  ActiveSlotTest.face=second;
  ActiveSlotTest.complete(update,5,parked);
  assert update.removeSent&&update.removed&&update.requestType()==1;
  assert MotionTransferTest.after(update,parked,parked).contains("inactive");
  byte[] photo=ActiveSlotTest.list(5,13,4,13,3,1,2,1,1,3);
  assert MotionTransferTest.after(update,photo,photo).contains("watch lists a photo");
  byte[] damaged=second.clone();damaged[14]=1;A9504.buffer(damaged).putInt(4,A9504.sum(damaged));
  try{new DialFlow(damaged,247);throw new AssertionError("Motion was downgraded to photo");}
  catch(IllegalArgumentException expected){}
  assert new DialFlow(source,247).requestType()==2;
 }
 public static void main(String[] args)throws Exception{
  if(args.length==0){
   verify(MotionFixture.still(),false);verify(MotionFixture.still(true),true);
  }else{
   A9504 pack=new A9504(Files.readAllBytes(Paths.get(args[0])));
   for(int i=0;i<7;i++){
    byte[] base=pack.custom(i,pixels(0),new int[262*262]);
    verify(A9504.clock(base,0xffffbe96,null),i==6);
   }
   System.out.println("All seven supplied A9504 layouts passed");
  }
  System.out.println("Two different animations, switch before reuse, list checks and photo isolation passed");
 }
}
