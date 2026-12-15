import json, re, os, sys, zipfile, shutil, glob, hjson
SRC='/home/claude/apks/unciv.apk'
RULESETS=['Civ V - Vanilla','Civ V - Gods & Kings']
def rd(rs,f): return zipfile.ZipFile(SRC).read(f'assets/jsons/{rs}/{f}').decode('utf-8')
def render(objs):
    out=[]
    for o in objs:
        s=json.dumps(o,indent='\t',ensure_ascii=False)
        out.append('\n'.join('\t'+l for l in s.split('\n')))
    return ',\n'.join(out)+','

TAV='Only available <in cities with a [Tavern]>'
HALL='Only available <in cities with a [Hall of Heroes]>'
AURA='[+15]% Strength bonus for [Military] units within [2] tiles'
def U(name,t,mov,st,cost,tech,ups=None,rs=None,uq=None,pro=None,civ=None):
    d={'name':name,'unitType':t,'movement':mov,'strength':st}
    if rs: d['rangedStrength']=rs
    d['cost']=cost
    if tech: d['requiredTech']=tech
    if ups: d['upgradesTo']=ups
    if uq: d['uniques']=uq
    if pro: d['promotions']=pro
    if civ: d['civilopediaText']=[{'text':civ}]
    return d
units=[
 U('Street Urchin','Scout',3,3,15,None,'Squire',uq=['Unbuildable','Never appears as a Barbarian unit'],pro=['Ignore terrain cost'],civ='An orphan with nothing but quick feet and a sharp eye. Every legend starts somewhere.'),
 U('Squire','Sword',2,9,60,'Bronze Working','Hero Knight',uq=[TAV],civ='A hungry young fighter taken in at the tavern, learning the sword.'),
 U('Hero Knight','Sword',2,20,130,'Chivalry','Royal Champion',uq=[HALL,'Heals [15] damage if it kills a unit']),
 U('Royal Champion','Sword',3,32,220,'Steel',uq=[HALL,AURA]),
 U('Wandering Archer','Archery',2,4,50,'Archery','Hero Ranger',rs=7,uq=[TAV]),
 U('Hero Ranger','Archery',2,12,150,'Machinery',rs=22,uq=[HALL]),
 U('Horse Raider','Mounted',4,8,60,'Horseback Riding','Heroic Cavalier',uq=['Can move after attacking','No defensive terrain bonus',TAV]),
 U('Heroic Cavalier','Mounted',4,26,190,'Chivalry',uq=['Can move after attacking','No defensive terrain bonus','[-33]% Strength <vs cities> <when attacking>',HALL]),
 U('Warlord','Sword',2,24,200,'Chivalry',uq=[HALL,AURA],civ='A commander whose banner makes ordinary soldiers fight like heroes.'),
 U('Battle Priest','Sword',2,10,110,'Philosophy',uq=[TAV],pro=['Medic'],civ='Tends the wounded on the march and keeps a squad on its feet.'),
]
blds=[
 {'name':'Hovel','cost':30,'food':1,'gold':1,'uniques':['Destroyed when the city is captured']},
 {'name':'Tavern','cost':60,'maintenance':1,'culture':1,'requiredBuilding':'Hovel','requiredTech':'Bronze Working','hurryCostModifier':25,'uniques':['New [Military] units start with [15] XP [in this city]','Destroyed when the city is captured']},
 {'name':'Hall of Heroes','cost':150,'maintenance':2,'culture':2,'requiredBuilding':'Tavern','requiredTech':'Chivalry','hurryCostModifier':25,'uniques':['All newly-trained [non-[Air]] units [in this city] receive the [Morale] promotion','Destroyed when the city is captured']},
 {'name':'Throne Room','isNationalWonder':True,'cost':250,'culture':3,'gold':4,'happiness':2,'requiredBuilding':'Castle','requiredTech':'Chivalry'},
 {'name':'Imperial Palace','isNationalWonder':True,'cost':500,'production':5,'gold':8,'culture':5,'science':3,'happiness':3,'cityStrength':5,'requiredBuilding':'Throne Room','requiredTech':'Printing Press'},
]
nation={'name':'Beggar King','leaderName':'The Beggar King','adjective':['Beggar-King'],'startBias':['Avoid [Tundra]'],'preferredVictoryType':'Domination',
 'startIntroPart1':'You were born with nothing, a child of the gutters with no name and no home. But the road remembers those who keep walking. Gather heroes, found a hall, and rise.',
 'startIntroPart2':'Will the orphan become a king, and the king an emperor?',
 'declaringWar':'You mistake my rags for weakness.','attacked':'Fools. I have survived worse than you.','defeated':'The crown was always borrowed.','denounced':'You will regret crossing a man with nothing to lose.',
 'introduction':'Well met, stranger. Spare a coin?','neutralHello':'Hello again.','hateHello':'You again.','tradeRequest':'I have a proposal that benefits us both.',
 'outerColor':[70,45,20],'innerColor':[235,195,70],'uniqueName':'From Rags to Riches',
 'uniques':['[Great General] is earned [50]% faster','Earn [100]% of killed [Military] unit\'s [Strength] as [Culture]','Receive [+200]% Gold from Barbarian encampments and pillaging Cities'],
 'cities':['Dustgate','Rookhaven','Ashford','Stonebridge','Blackmere','Emberwick','Crowfell','Highcastle','Wolfsrest','Greywater']}
