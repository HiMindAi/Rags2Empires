package com.ragsempire;
import java.util.*;

/** Infinite deterministic world: terrain, biomes, regions with points of interest, scenery features. */
public final class World {
    public static final int CH=32, REG=192;
    public static final int T_TOWN=0,T_VILLAGE=1,T_CAMP=2,T_RUIN=3,T_FORT=4;
    public static final String[] TYPE_NAME={"Town","Village","Bandit Camp","Ruins","Fort"};
    public static final int B_WATER=0,B_SAND=1,B_GRASS=2,B_FOREST=3,B_DESERT=4,B_SNOW=5,B_ROCK=6,B_SWAMP=7,B_JUNGLE=8,B_SAVANNA=9,B_BADLANDS=10,B_VOLCANIC=11,B_ICE=12,B_FEY=13;
    public static final int K_TREE=0,K_PINE=1,K_CACTUS=2,K_ROCK=3,K_BUSH=4,K_HOUSE=5,K_TOWER=6,K_WALL=7,K_TENT=8,K_FIRE=9,K_KEEP=10,K_PILLAR=11,K_STALL=12,K_CHEST=13,K_SHROOM=14,K_CRYSTAL=15,K_MESA=16,K_PROP=17;
    /** prop variants: 0 barrel 1 keg 2 crates 3 bags 4 trunk 5 table 6 rubble 7 hay 8 well 9 bench 10 cauldron 11 dummy 12 target 13 banner 14 cart 15 gazebo 16 bell tower 17 fence */
    static final int[] PV_TOWN={0,1,2,3,4,7,8,9,10,14,15,16,17}, PV_CAMP={0,1,2,4,7,9,10,11,12,17}, PV_FORT={0,2,3,11,12,13,11,12,13,17};

    public static final class Feature { public int kind; public float x,y,z,rot,scale,r; public int color; }
    public static final class Poi {
        public int type,rx,rz,level,realm,biome; public float x,y,z; public String name,id;
        public Feature[] feats;
        public float dist(float px,float pz){ float dx=px-x,dz=pz-z; return (float)Math.sqrt(dx*dx+dz*dz); }
    }

    public final long seed;
    private final HashMap<Long,Poi> pois=new HashMap<>();
    private final HashMap<Long,Feature[]> feats=new HashMap<>();
    private static final Poi NONE=new Poi();

    public World(long seed){ this.seed=seed; }

    // ---- noise --------------------------------------------------------
    static int hash(int a,int b,long s){
        long h=a*0x9E3779B97F4A7C15L ^ b*0xC2B2AE3D27D4EB4FL ^ s*0x165667B19E3779F9L;
        h^=h>>>33; h*=0xFF51AFD7ED558CCDL; h^=h>>>33; h*=0xC4CEB9FE1A85EC53L; h^=h>>>33; return (int)h;
    }
    static float rnd(int a,int b,long s){ return (hash(a,b,s)>>>8)/16777216f; }
    float vnoise(float x,float z,long salt){
        int xi=(int)Math.floor(x), zi=(int)Math.floor(z); float fx=x-xi, fz=z-zi;
        fx=fx*fx*(3-2*fx); fz=fz*fz*(3-2*fz);
        float a=rnd(xi,zi,seed+salt),b=rnd(xi+1,zi,seed+salt),c=rnd(xi,zi+1,seed+salt),d=rnd(xi+1,zi+1,seed+salt);
        return (a+(b-a)*fx)+((c+(d-c)*fx)-(a+(b-a)*fx))*fz;
    }
    float fbm(float x,float z,long salt,int oct){
        float s=0,a=0.5f,n=0; for(int i=0;i<oct;i++){ s+=a*vnoise(x,z,salt+i*131); n+=a; x*=2.03f; z*=2.03f; a*=0.5f; } return s/n;
    }

