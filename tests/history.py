"""Run the app's schema and actual lookup SQL against a reopened SQLite file."""
import re,sqlite3,tempfile,pathlib
src=(pathlib.Path(__file__).resolve().parents[1]/'HealthLog.java').read_text()
last,timeline=[re.search(k+'="([^"]+)"',src)[1] for k in ('LAST','LIST')]
with tempfile.TemporaryDirectory() as tmp:
 name=tmp+'/fitness.db'
 db=sqlite3.connect(name)
 for ddl in re.findall(r'execSQL\("([^"]+)"',src):db.execute(ddl)
 for watch in ('A','B'):
  for i in range(73):
   db.execute('insert into readings(watch,metric,synced,result) values(?,?,?,?)',(watch,i%5,10000-i,watch+' repeated'))
 db.commit()
 db.close()
 db=sqlite3.connect(name)
 for watch,top in [('A',73),('B',146)]:
  for metric in range(5):
   row=db.execute(last,(watch,str(metric))).fetchone()
   assert row[0]==top-((72-metric)%5) and row[3]==watch+' repeated'
  before=2**63-1
  ids=[]
  while True:
   rows=db.execute(timeline,(watch,str(before))).fetchall()
   ids.extend(r[0] for r in rows[:12])
   if len(rows)<=12:break
   before=rows[11][0]
  assert ids==list(range(top,top-73,-1))
 assert not db.execute(timeline,('C','9999')).fetchall()
 prior,filtered=[re.search(k+'="([^"]+)"',src)[1] for k in ('PRIOR','FILTER')]
 for metric in range(5):
  rows=db.execute(filtered,('B',metric,999)).fetchall()
  assert len(rows)==13
  for row in rows:
   older=db.execute(prior,('B',metric,row[0])).fetchone()
   assert older[0]==row[0]-5 and older[1]==metric and older[3]=='B repeated'
  assert db.execute(prior,('B',metric,74+metric)).fetchone() is None
  assert db.execute(filtered,('B',metric,rows[11][0])).fetchone()==rows[12]
 assert db.execute('pragma integrity_check').fetchone()==('ok',)
 db.close()
 print('146 saved rows, reopen, repeated values, watch isolation, newest per metric and pagination passed')

month=re.search(r'MONTH="([^"]+)"',src)[1]
with sqlite3.connect(':memory:') as db:
 for ddl in re.findall(r'execSQL\("([^"]+)"',src):db.execute(ddl)
 for watch,date in [('A','2024-02-01'),('B','2024-02-10'),('A','2024-02-29'),('A','2024-03-01')]:
  db.execute('insert into readings(watch,metric,synced,result) values(?,0,0,?)',(watch,date))
 assert db.execute(month,('A','2024-02-01','2024-03-01')).fetchall()==[(0,'2024-02-29'),(0,'2024-02-01')]
 print('Calendar query bounds and watch isolation passed')
