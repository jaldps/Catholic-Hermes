import json,re,sys
P=json.load(open('paras.json'))
pat=re.compile(r'\b(jam[áa]s|nunca (se ha|ha |jam|fall|ning|defraud|dej|rech|neg)|no ha habido|nadie (ha|que|jam)|ninguno de (los|cuantos)|never (was|has|fail|yet|been)|n[ãa]o h[áa] (quem|ningu|um)|infal[ií]vel|ciertamente (obt|alcan|ser)|sin (duda|falta) alguna|aseguro|asseguro|te prometo|prometo (a|que|al)|I promise|lo que (pidas|pid[áa]is|pides|ped[ií]s)|todo (lo )?que (pidas|pid[áa]is|pides)|concederé|whatever you ask|todo lo que (pidas|pidáis|pides)|milagros[oa]s?|miracul\w+|milagr\w+|milagre\w*|poder\w* (extraordinari|sobrenatural)|casos? (desesperad|imposible)|imposibles?|impossible|desesperad\w+|hopeless|\bsalud\b|health\b|sa[úu]de\b|aprobad[oa]|imprimatur|nihil obstat|con licencia|con aprobaci|indulgenc|dias de|días de|\d+ d[ií]as|\d+ a[ñn]os de|a[ñn]os de indul|50 años|trescientos|cien d[ií]as|apariciones? (de|a)|se apareci|apareci[óo]|revel[óo]|reveló|dijo a|dice (jesús|el señor|la virgen|nuestro señor)|prometi[óo]|prometió|promete|aseguró|asegur[óo])\b',re.I)
ids=set(sys.argv[2].split(',')) if len(sys.argv)>2 else None
lang=sys.argv[1]
for x in P:
    if x['lang']!=lang or x['field'] in('editorialNote','meditation','index.promises','index.miraculousHistory'):continue
    if ids and x['id'] not in ids: continue
    m=pat.search(x['p'])
    if m:
        p=x['p'];i=m.start();s=max(0,i-100)
        d=sorted(set(x['days']));ds=f"{d[0]}-{d[-1]}({len(d)})" if len(d)>2 else ','.join(map(str,d))
        print(f"{x['id']}|{ds}|{x['field'][:4]}|{m.group(0)}| ..{p[s:i+170]}..".replace('\n',' '))
