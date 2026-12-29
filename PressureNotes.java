package in.aurawear.lab;
import android.app.*;
import android.widget.*;
import android.content.*;
import android.text.InputType;
import java.util.*;

/** Manual notebook only. Never included in sensor data, trends or automatic exports. */
final class PressureNotes {
 static void open(Main a){
  String address=a.savedAddress();
  if(address.isEmpty()){Toast.makeText(a,"Set up your watch profile first",Toast.LENGTH_SHORT).show();return;}
  SharedPreferences prefs=a.getSharedPreferences("manual_pressure."+address,0);
  LinearLayout box=new LinearLayout(a);box.setOrientation(1);int p=a.dp(20);box.setPadding(p,p,p,p);
  a.txt(box,"Manual entries in mmHg • kept on this phone for this watch. Separate from pulse and watch sync.",14,a.gray);
  LinearLayout row=a.actions(box);
  EditText upper=field(a,row,"Systolic"),lower=field(a,row,"Diastolic");a.split(row);
  TextView list=new TextView(a);
  Runnable show=()->{
   List<String> keys=new ArrayList<>(prefs.getAll().keySet());keys.sort(Collections.reverseOrder());
   StringBuilder text=new StringBuilder();
   for(String key:keys)text.append(android.text.format.DateFormat.format("dd MMM yyyy · HH:mm",Long.parseLong(key))).append("\n").append(prefs.getString(key,"")).append(" mmHg\n\n");
   list.setText(keys.isEmpty()?"No manual entries":text.toString());
  };
  a.button(box,"Save entry",()->{
   String x=upper.getText().toString().trim(),y=lower.getText().toString().trim();
   if(!x.matches("[1-9][0-9]{0,2}")||!y.matches("[1-9][0-9]{0,2}")){lower.setError("Enter both numbers");return;}
   prefs.edit().putString(""+System.currentTimeMillis(),x+"/"+y).apply();
   upper.setText("");lower.setText("");show.run();
  });
  a.button(box,"Clear manual entries",()->new AlertDialog.Builder(a).setTitle("Delete all manual BP entries for this watch?")
   .setNegativeButton("Cancel",null).setPositiveButton("Delete",(d,i)->{prefs.edit().clear().apply();show.run();}).show());
  list.setTextColor(a.paper);list.setTextSize(16);box.addView(list);show.run();
  ScrollView scroll=new ScrollView(a);scroll.addView(box);
  new AlertDialog.Builder(a).setTitle("Blood pressure · manual").setView(scroll).setPositiveButton("Close",null).show();
 }
 static EditText field(Main a,LinearLayout row,String hint){
  EditText e=new EditText(a);e.setHint(hint);e.setInputType(InputType.TYPE_CLASS_NUMBER);e.setSaveEnabled(false);row.addView(e,-1,-2);return e;
 }
}
