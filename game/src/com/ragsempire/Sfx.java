package com.ragsempire;
import android.media.AudioFormat;
import android.media.AudioManager;
import android.media.AudioTrack;
import java.util.Random;

/** Fully procedural audio: effects are synthesized at start-up, music is generated live (modal lute + drone). No asset files. */
public class Sfx {
    public static final int HIT=0,CRIT=1,SWING=2,FOE_DIE=3,LEVEL=4,COIN=5,LOOT=6,CLICK=7,BUFF=8,ZAP=9,FALL=10,FANFARE=11,HORN=12,POTION=13,STEP_SOFT=14,STEP_HARD=15,STEP_WET=16,CANNON=17,SPLASH=18,THUNDER=19,N=20;
    static final int RATE=22050;
    static short[][] bank; static AudioTrack[] tracks; static long[] lastPlay=new long[N]; static volatile boolean started,enabled=true;
    static float stepX,stepZ,stepAcc;
    static boolean DEBUG=false; static volatile int mood; // 0 day,1 night,2 combat,3 title
    public static volatile float rainVol,windVol,townVol,nightVol,campVol,dayVol; static volatile float combatT; static Thread music; static volatile boolean running; public static volatile float volume=0.8f;

    // ---- synthesis helpers ----
    static short[] gen(float secs,Voice v){ int n=(int)(secs*RATE); short[] o=new short[n]; Random r=new Random(7); for(int i=0;i<n;i++){ float t=i/(float)RATE; float s=v.s(t,i/(float)n,r); if(s>1)s=1; if(s<-1)s=-1; o[i]=(short)(s*30000); } return o; }
    interface Voice{ float s(float t,float p,Random r); }
    static float env(float p,float a,float rel){ return p<a?p/a:(float)Math.pow(1-(p-a)/(1-a),rel); }
    static float sine(float f,float t){ return (float)Math.sin(6.2831853*f*t); }
    static float noise(Random r){ return r.nextFloat()*2-1; }

