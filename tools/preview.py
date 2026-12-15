import sys,numpy as np
sys.path.insert(0,'/home/claude/tools'); import glb2tri as g
from PIL import Image, ImageDraw
def render(files,out,S=220):
    W=S*len(files); im=Image.new('RGB',(W,S),(120,160,200)); d=ImageDraw.Draw(im)
    for fi,f in enumerate(files):
        t=g.tris(f); P=np.array([[v for v in tr[:3]] for tr in t]).reshape(-1,3); c=(P.min(0)+P.max(0))/2; r=np.abs(P-c).max()*1.1
        ang=0.7; ca,sa=np.cos(ang),np.sin(ang); L=np.array([0.45,0.8,0.35]); L/=np.linalg.norm(L)
        polys=[]
        for a,b,cc,col in t:
            n=np.cross(b-a,cc-a); nl=np.linalg.norm(n)
            if nl<1e-12: continue
            n/=nl; sh=0.55+0.45*max(0,n@L)
            pts=[]
            for v in (a,b,cc):
                x,y,z=v-c; x2=x*ca+z*sa; z2=-x*sa+z*ca; y2=y*0.85+z2*0.35; pts.append((fi*S+S/2+x2/r*S*0.46,S*0.6-y2/r*S*0.46,z2))
            polys.append((sum(p[2] for p in pts)/3,pts,tuple(int(min(1,max(0,x*sh))*255) for x in col)))
        polys.sort(key=lambda p:p[0])
        for _,pts,col in polys: d.polygon([(p[0],p[1]) for p in pts],fill=col)
    im.save(out)
if __name__=='__main__': render(sys.argv[2:],sys.argv[1])