    public float baseH(float x,float z){
        float cont=fbm(x/420f,z/420f,11,3);               // continents
        float hills=fbm(x/85f,z/85f,23,4);
        float h=(cont-0.46f)*34f + (hills-0.5f)*16f;
        float d=(float)Math.sqrt(x*x+z*z);
        h+=Math.max(0,1-d/260f)*9f;                       // keep the starting region dry land
        { float w=Math.max(0f,Math.min(1f,(250f-d)/140f)); w=w*w*(3f-2f*w); float floor=5f+(hills-0.5f)*5f; if(h<floor) h+=(floor-h)*w; }   // guaranteed dry start
        return h;
    }
    public float temp(float x,float z){ return fbm(x/600f+50,z/600f-30,41,2); }
    public float forest(float x,float z){ return fbm(x/70f,z/70f,57,3); }

    /** moving ship decks (boarding): {cx,cz,halfLen,halfWid,cos,sin,y}. Walkable and flat while present. */
    public volatile float[][] decks=new float[0][];
    public float deckAt(float x,float z){ float[][] ds=decks; for(float[] d:ds){ float dx=x-d[0],dz=z-d[1]; float lf=dx*d[4]+dz*d[5], lt=-dx*d[5]+dz*d[4]; if(Math.abs(lf)<=d[2]&&Math.abs(lt)<=d[3]) return d[6]; } return Float.NaN; }
    public float height(float x,float z){ if(decks.length>0){ float y=deckAt(x,z); if(y==y) return y; } return terrainHeight(x,z); }
    /** the colosseum grounds: {cx,cz,radius,floorY,flooded(0/1)} while a tournament is on, else null */
    public volatile float[] basin;
    public boolean inBasin(float x,float z,float pad){ float[] b=basin; if(b==null) return false; float dx=x-b[0],dz=z-b[1]; float r=b[2]+pad; return dx*dx+dz*dz<=r*r; }
    public float terrainHeight(float x,float z){
        float[] b=basin; if(b==null) return rawHeight(x,z);
        float dx=x-b[0],dz=z-b[1]; float d=(float)Math.sqrt(dx*dx+dz*dz),R=b[2]; if(d>=R+10f) return rawHeight(x,z); float fy=b[3];
        if(d<=R){ if(b[4]>0f){ float bed=-3.6f; if(d<R-6f) return bed; if(d<R-2f){ float t=(d-(R-6f))/4f; t=t*t*(3-2*t); return bed+(fy-bed)*t; } } return fy; }
        float t=(d-R)/10f; t=t*t*(3-2*t); return fy+(rawHeight(x,z)-fy)*t;
    }
    public float rawHeight(float x,float z){
        float h=baseH(x,z);
        Poi p=poiNear(x,z);
        if(p!=null){ float d=p.dist(x,z); float R0=22,R1=36;
            if(d<R1){ float t=d<=R0?1:1-(d-R0)/(R1-R0); t=t*t*(3-2*t); h+= (p.y-h)*t; } }
        return h;
    }
    public float moist(float x,float z){ return fbm(x/500f-70,z/500f+20,67,2); }
    public float vol(float x,float z){ return fbm(x/380f+10,z/380f+90,71,2); }
    public float mystic(float x,float z){ return fbm(x/300f-33,z/300f+44,73,2); }
    static final float STARTER=320f;
    /** lava pools in Ashlands: impassable */
    public boolean lava(float x,float z){
        if(x*x+z*z<STARTER*STARTER||vol(x,z)<=0.69f) return false; { int tb=terraAt(x,z); if(tb>=0&&tb!=B_VOLCANIC) return false; } if(vnoise(x/14f,z/14f,91)<=0.74f) return false;
        if(height(x,z)<=2f) return false; Poi p=poiNear(x,z); return p==null||p.dist(x,z)>46f;
    }
    /** regions remade by a Terraform Tower: region key -> biome */
    public final java.util.concurrent.ConcurrentHashMap<Long,Integer> terra=new java.util.concurrent.ConcurrentHashMap<>();
    public static long rkey(int rx,int rz){ return ((long)rx<<32)^(rz&0xffffffffL); }
    public void setTerra(int rx,int rz,int b){ long k=rkey(rx,rz); if(b<0) terra.remove(k); else terra.put(k,b); Poi p=pois.get(k); if(p!=null&&p!=NONE) p.biome=biomeAt(p.x,p.z,p.y); }
    int terraAt(float x,float z){ if(terra.isEmpty()) return -1; Integer b=terra.get(rkey(floorDiv(x,REG),floorDiv(z,REG))); return b==null?-1:b; }
    public int biome(float x,float z){ return biomeAt(x,z,height(x,z)); }
    public int biomeAt(float x,float z,float h){
        if(h<-0.2f) return B_WATER; if(h<0.9f) return B_SAND;
        { int tb=terraAt(x,z); if(tb>=0) return tb; }
        float t=temp(x,z);
        if(x*x+z*z>=STARTER*STARTER){ float m=moist(x,z);
            if(h>2f&&vol(x,z)>0.69f) return B_VOLCANIC;
            if(h<=17f&&t<0.30f&&vnoise(x/110f,z/110f,81)>0.45f) return B_ICE;
            if(h<12f&&t>0.34f&&t<0.72f&&mystic(x,z)>0.645f) return B_FEY;
            if(h<5f&&m>0.54f&&t>0.34f&&t<=0.72f) return B_SWAMP;
            if(t>0.56f&&m>0.52f&&h<11f) return t>0.66f&&m>0.58f?B_BADLANDS:B_JUNGLE;
            if(t>0.64f&&m>0.50f) return B_BADLANDS;
            if(t>0.53f&&m<0.49f&&h<11f&&t<=0.68f) return B_SAVANNA;
        }
        if(h>17f||t<0.30f) return B_SNOW;
        if(t>0.70f) return B_DESERT;
        if(h>12f) return B_ROCK;
        return forest(x,z)>0.55f?B_FOREST:B_GRASS;
    }
    public static int mix(int a,int b,float t){ if(t<=0) return a; if(t>=1) return b; int r=(int)(((a>>16)&255)*(1-t)+((b>>16)&255)*t),g=(int)(((a>>8)&255)*(1-t)+((b>>8)&255)*t),bl=(int)((a&255)*(1-t)+(b&255)*t); return (r<<16)|(g<<8)|bl; }
    /** soft-edged biome colour with meadow/dirt patches */
    public int terrainColor(float x,float z){
        { float[] b=basin; if(b!=null){ float dx=x-b[0],dz=z-b[1]; if(dx*dx+dz*dz<=b[2]*b[2]) return 0xc8b078; } }
        int c=baseColor(x,z); float d=7f; int n1=baseColor(x+d,z),n2=baseColor(x-d,z),n3=baseColor(x,z+d),n4=baseColor(x,z-d);
        c=mix(c,n1,0.18f); c=mix(c,n2,0.18f); c=mix(c,n3,0.18f); c=mix(c,n4,0.18f);
        int b=biome(x,z);
        if(b==B_GRASS||b==B_FOREST){ float p=vnoise(x*0.045f,z*0.045f,31); c=mix(c,p>0.5f?0x7aa040:0x2f6a30,Math.abs(p-0.5f)*0.9f); float q=vnoise(x*0.11f,z*0.11f,57); if(q>0.76f) c=mix(c,b==B_FOREST?0x4a3a22:0x7a6038,Math.min(1,(q-0.76f)*5)); float fl=vnoise(x*0.9f,z*0.9f,13); if(b==B_GRASS&&fl>0.93f) c=mix(c,(Math.abs(hash((int)(x*0.9f),(int)(z*0.9f),5))%3==0)?0xe8d84a:0xe8e8f0,0.7f); }
        else if(b==B_DESERT){ float p=vnoise(x*0.06f,z*0.06f,41); c=mix(c,p>0.5f?0xe6c47c:0xb8904e,Math.abs(p-0.5f)*0.8f); }
        else if(b==B_SNOW){ float p=vnoise(x*0.08f,z*0.08f,43); c=mix(c,0xc8d8ea,p*0.35f); }
        return c;
    }
    /** steep ground shows bare rock */
    public static int slopeTint(int c,float slope){ return slope>0.7f?mix(c,0x75706a,Math.min(0.85f,(slope-0.7f)*1.4f)):c; }
    int baseColor(float x,float z){
        int b=biome(x,z); float n=vnoise(x*0.7f,z*0.7f,99)*0.18f-0.09f; int c;
        switch(b){ case B_WATER: c=0x2a5a80; break; case B_SAND: c=0xd8c88a; break; case B_FOREST: c=0x2f6a2a; break;
            case B_DESERT: c=0xd9b36a; break; case B_SNOW: c=0xf0f4f8; break; case B_ROCK: c=0x7a7670; break;
            case B_SWAMP: c=vnoise(x*0.05f,z*0.05f,61)>0.6f?0x2a4a48:0x3d5a34; break; case B_JUNGLE: c=0x1f7a32; break; case B_SAVANNA: c=0xb4a24a; break;
            case B_BADLANDS: { float band=(float)Math.sin(height(x,z)*1.9f); c=band>0.2f?0xd8956a:band>-0.4f?0xb4562c:0x8a3e22; break; }
            case B_VOLCANIC: c=lava(x,z)?(vnoise(x*0.3f,z*0.3f,93)>0.5f?0xff7a18:0xffa030):(lavaNear(x,z)?0x7a2a14:0x2e2a2c); break;
            case B_ICE: c=vnoise(x*0.04f,z*0.04f,83)>0.62f?0x8cc4e0:0xbfe4f2; break;
            case B_FEY: c=vnoise(x*0.04f,z*0.04f,85)>0.5f?0x5a6ac8:0x40b898; break;
            default: c=0x4a8a3a; }
        int r=(c>>16)&255,g=(c>>8)&255,bl=c&255; float k=1+n;
        return (clamp(r*k)<<16)|(clamp(g*k)<<8)|clamp(bl*k);
    }
    boolean lavaNear(float x,float z){ return lava(x+4,z)||lava(x-4,z)||lava(x,z+4)||lava(x,z-4); }
    static int clamp(float v){ return v<0?0:v>255?255:(int)v; }
    /** heroes and soldiers can swim where the water is not too deep */
    public boolean swimmable(float x,float z){ if(decks.length>0&&deckAt(x,z)==deckAt(x,z)) return true; return terrainHeight(x,z)>-3.4f&&!lava(x,z); }
    public boolean walkable(float x,float z){ if(decks.length>0&&deckAt(x,z)==deckAt(x,z)) return true; return terrainHeight(x,z)>-0.2f&&!lava(x,z); }

