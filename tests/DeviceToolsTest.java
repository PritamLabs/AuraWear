package in.aurawear.lab;
import java.time.*;
import java.util.*;

public class DeviceToolsTest {
 public static void main(String[] args){
  DayGoals g=new DayGoals(-1,6000,-1,30,-1,480);
  assert g.available==0&&g.score==-1;
  assert new DayGoals(0,6000,0,30,-1,480).score==0;
  assert new DayGoals(12000,6000,0,30,240,480).score==50;
  assert new DayGoals(6000,0,15,30,-1,480).score==50;
  assert DayGoals.minutes("7 h 26 min")==446&&DayGoals.minutes("0 h 60 min")==-1;
  assert DayGoals.minutes("—")==-1&&DayGoals.minutes("25 h 11 min")==-1;
  assert "27°C".equals(AlertRules.temperature("Agartala 27°C · Sunny"));
  assert "-7°C".equals(AlertRules.temperature("−7℃"));
  assert "86°F".equals(AlertRules.temperature("Today 86 °F"));
  for(String bad:new String[]{"31","PIN 123456","1209°C","300°F","80°C","28°",""})assert AlertRules.temperature(bad)==null;
  assert !AlertRules.mirror(false,Set.of("*"),"com.whatsapp");
  assert !AlertRules.mirror(true,Set.of("*"),"in.aurawear.lab");
  assert AlertRules.mirror(true,Set.of("*"),"example.app");
  assert !AlertRules.mirror(true,Set.of("com.whatsapp"),"other");
  ZoneId z=ZoneId.of("Asia/Kolkata");long now=Instant.parse("2026-12-31T17:40:00Z").toEpochMilli();
  long at=ReminderPlan.next(LocalTime.of(7,10),now,z);assert at-now==8*3600000;
  ReminderPlan daily=new ReminderPlan(at,true,"Wake up | today");
  assert !daily.due(at-1)&&daily.due(at)&&daily.due(at+59999)&&!daily.due(at+60000);
  assert daily.advance(at,z).at-at==86400000;
  assert daily.advance(at+2*86400000L,z).at==at+3*86400000L;
  assert ReminderPlan.read(daily.save()).title.equals(daily.title);
  ReminderPlan event=new ReminderPlan(at+10000,false,"Meeting");
  assert event.advance(at+10000,z)==null;
  assert ReminderPlan.load(Set.of(event.save(),daily.save(),"broken","d|z|a","e|-1|x")).get(0).at==at;
  System.out.println("Recorded goals, temperature extraction, opt-in filters, missed alerts and date rollover passed");
 }
}
