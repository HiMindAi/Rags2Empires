package com.ragsempire;
import java.util.*;
import org.json.*;

/** Naval layer: ships, flagship, shipyards, the flagship quest, fleets, cannon duels and boarding. */
public final class Sea {
    // ---- ship catalogue ------------------------------------------------
    public static final int SLOOP=0,BRIG=1,FRIGATE=2,GALLEON=3,MOWAR=4,FLAG=5,COG=6,HULK=7,LONGSHIP=8,CARRACK=9,ARK=10,NT=11;
    public static final String[] NAME={"Sloop","Brigantine","Frigate","Galleon","Man-o'-War","Flagship","Colonist Cog","Trade Hulk","Longship","Siege Carrack","Pilgrim Ark"};
    public static final int[] YARD={1,2,3,4,5,1,1,2,3,4,3};
    public static final float[] HP={220,420,700,1100,1800,800,260,340,380,900,420};
    public static final float[] SPD={9.5f,8.5f,8f,7f,6.5f,9f,6.5f,5.5f,9f,5f,6f};
    public static final float[] TURN={1.7f,1.4f,1.2f,1.0f,0.85f,1.5f,1.1f,0.9f,1.5f,0.7f,1.0f};
    public static final int[] CAN={2,3,4,5,7,4,1,1,2,2,1};
    public static final int[] CREW={6,10,16,24,36,20,12,10,14,24,16};
    public static final float[] LEN={9,12,15,18,22,16,11,13,13,20,14};
    public static final int[] GOLD={400,900,1800,3500,7000,0,500,650,1100,3000,1400};
    public static final int[] TIM={120,220,360,600,1000,0,260,200,300,700,320};
    public static final int[] IRON={40,90,200,380,700,0,50,40,120,420,90};
    /** camp type a base ship turns into, or -1 */
    public static final int[] BASE={-1,-1,-1,-1,-1,-1,0,1,2,3,4};
    public static final String[] BLURB={"Fast and light, two guns a side.","Balanced raider with three guns a side.","Proper warship, four guns a side.","Heavy broadsider, five guns a side.","Floating fortress, seven guns a side.","Your flagship.","Carries settlers. Becomes an Outpost.","Carries goods. Becomes a Trading Post.","Carries warriors. Becomes a Raider Camp.","Carries engineers. Becomes a Fort.","Carries pilgrims. Becomes a Mission."};
    public static final String[] UP_NAME={"Hull","Sails","Cannons","Crew","Ram"};
    public static final String[] UP_DESC={"+20% hull per rank","+8% speed per rank","+1 gun per side at ranks 2 and 4, +12% shot damage per rank","+4 crew per rank for boarding parties","Rams damage ships you collide with"};
    public static final int[] Q_NEED={6,3,4};
    public static final String[] Q_NAME={"Ironwood Timber","Bolts of Sailcloth","Cannon Castings"};

    public static final class Ship {
        public int id,type,team,crew,lvl; public float x,z,hd,sp,hp,maxhp,thr,cdL,cdR,sink,ramCd,fleeT,wakeT,vx,vz,tgtT; public String name,harbor; public boolean flag,ghost,locked,paid,crippled,arena; public int elite; public Game.Team crewTeam; public int crewTeamId=-1; public float cDmg=1f,cSpd=1f,cTurn=1f,cCd=1f,cRegen=0f,cHp=1f; public int legend; public float slamT; public Ship tgt;
        public float len(){ return LEN[type]; } public boolean alive(){ return hp>0&&sink<=0; } }
    public static final class Ball { float x,y,z,vx,vy,vz,dmg; int team; float life; }

    final Game g; public final ArrayList<Ship> ships=new ArrayList<>(), fleet=new ArrayList<>(); public final ArrayList<Ball> balls=new ArrayList<>();
    public Ship flagship; public boolean hasFlagship,flagDown; public int qStage; public int[] qHave=new int[3]; public int[] up=new int[5]; public float flagCd; public String flagName="The Revenant";
    public boolean sailing; public float wind=0.7f,spawnT=40f; int nextId=1; final HashMap<String,Integer> yards=new HashMap<>(); final HashMap<String,Boolean> coastCache=new HashMap<>();
    public Boarding boarding; public int shipsSunk,shipsTaken;
    public static final class Boarding { public Ship foe; public ArrayList<Game.Unit> crew=new ArrayList<>(), marines=new ArrayList<>(), officers=new ArrayList<>(); public ArrayList<Game.Team> offTeam=new ArrayList<>(); }

    Sea(Game g){ this.g=g; }
    static float d2(float ax,float az,float bx,float bz){ return (ax-bx)*(ax-bx)+(az-bz)*(az-bz); }
    static float angDiff(float a,float b){ float d=a-b; while(d>3.14159f) d-=6.28318f; while(d<-3.14159f) d+=6.28318f; return d; }

    // ---- geometry ------------------------------------------------------
    public boolean deep(float x,float z){ return g.world.terrainHeight(x,z)<-1.0f; }
    public boolean clear(Ship s,float x,float z){ float L=s.len()*0.45f; float fx=(float)Math.sin(s.hd),fz=(float)Math.cos(s.hd); return deep(x,z)&&deep(x+fx*L,z+fz*L)&&deep(x-fx*L,z-fz*L); }
    /** nearest open water spot (with a margin) within maxR of (x,z) */
    public float[] waterSpot(float x,float z,float maxR){
        for(float r=0;r<=maxR;r+=4f){ int n=r==0?1:Math.max(8,(int)(r/2)); for(int i=0;i<n;i++){ float a=i*6.2832f/n+r*0.37f; float px=x+(float)Math.cos(a)*r,pz=z+(float)Math.sin(a)*r; if(!deep(px,pz)) continue; boolean ok=true; for(int k=0;k<8&&ok;k++){ float b=k*0.785f; if(!deep(px+(float)Math.cos(b)*11f,pz+(float)Math.sin(b)*11f)) ok=false; } if(ok) return new float[]{px,pz}; } } return null; }
    public boolean coastal(World.Poi p){ if(p==null) return false; Boolean c=coastCache.get(p.id); if(c!=null) return c; boolean r=false; for(float rad=16;rad<=70&&!r;rad+=10) for(int i=0;i<14&&!r;i++){ float a=i*0.449f; if(g.world.terrainHeight(p.x+(float)Math.cos(a)*rad,p.z+(float)Math.sin(a)*rad)<-1.2f) r=true; } coastCache.put(p.id,r); return r; }
    public float[] portWater(World.Poi p){ return waterSpot(p.x,p.z,110f); }

    // ---- shipyards -----------------------------------------------------
    public int yardLevel(World.Poi p){ if(p==null) return 0; Integer v=yards.get(p.id); if(v!=null) return v; if(p.type==World.T_TOWN&&coastal(p)&&(Math.abs(p.id.hashCode())%2==0)) return 1; return 0; }
    public boolean nativeYard(World.Poi p){ return !yards.containsKey(p.id)&&yardLevel(p)>0; }
    public int maxYard(){ int m=0; for(Map.Entry<String,Game.Own> e:g.owned.entrySet()){ World.Poi p=g.findPoi(e.getKey()); m=Math.max(m,yardLevel(p)); } return m; }
    public int fleetCap(){ return 2+maxYard(); }
    public int yardBuildGold(World.Poi p){ return (int)(600*(1+p.level*0.1f)); }
    public boolean canBuildYard(World.Poi p){ return p!=null&&g.isOwned(p)&&coastal(p)&&yardLevel(p)==0&&g.gold>=yardBuildGold(p)&&g.canPay(new int[]{0,120,60,60}); }
    public boolean buildYard(World.Poi p){ if(!canBuildYard(p)) return false; g.gold-=yardBuildGold(p); g.pay(new int[]{0,120,60,60}); yards.put(p.id,1); g.say(p.name+" raises a shipyard."); g.fx(1,p.x,p.y,p.z,0,0,12f,2f,0x60a0ff); onYardOwned(p); return true; }
    public int yardUpGold(World.Poi p){ int lv=yardLevel(p); return (int)(900*Math.pow(2.1,lv-1)); }
    public int[] yardUpMat(World.Poi p){ int lv=yardLevel(p); return new int[]{0,150*lv,100*lv,80*lv}; }
    public boolean canUpgradeYard(World.Poi p){ int lv=yardLevel(p); return p!=null&&g.isOwned(p)&&lv>=1&&lv<5&&g.gold>=yardUpGold(p)&&g.canPay(yardUpMat(p)); }
    public boolean upgradeYard(World.Poi p){ if(!canUpgradeYard(p)) return false; g.gold-=yardUpGold(p); g.pay(yardUpMat(p)); yards.put(p.id,yardLevel(p)+1); g.say(p.name+"'s shipyard grows to level "+yardLevel(p)+": "+NAME[unlockedAt(yardLevel(p))]+" unlocked."); return true; }
    int unlockedAt(int lv){ return lv==1?SLOOP:lv==2?BRIG:lv==3?FRIGATE:lv==4?GALLEON:MOWAR; }
    /** called when a city with a shipyard comes under your banner or gains one */
    public void onYardOwned(World.Poi p){ if(qStage==0&&yardLevel(p)>0){ qStage=1; g.say("QUEST: A Ship of Your Own. Gather "+Q_NEED[0]+" Ironwood Timber, "+Q_NEED[1]+" Sailcloth and "+Q_NEED[2]+" Cannon Castings, then lay the keel at "+p.name+"."); g.fx(1,p.x,p.y,p.z,0,0,14f,2.2f,0x60a0ff); if(g.active!=null) g.snd(Sfx.FANFARE,g.active.x,g.active.z); } }
    public void onCityOwned(World.Poi p){ if(yardLevel(p)>0) onYardOwned(p); }

