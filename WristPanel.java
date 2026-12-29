package in.aurawear.lab;
import android.app.*;
import android.widget.*;
import android.text.InputFilter;
import java.util.Locale;

final class WristPanel {
 final Main a;
 TextView walk,focus,nudge;
 Button start,timer,config,send;
 ProgressBar progress;
 WristPanel(Main a){this.a=a;}
 Wrist live(){
  WatchLink w=WatchLink.current;
  return w!=null&&w.compatible()&&a.session()==w.tg?w.wrist:null;
 }
 void build(){
  LinearLayout card=a.section(a.plum);
  a.txt(card,"Walk mode",22,-1);
  walk=a.txt(card,"",16,a.accent);
  progress=new ProgressBar(a,null,android.R.attr.progressBarStyleHorizontal);
  progress.setProgressTintList(android.content.res.ColorStateList.valueOf(a.accent));
  card.addView(progress,-1,a.dp(12));
  start=a.button(card,"Start walk",()->{
   Wrist r=live();if(r==null)return;
   if(r.walk!=null){r.end("Finished");render();return;}
   choose(r,"Step goal",new String[]{"500","1,000","2,500","5,000","10,000"},i->r.begin(new int[]{500,1000,2500,5000,10000}[i]));
  });
  a.button(card,"Recent walks",()->{
   String address=a.savedAddress();
   String log=a.getSharedPreferences("automation."+address,0).getString("walkLog","No walks saved for this watch");
   new AlertDialog.Builder(a).setTitle("Recent walks").setMessage(log).setPositiveButton("Done",null).show();
  });
  a.txt(card,"Uses today’s watch counter about every 20 seconds. Stops on disconnect, reset, day change, 2 minutes without data or after 4 hours.",14,a.gray);
  card=a.section(a.iris);a.txt(card,"Wrist reminders",22,-1);
  nudge=a.txt(card,"",15,a.accent);
  config=a.button(card,"Set reminder",this::edit);
  send=a.button(card,"Send now",()->{
   Wrist r=live();
   if(r!=null)r.w.manualReminder(r.message());
  });
  a.txt(card,"Repeats only while connected. Quiet from 10 pm to 7 am. Reconnect restarts the interval. Use non-sensitive text visible on your watch.",14,a.gray);
  card=a.section(a.grape);a.txt(card,"Focus timer",22,-1);
  focus=a.txt(card,"",16,a.accent);
  timer=a.button(card,"Start focus",()->{
   Wrist r=live();if(r==null)return;
   if(r.focus!=0){r.timer(0);render();return;}
   choose(r,"Focus time",new String[]{"1 min • test","15 min","25 min","45 min","60 min"},i->r.timer(new int[]{1,15,25,45,60}[i]));
  });
  a.txt(card,"One watch alert at the end, even during quiet hours. Disconnect cancels it. Android may delay alerts.",14,a.gray);
  render();
 }
 void choose(Wrist r,String title,String[] items,java.util.function.IntConsumer task){
  new AlertDialog.Builder(a).setTitle(title).setItems(items,(d,i)->{
   if(r==live()){task.accept(i);render();}
  }).setNegativeButton("Cancel",null).show();
 }
 void edit(){
  Wrist r=live();if(r==null)return;
  choose(r,"Wrist reminder",new String[]{"Drink water","Move & stretch","Rest your eyes","Custom message","Turn off"},i->{
   if(i==4){r.configure(0,r.message());return;}
   if(i<3){interval(r,new String[]{"Drink water","Move & stretch","Rest your eyes"}[i]);return;}
   EditText input=new EditText(a);input.setSingleLine();input.setHint("Short watch message");
   input.setFilters(new InputFilter[]{new InputFilter.LengthFilter(48)});
   new AlertDialog.Builder(a).setTitle("Custom reminder").setView(input).setPositiveButton("Preview",(d,k)->{
    String text=input.getText().toString().trim();
    if(!text.isEmpty()&&r==live())interval(r,Alerts.clean(text));
   }).setNegativeButton("Cancel",null).show();
  });
 }
 void interval(Wrist r,String text){
  choose(r,text,new String[]{"Manual only","Every 30 min","Every 60 min","Every 90 min","Every 120 min"},i->r.configure(i*30,text));
 }
 String clock(long ms){long s=Math.max(0,ms)/1000;return String.format(Locale.ROOT,"%d:%02d",s/60,s%60);}
 void render(){
  Wrist r=live();Walk x=r==null?null:r.walk;
  for(Button b:new Button[]{start,config,send,timer})b.setEnabled(r!=null);
  boolean queued=r!=null&&r.w.pendingReminder!=null;
  send.setText(queued?"Cancel queued reminder":"Send now");
  send.setEnabled(r!=null&&(queued||r.w.frame==null));
  config.setEnabled(r!=null&&!queued);
  start.setText(x==null?"Start walk":"Finish walk");
  timer.setText(r!=null&&r.focus!=0?"Cancel focus":"Start focus");
  progress.setMax(x==null?100:x.goal);progress.setProgress(x==null||x.base<0?0:x.steps());
  if(r==null){walk.setText("Connect your paired Optimus 2 Pro");nudge.setText("Connect to set a reminder");focus.setText("Disconnected");return;}
  long now=r.now();
  walk.setText(x==null?"Choose a step goal":x.base<0?"Waiting for today’s first watch total…":x.stats()+"\nLast read "+clock(now-x.seen)+" ago");
  focus.setText(r.focus!=0?clock(r.focus-now)+" left":r.focusNote.isEmpty()?"Ready":r.focusNote);
  nudge.setText(r.message()+"\n"+(queued?"Waiting for current watch task • up to 60 s":r.w.alertStatus)+"\n"+(r.minutes()==0?"Repeat off":"Every "+r.minutes()+" min • check in "+clock(r.reminder-now)));
 }
}
