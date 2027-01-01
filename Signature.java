package in.aurawear.lab;
import android.graphics.*;
import java.util.*;
import static java.lang.Math.*;

/** Procedural dials and timed, pre-cropped A9504 artwork. */
final class Signature {
 static final String[] names=MotionTheme.names((
 "Perihelion|Luna|Celeste|Equinox|Pulsar|Moonrise|Kashmir|Dawn|Glacier|Sundown|"+
 "Taffeta|Velvet|Satin|Chiffon|Iris|Jubilee|Pearl|Azalea|Lotus|Peony|"+
 "Tourbillon|Brass|Calibre|Escapement|Regent|Prism|Garnet|Fluorite|Sapphire|Quartz|"+
 "Nautilus|Triton|Lagoon|Coral|Marina|Zenith|Nova|Comet|Cosmos|Starfall|"+
 "Eclipse|Onyx|Mirage|Umbra|Duet|Tempo|Sonata|Rondo|Allegro|Nocturne|"+
 "Andromeda|Voyager|Apollo|Nebula|Kepler|Afterglow|Arctic|Fuji|Monsoon|Horizon|"+
 "Flux|Ribbon|Current|Spectra|Ripple|Bloom|Dahlia|Clover|Orchid|Lotus 8|"+
 "Reactor|Rotor|Circuit|Dynamo|Engine|Shard|Ruby|Crystal|Opal|Icefall|"+
 "Swell|Drift|Reef|Typhoon|Breakwater|Meteor|Warp|Aurora|Hyperspace|Stardust|"+
 "Halo|Umbra X|Vesper|Neon Sun|Binary|Equalizer|Echo|Signal|Frequency|Synth|Night Eyes|Ember Eyes|Fire Tide"
 ).split("\\|"));
 static final String[] hues={"violet lilac","gold amber","mint teal","blue cyan","rose pink","green lime","orange peach","indigo purple","red coral","ice sky"};
 static final int[] light={0xffd7b6ff,0xffffe4a2,0xff99ffdf,0xff8cefff,0xffffadd3,0xffdeff92,0xffffc38e,0xffb5bcff,0xffffac90,0xffc1efff};
 static final int[] dark={0xff7942e8,0xffc16a15,0xff07766f,0xff145edf,0xffc01a74,0xff38914a,0xffe04422,0xff4b31e0,0xffc31a37,0xff5971c3};
 static int hue(int id){if(id>=MotionTheme.FIRST)return MotionTheme.get(id).hue;if(id>=Ember.NIGHT)return id==Ember.NIGHT?9:6;return (id%5*3+id%50/5*7+id/50*3)%10;}
 final Paint p=new Paint(3);
 final DialMark brand=new DialMark();
 final Path path=new Path(),mask=new Path();
 final RectF box=new RectF();
 final int id,f,v,a,b;
 final KineticArt art;
 final DialLettering lettering;
 static final int[] LAYOUT={0,6,3,4,1,5,2,0,6,3,4,1,6,5,2,3,4,0,5,6,6,2,4,1,3,0,5,6,2,1,4,3,0,6,5,2,6,1,3,4,5,0,2,3,6,1,4,6,5,2};
 final Ember ember;
 final MotionFrames frames;
 final ClockLight clockLight=new ClockLight();
 boolean lighting=true;
 boolean horizontalOnly(){return frames!=null||eyes();}
 int layout(){return frames!=null?frames.theme.layout:id>=Ember.NIGHT?2:LAYOUT[id%50];}
 boolean eyes(){return id==Ember.NIGHT||id==Ember.BLAZE;}
 int period(){return ember!=null||frames!=null?A9504.Timing.FLOW.period*A9504.Timing.FLOW.count:6000;}
 int[] glyph(int digit,int w,int h){return lettering.glyphPixels(digit,w,h);}
 final Shader beam;
 final Typeface type;
 final String[] number=new String[60];
 static final String[] NUMBERS="12 1 2 3 4 5 6 7 8 9 10 11".split(" ");
 static final String[] roman={"XII","I","II","III","IV","V","VI","VII","VIII","IX","X","XI"};
 static final float TAU=(float)(2*PI);
 Signature(int index){
  id=index;f=id%50/5;v=id%5;a=light[hue(id)];b=dark[hue(id)];
  beam=new SweepGradient(0,0,new int[]{b,a,Color.WHITE,b,0xff281c40,b},null);
  type=Typeface.create(new String[]{"sans-serif-medium","sans-serif-condensed","serif","sans-serif-black","monospace"}[v],v==1||v==3?1:0);
  for(int i=0;i<60;i++)number[i]=(i<10?"0":"")+i;
  frames=id>=MotionTheme.FIRST?new MotionFrames(MotionTheme.get(id)):null;
  ember=frames==null&&id>=Ember.NIGHT?new Ember(id):null;
  art=frames==null?new KineticArt(this):null;lettering=new DialLettering(this);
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
  if(frames!=null){
   frames.draw(c,w,h,phase,layout());
   if(now!=null)overlay(c,w,h,layout(),WatchArt.breathing(frames.theme.ink,phase),false,now,format24);
   return;
  }
  c.save();c.translate(w*.5f,h*.5f);float k=min(w,h)/480f;c.scale(k,k);c.clipPath(mask);
  float t=phase*TAU;
  if(ember!=null)ember.draw(c,phase,art.offset);else art.draw(c,t);
  if(ember==null&&(f==0||f==7)){
   float kinematics=t+id*.347f+.16f*s(t);
   art.jewel(c,202*s(kinematics),-202*q(kinematics),4+v*.8f,art.glint);
  }
  if(now!=null&&id<50){
   pen(0x44040710,0);c.drawCircle(0,0,240,p);
   crown(c,now.get(11),now.get(12),now.get(13)+now.get(14)/1000f);
  }
  c.restore();
  if(now!=null&&id>=50)overlay(c,w,h,layout(),a,false,now,format24);
 }
 void overlay(Canvas c,int w,int h,int layout,int tone,boolean ticks,Calendar now,boolean format24){
  c.save();c.translate(w*.5f,h*.5f);float unit=min(w,h)/466f;c.scale(unit,unit);
  lettering.furniture(c,layout,tone,ticks);
  if(now!=null)lettering.clock(c,layout,tone,now,format24);
  c.restore();
 }
 // Shared artwork for the Watch preview and every encoded frame.
 void background(Canvas c,int w,int h,float phase,int layout,int ink,boolean ticks){
  background(c,w,h,phase,layout,ink,ticks,false);
 }
 void background(Canvas c,int w,int h,float phase,int layout,int ink,boolean ticks,boolean classic){
  if(frames!=null)frames.draw(c,w,h,phase,layout,ink);
  else{
   art.offset=layout==6?0:layout%2==0?93:-93;
   draw(c,w,h,phase,null,true);
  }
  if(id>=50){
   if(lighting)clockLight.glow(c,w,h,layout,ink,phase);
   if(ticks)overlay(c,w,h,layout,ink,true,null,true);
   return;
  }
  c.save();c.translate(w*.5f,h*.5f);float k=min(w,h)/480f;c.scale(k,k);
  c.clipPath(mask);
  pen(classic?0x44040710:0x50030710,0);c.drawCircle(0,0,240,p);
  crownScale(c,-1,classic);
  if(!classic){
   // Only time-independent details belong in these backgrounds.
   float t=phase*TAU;
   float drift=21*s(t);
   art.arc(c,194,drift-16,32,alpha(ink,184),3.1f);
   art.arc(c,194,drift+164,32,alpha(ink,184),3.1f);
   pen(0xc2080516,0);c.drawRoundRect(-87,-132,87,82,39,39,p);
   pen(alpha(ink,100),1.45f);c.drawRoundRect(-87,-132,87,82,39,39,p);
   pen(alpha(ink,112),1.6f);c.drawLine(-26,-24,26,-24,p);
  }
  c.restore();
  if(lighting&&!classic)clockLight.glow(c,w,h,layout,ink,phase);
 }
 private Bitmap[] gauges;
 void indicators(Canvas c,int w,int h,Calendar now,boolean format24){indicators(c,w,h,now,format24,Color.WHITE);}
 void indicators(Canvas c,int w,int h,Calendar now,boolean format24,int ink){
  if(gauges==null)gauges=new Bitmap[10];
  c.save();c.translate(w*.5f,h*.5f);float k=min(w,h)/466f;c.scale(k,k);
  int hr=now.get(Calendar.HOUR_OF_DAY),minute=now.get(Calendar.MINUTE);
  if(!format24)hr=1+(hr+11)%12;
  pen(Color.WHITE,0);
  for(int i=0;i<4;i++){
   int value=i<2?hr:minute,d=(i&1)==0?value/10:value%10;
   int x=Regulator.W[d],y=Regulator.H[d];
   if(gauges[d]==null){
    Bitmap mask=Bitmap.createBitmap(Regulator.pixels(d,x,y),x,y,Bitmap.Config.ARGB_8888);
    gauges[d]=mask.extractAlpha();mask.recycle();
   }
   pen(ink,0);
   c.drawBitmap(gauges[d],((i&1)==0?-40:40)-x*.5f,(i<2?-83:36)-y*.5f,p);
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
 void crownScale(Canvas c,float sec,boolean classic){
  int mode=(f+v)%5;
  c.save();
  for(int i=0;i<60;i++){
   boolean large=i%5==0;
   pen(large?(i%15==0?art.glint:a):0x94ffffff,large?4+v:1.6f);
   if(mode==1&&large){pen(a,0);c.drawCircle(0,-214,5,p);}
   else if(mode!=3||large)c.drawLine(0,-224,0,large?-203:-219,p);
   c.rotate(6);
  }
  c.restore();
  if(mode==0||mode==2)art.arc(c,193,-90,360,alpha(a,155),1.4f);
  if(!classic)return;
  if(sec>=0&&(f==4||f==9))art.arc(c,230,-90,6*sec,art.glint,4);
  for(int i=0;i<12;i++){
   float t=i*TAU/12,x=174*s(t),y=-174*q(t);
   if(mode==1&&i%3!=0||mode==4&&i%2!=0)continue;
   String str=mode==2?roman[i]:mode==3?number[i*5]:NUMBERS[i];
   pen(i%3==0?a:-1,0);p.setTypeface(lettering.dial);p.setTextSize(mode==2?20:mode==1?34:24);
   c.drawText(str,x,y+8,p);
  }
 }
 void crown(Canvas c,int hr,int min,float sec){
  int mode=(f+v)%5;
  crownScale(c,sec,true);
  for(int i=0;i<3;i++){
   c.save();c.rotate(i==0?hr*30+min*.5f+sec/120:i==1?min*6+sec*.1f:sec*6);
   float end=i==0?107+v*3:i==1?162+v:197,width=i==2?2.8f:i==0?10+mode*2:6+mode;
   pen(0xd3090716,width+5);c.drawLine(0,22,0,-end,p);
   int metal=WatchArt.mix(a,-1,i==0?.35f:.85f);
   pen(i==2?art.glint:metal,width);c.drawLine(0,22,0,-end,p);
   if(i<2&&mode>=2){pen(b,width*.42f);c.drawLine(0,-34,0,12-end,p);}
   if(i<2&&mode==1){pen(a,0);c.drawCircle(0,-end+16,12,p);pen(b,0);c.drawCircle(0,-end+16,6,p);}
   if(i<2&&mode==0){path.rewind();path.moveTo(-11,-end+17);path.lineTo(0,-end-10);path.lineTo(11,-end+17);path.close();pen(metal,0);c.drawPath(path,p);}
   if(i==2){pen(art.glint,0);c.drawCircle(0,31,6,p);}c.restore();
  }
  pen(a,0);c.drawCircle(0,0,12,p);pen(0xff141220,0);c.drawCircle(0,0,6,p);
 }
}