    // ---- regions & points of interest ------------------------------------
    public static int floorDiv(float v,int d){ return (int)Math.floor(v/d); }
    public int realmAt(float x,float z){ int rx=floorDiv(x,REG*3), rz=floorDiv(z,REG*3); return (hash(rx,rz,seed+7)&0x7fffffff)%Defs.REALM.length; }
    public Poi poiNear(float x,float z){ Poi p=poiOfRegion(floorDiv(x,REG),floorDiv(z,REG)); return p==NONE?null:p; }
    public Poi poiOfRegion(int rx,int rz){
        long key=((long)rx<<32)^(rz&0xffffffffL); Poi p=pois.get(key); if(p!=null) return p;
        p=makePoi(rx,rz); pois.put(key,p); return p;
    }
    static final String[] SYL1={"Ash","Black","Bran","Cold","Dun","Elm","Frost","Grim","High","Iron","Kings","Lang","Mor","North","Oak","Raven","Stone","Thorn","Wolf","Wind","Red","Gold","Mist","Storm"};
    static final String[] SYL2={"ford","gate","hold","wick","vale","ton","mere","haven","watch","fell","crest","burg","moor","bridge","stead","reach"};
    public static final String[] LAIR={"","","","","","","","Sunken Temple","Vine Ziggurat","Bone Hollow","Abandoned Mine","Ember Forge","Frost Crypt","Moonwell Shrine"};
    public static final String[] LAIR_BOSS={"","","","","","","","Bog Witch","Alpha Mauler","Warlord of Bones","Mine Tyrant","Magma Colossus","Frost Lich","Moonwraith"};
    public static boolean isLair(Poi p){ return p.type==T_RUIN&&p.biome>=B_SWAMP; }
    public static String typeName(Poi p){ return isLair(p)?LAIR[p.biome]:TYPE_NAME[p.type]; }
    public static String placeName(int h){ h&=0x7fffffff; return SYL1[h%SYL1.length]+SYL2[(h/31)%SYL2.length]; }

