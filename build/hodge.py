import json, re, zipfile, hjson
SRC='/home/claude/apks/unciv.apk'
RULESETS=['Civ V - Vanilla','Civ V - Gods & Kings']
_z=zipfile.ZipFile(SRC)
def rd(rs,f): return _z.read(f'assets/jsons/{rs}/{f}').decode('utf-8')
def render(objs):
    out=[]
    for o in objs:
        s=json.dumps(o,indent='\t',ensure_ascii=False)
        out.append('\n'.join('\t'+l for l in s.split('\n')))
    return ',\n'.join(out)+','
def shape(s):
    s=re.sub(r'\[[+-]?\d+\]','[N]',s)
    while True:
        t=re.sub(r'\[[^\[\]]*\]','[]',s)
        if t==s: return s
        s=t
# ---------------- gating ----------------
GATE={1:'Tavern',2:'Hall of Heroes',3:'Hall of Heroes',4:'Grand Citadel'}
def gate(t): return f'Only available <in cities with a [{GATE[t]}]>'
AURA=lambda n:f'[+{n}]% Strength bonus for [Military] units within [2] tiles'
NB='Never appears as a Barbarian unit'; MA='Can move after attacking'; ND='No defensive terrain bonus'
CITY='[-33]% Strength <vs cities> <when attacking>'
TIERS={}
def U(name,t,mov,st,cost,tech,tier,ups=None,rs=None,uq=None,pro=None,civ=None):
    TIERS[name]=tier
    d={'name':name,'unitType':t,'movement':mov,'strength':st}
    if rs: d['rangedStrength']=rs
    d['cost']=cost
    if tech: d['requiredTech']=tech
    if ups: d['upgradesTo']=ups
    d['uniques']=([gate(tier)] if tier else [])+(uq or [])
    if pro: d['promotions']=pro
    if civ: d['civilopediaText']=[{'text':civ}]
    return d