def chunked(file,anchor,objs,per,tag):
    E=[]
    for i in range(0,len(objs),per):
        E.append({'file':file,'replace':[anchor,tag+'\n'+render(objs[i:i+per])+'\n\n'+anchor],'count':1})
    return E
def edits_for(rs):
    base=f'assets/jsons/{rs}/'
    E=[]
    E+=chunked(base+'Units.json','/* Ancient Era */\n\t{\n\t\t"name": "Worker",',units,3,'/* Hodgepodge heroes */')
    E+=chunked(base+'Buildings.json','\t// Always available\n\t{\n\t\t"name": "Palace",',blds,3,'\t// Hodgepodge realm buildings')
    E.append({'file':base+'Eras.json','replace':['"startingMilitaryUnit": "Warrior",','"startingMilitaryUnit": "Street Urchin",'],'count':1})
    E.append({'file':base+'Nations.json','replace':['\t{\n\t\t//nations\n\t\t"name": "Babylon",','\t// nations hodgepodge\n'+'\n'.join('\t'+l for l in json.dumps(nation,indent='\t',ensure_ascii=False).split('\n'))+',\n\t{\n\t\t//nations\n\t\t"name": "Babylon",'],'count':1})
    return E
def apply(text,e):
    o,n=e['replace']; assert text.count(o)==e['count'],(e['file'],text.count(o)); return text.replace(o,n)
def validate():
    ok=True
    for rs in RULESETS:
        print('==',rs)
        files={}
        for e in edits_for(rs):
            f=e['file'].split('/')[-1]
            try: files[f]=apply(files.get(f) or rd(rs,f),e)
            except AssertionError as ex: print('  ANCHOR FAIL',ex); ok=False; continue
        P={f:hjson.loads(t) for f,t in files.items()}
        orig={f:hjson.loads(rd(rs,f)) for f in ['Techs.json','UnitTypes.json','UnitPromotions.json','VictoryTypes.json']}
        techs={t['name'] for era in orig['Techs.json'] for t in era['techs']}
        utypes={u['name'] for u in orig['UnitTypes.json']}; promos={p['name'] for p in orig['UnitPromotions.json']}
        vt=set(v['name'] if isinstance(v,dict) else v for v in orig['VictoryTypes.json']) if isinstance(orig['VictoryTypes.json'],list) else set(orig['VictoryTypes.json'])
        B={b['name'] for b in P['Buildings.json']}; Us={u['name'] for u in P['Units.json']}
        corpus=' '.join(rd(rs,f) for f in ['Units.json','Buildings.json','Policies.json','Nations.json','UnitPromotions.json'])
        for u in units:
            nm=u['name']
            if u['unitType'] not in utypes: print('  bad unitType',nm); ok=False
            if u.get('requiredTech') and u['requiredTech'] not in techs: print('  bad tech',nm,u['requiredTech']); ok=False
            if u.get('upgradesTo') and u['upgradesTo'] not in Us: print('  bad upgrade',nm); ok=False
            for p in u.get('promotions',[]):
                if p not in promos: print('  bad promo',nm,p); ok=False
            for q in u.get('uniques',[]):
                m=re.match(r'Only available <in cities with a \[(.+)\]>',q)
                if m:
                    if m.group(1) not in B: print('  bad bldg ref',q); ok=False
                elif q not in corpus: print('  unique not seen verbatim in ruleset:',nm,'|',q)
        for b in blds:
            if b.get('requiredTech') and b['requiredTech'] not in techs: print('  bad tech',b['name']); ok=False
            if b.get('requiredBuilding') and b['requiredBuilding'] not in B: print('  bad reqbuilding',b['name']); ok=False
            for q in b.get('uniques',[]):
                if q not in corpus: print('  bldg unique not seen verbatim:',b['name'],'|',q)
        for q in nation['uniques']:
            if q not in corpus: print('  nation unique not seen verbatim:',q)
        era0=P['Eras.json'][0]['startingMilitaryUnit']; print('  era0 start unit:',era0, era0 in Us)
        print('  victory types:',sorted(vt), '| nation pref ok:', nation['preferredVictoryType'] in vt)
        print('  parsed ok:', list(P), '| units',len(Us),'| buildings',len(B))
    return ok
if __name__=='__main__':
    print('VALID' if validate() else 'INVALID')