    private Poi makePoi(int rx,int rz){
        boolean origin=rx==0&&rz==0;
        float roll=rnd(rx,rz,seed+3);
        if(!origin&&roll<0.10f) return NONE;
        Poi p=new Poi(); p.rx=rx;p.rz=rz;p.id=rx+","+rz;
        boolean ok=false;
        for(int i=0;i<8&&!ok;i++){
            float jx=40+rnd(rx,rz,seed+100+i*2)*(REG-80), jz=40+rnd(rx,rz,seed+101+i*2)*(REG-80);
            p.x=rx*REG+jx; p.z=rz*REG+jz;
            if(origin){ p.x=30; p.z=30; }
            p.y=baseH(p.x,p.z);
            ok=p.y>2.5f&&p.y<13f;
            // flat enough
            if(ok){ for(int k=0;k<4;k++){ float ax=(float)Math.cos(k*1.57f)*20,az=(float)Math.sin(k*1.57f)*20; if(Math.abs(baseH(p.x+ax,p.z+az)-p.y)>7f) ok=false; } }
            if(origin) ok=true;
        }
        if(!ok) return NONE;
        p.biome=biomeAt(p.x,p.z,p.y); boolean special=p.biome>=B_SWAMP;
        float t=rnd(rx,rz,seed+5);
        if(special&&!origin) t=t<0.12f?0.1f:t<0.25f?0.3f:t<0.45f?0.5f:t<0.85f?0.8f:0.95f;
        p.type= origin?T_VILLAGE : t<0.18f?T_TOWN : t<0.38f?T_VILLAGE : t<0.70f?T_CAMP : t<0.85f?T_RUIN : T_FORT;
        float dist=(float)Math.sqrt(p.x*p.x+p.z*p.z);
        p.level=1+(int)(dist/130f)+(p.type==T_FORT?3:0)+(p.type==T_RUIN?1:0);
        if(p.type==T_TOWN||p.type==T_VILLAGE) p.level=Math.max(1,p.level-1);
        p.realm=realmAt(p.x,p.z);
        p.name=origin?"Mudgate":placeName(hash(rx,rz,seed+9));
        p.feats=buildStructure(p);
        return p;
    }
    private Feature f(int kind,float x,float z,float rot,float scale,float r,int color,float baseY){
        Feature F=new Feature(); F.kind=kind;F.x=x;F.z=z;F.y=baseY;F.rot=rot;F.scale=scale;F.r=r;F.color=color; return F; }
    private Feature[] buildStructure(Poi p){
        ArrayList<Feature> L=new ArrayList<>(); Random r=new Random(hash(p.rx,p.rz,seed+77));
        int roofs[]={0xa04030,0x8a5a30,0x607080,0x7a3a3a};
        switch(p.type){
        case T_TOWN: case T_VILLAGE: {
            int n=p.type==T_TOWN?12:6; float R=p.type==T_TOWN?15:10;
            for(int i=0;i<n;i++){ float a=(float)(i*6.2832/n)+r.nextFloat()*0.2f; float d=R*(0.75f+0.3f*r.nextFloat());
                L.add(f(K_HOUSE,p.x+(float)Math.cos(a)*d,p.z+(float)Math.sin(a)*d,a,0.9f+r.nextFloat()*0.4f,3.2f,roofs[r.nextInt(roofs.length)],p.y)); }
            L.add(f(K_STALL,p.x+3,p.z-2,0.4f,1f,1.3f,0xd04040,p.y)); L.add(f(K_STALL,p.x-3.5f,p.z+1,-0.3f,1f,1.3f,0x4060d0,p.y));
            L.add(f(K_FIRE,p.x,p.z,0,0.8f,0.7f,0xff9020,p.y));
            for(int i=0;i<(p.type==T_TOWN?9:5);i++){ float a=r.nextFloat()*6.2832f,d=5+r.nextFloat()*(R-8); L.add(f(K_PROP,p.x+(float)Math.cos(a)*d,p.z+(float)Math.sin(a)*d,r.nextFloat()*6.28f,0.9f+r.nextFloat()*0.3f,0.9f,PV_TOWN[r.nextInt(PV_TOWN.length)],p.y)); }
            if(p.type==T_TOWN){ L.add(f(K_KEEP,p.x,p.z+R+7,0,1.3f,6f,0x9a9690,p.y));
                for(int i=0;i<8;i++){ float a=(float)(i*6.2832/8); L.add(f(K_WALL,p.x+(float)Math.cos(a)*24,p.z+(float)Math.sin(a)*24,a+1.57f,1f,2.2f,0x8a8680,p.y)); } }
            break; }
        case T_CAMP: {
            for(int i=0;i<5;i++){ float a=(float)(i*1.2566+r.nextFloat()*0.3f),d=6+r.nextFloat()*3; L.add(f(K_TENT,p.x+(float)Math.cos(a)*d,p.z+(float)Math.sin(a)*d,a,1f,2.2f,r.nextBoolean()?0x8a3a2a:0x6a5a3a,p.y)); }
            L.add(f(K_FIRE,p.x,p.z,0,1f,0.8f,0xff8020,p.y)); L.add(f(K_CHEST,p.x+2,p.z+1.5f,0.5f,1f,0.8f,0x8a5a20,p.y));
            for(int i=0;i<4;i++){ float a=r.nextFloat()*6.2832f,d=3+r.nextFloat()*2; L.add(f(K_PROP,p.x+(float)Math.cos(a)*d,p.z+(float)Math.sin(a)*d,r.nextFloat()*6.28f,0.9f,0.9f,PV_CAMP[r.nextInt(PV_CAMP.length)],p.y)); }
            break; }
        case T_RUIN: {
            for(int i=0;i<9;i++){ float a=(float)(i*0.698+r.nextFloat()*0.3f),d=7+r.nextFloat()*5; L.add(f(K_PILLAR,p.x+(float)Math.cos(a)*d,p.z+(float)Math.sin(a)*d,a,0.7f+r.nextFloat()*0.8f,1.0f,0x8a8a84,p.y)); }
            L.add(f(K_CHEST,p.x,p.z,0,1.3f,1.0f,0x7a4aa0,p.y));
            for(int i=0;i<6;i++){ float a=r.nextFloat()*6.2832f,d=3+r.nextFloat()*9; L.add(f(K_PROP,p.x+(float)Math.cos(a)*d,p.z+(float)Math.sin(a)*d,r.nextFloat()*6.28f,1.3f+r.nextFloat()*0.6f,1.4f,6,p.y)); }
            break; }
        case T_FORT: {
            for(int i=0;i<12;i++){ float a=(float)(i*0.5236); L.add(f(K_WALL,p.x+(float)Math.cos(a)*16,p.z+(float)Math.sin(a)*16,a+1.57f,0.9f,2.4f,0x7a7670,p.y)); }
            for(int i=0;i<4;i++){ float a=(float)(i*1.5708+0.785); L.add(f(K_TOWER,p.x+(float)Math.cos(a)*16.5f,p.z+(float)Math.sin(a)*16.5f,a,1f,2.6f,0x8a8680,p.y)); }
            L.add(f(K_KEEP,p.x,p.z,0,1.4f,6.5f,0x7a7670,p.y)); L.add(f(K_FIRE,p.x+9,p.z,0,1f,0.8f,0xff8020,p.y));
            for(int i=0;i<6;i++){ float a=r.nextFloat()*6.2832f,d=4+r.nextFloat()*7; L.add(f(K_PROP,p.x+(float)Math.cos(a)*d,p.z+(float)Math.sin(a)*d,r.nextFloat()*6.28f,1f,0.9f,PV_FORT[r.nextInt(PV_FORT.length)],p.y)); }
            break; }
        }
        return L.toArray(new Feature[0]);
    }