    // ---- quest ---------------------------------------------------------
    public void questItem(int k,int n,String how){ if(qStage!=1||k<0||k>2||qHave[k]>=Q_NEED[k]) return; qHave[k]=Math.min(Q_NEED[k],qHave[k]+n); g.say(Q_NAME[k]+" "+qHave[k]+"/"+Q_NEED[k]+" ("+how+")"); if(qHave[0]>=Q_NEED[0]&&qHave[1]>=Q_NEED[1]&&qHave[2]>=Q_NEED[2]){ qStage=2; g.say("You have all the shipwright's materials. Lay the keel at any shipyard."); } }
    public void questDrop(Game.Unit t){ if(qStage!=1||t==null) return; if(t.boss) questItem(0,1,"taken from a boss"); else if((t.cls==Defs.TROLL||t.cls==Defs.BEAR||t.cls==Defs.ORC)&&g.rng.nextFloat()<0.07f) questItem(0,1,"hewn from a fallen beast's lair"); }
    public void onDelve(){ questItem(2,2,"a dwarven foundry in the ruin"); }
    public void onBounty(){ questItem(1,1,"a grateful guild's reward"); }
    public void onArenaWin(){ questItem(1,1,"the arena prize"); }
    public void onFortTaken(){ questItem(2,2,"a captured fort's armoury"); }
    public int keelGold(){ return 800; }
    public int[] keelMat(){ return new int[]{0,300,0,150}; }
    public boolean canLayKeel(){ return qStage==2&&!hasFlagship&&g.gold>=keelGold()&&g.canPay(keelMat()); }
    public boolean layKeel(World.Poi p){ if(p==null||!g.isOwned(p)||yardLevel(p)<1||!canLayKeel()) return false; g.gold-=keelGold(); g.pay(keelMat()); hasFlagship=true; qStage=3; g.deed(1.5f,"Launched a flagship"); g.addXp(g.active,300L); g.say("The keel is laid: "+flagName+" is yours. Stand near water and summon her."); g.fx(1,p.x,p.y,p.z,0,0,16f,2.5f,0xffd040); if(g.active!=null) g.snd(Sfx.FANFARE,g.active.x,g.active.z); return true; }

    // ---- ships ---------------------------------------------------------
    public Ship newShip(int type,int team,float x,float z,float hd){ Ship s=new Ship(); s.id=nextId++; s.type=type; s.team=team; s.x=x; s.z=z; s.hd=hd; s.maxhp=HP[type]; s.hp=s.maxhp; s.crew=CREW[type]; s.name=NAME[type]; ships.add(s); return s; }
    public float maxHpOf(Ship s){ return s.flag?HP[FLAG]*(1f+0.2f*up[0]):s.maxhp; }
    public float speedOf(Ship s){ float v=SPD[s.type]; if(s.flag) v*=1f+0.08f*up[1]; return v*s.cSpd*g.weather.seaMul()*g.folk.legacy.mul("sea"); }
    public int gunsOf(Ship s){ int c=CAN[s.type]+(s.legend==1?2:0); if(s.flag) c+=(up[2]>=2?1:0)+(up[2]>=4?1:0); return c; }
    public float dmgOf(Ship s){ float d=22f; if(s.flag) d*=1f+0.12f*up[2]; else if(s.team!=0) d*=(1f+0.05f*s.lvl)*(s.legend==1?0.95f:0.72f); else d*=1f+0.04f*Math.max(0,g.active.level-1); if(s.elite>0) d*=1.25f; return d*s.cDmg; }
    public int crewOf(Ship s){ return s.flag?CREW[FLAG]+4*up[3]:s.crew; }
    void refreshFlag(){ if(flagship!=null){ float f=flagship.hp/Math.max(1f,flagship.maxhp); flagship.maxhp=maxHpOf(flagship); flagship.hp=Math.min(flagship.maxhp,f*flagship.maxhp); } }
    public int upGold(int k){ return (int)(350*Math.pow(1.9,up[k])); }
    public int[] upMat(int k){ int l=up[k]+1; return new int[]{0,80*l,0,60*l}; }
    public boolean canUpgradeFlag(int k){ return hasFlagship&&up[k]<5&&maxYard()>=Math.max(1,up[k]) &&g.gold>=upGold(k)&&g.canPay(upMat(k)); }
    public boolean upgradeFlag(int k){ if(!canUpgradeFlag(k)) return false; g.gold-=upGold(k); g.pay(upMat(k)); up[k]++; refreshFlag(); g.say(flagName+": "+UP_NAME[k]+" rank "+up[k]+"."); return true; }
    public int shipGold(int t){ return GOLD[t]; }
    public boolean canBuyShip(int t,World.Poi p){ return p!=null&&g.isOwned(p)&&yardLevel(p)>=YARD[t]&&t!=FLAG&&fleet.size()<fleetCap()&&g.gold>=GOLD[t]&&g.canPay(new int[]{0,TIM[t],0,IRON[t]})&&portWater(p)!=null; }
    public boolean buyShip(int t,World.Poi p){ if(!canBuyShip(t,p)) return false; float[] w=portWater(p); g.gold-=GOLD[t]; g.pay(new int[]{0,TIM[t],0,IRON[t]}); Ship s=newShip(t,0,w[0],w[1],(float)(g.rng.nextFloat()*6.28)); fleet.add(s); g.say("The "+NAME[t]+" is launched at "+p.name+"."); return true; }
    public void scrap(Ship s){ if(s==null||s.flag||!fleet.contains(s)) return; crewAshore(s); fleet.remove(s); ships.remove(s); int r=(int)(GOLD[s.type]*0.4f); g.gold+=r; g.say("Scrapped the "+s.name+" (+"+r+"g)."); }
    public int repairCost(){ float miss=0; for(Ship s:ships) if(s.team==0&&s.alive()) miss+=s.maxhp-s.hp; return (int)(miss*0.35f); }
    public boolean repairAll(){ int c=repairCost(); if(c<=0||g.gold<c) return false; g.gold-=c; for(Ship s:ships) if(s.team==0&&s.alive()) s.hp=s.maxhp; g.say("The fleet is repaired for "+c+"g."); return true; }
    public void muster(World.Poi p){ float[] w=portWater(p); if(w==null) return; int i=0; for(Ship s:fleet){ if(!s.alive()) continue; s.x=w[0]+(i%3)*10f-10f; s.z=w[1]+(i/3)*10f; if(!deep(s.x,s.z)){ s.x=w[0]; s.z=w[1]; } s.sp=0; i++; } g.say("Your fleet musters at "+p.name+"."); }

    public boolean summon(){ if(!hasFlagship||sailing||boarding!=null||g.active==null) return false; if(flagCd>0){ g.floatText(g.active.x,g.active.y+3f,g.active.z,"Shipwrights need "+(int)flagCd+"s",0xffc080); return false; }
        float[] w=waterSpot(g.active.x,g.active.z,50f); if(w==null){ g.floatText(g.active.x,g.active.y+3f,g.active.z,"Stand nearer open water",0xffc080); return false; }
        float hd=(float)Math.atan2(w[0]-g.active.x,w[1]-g.active.z);
        if(flagship==null||!flagship.alive()){ flagship=newShip(FLAG,0,w[0],w[1],hd); flagship.flag=true; flagship.name=flagName; flagship.maxhp=maxHpOf(flagship); flagship.hp=flagship.maxhp; if(flagDown){ g.say(flagName+" is raised from the shipwrights' yard, whole once more."); } else g.say(flagName+" answers your call."); flagDown=false; }
        else { flagship.x=w[0]; flagship.z=w[1]; flagship.hd=hd; flagship.sp=0; g.say(flagName+" answers your call."); }
        g.fx(3,w[0],0f,w[1],0,0,9f,1.2f,0xa0d0ff); g.snd(Sfx.HORN,w[0],w[1]); return true; }
    public boolean nearHelm(){ return flagship!=null&&flagship.alive()&&g.active!=null&&d2(g.active.x,g.active.z,flagship.x,flagship.z)<=(flagship.len()*0.5f+12f)*(flagship.len()*0.5f+12f); }
    public boolean takeHelm(){ if(sailing||boarding!=null||!nearHelm()||g.active.down) return false; sailing=true; g.say("You take the helm of "+flagName+"."); return true; }
    /** units that ride the flagship */
    ArrayList<Game.Unit> riders(){ ArrayList<Game.Unit> r=new ArrayList<>(); if(g.active==null||g.active.team==null) return r; for(Game.Unit u:g.active.team.members) if(!u.dead&&u.inWorld&&(u.kind==0||u.kind==1||u.kind==3)) r.add(u); if(!r.contains(g.active)) r.add(g.active); return r; }
    public boolean pinned(Game.Unit u){ return sailing&&boarding==null&&flagship!=null&&u.kind!=2&&g.active!=null&&u.team==g.active.team; }
    public boolean disembark(){ if(!sailing||boarding!=null||flagship==null) return false; float bx=0,bz=0; boolean ok=false; for(float r=4;r<=46&&!ok;r+=3) for(int i=0;i<16&&!ok;i++){ float a=i*0.3927f; float px=flagship.x+(float)Math.cos(a)*r,pz=flagship.z+(float)Math.sin(a)*r; if(g.world.terrainHeight(px,pz)>-0.2f&&g.world.walkable(px,pz)){ bx=px; bz=pz; ok=true; } }
        if(!ok){ g.floatText(g.active.x,g.active.y+3f,g.active.z,"No shore in reach",0xffc080); return false; }
        sailing=false; flagship.sp=0; int i=0; for(Game.Unit u:riders()){ u.x=bx+(i%3)*1.2f; u.z=bz+(i/3)*1.2f; u.y=g.world.height(u.x,u.z); i++; } if(g.active.team!=null){ g.active.team.x=g.active.x; g.active.team.z=g.active.z; } g.say("You go ashore."); return true; }

    // ---- main tick -----------------------------------------------------
    public void tick(float dt){
        if(!arenaActive&&flagship!=null){ batteryTick(dt); blockadeTick(dt); }
        crewT-=dt; if(crewT<=0f){ crewT=1f; resolveCrew(); for(Ship s:ships) if(s.team==0) refreshCrew(s); }
        if(flagCd>0) flagCd-=dt; wind+=(float)Math.sin(g.time*0.013f)*0.03f*dt; if(g.active==null) return;
        for(int i=ships.size()-1;i>=0;i--){ Ship s=ships.get(i); shipTick(s,dt); if(s.sink>=3f){ ships.remove(i); fleet.remove(s); if(s==flagship) flagship=null; } }
        ballsTick(dt);
        if(sailing&&boarding==null) pinRiders(dt);
        if(sailing&&(flagship==null||!flagship.alive())){ sailing=false; }
        boardingTick(dt);
        spawnTick(dt); treasureTick(dt);
    }
    void pinRiders(float dt){ if(flagship==null) return; ArrayList<Game.Unit> r=riders(); int i=0; float L=flagship.len(); float fx=(float)Math.sin(flagship.hd),fz=(float)Math.cos(flagship.hd); for(Game.Unit u:r){ float fwd=Math.max(-L*0.33f,Math.min(L*0.33f,-L*0.2f+(i/3)*1.3f)); float lat=((i%3)-1)*1.0f; float px=flagship.x+fx*fwd+fz*lat,pz=flagship.z+fz*fwd-fx*lat; u.x=px; u.z=pz; u.y=1.35f+(float)Math.sin(g.time*1.6f+flagship.id)*0.1f; u.face=flagship.hd; u.hasGoal=false; u.mv=0; i++; } if(g.active.team!=null){ g.active.team.x=g.active.x; g.active.team.z=g.active.z; } }

