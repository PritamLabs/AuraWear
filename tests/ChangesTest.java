package in.aurawear.lab;
class ChangesTest {
 public static void main(String[] args){
  String d="2025-02-02  •  ",old="2025-02-01  •  ";
  assert Changes.compare(0,d+"80 steps",d+"120 steps").contains("+40 steps");
  assert Changes.compare(0,d+"80 steps",d+"0 steps").contains("reset");
  assert Changes.compare(0,old+"80 steps",d+"5 steps").contains("Different days");
  assert Changes.compare(0,null,d+"0 steps").contains("First saved");
  assert Changes.compare(1,d+"90 bpm",d+"80 bpm").contains("−10 bpm");
  assert Changes.compare(2,d+"92%",d+"94%").contains("+2 percentage points");
  assert Changes.compare(3,old+"5 h 55 min",d+"6 h 10 min").contains("+0 h 15 min");
  assert Changes.compare(4,d+"20 stress",d+"20 stress").contains("Unchanged");
  assert Changes.compare(4,"No stored reading",d+"20 stress").contains("Prior value unavailable");
  assert Changes.value(4,d+"0 stress")==null;
  System.out.println("History comparisons, missing data and separate daily step totals passed");
 }
}
