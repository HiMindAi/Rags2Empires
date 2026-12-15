import sys,struct,xml.etree.ElementTree as ET,numpy as np
from PIL import Image
sys.path.insert(0,'/home/claude/tools')
def strip(root):
    for e in root.iter(): e.tag=e.tag.split('}')[-1]
    return root
def floats(e): return np.array(e.text.split(),dtype=float)
def src(root,sid):
    for s in root.iter('source'):
        if s.get('id')==sid.lstrip('#'): return s
def build(dir,clipfiles,texname='dragon.png',fps=15,yaw=0.0):
    base=strip(ET.parse(dir+'/dragon.dae').getroot())
    sk=next(base.iter('skin')); geomid=sk.get('source').lstrip('#')
    bsm=floats(sk.find('bind_shape_matrix')).reshape(4,4)
    jin=sk.find('joints'); jsrc=src(base,jin.find("input[@semantic='JOINT']").get('source')); names=jsrc.find('Name_array').text.split()
    ibm=floats(src(base,jin.find("input[@semantic='INV_BIND_MATRIX']").get('source')).find('float_array')).reshape(-1,4,4)
    vw=sk.find('vertex_weights'); wsrc=floats(src(base,vw.find("input[@semantic='WEIGHT']").get('source')).find('float_array'))
    vc=[int(x) for x in vw.find('vcount').text.split()]; vv=[int(x) for x in vw.find('v').text.split()]
    dom=[];p=0
    for c in vc:
        sc={}
        for k in range(c): j=vv[p+2*k]; w=wsrc[vv[p+2*k+1]]; sc[j]=sc.get(j,0)+w
        p+=2*c; dom.append(max(sc,key=sc.get))
    geo=next(g for g in base.iter('geometry') if g.get('id')==geomid); mesh=geo.find('mesh'); tr=mesh.find('triangles')
    ins=tr.findall('input'); stride=max(int(i.get('offset')) for i in ins)+1
    P=np.array([int(x) for x in tr.find('p').text.split()]).reshape(-1,stride)
    vtx=next(i for i in ins if i.get('semantic')=='VERTEX'); uvi=next(i for i in ins if i.get('semantic')=='TEXCOORD')
    vert=next(v for v in mesh.iter('vertices') if v.get('id')==vtx.get('source').lstrip('#')); psrc=src(base,vert.find('input').get('source')); pos=floats(psrc.find('float_array')).reshape(-1,3)
    uv=floats(src(base,uvi.get('source')).find('float_array')).reshape(-1,2)
    tex=np.array(Image.open(dir+'/'+texname).convert('RGB')); th,tw=tex.shape[:2]
    # joint tree
    nodes={}; 
    def walk(e,parent):
        for n in e.findall('node'):
            m=n.find('matrix'); M=floats(m).reshape(4,4) if m is not None else np.eye(4)
            nodes[n.get('id')]={'sid':n.get('sid') or n.get('name'),'name':n.get('name'),'M':M,'parent':parent,'joint':n.get('type')=='JOINT'}
            walk(n,n.get('id'))
    vs=next(base.iter('visual_scene')); walk(vs,None)
    bysid={v['sid']:k for k,v in nodes.items()}; byname={v['name']:k for k,v in nodes.items()}
    jid=[bysid.get(n) or byname.get(n) or ('Armature_'+n) for n in names]
    assert all(j in nodes for j in jid),[n for n,j in zip(names,jid) if j not in nodes]
    parts=[[] for _ in names]
    for t in range(len(P)//3):
        idx=P[t*3:t*3+3]; vi=[int(i[int(vtx.get('offset'))]) for i in idx]; ui=[int(i[int(uvi.get('offset'))]) for i in idx]
        j=max(set(dom[v] for v in vi),key=lambda q:[dom[v] for v in vi].count(q)); Mj=ibm[j]@bsm
        pts=[(Mj@np.r_[pos[v],1])[:3] for v in vi]; u=sum(uv[k] for k in ui)/3
        col=tex[min(th-1,max(0,int((1-(u[1]%1.0))*th))),min(tw-1,max(0,int((u[0]%1.0)*tw)))]/255.0
        parts[j].append((pts,col))
    used=[j for j in range(len(names)) if parts[j]]
    def worlds(anim):
        W={}
        def w(k):
            if k in W: return W[k]
            n=nodes[k]; M=anim.get(k,n['M']); W[k]=(w(n['parent']) if n['parent'] else np.eye(4))@M; return W[k]
        for k in nodes: w(k)
        return W
    def load_anim(f):
        r=strip(ET.parse(dir+'/'+f).getroot()); tracks={}; dur=0
        for a in r.iter('animation'):
            for ch in a.findall('channel'):
                tgt=ch.get('target').split('/')[0]; sm=next(s for s in a.findall('sampler') if s.get('id')==ch.get('source').lstrip('#'))
                tin=floats(src(r,sm.find("input[@semantic='INPUT']").get('source')).find('float_array')); out=floats(src(r,sm.find("input[@semantic='OUTPUT']").get('source')).find('float_array')).reshape(-1,4,4)
                tracks[tgt]=(tin,out); dur=max(dur,tin.max())
        return tracks,dur
    def sample(tracks,t):
        anim={}
        for k,(tin,out) in tracks.items():
            if k not in nodes: continue
            tt=min(max(t,tin[0]),tin[-1]); i=min(max(int(np.searchsorted(tin,tt,side='right')-1),0),len(tin)-2); f=(tt-tin[i])/max(1e-9,tin[i+1]-tin[i])
            A,B=out[i],out[i+1]; M=A*(1-f)+B*f
            # re-orthonormalise rotation roughly via polar-free approach: keep lerp (small steps)
            anim[k]=M
        return anim
    Y=np.array([[1,0,0,0],[0,0,1,0],[0,-1,0,0],[0,0,0,1]],float)  # Z-up -> Y-up
    c=np.cos(np.radians(yaw)); s=np.sin(np.radians(yaw)); R=np.array([[c,0,s,0],[0,1,0,0],[-s,0,c,0],[0,0,0,1]])
    first=load_anim(clipfiles[0][1]); W0=worlds(sample(first[0],0.0))
    allp=[(R@Y@W0[jid[j]]@np.r_[v,1])[:3] for j in used for pts,_ in parts[j] for v in pts]
    A=np.array(allp); mn=A.min(0); mx=A.max(0); ref=(mx-mn)[0] if False else (mx-mn)[1]; cx=(mn[0]+mx[0])/2; cz=(mn[2]+mx[2])/2
    N=np.array([[1/ref,0,0,-cx/ref],[0,1/ref,0,-mn[1]/ref],[0,0,1/ref,-cz/ref],[0,0,0,1]])
    out=bytearray(); out+=struct.pack('<BB',len(used),len(clipfiles)); meta=[]
    anims=[]
    for cid,f,loop,fp in clipfiles:
        tr_,dur=load_anim(f); nf=max(2,int(round(dur*fp))+(0 if loop else 1)); meta.append((cid,loop,dur,nf)); anims.append(tr_)
        out+=struct.pack('<BBHB',cid,nf,int(round(dur*1000)),1 if loop else 0)
    vsc=max(1.0,max(abs(float(x)) for j in used for pts,_ in parts[j] for v in pts for x in v)/6.0)
    for j in used:
        out+=struct.pack('<H',len(parts[j]))
        for pts,col in parts[j]:
            q=[int(round(float(x)/vsc*4000)) for v in pts for x in v]; assert max(abs(x) for x in q)<32000
            out+=struct.pack('<9h',*q)+struct.pack('<BBBB',0,*[int(min(255,max(0,x*255))) for x in col])
    for (cid,loop,dur,nf),tr_ in zip(meta,anims):
        for f in range(nf):
            t=dur*f/nf if loop else dur*f/(nf-1); W=worlds(sample(tr_,t))
            for j in used:
                M=(N@R@Y@W[jid[j]])[:3,:4].copy(); M[:,:3]*=vsc; q=[int(round(float(x)*4000)) for x in M.reshape(-1)]; assert max(abs(x) for x in q)<32000,(f,j)
                out+=struct.pack('<12h',*q)
    hands=[-1,0,0,0,-1,0,0,0]
    return bytes(out),len(used),meta,hands,(mx-mn)/ref
if __name__=='__main__':
    D='/home/claude/dragon'; b,n,meta,h,dims=build(D,[(0,'dragon_idle.dae',1,15),(1,'dragon_walk.dae',1,15),(3,'dragon_attack.dae',0,20),(4,'dragon_die.dae',0,20)])
    print(n,len(b),meta,dims)
