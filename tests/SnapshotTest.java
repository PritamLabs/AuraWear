package in.aurawear.lab;
class SnapshotTest {
 public static void main(String[] args){
  String date="2026-12-29  •  ";
  assert SnapshotCsv.line(0,0,date+"55 steps\nCalories 3").equals("1970-01-01T00:00:00Z,2026-12-29,Activity,55,steps\r\n");
  assert SnapshotCsv.line(0,3,date+"8 h 10 min").contains(",490,min");
  assert SnapshotCsv.line(0,4,"No stored reading")==null;
  assert SnapshotCsv.line(0,1,"=formula")==null;
  assert SnapshotCsv.line(0,2,date+"99%").contains(",99,%");
  System.out.println("Exported activity, sleep, oxygen, invalid and missing rows passed");
 }
}
