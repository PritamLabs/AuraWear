package in.aurawear.lab;
class StressTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 static Health read(byte[] b,boolean crc){
  Health h=new Health();
  byte[] req=h.request(4,7);
  check(req[13]==16&&req[14]==1);
  if(crc)Health.le(b).putShort(50,(short)Alerts.crc(b,0,50));
  for(int i=0;i<52;i+=19)h.accept(Alerts.chunk(b,i));
  return h;
 }
 public static void main(String[] args){
  byte[] b=new byte[52];
  Health.le(b).putInt(0xaddaadda).put((byte)1).putShort((short)50).putShort((short)4).putShort((short)7)
   .put(12,(byte)16).putShort(16,(short)2).putInt(20,12).putShort(25,(short)2026).put(27,(byte)12).put(28,(byte)29)
   .putInt(38,200).put(42,(byte)47).putInt(44,100).put(48,(byte)35);
  Health h=read(b,true);
  check(h.valid&&Metric.display(4,h.values[4])[0].equals("47"));
  Health.le(b).putInt(20,0);
  check(read(b,true).valid);
  Health.le(b).putInt(20,12);
  b[42]=44;check(!read(b,false).valid);
  b[12]=1;check(!read(b,true).valid);
  b[12]=16;b[42]=-1;b[48]=0;check(!read(b,true).valid);
  b[48]=30;b[16]=4;check(!read(b,true).valid);
  b[16]=2;b[9]=8;check(!read(b,true).valid);
  System.out.println("Stress score, sequence, bounds, metric and CRC passed");
 }
}
