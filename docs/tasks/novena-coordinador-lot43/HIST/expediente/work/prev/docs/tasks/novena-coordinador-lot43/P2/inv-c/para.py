import json,re,collections
T=json.load(open('texts.json'))
# paragraph-level, keyed by (id,lang,field,para)-> days
P=collections.OrderedDict()
for x in T:
    for p in re.split(r'\n\s*\n|\n',x['text']):
        p=p.strip()
        if len(p)<25: continue
        k=(x['id'],x['lang'],x['field'],p)
        P.setdefault(k,[]).append(x['dia'])
print(len(P))
by=collections.Counter(k[0] for k in P)
print(sorted(by.items(),key=lambda a:-a[1])[:12])
json.dump([dict(id=k[0],lang=k[1],field=k[2],p=k[3],days=v) for k,v in P.items()],open('paras.json','w'),ensure_ascii=False)