    // ---- scenery features -------------------------------------------------
    public Feature[] features(int cx,int cz){
        long key=((long)cx<<32)^(cz&0xffffffffL); Feature[] r=feats.get(key); if(r!=null) return r;
        ArrayList<Feature> L=new ArrayList<>();
        for(int i=0;i<8;i++)for(int j=0;j<8;j++){
            float bx=cx*CH+i*4, bz=cz*CH+j*4;
            int hs=hash((int)bx,(int)bz,seed+500);
            float x=bx+((hs&255)/255f)*4, z=bz+(((hs>>8)&255)/255f)*4;
            float ch=((hs>>16)&255)/255f;
            int b=biome(x,z); if(b==B_WATER||b==B_SAND&&ch>0.04f) continue;
            Poi p=poiNear(x,z); if(p!=null&&p.dist(x,z)<34) continue;
            float y=height(x,z);
            float fd=forest(x,z); Feature F=null;
            switch(b){
              case B_SWAMP: if(ch<0.26f) F=f(K_TREE,x,z,ch*30,0.9f+ch*2f,0.7f,0x4a5a2a,y); else if(ch<0.34f) F=f(K_SHROOM,x,z,ch*20,0.7f+ch*2f,0.5f,0xc86a3a,y); else if(ch<0.44f) F=f(K_BUSH,x,z,0,0.8f,0.5f,0,y); break;
              case B_JUNGLE: if(ch<0.62f) F=f(K_TREE,x,z,ch*20,1.3f+ch*1.6f,0.7f,0x1f8a30+((hs>>24&3)<<8),y); else if(ch<0.74f) F=f(K_BUSH,x,z,0,1.1f,0.5f,0,y); break;
              case B_SAVANNA: if(ch<0.03f) F=f(K_TREE,x,z,ch*20,1.7f,0.7f,0x8a9a3a,y); else if(ch<0.07f) F=f(K_BUSH,x,z,0,0.9f,0.5f,0,y); else if(ch<0.085f) F=f(K_ROCK,x,z,ch*30,1f,1f,0xa8987a,y); break;
              case B_BADLANDS: if(ch<0.045f) F=f(K_MESA,x,z,ch*40,0.8f+ch*30f,3f,0,y); else if(ch<0.10f) F=f(K_ROCK,x,z,ch*30,1f+ch*4f,1f,0xa0502c,y); else if(ch<0.12f) F=f(K_CACTUS,x,z,0,1f,0.5f,0,y); break;
              case B_VOLCANIC: if(lava(x,z)) break; if(ch<0.08f) F=f(K_ROCK,x,z,ch*30,1f+ch*6f,1.1f,0x2a2624,y); else if(ch<0.105f) F=f(K_CRYSTAL,x,z,ch*30,0.8f+ch*5f,0.6f,0xff7a20,y); break;
              case B_ICE: if(ch<0.07f) F=f(K_CRYSTAL,x,z,ch*30,0.9f+ch*14f,0.6f,0xcfeaff,y); else if(ch<0.10f) F=f(K_ROCK,x,z,ch*30,1f,1f,0xb8d8e8,y); break;
              case B_FEY: if(ch<0.20f) F=f(K_SHROOM,x,z,ch*20,1.4f+ch*6f,0.6f,((hs>>24)&1)==0?0x6a8aff:0xff6ad0,y); else if(ch<0.36f) F=f(K_TREE,x,z,ch*20,1.0f+ch*2f,0.7f,0x6aa0ff,y); else if(ch<0.43f) F=f(K_CRYSTAL,x,z,ch*30,0.8f+ch*4f,0.6f,0x80ffe0,y); break;
              case B_FOREST: if(ch<0.55f) F=f(((hs>>24)&1)==0?K_TREE:K_PINE,x,z,ch*20,0.8f+ch*0.8f,0.7f,0,y); else if(ch<0.62f) F=f(K_BUSH,x,z,0,0.8f,0.5f,0,y); break;
              case B_GRASS: if(ch<0.07f+fd*0.1f) F=f(K_TREE,x,z,ch*20,0.8f+ch*4f,0.7f,0,y); else if(ch<0.13f) F=f(K_BUSH,x,z,0,0.8f,0.5f,0,y); else if(ch<0.15f) F=f(K_ROCK,x,z,ch*30,0.8f+ch*3f,1f,0,y); break;
              case B_DESERT: if(ch<0.05f) F=f(K_CACTUS,x,z,0,0.8f+ch*6f,0.5f,0,y); else if(ch<0.08f) F=f(K_ROCK,x,z,ch*30,1f,1f,0,y); break;
              case B_SNOW: if(ch<0.12f) F=f(K_PINE,x,z,ch*20,0.9f+ch*3f,0.7f,0x1,y); else if(ch<0.16f) F=f(K_ROCK,x,z,ch*30,1f,1f,0,y); break;
              case B_ROCK: if(ch<0.10f) F=f(K_ROCK,x,z,ch*30,1f+ch*5f,1.2f,0,y); else if(ch<0.14f) F=f(K_PINE,x,z,0,1f,0.7f,0,y); break;
              default: if(ch<0.02f) F=f(K_ROCK,x,z,0,1f,1f,0,y);
            }
            if(F!=null) L.add(F);
        }
        r=L.toArray(new Feature[0]); feats.put(key,r); return r;
    }