units=[
 # Street urchin start
 U('Street Urchin','Scout',3,3,15,None,0,'Pathfinder',uq=['Unbuildable',NB],pro=['Ignore terrain cost'],civ='An orphan with nothing but quick feet and a sharp eye. Every legend starts somewhere.'),
 U('Pathfinder','Scout',3,6,45,'Agriculture',1,'Shadow Agent',uq=[NB],pro=['Scouting I'],civ='A guide who has walked every road twice.'),
 U('Shadow Agent','Scout',3,14,110,'Education',3,'Spymaster',uq=[NB],pro=['Scouting II','Ignore terrain cost']),
 U('Spymaster','Scout',4,22,190,'Printing Press',4,uq=[NB],pro=['Scouting III','Ignore terrain cost']),
 # Knight line
 U('Squire','Sword',2,9,60,'Bronze Working',1,'Hero Knight',civ='A hungry young fighter taken in at the tavern, learning the sword.'),
 U('Hero Knight','Sword',2,20,130,'Chivalry',2,'Royal Champion',uq=['Heals [15] damage if it kills a unit']),
 U('Royal Champion','Sword',3,32,220,'Steel',3,'Paladin',uq=[AURA(15)]),
 U('Paladin','Sword',3,42,320,'Military Science',4,uq=[AURA(20),'[+50]% Strength <vs [Mounted] units>'],pro=['Morale']),
 # Ranger line
 U('Wandering Archer','Archery',2,4,50,'Archery',1,'Hero Ranger',rs=7),
 U('Hero Ranger','Archery',2,12,150,'Machinery',2,'Master Ranger',rs=22),
 U('Master Ranger','Archery',2,16,230,'Metallurgy',3,'Eagle Eye',rs=32,uq=['Withdraws before melee combat <with [30]% chance>']),
 U('Eagle Eye','Archery',2,20,330,'Rifling',4,rs=44,uq=['Withdraws before melee combat <with [50]% chance>'],pro=['Marksman']),
 # Cavalry line
 U('Horse Raider','Mounted',4,8,60,'Horseback Riding',1,'Heroic Cavalier',uq=[MA,ND]),
 U('Heroic Cavalier','Mounted',4,26,190,'Chivalry',2,'Lancer Captain',uq=[MA,ND,CITY]),
 U('Lancer Captain','Mounted',4,34,260,'Metallurgy',3,'Knight Marshal',uq=[MA,ND,CITY,'[+50]% Strength <vs [Mounted] units>']),
 U('Knight Marshal','Mounted',5,44,350,'Military Science',4,uq=[MA,ND,AURA(15)]),
 # Berserker line
 U('Brawler','Sword',2,11,70,'Iron Working',1,'Blood Raider',uq=[ND]),
 U('Blood Raider','Sword',2,24,170,'Chivalry',2,'Warchief',uq=[ND,'Heals [25] damage if it kills a unit'],pro=['Ruthless']),
 U('Warchief','Sword',3,34,250,'Steel',3,'Doom Bringer',uq=[ND,'Heals [25] damage if it kills a unit',AURA(10)]),
 U('Doom Bringer','Sword',3,46,340,'Military Science',4,uq=[ND,'Heals [50] damage if it kills a unit'],pro=['Ruthless','Warcry']),
 # Shield line
 U('Shield Bearer','Sword',2,8,65,'Bronze Working',1,'Wall Warden',pro=['Shield Wall']),
 U('Wall Warden','Sword',2,19,140,'Construction',2,'Bulwark Captain',pro=['Shield Wall','Second Wind']),
 U('Bulwark Captain','Sword',2,30,230,'Steel',3,'Iron Guardian',pro=['Shield Wall','Second Wind'],uq=[AURA(10)]),
 U('Iron Guardian','Sword',2,40,330,'Military Science',4,pro=['Shield Wall','Second Wind','Lionheart']),
 # Pike line
 U('Spear Recruit','Sword',2,9,60,'Bronze Working',1,'Pike Sergeant',uq=['[+100]% Strength <vs [Mounted] units>']),
 U('Pike Sergeant','Sword',2,18,130,'Chivalry',2,'Phalanx Lord',uq=['[+100]% Strength <vs [Mounted] units>']),
 U('Phalanx Lord','Sword',2,28,210,'Steel',3,uq=['[+100]% Strength <vs [Mounted] units>',AURA(10)]),
 # Crossbow line
 U('Sharpshooter','Archery',2,6,80,'Machinery',1,'Heavy Crossbowman',rs=14,uq=[CITY]),
 U('Heavy Crossbowman','Archery',2,12,160,'Chivalry',2,'Siege Marksman',rs=24,uq=[CITY]),
 U('Siege Marksman','Archery',2,16,240,'Metallurgy',3,rs=34,uq=['[+50]% Strength <vs cities> <when attacking>']),
 # Siege line
 U('Siege Engineer','Siege',2,6,90,'Mathematics',1,'War Machinist',rs=14,uq=['[+50]% Strength <vs cities> <when attacking>',ND,'Must set up to ranged attack','[-1] Sight',NB]),
 U('War Machinist','Siege',2,10,180,'Physics',2,'Master Sapper',rs=26,uq=['[+50]% Strength <vs cities> <when attacking>',ND,'Must set up to ranged attack','[-1] Sight',NB]),
 U('Master Sapper','Siege',2,14,270,'Metallurgy',3,rs=40,uq=['[+50]% Strength <vs cities> <when attacking>',ND,'Must set up to ranged attack','[-1] Sight',NB]),
 # Priest line
 U('Battle Priest','Sword',2,10,110,'Philosophy',1,'High Priest',pro=['Medic'],civ='Tends the wounded on the march and keeps a squad on its feet.'),
 U('High Priest','Sword',2,18,180,'Theology',2,'Oracle Seer',pro=['Medic','Medic II']),
 U('Oracle Seer','Sword',2,26,260,'Education',3,uq=[AURA(10)],pro=['Medic','Medic II','Second Wind']),
 # Commander line
 U('Captain','Sword',2,14,120,'Bronze Working',1,'Warlord',uq=[AURA(10)]),
 U('Warlord','Sword',2,24,200,'Chivalry',2,'Grand Marshal',uq=[AURA(15)],civ='A commander whose banner makes ordinary soldiers fight like heroes.'),
 U('Grand Marshal','Sword',2,36,320,'Military Science',4,uq=[AURA(25)],pro=['Warcry','Lionheart']),
]
GUILD=lambda n,**k:dict({'name':n,'hurryCostModifier':25},**k)
blds=[
 GUILD('Hovel',cost=30,food=1,gold=1,uniques=['Destroyed when the city is captured']),
 GUILD('Tavern',cost=60,maintenance=1,culture=1,requiredBuilding='Hovel',requiredTech='Bronze Working',uniques=['New [Military] units start with [15] XP [in this city]','Destroyed when the city is captured']),
 GUILD('Hall of Heroes',cost=150,maintenance=2,culture=2,requiredBuilding='Tavern',requiredTech='Chivalry',uniques=['All newly-trained [non-[Air]] units [in this city] receive the [Morale] promotion','Destroyed when the city is captured']),
 GUILD('Grand Citadel',cost=300,maintenance=3,culture=3,cityStrength=4,cityHealth=25,requiredBuilding='Hall of Heroes',requiredTech='Military Science',uniques=['New [Military] units start with [30] XP [in this city]','Destroyed when the city is captured']),
 {'name':'Throne Room','isNationalWonder':True,'cost':250,'culture':3,'gold':4,'happiness':2,'requiredBuilding':'Castle','requiredTech':'Chivalry'},
 {'name':'Imperial Palace','isNationalWonder':True,'cost':500,'production':5,'gold':8,'culture':5,'science':3,'happiness':3,'cityStrength':5,'requiredBuilding':'Throne Room','requiredTech':'Printing Press'},
 GUILD('Training Yard',cost=90,maintenance=1,requiredBuilding='Barracks',requiredTech='Iron Working',uniques=['New [Military] units start with [15] XP [in this city]','Destroyed when the city is captured']),
 GUILD('Smithy',cost=70,maintenance=1,production=2,requiredTech='Bronze Working',uniques=['Destroyed when the city is captured']),
 GUILD('War Armory',cost=130,maintenance=2,production=2,requiredBuilding='Smithy',requiredTech='Steel',uniques=['[+15]% Production when constructing [Military] units [in this city]','Destroyed when the city is captured']),
 GUILD('Beggars Guild',cost=45,maintenance=0,gold=2,culture=1,requiredBuilding='Hovel',requiredTech='Currency',uniques=['Destroyed when the city is captured']),
 GUILD('Thieves Guild',cost=100,maintenance=2,gold=4,requiredBuilding='Beggars Guild',requiredTech='Banking',uniques=['Destroyed when the city is captured']),
 GUILD('Bards College',cost=110,maintenance=2,culture=4,requiredBuilding='Tavern',requiredTech='Acoustics',uniques=['Destroyed when the city is captured']),
 GUILD('Chapel',cost=80,maintenance=1,culture=2,happiness=1,requiredTech='Philosophy',uniques=['Destroyed when the city is captured']),
 GUILD('Scriptorium',cost=90,maintenance=1,science=3,requiredTech='Writing',uniques=['Destroyed when the city is captured']),
 GUILD('Watch Post',cost=60,maintenance=1,cityStrength=2,cityHealth=10,requiredTech='Masonry',uniques=['Destroyed when the city is captured']),
 GUILD('Merchant Row',cost=100,maintenance=1,gold=3,requiredTech='Currency',uniques=['Destroyed when the city is captured']),
 GUILD('Pilgrim Inn',cost=75,maintenance=1,culture=1,gold=1,food=1,requiredBuilding='Tavern',requiredTech='Theology',uniques=['Destroyed when the city is captured']),
 GUILD('Tournament Grounds',cost=140,maintenance=2,culture=3,happiness=2,requiredBuilding='Hall of Heroes',requiredTech='Chivalry',uniques=['Destroyed when the city is captured']),
 GUILD('Granary Cellars',cost=70,maintenance=1,food=3,requiredBuilding='Granary',requiredTech='Civil Service',uniques=['Destroyed when the city is captured']),
 GUILD('Royal Mint',cost=150,maintenance=2,gold=5,requiredBuilding='Merchant Row',requiredTech='Banking',uniques=['Destroyed when the city is captured']),
]
L4=['Sword','Mounted','Archery','Scout']
def PR(n,u,types,col,row,pre=None):
    d={'name':n,'uniques':u,'unitTypes':types,'column':col,'row':row}
    if pre: d['prerequisites']=[pre]
    return d
