import json,re,sys
R=json.load(open('hits2.json'))
rx=re.compile(sys.argv[1],re.I); lang=sys.argv[2]; w=int(sys.argv[3]) if len(sys.argv)>3 else 230
for r in R:
    if r['lang']!=lang or r['field'] in('prayer','scripture') or r['field'].startswith('editorialNote'): continue
    m=rx.search(r['text'])
    if m:
        d=r['days']; ds='all' if len(d)==9 else ','.join(map(str,d))
        s=max(0,m.start()-90)
        print(r['file'][:3],ds,'|',r['text'][s:s+w].replace('\n',' '))
