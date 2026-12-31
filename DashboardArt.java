package in.aurawear.lab;
import android.graphics.*;
import android.graphics.drawable.Drawable;

/** A static, size-aware horizon. The lines are decorative, never a health chart. */
final class DashboardArt extends Drawable {
 final Paint p=new Paint(Paint.ANTI_ALIAS_FLAG);
 final Path rim=new Path(),wave=new Path();
 final int kind,tone;
 final float density;
 Shader sky,edge;
 DashboardArt(int kind,int tone,float density){this.kind=kind;this.tone=tone;this.density=density;}
 int tint(int a){return tone&0xffffff|a<<24;}
 protected void onBoundsChange(Rect bounds){
  float w=bounds.width(),h=bounds.height();
  if(w<1||h<1)return;
  float r=Math.min(Math.min(w,h)/3,(kind==-1?32:26)*density);
  rim.reset();rim.addRoundRect(new RectF(1,1,w-1,h-1),r,r,Path.Direction.CW);
  sky=new LinearGradient(0,0,0,h,kind==-1?new int[]{0xff352256,0xff201834,0xff130f20}:new int[]{0xff1b1626,0xff110e1a,0xff130e1e},null,Shader.TileMode.CLAMP);
  edge=new RadialGradient(w*.5f,kind==-1?-h*.26f:h*1.29f,kind==-1?w*.89f:h*.8f,new int[]{tint(210),tint(62),tint(10),tint(0)},new float[]{0,.43f,.7f,1},Shader.TileMode.CLAMP);
  wave.reset();wave.moveTo(-w*.07f,h*.45f);wave.cubicTo(w*.44f,h*.18f,w*.57f,h*1.06f,w*1.1f,h*.7f);
 }
 public void draw(Canvas c){
  if(sky==null)return;
  float w=getBounds().width(),h=getBounds().height();
  c.save();c.translate(getBounds().left,getBounds().top);
  p.setStyle(Paint.Style.FILL);p.setColor(Color.WHITE);p.setShader(sky);c.drawPath(rim,p);
  p.setShader(edge);c.drawPath(rim,p);p.setShader(null);
  c.save();c.clipPath(rim);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(density*.78f);
  if(kind==-1){
   for(int i=0;i<6;i++){
    p.setColor(tint(42-i*6));float radius=w*(.64f+.035f*i);
    c.drawCircle(.86f*w,h*1.04f,radius,p);
   }
  }else if(kind==0||kind==6||kind==5){
   for(int i=0;i<4;i++){p.setColor(tint(75-i*15));c.drawPath(wave,p);c.translate(0,h*.05f);}
  }else if(kind==4){
   c.translate(w*.5f,h*.94f);
   for(int i=0;i<5;i++){c.save();c.rotate((i-2)*29);p.setColor(tint(44));c.drawOval(-w*.115f,-h*.50f,w*.115f,0,p);c.restore();}
  }else if(kind==3){
   for(int i=0;i<6;i++){p.setColor(tint(55-i*8));c.drawArc(.34f*w,.45f*h,.84f*w,.93f*h,80,179,false,p);c.translate(-w*.05f,0);}
  }else{
   for(int i=0;i<4;i++){p.setColor(tint(56-i*12));c.drawCircle(w*.50f,h*.65f,(.26f+i*.075f)*Math.min(w,h),p);}
  }
  c.restore();p.setStrokeWidth(density);p.setColor(kind==-1?0x64dabcff:0x32d2baff);c.drawPath(rim,p);c.restore();
 }
 public void setAlpha(int alpha){}
 public void setColorFilter(ColorFilter filter){}
 public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
