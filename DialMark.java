package in.aurawear.lab;

import android.graphics.*;

/** Drawn into the image layer. The watch adds its own clock and date later. */
final class DialMark {
 static final String AURA="A U R A";
 private static final Typeface TYPE=Typeface.create("sans-serif",Typeface.BOLD);
 private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG|Paint.SUBPIXEL_TEXT_FLAG);
 private final Rect bounds=new Rect();
 private final Path crest=new Path();
 private String text;
 private float left,baseline,half;
 DialMark(){
  ink.setTypeface(TYPE);
  crest.moveTo(-14,-5);crest.lineTo(-7,0);crest.lineTo(0,-9);
  crest.lineTo(7,0);crest.lineTo(14,-5);crest.lineTo(10,6);
  crest.lineTo(-10,6);crest.close();
 }
 // Logical panel is 466 px, centred at (0,0). Keep the mark inside
 // the minute ring and outside the entire native clock/date column.
 static int centre(int layout){
  if(layout<0||layout>6)throw new IllegalArgumentException("Clock position");
  if(layout==6)return -176;
  return (layout&1)==0?156:-150;
 }
 void watch(Canvas c,int layout,boolean crown,int colour,String label){
  draw(c,centre(layout),crown&&layout!=6,colour,label,layout==6?104:150);
 }
 void draw(Canvas c,int y,boolean crown,int colour,String label,int maxWidth){
  if(label==null||label.isEmpty())return;
  if(!label.equals(text)||maxWidth!=limit){
   text=label;limit=maxWidth;ink.setTextSize(19);
   ink.getTextBounds(text,0,text.length(),bounds);
   if(bounds.isEmpty()){text=null;return;}
   float fit=Math.min(1f,Math.min(maxWidth/(float)bounds.width(),17f/bounds.height()));
   ink.setTextSize(19*fit);ink.getTextBounds(text,0,text.length(),bounds);
   left=-bounds.exactCenterX();baseline=-bounds.exactCenterY();
   half=bounds.width()*.5f+11;
  }
  c.save();c.translate(0,y);
  ink.setColor(0xca0b0916);
  c.drawRoundRect(-half,-13,half,13,13,13,ink);
  ink.setColor(colour);c.drawText(text,left,baseline,ink);
  if(crown){
   c.translate(0,-27);
   ink.setStrokeJoin(Paint.Join.ROUND);ink.setStyle(Paint.Style.STROKE);
   ink.setStrokeWidth(5);ink.setColor(0xa4100d18);c.drawPath(crest,ink);
   ink.setStrokeWidth(2.5f);ink.setColor(colour);c.drawPath(crest,ink);
   ink.setStyle(Paint.Style.FILL);
  }
  c.restore();
 }
 private int limit;
}