promos=[
 PR('Shield Wall',['[+25]% Strength <when defending>'],['Sword'],6,0),
 PR('Lionheart',['[+10]% Strength'],['Sword','Mounted','Archery'],6,1),
 PR('Ruthless',['[+25]% Strength <vs [Wounded] units>'],['Sword','Mounted'],6,2),
 PR('Pathfinder Lore',['Double movement in [Forest]','Double movement in [Hill]'],['Sword','Archery','Scout'],7,0),
 PR('Warcry',['[-10]% Strength for enemy [Military] units in adjacent [All] tiles'],['Sword','Mounted'],7,1,'Lionheart'),
 PR('Second Wind',['Unit will heal every turn, even if it performs an action'],['Sword','Mounted','Archery','Scout'],7,2),
 PR('Duelist',['[+25]% Strength <vs [Land] units>'],['Sword','Mounted'],8,0),
 PR('Marksman',['[+15]% Strength <when fighting in [Open terrain] tiles> <when attacking>'],['Archery'],8,1),
 PR('Predator',['[+33]% Strength <vs [Wounded] units>'],['Archery','Scout'],8,2),
 PR('Hero of the People',['[+25]% XP gained from combat'],['Sword','Mounted','Archery','Scout'],9,0),
 PR('Keen Eyes',['[+1] Sight'],['Archery','Scout','Mounted'],9,1),
 PR('Bannerman',[AURA(10)],['Sword'],9,2,'Lionheart'),
]
NPOOL=["[Great General] is earned [50]% faster","[+1] Movement <for [Mounted] units>","[+10]% Strength <for [All] units> <during a Golden Age>","[-25]% maintenance costs <for [Land] units>","[+1] Sight <for [{Military} {Land}] units>","Military Units gifted from City-States start with [+10] XP","[+25]% Production towards any buildings that already exist in the Capital","[+20]% Production when constructing [All] wonders [in all cities]","[+50]% Golden Age length","No damage penalty for wounded units <for [non-[Air]] units>","Earn [100]% of killed [Military] unit's [Strength] as [Culture]","Receive [+200]% Gold from Barbarian encampments and pillaging Cities","[+30]% Strength <vs [City-States]>","[-50]% maintenance on road & railroads"]
REALMS=[('Beggar King','The Beggar King','Beggar-King','Domination','From Rags to Riches',[70,45,20],[235,195,70],[0,10,11],['Dustgate','Rookhaven','Ashford','Stonebridge','Blackmere','Emberwick','Crowfell','Highcastle']),
 ('Iron Crown','King Aldric','Ironcrowned','Domination','Forged in War',[40,40,50],[200,200,210],[1,5,3],['Ironhold','Valdreth','Kingsmoor','Stormwatch','Anvilgate','Redhelm']),
 ('Silver Court','Queen Elowen','Silverian','Diplomatic','The Gilded Word',[200,200,215],[40,60,120],[7,6,13],['Silvermere','Lunaris','Elmwick','Brightwater','Starhollow','Pearlport']),
 ('Ember Horde','Warchief Gorrak','Emberborn','Domination','Fire and Fury',[120,25,10],[255,160,40],[4,2,11],['Cindermaw','Ashfang','Blazehold','Scorchfall','Smolder','Pyrewatch']),
 ('Green Pact','Elder Sylvara','Greenwood','Cultural','Voice of the Forest',[30,90,40],[200,230,150],[8,3,9],['Oakheart','Mossgate','Thornwick','Briarhall','Fernvale','Wyrdwood']),
 ('Dawn Order','Grand Prior Mathis','Dawnguard','Cultural','Light Against the Dark',[220,190,90],[255,255,240],[5,12,10],['Dawnspire','Solhaven','Candlewick','Lanternfall','Gracehold','Vigilant']),
 ('Free Cities','Doge Marcello','Freeport','Scientific','Coin Rules All',[20,80,110],[240,200,80],[7,13,12],['Goldport','Marketh','Tradewind','Saltmere','Ledgerton','Harborgate']),
 ('Frost Clans','Jarl Bjorn','Frostborn','Domination','Winter Endures',[170,200,225],[40,50,70],[3,9,0],['Frosthold','Icevale','Snowmere','Northreach','Wolfhelm','Glacierfall']),
 ('Sand Dynasty','Sultana Zahira','Dunefolk','Scientific','Jewel of the Dunes',[210,165,80],[120,50,30],[10,7,3],['Sunspire','Dunegate','Oasis Prime','Amberhold','Mirage','Saffron']),
 ('Shadow Guild','The Veiled One','Shadowbound','Domination','Unseen Hands',[30,25,40],[150,100,190],[11,6,2],['Nightfall','Gloamhaven','Veilmere','Duskwick','Hollowgate','Umbra']),
 ('Stone Hold','Thane Borin','Stonekin','Scientific','Deep Roots',[110,100,90],[220,150,60],[9,4,1],['Deepdelve','Granitehall','Orekeep','Forgeheim','Cragmoor','Stonegate']),
 ('Sea Wolves','Admiral Kestrel','Seawolf','Domination','Masters of the Waves',[20,70,100],[230,230,230],[3,7,12],['Wavecrest','Stormharbor','Saltspire','Brinegate','Kraken Point','Driftwood']),
]
def mknation(r):
    n,lead,adj,vic,un,oc,ic,ix,cities=r
    return {'name':n,'leaderName':lead,'adjective':[adj],'startBias':['Avoid [Tundra]'],'preferredVictoryType':vic,
     'startIntroPart1':f'{lead} rises from humble beginnings. Gather heroes, build halls, and carve a realm that history cannot ignore.',
     'startIntroPart2':f'Will the {n} become the greatest empire the world has known?',
     'declaringWar':'You have made a grave mistake.','attacked':'You will pay for this treachery.','defeated':'Our banners fall today, but the story is not over.','denounced':'The realm will remember this insult.',
     'introduction':'Greetings, traveler. Our halls are open to honest guests.','neutralHello':'Hello again.','hateHello':'What do you want now?','tradeRequest':'I have a proposal that benefits us both.',
     'outerColor':oc,'innerColor':ic,'uniqueName':un,'uniques':[NPOOL[i] for i in ix],'cities':cities}
