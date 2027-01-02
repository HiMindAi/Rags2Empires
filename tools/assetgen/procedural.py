import numpy as np
from PIL import Image, ImageDraw, ImageFilter
rng=np.random.default_rng(42)
def tile_blur(a,s):
    from scipy.ndimage import gaussian_filter
    return gaussian_filter(a,s,mode='wrap')
# rain: slanted streaks, wraps around
S=256; img=Image.new('L',(S*3,S*3),0); d=ImageDraw.Draw(img)
for _ in range(170):
    x=rng.integers(0,S)+S; y=rng.integers(0,S)+S; L=rng.integers(18,46); a=int(rng.integers(90,220)); w=1 if rng.random()<0.8 else 2
    for ox in (-S,0,S):
        for oy in (-S,0,S): d.line([(x+ox,y+oy),(x+ox-L*0.22,y+oy+L)],fill=a,width=w)
c=img.crop((S,S,2*S,2*S)); al=np.asarray(c)
rgba=np.dstack([np.full((S,S),235),np.full((S,S),240),np.full((S,S),250),al]).astype('uint8'); Image.fromarray(rgba,'RGBA').save('raw6/wx_rain.png')
# snow: soft dots wrap
al=np.zeros((S,S),'float32')
for _ in range(120):
    x,y=rng.integers(0,S,2); r=rng.choice([1.5,2.2,3.2,4.5],p=[.4,.3,.2,.1]); yy,xx=np.mgrid[0:S,0:S]
    dx=np.minimum(abs(xx-x),S-abs(xx-x)); dy=np.minimum(abs(yy-y),S-abs(yy-y)); al=np.maximum(al,np.clip(1.4-np.sqrt(dx*dx+dy*dy)/r,0,1)*rng.uniform(.6,1))
rgba=np.dstack([np.full((S,S),255),np.full((S,S),255),np.full((S,S),255),(al*255).astype('uint8')]).astype('uint8'); Image.fromarray(rgba,'RGBA').save('raw6/wx_snow.png')
# mist: tileable soft noise
n=sum(tile_blur(rng.random((S,S)).astype('float32'),s)*w for s,w in ((40,1.0),(18,0.6),(8,0.3)))
n=(n-n.min())/(n.max()-n.min()); n=np.clip((n-0.25)*1.6,0,1)
rgba=np.dstack([np.full((S,S),230),np.full((S,S),235),np.full((S,S),240),(n*255).astype('uint8')]).astype('uint8'); Image.fromarray(rgba,'RGBA').save('raw6/wx_mist.png')
# stars: 512x256 luminance, wrap
W,H=512,256; st=np.zeros((H,W),'float32')
for _ in range(420):
    x=rng.integers(0,W); y=rng.integers(0,H); b=rng.uniform(.25,1)**2; st[y,x]=max(st[y,x],b)
    if b>.5: st[y,(x+1)%W]=max(st[y,(x+1)%W],b*.5); st[(y+1)%H,x]=max(st[(y+1)%H,x],b*.5)
Image.fromarray((np.clip(st,0,1)*255).astype('uint8')).convert('RGB').save('raw6/sky_stars.png')
print("ok")
