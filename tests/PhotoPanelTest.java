package in.aurawear.lab;
import java.nio.*;
import static in.aurawear.lab.ActiveSlotTest.list;

public final class PhotoPanelTest {
 static byte[] file;
 static DialFlow read(byte[] faces){
  DialFlow f=new DialFlow(file,185);f.photoPanel=true;
  DialTest.profile(f,true);MotionTransferTest.inventory(f,faces);return f;
 }
 static void remove(DialFlow f,int id){
  byte[] b=f.next();assert b.length==7&&b[0]==3&&(b[1]&255)==228&&b[2]==2;
  assert ByteBuffer.wrap(b).order(ByteOrder.LITTLE_ENDIAN).getInt(3)==id;
  DialTest.ok(f,3,228,1);
 }
 static void crop(){
  for(int[] size:new int[][]{{180,1200},{2025,314},{528,528},{1,1},{401,550}}){
   CropTransform t=new CropTransform(size[0],size[1]);
   t.pinch(2,42,-48,0,0);assert t.zoom==2&&t.x==-42&&t.y==48;
   for(int r=0;r<4;r++){
    t.move(1e6f,-1e6f);
    assert Math.abs(t.x-t.extent(true))<.01&&Math.abs(t.y+t.extent(false))<.01;
    float x=t.x,y=t.y;t.rotate();assert Math.abs(t.x+y)<.01&&Math.abs(t.y-x)<.01;
   }
   assert t.turns==0;t.pinch(25,10,10,0,0);assert t.zoom==6;
   t.pinch(Float.NaN,10,10,0,0);assert t.zoom==6;
   t.pinch(.01f,0,0,0,0);assert t.zoom==1;
   t.reset();assert t.x==0&&t.y==0&&t.turns==0&&t.zoom==1;
  }
 }
 public static void main(String[] args)throws Exception{
  crop();file=MotionFixture.still();
  byte[] base=list(1,3,5,1,3,5,2,1),photo=list(1,3,5,1,3,5,2,1,4,13);
  byte[] active=list(1,1,5,1,3,5,2,1,4,15),reordered=list(4,13,1,3,5,1,2,1,3,5);
  DialFlow f=read(base);
  assert f.stage==DialFlow.Stage.CHOOSE&&f.next()==null&&f.photoTarget(4);
  assert !f.choosePhoto(4,true)&&!f.choosePhoto(2,false)&&!f.disposable(1)&&!f.disposable(5);
  assert f.choosePhoto(4,false);MotionTransferTest.inventory(f,base);
  assert f.stage==DialFlow.Stage.OPEN&&!f.removeSent&&f.next()[7]==3;
  f=read(photo);assert f.photoTarget(4)&&!f.photoTarget(3)&&!f.choosePhoto(1,false)&&!f.choose(4);
  assert f.choosePhoto(4,false)&&!f.choosePhoto(3,true);
  MotionTransferTest.inventory(f,active);assert f.ended()&&!f.removeSent;
  f=read(active);assert !f.choosePhoto(4,false)&&!f.choosePhoto(4,true)&&!f.choosePhoto(2,true);
  f=read(photo);assert f.choosePhoto(4,false);MotionTransferTest.inventory(f,reordered);
  remove(f,4);MotionTransferTest.inventory(f,base);
  assert f.removed&&f.stage==DialFlow.Stage.OPEN&&f.next()[7]==3&&f.target==4;
  f=read(photo);assert f.choosePhoto(4,true);MotionTransferTest.inventory(f,photo);
  remove(f,4);MotionTransferTest.inventory(f,base);
  assert f.removed&&f.stage==DialFlow.Stage.DONE&&f.next()==null&&f.offset==0;
  f=read(photo);assert f.choosePhoto(3,true);MotionTransferTest.inventory(f,reordered);
  remove(f,3);MotionTransferTest.inventory(f,base);
  assert f.stage==DialFlow.Stage.FAILED&&f.next()==null;
  for(byte[] bad:new byte[][]{list(1,3,1,5),list(1,1,2,5),list(1,3,2,13,3,13),list(1,3,4,7),list(0,3),list(1,3,4,33)}){
   f=read(bad);assert f.ended()&&!f.choosePhoto(2,true)&&!f.removeSent;
  }
  f=read(list(1,3,2,1,4,1,3,5,5,1));assert f.photoTarget(3)&&!f.photoTarget(2);
  System.out.println("Photo crop, add, replace, delete, stale lists and active/stock locks passed");
 }
}
