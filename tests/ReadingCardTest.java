package in.aurawear.lab;
class ReadingCardTest {
 public static void main(String[] args){
  String old="2025-01-01  •  96% (last stored)";
  for(String problem:new String[]{"Not read","Waiting","Reading…","Incomplete sample","Timeout"}){
   String[] display=ReadingCard.present(2,problem,false,old,"12:01");
   assert display[0].equals("—")&&!display[1].contains("96");
  }
  assert ReadingCard.present(2,old,true,old,"12:01")[1].contains("Sample time unknown");
  Health h=new Health();h.request(1,1);
  h.accept(new byte[]{8,7,1,10,-22,7,12,29,0,0,0,2,0,4});
  h.accept(new byte[]{8,7,3,2,1,65});h.accept(new byte[]{8,-18});
  assert !h.valid&&!h.success[1];
  System.out.println("Stale display and partial pulse tests passed");
 }
}
