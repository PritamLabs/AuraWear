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
   assert ids.add(id)&&!MotionTheme.archived(id)&&id>=0&&id<113;
   if(id>=50)digital++;
  }
  assert live.length==103&&digital==53;
  for(int i=0;i<103;i++)assert ids.contains(i)!=MotionTheme.archived(i);
  for(int k=0;k<10;k++){
   int id=103+k;
   assert live[k]==id;
   MotionTheme theme=MotionTheme.get(id);
   assert names.add(theme.name)&&paths.add(theme.folder);
   assert theme.layout>=0&&theme.layout<6&&(theme.ink>>>24)==255;
   assert theme.width<=.95f&&theme.height<=.95f&&theme.style>=0&&theme.style<10;
   for(int i=0;i<A9504.FRAMES;i++){
    assert MotionTheme.frame(i/(float)A9504.FRAMES)==i;
    byte[] frame=Files.readAllBytes(Paths.get("assets","motion",theme.folder,i+".webp"));
    ByteBuffer b=ByteBuffer.wrap(frame).order(ByteOrder.LITTLE_ENDIAN);
    assert frame.length<100000&&art.add(Arrays.hashCode(frame));
    assert b.getInt(0)==0x46464952&&b.getInt(4)==frame.length-8&&b.getInt(8)==0x50424557;
    assert b.getInt(12)==0x20385056&&b.getShort(26)==466&&b.getShort(28)==466;
   }
  }
  assert MotionTheme.frame(1f)==0&&MotionTheme.frame(.999f)==9;
  assert MotionTheme.valid(-1,MotionTheme.SIZES)==0&&MotionTheme.valid(4,MotionTheme.CROPS)==0;
  assert art.size()==100;
  System.out.println("103 gallery IDs, 10 retained legacy IDs and 100 different 466px WebP frames passed");
 }
}
