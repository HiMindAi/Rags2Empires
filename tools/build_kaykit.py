import sys,struct,io,os
sys.path.insert(0,'/home/claude/tools')
import glb2tri as g, build_anim as b
import numpy as np
from PIL import Image
KEEP=['hips','spine','chest','upperarm.l','lowerarm.l','hand.l','upperarm.r','lowerarm.r','hand.r','head','upperleg.l','lowerleg.l','foot.l','upperleg.r','lowerleg.r','foot.r']
COLL={'wrist.l':'lowerarm.l','wrist.r':'lowerarm.r','toes.l':'foot.l','toes.r':'foot.r','root':'hips'}
def role(name):
    n=name.lower()
    if 'handslot' in n: return 9
    if n.startswith(('upperarm','lowerarm','hand')): return 2
    if n.startswith(('upperleg','lowerleg','foot')): return 0
    if n in('head',) or 'helmet' in n or 'hood' in n or 'hat' in n: return 3
    return 1
def build_kk(path,clipmap,fps_loop=15,fps_once=20,REF=2.0):
    js,bn=g.load(path); N=js['nodes']; imgs={}
    def img(i):
        if i not in imgs:
            im=js['images'][i]
            if 'bufferView' in im: bv=js['bufferViews'][im['bufferView']]; d=bn[bv.get('byteOffset',0):bv.get('byteOffset',0)+bv['byteLength']]; imgs[i]=np.array(Image.open(io.BytesIO(d)).convert('RGB'))
            else: imgs[i]=np.array(Image.open(os.path.join(os.path.dirname(path),im['uri'])).convert('RGB'))
        return imgs[i]
    par={}
    for i,n in enumerate(N):
        for c in n.get('children',[]): par[c]=i
    byname={n.get('name'):i for i,n in enumerate(N)}
    parts={}
    def addtri(key,pts,col): parts.setdefault(key,[]).append((pts,col))
    for ni,n in enumerate(N):
        if 'mesh' not in n: continue
        pn=N[par[ni]].get('name','') if ni in par else ''
        if pn.startswith('handslot'): continue
        skin=js['skins'][n['skin']] if 'skin' in n else None
        if skin:
            jn=[N[j].get('name') for j in skin['joints']]; ibm=[m.T for m in g.acc(js,bn,skin['inverseBindMatrices']).reshape(-1,4,4)]
            tgt=[]
            for nm in jn:
                t=COLL.get(nm,nm); t=t if t in KEEP else 'hips'; tgt.append(jn.index(t))
        for p in js['meshes'][n['mesh']]['primitives']:
            at=p['attributes']; pos=g.acc(js,bn,at['POSITION']); idx=g.acc(js,bn,p['indices']).astype(int).reshape(-1)
            mat=js['materials'][p['material']] if 'material' in p else {}; pb=mat.get('pbrMetallicRoughness',{}); bc=np.array(pb.get('baseColorFactor',[1,1,1,1]))[:3]
            tex=None
            if 'baseColorTexture' in pb: t=js['textures'][pb['baseColorTexture']['index']]; tex=img(t['source']); uv=g.acc(js,bn,at['TEXCOORD_0'])
            if skin: J=g.acc(js,bn,at['JOINTS_0']).astype(int); Wt=g.acc(js,bn,at['WEIGHTS_0'])
            for k in range(0,len(idx)-2,3):
                tri=idx[k:k+3]
                if skin:
                    sc={}
                    for v in tri:
                        for q in range(4):
                            if Wt[v][q]>0: tt=tgt[J[v][q]]; sc[tt]=sc.get(tt,0)+Wt[v][q]
                    j=max(sc,key=sc.get); key=skin['joints'][j]; M=ibm[j]; pts=[(M@np.r_[pos[v],1])[:3] for v in tri]
                else: key=ni; pts=[pos[v] for v in tri]
                col=bc.copy()
                if tex is not None:
                    u=(uv[tri[0]]+uv[tri[1]]+uv[tri[2]])/3; h,w=tex.shape[:2]; col=col*tex[min(h-1,max(0,int((u[1]%1.0)*h))),min(w-1,max(0,int((u[0]%1.0)*w)))]/255.0
                addtri(key,pts,col)
    slots=[byname['handslot.r'],byname['handslot.l']]
    pn_=sorted(parts.keys())+slots
    an={a['name']:a for a in js['animations']}
    clips=[c for c in clipmap if c[1] in an]
    first=an[clipmap[0][1]]; W0=b.worlds(js,b.sample(js,bn,first,0.0))
    A=np.array([(W0[k]@np.r_[v,1])[:3] for k in parts for pts,_ in parts[k] for v in pts]); mn=A.min(0); mx=A.max(0); cx=(mn[0]+mx[0])/2; cz=(mn[2]+mx[2])/2
    Nm=np.array([[1/REF,0,0,-cx/REF],[0,1/REF,0,-mn[1]/REF],[0,0,1/REF,-cz/REF],[0,0,0,1]])
    vsc=max(1.0,max(abs(float(x)) for k in parts for pts,_ in parts[k] for v in pts for x in v)/6.0)
    out=bytearray(); out+=struct.pack('<BB',len(pn_),len(clips)); meta=[]
    for cid,name,loop in clips:
        dur=b.g_dur(js,bn,an[name]); fp=fps_loop if loop else fps_once; nf=max(2,int(round(dur*fp))+(0 if loop else 1)); meta.append((cid,name,loop,dur,nf)); out+=struct.pack('<BBHB',cid,nf,int(round(dur*1000)),1 if loop else 0)
    for k in pn_:
        tl=parts.get(k,[]); out+=struct.pack('<H',len(tl))
        for pts,col in tl:
            q=[int(round(float(x)/vsc*4000)) for v in pts for x in v]; assert max(abs(x) for x in q)<32000
            out+=struct.pack('<9h',*q)+struct.pack('<BBBB',0,*[int(min(255,max(0,x*255))) for x in col[:3]])
    for cid,name,loop,dur,nf in meta:
        for f in range(nf):
            t=dur*f/nf if loop else dur*f/(nf-1); W=b.worlds(js,b.sample(js,bn,an[name],t))
            for k in pn_:
                M=(Nm@W[k])[:3,:4].copy()
                if k not in slots: M[:,:3]*=vsc
                q=[int(round(float(x)*4000)) for x in M.reshape(-1)]; assert max(abs(x) for x in q)<32000,(name,k)
                out+=struct.pack('<12h',*q)
    hands=[pn_.index(slots[0]),0,0,0,pn_.index(slots[1]),0,0,0,1,1]
    roles=''.join(str(role(N[k].get('name',''))) for k in pn_)
    return bytes(out),len(pn_),meta,hands,roles,(mx-mn)/REF
CK=[(0,'Idle',1),(1,'Walking_A',1),(2,'Running_A',1),(3,'1H_Melee_Attack_Slice_Diagonal',0),(4,'Death_A',0),(5,'1H_Melee_Attack_Chop',0),(6,'1H_Ranged_Shoot',0),(7,'Spellcast_Shoot',0),(8,'Sit_Chair_Pose',1),(9,'2H_Melee_Attack_Slice',0),(10,'Blocking',1),(11,'Hit_A',0)]
if __name__=='__main__':
    K='/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Characters/gltf/'
    r=build_kk(K+'Knight.glb',CK); print(r[1],len(r[0]),[(m[1],m[4]) for m in r[2]],r[4],r[5])
