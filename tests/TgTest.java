package in.aurawear.lab;
import static in.aurawear.lab.TgFrames.*;
class TgTest {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
  for(Request r:Request.values())for(Request other:Request.values())check(r.matches(other.bytes())==(other==r));
  check(!info(null)&&!info(new byte[]{2,1}));byte[] b=new byte[14];b[0]=2;b[1]=1;check(info(b));
  b[1]=5;for(int i=0;i<256;i++){b[6]=(byte)i;check(battery(b)==(i<=100?i:-1));}
  check(battery(null)==-1&&battery(new byte[]{2,5,10})==-1);
  b[1]=4;check(address(b)==null);b[8]=(byte)180;b[13]=1;check("B4:00:00:00:00:01".equals(address(b)));
  check(phone(new byte[]{7,2,0})==0&&phone(new byte[]{7,2,1})==1&&phone(new byte[]{7,1,0})<0&&phone(null)<0&&phone(new byte[]{7,2,2})<0);
  System.out.println("Synthetic frame tests passed");
 }
}