    // ---- ship physics & AI --------------------------------------------
    void shipTick(Ship s,float dt){
        if(s.cRegen>0f&&s.hp>0f&&s.hp<s.maxhp&&s.sink<=0f&&!s.crippled) s.hp=Math.min(s.maxhp,s.hp+s.maxhp*s.cRegen*dt);
        if(arenaActive&&(s.team==0||(arenaPrize&&s.arena))&&s.hp<1f&&s.hp>-1000f){ s.hp=1f; s.crippled=true; }
        if(s.hp<=0&&s.sink<=0){ s.sink=0.001f; sunk(s); } if(s.sink>0){ s.sink+=dt; s.sp*=0.97f; return; }
        if(s.cdL>0) s.cdL-=dt; if(s.cdR>0) s.cdR-=dt; if(s.ramCd>0) s.ramCd-=dt; if(s.fleeT>0) s.fleeT-=dt; boolean grapple=boarding!=null&&(s==flagship||s==boarding.foe); s.locked=grapple;
        boolean steer=true; float want=s.hd,thr=0f;
        if(s==flagship&&sailing){ if(!grapple) { float mx,mz; float fx0=-(float)Math.sin(g.camYaw),fz0=-(float)Math.cos(g.camYaw),rx=(float)Math.cos(g.camYaw),rz=-(float)Math.sin(g.camYaw); mx=fx0*g.inZ+rx*g.inX; mz=fz0*g.inZ+rz*g.inX; float m=(float)Math.sqrt(mx*mx+mz*mz); if(m>0.15f){ want=(float)Math.atan2(mx,mz); thr=Math.min(1f,m); } } }
        else { float[] a=ai(s,dt); want=a[0]; thr=a[1]; steer=a[2]>0; }
        if(grapple){ s.sp=0; return; }
        if(steer){ float d=angDiff(want,s.hd); float tr=TURN[s.type]*s.cTurn*dt*(0.35f+0.65f*Math.min(1f,Math.abs(s.sp)/3f+0.3f)); s.hd+=Math.max(-tr,Math.min(tr,d)); }
        float wf=0.82f+0.36f*(float)Math.cos(angDiff(s.hd,wind*6.2832f)); float tgtSp=speedOf(s)*thr*wf*(s.team!=0&&s.fleeT>0?1.0f:1f); s.sp+=(tgtSp-s.sp)*Math.min(1f,dt*0.9f);
        float fx=(float)Math.sin(s.hd),fz=(float)Math.cos(s.hd); float nx=s.x+fx*s.sp*dt,nz=s.z+fz*s.sp*dt;
        if(!clear(s,s.x,s.z)){ float bh=g.world.terrainHeight(s.x,s.z),bx=0,bz=0; boolean any=false; for(int k=0;k<12;k++){ float an=k*0.5236f; float tx=(float)Math.cos(an),tz=(float)Math.sin(an); float hh=g.world.terrainHeight(s.x+tx*8f,s.z+tz*8f); if(hh<bh-0.05f){ bh=hh; bx=tx; bz=tz; any=true; } } if(any){ s.x+=bx*3f*dt; s.z+=bz*3f*dt; } }
        if(clear(s,nx,nz)){ s.x=nx; s.z=nz; } else if(clear(s,nx,s.z)){ s.x=nx; s.sp*=0.6f; } else if(clear(s,s.x,nz)){ s.z=nz; s.sp*=0.6f; } else { s.sp*=0.5f; if(s.team!=0||s!=flagship) s.hd+=dt*0.9f; }
        s.wakeT-=dt; if(s.sp>3f&&s.wakeT<=0){ s.wakeT=0.5f; g.fx(3,s.x-fx*s.len()*0.4f,0f,s.z-fz*s.len()*0.4f,0,0,2.2f,0.7f,0xe0f0ff); }
        // ramming and crowding
        for(Ship o:ships){ if(o==s||o.sink>0||o.hp<=0) continue; float R=(s.len()+o.len())*0.3f; float dx=o.x-s.x,dz=o.z-s.z,dd=dx*dx+dz*dz; if(dd<R*R&&dd>0.0001f){ float d=(float)Math.sqrt(dd); float push=(R-d)*0.5f; if(!o.locked&&!(boarding!=null&&(o==boarding.foe))&&clear(o,o.x+dx/d*push,o.z+dz/d*push)){ o.x+=dx/d*push; o.z+=dz/d*push; } if(!s.locked&&clear(s,s.x-dx/d*push,s.z-dz/d*push)){ s.x-=dx/d*push; s.z-=dz/d*push; }
                if(s.flag&&up[4]>0&&s.ramCd<=0&&s.team!=o.team&&s.sp>3.5f){ s.ramCd=2.5f; float rd=30f*up[4]*s.sp/8f; hit(o,rd,s.team,o.x,0.5f,o.z); s.hp-=rd*0.12f; g.fx(1,o.x,1f,o.z,0,0,5f,0.5f,0xffa040); g.floatText(o.x,4f,o.z,"RAM!",0xffc040); } } }
    }
    /** returns {desiredHeading, throttle, steer?} */
    float[] ai(Ship s,float dt){
        if(s.crippled) return new float[]{s.hd,0f,0f};
        if(s.legend==2) return leviAi(s,dt);
        boolean player=s.team==0; boolean anchored=player&&!sailing; Ship tgt=null; float bd=150f*150f;
        for(Ship o:ships){ if(o==s||o.team==s.team||o.sink>0||o.hp<=0||o.crippled) continue; float d=d2(o.x,o.z,s.x,s.z); if(d<bd){ bd=d; tgt=o; } }
        float d=(float)Math.sqrt(bd); float want=s.hd,thr=0f;
        if(tgt!=null&&!(player&&boarding!=null)){ float b=(float)Math.atan2(tgt.x-s.x,tgt.z-s.z); float o1=b+1.5708f,o2=b-1.5708f; float side=Math.abs(angDiff(o1,s.hd))<Math.abs(angDiff(o2,s.hd))?1f:-1f;
            boolean fleeing=!player&&!s.ghost&&s.hp<s.maxhp*0.2f&&s.fleeT>=0; if(fleeing){ want=b+3.1416f; thr=1f; } else if(d>46f){ want=b; thr=1f; } else if(d<12f&&!player){ want=b+side*2.4f; thr=0.8f; } else { want=b+side*1.5708f; thr=0.55f; }
            if(anchored){ thr=0f; }
            // fire when the target is inside a side arc
            float rel=angDiff(b,s.hd); if(d<56f){ if(Math.abs(Math.abs(rel)-1.5708f)<0.7f){ boolean left=rel>0; if(left?s.cdL<=0:s.cdR<=0) fire(s,left,tgt); } }
        } else if(player){ if(!(anchored||flagship==null||!flagship.alive()||s==flagship)){ float[] f=followVec(s); want=f[0]; thr=f[1]; }
            if(s!=flagship&&!anchored&&sailing&&(s.cdL<=0||s.cdR<=0)){ Game.Unit lt=landTarget(s,50f); if(lt!=null){ float bb=(float)Math.atan2(lt.x-s.x,lt.z-s.z); float rl=angDiff(bb,s.hd); if(Math.abs(Math.abs(rl)-1.5708f)<0.7f){ boolean l2=rl>0; if(l2?s.cdL<=0:s.cdR<=0){ fireAt(s,l2,null,lt.x,lt.z,true); fleetVolleys++; } } } } }
        else { // wandering pirate: head for the player's flagship if it is within 260 m
            Ship fl=flagship; if(fl!=null&&fl.alive()&&d2(fl.x,fl.z,s.x,s.z)<260f*260f){ want=(float)Math.atan2(fl.x-s.x,fl.z-s.z); thr=0.8f; } else { want=s.hd+(float)Math.sin(g.time*0.2f+s.id)*0.5f; thr=0.35f; } }
        return new float[]{want,thr,1f};
    }
    float[] followVec(Ship s){ int k=0; for(Ship o:fleet){ if(o==s) break; k++; } float side=(k%2==0?1f:-1f)*(7f+4f*(k/2)),back=-(9f+5f*(k/2)); Ship f=flagship; float fx=(float)Math.sin(f.hd),fz=(float)Math.cos(f.hd); float px=f.x+fx*back+fz*side,pz=f.z+fz*back-fx*side; float dx=px-s.x,dz=pz-s.z,d=(float)Math.sqrt(dx*dx+dz*dz); if(d<3f) return new float[]{f.hd,Math.min(1f,f.sp/Math.max(1f,speedOf(s))+0.1f)}; return new float[]{(float)Math.atan2(dx,dz),Math.min(2f,0.35f+d/14f)}; }

