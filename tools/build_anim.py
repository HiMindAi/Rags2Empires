import sys,struct,base64,io,os,math
sys.path.insert(0,'/home/claude/tools'); import glb2tri as g
import numpy as np
from PIL import Image
K='/home/claude/shorepine/kenney/3d/'
FPS=15
# clip ids: 0 idle 1 walk 2 run 3 attack 4 die 5 attack2 6 shoot 7 cast
def sample(js,bn,anim,t):
    ov={}
    for ch in anim['channels']:
        s=anim['samplers'][ch['sampler']]; ts=g.acc(js,bn,s['input']).reshape(-1); vs=g.acc(js,bn,s['output'])
        path=ch['target']['path']; n=ch['target']['node']
        if len(ts)==1: v=vs[0]
        else:
            tt=min(max(t,ts[0]),ts[-1]); i=int(np.searchsorted(ts,tt,side='right')-1); i=min(max(i,0),len(ts)-2); f=(tt-ts[i])/max(1e-9,ts[i+1]-ts[i]); a,b=vs[i],vs[i+1]
            if path=='rotation':
                d=float(np.dot(a,b)); b2=b if d>=0 else -b; v=a*(1-f)+b2*f; v=v/np.linalg.norm(v)
            else: v=a*(1-f)+b*f
        ov.setdefault(n,{})[path]=v
    return ov
def local(n,o):
    if 'matrix' in n and not o: return g.nodemat(n)
    m=dict(n); 
    for k,v in o.items(): m[{'translation':'translation','rotation':'rotation','scale':'scale'}[k]]=list(v)
    m.pop('matrix',None); return g.nodemat(m)
def worlds(js,ov):
    W={}
    def walk(i,P):
        M=P@local(js['nodes'][i],ov.get(i,{})); W[i]=M
        for c in js['nodes'][i].get('children',[]): walk(c,M)
    for r in js['scenes'][js.get('scene',0)]['nodes']: walk(r,np.eye(4))
    return W
