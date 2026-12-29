package in.aurawear.lab;
import java.time.*;
import java.util.Arrays;
class ClockTest {
 public static void main(String[] args){
  ZonedDateTime india=ZonedDateTime.of(2026,12,29,18,57,59,0,ZoneId.of("Asia/Kolkata"));
  assert Arrays.equals(WatchClock.encode(india),new byte[]{3,1,-22,7,12,29,18,57,59,1,0,0,0,0,74,1});
  assert WatchClock.encode(india.minusDays(2))[9]==6;
  assert WatchClock.encode(india.minusDays(1))[9]==0;
  byte[] west=WatchClock.encode(india.withZoneSameInstant(ZoneOffset.ofHours(-5)));
  assert west[14]==-44&&west[15]==-2;
  byte[] leap=WatchClock.encode(ZonedDateTime.parse("2024-02-29T23:59:59Z").plusSeconds(1));
  assert leap[4]==3&&leap[5]==1&&leap[6]==0&&leap[14]==0;
  try{WatchClock.encode(india.withYear(1999));throw new AssertionError();}catch(IllegalArgumentException ok){}
  System.out.println("Clock frames, half-hour offsets, weekday and midnight rollover passed");
 }
}
