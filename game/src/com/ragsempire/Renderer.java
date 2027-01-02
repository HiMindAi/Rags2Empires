package com.ragsempire;
import android.graphics.Bitmap;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import java.nio.*;
import java.util.*;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/** OpenGL ES 2.0 renderer for the 3D open world. Simulation also ticks here (single game thread). */
public final class Renderer implements GLSurfaceView.Renderer {
    public static final class Bar { public float x,y,frac,poise=1f; public String tag; public String name; public boolean ally,boss; public int level; }
    public static final class TextP { public float x,y; public String s; public int color; }
    public static final class Mark { public float x,y; public int color; public int kind; } // minimap
    public static final class HudData { public ArrayList<Bar> bars=new ArrayList<>(); public ArrayList<TextP> texts=new ArrayList<>(); public int[] mini; public int mw,mh; public ArrayList<Mark> marks=new ArrayList<>(); public float miniCx,miniCz; public float mScale; }

    public volatile Game game; public volatile boolean titleMode=true; public volatile HudData hud=new HudData();
    public final World previewWorld=new World(777); // title background
    public volatile float panX,panZ,camPitch=0.5f,camDist=8f; public volatile boolean commandView,atlasOpen;
    private float fogK,fogR,fogG,fogB; private int prog,aPos,aCol,uMVP,uTint,uLight,uFog,uFogCol,uTex=-1,detailTex,texG,texS,texN,skyProg,skyPos,skyVbo,skyClouds,skyStars,uSkyC,uSkyS,uSkyCol,uSkyP,uSkyN,uTexG=-1,uTexS=-1,uTexN=-1; public boolean texturedShader,biomeShader; private int w=1,h=1;
    private final float[] proj=new float[16],view=new float[16],vp=new float[16],inv=new float[16],tmp=new float[16],tmp2=new float[16],model=new float[16];
    private volatile float[] invVP=new float[16];
    private long lastNs; private float camX,camY,camZ,tgtX,tgtY,tgtZ; private float title_t;
    private float miniT=0; private int[] miniBuf=new int[40*40];
    private static final class Chunk { int vbo,count,cx,cz; }
    private final HashMap<Long,Chunk> chunks=new HashMap<>();
    private Chunk cube,disc; private int unitVboCube,cubeCount,discVbo,discCount;
    private int shadowVbo;
    private Chunk beacon;