nations=[mknation(r) for r in REALMS]
RUIN_HEROES=[('Squire','a hungry young swordsman',0),('Wandering Archer','a wandering archer',0),('Horse Raider','a lone horse raider',0),('Brawler','a bar-brawling veteran',0),('Shield Bearer','a shield-bearer seeking a banner',0),('Battle Priest','a travelling battle priest',0),('Captain','a disgraced captain',0),('Sharpshooter','a crossbow sharpshooter',0),('Siege Engineer','a siege engineer with plans',0),('Pathfinder','a wilderness pathfinder',0),
 ('Hero Knight','a wandering hero-knight',30),('Warlord','a fallen warlord and his banner',50),('Heroic Cavalier','a legendary cavalier',60),('Hero Ranger','a master ranger of the old wars',60),('Royal Champion','a royal champion without a king',90)]
def mkruin(u,who,turn):
    uq=[f'Free [{u}] found in the ruins']
    if turn: uq.append(f'Only available <after turn number [{turn}]>')
    return {'name':f'hero in the ruins: {u}','notification':f'{who[0].upper()+who[1:]} has joined us!','uniques':uq,'color':'#e0b040'}
ruins=[mkruin(*r) for r in RUIN_HEROES]
import more
more.expand(units,blds,promos,nations,ruins,dict(U=U,GUILD=GUILD,PR=PR,mknation=mknation,mkruin=mkruin,NPOOL=NPOOL,AURA=AURA,ND=ND,MA=MA,NB=NB))
import polish
polish.run(units,blds,promos,nations,ruins,dict(rd=rd,RULESETS=RULESETS,TIERS=TIERS,NB=NB,gate=gate,GATE=GATE))
def edits_for(rs):
    b=f'assets/jsons/{rs}/'; E=[]
    E.append({'file':b+'Units.json','replace':['/* Ancient Era */\n\t{\n\t\t"name": "Worker",','/* Hodgepodge heroes */\n'+render(units)+'\n\n\t/* Ancient Era */\n\t{\n\t\t"name": "Worker",'],'count':1})
    E.append({'file':b+'Buildings.json','replace':['\t// Always available\n\t{\n\t\t"name": "Palace",','\t// Hodgepodge realm buildings\n'+render(blds)+'\n\n\t// Always available\n\t{\n\t\t"name": "Palace",'],'count':1})
    E.append({'file':b+'UnitPromotions.json','replace':['[\n','[\n\t// Hodgepodge hero promotions\n'+render(promos)+'\n\n'],'count':1})
    E.append({'file':b+'Ruins.json','replace':['[\n    {\n        "name": "discover cultural artifacts",','[\n'+render(ruins)+'\n    {\n        "name": "discover cultural artifacts",'],'count':1})
    E.append({'file':b+'Eras.json','replace':['"startingMilitaryUnit": "Warrior",','"startingMilitaryUnit": "Street Urchin",'],'count':1})
    E.append({'file':b+'Nations.json','replace':['\t{\n\t\t//nations\n\t\t"name": "Babylon",','\t// nations hodgepodge\n'+render(nations)+'\n\n\t{\n\t\t//nations\n\t\t"name": "Babylon",'],'count':1})
    return E
