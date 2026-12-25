import csv,re,json,sys,unicodedata,collections,difflib,os
os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)),'../../..')); sys.path.insert(0,os.path.dirname(os.path.abspath(__file__)))
from chk import chap,V,ps
OS={'Gen':'gen','Exod':'exo','Lev':'lev','Num':'num','Deut':'deu','Josh':'jos','Judg':'jud','Ruth':'rut','1Sam':'1sa','2Sam':'2sa','1Kgs':'1ki','2Kgs':'2ki','1Chr':'1ch','2Chr':'2ch','Ezra':'ezr','Neh':'neh','Esth':'est','Job':'job','Ps':'psa','Prov':'pro','Eccl':'ecc','Song':'sng','Isa':'isa','Jer':'jer','Lam':'lam','Ezek':'eze','Dan':'dan','Hos':'hos','Joel':'joe','Amos':'amo','Obad':'oba','Jonah':'jon','Mic':'mic','Nah':'nah','Hab':'hab','Zeph':'zep','Hag':'hag','Zech':'zec','Mal':'mal','Matt':'mat','Mark':'mar','Luke':'luk','John':'joh','Acts':'act','Rom':'rom','1Cor':'1co','2Cor':'2co','Gal':'gal','Eph':'eph','Phil':'phi','Col':'col','1Thess':'1th','2Thess':'2th','1Tim':'1ti','2Tim':'2ti','Titus':'tit','Phlm':'phm','Heb':'heb','Jas':'jam','1Pet':'1pe','2Pet':'2pe','1John':'1jo','2John':'2jo','3John':'3jo','Jude':'jde','Rev':'rev'}
if __name__=='__main__':
    b=json.load(open('app/src/main/assets/bible/bible_es.json')); print(list(b)); print([k for k,v in OS.items() if v not in b])
    for ed in ('bundled-es','es.eldpdd','es.lsb','es.lbl','bundled-pt','pt.bs','bundled-en','en.ccb'):
        print(ed); 
        for r in (('jos',15,34),('jos',19,15),('mat',2,1),('luk',7,11),('act',16,12),('psa',137,1),('2ki',19,12)):
            c=ps(r[1]) if r[0]=='psa' and ed in V else r[1]
            print('  ',r,(chap(ed,r[0],c) or {}).get(r[2],'')[:170])