    // ---------------- GL setup ----------------
    private static int compile(int type,String src){ int s=GLES20.glCreateShader(type); GLES20.glShaderSource(s,src); GLES20.glCompileShader(s); return s; }
    /** Sky backdrop: cloud structure over the time-of-day colour, stars at night. Drawn first, never touches depth. */
    private void drawSky(float yaw,float pitch,float aspect,float k,float sr,float sg,float sb,float wxv){
        float night=Math.max(0f,Math.min(1f,(0.45f-k)*2.2f)); GLES20.glUseProgram(skyProg); GLES20.glDepthMask(false);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,skyClouds); GLES20.glUniform1i(uSkyC,0); GLES20.glActiveTexture(GLES20.GL_TEXTURE1); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,skyStars); GLES20.glUniform1i(uSkyS,1);
        GLES20.glUniform3f(uSkyCol,sr,sg,sb); GLES20.glUniform4f(uSkyP,yaw*0.32f+(float)clock*0.003f,0.5f-pitch*0.35f,aspect,0.55f+0.45f*Math.min(1f,wxv*1.3f)); GLES20.glUniform2f(uSkyN,night,0f);
        GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,skyVbo); GLES20.glVertexAttribPointer(skyPos,3,GLES20.GL_FLOAT,false,24,0); GLES20.glVertexAttribPointer(skyPos==0?1:0,3,GLES20.GL_FLOAT,false,24,12); GLES20.glEnableVertexAttribArray(skyPos);
        GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,6); GLES20.glDisableVertexAttribArray(skyPos); GLES20.glActiveTexture(GLES20.GL_TEXTURE0); GLES20.glDepthMask(true); }
    /** Link a program; returns 0 (and leaves nothing bound) when compile or link fails. */
    private static int linkProg(String vs,String fs){ int p2=GLES20.glCreateProgram(); GLES20.glAttachShader(p2,compile(GLES20.GL_VERTEX_SHADER,vs)); GLES20.glAttachShader(p2,compile(GLES20.GL_FRAGMENT_SHADER,fs)); GLES20.glLinkProgram(p2); int[] ok=new int[1]; GLES20.glGetProgramiv(p2,GLES20.GL_LINK_STATUS,ok,0); return ok[0]!=0?p2:0; }
    /** Upload a bitmap as a repeating mipmapped texture on the given unit. */
    private static int makeTex(Bitmap b,int unit){ int[] tx=new int[1]; GLES20.glGenTextures(1,tx,0); GLES20.glActiveTexture(GLES20.GL_TEXTURE0+unit); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,tx[0]);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MIN_FILTER,GLES20.GL_LINEAR_MIPMAP_LINEAR); GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_MAG_FILTER,GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_S,GLES20.GL_REPEAT); GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D,GLES20.GL_TEXTURE_WRAP_T,GLES20.GL_REPEAT);
        android.opengl.GLUtils.texImage2D(GLES20.GL_TEXTURE_2D,0,b,0); GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D); return tx[0]; }
    @Override public void onSurfaceCreated(GL10 gl,EGLConfig c){
        String vs="attribute vec3 aPos;attribute vec3 aCol;uniform mat4 uMVP;uniform vec2 uFog;varying vec3 vCol;varying float vFog;void main(){gl_Position=uMVP*vec4(aPos,1.0);vCol=aCol;vFog=clamp((gl_Position.w-uFog.x)/(uFog.y-uFog.x),0.0,1.0);}";
        String fs="precision mediump float;varying vec3 vCol;varying float vFog;uniform vec4 uTint;uniform vec3 uLight;uniform vec3 uFogCol;void main(){vec3 c=vCol*uTint.rgb*uLight;c=mix(c,uFogCol,vFog);gl_FragColor=vec4(c,uTint.a);}";
        prog=0; texturedShader=false; detailTex=0; uTex=-1; biomeShader=false; skyProg=0;
        Bitmap dt=Art.get("detail_tex"),tg=Art.get("tex_grass"),ts=Art.get("tex_sand"),tn=Art.get("tex_snow");
        String vs2="attribute vec3 aPos;attribute vec3 aCol;uniform mat4 uMVP;uniform vec2 uFog;varying vec3 vCol;varying float vFog;varying highp vec2 vUV;void main(){gl_Position=uMVP*vec4(aPos,1.0);vCol=aCol;vUV=aPos.xz*0.30+vec2(aPos.y*0.45,aPos.y*0.21);vFog=clamp((gl_Position.w-uFog.x)/(uFog.y-uFog.x),0.0,1.0);}";
        if(dt!=null&&tg!=null&&ts!=null&&tn!=null){ // biome shader: four tiling textures (rock, grass, sand, snow) picked from the vertex colour
            String fs3="precision mediump float;varying vec3 vCol;varying float vFog;varying highp vec2 vUV;uniform sampler2D uTex;uniform sampler2D uTexG;uniform sampler2D uTexS;uniform sampler2D uTexN;uniform vec4 uTint;uniform vec3 uLight;uniform vec3 uFogCol;"
                +"void main(){vec3 b=vCol;float lum=(b.r+b.g+b.b)/3.0;float wG=clamp((b.g-max(b.r,b.b)*1.02)*9.0,0.0,1.0);float wN=clamp((lum-0.70)*7.0,0.0,1.0)*(1.0-wG);float wS=clamp((min(b.r,b.g)-b.b*1.22)*5.0,0.0,1.0)*(1.0-wG)*(1.0-wN);float wR=max(0.0,1.0-wG-wN-wS);"
                +"float t=texture2D(uTex,vUV).r*wR+texture2D(uTexG,vUV).r*wG+texture2D(uTexS,vUV).r*wS+texture2D(uTexN,vUV).r*wN;vec3 c=b*uTint.rgb*uLight*(0.62+0.76*t);c=mix(c,uFogCol,vFog);gl_FragColor=vec4(c,uTint.a);}";
            try{ int p3=linkProg(vs2,fs3); if(p3!=0){ detailTex=makeTex(dt,0); texG=makeTex(tg,1); texS=makeTex(ts,2); texN=makeTex(tn,3); prog=p3; texturedShader=true; biomeShader=true; } }catch(Throwable e){ prog=0; texturedShader=false; biomeShader=false; }
        }
        if(!texturedShader&&dt!=null){ // single detail texture
            String fs2="precision mediump float;varying vec3 vCol;varying float vFog;varying highp vec2 vUV;uniform sampler2D uTex;uniform vec4 uTint;uniform vec3 uLight;uniform vec3 uFogCol;void main(){float t=texture2D(uTex,vUV).r;vec3 c=vCol*uTint.rgb*uLight*(0.62+0.76*t);c=mix(c,uFogCol,vFog);gl_FragColor=vec4(c,uTint.a);}";
            try{ int p2=linkProg(vs2,fs2); if(p2!=0){ detailTex=makeTex(dt,0); prog=p2; texturedShader=true; } }catch(Throwable e){ prog=0; texturedShader=false; }
        }
        if(!texturedShader){ prog=GLES20.glCreateProgram(); GLES20.glAttachShader(prog,compile(GLES20.GL_VERTEX_SHADER,vs)); GLES20.glAttachShader(prog,compile(GLES20.GL_FRAGMENT_SHADER,fs)); GLES20.glLinkProgram(prog); }
        Bitmap sk=Art.get("sky_clouds"),ss=Art.get("sky_stars");
        if(sk!=null&&ss!=null){ // sky backdrop: cloud structure over the time-of-day colour, plus stars at night
            String svs="attribute vec3 aPos;varying vec2 vN;void main(){vN=aPos.xy;gl_Position=vec4(aPos.xy,0.9999,1.0);}";
            String sfs="precision mediump float;varying vec2 vN;uniform sampler2D uC;uniform sampler2D uS;uniform vec3 uSky;uniform vec4 uP;uniform vec2 uNight;"
                +"void main(){vec2 uv=vec2(uP.x+vN.x*0.24*uP.z,uP.y+vN.y*0.30);float cl=smoothstep(0.12,0.90,texture2D(uC,vec2(uv.x,clamp(uv.y,0.05,0.95))).r)*uP.w;float h=clamp(vN.y*0.9+0.55,0.0,1.0);cl*=h;"
                +"vec3 cc=mix(vec3(1.0),uSky*1.25,0.30)*(1.0-0.85*uNight.x);vec3 col=mix(uSky,cc,cl*0.85);float st=texture2D(uS,uv*1.7).r*uNight.x*(1.0-cl)*h;col+=vec3(st);gl_FragColor=vec4(col,1.0);}";
            try{ int sp=linkProg(svs,sfs); if(sp!=0){ skyClouds=makeTex(sk,0); skyStars=makeTex(ss,1); skyProg=sp; skyPos=GLES20.glGetAttribLocation(sp,"aPos"); uSkyC=GLES20.glGetUniformLocation(sp,"uC"); uSkyS=GLES20.glGetUniformLocation(sp,"uS"); uSkyCol=GLES20.glGetUniformLocation(sp,"uSky"); uSkyP=GLES20.glGetUniformLocation(sp,"uP"); uSkyN=GLES20.glGetUniformLocation(sp,"uNight");
                int[] b=new int[1]; GLES20.glGenBuffers(1,b,0); skyVbo=b[0]; float[] q={-1,-1,0,0,0,0, 1,-1,0,0,0,0, 1,1,0,0,0,0, -1,-1,0,0,0,0, 1,1,0,0,0,0, -1,1,0,0,0,0}; FloatBuffer fb=ByteBuffer.allocateDirect(q.length*4).order(ByteOrder.nativeOrder()).asFloatBuffer(); fb.put(q); fb.position(0);
                GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,skyVbo); GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER,q.length*4,fb,GLES20.GL_STATIC_DRAW); } }catch(Throwable e){ skyProg=0; }
        }
        aPos=GLES20.glGetAttribLocation(prog,"aPos"); aCol=GLES20.glGetAttribLocation(prog,"aCol"); uMVP=GLES20.glGetUniformLocation(prog,"uMVP"); uTint=GLES20.glGetUniformLocation(prog,"uTint");
        uLight=GLES20.glGetUniformLocation(prog,"uLight"); uFog=GLES20.glGetUniformLocation(prog,"uFog"); uFogCol=GLES20.glGetUniformLocation(prog,"uFogCol"); if(texturedShader){ uTex=GLES20.glGetUniformLocation(prog,"uTex"); if(biomeShader){ uTexG=GLES20.glGetUniformLocation(prog,"uTexG"); uTexS=GLES20.glGetUniformLocation(prog,"uTexS"); uTexN=GLES20.glGetUniformLocation(prog,"uTexN"); } }
        GLES20.glEnable(GLES20.GL_DEPTH_TEST); GLES20.glEnable(GLES20.GL_BLEND); GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA,GLES20.GL_ONE_MINUS_SRC_ALPHA);
        chunks.clear(); builtWorld=null; buildStatic(); lastNs=System.nanoTime();
    }
    private Chunk upload(MB m){ Chunk k=new Chunk(); int[] b=new int[1]; GLES20.glGenBuffers(1,b,0); k.vbo=b[0]; FloatBuffer fb=m.buffer(); GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,k.vbo); GLES20.glBufferData(GLES20.GL_ARRAY_BUFFER,fb.capacity()*4,fb,GLES20.GL_STATIC_DRAW); k.count=m.verts(); return k; }
    private void buildStatic(){
        MB m=new MB(); // unit cube: base-centred at origin, 1x1x1, fixed face shading
        float[][] f={{0,1,3,2,0.55f},{4,6,7,5,1.0f},{0,4,5,1,0.8f},{2,3,7,6,0.75f},{0,2,6,4,0.65f},{1,5,7,3,0.7f}};
        for(float[] q:f){ float[][] P=new float[4][]; for(int i=0;i<4;i++){ int k=(int)q[i]; P[i]=new float[]{(k&1)==0?-0.5f:0.5f,(k&4)==0?0:1,(k&2)==0?-0.5f:0.5f}; } float s=q[4];
            for(int[] t:new int[][]{{0,1,2},{0,2,3}}) for(int i:t) m.vert(P[i][0],P[i][1],P[i][2],s,s,s); }
        animChunks.clear(); staticModels.clear(); cube=upload(m);
        MB d=new MB(); for(int i=0;i<20;i++){ float a0=i*6.2832f/20,a1=(i+1)*6.2832f/20; d.vert(0,0,0,1,1,1); d.vert((float)Math.cos(a0),0,(float)Math.sin(a0),1,1,1); d.vert((float)Math.cos(a1),0,(float)Math.sin(a1),1,1,1);} disc=upload(d);
    }
    @Override public void onSurfaceChanged(GL10 gl,int width,int height){ w=width;h=height; GLES20.glViewport(0,0,w,h); }

    // ---------------- chunks ----------------
    private Chunk buildChunk(World world,int cx,int cz){
        MB m=new MB(); int N=16; float cell=World.CH/(float)N; float[][] H=new float[N+1][N+1];
        for(int i=0;i<=N;i++)for(int j=0;j<=N;j++) H[i][j]=world.terrainHeight(cx*World.CH+i*cell,cz*World.CH+j*cell);
        for(int i=0;i<N;i++)for(int j=0;j<N;j++){
            float x0=cx*World.CH+i*cell,z0=cz*World.CH+j*cell,x1=x0+cell,z1=z0+cell; float h00=H[i][j],h10=H[i+1][j],h01=H[i][j+1],h11=H[i+1][j+1];
            int c1=world.terrainColor(x0+cell*0.33f,z0+cell*0.33f),c2=world.terrainColor(x0+cell*0.66f,z0+cell*0.66f);
            float sl=Math.max(Math.max(Math.abs(h10-h00),Math.abs(h01-h00)),Math.max(Math.abs(h11-h10),Math.abs(h11-h01)))/cell; if(h00>-0.2f) c1=World.slopeTint(c1,sl); if(h11>-0.2f) c2=World.slopeTint(c2,sl);
            if(h00<-0.2f&&h10<-0.2f&&h01<-0.2f) c1=0x1f4a6a; if(h11<-0.2f&&h10<-0.2f&&h01<-0.2f) c2=0x1f4a6a; // sea bed
            m.tri(x0,h00,z0,x0,h01,z1,x1,h10,z0,c1,x0,h00-20,z0); m.tri(x1,h10,z0,x0,h01,z1,x1,h11,z1,c2,x1,h10-20,z0);
        }
        for(World.Feature f:world.features(cx,cz)){ if(world.inBasin(f.x,f.z,8f)) continue; addFeature(m,f); }
        World.Poi p=world.poiNear(cx*World.CH+16,cz*World.CH+16);
        if(p!=null){ int pcx=World.floorDiv(p.x,World.CH),pcz=World.floorDiv(p.z,World.CH); if(pcx==cx&&pcz==cz) for(World.Feature f:p.feats) addFeature(m,f); }
        Chunk k=upload(m); k.cx=cx;k.cz=cz; return k;
    }
    private void addFeature(MB m,World.Feature f){
        float s=f.scale; int seed=(int)(f.x*31+f.z*17);
        { Game gm=game; if(gm!=null&&Game.harvestable(f.kind)&&gm.spent.containsKey(Game.fkey(f))){ if(f.kind==World.K_TREE||f.kind==World.K_PINE){ Models.Model st=Models.pick("stump",2,Math.abs(seed)); if(st!=null) m.model(st,f.x,f.y,f.z,f.rot,1.3f*s,1.3f*s,1.3f*s,0x5a4020,0x8a8680); else m.box(f.x,f.y,f.z,0.45f*s,0.45f*s,0.45f*s,f.rot,0x5a4020); } else if(f.kind==World.K_ROCK||f.kind==World.K_CRYSTAL||f.kind==World.K_MESA) m.box(f.x,f.y,f.z,0.5f*s,0.18f*s,0.5f*s,f.rot,0x6a6a64); return; } }
        if(drawModel(m,f,s,seed)) return;
        switch(f.kind){
        case World.K_TREE: { int cc=f.color!=0?f.color:0x2f7a30+((seed&7)<<8); int c2=f.color!=0?World.mix(f.color,0xffffff,0.18f):0x3a8a36; m.box(f.x,f.y,f.z,0.4f*s,1.7f*s,0.4f*s,f.rot,f.color!=0?0x4a3a28:0x6a4a2a); m.blob(f.x,f.y+2.5f*s,f.z,1.5f*s,1.4f*s,1.5f*s,7,seed,cc); m.blob(f.x,f.y+3.5f*s,f.z,1.0f*s,1.0f*s,1.0f*s,6,seed+1,c2); break; }
        case World.K_SHROOM: m.box(f.x,f.y,f.z,0.45f*s,1.4f*s,0.45f*s,0,0xe8e0c8); m.blob(f.x,f.y+1.6f*s,f.z,1.3f*s,0.65f*s,1.3f*s,7,seed,f.color); m.blob(f.x,f.y+1.95f*s,f.z,0.5f*s,0.2f*s,0.5f*s,5,seed+1,World.mix(f.color,0xffffff,0.5f)); break;
        case World.K_CRYSTAL: m.cone(f.x,f.y,f.z,0.7f*s,3.2f*s,5,f.rot,f.color); m.cone(f.x+0.8f*s,f.y,f.z+0.3f*s,0.45f*s,2.0f*s,5,f.rot+0.6f,World.mix(f.color,0xffffff,0.3f)); m.cone(f.x-0.6f*s,f.y,f.z-0.5f*s,0.4f*s,1.6f*s,5,f.rot+1.2f,World.mix(f.color,0x000000,0.15f)); break;
        case World.K_MESA: { float w=6f*s*0.5f; m.box(f.x,f.y,f.z,w*1.2f,2.4f*s*0.6f,w,f.rot,0xb4562c); m.box(f.x,f.y+1.4f*s*0.6f,f.z,w*1.05f,1.6f*s*0.6f,w*0.9f,f.rot,0xd8956a); m.box(f.x,f.y+2.4f*s*0.6f,f.z,w*0.9f,2.0f*s*0.6f,w*0.78f,f.rot,0x9a4a28); m.box(f.x,f.y+3.6f*s*0.6f,f.z,w*0.78f,1.4f*s*0.6f,w*0.66f,f.rot,0xc87a4a); break; }
        case World.K_PINE: { boolean snow=f.color==1; m.box(f.x,f.y,f.z,0.35f*s,1.2f*s,0.35f*s,0,0x5a3a20);
            m.cone(f.x,f.y+0.9f*s,f.z,1.5f*s,2.2f*s,7,f.rot,snow?0xcfe0d8:0x1f5a34); m.cone(f.x,f.y+2.3f*s,f.z,1.1f*s,2.0f*s,7,f.rot,snow?0xe4f0ee:0x286a3c); m.cone(f.x,f.y+3.5f*s,f.z,0.7f*s,1.8f*s,6,f.rot,snow?0xffffff:0x30784a); break; }
        case World.K_CACTUS: m.box(f.x,f.y,f.z,0.5f*s,2.2f*s,0.5f*s,0,0x4a8a3a); m.box(f.x+0.45f*s,f.y+1.0f*s,f.z,0.7f*s,0.3f*s,0.3f*s,0,0x4a8a3a); m.box(f.x+0.7f*s,f.y+1.0f*s,f.z,0.28f*s,0.9f*s,0.28f*s,0,0x4a8a3a); break;
        case World.K_ROCK: m.blob(f.x,f.y+0.4f*s,f.z,1.1f*s,0.8f*s,1.0f*s,6,seed,f.color!=0?f.color:0x8a8680); break;
        case World.K_BUSH: m.blob(f.x,f.y+0.4f,f.z,0.8f,0.6f,0.8f,6,seed,0x3f8a3a); break;
        case World.K_HOUSE: { float wd=5f*s,dp=4f*s; m.box(f.x,f.y,f.z,wd,2.6f*s,dp,f.rot,0xd8c8a0); m.cone(f.x,f.y+2.6f*s,f.z,3.6f*s,2.0f*s,4,f.rot+0.785f,f.color);
            float c=(float)Math.cos(f.rot),sn=(float)Math.sin(f.rot); m.box(f.x+sn*dp*0.5f,f.y,f.z+c*dp*0.5f,1.0f*s,1.7f*s,0.15f,f.rot,0x4a3018); break; }
        case World.K_TOWER: m.box(f.x,f.y,f.z,3.6f*s,9f*s,3.6f*s,f.rot,f.color); m.cone(f.x,f.y+9f*s,f.z,3.0f*s,3f*s,6,f.rot,0x8a3a2a); break;
        case World.K_WALL: m.box(f.x,f.y,f.z,9.5f*s,4f*s,1.4f*s,f.rot,f.color); for(int i=-2;i<=2;i++){ float c=(float)Math.cos(f.rot),sn=(float)Math.sin(f.rot); m.box(f.x+c*i*1.9f*s,f.y+4f*s,f.z-sn*i*1.9f*s,0.9f*s,0.8f*s,1.4f*s,f.rot,f.color); } break;
        case World.K_TENT: m.cone(f.x,f.y,f.z,2.2f*s,2.6f*s,4,f.rot+0.785f,f.color); break;
        case World.K_FIRE: m.box(f.x,f.y,f.z,0.9f*s,0.25f*s,0.2f,0.4f,0x4a2a10); m.box(f.x,f.y,f.z,0.9f*s,0.25f*s,0.2f,1.9f,0x4a2a10); m.cone(f.x,f.y+0.1f,f.z,0.5f*s,1.1f*s,5,0,0xff8a20); break;
        case World.K_KEEP: { float S=f.scale; m.box(f.x,f.y,f.z,9f*S,8f*S,9f*S,0,f.color); for(int i=0;i<4;i++){ float ax=(i&1)==0?-1:1,az=(i&2)==0?-1:1; m.box(f.x+ax*4.5f*S,f.y,f.z+az*4.5f*S,2.4f*S,11f*S,2.4f*S,0,f.color); m.cone(f.x+ax*4.5f*S,f.y+11f*S,f.z+az*4.5f*S,2.0f*S,2.6f*S,6,0,0x8a3a2a); }
            m.box(f.x,f.y+8f*S,f.z,6f*S,2.4f*S,6f*S,0,0x8a8680); break; }
        case World.K_PILLAR: m.box(f.x,f.y,f.z,1.2f,3.2f*s,1.2f,f.rot,f.color); m.box(f.x+0.2f,f.y+3.2f*s,f.z,1.5f,0.35f,1.5f,f.rot,f.color); break;
        case World.K_STALL: m.box(f.x,f.y,f.z,2.2f,1.0f,1.2f,f.rot,0x7a5a30); m.cone(f.x,f.y+1.8f,f.z,2.0f,1.0f,4,f.rot+0.785f,f.color); m.box(f.x-0.9f,f.y,f.z,0.15f,1.9f,0.15f,0,0x4a3018); m.box(f.x+0.9f,f.y,f.z,0.15f,1.9f,0.15f,0,0x4a3018); break;
        case World.K_CHEST: m.box(f.x,f.y,f.z,1.2f*s,0.7f*s,0.8f*s,f.rot,f.color); m.box(f.x,f.y+0.7f*s,f.z,1.2f*s,0.3f*s,0.8f*s,f.rot,0xb8902a); break;
        }
    }
    private World builtWorld;
    /** Drop every cached terrain chunk if the world changed (title preview -> new game, load, etc.). */
    void resetChunksIfWorldChanged(World world){ if(world==builtWorld) return; for(Chunk c:chunks.values()) GLES20.glDeleteBuffers(1,new int[]{c.vbo},0); chunks.clear(); builtWorld=world; }
    int chunkCount(){ return chunks.size(); }
    private void updateChunks(World world,float px,float pz){
        resetChunksIfWorldChanged(world);
        int pcx=World.floorDiv(px,World.CH),pcz=World.floorDiv(pz,World.CH); int R=commandView?6:5; int built=0;
        { Game gm=game; if(gm!=null){ int[] dq; while((dq=gm.chunkDirty.poll())!=null){ Chunk old=chunks.remove(((long)dq[0]<<32)^(dq[1]&0xffffffffL)); if(old!=null) GLES20.glDeleteBuffers(1,new int[]{old.vbo},0); } } }
        // build nearest first
        for(int ring=0;ring<=R&&built<3;ring++) for(int i=-ring;i<=ring&&built<3;i++) for(int j=-ring;j<=ring&&built<3;j++){
            if(Math.max(Math.abs(i),Math.abs(j))!=ring) continue; long key=((long)(pcx+i)<<32)^((pcz+j)&0xffffffffL);
            if(!chunks.containsKey(key)){ chunks.put(key,buildChunk(world,pcx+i,pcz+j)); built++; } }
        if(chunks.size()>(2*R+1)*(2*R+1)+30){ for(Iterator<Chunk> it=chunks.values().iterator();it.hasNext();){ Chunk c=it.next(); if(Math.abs(c.cx-pcx)>R+2||Math.abs(c.cz-pcz)>R+2){ GLES20.glDeleteBuffers(1,new int[]{c.vbo},0); it.remove(); } } }
    }

    // ---------------- drawing helpers ----------------
    private void bind(Chunk c){ GLES20.glBindBuffer(GLES20.GL_ARRAY_BUFFER,c.vbo); GLES20.glVertexAttribPointer(aPos,3,GLES20.GL_FLOAT,false,24,0); GLES20.glEnableVertexAttribArray(aPos); GLES20.glVertexAttribPointer(aCol,3,GLES20.GL_FLOAT,false,24,12); GLES20.glEnableVertexAttribArray(aCol); }
    private void draw(Chunk c,float[] m,float r,float g,float b,float a){
        Matrix.multiplyMM(tmp2,0,vp,0,m,0); GLES20.glUniformMatrix4fv(uMVP,1,false,tmp2,0); GLES20.glUniform4f(uTint,r,g,b,a); GLES20.glDrawArrays(GLES20.GL_TRIANGLES,0,c.count); }
    static int styleOf(Game.Unit u){ try{ return u.style(); }catch(Throwable t){ return 0; } }
    private void fxCube(float x,float y,float z,float s,int col,float mul,float a){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); Matrix.scaleM(model,0,s,s,s); drawTint(cube,model,col,mul,a); }
    private void drawTint(Chunk c,float[] m,int col,float mul,float a){ draw(c,m,((col>>16)&255)/255f*mul,((col>>8)&255)/255f*mul,(col&255)/255f*mul,a); }
    private final float[] base=new float[16], pm=new float[16];
    private void part(float px,float py,float pz,float rx,float sx,float sy,float sz,int col,float mul){
        System.arraycopy(base,0,pm,0,16); Matrix.translateM(pm,0,px,py,pz); if(rx!=0) Matrix.rotateM(pm,0,rx,1,0,0); Matrix.translateM(pm,0,0,-sy/2,0); Matrix.scaleM(pm,0,sx,sy,sz); drawTint(cube,pm,col,mul,1f); }
    private void crownAt(float py,float sz,boolean alt){ Chunk c=staticModel(alt?"rq_crown2":"rq_crown"); if(c==null){ partBase(0,py,0,0,0.36f,0.15f,0.36f,0xffd040,1.2f); return; }
        System.arraycopy(base,0,pm,0,16); Matrix.translateM(pm,0,0,py+0.02f,0); Matrix.scaleM(pm,0,sz,sz,sz); bind(c); drawTint(c,pm,0xffffff,1.25f,1f); bind(cube); }
    private void partBase(float px,float py,float pz,float rx,float sx,float sy,float sz,int col,float mul){ // pivot at bottom
        System.arraycopy(base,0,pm,0,16); Matrix.translateM(pm,0,px,py,pz); if(rx!=0) Matrix.rotateM(pm,0,rx,1,0,0); Matrix.scaleM(pm,0,sx,sy,sz); drawTint(cube,pm,col,mul,1f); }
    static int scale(int c,float k){ int r=(int)(((c>>16)&255)*k),g=(int)(((c>>8)&255)*k),b=(int)((c&255)*k); return (Math.min(255,r)<<16)|(Math.min(255,g)<<8)|Math.min(255,b); }

    private final java.util.HashMap<String,Chunk[]> animChunks=new java.util.HashMap<String,Chunk[]>();
    private final float[] poseBuf=new float[16*64], mm=new float[16];
    private float animYaw; private double clock; private final int[] ptint=new int[16]; private boolean usePt;
    private final java.util.HashMap<String,Chunk> staticModels=new java.util.HashMap<String,Chunk>(); private final float[] wm=new float[16],wm2=new float[16];
    private final java.util.IdentityHashMap<Game.Unit,Double> downSince=new java.util.IdentityHashMap<Game.Unit,Double>();
    private Chunk[] animParts(String key){ Chunk[] cs=animChunks.get(key); if(cs!=null) return cs; Anim.Model am=Anim.get(key); if(am==null) return null; cs=new Chunk[am.nparts];
        for(int p=0;p<am.nparts;p++){ MB m=new MB(); float[] v=am.verts[p]; float cx=0,cy=0,cz=0; int nv=v.length/3; for(int i=0;i<v.length;i+=3){ cx+=v[i]; cy+=v[i+1]; cz+=v[i+2]; } if(nv>0){ cx/=nv; cy/=nv; cz/=nv; }
            for(int t=0;t<v.length/9;t++) m.tri(v[t*9],v[t*9+1],v[t*9+2],v[t*9+3],v[t*9+4],v[t*9+5],v[t*9+6],v[t*9+7],v[t*9+8],am.rgb[p][t],cx,cy,cz);
            cs[p]=upload(m); }
        animChunks.put(key,cs); return cs; }
    private static int mixCol(int a,int b,float k){ int r=(int)(((a>>16)&255)*(1-k)+((b>>16)&255)*k),g=(int)(((a>>8)&255)*(1-k)+((b>>8)&255)*k),bl=(int)((a&255)*(1-k)+(b&255)*k); return (r<<16)|(g<<8)|bl; }
    /** Draw an animated CC0 model at the current unit transform (base). h = height in unit space. */
    private boolean drawAnim(String key,int clip,float phase,float h,float tintK,int tint,float flash,float yoff){
        Anim.Model am=Anim.get(key); if(am==null) return false; Chunk[] cs=animParts(key); if(cs==null) return false;
        if(!am.pose(clip,phase,poseBuf)){ if(!am.pose(Anim.IDLE,phase,poseBuf)) return false; }
        int col=mixCol(0xffffff,tint,tintK);
        for(int p=0;p<cs.length;p++){ int pc=usePt&&p<ptint.length?ptint[p]:col; System.arraycopy(base,0,pm,0,16); Matrix.translateM(pm,0,0,yoff,0); float yw=key.startsWith("q")?-90f:animYaw; if(yw!=0) Matrix.rotateM(pm,0,yw,0,1,0); Matrix.scaleM(pm,0,h,h,h); Matrix.multiplyMM(mm,0,pm,0,poseBuf,p*16); bind(cs[p]); drawTint(cs[p],mm,pc,flash,1f); }
        animYaw=0f; bind(cube); return true; }
    private static String foeKey(Game.Unit u){ int hv=System.identityHashCode(u)>>>4;
        String nm=u.name; if(nm!=null){
            if(("Inquisitor".equals(nm)||("Witch Hunter".equals(nm)&&(hv&1)==0))&&Anim.get("cl_cleric")!=null) return "cl_cleric";
            if("Grave-Caller".equals(nm)&&Anim.get("gy_vamp")!=null) return "gy_vamp"; }
        if(u.undead&&Anim.get("gy_skel")!=null){ int c=u.mcls(); if(c==Defs.BANDIT||c==Defs.GOBLIN||c==Defs.ORC||c==Defs.TROLL||c==Defs.BARCHER||c==Defs.DMAGE||c==Defs.WARLORD||c==Defs.GUARD_UNIT) return (hv%3==0)?"chr_zombie":"gy_skel"; }
        switch(u.mcls()){ case Defs.WOLF: return Anim.get("qa_wolf")!=null?"qa_wolf":"an_dog"; case Defs.BEAR: return "an_polar"; case Defs.SKELETON: return hv%3==0?"sk_minion":hv%3==1?"sk_warrior":"sk_rogue"; case Defs.WRAITH: return "chr_ghost"; case Defs.ORC: case Defs.GOBLIN: case Defs.TROLL: return "chr_orc";
            case Defs.GOLEM: return "chr_zombie"; case Defs.WYVERN: return "an_dragon"; case Defs.DMAGE: return "sk_mage"; case Defs.BANDIT: return (hv&1)==0?"kk_rogue":"kk_hood"; case Defs.BARCHER: return "kk_hood"; case Defs.WARLORD: return "kk_barb"; case Defs.GUARD_UNIT: return "kk_knight"; case Defs.SPIDER: return "qe_spider"; case Defs.RAT: return "qe_rat"; case Defs.WASP: return "qe_wasp"; case Defs.BULL: return "qa_bull"; case Defs.FOX: return "qa_fox"; case Defs.DEER: return "qa_deer"; case Defs.STAG: return "qa_stag"; case Defs.AUROCH: return "qa_cow"; case Defs.ALPACA: return "qa_alpaca"; case Defs.LEG0: return "qa_wolf"; case Defs.LEG0+1: return "qa_bull"; case Defs.LEG0+2: return "qe_spider"; case Defs.LEG0+3: return "qe_wasp"; case Defs.LEG0+4: return "qa_stag"; case Defs.LEG0+5: return "qa_fox"; default: return null; } }
    private boolean modelFoe(Game.Unit u,Defs.Foe f,float flash,boolean moving){
        String key=foeKey(u); if(key==null) return false; if(Anim.get(key)==null) return false; float h=1.8f,k=0.55f; int tint=f.color; boolean quad=false;
        switch(u.mcls()){ case Defs.WOLF: h=(key.startsWith("qa_")?0.95f:1.05f); k=(key.startsWith("qa_")?0.3f:0.6f); quad=true; break; case Defs.BEAR: h=1.25f; k=0.75f; quad=true; break; case Defs.SKELETON: h=1.5f; k=0f; break; case Defs.WRAITH: h=1.9f; k=0.5f; break;
            case Defs.ORC: h=1.9f; k=0.15f; break; case Defs.GOBLIN: h=1.45f; k=0.45f; break; case Defs.TROLL: h=2.1f; k=0.5f; break; case Defs.GOLEM: h=2.0f; k=0.75f; break; case Defs.WYVERN: h=2.9f; k=0.3f; break; case Defs.DMAGE: h=1.55f; k=0.35f; break; case Defs.WARLORD: h=1.95f; k=0.3f; break; case Defs.BANDIT: case Defs.BARCHER: h=1.5f; k=0.12f; break; case Defs.GUARD_UNIT: h=1.55f; k=0.2f; break; case Defs.SPIDER: h=0.9f; k=0.25f; quad=true; break; case Defs.RAT: h=0.55f; k=0.3f; quad=true; break; case Defs.WASP: h=0.8f; k=0.2f; quad=true; break; case Defs.BULL: h=1.5f; k=0.3f; quad=true; break; case Defs.FOX: h=0.7f; k=0.2f; quad=true; break; case Defs.DEER: h=1.35f; k=0.08f; quad=true; break; case Defs.STAG: h=1.5f; k=0.08f; quad=true; break; case Defs.AUROCH: h=1.3f; k=0.12f; quad=true; break; case Defs.ALPACA: h=1.3f; k=0.05f; quad=true; break;
            case Defs.LEG0: h=0.95f; k=0.55f; quad=true; break; case Defs.LEG0+1: h=1.5f; k=0.5f; quad=true; break; case Defs.LEG0+2: h=0.9f; k=0.55f; quad=true; break; case Defs.LEG0+3: h=0.8f; k=0.5f; quad=true; break; case Defs.LEG0+4: h=1.5f; k=0.6f; quad=true; break; case Defs.LEG0+5: h=0.7f; k=0.65f; quad=true; break; default: h=1.8f; k=0.6f; } if(key.equals("cl_cleric")){ k=0f; h=1.9f; } else if(key.equals("gy_vamp")){ k=0.12f; h=1.7f; } else if(key.equals("gy_skel")){ k=0.1f; h=1.65f; }
        Anim.Model am=Anim.get(key); if(am==null) return false; int clip; float ph; float seed=u.x*0.37f+u.z*0.21f;
        if(deadAge>=0){ clip=Anim.DIE; ph=deadAge/0.7f; }
        else if(u.attackAnim>0){ clip=(quad||u.mcls()==Defs.WYVERN)?Anim.ATTACK:(f.style==1?Anim.SHOOT:f.style==2?Anim.CAST:(((int)(u.x*7))&1)==0?Anim.ATTACK:Anim.ATTACK2); ph=Math.max(0f,Math.min(0.999f,1f-u.attackAnim/Game.ATK_ANIM)); }
        else if(u.stun>0f&&am.hasClip(Anim.HIT)){ clip=Anim.HIT; ph=0.55f; }
        else if(u.windT>0f&&u.stun<=0){ clip=(f.style==2||f.style==1)?Anim.CAST:Anim.ATTACK2H; if(!am.hasClip(clip)) clip=Anim.ATTACK; ph=0.08f+0.22f*Math.min(1f,1f-u.windT/(u.boss?0.95f:0.8f)); }
        else if(u.hitT>0&&u.stun<=0&&am.hasClip(Anim.HIT)){ clip=Anim.HIT; ph=1f-u.hitT/0.5f; }
        else if(moving){ clip=(quad&&(!u.prey()||u.fleeT>0f||u.target!=null))?Anim.RUN:Anim.WALK; ph=u.anim*0.159f; }
        else if(u.prey()&&((int)(clock/7+seed*3)&1)==0&&am.hasClip(Anim.SIT)){ clip=Anim.SIT; ph=(float)(clock/am.duration(Anim.SIT))+seed; }
        else { clip=Anim.IDLE; ph=(float)(clock/am.duration(Anim.IDLE))+seed; }
        float yoff=u.mcls()==Defs.WASP||u.mcls()==Defs.LEG0+3?1.1f+(float)Math.sin(clock*5+seed)*0.12f:u.mcls()==Defs.WRAITH?0.35f+(float)Math.sin(clock*1.6+seed)*0.1f:0f;
        if(!drawAnim(key,clip,ph,h,k,tint,flash,yoff)) return false;
        float wm=flash; switch(u.mcls()){
            case Defs.SKELETON: if(key.equals("sk_warrior")){ drawSlot(key,false,"sk_blade",h,yoff,0xffffff,0f,wm,1f,0f); drawSlot(key,true,"sk_shield_s",h,yoff,0xffffff,0f,wm,1f,0f); } else if(key.equals("sk_minion")){ drawSlot(key,false,"sk_axe",h,yoff,0xffffff,0f,wm,1f,0f); } else { drawSlot(key,false,"sk_blade",h,yoff,0xffffff,0f,wm,1f,0f); drawSlot(key,true,"sk_blade",h,yoff,0xffffff,0f,wm,1f,0f); } break;
            case Defs.DMAGE: drawSlot(key,false,"sk_staff",h,yoff,0xffffff,0f,wm*1.2f,1f,0f); break;
            case Defs.BANDIT: drawSlot(key,false,"k_dagger",h,yoff,0xffffff,0f,wm,1f,0f); drawSlot(key,true,"k_dagger",h,yoff,0xffffff,0f,wm,1f,0f); break;
            case Defs.BARCHER: drawSlot(key,false,"k_crossbow_1handed",h,yoff,0xffffff,0f,wm,1f,0f); break;
            case Defs.WARLORD: drawSlot(key,false,"k_axe_1handed",h,yoff,0xffd060,0.3f,wm,1.15f,0f); drawSlot(key,true,"k_shield_round_barbarian",h,yoff,0xffffff,0f,wm,1.15f,0f); break;
            case Defs.GUARD_UNIT: if(key.equals("qa_knight")) break; drawSlot(key,false,"k_sword_1handed",h,yoff,0xffffff,0f,wm,1f,0f); if(Models.get("qw_shield_heater")!=null) drawSlot(key,true,"qw_shield_heater",h,yoff,f.color,0.45f,wm,0.44f,0f); else drawSlot(key,true,"k_shield_square",h,yoff,f.color,0.4f,wm,1f,0f); break;
            case Defs.GOBLIN: drawHeld(key,false,"w_sword",0,0.5f,0.1f,h,yoff,0x90a070,0.3f,flash); break;
            case Defs.ORC: drawHeld(key,false,"w_axe",0,1.0f,0.1f,h,yoff,0xa0a0a8,0.2f,flash); break;
            case Defs.TROLL: drawHeld(key,false,"w_hammer",0,1.5f,0.1f,h,yoff,0x808088,0.3f,flash); break;
            default: break; }
        if(u.mcls()==Defs.WARLORD||(u.boss&&!Defs.isLegend(u.mcls()))) crownAt(h*1.0f+yoff,0.34f,u.boss&&u.mcls()!=Defs.WARLORD);
        return true; }
    private Chunk staticModel(String key){ Chunk c=staticModels.get(key); if(c!=null) return c; Models.Model mo=Models.get(key); if(mo==null) return null; MB m=new MB(); m.model(mo,0,0,0,0,1,1,1,0xffffff,0xffffff); c=upload(m); staticModels.put(key,c); return c; }
    /** Attach a CC0 weapon/shield model to a hand of the body drawn by the last drawAnim call (poseBuf still holds its pose). mode 0 = along the arm, 1 = upright, 2 = shield. */
    private void drawHeld(String body,boolean left,String wkey,int mode,float L,float shift,float h,float yoff,int tint,float k,float mul){
        float[] hd=Anim.HAND.get(body); Chunk c=staticModel(wkey); if(hd==null||c==null) return; int o=left?4:0; int part=(int)hd[o]; if(part<0) return; int q=part*16; float hx=hd[o+1],hy=hd[o+2],hz=hd[o+3];
        float px=poseBuf[q]*hx+poseBuf[q+4]*hy+poseBuf[q+8]*hz+poseBuf[q+12],py=poseBuf[q+1]*hx+poseBuf[q+5]*hy+poseBuf[q+9]*hz+poseBuf[q+13],pz=poseBuf[q+2]*hx+poseBuf[q+6]*hy+poseBuf[q+10]*hz+poseBuf[q+14];
        float dx=px-poseBuf[q+12],dy=py-poseBuf[q+13],dz=pz-poseBuf[q+14]; float dl=(float)Math.sqrt(dx*dx+dy*dy+dz*dz); if(dl<1e-5f){ dx=0;dy=-1;dz=0; } else { dx/=dl; dy/=dl; dz/=dl; }
        float yx,yy,yz,xx,xy,xz,zx,zy,zz;
        if(mode==2){ xx=0;xy=0;xz=-1; yx=0;yy=1;yz=0; zx=1;zy=0;zz=0; }
        else { if(mode==1){ yx=0;yy=1;yz=0; } else { yx=dx;yy=dy;yz=dz; }
            xx=yy*1-yz*0; xy=yz*0-yx*1; xz=yx*0-yy*0; /* cross(y,f) with f=(0,0,1) */ float xl=(float)Math.sqrt(xx*xx+xy*xy+xz*xz); if(xl<1e-4f){ xx=1;xy=0;xz=0; } else { xx/=xl; xy/=xl; xz/=xl; }
            zx=xy*yz-xz*yy; zy=xz*yx-xx*yz; zz=xx*yy-xy*yx; }
        Matrix.setIdentityM(wm,0); wm[0]=xx;wm[1]=xy;wm[2]=xz; wm[4]=yx;wm[5]=yy;wm[6]=yz; wm[8]=zx;wm[9]=zy;wm[10]=zz; wm[12]=px*h; wm[13]=py*h+yoff; wm[14]=pz*h;
        Matrix.multiplyMM(wm2,0,base,0,wm,0); Matrix.scaleM(wm2,0,L,L,L); if(shift!=0) Matrix.translateM(wm2,0,0,-shift,0);
        bind(c); drawTint(c,wm2,mixCol(0xffffff,tint,k),mul,1f); bind(cube); }
    /** Attach a native-scale weapon to a KayKit hand slot (pose matrix maps slot space straight to model space). */
    private void drawSlot(String body,boolean left,String wkey,float h,float yoff,int tint,float k,float mul,float scl,float shift){
        float[] hd=Anim.HAND.get(body); Chunk c=staticModel(wkey); if(hd==null||c==null||hd.length<10) return; int part=(int)hd[left?4:0]; if(part<0) return;
        System.arraycopy(base,0,pm,0,16); Matrix.translateM(pm,0,0,yoff,0); Matrix.scaleM(pm,0,h,h,h); Matrix.multiplyMM(wm2,0,pm,0,poseBuf,part*16); if(scl!=1f) Matrix.scaleM(wm2,0,scl,scl,scl); if(shift!=0) Matrix.translateM(wm2,0,0,-shift,0);
        bind(c); drawTint(c,wm2,mixCol(0xffffff,tint,k),mul,1f); bind(cube); }
    /** which animation clip a class skill plays (Charge is the sprint cycle; the others are one-shots) */
    static int skClip(int skill,int wt){ switch(skill){ case Defs.CLEAVE: case Defs.SLAM: case Defs.SMITE: return Anim.ATTACK2H; case Defs.CHARGE: return Anim.RUN; case Defs.GUARD: return Anim.BLOCK; case Defs.VOLLEY: return Anim.SHOOT; case Defs.BACKSTAB: return Anim.ATTACK2; default: return Anim.CAST; } }
    private boolean drawHeroKK(Game.Unit u,Defs.Cls c,float flash,boolean moving){
        if(Anim.get("kk_knight")==null) return false;
        Item w=u.gear[0]; int wt=w!=null?w.wtype:(c.style==1?5:c.style==2?6:c.pref); int hv=Math.abs((u.name==null?"":u.name).hashCode()+u.cls*7); boolean alt=(hv&1)==0;
        String key; switch(wt){ case 0: case 3: key=alt?"kk_knight":"kk_barb"; break; case 1: case 2: key="kk_barb"; break; case 4: key=alt?"kk_rogue":"kk_hood"; break; case 5: key=alt?"kk_hood":"kk_rogue"; break; default: key="kk_mage"; }
        Anim.Model am=Anim.get(key); if(am==null) return false; String roles=Anim.ROLE.get(key); if(roles==null) return false;
        int clip; float ph; float seed=u.x*0.37f+u.z*0.21f;
        if(deadAge>=0){ clip=Anim.DIE; ph=deadAge/0.9f; }
        else if(u.down){ Double t0=downSince.get(u); if(t0==null){ t0=clock; downSince.put(u,t0); } clip=Anim.DIE; ph=(float)((clock-t0)/0.9); }
        else { downSince.remove(u);
            if(u.celT>0f&&am.hasClip(Anim.CAST)){ clip=Anim.CAST; ph=Math.min(0.999f,1f-u.celT/1.3f); }
            else if(u.stun>0f&&am.hasClip(Anim.HIT)){ clip=Anim.HIT; ph=0.55f; }
            else if(u.blockHeld&&am.hasClip(Anim.BLOCK)){ clip=Anim.BLOCK; ph=(float)(clock/am.duration(Anim.BLOCK)); }
            else if(u.actT>0f&&u.actKind!=Game.FISH&&!u.riding){ clip=am.hasClip(Anim.ATTACK2H)?Anim.ATTACK2H:Anim.ATTACK; ph=(float)((clock*1.1)%1.0); }
            else if(u.skT>0f&&u.skId>=0){ int sc2=skClip(u.skId,wt); if(sc2==Anim.RUN){ clip=Anim.RUN; ph=u.anim*0.159f*1.3f; } else { clip=am.hasClip(sc2)?sc2:Anim.ATTACK; ph=clip==Anim.BLOCK?(float)(clock/am.duration(Anim.BLOCK)):Math.min(0.999f,1f-u.skT/Game.SK_TIME); } }
            else if(u.hitT>0f&&u.stun<=0f&&am.hasClip(Anim.HIT)){ clip=Anim.HIT; ph=Math.min(0.999f,1f-u.hitT/0.5f); }
            else if(u.attackAnim>0){ clip=wt==5?Anim.SHOOT:wt==6?Anim.CAST:(u.finT>0f||wt==3||wt==1)?Anim.ATTACK2H:((u.swingN&1)==0)?Anim.ATTACK:Anim.ATTACK2; if(!am.hasClip(clip)) clip=Anim.ATTACK; ph=0.15f+0.85f*(1f-u.attackAnim/Game.ATK_ANIM); }
            else if(u.riding){ clip=Anim.SIT; ph=0f; }
            else if(u.guard>0){ clip=Anim.BLOCK; ph=(float)(clock/am.duration(Anim.BLOCK)); }
            else if(moving){ clip=u.swim?Anim.WALK:u.mv>6.5f?Anim.RUN:Anim.WALK; ph=u.swim?(float)(clock*1.4):u.anim*0.159f; }
            else { clip=Anim.IDLE; ph=(float)(clock/am.duration(Anim.IDLE))*(u.swim?0.6f:1f)+seed; } }
        Item arm=u.gear[2]; int torso=arm!=null?arm.matColor():c.color; float tk=arm!=null?0.55f:0.18f; Relics.Look lb=arm!=null?Relics.look(arm.legend):null; if(lb!=null){ torso=lb.c; tk=lb.k; }
        int legT=u.gear[3]!=null?u.gear[3].matColor():0xffffff; float lk=u.gear[3]!=null?0.5f:0f; int helm=u.gear[1]!=null?u.gear[1].matColor():0xffffff; float hk=u.gear[1]!=null?0.4f:0f; Relics.Look lhm=u.gear[1]!=null?Relics.look(u.gear[1].legend):null; if(lhm!=null){ helm=lhm.c; hk=lhm.k; } Relics.Look lft=u.gear[3]!=null?Relics.look(u.gear[3].legend):null; if(lft!=null){ legT=lft.c; lk=lft.k; }
        for(int i=0;i<16;i++) ptint[i]=0xffffff;
        for(int p=0;p<roles.length()&&p<16;p++){ switch(roles.charAt(p)){ case '0': ptint[p]=mixCol(0xffffff,legT,lk); break; case '1': ptint[p]=mixCol(0xffffff,torso,tk); break; case '2': ptint[p]=mixCol(0xffffff,torso,tk*0.6f); break; case '3': ptint[p]=mixCol(0xffffff,helm,hk); break; default: break; } }
        float h=1.5f; usePt=true; boolean ok=drawAnim(key,clip,ph,h,0f,0xffffff,flash,0f); usePt=false; if(!ok) return false;
        int wc=w!=null?w.matColor():0xffffff; float wr=w!=null&&w.rarity>=3?1.5f:1f; float wm_=flash*wr; float wk=w!=null?0.3f:0f; boolean knightish=key.equals("kk_knight"); int rar=w!=null?w.rarity:0; int vh=Math.abs(u.name!=null?u.name.hashCode():0); Relics.Look lw=w!=null?Relics.look(w.legend):null;
        if(lw!=null&&lw.m!=null&&Models.get(lw.m)!=null){ drawSlot(key,false,lw.m,h,0f,lw.c,lw.k,flash*lw.g,lw.s,0f); if(wt==4) drawSlot(key,true,lw.m,h,0f,lw.c,lw.k,flash*lw.g,lw.s,0f); } else switch(wt){ case 5: drawSlot(key,false,"k_crossbow_1handed",h,0f,wc,wk,wm_,1f,0f); break;
            case 6: drawSlot(key,false,"k_staff",h,0f,w!=null?w.color():0xffffff,w!=null?0.5f:0f,flash*1.3f,1f,0f); break;
            case 4: { int dv=(System.identityHashCode(u)>>>5)&1; String dk=rar>=2&&Models.get("qw_dagger")!=null?(dv==0?"qw_dagger":"qw_dagger_2"):"k_dagger"; float ds=dk.startsWith("qw")?0.45f:1f; drawSlot(key,false,dk,h,0f,wc,wk*0.6f,wm_,ds,0f); drawSlot(key,true,dk,h,0f,wc,wk*0.6f,wm_,ds,0f); } break;
            case 3: if(rar>=2&&Models.get("qw_spear")!=null) drawSlot(key,false,"qw_spear",h,0f,wc,0.15f,wm_,0.32f,0f); else drawSlot(key,false,"w_spear",h,0f,wc,0.25f,wm_,2.8f,0.25f); break;
            case 1: { String ak=rar>=4?"qw_axe_double":rar>=2?((vh&1)==0?"qw_axe":"qw_axe_small"):"k_axe_1handed"; float as=ak.equals("qw_axe_double")?0.26f:ak.startsWith("qw")?0.28f:1f; if(Models.get(ak)==null){ ak="k_axe_1handed"; as=1f; } drawSlot(key,false,ak,h,0f,wc,ak.startsWith("qw")?0.15f:wk,wm_,as,0f); } break;
            case 2: { String hk2=rar>=3?"qw_hammer_double":rar>=1?"qw_hammer_small":"k_axe_1handed"; float hs=hk2.startsWith("qw")?0.3f:1f; if(Models.get(hk2)==null){ hk2="k_axe_1handed"; hs=1f; } drawSlot(key,false,hk2,h,0f,wc,hk2.startsWith("qw")?0.15f:wk,wm_,hs,0f); } break;
            default: { String sk=rar>=4?((vh&1)==0?"qw_claymore":"qw_sword_golden"):rar>=3?"qw_sword_big":rar>=2?((vh&1)==0?"qw_sword":"qw_sword_2"):"k_sword_1handed"; float ss=sk.equals("qw_claymore")||sk.equals("qw_sword_big")?0.24f:sk.startsWith("qw")?0.29f:1f; if(Models.get(sk)==null){ sk="k_sword_1handed"; ss=1f; } drawSlot(key,false,sk,h,0f,wc,sk.startsWith("qw")?0.12f:wk,wm_,ss,0f); } }
        if(wt<=3&&wt!=3||wt==3){ if(knightish){ boolean qs=rar>=2&&Models.get("qw_shield_heater")!=null; String sk2=qs?(alt?(vh%3==0?"qw_shield_round_2":"qw_shield_round"):(vh%3==0?"qw_shield_heater_2":"qw_shield_heater")):(alt?"k_shield_round":"k_shield_square"); drawSlot(key,true,sk2,h,0f,0xffffff,0f,u.guard>0?1.4f:flash,qs?0.44f:1f,0f); } else if(key.equals("kk_barb")) drawSlot(key,true,"k_shield_round_barbarian",h,0f,0xffffff,0f,u.guard>0?1.4f:flash,1f,0f); }
        return true; }
    private boolean drawHero(Game.Unit u,Defs.Cls c,float flash,boolean moving){
        if(u.kind==0&&drawHeroKK(u,c,flash,moving)) return true;
        if(Anim.get("bc_a")==null) return false;
        String key; String nm=u.name==null?"":u.name; int hv=Math.abs(nm.hashCode()+u.cls*7);
        if(u.kind==1) key="bc_soldier"; else if(u.kind==3) key="bc_a"; else if(c.style==1) key="bc_archer"; else key="bc_"+(char)('a'+hv%12);
        Anim.Model am=Anim.get(key); if(am==null) return false;
        Item w=u.gear[0]; int wt=w!=null?w.wtype:(c.style==1?5:c.style==2?6:c.pref); if(u.kind==1||u.kind==3){ wt=u.kind==3?0:(c.style==1?5:c.style==2?6:0); }
        int clip; float ph; float seed=u.x*0.37f+u.z*0.21f;
        if(deadAge>=0){ clip=Anim.DIE; ph=deadAge/0.5f; }
        else if(u.down){ Double t0=downSince.get(u); if(t0==null){ t0=clock; downSince.put(u,t0); } clip=Anim.DIE; ph=(float)((clock-t0)/0.5); }
        else { downSince.remove(u);
            if(u.celT>0f&&am.hasClip(Anim.CAST)){ clip=Anim.CAST; ph=Math.min(0.999f,1f-u.celT/1.3f); }
            else if(u.stun>0f&&am.hasClip(Anim.HIT)){ clip=Anim.HIT; ph=0.55f; }
            else if(u.blockHeld&&am.hasClip(Anim.BLOCK)){ clip=Anim.BLOCK; ph=(float)(clock/am.duration(Anim.BLOCK)); }
            else if(u.actT>0f&&u.actKind!=Game.FISH&&!u.riding){ clip=am.hasClip(Anim.ATTACK2H)?Anim.ATTACK2H:Anim.ATTACK; ph=(float)((clock*1.1)%1.0); }
            else if(u.skT>0f&&u.skId>=0){ int sc2=skClip(u.skId,wt); if(sc2==Anim.RUN){ clip=Anim.RUN; ph=u.anim*0.159f*1.3f; } else { clip=am.hasClip(sc2)?sc2:Anim.ATTACK; ph=clip==Anim.BLOCK?(float)(clock/am.duration(Anim.BLOCK)):Math.min(0.999f,1f-u.skT/Game.SK_TIME); } }
            else if(u.hitT>0f&&u.stun<=0f&&am.hasClip(Anim.HIT)){ clip=Anim.HIT; ph=Math.min(0.999f,1f-u.hitT/0.5f); }
            else if(u.attackAnim>0){ clip=wt==5?Anim.SHOOT:wt==6?Anim.CAST:((u.swingN&1)==0||wt==4)?Anim.ATTACK:Anim.ATTACK2; if(wt==3||wt==1||wt==2||u.finT>0f) clip=Anim.ATTACK; ph=0.15f+0.85f*(1f-u.attackAnim/Game.ATK_ANIM); }
            else if(u.riding){ clip=Anim.SIT; ph=0f; }
            else if(moving){ clip=u.swim?Anim.WALK:u.mv>6.5f?Anim.RUN:Anim.WALK; ph=u.swim?(float)(clock*1.4):u.anim*0.159f; }
            else { clip=Anim.IDLE; ph=(float)(clock/am.duration(Anim.IDLE))*(u.swim?0.6f:1f)+seed; } }
        Item arm=u.gear[2]; int accent=c.color; if(u.kind==1) accent=scale(c.color,0.8f); int torso=arm!=null?arm.matColor():accent; float tk=arm!=null?0.6f:(u.kind==0&&u.cls==0&&arm==null?0.15f:0.45f); if(u.kind==3){ torso=0xcfcab8; tk=0.9f; }
        int legT=u.gear[3]!=null?u.gear[3].matColor():0x6a5a48; float lk=u.gear[3]!=null?0.55f:0.25f; int helm=u.gear[1]!=null?u.gear[1].matColor():(u.kind==1?0x9098a0:0xffffff); float hk=u.gear[1]!=null||u.kind==1?0.4f:0f;
        for(int i=0;i<16;i++) ptint[i]=0xffffff;
        ptint[0]=ptint[1]=mixCol(0xffffff,legT,lk); ptint[2]=mixCol(0xffffff,torso,tk); ptint[3]=ptint[4]=mixCol(0xffffff,torso,tk*0.7f); ptint[5]=mixCol(0xffffff,helm,hk);
        if(key.equals("bc_archer")||key.equals("bc_soldier")) { ptint[0]=ptint[1]=0xffffff; ptint[3]=ptint[4]=0xffffff; ptint[5]=mixCol(0xffffff,helm,hk); ptint[2]=mixCol(0xffffff,torso,tk*0.7f); }
        float h=1.75f; usePt=true; boolean ok=drawAnim(key,clip,ph,h,0f,0xffffff,flash,0f); usePt=false; if(!ok) return false;
        int wc=w!=null?w.matColor():0xb0b4bc; float wr=w!=null&&w.rarity>=3?1.5f:1f;
        switch(wt){ case 5: drawHeld(key,true,"w_bow",1,1.05f,0.5f,h,0f,w!=null?w.color():0x9a7040,0.35f,flash*wr); break;
            case 6: drawHeld(key,false,"w_spear",1,2.1f,0.3f,h,0f,w!=null?w.color():0x9060ff,0.6f,flash*1.5f); break;
            case 3: drawHeld(key,false,"w_spear",0,2.0f,0.25f,h,0f,wc,0.25f,flash*wr); break;
            case 1: drawHeld(key,false,"w_axe",0,0.95f,0.1f,h,0f,wc,0.3f,flash*wr); break;
            case 2: drawHeld(key,false,"w_hammer",0,0.85f,0.1f,h,0f,wc,0.3f,flash*wr); break;
            case 4: drawHeld(key,false,"w_sword",0,0.45f,0.1f,h,0f,wc,0.3f,flash*wr); break;
            default: drawHeld(key,false,"w_sword",0,0.85f,0.1f,h,0f,wc,0.25f,flash*wr); }
        if(!u.down&&(u.kind==1||(u.kind==0&&u.guard>0)||(u.kind==0&&wt==0&&c.style==0))) drawHeld(key,true,u.kind==1?"w_shield":"w_shieldr",2,0.62f,0.5f,h,0f,u.kind==1?scale(c.color,0.9f):0x7a9fd8,0.5f,u.guard>0?1.5f:flash);
        return true; }
    private float deadAge=-1f;
    private void drawUnit(Game.Unit u,Game g){
        float flash=u.flash>0?1.9f:1f; float sc=1f; boolean moving=u.mv>0;
        float sw=moving?(float)Math.sin(u.anim)*38f:0f; float breath=(float)Math.sin(u.anim*0.3f+u.x)*0.01f;
        Matrix.setIdentityM(base,0); Matrix.translateM(base,0,u.x,u.y,u.z); Matrix.rotateM(base,0,(float)Math.toDegrees(u.face),0,1,0);
        if(deadAge>=0&&u.foeLike()){ float pr=Math.min(1f,deadAge/0.4f); Defs.Foe ff=u.fc(); if(ff.quad){ Matrix.rotateM(base,0,pr*85f,0,0,1); Matrix.translateM(base,0,0,pr*0.1f,0); } if(deadAge>2.6f) Matrix.translateM(base,0,0,-(deadAge-2.6f)*1.1f,0); }
        if(u.down&&(u.foeLike()||Anim.get("bc_a")==null)){ Matrix.rotateM(base,0,-88,1,0,0); Matrix.translateM(base,0,0,0.2f,0); }
        if(!u.foeLike()&&!u.down&&deadAge<0f){
            if(u.rollT>0f){ float pr=1f-u.rollT/Game.ROLL_TIME; Matrix.translateM(base,0,0,0.75f,0); Matrix.rotateM(base,0,pr*360f,1,0,0); Matrix.translateM(base,0,0,-0.75f,0); }
            else if(u.swim){ float bob=(float)Math.sin(clock*3.0+u.x)*0.06f; Matrix.translateM(base,0,0,bob,0); Matrix.rotateM(base,0,moving?58f:20f,1,0,0); Matrix.rotateM(base,0,(float)Math.sin(clock*(moving?5.0:1.6))*(moving?9f:3f),0,0,1); }
            else if(u.drinkT>0f&&!u.riding){ float pr=1f-u.drinkT/0.8f; float tip=(float)Math.sin(Math.min(1f,pr*1.25f)*Math.PI); Matrix.rotateM(base,0,-16f*tip,1,0,0); Matrix.translateM(base,0,0,0.02f*tip,0); }
            else if(u.riding&&u.attackAnim>0f){ float pr=1f-u.attackAnim/0.4f; Matrix.rotateM(base,0,(float)Math.sin(pr*Math.PI)*-38f,0,1,0); Matrix.rotateM(base,0,10f*(float)Math.sin(pr*Math.PI),1,0,0); }
            else if(u.attackAnim>0f&&!u.riding&&u.skT<=0f&&u.chgT<=0f&&u.kind!=2){ float pr=Math.max(0f,Math.min(1f,1f-u.attackAnim/Game.ATK_ANIM)); float e=(float)Math.sin(pr*Math.PI); int st=Renderer.styleOf(u);
                if(st==0){ if(u.cstep==2){ Matrix.translateM(base,0,0,0.34f*e,0); Matrix.rotateM(base,0,(40f-80f*pr)*e*1.2f,0,1,0); Matrix.rotateM(base,0,(pr<0.5f?-12f:26f)*e,1,0,0); } else { float sg=u.cstep==0?1f:-1f; Matrix.rotateM(base,0,sg*(26f-52f*pr),0,1,0); Matrix.rotateM(base,0,9f*e,1,0,0); Matrix.rotateM(base,0,sg*-5f*e,0,0,1); } }
                else if(st==1){ Matrix.rotateM(base,0,-7f*(float)Math.sin(Math.min(1f,pr*2.5f)*Math.PI),1,0,0); Matrix.translateM(base,0,0,0,-0.10f*(1f-pr)); }
                else { Matrix.translateM(base,0,0,0.10f*e,0); Matrix.rotateM(base,0,-9f*e,1,0,0); } }
            else if(u.attackAnim>0f&&u.kind==2&&u.foeLike()&&deadAge<0f){ float pr=Math.max(0f,Math.min(1f,1f-u.attackAnim/Game.ATK_ANIM)); float e=(float)Math.sin(pr*Math.PI); Matrix.rotateM(base,0,14f*e,1,0,0); Matrix.translateM(base,0,0,0,0.25f*(1f-pr)); }
            else if(u.recT>0f&&!u.riding){ float k=u.recT/0.22f; Matrix.translateM(base,0,0,-0.2f*k,0); Matrix.rotateM(base,0,16f*k,1,0,0); }
            else if(u.exitT>0f&&!u.riding){ float k=u.exitT/0.6f; Matrix.rotateM(base,0,26f*k,1,0,0); Matrix.translateM(base,0,0,-0.12f*k,0); }
            else if(u.celT>0f&&!u.riding){ float pr=1f-u.celT/1.3f; float hop=(float)Math.abs(Math.sin(pr*Math.PI*3.0))*0.32f*(1f-pr*0.5f); Matrix.translateM(base,0,0,hop,0); Matrix.rotateM(base,0,(float)Math.sin(pr*Math.PI*6.0)*8f,0,0,1); }
            else if(u.actT>0f&&!u.riding){ float sq=u.actKind==Game.FISH?0.04f:0.2f; Matrix.translateM(base,0,0,-sq,0); Matrix.rotateM(base,0,u.actKind==Game.FISH?6f:18f,1,0,0); }
            else if(u.sneak&&!u.riding){ Matrix.translateM(base,0,0,-0.24f,0); Matrix.rotateM(base,0,20f,1,0,0); }
            else if(moving&&u.mv>6.5f&&!u.riding){ Matrix.rotateM(base,0,11f,1,0,0); }
            else if(u.riding&&moving&&u.mv>6.5f){ Matrix.rotateM(base,0,8f,1,0,0); }
            else if(u.windT>0f&&!u.riding){ Matrix.rotateM(base,0,-14f,1,0,0); Matrix.translateM(base,0,0,-0.1f,0); } }
        if(u.enterT>0f&&u.swim&&deadAge<0f){ float k=u.enterT/0.45f; Matrix.translateM(base,0,0,-0.35f*k,0); Matrix.rotateM(base,0,-18f*k,1,0,0); }
        if(u.stun>0f&&!u.down&&deadAge<0f){ Matrix.rotateM(base,0,(float)Math.sin(clock*7.0+u.x)*8f,0,0,1); Matrix.rotateM(base,0,6f,1,0,0); }
        else if(!moving&&u.attackAnim<=0f&&u.windT<=0f&&!u.down&&!u.riding&&!u.swim&&u.chgT<=0f&&deadAge<0f&&!u.foeLike()&&u.celT<=0f&&u.actT<=0f&&!u.sneak){ Matrix.rotateM(base,0,(float)(Math.sin(clock*0.37+u.x*1.7)*Math.max(0.0,Math.sin(clock*0.11+u.z))*14.0),0,1,0); }
        int skin=0xe0b890;
        if(u.foeLike()){ Defs.Foe f=u.fc(); sc=f.scale*(u.boss?1.35f:1f); Matrix.scaleM(base,0,sc,sc,sc); int col=f.color; if(u.undead) col=((((col>>16&255)+0x50)/2)<<16)|((((col>>8&255)+0xb0)/2)<<8)|(((col&255)+0x70)/2); int dark=scale(col,0.6f);
            if(modelFoe(u,f,flash,moving)){}
            else if(f.quad){ float leg=moving?sw*0.8f:0; partBase(0,0.55f,0,0,0.55f,0.5f,1.3f,col,flash);
                part(0.2f,0.55f,0.45f,leg,0.18f,0.55f,0.2f,dark,flash); part(-0.2f,0.55f,0.45f,-leg,0.18f,0.55f,0.2f,dark,flash); part(0.2f,0.55f,-0.45f,-leg,0.18f,0.55f,0.2f,dark,flash); part(-0.2f,0.55f,-0.45f,leg,0.18f,0.55f,0.2f,dark,flash);
                partBase(0,0.75f,0.85f,0,0.42f,0.4f,0.5f,scale(col,1.1f),flash); partBase(0,1.0f,0.95f,0,0.16f,0.15f,0.2f,0x202020,flash); partBase(0,0.85f,-0.75f,-25,0.12f,0.12f,0.6f,dark,flash);
                if(f.hp>=300){ part(0.5f,1.05f,0.1f,0,0.12f,0.9f,1.6f,scale(col,0.8f),flash); part(-0.5f,1.05f,0.1f,0,0.12f,0.9f,1.6f,scale(col,0.8f),flash); } }
            else { part(0.14f,0.7f,0,sw,0.22f,0.7f,0.25f,dark,flash); part(-0.14f,0.7f,0,-sw,0.22f,0.7f,0.25f,dark,flash);
                partBase(0,0.7f+breath,0,0,0.58f,0.65f,0.32f,col,flash); partBase(0,1.35f,0,0,0.34f,0.34f,0.34f,f.color==0xe8e4d0||f.color==0x7090c0?col:scale(col,1.1f),flash);
                float atk=u.attackAnim>0?(float)Math.sin((1-u.attackAnim/Game.ATK_ANIM)*3.14f)*(-110):0; part(0.38f,1.33f,0,atk-15+(moving?-sw:0),0.17f,0.6f,0.17f,col,flash); part(-0.38f,1.33f,0,moving?sw:0,0.17f,0.6f,0.17f,col,flash);
                if(f.style==1) part(-0.4f,0.9f,0.3f,-10,0.05f,1.0f,0.05f,0x6a4a2a,1f);
                else if(f.style==2) { partBase(0.42f,0.4f,0.2f,0,0.06f,1.7f,0.06f,0x6a4a2a,1f); partBase(0.42f,2.0f,0.2f,0,0.2f,0.2f,0.2f,0xc080ff,1.6f); }
                else { System.arraycopy(base,0,pm,0,16); Matrix.translateM(pm,0,0.42f,0.75f,0.35f); Matrix.rotateM(pm,0,atk-15,1,0,0); Matrix.rotateM(pm,0,90,1,0,0); Matrix.scaleM(pm,0,0.08f,u.mcls()==Defs.TROLL?1.5f:u.mcls()==Defs.GOLEM?0.6f:0.9f,0.08f); drawTint(cube,pm,0xb0b4bc,1f,1f); }
                if(u.mcls()==Defs.WARLORD||u.boss) crownAt(1.65f,0.34f,u.boss&&u.mcls()!=Defs.WARLORD);
                if(u.mcls()==Defs.GOBLIN||u.mcls()==Defs.ORC||u.mcls()==Defs.TROLL||u.mcls()==Defs.GOLEM) { partBase(0,1.35f,0.17f,0,0.1f,0.08f,0.05f,0xff3020,1.8f); } } }
        else {
            animYaw=(u.kind==0&&u.riding&&!u.down)?90f:0f;
            if(u.kind==0&&u.riding&&!u.down&&drawAnim(Anim.get("qa_horse")!=null?"qa_horse":"an_horse",moving?Anim.RUN:Anim.IDLE,moving?u.anim*0.159f:0f,2.0f,Anim.get("qa_horse")!=null?0.45f:0.85f,u.mount>=3?0x303036:u.mount==2?0x8a5a36:0xd0a070,flash,0f)){ Matrix.translateM(base,0,0,1.2f,0); }
            else if(u.kind==0&&u.riding&&!u.down){ int hc=u.mount>=3?0x26262c:u.mount==2?0x6a4226:0x9a6a3a; float lg=moving?sw*0.9f:0; part(0.2f,0.85f,0.5f,lg,0.16f,0.85f,0.18f,scale(hc,0.7f),flash); part(-0.2f,0.85f,0.5f,-lg,0.16f,0.85f,0.18f,scale(hc,0.7f),flash); part(0.2f,0.85f,-0.5f,-lg,0.16f,0.85f,0.18f,scale(hc,0.7f),flash); part(-0.2f,0.85f,-0.5f,lg,0.16f,0.85f,0.18f,scale(hc,0.7f),flash);
                partBase(0,0.85f,0,0,0.6f,0.55f,1.5f,hc,flash); partBase(0,1.2f,0.8f,-25,0.26f,0.6f,0.3f,hc,flash); partBase(0,1.65f,1.05f,0,0.22f,0.28f,0.5f,scale(hc,1.1f),flash); partBase(0,1.0f,-0.8f,-30,0.1f,0.1f,0.6f,scale(hc,0.6f),flash); partBase(0,1.42f,0.1f,0,0.5f,0.08f,0.6f,0x7a2a2a,1f);
                Matrix.translateM(base,0,0,1.38f,0); }
            Defs.Cls c=u.hc(); if(u.kind==1||u.kind==3) { sc=0.88f; Matrix.scaleM(base,0,sc,sc,sc); }
            if(drawHero(u,c,flash,moving)) return;
            int tunic=c.color; Item arm=u.gear[2]; if(arm!=null) tunic=blend(c.color,arm.matColor(),0.55f); if(u.kind==1) tunic=scale(c.color,0.7f); if(u.undead){ tunic=blend(tunic,0x6a8a6a,0.6f); skin=0x9ab49a; } if(u.kind==3) { tunic=0xcfcab8; skin=0xcfcab8; }
            int legc=scale(u.gear[3]!=null?u.gear[3].matColor():0x4a3a2a,0.9f); if(u.cls==0&&u.kind==0&&arm==null) tunic=0x8a7a62;
            part(0.14f,0.7f,0,sw,0.22f,0.7f,0.25f,legc,flash); part(-0.14f,0.7f,0,-sw,0.22f,0.7f,0.25f,legc,flash);
            partBase(0,0.7f+breath,0,0,0.58f,0.65f,0.32f,tunic,flash);
            partBase(0,1.35f,0,0,0.34f,0.34f,0.34f,skin,flash);
            if(u.gear[1]!=null||u.kind==1){ partBase(0,1.55f,0,0,0.38f,0.2f,0.38f,u.gear[1]!=null?u.gear[1].matColor():0x808890,flash); if(u.gear[1]!=null&&u.gear[1].ilvl>12) { partBase(0,1.73f,0,0,0.06f,0.22f,0.3f,u.gear[1].color(),1.4f); } }
            else partBase(0,1.62f,0,0,0.36f,0.12f,0.36f,scale(c.color,0.5f),flash);
            if(arm!=null&&arm.ilvl>8){ partBase(0.4f,1.25f,0,0,0.22f,0.12f,0.3f,arm.matColor(),flash); partBase(-0.4f,1.25f,0,0,0.22f,0.12f,0.3f,arm.matColor(),flash); }
            float atk=u.attackAnim>0?(float)Math.sin((1-Math.min(1,u.attackAnim/Game.ATK_ANIM))*3.14f)*(-110):0; part(0.38f,1.33f,0,atk-15+(moving?-sw:0),0.17f,0.6f,0.17f,tunic,flash); part(-0.38f,1.33f,0,moving?sw:0,0.17f,0.6f,0.17f,tunic,flash);
            Item w=u.gear[0]; int wt=w!=null?w.wtype:(c.style==1?5:c.style==2?6:c.pref); int wc=w!=null?w.matColor():0xb0b4bc; float wr=w!=null&&w.rarity>=3?1.5f:1f;
            if(u.kind==1||u.kind==3){ wt=u.kind==3?0:(c.style==1?5:c.style==2?6:0); }
            if(wt==5){ part(-0.42f,1.0f,0.25f,-8,0.05f,1.1f,0.07f,0x7a5a30,1f); }
            else if(wt==6){ partBase(0.44f,0.2f,0.25f,0,0.06f,1.9f,0.06f,0x7a5a30,1f); partBase(0.44f,2.0f,0.25f,0,0.18f,0.2f,0.18f,w!=null?w.color():0x80c0ff,1.7f); }
            else { float len=wt==3?1.9f:wt==4?0.5f:wt==0?1.0f:0.9f; System.arraycopy(base,0,pm,0,16); Matrix.translateM(pm,0,0.4f,0.78f,0.1f); Matrix.rotateM(pm,0,atk-15+(moving?-sw:0),1,0,0); Matrix.translateM(pm,0,0,-0.45f,0); Matrix.rotateM(pm,0,90,1,0,0);
                float[] sv=pm.clone(); Matrix.scaleM(pm,0,0.07f,len,0.07f); drawTint(cube,pm,wt==3||wt==2||wt==1?0x7a5a30:wc,wr*flash,1f);
                if(wt==1){ System.arraycopy(sv,0,pm,0,16); Matrix.translateM(pm,0,0,len*0.8f,0); Matrix.scaleM(pm,0,0.07f,0.35f,0.5f); drawTint(cube,pm,wc,wr,1f); }
                else if(wt==2){ System.arraycopy(sv,0,pm,0,16); Matrix.translateM(pm,0,0,len*0.85f,0); Matrix.scaleM(pm,0,0.26f,0.26f,0.26f); drawTint(cube,pm,wc,wr,1f); }
                else if(wt==3){ System.arraycopy(sv,0,pm,0,16); Matrix.translateM(pm,0,0,len,0); Matrix.scaleM(pm,0,0.12f,0.3f,0.12f); drawTint(cube,pm,wc,wr,1f); }
                else if(wt==0||wt==4){ System.arraycopy(sv,0,pm,0,16); Matrix.translateM(pm,0,0,0.0f,0); Matrix.scaleM(pm,0,0.3f,0.06f,0.1f); drawTint(cube,pm,0xc0a040,1f,1f); } }
            if(u.kind==0&&u.cls!=0&&(u.gear[4]!=null)) partBase(-0.38f,0.78f,0,0,0.1f,0.08f,0.1f,u.gear[4].color(),1.6f);
            if(u.kind==0&&u.guard>0) { partBase(-0.5f,0.6f,0.15f,0,0.1f,0.9f,0.7f,0x6a8fcf,1.6f); }
            // class cape/accent for heroes so each class reads at a glance
            if(u.kind==0) partBase(0,0.75f,-0.2f,0,0.5f,0.55f,0.06f,scale(c.color,0.8f),1f);
        }
    }

    float[] groundMat=new float[16];
    private void aura(float x,float y,float z,float r,float cr,float cg,float cb,float al){ float pl=1f+0.12f*(float)Math.sin(System.nanoTime()*1e-9*3.0+x*1.7); Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y+0.08f,z); Matrix.scaleM(model,0,r*pl,1,r*pl); draw(disc,model,cr,cg,cb,al); }
    private void shadow(float x,float y,float z,float r){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y+0.05f,z); Matrix.scaleM(model,0,r,1,r); draw(disc,model,0.05f,0.05f,0.08f,0.38f); }

    // ---------------- frame ----------------
    @Override public void onDrawFrame(GL10 gl10){
        long now=System.nanoTime(); float dt=Math.min(0.1f,(now-lastNs)/1e9f); lastNs=now; clock+=dt;
        Game g=game; Sfx.tick(titleMode?null:g,dt); boolean title=titleMode||g==null; World world=title?previewWorld:g.world;
        float dayF=title?0.33f:g.dayFrac(); float sunH=(float)Math.sin(dayF*6.2832f-1.2f); // -1..1
        float k=Math.max(0f,Math.min(1f,sunH*2f+0.5f)); float lr=0.30f+0.72f*k,lg=0.34f+0.68f*k,lb=0.55f+0.42f*k; if(sunH>-0.15f&&sunH<0.25f){ lr+=0.18f; lb-=0.1f; }
        float sr=0.04f+0.50f*k,sg=0.06f+0.72f*k,sb=0.14f+0.90f*k; if(sunH>-0.15f&&sunH<0.25f){ sr+=0.35f; sg+=0.12f; } sr=Math.min(1,sr);sg=Math.min(1,sg);sb=Math.min(1,sb);
        if(!title&&g.active!=null){ int tb=g.active.terr; float tk=Terrain.FOG[tb]>=0?Terrain.FOGK[tb]:0f; int tc=Terrain.FOG[tb]>=0?Terrain.FOG[tb]:0xffffff; float e=Math.min(1f,dt*0.6f); fogK+=(tk-fogK)*e; fogR+=(((tc>>16)&255)/255f-fogR)*e; fogG+=(((tc>>8)&255)/255f-fogG)*e; fogB+=((tc&255)/255f-fogB)*e; float dayK=0.35f+0.65f*Math.min(1f,k*1.2f); sr+=(fogR*dayK-sr)*fogK; sg+=(fogG*dayK-sg)*fogK; sb+=(fogB*dayK-sb)*fogK; }
        float wxv=(!title&&g.active!=null)?g.weather.visual():0f; if(wxv>0f){ float gr=(sr+sg+sb)/3f*0.75f; float m=Math.min(0.75f,wxv*0.7f); sr+=(gr-sr)*m; sg+=(gr-sg)*m; sb+=(gr*1.05f-sb)*m; float dk=1f-0.3f*wxv; lr*=dk; lg*=dk; lb*=dk; }
        GLES20.glClearColor(sr,sg,sb,1f); GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT|GLES20.GL_DEPTH_BUFFER_BIT);
        if(skyProg!=0) drawSky(title?(float)(clock*0.04):g.camYaw,camPitch,(float)w/h,k,sr,sg,sb,wxv);
        float aspect=(float)w/h; Matrix.perspectiveM(proj,0,60f,aspect,0.4f,260f);
        if(title){ title_t+=dt; float a=title_t*0.05f; tgtX=30+(float)Math.cos(a)*40; tgtZ=30+(float)Math.sin(a)*40; tgtY=world.height(tgtX,tgtZ)+2f; float cx=tgtX+(float)Math.cos(a+1.2f)*22,cz=tgtZ+(float)Math.sin(a+1.2f)*22; camX=cx;camZ=cz;camY=world.height(cx,cz)+11f; }
        else synchronized(g){
            for(int sp=0;sp<g.simSpeed;sp++) g.update(dt); Game.Unit a=g.active;
            if(commandView){ if(Math.abs(panX)+Math.abs(panZ)<1e-3f&&false){} tgtX=a.x+panX; tgtZ=a.z+panZ; tgtY=world.height(tgtX,tgtZ); float dist=38f,pitch=1.1f; camX=tgtX+(float)Math.sin(g.camYaw)*(float)Math.cos(pitch)*dist; camZ=tgtZ+(float)Math.cos(g.camYaw)*(float)Math.cos(pitch)*dist; camY=tgtY+(float)Math.sin(pitch)*dist; }
            else { panX=0;panZ=0; tgtX=a.x; tgtZ=a.z; tgtY=a.y+1.7f; float dist=camDist,pitch=camPitch; camX=tgtX+(float)Math.sin(g.camYaw)*(float)Math.cos(pitch)*dist; camZ=tgtZ+(float)Math.cos(g.camYaw)*(float)Math.cos(pitch)*dist; camY=tgtY+(float)Math.sin(pitch)*dist;
                // v183 camera collision: walk the target->camera ray and pull the camera in before it enters terrain
                { float k0=dist; for(int ci=1;ci<=12;ci++){ float px=tgtX+(camX-tgtX)*ci/12f,py=tgtY+(camY-tgtY)*ci/12f,pz=tgtZ+(camZ-tgtZ)*ci/12f; if(py<Math.max(world.height(px,pz),-0.25f)+0.7f){ k0=Math.max(2.4f,dist*(ci-1)/12f); break; } }
                  if(k0<dist){ float f=k0/dist; camX=tgtX+(camX-tgtX)*f; camY=tgtY+(camY-tgtY)*f; camZ=tgtZ+(camZ-tgtZ)*f; } }
                float gh=Math.max(world.height(camX,camZ),-0.25f)+0.8f; if(camY<gh) camY=gh; if(g.shake>0.01f){ float sk=g.shake; camX+=(float)Math.sin(clock*83.0)*sk*0.5f; camZ+=(float)Math.cos(clock*71.0)*sk*0.5f; camY+=(float)Math.sin(clock*97.0)*sk*0.35f; } }
        }
        if(atlasOpen&&!title){ return; }
        Matrix.setLookAtM(view,0,camX,camY,camZ,tgtX,tgtY,tgtZ,0,1,0); Matrix.multiplyMM(vp,0,proj,0,view,0);
        Matrix.invertM(inv,0,vp,0); invVP=inv.clone();
        if(title) updateChunks(world,tgtX,tgtZ); else synchronized(g){ updateChunks(world,tgtX,tgtZ); }
        GLES20.glUseProgram(prog); if(texturedShader){ GLES20.glActiveTexture(GLES20.GL_TEXTURE0); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,detailTex); GLES20.glUniform1i(uTex,0); if(biomeShader){ GLES20.glActiveTexture(GLES20.GL_TEXTURE1); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,texG); GLES20.glUniform1i(uTexG,1); GLES20.glActiveTexture(GLES20.GL_TEXTURE2); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,texS); GLES20.glUniform1i(uTexS,2); GLES20.glActiveTexture(GLES20.GL_TEXTURE3); GLES20.glBindTexture(GLES20.GL_TEXTURE_2D,texN); GLES20.glUniform1i(uTexN,3); GLES20.glActiveTexture(GLES20.GL_TEXTURE0); } } GLES20.glUniform3f(uLight,lr,lg,lb); GLES20.glUniform2f(uFog,70f*(1f-0.55f*wxv),(commandView?250f:190f)*(1f-0.6f*wxv)); GLES20.glUniform3f(uFogCol,sr,sg,sb);
        Matrix.setIdentityM(model,0);
        // terrain + scenery
        for(Chunk c:chunks.values()){ float mx=c.cx*World.CH+16-camX,mz=c.cz*World.CH+16-camZ; if(mx*mx+mz*mz>230*230) continue; bind(c); draw(c,model,1,1,1,1); }
        if(title){ publishEmpty(); return; }
        synchronized(g){
            bind(cube);
            for(Game.Unit u:g.units){ if(u.dead) continue; float dx=u.x-camX,dz=u.z-camZ; if(dx*dx+dz*dz>200*200) continue; drawUnit(u,g); } for(Game.Unit fu:g.folk.figures(camX,camZ,110f)) drawUnit(fu,g); for(int ci=0;ci<g.corpses.size();ci++){ Game.Corpse cp=g.corpses.get(ci); float dx=cp.u.x-camX,dz=cp.u.z-camZ; if(dx*dx+dz*dz>200*200) continue; deadAge=cp.age>3.6f?2.5f:cp.age; drawUnit(cp.u,g); deadAge=-1f; }
            // beacons & banners
            drawPois(g); drawLandmarks(g); drawEvents(g); drawCaravans(g); drawArmies(g); drawCamps(g); drawSea(g); drawArena(g); drawMerchants(g); drawLoot(g); drawBobber(g);
            // projectiles
            for(Game.Proj p:g.projs){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,p.x,p.y,p.z); Matrix.scaleM(model,0,p.type==3?0.55f:0.18f,p.type==3?0.55f:0.18f,p.type==3?0.55f:0.5f); Matrix.rotateM(model,0,(float)Math.toDegrees(Math.atan2(p.vx,p.vz)),0,1,0); drawTint(cube,model,p.color,1.5f,1f); }
            GLES20.glDepthMask(false);
            bind(disc);
            for(Game.Unit u:g.units){ if(u.dead) continue; if(u.champ>0){ int cc=Champions.COL[u.champ-1]; aura(u.x,u.y,u.z,1.3f*(u.foeLike()?u.fc().scale:1f),(cc>>16&255)/255f,(cc>>8&255)/255f,(cc&255)/255f,0.38f); } shadow(u.x,u.y,u.z,u.foeLike()?0.5f*u.fc().scale*1.1f:0.55f); if(u.undead) aura(u.x,u.y,u.z,0.95f*(u.foeLike()?u.fc().scale:1f),0.2f,0.95f,0.45f,0.30f); else if(u.beast) aura(u.x,u.y,u.z,0.9f*u.fc().scale,1f,0.8f,0.25f,0.26f); else if(u.kind==0&&u.fcls>=0) aura(u.x,u.y,u.z,1.0f*u.fc().scale,1f,0.55f,0.15f,0.30f); else if(u.kind==0){ int ac=Relics.auraOf(u.gear); if(ac!=0) aura(u.x,u.y,u.z,0.95f,(ac>>16&255)/255f,(ac>>8&255)/255f,(ac&255)/255f,0.26f); } } for(Game.Unit fu:g.folk.figures(camX,camZ,110f)) shadow(fu.x,fu.y,fu.z,0.55f);
            // water
            drawWater(world);
            // fx rings
            for(Game.Fx f:g.fxs){ float t=1-f.life/f.max; bind(disc);
                if(f.type==1){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,f.x,f.y+0.1f,f.z); Matrix.scaleM(model,0,f.r*t,1,f.r*t); drawTint(disc,model,f.color,1f,1f-t); }
                else if(f.type==2||f.type==3){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,f.x,f.y+0.12f,f.z); float rr=f.type==2?f.r*(0.3f+0.7f*t):f.r*(0.5f+0.5f*t); Matrix.scaleM(model,0,rr,1,rr); drawTint(disc,model,f.color,1.2f,0.55f*(1-t)); } }
            bind(cube);
            for(Game.Fx f:g.fxs){ if(f.type==4){ float t=1-f.life/f.max; for(int i=0;i<7;i++){ float s=i/6f; float px=f.x+(f.x2-f.x)*s,pz=f.z+(f.z2-f.z)*s; float py=f.y+(world.height(f.x2,f.z2)+1f-f.y)*s; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,px+(float)Math.sin(i*7+t*30)*0.3f,py,pz); Matrix.scaleM(model,0,0.22f,0.22f,0.22f); drawTint(cube,model,f.color,1.8f,0.9f*(1-t)); } } }
            for(Game.Fx f:g.fxs){ if(f.type<5) continue; float t=1-f.life/f.max; float al=Math.max(0f,0.95f*(1f-t*t));
                switch(f.type){
                    case 21: { float dl=(float)Math.sqrt(f.x2*f.x2+f.z2*f.z2)+1e-4f,dx=f.x2/dl,dz=f.z2/dl; int nseg=12; float head=Math.min(1f,t*2.2f); for(int i=0;i<nseg;i++){ float s=i/(float)(nseg-1); if(s>head) break; float an=-1.2f+2.6f*s; float rad=Math.abs(f.r)*0.62f; float fwd=0.5f+(float)Math.sin(an)*rad,up=0.15f+(float)Math.cos(an)*rad*0.95f; fxCube(f.x+dx*fwd,f.y+up-0.2f,f.z+dz*fwd,0.2f+0.18f*(1f-Math.abs(s-0.5f)*2f),f.color,2.4f,al*(0.35f+0.65f*s)); } break; }
                    case 20: { float dl=(float)Math.sqrt(f.x2*f.x2+f.z2*f.z2)+1e-4f,dx=f.x2/dl,dz=f.z2/dl,sgn=f.r<0?-1f:1f,fr=Math.abs(f.r); float base=(float)Math.atan2(dx,dz); int nseg=11; float head=Math.min(1f,t*1.8f); for(int i=0;i<nseg;i++){ float s=i/(float)(nseg-1); if(s>head) break; float ang=base+(-1.15f+2.3f*s)*sgn; float rad=fr*0.6f+0.25f*s; float sz2=0.16f+0.16f*(1f-Math.abs(s-0.5f)*2f); fxCube(f.x+(float)Math.sin(ang)*rad,f.y-0.25f+0.5f*s,f.z+(float)Math.cos(ang)*rad,sz2*(1f-t*0.5f),f.color,2.2f,al*(0.3f+0.7f*s)); } break; }
                    case 5: { for(int i=0;i<10;i++){ float ang=i*2.399f+f.x*3f,rad=f.r*((i*0.37f)%1f); fxCube(f.x+(float)Math.cos(ang)*rad,f.y+0.2f+((t*1.5f+i*0.13f)%1f)*2.6f,f.z+(float)Math.sin(ang)*rad,0.17f,f.color,1.8f,al); } break; }
                    case 6: { float ty=f.y; for(int i=0;i<14;i++){ float s=i/13f; float px=f.x+(f.x2-f.x)*s,pz=f.z+(f.z2-f.z)*s; fxCube(px,ty,pz,0.34f*(1f-t*0.7f),f.color,2.0f,al); } break; }
                    case 7: { float h=14f*(1f-Math.min(1f,t*1.15f)); for(int i=0;i<6;i++){ float s=(0.5f-i*0.07f); fxCube(f.x+(float)Math.sin(i*5f)*0.1f,f.y+0.4f+h+i*0.9f,f.z,Math.max(0.12f,0.55f-i*0.07f)*(f.r>3f?1.5f:1f),f.color,2.0f,al*Math.max(0.2f,s+0.5f)); } break; }
                    case 8: { for(int ring=0;ring<3;ring++){ float rad=f.r*(0.55f+0.45f*Math.min(1f,t*2f))*(1f-ring*0.22f); float hy=f.y+0.2f+ring*1.0f; for(int i=0;i<14;i++){ float ang=i*0.4488f+t*2f; fxCube(f.x+(float)Math.cos(ang)*rad,hy,f.z+(float)Math.sin(ang)*rad,0.2f,f.color,1.6f,al*0.8f); } } break; }
                    case 9: { for(int i=0;i<18;i++){ float ang=i*0.5f+t*9f,rad=f.r*(1f-t)*(0.2f+0.8f*(i/17f)); fxCube(f.x+(float)Math.cos(ang)*rad,f.y+0.3f+(i%3)*0.4f,f.z+(float)Math.sin(ang)*rad,0.2f,f.color,1.6f,al); } break; }
                    case 10: { float ty=world.height(f.x2,f.z2)+1.2f; for(int i=0;i<4;i++){ float s=Math.max(0f,Math.min(1f,t*1.2f-i*0.07f)); fxCube(f.x+(f.x2-f.x)*s,f.y+(ty-f.y)*s,f.z+(f.z2-f.z)*s,0.46f-i*0.08f,f.color,2.2f,0.95f*(1f-0.4f*i/3f)*(t<0.95f?1f:(1f-t)*20f)); } break; }
                }
            }
            if(!title&&(g.weather.type==Weather.RAIN||g.weather.type==Weather.STORM)&&g.weather.visual()>0.15f&&g.weather.snow()){ float wl=g.weather.visual(); int n=(int)(50+110*wl); GLES20.glDepthMask(false); float ck=(float)(clock%1000.0); for(int i=0;i<n;i++){ float ph=(ck*(0.08f+0.01f*(i%4))+i*0.618f)%1f; float sw=(float)Math.sin(ck*1.3f+i)*1.2f*(g.weather.type==Weather.STORM?2.5f:1f); float rx=camX+(((i*37)%100)/100f-0.5f)*50f+sw,rz=camZ+(((i*61)%100)/100f-0.5f)*50f,ry=camY+10f-ph*18f; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,rx,ry,rz); Matrix.scaleM(model,0,0.07f,0.07f,0.07f); drawTint(cube,model,0xf4f8ff,1.8f,0.85f); } GLES20.glDepthMask(true); }
            else if(!title&&(g.weather.type==Weather.RAIN||g.weather.type==Weather.STORM)&&g.weather.visual()>0.15f){ float wl=g.weather.visual(); int n=(int)(40+90*wl); GLES20.glDepthMask(false); for(int i=0;i<n;i++){ float ph=((float)(clock%1000.0)*(0.9f+0.05f*(i%5))+i*0.618f)%1f; float rx=camX+(((i*37)%100)/100f-0.5f)*56f,rz=camZ+(((i*61)%100)/100f-0.5f)*56f,ry=camY+12f-ph*22f; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,rx,ry,rz); Matrix.scaleM(model,0,0.025f,0.65f,0.025f); drawTint(cube,model,0xbcd0ec,1.5f,0.5f); } }
            GLES20.glDepthMask(true);
            buildHud(g,world,dt);
        }
    }
    private void publishEmpty(){ hud=new HudData(); }

    private void drawWater(World world){
        float cx=(float)Math.floor(camX/16)*16,cz=(float)Math.floor(camZ/16)*16; MB m=waterMesh; if(m==null){ m=new MB(); int n=18; float s=16; for(int i=-n;i<n;i++)for(int j=-n;j<n;j++){ int c=((i+j)&1)==0?0x3a78b0:0x3570a8; m.tri(i*s,0,j*s,(i+1)*s,0,j*s,i*s,0,(j+1)*s,c,0,-10,0); m.tri((i+1)*s,0,j*s,(i+1)*s,0,(j+1)*s,i*s,0,(j+1)*s,c,0,-10,0);} waterMesh=m; waterChunk=upload(m); }
        bind(waterChunk); Matrix.setIdentityM(model,0); Matrix.translateM(model,0,cx,-0.25f+(float)Math.sin(System.nanoTime()/6e8)*0.05f,cz); draw(waterChunk,model,1f,1f,1f,0.72f);
    }
    private MB waterMesh; private Chunk waterChunk;
    private final float[] cp=new float[4];
    /** Draws the feature with a recorded CC0 model when one exists; false => caller uses the procedural fallback. */
    private boolean drawModel(MB m,World.Feature f,float s,int seed){
        int v=Math.abs(seed); Models.Model mo;
        switch(f.kind){
        case World.K_TREE: mo=Models.pick("tree",4,v); if(mo==null) return false; { int cc=f.color!=0?f.color:0x2f7a30+((seed&7)<<8); float H=4.8f*s; m.model(mo,f.x,f.y,f.z,f.rot,H,H,H,cc,0x8a8680); } return true;
        case World.K_PINE: mo=Models.pick("pine",3,v); if(mo==null) return false; { boolean snow=f.color==1; float H=6.2f*s; m.model(mo,f.x,f.y,f.z,f.rot,H,H,H,snow?0xdfeee8:0x2a6a3c,0x8a8680); } return true;
        case World.K_CACTUS: mo=Models.pick("cactus",2,v); if(mo==null) return false; { float H=2.5f*s; m.model(mo,f.x,f.y,f.z,f.rot,H,H,H,0x4a8a3a,0x8a8680); } return true;
        case World.K_ROCK: mo=Models.pick("rock",4,v); if(mo==null) return false; { float W=(Defs.mod(v,4)==3?1.5f:2.5f)*s; int sc=f.color!=0?f.color:0x8a8680; m.model(mo,f.x,f.y,f.z,f.rot,W,W*1.2f,W,0x587a44,sc); } return true;
        case World.K_BUSH: mo=Models.pick("bush",3,v); if(mo==null) return false; { float W=2.0f; m.model(mo,f.x,f.y,f.z,f.rot,W,W,W,0x3f8a3a,0x8a8680); } return true;
        case World.K_SHROOM: mo=Models.pick("shroom",3,v); if(mo==null) return false; { float H=2.3f*s; m.model(mo,f.x,f.y,f.z,f.rot,H,H,H,f.color!=0?f.color:0xc86a3a,0x8a8680); } return true;
        case World.K_TENT: mo=Models.pick("tent",2,v); if(mo==null) return false; { float H=3.0f*s; m.model(mo,f.x,f.y,f.z,f.rot,H,H,H,f.color,0x8a8680); } return true;
        case World.K_HOUSE: { int hr=v%21; String[] cn={"red","blue","green","yellow"}; String hk=hr<5?"hx_home_a_"+cn[(v/20)%4]:hr<9?"hx_home_b_"+cn[(v/20)%4]:hr==9?"hx_tavern":hr==10?"hx_smith":hr==11?"hx_church":hr<16?"qv_house"+(hr-11):hr==16?"qv_inn":hr==17?"qv_smith":hr==18?"qv_mill":hr==19?"qv_stable":"qv_sawmill"; Models.Model hm=Models.get(hk); if(hm!=null){ float W=(hr<9?4.8f:hr<12?6.0f:hr<16?5.2f:6.4f)*s; m.model(hm,f.x,f.y,f.z,f.rot,W,W,W,0xffffff,0xffffff);
            if(hr==9||hr==16){ String[] tk={"rq_potion1_filled","rq_book1_closed","rq_key1","rq_heart"}; float tc=(float)Math.cos(f.rot),ts=(float)Math.sin(f.rot); for(int q=0;q<3;q++){ Models.Model tm=Models.get(tk[(v+q)%tk.length]); if(tm==null) continue; float ox=(q-1)*1.1f,oz=W*0.62f; float tx=f.x+tc*ox+ts*oz,tz=f.z-ts*ox+tc*oz; m.model(tm,tx,f.y,tz,f.rot+q*1.3f,0.6f,0.6f,0.6f,0xffffff,0xffffff); } }
            return true; } }
        mo=Models.pick("house",3,v); if(mo==null) return false; { float W=5.6f*s; m.model(mo,f.x,f.y,f.z,f.rot,W,W,W,f.color,0x8a8680); } return true;
        case World.K_KEEP: { Models.Model cs=Models.get("hx_castle"); if(cs!=null){ float W=15f*f.scale; m.model(cs,f.x,f.y,f.z,f.rot,W,W,W,0xffffff,0xffffff); return true; } Models.Model tw=Models.get("tower0"),wl=Models.get("wall0"); if(tw==null||wl==null) return false; float S=f.scale; float o=5.4f*S;
            m.model(tw,f.x,f.y,f.z,f.rot,6.4f*S,9.5f*S,6.4f*S,0x8a3a2a,f.color);
            for(int i=0;i<4;i++){ float ax=(i&1)==0?-1:1,az=(i&2)==0?-1:1; m.model(tw,f.x+ax*o,f.y,f.z+az*o,f.rot,3.7f*S,12f*S,3.7f*S,0x8a3a2a,f.color); }
            for(int i=0;i<2;i++){ float sg=i==0?-1:1; m.model(wl,f.x,f.y,f.z+sg*o,f.rot+1.5708f,2.2f*S,3.6f*S,7.2f*S,0x8a3a2a,f.color); m.model(wl,f.x+sg*o,f.y,f.z,f.rot,2.2f*S,3.6f*S,7.2f*S,0x8a3a2a,f.color); } } return true;
        case World.K_TOWER: { int tv=v%7; Models.Model tm=Models.get(tv==0?"hx_tower_a":tv==1?"hx_tower_b":tv==2?"qv_wtower":tv==3?"qv_sqtower":tv==4?"qv_tower":tv==5?"qv_ltower":"qv_ptower"); if(tm!=null){ if(tv<2){ float W=4.4f*s; m.model(tm,f.x,f.y,f.z,f.rot,W,W,W,0xffffff,0xffffff); } else { float H=10f*s; m.model(tm,f.x,f.y,f.z,f.rot,H,H,H,0xffffff,0xffffff); } return true; } }
        mo=Models.get("tower0"); if(mo==null) return false; m.model(mo,f.x,f.y,f.z,f.rot,5.3f*s,11f*s,5.3f*s,0x8a3a2a,f.color); return true;
        case World.K_WALL: { Models.Model qw=Models.get(v%5==0?"qv_gate":v%5==1?"qv_twall":"qv_wall"); if(qw!=null){ m.model(qw,f.x,f.y,f.z,f.rot,9.5f*s,(v%5==1?4.6f:4.0f)*s,4.0f*s,0xffffff,0xffffff); return true; } }
        mo=Models.get("wall0"); if(mo==null) return false; m.model(mo,f.x,f.y,f.z,f.rot+1.5708f,3.2f*s,3.66f*s,9.5f*s,0x8a3a2a,f.color); return true;
        case World.K_FIRE: mo=Models.get((v&1)==1&&Models.get("qv_bonfire")!=null?"qv_bonfire":"p_fire"); if(mo==null) return false; { float W=1.9f*s; m.model(mo,f.x,f.y,f.z,f.rot,W,W,W,0xffffff,0xffffff); } return true;
        case World.K_PROP: { int vi=Math.max(0,f.color); String pk; float W;
            switch(vi){ case 0: pk=(v&1)==1?"qv_barrel":"d_barrel"; W=(v&1)==1?1.6f:1.5f; break; case 1: pk="d_keg"; W=1.4f; break; case 2: pk=(v&1)==1?"qv_crate":"d_crates"; W=(v&1)==1?1.5f:2.0f; break; case 3: pk=(v&1)==1?"qv_bags":"d_bstack"; W=2.0f; break; case 4: pk="d_trunk"; W=1.6f; break; case 5: pk="d_table"; W=2.8f; break;
                case 6: pk=(v%4==0)?"qv_rock1":(v%4==1)?"qv_rock2":(v%4==2)?"qv_rock3":"d_rubble"; W=3.2f; break; case 7: pk="qv_hay"; W=2.6f; break; case 8: pk="qv_well"; W=2.8f; break; case 9: pk="qv_bench"; W=2.4f; break; case 10: pk="qv_cauldron"; W=1.8f; break; case 11: pk="qv_dummy"; W=2.2f; break; case 12: pk="qv_target"; W=2.4f; break; case 13: pk="qv_banner"; W=3.0f; break; case 14: pk="qv_cart"; W=2.8f; break; case 16: pk="qv_belltower"; W=8.5f; break; case 17: pk="qv_fence"; W=3.4f; break; default: pk="qv_gazebo"; W=4.2f; }
            mo=Models.get(pk); if(mo==null) mo=Models.get("d_barrel"); if(mo==null) return false; W*=s; if(vi==11||vi==12||vi==13) { m.model(mo,f.x,f.y,f.z,f.rot,W*0.8f,W*1.5f,W*0.8f,0xffffff,0xffffff); return true; } m.model(mo,f.x,f.y,f.z,f.rot,W,W,W,0xffffff,0xffffff); } return true;
        case World.K_PILLAR: { Models.Model dp=Models.get("d_pillar"); if(dp!=null){ float H=3.4f*s; m.model(dp,f.x,f.y,f.z,f.rot,H,H,H,0xffffff,0xffffff); return true; } }
        mo=Models.get("p_pillar"); if(mo==null) return false; { float H=3.6f*s; m.model(mo,f.x,f.y,f.z,f.rot,H,H,H,0xffffff,0xffffff); } return true;
        case World.K_STALL: mo=Models.get(v%4==0?"p_stall0":v%4==1?"p_stall1":v%4==2?"qv_stand1":"qv_stand2"); if(mo==null) return false; { float W=3.2f; m.model(mo,f.x,f.y,f.z,f.rot,W,W,W,0xffffff,0xffffff);
            String[] wk={"rq_potion1_filled","rq_book1_closed","rq_gold_ingots","rq_key1","rq_heart","rq_pouch"}; float ca=(float)Math.cos(f.rot),sa=(float)Math.sin(f.rot);
            for(int q=0;q<3;q++){ Models.Model wm3=Models.get(wk[(v+q*2)%wk.length]); if(wm3==null) continue; float side=(q-1)*1.5f+(q==1?0.4f:0f); float wx=f.x+ca*side*1.9f,wz=f.z-sa*side*1.9f; float S=0.65f; m.model(wm3,wx,f.y,wz,f.rot+q*0.9f,S,S,S,0xffffff,0xffffff); } } return true;
        case World.K_CHEST: mo=Models.get(f.color==0x7a4aa0?(Models.get("rq_chest_ingots")!=null?"rq_chest_ingots":"d_chestg"):"d_chest"); if(mo==null) mo=Models.get("p_chest"); if(mo==null) return false; { float W=1.5f*s; m.model(mo,f.x,f.y,f.z,f.rot,W,W,W,0xffffff,0xffffff); } return true;
        case World.K_CRYSTAL: mo=Models.get(Models.get("rq_crystal1")!=null?"rq_crystal"+(1+v%5):"p_crystal"); if(mo==null) return false; { float H=3.4f*s; m.model(mo,f.x,f.y,f.z,f.rot,H,H,H,0xffffff,0xffffff); } return true;
        default: return false; }
    }
    private Chunk staticModelT(String key,int t1){ String k=key+"|"+t1; Chunk c=staticModels.get(k); if(c!=null) return c; Models.Model mo=Models.get(key); if(mo==null) return null; MB m=new MB(); m.model(mo,0,0,0,0,1,1,1,t1,t1); c=upload(m); staticModels.put(k,c); return c; }
    private void drawCaravans(Game g){ if(g.routes.isEmpty()) return; bind(cube); Chunk cart=staticModel("p_cart");
        for(Game.Route rt:new ArrayList<>(g.routes)){ int n=g.cartCount(rt); for(int i=0;i<n;i++){ if(!g.cartPos(rt,i,cp)) continue; float dx=cp[0]-camX,dz=cp[1]-camZ; if(dx*dx+dz*dz>150f*150f) continue;
            float y=g.world.height(cp[0],cp[1]); if(y<-0.2f) continue; float ang=(float)Math.toDegrees(Math.atan2(cp[2],cp[3]));
            if(cart!=null&&Anim.get("an_horse")!=null){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,cp[0],y,cp[1]); Matrix.rotateM(model,0,ang,0,1,0); Matrix.scaleM(model,0,3.1f,3.1f,3.1f); bind(cart); drawTint(cart,model,0xffffff,1f,1f); bind(cube);
                float fx=(float)Math.sin(Math.toRadians(ang)),fz=(float)Math.cos(Math.toRadians(ang)); float hx=cp[0]+fx*3.3f,hz=cp[1]+fz*3.3f; float hy=g.world.height(hx,hz);
                Matrix.setIdentityM(base,0); Matrix.translateM(base,0,hx,hy,hz); Matrix.rotateM(base,0,ang,0,1,0); animYaw=90f; drawAnim((i%3==2&&Anim.get("qa_donkey")!=null)?"qa_donkey":"qa_horse",Anim.WALK,(float)(clock*1.1+i*0.37),1.9f,Anim.get("qa_horse")!=null?0.45f:0.8f,(i&1)==0?0x8a5a36:0xd0a070,1f,0f); continue; }
            Matrix.setIdentityM(model,0); Matrix.translateM(model,0,cp[0],y+0.5f,cp[1]); Matrix.rotateM(model,0,ang,0,1,0); Matrix.scaleM(model,0,1.5f,0.7f,2.6f); drawTint(cube,model,0x7a5226,1f,1f); } } }
    static final String[] LKEY={"rq_coin","rq_pouch","rq_sword","rq_axe_small","rq_hammer_double","rq_arrow","rq_dagger","rq_bow_wooden","rq_crystal3","rq_helm1","rq_armor_metal","rq_armor_leather","rq_ring2","rq_crystal1","rq_chickenleg","rq_star","rq_potion1_filled","rq_heart"};
    private void drawLoot(Game g){ if(g.lootFx.isEmpty()) return;
        for(float[] f:g.lootFx){ int k=(int)f[7]; String key=k==13?"rq_crystal"+(1+((int)f[8])%5):LKEY[Math.max(0,Math.min(LKEY.length-1,k))]; Chunk c=staticModel(key); if(c==null) continue; float fade=f[6]>0.8f?Math.max(0f,1f-(f[6]-0.8f)/0.4f):1f; float s=(k==0?0.45f:0.7f)*fade;
            Matrix.setIdentityM(model,0); Matrix.translateM(model,0,f[0],f[1],f[2]); Matrix.rotateM(model,0,(float)(f[6]*420%360),0,1,0); Matrix.scaleM(model,0,s,s,s); bind(c); drawTint(c,model,0xffffff,1.5f,1f); }
        bind(cube); }
    private void drawBobber(Game g){ World.Feature f=g.gatherTarget; if(f==null||f.kind!=Game.FISH||g.active==null||g.command) return; float t=(float)(System.nanoTime()/1e9%1000.0); float bob=(float)Math.sin(t*(g.gathering?7f:2.5f))*(g.gathering?0.07f:0.03f); float dip=g.gathering&&g.gatherProg>0.8f?-0.12f:0f; bind(cube);
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,f.x,f.y+0.12f+bob+dip,f.z); Matrix.scaleM(model,0,0.16f,0.16f,0.16f); drawTint(cube,model,0xe03020,1f,1f);
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,f.x,f.y+0.30f+bob+dip,f.z); Matrix.scaleM(model,0,0.10f,0.10f,0.10f); drawTint(cube,model,0xf4f4f0,1f,1f); }
    private void drawMerchants(Game g){ for(Game.Ev e:g.events){ if(e.type!=Game.EV_MERCHANT) continue; float dx=e.x-camX,dz=e.z-camZ; if(dx*dx+dz*dz>170f*170f) continue;
            String[] ks={"qv_stand1","qv_cart","qv_barrel","qv_crate","qv_barrel","qv_bags","p_fire","rq_potion1_filled","rq_book1_closed","rq_gold_ingots"}; float[] ox={0f,5.2f,-3f,-2.2f,2.6f,3.4f,-1f,0.8f,-0.6f,0.2f},oz={0f,1.5f,2.4f,-2.4f,-2.8f,3.2f,4.8f,-1.0f,-1.2f,-1.9f},sc={3.4f,3.2f,1.3f,1.4f,1.3f,1.5f,1.5f,0.7f,0.7f,0.7f},yo={0f,0f,0f,0f,0f,0f,0f,1.2f,1.2f,1.2f};
            for(int i=0;i<ks.length;i++){ Chunk tc=staticModel(ks[i]); if(tc==null) continue; float px=e.x+ox[i],pz=e.z+oz[i]; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,px,g.world.height(px,pz)+yo[i],pz); Matrix.rotateM(model,0,i==1?-30f:i*47f,0,1,0); Matrix.scaleM(model,0,sc[i],sc[i],sc[i]); bind(tc); drawTint(tc,model,0xffffff,i==6?1.2f+0.15f*(float)Math.sin(clock*9):1f,1f); } }
        bind(cube); }
    private void drawCamps(Game g){ boolean any=false; for(Game.Team t:g.teams) if(t.order==Game.O_CAMP){ any=true; break; } if(!any) return;
        for(Game.Team t:g.teams){ if(t.order!=Game.O_CAMP) continue; float dx=t.x-camX,dz=t.z-camZ; if(dx*dx+dz*dz>160f*160f) continue;
            for(int i=0;i<4;i++){ float a=i*1.57f+0.5f; float px=t.x+(float)Math.cos(a)*7f,pz=t.z+(float)Math.sin(a)*7f; Chunk tc=staticModel(i%2==0?"tent0":"tent1"); if(tc==null) continue; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,px,g.world.height(px,pz),pz); Matrix.rotateM(model,0,(float)(-Math.toDegrees(a))-90f,0,1,0); Matrix.scaleM(model,0,3.6f,3.6f,3.6f); bind(tc); drawTint(tc,model,0xffffff,1f,1f); }
            Chunk fc=staticModel("p_fire"); if(fc!=null){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,t.x,g.world.height(t.x,t.z),t.z); Matrix.scaleM(model,0,1.8f,1.8f,1.8f); bind(fc); drawTint(fc,model,0xffffff,1.2f+0.15f*(float)Math.sin(clock*9),1f); } }
        bind(cube); }
    private void drawArmies(Game g){ if(g.lordArmies.isEmpty()) return; bind(cube);
        for(Game.LordArmy a:new ArrayList<>(g.lordArmies)){ float dx=a.x-camX,dz=a.z-camZ; if(dx*dx+dz*dz>170f*170f) continue; int col=Game.realmColor(a.from); float l=(float)Math.sqrt((a.tx-a.x)*(a.tx-a.x)+(a.tz-a.z)*(a.tz-a.z)); if(l<1e-3f) continue; float fx=(a.tx-a.x)/l,fz=(a.tz-a.z)/l; float ang=(float)Math.toDegrees(Math.atan2(fx,fz));
            float by=g.world.height(a.x,a.z); boolean models=Anim.get("bc_soldier")!=null;
            Chunk fl=staticModelT("p_flag",col); if(fl!=null){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,a.x,by,a.z); Matrix.rotateM(model,0,ang,0,1,0); Matrix.scaleM(model,0,7f,7f,7f); bind(fl); drawTint(fl,model,0xffffff,1.1f,1f); bind(cube); }
            for(int i=0;i<a.size;i++){ float ox=(i%3-1)*2.2f,bk=(i/3)*2.6f; float sx=a.x+ox*fz-fx*bk,sz=a.z-ox*fx-fz*bk; float sy=g.world.height(sx,sz);
                if(models){ Matrix.setIdentityM(base,0); Matrix.translateM(base,0,sx,sy,sz); Matrix.rotateM(base,0,ang,0,1,0); Matrix.scaleM(base,0,0.92f,0.92f,0.92f); for(int q=0;q<16;q++) ptint[q]=0xffffff; ptint[2]=mixCol(0xffffff,col,0.7f); ptint[5]=0xa8b0b8; usePt=true; drawAnim("bc_soldier",Anim.WALK,(float)(clock*1.5+i*0.23),1.75f,0f,0xffffff,1f,0f); usePt=false; drawHeld("bc_soldier",false,"w_spear",0,2.0f,0.25f,1.75f,0f,0xc8ccd4,0.25f,1f); drawHeld("bc_soldier",true,"w_shield",2,0.62f,0.5f,1.75f,0f,col,0.6f,1f); }
                else { Matrix.setIdentityM(model,0); Matrix.translateM(model,0,sx,sy,sz); Matrix.rotateM(model,0,ang,0,1,0); Matrix.scaleM(model,0,0.6f,1.7f,0.4f); drawTint(cube,model,col,0.7f,1f); } }
            int rows=(a.size+2)/3; if(a.size>=6){ Chunk rm=staticModel("s_ram"); if(rm!=null){ float bk=(rows+1)*2.6f; float rx=a.x-fx*bk,rz=a.z-fz*bk; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,rx,g.world.height(rx,rz),rz); Matrix.rotateM(model,0,ang+90f,0,1,0); Matrix.scaleM(model,0,2.6f,2.6f,2.6f); bind(rm); drawTint(rm,model,0xffffff,1f,1f); bind(cube); } }
            if(a.size>=9){ Chunk ct=staticModel("s_catapult"); if(ct!=null){ float bk=(rows+1)*2.6f+4.5f; float rx=a.x-fx*bk,rz=a.z-fz*bk; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,rx,g.world.height(rx,rz),rz); Matrix.rotateM(model,0,ang+90f,0,1,0); Matrix.scaleM(model,0,3.2f,3.2f,3.2f); bind(ct); drawTint(ct,model,0xffffff,1f,1f); bind(cube); } } } }
    private void lmBox(float x,float y,float z,float sx,float sy,float sz,float yaw,int col,float mul){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,x,y,z); if(yaw!=0f) Matrix.rotateM(model,0,yaw,0,1,0); Matrix.scaleM(model,0,sx,sy,sz); drawTint(cube,model,col,mul,1f); }
    /** visible marks left by story choices */
    private void drawLandmarks(Game g){ if(g.folk==null) return; for(float[] m:g.folk.legacy.landmarks(0.016f)){ float dx=m[0]-camX,dz=m[2]-camZ; if(dx*dx+dz*dz>260*260) continue; float x=m[0],y=m[1],z=m[2]; int k=(int)m[3]; float pulse=0.85f+0.15f*(float)Math.sin(clock*3);
            switch(k){
            case 0: lmBox(x,y+1.2f,z,3.6f,2.4f,3.6f,0,0xeeeeee,1f); lmBox(x,y+2.6f,z,2.6f,0.9f,2.6f,0,0xc03030,1f); lmBox(x,y+5.4f,z,2.2f,4.8f,2.2f,0,0xf2f2f2,1f); lmBox(x,y+8.3f,z,2.0f,1.0f,2.0f,0,0xc03030,1f); lmBox(x,y+9.2f,z,3.0f,0.4f,3.0f,0,0x333344,1f); lmBox(x,y+10.2f,z,1.5f,1.6f,1.5f,0,0xfff0a0,1.6f*pulse); lmBox(x,y+11.4f,z,2.2f,0.5f,2.2f,0,0x802020,1f); lmBox(x,y+12.1f,z,0.4f,0.9f,0.4f,0,0x333333,1f);
                { float yw=(float)(clock*40%360); lmBox(x+(float)Math.sin(Math.toRadians(yw))*9f,y+10.2f,z+(float)Math.cos(Math.toRadians(yw))*9f,0.5f,0.5f,18f,yw+90f,0xfff4b0,1.5f*pulse); } break;
            case 1: lmBox(x,y+0.4f,z,2.4f,0.8f,2.4f,0,0x808088,1f); lmBox(x,y+1.1f,z,1.7f,0.7f,1.7f,12,0x8a8a92,1f); lmBox(x,y+1.7f,z,1.0f,0.6f,1.0f,25,0x9a9aa2,1f); lmBox(x,y+2.1f,z,0.4f,0.3f,0.4f,0,0xffe080,1.4f*pulse); break;
            case 2: lmBox(x,y+0.2f,z,1.4f,0.4f,3.0f,0,0x707078,1f); lmBox(x,y+0.9f,z-1.6f,0.8f,1.8f,0.3f,0,0x909098,1f); lmBox(x+0.8f,y+2.2f,z+0.6f,0.15f,4.4f,0.15f,0,0x6a4a2a,1f); lmBox(x+1.5f,y+3.6f+0.1f*(float)Math.sin(clock*2),z+0.6f,1.4f,1.0f,0.08f,0,0xa02020,1f); break;
            case 3: lmBox(x,y+0.3f,z,1.6f,0.6f,1.6f,0,0xe8e8f0,1f); lmBox(x,y+1.4f,z,0.7f,1.6f,0.7f,0,0xf4f4fa,1f); lmBox(x,y+2.5f,z,1.0f,0.4f,1.0f,0,0xf4f4fa,1f); lmBox(x,y+3.3f,z,0.8f,0.8f,0.8f,45,0xfff8c0,1.7f*pulse); break;
            case 4: lmBox(x,y+0.4f,z,1.8f,0.8f,1.8f,0,0x303038,1f); lmBox(x,y+1.8f,z,0.9f,2.0f,0.6f,0,0x25252d,1f); lmBox(x,y+3.1f,z,0.8f,0.8f,0.8f,0,0x2a2a32,1f); lmBox(x-0.18f,y+3.2f,z+0.42f,0.14f,0.14f,0.05f,0,0xff3030,2f*pulse); lmBox(x+0.18f,y+3.2f,z+0.42f,0.14f,0.14f,0.05f,0,0xff3030,2f*pulse); break;
            case 5: lmBox(x,y+2.6f,z,0.2f,5.2f,0.2f,0,0x6a4a2a,1f); lmBox(x+0.9f,y+4.4f+0.12f*(float)Math.sin(clock*2.2),z,1.6f,2.2f,0.08f,0,0x2a50b0,1f); lmBox(x+0.9f,y+4.4f,z+0.06f,0.5f,0.7f,0.05f,45,0xe0b040,1.3f); break;
            case 6: lmBox(x,y+0.8f,z,4.0f,0.2f,1.2f,0,0x7a5a30,1f); for(int i=-1;i<=1;i+=2){ lmBox(x+i*1.7f,y+0.4f,z+0.4f,0.2f,0.8f,0.2f,0,0x5a4020,1f); lmBox(x+i*1.7f,y+0.4f,z-0.4f,0.2f,0.8f,0.2f,0,0x5a4020,1f); } for(int i=0;i<5;i++) lmBox(x-1.4f+i*0.7f,y+1.0f,z,0.35f,0.25f,0.35f,0,(i&1)==0?0xd06030:0xe8c070,1f); lmBox(x,y+1.0f,z+0.2f,0.9f,0.12f,0.5f,0,0xc08060,1f); break;
            case 7: lmBox(x,y+1.0f,z,3.0f,2.0f,2.4f,0,0xe8e4d0,1f); lmBox(x,y+2.3f,z,3.2f,0.5f,2.6f,0,0x3a8a5a,1f); lmBox(x,y+0.8f,z+1.25f,1.0f,1.6f,0.1f,0,0x303030,1f); lmBox(x+2.2f,y+1.0f,z,0.12f,2.0f,0.12f,0,0x6a4a2a,1f); lmBox(x+2.2f,y+2.1f,z,0.5f,0.5f,0.08f,0,0xe03030,1.2f); break;
            case 8: lmBox(x,y+0.5f,z,1.8f,1.0f,1.8f,0,0x606068,1f); lmBox(x,y+1.8f,z,0.6f,1.6f,0.6f,0,0x808088,1f); lmBox(x,y+3.0f,z,1.4f,0.35f,0.9f,0,0xe0b020,1.4f*pulse); lmBox(x,y+3.45f,z,0.5f,0.5f,0.5f,45,0xf0d040,1.5f); break; } } }
    private void drawPois(Game g){
        World world=g.world; int rx=World.floorDiv(camX,World.REG),rz=World.floorDiv(camZ,World.REG);
        for(int i=rx-2;i<=rx+2;i++)for(int j=rz-2;j<=rz+2;j++){ World.Poi p=world.poiOfRegion(i,j); if(p==null||p.name==null) continue; boolean own=g.isOwned(p);
            if(g.bases.hasChapel(p)){ Chunk chp=staticModel("hx_church"); if(chp!=null){ boolean built=g.bases.hasChurch(p); float cx=p.x+12f,cz=p.z-10f,sc=built?8f:5.2f; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,cx,g.world.height(cx,cz),cz); Matrix.scaleM(model,0,sc,sc,sc); bind(chp); drawTint(chp,model,0xffffff,built||g.bases.attuned.contains(p.id)?1.08f:0.92f,1f); } }
            bind(cube); // banner pole + flag
            int fc=own?0xffd040:(p.type==World.T_TOWN||p.type==World.T_VILLAGE)?(g.hostile.contains(p.id)?0xd02020:0x4080e0):g.cleared.contains(p.id)?0x808080:0xd02020;
            Matrix.setIdentityM(model,0); Matrix.translateM(model,0,p.x+2.5f,p.y,p.z+2.5f); Matrix.scaleM(model,0,0.18f,7f,0.18f); drawTint(cube,model,0x6a4a2a,1f,1f);
            float wave=(float)Math.sin(System.nanoTime()/3e8+p.x)*8f; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,p.x+2.5f,p.y+5.2f,p.z+2.5f); Matrix.rotateM(model,0,wave,0,1,0); Matrix.translateM(model,0,0.9f,0,0); Matrix.scaleM(model,0,1.8f,1.4f,0.08f); drawTint(cube,model,fc,1.3f,1f);
            if(own){ int sp=g.specialAt(p); if(sp>0){ String[] lk={"hx_tower_a","qv_stable","qv_mill","qv_inn","hx_church","qv_smith"}; float[] ls={7f,8.5f,8f,8f,7.5f,7f}; Chunk lc=staticModel(lk[sp-1]); if(lc!=null){ float lx=p.x-13f,lz=p.z+9f; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,lx,g.world.height(lx,lz),lz); Matrix.scaleM(model,0,ls[sp-1],ls[sp-1],ls[sp-1]); bind(lc); drawTint(lc,model,0xffffff,1f,1f); bind(cube);
                Chunk cr=staticModelT("p_crystal",Defs.RARE_COLOR[sp-1]); if(cr!=null){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,lx,g.world.height(lx,lz)+10f+0.4f*(float)Math.sin(clock*2),lz); Matrix.rotateM(model,0,(float)(clock*40%360),0,1,0); Matrix.scaleM(model,0,2.2f,2.2f,2.2f); bind(cr); drawTint(cr,model,0xffffff,1.4f,1f); bind(cube); } } } }
            // light beam
            GLES20.glDepthMask(false); int bc=own?0xffd040:p.type==World.T_TOWN?0x60a0ff:p.type==World.T_VILLAGE?0x60e080:p.type==World.T_CAMP?0xff5040:p.type==World.T_RUIN?0xc060ff:0xffa030;
            Matrix.setIdentityM(model,0); Matrix.translateM(model,0,p.x,p.y,p.z); Matrix.scaleM(model,0,0.7f,70f,0.7f); drawTint(cube,model,bc,1.8f,0.28f); GLES20.glDepthMask(true);
        }
    }
    private void drawEvents(Game g){ if(g.events.isEmpty()) return; GLES20.glDepthMask(false); float pulse=1f+0.25f*(float)Math.sin(System.nanoTime()/2.5e8);
        for(Game.Ev e:g.events){ int c=Game.EV_COLOR[e.type]; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,e.x,e.y,e.z); Matrix.scaleM(model,0,0.5f,45f,0.5f); drawTint(cube,model,c,1.8f,0.30f);
            Matrix.setIdentityM(model,0); Matrix.translateM(model,0,e.x,e.y+1.2f,e.z); Matrix.rotateM(model,0,(System.nanoTime()/6000000L)%360,0,1,0); Matrix.scaleM(model,0,0.9f*pulse,0.9f*pulse,0.9f*pulse); drawTint(cube,model,c,1.6f,0.85f); }
        GLES20.glDepthMask(true); }
    private final float[] pv=new float[4];

    // ---------------- ships, colonies ----------------
    private final HashMap<String,Chunk> shipMeshes=new HashMap<>(), campMeshes=new HashMap<>();
    private Chunk shipMesh(Sea.Ship s){ String key=s.type+"|"+(s.team==0?0:1)+"|"+(s.ghost?1:0)+"|"+s.legend+"|"+s.elite; Chunk c=shipMeshes.get(key); if(c!=null) return c; MB m=new MB(); if(s.legend==2) buildLeviathan(m); else { buildShip(m,s.type,s.team,s.ghost); if(s.elite>0) buildElite(m,s.type,s.elite); } c=upload(m); shipMeshes.put(key,c); return c; }
    /** gilded prize ships: gold rails, a royal figurehead, stern lanterns and a pennant */
    private void buildElite(MB m,int type,int tier){ float L=Sea.LEN[type],Wd=L*0.3f; int gold=0xffd040,royal=tier==1?0x8a2030:tier==2?0x2a3a8a:0x5a2a7a;
        m.box(Wd*0.5f,1.5f,0,0.18f,0.35f,L*0.66f,0,gold); m.box(-Wd*0.5f,1.5f,0,0.18f,0.35f,L*0.66f,0,gold); m.box(0,0.55f,L*0.5f,0.3f,0.3f,L*0.2f,0,gold); m.box(0,1.2f,L*0.58f,0.5f,0.9f,0.5f,0,gold); m.cone(0,2.1f,L*0.58f,0.4f,0.8f,4,0,royal);
        m.box(0,2.2f,-L*0.46f,0.3f,0.6f,0.3f,0,gold); m.box(Wd*0.4f,2.0f,-L*0.46f,0.3f,0.5f,0.3f,0,gold); m.box(-Wd*0.4f,2.0f,-L*0.46f,0.3f,0.5f,0.3f,0,gold);
        m.box(0,1.45f,0,Wd*0.9f,0.1f,L*0.45f,0,royal); }
    private void buildLeviathan(MB m){
        int skin=0x2c5a4a,skin2=0x3a7060,belly=0x8ab09a;
        m.cone(0,-1.2f,0,6.4f,7.5f,10,0,skin); m.cone(0,5.2f,-0.8f,3.4f,4.5f,8,0,skin2); m.box(0,0.4f,2.6f,5.4f,2.6f,3.6f,0,skin);
        m.box(-1.9f,1.4f,4.2f,0.9f,0.9f,0.5f,0,0xffe060); m.box(1.9f,1.4f,4.2f,0.9f,0.9f,0.5f,0,0xffe060); m.box(-1.9f,1.4f,4.45f,0.3f,0.6f,0.2f,0,0x101010); m.box(1.9f,1.4f,4.45f,0.3f,0.6f,0.2f,0,0x101010);
        for(int i=0;i<4;i++){ float a=-0.9f+i*0.6f; m.cone((float)Math.sin(a)*5f,0.2f,-3.5f+(float)Math.cos(a)*0.5f,0.7f,3.0f,4,0,skin2); }
        for(int k=0;k<8;k++){ float a=k*0.7854f+0.2f; float ca=(float)Math.cos(a),sa=(float)Math.sin(a);
            for(int j=0;j<8;j++){ float r=5.0f+j*1.25f; float h=(float)(Math.sin(j*0.5f+k)*1.2f)+0.3f+(j>4?(j-4)*0.9f:0f); float th=2.0f-j*0.22f; m.box(ca*r,h,sa*r,th,th,th*1.5f,-a,j%2==0?skin:belly); } }
    }
    private void buildShip(MB m,int type,int team,boolean ghost){
        float L=Sea.LEN[type]; boolean fl=type==Sea.FLAG; float Wd=L*(type==Sea.COG||type==Sea.HULK?0.37f:type==Sea.LONGSHIP?0.25f:0.3f);
        int hull=ghost?0x5a7a80:fl?0x23232b:team==0?0x7a5230:0x3a2a22; int hull2=ghost?0x6a8a90:fl?0x33333c:team==0?0x8a6038:0x4a3228; int deck=ghost?0x7a9a9a:0xa88a58; int sail=ghost?0xb0d0d0:fl?0x1c1c22:team==0?0xf0e8d0:0x2c2c2c; int trim=fl?0xffd040:team==0?0xc03030:0xb02020;
        if(type==Sea.COG) sail=0xd8c8a0; if(type==Sea.HULK){ sail=0xb89050; hull=0x6a4a2a; } if(type==Sea.LONGSHIP){ sail=0xc03030; hull=0x5a3a22; } if(type==Sea.CARRACK) sail=0xe8e0d0; if(type==Sea.ARK){ sail=0xfafafa; hull=0xe8e0d0; hull2=0xd8d0c0; }
        m.box(0,-0.6f,0,Wd,2.0f,L*0.62f,0,hull); m.box(0,-0.5f,L*0.40f,Wd*0.78f,1.9f,L*0.14f,0,hull); m.box(0,-0.4f,L*0.47f,Wd*0.52f,1.8f,L*0.10f,0,hull); m.box(0,-0.2f,L*0.53f,Wd*0.26f,1.6f,L*0.07f,0,hull2); m.box(0,-0.5f,-L*0.36f,Wd*0.88f,1.9f,L*0.12f,0,hull);
        m.box(0,1.36f,0,Wd*0.86f,0.06f,L*0.72f,0,deck); m.box(Wd*0.46f,1.4f,0,0.14f,0.55f,L*0.62f,0,hull2); m.box(-Wd*0.46f,1.4f,0,0.14f,0.55f,L*0.62f,0,hull2); m.box(0,1.4f,-L*0.35f,Wd*0.82f,1.3f,L*0.2f,0,hull2); m.box(0,2.6f,-L*0.35f,Wd*0.88f,0.1f,L*0.22f,0,hull); m.box(0,0.9f,0,Wd*1.02f,0.16f,L*0.5f,0,trim);
        int guns=type<=Sea.MOWAR||fl?Sea.CAN[type]+(fl?2:0):Sea.CAN[type]; for(int i=0;i<guns;i++){ float z=guns==1?0f:(-0.30f+0.60f*i/(guns-1))*L; m.box(Wd*0.5f+0.02f,0.45f,z,0.08f,0.5f,0.6f,0,0x101010); m.box(-Wd*0.5f-0.02f,0.45f,z,0.08f,0.5f,0.6f,0,0x101010); }
        m.box(0,1.45f,L*0.58f,0.22f,0.22f,L*0.2f,0,hull2);
        int masts=type==Sea.SLOOP||type==Sea.COG||type==Sea.LONGSHIP||type==Sea.ARK?1:type==Sea.MOWAR||type==Sea.GALLEON||fl||type==Sea.CARRACK?3:2; float MH=L*(type==Sea.LONGSHIP?0.55f:0.72f);
        for(int k=0;k<masts;k++){ float z=masts==1?L*0.05f:(-0.22f+0.44f*k/(masts-1))*L; float h=MH*(k==masts-1&&masts>1?0.85f:1f); m.box(0,1.4f,z,0.36f,h,0.36f,0,0x4a3220); m.box(0,1.4f+h*0.36f,z+0.04f,Wd*(masts>1?1.5f:1.7f),h*0.52f,0.14f,0,sail); m.box(0,1.4f+h*0.9f,z,Wd*1.8f,0.16f,0.16f,0,0x4a3220); m.box(0,1.4f+h*0.88f,z+0.1f,Wd*1.2f,h*0.14f,0.1f,0,trim); m.box(0.55f,1.4f+h,z,1.1f,0.55f,0.06f,0,fl?0x101018:trim); if(fl) m.box(0.55f,1.4f+h+0.2f,z+0.02f,0.5f,0.18f,0.08f,0,0xffd040); }
        if(type==Sea.COG||type==Sea.HULK){ for(int i=0;i<4;i++) m.box((i%2==0?-1:1)*Wd*0.2f,1.4f,-L*0.12f+(i/2)*L*0.2f,Wd*0.3f,0.9f,Wd*0.3f,0.3f*i,i%2==0?0x8a6a3a:0x6a4a2a); if(type==Sea.COG) m.cone(0,1.4f,L*0.22f,Wd*0.32f,1.6f,5,0,0xc8b890); }
        if(type==Sea.LONGSHIP){ for(int i=0;i<6;i++){ float z=(-0.3f+0.6f*i/5)*L; m.box(Wd*0.54f,1.0f,z,0.12f,0.7f,0.9f,0,i%2==0?0xc03030:0xe8e0d0); m.box(-Wd*0.54f,1.0f,z,0.12f,0.7f,0.9f,0,i%2==0?0xc03030:0xe8e0d0); } m.box(0,1.6f,L*0.5f,0.3f,1.8f,0.4f,0,0x3a2a1a); }
        if(type==Sea.CARRACK){ m.box(0,2.7f,L*0.26f,Wd*0.8f,1.5f,L*0.14f,0,hull2); m.box(0,4.2f,-L*0.35f,Wd*0.7f,0.9f,L*0.14f,0,hull2); }
        if(type==Sea.ARK){ m.box(0,1.4f,-L*0.18f,Wd*0.5f,2.2f,L*0.2f,0,0xf0e8d8); m.cone(0,3.6f,-L*0.18f,Wd*0.4f,1.4f,4,0.785f,0xb03030); m.box(0,5.0f,-L*0.18f,0.14f,1.2f,0.14f,0,0xffe080); m.box(0,5.5f,-L*0.18f,0.7f,0.14f,0.14f,0,0xffe080); }
    }
    private void drawSea(Game g){
        Sea sea=g.sea; double tt=System.nanoTime()/1e9;
        for(Sea.Ship s:new ArrayList<>(sea.ships)){ float dx=s.x-camX,dz=s.z-camZ; if(dx*dx+dz*dz>300f*300f) continue; Chunk c=shipMesh(s); float sk=s.sink>0?Math.min(1f,s.sink/3f):0f; float bob=(float)Math.sin(tt*1.6+s.id)*0.14f; float pitch=(float)Math.sin(tt*1.1+s.id*2)*2.2f;
            Matrix.setIdentityM(model,0); Matrix.translateM(model,0,s.x,-0.05f+bob-sk*4f,s.z); Matrix.rotateM(model,0,(float)Math.toDegrees(s.hd),0,1,0); Matrix.rotateM(model,0,pitch+sk*35f,1,0,0); Matrix.rotateM(model,0,sk*22f,0,0,1); bind(c); drawTint(c,model,0xffffff,1f,1f);
            for(int k=0;k<2;k++){ } }
        if(sea.boarding!=null&&sea.flagship!=null){ Sea.Ship f=sea.flagship,o=sea.boarding.foe; float fx=(float)Math.sin(f.hd),fz=(float)Math.cos(f.hd); bind(cube); for(int i=0;i<3;i++){ float off=(i-1)*f.len()*0.22f; float px=(f.x+o.x)/2+fx*off,pz=(f.z+o.z)/2+fz*off; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,px,1.35f,pz); Matrix.rotateM(model,0,(float)Math.toDegrees(f.hd),0,1,0); Matrix.scaleM(model,0,3.2f,0.12f,0.9f); drawTint(cube,model,0x8a6a3a,1f,1f); } }
        bind(cube); for(Sea.Ball b:sea.balls){ Matrix.setIdentityM(model,0); Matrix.translateM(model,0,b.x,b.y,b.z); Matrix.scaleM(model,0,0.42f,0.42f,0.42f); drawTint(cube,model,0x1c1c1c,1f,1f); }
        for(Bases.Camp cp:g.bases.camps){ float dx=cp.x-camX,dz=cp.z-camZ; if(dx*dx+dz*dz>220f*220f) continue; String key=cp.type+"|"+cp.lv; Chunk c=campMeshes.get(key); if(c==null){ MB m=new MB(); buildCamp(m,cp.type,cp.lv); c=upload(m); campMeshes.put(key,c); } Matrix.setIdentityM(model,0); Matrix.translateM(model,0,cp.x,g.world.height(cp.x,cp.z),cp.z); bind(c); drawTint(c,model,0xffffff,1f,1f); }
        bind(cube); }
    private void buildCamp(MB m,int type,int lv){
        int wood=0x7a5a32,wood2=0x5a4024; float R=7f+1.5f*lv; int posts=14+4*lv;
        for(int i=0;i<posts;i++){ float a=i*6.2832f/posts; if(i==0) continue; float px=(float)Math.cos(a)*R,pz=(float)Math.sin(a)*R; float h=type==3?2.6f:type==2?2.4f:1.7f; m.box(px,0,pz,0.4f,h,0.4f,a,wood); if(type==2) m.cone(px,h,pz,0.3f,0.7f,4,0,0x8a6a3a); }
        m.box(0,0,0,0.9f,0.25f,0.9f,0,0x555555); m.cone(0,0.25f,0,0.45f,0.9f,5,0,0xff8030);
        int[] cloth={0xb03030,0x3050a0,0xc0a030,0x308050};
        int tents=2+lv; for(int i=0;i<tents;i++){ float a=0.7f+i*6.2832f/tents; float tx=(float)Math.cos(a)*(R*0.55f),tz=(float)Math.sin(a)*(R*0.55f); m.cone(tx,0,tz,1.9f,2.5f,5,a,cloth[(i+type)%4]); }
        m.box(R*0.2f,0,R*0.2f,0.18f,5.5f,0.18f,0,0x4a3220); m.box(R*0.2f+0.55f,4.4f,R*0.2f,1.1f,0.8f,0.06f,0,type==4?0xfafafa:type==1?0xffd040:type==2?0x802020:0x3060c0);
        if(type==3){ for(int k=0;k<4;k++){ float a=0.785f+k*1.5708f; float tx=(float)Math.cos(a)*R,tz=(float)Math.sin(a)*R; m.box(tx,0,tz,2.6f,5.5f,2.6f,a,0x7a7a80); m.box(tx,5.5f,tz,3.2f,0.5f,3.2f,a,0x5a5a60); m.cone(tx,6f,tz,1.9f,1.6f,4,a,0x8a3030); } }
        if(type==1){ for(int k=0;k<3;k++){ float a=2.2f+k*0.9f; float tx=(float)Math.cos(a)*R*0.62f,tz=(float)Math.sin(a)*R*0.62f; m.box(tx,0,tz,2.2f,1.1f,1.2f,a,wood2); m.box(tx,1.9f,tz,2.6f,0.12f,1.6f,a,cloth[k%4]); m.box(tx,1.1f,tz,0.15f,0.8f,0.15f,a,wood); } }
        if(type==4){ m.box(-R*0.35f,0,-R*0.3f,3.6f,2.8f,4.4f,0.3f,0xf0e8d8); m.cone(-R*0.35f,2.8f,-R*0.3f,2.9f,2.2f,4,0.78f,0xb03030); m.box(-R*0.35f,5.0f,-R*0.3f,0.14f,1.3f,0.14f,0,0xffe080); m.box(-R*0.35f,5.6f,-R*0.3f,0.8f,0.14f,0.14f,0,0xffe080); }
        if(type==0&&lv>=2) m.box(-R*0.3f,0,-R*0.35f,3.2f,2.0f,3.0f,0.2f,wood2);
        if(type==2){ for(int k=0;k<4;k++){ float a=k*1.57f+0.3f; m.box((float)Math.cos(a)*(R+1.1f),0,(float)Math.sin(a)*(R+1.1f),0.2f,3.2f,0.2f,0,0x3a2a1a); m.blob((float)Math.cos(a)*(R+1.1f),3.4f,(float)Math.sin(a)*(R+1.1f),0.35f,0.35f,0.35f,6,k,0xe8e0d0); } }
    }

    // ---------------- arena ring and crowd ----------------
    private Chunk arenaRing; private final Chunk[] arenaCrowd=new Chunk[3];
    private void buildArena(){ MB m=new MB(); MB[] g3={new MB(),new MB(),new MB()}; buildArenaMesh(m,g3); arenaRing=upload(m); for(int k=0;k<3;k++) arenaCrowd[k]=upload(g3[k]); }
    void buildArenaMesh(MB m,MB[] g3){ float R=Game.ARENA_R; int segs=64;
        for(int i=0;i<segs;i++){ float a=i*6.2832f/segs; float cx=(float)Math.cos(a)*R,cz=(float)Math.sin(a)*R; float rot=-a+1.5708f; boolean gate=(i%16==0);
            m.box(cx,-3f,cz,R*0.105f,gate?5.6f:6.4f,1.2f,rot,i%2==0?0x8a8478:0x7a7468); m.box(cx,3.4f,cz,R*0.108f,0.35f,1.5f,rot,0x5a5448);
            // seating tiers
            float r2=R+2.2f,r3=R+4.4f; m.box((float)Math.cos(a)*r2,-3f,(float)Math.sin(a)*r2,R*0.115f,4.4f,2.2f,rot,0x6a5a42); m.box((float)Math.cos(a)*r3,-3f,(float)Math.sin(a)*r3,R*0.125f,6.4f,2.2f,rot,0x5a4a34);
            if(i%8==4){ m.box((float)Math.cos(a)*(R+0.2f),3.4f,(float)Math.sin(a)*(R+0.2f),0.16f,3.2f,0.16f,0,0x4a3220); m.box((float)Math.cos(a)*(R+0.2f)+0.5f*(float)Math.cos(a+1.57f),5.4f,(float)Math.sin(a)*(R+0.2f)+0.5f*(float)Math.sin(a+1.57f),1.0f,1.0f,0.06f,rot,i%16==4?0xb02828:0x2848a8); m.cone((float)Math.cos(a)*(R+0.2f),6.7f,(float)Math.sin(a)*(R+0.2f),0.3f,0.5f,4,0,0xff9030); } }
        Random rr=new Random(11); int[] cloth={0xb03030,0x3050a0,0xc0a030,0x308050,0x8a4aa0,0xd07030,0x709090};
        for(int row=0;row<2;row++){ int n=row==0?230:290; float rad=R+(row==0?2.2f:4.4f),h=row==0?1.85f:3.35f; for(int i=0;i<n;i++){ float a=(i+rr.nextFloat()*0.4f)*6.2832f/n; float cx=(float)Math.cos(a)*rad,cz=(float)Math.sin(a)*rad; float rot=-a+1.5708f+3.1416f; MB mm=g3[(i+row)%3]; int cl=cloth[rr.nextInt(cloth.length)]; int skin=rr.nextInt(3)==0?0xd8b090:rr.nextInt(2)==0?0xb08060:0x8a6040;
                mm.box(cx,h,cz,0.7f,0.95f,0.4f,rot,cl); mm.box(cx,h+0.95f,cz,0.45f,0.45f,0.45f,rot,skin); mm.box(cx,h+1.4f,cz,0.5f,0.14f,0.5f,rot,rr.nextBoolean()?0x3a2a1a:0x5a3a22);
                float ax=(float)Math.cos(a+1.5708f)*0.5f,az=(float)Math.sin(a+1.5708f)*0.5f; mm.box(cx+ax,h+0.8f,cz+az,0.2f,0.9f,0.2f,rot,skin); mm.box(cx-ax,h+0.8f,cz-az,0.2f,0.9f,0.2f,rot,skin); } }
    }
    private void drawArena(Game g){ if(g.arenaWave<=0) return; if(arenaRing==null) buildArena(); double tt=System.nanoTime()/1e9; float y=g.arenaFloor;
        Matrix.setIdentityM(model,0); Matrix.translateM(model,0,g.arenaCx,y,g.arenaCz); bind(arenaRing); drawTint(arenaRing,model,0xffffff,1f,1f);
        float cheer=g.arenaCheer>0?1f:0.35f; for(int k=0;k<3;k++){ float up=Math.max(0f,(float)Math.sin(tt*(g.arenaCheer>0?9:4)+k*2.1))*0.55f*cheer; Matrix.setIdentityM(model,0); Matrix.translateM(model,0,g.arenaCx,y+up,g.arenaCz); bind(arenaCrowd[k]); drawTint(arenaCrowd[k],model,0xffffff,1f,1f); }
        bind(cube); }
    private boolean project(float x,float y,float z,float[] out){ pv[0]=x;pv[1]=y;pv[2]=z;pv[3]=1; float[] r=new float[4]; Matrix.multiplyMV(r,0,vp,0,pv,0); if(r[3]<=0.1f) return false; out[0]=(r[0]/r[3]*0.5f+0.5f)*w; out[1]=(1-(r[1]/r[3]*0.5f+0.5f))*h; return out[0]>-50&&out[0]<w+50&&out[1]>-50&&out[1]<h+50; }
    private void buildHud(Game g,World world,float dt){
        HudData d=new HudData(); float[] s=new float[2];
        for(Game.Unit u:g.units){ if(u.dead||u.kind!=2) continue; float dx=u.x-g.active.x,dz=u.z-g.active.z; if(dx*dx+dz*dz>35*35) continue; if(u.hp>=u.maxhp&&!u.boss&&dx*dx+dz*dz>18*18) continue;
            if(project(u.x,u.y+2.3f*(u.kind==2?u.fc().scale:1f),u.z,s)){ Bar b=new Bar(); b.x=s[0];b.y=s[1];b.frac=u.hp/u.maxhp;b.name=u.name;b.ally=false;b.boss=u.boss||u.nem>0;b.level=u.level; b.tag=g.statusTag(u); b.poise=g.poiseFrac(u); d.bars.add(b); } }
        for(Game.Unit u:g.units){ if(u.dead||u.kind==2||u==g.active) continue; if(u.kind==3||(u.kind==1&&u.rank<2&&!u.beast&&!u.undead)) continue; if(project(u.x,u.y+2.3f,u.z,s)){ Bar b=new Bar(); b.x=s[0];b.y=s[1];b.frac=u.hp/u.maxhp;b.name=u.beast?u.name+" (tamed)":u.kind==0&&u.fcls>=0?u.name+" ("+Defs.FOE[u.fcls].name+" form)":u.undead?"☠ "+u.name:u.kind==1?Nemesis.stars(u.rank)+" "+u.name:u.name;b.ally=true;b.level=u.level; b.tag=g.statusTag(u); b.poise=g.poiseFrac(u); d.bars.add(b); } }
        for(Game.Unit fu:g.folk.figures(g.active.x,g.active.z,40f)){ if(project(fu.x,fu.y+2.4f,fu.z,s)){ Folk.Npc fn=g.folk.npcOf(fu); if(fn==null) continue; int mk=g.folk.npcMark(fn); TextP tp=new TextP(); tp.x=s[0];tp.y=s[1]; tp.s=(mk==1?"! ":mk==2?"? ":"")+fn.name; tp.color=mk==1?0xffffd040:mk==2?0xff60ff80:0xffd8d8d8; d.texts.add(tp); } }
        for(Sea.Ship sh:g.sea.ships){ if(sh.sink>0||sh.hp<=0) continue; float dx=sh.x-camX,dz=sh.z-camZ; if(dx*dx+dz*dz>160f*160f) continue; if(sh.team==0&&sh==g.sea.flagship&&g.sea.sailing) continue; if(project(sh.x,7f+sh.len()*0.25f,sh.z,s)){ Bar b=new Bar(); b.x=s[0];b.y=s[1];b.frac=sh.hp/Math.max(1f,sh.maxhp);b.name=sh.name;b.ally=sh.team==0;b.boss=sh.ghost;b.level=sh.lvl; d.bars.add(b); } }
        for(Game.FText t:g.texts){ if(project(t.x,t.y,t.z,s)){ TextP p=new TextP(); p.x=s[0];p.y=s[1];p.s=t.s;p.color=t.color; d.texts.add(p); } }
        miniT-=dt; d.miniCx=g.active.x; d.miniCz=g.active.z; d.mScale=6f; d.mw=40; d.mh=40;
        if(miniT<=0||miniBuf==null){ miniT=0.6f; for(int j=0;j<40;j++)for(int i=0;i<40;i++){ float wx=g.active.x+(i-20)*6f,wz=g.active.z+(j-20)*6f; int c=world.terrainColor(wx,wz); miniBuf[j*40+i]=0xff000000|c; } miniSnapshot=miniBuf.clone(); }
        d.mini=miniSnapshot;
        for(float[] fm:g.folk.markers()){ if(fm[2]>2.5f) continue; float dx=fm[0]-g.active.x,dz=fm[1]-g.active.z; if(Math.abs(dx)>115||Math.abs(dz)>115) continue; Mark m=new Mark(); m.x=fm[0];m.y=fm[1]; m.kind=14; m.color=fm[2]==2f?0x60ff80:0xffd040; d.marks.add(m); }
        int rx=World.floorDiv(g.active.x,World.REG),rz=World.floorDiv(g.active.z,World.REG);
        for(int i=rx-1;i<=rx+1;i++)for(int j=rz-1;j<=rz+1;j++){ World.Poi p=world.poiOfRegion(i,j); if(p==null||p.name==null) continue; Mark m=new Mark(); m.x=p.x;m.y=p.z; m.kind=p.type; m.color=g.isOwned(p)?0xffd040:p.type==World.T_TOWN?0x60a0ff:p.type==World.T_VILLAGE?0x60e080:g.cleared.contains(p.id)?0x909090:p.type==World.T_CAMP?0xff5040:p.type==World.T_RUIN?0xc060ff:0xffa030; d.marks.add(m); }
        for(Game.Unit u:g.units){ if(u.dead) continue; float dx=u.x-g.active.x,dz=u.z-g.active.z; if(Math.abs(dx)>115||Math.abs(dz)>115) continue; if(u.kind==2&&dx*dx+dz*dz>60*60) continue; Mark m=new Mark(); m.x=u.x;m.y=u.z;m.kind=10+(u.kind==2?1:0); m.color=u.kind==2?0xff3030:u==g.active?0xffffff:0x60ff60; d.marks.add(m); }
        for(Game.Team t:g.teams){ if(t.real||t.crew) continue; float dx=t.x-g.active.x,dz=t.z-g.active.z; if(Math.abs(dx)>115||Math.abs(dz)>115) continue; Mark m=new Mark(); m.x=t.x;m.y=t.z;m.kind=12;m.color=t.leader==null?0xff9a30:0x40d0ff; d.marks.add(m); }
        for(Game.Ev e:g.events){ float dx=e.x-g.active.x,dz=e.z-g.active.z; if(Math.abs(dx)>115||Math.abs(dz)>115) continue; Mark m=new Mark(); m.x=e.x;m.y=e.z;m.kind=13;m.color=Game.EV_COLOR[e.type]; d.marks.add(m); }
        hud=d;
    }
    private int[] miniSnapshot=new int[40*40];

    /** ray-cast a screen position onto the ground (UI thread). Returns {x,z} or null. */
    public float[] screenToGround(float sx,float sy,float planeY){
        float[] iv=invVP; if(iv==null) return null; float nx=sx/w*2-1, ny=1-sy/h*2; float[] a=new float[4],b=new float[4]; float[] p0={nx,ny,-1,1},p1={nx,ny,1,1};
        Matrix.multiplyMV(a,0,iv,0,p0,0); Matrix.multiplyMV(b,0,iv,0,p1,0); for(int i=0;i<3;i++){ a[i]/=a[3]; b[i]/=b[3]; }
        float dy=b[1]-a[1]; if(Math.abs(dy)<1e-5f) return null; float t=(planeY-a[1])/dy; if(t<0) return null; return new float[]{a[0]+(b[0]-a[0])*t,a[2]+(b[2]-a[2])*t};
    }
    static int blend(int a,int b,float t){ int r=(int)(((a>>16)&255)*(1-t)+((b>>16)&255)*t),g=(int)(((a>>8)&255)*(1-t)+((b>>8)&255)*t),bl=(int)((a&255)*(1-t)+(b&255)*t); return (r<<16)|(g<<8)|bl; }
}
