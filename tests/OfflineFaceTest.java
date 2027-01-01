package in.aurawear.lab;

import java.nio.*;
import java.nio.file.*;
import java.util.*;

/** A clean installation has no documents, filesystem permissions or network dependency. */
public final class OfflineFaceTest {
 static int[] digit(int n,int w,int h){
  int[] p=new int[w*h];
  for(int y=0;y<h;y++)Arrays.fill(p,y*w,y*w+2+n,0xffffffff);
  return p;
 }
 static void compare(byte[] local,byte[] reference){
  // Compare the complete layout with a local source, skipping only the
  // checksum and the original font's punctuation and fallback artwork.
  ByteBuffer b=A9504.buffer(reference);
  int bank=b.getInt(92);
  for(int c:new int[]{46,58,127,128}){
   int off=b.getInt(bank+80+3*(c-46))&0xffffff;
   if(off==0)continue;
   int p=bank+off,n=((reference[p+2]&255)*(reference[p+3]&255)+1)/2;
   Arrays.fill(local,p+6,p+6+n,(byte)0);Arrays.fill(reference,p+6,p+6+n,(byte)0);
  }
  assert local.length==reference.length;
  for(int i=8;i<local.length;i++)assert local[i]==reference[i]:"Layout differs at "+i;
 }
 public static void main(String[] args)throws Exception{
  A9504.Raster raster=OfflineFaceTest::digit;
  Path temp=Files.createTempDirectory("aura-fresh");
  Path zip=temp.resolve("a9504.zip");
  A9504 fresh=A9504.local(zip.toFile(),raster);
  assert fresh.builtIn()&&!Files.exists(zip);
  Files.write(zip,new byte[]{80,75,3,4,1});
  assert A9504.local(zip.toFile(),raster).builtIn()&&Files.size(zip)==5;
  Files.delete(zip);Files.delete(temp);
  A9504 saved=args.length==0?null:A9504.local(Paths.get(args[0]).toFile(),raster);
  if(saved!=null)assert !saved.builtIn();
  for(int i=0;i<7;i++){
   int[] art=RepeatInstallTest.pixels(i),thumb=new int[262*262];Arrays.fill(thumb,0xff89bbcc);
   byte[] base=fresh.custom(i,art,thumb);
   assert base.length==(i==6?254008:219730);
   A9504.check(base);
   byte[] before=base.clone();A9504.numbersOnly(base);assert Arrays.equals(before,base);
   assert !A9504.isMotion(base)&&new DialFlow(base,247).requestType()==2;
   if(saved!=null){
    byte[] traditional=saved.custom(i,art,thumb);A9504.numbersOnly(traditional);
    compare(before,A9504.clock(traditional,-1,raster));
   }
   byte[] motion=A9504.motion(base,RepeatInstallTest::pixels);
   MotionFixture.read(motion);assert !Regulator.matches(motion);
   assert A9504.isMotion(motion)&&new DialFlow(motion,247).requestType()==1;
   assert motion.length==(i==6?1186252:1151974);
   if(i==6){
    RegulatorTest.check(base);
    byte[] crown=A9504.motion(A9504.clock(base,-1,Regulator::pixels),RepeatInstallTest::pixels);
    assert Regulator.matches(crown);
    MotionTransferTest.send(crown,ActiveSlotTest.list(1,3,2,1,3,1,4,13),247,0,1);
   }
  }
  System.out.println("Seven local layouts, missing/corrupt cache, still/motion separation and Four dials passed");
 }
}
