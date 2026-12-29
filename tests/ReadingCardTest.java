package in.aurawear.lab;
class ReadingCardTest {
 public static void main(String[] args){
  String old="2025-01-01  •  96% (last stored)";
  for(String problem:new String[]{"Not read","Waiting","Reading…","Incomplete sample","Timeout"}){
   String[] display=ReadingCard.present(2,problem,false,old,"12:01");
   assert display[0].equals("96%")&&display[1].contains("Last saved · 2025-01-01");
  }
  assert ReadingCard.present(2,old,true,old,"12:01")[1].contains("Sample time unknown");
  assert ReadingCard.present(1,"Reading…",false,"2026-12-30  •  72 bpm (last stored)","11:02")[0].equals("72");
  assert ReadingCard.present(4,"Timeout",false,null,null)[0].equals("—");
  assert ReadingCard.present(4,"2026-01-01  •  30 stress",true,"2026-02-01  •  42 stress","11:02")[0].equals("42");
  Health h=new Health();h.request(1,1);
  h.accept(new byte[]{8,7,1,10,-22,7,12,29,0,0,0,2,0,4});
  h.accept(new byte[]{8,7,3,2,1,65});h.accept(new byte[]{8,-18});
  assert !h.valid&&!h.success[1];
  System.out.println("Stale display and partial pulse tests passed");
 }
}
