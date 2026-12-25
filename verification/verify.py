"""Run from project root with paths to the Arabic Bukhari JSON files described in sources.md."""
import sys,json,unicodedata,re
from pathlib import Path
def norm(s):
 return re.sub(r'[^ء-ي]','',unicodedata.normalize('NFD',s)).replace('ـ','').replace('ى','ي')
one,two=[json.load(open(p))['hadiths'] for p in sys.argv[1:3]]
by={str(a['hadithnumber']):norm(a['text']) for a in one}
others='|'.join(norm(a['arabic']) for a in two)
q={(s,int(a)):t for s,a,t in [l.split('|',2) for l in Path('assets/quran.txt').read_text().splitlines() if l and l[0].isdigit()]}
seen=set();checked=0
for l in Path('assets/daily.tsv').read_text().splitlines():
 k,n,a,t=l.split('\t')
 if k in ('H','A'):
  assert norm(t) in by[n] and norm(t) in others,n
  checked+=1
 if k=='Q':
  bounds=a.split('-');t=' '.join(q[n,i] for i in range(int(bounds[0]),int(bounds[-1])+1))
 assert norm(t) and norm(t) not in seen
 seen.add(norm(t))
assert checked==105 and len(seen)==1000
print('1000 distinct messages, 105 Bukhari text matches')