    // ---- cannons ---------------------------------------------------------
    public boolean fire(Ship s,boolean left,Ship tgt){ return fireAt(s,left,tgt,0f,0f,false); }
    public boolean fireAt(Ship s,boolean left,Ship tgt,float tx,float tz,boolean land){
        if(s.sink>0||s.hp<=0||s.crippled) return false; if(left?s.cdL>0:s.cdR>0) return false; int n=gunsOf(s); float rel=left?1f:-1f; float fx=(float)Math.sin(s.hd),fz=(float)Math.cos(s.hd); float nx=fz*rel,nz=-fx*rel; // side normal
        float reload=(s.flag?2.8f-0.15f*up[3]:3.4f)*s.cCd; if(left) s.cdL=reload; else s.cdR=reload; float L=s.len();
        float ax=nx,az=nz; if(land){ float dx=tx-s.x,dz=tz-s.z,dl=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f; ax=dx/dl; az=dz/dl; } else if(tgt!=null){ float d=(float)Math.sqrt(d2(tgt.x,tgt.z,s.x,s.z)); float t=d/44f; float px=tgt.x+(float)Math.sin(tgt.hd)*tgt.sp*t,pz=tgt.z+(float)Math.cos(tgt.hd)*tgt.sp*t; float dx=px-s.x,dz=pz-s.z,dl=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f; ax=dx/dl; az=dz/dl; }
        for(int i=0;i<n;i++){ float along=n==1?0f:(-0.34f+0.68f*i/(n-1))*L; Ball b=new Ball(); b.x=s.x+fx*along+nx*1.8f; b.z=s.z+fz*along+nz*1.8f; b.y=1.8f; float sp=44f; float jit=(g.rng.nextFloat()-0.5f)*0.07f; float cx=ax*(float)Math.cos(jit)-az*(float)Math.sin(jit),cz=ax*(float)Math.sin(jit)+az*(float)Math.cos(jit); b.vx=cx*sp; b.vz=cz*sp; b.vy=6.5f+g.rng.nextFloat()*1.2f; b.dmg=dmgOf(s); b.team=s.team; b.life=3f; balls.add(b); g.fx(1,b.x,b.y,b.z,0,0,2.2f,0.5f,0xb0b0b0); }
        g.snd(Sfx.CANNON,s.x,s.z); return true; }
    /** player fire button: shoot the side facing the best target */
    public boolean fireBroadside(){ if(!sailing||boarding!=null||flagship==null||!flagship.alive()) return false; Ship best=null; float bd=60f*60f; boolean left=true; for(Ship o:ships){ if(o.team==0||o.sink>0||o.hp<=0) continue; float d=d2(o.x,o.z,flagship.x,flagship.z); if(d>=bd) continue; float b=(float)Math.atan2(o.x-flagship.x,o.z-flagship.z); float rel=angDiff(b,flagship.hd); if(Math.abs(Math.abs(rel)-1.5708f)<0.75f){ bd=d; best=o; left=rel>0; } }
        if(best==null){ Game.Unit lt=landTarget(flagship,54f); if(lt!=null){ float bb=(float)Math.atan2(lt.x-flagship.x,lt.z-flagship.z); float rl=angDiff(bb,flagship.hd); if(Math.abs(Math.abs(rl)-1.5708f)<0.75f){ boolean l2=rl>0; if(l2?flagship.cdL<=0:flagship.cdR<=0) return fireAt(flagship,l2,null,lt.x,lt.z,true); } } }
        if(best==null){ boolean l=flagship.cdL<=0; boolean r=flagship.cdR<=0; if(!l&&!r) return false; return fire(flagship,l,null); }
        return fire(flagship,left,best); }
    void ballsTick(float dt){ for(int i=balls.size()-1;i>=0;i--){ Ball b=balls.get(i); b.life-=dt; b.vy-=14f*dt; b.x+=b.vx*dt; b.y+=b.vy*dt; b.z+=b.vz*dt; boolean gone=b.life<=0;
            if(!gone&&b.y<7f) for(Ship s:ships){ if(s.team==b.team||s.sink>0||s.hp<=0) continue; float dx=b.x-s.x,dz=b.z-s.z; float fx=(float)Math.sin(s.hd),fz=(float)Math.cos(s.hd); float lf=dx*fx+dz*fz,lt=-dx*fz+dz*fx; if(Math.abs(lf)<s.len()*0.5f+0.6f&&Math.abs(lt)<s.len()*0.17f+1.1f&&b.y<5.5f&&b.y>-0.3f){ hit(s,b.dmg,b.team,b.x,b.y,b.z); gone=true; break; } }
            if(!gone&&b.life<2.9f){ float th=g.world.terrainHeight(b.x,b.z); if(th>-0.4f&&b.y<=th+0.3f){ landImpact(b); gone=true; } }
            if(!gone&&b.y<=0f){ g.fx(3,b.x,0f,b.z,0,0,3f,0.6f,0xb0d8ff); g.snd(Sfx.SPLASH,b.x,b.z); gone=true; }
            if(gone) balls.remove(i); } }
    public void hit(Ship s,float dmg,int fromTeam,float x,float y,float z){ if(s.sink>0||s.hp<=0) return; if(arenaActive&&(s.team==0||(arenaPrize&&s.arena))&&s.hp-dmg<1f){ if(!s.crippled){ s.crippled=true; g.floatText(s.x,5f,s.z,"DISABLED",0xff8060); } s.hp=1f; return; } s.hp-=dmg; g.fx(1,x,Math.max(0.6f,y),z,0,0,3.2f,0.5f,0xffa040); g.floatText(x,Math.max(2f,y+1.5f),z,""+(int)dmg,s.team==0?0xff6060:0xffe080); g.snd(Sfx.CRIT,x,z); if(s.team!=0&&fromTeam==0){ s.tgt=flagship; }
        if(s.hp<=0){ s.hp=0; } }
    void sunk(Ship s){ if(s.team==0){ if(s.flag) crewHurt(); else crewAshore(s); } else if(!s.arena) crewXp(Math.max(1,s.lvl)); g.fx(1,s.x,1f,s.z,0,0,10f,1.2f,0xff8030); g.snd(Sfx.FOE_DIE,s.x,s.z);
        if(s.harbor!=null) harborCheck(s);
        if(s.team!=0){ shipsSunk++; g.faith.onShip(); if(!s.arena){ plunder(s,0.55f,false); legendDown(s); } }
        else if(s==flagship){ flagDown=true; flagCd=45f; g.say("Your flagship is lost! The shipwrights can raise her again in "+(int)flagCd+"s."); if(sailing||boarding!=null) shipwreck(); }
        else g.say("The "+s.name+" goes down with all hands."); }
    void shipwreck(){ if(boarding!=null) endBoarding(false); sailing=false; ArrayList<Game.Unit> r=riders(); float bx=flagship!=null?flagship.x:g.active.x,bz=flagship!=null?flagship.z:g.active.z; float px=bx,pz=bz; boolean ok=false; for(float rr=6;rr<=160&&!ok;rr+=6) for(int i=0;i<18&&!ok;i++){ float a=i*0.349f; float tx=bx+(float)Math.cos(a)*rr,tz=bz+(float)Math.sin(a)*rr; if(g.world.terrainHeight(tx,tz)>-0.2f&&g.world.walkable(tx,tz)){ px=tx; pz=tz; ok=true; } }
        int i=0; for(Game.Unit u:r){ u.x=px+(i%3)*1.2f; u.z=pz+(i/3)*1.2f; u.y=g.world.height(u.x,u.z); if(u.kind==0) u.hp=Math.max(1f,u.hp*0.75f); i++; } if(g.active.team!=null){ g.active.team.x=g.active.x; g.active.team.z=g.active.z; } g.say("You wash ashore, battered but alive."); }
    void plunder(Ship s,float mult,boolean boarded){ int tier=Math.min(4,s.type); int lv=Math.max(1,s.lvl); int gg=(int)((90+70*lv)*(1+tier*0.9f)*mult); g.gold+=gg; float[] m=new float[4]; m[1]=(20+12*tier)*mult*(0.6f+g.rng.nextFloat()); m[3]=(10+9*tier)*mult*(0.6f+g.rng.nextFloat()); m[0]=(10+5*tier)*mult; g.giveMat(m); g.addXp(g.active,(long)(30L*lv*(tier+1)*mult)); if(g.rng.nextFloat()<(boarded?0.5f:0.2f)) giveMap(tier); if(g.rng.nextFloat()<0.35f+0.2f*mult){ g.giveItem(Item.gen(g.rng,Math.max(1,lv+tier),g.rng.nextInt(5),-1)); }
        g.say("PLUNDER from the "+s.name+": +"+gg+"g"+(boarded?" and the hold's cargo.":".")); g.floatText(s.x,5f,s.z,"+"+gg+"g",0xffd040); }

    /** open water all the way between two points (so a spawned ship can actually reach you) */
    public boolean seaLine(float x1,float z1,float x2,float z2){ float dx=x2-x1,dz=z2-z1,d=(float)Math.sqrt(dx*dx+dz*dz); int n=(int)(d/6f); for(int i=1;i<n;i++){ if(g.world.terrainHeight(x1+dx*i/n,z1+dz*i/n)>-0.9f) return false; } return true; }
    // ---- treasure maps ----------------------------------------------------
    public final ArrayList<float[]> treasures=new ArrayList<>(); float digT;
    public boolean giveMap(int tier){ if(g.active==null||treasures.size()>=4) return false; for(int tr=0;tr<40;tr++){ float a=g.rng.nextFloat()*6.2832f,d=250f+g.rng.nextFloat()*550f; float x=g.active.x+(float)Math.cos(a)*d,z=g.active.z+(float)Math.sin(a)*d; if(g.world.terrainHeight(x,z)<0.5f||!g.world.walkable(x,z)||g.world.nearestPoi(x,z,60f)!=null||g.bases.nearCamp(x,z,40f)!=null) continue; treasures.add(new float[]{x,z,tier}); g.say("You find a TREASURE MAP! An X marks a spot about "+(int)d+" m away. Check the Atlas."); return true; } return false; }
    float[] nearestTreasure(){ float[] b=null; float bd=1e18f; if(g.active==null) return null; for(float[] t:treasures){ float d=d2(t[0],t[1],g.active.x,g.active.z); if(d<bd){ bd=d; b=t; } } return b; }
    public void treasureTick(float dt){ if(treasures.isEmpty()||sailing||boarding!=null||g.active==null||g.active.down) return; float[] t=nearestTreasure(); if(t==null||d2(t[0],t[1],g.active.x,g.active.z)>3.6f*3.6f){ digT=0; return; } digT+=dt; if(digT<0.1f) g.floatText(g.active.x,g.active.y+3f,g.active.z,"Digging...",0xffe080); if(digT<2.2f) return; digT=0; treasures.remove(t); int tier=(int)t[2]; int lv=Math.max(1,g.active.level);
        int gg=(int)((250+90*lv)*(1+tier*0.8f)); g.gold+=gg; float[] m=new float[]{0,40+25*tier,30+15*tier,25+20*tier}; g.giveMat(m); g.addXp(g.active,(long)(60L*lv*(tier+1)));
        for(int i=0;i<1+tier/2;i++) g.giveItem(Item.gen(g.rng,lv+tier+1,g.rng.nextInt(5),-1)); g.say("TREASURE! A chest holds "+gg+" gold, supplies and fine gear."); g.fx(1,t[0],g.world.height(t[0],t[1])+1f,t[1],0,0,6f,1.4f,0xffd040); g.snd(Sfx.FANFARE,t[0],t[1]);
        if(g.rng.nextFloat()<0.35f){ int n=3+g.rng.nextInt(3); for(int i=0;i<n;i++){ float a=i*6.2832f/n; Game.Unit u=g.makeFoe(Defs.SKELETON,lv+1,t[0]+(float)Math.cos(a)*7f,t[1]+(float)Math.sin(a)*7f); g.units.add(u); } g.say("The chest was guarded! Skeletons claw out of the sand."); } }

