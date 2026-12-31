package in.aurawear.lab;
import java.nio.file.*;
import java.util.*;

public final class RegulatorTest {
 static void check(byte[] template){
  byte[] original=template.clone();
  byte[] still=A9504.clock(template,-1,Regulator::pixels);
  assert Arrays.equals(template,original);
  byte[] wf=A9504.motion(still,RepeatInstallTest::pixels);
  assert Regulator.matches(wf);
  MotionFixture.read(wf);
  assert !Regulator.matches(still);
  int[] hashes=new int[10];
  for(int d=0;d<10;d++){
   int r=A9504.record(wf,d);
   int[] px=Regulator.pixels(d,wf[r+2]&255,wf[r+3]&255);
   hashes[d]=Arrays.hashCode(px);
   for(int i=0;i<d;i++)assert hashes[d]!=hashes[i];
   wf[r+6]^=1;assert !Regulator.matches(wf);wf[r+6]^=1;
  }
  // All 24-hour readings are distinct. Hour and minute selectors stay independent.
  Set<String> times=new HashSet<>();
  for(int t=0;t<1440;t++){
   int h=t/60,m=t%60;
   assert times.add(Arrays.toString(new int[]{hashes[h/10],hashes[h%10],hashes[m/10],hashes[m%10]}));
  }
  assert times.size()==1440;
 }
 public static void main(String[] args)throws Exception{
  check(MotionFixture.withDigits(true));
  if(args.length>0){
   A9504 real=new A9504(Files.readAllBytes(Paths.get(args[0])));
   for(int n=0;n<7;n++){
    byte[] file=real.faces[n].clone(),src=file.clone();
    A9504.numbersOnly(file);A9504.check(file);
    int calendar=A9504.buffer(file).getInt(A9504.buffer(file).getInt(52)-20);
    assert Arrays.equals(Arrays.copyOfRange(src,8,calendar),Arrays.copyOfRange(file,8,calendar));
    assert !Arrays.equals(file,src);
    for(int p=calendar+371;p<file.length;){
     int end=p+6+((file[p+2]&255)*(file[p+3]&255)+1)/2;
     for(int i=p+6;i<end;i++)assert file[i]==0;
     p=end;
    }
    if(n==6)check(file);
   }
  }
  System.out.println("Four pointers, 1440 unique times, changed glyphs and template checks passed");
 }
}
