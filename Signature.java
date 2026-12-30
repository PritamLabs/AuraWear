package in.aurawear.lab;
import android.graphics.*;
import java.util.*;
import static java.lang.Math.*;

/** A six-second seamless dial, in 480-unit local coordinates. */
final class Signature {
 static final String[] names=(
 "Perihelion|Luna|Celeste|Equinox|Pulsar|Moonrise|Kashmir|Dawn|Glacier|Sundown|"+
 "Taffeta|Velvet|Satin|Chiffon|Iris|Jubilee|Pearl|Azalea|Lotus|Peony|"+
 "Tourbillon|Brass|Calibre|Escapement|Regent|Prism|Garnet|Fluorite|Sapphire|Quartz|"+
 "Nautilus|Triton|Lagoon|Coral|Marina|Zenith|Nova|Comet|Cosmos|Starfall|"+
 "Eclipse|Onyx|Mirage|Umbra|Duet|Tempo|Sonata|Rondo|Allegro|Nocturne|"+
 "Andromeda|Voyager|Apollo|Nebula|Kepler|Afterglow|Arctic|Fuji|Monsoon|Horizon|"+
 "Flux|Ribbon|Current|Spectra|Ripple|Bloom|Dahlia|Clover|Orchid|Lotus 8|"+
 "Reactor|Rotor|Circuit|Dynamo|Engine|Shard|Ruby|Crystal|Opal|Icefall|"+
 "Swell|Drift|Reef|Typhoon|Breakwater|Meteor|Warp|Aurora|Hyperspace|Stardust|"+
 "Halo|Umbra X|Vesper|Neon Sun|Binary|Equalizer|Echo|Signal|Frequency|Synth"
 ).split("\\|");
 static final String[] hues={"violet lilac","gold amber","mint teal","blue cyan","rose pink","green lime","orange peach","indigo purple","red coral","ice sky"};
 static final int[] light={0xffd7b6ff,0xffffe4a2,0xff99ffdf,0xff8cefff,0xffffadd3,0xffdeff92,0xffffc38e,0xffb5bcff,0xffffac90,0xffc1efff};
 static final int[] dark={0xff7942e8,0xffc16a15,0xff07766f,0xff145edf,0xffc01a74,0xff38914a,0xffe04422,0xff4b31e0,0xffc31a37,0xff5971c3};
 static int hue(int id){return (id%5*3+id%50/5*7+id/50*3)%10;}
 final Paint p=new Paint(3);
 final Path path=new Path(),mask=new Path();
 final RectF box=new RectF();
 final int id,f,v,a,b;
 final Shader base,beam;
 final Typeface type;
 final String[] number=new String[60];
 static final String[] roman={"XII","I","II","III","IV","V","VI","VII","VIII","IX","X","XI"};
 static final float TAU=(float)(2*PI);
 Signature(int index){
  id=index;f=id%50/5;v=id%5;a=light[hue(id)];b=dark[hue(id)];
  base=new RadialGradient(-92,-182,385,new int[]{alpha(b,255),0xff161325,0xff05060c},new float[]{0,.52f,1},Shader.TileMode.CLAMP);
  beam=new SweepGradient(0,0,new int[]{b,a,Color.WHITE,b,0xff281c40,b},null);
  type=Typeface.create(new String[]{"sans-serif-medium","sans-serif-condensed","serif","sans-serif-black","monospace"}[v],v==1||v==3?1:0);
  for(int i=0;i<60;i++)number[i]=(i<10?"0":"")+i;
  mask.addCircle(0,0,239,Path.Direction.CW);
  p.setStrokeCap(Paint.Cap.ROUND);p.setTextAlign(Paint.Align.CENTER);
 }
 static int alpha(int col,int n){return (col&0xffffff)|(n<<24);}
 static float s(float t){return (float)sin(t);}
 static float q(float t){return (float)cos(t);}
 void pen(int color,float width){
  p.setShader(null);p.setColor(color);p.setStyle(width==0?Paint.Style.FILL:Paint.Style.STROKE);p.setStrokeWidth(width);
 }
 void text(Canvas c,String str,float x,float y,float size,int color){
  pen(color,0);p.setTextSize(size);p.setTypeface(type);c.drawText(str,x,y,p);
 }
 void draw(Canvas c,int w,int h,float phase,Calendar now,boolean format24){
  c.save();c.translate(w*.5f,h*.5f);float k=min(w,h)/480f;c.scale(k,k);c.clipPath(mask);
  float t=phase*TAU;
  pen(-1,0);p.setShader(base);c.drawCircle(0,0,240,p);
  c.save();if(id>=50&&f!=1&&f!=6)c.scale(-1,1);
  scene(c,t);
  c.restore();
  if(now!=null){
   pen(0x50040710,0);c.drawCircle(0,0,240,p);
   float sec=now.get(13)+now.get(14)/1000f;
   int min=now.get(12),hr=now.get(11);
   if(id<50)crown(c,hr,min,sec,now.get(5));
   else digital(c,format24?hr:(hr+11)%12+1,min,sec,now.get(5));
  }
  c.restore();
 }
 void scene(Canvas c,float t){
  float u=t*(v%2==0?1:-1);
  switch(f){
   case 0:
    c.rotate(-35+v*17+10*s(t));
    for(int i=0;i<6+v;i++){
     float r=108+i*17, y=r*(.28f+.09f*v);
     pen(alpha(a,100),1.6f);c.drawOval(-r,-y,r,y,p);
     float ang=u*(i%3+1)+i*2.41f,x=r*q(ang),z=y*s(ang);
     pen(alpha(b,120),0);c.drawCircle(x,z,13,p);pen(a,0);c.drawCircle(x,z,4+i%4,p);
     c.rotate(v*2+4);
    }break;
   case 1:
    float sunX=(v-2)*48,sunY=-110+26*s(u);
    for(int i=5;i>=0;i--){pen(i==0?a:alpha(a,18),0);c.drawCircle(sunX,sunY,42+10*i,p);}
    for(int l=0;l<6;l++){
     path.reset();path.moveTo(-250,250);
     for(int i=-250;i<=250;i+=5){
      float y=-72+l*48+(27+v*5)*s(i*.016f+u+2*l)+16*q(i*.035f-u+l)+6*s(i*.12f+l);
      path.lineTo(i,y);
     }
     path.lineTo(250,250);path.close();pen(Color.rgb(12,9,26),0);c.drawPath(path,p);
     pen(alpha(b,194-36*l),0);c.drawPath(path,p);pen(alpha(a,110-15*l),1.5f);c.drawPath(path,p);
    }break;
   case 2:
    c.rotate(v*26-46);
    for(int i=-14;i<=14;i++){
     path.reset();path.moveTo(-265,6*i+86*s(u+i*.14f));
     path.cubicTo(-62,300*q(u+i*.06f),30,-290*s(u+i*.1f+v),260,10*i+55*q(u));
     pen(alpha(i%4==0?a:b,175),i%5==0?4:2);c.drawPath(path,p);
    }break;
   case 3:
    c.rotate(u*180/TAU);
    int n=6+2*v;
    for(int i=0;i<n;i++){
     path.reset();path.moveTo(0,0);float x=60+25*q(2*u),r=170+40*s(2*u);
     path.cubicTo(-x,-96,-x,-r,0,-r);path.cubicTo(x,-r,x,-96,0,0);
     pen(alpha(b,75),0);c.drawPath(path,p);pen(alpha(a,148),2);c.drawPath(path,p);
     c.rotate(360f/n);
    }break;
   case 4:
    for(int i=0;i<3+v;i++){
     float j=TAU*i/(3+v);c.save();c.translate(150*q(j),150*s(j));c.rotate((i%2==0?1:-1)*u*360/TAU);
     pen(alpha(b,210),15);c.drawCircle(0,0,65,p);pen(a,2);c.drawCircle(0,0,53,p);
     for(int m=0;m<20;m++){pen(m%5==0?a:b,8);c.drawLine(0,-68,0,-79,p);if(m%4==0)c.drawLine(0,-8,0,-53,p);c.rotate(18);}
     pen(a,0);c.drawCircle(0,0,8,p);c.restore();
    }break;
   case 5:
    c.rotate(u*360/TAU);
    for(int i=0;i<12+4*v;i++){
     float z=116+55*q(u+i*TAU/4);path.reset();path.moveTo(0,-z);path.lineTo(30,-222);path.lineTo(-48,-172);path.close();
     pen(-1,0);p.setShader(beam);c.drawPath(path,p);pen(alpha(a,130),2);c.drawPath(path,p);c.rotate(360f/(12+4*v));
    }break;
   case 6:
    for(int i=0;i<18;i++){
     path.reset();for(int x=-260;x<=260;x+=10){
      float y=-65+15*i+36*s(u+.013f*x+i*.15f)+22*q(2*u-.022f*x+v)+13*s(x*.04f+u);
      if(x==-260)path.moveTo(x,y);else path.lineTo(x,y);
     }
     pen(alpha(i%3==0?a:b,200),i%3==0?2:6);c.drawPath(path,p);
    }break;
   case 7:
    for(int i=0;i<94;i++){
     float j=i*2.39996f+u*(v+1),z=(i*.618034f+t/TAU)%1,r=30+z*z*220;
     pen(i%4==0?a:b,1+z*3);float end=r+z*z*(12+9*v);
     c.drawLine(r*q(j),r*s(j),end*q(j+.05f),end*s(j+.05f),p);
    }break;
   case 8:
    for(int i=0;i<2+v;i++){
     float j=u+TAU*i/(2+v);c.save();c.translate(76*q(j),76*s(j));c.rotate(i*40+u*360/TAU);
     for(int z=4;z>=0;z--){pen(alpha(a,z==0?255:24),3+7*z);if(z==0)p.setShader(beam);c.drawCircle(0,0,116,p);}c.restore();
    }break;
   default:
    for(int i=0;i<90;i++){
     float len=40+32*s(i*TAU*(v+2)/90+u)+14*q(i*TAU/15-u*2);
     pen(i%3==0?a:b,6);c.drawLine(0,-194,0,-184-len*.2f+len,p);c.rotate(4);
    }
  }
 }
 void crown(Canvas c,int hr,int min,float sec,int day){
  for(int i=0;i<60;i++){
   pen(i%5==0?a:0x9affffff,i%5==0?4+v:2);
   c.drawLine(0,-224,0,i%5==0?-205:-219,p);c.rotate(6);
  }
  pen(0x76070911,0);c.drawCircle(0,0,156,p);
  for(int i=0;i<12;i++){
   float t=i*TAU/12;
   if(v==2||i%3==0||v==1)text(c,v==2?roman[i]:v==1?number[i*5]:Integer.toString(i==0?12:i),174*s(t),10-174*q(t),v==2?21:28,-1);
  }
  // A small coronet on the dial.
  pen(a,4);path.reset();path.moveTo(-21,-113);path.lineTo(-16,-95);path.lineTo(16,-95);path.lineTo(21,-113);path.lineTo(10,-104);path.lineTo(0,-120);path.lineTo(-10,-104);path.close();c.drawPath(path,p);
  text(c,"A U R A",0,-65,16,a);text(c,number[day],0,100,26,-1);
  for(int i=0;i<3;i++){
   c.save();c.rotate(i==0?hr*30+min*.5f:i==1?min*6+sec*.1f:sec*6);
   float end=i==0?111:i==1?165:194,width=i==2?3:i==0?12+v*2:7+v;
   pen(0xc0090716,width+4);c.drawLine(0,22,0,-end,p);
   pen(i==2?a:-1,width);c.drawLine(0,22,0,-end,p);
   if(i<2&&v>=2){pen(b,width*.42f);c.drawLine(0,-34,0,12-end,p);}
   if(i==2){pen(a,0);c.drawCircle(0,31,7,p);}c.restore();
  }
  pen(a,0);c.drawCircle(0,0,12,p);pen(0xff141220,0);c.drawCircle(0,0,6,p);
 }
 void digital(Canvas c,int hour,int minute,float sec,int day){
  pen(alpha(b,180),5);c.drawCircle(0,0,219,p);
  pen(a,5);box.set(-219,-219,219,219);c.drawArc(box,-90,sec*6,false,p);
  pen(0x98060610,0);
  if(v==1||v==3){
   c.drawRoundRect(-102,-165,102,165,65,65,p);
   text(c,number[hour],0,-12,135,-1);text(c,number[minute],0,104,135,a);
   text(c,"A U R A",0,-123,17,a);text(c,"DAY "+number[day],0,140,17,-1);
  }else{
   c.drawRoundRect(-186,-89,186,89,55,55,p);
   text(c,"A U R A",0,-54,17,a);
   text(c,number[hour],-73,31,98,-1);text(c,number[minute],73,31,98,a);
   pen(-1,0);c.drawCircle(0,-14,5,p);c.drawCircle(0,14,5,p);
   text(c,"DAY "+number[day]+"    /    "+number[(int)sec]+" SEC",0,68,18,-1);
  }
 }
}
