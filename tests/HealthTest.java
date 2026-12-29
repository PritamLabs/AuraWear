package in.aurawear.lab;
import java.util.*;
class HealthTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  Health h=new Health();
  byte[] end={8,-18};
  byte[] header={8,3,1,10,(byte)234,7,12,28,0,0,0,2,0,4};
  check(Arrays.equals(h.request(0,8),new byte[]{8,3,1}));
  byte[] stats=new byte[20];
  Health.le(stats).putInt(0x10020308).putInt(1022).putInt(31).putInt(730).putInt(9);
  h.accept(stats);check(h.accept(end)&&!h.values[0].contains("1022"));
  h.request(0,8);h.accept(header);h.accept(stats);check(h.accept(end)&&h.values[0].contains("2026-12-28  •  1022 steps")&&h.values[0].contains("730"));
  h.request(1,8);header[1]=7;h.accept(header);h.accept(new byte[]{8,7,3,6,2,73,3,0,5,85});
  check(h.accept(end)&&h.values[1].contains("85 bpm"));
  byte[] req=h.request(2,8);check(req.length==19&&req[0]==51&&req[8]==4);
  byte[] b=new byte[52];
  Health.le(b).putInt(0xaddaadda).put((byte)1).putShort((short)50).putShort((short)4).putShort((short)8)
   .putShort(16,(short)2).putShort(25,(short)2026).put(27,(byte)12).put(28,(byte)28)
   .putInt(38,200).put(42,(byte)98).putInt(44,100).put(48,(byte)95).putShort(50,(short)Alerts.crc(b,0,50));
  for(int i=0;i<52;i+=19)check(h.accept(Alerts.chunk(b,i))==(i==38));
  check(h.values[2].contains("98%"));
  h.request(2,8);b[42]=55;for(int i=0;i<52;i+=19)h.accept(Alerts.chunk(b,i));
  check(h.values[2].contains("failed"));
  for(int i=0;i<3;i++)for(int n=0;n<52;n++){h.request(i,8);h.accept(Arrays.copyOf(b,n));h.accept(Arrays.copyOf(header,n));}
  System.out.println("Activity, heart rate, oxygen fragments and malformed data tests passed");
 }
}
