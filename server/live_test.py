import urllib.request,urllib.error,uuid,time,json,re,pathlib,sys
url,key=re.findall('"([^"]+)"',pathlib.Path('src/Endpoint.java').read_text())[:2]
ids=[str(uuid.uuid4()) for _ in range(3)]
mode=sys.argv[1]
room=''
def run(op,i,peer=None,delay=120000):
 obj=dict(op=op,invite=room,device=ids[i],nickname_in='Demo'+str(i),wake=int(time.time()*1000)+delay,peer=peer)
 req=urllib.request.Request(url,json.dumps(obj).encode(),{'Content-Type':'application/json','apikey':key})
 try:
  data=json.load(urllib.request.urlopen(req,timeout=25))
 except urllib.error.HTTPError as e:
  print('HTTP',e.code,e.read()[:140],flush=True);raise
 print(mode,op,i,'OK',flush=True)
 assert not any(k in str(data) for k in ids)
 return data
joined=[]
try:
 a=run(mode,0);room=a['room'];joined.append(0);assert len(room)==12
 b=run('join',1);joined.append(1);assert len(b['members'])==2
 if mode=='group':
  c=run('join',2);joined.append(2);assert len(c['members'])==3
 run('confirm',0)
 run('reschedule',1,delay=-330000)
 d=run('nudge',0,b['self'])
 y=run('sync',1);assert next(m for m in y['members'] if m['id']==b['self'])['helper']==a['self']
 run('confirm',1)
 z=run('sync',0);m=next(m for m in z['members'] if m['id']==b['self']);assert m['awake'] and m['helper'] is None
 print(mode,'verified',flush=True)
finally:
 for i in reversed(joined):
  try:run('leave',i)
  except Exception as ex:print(ex)
