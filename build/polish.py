import json, hjson, more
REF=[8,12,18,25,32,44,56,66,76]
TF=[1.0,1.1,1.22,1.36]
MINE=[0,1,2,3]; MAXE=[1,2,3,4]
def lum(c):
    def f(v):
        v=v/255
        return v/12.92 if v<=0.03928 else ((v+0.055)/1.055)**2.4
    return 0.2126*f(c[0])+0.7152*f(c[1])+0.0722*f(c[2])
def contrast(a,b):
    la,lb=lum(a),lum(b)
    if la<lb: la,lb=lb,la
    return (la+0.05)/(lb+0.05)
def fix_colors(inner,outer):
    if contrast(inner,outer)>=3.3: return inner
    tgt=(255,255,255) if lum(outer)<0.18 else (0,0,0)
    for i in range(1,11):
        t=i/10; c=[round(inner[k]*(1-t)+tgt[k]*t) for k in range(3)]
        if contrast(c,outer)>=3.3: return c
    return list(tgt)
def run(units,blds,promos,nations,ruins,H):
    rd,RS,TIERS,NB=H['rd'],H['RULESETS'],H['TIERS'],H['NB']
    # era of every tech (rulesets share the same tech tree names)
    teraname={}
    for rs in RS:
        for col in hjson.loads(rd(rs,'Techs.json')):
            for t in col['techs']: teraname[t['name']]=col['era']
    eras=[e['name'] for e in hjson.loads(rd(RS[1],'Eras.json'))]; eidx={n:i for i,n in enumerate(eras)}
    era=lambda tech: eidx[teraname[tech]]
    byname={u['name']:u for u in units}
    # --- era-aligned tech assignment for generated classes
    for r in [u for u in units if TIERS.get(u['name'])==1 and u['name'] in more.MORE_NAMES]:
        chain=[r]
        while chain[-1].get('upgradesTo') in byname: chain.append(byname[chain[-1]['upgradesTo']])
        ci=more.CLASSIDX[r['name']]; prev=0
        for k,u in enumerate(chain):
            pool=more.TECH[k]; off=(ci*3+k)%len(pool); rot=pool[off:]+pool[:off]
            ok=[t for t in rot if t in teraname and (prev+1 if k else 0)<=era(t) and MINE[k]<=era(t)<=MAXE[k]]
            ok=ok or [t for t in rot if t in teraname and prev<=era(t)<=MAXE[k]+1] or [t for t in rot if t in teraname and era(t)>=prev] or rot
            u['requiredTech']=ok[0]; prev=era(ok[0])
    # --- balance by era, tier, class
    for u in units:
        nm=u['name']
        if nm=='Street Urchin': continue
        tier=TIERS[nm]; e=era(u['requiredTech']); base=REF[min(e,len(REF)-1)]*TF[tier-1]*more.CLASSMULT.get(nm,1.0); ty=u['unitType']
        st,rs={'Sword':(base,None),'Mounted':(base*1.05,None),'Archery':(base*0.5,base),'Scout':(base*0.55,None),'Siege':(base*0.35,base*1.15)}[ty]
        u['strength']=max(1,round(st))
        if rs: u['rangedStrength']=round(rs)
        else: u.pop('rangedStrength',None)
        pts=st+0.9*(rs or 0); k=4.9 if ty in('Archery','Siege') else 6.8
        u['cost']=max(20,int(round(pts*k/5)*5)+(15 if ty=='Siege' else 0))
    root={}
    for u in units:
        if u.get('upgradesTo'): root[u['upgradesTo']]=u['name']
    # --- weak-upgrade pass: every upgrade must be at least 15% stronger and pricier
    pts=lambda u: u['strength']+0.9*(u.get('rangedStrength') or 0)
    for r in [u for u in units if u['name'] in root.values() or u.get('upgradesTo')]:
        pass
    ub={u['name']:u for u in units}
    ups={u['name'] for u in units if u.get('upgradesTo')}
    chains=[u for u in units if u['name'] not in {x.get('upgradesTo') for x in units}]
    for r in chains:
        cur=r
        while cur.get('upgradesTo') in ub:
            nx=ub[cur['upgradesTo']]
            if pts(nx)<1.15*pts(cur):
                f=1.15*pts(cur)/pts(nx)
                nx['strength']=max(nx['strength']+1,round(nx['strength']*f))
                if nx.get('rangedStrength'): nx['rangedStrength']=max(nx['rangedStrength']+1,round(nx['rangedStrength']*f))
                k=4.9 if nx['unitType'] in('Archery','Siege') else 6.8
                nx['cost']=max(nx['cost'],cur['cost']+10,int(round(pts(nx)*k/5)*5))
            cur=nx
    # --- barbarian exclusion, scarcity limits, civilopedia
    def rootof(n):
        while n in root: n=root[n]
        return n
    tierword={1:'recruit',2:'veteran',3:'champion',4:'legend'}
    kind={'Sword':'melee fighter','Mounted':'mounted fighter','Archery':'ranged hero','Scout':'scout and skirmisher','Siege':'siege specialist'}
    for u in units:
        nm=u['name']; uq=u['uniques']
        if nm=='Street Urchin': continue
        if NB not in uq: uq.append(NB)
        t=TIERS[nm]
        if t==3: uq.append('Limited to [8] per Civilization')
        if t==4: uq.append('Limited to [4] per Civilization')
        if 'civilopediaText' not in u:
            line=rootof(nm); where=H['GATE'][t]
            txt=f'A {tierword[t]}-rank {kind[u["unitType"]]} of the {line} line. Recruited in a city with a {where}.'
            if u.get('upgradesTo'): txt+=f' Trained heroes can be upgraded into a {u["upgradesTo"]}.'
            else: txt+=' The pinnacle of its line.'
            if t>=3: txt+=f' Heroes of this rank are rare: you can only field a few at once.'
            u['civilopediaText']=[{'text':txt}]
    BT={'Hovel':'The humblest shelter. Every great story begins with a roof over your head.','Tavern':'Where heroes are found. Unlocks recruitment of rank-one heroes.','Hall of Heroes':'A great hall of banners and trophies. Unlocks veteran and champion heroes.','Grand Citadel':'A fortress-academy for legends. Unlocks the highest rank of hero.'}
    for b in blds:
        if 'civilopediaText' not in b:
            b['civilopediaText']=[{'text':BT.get(b['name'],f'A building of the rags-to-empire realm.{(" Requires a "+b["requiredBuilding"]+".") if b.get("requiredBuilding") else ""}')}]
    # --- promotion grid positions: free block outside everything the rulesets already use
    occ=set(); row0=0
    for rs in RS:
        for q in hjson.loads(rd(rs,'UnitPromotions.json')):
            if q.get('row',-1)!=-1: occ.add((q['column'],q['row'])); row0=max(row0,q['row']+1)
    roots=[q for q in promos if not q.get('prerequisites')]; deps=[q for q in promos if q.get('prerequisites')]
    pos={}
    for i,q in enumerate(roots):
        q['column']=i%8; q['row']=row0+i//8; occ.add((q['column'],q['row'])); pos[q['name']]=(q['column'],q['row'])
    rootrows=max(q['row'] for q in roots)+1
    for q in deps:
        pc,pr=pos[q['prerequisites'][0]]; r=max(rootrows,pr+1)
        while (pc,r) in occ: r+=1
        q['column']=pc; q['row']=r; occ.add((pc,r)); pos[q['name']]=(pc,r)
    # --- nation color contrast
    for n in nations: n['innerColor']=fix_colors(n['innerColor'],n['outerColor'])