    // ---- sea legends: the Ghost Admiral and the Leviathan -------------------
    public int legendsSlain; public float legendCd=300f;
    public Ship legendAlive(){ for(Ship s:ships) if(s.legend>0&&s.alive()) return s; return null; }
    /** kind 1 = Ghost Admiral (a boardable phantom man-o-war), 2 = Leviathan (a sea monster that crushes ships) */
    public Ship spawnLegend(int kind){ if(flagship==null||g.active==null||legendAlive()!=null) return null; int lv=Math.max(8,g.active.level+2);
        for(int tr=0;tr<80;tr++){ float a=g.rng.nextFloat()*6.28f,d=85f+g.rng.nextFloat()*85f; float x=flagship.x+(float)Math.cos(a)*d,z=flagship.z+(float)Math.sin(a)*d; if(!deep(x,z)||g.world.terrainHeight(x+8,z)>-1f) continue;
            Ship s=newShip(kind==1?MOWAR:HULK,1,x,z,(float)Math.atan2(flagship.x-x,flagship.z-z)); if(!clear(s,x,z)||!seaLine(x,z,flagship.x,flagship.z)){ ships.remove(s); continue; }
            s.legend=kind; s.lvl=lv; s.ghost=kind==1; s.name=kind==1?"The Ghost Admiral":"The Leviathan"; s.maxhp=kind==1?HP[MOWAR]*(1f+0.05f*lv)*2.2f:2600f*(1f+0.05f*lv); s.hp=s.maxhp; legendCd=900f;
            g.say(kind==1?"A ghostly sail rises from the mist: THE GHOST ADMIRAL hunts you!":"The sea heaves... THE LEVIATHAN rises from the deep!"); g.snd(Sfx.HORN,x,z); return s; }
        return null; }
    void legendDown(Ship s){ if(s==null||s.legend==0||s.paid) return; s.paid=true; legendsSlain++; legendCd=900f; int lv=Math.max(1,s.lvl); int gg=2500+500*lv; g.gold+=gg; g.awardAllSkill("felled "+s.name); g.addXp(g.active,400L*lv);
        Item it=Item.gen(g.rng,lv+4,g.rng.nextInt(5),5); it.name=(s.legend==1?"Admiral's ":"Leviathan-hide ")+it.name; g.giveItem(it); giveMap(4); g.deed(0.3f,"Slew "+s.name);
        g.say("SEA LEGEND SLAIN: "+s.name+"! +"+gg+"g, a relic and a master treasure map."); g.snd(Sfx.FANFARE,s.x,s.z); }
    /** the Leviathan: hunts your ships, slams anything near it and drags the flagship */
    float[] leviAi(Ship s,float dt){ Ship tgt=null; float bd=1e18f; for(Ship o:ships){ if(o.team!=0||o.sink>0||o.hp<=0) continue; float d=d2(o.x,o.z,s.x,s.z); if(d<bd){ bd=d; tgt=o; } }
        if(tgt==null||bd>320f*320f) return new float[]{s.hd+(float)Math.sin(g.time*0.2f+s.id)*0.5f,0.2f,1f};
        float d=(float)Math.sqrt(bd); if(s.slamT>0) s.slamT-=dt;
        if(d<24f&&s.slamT<=0){ s.slamT=4.5f; int n=0; for(Ship o:ships){ if(o.team!=0||o.sink>0||o.hp<=0) continue; if(d2(o.x,o.z,s.x,s.z)<=24f*24f){ hit(o,45f+3.5f*s.lvl,1,o.x,1.5f,o.z); o.sp*=0.4f; n++; } }
            g.fx(1,s.x,1.5f,s.z,0,0,9f,0.9f,0x40a080); g.fx(3,s.x,0f,s.z,0,0,12f,1.2f,0xe0f0ff); g.floatText(s.x,6f,s.z,"CRUSH!",0x60e0c0); g.snd(Sfx.CRIT,s.x,s.z); if(n>0&&g.rng.nextInt(3)==0) g.say("The Leviathan's tentacles crash down on your ships!"); }
        return new float[]{(float)Math.atan2(tgt.x-s.x,tgt.z-s.z),d>10f?0.9f:0.15f,1f}; }
    // ---- naumachia: naval battles in the flooded colosseum ----------------------
    public boolean arenaActive,arenaTempFlag; final HashMap<Ship,float[]> arenaPre=new HashMap<>();
    public String naumachiaBlock(){ if(!hasFlagship) return "You need a flagship to fight a naumachia"; if(flagDown||flagCd>0) return "Your flagship is being raised"; if(sailing||boarding!=null) return "Not while at sea"; return null; }
    /** put the flagship (and up to three fleet ships) into the flooded ring; the party sails with them */
    public void arenaDeploy(float cx,float cz,float R,boolean prize){ if(boarding!=null) cutLoose(); arenaPre.clear(); arenaTempFlag=false; arenaPrize=prize; arenaPrizeTaken=false; arenaPrizeShip=null;
        for(Ship s:new ArrayList<>(ships)) if(s.team!=0) ships.remove(s);
        Ship f=flagship; if(f!=null&&f.alive()) arenaPre.put(f,new float[]{f.x,f.z,f.hd,f.hp}); else { f=newShip(FLAG,0,cx,cz,0); f.flag=true; f.name=flagName; f.maxhp=maxHpOf(f); f.hp=f.maxhp; flagship=f; arenaTempFlag=true; }
        f.x=cx-(R-30f); f.z=cz; f.hd=1.5708f; f.sp=0; f.crippled=false; int k=0;
        for(Ship s:fleet){ if(!s.alive()||k>=3) continue; arenaPre.put(s,new float[]{s.x,s.z,s.hd,s.hp}); s.x=cx-(R-26f); s.z=cz+(k%2==0?1f:-1f)*(12f+9f*(k/2)); s.hd=1.5708f; s.sp=0; s.crippled=false; k++; }
        sailing=true; arenaActive=true; balls.clear(); }
    public void arenaSpawnRound(int w,int lv,float cx,float cz,float R){ int allies=0; for(Ship s:ships) if(s.team==0&&s.alive()) allies++; int extra=Math.max(0,(allies-1)/2);
        int[] base=w==1?new int[]{SLOOP,SLOOP}:w==2?new int[]{BRIG,BRIG,SLOOP}:new int[]{GALLEON,BRIG,BRIG}; if(arenaPrize&&w==3) base=new int[]{PRIZE_TYPE[Math.min(2,prizesWon)],BRIG,BRIG}; if(arenaPrize&&w<3) extra=Math.min(extra,1); int n=base.length+extra;
        for(int i=0;i<n;i++){ int type=i<base.length?base[i]:(w==3?BRIG:SLOOP); float z=cz+(i-(n-1)/2f)*15f; Ship s=newShip(type,1,cx+(R-30f),z,-1.5708f); s.arena=true; s.lvl=lv; s.maxhp=HP[type]*(1f+0.05f*lv); if(arenaPrize&&w==3&&i==0){ int pi=Math.min(2,prizesWon); s.elite=pi+1; s.maxhp=HP[type]*PRIZE_HPX[pi]*(1f+0.05f*lv); s.name=PRIZE_NAME[pi]; } else if(w==3&&i==0){ s.maxhp*=1.5f; s.name="Champion's "+NAME[type]; } else s.name="Gladiator "+NAME[type]; s.hp=s.maxhp; }
        g.say(arenaPrize?(w==3?"FINAL ROUND! "+PRIZE_NAME[Math.min(2,prizesWon)]+" enters the ring. Board and capture her!":"Round "+w+": disable and BOARD all "+n+" ships."):w==3?"FINAL ROUND! The champion's warship enters the flooded ring.":"Round "+w+": "+n+" ships enter the flooded ring."); }
    public int arenaFoesAlive(){ int n=0; for(Ship s:ships) if(s.arena&&s.team!=0&&s.alive()) n++; return n; }
    public void arenaEnd(){ if(boarding!=null) cutLoose(); for(Ship s:new ArrayList<>(ships)) if(s.arena) ships.remove(s);
        for(Map.Entry<Ship,float[]> e:arenaPre.entrySet()){ Ship s=e.getKey(); float[] v=e.getValue(); s.x=v[0]; s.z=v[1]; s.hd=v[2]; s.sp=0; s.hp=Math.max(s.hp,Math.max(v[3],s.maxhp*0.5f)); }
        for(Ship s:ships) s.crippled=false; if(arenaTempFlag&&flagship!=null){ ships.remove(flagship); flagship=null; } arenaTempFlag=false;
        if(arenaPrizeShip!=null){ Ship p=arenaPrizeShip; arenaPrizeShip=null; Ship ref=flagship; if(ref==null) for(Ship s:fleet) if(s!=p&&s.alive()){ ref=s; break; } float bx=p.x,bz=p.z; if(ref!=null){ bx=ref.x; bz=ref.z; } else { float[] w=g.arenaPoi!=null?portWater(g.arenaPoi):null; if(w==null) w=waterSpot(g.arenaRetX,g.arenaRetZ,600f); if(w!=null){ bx=w[0]; bz=w[1]; } } placeNear(p,bx,bz); }
        arenaPre.clear(); balls.clear(); arenaActive=false; arenaPrize=false; sailing=false; }
    void placeNear(Ship p,float x,float z){ for(int r=0;r<=60;r+=10) for(int k=0;k<8;k++){ float a=k*0.785f; float px=x+(float)Math.cos(a)*(r+12f),pz=z+(float)Math.sin(a)*(r+12f); if(clear(p,px,pz)){ p.x=px; p.z=pz; p.sp=0; return; } } p.x=x; p.z=z; p.sp=0; }
    // ---- prize matches: capture a special ship by boarding ----------------------
    public static final String[] PRIZE_NAME={"The Gilded Corsair","The Imperial Galleon","The Emperor's Dreadnought"};
    public static final int[] PRIZE_TYPE={2,3,4}; public static final float[] PRIZE_HPX={1.5f,1.6f,1.8f};
    public int prizesWon; public boolean arenaPrize,arenaPrizeTaken; Ship arenaPrizeShip;
    void arenaCapture(Ship s){ shipsTaken++; arenaPrizeShip=null;
        crewXp(Math.max(1,s.lvl)); if(s.elite>0){ arenaPrizeTaken=true; if(prizesWon<3){ prizesWon++; s.team=0; s.arena=false; s.crippled=false; s.hp=s.maxhp; s.crew=CREW[s.type]; s.tgt=null; fleet.add(s); arenaPrizeShip=s; g.deed(0.3f,"Won "+s.name+" in the arena"); g.say("PRIZE CAPTURED! "+s.name+" joins your fleet!"); }
            else { g.gold+=5000; s.hp=0; s.sink=0.001f; g.say("The crowd roars and awards a purse of 5000 gold."); } return; }
        g.say("The "+s.name+" strikes her colours!"); s.hp=0; s.sink=0.001f; }
    public String prizeName(){ return prizesWon<3?PRIZE_NAME[prizesWon]:"a purse of gold"; }
    // ---- crews: recruited heroes posted aboard ships ------------------------------
    public static final int[] SLOTS={1,2,2,3,3,4,1,1,2,2,2};
    public static final String[] ROLE={"Gunner","Surgeon","Navigator","Marine"};
    public static final String[] ROLE_FX={"cannon damage and reload","repairs the hull","speed and turning","hull strength; fights in boardings"};
    public Game.Team flagCrew; int flagCrewId=-1; boolean crewPending; float crewT;
    public static int roleOf(int cls){ switch(cls){ case 2:case 3:case 6:case 9:case 10: return 0; case 5:case 8:case 12:case 14: return 1; case 0:case 4:case 11: return 2; default: return 3; } }
    public Game.Team crewTeamOf(Ship s){ return s==null?null:s.flag?flagCrew:s.crewTeam; }
    public int slotsOf(Ship s){ return SLOTS[s.type]+(s.elite>0?1:0); }
    public ArrayList<Ship> myShips(){ ArrayList<Ship> r=new ArrayList<>(); if(flagship!=null&&flagship.alive()) r.add(flagship); for(Ship s:fleet) if(s.alive()) r.add(s); return r; }
    public ArrayList<Game.Unit> officers(Ship s){ ArrayList<Game.Unit> r=new ArrayList<>(); Game.Team t=crewTeamOf(s); if(t!=null) for(Game.Unit u:t.members) if(u.kind==0) r.add(u); return r; }
    public Game.Unit captainOf(Ship s){ Game.Unit b=null; for(Game.Unit u:officers(s)) if(b==null||u.level>b.level) b=u; return b; }
    public Ship shipOfCrew(Game.Team t){ if(t==null) return null; if(t==flagCrew) return flagship; for(Ship s:fleet) if(s.crewTeam==t) return s; return null; }
    void resolveCrew(){ if(!crewPending) return; crewPending=false; if(flagCrewId>=0) flagCrew=g.teamById(flagCrewId); for(Ship s:fleet) if(s.crewTeamId>=0) s.crewTeam=g.teamById(s.crewTeamId); }
    public String crewBlock(Game.Unit h,Ship s){ if(h==null||s==null) return "No such ship"; if(h.kind!=0||h.dead) return "He cannot serve"; if(h==g.active) return "You command from the helm; post your other heroes"; if(boarding!=null) return "Not during a boarding"; if(g.arenaWave>0) return "Not during the games"; if(!s.alive()||s.team!=0) return "That ship is not yours"; if(h.team!=null&&h.team==crewTeamOf(s)) return "Already aboard"; if(g.sieges.size()>0&&h.team!=null&&h.team.real&&h.team!=g.playerTeam()) return "He is busy elsewhere"; if(officers(s).size()>=slotsOf(s)) return "No free berth aboard "+s.name; return null; }
    public boolean assign(Game.Unit h,Ship s){ if(crewBlock(h,s)!=null) return false; resolveCrew(); Game.Team t=crewTeamOf(s); if(t==null||!g.teams.contains(t)){ t=g.newTeam("Crew of "+s.name); t.crew=true; t.order=Game.O_HOLD; t.real=false; if(s.flag) flagCrew=t; else s.crewTeam=t; }
        g.moveHero(h,t); t.crew=true; if(t.leader==null) t.leader=h; h.target=null; g.removeUnit(h); refreshCrew(s); g.say(h.name+" takes a post aboard "+s.name+" as "+ROLE[roleOf(h.cls)]+"."); return true; }
    public boolean unassign(Game.Unit h){ Game.Team t=h==null?null:h.team; if(t==null||!t.crew||boarding!=null) return false; Game.Team pt=g.playerTeam(); if(pt==null||g.active==null) return false; Ship s=shipOfCrew(t);
        h.x=g.active.x+1.5f; h.z=g.active.z+1.5f; h.y=g.world.height(h.x,h.z); g.moveHero(h,pt); if(!h.inWorld) g.addUnit(h); if(s!=null) refreshCrew(s); g.say(h.name+" leaves the crew and rejoins your company."); return true; }
    /** apply the crew's class roles to a ship */
    void refreshCrew(Ship s){ float dmg=1f,cd=1f,spd=1f,turn=1f,reg=0f,hpf=1f; Game.Unit cap=captainOf(s);
        for(Game.Unit h:officers(s)){ float w=1f+h.level*0.05f; switch(roleOf(h.cls)){ case 0: dmg+=0.05f*w; cd-=0.025f*w; break; case 1: reg+=0.004f*w; break; case 2: spd+=0.025f*w; turn+=0.05f*w; break; default: hpf+=0.04f*w; } if(h==cap){ dmg+=0.02f*w; spd+=0.01f*w; } float[] lb=g.lore.shipBonus(h); dmg+=lb[0]; cd-=lb[1]; spd+=lb[2]; hpf+=lb[3]; reg+=lb[4]; }
        s.cDmg=Math.min(1.7f,dmg); s.cCd=Math.max(0.7f,cd); s.cSpd=Math.min(1.25f,spd); s.cTurn=Math.min(1.5f,turn); s.cRegen=Math.min(0.02f,reg);
        float f=Math.min(1.4f,hpf); float base=s.flag?HP[FLAG]*(1f+0.2f*up[0]):s.maxhp/s.cHp; float nm=base*f; if(s.maxhp>0f&&Math.abs(nm-s.maxhp)>0.01f){ s.hp=Math.min(nm,s.hp*nm/s.maxhp); s.maxhp=nm; } s.cHp=f; }
    public String crewSummary(Ship s){ StringBuilder b=new StringBuilder(); if(s.cDmg>1.001f) b.append("+").append(Math.round((s.cDmg-1f)*100f)).append("% guns "); if(s.cCd<0.999f) b.append("-").append(Math.round((1f-s.cCd)*100f)).append("% reload "); if(s.cSpd>1.001f) b.append("+").append(Math.round((s.cSpd-1f)*100f)).append("% speed "); if(s.cTurn>1.001f) b.append("+").append(Math.round((s.cTurn-1f)*100f)).append("% turn "); if(s.cHp>1.001f) b.append("+").append(Math.round((s.cHp-1f)*100f)).append("% hull "); if(s.cRegen>0f) b.append("repairs ").append(Math.round(s.cRegen*1000f)/10f).append("%/s"); return b.length()==0?"no bonuses yet":b.toString().trim(); }
    /** called each tick for a crew team: keeps it riding with its ship, never wandering on land */
    public void crewTick(Game.Team t){ resolveCrew(); t.order=Game.O_HOLD; t.path=null; if(t.real) g.dematerialize(t);
        for(int k=t.members.size()-1;k>=0;k--){ Game.Unit m=t.members.get(k); if(m.kind!=0) t.members.remove(k); else if(m.inWorld&&boarding==null) g.removeUnit(m); }
        if(t.members.isEmpty()&&boarding==null){ if(t==flagCrew) flagCrew=null; for(Ship s:fleet) if(s.crewTeam==t) s.crewTeam=null; g.teams.remove(t); return; }
        if(t.leader==null||!t.members.contains(t.leader)) t.leader=g.firstHero(t);
        Ship s=shipOfCrew(t); if(s!=null){ t.x=s.x; t.z=s.z; } else if(t!=flagCrew){ crewDissolve(t); } }
    void crewDissolve(Game.Team t){ Game.Team pt=g.playerTeam(); if(pt==null||g.active==null) return; for(Game.Unit h:new ArrayList<>(t.members)){ h.x=g.active.x+1.5f; h.z=g.active.z+1.5f; h.y=g.world.height(h.x,h.z); g.moveHero(h,pt); if(!h.inWorld) g.addUnit(h); } }
    /** a fleet ship is lost, scrapped or converted: its officers are pulled from the water and rejoin you hurt */
    void crewAshore(Ship s){ Game.Team t=s.crewTeam; if(t==null) return; s.crewTeam=null; int n=0; for(Game.Unit h:new ArrayList<>(t.members)){ if(h.kind!=0) continue; h.hp=Math.max(1f,Math.min(h.hp,h.maxhp*0.3f)); n++; } crewDissolve(t); if(n>0) g.say(n+" of the "+s.name+"'s officers are saved and rejoin your company, hurt."); }
    void crewHurt(){ if(flagCrew==null) return; int n=0; for(Game.Unit h:flagCrew.members){ if(h.kind!=0) continue; h.hp=Math.max(1f,Math.min(h.hp,h.maxhp*0.4f)); n++; } if(n>0) g.say("Your officers are pulled from the wreck; they will serve the raised flagship."); }
    void crewXp(int lv){ for(Ship s:ships){ if(s.team!=0||!s.alive()) continue; Game.Team t=crewTeamOf(s); if(t==null) continue; if(flagship!=null&&d2(s.x,s.z,flagship.x,flagship.z)>140f*140f) continue; for(Game.Unit h:t.members) if(h.kind==0&&!h.dead) g.addXp(h,18L*lv); } }
    // ---- ship versus shore: bombardment and coastal batteries -------------------
    public int shoreKills,fleetVolleys,harborsBroken; final HashMap<String,Float> sortieT=new HashMap<>(); final HashSet<String> harbDone=new HashSet<>(); public final HashMap<String,Integer> blockPulse=new HashMap<>(); final HashMap<String,Float> blockT=new HashMap<>(); final HashMap<String,Float> batT=new HashMap<>(); float batMsgT;
    /** nearest hostile garrison fighter within range of a ship (the target of a shore bombardment) */
    public Game.Unit landTarget(Ship s,float r){ Game.Unit best=null; float bd=r*r; for(Game.Unit u:g.units){ if(u.kind!=2||u.dead||u.home==null||u.prey()) continue; float d=d2(u.x,u.z,s.x,s.z); if(d<bd&&g.world.terrainHeight(u.x,u.z)>-0.4f){ bd=d; best=u; } } return best; }
    void landImpact(Ball b){ g.fx(1,b.x,g.world.height(b.x,b.z)+0.6f,b.z,0,0,6f,0.9f,0xffb050); g.fx(2,b.x,g.world.height(b.x,b.z)+0.3f,b.z,0,0,4f,0.7f,0x806040); g.snd(Sfx.CRIT,b.x,b.z);
        if(b.team!=0) return; for(Game.Unit u:new ArrayList<>(g.units)){ if(u.kind!=2||u.dead||u.prey()) continue; float dx=u.x-b.x,dz=u.z-b.z,d=(float)Math.sqrt(dx*dx+dz*dz); if(d>5.5f) continue; float dm=b.dmg*2.2f*(1.4f-0.2f*d)*(u.boss?0.7f:1f); g.hurt(g.active,u,dm,0xffb050,false); if(u.dead&&u.home!=null){ shoreKills++; if(shoreKills==1) g.say("Your guns break the shore garrison! Ships can shell coastal forts and camps from the water."); } else if(!u.dead&&d<3f) g.knock(u,g.active,1.5f); } }
    void batteryTick(float dt){ if(batMsgT>0) batMsgT-=dt; if(g.garrisons.isEmpty()) return; Ship tg=null;
        for(Map.Entry<String,ArrayList<Game.Unit>> e:g.garrisons.entrySet()){ int alive=0; float cx=0,cz=0; int lv=1; for(Game.Unit u:e.getValue()){ if(u.dead) continue; alive++; cx+=u.x; cz+=u.z; lv=Math.max(lv,u.level); } if(alive==0) continue; World.Poi p=null; try{ p=g.findPoi(e.getKey()); }catch(Exception ex){ continue; } if(p==null||g.isOwned(p)) continue;
            boolean armed=p.type==World.T_FORT||p.type==World.T_CAMP||((p.type==World.T_TOWN||p.type==World.T_VILLAGE)&&g.hostile.contains(p.id)); if(!armed) continue;
            Float t0=batT.get(e.getKey()); float t=t0==null?2f:t0; t-=dt; if(t>0f){ batT.put(e.getKey(),t); continue; }
            tg=null; float bd=74f*74f; for(Ship s:ships){ if(s.team!=0||s.sink>0||s.hp<=0) continue; float d=d2(s.x,s.z,p.x,p.z); if(d<bd){ bd=d; tg=s; } } if(tg==null){ batT.put(e.getKey(),0.5f); continue; }
            float d=(float)Math.sqrt(bd); float ux=(tg.x-p.x)/Math.max(1f,d),uz=(tg.z-p.z)/Math.max(1f,d); float bx=p.x+ux*Math.min(d,24f),bz=p.z+uz*Math.min(d,24f); int n=Math.min(3,1+alive/5);
            for(int i=0;i<n;i++){ float t2=(float)Math.sqrt(d2(tg.x,tg.z,bx,bz))/44f; float px=tg.x+(float)Math.sin(tg.hd)*tg.sp*t2+(g.rng.nextFloat()-0.5f)*5f,pz=tg.z+(float)Math.cos(tg.hd)*tg.sp*t2+(g.rng.nextFloat()-0.5f)*5f; float dx=px-bx,dz=pz-bz,dl=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f;
                Ball b=new Ball(); b.x=bx+(g.rng.nextFloat()-0.5f)*4f; b.z=bz+(g.rng.nextFloat()-0.5f)*4f; b.y=2.4f; b.vx=dx/dl*44f; b.vz=dz/dl*44f; b.vy=6.6f+g.rng.nextFloat()*0.4f; b.dmg=Math.min(24f,6f+0.55f*lv+(p.type==World.T_FORT?3f:0f)); b.team=1; b.life=3f; balls.add(b); g.fx(1,b.x,b.y,b.z,0,0,2.4f,0.5f,0xb0b0b0); }
            g.snd(Sfx.CANNON,bx,bz); batT.put(e.getKey(),7f); sortie(p,lv,alive);
            if(batMsgT<=0f){ batMsgT=25f; g.say("Shore batteries at "+p.name+" open fire! Sail clear, or silence them with your guns."); } } }
    // ---- v91 harbour defenders ----
    public int sortie(World.Poi p,int lv,int alive){ Float c=sortieT.get(p.id); if(c!=null&&g.playTime<c) return 0; if(p.type!=World.T_TOWN&&p.type!=World.T_FORT) return 0; float[] w=portWater(p); if(w==null||flagship==null) return 0;
        int n=Math.max(1,Math.min(3,1+lv/8)); int made=0; for(int k=0;k<n;k++){ for(int tr=0;tr<10;tr++){ float x=w[0]+(g.rng.nextFloat()-0.5f)*40f,z=w[1]+(g.rng.nextFloat()-0.5f)*40f; if(!deep(x,z)) continue; int tier=Math.max(0,Math.min(3,lv/9+(k==0?1:0))); Ship s=newShip(tier,1,x,z,(float)Math.atan2(flagship.x-x,flagship.z-z)); if(!clear(s,x,z)){ ships.remove(s); continue; }
            s.lvl=lv; s.harbor=p.id; s.name=p.name+" Guard"; s.maxhp=HP[tier]*(1f+0.05f*lv); s.hp=s.maxhp; made++; break; } }
        sortieT.put(p.id,g.playTime+420f); harbDone.remove(p.id); if(made>0) g.say("The harbour of "+p.name+" sends out "+made+" guard ship"+(made>1?"s":"")+"!"); return made; }
    void harborCheck(Ship s){ for(Ship o:ships) if(o!=s&&s.harbor.equals(o.harbor)&&o.alive()) return; if(!harbDone.add(s.harbor)) return; World.Poi p=g.findPoi(s.harbor); int lv=Math.max(1,s.lvl); int gold=40*lv; g.gold+=gold; harborsBroken++; g.addXp(g.active,30L*lv);
        sortieT.put(s.harbor,g.playTime+900f); g.say("The harbour guard of "+(p!=null?p.name:"the port")+" is sunk! +"+gold+"g."); if(p!=null){ ArrayList<Game.Unit> gl=g.garrisons.get(p.id); if(gl!=null) for(Game.Unit u:gl) if(!u.dead&&!u.boss&&g.rng.nextFloat()<0.3f){ u.hp=Math.max(1f,u.hp*0.6f); } } }
    // ---- v91 blockade ----
    void blockadeTick(float dt){ if(!sailing||boarding!=null||flagship==null||!flagship.alive()) return;
        for(Map.Entry<String,ArrayList<Game.Unit>> e:g.garrisons.entrySet()){ World.Poi p=g.findPoi(e.getKey()); if(p==null||g.isOwned(p)||(p.type!=World.T_TOWN&&p.type!=World.T_FORT)) continue; if(p.type==World.T_TOWN&&!g.hostile.contains(p.id)) continue;
            if(d2(flagship.x,flagship.z,p.x,p.z)>70f*70f) continue; boolean guards=false; for(Ship o:ships) if(p.id.equals(o.harbor)&&o.alive()) guards=true; if(guards) continue;
            int n=blockPulse.containsKey(p.id)?blockPulse.get(p.id):0; if(n>=3) continue; Float c=blockT.get(p.id); float t=(c==null?0f:c)+dt; if(t<40f){ blockT.put(p.id,t); continue; } blockT.put(p.id,0f);
            int lv=1,alive=0; for(Game.Unit u:e.getValue()){ if(u.dead) continue; alive++; lv=Math.max(lv,u.level); if(!u.boss) u.hp=Math.max(1f,u.hp*0.85f); } if(alive==0) continue; blockPulse.put(p.id,n+1); int gold=15*lv*(n+1); g.gold+=gold;
            g.say("Blockade of "+p.name+" bites ("+(n+1)+"/3): the garrison weakens, merchants pay "+gold+"g for passage."+(n==2?" The port is broken.":"")); if(n==2) g.addXp(g.active,40L*lv); } }
    // ---- spawning ------------------------------------------------------
    void spawnTick(float dt){ if(arenaActive||!sailing||boarding!=null||flagship==null) return; legendCd-=dt; if(legendCd<=0&&g.active.level>=9&&g.rng.nextFloat()<dt/90f) spawnLegend(g.active.level>=12&&g.rng.nextBoolean()?1:2); spawnT-=dt; if(spawnT>0) return; spawnT=45f+g.rng.nextFloat()*50f; int foes=0; for(Ship s:ships) if(s.team!=0&&s.alive()) foes++; if(foes>=3) return; spawnPirates(1+g.rng.nextInt(1+Math.min(2,fleet.size()/2+1))); }
    public int spawnPirates(int n){ if(flagship==null) return 0; int made=0; int lv=Math.max(1,g.active.level+g.rng.nextInt(3)-1); for(int k=0;k<n;k++){ for(int tr=0;tr<12;tr++){ float a=g.rng.nextFloat()*6.28f,d=110f+g.rng.nextFloat()*50f; float x=flagship.x+(float)Math.cos(a)*d,z=flagship.z+(float)Math.sin(a)*d; if(!deep(x,z)||g.world.terrainHeight(x+8,z)>-1f) continue; int tier=Math.max(0,Math.min(4,lv/7+g.rng.nextInt(2)-(g.rng.nextInt(3)==0?1:0))); Ship s=newShip(tier,1,x,z,(float)Math.atan2(flagship.x-x,flagship.z-z)); if(!clear(s,x,z)||!seaLine(x,z,flagship.x,flagship.z)){ ships.remove(s); continue; } s.lvl=lv; s.name=PIRATE_NAMES[g.rng.nextInt(PIRATE_NAMES.length)]; s.maxhp=HP[tier]*(1f+0.05f*lv); s.hp=s.maxhp; s.ghost=lv>=14&&g.rng.nextInt(5)==0&&k==0; if(s.ghost){ s.name="Ghost "+NAME[tier]; s.maxhp*=1.4f; s.hp=s.maxhp; } made++; break; } }
        if(made>0) g.say(made==1?"Sail ho! A ship is closing on you.":"Sail ho! "+made+" ships are closing on you."); return made; }
    static final String[] PIRATE_NAMES={"Black Gull","Salt Widow","Crimson Tide","Mad Mary","Dread Harpy","Grim Albatross","Storm Jackal","Sea Wraith","Rotten Crown","Ember Kraken"};

