import json,glob,re,unicodedata,sys,math
A='app/src/main/assets/'
V={'bundled-es','bundled-en','bundled-pt','en.drbcr'}
cache={}
def chap(ed,b,c):
    if ed.startswith('bundled'):
        l=ed[-2:]; 
        if l not in cache: cache[l]=json.load(open(A+f'bible/bible_{l}.json'))
        v=cache[l].get(b,{}).get(str(c)); return {i+1:t for i,t in enumerate(v or [])}
    k=(ed,b)
    if k not in cache:
        f=glob.glob(A+f'bibles/{ed}/*-{b}.json'); cache[k]=json.load(open(f[0])) if f else {'chapters':[]}
    for ch in cache[k]['chapters']:
        if ch['chapter']==c: return {v['verse']:v['text'] for v in ch['verses']}
    return {}
def ps(c): return c if c<=8 or c>=148 else 9 if c<=10 else c-1
def parse(r):
    m=re.match(r'(\w+) (\d+)(?::(\d+)(?:-(\d+))?)?$',r); b,c,a,z=m.groups(); return b,int(c),int(a) if a else None,int(z or a) if a else None
def norm(t): return set(w[:5] for w in re.findall(r'[a-z]{4,}',unicodedata.normalize('NFD',t.lower()).encode('ascii','ignore').decode()))
def sim(a,b):
    a,b=norm(a),norm(b); return len(a&b)/math.sqrt(max(1,len(a)*len(b)))
def res(ed,p):
    e=p.get('editions',{}); r=e.get(ed) or (ed in V and e.get('vulgate')) or p['ref']
    b,c,a,z=parse(r)
    if b=='psa' and ed in V: c=ps(c)
    if b=='joh' and c==6 and ed in('bundled-en','bundled-pt','en.drbcr') and a:
        a=a+1 if a>=52 else a; z=z+1 if z>=51 else z
    v=chap(ed,b,c); a=a or 1; z=z or max(v or [0])
    return b,c,a,z,v
if __name__=='__main__':
    T=json.load(open(A+'bible/topics.json'))['topics']
    for t in T:
        for p in t['passages']:
            for ed in ['bundled-es','bundled-en','bundled-pt','es.eldpdd','es.lbl','es.lsb','en.drbcr','en.ccb','pt.bs','la.nvbse']:
                *_,a,z,v=res(ed,p)
                miss=[n for n in range(a,z+1) if n not in v]
                if miss or not v: print('MISSING',t['id'],p,ed,miss)
            for x,y in [('bundled-es','es.eldpdd'),('es.lsb','es.eldpdd'),('es.lbl','es.eldpdd'),('bundled-en','en.ccb'),('en.drbcr','bundled-en'),('bundled-pt','pt.bs')]:
                _,_,a,z,v=res(x,p); _,_,a2,z2,w=res(y,p)
                for n,m,k in((a,a2,'first'),(z,z2,'last')):
                    if n in v and m in w:
                        s={q:sim(v[n],w[q]) for q in w}; best=max(s,key=s.get)
                        if best!=m and s[best]>s[m]+.12: print('SHIFT',t['id'],p['ref'],p.get('editions',''),x,n,'~',y,best,'not',m,'|',v[n][:60],'|',w[m][:60])
