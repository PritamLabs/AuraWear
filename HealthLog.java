package in.aurawear.lab;

import android.content.*;
import android.database.Cursor;
import android.database.sqlite.*;
import android.os.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.Consumer;

final class HealthLog extends SQLiteOpenHelper {
 private static HealthLog db;
 static synchronized HealthLog get(Context context){
  if(db==null)db=new HealthLog(context.getApplicationContext());
  return db;
 }
 private HealthLog(Context app){super(app,"fitness.db",null,1);}
 public void onCreate(SQLiteDatabase db){
  db.execSQL("CREATE TABLE readings (id INTEGER PRIMARY KEY, watch TEXT NOT NULL, metric INTEGER NOT NULL, synced INTEGER NOT NULL, result TEXT NOT NULL)");
  db.execSQL("CREATE INDEX recent ON readings(watch, metric, id)");
  db.execSQL("CREATE INDEX timeline ON readings(watch, id)");
 }
 public void onUpgrade(SQLiteDatabase db,int from,int to){throw new IllegalStateException("Missing fitness migration");}
 private final ExecutorService io=Executors.newSingleThreadExecutor();
 private final Handler main=new Handler(Looper.getMainLooper());
 long revision;
 final Set<String> failed=new HashSet<>();
 void append(String watch,int metric,String result){
  long time=System.currentTimeMillis();
  io.execute(()->{
   boolean saved=false;
   try{
    try(Cursor prev=getReadableDatabase().rawQuery(LAST,new String[]{watch,""+metric})){
     if(prev.moveToFirst()&&result.equals(prev.getString(3))){
      main.post(()->{if(failed.remove(watch)&&WatchLink.screen!=null)WatchLink.screen.refreshHealth();});
      return;
     }
    }
    ContentValues row=new ContentValues();
    row.put("watch",watch);row.put("metric",metric);row.put("synced",time);row.put("result",result);
    saved=getWritableDatabase().insertOrThrow("readings",null,row)>0;
   }catch(RuntimeException e){/* Report storage failure without logging health data. */}
   final boolean success=saved;
   main.post(()->{
    if(!success)failed.add(watch);else failed.remove(watch);
    revision++;
    if(WatchLink.screen!=null)WatchLink.screen.refreshHealth();
   });
  });
 }
 static final int SIZE=12;
 static final class Entry {
  final long id,time; final int metric; final String result;
  Entry prior;
  Entry(Cursor c){id=c.getLong(0);metric=c.getInt(1);time=c.getLong(2);result=c.getString(3);}
  String stamp(){return new java.text.SimpleDateFormat("dd MMM yyyy · HH:mm:ss",Locale.getDefault()).format(new Date(time));}
 }
 static final class Page {
  final Entry[] latest=new Entry[Health.names.length];
  final ArrayList<Entry> rows=new ArrayList<>();
  boolean more;
 }
 static final String LAST="SELECT id,metric,synced,result FROM readings WHERE watch=? AND metric=? ORDER BY id DESC LIMIT 1";
 static final String LIST="SELECT id,metric,synced,result FROM readings WHERE watch=? AND id<? ORDER BY id DESC LIMIT 13";
 static final String FILTER="SELECT id,metric,synced,result FROM readings WHERE watch=? AND metric=? AND id<? ORDER BY id DESC LIMIT 13";
 static final String PRIOR="SELECT id,metric,synced,result FROM readings WHERE watch=? AND metric=? AND id<? ORDER BY id DESC LIMIT 1";
 void read(String watch,long before,int filter,boolean expanded,Consumer<Page> callback){
  io.execute(()->{
   Page page=new Page();
   try{
    SQLiteDatabase sql=getReadableDatabase();
    for(int k=0;k<Health.names.length;k++){
     try(Cursor c=sql.rawQuery("SELECT id,metric,synced,result FROM readings WHERE watch=? AND metric=? ORDER BY substr(result,1,10) DESC,id DESC LIMIT 1",new String[]{watch,""+k})){
      if(c.moveToFirst())page.latest[k]=new Entry(c);
     }
    }
    if(!expanded){main.post(()->callback.accept(page));return;}
    String[] args=filter<0?new String[]{watch,""+before}:new String[]{watch,""+filter,""+before};
    try(Cursor c=sql.rawQuery(filter<0?LIST:FILTER,args)){
     while(c.moveToNext()){
      if(page.rows.size()==SIZE){page.more=true;break;}
      Entry e=new Entry(c);
      try(Cursor previous=sql.rawQuery(PRIOR,new String[]{watch,""+e.metric,""+e.id})){
       if(previous.moveToFirst())e.prior=new Entry(previous);
      }
      page.rows.add(e);
     }
    }
   }catch(RuntimeException e){main.post(()->callback.accept(null));return;}
   main.post(()->callback.accept(page));
  });
 }

 void csv(String watch,ContentResolver resolver,android.net.Uri uri,Consumer<String> done){
  new Thread(()->{
   int rows=0;
   try(Cursor c=getReadableDatabase().rawQuery("SELECT synced,metric,result FROM readings WHERE watch=? ORDER BY id",new String[]{watch});
       java.io.BufferedWriter out=new java.io.BufferedWriter(new java.io.OutputStreamWriter(resolver.openOutputStream(uri,"wt"),java.nio.charset.StandardCharsets.UTF_8))){
    out.write(SnapshotCsv.HEADER);
    while(c.moveToNext()){
     String line=SnapshotCsv.line(c.getLong(0),c.getInt(1),c.getString(2));
     if(line!=null){out.write(line);rows++;}
    }
   }catch(Exception e){done.accept("Export incomplete. Discard the file and try again.");return;}
   done.accept(rows+" saved records exported");
  },"Aura-export").start();
 }
 static final String MONTH="SELECT metric,result FROM readings WHERE watch=? AND substr(result,1,10)>=? AND substr(result,1,10)<? ORDER BY id DESC";
 void month(String watch,java.time.YearMonth month,int goal,Consumer<FitnessMonth> ready){
  io.execute(()->{
   FitnessMonth data=new FitnessMonth(month,java.time.LocalDate.now(),goal);
   String[] args={watch,month.atDay(1).toString(),month.plusMonths(1).atDay(1).toString()};
   try(Cursor c=getReadableDatabase().rawQuery(MONTH,args)){
    while(c.moveToNext())data.accept(c.getInt(0),c.getString(1));
   }catch(RuntimeException e){main.post(()->ready.accept(null));return;}
   main.post(()->ready.accept(data));
  });
 }
 void trends(String watch,int metric,int period,Consumer<Trends> ready){
  io.execute(()->{
   Trends t=new Trends(metric,period,java.time.LocalDate.now());
   String sql="SELECT result FROM readings WHERE watch=? AND metric=? AND substr(result,1,10)>=? ORDER BY id DESC";
   try(Cursor c=getReadableDatabase().rawQuery(sql,new String[]{watch,""+metric,t.start(6).toString()})){
    while(c.moveToNext())t.add(c.getString(0));
    main.post(()->ready.accept(t));
   }catch(RuntimeException e){main.post(()->ready.accept(null));}
  });
 }
}