def validate():
    ok=True
    for rs in RULESETS:
        print('==',rs); files={}
        for e in edits_for(rs):
            f=e['file'].split('/')[-1]; t=files.get(f) or rd(rs,f)
            if t.count(e['replace'][0])!=e['count']: print('  ANCHOR FAIL',f,t.count(e['replace'][0])); ok=False; continue
            files[f]=t.replace(*e['replace'])
        try: P={f:hjson.loads(t) for f,t in files.items()}
        except Exception as ex: print('  PARSE FAIL',str(ex)[:200]); ok=False; continue
        techs={t['name'] for era in hjson.loads(rd(rs,'Techs.json')) for t in era['techs']}
        utypes={u['name'] for u in hjson.loads(rd(rs,'UnitTypes.json'))}
        vt={v['name'] for v in hjson.loads(rd(rs,'VictoryTypes.json'))}
        Us=[u['name'] for u in P['Units.json']]; Bs=[b['name'] for b in P['Buildings.json']]; Ns=[n['name'] for n in P['Nations.json']]; Ps=[p['name'] for p in P['UnitPromotions.json']]
        for lbl,L in (('unit',Us),('building',Bs),('nation',Ns),('promotion',Ps)):
            d={x for x in L if L.count(x)>1}
            if d: print('  DUPLICATE',lbl,d); ok=False
        corpus=set()
        for f in ['Units.json','Buildings.json','Policies.json','Ruins.json','Nations.json','UnitPromotions.json','Techs.json','GlobalUniques.json','Terrains.json','TileImprovements.json']:
            def walk(o):
                if isinstance(o,dict):
                    for k,v in o.items():
                        if k in('uniques','promotions') or isinstance(v,(dict,list)): walk(v)
                elif isinstance(o,list):
                    for v in o:
                        if isinstance(v,str): corpus.add(shape(v))
                        else: walk(v)
            walk(hjson.loads(rd(rs,f)))
        newU=set(u['name'] for u in units)|{b['name'] for b in blds}|{p['name'] for p in promos}|{n['name'] for n in nations}
        orig_promos={p['name']:p for p in hjson.loads(rd(rs,'UnitPromotions.json'))}
        allp={p['name']:p for p in P['UnitPromotions.json']}
        def chk(owner,q):
            if gate_re.match(q): return True
            if shape(q) not in corpus: print('  unverified ability:',owner,'|',q); return False
            return True
        gate_re=re.compile(r'Only available <in cities with a \[(.+)\]>')
        for u in units:
            nm=u['name']
            if u['unitType'] not in utypes: print('  bad type',nm); ok=False
            if u.get('requiredTech') and u['requiredTech'] not in techs: print('  bad tech',nm); ok=False
            if u.get('upgradesTo') and u['upgradesTo'] not in Us: print('  bad upgrade',nm); ok=False
            for q in u['uniques']:
                m=gate_re.match(q)
                if m and m.group(1) not in Bs: print('  bad gate',nm,q); ok=False
                chk(nm,q)
            for p in u.get('promotions',[]):
                if p not in allp: print('  bad promo',nm,p); ok=False
                elif allp[p].get('unitTypes') and u['unitType'] not in allp[p]['unitTypes']: print('  promo wrong type',nm,p,u['unitType'])
        for b in blds:
            if b.get('requiredTech') and b['requiredTech'] not in techs: print('  bad tech',b['name'],b['requiredTech']); ok=False
            if b.get('requiredBuilding') and b['requiredBuilding'] not in Bs: print('  bad reqbld',b['name'],b['requiredBuilding']); ok=False
            for q in b.get('uniques',[]): chk(b['name'],q)
        for p in promos:
            for q in p['uniques']: chk(p['name'],q)
            for pr in p.get('prerequisites',[]):
                if pr not in allp: print('  bad prereq',p['name'],pr); ok=False
        RN=[r['name'] for r in P['Ruins.json']]
        if len(set(RN))!=len(RN): print('  DUPLICATE ruin'); ok=False
        for r in ruins:
            for q in r['uniques']:
                m=re.match(r'Free \[(.+)\] found in the ruins',q)
                if m and m.group(1) not in Us: print('  bad ruin unit',q); ok=False
                chk(r['name'],q)
        for n in nations:
            if n['preferredVictoryType'] not in vt: print('  bad victory',n['name']); ok=False
            for q in n['uniques']: chk(n['name'],q)
        # ---- audit against Unciv's own validator rules ----
        import polish
        pos={}
        for p in P['UnitPromotions.json']:
            if p.get('row',-1)==-1: continue
            k=(p['column'],p['row'])
            if k in pos: print('  PROMO POSITION CLASH',p['name'],pos[k]); ok=False
            pos[k]=p['name']
            for pr in p.get('prerequisites',[]):
                q=[x for x in P['UnitPromotions.json'] if x['name']==pr][0]
                if q.get('row',-1)>=p['row'] and q.get('row',-1)!=-1 and p['name'] in {x['name'] for x in promos}: print('  prereq not above:',p['name'],pr)
        for n in nations:
            c=polish.contrast(n['innerColor'],n['outerColor'])
            if c<3: print('  LOW CONTRAST',n['name'],round(c,2)); ok=False
            if any(not 0<=v<=255 for v in n['innerColor']+n['outerColor']): print('  BAD COLOR',n['name']); ok=False
            if not n['cities']: print('  NO CITIES',n['name']); ok=False
        ub={u['name']:u for u in P['Units.json']}
        for u in units:
            if NB not in u['uniques'] and u['name']!='Street Urchin': print('  missing barbarian flag',u['name']); ok=False
            if not u.get('civilopediaText'): print('  no civilopedia',u['name']); ok=False
            if u['unitType'] in('Sword','Mounted') and not u['strength']: print('  zero strength',u['name']); ok=False
            if u['unitType'] in('Archery','Siege') and not u.get('rangedStrength'): print('  no ranged',u['name']); ok=False
            nx=u.get('upgradesTo')
            if nx:
                a,b=u,ub[nx]
                if b['strength']<=a['strength'] and (b.get('rangedStrength') or 0)<=(a.get('rangedStrength') or 0): print('  upgrade not stronger',a['name'],'->',nx); ok=False
                if b['cost']<=a['cost']: print('  upgrade not pricier',a['name'],'->',nx); ok=False
        for b in blds:
            if not b.get('civilopediaText'): print('  no civilopedia',b['name']); ok=False
        names_all=[x['name'] for L in (Us,Bs) for x in []]
        print(f"  parsed ok | units +{len(units)} (total {len(Us)}) | buildings +{len(blds)} (total {len(Bs)}) | promotions +{len(promos)} | nations +{len(nations)} | ruins +{len(ruins)}")
    return ok
if __name__=='__main__': print('VALID' if validate() else 'INVALID')
