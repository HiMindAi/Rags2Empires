import struct,json,io,math
import numpy as np
from PIL import Image
CT={5120:'b',5121:'B',5122:'h',5123:'H',5125:'I',5126:'f'}
NC={'SCALAR':1,'VEC2':2,'VEC3':3,'VEC4':4,'MAT4':16}
def load(path):
    if path.endswith('.gltf'):
        import os; js=json.load(open(path)); bn=b''.join(open(os.path.join(os.path.dirname(path),b['uri']),'rb').read() for b in js['buffers'][:1]); return js,bn
    d=open(path,'rb').read(); assert d[:4]==b'glTF'
    off=12; js=None; bn=b''
    while off<len(d):
        l,t=struct.unpack('<II',d[off:off+8]); c=d[off+8:off+8+l]; off+=8+l
        if t==0x4E4F534A: js=json.loads(c)
        elif t==0x004E4942: bn=c
    return js,bn
def acc(js,bn,i):
    a=js['accessors'][i]; bv=js['bufferViews'][a['bufferView']]; n=a['count']; nc=NC[a['type']]; fmt=CT[a['componentType']]
    sz=struct.calcsize(fmt)*nc; stride=bv.get('byteStride',sz); base=bv.get('byteOffset',0)+a.get('byteOffset',0)
    if stride==sz: arr=np.frombuffer(bn,dtype=np.dtype(fmt).newbyteorder('<'),count=n*nc,offset=base).reshape(n,nc)
    else: arr=np.array([struct.unpack_from('<'+fmt*nc,bn,base+k*stride) for k in range(n)])
    return arr.astype(np.float64) if fmt=='f' else arr
def nodemat(n):
    if 'matrix' in n: return np.array(n['matrix']).reshape(4,4).T
    t=np.array(n.get('translation',[0,0,0])); q=n.get('rotation',[0,0,0,1]); s=n.get('scale',[1,1,1])
    x,y,z,w=q; R=np.array([[1-2*(y*y+z*z),2*(x*y-z*w),2*(x*z+y*w)],[2*(x*y+z*w),1-2*(x*x+z*z),2*(y*z-x*w)],[2*(x*z-y*w),2*(y*z+x*w),1-2*(x*x+y*y)]])
    M=np.eye(4); M[:3,:3]=R*np.array(s); M[:3,3]=t; return M
def tris(path):
    js,bn=load(path); imgs={}
    def img(i):
        if i not in imgs:
            im=js['images'][i]
            if 'bufferView' in im: bv=js['bufferViews'][im['bufferView']]; b=bn[bv.get('byteOffset',0):bv.get('byteOffset',0)+bv['byteLength']]; imgs[i]=np.array(Image.open(io.BytesIO(b)).convert('RGB'))
            else: import os; imgs[i]=np.array(Image.open(os.path.join(os.path.dirname(path),im['uri'])).convert('RGB'))
        return imgs[i]
    out=[]
    def walk(ni,M):
        n=js['nodes'][ni]; M=M@nodemat(n)
        if 'mesh' in n:
            for p in js['meshes'][n['mesh']]['primitives']:
                at=p['attributes']; pos=acc(js,bn,at['POSITION']); pos=(np.c_[pos,np.ones(len(pos))]@M.T)[:,:3]
                idx=acc(js,bn,p['indices']).astype(int).reshape(-1) if 'indices' in p else np.arange(len(pos))
                mat=js['materials'][p['material']] if 'material' in p else {}; pb=mat.get('pbrMetallicRoughness',{}); bc=np.array(pb.get('baseColorFactor',[1,1,1,1]))[:3]
                tex=None
                if 'baseColorTexture' in pb: t=js['textures'][pb['baseColorTexture']['index']]; tex=img(t['source']); uv=acc(js,bn,at['TEXCOORD_0'])
                for k in range(0,len(idx)-2,3):
                    a,b,c=idx[k],idx[k+1],idx[k+2]
                    col=bc.copy()
                    if tex is not None:
                        u=(uv[a]+uv[b]+uv[c])/3; h,w=tex.shape[:2]; px=tex[min(h-1,max(0,int((u[1]%1.0)*h))),min(w-1,max(0,int((u[0]%1.0)*w)))]/255.0
                        col=col*px
                    # glTF is linear-ish; approximate sRGB conversion for factor-only colors
                    out.append((pos[a],pos[b],pos[c],col))
        for c in n.get('children',[]): walk(c,M)
    sc=js['scenes'][js.get('scene',0)]
    for r in sc['nodes']: walk(r,np.eye(4))
    return out
if __name__=='__main__':
    import sys
    for f in sys.argv[1:]:
        t=tris(f); P=np.array([[v for v in tr[:3]] for tr in t]).reshape(-1,3); print(f.split('/')[-1],len(t),'tris','bbox',P.min(0).round(2),P.max(0).round(2),'col0',(t[0][3]*255).astype(int))
