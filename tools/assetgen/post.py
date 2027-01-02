import os
from PIL import Image, ImageEnhance, ImageOps
R='/home/claude/assets_gen/raw'; O='/home/claude/rpg/art_out'; import shutil; shutil.rmtree(O,ignore_errors=True); os.makedirs(O,exist_ok=True)
for f in sorted(os.listdir(R)):
    if f.startswith(('weapon_','slot_','item_')): continue
    n=f[:-4]; im=Image.open(f'{R}/{f}').convert('RGB')
    if n=='title_bg': im=im.resize((1280,768),Image.LANCZOS)
    elif n.startswith('panel'): im=ImageEnhance.Color(im).enhance(0.35); im=ImageEnhance.Brightness(im).enhance(0.8 if n=='panel_dark' else 1.0)
    elif n=='btn_wood':
        import numpy as np; from PIL import ImageFilter
        rng=np.random.default_rng(5); a=rng.normal(128,60,(128,384)).astype('float32'); g=Image.fromarray(np.clip(a,0,255).astype('uint8'))
        g=g.filter(ImageFilter.GaussianBlur(0.8)); big=Image.fromarray(np.clip(rng.normal(128,50,(16,48)),0,255).astype('uint8')).resize((384,128),Image.BICUBIC)
        im=Image.blend(g,big,0.45); im=ImageOps.autocontrast(im,cutoff=1).convert('RGB')
    else:
        import numpy as np
        im=im.resize((192,192),Image.LANCZOS); im=ImageEnhance.Color(im).enhance(0.70); im=ImageEnhance.Contrast(im).enhance(1.06)
        a=np.asarray(im).astype('float32'); yy,xx=np.mgrid[0:192,0:192]; d=np.sqrt(((xx-96)/96)**2+((yy-96)/96)**2); v=np.clip(1.15-0.5*d**2,0.55,1.0)[...,None]
        a=a*v; a[...,0]*=1.04; a[...,2]*=0.95; im=Image.fromarray(np.clip(a,0,255).astype('uint8'))
    im.save(f'{O}/{n}.png',optimize=True)
import numpy as np
g=Image.open('/home/claude/assets_gen/raw3/detail_a.png').convert('L').crop((64,64,320,320)); a=np.asarray(g).astype('float32')
u=np.sin(np.pi*(np.arange(256)+0.5)/256); m=np.outer(u,u)**1.2; r=np.roll(a,(128,128),(0,1)); t=a*m+r*(1-m)
t=(t-t.mean())/max(1,t.std())*34+128; Image.fromarray(np.clip(t,0,255).astype('uint8')).convert('RGB').save(O+'/detail_tex.png',optimize=True)
R4='/home/claude/assets_gen/raw4'
for f in sorted(os.listdir(R4)):
    n=f[:-4]; im=Image.open(f'{R4}/{f}').convert('RGB')
    if n.startswith('banner_'):
        im=im.resize((1024,410),Image.LANCZOS); im=ImageEnhance.Color(im).enhance(0.85)
    else:
        im=im.resize((192,192),Image.LANCZOS); im=ImageEnhance.Color(im).enhance(0.72); im=ImageEnhance.Contrast(im).enhance(1.06)
        a=np.asarray(im).astype('float32'); yy,xx=np.mgrid[0:192,0:192]; d=np.sqrt(((xx-96)/96)**2+((yy-96)/96)**2); v=np.clip(1.15-0.5*d**2,0.55,1.0)[...,None]
        im=Image.fromarray(np.clip(a*v,0,255).astype('uint8'))
    im.save(f'{O}/{n}.png',optimize=True)
R5='/home/claude/assets_gen/raw5'
def seamless(a,size=256):
    a=a.astype('float32'); n=a.shape[0]; u=np.sin(np.pi*(np.arange(n)+0.5)/n); m=np.outer(u,u)**1.2; r=np.roll(a,(n//2,n//2),(0,1)); return a*m+r*(1-m)
def norm(t,std): return np.clip((t-t.mean())/max(1,t.std())*std+128,0,255).astype('uint8')
for src,dst,std in (('bio_grass','tex_grass',30),('bio_sand','tex_sand',22),('bio_snow','tex_snow',16)):
    fp=f'{R5}/{src}.png'
    if os.path.exists(fp):
        g=Image.open(fp).convert('L').crop((64,64,320,320)); Image.fromarray(norm(seamless(np.asarray(g)),std)).convert('RGB').save(f'{O}/{dst}.png',optimize=True)
fp=f'{R5}/sky_a.png'
if os.path.exists(fp):
    g=ImageOps.autocontrast(Image.open(fp).convert('L'),cutoff=3); a=np.asarray(g).astype('float32'); wd=a.shape[1]; u=np.sin(np.pi*(np.arange(wd)+0.5)/wd)[None,:]; r=np.roll(a,wd//2,1); a=a*u+r*(1-u)
    Image.fromarray(np.clip(a,0,255).astype('uint8')).convert('RGB').save(f'{O}/sky_clouds.png',optimize=True)
for f in ('sky_stars','wx_rain','wx_snow','wx_mist'):
    Image.open(f'/home/claude/assets_gen/raw6/{f}.png').save(f'{O}/{f}.png',optimize=True)
for f in sorted(os.listdir(R5)):
    if not f.startswith('npc_'): continue
    im=Image.open(f'{R5}/{f}').convert('RGB').resize((192,192),Image.LANCZOS); im=ImageEnhance.Color(im).enhance(0.72); im=ImageEnhance.Contrast(im).enhance(1.06)
    a=np.asarray(im).astype('float32'); yy,xx=np.mgrid[0:192,0:192]; d=np.sqrt(((xx-96)/96)**2+((yy-96)/96)**2); v=np.clip(1.15-0.5*d**2,0.55,1.0)[...,None]
    Image.fromarray(np.clip(a*v,0,255).astype('uint8')).save(f'{O}/{f}',optimize=True)
P='/home/claude/assets_gen/pick'
import numpy as np
for f in sorted(os.listdir(P)):
    im=Image.open(f'{P}/{f}').convert('RGB').resize((192,192),Image.LANCZOS); im=ImageEnhance.Color(im).enhance(0.85)
    a=np.asarray(im).astype('float32'); yy,xx=np.mgrid[0:192,0:192]; d=np.sqrt(((xx-96)/96)**2+((yy-96)/96)**2); v=np.clip(1.1-0.45*d**2,0.6,1.0)[...,None]
    Image.fromarray(np.clip(a*v,0,255).astype('uint8')).save(f'{O}/{f}',optimize=True)
print(len(os.listdir(O)),'assets',sum(os.path.getsize(f'{O}/{x}') for x in os.listdir(O))//1024,'KB')
