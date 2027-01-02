#!/usr/bin/env python3
"""Rebuild the APK by swapping only the game dex inside the previous release APK.
Usage: patch_build.py <prev.apk> <out.apk> [keystore]
(build2.py is the from-scratch pipeline; this is the fast path when only game/src changed.)"""
import sys,os,re,zipfile,subprocess,glob,shlex
SDK='/home/claude/appbox_home/toolchain/linux/android-sdk'; BT=SDK+'/build-tools/34.0.0'; AJ=SDK+'/platforms/android-34/android.jar'
R='/home/claude/rpg'; prev,out=sys.argv[1],sys.argv[2]; ks=sys.argv[3] if len(sys.argv)>3 else '/home/claude/work/debug.keystore'
def sh(c):
    r=subprocess.run(c,shell=True,capture_output=True,text=True)
    if r.returncode: print(c,r.stdout[-2000:],r.stderr[-3000:]); sys.exit(1)
    return r.stdout
sh(f'rm -rf {R}/out {R}/dex && mkdir -p {R}/out {R}/dex')
sh(f'javac --release 8 -nowarn -cp {AJ} -d {R}/out {R}/src/com/ragsempire/*.java')
classes=' '.join(shlex.quote(x) for x in glob.glob(R+'/out/com/ragsempire/*.class'))
sh(f'{BT}/d8 --release --min-api 21 --lib {AJ} --output {R}/dex {classes}')
zin=zipfile.ZipFile(prev); dexes=sorted([n for n in zin.namelist() if re.fullmatch(r'classes\d*\.dex',n)],key=lambda n:int(re.sub(r'\D','',n) or 1))
game=[n for n in dexes if b'Lcom/ragsempire/Game;' in zin.read(n)]; assert len(game)==1,game; game=game[0]; print('replacing',game)
if not os.path.exists(ks): sh(f'keytool -genkeypair -keystore {ks} -storepass android -keypass android -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Rags,O=Local" 2>&1')
tmp='/home/claude/work/stage.apk'; al='/home/claude/work/aligned.apk'
with zipfile.ZipFile(tmp,'w',zipfile.ZIP_DEFLATED) as zo:
    for i in zin.infolist():
        if i.filename.startswith('assets/art/'): continue
        if i.filename.startswith('META-INF/') and re.search(r'\.(RSA|DSA|EC|SF)$|MANIFEST\.MF$',i.filename): continue
        data=zin.read(i.filename)
        if i.filename==game: data=open(R+'/dex/classes.dex','rb').read()
        if i.filename=='resources.arsc' or i.filename.endswith('.so'): zo.writestr(i,data,compress_type=zipfile.ZIP_STORED)
        else: zo.writestr(i,data,compress_type=i.compress_type)
ART=R+'/art_out'
if os.path.isdir(ART):
    with zipfile.ZipFile(tmp,'a',zipfile.ZIP_DEFLATED) as zo:
        for fn in sorted(os.listdir(ART)):
            if fn.endswith('.png'): zo.write(os.path.join(ART,fn),'assets/art/'+fn,compress_type=zipfile.ZIP_STORED)
if os.path.exists(al): os.remove(al)
sh(f'{BT}/zipalign -p -f 4 {tmp} {al}')
sh(f'{BT}/apksigner sign --ks {ks} --ks-pass pass:android --key-pass pass:android --out {out} {al}')
print(sh(f'{BT}/apksigner verify --verbose {out}')[:300]); print('size',os.path.getsize(out),'zip ok',zipfile.ZipFile(out).testzip() is None)
