import sys,json,glob,shutil,hashlib,zipfile,hjson,os,subprocess,re
sys.path.insert(0,'/home/claude/work'); sys.path.insert(0,'/home/claude/mytools/HackBox')
import hodge, torch
from hackbox_direct import HackBoxSession
SDK='/home/claude/appbox_home/toolchain/linux/android-sdk'; BT=SDK+'/build-tools/34.0.0'; AJ=SDK+'/platforms/android-34/android.jar'
R='/home/claude/rpg'
def sh(cmd):
    r=subprocess.run(cmd,shell=True,capture_output=True,text=True); 
    if r.returncode: print(cmd,'\n',r.stdout[-2000:],r.stderr[-3000:]); sys.exit(1)
    return r.stdout
# 1. compile game code -> dex
sh(f'rm -rf {R}/out {R}/dex && mkdir -p {R}/out {R}/dex')
sh(f'javac --release 8 -nowarn -cp {AJ} -d {R}/out {R}/src/com/ragsempire/*.java')
import shlex
classes=' '.join(shlex.quote(x) for x in glob.glob(R+'/out/com/ragsempire/*.class'))
sh(f'{BT}/d8 --release --min-api 21 --lib {AJ} --output {R}/dex {classes}')
print('dex bytes',os.path.getsize(R+'/dex/classes.dex'))
# 2. data edits + manifest edit via HackBox decode tree
assert hodge.validate(),'validation failed'
m=torch.package.PackageImporter('/home/claude/mytools/HackBox/shards/HackBox.pt').load_pickle('hackbox','module.pkl')
hb=HackBoxSession(m); hb.case('open-source','Unciv is MPL-2.0 open source; modifying my own copy for a personal project')
p=hb.stage('/home/claude/apks/unciv.apk'); r=hb.call('hack_apk_decode',path=p)
sid=[f['value']['src_id'] for f in r['digest']['facts'] if f['key']=='decoded'][0]
tree=max(glob.glob(f'/tmp/hackbox_nn_*/case/cases/nn/out/apk_src/{sid}'),key=os.path.getmtime)
for rs in hodge.RULESETS:
    for e in hodge.edits_for(rs):
        fp=os.path.join(tree,e['file']); t=open(fp,encoding='utf-8').read(); o,n=e['replace']; assert t.count(o)==e['count'],('anchor',e['file'])
        open(fp,'w',encoding='utf-8').write(t.replace(o,n))
mp=tree+'/AndroidManifest.xml'; mf=open(mp).read()
lau='''            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
'''
assert mf.count(lau)==1; mf=mf.replace(lau,'')
act='''        <activity android:name="com.ragsempire.RagsActivity" android:exported="true" android:screenOrientation="sensorLandscape" android:configChanges="keyboard|keyboardHidden|orientation|screenSize" android:launchMode="singleTask" android:theme="@android:style/Theme.NoTitleBar.Fullscreen">
            <intent-filter>
                <action android:name="android.intent.action.MAIN"/>
                <category android:name="android.intent.category.LAUNCHER"/>
            </intent-filter>
        </activity>
'''
anchor='        <activity android:configChanges="keyboard|keyboardHidden|orientation|screenSize" android:exported="true" android:launchMode="singleTask" android:name="com.unciv.app.AndroidLauncher">'
assert mf.count(anchor)==1; mf=mf.replace(anchor,act+anchor); open(mp,'w').write(mf)
import re as _re
for fp in glob.glob(tree+'/res/values*/strings.xml'):
    t=open(fp,encoding='utf-8').read(); n=_re.sub(r'(<string name="app_name">)[^<]*(</string>)',r'\1Rags to Empire\2',t)
    if n!=t: open(fp,'w',encoding='utf-8').write(n)
edits=[{'file':'res/values/strings.xml','replace':['<string name="app_name">Rags to Empire</string>','<string name="app_name">Rags to Empire</string>'],'count':1}]
b=hb.call('hack_apk_build',src_id=sid,edits=json.dumps(edits)); F={f['key']:f['value'] for f in b['digest']['facts']}
sf=F['signed']; c=max(glob.glob(f'/tmp/hackbox_nn_*/case/cases/nn/out/{sf["saved_as"]}'),key=os.path.getmtime)
print('hackbox built',sf['bytes'],F.get('verification'))
# 3. add dex, drop old signature, align, re-sign
zin=zipfile.ZipFile(c); names=zin.namelist(); n=len([x for x in names if re.fullmatch(r'classes\d*\.dex',x)]); newdex=f'classes{n+1}.dex'; print('existing dex',n,'-> adding',newdex)
tmp='/home/claude/work/stage.apk'
with zipfile.ZipFile(tmp,'w',zipfile.ZIP_DEFLATED) as zo:
    for i in zin.infolist():
        if i.filename.startswith('META-INF/') and re.search(r'\.(RSA|DSA|EC|SF)$|MANIFEST\.MF$',i.filename): continue
        data=zin.read(i.filename); 
        if i.filename=='resources.arsc' or i.filename.endswith('.so'): zo.writestr(i,data,compress_type=zipfile.ZIP_STORED)
        else: zo.writestr(i,data,compress_type=i.compress_type)
    zo.write(R+'/dex/classes.dex',newdex)
    for k in range(1,12): zo.write(f'{R}/assets/t{k}.txt',f'assets/rags/t{k}.txt')
ks='/home/claude/work/debug.keystore'
if not os.path.exists(ks): sh(f'keytool -genkeypair -keystore {ks} -storepass android -keypass android -alias debug -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Rags,O=Local" 2>&1')
out='/home/claude/apks/rags-to-empire.apk'; al='/home/claude/work/aligned.apk'
if os.path.exists(al): os.remove(al)
sh(f'{BT}/zipalign -p -f 4 {tmp} {al}')
sh(f'{BT}/apksigner sign --ks {ks} --ks-pass pass:android --key-pass pass:android --out {out} {al}')
print(sh(f'{BT}/apksigner verify --verbose {out}'))
z=zipfile.ZipFile(out); print('zip ok',z.testzip() is None,'size',os.path.getsize(out))
for rs in hodge.RULESETS:
    u=hjson.loads(z.read(f'assets/jsons/{rs}/Units.json').decode()); print(rs[-10:],'units',len(u))
print('has dex',newdex in z.namelist())
