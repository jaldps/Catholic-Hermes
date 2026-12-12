import json,re,sys
B='../../r2/app/src/main/assets/novenas/'
rx=re.compile(sys.argv[2],re.I); lang=sys.argv[3] if len(sys.argv)>3 else 'es'
for n in sys.argv[1].split(','):
    d=json.load(open(B+n+'.json')); seen=set()
    for x in d['days']:
        for fld in ('meditation','intentionGuidance','editorialNote','editorialNoteBeforePrayer'):
            v=x.get(fld)
            if isinstance(v,dict):
                for p in re.split(r'\n\s*\n',v.get(lang,'') or ''):
                    m=rx.search(p)
                    if m and (fld,p) not in seen:
                        seen.add((fld,p)); s=max(0,m.start()-100); print(n,x['dayNumber'],fld[:4],'|',p[s:s+300].replace('\n',' '))
