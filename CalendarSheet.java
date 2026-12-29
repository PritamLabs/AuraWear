package in.aurawear.lab;

import android.app.AlertDialog;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.time.format.DateTimeFormatter;

final class CalendarSheet {
 final Main a;
 final String watch;
 final int goal;
 YearMonth month=YearMonth.now();
 int ticket;
 AlertDialog dialog;
 LinearLayout grid,info;
 TextView title,summary;
 Button next;
 TextView selected;
 CalendarSheet(Main a){
  this.a=a;watch=a.savedAddress();goal=a.getSharedPreferences("ui",0).getInt("goal",0);
 }
 void open(){
  if(watch.isEmpty()){
   Toast.makeText(a,"Select a saved watch first",Toast.LENGTH_SHORT).show();
   return;
  }
  ScrollView scroller=new ScrollView(a);
  LinearLayout body=column();
  body.setPadding(a.dp(16),a.dp(12),a.dp(16),a.dp(12));
  body.setBackgroundColor(a.ink);
  scroller.addView(body);
  title=a.txt(body,"",22,a.paper);
  LinearLayout nav=a.actions(body);
  a.button(nav,"Back",()->load(month.minusMonths(1)));
  a.button(nav,"Today",()->load(YearMonth.now()));
  next=a.button(nav,"Next",()->load(month.plusMonths(1)));
  a.split(nav);
  summary=a.txt(body,"",14,a.gray);
  grid=column();body.addView(grid);
  info=column();body.addView(info);
  a.txt(body,"Latest saved value per watch date. Missing days break streaks and are excluded from averages. Goals use your current target.",13,a.gray);
  dialog=new AlertDialog.Builder(a).setView(scroller).setPositiveButton("Close",null).show();
  load(month);
 }
 LinearLayout column(){
  LinearLayout box=new LinearLayout(a);box.setOrientation(LinearLayout.VERTICAL);return box;
 }
 void load(YearMonth requested){
  if(requested.isAfter(YearMonth.now())||requested.getYear()<1)return;
  month=requested;
  int id=++ticket;
  title.setText(month.format(DateTimeFormatter.ofPattern("MMMM uuuu")));
  next.setEnabled(month.isBefore(YearMonth.now()));
  grid.removeAllViews();info.removeAllViews();selected=null;
  summary.setText("Reading saved history…");
  HealthLog.get(a).month(watch,month,goal,data->{
   if(id!=ticket||a.isDestroyed()||!dialog.isShowing())return;
   if(!watch.equals(a.savedAddress())){dialog.dismiss();return;}
   if(data==null){summary.setText("Could not load saved history");return;}
   summary.setText(data.summary());
   render(data);
  });
 }
 void render(FitnessMonth data){
  int offset=month.atDay(1).getDayOfWeek().getValue()-1;
  String[] headings={"M","T","W","T","F","S","S"};
  int last=month.lengthOfMonth();
  int focus=month.equals(YearMonth.from(data.today))?data.today.getDayOfMonth():
   data.days.keySet().stream().mapToInt(Integer::intValue).max().orElse(1);
  for(int start=-7;start<offset+last;start+=7){
   LinearLayout row=new LinearLayout(a);grid.addView(row);
   for(int i=0;i<7;i++){
    int day=start+i-offset+1;
    TextView cell=new TextView(a);
    cell.setGravity(Gravity.CENTER);cell.setTextSize(14);
    cell.setTextColor(a.gray);cell.setMinHeight(a.dp(start<0?30:48));
    row.addView(cell,new LinearLayout.LayoutParams(0,-2,1));
    if(start<0){cell.setText(headings[i]);continue;}
    if(day<1||day>last)continue;
    boolean saved=data.days.containsKey(day),met=data.met(day);
    cell.setText(day+(met?"\n✓":saved?"\n•":""));
    cell.setTextColor(saved?a.accent:a.gray);
    cell.setContentDescription(month.atDay(day)+(met?", goal met":saved?", saved data":", no data"));
    if(month.atDay(day).isAfter(data.today)){cell.setAlpha(.35f);continue;}
    cell.setOnClickListener(v->select(data,day,cell));
    cell.setFocusable(true);
    if(day==focus)select(data,day,cell);
   }
  }
  a.txt(grid,goal>0?"• Saved    ✓ Goal met":"• Saved",13,a.gray);
 }
 void select(FitnessMonth data,int day,TextView cell){
  if(selected!=null)selected.setBackground(null);
  selected=cell;
  GradientDrawable shape=new GradientDrawable();
  shape.setCornerRadius(a.dp(14));shape.setStroke(a.dp(2),a.accent);
  cell.setBackground(shape);
  info.removeAllViews();
  a.txt(info,month.atDay(day).format(DateTimeFormatter.ofPattern("EEEE, d MMM")),19,a.paper);
  Integer[] row=data.days.get(day);
  if(row==null){a.txt(info,"No saved readings",15,a.gray);return;}
  for(int k=0;k<row.length;k++){
   String value=row[k]==null?"—":Changes.format(k,row[k]);
   a.txt(info,Health.names[k]+"    "+value,15,row[k]==null?a.gray:a.paper);
  }
 }
}
