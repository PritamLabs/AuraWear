package in.aurawear.lab;
import android.app.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.view.*;
import android.widget.*;

/** Views shared by the gallery and the full-screen photo editor. */
class PhotoUi {
 final Main a;
 static final int BG=Violet.NIGHT,WHITE=Color.WHITE,MUTED=Violet.MUTED,LINE=Violet.RAISED,ACCENT=Violet.ACCENT;
 PhotoUi(Main main){a=main;}
 int d(int n){return a.dp(n);}
 LinearLayout column(){LinearLayout l=new LinearLayout(a);l.setOrientation(LinearLayout.VERTICAL);return l;}
 LinearLayout row(){LinearLayout l=new LinearLayout(a);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 LinearLayout.LayoutParams weight(){return new LinearLayout.LayoutParams(0,-2,1);}
 LinearLayout.LayoutParams fill(){return new LinearLayout.LayoutParams(-1,0,1);}
 void action(View v,Runnable run){
  v.setOnClickListener(b->run.run());v.setFocusable(true);
  v.setForeground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x38d2baff),null,new ColorDrawable(WHITE)));
 }
 TextView text(String s,int size,int color){
  TextView t=new TextView(a);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.CENTER);
  t.setIncludeFontPadding(false);return t;
 }
 TextView pill(String label,Runnable run){
  TextView v=text(label,16,BG);v.setLetterSpacing(.045f);v.setMinHeight(d(48));v.setPadding(d(10),d(8),d(10),d(8));
  v.setBackground(a.shape(ACCENT,32));action(v,run);return v;
 }
 void rule(LinearLayout parent){View v=new View(a);v.setBackgroundColor(LINE);parent.addView(v,-1,Math.max(1,d(1)));}
 void header(LinearLayout parent,String label,Runnable back){
  LinearLayout h=row();h.setPadding(d(4),0,d(4),0);parent.addView(h,-1,d(56));
  h.addView(icon("back","Back",WHITE,back),d(48),d(48));
  TextView title=text(label,17,WHITE);title.setTypeface(Typeface.create("sans-serif-medium",0));h.addView(title,weight());
  h.addView(new Space(a),d(48),1);
 }
 Dialog page(View view,int bg){
  Dialog dialog=new Dialog(a,android.R.style.Theme_Material_NoActionBar);
  dialog.setContentView(view);Window w=dialog.getWindow();
  w.setBackgroundDrawable(new ColorDrawable(bg));w.setStatusBarColor(bg);w.setNavigationBarColor(bg);
  w.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
  dialog.show();w.setLayout(-1,-1);return dialog;
 }
 View icon(String kind,String desc,int color,Runnable run){
  View v=new Icon(kind,color);if(desc!=null)v.setContentDescription(desc);
  if(run!=null)action(v,run);return v;
 }
 final class Icon extends View{
  final String kind;final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
  Icon(String s,int color){super(a);kind=s;p.setStyle(Paint.Style.STROKE);p.setStrokeCap(Paint.Cap.ROUND);p.setStrokeJoin(Paint.Join.ROUND);p.setStrokeWidth(1.75f);p.setColor(color);}
  void line(Canvas c,float... points){
   Path path=new Path();path.moveTo(points[0],points[1]);for(int i=2;i<points.length;i+=2)path.lineTo(points[i],points[i+1]);c.drawPath(path,p);
  }
  protected void onDraw(Canvas c){
   c.save();c.translate(getWidth()/2f,getHeight()/2f);
   float u=Math.min(getWidth(),getHeight())/40f;c.scale(u,u);
   switch(kind){
    case "face":c.drawCircle(0,0,12,p);line(c,0,-7,0,0,6,3);break;
    case "motion":c.drawCircle(0,0,12,p);line(c,-3,-5,5,0,-3,5,-3,-5);break;
    case "camera":line(c,-12,-7,-7,-7,-5,-11,5,-11,7,-7,11,-7,13,-5,13,9,11,11,-11,11,-13,9,-13,-5,-12,-7);c.drawCircle(0,1,5,p);break;
    case "gallery":c.drawRoundRect(-10,-11,12,9,3,3,p);line(c,-13,-5,-13,10,-11,13,7,13);line(c,-10,5,-4,-1,0,3,5,-2,12,5);c.drawCircle(-3,-5,1.8f,p);break;
    case "edit":line(c,0,-9,-9,-9,-9,9,9,9,9,0);line(c,-3,3,-2,-1,8,-11,11,-8,1,2,-3,3);break;
    case "back":line(c,7,0,-7,0,-1,-6);line(c,-7,0,-1,6);break;
    case "next":line(c,-7,0,7,0,1,-6);line(c,7,0,1,6);break;
    case "chevron":line(c,-3,-7,4,0,-3,7);break;
    case "close":line(c,-5,-5,5,5);line(c,5,-5,-5,5);break;
    case "rotate":c.drawArc(-10,-10,10,10,-90,245,false,p);line(c,-5,-14,0,-10,-5,-6);line(c,-8,-5,-8,5,3,5,3,-5,-8,-5);break;
    case "reset":c.drawArc(-9,-9,9,9,205,295,false,p);line(c,-9,-10,-9,-3,-2,-3);break;
   }
   c.restore();
  }
 }
}
