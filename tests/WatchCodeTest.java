package in.aurawear.lab;
public class WatchCodeTest {
 public static void main(String[] args){
  String device="FT_A9504_ABCD",address="12:34:56:78:AB:CD";
  for(String raw:new String[]{address,"12345678abcd","https://example.invalid/?mac=12%3A34%3A56%3A78%3Aab%3Acd","{\"mac\":\"12345678abcd\"}",device}){
   WatchCode code=WatchCode.parse(raw);
   assert code!=null&&code.matches(address,device);
   assert !code.matches(address,"Speaker");
   if(code.mac!=null)assert !code.matches("11:34:56:78:AB:CD",device);
  }
  for(String raw:new String[]{"https://example.invalid/app","%ZZ","000000000000","FFFFFFFFFFFF",address+" 22:33:44:55:66:77","abcd"})
   assert WatchCode.parse(raw)==null;
  System.out.println("QR identity tests passed");
 }
}
