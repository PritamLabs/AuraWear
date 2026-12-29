package in.aurawear.lab;

/** A failed refresh keeps the previous number with an explicit source and watch date. */
final class ReadingCard {
 static String[] present(int metric,String result,boolean ok,String saved,String stamp){
  boolean older=ok&&saved!=null&&result.length()>=10&&saved.length()>=10&&result.substring(0,10).compareTo(saved.substring(0,10))<0;
  boolean fallback=!ok||older;
  String record=fallback?saved:result;
  String reason=older?"Watch returned an older day":result.equals("Not read")?"":result;
  if(record==null||Changes.value(metric,record)==null)return new String[]{"—",reason.isEmpty()?"No saved reading":reason};
  String[] parts=Metric.display(metric,record);
  String desc=(fallback?(stamp==null?"Last received":"Last saved"):"Watch record")+" · "+record.substring(0,10);
  if(metric==0){
   int active=record.indexOf("Active time ");
   if(active>=0)desc+="\n"+record.substring(active);
  }
  if(stamp!=null&&record.equals(saved))desc+="\nPhone saved "+stamp;
  if(fallback&&!reason.isEmpty())desc+="\n"+reason;
  else if(metric==1||metric==2||metric==4)desc+="\nSample time unknown";
  return new String[]{parts[0],desc};
 }
}
