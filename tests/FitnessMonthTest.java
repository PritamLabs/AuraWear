package in.aurawear.lab;
import java.time.*;
public class FitnessMonthTest {
 public static void main(String[] args){
  FitnessMonth m=new FitnessMonth(YearMonth.of(2024,2),LocalDate.of(2024,3,1),5000);
  m.accept(0,"2024-03-01  •  6000 steps");
  m.accept(0,"2024-02-30  •  9000 steps");
  m.accept(0,"2024-02-29  •  6500 steps");
  m.accept(0,"2024-02-29  •  6000 steps");
  m.accept(0,"2024-02-28  •  5000 steps");
  m.accept(0,"2024-02-26  •  5100 steps");
  m.accept(0,"2024-02-25  •  0 steps");
  m.accept(1,"2024-02-29  •  64 bpm");
  m.accept(2,"2024-02-29  •  101%");
  m.accept(2,"2024-02-29  •  98%");
  m.accept(3,"2024-02-29  •  6 h 15 min");
  m.accept(4,"2024-02-29  •  35 stress");
  assert m.days.size()==4;
  assert java.util.Arrays.equals(m.days.get(29),new Integer[]{6500,64,98,375,35});
  assert m.summary().contains("16600 saved steps across 4 days");
  assert m.summary().contains("Daily average 4150");
  assert m.summary().contains("Days met 3  ·  Best streak 2 days");
  FitnessMonth n=new FitnessMonth(m.month,LocalDate.of(2024,2,2),0);
  n.accept(0,"2024-02-03  •  999 steps");
  assert n.days.isEmpty();
  n.accept(1,"2024-02-01  •  76 bpm");
  assert n.summary().startsWith("No step totals");
  n.accept(0,"2024-02-02  •  999 steps");
  assert !n.met(2)&&!n.summary().contains("streak");
  System.out.println("Fitness month passed");
 }
}
