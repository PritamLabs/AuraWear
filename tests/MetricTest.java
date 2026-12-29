package in.aurawear.lab;
class MetricTest {
 static void check(boolean b){if(!b)throw new AssertionError();}
 public static void main(String[] args){
  String d="2026-12-29  •  ";
  check(Metric.display(0,d+"93 steps\nCalories 2")[1].contains("Calories 2"));
  check(Metric.display(1,d+"64 bpm (last stored)")[0].equals("64"));
  check(Metric.display(2,d+"97% (last stored)")[0].equals("97%"));
  check(Metric.display(3,d+"6 h 30 min")[0].equals("6 h 30 min"));
  check(Metric.display(1,"No matching reply within 12 s")[0].equals("—"));
  System.out.println("Metric display and error states passed");
 }
}
