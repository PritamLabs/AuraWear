package in.aurawear.lab;
public class ButtonProbeTest {
 public static void main(String[] args){
  ButtonProbe p=new ButtonProbe();
  p.add("27F2:late",36000,false);p.add("27F2:old",-1,false);
  assert p.bits.isEmpty();
  for(int i=0;i<6;i++){
   p.add("27F2:background",i*6000,false);
   if(i%2==1){
    p.add("27F7:private",i*6000,false);
    p.add("key:4:24",i*6000,true);
   }
  }
  p.add("key:4:24",12000,true);
  assert p.candidates(true).contains("no distinct");
  assert p.candidates(false).endsWith("27F7");
  String report=p.finish();
  assert !report.contains("private")&&!report.contains("27F2")&&p.bits.isEmpty();
  for(int i=0;i<257;i++)p.add("27F7:"+i,7000,false);
  assert p.overflow&&p.finish().contains("retry");
 }
}
