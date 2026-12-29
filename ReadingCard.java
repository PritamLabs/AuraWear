package in.aurawear.lab;

/** The primary number always comes from a successful watch response. */
final class ReadingCard {
 static String[] present(int metric,String result,boolean ok,String saved,String stamp){
  if(!ok){
   String reason=result.equals("Not read")?"No current read":result;
   return new String[]{"—",reason+(saved==null?"":"\nPrevious record in History")};
  }
  String[] parts=Metric.display(metric,result);
  String date=parts[1].split("\n",2)[0];
  String desc="Watch record · "+date;
  if(metric==0){
   int active=result.indexOf("Active time ");
   if(active>=0)desc+="\n"+result.substring(active);
  }
  if(result.equals(saved))desc+="\nPhone saved "+stamp;
  if(metric==1||metric==2||metric==4)desc+="\nSample time unknown";
  return new String[]{parts[0],desc};
 }
}
