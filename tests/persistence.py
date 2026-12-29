from pathlib import Path
from tempfile import TemporaryDirectory
from subprocess import run
root=Path(__file__).resolve().parent.parent
with TemporaryDirectory() as tmp:
 d=Path(tmp)
 (d/'Context.java').write_text('''package android.content;
 public class Context {public static final int MODE_PRIVATE=0; static SharedPreferences prefs=new SharedPreferences();
 public SharedPreferences getSharedPreferences(String name,int mode){return prefs;}}''')
 (d/'SharedPreferences.java').write_text('''package android.content;
 import java.util.*;
 public class SharedPreferences {
 String last; Map<String,Set<String>> data=new HashMap<>();
 public String getString(String k,String v){return last==null?v:last;}
 public Set<String> getStringSet(String k,Set<String> v){return data.getOrDefault(k,v);}
 public Editor edit(){return new Editor();}
 public class Editor {
 public Editor remove(String k){data.remove(k);return this;}
 public Editor putStringSet(String k,Set<String> v){data.put(k,v);return this;}
 public Editor putString(String k,String v){last=v;return this;}
 public void apply(){}
 }}''')
 (d/'Persistence.java').write_text('''package in.aurawear.lab;
 import android.content.*;
 class Persistence {
 static void check(boolean ok){if(!ok)throw new AssertionError();}
 public static void main(String[] args){
 AlertQueue a=new AlertQueue();Context c=new Context();
 AlertStore s=new AlertStore(c,"aa:01");s.load(a);check(!a.all);
 a.picks[2]=true;a.all=true;a.offer("new.app",5000);a.mark("other",1);s.save(a);
 new AlertStore(c,"bb:02").load(a);check(!a.all&&!a.picks[2]&&a.pending.isEmpty()&&a.sent.isEmpty());
 AlertQueue b=new AlertQueue();new AlertStore(new Context(),"AA:01").load(b);check(b.all&&b.picks[2]);
 b.all=false;s.save(b);new AlertStore(c,null).load(a);check(!a.all&&a.picks[2]);
 a.picks[2]=false;s.save(a);s.load(b);check(!b.all&&!b.picks[2]);
 System.out.println("Per-watch restore, disconnect, isolation, offline display and opt-out passed");
 }}''')
 run(['java','-m','jdk.compiler/com.sun.tools.javac.Main','-d',tmp,*map(str,d.glob('*.java')),*[str(root/f) for f in ['AlertStore.java','AlertQueue.java','Alerts.java']]],check=True)
 run(['java','-cp',tmp,'in.aurawear.lab.Persistence'],check=True)
