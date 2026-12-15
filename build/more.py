import random
T1=['Bronze Working','Agriculture','Archery','Horseback Riding','Iron Working','Mathematics','Philosophy','Masonry']
T2=['Chivalry','Construction','Machinery','Theology','Civil Service','Engineering','Metal Casting','Education']
T3=['Steel','Metallurgy','Gunpowder','Physics','Banking','Navigation','Economics','Acoustics']
T4=['Military Science','Rifling','Printing Press','Chemistry','Scientific Theory','Steam Power','Metallurgy','Replaceable Parts']
TECH=[T1,T2,T3,T4]
COST=[60,140,230,330]
SWORD='Sword';ARCH='Archery';MNT='Mounted';SCT='Scout';SGE='Siege'
CLASSES=[
 ('Duelist',SWORD,['Fencer','Blademaster','Sword Saint','Mythic Duelist'],['duel']),
 ('Halberd',SWORD,['Halberd Recruit','Halberd Sergeant','Polearm Captain','Glaive Warden'],['anti']),
 ('Gladiator',SWORD,['Arena Fighter','Pit Gladiator','Arena Champion','Colosseum Legend'],['heal25','hero']),
 ('Crusader',SWORD,['Zealot','Crusader Knight','Templar Lord','Holy Avenger'],['aura','medic']),
 ('Reaver',SWORD,['Shieldbreaker','Axe Raider','Reaver','Storm Reaver'],['nd','heal25']),
 ('Mountain',SWORD,['Hill Guard','Mountain Warden','Peak Sentinel','Stone Giant'],['lore','shield']),
 ('Grove',SWORD,['Greenwood Guard','Forest Warden','Oak Guardian','Grove Keeper'],['lore','wind']),
 ('Mercenary',SWORD,['Sellsword','Mercenary Captain','Free Company Veteran','Condottiero'],['aura','hero']),
 ('Footman',SWORD,['Armored Footman','Mail-Clad Veteran','Plate Knight','Dread Knight'],['shield']),
 ('Levy',SWORD,['Raw Levy','Spear Veteran','Banner Sergeant','Regiment Colonel'],['aura']),
 ('Cleric',SWORD,['Acolyte','Cleric','Bishop Militant','Cardinal Warrior'],['medic','wind']),
 ('Monk',SWORD,['Novice Monk','Fist Disciple','Temple Master','Grandmaster Monk'],['wind','hero']),
 ('Yeoman',ARCH,['Yeoman Archer','Bowmaster','Warbow Hero','Windseeker'],['mark','wd']),
 ('Slinger',ARCH,['Stone Slinger','Javelineer','Hunter Captain','Beastmaster'],['pred','wd']),
 ('Mage',ARCH,['Hedge Mage','Battle Mage','Archmage','Arcane Sovereign'],['keen','wd']),
 ('Alchemist',ARCH,['Potion Thrower','Alchemist','Master Alchemist','Elemental Lord'],['city','keen']),
 ('Hunter',ARCH,['Poacher','Huntsman','Stalker','Wild Hunt'],['pred','lore']),
 ('Falconer',ARCH,['Falconer Apprentice','Falconer','Hawk Master','Sky Lord'],['keen','mark']),
 ('Steppe',MNT,['Steppe Rider','Horde Rider','Khan Raider','Great Khan'],['ma','nd']),
 ('Outrider',MNT,['Outrider','Vanguard Rider','Forward Marshal','Pathfinder Prince'],['ma','keen']),
 ('Wolfrider',MNT,['Wolf Tamer','Wolf Rider','Dire Wolf Knight','Fenrir Lord'],['ma','wind']),
 ('Camel',MNT,['Camel Scout','Camel Raider','Desert Knight','Sultans Guard'],['ma','nd']),
 ('Boar',MNT,['Boar Rider','Tusker','Warboar Captain','Boar King'],['nd','hero']),
 ('Order',MNT,['Knight Aspirant','Knight Errant','Knight Banneret','Knight Paramount'],['aura','ma']),
 ('Assassin',SCT,['Cutpurse','Footpad','Assassin','Nightblade'],['pred','lore']),
 ('Bounty',SCT,['Tracker','Bounty Hunter','Manhunter','Legendary Hunter'],['pred','keen']),
 ('Spy',SCT,['Informant','Courier Spy','Master Spy','Shadow Lord'],['keen','wind']),
 ('Ballista',SGE,['Ballista Crew','Ballista Captain','Bolt Master','Siege Lord'],[]),
 ('Trebuchet',SGE,['Trebuchet Hand','Trebuchet Captain','Wall Breaker','Titan Engineer'],[]),
 ('Powder',SGE,['Powder Monkey','Bombardier','Cannon Captain','Thunder Marshal'],[]),
]
STR={SWORD:[9,20,32,42],ARCH:[4,12,16,20],MNT:[8,26,34,44],SCT:[5,12,20,28],SGE:[5,10,14,18]}
RNG={ARCH:[7,22,32,44],SGE:[14,26,40,54]}
MOV={SWORD:[2,2,3,3],ARCH:[2,2,2,2],MNT:[4,4,4,5],SCT:[3,3,4,4],SGE:[2,2,2,2]}
PROMO_OK={SWORD:{'shield','lore','wind','hero','medic','duel'},MNT:{'wind','hero','duel','keen'},ARCH:{'lore','mark','pred','keen','wind','hero'},SCT:{'lore','pred','keen','wind','hero'},SGE:set()}
PMAP={'shield':['Shield Wall'],'lore':['Pathfinder Lore'],'wind':['Second Wind'],'hero':['Hero of the People'],'medic':['Medic','Medic II'],'duel':['Duelist'],'pred':['Predator'],'mark':['Marksman'],'keen':['Keen Eyes']}
SIEGE_UQ=['[+50]% Strength <vs cities> <when attacking>','No defensive terrain bonus','Must set up to ranged attack','[-1] Sight','Never appears as a Barbarian unit']
MORE_NAMES=set(); CLASSMULT={}; CLASSIDX={}
def expand(units,blds,promos,nations,ruins,H):
    U=H['U'];AURA=H['AURA'];ND=H['ND'];MA=H['MA'];NB=H['NB'];rnd=random.Random(1234)
    TAGU={'anti':'[+100]% Strength <vs [Mounted] units>','heal25':'Heals [25] damage if it kills a unit','nd':ND,'ma':MA,'city':'[+50]% Strength <vs cities> <when attacking>','wd':'Withdraws before melee combat <with [30]% chance>'}
    for ci,(key,ty,names,tags) in enumerate(CLASSES):
        m=[0.9,1.0,1.1][ci%3]
        for t in range(4):
            tier=t+1; uq=[]
            for g in tags:
                if g in TAGU and (g not in('anti','heal25','city') or tier>=2): uq.append(TAGU[g])
                if g=='aura' and tier>=3: uq.append(AURA(10 if tier==3 else 15))
            if ty==SGE: uq=list(SIEGE_UQ)
            if ty==SCT: uq.append(NB)
            pro=[]
            if tier>=2:
                for g in tags:
                    if g in PROMO_OK[ty]: pro+=PMAP[g][:1 if tier<4 else 2]
            pro=list(dict.fromkeys(pro))
            tech=TECH[t][(ci*3+t)%len(TECH[t])]
            st=max(1,round(STR[ty][t]*m)); cost=int(round(COST[t]*m/5)*5)+(20 if ty in RNG else 0)
            if ty==SGE: cost+=20
            rs=round(RNG[ty][t]*m) if ty in RNG else None
            ups=names[t+1] if t<3 else None
            MORE_NAMES.add(names[t]); CLASSMULT[names[t]]=m; CLASSIDX[names[t]]=ci
            units.append(U(names[t],ty,MOV[ty][t],st,cost,tech,tier,ups,rs=rs,uq=uq,pro=pro or None))
    # ---- promotions
    PR=H['PR']; col=10
    for terr in ['Forest','Hill','Jungle','Snow','Tundra','Desert']:
        promos.append(PR(f'{terr} Fighter I',[f'[+15]% Strength <when fighting in [{terr}] tiles>'],['Sword','Mounted','Archery'],col,0))
        promos.append(PR(f'{terr} Fighter II',[f'[+25]% Strength <when fighting in [{terr}] tiles>'],['Sword','Mounted','Archery'],col,1,f'{terr} Fighter I')); col+=1
    A=['Sword','Mounted','Archery']; col=10
    for nm,uq,tp in [('Dauntless',['[+15]% Strength <when attacking>'],A),('Stalwart',['[+15]% Strength <when defending>'],A),('Siegecraft',['[+25]% Strength <vs cities>'],['Sword','Archery']),('Quick March',['[+1] Movement'],['Sword','Archery','Scout']),('Long Reach',['[+1] Range'],['Archery']),('Pillager',['No movement cost to pillage'],['Sword','Mounted','Scout']),('Scavenger',['Earn [25]% of the damage done to [City] units as [Gold]'],['Sword','Mounted','Archery']),('Bulwark',['[+25]% Strength <vs [Ranged] units> <when defending>'],['Sword']),('Iron Will',['[+10]% Strength'],A)]:
        promos.append(PR(nm,uq,tp,col,2)); col+=1
    # ---- buildings
    G=H['GUILD']
    B=[('Fighters Guild',120,dict(culture=2),'Iron Working','Tavern','XP'),('Archers Guild',120,dict(culture=2),'Archery','Tavern','XP'),('Riders Guild',120,dict(culture=2),'Horseback Riding','Tavern','XP'),('Mages Tower',140,dict(science=3,culture=1),'Education','Tavern','XP'),('Healers Hospice',100,dict(happiness=2,food=1),'Philosophy','Tavern',None),('Siege Workshop',130,dict(production=3),'Mathematics','Smithy','XP'),('Assassins Den',110,dict(gold=3),'Currency','Beggars Guild','XP'),('Mercenary Hall',110,dict(gold=3,culture=1),'Banking','Tavern',None)]
    for nm,c,stt,tech,req,x in B:
        d=dict(cost=c,maintenance=2,requiredTech=tech,requiredBuilding=req,uniques=([f'New [Military] units start with [{15}] XP [in this city]'] if x else [])+['Destroyed when the city is captured'],**stt); blds.append(G(nm,**d))
    FL=[('Lumberyard',60,dict(production=2),'Construction',None),('Quarry Works',70,dict(production=2),'Masonry',None),('Foundry',140,dict(production=4),'Metal Casting','Smithy'),('Orphanage',70,dict(happiness=2,food=1),'Philosophy','Hovel'),('Soup Kitchen',50,dict(food=2),'Pottery','Hovel'),('Almshouse',80,dict(happiness=2,gold=-1),'Theology','Chapel'),('Bakery',55,dict(food=2),'Pottery',None),('Brewery',70,dict(happiness=2,gold=1),'Calendar',None),('Fishmonger',55,dict(food=2,gold=1),'Sailing',None),('Falconry',80,dict(culture=2,food=1),'Archery','Tavern'),('Menagerie',120,dict(culture=3,happiness=2),'Animal Husbandry','Tavern'),('Cartographers Office',90,dict(science=2,gold=1),'Compass',None),('Lorekeepers Hall',110,dict(science=4),'Education','Scriptorium'),('Stonemason Yard',80,dict(production=2,culture=1),'Masonry',None),('Weavers Row',65,dict(gold=2),'The Wheel',None),('Pottery Works',60,dict(gold=1,culture=1),'Pottery',None),('Apothecary',90,dict(happiness=2),'Biology' if False else 'Chemistry',None),('Gatehouse',100,dict(cityStrength=3,cityHealth=20),'Construction','Watch Post'),('Bastion',180,dict(cityStrength=5,cityHealth=30),'Steel','Gatehouse'),('Cathedral Hall',200,dict(culture=5,happiness=3),'Theology','Chapel'),('Royal Library',160,dict(science=5,culture=2),'Printing Press','Scriptorium'),('Grand Market',170,dict(gold=6),'Banking','Merchant Row'),('Granary Tower',90,dict(food=4),'Civil Service','Granary'),('Hunters Lodge',75,dict(food=2,production=1),'Trapping',None),('Roadwardens Post',65,dict(gold=1,cityStrength=1),'The Wheel',None),('Harbor Guild',110,dict(gold=3,food=1),'Navigation',None),('Wizards Sanctum',220,dict(science=6,culture=3),'Scientific Theory','Mages Tower'),('Coronation Hall',260,dict(culture=6,happiness=3,gold=3),'Printing Press','Throne Room'),('Hall of Banners',130,dict(culture=3),'Chivalry','Tavern'),('War Council',190,dict(production=3,culture=2),'Military Science','Grand Citadel')]
    for nm,c,stt,tech,req in FL:
        d=dict(cost=c,maintenance=1,requiredTech=tech,uniques=['Destroyed when the city is captured'],**stt)
        if req: d['requiredBuilding']=req
        blds.append(G(nm,**d))
    # ---- nations
    mk=H['mknation']; A1=['Ashen','Crimson','Azure','Golden','Obsidian','Verdant','Amber','Ivory','Scarlet','Emerald','Violet','Slate','Cobalt','Onyx','Saffron','Jade']; A2=['Throne','Banner','Crown','Pact','League','Dominion','Covenant','Kingdom','Hegemony','Concord']
    LD=['King','Queen','Warden','High Lord','Archon','Regent','Emperor','Matriarch']; LN=['Aldwin','Brenna','Corvus','Dagna','Edric','Fenwick','Gwyn','Hadrian','Isolde','Jorund','Kestrel','Lysandra','Merek','Nyssa','Orsin','Petra','Quill','Rowan','Soren','Talia','Ulric','Vesna','Wynn','Yorick']
    PF=['Storm','Raven','Wolf','Oak','Iron','Gold','Silver','Moon','Sun','Star','Frost','Ember','Thorn','Hawk','Stone','Mist']; SF=['hold','gate','mere','wick','haven','fall','ford','reach','watch','spire','vale','holm']
    pairs=[(a,b) for a in A1 for b in A2]; rnd.shuffle(pairs); VT=['Domination','Cultural','Scientific','Diplomatic']
    for i in range(24):
        a,b=pairs[i]; nm=f'{a} {b}'; ld=f'{LD[i%len(LD)]} {LN[i%len(LN)]}'
        cit=[rnd.choice(PF)+rnd.choice(SF) for _ in range(6)]; cit=list(dict.fromkeys(c.capitalize() for c in cit))
        ix=rnd.sample(range(len(H['NPOOL'])),3)
        oc=[rnd.randint(20,200) for _ in range(3)]; ic=[255-v//2 for v in oc]
        blds_unused=None
        n=mk((nm,ld,a,VT[i%4],f'Spirit of the {b}',oc,ic,ix,cit)); nations.append(n)
    # ---- ruins
    mr=H['mkruin']; tier1=[c[2][0] for c in CLASSES]; tier2=[c[2][1] for c in CLASSES]
    for u in tier1: ruins.append(mr(u,'a wandering '+u.lower(),0))
    for i,u in enumerate(tier2):
        if i%2==0: ruins.append(mr(u,'a seasoned '+u.lower(),rnd.choice([40,60,80])))
