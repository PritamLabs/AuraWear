package in.aurawear.lab;

import java.nio.file.*;
import java.util.*;
import java.nio.*;

public final class MotionThemeTest {
 public static void main(String[] args)throws Exception{
  int[] live=MotionTheme.GALLERY;
  Set<Integer> ids=new HashSet<>(),art=new HashSet<>();
  Set<String> names=new HashSet<>(),paths=new HashSet<>();
  int digital=0;
  for(int id:live){
   assert ids.add(id)&&!MotionTheme.archived(id)&&id>=0&&id<116;
   if(id>=50)digital++;
  }
  assert live.length==106&&digital==56;
  for(int i=0;i<103;i++)assert ids.contains(i)!=MotionTheme.archived(i);
  for(int k=0;k<13;k++){
   int id=103+k;
   assert ids.contains(id);
   MotionTheme theme=MotionTheme.get(id);
   assert names.add(theme.name)&&theme.layout==2;
   assert theme.scene==k;
   for(int pos=0;pos<6;pos++)for(int size=0;size<3;size++){
    float x=theme.shiftX(pos),y=theme.shiftY(pos,size),r=233+Math.max(Math.abs(x),Math.abs(y));
    assert x-r<=-232.99&&x+r>=232.99&&y-r<=-232.99&&y+r>=232.99;
    assert r<=293;
   }
   if(k>=10){assert theme.procedural();continue;}
   assert paths.add(theme.folder);
   assert theme.layout>=0&&theme.layout<6&&(theme.ink>>>24)==255;
   assert theme.width<=.95f&&theme.height<=.95f&&theme.style>=0&&theme.style<10;
   for(int i=0;i<A9504.FRAMES;i++){

    byte[] frame=Files.readAllBytes(Paths.get("assets","motion",theme.folder,i+".webp"));
    ByteBuffer b=ByteBuffer.wrap(frame).order(ByteOrder.LITTLE_ENDIAN);
    assert frame.length<100000&&art.add(Arrays.hashCode(frame));
    assert b.getInt(0)==0x46464952&&b.getInt(4)==frame.length-8&&b.getInt(8)==0x50424557;
    assert b.getInt(12)==0x20385056&&b.getShort(26)==466&&b.getShort(28)==466;
   }
  }
  for(int count:new int[]{5,10}){
   assert MotionTheme.sample(0,count)==0&&MotionTheme.sample(1,count)==0;
   assert MotionTheme.sample(.5f,count)==count-1;
   for(int i=0;i<1600;i++){
    float t=i/1600f,x=MotionTheme.sample(t,count);
    assert x>=0&&x<=count-1;
    assert Math.abs(x-MotionTheme.sample(1-t,count))<.00001;
    assert Math.abs(x-MotionTheme.sample(t+.001f,count))<.032;
   }
  }
  for(A9504.Timing t:A9504.Timing.values()){
   float last=0;
   for(int k=0;k<t.count;k++)for(int offset:new int[]{0,t.period-1}){
    long ms=k*t.period+offset;
    assert MotionTheme.phase(ms,t,true)==k/(float)t.count;
    assert MotionTheme.phase(ms,t,false)>=last;
    last=MotionTheme.phase(ms,t,false);
   }
   assert MotionTheme.phase(t.count*t.period,t,false)==0;
  }
  for(int k=1;k<=16;k++)assert Math.abs(MotionTheme.sample(k/16f,10)-MotionTheme.sample((k-1)/16f,10))<=1.287f;
  assert MotionTheme.valid(-1,MotionTheme.SIZES)==0&&MotionTheme.valid(4,MotionTheme.CROPS)==0;
  assert art.size()==100;
  System.out.println("106 gallery IDs, 10 retained legacy IDs and 100 different 466px WebP frames passed");
 }
}
