package in.aurawear.lab;
import java.time.LocalDate;
class TrendsTest {
 public static void main(String[] args){
  LocalDate today=LocalDate.of(2026,1,1);
  Trends weekly=new Trends(0,1,today);
  for(String s:new String[]{"2026-01-01  •  500 steps","2026-01-01  •  200 steps","2025-12-29  •  100 steps","2025-12-28  •  0 steps","2026-01-02  •  30 steps","2025-02-31  •  30 steps"})weekly.add(s);
  assert weekly.days.size()==3&&weekly.bucket(0)[0]==300&&weekly.bucket(0)[1]==2;
  assert weekly.bucket(1)[1]==1&&weekly.bucket(1)[0]==0&&weekly.bucket(2)[1]==0;
  Trends sleep=new Trends(3,2,today);sleep.add("2025-12-31  •  7 h 15 min");
  assert sleep.bucket(1)[0]==435&&sleep.bucket(0)[1]==0;
  Trends stress=new Trends(4,0,today);stress.add("2026-01-01  •  101 stress");
  stress.add("2026-01-01  •  No stored reading");assert stress.days.isEmpty();
  stress.add("2026-01-01  •  40 stress (last stored)");assert stress.bucket(0)[0]==40;
  assert sleep.format(435).equals("7 h 15 min")&&weekly.summary().contains("3 recorded days");
  assert weekly.summary().contains("Low 0 steps")&&weekly.summary().contains("High 500 steps");
  Trends year=new Trends(0,3,today);
  year.add("2024-02-29  •  900 steps");year.add("2024-12-31  •  100 steps");
  assert year.bucket(2)[0]==500&&year.bucket(2)[1]==2&&year.bucket(1)[1]==0;
  System.out.println("Trend dates, missing values, sleep, repeats and boundaries passed");
 }
}