def build(path,clipmap,idle_from=None):
    js,bn=g.load(path); imgs={}
    def img(i):
        if i not in imgs:
            im=js['images'][i]
            if 'bufferView' in im: bv=js['bufferViews'][im['bufferView']]; b=bn[bv.get('byteOffset',0):bv.get('byteOffset',0)+bv['byteLength']]; imgs[i]=np.array(Image.open(io.BytesIO(b)).convert('RGB'))
            else: imgs[i]=np.array(Image.open(os.path.join(os.path.dirname(path),im['uri'])).convert('RGB'))
        return imgs[i]
    parts={} # node -> list of (a,b,c,col) local
    for ni,n in enumerate(js['nodes']):
        if 'mesh' not in n: continue
        skin=js['skins'][n['skin']] if 'skin' in n else None
        ibm=None
        if skin: ibm=[m.T for m in g.acc(js,bn,skin['inverseBindMatrices']).reshape(-1,4,4)]
        for p in js['meshes'][n['mesh']]['primitives']:
            at=p['attributes']; pos=g.acc(js,bn,at['POSITION']); idx=g.acc(js,bn,p['indices']).astype(int).reshape(-1) if 'indices' in p else np.arange(len(pos))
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
                            if Wt[v][q]>0: sc[J[v][q]]=sc.get(J[v][q],0)+Wt[v][q]
                    j=max(sc,key=sc.get); part=skin['joints'][j]; M=ibm[j]
                    pts=[(M@np.r_[pos[v],1])[:3] for v in tri]
                else: part=ni; pts=[pos[v] for v in tri]
                col=bc.copy()
                if tex is not None:
                    u=(uv[tri[0]]+uv[tri[1]]+uv[tri[2]])/3; h,w=tex.shape[:2]; px=tex[min(h-1,max(0,int((u[1]%1.0)*h))),min(w-1,max(0,int((u[0]%1.0)*w)))]/255.0; col=col*px
                parts.setdefault(part,[]).append((pts,col))
    pn=sorted(parts.keys()); an={a['name']:a for a in js.get('animations',[])}
    # normalisation from idle/first clip at t=0
    first=an[clipmap[0][1]] if clipmap[0][1] in an else list(an.values())[0]
    W0=worlds(js,sample(js,bn,first,0.0)); allp=[]
    for pi in pn:
        for pts,_ in parts[pi]:
            for v in pts: allp.append((W0[pi]@np.r_[v,1])[:3])
    P=np.array(allp); mn=P.min(0); mx=P.max(0); ref=(mx-mn)[1]; cx=(mn[0]+mx[0])/2; cz=(mn[2]+mx[2])/2
    N=np.eye(4); N[:3,:3]*=1/ref; N[:3,3]=[-cx/ref,-mn[1]/ref,-cz/ref]
    # fix: translation applied after scale
    N=np.array([[1/ref,0,0,-cx/ref],[0,1/ref,0,-mn[1]/ref],[0,0,1/ref,-cz/ref],[0,0,0,1]])
    out=bytearray(); clips=[c for c in clipmap if c[1] in an]
    out+=struct.pack('<BB',len(pn),len(clips))
    meta=[]
    for cid,name,loop,fps in clips:
        dur=g_dur(js,bn,an[name]); nf=max(2,int(round(dur*fps))+(0 if loop else 1)); meta.append((cid,name,loop,dur,nf))
        out+=struct.pack('<BBHB',cid,nf,int(round(dur*1000)),1 if loop else 0)
    mx_abs=0; vs=max(1e-4,max(abs(float(x)) for pi in pn for pts,_ in parts[pi] for v in pts for x in v)/6.0)
    for pi in pn:
        out+=struct.pack('<H',len(parts[pi]))
        for pts,col in parts[pi]:
            q=[int(round(float(x)/vs*4000)) for v in pts for x in v]; mx_abs=max(mx_abs,max(abs(x) for x in q)); assert mx_abs<32000,(path,mx_abs)
            out+=struct.pack('<9h',*q)+struct.pack('<BBBB',0,*[int(min(255,max(0,x*255))) for x in col[:3]])
    for cid,name,loop,dur,nf in meta:
        for f in range(nf):
            t=dur*f/nf if loop else dur*f/(nf-1)
            W=worlds(js,sample(js,bn,an[name],t))
            for pi in pn:
                M=(N@W[pi])[:3,:4].copy(); M[:,:3]*=vs; q=[int(round(float(x)*4000)) for x in M.reshape(-1)]; assert max(abs(x) for x in q)<32000,(path,name,q)
                out+=struct.pack('<12h',*q)
    hands=[]
    for nm in ('arm-right','arm-left'):
        ni=[i for i,n in enumerate(js['nodes']) if n.get('name')==nm]
        pi=[x for x in ni if x in parts]
        if not pi: hands+= [-1,0,0,0]; continue
        P=np.array([v for pts,_ in parts[pi[0]] for v in pts]); d=np.linalg.norm(P,axis=1); m=d.max(); H=P[d>m-0.04].mean(0)
        hands+=[pn.index(pi[0]),float(H[0]/vs),float(H[1]/vs),float(H[2]/vs)]
    return bytes(out),len(pn),meta,hands
def g_dur(js,bn,a):
    return max(float(g.acc(js,bn,s['input']).max()) for s in a['samplers']) or 0.1