    // ---- boarding ------------------------------------------------------
    public Ship boardable(){ if(!sailing||boarding!=null||flagship==null) return null; Ship best=null; float bd=1e9f; for(Ship o:ships){ if(o.team==0||o.sink>0||o.hp<=0) continue; float d=d2(o.x,o.z,flagship.x,flagship.z); float R=(o.len()+flagship.len())*0.5f+6f; if(d<R*R&&d<bd){ bd=d; best=o; } } return best; }
    public boolean canBoard(Ship o){ return o!=null&&o.legend!=2&&(!o.arena||(arenaPrize&&o.crippled))&&o.hp<=o.maxhp*0.6f; }
    public boolean startBoarding(){ Ship o=boardable(); if(o==null||!canBoard(o)||g.active.down) return false; Ship f=flagship;
        float fx=(float)Math.sin(f.hd),fz=(float)Math.cos(f.hd); float rx=fz,rz=-fx; float side=((o.x-f.x)*rx+(o.z-f.z)*rz)>=0?1f:-1f; o.hd=f.hd; o.x=f.x+rx*side*4.4f; o.z=f.z+rz*side*4.4f; o.sp=0; f.sp=0;
        Boarding b=new Boarding(); b.foe=o; float[][] ds=new float[2][]; ds[0]=new float[]{f.x,f.z,f.len()*0.42f,2.4f,fx,fz,1.35f}; ds[1]=new float[]{o.x,o.z,o.len()*0.42f,2.4f,fx,fz,1.35f}; g.world.decks=ds;
        int lv=Math.max(1,o.lvl); int n=Math.max(4,Math.min(20,CREW[o.type]/2+2+(o.elite>0?4:0))); for(int i=0;i<n;i++){ int cls=o.ghost?(i%4==3?Defs.WRAITH:Defs.SKELETON):(i%4==3?Defs.BARCHER:Defs.BANDIT); float lt=(g.rng.nextFloat()-0.5f)*1.2f,lf=((float)i/n-0.5f)*o.len()*0.7f; Game.Unit u=g.makeFoe(cls,lv,o.x+rx*side*0+fx*lf+fz*lt,o.z+fz*lf-fx*lt); u.y=1.35f; g.units.add(u); u.inWorld=true; b.crew.add(u); }
        { Game.Unit c=g.makeFoe(o.ghost?Defs.WRAITH:Defs.WARLORD,lv+2,o.x+fx*o.len()*0.25f,o.z+fz*o.len()*0.25f); c.boss=true; c.name=o.legend==1?"The Ghost Admiral":"Captain of the "+o.name; if(o.legend==1) c.maxhp*=1.5f; c.maxhp*=1.3f; if(o.elite>0) c.maxhp*=1.6f; c.hp=c.maxhp; c.y=1.35f; g.units.add(c); c.inWorld=true; b.crew.add(c); }
        int m=Math.min(12,2+crewOf(f)/4+fleetCrew(f)/6); for(int i=0;i<m;i++){ Game.Unit u=g.makeSoldier(i%4==3?2:1,Math.max(1,g.active.level),f.x+fz*((i%3)-1)*0.9f-fx*(1+i/3)*0.9f,f.z-fx*((i%3)-1)*0.9f-fz*(1+i/3)*0.9f); u.y=1.35f; g.addToTeam(g.active.team,u); g.addUnit(u); b.marines.add(u); }
        { ArrayList<Ship> mine=new ArrayList<>(); mine.add(f); for(Ship s2:fleet) if(s2.alive()&&s2!=f&&d2(s2.x,s2.z,f.x,f.z)<70f*70f) mine.add(s2); int k=0; for(Ship s2:mine) for(Game.Unit h:officers(s2)){ if(k>=6||h.dead) continue; b.officers.add(h); b.offTeam.add(h.team); h.x=f.x+fz*((k%3)-1)*0.9f-fx*(1.2f+k/3)*0.9f; h.z=f.z-fx*((k%3)-1)*0.9f-fz*(1.2f+k/3)*0.9f; h.y=1.35f; h.down=false; h.hp=Math.max(h.hp,h.maxhp*0.5f); h.target=null; g.addToTeam(g.active.team,h); g.addUnit(h); k++; } }
        boarding=b; g.say("BOARDERS AWAY! Cut down the "+o.name+"'s crew."); g.snd(Sfx.HORN,o.x,o.z); return true; }
    int fleetCrew(Ship f){ int c=0; for(Ship s:fleet) if(s.alive()&&d2(s.x,s.z,f.x,f.z)<80f*80f) c+=s.crew; return c; }
    void boardingTick(float dt){ if(boarding==null) return; boolean any=false; for(Game.Unit u:boarding.crew) if(!u.dead&&u.hp>0) any=true; if(!any) endBoarding(true); }
    public void cutLoose(){ if(boarding!=null){ g.say("You cut the grapples and fall away."); endBoarding(false); } }
    void endBoarding(boolean won){ Boarding b=boarding; if(b==null) return; boarding=null; g.world.decks=new float[0][]; for(int oi=0;oi<b.officers.size();oi++){ Game.Unit h=b.officers.get(oi); Game.Team ot=b.offTeam.get(oi); g.removeUnit(h); if(h.dead||h.down||h.hp<=0f){ h.dead=false; h.down=false; h.hp=Math.max(1f,h.maxhp*0.25f); } if(ot!=null&&g.teams.contains(ot)) g.addToTeam(ot,h); else if(g.playerTeam()!=null){ g.addToTeam(g.playerTeam(),h); g.addUnit(h); } } for(Game.Unit u:b.marines){ u.dead=true; u.hp=0; if(g.active.team!=null) g.active.team.members.remove(u); g.removeUnit(u); } for(Game.Unit u:b.crew){ if(!u.dead){ u.dead=true; } g.removeUnit(u); }
        b.foe.locked=false; if(flagship!=null) flagship.locked=false;
        if(won&&b.foe.alive()&&b.foe.arena){ arenaCapture(b.foe); }
        else if(won&&b.foe.alive()){ legendDown(b.foe); shipsTaken++; plunder(b.foe,1.0f,true); g.deed(0.2f,"Took a ship"); if(fleet.size()<fleetCap()&&!b.foe.ghost){ b.foe.team=0; b.foe.hp=Math.max(b.foe.maxhp*0.3f,10f); b.foe.crew=Math.max(3,CREW[b.foe.type]/3); b.foe.name="Prize "+NAME[b.foe.type]; b.foe.tgt=null; fleet.add(b.foe); g.say("The "+b.foe.name+" joins your fleet."); } else { b.foe.hp=0; b.foe.sink=0.001f; g.say(b.foe.ghost?"The ghost ship dissolves into mist.":"No room in your fleet: the prize is scuttled."); } }
        if(flagship!=null&&sailing) pinRiders(0f); }
    /** party wipe or similar: cleanly leave the sea layer */
    public void onWipe(){ if(boarding!=null) endBoarding(false); sailing=false; }

