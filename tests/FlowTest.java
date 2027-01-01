package in.aurawear.lab;
import java.util.*;
import java.nio.*;

/** Check that a smooth transfer stays within the same A9504 byte budget. */
public final class FlowTest {
 public static void main(String[] args)throws Exception{
  byte[] list=ActiveSlotTest.list(1,15,2,1,3,1,4,1);
  for(boolean four:new boolean[]{false,true}){
   byte[] seed=MotionFixture.withDigits(four);
   if(four)seed=A9504.clock(seed,-1,Regulator::pixels);
   byte[] wf=A9504.motion(seed,RepeatInstallTest::pixels,null,A9504.Timing.FLOW);
   int b=seed.length;
   assert wf.length==b+932376&&wf.length<1200000;
   ByteBuffer buf=A9504.buffer(wf);
   assert buf.getInt(b+24)==88&&buf.getInt(b+12)==1500;
   assert buf.getInt(b+8)==((16<<15)|1);
   assert A9504.timing(wf)==A9504.Timing.FLOW;
   assert Regulator.matches(wf)==four;
   assert Arrays.equals(seed,15,b,wf,15,b);
   MotionFixture.read(wf);
   for(int i=0;i<16;i++){
    MotionFixture.decode(wf,i,new int[466*466]);
    MotionTransferTest.invalid(wf,b+24+i*4,64);
   }
   MotionTransferTest.invalid(wf,b+8,(10<<15)|1);
   MotionTransferTest.invalid(wf,b+12,1800);
   for(int mtu:new int[]{41,185,247}){
    DialFlow sent=MotionTransferTest.send(wf,list,mtu,0,1);
    assert sent.receipt().contains("16 frames");
   }
   byte[] legacy=A9504.motion(seed,RepeatInstallTest::pixels);
   assert A9504.timing(legacy)==A9504.Timing.ORIGINAL;
   assert wf.length-legacy.length==132;
   byte[] fluid=A9504.motion(seed,RepeatInstallTest::pixels,null,A9504.Timing.FLUID);
   A9504.check(fluid);MotionFixture.read(fluid);
   assert fluid.length==b+932464&&fluid.length<1200000;
   assert A9504.timing(fluid)==A9504.Timing.FLUID&&Regulator.matches(fluid)==four;
   assert Arrays.equals(seed,15,b,fluid,15,b);
   for(int i=0;i<20;i++){
    MotionFixture.decode(fluid,i,new int[466*466]);
    MotionTransferTest.invalid(fluid,b+24+i*4,64);
   }
   MotionTransferTest.invalid(fluid,b+12,1500);
   MotionTransferTest.invalid(fluid,b+8,(16<<15)|1);
   for(int mtu:new int[]{41,185,247})
    assert MotionTransferTest.send(fluid,list,mtu,0,1).receipt().contains("20 frames");
   byte[] compact=A9504.motion(seed,RepeatInstallTest::pixels,null,A9504.Timing.COMPACT);
   assert compact.length==b+582744&&compact.length<850000;
   assert A9504.timing(compact)==A9504.Timing.COMPACT&&Regulator.matches(compact)==four;
   assert Arrays.equals(seed,15,b,compact,15,b);
   MotionFixture.read(compact);
   int[] rgb=new int[466*466];
   for(int i=0;i<10;i++)MotionFixture.decode(compact,i,rgb);
   MotionTransferTest.invalid(compact,b+8,(16<<15)|1);
   MotionTransferTest.invalid(compact,b+12,1500);
   MotionTransferTest.invalid(compact,b+24,88);
   for(int mtu:new int[]{41,185,247}){
    DialFlow sent=MotionTransferTest.send(compact,list,mtu,0,1);
    assert sent.receipt().contains("Compact")&&sent.requestType()==1;
   }
  }
  System.out.println("Four motion profiles, eighteen transfers, size budget and corrupt pointers checked");
 }
}
