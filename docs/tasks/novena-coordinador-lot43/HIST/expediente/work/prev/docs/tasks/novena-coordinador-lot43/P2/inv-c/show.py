import json,sys,re
cats=sys.argv[1].split(',');lang=sys.argv[2]
SKIPM=set()
C=json.load(open('cand.json'))
for o in C:
    if o['cat'] in cats and o['lang']==lang and o['field']!='editorialNote' and not (o['field']=='meditation' and o['id'] in SKIPM):
        p=o['p'];i=p.lower().find(o['hit'].lower());s=max(0,i-110);e=i+len(o['hit'])+110
        d=o['days'];ds=f"{d[0]}-{d[-1]}({len(d)})" if len(d)>2 else ','.join(map(str,d))
        print(f"{o['id']}|{ds}|{o['field'][:4]}|{o['cat'][:4]}|{o['hit']}| ..{p[s:e]}..".replace('\n',' '))