    static void build(){
        bank=new short[N][];
        bank[HIT]=gen(0.14f,(t,p,r)->env(p,0.02f,3)*(0.55f*noise(r)+0.5f*sine(150-90*p,t))*0.8f);
        bank[CRIT]=gen(0.24f,(t,p,r)->env(p,0.01f,2.5f)*(0.5f*noise(r)+0.7f*sine(210-140*p,t)+0.3f*sine(90,t))*0.9f);
        bank[SWING]=gen(0.16f,(t,p,r)->{ float e=(float)Math.sin(Math.PI*p); return e*e*noise(r)*0.35f*(0.5f+p); });
        bank[FOE_DIE]=gen(0.4f,(t,p,r)->env(p,0.01f,2)*(0.4f*noise(r)*(1-p)+0.6f*sine(130-90*p,t))*0.8f);
        bank[LEVEL]=gen(0.9f,(t,p,r)->{ float[] n={523.25f,659.25f,783.99f,1046.5f}; int k=Math.min(3,(int)(p*4)); float q=(p*4)-k; return env(q,0.02f,1.5f)*(sine(n[k],t)*0.5f+sine(n[k]*2,t)*0.15f)*0.8f; });
        bank[COIN]=gen(0.22f,(t,p,r)->{ float f=p<0.3f?1318f:1760f; return env(p<0.3f?p/0.3f:(p-0.3f)/0.7f,0.01f,3)*(sine(f,t)*0.4f+sine(f*3,t)*0.08f); });
        bank[LOOT]=gen(0.3f,(t,p,r)->env(p,0.02f,2)*(sine(660+400*p,t)*0.35f+sine(990+600*p,t)*0.2f));
        bank[CLICK]=gen(0.04f,(t,p,r)->env(p,0.05f,2)*(sine(900,t)*0.4f+noise(r)*0.1f));
        bank[BUFF]=gen(0.5f,(t,p,r)->env(p,0.2f,1.5f)*(sine(330+330*p,t)*0.3f+sine(495+495*p,t)*0.2f));
        bank[ZAP]=gen(0.35f,(t,p,r)->env(p,0.01f,2)*(noise(r)*0.5f*(float)Math.sin(t*900)+sine(1200-900*p,t)*0.3f));
        bank[FALL]=gen(0.8f,(t,p,r)->env(p,0.02f,1.5f)*(sine(200-130*p,t)*0.5f+sine(100-60*p,t)*0.4f+noise(r)*0.1f));
        bank[FANFARE]=gen(1.6f,(t,p,r)->{ float[] n={392f,392f,523.25f,659.25f,783.99f}; float[] d={0.12f,0.12f,0.2f,0.2f,0.36f}; float tt=p*1.6f,acc=0; int k=4; for(int i=0;i<5;i++){ if(tt<acc+d[i]*1.6f/1.0f*0.0f+d[i]*1.6f/1.0f){ k=i; break; } acc+=d[i]*1.6f; } float lt=tt-acc; float e=Math.min(1,lt*40)*(float)Math.exp(-lt*2.2f); float f=n[k]; return e*(sine(f,t)*0.4f+sine(f*2,t)*0.2f+sine(f*3,t)*0.1f); });
        bank[HORN]=gen(1.1f,(t,p,r)->env(p,0.15f,1.2f)*(sine(110,t)*0.4f+sine(220,t)*0.3f+sine(330,t)*0.15f)*(0.8f+0.2f*sine(6,t)));
        bank[CANNON]=gen(0.75f,(t,p,r)->env(p,0.004f,2.6f)*(noise(r)*0.7f*(1-p)+sine(85-55*p,t)*0.9f+sine(45,t)*0.4f*(1-p))*0.95f);
        bank[SPLASH]=gen(0.38f,(t,p,r)->env(p,0.06f,2.2f)*(noise(r)*0.42f*(1-0.6f*p)+sine(260-120*p,t)*0.08f));
        bank[STEP_SOFT]=gen(0.09f,(t,p,r)->env(p,0.08f,3)*(noise(r)*0.5f*(1f-0.5f*p)+sine(70,t)*0.25f)*0.32f);
        bank[STEP_HARD]=gen(0.07f,(t,p,r)->env(p,0.03f,4)*(noise(r)*0.5f+sine(210-80*p,t)*0.25f)*0.4f);
        bank[STEP_WET]=gen(0.16f,(t,p,r)->env(p,0.12f,2.2f)*(noise(r)*0.45f*(0.5f+0.5f*(float)Math.sin(p*14))+sine(120+60*p,t)*0.12f)*0.34f);
        bank[THUNDER]=gen(2.4f,(t,p,r)->{ float e=(float)(Math.exp(-p*2.2)*(p<0.04f?p/0.04f:1f)); float rum=(0.5f+0.5f*(float)Math.sin(t*23f))*noise(r); return e*(0.45f*rum+0.55f*sine(48-22*p,t)+0.25f*sine(31,t)*(1f-p)+(p<0.06f?0.5f*noise(r):0f))*0.95f; });
        bank[POTION]=gen(0.4f,(t,p,r)->env(p,0.05f,2)*(sine(300+500*p*(1+(float)Math.sin(p*20)*0.3f),t)*0.4f));
    }
    static final float[] REC_GAIN={0.9f,1f,0.45f,0.9f,0.75f,0.7f,0.6f,0.6f,0.6f,0.6f,0.7f,1f,0.9f,0.7f};
    static byte[] b64(String in){ int n=in.length(); int pad=in.endsWith("==")?2:in.endsWith("=")?1:0; byte[] o=new byte[n/4*3-pad]; int oi=0,acc=0,bits=0; for(int i=0;i<n;i++){ char c=in.charAt(i); int v=c>='A'&&c<='Z'?c-'A':c>='a'&&c<='z'?c-'a'+26:c>='0'&&c<='9'?c-'0'+52:c=='+'?62:c=='/'?63:-1; if(v<0) continue; acc=(acc<<6)|v; bits+=6; if(bits>=8){ bits-=8; if(oi<o.length) o[oi++]=(byte)((acc>>bits)&0xff); } } return o; }
    /** Replace synthesized effects with the recorded CC0 samples where available (falls back silently). */
    static void loadRecorded(){ try{ for(int i=0;i<SfxData.IDS.length;i++){ int id=SfxData.IDS[i]; StringBuilder sb=new StringBuilder(); for(String c:SfxData.B64[i]) sb.append(c); byte[] raw=b64(sb.toString()); short[] pcm=new short[raw.length/2]; float g=id<REC_GAIN.length?REC_GAIN[id]:1f; for(int k=0;k<pcm.length;k++){ int v=(short)((raw[2*k]&0xff)|(raw[2*k+1]<<8)); pcm[k]=(short)Math.max(-32767,Math.min(32767,(int)(v*g))); } if(pcm.length>100&&id<N) bank[id]=pcm; } }catch(Throwable t){ if(DEBUG) t.printStackTrace(); } }
    public static void start(){
        if(started) return; started=true;
        try{
            build(); loadRecorded(); tracks=new AudioTrack[N];
            for(int i=0;i<N;i++){ int bytes=bank[i].length*2; AudioTrack a=new AudioTrack(AudioManager.STREAM_MUSIC,RATE,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,bytes,AudioTrack.MODE_STATIC); a.write(bank[i],0,bank[i].length); tracks[i]=a; }
        }catch(Throwable t){ enabled=false; }
        running=true; music=new Thread(Sfx::musicLoop,"rags-music"); music.setDaemon(true); music.start(); Thread amb=new Thread(Sfx::ambientLoop,"rags-ambient"); amb.setDaemon(true); amb.start();
    }
    public static void stop(){ running=false; started=false; try{ if(tracks!=null) for(AudioTrack a:tracks) if(a!=null){ a.stop(); a.release(); } }catch(Throwable t){} tracks=null; }
    public static void play(int id){
        if(!enabled||!started||tracks==null||id<0||id>=N) return; long now=System.nanoTime()/1000000L; if(now-lastPlay[id]<(id==HIT||id==CRIT||id==SWING?70:120)) return; lastPlay[id]=now;
        try{ AudioTrack a=tracks[id]; a.setStereoVolume(volume,volume); a.stop(); a.reloadStaticData(); a.play(); }catch(Throwable t){ if(DEBUG) t.printStackTrace(); }
        if(id==HIT||id==CRIT||id==FOE_DIE||id==FALL) combatT=8f;
    }
    /** called every rendered frame with real elapsed seconds */
    public static void tick(Game g,float dt){
        if(combatT>0) combatT-=dt;
        if(g==null){ mood=3; return; }
        int[] q; synchronized(g){ q=g.drainSounds(); }
        for(int s:q) play(s);
        { Game.Unit a=g.active; if(a!=null&&!a.dead&&!a.down){ float dx=a.x-stepX,dz=a.z-stepZ; float d=(float)Math.sqrt(dx*dx+dz*dz); stepX=a.x; stepZ=a.z; if(d>0f&&d<3f&&!a.riding){ stepAcc+=d; if(stepAcc>=2.1f){ stepAcc=0; int tr=a.terr; play(tr==0||tr==7||tr==5||tr==12?STEP_WET:tr==6||tr==10||tr==11||tr==1?STEP_HARD:STEP_SOFT); } } else if(d>=3f) stepAcc=0; } }
        rainVol+=((g.weather.rainVol()*0.6f)-rainVol)*Math.min(1f,dt*1.5f); windVol+=((g.weather.windVol()*0.6f)-windVol)*Math.min(1f,dt*1.5f);
        { float tv=0f,cv=0f; if(g.active!=null){ World.Poi p=g.world.nearestPoi(g.active.x,g.active.z,55f); if(p!=null){ float d=p.dist(g.active.x,g.active.z); float k=Math.max(0f,1f-d/55f); if(p.type==World.T_TOWN||p.type==World.T_VILLAGE) tv=k*(p.type==World.T_TOWN?1f:0.7f); else if(p.type==World.T_CAMP) cv=k; } }
          float df0=g.dayFrac(); boolean nt=df0>0.62f||df0<0.04f; float calm=1f-Math.min(1f,rainVol*2f);
          townVol+=(tv-townVol)*Math.min(1f,dt*1.2f); campVol+=(cv-campVol)*Math.min(1f,dt*1.2f);
          nightVol+=((nt&&tv<0.3f?calm:0f)-nightVol)*Math.min(1f,dt*0.8f); dayVol+=((!nt&&tv<0.3f?calm:0f)-dayVol)*Math.min(1f,dt*0.8f); }
        float df=g.dayFrac(); boolean night=df>0.62f||df<0.04f; mood=combatT>0?2:night?1:0;
    }
    // ---- procedural music ----
    static final int[] DORIAN={0,2,3,5,7,9,10,12};
    static float lute(float f,float t,float age){ return (float)(Math.sin(6.2831853*f*t)*0.6+Math.sin(6.2831853*f*2*t)*0.25*Math.exp(-age*4)+Math.sin(6.2831853*f*3*t)*0.1*Math.exp(-age*7))*(float)Math.exp(-age*2.2); }
    public static short[] musicChunk(Random r,int[] state,int samples){ // state: [0]=sample counter,[1]=note index,[2]=melody degree,[3]=root offset
        short[] o=new short[samples]; int m=mood; float bpm=m==2?132:m==1?62:m==3?72:84; int beat=(int)(RATE*60f/bpm/2); // eighth notes
        float root=73.42f*(float)Math.pow(2,(m==1?-5:0)/12.0); // D2 (or A1 at night)
        for(int i=0;i<samples;i++){
            int c=state[0]++; int pos=c%beat; if(pos==0){ state[1]++; int step=r.nextInt(5)-2; if(m==2) step=r.nextInt(3)-1; state[2]=Math.max(0,Math.min(7,state[2]+step)); if(r.nextInt(m==1?3:5)==0) state[2]=r.nextInt(4); if(state[1]%8==0) state[3]=new int[]{0,0,-2,3,5,-4}[r.nextInt(6)]; }
            boolean play=(m==2)||(state[1]%2==0)||r.nextInt(3)==0; if(m==1&&state[1]%3!=0) play=false;
            float t=c/(float)RATE; float s=0;
            // drone fifth
            s+=0.10f*(float)Math.sin(6.2831853*root*t)+0.06f*(float)Math.sin(6.2831853*root*1.5f*t);
            if(m==3||m==1) s+=0.04f*(float)Math.sin(6.2831853*root*2*t*(1+0.002*Math.sin(t)));
            // lute note
            if(play){ float f=root*4*(float)Math.pow(2,(DORIAN[state[2]]+state[3])/12.0); float age=pos/(float)RATE; s+=0.35f*lute(f,t,age); }
            // war drum
            if(m==2&&(state[1]%2==0)&&pos<RATE/8){ float a=pos/(float)RATE; s+=0.4f*(float)(Math.sin(6.2831853*(70-200*a)*a)*Math.exp(-a*25)); }
            o[i]=(short)(Math.max(-1,Math.min(1,s))*9000);
        }
        return o;
    }
    /** ambience bed: filtered-noise rain and a slow howling wind, generated live, silent when the weather is fair */
    public static final class AmbState { double ph; float lp,lp2,lp3,hamT,hamF,hamA,nextHam=1.5f,chirpT,chirpF,chirpA,nextChirp=2f,dogT,nextDog=20f; long n; }
    /** fills one chunk of the ambience bed: rain, wind, town murmur with hammer strikes, crickets, birdsong, camp fire */
    public static void ambFill(short[] o,Random r,AmbState a,float rv,float wv,float tv,float nv,float cv,float dv){
        for(int i=0;i<o.length;i++){ float nz=noise(r); a.lp+=(nz-a.lp)*0.35f; a.lp2+=(nz-a.lp2)*0.02f; a.lp3+=(nz-a.lp3)*0.10f; a.ph+=1f/RATE; a.n++;
            float gust=0.55f+0.45f*(float)Math.sin(6.2831853*0.13*a.ph+Math.sin(a.ph*0.7)*2.0);
            float sm=rv*(0.55f*a.lp+(r.nextInt(900)==0?0.5f*noise(r):0f))+wv*gust*a.lp2*5.5f;
            if(tv>0.01f){ float mod=0.55f+0.45f*(float)Math.sin(6.2831853*0.37*a.ph+Math.sin(a.ph*1.3)*1.7); sm+=tv*mod*(a.lp3-a.lp2)*2.2f;
                a.nextHam-=1f/RATE; if(a.nextHam<=0f){ a.nextHam=1.2f+r.nextFloat()*3.5f; a.hamT=0.35f; a.hamF=r.nextBoolean()?1750f:2310f; a.hamA=0.12f+r.nextFloat()*0.1f; }
                if(a.hamT>0f){ a.hamT-=1f/RATE; float e=a.hamT/0.35f; sm+=tv*a.hamA*e*e*(float)(Math.sin(6.2831853*a.hamF*a.ph)+0.5*Math.sin(6.2831853*a.hamF*2.7*a.ph)); }
                a.nextDog-=1f/RATE; if(a.nextDog<=0f){ a.nextDog=25f+r.nextFloat()*40f; a.dogT=0.5f; } if(a.dogT>0f){ a.dogT-=1f/RATE; float ph2=a.dogT*3.2f; float gate=(ph2%1f)<0.35f?1f:0f; sm+=tv*0.10f*gate*(float)Math.sin(6.2831853*(330f+90f*(ph2%1f))*a.ph)*(0.4f+0.6f*a.dogT*2f); } }
            if(nv>0.01f){ float gate=((a.ph*2.3f)%1f)<0.55f?1f:0f; float pulse=((a.ph*21f)%1f)<0.5f?1f:0f; sm+=nv*0.05f*gate*pulse*(float)Math.sin(6.2831853*4300.0*a.ph); }
            if(dv>0.01f){ a.nextChirp-=1f/RATE; if(a.nextChirp<=0f){ a.nextChirp=1.5f+r.nextFloat()*5f; a.chirpT=0.18f; a.chirpF=2400f+r.nextFloat()*1800f; a.chirpA=0.08f+r.nextFloat()*0.05f; }
                if(a.chirpT>0f){ a.chirpT-=1f/RATE; float e=(float)Math.sin(a.chirpT/0.18f*3.1416f); sm+=dv*a.chirpA*e*(float)Math.sin(6.2831853*(a.chirpF+900f*a.chirpT)*a.ph); } }
            if(cv>0.01f){ sm+=cv*(r.nextInt(1800)==0?0.35f*noise(r):0f)+cv*0.05f*a.lp3*(0.6f+0.4f*noise(r)); }
            o[i]=(short)(Math.max(-1f,Math.min(1f,sm))*9000); } }
    static void ambientLoop(){
        AudioTrack at=null; Random r=new Random(5); AmbState st=new AmbState();
        try{
            int min=AudioTrack.getMinBufferSize(RATE,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT);
            at=new AudioTrack(AudioManager.STREAM_MUSIC,RATE,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,RATE/2),AudioTrack.MODE_STREAM); at.play();
            while(running){ float rv=rainVol,wv=windVol,tv=townVol,nv=nightVol,cv=campVol,dv=dayVol; if(rv<0.01f&&wv<0.01f&&tv<0.01f&&nv<0.01f&&cv<0.01f&&dv<0.01f){ try{ Thread.sleep(150); }catch(InterruptedException e){} continue; }
                short[] o=new short[RATE/10]; ambFill(o,r,st,rv,wv,tv,nv,cv,dv);
                float v=volume; at.setStereoVolume(v,v); at.write(o,0,o.length); }
        }catch(Throwable t){} finally{ try{ if(at!=null){ at.stop(); at.release(); } }catch(Throwable t){} }
    }
    static void musicLoop(){
        AudioTrack at=null; Random r=new Random(11); int[] st=new int[4];
        try{
            int min=AudioTrack.getMinBufferSize(RATE,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT);
            at=new AudioTrack(AudioManager.STREAM_MUSIC,RATE,AudioFormat.CHANNEL_OUT_MONO,AudioFormat.ENCODING_PCM_16BIT,Math.max(min,RATE/2),AudioTrack.MODE_STREAM); at.play();
            while(running){ short[] c=musicChunk(r,st,RATE/10); float v=volume*0.7f; at.setStereoVolume(v,v); at.write(c,0,c.length); }
        }catch(Throwable t){} finally{ try{ if(at!=null){ at.stop(); at.release(); } }catch(Throwable t){} }
    }
}