    // ---- persistence ----------------------------------------------------
    public JSONObject save() throws JSONException { JSONObject o=new JSONObject(); o.put("q",qStage); o.put("qh",new JSONArray(qHave)); o.put("hf",hasFlagship); o.put("fd",flagDown); o.put("up",new JSONArray(up)); o.put("fc",flagCd); o.put("fn",flagName); o.put("w",wind); o.put("sl",sailing||boarding!=null); JSONArray tj=new JSONArray(); for(float[] t:treasures){ JSONArray a=new JSONArray(); a.put((double)t[0]); a.put((double)t[1]); a.put((int)t[2]); tj.put(a); } o.put("tr",tj); o.put("sk",shipsSunk); o.put("lg",legendsSlain); o.put("lc",(double)legendCd); o.put("tk",shipsTaken); o.put("pz",prizesWon); o.put("sh",shoreKills); o.put("hb",harborsBroken); o.put("bp",new JSONObject(blockPulse)); o.put("fct",flagCrew!=null?flagCrew.id:-1);
        JSONObject y=new JSONObject(); for(Map.Entry<String,Integer> e:yards.entrySet()) y.put(e.getKey(),e.getValue()); o.put("yd",y);
        if(flagship!=null&&flagship.alive()){ JSONArray a=new JSONArray(); a.put((double)flagship.x); a.put((double)flagship.z); a.put((double)flagship.hd); a.put((double)flagship.hp); o.put("fs",a); }
        JSONArray fl=new JSONArray(); for(Ship s:fleet){ if(!s.alive()) continue; JSONArray a=new JSONArray(); a.put(s.type); a.put((double)s.x); a.put((double)s.z); a.put((double)s.hd); a.put((double)s.hp); a.put(s.crew); a.put(s.name); a.put(s.elite); a.put((double)(s.maxhp/s.cHp)); a.put(s.crewTeam!=null?s.crewTeam.id:-1); fl.put(a); } o.put("fl",fl); return o; }
    public void load(JSONObject o){ if(o==null) return; try{ qStage=o.optInt("q",0); JSONArray qh=o.optJSONArray("qh"); if(qh!=null) for(int i=0;i<3&&i<qh.length();i++) qHave[i]=qh.getInt(i); hasFlagship=o.optBoolean("hf",false); flagDown=o.optBoolean("fd",false); JSONArray u=o.optJSONArray("up"); if(u!=null) for(int i=0;i<5&&i<u.length();i++) up[i]=u.getInt(i); flagCd=(float)o.optDouble("fc",0); flagName=o.optString("fn","The Revenant"); wind=(float)o.optDouble("w",0.7); shipsSunk=o.optInt("sk",0); legendsSlain=o.optInt("lg",0); legendCd=(float)o.optDouble("lc",300); shipsTaken=o.optInt("tk",0); prizesWon=o.optInt("pz",0); shoreKills=o.optInt("sh",0); harborsBroken=o.optInt("hb",0); JSONObject bpj=o.optJSONObject("bp"); if(bpj!=null){ Iterator<String> bk=bpj.keys(); while(bk.hasNext()){ String kk=bk.next(); blockPulse.put(kk,bpj.getInt(kk)); } } flagCrewId=o.optInt("fct",-1); crewPending=true;
            JSONObject y=o.optJSONObject("yd"); if(y!=null) for(Iterator<String> it=y.keys();it.hasNext();){ String k=it.next(); yards.put(k,y.getInt(k)); }
            JSONArray fs=o.optJSONArray("fs"); if(fs!=null&&hasFlagship){ flagship=newShip(FLAG,0,(float)fs.getDouble(0),(float)fs.getDouble(1),(float)fs.getDouble(2)); flagship.flag=true; flagship.name=flagName; flagship.maxhp=maxHpOf(flagship); flagship.hp=Math.min(flagship.maxhp,(float)fs.getDouble(3)); }
            JSONArray tj=o.optJSONArray("tr"); if(tj!=null) for(int i=0;i<tj.length();i++){ JSONArray a=tj.getJSONArray(i); treasures.add(new float[]{(float)a.getDouble(0),(float)a.getDouble(1),a.getInt(2)}); }
            sailing=o.optBoolean("sl",false)&&flagship!=null; JSONArray fl=o.optJSONArray("fl"); if(fl!=null) for(int i=0;i<fl.length();i++){ JSONArray a=fl.getJSONArray(i); int t=Math.max(0,Math.min(NT-1,a.getInt(0))); Ship s=newShip(t,0,(float)a.getDouble(1),(float)a.getDouble(2),(float)a.getDouble(3)); s.hp=(float)a.getDouble(4); s.crew=a.getInt(5); s.name=a.getString(6); if(a.length()>8){ s.elite=a.getInt(7); s.maxhp=(float)a.getDouble(8); } if(a.length()>9) s.crewTeamId=a.getInt(9); fleet.add(s); }
        } catch(JSONException e){} }
}
