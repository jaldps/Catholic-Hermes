import json,re,sys
B='../../r2/app/src/main/assets/novenas/'
f=sys.argv[1]; day=int(sys.argv[2]); rx=re.compile(sys.argv[3],re.I); langs=sys.argv[4].split(',') if len(sys.argv)>4 else ['es']
d=json.load(open(B+f+'.json'))
for x in d['days']:
    if x['dayNumber']!=day: continue
    for fld in ('meditation','intentionGuidance','editorialNote','editorialNoteBeforePrayer','scripture'):
        v=x.get(fld)
        if isinstance(v,dict):
            for l in langs:
                for p in re.split(r'\n\s*\n',v.get(l,'') or ''):
                    if rx.search(p): print(f,day,l,fld[:6],'|',p.strip().replace('\n',' '))