    /** Push (x,z) out of obstacles; returns packed adjusted position in out[0..1]. */
    public void collide(float[] pos,float radius){
        int cx=floorDiv(pos[0],CH),cz=floorDiv(pos[1],CH);
        for(int i=cx-1;i<=cx+1;i++)for(int j=cz-1;j<=cz+1;j++){
            for(Feature f:features(i,j)) push(pos,f,radius);
        }
        Poi p=poiNear(pos[0],pos[1]); if(p!=null&&p.dist(pos[0],pos[1])<40) for(Feature f:p.feats) push(pos,f,radius);
    }
    private void push(float[] pos,Feature f,float radius){
        if(f.kind==K_BUSH||f.kind==K_FIRE||f.kind==K_CHEST) return;
        float dx=pos[0]-f.x,dz=pos[1]-f.z; float rr=f.r*f.scale*(f.kind==K_HOUSE||f.kind==K_KEEP||f.kind==K_TOWER||f.kind==K_WALL||f.kind==K_PILLAR?1f:1f)+radius;
        if(f.kind==K_TREE||f.kind==K_PINE) rr=0.45f*f.scale+radius;
        float d2=dx*dx+dz*dz; if(d2<rr*rr&&d2>1e-6f){ float d=(float)Math.sqrt(d2); pos[0]=f.x+dx/d*rr; pos[1]=f.z+dz/d*rr; }
    }
    public Poi nearestPoi(float x,float z,float maxD){
        int rx=floorDiv(x,REG),rz=floorDiv(z,REG); Poi best=null; float bd=maxD;
        for(int i=rx-1;i<=rx+1;i++)for(int j=rz-1;j<=rz+1;j++){ Poi p=poiOfRegion(i,j); if(p==NONE) continue; float d=p.dist(x,z); if(d<bd){bd=d;best=p;} }
        return best;
    }
}