CH=[(0,'idle',1,FPS),(8,'sit',1,FPS),(1,'walk',1,FPS),(2,'sprint',1,FPS),(3,'attack-melee-right',0,20),(4,'die',0,20),(5,'attack-melee-left',0,20),(6,'holding-right-shoot',0,20),(7,'interact-right',0,20)]
AN=[(0,'idle',1,FPS),(1,'walk',1,FPS),(2,'run',1,FPS),(3,'eat',0,20),(5,'gesture-positive',0,20)]
HO=[(0,'walk',1,FPS),(1,'walk',1,FPS),(2,'run',1,FPS)]
LIST=[('chr_orc','mini-dungeon/character-orc',CH),('chr_ghost','graveyard/character-ghost',CH),('chr_zombie','graveyard/character-zombie',CH),  ('an_polar','cube-pets/animal-polar',AN)]
if __name__=='__main__':
    extra=[]
    extra+=[('bc_'+c,'blocky-characters/character-'+c,CH) for c in 'a']+[('bc_archer','mini-forest/character-archer',CH),('bc_soldier','mini-arena/character-soldier',CH)]
    if os.path.exists('/home/claude/tools/anim_extra.py'): exec(open('/home/claude/tools/anim_extra.py').read())
    names=[];blobs=[];HANDS=[]
    for key,f,cm in LIST+extra:
        b,np_,meta,hd=build(f if f.startswith('/') else K+f+'.glb',cm); names.append(key); blobs.append(b); HANDS.append(hd); print(key,np_,'parts',len(b),'bytes',[(m[1],m[4]) for m in meta])
    import dae_anim
    D='/home/claude/dragon'; b,np_,meta,hd,dims=dae_anim.build(D,[(0,'dragon_idle.dae',1,15),(1,'dragon_walk.dae',1,15),(3,'dragon_attack.dae',0,20),(4,'dragon_die.dae',0,20)]); names.append('an_dragon'); blobs.append(b); HANDS.append(hd); print('an_dragon',np_,len(b))
    ROLES=['']*len(names)
    import build_kaykit as kk
    KD='/home/claude/kaykit-game-assets/adv/addons/kaykit_character_pack_adventures/Characters/gltf/'
    for key,f in [('kk_knight','Knight'),('kk_barb','Barbarian'),('kk_mage','Mage'),('kk_rogue','Rogue'),('kk_hood','Rogue_Hooded')]:
        bb,np_,meta,hd,roles,dims=kk.build_kk(KD+f+'.glb',kk.CK); names.append(key); blobs.append(bb); HANDS.append(hd); ROLES.append(roles); print(key,np_,len(bb),dims.round(2))
    SD='/home/claude/kaykit-game-assets/skel/addons/kaykit_character_pack_skeletons/Characters/gltf/'
    for key,f in [('sk_warrior','Skeleton_Warrior'),('sk_minion','Skeleton_Minion'),('sk_rogue','Skeleton_Rogue'),('sk_mage','Skeleton_Mage')]:
        bb,np_,meta,hd,roles,dims=kk.build_kk(SD+f+'.glb',kk.CK); names.append(key); blobs.append(bb); HANDS.append(hd); ROLES.append(roles); print(key,np_,len(bb),dims.round(2))
    allb=b''.join(struct.pack('<I',len(b))+b for b in blobs); import zlib; zb=zlib.compress(allb,9); print('zlib',len(allb),'->',len(zb)); b64=base64.b64encode(zb).decode(); ch=[b64[i:i+30000] for i in range(0,len(b64),30000)]
    j=['package com.ragsempire;','/** Animated CC0 models (Kenney kits, CC0 1.0): rigid parts + per-frame part matrices, baked by tools/build_anim.py. */','final class AnimData {','    static final String[] NAMES={'+','.join('"%s"'%n for n in names)+'};','    static final String[] B64={']
    j+=['        "%s",'%c for c in ch]; j+=['    };','    static final String[] ROLES={'+','.join('"%s"'%r for r in ROLES)+'};','    /** per model: rightPart,x,y,z,leftPart,x,y,z (arm tip in part-local space) */','    static final float[][] HANDS={'+','.join('{'+','.join(('%.4f'%x if isinstance(x,float) else str(x))+('f' if isinstance(x,float) else '') for x in h)+'}' for h in HANDS)+'};','}']
    open('/home/claude/rpg/src/com/ragsempire/AnimData.java','w').write('\n'.join(j)+'\n'); print('total',len(allb),'b64',len(b64))
