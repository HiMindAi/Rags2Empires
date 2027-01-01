package com.ragsempire;
import java.util.*;
import org.json.*;

/** All game rules and simulation. No GL / UI code in here so it can be tested headless. */
public final class Game {
    // ---------- data types ----------
    public static final class Unit {
        public int kind; // 0 hero, 1 soldier, 2 enemy, 3 summon
        public int cls;  // hero class idx or Foe idx
        public String name; public int level=1; public long xp;
        public float appr,apprT; public float x,y,z,face,hp,maxhp,speed=5f; public int terr; public float terrT,vx,vz,envAcc,terrFx; public int uniq,qStage,qType,qNeed,qProg,qMask; public float dissent; public Lore.Relic[] runes=new Lore.Relic[Lore.SLOTS],techs=new Lore.Relic[Lore.SLOTS]; public int arc=1,eng=1,arcXp,engXp,castId; public float mana=-1f,heat,castT,loreGcd,loreAi; public Unit castTg; public Sea.Ship castShip; public final ArrayList<Integer> pins=new ArrayList<>(); public float loreImbT,loreImbMul; public int loreImbSt=-1; public final float[] lcd=new float[Lore.REC.length]; public String qTarget="";
        public final Item[] gear=new Item[5]; public final int[] aug={-1,-1}; public final int[] tal=new int[8]; public int mount; public boolean riding; public float dismountT; public float[] am=Aug.ZERO; public float burnT,burnDps,burnAcc,slowT,phoenixCd,augFxT,bulwarkCd,markT,auraT;
        public float mv,atkCd,sk1,sk2,stun,guard,warcry,poison,poisonDps,life,flash,anim,attackAnim,regenDelay,lastDmgT;
        public int cstep;
        public boolean swim; public float rollT,rollX,rollZ,swimT,chgT,chgX,chgZ,skT; public int skId=-1; public java.util.HashSet<Unit> chgHit; public float celT,enterT,exitT,recT,dustT,actT,drinkT,finT,lungeT,lungeX,lungeZ; public int swingN; public int actKind; public float bleedT,bleedAcc,bleedPw,shockT,sunderT,poise,poiseT,staggerImm,brokenT,comboT,rollCd,iframe,counterT,windT,windX,windZ,heavyCd,stFxT,stFx2,stMsgT; public int combo,bleedStk; public boolean poiseOn,blockHeld,sneak; public float blockT,alert,invX,invZ,invT,smokeT,surgeT,pacT,treeT; public final int[] sk=new int[Trees.NP]; public int skBonus; public final float[] abCd=new float[Trees.NAB];
        public Team team; public Unit owner,target; public boolean inWorld; public float homeX,homeZ,goalX,goalZ; public boolean hasGoal,dead,boss; public String home; public int rank,vk,nem,champ; public long slotTag=-1; public boolean undead; public int fcls=-1; public float formT,formMul=1f,speed0; public boolean beast; public int bc,bid,btr; public float bq,bfury;
        public int squad,spec,specLv; public float specT; public float reviveT; public boolean down; public int soldierStyle;
        public boolean ally(){ return kind!=2; }
        public boolean prey(){ return kind==2&&Defs.isPrey(cls); }
        public float amT,grazeT,fleeT,hitT; public boolean routed; public float artCd,artAnim; public float wx,wz;
        public boolean isHero(){ return kind==0; }
        public Defs.Cls hc(){ return Defs.CLASS[cls]; }
        public Defs.Foe fc(){ return Defs.FOE[beast?bc:fcls>=0?fcls:cls]; }
        public boolean foeLike(){ return kind==2||beast||fcls>=0; }
        /** class used to pick the foe model/behaviour: a beast's species, a form's foe class, else the unit class */
        public int mcls(){ return beast?bc:fcls>=0?fcls:cls; }
        public float range(){ return kind==2||beast||(fcls>=0&&kind!=0)? fc().range : hc().range; }
        public int style(){ return kind==2||beast||(fcls>=0&&kind!=0)? fc().style : hc().style; }
        public float radius(){ return kind==2||beast||fcls>=0? 0.5f*fc().scale : 0.5f; }
    }
    public static final class Proj { public float x,y,z,vx,vz,dmg,aoe,life; public boolean friendly; public int color,type; public Unit src; }
    public static final float ATK_ANIM=0.42f;
    public static final class Fx { public int type; public float x,y,z,x2,z2,life,max,r; public int color; }
    public static final class FText { public float x,y,z,life; public String s; public int color; }
    public static final class Own { public int walls,barracks,market,keep,workshop,special,sanctum,forge,harp,terra,homes,vet,pen,breeder,trainer,altar; public float depop,loy=60f,riotT,volT; public float acc,prod; public int[] troops=new int[4]; public int total(){ return walls+barracks+market+keep+workshop; }
        public int stock(){ return troops[1]+troops[2]+troops[3]; } }
    public static final int O_HOLD=0,O_MOVE=1,O_ATTACK=2,O_GARRISON=3,O_JOIN=4,O_JOINTEAM=5,O_CAMP=6;
    public static final String[] ORDER_NAME={"Holding","Marching","Attacking","Garrisoning","Joining you","Reinforcing","Camped (hunting)"};
    public static final class Team { public int id; public String name; public Unit leader; public final ArrayList<Unit> members=new ArrayList<>();
        public int order,stance,targetTeam=-1; public ArrayList<float[]> path; public int pi; public float repathT; public float x,z,tx,tz; public String targetPoi; public boolean real,temp,crew; public float campAcc,campSpawn,campAssign; public int soldiers(){ int n=0; for(Unit u:members) if(u.kind!=0&&!u.beast&&!u.undead) n++; return n; }
        public int undead(){ int n=0; for(Unit u:members) if(u.undead) n++; return n; }
        public int heroes(){ int n=0; for(Unit u:members) if(u.kind==0) n++; return n; } }

    // ---------- state ----------
    public final World world; public static long testRngSeed=0; public final Random rng=testRngSeed!=0?new Random(testRngSeed):new Random();
    public static final class Corpse { public final Unit u; public float age; Corpse(Unit u){ this.u=u; } }
    public final ArrayList<Corpse> corpses=new ArrayList<>();
    public final ArrayList<Unit> units=new ArrayList<>(), roster=new ArrayList<>(); public final ArrayList<Team> teams=new ArrayList<>(); public int teamSeq=1, armySeq=1; public final HashSet<Long> explored=new HashSet<>(); private float exploreT; public int simSpeed=1;
    public final ArrayList<Proj> projs=new ArrayList<>(); public final ArrayList<Fx> fxs=new ArrayList<>(); public final ArrayList<FText> texts=new ArrayList<>();
    public final ArrayList<Item> inv=new ArrayList<>();
    public final HashMap<String,Own> owned=new HashMap<>(); public final HashSet<String> cleared=new HashSet<>(), hostile=new HashSet<>();
    public final Bonds bonds=new Bonds(this); public final Champions champs=new Champions(this); public final Camp camp=new Camp(this); public final LiveEvents live=new LiveEvents(this); public final Bestiary bestiary=new Bestiary(this); public final Expeditions exped=new Expeditions(this); public final Season season=new Season(this); public final Treasure treasure=new Treasure(this); public final Destiny destiny=new Destiny(this); public final Jobs jobs=new Jobs(this); public static final String[] MAT_NAMES={"food","timber","stone","iron"}; public final Trials trials=new Trials(this); public final Creed creed=new Creed(this); public final Justice justice=new Justice(this); public final Faith faith=new Faith(this); public final Nemesis nemesis=new Nemesis(this); public final Beasts beasts=new Beasts(this); public final Necro necro=new Necro(this); public final Alchemy alch=new Alchemy(this); public final Court court=new Court(this); public final Intrigue intrigue=new Intrigue(this);
    /** permanent world changes made by saga quests */
    public final HashSet<Integer> relics=new HashSet<>();
    /** Roll an unfound relic fitting this item level; null when none are left. */
    /** Hand over a specific relic as a quest reward; a relic already found is paid out in gold instead. */
    public Item giveRelic(int i,int lv){ if(i<0||i>=Relics.N) return null; if(relics.contains(i)){ gold+=300+lv*20; say("You already hold "+Relics.name(i)+"; they pay you in gold instead."); return null; } relics.add(i); Item it=Relics.make(rng,i,lv); giveItem(it); say("RELIC AWARDED: "+it.name+"! "+Relics.lore(i)); chronicle("Was given the relic "+it.name+"."); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); return it; }
    public Item rollRelic(int lv){ ArrayList<Integer> c=new ArrayList<>(); for(int i=0;i<Relics.N;i++) if(!relics.contains(i)&&Relics.minLevel(i)<=lv+4) c.add(i); if(c.isEmpty()) return null; int i=c.get(rng.nextInt(c.size())); relics.add(i); Item it=Relics.make(rng,i,lv); giveItem(it); say("RELIC FOUND: "+it.name+"! "+Relics.lore(i)); chronicle("Found the relic "+it.name+"."); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); return it; }
    public final HashMap<String,Integer> boons=new HashMap<>(); public final int[] lordEpoch=new int[Defs.REALM.length]; public final ArrayList<String> chronicle=new ArrayList<>();
    public static final String[] BOON_NAME={"","Blessed Spring","Watermill","Hallowed Ground","Iron Seal","Apiary","Free Bridge","Toll Bridge"},BOON_DESC={"","+15% income","+25% income","+8 contentment","+25% defence","+20% income","+10% income, +5 contentment","+30% income, -6 contentment"};
    static final float[] BOON_INC={1f,1.15f,1.25f,1f,1f,1.2f,1.1f,1.3f},BOON_LOY={0f,0f,0f,8f,0f,0f,5f,-6f};
    public int boonOf(World.Poi p){ Integer b=p==null?null:boons.get(p.id); return b==null?0:b; }
    public void chronicle(String s){ chronicle.add("Day "+(int)(time/960f+1f)+": "+s); while(chronicle.size()>60) chronicle.remove(0); } public final Feats feats=new Feats(this); public final Events townEvents=new Events(this); public final Lore lore=new Lore(this); public final Tavern tavern=new Tavern(this); public final Weather weather=new Weather(this); public final Wonders wonders=new Wonders(this); public final Folk folk=new Folk(this);
    public final HashMap<String,ArrayList<Unit>> garrisons=new HashMap<>();
    public final ArrayList<String> log=new ArrayList<>(); public final ArrayList<Float> logT=new ArrayList<>();
    public Unit active; public int gold=0, potions=1, kills=0; public float time=60, playTime;
    public float inX,inZ; public boolean command; public float camYaw=0.6f;
    public String uncivId="",uncivCities=""; public int uncivGold,uncivTechs,uncivTurns; public boolean crowned,empire; public String kingdom=""; public String playerName="Ragged Orphan";
    public String lastRest="Mudgate"; public float restX=26,restZ=26;
    public boolean paused; public boolean attackHeld,blockHeldIn,sneakIn; public int ambushes; public float tossCd; float raidT=140; private float wildlifeT,campRegenT,wildT,incomeT,saveT; public float incomePerMin;
    public int recruitSeed=1;
    public boolean gameOver;

    public final Sea sea=new Sea(this); public final Bases bases=new Bases(this);
    public Game(long seed){ world=new World(seed); }

    public static Game newGame(long seed){
        Game g=new Game(seed); Unit h=g.makeHero("Ragged Orphan",0,1); g.lore.starter(h); h.x=26;h.z=26; h.y=g.world.height(26,26);
        g.roster.add(h); g.active=h; g.addUnit(h); Team t0=g.newTeam("Ragged Company"); g.addToTeam(t0,h); t0.leader=h; t0.real=true; t0.x=26; t0.z=26;
        g.kingdom="Kingdom of "+World.placeName(g.rng.nextInt());
        g.revealAround(26,26,140f); g.say("You are a homeless orphan in Mudgate. Survive. Grow. Rule.");
        g.say("Fight wolves outside the village to earn your first coins.");
        return g;
    }

    // ---------- helpers ----------
    private final int[] sndQ=new int[24]; private int sndN;
    public void snd(int id,float x,float z){ if(active!=null){ float dx=x-active.x,dz=z-active.z; if(dx*dx+dz*dz>48*48) return; } if(sndN<sndQ.length) sndQ[sndN++]=id; }
    public int[] drainSounds(){ int[] r=java.util.Arrays.copyOf(sndQ,sndN); sndN=0; return r; }
    public void say(String s){ log.add(s); logT.add(7f); while(log.size()>6){ log.remove(0); logT.remove(0);} }
    public void floatText(float x,float y,float z,String s,int c){ FText t=new FText(); t.x=x;t.y=y;t.z=z;t.s=s;t.color=c;t.life=1.1f; texts.add(t); if(texts.size()>40) texts.remove(0); }
    public void fx(int type,float x,float y,float z,float x2,float z2,float r,float life,int color){ if(type>=5&&fxs.size()>120) return; if(type==2) snd(Sfx.BUFF,x,z); else if(type==3) snd(Sfx.SWING,x,z); else if(type==4) snd(Sfx.ZAP,x,z); Fx f=new Fx(); f.type=type;f.x=x;f.y=y;f.z=z;f.x2=x2;f.z2=z2;f.r=r;f.life=f.max=life;f.color=color; fxs.add(f); }
    static final String[] FN={"Aldric","Bryn","Cedric","Dagna","Edda","Fenwick","Gwen","Hale","Isolde","Jorund","Kara","Leif","Mira","Nils","Orla","Percival","Quill","Rowan","Sigrid","Tamsin","Ulric","Vera","Wystan","Yara","Zane","Astrid","Bjorn","Corwin","Elara","Garrick","Helga","Ivor","Lyra","Magnus","Nessa","Osric","Petra","Roland","Selene","Thane"};
    static final String[] EPI={"the Bold","Ironhand","the Swift","Stormborn","the Grim","Nightblade","the Wise","Dawnbringer","the Red","Wolfsbane","the Pale","Oathkeeper"};
    public String randomName(){ return FN[rng.nextInt(FN.length)]+" "+EPI[rng.nextInt(EPI.length)]; }

    public static long xpNeed(int level){ return (long)(45*Math.pow(level,1.4)); }
    public float resist(Unit u,int type){ if(u.kind!=0) return 0; float r=0; for(int i=1;i<=4;i++) if(u.gear[i]!=null&&u.gear[i].res==type) r+=u.gear[i].resv; r+=type==1?u.am[Aug.A_RESF]:type==2?u.am[Aug.A_RESC]:type==3?u.am[Aug.A_RESV]:0f; return Math.min(0.85f,r); }
    static int resTypeOf(int b){ return b==World.B_DESERT||b==World.B_VOLCANIC?1:b==World.B_SNOW||b==World.B_ICE?2:b==World.B_SWAMP?3:0; }
    public float armor(Unit u){ float a=armor0(u); return u.sunderT>0?a*0.7f:a; }
    float armor0(Unit u){
        if(u.kind==2) return u.level*2f; if(u.beast) return beasts.armorOf(u); if(u.kind>=1&&u.kind!=0) return 3+u.level*1.5f+2f*u.rank;
        float a=0; for(int i=1;i<=3;i++) if(u.gear[i]!=null) a+=u.gear[i].power; return a*(1f+u.am[Aug.A_ARMOR]); }
    public float computeMaxHp(Unit u){ return computeMaxHp0(u)*(1f+0.05f*u.tal[1])*(Aug.has(u,Aug.TITAN)?1.4f:1f)*Math.max(0.3f,1f+u.am[Aug.A_HP])*(1f+0.04f*u.sk[Trees.P_BLESS]); }
    float undeadHp(Unit u){ float b=u.fcls>=0?Defs.FOE[u.fcls].hp*(1+0.25f*(u.level-1))*0.8f:0.6f*u.hc().hp*(1+0.16f*(u.level-1)); return b*necro.bondMul()*(1f+0.12f*u.rank); }
    float computeMaxHp00(Unit u){ int f=u.fcls; u.fcls=-1; try{ return computeMaxHp0(u); } finally { u.fcls=f; } }
    float computeMaxHp0(Unit u){
        if(u.beast) return beasts.hpOf(u);
        if(u.kind==0&&u.fcls>=0) return computeMaxHp00(u)*necro.formHpMul(u);
        if(u.undead) return undeadHp(u);
        if(u.kind==2) return u.fc().hp*(1+0.25f*(u.level-1))*(u.boss?3.2f:1f)*(u.nem>0?nemesis.hpMul(u):1f);
        if(u.kind==1||u.kind==3){ return 0.6f*u.hc().hp*(1+0.16f*(u.level-1))*(1f+0.12f*u.rank); }
        return u.hc().hp*(1+0.16f*(u.level-1))*(1+0.10f*u.qStage); }
    public float atkDamage(Unit u){ float d=atkDamage0(u); if(u.kind!=2&&blessT>0) d*=1.25f; return u.kind==0?d*(1+0.07f*u.qStage):d; }
    float atkDamage0(Unit u){
        float d; if(u.beast) return beasts.dmgOf(u);
        if(u.kind==0&&u.fcls>=0) return necro.formDmg(u);
        if(u.undead){ float b=u.fcls>=0?Defs.FOE[u.fcls].dmg*(1+0.13f*(u.level-1))*0.85f:(7+1.6f*u.level)*u.hc().dmg*0.6f; return b*necro.bondMul()*(1f+0.10f*u.rank); }
        if(u.kind==2){ d=u.fc().dmg*(1+0.13f*(u.level-1))*(u.boss?1.5f:1f)*(u.nem>0?nemesis.dmgMul(u):1f); }
        else if(u.kind==1||u.kind==3){ d=(7+1.6f*u.level)*u.hc().dmg*0.6f*(1f+0.10f*u.rank); }
        else { Item w=u.gear[0]; float wp=w!=null? w.power*(w.wtype==u.hc().pref?1.2f:0.9f):4f;
            float ring=u.gear[4]!=null? 1+u.gear[4].power*0.008f:1f; d=wp*u.hc().dmg*(1+0.06f*(u.level-1))*ring; }
        if(u.warcry>0) d*=1.35f; return d;
    }
    public Unit makeHero(String name,int cls,int level){
        Unit u=new Unit(); u.kind=0;u.cls=cls;u.name=name;u.level=level; u.maxhp=computeMaxHp(u); u.hp=u.maxhp; u.speed=5.2f; lore.initSkills(u); return u; }
    public Unit makeFoe(int type,int level,float x,float z){
        Unit u=new Unit(); u.kind=2;u.cls=type;u.level=Math.max(1,level);u.name=Defs.FOE[type].name; u.x=x;u.z=z;u.y=world.height(x,z);
        u.speed=Defs.FOE[type].speed*1.0f; if(type==Defs.DMAGE&&rng.nextFloat()<0.3f) u.name="Grave-Caller"; u.maxhp=computeMaxHp(u); u.hp=u.maxhp; u.homeX=x;u.homeZ=z; u.face=rng.nextFloat()*6.28f; return u; }
    public Unit makeSoldier(int cls,int level,float x,float z){
        Unit u=new Unit(); u.kind=1; u.cls=cls<=0?1:cls; u.level=Math.max(1,level); u.name=u.cls==2?"Archer":u.cls==3?"Battle Mage":u.cls==1?"Footman":"Soldier";
        u.x=x;u.z=z;u.y=world.height(x,z); u.speed=4.8f; u.maxhp=computeMaxHp(u);u.hp=u.maxhp; return u; }
    public int squadCap(Unit h){ return Math.min(30,2+h.level/3+2*h.sk[Trees.L_WARBAND]); }
    public float renownDisc(){ return (1f-0.03f*renownTier())*Morality.itemPriceMul(align)*(1f-0.04f*pk(Trees.D_HAGGLE))*folk.legacy.mul("price"); }
    /** Rank of a perk on the player's lead hero (for kingdom-wide perks). */
    public int pk(int perk){ return roster.isEmpty()?0:roster.get(0).sk[perk]; }
    public int hireCost(Unit h){ return (int)((35+10*h.level)*renownDisc()*(1f-0.05f*pk(Trees.L_QUARTER))); }
    public boolean hireSoldier(Unit h){
        if(h.team==null||soldierCount(h)>=squadCap(h)||gold<hireCost(h)||!canPay(hireMat())||h.dead||h.down) return false;
        gold-=hireCost(h); pay(hireMat()); Unit s2=makeSoldier(h.cls,h.level,h.x+rng.nextFloat()*2,h.z+rng.nextFloat()*2); addToTeam(h.team,s2); if(h.team.real&&h.inWorld) addUnit(s2); say("A soldier joins "+h.team.name+"."); return true; }
    public int soldierCount(Unit h){ return h.team==null?0:h.team.soldiers(); }

    // ---------- progression ----------
    public int ownedCount(){ return owned.size(); }
    public int titleIndex(){
        int n=ownedCount(); int lv=active!=null?active.level:1;
        if(empire) return 8; if(crowned&&n>=15) return 7; if(crowned) return 6;
        if(n>=5) return 5; if(n>=3) return 3; if(n>=1) return 2; return lv>=5?1:0; }
    public String title(){ int t=titleIndex(); if(t==3&&ownedCount()>=4) return "Baron"; return Defs.TITLE[t]; }
    public String hint(){
        int n=ownedCount();
        if(empire) return "Your empire is boundless. Conquer on, Emperor.";
        if(crowned) return n<25? "Conquer "+(25-n)+" more settlements to proclaim an Empire (Kingdom menu).":"Proclaim the Empire in the Kingdom menu!";
        if(n>=6) return "Build a Keep in a settlement, then crown yourself in the Kingdom menu.";
        if(n>=1&&roster.size()<2) return "Recruit your first hero at a tavern in a town or village.";
        if(n>=1) return "Conquer settlements ("+n+"/6) to rise toward a crown. Clear camps, forts and ruins.";
        if(active.level>=3) return "Claim Mudgate at its village centre, or clear a bandit camp.";
        return "Fight wolves outside the village to earn your first coins and levels.";
    }
    public void gainXp(Unit killer,long xp){
        Unit ref=killer!=null?killer:active; for(Unit h:roster){ if(h.dead||h.down||!h.inWorld) continue; boolean close=ref!=null&&dist2xz(h.x,h.z,ref.x,ref.z)<70*70; if(!close&&h!=active) continue; long gain=(h==killer||h==active)?xp:(long)(xp*0.6); addXp(h,gain); } }
    public void addXpPublic(Unit h,long gain){ addXp(h,gain); }
    void addXp(Unit h,long gain){
        if(Aug.has(h,Aug.SAGE)) gain=(long)(gain*1.5f); gain=(long)(gain*(1f+0.06f*h.tal[5])); gain=(long)(gain*(1f+h.am[Aug.A_XP])); if(h.kind==0) gain=(long)(gain*folk.legacy.mul("xp")); if(h.kind==0&&xpShrineNear(h)) gain=(long)(gain*1.2f); h.xp+=gain; while(h.xp>=xpNeed(h.level)){ h.xp-=xpNeed(h.level); h.level++; float f=h.hp/h.maxhp; h.maxhp=computeMaxHp(h); h.hp=h.maxhp;
            h.celT=1.3f; floatText(h.x,h.y+2.6f,h.z,"LEVEL "+h.level+"!",0xffe060); fx(1,h.x,h.y,h.z,0,0,3.5f,1.0f,0xffe060); snd(Sfx.LEVEL,h.x,h.z);
            say(h.name+" reached level "+h.level+"!"); if(h.level==3&&h==roster.get(0)&&h.cls==0) say("Visit a tavern to choose your fighting style (class)."); }
    }
    public static final String[] TAL_NAME={"Might","Vitality","Swiftness","Fortune","Guard","Wisdom","Mastery"};
    public static final String[] TAL_DESC={"+5% damage dealt per rank","+5% maximum health per rank","+3% movement speed per rank","+6% gold from kills per rank","-4% damage taken per rank","+6% experience gained per rank","-4% skill cooldowns per rank"};
    public static final int TAL_MAX=5;
    public int talentSpent(Unit h){ int s=0; for(int v:h.tal) s+=v; return s; }
    public int talentPoints(Unit h){ return Math.max(0,h.level-1-talentSpent(h)); }
    public boolean spendTalent(Unit h,int k){ if(h==null||h.kind!=0||k<0||k>=8||h.tal[k]>=TAL_MAX||talentPoints(h)<=0) return false; h.tal[k]++; float f=h.maxhp>0?h.hp/h.maxhp:1f; h.maxhp=computeMaxHp(h); h.hp=Math.max(1f,h.maxhp*f); if(k==7) Aug.apply(h); say(h.name+" trains "+(k==7?Aug.SIG_NAME[h.cls%Aug.SIG_NAME.length]:TAL_NAME[k])+" (rank "+h.tal[k]+")."); snd(Sfx.LEVEL,h.x,h.z); return true; }
    public int respecCost(Unit h){ return 40*h.level; }
    public boolean respecTalents(Unit h){ if(h==null||talentSpent(h)==0||gold<respecCost(h)) return false; gold-=respecCost(h); Arrays.fill(h.tal,0); Aug.apply(h); float f=h.maxhp>0?h.hp/h.maxhp:1f; h.maxhp=computeMaxHp(h); h.hp=Math.max(1f,h.maxhp*f); say(h.name+"'s talents are reset."); return true; }
    public boolean changeClass(Unit h,int cls){ if(cls<=0||cls>=Defs.CLASS.length) return false; int cost=20*h.level; if(gold<cost) return false; gold-=cost; h.cls=cls; h.maxhp=computeMaxHp(h); h.hp=Math.min(h.hp,h.maxhp); say(h.name+" now fights as a "+Defs.CLASS[cls].name+"."); return true; }

    // ---------- items ----------
    public void giveItem(Item it){
        if(inv.size()>=60){ gold+=it.value; say("Pack full — sold "+it.name+" for "+it.value+"g"); return; }
        snd(Sfx.LOOT,active!=null?active.x:0,active!=null?active.z:0); if(popOn) lootPop(popX,popY,popZ,itemKind(it),0); inv.add(it); say("Loot: "+it.name+" ("+it.stat()+")"); }
    public void equip(Unit h,Item it){
        if(!inv.contains(it)) return; Item old=h.gear[it.slot]; h.gear[it.slot]=it; inv.remove(it); if(old!=null) inv.add(old);
        float f=h.hp/h.maxhp; h.maxhp=computeMaxHp(h); }
    public void unequip(Unit h,int slot){ if(h.gear[slot]!=null&&inv.size()<60){ inv.add(h.gear[slot]); h.gear[slot]=null; } }
    public boolean betterThanEquipped(Unit h,Item it){ Item o=h.gear[it.slot]; return o==null||it.power>o.power*1.02f; }
    public void sell(Item it){ if(inv.remove(it)) gold+=Math.max(1,(int)(it.value/2*(1f+0.06f*pk(Trees.U_SMUGGLE)))); }
    public int buyPrice(Item it){ return Math.max(5,(int)(it.value*2.4f*renownDisc())); }
    public boolean buy(Item it){ int p=buyPrice(it); if(gold<p||inv.size()>=60) return false; gold-=p; inv.add(it); return true; }
    public Item[] shopStock(World.Poi p){
        Random r=new Random(p.id.hashCode()*31L+recruitSeed*7L); Item[] s=new Item[8];
        for(int i=0;i<8;i++) s[i]=Item.gen(r,p.level+r.nextInt(4),i%5,-1); return s; }
    public static final class Offer { public String name; public int cls,level,cost; }
    public Offer[] recruitOffers(World.Poi p){
        Random r=new Random(p.id.hashCode()*17L+recruitSeed*13L); Offer[] o=new Offer[3];
        for(int i=0;i<3;i++){ Offer f=new Offer(); f.cls=1+r.nextInt(Defs.CLASS.length-1); f.level=Math.max(1,p.level+r.nextInt(3)-1); f.name=FN[r.nextInt(FN.length)]+" "+EPI[r.nextInt(EPI.length)];
            f.cost=(int)(50*Math.pow(f.level,1.3)); o[i]=f; } return o; }
    public String recruitBlock(Offer f){ if(roster.size()>=8) return "Roster full"; if(Morality.refuses(f.cls,align)) return f.name.split(" ")[0]+" will not follow one of your reputation"; if(gold<f.cost) return "Not enough gold"; return null; }
    public boolean recruit(Offer f){
        if(recruitBlock(f)!=null) return false; gold-=f.cost; Unit h=makeHero(f.name,f.cls,f.level);
        Defs.Cls c=Defs.CLASS[f.cls]; Random r=new Random(f.name.hashCode()); h.gear[0]=weaponOfType(r,c.pref,f.level); h.gear[2]=Item.gen(r,f.level,2,0); if(f.level>3) h.gear[1]=Item.gen(r,f.level,1,0);
        h.maxhp=computeMaxHp(h); h.hp=h.maxhp; h.x=active.x+1;h.z=active.z+1;h.y=world.height(h.x,h.z); roster.add(h); addToTeam(active.team,h); addUnit(h); newQuest(h);
        say(f.name+" the "+c.name+" joins your party!"); say(f.name+" has a personal quest — see Party."); return true; }
    Item weaponOfType(Random r,int wt,int lvl){ Item it; int tries=0; do{ it=Item.gen(r,lvl,0,0); }while(it.wtype!=wt&&++tries<60); return it; }

    // ---------- settlements ----------
    public boolean isOwned(World.Poi p){ return owned.containsKey(p.id); }
    public final int[] mercyN=new int[Defs.REALM.length],terrorN=new int[Defs.REALM.length];
    public int claimCost(World.Poi p){ int r=Math.max(0,Math.min(Defs.REALM.length-1,realmOf(p))); return (int)(180*Math.pow(p.level,1.5)*(p.type==World.T_TOWN?1.8f:1f)*renownDisc()*(1f-0.1f*Math.min(3,mercyN[r]))*(1f-0.08f*Math.min(3,terrorN[r]))*(1f-0.10f*pk(Trees.T_CLAIM))); }
    public boolean claimByGold(World.Poi p){
        if(isOwned(p)||(p.type!=World.T_TOWN&&p.type!=World.T_VILLAGE)||gold<claimCost(p)) return false; gold-=claimCost(p); capture(p,false); return true; }
    public void startConquest(World.Poi p){ if(isOwned(p)||hostile.contains(p.id)) return; hostile.add(p.id); initRelations(); if((p.type==World.T_TOWN||p.type==World.T_VILLAGE)&&stance[realmOf(p)]!=ST_WAR&&stance[realmOf(p)]!=ST_VASSAL) deed(p.type==World.T_TOWN?-3f:-2.5f,"Unprovoked war on "+p.name); say("You declare war on "+p.name+"! Its guards rally."); if(active!=null) snd(Sfx.HORN,active.x,active.z); }
    public void capture(World.Poi p,boolean fought){
        owned.put(p.id,new Own()); cleared.add(p.id); hostile.remove(p.id); if(conduct==2&&!fought) justice.crime(world.realmAt(p.x,p.z),12f,"Sacked "+p.name); float cm=1f; int rr=Math.max(0,Math.min(Defs.REALM.length-1,realmOf(p))); if(!fought&&(p.type==World.T_TOWN||p.type==World.T_VILLAGE)) owned.get(p.id).loy=Math.max(0f,Math.min(100f,60f+6f*Math.min(3,mercyN[rr])-8f*Math.min(3,terrorN[rr]))); if(fought&&(p.type==World.T_TOWN||p.type==World.T_VILLAGE)){ initRelations(); if(conduct==0){ mercyN[rr]++; rel[rr]=Math.min(100,rel[rr]+8); say("Word of your mercy spreads through "+Defs.REALM[rr]+"."); } else if(conduct==2){ terrorN[rr]++; rel[rr]=Math.max(-100,rel[rr]-12); say("Word of the sack of "+p.name+" spreads through "+Defs.REALM[rr]+"."); } cm=Morality.CONDUCT_PLUNDER[conduct]*Morality.plunderMul(align); owned.get(p.id).loy=Morality.CONDUCT_LOY[conduct]; if(conduct==0) deed(Morality.CONDUCT_DEED[0],"Spared the people of "+p.name); else if(conduct==2) deed(Morality.CONDUCT_DEED[2],"Sacked "+p.name); }
        say((fought?"Conquered ":"Claimed ")+p.name+"! ("+ownedCount()+" settlements)"); sea.onCityOwned(p); if(fought&&p.type==World.T_FORT) sea.onFortTaken();
        if(fought){ int g=(int)(60*Math.pow(p.level,1.3)*(lordUnrest.containsKey(p.id)?1.5:1.0)); g=(int)(g*cm); gold+=g; say("Plunder: "+g+" gold"); float[] ym=yieldOf(p,owned.get(p.id)); float pm=(6f+p.level)*cm; plunder(ym,pm); say("Stores seized: "+plunderText(new float[]{ym[0]*pm,ym[1]*pm,ym[2]*pm,ym[3]*pm})); Item it=Item.gen(rng,p.level+2,rng.nextInt(5),Math.max(2,rng.nextInt(4)+1)); giveItem(it);
            for(Unit h:roster){ if(h.dead||h.down||!h.inWorld) continue; if(dist2xz(h.x,h.z,p.x,p.z)<90*90) addXp(h,(long)(25*p.level*p.level)); } }
        if(fought) questConquer(World.isLair(p));
        relationsOnConquest(p,fought);
        if(fought&&World.isLair(p)){ int res=p.biome==World.B_SWAMP||p.biome==World.B_JUNGLE?3:p.biome==World.B_ICE?2:p.biome==World.B_FEY?1+rng.nextInt(3):1; Item sig=Item.gen(rng,p.level+5,1+rng.nextInt(4),3+rng.nextInt(2)); sig.res=res; sig.resv=Math.min(0.6f,0.30f+0.02f*p.level+0.1f*rng.nextFloat()); String bn=sig.name; for(int q=1;q<4;q++) bn=bn.replace(Item.RES_SUFFIX[q],""); for(String sf:Defs.SUFFIX) bn=bn.replace(" "+sf,""); sig.name=World.LAIR_BOSS[p.biome]+"'s "+bn+Item.RES_SUFFIX[res]; sig.value*=2; giveItem(sig); gold+=int2(150*p.level); say(World.LAIR[p.biome]+" cleared! Signature loot: "+sig.name); potions+=2; giveMat(new float[]{0,0,20+8*p.level,15+6*p.level}); }
        fx(1,p.x,p.y,p.z,0,0,12f,2f,0xffd040); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); }
    static int int2(float f){ return (int)f; }
    public int upgradeCost(World.Poi p,int kind){ Own o=owned.get(p.id); if(o==null) return 0; int lv=bLevel(o,kind);
        return (int)((120+60*kind)*Math.pow(1.6,lv)*(1+p.level*0.25f)*(1f-0.05f*pk(Trees.T_FOREMAN))); }
    static int bLevel(Own o,int kind){ return kind==0?o.walls:kind==1?o.barracks:kind==2?o.market:kind==3?o.keep:o.workshop; }
    public boolean upgrade(World.Poi p,int kind){ Own o=owned.get(p.id); if(o==null) return false; int c=upgradeCost(p,kind); int[] mc=matCost(kind,bLevel(o,kind)); if(gold<c||!canPay(mc)) return false; gold-=c; pay(mc);
        if(kind==0) o.walls++; else if(kind==1) o.barracks++; else if(kind==2) o.market++; else if(kind==3) o.keep++; else o.workshop++; say(p.name+" improved."); return true; }
    public int homesCost(World.Poi p){ Own o=owned.get(p.id); if(o==null) return 0; return (int)(90*Math.pow(1.55,o.homes)*(1+p.level*0.2f)*(1f-0.05f*pk(Trees.T_FOREMAN))); }
    public int[] homesMat(World.Poi p){ Own o=owned.get(p.id); int l=o==null?0:o.homes; return new int[]{0,12+8*l,6+5*l,0}; }
    public boolean buildHomes(World.Poi p){ Own o=owned.get(p.id); if(o==null||o.homes>=6) return false; int c=homesCost(p); int[] mc=homesMat(p); if(gold<c||!canPay(mc)) return false; gold-=c; pay(mc); o.homes++; say(p.name+": new homes built ("+o.homes+"). More townsfolk may move in."); return true; }
    public int hasKeep(){ int n=0; for(Own o:owned.values()) if(o.keep>0) n++; return n; }
    public int crownCost(){ return 1500+ownedCount()*100; }
    public boolean canCrown(){ return !crowned&&ownedCount()>=6&&hasKeep()>0&&gold>=crownCost()&&canPay(crownMat()); }
    public void crown(){ if(!canCrown()) return; gold-=crownCost(); pay(crownMat()); crowned=true; say("You are crowned King of "+kingdom.replace("Kingdom of ","")+"!"); fx(1,active.x,active.y,active.z,0,0,15f,3f,0xffd040); }
    public int empireCost(){ return 20000+ownedCount()*500; }
    public boolean canEmpire(){ return crowned&&!empire&&ownedCount()>=25&&gold>=empireCost()&&canPay(empireMat()); }
    public void proclaimEmpire(){ if(!canEmpire()) return; gold-=empireCost(); pay(empireMat()); empire=true; say("THE EMPIRE IS PROCLAIMED. All kneel before Emperor "+active.name+"!"); fx(1,active.x,active.y,active.z,0,0,25f,4f,0xff40ff); }
    // ---------- gathering (hand-harvesting resource nodes in the world) ----------
    public World.Feature gatherTarget; public boolean gathering; public float gatherProg; float gatherScan,gatherX,gatherZ; public final java.util.concurrent.ConcurrentHashMap<Long,Float> spent=new java.util.concurrent.ConcurrentHashMap<>(); public final java.util.concurrent.ConcurrentLinkedQueue<int[]> chunkDirty=new java.util.concurrent.ConcurrentLinkedQueue<>();
    void dirtySpent(long key){ float fx=(int)(key>>32)/4f,fz=(int)key/4f; chunkDirty.add(new int[]{World.floorDiv(fx,World.CH),World.floorDiv(fz,World.CH)}); }
    public static boolean harvestable(int k){ return k==World.K_TREE||k==World.K_PINE||k==World.K_BUSH||k==World.K_ROCK||k==World.K_CRYSTAL||k==World.K_MESA||k==World.K_SHROOM||k==World.K_CACTUS; }
    public static long fkey(World.Feature f){ return ((long)Math.round(f.x*4)<<32)^(Math.round(f.z*4)&0xffffffffL); }
    public static float[] nodeYield(int k){ switch(k){ case World.K_TREE: case World.K_PINE: return new float[]{0,8,0,0}; case World.K_BUSH: return new float[]{7,0,0,0}; case World.K_ROCK: return new float[]{0,0,8,1.5f}; case World.K_CRYSTAL: return new float[]{0,0,3,5}; case World.K_MESA: return new float[]{0,0,10,3}; case World.K_SHROOM: return new float[]{5,2,0,0}; default: return new float[]{4,0,0,0}; } }
    public String gatherLabel(){ if(gatherTarget==null) return "Gather"; int k=gatherTarget.kind; if(k==FISH) return "Fish"; return k==World.K_TREE||k==World.K_PINE?"Chop":k==World.K_ROCK||k==World.K_CRYSTAL||k==World.K_MESA?"Mine":"Forage"; }
    // ---------- smart auto-combat (tap an enemy): chase, strike in combos, use skills, drink, dodge, pick the next foe ----------
    public boolean af; public Unit afT; public float afX,afZ,afSkillT,afMark,afPotCd; static final float AF_R=16f;
    public void startAutoFight(Unit foe){ if(active==null||command||foe==null||foe.dead||foe.kind!=2) return; cancelWalk(); if(!af){ afX=foe.x; afZ=foe.z; } af=true; afT=foe; afSkillT=0f; }
    public void stopAutoFight(){ af=false; afT=null; }
    Unit afPick(Unit u){ Unit best=null; float bs=1e9f; for(Unit o:units){ if(o.dead||o.kind!=2||(o.prey()&&!huntsPrey(u))) continue; float dp=dist2xz(o.x,o.z,u.x,u.z),da=dist2xz(o.x,o.z,afX,afZ); if(da>AF_R*AF_R&&dp>9f*9f) continue; float s=(float)Math.sqrt(dp); s-=2.5f*(1f-o.hp/Math.max(1f,o.maxhp)); if(o.style()!=0) s-=2f; if(o.boss||o.champ>0) s+=1.5f; if(s<bs){ bs=s; best=o; } } return best; }
    void autoFightTick(Unit u,float dt){ if(!af) return;
        if(Math.abs(inX)+Math.abs(inZ)>0.12f||u.down||u.dead||command||sea.sailing){ stopAutoFight(); return; }
        if(afT==null||afT.dead||afT.kind!=2){ afT=afPick(u); if(afT==null){ stopAutoFight(); say("The area is clear."); return; } }
        Unit t=afT; float dx=t.x-u.x,dz=t.z-u.z,d=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f; boolean melee=u.style()==0; float reach=u.range()+(melee?0.9f:0f);
        afMark-=dt; if(afMark<=0f){ afMark=0.55f; fx(1,t.x,world.height(t.x,t.z),t.z,0,0,1.5f,0.5f,0xff4040); }
        afPotCd-=dt; if(u.hp<u.maxhp*0.35f&&potions>0&&afPotCd<=0f){ afPotCd=6f; usePotion(); }
        else if(u.hp<u.maxhp*0.18f&&potions<=0){ stopAutoFight(); say("Too hurt to keep fighting - breaking off."); return; }
        // dodge a telegraphed heavy swing
        if(u.rollCd<=0f&&u.rollT<=0f&&!u.riding&&!u.swim){ for(Unit o:units){ if(o.dead||o.kind!=2||o.windT<=0f) continue; float ox=u.x-o.x,oz=u.z-o.z,od=(float)Math.sqrt(ox*ox+oz*oz)+1e-4f; if(od<HEAVY_R+1.5f){ rollDir(u,-oz/od,ox/od); return; } } }
        afSkillT-=dt; if(afSkillT<=0f){ afSkillT=0.4f; int near=enemiesWithin(u,6f,8).size(); boolean tough=t.boss||t.champ>0||t.maxhp>u.maxhp*0.6f;
            for(int idx=0;idx<2;idx++){ float cd=idx==0?u.sk1:u.sk2; if(cd>0f) continue; int s=skillId(u,idx); boolean supp=s==Defs.HEAL||s==Defs.GUARD||s==Defs.WARCRY||s==Defs.SUMMON; if(supp?aiWantsSkill(u,s):(aiWantsSkill(u,s)&&(near>=2||tough)&&d<=(melee?7f:14f))){ if(castSkill(u,idx)) break; } } }
        if(melee){ if(d>reach){ step(u,dx/d,dz/d,dt,d>14f?1f:1f); } else u.face=(float)Math.atan2(dx,dz); }
        else { if(d<4f) step(u,-dx/d,-dz/d,dt,0.9f); else if(d>reach-1.5f) step(u,dx/d,dz/d,dt,1f); else u.face=(float)Math.atan2(dx,dz); }
        if(u.atkCd<=0f&&u.stun<=0f&&!u.blockHeld&&d<=u.range()+1.5f+(melee?0.5f:6f+2f*u.sk[Trees.K_REACH])){ u.face=(float)Math.atan2(dx,dz); basicAttack(u,t); } }
    // ---------- tap-to-interact: walk to a tapped thing, then act on arrival ----------
    public float walkX,walkZ,walkR,walkT,walkStuck,walkLx,walkLz; public Unit walkUnit; public Runnable walkAct,walkDone;
    public void walkTo(float x,float z,Unit follow,float r,Runnable act){ if(active==null||command) return; walkX=x; walkZ=z; walkUnit=follow; walkR=r; walkAct=act; walkT=14f; walkStuck=0f; walkLx=active.x; walkLz=active.z; walkDone=null;
        if(dist2xz(active.x,active.z,x,z)<=r*r) finishWalk(); }
    public void cancelWalk(){ walkT=0f; walkAct=null; walkUnit=null; }
    void finishWalk(){ Runnable a=walkAct; cancelWalk(); if(a!=null) walkDone=a; }
    void walkTick(Unit u,float dt){ if(walkT<=0f) return;
        if(Math.abs(inX)+Math.abs(inZ)>0.12f||attackHeld||u.down||u.dead||u.stun>0f||u.rollT>0f){ cancelWalk(); return; }
        if(walkUnit!=null&&!walkUnit.dead){ walkX=walkUnit.x; walkZ=walkUnit.z; }
        float dx=walkX-u.x,dz=walkZ-u.z,d=(float)Math.sqrt(dx*dx+dz*dz); if(d<=walkR){ finishWalk(); return; }
        walkT-=dt; step(u,dx/d,dz/d,dt,1f); walkStuck+=dt;
        if(walkStuck>=1.2f){ if(dist2xz(u.x,u.z,walkLx,walkLz)<0.36f) cancelWalk(); walkLx=u.x; walkLz=u.z; walkStuck=0f; } }
    /** What did a tap on the world hit? Takes the two ground points the tap ray crosses (feet height and head height). {1 npc figure, 2 poi, 3 resource node, 4 foe, 5 merchant camp}, or null. */
    public Object[] pickTap(float ax,float az,float bx,float bz){ if(active==null) return null;
        Unit bf=null; float bd=3.2f*3.2f; for(Unit u:units){ if(u.dead||u.kind!=2) continue; float d=Math.min(dist2xz(u.x,u.z,ax,az),dist2xz(u.x,u.z,bx,bz)); if(d<bd){ bd=d; bf=u; } }
        if(bf!=null) return new Object[]{4,bf};
        Unit bn=null; float nd=2.6f*2.6f; for(Unit fu:folk.figures(active.x,active.z,45f)){ if(folk.npcOf(fu)==null) continue; float d=Math.min(dist2xz(fu.x,fu.z,ax,az),dist2xz(fu.x,fu.z,bx,bz)); if(d<nd){ nd=d; bn=fu; } }
        if(bn!=null) return new Object[]{1,bn};
        for(Ev e:events) if(e.type==EV_MERCHANT&&Math.min(dist2xz(e.x,e.z,ax,az),dist2xz(e.x,e.z,bx,bz))<4.5f*4.5f) return new Object[]{5,e};
        World.Feature bfe=null; float fd=2.6f*2.6f; int cx=(int)Math.floor(ax/World.CH),cz=(int)Math.floor(az/World.CH);
        for(int i=-1;i<=1;i++) for(int j=-1;j<=1;j++){ World.Feature[] fs=world.features(cx+i,cz+j); if(fs==null) continue; for(World.Feature f:fs){ if(f==null||!harvestable(f.kind)||spent.containsKey(fkey(f))||world.inBasin(f.x,f.z,8f)) continue; float d=Math.min(dist2xz(f.x,f.z,ax,az),dist2xz(f.x,f.z,bx,bz)); if(d<fd){ fd=d; bfe=f; } } }
        if(bfe!=null) return new Object[]{3,bfe};
        World.Poi pa=world.nearestPoi(ax,az,16f),pb=world.nearestPoi(bx,bz,16f); World.Poi p=pa!=null?pa:pb; if(pa!=null&&pb!=null) p=dist2xz(pa.x,pa.z,ax,az)<=dist2xz(pb.x,pb.z,bx,bz)?pa:pb;
        if(p!=null) return new Object[]{2,p};
        return null; }
    World.Feature nearestNode(float x,float z){ int cx=(int)Math.floor(x/World.CH),cz=(int)Math.floor(z/World.CH); World.Feature best=null; float bd=1e9f;
        for(int i=-1;i<=1;i++) for(int j=-1;j<=1;j++){ World.Feature[] fs=world.features(cx+i,cz+j); if(fs==null) continue; for(World.Feature f:fs){ if(f==null||!harvestable(f.kind)||world.inBasin(f.x,f.z,8f)) continue; float d=dist2xz(f.x,f.z,x,z); float lim=3.0f+f.r*0.5f; if(d<lim*lim&&d<bd&&!spent.containsKey(fkey(f))){ bd=d; best=f; } } }
        return best; }
    public static final int FISH=100; float fishCd; public int fished;
    World.Feature nearestWater(float x,float z){ if(fishCd>0) return null; for(int r=0;r<2;r++){ float rad=2.4f+r*1.6f; for(int k=0;k<12;k++){ float a=k*0.5236f,wx=x+(float)Math.cos(a)*rad,wz=z+(float)Math.sin(a)*rad; if(world.biome(wx,wz)==World.B_WATER){ World.Feature f=new World.Feature(); f.kind=FISH; f.x=wx; f.z=wz; f.y=Math.max(world.height(wx,wz),-0.3f); f.scale=1f; return f; } } } return null; }
    void fishCatch(World.Feature f){ fishCd=5f; fished++; Unit h=active; float sc=(0.8f+0.4f*rng.nextFloat())*(1f+0.03f*Math.min(20,h.level))*(1f+h.am[Aug.A_MATS]); float[] v={9f*sc,0,0,0}; giveMat(v); addXp(h,2+h.level/2); String extra="";
        float r=rng.nextFloat(); if(r<0.10f+(Aug.has(h,Aug.TREASURE)?0.06f:0f)){ int gg=(int)((18+h.level*6)*(0.7f+0.6f*rng.nextFloat())); gold+=gg; extra=" +"+gg+"g"; lootPop(f.x,f.y+1f,f.z,0,0xffd040); } else if(r<0.15f){ potions++; extra=" +1 potion"; say("You reel in a sealed bottle - a healing potion!"); }
        floatText(f.x,f.y+2.0f,f.z,"Fish +"+(int)v[0]+extra,0x9fd8ff); fx(1,f.x,f.y+0.5f,f.z,0,0,2f,0.6f,0x9fd8ff); snd(Sfx.POTION,f.x,f.z); }
    public void startGather(){ if(gatherTarget==null||gathering||command||active==null||active.down||active.dead) return; gathering=true; gatherProg=0; gatherX=active.x; gatherZ=active.z; }
    void gatherTick(float dt){
        if(fishCd>0) fishCd-=dt;
        if(!spent.isEmpty()){ Iterator<Map.Entry<Long,Float>> it=spent.entrySet().iterator(); while(it.hasNext()){ Map.Entry<Long,Float> e=it.next(); float v=e.getValue()-dt; if(v<=0){ it.remove(); dirtySpent(e.getKey()); } else e.setValue(v); } }
        if(active==null||active.down||active.dead||command){ gathering=false; gatherTarget=null; return; }
        if(gathering){ if(dist2xz(active.x,active.z,gatherX,gatherZ)>1.3f*1.3f||attackHeld||gatherTarget==null||spent.containsKey(fkey(gatherTarget))){ gathering=false; gatherProg=0; return; }
            active.actT=0.2f; active.actKind=gatherTarget.kind; active.face=(float)Math.atan2(gatherX-active.x,gatherZ-active.z); gatherProg+=dt/1.2f; if(gatherProg>=1f){ gathering=false; gatherProg=0; completeGather(gatherTarget); gatherTarget=null; gatherScan=0; } return; }
        gatherScan-=dt; if(gatherScan<=0){ gatherScan=0.25f; gatherTarget=nearestNode(active.x,active.z); if(gatherTarget==null) gatherTarget=nearestWater(active.x,active.z); } }
    void completeGather(World.Feature f){
        if(f.kind==FISH){ fishCatch(f); return; }
        float[] y=nodeYield(f.kind); float sc=(0.8f+0.4f*rng.nextFloat())*(1f+0.03f*Math.min(20,active.level))*(Aug.has(active,Aug.TREASURE)?1.3f:1f)*(1f+active.am[Aug.A_MATS])*(1f+0.15f*active.sk[Trees.W_FORAGE]); float[] v=new float[4]; for(int i=0;i<4;i++) v[i]=y[i]*sc;
        if((f.kind==World.K_ROCK)&&rng.nextFloat()<0.12f) v[3]+=2f; if(f.kind==World.K_SHROOM&&rng.nextFloat()<0.15f){ potions++; say("A healing mushroom! +1 potion."); }
        giveMat(v); spent.put(fkey(f),240f); dirtySpent(fkey(f)); addXp(active,2+active.level/2); floatText(f.x,f.y+2.2f,f.z,plunderText(v),0xc8e8a0); fx(1,f.x,f.y+0.8f,f.z,0,0,2f,0.6f,0xc8e8a0); snd(Sfx.LOOT,f.x,f.z); }
    // ---------- travelling merchant ----------
    public static final class Ware { public String name,desc; public int price,kind,arg; public Item item; public boolean sold; }
    public Ev merchant; float merchT=300f; public int boughtFromMerchants;
    Ware itemWare(int lv,int rar){ Item it=Item.gen(rng,lv,rng.nextInt(5),rar); Ware w=new Ware(); w.kind=0; w.item=it; w.name=it.name; w.desc=Defs.SLOT[it.slot]+" · "+it.stat(); w.price=Math.max(20,(int)(it.value*2.8f*renownDisc()*(1f-0.05f*pk(Trees.U_FENCE)))); return w; }
    void spawnMerchant(){ if(active==null) return; for(Ev e:events) if(e.type==EV_MERCHANT) return; for(int tr=0;tr<20;tr++){ float a=rng.nextFloat()*6.28f,d=55f+rng.nextFloat()*55f,x=active.x+(float)Math.cos(a)*d,z=active.z+(float)Math.sin(a)*d; if(!world.walkable(x,z)) continue;
            int lv=Math.max(1,active.level); Ev e=new Ev(); e.type=EV_MERCHANT; e.x=x; e.z=z; e.y=world.height(x,z); e.ttl=420f; e.wares=new ArrayList<>();
            e.wares.add(itemWare(lv+1,2)); e.wares.add(itemWare(lv+2,3)); e.wares.add(itemWare(lv+2,rng.nextFloat()<0.35f?4:3));
            Ware pw=new Ware(); pw.kind=1; pw.arg=3; pw.name="Healing potions x3"; pw.desc="Heals your party in a pinch"; pw.price=(int)(potionCost()*2.6f); e.wares.add(pw);
            Ware mw=new Ware(); mw.kind=2; mw.arg=rng.nextInt(4); mw.name=new String[]{"Smoked provisions","Seasoned timber","Quarried stone","Iron ingots"}[mw.arg]; mw.desc="A heavy crate of supplies"; mw.price=40+12*lv; e.wares.add(mw);
            { int ta=lore.pickTome(Math.max(1,Math.min(4,1+lv/8))); if(ta>=0&&rng.nextFloat()<0.6f){ Ware tw=new Ware(); tw.kind=4; tw.arg=ta; tw.name=lore.tomeName(ta); tw.desc="Teaches you to craft it at a Sanctum or Forge"; tw.price=lore.tomePrice(ta); e.wares.add(tw); } }
            Ware yw=new Ware(); yw.kind=3; yw.name="Mystery sack"; yw.desc="He swears it's worth the coin..."; yw.price=120+35*lv; e.wares.add(yw);
            events.add(e); say("A travelling merchant has pitched camp nearby (gold marker on the map)."); return; } }
    public String buyWare(Ev e,int idx){ if(e==null||e.wares==null||idx<0||idx>=e.wares.size()||active==null) return "Nothing there"; Ware w=e.wares.get(idx); if(w.sold) return "Sold"; if(gold<w.price) return "Not enough gold"; int lv=Math.max(1,active.level); gold-=w.price; w.sold=true; boughtFromMerchants++;
        switch(w.kind){ case 0: giveItem(w.item); break; case 4: if(!lore.readTome(w.arg)){ gold+=w.price; say("You already know that; the merchant refunds you."); } break; case 1: potions+=w.arg; break; case 2: { float[] a=new float[4]; a[w.arg]=w.arg==0?45f+8f*lv:w.arg==3?18f+3f*lv:32f+5f*lv; giveMat(a); break; }
            default: { float r=rng.nextFloat(); if(r<0.03f) rollRelic(lv); else if(r<0.55f){ giveItem(Item.gen(rng,lv+2,rng.nextInt(5),3)); say("The sack holds a fine piece of gear!"); } else if(r<0.80f){ int g2=(int)(w.price*1.6f); gold+=g2; say("The sack clinks: "+g2+" gold!"); } else { gold+=(int)(w.price*0.3f); potions++; say("Mostly junk... and a potion."); } } }
        if(active!=null) snd(Sfx.COIN,active.x,active.z); return null; }
    public boolean robMerchant(Ev e){ if(e==null||e.wares==null||active==null) return false; int lv=Math.max(1,active.level); int n=0; for(Ware w:e.wares) if(!w.sold&&w.kind==0&&n<2+(pk(Trees.U_KINGPIN)>0?1:0)){ w.sold=true; giveItem(w.item); n++; } for(Ware w:e.wares) w.sold=true; gold+=30*lv; if(pk(Trees.U_KINGPIN)==0) deed(-4f,"Robbed a travelling merchant"); e.ttl=Math.min(e.ttl,15f); merchant=null; spawnRaiders(3,lv+1,"The merchant's hired guards attack!"); return true; }
    // ---------- arena tournament ----------
    // ---- v180 Arena Pit: gauntlet mode, mutators, fame ----
    public int arenaMax=3,arenaMaxSel=3,arenaMut,arenaMutSel,fame,bestRound; public boolean arenaGauntlet;
    public static final String[] MUT_NAME={"Swarm","Ironhide","Bloodlust","Champion's Pit"};
    public static final String[] MUT_DESC={"50% more challengers each round.","Challengers have 60% more health.","Challengers move 25% faster.","The first challenger of every round is a champion."};
    public static final int[] FAME_AT={0,50,150,350,700,1200};
    public static final String[] RANK={"Pit Fighter","Brawler","Gladiator","Champion","Grand Champion","Legend of the Sands"};
    public int arenaRank(){ int r=0; for(int i=0;i<FAME_AT.length;i++) if(fame>=FAME_AT[i]) r=i; return r; }
    public int mutBits(int m){ int n=0; for(int i=0;i<MUT_NAME.length;i++) if((m&(1<<i))!=0) n++; return n; }
    public float mutMul(int m){ return 1f+0.25f*mutBits(m); }
    public int arenaFee(World.Poi p,boolean gauntlet){ return arenaCost(p)*(gauntlet?2:1); }
    public String pitBlock(World.Poi p,boolean gauntlet){ String b=arenaBlock(p); if(b!=null) return b; if(gold<arenaFee(p,gauntlet)) return "Not enough gold ("+arenaFee(p,gauntlet)+"g)"; return null; }
    public boolean startPit(World.Poi p,boolean gauntlet){ if(pitBlock(p,gauntlet)!=null) return false; arenaMaxSel=gauntlet?8:3; boolean ok=startArena(p,false,false); return ok; }
    public int arenaWave,arenaWins; public float arenaCd,arenaCx,arenaCz,arenaCheer; public static final float ARENA_R=62f; public boolean arenaNaval,arenaPrize; public float arenaFloor; float arenaRetX,arenaRetZ; final HashMap<String,float[]> arenaSites=new HashMap<>(); static final float[] NO_SITE=new float[0]; float arenaGap; World.Poi arenaPoi; final ArrayList<Unit> arenaFoes=new ArrayList<>();
    static final int[][] ARENA_WAVES={{Defs.BANDIT,Defs.GOBLIN,Defs.BANDIT,Defs.GOBLIN},{Defs.ORC,Defs.ORC,Defs.BARCHER,Defs.ORC},{Defs.TROLL,Defs.GUARD_UNIT,Defs.GUARD_UNIT,Defs.DMAGE}};
    public int arenaCost(World.Poi p){ return 60+40*Math.max(1,p.level); }
    public String arenaBlock(World.Poi p){ if(p==null||active==null) return "Nobody here"; if(arenaWave>0) return "A tournament is under way"; if(delveFloor>0) return "You are in the depths"; if(arenaCd>0) return "The arena is being cleaned ("+(int)arenaCd+"s)"; if(!calmNow()) return "Not now - enemies are near"; if(gold<arenaCost(p)) return "Not enough gold"; if(arenaSite(p)==null) return "No open ground for the games nearby"; return null; }
    public int naumachiaCost(World.Poi p){ return arenaCost(p)*5/2; }
    public int prizeMatchCost(World.Poi p){ return arenaCost(p)*5; }
    public String naumachiaBlock(World.Poi p){ return naumachiaBlock(p,false); }
    public String naumachiaBlock(World.Poi p,boolean prize){ String b=arenaBlock(p); if(b!=null) return b; int c=prize?prizeMatchCost(p):naumachiaCost(p); if(gold<c) return "Not enough gold ("+c+"g)"; return sea.naumachiaBlock(); }
    /** open flat-ish land near the town for the colosseum grounds: {cx,cz,floorY} or null */
    public float[] arenaSite(World.Poi p){ float[] c=arenaSites.get(p.id); if(c!=null) return c==NO_SITE?null:c; float R=ARENA_R; float[] r=null;
        for(int pass=0;pass<2&&r==null;pass++) for(int ring=0;ring<4&&r==null;ring++){ float dist=R+55f+ring*35f; for(int k=0;k<16&&r==null;k++){ float a=k*0.3927f+0.4f; float x=p.x+(float)Math.cos(a)*dist,z=p.z+(float)Math.sin(a)*dist; float h0=world.rawHeight(x,z); if(h0<(pass==0?1.5f:0.6f)) continue; boolean ok=true; for(int q=0;q<12&&ok;q++){ float b=q*0.5236f; float rr=(q%2==0)?R+8f:R*0.5f; if(world.rawHeight(x+(float)Math.cos(b)*rr,z+(float)Math.sin(b)*rr)<(pass==0?0.7f:0.2f)) ok=false; } if(!ok) continue; if(world.nearestPoi(x,z,R+(pass==0?50f:25f))!=null) continue; if(bases.nearCamp(x,z,R+30f)!=null) continue; r=new float[]{x,z,Math.max(1.2f,Math.min(4f,h0))}; } }
        arenaSites.put(p.id,r==null?NO_SITE:r); return r; }
    public boolean startArena(World.Poi p){ return startArena(p,false); }
    public boolean startArena(World.Poi p,boolean naval){ return startArena(p,naval,false); }
    public boolean startArena(World.Poi p,boolean naval,boolean prize){ if(prize) naval=true; if(naval?naumachiaBlock(p,prize)!=null:arenaBlock(p)!=null) return false; float[] site=arenaSite(p); if(site==null) return false; gold-=prize?prizeMatchCost(p):naval?naumachiaCost(p):arenaFee(p,arenaMaxSel>3); arenaMax=naval?3:arenaMaxSel; arenaGauntlet=arenaMax>3; arenaMut=naval?0:arenaMutSel; arenaMaxSel=3; arenaPoi=p; arenaNaval=naval; arenaPrize=prize; arenaRetX=active.x; arenaRetZ=active.z; arenaCx=site[0]; arenaCz=site[1]; arenaFloor=site[2];
        for(Unit u:units){ if(u.kind!=2||u.dead) continue; float dx=u.x-arenaCx,dz=u.z-arenaCz,d=(float)Math.sqrt(dx*dx+dz*dz); if(d<ARENA_R+14f){ float k=(ARENA_R+34f)/Math.max(1f,d); u.x=arenaCx+dx*k; u.z=arenaCz+dz*k; } }
        world.basin=new float[]{arenaCx,arenaCz,ARENA_R,arenaFloor,naval?1f:0f}; dirtyArena(); arenaWave=1; arenaGap=naval?4f:3.5f; arenaFoes.clear();
        placeTeam(arenaCx-(ARENA_R-6f),arenaCz); if(naval) sea.arenaDeploy(arenaCx,arenaCz,ARENA_R,prize); else callBanners();
        say(prize?"The gates open and the water rushes in! PRIZE MATCH: disable the enemy ships, then board and capture them. Round 1 begins.":naval?"The gates open and the water rushes in! Round 1 of the "+p.name+" naumachia begins.":"The crowd roars! Round 1 of the "+p.name+" tournament begins."); snd(Sfx.HORN,active.x,active.z); return true; }
    void placeTeam(float x,float z){ int i=0; for(Unit u:sea.riders()){ u.x=x+(i%4)*1.6f-2.4f; u.z=z+(i/4)*1.6f; u.y=world.height(u.x,u.z); u.hasGoal=false; u.mv=0; i++; } if(active.team!=null){ active.team.x=active.x; active.team.z=active.z; } }
    void dirtyArena(){ int r=(int)((ARENA_R+14f)/World.CH)+1; int c0=World.floorDiv(arenaCx,World.CH),c1=World.floorDiv(arenaCz,World.CH); for(int i=-r;i<=r;i++) for(int j=-r;j<=r;j++) chunkDirty.add(new int[]{c0+i,c1+j}); }
    /** drain, clear the ring and carry the party home */
    void arenaCleanup(){ for(Unit u:arenaFoes) if(!u.dead) u.dead=true; arenaFoes.clear(); boolean near=active!=null&&Math.hypot(active.x-arenaCx,active.z-arenaCz)<ARENA_R+40f; dismissBanners(); world.basin=null; if(arenaNaval) sea.arenaEnd(); dirtyArena(); arenaNaval=false; arenaPrize=false; if(near) placeTeam(arenaRetX,arenaRetZ); }
    /** a save during a tournament closes the games first (like sieges are settled) */
    void settleArena(){ if(arenaWave>0){ arenaWave=0; arenaCd=0; arenaCleanup(); } }
    // ---- v93 allies in the arena: other nearby squads and armies fight beside you ----
    public final LinkedHashMap<Unit,float[]> arenaAllies=new LinkedHashMap<>(); final HashMap<Team,Integer> arenaOrders=new HashMap<>();
    public int callBanners(){ arenaAllies.clear(); arenaOrders.clear(); if(active==null) return 0; int h=0,s=0,i=0;
        for(Team t:new ArrayList<>(teams)){ if(t==active.team||!t.real||t.crew||t.temp) continue; boolean any=false;
            for(Unit u:t.members){ if(u.dead||u.down||!u.inWorld||u.kind==2||dist2xz(u.x,u.z,arenaCx,arenaCz)>700f*700f) continue; arenaAllies.put(u,new float[]{u.x,u.z}); any=true; if(u.kind==0) h++; else s++;
                u.x=arenaCx-(ARENA_R-12f)-(i/6)*1.8f; u.z=arenaCz+((i%6)-2.5f)*1.9f; u.y=world.height(u.x,u.z); u.hasGoal=false; u.mv=0; u.target=null; i++; }
            if(any){ arenaOrders.put(t,t.order); t.order=O_HOLD; t.x=arenaCx-(ARENA_R-12f); t.z=arenaCz; } }
        if(i>0) say("Your banners answer the call: "+h+" heroes and "+s+" soldiers take the sand beside you."); return i; }
    void dismissBanners(){ for(Map.Entry<Unit,float[]> e:arenaAllies.entrySet()){ Unit u=e.getKey(); if(u.dead) continue; u.x=e.getValue()[0]; u.z=e.getValue()[1]; u.y=world.height(u.x,u.z); u.hasGoal=false; u.mv=0; u.target=null; }
        for(Map.Entry<Team,Integer> e:arenaOrders.entrySet()){ Team t=e.getKey(); t.order=e.getValue(); float sx=0,sz=0; int n=0; for(Unit u:t.members) if(!u.dead&&arenaAllies.containsKey(u)){ sx+=u.x; sz+=u.z; n++; } if(n>0){ t.x=sx/n; t.z=sz/n; } }
        arenaAllies.clear(); arenaOrders.clear(); }
    void arenaSpawn(){ if(arenaNaval){ sea.arenaSpawnRound(arenaWave,Math.max(1,arenaPoi.level+arenaWave-1),arenaCx,arenaCz,ARENA_R); return; }
        int w=arenaWave; int[] types=ARENA_WAVES[(w-1)%3]; int lv=Math.max(1,arenaPoi.level+w-1); int sold=0; if(active.team!=null) for(Unit m:active.team.members) if(m.kind==1&&!m.dead) sold++; sold+=arenaAllies.size(); int mult=1+Math.min(3,sold/4); int n=types.length*mult+(arenaGauntlet?(w-1)/3:0); if((arenaMut&1)!=0) n=(n*3+1)/2;
        for(int i=0;i<n;i++){ float f=n==1?0.5f:(float)i/(n-1); float a2=-0.8f+1.6f*f; float rad=ARENA_R*(0.40f+0.12f*(i%3)); Unit u=makeFoe(types[i%types.length],lv,arenaCx+(float)Math.cos(a2)*rad,arenaCz+(float)Math.sin(a2)*rad); if((w==arenaMax||(arenaGauntlet&&w%4==0))&&i==0) u.boss=true; if((arenaMut&2)!=0){ u.maxhp*=1.6f; u.hp=u.maxhp; } if((arenaMut&4)!=0) u.speed*=1.25f; if((arenaMut&8)!=0&&i==0) champs.promote(u,1+rng.nextInt(7)); u.target=active; units.add(u); arenaFoes.add(u); }
        say(w==arenaMax?"FINAL ROUND! The champion leads "+(n-1)+" fighters into the ring.":"Round "+w+": "+n+" challengers charge from the far gate."); }
    public void yieldArena(String why){ if(arenaGauntlet&&arenaWave>1&&!arenaNaval&&arenaPoi!=null){ int cl=arenaWave-1; int cons=(int)(arenaCost(arenaPoi)*cl*0.5f*mutMul(arenaMut)); gold+=cons; fame+=cl*3; why+=" You fought through "+(cl)+" round"+(cl==1?"":"s")+": "+cons+" gold and "+(cl*3)+" fame."; } arenaWave=0; arenaCd=120f; arenaCleanup(); say(why); }
    boolean arenaEmpty(){ return arenaNaval?sea.arenaFoesAlive()==0:arenaFoes.isEmpty(); }
    boolean arenaClear(){ if(arenaNaval&&arenaPrize&&arenaWave==3) return sea.arenaPrizeTaken; return arenaEmpty(); }
    /** the ring is a wall: fighters cannot leave it */
    void arenaClamp(){ float lim=ARENA_R-1.2f; for(Unit u:units){ if(u.dead) continue; boolean in=u.kind==2?arenaFoes.contains(u):(u.team!=null&&active!=null&&u.team==active.team); if(!in) continue; float dx=u.x-arenaCx,dz=u.z-arenaCz,d=(float)Math.sqrt(dx*dx+dz*dz); if(d>lim){ u.x=arenaCx+dx/d*lim; u.z=arenaCz+dz/d*lim; } } }
    void arenaTick(float dt){ if(arenaCd>0) arenaCd-=dt; if(arenaWave<=0||active==null) return;
        if(active.dead||active.down||Math.hypot(active.x-arenaCx,active.z-arenaCz)>ARENA_R+12f){ yieldArena("You are out of the tournament."); return; }
        if(arenaNaval&&(sea.flagship==null||!sea.flagship.alive()||sea.flagship.crippled)){ yieldArena("Your flagship is out of the fight. You are out of the games."); return; }
        if(!arenaNaval) arenaClamp(); if(arenaCheer>0) arenaCheer-=dt;
        if(arenaGap>0f){ arenaGap-=dt; if(arenaGap<=0f&&arenaEmpty()) arenaSpawn(); return; }
        for(int i=arenaFoes.size()-1;i>=0;i--) if(arenaFoes.get(i).dead) arenaFoes.remove(i);
        if(arenaClear()){ if(arenaWave<arenaMax){ if(arenaGauntlet) bestRound=Math.max(bestRound,arenaWave); arenaWave++; arenaGap=3f; say("Round cleared! Catch your breath..."); arenaCheer=3f; }
            else { int lv=Math.max(1,arenaPoi.level+2); int prize=(int)(arenaCost(arenaPoi)*(arenaPrize?10:arenaNaval?8:arenaGauntlet?10:3)*(arenaNaval?1f:mutMul(arenaMut))*(1f+0.05f*arenaRank())); int fg=arenaNaval?15:(arenaGauntlet?40:10)*(1+mutBits(arenaMut)); fame+=fg; if(arenaGauntlet) bestRound=Math.max(bestRound,arenaMax); season.add(60); gold+=prize; arenaWins++; if(rng.nextFloat()<0.12f) rollRelic(lv+4); sea.onArenaWin(); awardAllSkill("tournament champion"); arenaWave=0; arenaCd=300f; arenaCleanup(); addXp(active,30L*lv); giveItem(Item.gen(rng,lv+2,rng.nextInt(5),3)); deed(1f,"Won the "+arenaPoi.name+" tournament"); say("TOURNAMENT CHAMPION! The crowd chants your name. Prize: "+prize+" gold and a trophy."); snd(Sfx.FANFARE,active.x,active.z); } } }
    // ---------- ruin delve (multi-floor dungeon crawl) ----------
    public int delveFloor,delves,deepBest; public boolean delveDeep; public float delveCd; float delveGap; World.Poi delvePoi; final ArrayList<Unit> delveFoes=new ArrayList<>();
    public static final int DELVE_FLOORS=5;
    /** v181 ruin curses: every descent rolls one. */
    public int delveCurse; public static final String[] CURSE={"No curse","Infested","Treasure-Laden","Haunted"};
    public static final String[] CURSE_DESC={"The ruin is as it ever was.","Two extra foes lurk on every floor.","Every floor pays 50% more gold.","One foe on every floor is a champion."};
    void delveCurseApply(int lv){ if(delveFoes.isEmpty()||active==null) return; if(delveCurse==1){ for(int i=0;i<2&&delveFoes.size()<(delveDeep&&delveFloor>DELVE_FLOORS?9:99);i++){ Unit b=delveFoes.get(rng.nextInt(delveFoes.size())); float a2=rng.nextFloat()*6.28f; Unit u=makeFoe(b.cls,lv,active.x+(float)Math.cos(a2)*14f,active.z+(float)Math.sin(a2)*14f); u.target=active; units.add(u); delveFoes.add(u); } } else if(delveCurse==3){ Unit c=delveFoes.get(0); if(c.champ==0) champs.promote(c,1+rng.nextInt(7)); } }
    float delveGoldMul(){ return delveCurse==2?1.5f:1f; }
    static final String[] DELVE_NAME={"","The Gatehall","Webbed Galleries","The Weeping Crypt","Vault of Coins","The Guardian's Seat"};
    int delveLv(){ return Math.max(1,delvePoi.level+delves/3); }
    public String delveBlock(World.Poi p){ if(p==null||active==null) return "Nobody here"; if(delveFloor>0) return "You are already below"; if(arenaWave>0) return "A tournament is under way"; if(delveCd>0) return "The ruins are still settling ("+(int)delveCd+"s)"; if(!calmNow()) return "Not now - enemies are near"; return null; }
    public boolean startDelve(World.Poi p){ return startDelve(p,false); }
    /** deep=true: the endless descent, unlocked once you have conquered any depths. Floors never end; flee when you must. */
    public boolean startDelve(World.Poi p,boolean deep){ if(delveBlock(p)!=null) return false; if(deep&&delves<1) return false; delveDeep=deep; delvePoi=p; delveFloor=1; delveGap=2.5f; delveFoes.clear(); delveCurse=rng.nextInt(4); if(delveCurse>0) say("The ruin carries a curse: "+CURSE[delveCurse]+". "+CURSE_DESC[delveCurse]); say(deep?"You descend past the guardian's seat, into the endless dark of "+p.name+"...":"You descend into the ruins of "+p.name+"..."); snd(Sfx.HORN,active.x,active.z); return true; }
    static final int[][] DEEP_PACKS={{Defs.SKELETON,Defs.WRAITH,Defs.WRAITH},{Defs.SPIDER,Defs.SPIDER,Defs.WASP},{Defs.GOLEM,Defs.DMAGE},{Defs.TROLL,Defs.ORC,Defs.ORC},{Defs.WRAITH,Defs.DMAGE,Defs.SKELETON},{Defs.BEAR,Defs.WOLF,Defs.WOLF}};
    void delveSpawn(){ int f=delveFloor; int lv=delveLv(); int[] t; if(delveDeep&&f>DELVE_FLOORS){ spawnDeep(f,lv); return; } switch(f){ case 1: t=new int[]{Defs.SKELETON,Defs.SKELETON,Defs.SKELETON,Defs.SKELETON}; break; case 2: t=new int[]{Defs.SPIDER,Defs.SPIDER,Defs.SPIDER,Defs.SKELETON}; break; case 3: t=new int[]{Defs.WRAITH,Defs.WRAITH,Defs.SKELETON,Defs.SKELETON}; break; case 4: t=new int[0]; break; default: t=new int[]{Defs.GOLEM,Defs.DMAGE,Defs.WRAITH,Defs.WRAITH}; }
        say("Floor "+f+"/"+DELVE_FLOORS+": "+DELVE_NAME[f]);
        if(f==3){ for(Unit h:roster) if(!h.dead&&!h.down&&h.inWorld) h.hp=Math.max(1f,h.hp-h.maxhp*0.12f); say("A pressure plate clicks - darts fly! The party is hurt."); }
        for(int i=0;i<t.length;i++){ float a2=i*6.28f/Math.max(1,t.length)+0.4f; Unit u=makeFoe(t[i],lv+f/2,active.x+(float)Math.cos(a2)*12f,active.z+(float)Math.sin(a2)*12f); if(f==5&&i==0) u.boss=true; u.target=active; units.add(u); delveFoes.add(u); } delveCurseApply(lv+f/2); }
    /** Floors 6+ of a deep descent: a pack of mixed foes that grows with depth; every fifth floor is guarded by a boss. */
    void spawnDeep(int f,int lv){ boolean boss=f%5==0; int[] base=DEEP_PACKS[rng.nextInt(DEEP_PACKS.length)]; int n=Math.min(9,3+f/3); say("Depth "+f+(boss?" - a guardian waits!":"")+" - "+n+" foes lurk below.");
        if(f%4==0){ for(Unit h:roster) if(!h.dead&&!h.down&&h.inWorld) h.hp=Math.max(1f,h.hp-h.maxhp*0.10f); say("The floor gives way to a trap! The party is hurt."); }
        for(int i=0;i<n;i++){ int c=base[i%base.length]; float a2=i*6.28f/n+0.4f; Unit u=makeFoe(c,lv+f/2+f/5,active.x+(float)Math.cos(a2)*13f,active.z+(float)Math.sin(a2)*13f); if(boss&&i==0){ u.boss=true; } u.target=active; units.add(u); delveFoes.add(u); } delveCurseApply(lv+f/2+f/5); }
    void deepReward(){ int f=delveFloor; int lv=delveLv()+f/2; if(f>deepBest){ deepBest=f; chronicle("Reached depth "+f+" of the endless descent."); } int gg=(int)(35*lv*(1+0.15f*Math.min(f,20))*3*delveGoldMul()); gold+=gg; addXp(active,(long)(10L*lv*Math.min(f,30)));
        String extra=""; if(f%5==0){ Item it=Item.gen(rng,lv+4,rng.nextInt(5),Math.min(5,3+f/10)); giveItem(it); extra=" and "+it.name; if(rng.nextFloat()<0.25f) rollRelic(lv); if(rng.nextFloat()<0.5f) lore.grantTome(Math.max(1,Math.min(4,1+f/6)),"tome"); }
        else if(rng.nextFloat()<0.35f){ Item it=Item.gen(rng,lv+2,rng.nextInt(5),2+rng.nextInt(2)); giveItem(it); extra=" and "+it.name; }
        if(f%5==0&&rng.nextFloat()<0.5f) treasure.give("found in the depths");
        say("Depth "+f+" cleared: "+gg+" gold"+extra+"."); }
    void delveReward(){ if(delveDeep&&delveFloor>DELVE_FLOORS){ deepReward(); return; } if(delveFloor>=5){ sea.onDelve(); if(rng.nextFloat()<0.35f) treasure.give("found in the guardian's vault"); } if(rng.nextFloat()<Math.min(0.4f,0.07f*delveFloor)) lore.grantTome(Math.max(1,Math.min(4,1+delveFloor/2+Math.max(1,active.level)/15)),"tome"); int f=delveFloor; int lv=delveLv(); int gg=(int)(35*lv*f*(1+0.15f*f)*delveGoldMul()); gold+=gg; addXp(active,(long)(8L*lv*f));
        if(f==3||f==5||f==4){ Item it=Item.gen(rng,lv+f,rng.nextInt(5),f==5?4:f==4?3:2+rng.nextInt(2)); giveItem(it); say("Floor "+f+" cleared: "+gg+" gold and "+it.name+"."); }
        else say("Floor "+f+" cleared: "+gg+" gold.");
        if(f==4){ potions+=2; giveMat(new float[]{0,0,10+4*lv,10+4*lv}); say("The vault holds potions and ore!"); }
        if(f==5){ Item r=Item.gen(rng,lv+8,rng.nextInt(5),5); r.name="Relic of "+delvePoi.name; r.value*=3; giveItem(r); delves++; awardAllSkill("conquered the depths"); if(delveDeep){ say("Beyond the seat, a stair spirals down..."); if(deepBest<5) deepBest=5; } else delveFloor=0; if(!delveDeep) delveCd=360f; deed(0.5f,"Plundered the depths of "+delvePoi.name); say("THE DEPTHS ARE CONQUERED! You claim "+r.name+"."); snd(Sfx.FANFARE,active.x,active.z); } }
    void delveTick(float dt){ if(delveCd>0) delveCd-=dt; if(delveFloor<=0||active==null) return;
        if(active.dead||active.down||Math.hypot(active.x-delvePoi.x,active.z-delvePoi.z)>160f){ if(delveDeep&&delveFloor>DELVE_FLOORS) say("You climb out of the endless dark at depth "+delveFloor+"."); delveFloor=0; delveDeep=false; delveCd=120f; for(Unit u:delveFoes) if(!u.dead) u.dead=true; delveFoes.clear(); say("You flee the ruins. Loot already won is kept."); return; }
        if(delveGap>0f){ delveGap-=dt; if(delveGap<=0f&&delveFoes.isEmpty()){ delveSpawn(); if(delveFoes.isEmpty()){ delveReward(); if(delveFloor>0){ delveFloor++; delveGap=3f; } } } return; }
        for(int i=delveFoes.size()-1;i>=0;i--) if(delveFoes.get(i).dead) delveFoes.remove(i);
        if(delveFoes.isEmpty()){ delveReward(); if(delveFloor>0){ delveFloor++; delveGap=3f; } } }
    // ---------- skill trees ----------
    public Unit leadHero(Unit u){ if(u==null||u.kind==2) return null; if(u.kind!=0){ Unit o=u.owner; if(o!=null&&o.kind==0) return o; } if(active!=null&&u.team!=null&&u.team==active.team) return active; if(u.team!=null&&u.team.leader!=null&&u.team.leader.kind==0) return u.team.leader; return u.kind==0?u:null; }
    /** Rank of a squad-wide perk on whoever leads this unit's party. */
    public int lrk(Unit u,int perk){ Unit l=leadHero(u); return l==null?0:l.sk[perk]; }
    float silentOf(Unit o){ float v=o.am[Aug.A_SILENT]+0.08f*o.sk[Trees.S_EYES]; if(o.kind!=2){ Unit l=leadHero(o); if(l!=null&&l!=o&&l.sk[Trees.S_COMPANY]>0){ float lv=l.am[Aug.A_SILENT]+0.08f*l.sk[Trees.S_EYES]; v=Math.max(v,lv*0.5f*l.sk[Trees.S_COMPANY]); } } return Math.min(0.8f,v); }
    float sneakSpeedOf(Unit u){ float v=u.am[Aug.A_SNEAKSPD]+0.10f*u.sk[Trees.S_LIGHT]; Unit l=leadHero(u); if(l!=null&&l!=u&&l.sk[Trees.S_COMPANY]>0) v=Math.max(v,(l.am[Aug.A_SNEAKSPD]+0.10f*l.sk[Trees.S_LIGHT])*0.5f*l.sk[Trees.S_COMPANY]); return v; }
    boolean isBeast(Unit t){ int c=t.cls; return t.kind==2&&(c==Defs.WOLF||c==Defs.BEAR||c==Defs.SPIDER||c==Defs.RAT||c==Defs.WASP||c==Defs.BULL||c==Defs.FOX||c==Defs.DEER||c==Defs.STAG||c==Defs.AUROCH||c==Defs.ALPACA); }
    float treeDmg(Unit src,Unit t,float dmg){ if(src==null||src==t) return dmg;
        if(src.kind==0){ if(src.style()!=0) dmg*=1f+0.05f*src.sk[Trees.K_AIM]; if(t.kind==2&&(t.cls==Defs.SKELETON||t.cls==Defs.WRAITH)) dmg*=1f+0.15f*src.sk[Trees.P_SMITE]; if(src.sk[Trees.U_DIRTY]>0&&(t.stun>0||t.brokenT>0||t.slowT>0||t.bleedT>0)) dmg*=1f+0.15f*src.sk[Trees.U_DIRTY]; if(src.riding&&src.mv>0f) dmg*=1f+0.25f*src.sk[Trees.R_CHARGE]; dmg*=1f+0.04f*src.sk[Trees.C_MASTERY]; Unit l=leadHero(src); if(l!=null&&l!=src) dmg*=1f+0.08f*l.sk[Trees.C_FORMATION]; if(src.sk[Trees.W_PRED]>0&&isBeast(t)) dmg*=1.35f; }
        else if(src.kind==1||src.kind==3){ Unit l=leadHero(src); if(l!=null){ dmg*=1f+0.06f*l.sk[Trees.L_DRILL]+0.08f*l.sk[Trees.C_FORMATION]; if(l.sk[Trees.L_BANNER]>0&&l.hp<l.maxhp*0.3f) dmg*=1.3f; if(l.riding) dmg*=1f+0.1f*l.sk[Trees.R_CAVALRY]; if(src.kind==3&&src.owner!=null&&src.owner.kind==0) dmg*=1f+0.1f*src.owner.sk[Trees.N_RISEN]; if(l.sk[Trees.W_PRED]>0&&isBeast(t)) dmg*=1.35f; } }
        if(t.kind==1||t.kind==3){ Unit l=leadHero(t); if(l!=null) dmg*=1f-Math.min(0.5f,0.08f*l.sk[Trees.L_VANGUARD]); }
        if(t.kind==0){ if(t.riding||ridHit==t) dmg*=1f-0.06f*t.sk[Trees.R_HARDY]; ridHit=null; dmg*=1f-0.05f*t.sk[Trees.N_BONE]; }
        if(t.kind!=2){ for(Unit hh:roster){ if(hh.sk[Trees.P_BEACON]>0&&!hh.dead&&!hh.down&&dist2xz(hh.x,hh.z,t.x,t.z)<225f){ dmg*=0.9f; break; } } }
        if(src.kind!=2&&t.kind==2&&t.pacT>0) t.pacT=0f;
        return dmg; }
    void treeAfter(Unit src,Unit t,float dmg){ if(src==null||src.kind!=0||dmg<=0) return; int r=src.sk[Trees.M_LINK]; if(r<=0) return; Unit best=null; float bf=1f; for(Unit o:units){ if(o.kind==2||o.dead||o.down||o==src||o.maxhp<=0||dist2xz(o.x,o.z,src.x,src.z)>400f) continue; float f=o.hp/o.maxhp; if(f<bf){ bf=f; best=o; } } if(best!=null&&bf<0.999f) best.hp=Math.min(best.maxhp,best.hp+dmg*0.04f*r); }
    void treeAura(Unit h){ int pr=h.sk[Trees.L_PRESENCE],cr=h.sk[Trees.W_CAMP]; if(pr<=0&&cr<=0||h.dead||h.down) return; for(Unit o:units){ if(o.kind==2||o.dead||o.down||o.hp>=o.maxhp||dist2xz(o.x,o.z,h.x,h.z)>400f) continue; float a=0.005f*pr; if(cr>0&&o.lastDmgT>4f) a+=0.004f*cr; if(a>0) o.hp=Math.min(o.maxhp,o.hp+o.maxhp*a); } }
    public boolean stanceOk(int st){ Unit l=active; if(l==null) return st<3; if(st==3) return l.sk[Trees.S_COMPANY]>0; if(st==4) return l.sk[Trees.C_WALL]>0; return true; }
    public static final String[] STANCE_NAME={"Follow","Hold","Charge","Ambush","Shield Wall"};
    public int nextStance(int cur){ for(int i=1;i<=5;i++){ int n=(cur+i)%5; if(stanceOk(n)) return n; } return cur; }
    public int skillSpent(Unit h){ int s=0; for(int v:h.sk) s+=v; return s; }
    public int skillPoints(Unit h){ return Math.max(0,h.level-1+h.skBonus-skillSpent(h)); }
    public void awardSkillPoint(Unit h,String why){ if(h==null||h.kind!=0) return; h.skBonus++; say(h.name+" earns a skill point: "+why+"."); floatText(h.x,h.y+3f,h.z,"+1 skill point",0xffe080); }
    void awardAllSkill(String why){ for(Unit h:roster) if(!h.dead) awardSkillPoint(h,why); }
    public int treeSpent(Unit h,int tree){ int s=0; for(int i=0;i<Trees.PER;i++) s+=h.sk[tree*Trees.PER+i]; return s; }
    public String perkBlock(Unit h,int perk){ if(h==null||h.kind!=0) return "Heroes only"; if(perk<0||perk>=Trees.NP) return "?"; if(h.sk[perk]>=Trees.MAX[perk]) return "Maxed"; int tr=Trees.tree(perk),req=Trees.TIER_REQ[Trees.tier(perk)]; if(treeSpent(h,tr)<req) return "Needs "+req+" points in "+Trees.TREE[tr]; if(skillPoints(h)<=0) return "No skill points"; return null; }
    public boolean trainPerk(Unit h,int perk){ if(perkBlock(h,perk)!=null) return false; h.sk[perk]++; { float hf=h.maxhp>0?h.hp/h.maxhp:1f; h.maxhp=computeMaxHp(h); h.hp=Math.max(1f,h.maxhp*hf); } say(h.name+" learns "+Trees.NAME[perk]+(Trees.MAX[perk]>1?" (rank "+h.sk[perk]+")":"")+"."); snd(Sfx.LEVEL,h.x,h.z); fx(1,h.x,h.y,h.z,0,0,2.5f,0.8f,Trees.COL[Trees.tree(perk)]); return true; }
    public int respecSkillCost(Unit h){ return 60*h.level; }
    public boolean respecSkills(Unit h){ if(h==null||skillSpent(h)==0||gold<respecSkillCost(h)) return false; gold-=respecSkillCost(h); necro.revert(h); Arrays.fill(h.sk,0); { float hf=h.maxhp>0?h.hp/h.maxhp:1f; h.maxhp=computeMaxHp(h); h.hp=Math.max(1f,h.maxhp*hf); } if(h.team!=null&&h.team.stance>=3&&!stanceOk(h.team.stance)) h.team.stance=0; say(h.name+"'s skill trees are reset."); return true; }
    public boolean abilityUnlocked(Unit h,int i){ return h!=null&&h.kind==0&&h.sk[Trees.AB_PERK[i]]>0; }
    public int bribeCost(Unit h){ return 40*Math.max(1,h.level); }
    void treeKill(Unit kr,Unit t){ if(kr==null||kr.kind!=0) return; int so=kr.sk[Trees.N_SOUL]; if(so>0) kr.hp=Math.min(kr.maxhp,kr.hp+kr.maxhp*0.015f*so);
        int dr=kr.sk[Trees.N_DREAD]; if(dr>0) for(Unit o:units){ if(o==t||o.dead||o.kind!=2||o.boss||o.prey()||dist2xz(o.x,o.z,t.x,t.z)>64f) continue; o.pacT=Math.max(o.pacT,2f*dr); o.target=null; }
        int hv=kr.sk[Trees.N_HARVEST]; if(hv>0&&rng.nextFloat()<0.12f*hv) spawnRisen(kr,t.x,t.z,20f); }
    void spawnRisen(Unit owner,float x,float z,float life){ Unit s2=new Unit(); s2.kind=3; s2.cls=owner.cls; s2.level=owner.level; s2.name="Risen Dead"; s2.owner=owner; s2.x=x+rng.nextFloat()*2-1f; s2.z=z+rng.nextFloat()*2-1f; s2.y=world.height(s2.x,s2.z); s2.life=life*(1+owner.sk[Trees.N_LICH]); s2.speed=4.6f; s2.maxhp=computeMaxHp(s2)*1.4f; s2.hp=s2.maxhp; units.add(s2); fx(1,s2.x,s2.y+0.5f,s2.z,0,0,1.6f,0.7f,0x8040c0); }
    public boolean useAbility(Unit u,int i){ if(u==null||!abilityUnlocked(u,i)||u.abCd[i]>0||u.dead||u.down||u.stun>0) return false; boolean ok=false;
        switch(i){
            case 0: { for(Unit o:units){ if(o.dead||o.kind==2||o.team!=u.team) continue; o.smokeT=6f; fx(1,o.x,o.y+0.5f,o.z,0,0,2.2f,0.9f,0xb0b0c0); } for(Unit f:units){ if(f.kind!=2||f.dead||f.prey()||dist2xz(f.x,f.z,u.x,u.z)>22f*22f) continue; f.target=null; f.alert=0f; f.invT=0f; } floatText(u.x,u.y+2.8f,u.z,"VANISH",0xc0c0d0); snd(Sfx.BUFF,u.x,u.z); ok=true; break; }
            case 1: { List<Unit> l=enemiesWithin(u,9f,40); for(Unit e:l){ if(e.boss){ poiseHit(e,poiseMax(e)*0.5f); } else { e.staggerImm=0f; stagger(e); } } for(Unit o:units) if(o.kind!=2&&!o.dead&&dist2xz(o.x,o.z,u.x,u.z)<144f) o.warcry=Math.max(o.warcry,6f); fx(3,u.x,u.y,u.z,0,0,9f,0.5f,0xff8040); floatText(u.x,u.y+2.8f,u.z,"BATTLE CRY!",0xffa050); ok=true; break; }
            case 2: { for(Unit o:units){ if(o.kind==2||o.dead||o.down||dist2xz(o.x,o.z,u.x,u.z)>625f) continue; o.hp=Math.min(o.maxhp,o.hp+o.maxhp*0.25f); o.warcry=Math.max(o.warcry,8f); cleanse(o); floatText(o.x,o.y+2.4f,o.z,"+rally",0xffe060); } fx(2,u.x,u.y,u.z,0,0,12f,0.8f,0xffe060); snd(Sfx.HORN,u.x,u.z); ok=true; break; }
            case 3: { for(int k=0;k<3;k++){ Unit w=makeFoe(Defs.WOLF,Math.max(1,u.level),u.x+rng.nextFloat()*4-2f,u.z+rng.nextFloat()*4-2f); w.kind=3; w.owner=u; w.name="Wild Wolf"; w.boss=false; w.target=null; w.life=30f; w.team=null; w.home=null; w.maxhp=w.maxhp*1.3f; w.hp=w.maxhp; units.add(w); } fx(2,u.x,u.y,u.z,0,0,4f,0.8f,0x60c060); ok=true; break; }
            case 4: { int c=bribeCost(u); if(gold<c){ say("Bribing them takes "+c+" gold."); return false; } int n=0; for(Unit f:units){ if(f.kind!=2||f.dead||f.boss||f.prey()||dist2xz(f.x,f.z,u.x,u.z)>256f) continue; f.pacT=20f; f.target=null; n++; } if(n==0){ say("Nobody here to bribe."); return false; } gold-=c; deed(-0.5f,"Bribed hostile foes"); floatText(u.x,u.y+2.8f,u.z,"-"+c+"g",0xffd040); ok=true; break; }
            case 5: { u.surgeT=8f; u.sk1=0f; u.sk2=0f; fx(2,u.x,u.y,u.z,0,0,3f,0.8f,0x80c0ff); floatText(u.x,u.y+2.8f,u.z,"ARCANE SURGE",0x90c8ff); ok=true; break; }
            case 6: { Unit tg=nearestHostile(u,24f); if(tg==null){ say("No target in sight."); return false; } float D=atkDamage(u)*1.6f; for(Unit e:new ArrayList<>(units)){ if(e.kind!=2||e.dead||e.prey()||dist2xz(e.x,e.z,tg.x,tg.z)>36f) continue; hurt(u,e,D,0xe0d0a0,false); if(!e.dead) applyStatus(u,e,ST_BLEED,D); } for(int k=0;k<4;k++) fx(1,tg.x+rng.nextFloat()*8-4f,tg.y+0.3f,tg.z+rng.nextFloat()*8-4f,0,0,2f,0.6f,0xe0d0a0); floatText(u.x,u.y+2.8f,u.z,"RAIN OF ARROWS",0xe0d0a0); ok=true; break; }
            case 7: { mods.put("fortify",180f); floatText(u.x,u.y+2.8f,u.z,"FORTIFY",0xa0b0c0); say("Your settlements brace for war (+50% defence, 3 min)."); ok=true; break; }
            case 8: { for(int k=0;k<2;k++){ Unit b=makeFoe(Defs.BULL,Math.max(1,u.level),u.x+rng.nextFloat()*4-2f,u.z+rng.nextFloat()*4-2f); b.kind=3; b.owner=u; b.name="Stampeding Bull"; b.boss=false; b.target=null; b.life=25f; b.team=null; b.home=null; b.maxhp*=1.5f; b.hp=b.maxhp; units.add(b); } fx(2,u.x,u.y,u.z,0,0,4f,0.8f,0xc08050); ok=true; break; }
            case 9: { int n=0; for(Unit h2:roster){ if(h2.down&&!h2.dead){ h2.down=false; h2.reviveT=0f; h2.hp=h2.maxhp*0.4f; n++; floatText(h2.x,h2.y+2.8f,h2.z,"RISEN",0xfff0a0); } } for(Unit o:units){ if(o.kind==2||o.dead||o.down||dist2xz(o.x,o.z,u.x,u.z)>900f) continue; o.hp=Math.min(o.maxhp,o.hp+o.maxhp*0.3f); cleanse(o); } fx(2,u.x,u.y,u.z,0,0,14f,1.0f,0xfff0a0); deed(0.5f,"Called down a miracle"); ok=true; break; }
            case 10: { for(int k=0;k<5;k++) spawnRisen(u,u.x,u.z,30f); deed(-0.3f,"Raised the dead"); floatText(u.x,u.y+2.8f,u.z,"RISE!",0xb070e0); ok=true; break; }
            case 12: { if(!beasts.tame(u)) return false; ok=true; break; }
            case 13: { beasts.roar(u); ok=true; break; }
            case 14: { if(!necro.raiseThrall(u)) return false; ok=true; break; }
            case 15: { if(!necro.corpseBurst(u)) return false; ok=true; break; }
            case 16: { if(!necro.massRaise(u)) return false; ok=true; break; }
            case 17: { if(!necro.rip(u)) return false; ok=true; break; }
            case 18: { if(!necro.shift(u)) return false; ok=true; break; }
            case 19: { if(!necro.surge(u)) return false; ok=true; break; }
            default: { int n=0,tot=0; for(Unit f:new ArrayList<>(units)){ if(f.kind!=2||f.dead||f.boss||f.prey()||dist2xz(f.x,f.z,u.x,u.z)>100f) continue; int gg=10+f.level*4; tot+=gg; n++; f.target=u; f.stun=Math.max(f.stun,0.6f); } if(n==0){ say("Nobody to rob here."); return false; } gold+=tot; deed(-0.4f,"Plundered foes mid-fight"); floatText(u.x,u.y+2.8f,u.z,"+"+tot+"g HEIST",0xffd040); ok=true; }
        }
        if(ok){ u.abCd[i]=Trees.AB_CD[i]*(1f-0.03f*u.sk[Trees.M_FOCUS]); say(u.name+" uses "+Trees.NAME[Trees.AB_PERK[i]]+"."); }
        return ok; }
    // ---------- stealth ----------
    float sneakMul(Unit foe,Unit o){ if(!o.sneak) return 1f; float m=(o.mv>0f?0.5f:0.3f)*(1f-silentOf(o)); float ang=Math.abs(angDiff((float)Math.atan2(o.x-foe.x,o.z-foe.z),foe.face)); if(ang>1.6f) m*=0.4f; return m; }
    /** Returns true when the foe has fully noticed a sneaking hero; otherwise builds suspicion. */
    boolean noticeTick(Unit u,Unit c,float aggro,float dt){ float lim=aggro*weather.detectMul()*folk.legacy.mul("detect")*Terrain.STEALTH[c.terr]*sneakMul(u,c); float d=(float)Math.sqrt(dist2xz(u.x,u.z,c.x,c.z)); float near=Math.max(0f,1f-d/Math.max(1f,lim));
        float before=u.alert; u.alert+=dt*(1.0f+2.5f*near)*Math.max(0.2f,1f-c.am[Aug.A_SUSP]); if(u.alert>=1f){ u.alert=1f; floatText(u.x,u.y+3.2f,u.z,"!",0xff4030); for(Unit o:units){ if(o==u||o.dead||o.kind!=2||o.prey()||o.target!=null) continue; if(dist2xz(o.x,o.z,u.x,u.z)<100f) o.alert=Math.min(0.95f,o.alert+0.5f); } return true; }
        if(before<0.35f&&u.alert>=0.35f) floatText(u.x,u.y+3.2f,u.z,"?",0xffe060); return false; }
    void stealthNoise(Unit src,Unit t,boolean unaware0){ if(src==null||src==t||t.kind!=2||src.kind==2||t.prey()) return;
        boolean silent=unaware0&&src.sneak&&!t.boss&&t.hp<=0; if(!silent&&unaware0&&src.sneak&&src.am[Aug.A_QUIETKILL]>0&&rng.nextFloat()<src.am[Aug.A_QUIETKILL]) silent=true;
        if(silent){ if(t.hp<=0) floatText(t.x,t.y+2.8f,t.z,"silent",0xb0a0d0); return; }
        float r2=src.sneak?100f:225f; for(Unit o:units){ if(o==t||o.dead||o.kind!=2||o.prey()||o.target!=null) continue; if(dist2xz(o.x,o.z,t.x,t.z)<r2){ o.alert=Math.min(0.9f,o.alert+0.3f); o.invX=src.x; o.invZ=src.z; o.invT=5f; } } }
    public boolean tossStone(){ Unit a=active; if(a==null||!a.sneak||tossCd>0) return false; tossCd=Math.max(0.5f,3f-0.8f*a.sk[Trees.S_DISTRACT]); float d=9f,lx=a.x,lz=a.z; for(;d>=1f;d-=2f){ lx=a.x+(float)Math.sin(a.face)*d; lz=a.z+(float)Math.cos(a.face)*d; if(world.walkable(lx,lz)) break; }
        fx(1,lx,world.height(lx,lz),lz,0,0,1.2f,0.4f,0xd0d0d0); floatText(lx,world.height(lx,lz)+0.8f,lz,"clink",0xd0d0d0); snd(Sfx.COIN,lx,lz);
        for(Unit o:units){ if(o.kind!=2||o.dead||o.prey()||o.target!=null) continue; if(dist2xz(o.x,o.z,lx,lz)<(14f+3f*a.sk[Trees.S_DISTRACT])*(14f+3f*a.sk[Trees.S_DISTRACT])){ o.invX=lx; o.invZ=lz; o.invT=7f; o.alert=Math.min(0.5f,o.alert+0.2f); } } return true; }
    public void toggleSneak(){ if(active==null) return; if(!sneakIn&&(active.riding||active.down)) return; sneakIn=!sneakIn; say(sneakIn?"You creep forward. Ambush foes who haven't noticed you; strike from behind for a kill.":"You stop sneaking."); }
    // ---------- combat 2.0: statuses, poise, combos, rolls, telegraphed heavies ----------
    public static final int ST_BURN=0,ST_CHILL=1,ST_BLEED=2,ST_SHOCK=3,ST_SUNDER=4,ST_POISON=5;
    public static final String[] SE_NAME={"Burn","Chill","Bleed","Shock","Sunder","Poison"};
    public static final String[] ST_TAG={"BRN","CHL","BLD","SHK","SDR","PSN"};
    static final int[] ST_COL={0xff7030,0x80d0ff,0xd02030,0xe8e060,0xc0a060,0x60c040};
    static final float[] POISE_W={1f,1.2f,1.7f,0.9f,0.5f,0.6f,0.7f};
    static final float HEAVY_R=3.4f;
    Unit ridHit; float hitHeavy=1f,comboHeavy=1f; boolean lastFin,chainRec; public float shake,atkBuf;
    boolean immuneTo(Unit t,int st){ if(t.kind!=2) return false; int c=t.cls; if((c==Defs.SKELETON||c==Defs.WRAITH||c==Defs.GOLEM)&&(st==ST_BLEED||st==ST_POISON)) return true; if((c==Defs.GOLEM||c==Defs.WRAITH)&&st==ST_CHILL) return true; if(c==Defs.WYVERN&&st==ST_BURN) return true; return false; }
    public boolean applyStatus(Unit src,Unit t,int st,float pw){
        if(t==null||t.dead||t.down||pw<=0) return false;
        if(t.kind!=2&&(st==ST_BURN||st==ST_CHILL)) pw*=folk.legacy.mul("chill"); if(weather.wet()){ if(st==ST_BURN) pw*=0.5f; else if(st==ST_SHOCK) pw*=1.4f; else if(st==ST_CHILL) pw*=1.15f; }
        else if(weather.snow()){ if(st==ST_BURN) pw*=0.8f; else if(st==ST_CHILL) pw*=1.3f; }
        if(immuneTo(t,st)){ if(t.stMsgT<=0){ t.stMsgT=1.5f; floatText(t.x,t.y+2.9f,t.z,"immune",0xa0a0a0); } return false; }
        boolean fresh=false;
        switch(st){
            case ST_BURN: { fresh=t.burnT<=0; float dps=pw*0.22f*(t.kind==2&&t.cls==Defs.TROLL?1.5f:1f)*(1f+0.25f*(src!=null?src.sk[Trees.M_PYRO]:0)); t.burnT=Math.max(t.burnT,4f); t.burnDps=fresh?dps:Math.max(t.burnDps,dps); if(t.slowT>0){ t.slowT=0; floatText(t.x,t.y+3.2f,t.z,"steam",0xd0d0d0); } break; }
            case ST_CHILL: { fresh=t.slowT<=0; t.slowT=Math.max(t.slowT,3.5f+0.75f*(src!=null?src.sk[Trees.M_FROST]:0)); if(t.burnT>0){ t.burnT=0; floatText(t.x,t.y+3.2f,t.z,"doused",0xd0d0d0); } break; }
            case ST_BLEED: { fresh=t.bleedT<=0; if(t.bleedStk<5) t.bleedStk++; t.bleedT=5f; t.bleedPw=Math.max(t.bleedPw,pw); break; }
            case ST_SHOCK: { fresh=t.shockT<=0; t.shockT=4.5f; if(!chainRec&&rng.nextFloat()<0.5f){ chainRec=true; try{ Unit best=null; float bd=49f; for(Unit o:units){ if(o==t||o.dead||o.down||(o.kind==2)!=(t.kind==2)||o.prey()) continue; float d2=dist2xz(o.x,o.z,t.x,t.z); if(d2<bd){ bd=d2; best=o; } } if(best!=null){ hurt(src,best,pw*0.5f,0xe8e060,false); fx(4,t.x,t.y+1.5f,t.z,best.x,best.z,0.2f,0.3f,0xe8e060); } } finally { chainRec=false; } } break; }
            case ST_SUNDER: { fresh=t.sunderT<=0; t.sunderT=6f; break; }
            default: { fresh=t.poison<=0; t.poison=Math.max(t.poison,5f); t.poisonDps=Math.max(t.poisonDps,pw*0.2f); break; }
        }
        float wr=(t.kind==0?0.12f*t.sk[Trees.M_WARD]:0f)+(t.kind!=2?0.2f*lrk(t,Trees.P_PURIFY):0f); if(wr>0){ float wf=Math.max(0.1f,1f-wr); switch(st){ case ST_BURN: t.burnT*=wf; break; case ST_CHILL: t.slowT*=wf; break; case ST_BLEED: t.bleedT*=wf; break; case ST_SHOCK: t.shockT*=wf; break; case ST_SUNDER: t.sunderT*=wf; break; default: t.poison*=wf; } }
        if(fresh) floatText(t.x,t.y+2.9f,t.z,SE_NAME[st],ST_COL[st]);
        return true; }
    public void cleanse(Unit o){ if(o==null) return; o.burnT=0; o.slowT=0; o.bleedT=0; o.bleedStk=0; o.shockT=0; o.sunderT=0; o.poison=0; }
    public String statusTag(Unit u){ if(u==null) return null; String r=""; if(u.kind==2&&u.target==null&&u.alert>0.05f&&!u.prey()) r+=" ?"+(int)(u.alert*100)+"%"; if(u.burnT>0) r+=" "+ST_TAG[0]; if(u.slowT>0) r+=" "+ST_TAG[1]; if(u.bleedT>0) r+=" "+ST_TAG[2]+(u.bleedStk>1?"x"+u.bleedStk:""); if(u.shockT>0) r+=" "+ST_TAG[3]; if(u.sunderT>0) r+=" "+ST_TAG[4]; if(u.poison>0) r+=" "+ST_TAG[5]; if(u.brokenT>0) r+=" BROKEN"; return r.length()==0?null:r.substring(1); }
    public String statusLine(Unit u){ String r=""; if(u==null) return r; if(u.sneak) r+=" · Sneaking"; if(u.burnT>0) r+=" · Burn"; if(u.slowT>0) r+=" · Chill"; if(u.bleedT>0) r+=" · Bleed"+(u.bleedStk>1?" x"+u.bleedStk:""); if(u.shockT>0) r+=" · Shock"; if(u.sunderT>0) r+=" · Sunder"; if(u.poison>0) r+=" · Poison"; return r.length()==0?"":r.substring(3); }
    float poiseMax(Unit u){ float m=u.maxhp*(u.kind==2?(u.boss?0.7f:0.5f):0.4f)*(1f+0.12f*u.sk[Trees.C_POISE]); if(u.kind==2&&bigFoe0(u)) m*=1.4f; return Math.max(18f,m); }
    public float poiseFrac(Unit u){ if(!u.poiseOn) return 1f; return Math.max(0f,Math.min(1f,u.poise/poiseMax(u))); }
    boolean bigFoe0(Unit u){ int c=u.cls; return c==Defs.TROLL||c==Defs.GOLEM||c==Defs.BEAR||c==Defs.WARLORD; }
    boolean bigFoe(Unit u){ return u.kind==2&&(u.boss||bigFoe0(u)||u.cls==Defs.ORC); }
    void poiseHit(Unit t,float amt){ if(t.dead||t.down||t.staggerImm>0||t.stun>0||t.prey()) return; if(!t.poiseOn){ t.poiseOn=true; t.poise=poiseMax(t); } t.poise-=amt; t.poiseT=3f; if(t.poise<=0) stagger(t); }
    void stagger(Unit t){ float dur=t.boss?0.7f:t.kind==2?1.2f:0.8f; t.stun=Math.max(t.stun,dur); t.windT=0; t.brokenT=dur+0.3f; t.staggerImm=dur+(t.kind==2?4f:6f); t.poise=poiseMax(t); t.poiseT=0; floatText(t.x,t.y+3.1f,t.z,t.kind==2?"STAGGER!":"staggered",0xffd040); fx(3,t.x,t.y+1f,t.z,0,0,2f,0.25f,0xffd040); }
    float combatHit(Unit src,Unit t,float dmg,boolean crit){
        float hv=hitHeavy; hitHeavy=1f; if(src==null||t.prey()) return dmg;
        Item w=src.kind==0?src.gear[0]:null; boolean blunt=w!=null&&w.wtype==2;
        if(t.slowT>0&&(crit||hv>=1.5f||blunt)){ dmg*=1.5f+0.25f*src.sk[Trees.M_FROST]; t.slowT=0; hv*=1.5f; floatText(t.x,t.y+3.2f,t.z,"SHATTER!",0x80d0ff); fx(3,t.x,t.y+1f,t.z,0,0,2.5f,0.3f,0x80d0ff); }
        if(t.kind==2&&t.cls==Defs.SKELETON&&blunt) dmg*=1.25f;
        if(t.kind==2&&t.cls==Defs.GUARD_UNIT&&hv<1.5f&&frontal(t,src)){ dmg*=0.5f; if(t.stMsgT<=0){ t.stMsgT=0.8f; floatText(t.x,t.y+2.6f,t.z,"shield",0xc0d0ff); } }
        float wh=1f; if(src.kind==0&&w!=null) wh=POISE_W[Math.max(0,Math.min(6,w.wtype))]; else if(src.kind==2&&bigFoe0(src)) wh=1.3f;
        poiseHit(t,dmg*wh*hv); return dmg; }
    void combatProc(Unit src,Unit t,float dmg){
        if(src==null||src==t||t.dead||t.down||t.hp<=0||src.kind!=2||t.kind==2) return; if(rng.nextFloat()>=(src.boss?0.25f:0.14f)) return;
        int c=src.cls,st=-1; if(c==Defs.WRAITH) st=ST_CHILL; else if(c==Defs.DMAGE||c==Defs.WYVERN) st=ST_BURN; else if(c==Defs.SPIDER||c==Defs.WASP||c==Defs.RAT) st=ST_POISON;
        else if(c==Defs.BANDIT||c==Defs.WOLF||c==Defs.BEAR||c==Defs.GOBLIN||c==Defs.FOX||c==Defs.SKELETON||c==Defs.BARCHER) st=ST_BLEED; else if(c==Defs.ORC||c==Defs.TROLL||c==Defs.GOLEM||c==Defs.WARLORD) st=ST_SUNDER;
        if(st>=0) applyStatus(src,t,st,dmg*1.5f); }
    float comboAttack(Unit u,Unit t,float D){ lastFin=false; comboHeavy=1f; if(u.kind!=0) return D;
        if(u.sneak&&t.kind==2&&t.target==null&&!t.prey()){ if(u==active){ creed.onDishonour("Struck from the shadows"); faith.onSneak(); } boolean rear=!frontal(t,u); float m=(t.boss?1.5f:rear?3.5f:2f)+u.am[Aug.A_AMBUSH]+0.3f*u.sk[Trees.S_CUT]; D*=m; if(rear&&u.sk[Trees.S_ASSASSIN]>0&&!t.boss&&!bigFoe0(t)&&t.level<=u.level+2){ D=Math.max(D,t.hp*1.5f+10f); floatText(t.x,t.y+3.6f,t.z,"EXECUTE",0xff4060); u.rollCd=0f; tossCd=0f; } ambushes++; floatText(t.x,t.y+3.2f,t.z,rear&&!t.boss?"ASSASSINATE":"AMBUSH",0xc0a0ff); fx(1,t.x,t.y+1f,t.z,0,0,1.6f,0.3f,0x9060d0); int fg=(int)(u.am[Aug.A_FILCH]*(3+t.level*1.5f)); if(fg>0){ gold+=fg; floatText(t.x,t.y+2.6f,t.z,"+"+fg+"g",0xffd040); } }
        if(u.counterT>0){ u.counterT=0; D*=1.5f; comboHeavy=1.6f; floatText(u.x,u.y+3f,u.z,"COUNTER!",0xffe080); }
        u.combo=u.comboT>0?u.combo+1:1; u.comboT=1.9f; if(u==active&&u.combo>=2) shake=Math.max(shake,0.06f);
        if(u.combo>=(u.sk[Trees.C_COMBO]>=2?2:3)){ u.combo=0; u.comboT=0; lastFin=true; boolean melee=u.style()==0; D*=(melee?1.6f:1.3f)*(1f+0.15f*u.sk[Trees.C_COMBO]); comboHeavy=Math.max(comboHeavy,2f); u.finT=0.45f; shake=Math.max(shake,u==active?0.28f:0.1f); floatText(t.x,t.y+3f,t.z,"FINISHER",0xffa040); if(melee&&!t.boss&&!bigFoe0(t)){ float dx=t.x-u.x,dz=t.z-u.z,L=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f; float nx=t.x+dx/L*2.2f,nz=t.z+dz/L*2.2f; if(world.walkable(nx,nz)){ t.x=nx; t.z=nz; } } }
        return D; }
    void weaponProc(Unit u,Unit t,float D,boolean fin){ if(u.kind!=0||t==null||t.dead||t.hp<=0) return; Item w=u.gear[0]; if(w==null) return; if(rng.nextFloat()>=(fin?1f:(u.sk[Trees.M_MASTERY]>0?0.25f:0.14f))) return;
        switch(w.wtype){ case 0: case 3: applyStatus(u,t,ST_BLEED,D); break; case 1: applyStatus(u,t,ST_SUNDER,D); break; case 2: if(fin) applyStatus(u,t,ST_SUNDER,D); break; case 4: applyStatus(u,t,ST_BLEED,D); if(fin) applyStatus(u,t,ST_BLEED,D); break; case 6: { int r=rng.nextInt(3); applyStatus(u,t,r==0?ST_BURN:r==1?ST_CHILL:ST_SHOCK,D); break; } default: break; } }
    void combatTick(Unit u,float dt){
        if(u.kind<=1) lore.tick(u,dt); else if(u.kind==2) lore.foeTick(u,dt);
        if(u==active){ boolean want=blockHeldIn&&!command&&u.stun<=0&&!u.down&&!u.riding&&u.windT<=0; if(want&&!u.blockHeld) u.blockT=0f; u.blockHeld=want; } else if(u.kind==0&&u.blockHeld) u.blockHeld=false; if(u.blockHeld) u.blockT+=dt; else u.blockT=0f;
        if(u==active&&tossCd>0) tossCd-=dt; if(u.smokeT>0) u.smokeT-=dt; for(int ai=0;ai<Trees.NAB;ai++) if(u.abCd[ai]>0) u.abCd[ai]-=dt; if(u.surgeT>0){ u.surgeT-=dt; u.sk1=0f; u.sk2=0f; }
        if(u.kind==0){ u.treeT-=dt; if(u.treeT<=0){ u.treeT=1f; treeAura(u); } if(u.blockHeld&&u.sk[Trees.C_WALL]>0) for(Unit o:units){ if(o==u||o.dead||o.down||o.kind==2||dist2xz(o.x,o.z,u.x,u.z)>49f) continue; o.guard=Math.max(o.guard,0.6f); } }
        if(u==active){ boolean sn=sneakIn&&!command&&!u.riding&&!u.down&&u.stun<=0; if(!sn&&sneakIn&&(u.riding||u.down)) sneakIn=false; u.sneak=sn; } else if(u.kind!=2&&active!=null&&u.team==active.team) u.sneak=active.sneak||(u.team.stance==3&&stanceOk(3));
        if(u.comboT>0){ u.comboT-=dt; if(u.comboT<=0) u.combo=0; }
        rollTick(u,dt); chargeTick(u,dt); if(u.skT>0) u.skT-=dt; if(u.celT>0) u.celT-=dt; if(u.enterT>0) u.enterT-=dt; if(u.exitT>0) u.exitT-=dt; if(u.recT>0) u.recT-=dt; if(u.actT>0) u.actT-=dt; if(u.drinkT>0) u.drinkT-=dt; if(u.finT>0) u.finT-=dt; if(u.lungeT>0){ u.lungeT-=dt; float ls=7.5f*dt; float lx=u.x+u.lungeX*ls,lz=u.z+u.lungeZ*ls; if(canGo(u,lx,lz)){ float[] lp={lx,lz}; world.collide(lp,u.radius()); u.x=lp[0]; u.z=lp[1]; } }
        if(u.kind!=2&&!u.swim&&!u.riding&&u.mv>6.5f&&u.chgT<=0f&&u.rollT<=0f){ u.dustT-=dt; if(u.dustT<=0f){ u.dustT=0.17f; fx(1,u.x,u.y+0.08f,u.z,0f,0f,0.45f,0.35f,0xb8a888); } } if(u.rollCd>0) u.rollCd-=dt; if(u.iframe>0) u.iframe-=dt; if(u.counterT>0) u.counterT-=dt; if(u.staggerImm>0) u.staggerImm-=dt; if(u.brokenT>0) u.brokenT-=dt; if(u.stMsgT>0) u.stMsgT-=dt; if(u.heavyCd>0) u.heavyCd-=dt;
        if(u.shockT>0) u.shockT-=dt; if(u.sunderT>0) u.sunderT-=dt; if(u.stun>0) u.windT=0;
        if(u.poiseOn){ u.poiseT-=dt; float pm=poiseMax(u); if(u.poiseT<=0&&u.poise<pm) u.poise=Math.min(pm,u.poise+pm*0.25f*dt); }
        if(u.bleedT>0){ u.bleedT-=dt; u.bleedAcc+=u.bleedPw*0.10f*u.bleedStk*dt; if(u.bleedAcc>=1f){ float d=u.bleedAcc; u.bleedAcc=0; hurt(null,u,d,0xd02030,false); if(u.dead) return; } if(u.bleedT<=0){ u.bleedStk=0; u.bleedPw=0; } }
        u.stFxT-=dt; if(u.stFxT<=0){ u.stFxT=0.5f; if(active!=null&&dist2xz(u.x,u.z,active.x,active.z)<1600f){ int col=-1; if(u.burnT>0) col=ST_COL[0]; else if(u.slowT>0) col=ST_COL[1]; else if(u.bleedT>0) col=ST_COL[2]; else if(u.shockT>0) col=ST_COL[3]; else if(u.sunderT>0) col=ST_COL[4]; if(col>=0) fx(1,u.x+rng.nextFloat()-0.5f,u.y+0.5f+rng.nextFloat()*1.6f,u.z+rng.nextFloat()-0.5f,0,0,0.7f,0.6f,col); } } }
    void startHeavy(Unit u,Unit t){ u.windT=u.boss?0.95f:0.8f; u.windX=t.x; u.windZ=t.z; u.heavyCd=6f+rng.nextFloat()*5f; u.atkCd=0.5f; u.stFx2=0f; floatText(u.x,u.y+3.3f,u.z,"!!",0xff4030); }
    public static final String[] ART_NAME={"Dash Strike","Cleave","Ground Slam","Impale","Flurry","Power Shot","Arcane Nova"};
    public static final float[] ART_CD={7f,8f,10f,7f,6f,8f,12f};
    public static final String[] ART_BLURB={"Lunge 4 m and cut the first foe for x1.8. Bleeds.","Sweep everything in front of you, x1.3, and sunder armour.","Smash the ground: 4.5 m, x1.4, heavy stagger and knockback.","Run a foe through along a 7 m line, x1.6 each. Bleeds.","Three fast stabs; x2.2 total, double from behind or on unaware foes.","A piercing shot: x2.6 to one foe, bleeds and punches through.","Blast everything within 6 m with a random element."};
    public float artCdOf(Unit u){ return u.gear[0]==null?0f:ART_CD[Math.max(0,Math.min(6,u.gear[0].wtype))]*Math.max(0.4f,1f-0.08f*u.sk[Trees.C_MASTERY]-(u.sk[Trees.M_FOCUS]>0?0.04f*u.sk[Trees.M_FOCUS]:0f)); }
    public boolean weaponArt(Unit u){
        if(u==null||u.dead||u.down||u.stun>0||u.artCd>0||u.windT>0||u.riding||u.blockHeld||u.gear[0]==null||u.kind!=0) return false;
        int wt=Math.max(0,Math.min(6,u.gear[0].wtype)); float D=atkDamage(u); float fx0=(float)Math.sin(u.face),fz0=(float)Math.cos(u.face); int hit=0; u.sneak=false; if(u==active) sneakIn=false;
        ArrayList<Unit> tg=new ArrayList<>(); float reach=wt==3?7f:wt==5?24f:wt==6?6f:wt==2?4.5f:wt==1?3.6f:wt==4?2.6f:4.5f;
        for(Unit o:units){ if(o.dead||o.kind!=2||(o.prey()&&!huntsPrey(u))) continue; float dx=o.x-u.x,dz=o.z-u.z,d=(float)Math.sqrt(dx*dx+dz*dz); float al=dx*fx0+dz*fz0, lat=Math.abs(dx*fz0-dz*fx0);
            boolean in; switch(wt){ case 1: in=d<=reach+o.radius()&&al>-0.5f&&Math.abs(angDiff((float)Math.atan2(dx,dz),u.face))<1.1f; break; case 2: case 6: in=d<=reach+o.radius(); break; case 3: in=al>0&&al<=reach&&lat<1.3f+o.radius(); break; case 5: in=al>0&&al<=reach&&lat<1.4f+o.radius(); break; default: in=d<=reach+o.radius()&&al>-0.3f&&lat<2.2f+o.radius(); }
            if(in) tg.add(o); }
        if(tg.isEmpty()) return false;
        Unit first=tg.get(0); for(Unit o:tg) if(dist2xz(o.x,o.z,u.x,u.z)<dist2xz(first.x,first.z,u.x,u.z)) first=o;
        u.artCd=artCdOf(u); u.atkCd=Math.max(u.atkCd,0.6f); u.attackAnim=0.4f; u.artAnim=0.45f; floatText(u.x,u.y+3.2f,u.z,ART_NAME[wt],0xffe080);
        switch(wt){
            case 0: { float dx=first.x-u.x,dz=first.z-u.z,L=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f; float mv=Math.max(0f,Math.min(4f,L-1.2f)); float nx=u.x+dx/L*mv,nz=u.z+dz/L*mv; if(world.walkable(nx,nz)){ u.x=nx; u.z=nz; u.y=world.height(nx,nz); if(u.team!=null&&u==active){ u.team.x=nx; u.team.z=nz; } } u.iframe=Math.max(u.iframe,0.25f); fx(1,u.x,u.y+1f,u.z,0,0,2f,0.25f,0xe0e8ff); hitHeavy=1.6f; hurt(u,first,D*1.8f,0xffffff,false); hit++; if(!first.dead) applyStatus(u,first,ST_BLEED,D*1.8f); break; }
            case 1: for(Unit o:tg){ hitHeavy=1.4f; hurt(u,o,D*1.3f,0xffd0a0,false); hit++; if(!o.dead) applyStatus(u,o,ST_SUNDER,D); } fx(3,u.x+fx0*1.5f,u.y+1f,u.z+fz0*1.5f,0,0,3.6f,0.3f,0xffd0a0); break;
            case 2: for(Unit o:tg){ hitHeavy=3f; hurt(u,o,D*1.4f,0xff9040,false); hit++; if(!o.dead) knock(u,o,1.8f); } fx(3,u.x,u.y+0.3f,u.z,0,0,4.5f,0.4f,0xff9040); break;
            case 3: for(Unit o:tg){ hitHeavy=1.2f; hurt(u,o,D*1.6f,0xd0e0ff,false); hit++; if(!o.dead) applyStatus(u,o,ST_BLEED,D*1.6f); } break;
            case 4: { boolean rear=!frontal(first,u)||(first.target==null); float each=D*(rear?4.4f:2.2f)/3f; for(int i=0;i<3;i++){ if(first.dead) break; hitHeavy=0.8f; hurt(u,first,each,0xe0e0e0,false); hit++; } if(!first.dead) applyStatus(u,first,ST_BLEED,D*2f); break; }
            case 5: { hitHeavy=1.5f; hurt(u,first,D*2.6f,0xd8c090,true); hit++; if(!first.dead) applyStatus(u,first,ST_BLEED,D*2.6f); for(Unit o:tg) if(o!=first&&!o.dead&&hit<3){ hurt(u,o,D*1.3f,0xd8c090,false); hit++; } break; }
            default: { int r=rng.nextInt(3); for(Unit o:tg){ hurt(u,o,D*1.5f,0xc080ff,false); hit++; if(!o.dead) applyStatus(u,o,r==0?ST_BURN:r==1?ST_CHILL:ST_SHOCK,D*1.5f); } fx(3,u.x,u.y+1f,u.z,0,0,6f,0.45f,0xc080ff); }
        }
        hitHeavy=1f; snd(Sfx.CRIT,u.x,u.z); return true; }
    void knock(Unit from,Unit t,float f){ if(t==null||t.dead||t.boss||t.riding) return; float dx=t.x-from.x,dz=t.z-from.z,d=(float)Math.sqrt(dx*dx+dz*dz); if(d<0.01f){ dx=1; dz=0; d=1; } float nx=t.x+dx/d*f,nz=t.z+dz/d*f; if(world.walkable(nx,nz)){ t.x=nx; t.z=nz; t.y=world.height(nx,nz); } }
    void moraleCheck(Unit t,Unit src){ if(t.kind!=2||t.boss||t.routed||t.prey()||t.cls>=23||t.cls==Defs.SKELETON||t.cls==Defs.WRAITH||t.cls==Defs.GOLEM||t.cls==Defs.GUARD_UNIT) return; if(t.hp>=t.maxhp*0.18f||rng.nextFloat()>0.6f) return; t.routed=true; t.fleeT=4f+rng.nextFloat()*2f; t.windT=0; floatText(t.x,t.y+3f,t.z,"flees!",0xc0c0ff); }
    void rout(Unit t){ if(t.kind!=2||!(t.boss||t.cls==Defs.WARLORD)) return; int n=0; for(Unit o:units){ if(o==t||o.dead||o.kind!=2||o.prey()||o.boss||o.routed||o.cls>=23||o.cls==Defs.SKELETON||o.cls==Defs.WRAITH||o.cls==Defs.GOLEM||dist2xz(o.x,o.z,t.x,t.z)>400f) continue; o.routed=true; o.fleeT=5f; o.windT=0; n++; } if(n>0) floatText(t.x,t.y+3.4f,t.z,"ROUT!",0xffd040); }
    void heavyTick(Unit u,float dt){ u.windT-=dt; u.face=(float)Math.atan2(u.windX-u.x,u.windZ-u.z); u.stFx2-=dt; float gy=world.height(u.windX,u.windZ);
        if(u.stFx2<=0){ u.stFx2=0.15f; fx(1,u.windX,gy,u.windZ,0,0,HEAVY_R,0.18f,0xff3020); }
        if(u.windT<=0){ float D=atkDamage(u)*1.9f; for(Unit a:new ArrayList<>(units)){ if(a.dead||a.down||a.kind==2||dist2xz(a.x,a.z,u.windX,u.windZ)>HEAVY_R*HEAVY_R) continue; hitHeavy=3f; hurt(u,a,D,0xff6030,false); hitHeavy=1f; if(!a.dead&&!a.down) knock(u,a,a.kind==0&&a.blockHeld?1.2f:2.6f); if(u.boss||u.cls==Defs.TROLL||u.cls==Defs.GOLEM) applyStatus(u,a,ST_SUNDER,D); }
            fx(3,u.windX,gy,u.windZ,0,0,HEAVY_R,0.4f,0xff6030); u.atkCd=1.6f; } }
    boolean frontal(Unit t,Unit src){ float ang=(float)Math.atan2(src.x-t.x,src.z-t.z); return Math.abs(angDiff(ang,t.face))<1.0f; }
    public boolean roll(Unit u){ if(u==null||u.dead||u.down||u.stun>0||u.rollCd>0||u.riding||u.windT>0||u.blockHeld) return false;
        float fx0=-(float)Math.sin(camYaw),fz0=-(float)Math.cos(camYaw),rx=(float)Math.cos(camYaw),rz=-(float)Math.sin(camYaw);
        float mx=fx0*inZ+rx*inX,mz=fz0*inZ+rz*inX; float m=(float)Math.sqrt(mx*mx+mz*mz); if(m<0.12f){ mx=(float)Math.sin(u.face); mz=(float)Math.cos(u.face); m=1f; } mx/=m; mz/=m;
        return rollDir(u,mx,mz); }
    public static final float ROLL_TIME=0.42f,ROLL_SPEED=14f;
    boolean rollDir(Unit u,float mx,float mz){
        u.rollT=ROLL_TIME; u.rollX=mx; u.rollZ=mz; u.face=(float)Math.atan2(mx,mz); u.iframe=0.45f; u.rollCd=2.2f; snd(Sfx.SWING,u.x,u.z); fx(1,u.x,u.y+0.2f,u.z,0,0,1.0f,0.4f,u.swim?0xb0d8ff:0xd0d0d0); return true; }
    /** advance a roll in progress: a quick tumbling dash */
    static final float SK_TIME=0.55f,CHG_TIME=0.4f,CHG_SPEED=19f;
    /** the Charge skill is a real dash now: it carries the hero forward and bowls over whatever it passes through */
    void chargeTick(Unit u,float dt){ if(u.chgT<=0f) return; u.chgT-=dt; float sp=CHG_SPEED*dt; float nx=u.x+u.chgX*sp,nz=u.z+u.chgZ*sp; if(canGo(u,nx,nz)){ float[] pos={nx,nz}; world.collide(pos,u.radius()); u.x=pos[0]; u.z=pos[1]; } else u.chgT=Math.min(u.chgT,0.05f);
        u.mv=19f; u.iframe=Math.max(u.iframe,0.1f); u.face=(float)Math.atan2(u.chgX,u.chgZ); if(u.chgHit==null) u.chgHit=new java.util.HashSet<>();
        float D=atkDamage(u); for(Unit e:new ArrayList<>(units)){ if(e.dead||e.down||e.kind==u.kind||(e.kind==2)==(u.kind==2)||u.chgHit.contains(e)) continue; float dx=e.x-u.x,dz=e.z-u.z; float rr=2.2f+e.radius(); if(dx*dx+dz*dz<rr*rr){ u.chgHit.add(e); hitHeavy=1.3f; hurt(u,e,D*1.5f,0xffa040,false); hitHeavy=1f; e.stun=Math.max(e.stun,0.9f); fx(3,e.x,e.y,e.z,0,0,2.4f,0.3f,0xffa040); } }
        if(((int)(u.chgT*30f))%2==0) fx(1,u.x,u.y+0.15f,u.z,0,0,0.9f,0.35f,u.swim?0xb0d8ff:0xc8b890); }
    void rollTick(Unit u,float dt){ if(u.rollT<=0f) return; u.rollT-=dt; if(u.rollT<=0f) u.recT=0.22f; float sp=ROLL_SPEED*dt; float nx=u.x+u.rollX*sp,nz=u.z+u.rollZ*sp; if(canGo(u,nx,nz)){ float[] pos={nx,nz}; world.collide(pos,u.radius()); u.x=pos[0]; u.z=pos[1]; } u.mv=0.15f; if(((int)(u.rollT*20f))%3==0) fx(1,u.x,u.y+0.15f,u.z,0,0,0.6f,0.3f,u.swim?0xb0d8ff:0xc8b890); }
    // ---------- conscience (morality) ----------
    public float align; public int taxPolicy=1,conduct=1; public final ArrayList<String> deeds=new ArrayList<>();
    public int dilemma=-1; public float dilemmaT=240f,moralWorldT=420f,almsCd,moralSec,auraT; final float[] relDrift=new float[Defs.REALM.length];
    public int moralTier(){ return Morality.tier(align); }
    public String epithet(){ String t=trials.titleText(); return t!=null?t:Morality.EPITHET[moralTier()]; }
    /** Record a moral deed. Positive = honourable, negative = cruel. Gains shrink as you near the extremes. */
    public void deed(float amt,String why){
        if(amt==0f) return; bonds.onDeed(amt); if(amt<0f) amt*=1f-0.25f*pk(Trees.U_SILVER); float old=align; float k=amt>0?1f-Math.max(0f,align)/140f:1f-Math.max(0f,-align)/140f; float app=amt*k; align=Math.max(-100f,Math.min(100f,align+app));
        deeds.add(0,String.format("%+.1f  %s",app,why)); while(deeds.size()>16) deeds.remove(deeds.size()-1);
        creed.onDeed(app);
        if(Math.abs(app)>=1f) say((app>0?"Honour +":"Shame ")+String.format("%.1f",app)+": "+why);
        if(active!=null) floatText(active.x,active.y+3.2f,active.z,String.format("%+.1f",app)+(app>0?" honour":" shame"),app>0?0x80e0ff:0xff6040);
        int ot=Morality.tier(old),nt=Morality.tier(align); if(nt!=ot){ say("Your deeds define you: you are now known as "+Morality.TIER[nt]+"."); if(active!=null) snd(nt>ot?Sfx.FANFARE:Sfx.HORN,active.x,active.z); } }
    public void setTax(int pol){ if(pol<0||pol>2) return; taxPolicy=pol; say("Tax policy: "+Morality.TAX_NAME[pol]+"."); }
    public void setConduct(int c){ if(c<0||c>2) return; conduct=c; say("Conduct of war: "+Morality.CONDUCT_NAME[c]+"."); }
    float moralDmgMul(Unit src,Unit t){ float m=1f; if(src==null||t==null) return m;
        if(t.kind!=2&&src.kind==2&&!src.prey()){ m*=Morality.dreadMul(align); if(mods.containsKey("fear")) m*=0.92f; if(mods.containsKey("curse")) m*=1.1f; }
        if(src.kind!=2){ if(t.kind==2) m*=Morality.virtueDmg(align); if(src.kind==0){ m*=Morality.resonance(src.cls,align); if(src.dissent>=60f) m*=0.9f; } }
        return m; }
    public int almsCost(World.Poi p){ return 30+20*Math.max(1,p.level); }
    public boolean giveAlms(World.Poi p){ int c=almsCost(p); if(p==null||almsCd>0||gold<c) return false; gold-=c; almsCd=120f; deed(2f,"Gave alms to the poor of "+p.name); Own o=owned.get(p.id); if(o!=null) o.loy=Math.min(100f,o.loy+6f); if(active!=null){ addXp(active,4+active.level); snd(Sfx.COIN,active.x,active.z); } say("The poor of "+p.name+" bless your name."); return true; }
    // ---- conscience: heroes whose class clashes with your reputation grow restless and may leave ----
    public static final float DISSENT_LEAVE=100f;
    public boolean clashes(Unit h){ return h.kind==0&&Morality.refuses(h.cls,align); }
    public int reassureCost(Unit h){ return 40*Math.max(1,h.level); }
    public boolean reassure(Unit h){ if(h==null||h.dissent<20f||gold<reassureCost(h)) return false; gold-=reassureCost(h); h.dissent=Math.min(h.dissent,15f); say(h.name.split(" ")[0]+" accepts your assurances, for now."); return true; }
    void dissentTick(float s){ for(Unit h:new ArrayList<>(roster)){ if(h==roster.get(0)||h==active) continue; float before=h.dissent;
            if(clashes(h)){ float excess=(Math.abs(align)-45f)/55f; h.dissent=Math.min(DISSENT_LEAVE,h.dissent+(3f+10f*Math.max(0f,Math.min(1f,excess)))*s/60f); } else h.dissent=Math.max(0f,h.dissent-6f*s/60f);
            String first=h.name.split(" ")[0];
            if(before<30f&&h.dissent>=30f) say(first+" grumbles: \"This is not what I followed you for.\"");
            else if(before<60f&&h.dissent>=60f) say(first+" warns you: change your ways, or I will leave. (Fights at -10%.)");
            else if(before<85f&&h.dissent>=85f) say(first+" is close to walking away. Reassure them in the Party screen, or mend your reputation.");
            if(h.dissent>=DISSENT_LEAVE){ dismissHero(h,first+" can no longer stomach your rule and leaves your service."); } } }
    /** a hero leaves for good, taking nothing: their gear goes to your stores */
    public boolean dismissHero(Unit h,String why){ if(h==null||h==active||roster.indexOf(h)<=0) return false; lore.unequipAll(h); Team t=h.team; if(t!=null){ t.members.remove(h); if(t.leader==h) t.leader=firstHero(t); if(t.members.isEmpty()) teams.remove(t); }
        for(Unit u:units) if(u.target==h) u.target=null; removeUnit(h); roster.remove(h); h.team=null; for(int i=0;i<h.gear.length;i++) if(h.gear[i]!=null){ inv.add(h.gear[i]); h.gear[i]=null; } say(why); deed(-1f,"A hero left in disgust"); return true; }
    // ---- v90 settlement infiltration ----
    public final HashMap<String,Integer> sabotaged=new HashMap<>(); public int infilKind=-1; public float infilT,infilNeed,infilX,infilZ,infilHp; public String infilId;
    public static final String[] INFIL_NAME={"Poison the wells","Loot the strongbox","Slay the commander"};
    public World.Poi infilSite(){ Unit a=active; if(a==null||a.dead||a.down||!a.sneak) return null; World.Poi p=world.nearestPoi(a.x,a.z,14f); if(p==null||isOwned(p)||cleared.contains(p.id)||World.isLair(p)||p.type==World.T_RUIN) return null; return liveGarrison(p)>0?p:null; }
    int liveGarrison(World.Poi p){ ArrayList<Unit> gl=garrisons.get(p.id); int n=0; if(gl!=null) for(Unit u:gl) if(!u.dead&&u.hp>0) n++; return n; }
    boolean infilSeen(World.Poi p){ ArrayList<Unit> gl=garrisons.get(p.id); if(gl==null||active==null) return false; for(Unit u:gl) if(!u.dead&&u.target!=null&&dist2xz(u.x,u.z,active.x,active.z)<18*18) return true; return false; }
    public boolean infilUsed(World.Poi p,int kind){ Integer m=sabotaged.get(p.id); return m!=null&&(m&(1<<kind))!=0; }
    public float infilTime(){ return Math.max(1.5f,4f-0.5f*(active==null?0:active.sk[Trees.S_DISTRACT])); }
    public boolean infilStart(int kind){ if(infilKind>=0||kind<0||kind>2) return false; World.Poi p=infilSite(); if(p==null) return false;
        if(infilUsed(p,kind)){ say("You have already done that here."); return false; } if(infilSeen(p)){ say("They are alert, you cannot work unseen."); return false; }
        infilKind=kind; infilId=p.id; infilT=0f; infilNeed=infilTime(); infilX=active.x; infilZ=active.z; infilHp=active.hp; say(INFIL_NAME[kind]+"..."); return true; }
    public void infilCancel(){ infilKind=-1; infilId=null; infilT=0f; }
    void infilFail(String why){ World.Poi p=infilId==null?null:findPoi(infilId); infilCancel(); if(active==null) return; say(why);
        if(p!=null){ ArrayList<Unit> gl=garrisons.get(p.id); if(gl!=null) for(Unit u:gl){ if(u.dead||dist2xz(u.x,u.z,active.x,active.z)>25*25) continue; u.alert=1f; u.target=active; } floatText(active.x,active.y+3f,active.z,"SPOTTED",0xff4030); } }
    void infilTick(float dt){ if(infilKind<0) return; Unit a=active; World.Poi p=infilId==null?null:findPoi(infilId);
        if(a==null||p==null||a.dead||a.down){ infilCancel(); return; }
        if(!a.sneak){ infilFail("You stood up, spotted! The sabotage fails."); return; }
        if(dist2xz(a.x,a.z,infilX,infilZ)>2.5f*2.5f){ infilCancel(); say("You moved away, the sabotage is abandoned."); return; }
        if(a.hp<infilHp-0.01f||infilSeen(p)){ infilFail("Spotted! The sabotage fails."); return; }
        infilHp=a.hp; infilT+=dt; if(infilT<infilNeed) return; int k=infilKind; infilCancel(); infilDo(p,k); }
    void infilDo(World.Poi p,int k){ Unit a=active; ArrayList<Unit> gl=garrisons.get(p.id); if(gl==null||liveGarrison(p)==0){ say("There is nothing left to sabotage."); return; }
        sabotaged.put(p.id,(sabotaged.containsKey(p.id)?sabotaged.get(p.id):0)|(1<<k)); int lv=Math.max(1,p.level); folk.onInfil();
        if(k==0){ int n=0; for(Unit u:gl){ if(u.dead||u.boss) continue; u.hp=Math.max(1f,u.hp*0.65f); n++; } say("The well water turns. "+n+" of the garrison sicken."); deed(-1.5f,"poisoned a well"); }
        else if(k==1){ int g0=(int)(60*Math.pow(lv,1.3)); gold+=g0; String extra=""; if(rng.nextFloat()<0.3f){ Item it=Item.gen(rng,lv+rng.nextInt(3),rng.nextInt(5),-1); giveItem(it); extra=" and "+it.name; } say("You lift the strongbox: +"+g0+"g"+extra+"."); deed(-1f,"looted a strongbox"); }
        else { Unit best=null; for(Unit u:gl){ if(u.dead||u.hp<=0) continue; if(best==null||u.maxhp>best.maxhp) best=u; } if(best!=null){ boolean loud=best.boss; best.target=null; hurt(a,best,best.hp*8f+50f,0xff4030,true); say(loud?"The commander falls, but not quietly!":"The commander dies without a sound."); } }
        addXp(a,25L*lv); fx(1,a.x,a.y+0.5f,a.z,0,0,1.6f,0.8f,0x6a4a9a); snd(Sfx.HIT,a.x,a.z); }
    void moralTick(float dt){
        if(almsCd>0) almsCd-=dt; moralSec+=dt; if(moralSec<1f) return; float s=moralSec; moralSec=0f; if(active==null) return;
        dissentTick(s); auraT+=s; if(auraT>=2.5f){ auraT=0f; if(align>=70f) fx(1,active.x,active.y+0.1f,active.z,0,0,1.8f,1.0f,0xffe070); else if(align<=-70f) fx(1,active.x,active.y+0.1f,active.z,0,0,1.8f,1.0f,0xc02020); }
        if(ownedCount()>0){ float d=Morality.TAX_DRIFT[taxPolicy]/60f*s; if((d>0&&align<60f)||(d<0&&align>-60f)) align=Math.max(-100f,Math.min(100f,align+d)); }
        for(Map.Entry<String,Own> e:owned.entrySet()){ Own o=e.getValue(); World.Poi p=findPoi(e.getKey()); if(p==null) continue;
            float target=Math.max(0f,Math.min(100f,58f+align*0.22f+Morality.TAX_LOY[taxPolicy]+(o.stock()>0?4f:0f)+BOON_LOY[boonOf(p)]+modLoy())); float step=0.04f*s; if(o.loy<target) o.loy=Math.min(target,o.loy+step); else o.loy=Math.max(target,o.loy-step);
            if(o.loy<25f){ o.riotT+=s; if(o.riotT>=60f){ o.riotT=0f; int lost=0; for(int c=1;c<=3;c++) if(o.troops[c]>0){ o.troops[c]--; lost=1; break; } int g=(int)Math.min(gold*0.03f,400f); gold-=g; o.loy=Math.min(100f,o.loy+8f); say("Riots in "+p.name+": "+g+"g looted"+(lost>0?" and a guard deserts":"")+". Ease the taxes or show mercy."); if(active!=null) snd(Sfx.HORN,p.x,p.z); } } else o.riotT=0f;
            if(o.loy>=80f){ o.volT+=s; if(o.volT>=90f){ o.volT=0f; if(o.stock()<resCap(o)+3){ o.troops[1]++; say("Volunteers rally to your banner in "+p.name+"."); } } } else o.volT=0f; }
        if(!mods.isEmpty()){ for(Iterator<Map.Entry<String,Float>> it=mods.entrySet().iterator();it.hasNext();){ Map.Entry<String,Float> e=it.next(); float rm=e.getValue()-s; if(rm<=0f){ say("The "+Dilemmas.modText(e.getKey())+" has passed."); it.remove(); } else e.setValue(rm); } }
        if(flags.contains("healer")) for(Unit h:roster) if(!h.dead&&!h.down) h.hp=Math.min(h.maxhp,h.hp+h.maxhp*0.004f*s);
        flagAcc+=s; while(flagAcc>=60f){ flagAcc-=60f; flagMin++; int lvf=Math.max(1,active.level);
            if(flags.contains("orphanage")&&flagMin%4==0&&ownedCount()>0){ applyFx("troops:1",""); align=Math.min(100f,align+0.4f); say("The orphans you took in grow up and join the garrison."); }
            if(flags.contains("thieves")&&flagMin%3==0){ gold+=20+6*lvf; align=Math.max(-100f,align-0.4f); say("The thieves' guild pays its tribute."); } }
        if(!follows.isEmpty()){ for(float[] f:follows) f[1]-=s; if(dilemma<0&&calmNow()){ for(int i=0;i<follows.size();i++){ float[] f=follows.get(i); if(f[1]<=0f){ follows.remove(i); dRealm=(int)f[2]; dilemma=(int)f[0]; lastDilemma=dilemma; dilemmaT=0f; snd(Sfx.HORN,active.x,active.z); break; } } } }
        if(relInit){ for(int r=0;r<rel.length;r++){ if(stance[r]!=ST_NEUTRAL&&stance[r]!=ST_ALLY) continue; relDrift[r]+=align/100f*0.6f/60f*s; if(relDrift[r]>=1f){ relDrift[r]-=1f; rel[r]=Math.min(100,rel[r]+1); } else if(relDrift[r]<=-1f){ relDrift[r]+=1f; rel[r]=Math.max(-100,rel[r]-1); } } }
        if(dilemma<0){ dilemmaT-=s; if(dilemmaT<=0f) tryDilemma(); }
        moralWorldT-=s; if(moralWorldT<=0f) moralWorldEvent(); }
    boolean calmNow(){ return active!=null&&!active.down&&!active.dead&&!command&&!gathering&&!hostileNear(active,40f); }
    boolean eligible(int id){ if(!Dilemmas.random(id)||id==lastDilemma) return false; switch(Dilemmas.cond(id)){ case 1: return ownedCount()>=1; case 3: return crowned; case 4: return active!=null&&active.level>=5; case 6: return active!=null&&active.level>=2; case 5: for(int i=0;i<intrigue.net.length;i++) if(intrigue.net[i]>=10f) return true; return false; default: return true; } }
    void pickRealm(){ initRelations(); World.Poi np=active!=null?world.nearestPoi(active.x,active.z,400f):null; dRealm=np!=null?realmOf(np):rng.nextInt(Defs.REALM.length); }
    void tryDilemma(){ if(!calmNow()){ dilemmaT=15f; return; } ArrayList<Integer> pool=new ArrayList<>(); for(int id=0;id<Morality.D_COUNT;id++) if(eligible(id)) pool.add(id); if(pool.isEmpty()){ dilemmaT=60f; return; } int id=pool.get(rng.nextInt(pool.size())); pickRealm(); if(Dilemmas.cond(id)==5){ int bi=0; for(int i=1;i<intrigue.net.length;i++) if(intrigue.net[i]>intrigue.net[bi]) bi=i; dRealm=bi; } dilemma=id; lastDilemma=id; dilemmaT=0f; if(active!=null) snd(Sfx.HORN,active.x,active.z); }
    public String dilemmaTitle(int id){ return Dilemmas.title(id); }
    public String dilemmaLabel(int id,int opt){ return Dilemmas.label(id,opt); }
    public String dilemmaText(int id){ return Dilemmas.text(id).replace("%R",Defs.REALM[Math.max(0,Math.min(Defs.REALM.length-1,dRealm))]).replace("%L",lordName(Math.max(0,Math.min(Defs.REALM.length-1,dRealm)))); }
    // ---- world-state consequences ----
    public final HashSet<String> flags=new HashSet<>(); public final HashMap<String,Float> mods=new HashMap<>(); final ArrayList<float[]> follows=new ArrayList<>(); public int dRealm,lastDilemma=-1,flagMin; float flagAcc;
    public void scheduleFollow(int id,float secs){ follows.add(new float[]{id,secs,dRealm}); }
    float modIncomeMul(){ float m=1f; if(mods.containsKey("plague")) m*=0.7f; if(mods.containsKey("blessing")) m*=1.2f; if(mods.containsKey("safe_roads")) m*=1.12f; if(flags.contains("steward")) m*=0.92f; return m; }
    float modLoy(){ float l=0f; if(mods.containsKey("plague")) l-=8f; if(mods.containsKey("blessing")) l+=8f; if(mods.containsKey("unrest")) l-=12f; return l; }
    static float num(String a){ try{ return Float.parseFloat(a); }catch(Exception e){ return 0f; } }
    float fxGoldScale(){ int lv=Math.max(1,active!=null?active.level:1); return Math.min(8f,1f+0.3f*(lv-1)); }
    float fxMatScale(){ return Math.max(1f,fxGoldScale()*0.6f); }
    int garrisonTotal(){ int n=0; for(Own o:owned.values()) n+=o.stock(); return n; }
    void addMat(int i,float v){ if(v>=0){ float[] a=new float[4]; a[i]=v; giveMat(a); } else mat[i]=Math.max(0f,mat[i]+v); }
    void spawnRaiders(int n,int lv,String msg){ if(active==null) return; for(int i=0;i<n;i++){ float a2=i*6.28f/n; Unit u=makeFoe(Defs.BANDIT,lv,active.x+(float)Math.cos(a2)*16,active.z+(float)Math.sin(a2)*16); u.target=active; units.add(u); } say(msg); snd(Sfx.HORN,active.x,active.z); }
    public boolean canFx(String dsl){ if(dsl==null||dsl.isEmpty()) return true; float gs=fxGoldScale(),ms=fxMatScale();
        for(String op:dsl.split(";")){ int ci=op.indexOf(':'); if(ci<0) continue; String k=op.substring(0,ci); float n=num(op.substring(ci+1)); if(n>=0&&!k.equals("troops")) continue;
            switch(k){ case "gold": if(gold<-n*gs) return false; break; case "food": if(mat[0]<-n*ms) return false; break; case "timber": if(mat[1]<-n*ms) return false; break; case "stone": if(mat[2]<-n*ms) return false; break; case "iron": if(mat[3]<-n*ms) return false; break; case "potion": if(potions<-n) return false; break; case "troops": if(n<0&&garrisonTotal()<-n) return false; break; default: break; } }
        return true; }
    static String sgn(float n){ return (n>0?"+":"")+(n==Math.rint(n)?String.valueOf((int)n):String.format("%.1f",n)); }
    public String describeFx(String dsl){ if(dsl==null||dsl.isEmpty()) return "Nothing happens"; float gs=fxGoldScale(),ms=fxMatScale(); String realm=Defs.REALM[Math.max(0,Math.min(Defs.REALM.length-1,dRealm))]; ArrayList<String> out=new ArrayList<>(); boolean later=false;
        for(String op:dsl.split(";")){ if(op.isEmpty()) continue; int ci=op.indexOf(':'); String k=ci<0?op:op.substring(0,ci),a=ci<0?"":op.substring(ci+1); float n=num(a);
            switch(k){ case "gold": out.add(sgn((int)(n*gs))+"g"); break; case "food": out.add(sgn((int)(n*ms))+" food"); break; case "timber": out.add(sgn((int)(n*ms))+" timber"); break; case "stone": out.add(sgn((int)(n*ms))+" stone"); break; case "iron": out.add(sgn((int)(n*ms))+" iron"); break;
                case "potion": out.add(sgn(n)+" potion"); break; case "xp": out.add("bonus XP"); break; case "item": out.add("+1 item"); break; case "map": out.add((int)n+"% chance of a treasure map"); break; case "relic": out.add((int)n+"% chance of a relic"); break; case "wager": out.add((int)n+"% to win gold, else lose some"); break; case "honor": out.add(sgn(n)+(n>0?" honour":" shame")); break; case "loy": out.add("contentment "+sgn(n)); break;
                case "troops": out.add(sgn(n)+" garrison troops"); break; case "soldiers": out.add("+"+(int)n+" soldiers join you"); break; case "heal": out.add("party healed"); break; case "hurt": out.add("-"+(int)n+"% hero health"); break;
                case "rel": out.add(realm+" relations "+sgn(n)); break; case "war": out.add("WAR with "+realm); break; case "peace": out.add("peace with "+realm); break; case "ally": out.add("alliance with "+realm+" if they trust you"); break;
                case "net": out.add(sgn(n)+" informants in "+realm); break; case "intel": out.add("intel on "+realm+" ("+Math.round(n/60f)+" min)"); break;
                case "tax": out.add(n>0?"harsher taxes":"lighter taxes"); break; case "spawn": out.add("raiders attack ("+(int)n+")"); break; case "hunters": out.add("bounty hunters"); break;
                case "mod": { int at=a.indexOf('@'); String nm=at<0?a:a.substring(0,at); float sec=at<0?600f:num(a.substring(at+1)); out.add(Dilemmas.modText(nm)+" ("+Math.round(sec/60f)+" min)"); break; }
                case "flag": { String ft=Dilemmas.flagText(a); if(ft!=null) out.add("permanent: "+ft); break; }
                case "follow": later=true; break; default: break; } }
        if(later) out.add("this will have consequences"); if(out.isEmpty()) return "Nothing happens"; StringBuilder sb=new StringBuilder(); for(int i=0;i<out.size();i++){ if(i>0) sb.append(" · "); sb.append(out.get(i)); } return sb.toString(); }
    void applyFx(String dsl,String why){ if(dsl==null||dsl.isEmpty()||active==null) return; int lv=Math.max(1,active.level); float gs=fxGoldScale(),ms=fxMatScale(); int r=Math.max(0,Math.min(Defs.REALM.length-1,dRealm)); initRelations();
        for(String op:dsl.split(";")){ if(op.isEmpty()) continue; int ci=op.indexOf(':'); String k=ci<0?op:op.substring(0,ci),a=ci<0?"":op.substring(ci+1); float n=num(a);
            switch(k){
                case "gold": gold=Math.max(0,gold+(int)(n*gs)); break;
                case "food": addMat(0,n*ms); break; case "timber": addMat(1,n*ms); break; case "stone": addMat(2,n*ms); break; case "iron": addMat(3,n*ms); break;
                case "potion": potions=Math.max(0,potions+(int)n); break;
                case "xp": addXp(active,(long)(n*lv)); break;
          case "map": if(rng.nextFloat()*100f<n) treasure.give("found among the belongings"); break;
          case "relic": if(rng.nextFloat()*100f<n) rollRelic(lv); else say("Just an old trinket after all."); break;
          case "wager": if(rng.nextFloat()*100f<n){ int w=(int)(200*gs); gold+=w; say("Luck is with you: +"+w+" gold."); } else { int w=Math.min(gold,(int)(100*gs)); gold-=w; say("Luck turns on you: -"+w+" gold."); } break;
                case "item": giveItem(Item.gen(rng,lv+2,rng.nextInt(5),Math.max(1,(int)n))); break;
                case "honor": deed(n,why); break;
                case "loy": allLoy(n); break;
                case "troops": { int c=(int)n; for(int q=0;q<Math.abs(c);q++){ ArrayList<Own> pool=new ArrayList<>(); for(Own o:owned.values()) if(c>0?o.stock()<resCap(o)+3:o.stock()>0) pool.add(o); if(pool.isEmpty()) break; Own o=pool.get(rng.nextInt(pool.size())); if(c>0) o.troops[1]++; else for(int cl=1;cl<=3;cl++) if(o.troops[cl]>0){ o.troops[cl]--; break; } } break; }
                case "soldiers": { Team t=playerTeam(); if(t!=null) for(int q=0;q<(int)n;q++){ Unit sd=makeSoldier(1,Math.max(1,lv-1),active.x+2+q,active.z+3); sd.inWorld=true; sd.team=t; t.members.add(sd); units.add(sd); } say((int)n+" soldiers join your banner."); break; }
                case "heal": for(Unit h:roster) if(!h.dead&&!h.down) h.hp=h.maxhp; break;
                case "hurt": for(Unit h:roster) if(!h.dead&&!h.down) h.hp=Math.max(h.maxhp*0.15f,h.hp-h.maxhp*n/100f); break;
                case "rel": rel[r]=Math.max(-100,Math.min(100,rel[r]+(int)n)); break;
                case "war": if(stance[r]!=ST_VASSAL&&stance[r]!=ST_WAR){ stance[r]=ST_WAR; say(lordName(r)+" of "+Defs.REALM[r]+" declares WAR on you!"); } break;
                case "peace": if(stance[r]==ST_WAR){ stance[r]=ST_NEUTRAL; rel[r]=Math.max(rel[r],-5); say("Peace with "+Defs.REALM[r]+"."); } break;
                case "ally": if(stance[r]==ST_NEUTRAL||stance[r]==ST_WAR){ rel[r]=Math.min(100,rel[r]+30); if(rel[r]>=50){ stance[r]=ST_ALLY; say(lordName(r)+" of "+Defs.REALM[r]+" signs an ALLIANCE with you!"); } else say(lordName(r)+" warms to you, but does not yet trust you enough for an alliance."); } break;
                case "net": intrigue.net[r]=Math.max(0f,Math.min(100f,intrigue.net[r]+n)); break; case "intel": intrigue.intel[r]=Math.max(intrigue.intel[r],n); break;
                case "tax": setTax(Math.max(0,Math.min(2,taxPolicy+(n>0?1:-1)))); break;
                case "flag": flags.add(a); break; case "unflag": flags.remove(a); break;
                case "follow": { int at=a.indexOf('@'); scheduleFollow((int)num(at<0?a:a.substring(0,at)),at<0?600f:num(a.substring(at+1))); break; }
                case "mod": { int at=a.indexOf('@'); String nm=at<0?a:a.substring(0,at); float sec=at<0?600f:num(a.substring(at+1)); Float old=mods.get(nm); mods.put(nm,old==null?sec:Math.max(old,sec)); say("It begins: "+Dilemmas.modText(nm)+"."); break; }
                case "spawn": spawnRaiders((int)n,lv,"Raiders attack!"); break;
                case "hunters": spawnRaiders((int)n,lv+1,"Bounty hunters have found you!"); break;
                case "renown": renown+=(int)n; break;
                default: break; } } }
    void moralWorldEvent(){ if(!calmNow()){ moralWorldT=45f; return; } moralWorldT=420f+rng.nextFloat()*240f; int lv=Math.max(1,active.level);
        if(align>=40f){ int g=(int)((40+22*lv)*(0.8f+0.4f*rng.nextFloat())); gold+=g; String ex=""; if(rng.nextFloat()<0.4f){ potions++; ex=" and a potion"; } say("Grateful villagers press gifts on you: +"+g+"g"+ex+"."); snd(Sfx.COIN,active.x,active.z); }
        else if(align<=-40f){ if(rng.nextFloat()<0.55f){ int g=(int)((50+30*lv)*(0.8f+0.4f*rng.nextFloat())*Morality.tributeMul(align)); gold+=g; say("Cowed villagers deliver tribute: +"+g+"g."); snd(Sfx.COIN,active.x,active.z); }
            else { int n=3+(align<=-70f?2:0); for(int i=0;i<n;i++){ float a2=i*6.28f/n; Unit u=makeFoe(Defs.BANDIT,lv+1,active.x+(float)Math.cos(a2)*14,active.z+(float)Math.sin(a2)*14); u.target=active; units.add(u); } say("Bounty hunters have tracked you down! Your infamy has a price."); snd(Sfx.HORN,active.x,active.z); } } }
    // ---- dilemmas ----
    public int dilemmaCost(int id,int opt){ int lv=Math.max(1,active!=null?active.level:1),n=ownedCount(); if(opt!=0) return 0; switch(id){ case 2: return 60+20*n; case 4: return 40+14*lv; case 6: return 50+20*lv; default: return 0; } }
    public boolean dilemmaCan(int id,int opt){ if(id<0||id>=Morality.D_COUNT||opt<0||opt>2) return false; if(id>=Dilemmas.FIRST) return canFx(Dilemmas.fx(id,opt)); if(id==0&&opt==0) return mat[0]>=6f; if(id==3&&opt==0) return mat[0]>=5f; if(id==5&&opt==0) return potions>=1; return gold>=dilemmaCost(id,opt); }
    public String dilemmaHint(int id,int opt){ if(id>=Dilemmas.FIRST) return describeFx(Dilemmas.fx(id,opt)); int lv=Math.max(1,active!=null?active.level:1),n=ownedCount(),c=dilemmaCost(id,opt);
        switch(id){
            case 0: return opt==0?"-6 food · +2.5 honour":opt==1?"Nothing happens":"+"+(4+lv)+"g · -3 honour";
            case 1: return opt==0?"+"+(60+30*lv)+"g bounty · -4 honour":opt==1?"+"+(100+45*lv)+"g ransom":"+4 honour · +1 potion";
            case 2: return opt==0?"-"+c+"g · +4 honour · contentment +12":opt==1?"-1 honour":"+"+(120+60*n)+"g · -5 honour · contentment -15";
            case 3: return opt==0?"-5 food · +3 honour":opt==1?"+"+(25+8*lv)+"g":"-4 honour · contentment +3";
            case 4: return opt==0?"-"+c+"g · -1.5 honour · +"+(25+8*lv)+" stone and iron":opt==1?"+2 honour · +"+(30+10*lv)+"g reward":"-3.5 honour · +"+(25+8*lv)+" stone and iron, free";
            case 5: return opt==0?"-1 potion · +3.5 honour · XP":opt==1?"Nothing happens":"-2.5 honour · +"+(20+6*lv)+"g";
            default: return opt==0?"-"+c+"g · +4 honour · shrine blessing":opt==1?"Nothing happens":"+"+(80+30*lv)+"g · -4 honour"; } }
    void allLoy(float d){ for(Own o:owned.values()) o.loy=Math.max(0f,Math.min(100f,o.loy+d)); }
    public boolean resolveDilemma(int opt){ int id=dilemma; if(id<0||!dilemmaCan(id,opt)||active==null) return false; if(id>=Dilemmas.FIRST){ applyFx(Dilemmas.fx(id,opt),Dilemmas.title(id)); dilemma=-1; dilemmaT=240f+rng.nextFloat()*180f; return true; } int lv=Math.max(1,active.level),n=ownedCount(); int c=dilemmaCost(id,opt);
        switch(id){
            case 0: if(opt==0){ mat[0]-=6f; deed(2.5f,"Shared your food with a hungry boy"); addXp(active,6+2*lv); say("The boy eats like a wolf, grins, and vanishes into the crowd."); } else if(opt==1) say("He slips back into the dark."); else { gold+=4+lv; deed(-3f,"Robbed a starving child"); } break;
            case 1: if(opt==0){ gold+=60+30*lv; deed(-4f,"Hanged a captured bandit chief"); say("The chief swings. The road is safer, and the crowd is quiet."); } else if(opt==1){ gold+=100+45*lv; say("His gang pays his ransom in stolen silver."); } else { deed(4f,"Spared a bandit chief"); scheduleFollow(11,600f); potions++; say("He swears to repay you, and presses a potion into your hand."); } break;
            case 2: if(opt==0){ gold-=c; deed(4f,"Lightened the levy for the starving"); allLoy(12f); say("The villagers weep with thanks."); } else if(opt==1){ deed(-1f,"Turned away starving petitioners"); } else { gold+=120+60*n; deed(-5f,"Doubled the levy on the starving"); allLoy(-15f); say("The coffers swell. The villages grow quiet and sullen."); } break;
            case 3: if(opt==0){ mat[0]-=5f; deed(3f,"Forgave a hungry thief"); } else if(opt==1){ gold+=25+8*lv; say("He pays what he can and slinks away."); } else { deed(-4f,"Hanged a hungry thief"); allLoy(3f); say("Order is kept. Nobody steals your grain again."); } break;
            case 4: if(opt==0){ gold-=c; deed(-1.5f,"Bought smuggled goods"); giveMat(new float[]{0,0,25+8*lv,25+8*lv}); } else if(opt==1){ deed(2f,"Reported a smuggler"); gold+=30+10*lv; say("The guard rewards your honesty."); } else { deed(-3.5f,"Seized a smuggler's cargo"); giveMat(new float[]{0,0,25+8*lv,25+8*lv}); say("The merchant curses your name as your men load the cargo."); } break;
            case 5: if(opt==0){ potions--; deed(3.5f,"Bound a dying enemy's wounds"); addXp(active,10+4*lv); say("He weeps, and tells you the roads he knows are safe."); } else if(opt==1) say("You turn away. His breathing slows behind you."); else { gold+=20+6*lv; deed(-2.5f,"Killed a begging soldier"); } break;
            default: if(opt==0){ gold-=c; deed(4f,"Rebuilt a village chapel"); blessT=150f; say("The villagers sing your name. A warm light settles on your party (+25% damage and regeneration for 150s)."); } else if(opt==1) say("The priest nods and says nothing."); else { gold+=80+30*lv; deed(-4f,"Robbed the chapel's offering box"); } break; }
        dilemma=-1; dilemmaT=240f+rng.nextFloat()*180f; return true; }
    // ---------- augments ----------
    public final boolean[] augClaimed=new boolean[Aug.N]; public final ArrayList<Integer> runes=new ArrayList<>(); final Unit[] augCarrier=new Unit[Aug.N]; float augT=2f; boolean augRec;
    boolean bannerNear(Unit src){ if(src==null||src.kind==2) return false; for(Unit h:roster) if(!h.dead&&!h.down&&(Aug.has(h,Aug.BANNER)||h.am[Aug.A_AURADMG]>0)) return true; return false; }
    boolean foeOf(Unit a,Unit b){ return (a.kind==2)!=(b.kind==2); }
    float augHurt(Unit src,Unit t,float dmg){
        if(src!=null&&src!=t){ float dodge=(Aug.has(t,Aug.GALE)?0.10f:0)+(Aug.has(t,Aug.WRAITH)?0.15f:0)+t.am[Aug.A_DODGE]; if(dodge>0&&rng.nextFloat()<dodge){ floatText(t.x,t.y+2.2f,t.z,"dodge",0xc0ffc0); return -1; }
            if(t.am[Aug.A_BLOCK]>0&&rng.nextFloat()<t.am[Aug.A_BLOCK]){ floatText(t.x,t.y+2.2f,t.z,"BLOCK",0xc0d0ff); return -1; }
            if(Aug.has(t,Aug.BULWARK)&&t.bulwarkCd<=0){ t.bulwarkCd=8f; floatText(t.x,t.y+2.2f,t.z,"BLOCK",0xc0d0ff); fx(2,t.x,t.y,t.z,0,0,2.5f,0.5f,0x6080c0); return -1; } }
        if(src!=null){ if(Aug.has(src,Aug.TITAN)) dmg*=1.10f; if(Aug.has(src,Aug.EMBER)) dmg*=1.10f; if(Aug.has(src,Aug.BERSERK)) dmg*=1f+0.6f*(1f-Math.max(0f,src.hp/src.maxhp));
            if(Aug.has(src,Aug.GLASS)) dmg*=1.45f; if(Aug.has(src,Aug.EXEC)&&t.hp<t.maxhp*0.3f) dmg*=1.5f; if(Aug.has(src,Aug.GIANT)&&(t.boss||t.level>=src.level+4)) dmg*=1.4f; if(Aug.has(src,Aug.AMBUSH)&&t.hp>=t.maxhp*0.999f) dmg*=1.8f;
            if(src.am!=Aug.ZERO){ float[] m=src.am; dmg*=1f+m[Aug.A_DMG]; if(t.boss||t.level>=src.level+4) dmg*=1f+m[Aug.A_BOSS]; if(t.hp<t.maxhp*0.35f) dmg*=1f+m[Aug.A_LOW]; if(t.hp>=t.maxhp*0.999f) dmg*=1f+m[Aug.A_FULL]; dmg*=1f+m[Aug.A_BERSERK]*(1f-Math.max(0f,Math.min(1f,src.hp/src.maxhp))); }
            if(src.kind!=2){ for(Unit h:roster){ if(h.dead||h.down||h.am[Aug.A_AURADMG]<=0) continue; if(dist2xz(h.x,h.z,src.x,src.z)<400f){ dmg*=1f+h.am[Aug.A_AURADMG]; break; } } }
            if(src.kind!=2){ for(Unit h:roster){ if(h.dead||h.down||!Aug.has(h,Aug.BANNER)) continue; if(dist2xz(h.x,h.z,src.x,src.z)<25f*25f){ dmg*=1.2f; break; } } } }
        if(t.am!=Aug.ZERO){ dmg*=Math.max(0.2f,1f-t.am[Aug.A_TAKEN]); if(t.hp<t.maxhp*0.3f) dmg*=1f-Math.min(0.8f,t.am[Aug.A_LAST]); } if(t.markT>0) dmg*=1.1f; if(Aug.has(t,Aug.STONE)) dmg*=0.75f; if(Aug.has(t,Aug.GLASS)) dmg*=1.25f; if(Aug.has(t,Aug.LASTSTAND)&&t.hp<t.maxhp*0.25f) dmg*=0.8f;
        if(src!=null&&src!=t&&(Aug.has(t,Aug.THORN)||t.am[Aug.A_THORNS]>0)&&!augRec){ augRec=true; try{ hurt(t,src,dmg*((Aug.has(t,Aug.THORN)?0.2f:0f)+t.am[Aug.A_THORNS]),0xb04060,false); } finally { augRec=false; } }
        return dmg; }
    boolean tryPhoenix(Unit t){ if(!Aug.has(t,Aug.PHOENIX)||t.phoenixCd>0) return false; t.hp=t.maxhp*0.4f; t.phoenixCd=180f; t.burnT=0; t.poison=0; fx(1,t.x,t.y,t.z,0,0,6f,1.4f,0xff9040); fx(2,t.x,t.y,t.z,0,0,8f,1.2f,0xffc060); floatText(t.x,t.y+2.8f,t.z,"REBORN",0xffa040); say(t.name+" rises from the ashes!"); snd(Sfx.BUFF,t.x,t.z); return true; }
    void augOnHit(Unit src,Unit t,float dmg){
        float[] m=src.am;
        float ls=(Aug.has(src,Aug.VAMP)?0.12f:0f)+m[Aug.A_LIFESTEAL]; if(ls>0&&src.hp>0&&!src.dead) src.hp=Math.min(src.maxhp,src.hp+dmg*ls);
        if(t.dead||t.down||t.hp<=0||t==src) return;
        if((Aug.has(src,Aug.EMBER)||(m[Aug.A_BURN]>0&&rng.nextFloat()<m[Aug.A_BURN]))&&!Aug.has(t,Aug.EMBER)){ t.burnT=3f; t.burnDps=Math.max(t.burnDps,dmg*0.15f); }
        if((Aug.has(src,Aug.FROST)||(m[Aug.A_SLOW]>0&&rng.nextFloat()<m[Aug.A_SLOW]))&&!Aug.has(t,Aug.FROST)) t.slowT=2.5f;
        if(Aug.has(src,Aug.CONDUIT)){ src.sk1-=1f; src.sk2-=1f; }
        if(Aug.has(src,Aug.HEX)) t.markT=4f;
        if(Aug.has(src,Aug.THUNDER)&&rng.nextFloat()<0.12f||(m[Aug.A_STUN]>0&&rng.nextFloat()<m[Aug.A_STUN])){ t.stun=Math.max(t.stun,1.2f); floatText(t.x,t.y+2.6f,t.z,"STUN",0xffe080); }
        if(Aug.has(src,Aug.FURY)&&rng.nextFloat()<0.10f) src.warcry=Math.max(src.warcry,4f);
        if((Aug.has(src,Aug.VENOM)||(m[Aug.A_POISON]>0&&rng.nextFloat()<m[Aug.A_POISON]))&&!Aug.has(t,Aug.VENOM)){ t.poison=Math.max(t.poison,4f); t.poisonDps=Math.max(t.poisonDps,dmg*0.12f); }
        if(augRec) return; augRec=true;
        try{ float cc=(Aug.has(src,Aug.STORM)?0.15f:0f)+m[Aug.A_CHAIN]; if(cc>0&&rng.nextFloat()<cc){ int n=0; for(Unit o:new ArrayList<>(units)){ if(n>=2) break; if(o==t||o.dead||o.down||!foeOf(src,o)||dist2xz(o.x,o.z,t.x,t.z)>64f) continue; fx(4,t.x,t.y+1f,t.z,o.x,o.z,1f,0.2f,0x80c0ff); hurt(src,o,dmg*0.6f,0x80c0ff,false); n++; } }
            float ec=(Aug.has(src,Aug.ECHO)?0.15f:0f)+m[Aug.A_DOUBLE]; if(ec>0&&rng.nextFloat()<ec&&!t.dead&&!t.down) hurt(src,t,dmg*0.9f,0xe0e0ff,false);
        } finally { augRec=false; } }
    void augStatus(Unit u,float dt){
        if(u.phoenixCd>0) u.phoenixCd-=dt; u.slowT-=dt; u.bulwarkCd-=dt; u.markT-=dt;
        { float rg=(Aug.has(u,Aug.REGROW)?0.015f:0f)+u.am[Aug.A_REGEN]; if(rg>0&&u.lastDmgT>2f&&u.hp<u.maxhp&&!u.down) u.hp=Math.min(u.maxhp,u.hp+u.maxhp*rg*dt); }
        if(Aug.has(u,Aug.VERDANT)||u.am[Aug.A_AURAREGEN]>0){ u.auraT-=dt; if(u.auraT<=0){ u.auraT=0.5f; boolean foe=u.kind==2; float ar=(Aug.has(u,Aug.VERDANT)?0.01f:0f)+u.am[Aug.A_AURAREGEN]; for(Unit o:units){ if(o.dead||o.down||(o.kind==2)!=foe||dist2xz(o.x,o.z,u.x,u.z)>400f) continue; o.hp=Math.min(o.maxhp,o.hp+o.maxhp*ar*0.5f); } } }
        if(u.burnT>0){ u.burnT-=dt; u.burnAcc+=u.burnDps*dt; if(u.burnAcc>=1f){ float d=u.burnAcc; u.burnAcc=0; hurt(null,u,d,0xff6a20,false); } }
        if((u.aug[0]>=0||u.aug[1]>=0)&&(u.kind==0||u.aug[0]>=0)){ u.augFxT-=dt; if(u.augFxT<=0){ u.augFxT=0.8f+rng.nextFloat()*0.5f; int k=u.aug[0]>=0?u.aug[0]:u.aug[1]; fx(1,u.x+rng.nextFloat()*1.4f-0.7f,u.y+0.4f+rng.nextFloat()*1.5f,u.z+rng.nextFloat()*1.4f-0.7f,0,0,0.8f,0.8f,Aug.COLOR[k]); } } }
    float[][] augPosC=new float[Aug.N][];
    public float[] augPos(int k){ if(augPosC[k]!=null) return augPosC[k]; Random q=new Random(world.seed*7919L+k*104729L); double ang=q.nextDouble()*6.2832; double d=k>=Aug.GEN_N?650+(k-Aug.GEN_N)*140+q.nextDouble()*150:k<Aug.LEGACY?450+k*230+q.nextDouble()*200:450+k*70+q.nextDouble()*150; return augPosC[k]=new float[]{(float)(Math.cos(ang)*d),(float)(Math.sin(ang)*d)}; }
    public int augLevel(int k){ float[] p=augPos(k); return Math.max(6,(int)(Math.sqrt(p[0]*p[0]+p[1]*p[1])/130f)+6); }
    boolean carrierAlive(int k){ Unit c=augCarrier[k]; return c!=null&&!c.dead; }
    void augmentsTick(float dt){
        augT-=dt; if(augT>0||active==null) return; augT=1.5f;
        for(int k=0;k<Aug.N;k++){ if(augClaimed[k]||carrierAlive(k)) continue; float[] p=augPos(k); if(dist2xz(p[0],p[1],active.x,active.z)<150f*150f) spawnCarrier(k,p[0],p[1]); } }
    void spawnCarrier(int k,float px,float pz){
        float x=px,z=pz; for(int i=0;i<60&&!world.walkable(x,z);i++){ double a=i*2.4; float rr=3f+i*1.5f; x=px+(float)Math.cos(a)*rr; z=pz+(float)Math.sin(a)*rr; }
        if(!world.walkable(x,z)) return;
        int lv=augLevel(k); int[] types={Defs.TROLL,Defs.ORC,Defs.WRAITH,Defs.GOLEM,Defs.WARLORD}; Unit u=makeFoe(types[k%types.length],lv,x,z); u.boss=true; u.aug[0]=k; Aug.apply(u); u.name="Bearer of "+Aug.NAME[k]; u.maxhp=computeMaxHp(u)*1.6f; u.hp=u.maxhp; u.home="aug:"+k; u.homeX=x; u.homeZ=z; units.add(u); augCarrier[k]=u;
        for(int i=0;i<3;i++){ Unit e=makeFoe(i==0?Defs.ORC:Defs.BANDIT,Math.max(1,lv-2),x+(i-1)*3f,z+2f); e.home="aug:"+k; e.homeX=x; e.homeZ=z; units.add(e); }
        say("A terrible power stirs nearby... the bearer of an AUGMENT lurks in this land!"); if(active!=null) snd(Sfx.HORN,active.x,active.z); }
    void grantRune(int k,Unit from){ if(k<0||k>=Aug.N||augClaimed[k]&&runes.contains(k)) return; augClaimed[k]=true; if(!runes.contains(k)) runes.add(k); say("AUGMENT CLAIMED: the "+Aug.NAME[k]+" rune is yours! Bond it to a hero in the Augments menu."); fx(1,from.x,from.y,from.z,0,0,10f,2f,Aug.COLOR[k]); fx(2,from.x,from.y,from.z,0,0,12f,1.6f,Aug.COLOR[k]); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); }
    public int augFree(Unit h){ return 2-Aug.count(h); }
    public boolean canAttach(Unit h,int k){ return h!=null&&h.kind==0&&runes.contains(k)&&augFree(h)>0&&!Aug.has(h,k); }
    /** Permanently bond a rune to a hero. Irreversible. */
    public boolean attachAug(Unit h,int k){ if(!canAttach(h,k)) return false; int slot=h.aug[0]<0?0:1; h.aug[slot]=k; Aug.apply(h); runes.remove(Integer.valueOf(k)); float f=h.maxhp>0?h.hp/h.maxhp:1f; h.maxhp=computeMaxHp(h); h.hp=Math.max(1f,h.maxhp*f); say(h.name+" bonds with the "+Aug.NAME[k]+"! The power is permanent."); fx(2,h.x,h.y,h.z,0,0,8f,1.5f,Aug.COLOR[k]); snd(Sfx.LEVEL,h.x,h.z); return true; }
    public int augClaimedCount(){ int n=0; for(boolean b:augClaimed) if(b) n++; return n; }
    public String augOwner(int k){ for(Unit h:roster) if(Aug.has(h,k)) return h.name; return null; }
    // ---------- forge ----------
    public int forgeGold(Item it){ return (int)(it.value*0.35f*(1+it.plus*0.5f))+10; }
    public int[] forgeMat(Item it){ float k=1+0.25f*it.rarity; return new int[]{0,it.slot==0?(int)((3+2*it.plus)*k):0,it.slot>0?(int)((3+2*it.plus)*k):0,(int)((3+2*it.plus)*k)}; }
    public boolean canReforge(Item it){ return it.plus<Item.MAX_PLUS; }
    public boolean reforge(Item it){ if(it==null||!canReforge(it)) return false; int c=forgeGold(it); int[] m=forgeMat(it); if(gold<c||!canPay(m)) return false; gold-=c; pay(m); it.plus++; it.power*=1.08f; it.value=(int)(it.value*1.15f)+1; it.tag(); say(it.name+" reforged."); return true; }
    public int imbueGold(Item it){ return it.ilvl*10+40; }
    public int[] imbueMat(){ return new int[]{0,0,15,8}; }
    public boolean canImbue(Item it){ return it.slot>=1&&it.slot<=3&&it.res==0; }
    public boolean imbue(Item it,int type){ if(it==null||!canImbue(it)||type<1||type>3) return false; int c=imbueGold(it); int[] m=imbueMat(); if(gold<c||!canPay(m)) return false; gold-=c; pay(m); it.res=type; it.resv=Math.min(0.35f,0.16f+0.015f*it.rarity+0.001f*it.ilvl); it.name=it.name.replaceAll(" \\[\\+\\d+\\]$","")+Item.RES_SUFFIX[type]; it.tag(); say(it.name+" imbued with "+Item.RES_NAME[type]+" ward."); return true; }
    public float[] salvageYield(Item it){ float k=(1+it.rarity*0.6f)*(1+it.plus*0.2f); return new float[]{0,it.slot==0?(2+it.ilvl*0.12f)*k:0,it.slot>0?(2+it.ilvl*0.12f)*k:0,(1+it.ilvl*0.15f)*k}; }
    public boolean salvage(Item it){ if(it==null||!inv.contains(it)) return false; for(Unit h:roster) for(int i=0;i<5;i++) if(h.gear[i]==it) return false; giveMat(salvageYield(it)); inv.remove(it); say("Salvaged "+it.name+"."); return true; }
    // ---------- resources ----------
    public static final String[] MAT_NAME={"Food","Timber","Stone","Iron"};
    public static final int[] MAT_COLOR={0xe0c060,0x70b050,0xb0b0b8,0x80a0d0};
    public static final String[] MAT_TAG={"F","T","S","I"};
    public static final String[] B_NAME={"Walls","Barracks","Market","Keep","Workshop"};
    public final float[] mat={30,20,10,5}; public final float[] matRate=new float[4]; float hungerT,desertT; public boolean starving;
    // per-minute yield of a level-0 town by biome: food, timber, stone, iron
    static final float[][] YF={{0,0,0,0},{3,0,3,0},{8,3,1,0},{3,9,1,0.5f},{1,0,4,1.5f},{2,2,3,1},{1,1,8,4},{3,4,1,1.5f},{5,7,1,1},{6,2,2,1},{0,0,5,5},{0,0,4,6},{1,0,3,3},{4,5,3,2}};
    static final float[] TYPE_SCALE={1.0f,0.8f,0.5f,0.3f,0.6f};
    public float[] yieldOf(World.Poi p,Own o){ float[] yy=yieldOf0(p,o); if(pk(Trees.T_CASTELLAN)>0) for(int i=0;i<4;i++) yy[i]*=1.15f; return yy; }
    public float[] yieldOf0(World.Poi p,Own o){ float[] y=new float[4]; float k=TYPE_SCALE[Math.min(4,p.type)]*(1+0.3f*o.workshop)*(1+0.03f*p.level)*(1f+routeBonus(p.id)); for(int i=0;i<4;i++) y[i]=YF[p.biome][i]*k*(i==0?1.6f:1f); if(o.special==4) y[0]*=1.7f; else if(o.special==6){ y[3]*=1.5f; y[2]*=1.3f; } if(mods.containsKey("famine")) y[0]*=0.6f; if(mods.containsKey("harvest")) y[0]*=1.4f; return y; }
    public int matCap(){ int c=300+80*ownedCount(); for(Own o:owned.values()) c+=120*o.keep; return (int)(c*(1f+0.15f*pk(Trees.T_GRANARY))); }
    static final int[][] MC={{0,10,25,0},{10,25,0,10},{0,20,10,0},{0,15,40,25},{0,30,20,15}};
    public static final int MAP_PRICE=150;
    /** Buy a treasure map from a local cartographer. */
    public boolean buyMap(){ if(treasure.maps.size()>=destiny.mapCap()){ say("You cannot carry more maps."); return false; } int pr=destiny.mapPrice(); if(gold<pr){ say("A map costs "+pr+" gold."); return false; } if(!treasure.give("bought from a cartographer")) return false; gold-=pr; return true; }
    public int[] matCost(int kind,int lv){ int[] c=new int[4]; double m=Math.pow(1.5,lv); for(int i=0;i<4;i++) c[i]=(int)Math.round(MC[kind][i]*m); return c; }
    public String matText(int[] c){ StringBuilder b=new StringBuilder(); for(int i=0;i<4;i++) if(c[i]>0){ if(b.length()>0) b.append(", "); b.append(c[i]).append(' ').append(MAT_NAME[i].toLowerCase()); } return b.toString(); }
    public boolean canPay(int[] c){ for(int i=0;i<4;i++) if(mat[i]+0.001f<c[i]) return false; return true; }
    public void pay(int[] c){ for(int i=0;i<4;i++) mat[i]=Math.max(0,mat[i]-c[i]); }
    public void giveMat(float[] v){ int cap=matCap(); for(int i=0;i<4;i++) mat[i]=Math.min(Math.max(mat[i],cap),mat[i]+v[i]); }
    public static String costText(int[] c){ StringBuilder b=new StringBuilder(); for(int i=0;i<4;i++) if(c[i]>0) b.append(c[i]).append(MAT_TAG[i]).append(' '); return b.toString().trim(); }
    public int troopFood(){ return 8; }
    public int[] troopMat(int cls){ return cls==2?new int[]{8,4,0,0}:cls==3?new int[]{14,0,0,5}:new int[]{8,0,0,3}; }
    public int[] hireMat(){ return new int[]{6,0,0,2}; }
    public int[] crownMat(){ return new int[]{100,150,200,60}; }
    public int[] empireMat(){ return new int[]{800,500,900,500}; }
    static final float[] PRICE={2f,3f,4f,7f};
    public int buyPrice(int r,int q){ return (int)Math.ceil(PRICE[r]*1.4f*q); }
    public int sellPrice(int r,int q){ return (int)(PRICE[r]*0.5f*q); }
    public boolean buyMat(int r,int q){ int c=buyPrice(r,q); if(gold<c||mat[r]+q>matCap()) return false; gold-=c; mat[r]+=q; return true; }
    public boolean sellMat(int r,int q){ if(mat[r]<q) return false; mat[r]-=q; gold+=sellPrice(r,q); return true; }
    public static final float EAT=0.3f;
    public int armyUpkeepMin(){ int n=0; for(Team t:teams) n+=t.soldiers(); for(Own o:owned.values()) n+=o.stock(); return n; }
    void plunder(float[] base,float mult){ float[] v=new float[4]; for(int i=0;i<4;i++) v[i]=base[i]*mult; giveMat(v); }
    String plunderText(float[] v){ StringBuilder b=new StringBuilder(); for(int i=0;i<4;i++) if(v[i]>=1) b.append("+").append((int)v[i]).append(' ').append(MAT_NAME[i]).append("  "); return b.toString().trim(); }
    void looseMats(){ for(int i=0;i<4;i++) mat[i]*=0.8f; }
    void manageMaterials(float dt){
        float[] net=new float[4]; for(Map.Entry<String,Own> e:owned.entrySet()){ World.Poi p=findPoi(e.getKey()); if(p==null) continue; float[] y=yieldOf(p,e.getValue()); for(int i=0;i<4;i++) net[i]+=y[i]; }
        int cap=matCap(); for(int i=0;i<4;i++){ float add=net[i]/60f*dt; if(mat[i]<cap) mat[i]=Math.min(cap,mat[i]+add); }
        int army=armyUpkeepMin(); float eat=army*EAT; net[0]-=eat; float drain=eat/60f*dt; mat[0]-=drain;
        for(int i=0;i<4;i++) matRate[i]=net[i];
        if(mat[0]<=0){ mat[0]=0; if(army>0){ if(!starving){ starving=true; deed(-2f,"Your soldiers starve"); say("FAMINE! Your army is starving - morale collapses. Gather food or sell off troops!"); } hungerT+=dt; desertT+=dt;
                if(hungerT>=15f){ hungerT=0; for(Team t:teams) for(Unit m:t.members) if(m.kind==1&&!m.dead&&!m.undead){ m.hp=Math.max(m.maxhp*0.15f,m.hp-m.maxhp*0.06f); } }
                if(desertT>=40f){ desertT=0; ArrayList<String> ks=new ArrayList<>(); for(Map.Entry<String,Own> e:owned.entrySet()) if(e.getValue().stock()>0) ks.add(e.getKey()); if(!ks.isEmpty()){ Own o=owned.get(ks.get(rng.nextInt(ks.size()))); for(int c=1;c<=3;c++) if(o.troops[c]>0){ o.troops[c]--; break; } say("A hungry soldier deserts the garrison."); } } } }
        else { if(starving){ starving=false; hungerT=desertT=0; say("The army is fed again."); } }
    }
    float incomeOf(World.Poi p,Own o){ float base=p.type==World.T_TOWN?9:p.type==World.T_VILLAGE?5:p.type==World.T_FORT?7:p.type==World.T_CAMP?3:2;
        return base*BOON_INC[boonOf(p)]*(1+0.35f*o.market+0.12f*o.sanctum+0.12f*o.forge)*(1+0.02f*p.level)*(1+(Terrain.GOLD[p.biome]-1f)*0.8f)*(o.special==3?1.55f:1f)*Morality.TAX_GOLD[taxPolicy]*(0.7f+0.5f*o.loy/100f)*modIncomeMul()*(1f+0.05f*pk(Trees.D_TAX)+0.10f*pk(Trees.D_PRINCE))*folk.legacy.mul("income")*townEvents.incomeMul(p.id)*(o.depop>0?0.4f:1f)*feats.incomeMul(); }
    public World.Poi findPoi(String id){ String[] s=id.split(","); return world.poiOfRegion(Integer.parseInt(s[0]),Integer.parseInt(s[1])); }
    public float defenseOf(World.Poi p,Own o){ float d=defenseOf0(p,o); d*=1f+0.08f*pk(Trees.T_MASON); if(boonOf(p)==4) d*=1.25f; d+=o.barracks*28f*0.25f*pk(Trees.T_DRILL); if(mods.containsKey("fortify")) d*=1.5f; return d; }
    public float defenseOf0(World.Poi p,Own o){ float d=25+o.walls*35+o.barracks*28+o.keep*45+p.level*5+o.stock()*(3+p.level)+(o.special==1?70:o.special==2?45:o.special==6?15:0);
        for(Team t:teams) if(t.order==O_GARRISON&&p.id.equals(t.targetPoi)&&dist2xz(t.x,t.z,p.x,p.z)<30*30) for(Unit m:t.members) if(!m.dead&&!m.down) d+=4+m.level*(m.kind==0?5:2.5f); return d; }

    // ---------- main update ----------
    public void update(float dt){ if(shake>0f) shake=Math.max(0f,shake-dt*1.4f);
        if(paused||gameOver) return; dt=Math.min(dt,0.05f); playTime+=dt; time+=dt;
        for(int i=0;i<logT.size();i++){ logT.set(i,logT.get(i)-dt); } while(!logT.isEmpty()&&logT.get(0)<=0){ log.remove(0); logT.remove(0); }
        manageSpawns(dt); specialTick(dt); lootTick(dt); manageEconomy(dt); manageTeams(dt); eventsTick(dt);
        for(int i=0;i<units.size();i++){ Unit u=units.get(i); if(!u.dead) updateUnit(u,dt); }
        separate(); sea.tick(dt); bases.tick(dt); float corpseLife=corpses.isEmpty()?3.6f:(necro.keepsCorpses()?18f:3.6f); for(int i=corpses.size()-1;i>=0;i--){ Corpse cp=corpses.get(i); cp.age+=dt; if(cp.age>corpseLife) corpses.remove(i); }
        for(int i=units.size()-1;i>=0;i--){ Unit u=units.get(i); if(u.dead){ u.reviveT-=0; if(u.kind!=0){ if(u.hp<=0&&u.inWorld&&corpses.size()<40) corpses.add(new Corpse(u)); units.remove(i); } else if(u.kind==0&&!units.contains(u)) {} } }
        updateProjs(dt);
        for(int i=fxs.size()-1;i>=0;i--){ if((fxs.get(i).life-=dt)<=0) fxs.remove(i); }
        for(int i=texts.size()-1;i>=0;i--){ FText t=texts.get(i); t.life-=dt; t.y+=dt*1.2f; if(t.life<=0) texts.remove(i); }
        checkCaptures(); checkPartyWipe(dt);
        if(active==null||active.dead||active.down) switchHero(1);
        pruneTeams();
    }
    void pruneTeams(){ for(int i=teams.size()-1;i>=0;i--){ Team t=teams.get(i); for(int k=t.members.size()-1;k>=0;k--){ Unit m=t.members.get(k); if(m.dead&&m.kind!=0) t.members.remove(k); } if(t.members.isEmpty()&&!(t.crew&&sea.boarding!=null)){ teams.remove(i); continue; } if(t.leader!=null&&!t.members.contains(t.leader)) t.leader=firstHero(t); } }

    void manageEconomy(float dt){
        incomeT+=dt; float perMin=0; manageMaterials(dt);
        for(Map.Entry<String,Own> e:owned.entrySet()){ World.Poi p=findPoi(e.getKey()); float inc=incomeOf(p,e.getValue())*destiny.incomeMul(); perMin+=inc*6; e.getValue().acc+=inc*dt/10f; if(e.getValue().acc>=1){ int g=(int)e.getValue().acc; e.getValue().acc-=g; gold+=g; } }
        tributeT+=dt; if(tributeT>=1f){ float tr=tributePerMin()/60f*tributeT; tributeT=0; tributeAcc+=tr; if(tributeAcc>=1f){ int gi=(int)tributeAcc; tributeAcc-=gi; gold+=gi; } }
        incomePerMin=perMin+tributePerMin()+routesGoldPerMin();
        for(Map.Entry<String,Own> e:owned.entrySet()){ Own o=e.getValue(); int cap=resCap(o); if(o.stock()<cap&&mat[0]>=4){ o.prod+=dt*(1+0.6f*o.barracks); if(o.prod>=90){ o.prod=0; mat[0]-=4; o.troops[1+(o.stock()%3)]++; } } }
        raidT-=dt; if(raidT<=0&&!owned.isEmpty()){ raidT=110+rng.nextFloat()*90; scheduleRaid(); }
        else if(raidT<=0) raidT=60;
    }
    void resolveRaid(){
        ArrayList<String> ids=new ArrayList<>(owned.keySet()); String id=ids.get(rng.nextInt(ids.size())); World.Poi p=findPoi(id); Own o=owned.get(id);
        float strength=p.level*16f*(0.6f+rng.nextFloat()*0.9f)+ownedCount()*4f; float def=defenseOf(p,o);
        if(def>=strength){ say("Raiders attacked "+p.name+" and were repelled!"); gainXp(active,(long)(strength)); }
        else { int stolen=(int)(gold*0.2f); gold-=stolen; if(active!=null) snd(Sfx.HORN,active.x,active.z); say("RAIDERS overran "+p.name+"! Settlement lost, "+stolen+"g stolen."); owned.remove(id); cleared.remove(id); garrisons.remove(id); }
    }

    public float dayFrac(){ return (time%480f)/480f; }

    void manageSpawns(float dt){
        Unit a=active; if(a==null) return;
        // POI garrisons
        int rx=World.floorDiv(a.x,World.REG),rz=World.floorDiv(a.z,World.REG);
        for(int i=rx-1;i<=rx+1;i++)for(int j=rz-1;j<=rz+1;j++){
            World.Poi p=world.poiOfRegion(i,j); if(p==null||p.id==null||p.name==null) continue;
            float d=p.dist(a.x,a.z); ArrayList<Unit> gar=garrisons.get(p.id);
            boolean needs=false;
            if((p.type==World.T_CAMP||p.type==World.T_RUIN||p.type==World.T_FORT)&&!cleared.contains(p.id)) needs=true;
            if((p.type==World.T_TOWN||p.type==World.T_VILLAGE)&&hostile.contains(p.id)) needs=true;
            if(needs&&gar==null&&d<75) spawnGarrison(p);
            if(gar!=null&&d>170&&!hostile.contains(p.id)){ for(Unit u:gar){ u.dead=true; } garrisons.remove(p.id); }
        }
        // wild
        wildT-=dt; if(wildT<=0){ wildT=2.5f; int wild=0; for(Unit u:units) if(u.kind==2&&u.home==null&&!u.prey()) wild++;
            if(wild<9) spawnWild(a);
            for(Unit u:units) if(u.kind==2&&u.home==null){ float dx=u.x-a.x,dz=u.z-a.z; if(dx*dx+dz*dz>130*130) u.dead=true; } }
        wildlifeT-=dt; if(wildlifeT<=0){ wildlifeT=3f; int np=0; for(Unit u:units) if(u.prey()&&!u.dead) np++; if(np<7) spawnPrey(a); }
    }
    List<Unit> buildGarrison(World.Poi p){
        ArrayList<Unit> g=new ArrayList<>(); int n=Math.min(14,4+p.level/2+(p.type==World.T_FORT?3:0));
        if(p.type==World.T_TOWN||p.type==World.T_VILLAGE) n=Math.min(12,4+p.level/2);
        for(int i=0;i<n;i++){
            float ang=rng.nextFloat()*6.28f,d=3+rng.nextFloat()*7; float x=p.x+(float)Math.cos(ang)*d,z=p.z+(float)Math.sin(ang)*d;
            int type; int lv=Math.max(1,p.level+rng.nextInt(2)-(lordUnrest.containsKey(p.id)?2:0));
            switch(p.type){
                case World.T_RUIN: if(World.isLair(p)){ type=lairFoe(p.biome,i,lv); break; } type=lv<6?(i%3==0?Defs.WRAITH:Defs.SKELETON):(i%3==0?Defs.DMAGE:(i%3==1?Defs.WRAITH:Defs.SKELETON)); break;
                case World.T_FORT: type=i%4==0?Defs.BARCHER:(lv>8?Defs.ORC:Defs.BANDIT); break;
                case World.T_CAMP: type=lv<4?(i%2==0?Defs.BANDIT:Defs.GOBLIN):lv<9?(i%3==0?Defs.BARCHER:i%3==1?Defs.ORC:Defs.BANDIT):(i%3==0?Defs.DMAGE:i%3==1?Defs.TROLL:Defs.ORC); break;
                default: type=Defs.GUARD_UNIT; }
            Unit u=makeFoe(type,lv,x,z); u.home=p.id; u.homeX=p.x;u.homeZ=p.z;
            if(i==0&&p.type!=World.T_TOWN&&p.type!=World.T_VILLAGE){ u.boss=true; u.cls=p.type==World.T_FORT?Defs.WARLORD:p.type==World.T_RUIN?(p.level>6?Defs.GOLEM:Defs.WRAITH):(p.level>6?Defs.TROLL:Defs.WARLORD); u.name=World.isLair(p)?World.LAIR_BOSS[p.biome]:"Chief "+Defs.FOE[u.cls].name; if(World.isLair(p)) u.cls=lairBossCls(p.biome); u.maxhp=computeMaxHp(u); u.hp=u.maxhp; u.speed=Defs.FOE[u.cls].speed; }
            g.add(u);
        }
        return g; }
    static int lairFoe(int b,int i,int lv){ switch(b){
        case World.B_ICE: return i%3==0?Defs.WRAITH:(i%3==1&&lv>=5?Defs.TROLL:Defs.WOLF);
        case World.B_VOLCANIC: return i%3==0&&lv>=6?Defs.GOLEM:(i%3==1&&lv>=6?Defs.WYVERN:Defs.ORC);
        case World.B_SWAMP: return i%3==0?Defs.DMAGE:(i%3==1?Defs.SKELETON:Defs.GOBLIN);
        case World.B_FEY: return i%2==0?Defs.WRAITH:Defs.DMAGE;
        case World.B_JUNGLE: return i%3==0?Defs.BARCHER:(i%3==1?Defs.BEAR:Defs.WOLF);
        case World.B_BADLANDS: return i%3==0?Defs.TROLL:(i%3==1?Defs.ORC:Defs.BANDIT);
        default: return i%3==0?Defs.ORC:(i%3==1?Defs.WOLF:Defs.BANDIT); } }
    static int lairBossCls(int b){ switch(b){ case World.B_ICE: case World.B_FEY: return Defs.WRAITH; case World.B_VOLCANIC: return Defs.GOLEM; case World.B_SWAMP: return Defs.DMAGE; case World.B_JUNGLE: return Defs.BEAR; case World.B_BADLANDS: return Defs.TROLL; default: return Defs.WARLORD; } }
    void spawnGarrison(World.Poi p){ List<Unit> l=buildGarrison(p); ArrayList<Unit> g=new ArrayList<>(l); garrisons.put(p.id,g); units.addAll(g); }
    public float garrisonPower(World.Poi p){ List<Unit> l=buildGarrison(p); float hp=0,dm=0; for(Unit u:l){ hp+=u.hp*(1+armor(u)/(armor(u)+40)); dm+=atkDamage(u); } return hp*dm; }
    public float teamPower(Team t){ float hp=0,dm=0; for(Unit u:t.members){ if(u.dead||u.down) continue; hp+=u.hp*(1+armor(u)/(armor(u)+40)); dm+=atkDamage(u)*(u.kind==0?1.2f:1f); } return hp*dm; }
    void spawnWild(Unit a){
        float ang=rng.nextFloat()*6.28f,d=48+rng.nextFloat()*20; float x=a.x+(float)Math.cos(ang)*d,z=a.z+(float)Math.sin(ang)*d;
        if(!world.walkable(x,z)) return; World.Poi near=world.nearestPoi(x,z,48); if(near!=null) return;
        int b=world.biome(x,z); float dist=(float)Math.sqrt(x*x+z*z); int lv=Math.max(1,1+(int)(dist/130f)+rng.nextInt(3)-1);
        if(ownedNear(x,z)) return; int type,count=1;
        float r=rng.nextFloat();
        switch(b){ case World.B_SNOW: type=lv>8&&r<0.35f?Defs.TROLL:Defs.WOLF; count=type==Defs.WOLF?3:1; break;
            case World.B_FOREST: type=r<0.45f?Defs.WOLF:r<0.7f?Defs.BEAR:Defs.BANDIT; count=type==Defs.WOLF?3:type==Defs.BANDIT?2:1; break;
            case World.B_DESERT: type=r<0.4f?Defs.BANDIT:r<0.7f?Defs.ORC:Defs.BARCHER; count=2; break;
            case World.B_ROCK: type=r<0.5f?Defs.GOBLIN:r<0.8f?Defs.TROLL:Defs.WYVERN; if(type==Defs.WYVERN&&lv<8) type=Defs.GOBLIN; count=type==Defs.GOBLIN?3:1; break;
            case World.B_SWAMP: type=r<0.4f?Defs.SKELETON:r<0.75f?Defs.GOBLIN:Defs.DMAGE; count=type==Defs.DMAGE?1:3; break;
            case World.B_JUNGLE: type=r<0.4f?Defs.BEAR:r<0.7f?Defs.WOLF:Defs.BARCHER; count=type==Defs.BEAR?2:3; break;
            case World.B_SAVANNA: type=r<0.5f?Defs.WOLF:r<0.8f?Defs.BANDIT:Defs.ORC; count=type==Defs.WOLF?4:2; break;
            case World.B_BADLANDS: type=r<0.4f?Defs.ORC:r<0.75f?Defs.BANDIT:Defs.TROLL; if(type==Defs.TROLL&&lv<5) type=Defs.ORC; count=type==Defs.TROLL?1:3; break;
            case World.B_VOLCANIC: type=r<0.35f?Defs.ORC:r<0.7f?Defs.WYVERN:Defs.GOLEM; if(type!=Defs.ORC&&lv<6) type=Defs.ORC; count=type==Defs.ORC?3:1; break;
            case World.B_ICE: type=r<0.5f?Defs.WOLF:r<0.8f?Defs.TROLL:Defs.WRAITH; if(type!=Defs.WOLF&&lv<5) type=Defs.WOLF; count=type==Defs.WOLF?4:1; break;
            case World.B_FEY: type=r<0.6f?Defs.WRAITH:Defs.DMAGE; count=r<0.6f?2:1; break;
            default: type=r<0.55f?Defs.WOLF:r<0.8f?Defs.BANDIT:Defs.GOBLIN; count=type==Defs.WOLF?2:2; }
        float r2=rng.nextFloat();
        if(type==Defs.WOLF&&r2<0.3f){ type=(b==World.B_SWAMP||b==World.B_FOREST||b==World.B_JUNGLE)?Defs.SPIDER:(b==World.B_SNOW||b==World.B_ICE)?Defs.FOX:b==World.B_SAVANNA?Defs.BULL:(b==World.B_JUNGLE||b==World.B_FEY)?Defs.WASP:Defs.RAT; if(type==Defs.BULL) count=1; }
        else if(type==Defs.BEAR&&r2<0.3f){ type=Defs.BULL; count=1; }
        else if(type==Defs.GOBLIN&&r2<0.3f){ type=b==World.B_SWAMP?Defs.SPIDER:Defs.RAT; }
        else if(type==Defs.BARCHER&&r2<0.3f){ type=Defs.WASP; count=3; }
        for(int i=0;i<count;i++){ Unit fu=makeFoe(type,lv,x+rng.nextFloat()*3,z+rng.nextFloat()*3); if(i==0) champs.maybe(fu); units.add(fu); }
    }
    boolean ownedNear(float x,float z){ for(String id:owned.keySet()){ World.Poi p=findPoi(id); if(p.dist(x,z)<90) return true; } return false; }

    void checkCaptures(){
        for(Iterator<Map.Entry<String,ArrayList<Unit>>> it=garrisons.entrySet().iterator();it.hasNext();){
            Map.Entry<String,ArrayList<Unit>> e=it.next(); boolean alive=false; for(Unit u:e.getValue()) if(!u.dead){ alive=true; break; }
            if(!alive){ World.Poi p=findPoi(e.getKey()); it.remove(); capture(p,true); } }
    }

    void checkPartyWipe(float dt){
        boolean any=false; for(Unit h:roster) if(!h.dead&&!h.down) any=true;
        if(!any){ float dx0=active!=null?active.x:restX,dz0=active!=null?active.z:restZ; sea.onWipe(); float[] rp=bases.respawnPoint(dx0,dz0); boolean church=rp!=null; if(church){ restX=rp[0]; restZ=rp[1]; lastRest=bases.lastRespawn; }
            int lost=church?gold/10:gold/5; gold-=lost; say(church?"Your heroes fell. You wake at "+lastRest+" ("+lost+"g given in tithe).":"Your heroes fell. You wake at "+lastRest+" ("+lost+"g lost)."); Team home=roster.get(0).team;
            for(Unit h:roster){ h.down=false;h.dead=false;h.hp=h.maxhp*0.6f; h.x=restX+rng.nextFloat()*2;h.z=restZ+rng.nextFloat()*2;h.y=world.height(h.x,h.z); if(h.team!=home) moveHero(h,home); }
            home.x=restX; home.z=restZ; home.order=O_HOLD; home.real=false; for(Unit m:home.members) removeUnit(m); materialize(home); setActive(roster.get(0)); for(Unit u:units) if(u.kind==2&&u.home==null) u.dead=true; for(Unit u:units) if(u.kind==2) u.target=null; }
        for(Unit h:roster){ if(h.down){ h.reviveT-=dt*(1f+0.25f*lrk(h,Trees.P_SANCT)); if(h.reviveT<=0){ h.down=false; h.hp=h.maxhp*0.4f; say(h.name+" gets back up."); } } }
    }
    public void switchHero(int dir){
        if(roster.isEmpty()) return; int i=Math.max(0,roster.indexOf(active)); for(int k=1;k<=roster.size();k++){ Unit h=roster.get(((i+dir*k)%roster.size()+roster.size())%roster.size()); if(!h.dead&&!h.down&&(h.team==null||!h.team.crew)){ setActive(h); return; } } }
    public void setActive(Unit u){
        if(u==null) return; if(u.team!=null&&u.team.crew&&u!=active){ say(u.name+" is at his post aboard ship. Recall him from the Crews screen first."); return; } Team prev=active!=null?active.team:null; active=u; u.hasGoal=false; Team t=u.team;
        if(t!=null){ if(t.leader!=u&&u.kind==0) t.leader=u; if(!t.real) materialize(t); if(prev!=null&&prev!=t&&prev.leader==null&&false){} }
        if(!u.inWorld) addUnit(u); }
    public void restAt(World.Poi p){
        for(Unit h:roster){ h.hp=h.maxhp; h.down=false; h.dead=false; h.sk1=h.sk2=0; }
        for(Team t:teams) for(Unit m:t.members) if(m.kind==1&&t.x>0-1e9f&&dist2xz(t.x,t.z,p.x,p.z)<60*60) m.hp=m.maxhp;
        lastRest=p.name; restX=p.x+2; restZ=p.z+2; recruitSeed++; say("You rest at "+p.name+". Heroes restored."); }
    static float dist2xz(float ax,float az,float bx,float bz){ return (ax-bx)*(ax-bx)+(az-bz)*(az-bz); }
    public boolean hireAny(){ return false; }

    // ---------- unit update ----------
    void updateUnit(Unit u,float dt){
        u.atkCd-=dt; u.artCd-=dt; u.artAnim-=dt; u.sk1-=dt; u.sk2-=dt; u.stun-=dt; u.guard-=dt; u.warcry-=dt; u.flash-=dt; u.hitT-=dt; u.attackAnim-=dt; u.lastDmgT+=dt; u.mv-=dt;
        if(u.life>0){ u.life-=dt; if(u.life<=0){ u.dead=true; return; } }
        u.terrT-=dt; if(u.terrT<=0){ u.terrT=0.25f+0.1f*rng.nextFloat(); int nb=world.biome(u.x,u.z); if(u==active&&nb!=u.terr){ enterTerrain(nb); questTerrain(nb); } u.terr=nb; }
        if(u.kind!=2&&!u.down) terrainEffects(u,dt);
        if(u.poison>0){ u.poison-=dt; hurt(null,u,u.poisonDps*dt,0x60c040,false); if(u.dead) return; }
        augStatus(u,dt); if(u.dead) return; combatTick(u,dt); if(u.dead) return;
        if(u.kind==0&&u.lastDmgT>5f&&u.hp<u.maxhp) u.hp=Math.min(u.maxhp,u.hp+u.maxhp*0.01f*dt);
        if(u.kind==0){ u.amT-=dt; if(u.amT<=0){ u.amT=1f; Aug.apply(u); bonds.overlay(u); trials.overlay(u); camp.overlay(u); destiny.overlay(u); bestiary.overlay(u); if(u.hp>u.maxhp) u.hp=u.maxhp; } }
        if(u.stun>0) return;
        if(u.kind==2) aiEnemy(u,dt); else aiAlly(u,dt);
        float h=world.height(u.x,u.z);
        if(u.kind!=2){ float th=world.terrainHeight(u.x,u.z); boolean sw=th<-0.9f&&!u.riding&&world.decks.length==0; if(sw!=u.swim){ u.swim=sw; if(sw) u.enterT=0.45f; else u.exitT=0.6f; if(u==active) snd(Sfx.SPLASH,u.x,u.z); fx(1,u.x,-0.25f,u.z,0f,0f,1.6f,0.6f,0xb0d8ff); } if(sw){ h=-0.7f+(float)Math.sin(time*2.4f+u.x)*0.05f; u.swimT-=dt; if(u.swimT<=0f){ u.swimT=u.mv>0?0.3f:0.8f; fx(1,u.x,-0.25f,u.z,0f,0f,0.8f,0.5f,0xb0d8ff); } } if(!sw&&th<-0.25f&&u.mv>0f&&!u.riding){ u.swimT-=dt; if(u.swimT<=0f){ u.swimT=0.28f; fx(1,u.x,-0.25f,u.z,0f,0f,0.7f,0.45f,0xb0d8ff); } } } else u.swim=false;
        u.y+=(h-u.y)*Math.min(1,dt*(u.swim?6f:14f));
        if(!u.swim){ if(u.y<h-0.04f) u.y=h-0.04f; else if(u.y>h+0.35f&&u.exitT<=0f) u.y=h+0.35f; } /* smoothing may lag a step down, but never lets a fast unit sink into the slope it is climbing */
    }
    // ---------- rival lords & diplomacy ----------
    public static final int ST_NEUTRAL=0,ST_WAR=1,ST_ALLY=2,ST_VASSAL=3; public static final String[] ST_NAME={"Neutral","AT WAR","Allied","Vassal"};
    public final int[] rel=new int[Defs.REALM.length],stance=new int[Defs.REALM.length],taken=new int[Defs.REALM.length]; boolean relInit;
    static final String[] LORD_TITLE={"Duke","Baron","Count","Margrave","Grand Prince","High King","Warlord","Archduke"};
    public String lordName(int r){ Random q=new Random(world.seed*131L+r*977L+lordEpoch[r]*7919L); return LORD_TITLE[q.nextInt(LORD_TITLE.length)]+" "+FN[q.nextInt(FN.length)]+" "+EPI[q.nextInt(EPI.length)]; }
    void initRelations(){ if(relInit) return; relInit=true; for(int r=0;r<rel.length;r++){ Random q=new Random(world.seed*7L+r*31L); rel[r]=q.nextInt(31)-15; } }
    public int giftCost(int r){ return (int)((150+60*ownedCount())*Morality.giftCostMul(align)*(1f-0.08f*pk(Trees.D_TONGUE))); }
    public int allianceCost(int r){ return (int)((500+120*ownedCount())*Morality.allianceCostMul(align)*(1f-0.08f*pk(Trees.D_TONGUE))); }
    public int truceCost(int r){ return 300+150*taken[r]+40*ownedCount(); }
    public boolean giveGift(int r){ int c=giftCost(r); if(gold<c||stance[r]==ST_VASSAL) return false; gold-=c; rel[r]=Math.min(100,rel[r]+15); deed(0.8f,"Generous gift to "+Defs.REALM[r]); say("Your gift pleases "+lordName(r)+" of "+Defs.REALM[r]+" (relations "+rel[r]+")."); return true; }
    public boolean proposeAlliance(int r){ int c=allianceCost(r); if(stance[r]!=ST_NEUTRAL||rel[r]<50||gold<c) return false; gold-=c; stance[r]=ST_ALLY; say(lordName(r)+" of "+Defs.REALM[r]+" signs an ALLIANCE with you! Allies defend your borders and send trade."); return true; }
    public boolean buyTruce(int r){ int c=truceCost(r); if(stance[r]!=ST_WAR||gold<c) return false; gold-=c; stance[r]=ST_NEUTRAL; rel[r]=Math.max(rel[r],-5); deed(2f,"Sought peace with "+Defs.REALM[r]); say("Truce bought: "+Defs.REALM[r]+" lays down its banners."); return true; }
    void relationsOnConquest(World.Poi p,boolean fought){ int r=realmOf(p); initRelations(); if(!fought) return; taken[r]++;
        if(stance[r]==ST_ALLY){ deed(-12f,"Betrayed your ally "+lordName(r)); say("You betrayed your ally "+lordName(r)+"! The alliance is shattered."); rel[r]=Math.max(-100,rel[r]-70); stance[r]=ST_WAR; }
        else if(stance[r]!=ST_VASSAL){ rel[r]=Math.max(-100,rel[r]-20); if(stance[r]!=ST_WAR){ stance[r]=ST_WAR; say(lordName(r)+" of "+Defs.REALM[r]+" declares WAR on you!"); } }
        if(stance[r]==ST_WAR&&taken[r]>=Morality.vassalAfter(align)){ stance[r]=ST_VASSAL; rel[r]=100; say(lordName(r)+" kneels! "+Defs.REALM[r]+" becomes your VASSAL and will pay tribute."); } }
    public int allies(){ int n=0; for(int s:stance) if(s==ST_ALLY) n++; return n; }
    public int vassals(){ int n=0; for(int s:stance) if(s==ST_VASSAL) n++; return n; }
    float tributeAcc; float tributeT; public float tributePerMin(){ float t=0; for(int r=0;r<stance.length;r++){ if(stance[r]==ST_VASSAL) t+=25*Math.max(1,taken[r])*Morality.tributeMul(align); else if(stance[r]==ST_ALLY) t+=60; } return t; }
    void scheduleRaid(){ ArrayList<String> ids=new ArrayList<>(owned.keySet()); if(ids.isEmpty()) return; initRelations(); String id=ids.get(rng.nextInt(ids.size())); World.Poi p=findPoi(id); if(p==null) return;
        float[] w=new float[Defs.REALM.length]; float tot=0; for(int k=0;k<8;k++){ double a=k*Math.PI/4; int r=world.realmAt(p.x+(float)Math.cos(a)*500,p.z+(float)Math.sin(a)*500); if(stance[r]==ST_ALLY||stance[r]==ST_VASSAL) continue; w[r]+=stance[r]==ST_WAR?3f:rel[r]<0?2f:1f; }
        for(float f:w) tot+=f; int realm=-1; if(tot>0){ float t=rng.nextFloat()*tot; for(int r=0;r<w.length;r++){ t-=w[r]; if(t<=0){ realm=r; break; } } }
        float strength=p.level*16f*(0.6f+rng.nextFloat()*0.9f)+ownedCount()*4f; if(realm>=0){ initPowers(); strength*=stance[realm]==ST_WAR?1.3f:0.9f+0.004f*taken[realm]*10; strength*=0.7f+0.4f*lordPower[realm]; strength*=intrigue.strengthMul(realm); }
        for(Ev e:events) if(e.type==EV_RAID&&id.equals(e.poiId)) return;
        Ev e=new Ev(); e.type=EV_RAID; e.poiId=id; e.realm=realm; e.strength=strength; e.x=p.x; e.z=p.z; e.y=p.y; e.ttl=40f; events.add(e);
        String who=realm>=0?lordName(realm)+" of "+Defs.REALM[realm]:"A band of marauders"; String dirTxt="";
        if(active!=null&&dist2xz(active.x,active.z,p.x,p.z)<380f*380f){ float base=rng.nextFloat()*6.28f; int lv=Math.max(1,p.level); int n=Math.max(3,Math.min(14,Math.round(strength/16f)));
            for(int tr=0;tr<12;tr++){ float a0=base+tr*0.52f,d0=150f+rng.nextFloat()*25f; float sx=p.x+(float)Math.cos(a0)*d0,sz=p.z+(float)Math.sin(a0)*d0; if(!world.walkable(sx,sz)) continue; e.march=new ArrayList<>(); e.marchN0=n; e.ttl=150f;
                for(int i=0;i<n;i++){ float ox=sx+(rng.nextFloat()-0.5f)*10f,oz=sz+(rng.nextFloat()-0.5f)*10f; if(!world.walkable(ox,oz)){ ox=sx; oz=sz; } Unit u=makeFoe(raiderType(lv,i),lv,ox,oz); u.home="march:"+p.id; u.homeX=p.x; u.homeZ=p.z; if(i==0){ u.name="Captain of "+(realm>=0?Defs.REALM[realm]:"the marauders"); u.maxhp*=1.8f; u.hp=u.maxhp; } units.add(u); e.march.add(u); }
                String[] dirs={"E","SE","S","SW","W","NW","N","NE"}; dirTxt=" from the "+dirs[((int)Math.round(Math.atan2(sz-p.z,sx-p.x)/(Math.PI/4))+8)%8]; break; } }
        say("WARNING: "+who+" marches on "+p.name+dirTxt+"! "+(e.march!=null?"A warband of "+e.marchN0+" is on the road - intercept it or hold the walls!":"Arrival in 40s - hold the line!")); if(active!=null) snd(Sfx.HORN,active.x,active.z); }
    // ---------- trade routes ----------
    /** Position of cart i on route r (carts shuttle back and forth); out={x,z,dirx,dirz}. */
    public int cartCount(Route r){ return Math.max(1,Math.min(4,1+(int)(r.dist/250f))); }
    public boolean cartPos(Route r,int i,float[] out){ World.Poi pa=findPoi(r.a),pb=findPoi(r.b); if(pa==null||pb==null) return false; float L=Math.max(40f,(float)Math.sqrt(dist2xz(pa.x,pa.z,pb.x,pb.z))); int n=cartCount(r);
        float ph=(playTime*5f/L+(float)i/n)%1f; boolean back=(i&1)==1; float f=back?1f-ph:ph; float dx=pb.x-pa.x,dz=pb.z-pa.z; float l=(float)Math.sqrt(dx*dx+dz*dz); if(l<1e-3f) return false; out[0]=pa.x+dx*f; out[1]=pa.z+dz*f; out[2]=(back?-dx:dx)/l; out[3]=(back?-dz:dz)/l; return true; }
    public static final class Route { public String a,b; public float dist,susp,ambT=120f; public Ev ev; }
    public final ArrayList<Route> routes=new ArrayList<>(); float routeAcc;
    public int routeCap(){ int c=1; for(Own o:owned.values()) c+=o.market; return Math.min(12,c); }
    public Route routeOf(String a,String b){ for(Route r:routes) if((r.a.equals(a)&&r.b.equals(b))||(r.a.equals(b)&&r.b.equals(a))) return r; return null; }
    public float routeDist(World.Poi a,World.Poi b){ return (float)Math.sqrt(dist2xz(a.x,a.z,b.x,b.z)); }
    public int routeCost(World.Poi a,World.Poi b){ return 100+(int)(routeDist(a,b)*0.25f); }
    public boolean canRoute(World.Poi a,World.Poi b){ return a!=null&&b!=null&&!a.id.equals(b.id)&&owned.containsKey(a.id)&&owned.containsKey(b.id)&&routeDist(a,b)<=900f&&routeOf(a.id,b.id)==null&&routes.size()<routeCap(); }
    public boolean openRoute(World.Poi a,World.Poi b){ if(!canRoute(a,b)) return false; int c=routeCost(a,b); if(gold<c) return false; gold-=c; Route r=new Route(); r.a=a.id; r.b=b.id; r.dist=routeDist(a,b); r.ambT=90f+rng.nextFloat()*90f; routes.add(r); say("Trade route opened between "+a.name+" and "+b.name+"."); return true; }
    public void closeRoute(Route r){ routes.remove(r); if(r.ev!=null){ events.remove(r.ev); for(Unit u:r.ev.guards) u.home=null; } }
    /** Number of settlements linked into one connected trade network with the given one (routes that are suspended still link). */
    public int networkSize(String poiId){ HashSet<String> seen=new HashSet<>(); ArrayList<String> q=new ArrayList<>(); seen.add(poiId); q.add(poiId); for(int i=0;i<q.size();i++){ String c=q.get(i); for(Route r:routes){ String o=r.a.equals(c)?r.b:(r.b.equals(c)?r.a:null); if(o!=null&&seen.add(o)) q.add(o); } } return seen.size(); }
    /** Chained routes earn more: +15% per settlement beyond the first pair in the network, capped at +90%. */
    public float chainMul(Route r){ return 1f+Math.min(0.9f,0.15f*Math.max(0,networkSize(r.a)-2)); }
    public float routeGoldPerMin(Route r){ if(r.susp>0) return 0; Own oa=owned.get(r.a),ob=owned.get(r.b); if(oa==null||ob==null) return 0; return (5f+0.012f*r.dist+2f*(oa.market+ob.market))*folk.legacy.mul("route")*chainMul(r); }
    public float routeBonus(String poiId){ float b=0; for(Route r:routes) if(r.susp<=0&&(r.a.equals(poiId)||r.b.equals(poiId))) b+=0.12f; if(b>0&&networkSize(poiId)>=4) b+=0.05f*Math.min(4,networkSize(poiId)-3); return Math.min(0.55f,b); }
    public float routesGoldPerMin(){ float s=0; for(Route r:routes) s+=routeGoldPerMin(r); return s; }
    void routesTick(float dt){
        routeAcc+=routesGoldPerMin()/60f*dt; if(routeAcc>=1f){ int gi=(int)routeAcc; routeAcc-=gi; gold+=gi; }
        for(int i=routes.size()-1;i>=0;i--){ Route r=routes.get(i); World.Poi pa=findPoi(r.a),pb=findPoi(r.b);
            if(!owned.containsKey(r.a)||!owned.containsKey(r.b)||pa==null||pb==null){ say("A trade route collapsed: a terminus was lost."); closeRoute(r); continue; }
            if(r.susp>0) r.susp-=dt;
            if(r.ev!=null){ boolean alive=false; for(Unit u:r.ev.guards) if(!u.dead) alive=true; if(!alive){ r.ev=null; say("The road to "+pb.name+" is safe again."); } else if(!events.contains(r.ev)){ for(Unit u:r.ev.guards) u.home=null; r.ev=null; r.susp=180f; say("Your caravan between "+pa.name+" and "+pb.name+" was plundered. Trade is suspended for 3 minutes."); } continue; }
            r.ambT-=dt; if(r.ambT>0) continue; r.ambT=180f+rng.nextFloat()*120f; if(r.susp>0||rng.nextFloat()>0.4f) continue;
            float x=pa.x,z=pa.z; for(int t=0;t<16;t++){ float f=0.2f+0.6f*rng.nextFloat(); x=pa.x+(pb.x-pa.x)*f+rng.nextFloat()*30f-15f; z=pa.z+(pb.z-pa.z)*f+rng.nextFloat()*30f-15f; if(world.walkable(x,z)&&world.biome(x,z)!=World.B_WATER) break; }
            if(active!=null&&world.walkable(x,z)&&dist2xz(active.x,active.z,x,z)<260f*260f){ int lv=Math.max(1,(pa.level+pb.level)/2); int n=3+rng.nextInt(3); Ev e=new Ev(); e.type=EV_CARAVAN; e.x=x; e.z=z; e.y=world.height(x,z); e.ttl=150f; e.poiId=null;
                for(int k=0;k<n;k++){ Unit u=makeFoe(k%3==0?Defs.BARCHER:Defs.BANDIT,lv,x+rng.nextFloat()*8-4,z+rng.nextFloat()*8-4); u.home="road:"+r.a; u.homeX=x; u.homeZ=z; units.add(u); e.guards.add(u); }
                events.add(e); r.ev=e; say("BANDITS ambush your caravan on the road between "+pa.name+" and "+pb.name+"! Drive them off!"); if(active!=null) snd(Sfx.HORN,active.x,active.z); }
            else if(rng.nextFloat()<0.5f){ r.susp=120f; say("Bandits robbed your caravan between "+pa.name+" and "+pb.name+". Trade is suspended for 2 minutes."); } } }
    // ---------- wars between lords ----------
    public final float[] lordPower=new float[Defs.REALM.length]; boolean powInit; public final HashMap<String,Integer> lordHeld=new HashMap<>(); public final HashMap<String,Float> lordUnrest=new HashMap<>(); public final ArrayList<String> lordLog=new ArrayList<>(); float lordT=75f;
    public int realmOf(World.Poi p){ Integer r=lordHeld.get(p.id); return r!=null?r:p.realm; }
    void initPowers(){ if(powInit) return; powInit=true; for(int r=0;r<lordPower.length;r++){ Random q=new Random(world.seed*29L+r*613L); lordPower[r]=0.8f+q.nextFloat()*0.5f; } }
    public int heldNear(int r){ int n=0; for(Map.Entry<String,Integer> e:lordHeld.entrySet()) if(e.getValue()==r) n++; return n; }
    void lordLogAdd(String s){ lordLog.add(0,s); while(lordLog.size()>14) lordLog.remove(lordLog.size()-1); }
    public float unrestOf(World.Poi p){ Float f=lordUnrest.get(p.id); return f==null?0f:f; }
    public int fundCost(int r){ return 250+80*ownedCount(); }
    public int sabotageCost(int r){ return 300+100*ownedCount(); }
    public boolean fundLord(int r){ int c=fundCost(r); if(gold<c||stance[r]==ST_VASSAL) return false; initPowers(); gold-=c; lordPower[r]=Math.min(3f,lordPower[r]+0.2f); rel[r]=Math.min(100,rel[r]+10); say("You fund the war chest of "+lordName(r)+". "+Defs.REALM[r]+" grows stronger."); return true; }
    public boolean sabotageLord(int r){ int c=sabotageCost(r); if(gold<c||stance[r]==ST_VASSAL) return false; initPowers(); gold-=c; lordPower[r]=Math.max(0.3f,lordPower[r]-0.2f); rel[r]=Math.max(-100,rel[r]-15); deed(-4f,"Sabotaged "+Defs.REALM[r]); say("Your agents sabotage "+Defs.REALM[r]+"'s armies. Their lord will not forgive it."); return true; }
    void lordsTick(float dt){
        if(!lordUnrest.isEmpty()){ Iterator<Map.Entry<String,Float>> it=lordUnrest.entrySet().iterator(); while(it.hasNext()){ Map.Entry<String,Float> e=it.next(); float v=e.getValue()-dt; if(v<=0) it.remove(); else e.setValue(v); } }
        if(active==null) return; lordT-=dt; if(lordT>0) return; lordT=30+rng.nextFloat()*40; initPowers();
        int arx=(int)Math.floor(active.x/World.REG),arz=(int)Math.floor(active.z/World.REG); ArrayList<World.Poi> P=new ArrayList<>();
        for(int i=-5;i<=5;i++) for(int j=-5;j<=5;j++){ World.Poi p=world.poiOfRegion(arx+i,arz+j); if(p!=null&&p.name!=null&&!World.isLair(p)&&!owned.containsKey(p.id)) P.add(p); }
        if(P.size()<2) return; World.Poi A=null; ArrayList<World.Poi> B=new ArrayList<>(); for(int tr=0;tr<12&&B.isEmpty();tr++){ A=P.get(rng.nextInt(P.size())); for(World.Poi p:P) if(p!=A&&realmOf(p)!=realmOf(A)&&dist2xz(p.x,p.z,A.x,A.z)<340f*340f) B.add(p); } if(B.isEmpty()) return;
        World.Poi D=B.get(rng.nextInt(B.size())); int X=realmOf(A),Y=realmOf(D);
        if(stance[X]==ST_VASSAL&&rng.nextFloat()<0.7f) return; // vassals are cowed
        float def=1f+0.15f*D.level+(D.type==World.T_TOWN?0.3f:0f); float pw=lordPower[X]/(lordPower[X]+lordPower[Y]*def); boolean near=dist2xz(active.x,active.z,D.x,D.z)<900f*900f;
        LordArmy la=new LordArmy(); la.x=A.x; la.z=A.z; la.tx=D.x; la.tz=D.z; la.from=X; la.to=Y; la.destId=D.id; la.win=rng.nextFloat()<pw; la.size=3+rng.nextInt(5); lordArmies.add(la); }
    public static int realmColor(int r){ float h=(r*0.17f+0.05f)%1f*6f; int i=(int)h; float f=h-i,s=0.75f,v=0.95f,p=v*(1-s),q=v*(1-s*f),t=v*(1-s*(1-f)); float[] c; switch(i%6){ case 0: c=new float[]{v,t,p}; break; case 1: c=new float[]{q,v,p}; break; case 2: c=new float[]{p,v,t}; break; case 3: c=new float[]{p,q,v}; break; case 4: c=new float[]{t,p,v}; break; default: c=new float[]{v,p,q}; } return ((int)(c[0]*255)<<16)|((int)(c[1]*255)<<8)|(int)(c[2]*255); }
    public static final class LordArmy { public float x,z,tx,tz,cool=3f; public int from,to,size; public String destId; public boolean win; public ArrayList<Unit> units; }
    public final ArrayList<LordArmy> lordArmies=new ArrayList<>();
    void armiesTick(float dt){ for(int i=lordArmies.size()-1;i>=0;i--){ LordArmy a=lordArmies.get(i);
            if(a.units!=null){ int alive=0; for(Unit u:a.units) if(!u.dead) alive++; a.x=a.units.get(0).x; a.z=a.units.get(0).z; for(Unit u:a.units) if(!u.dead){ a.x=u.x; a.z=u.z; break; }
                if(alive==0){ lordArmies.remove(i); intercepted(a); continue; }
                if(active==null||dist2xz(active.x,active.z,a.x,a.z)>220f*220f){ for(Unit u:a.units) u.dead=true; a.units=null; a.cool=40f; say("The marching army slips away as you leave."); }
                continue; }
            a.cool-=dt; if(a.cool<=0&&active!=null&&!active.down&&stance[a.from]!=ST_ALLY&&dist2xz(active.x,active.z,a.x,a.z)<60f*60f&&!hostileNear(active,40f)&&world.walkable(a.x,a.z)){ engageArmy(a); continue; }
            float dx=a.tx-a.x,dz=a.tz-a.z; float d=(float)Math.sqrt(dx*dx+dz*dz); float st=9f*dt;
            if(d>st){ a.x+=dx/d*st; a.z+=dz/d*st; continue; } lordArmies.remove(i); World.Poi D=findPoi(a.destId); if(D==null||owned.containsKey(D.id)) continue; resolveLordWar(D,a.from,a.to,a.win); } }
    void engageArmy(LordArmy a){ World.Poi D=findPoi(a.destId); int lv=Math.max(2,D!=null?D.level+2:4); a.units=new ArrayList<>(); int n=a.size+2;
        for(int i=0;i<n;i++){ float ox=a.x+(i%4-1.5f)*2.5f,oz=a.z+(i/4)*2.5f; if(!world.walkable(ox,oz)){ ox=a.x; oz=a.z; } Unit u=makeFoe(i==0?Defs.WARLORD:raiderType(lv,i),lv,ox,oz); u.home="march:army"; u.homeX=active.x; u.homeZ=active.z; u.target=active; if(i==0){ u.boss=true; u.name="Captain of "+Defs.REALM[a.from]; u.maxhp=computeMaxHp(u)*1.3f; u.hp=u.maxhp; } units.add(u); a.units.add(u); }
        say("You intercept a "+Defs.REALM[a.from]+" army marching on "+(D!=null?D.name:"a town")+"! Break it!"); if(active!=null) snd(Sfx.HORN,active.x,active.z); }
    void intercepted(LordArmy a){ World.Poi D=findPoi(a.destId); int X=a.from,Y=a.to; lordPower[X]=Math.max(0.3f,lordPower[X]-0.08f); lordPower[Y]=Math.min(3f,lordPower[Y]+0.04f);
        int g0=(int)(60+40*(D!=null?D.level:1)); gold+=g0; rel[X]=Math.max(-100,rel[X]-6); rel[Y]=Math.min(100,rel[Y]+6); if(active!=null) gainXp(active,(long)(g0*1.5f));
        String m="You shattered the "+Defs.REALM[X]+" army marching on "+(D!=null?D.name:"a town")+". +"+g0+"g."; lordLogAdd(m); say(m); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); }
    void resolveLordWar(World.Poi D,int X,int Y,boolean win){ boolean near=active!=null&&dist2xz(active.x,active.z,D.x,D.z)<900f*900f;
        if(win){ if(X==D.realm) lordHeld.remove(D.id); else lordHeld.put(D.id,X); lordUnrest.put(D.id,240f); lordPower[X]=Math.min(3f,lordPower[X]+0.06f); lordPower[Y]=Math.max(0.3f,lordPower[Y]-0.04f); String m=lordName(X)+" of "+Defs.REALM[X]+" seized "+D.name+" from "+Defs.REALM[Y]+"."; lordLogAdd(m); if(near) say("WAR: "+m+" Its garrison is in disarray - strike now!"); }
        else { lordPower[X]=Math.max(0.3f,lordPower[X]-0.03f); lordPower[Y]=Math.min(3f,lordPower[Y]+0.02f); lordLogAdd(Defs.REALM[Y]+" repelled "+Defs.REALM[X]+" at "+D.name+"."); } }
    // ---------- tavern rumours ----------
    public static final class Rumor { public String text; public float x,z; public int kind; }
    public final ArrayList<Rumor> rumors=new ArrayList<>();
    public int rumorCost(){ return (int)(40*renownDisc()*(1+active.level/10)*(flags.contains("informants")?0.6f:1f)*(1f-0.2f*pk(Trees.D_INFORM))*folk.legacy.mul("rumor")); }
    static String compass(float dx,float dz){ String[] dirs={"east","south-east","south","south-west","west","north-west","north","north-east"}; return dirs[((int)Math.round(Math.atan2(dz,dx)/(Math.PI/4))+8)%8]; }
    /** Buy a rumour: reveals the location of an unclaimed augment Bearer, a lair, or a rich unclaimed town. */
    public boolean buyRumor(){ if(active==null||gold<rumorCost()) return false; ArrayList<Rumor> pool=new ArrayList<>();
        for(int k=0;k<Aug.N;k++){ if(augClaimed[k]) continue; float[] p=augPos(k); float d2=dist2xz(active.x,active.z,p[0],p[1]); if(d2>2600f*2600f||d2<60f*60f) continue; Rumor r=new Rumor(); r.kind=0; r.x=p[0]; r.z=p[1]; r.text="Travellers whisper of a rune-bearer, keeper of the "+Aug.NAME[k]+", roaming "+(int)Math.sqrt(d2)+"m to the "+compass(p[0]-active.x,p[1]-active.z)+"."; pool.add(r); if(pool.size()>40) break; }
        int cx=World.floorDiv(active.x,World.REG),cz=World.floorDiv(active.z,World.REG);
        for(int i=-4;i<=4;i++)for(int j=-4;j<=4;j++){ World.Poi p=world.poiOfRegion(cx+i,cz+j); if(p==null||p.id==null||p.name==null||cleared.contains(p.id)||owned.containsKey(p.id)) continue; boolean lair=World.isLair(p); if(!lair&&p.type!=World.T_TOWN) continue; float d2=dist2xz(active.x,active.z,p.x,p.z); if(d2<80f*80f) continue; Rumor r=new Rumor(); r.kind=lair?1:2; r.x=p.x; r.z=p.z; r.text=lair?"Drovers speak of "+p.name+" ("+World.typeName(p)+"), "+(int)Math.sqrt(d2)+"m to the "+compass(p.x-active.x,p.z-active.z)+", thick with treasure and danger.":"A merchant mentions "+p.name+", an unclaimed town "+(int)Math.sqrt(d2)+"m to the "+compass(p.x-active.x,p.z-active.z)+"."; pool.add(r); }
        if(pool.isEmpty()){ say("The tavern has nothing new to tell."); return false; }
        gold-=rumorCost(); Rumor r=pool.get(rng.nextInt(pool.size())); rumors.add(r); while(rumors.size()>6) rumors.remove(0); say(r.text); return true; }
    void rumorTick(){ if(active==null) return; for(int i=rumors.size()-1;i>=0;i--){ Rumor r=rumors.get(i); if(dist2xz(active.x,active.z,r.x,r.z)<45f*45f) rumors.remove(i); } }
    // ---------- mounts ----------
    public static final String[] MOUNT_NAME={"None","Pony","Riding Horse","Warhorse"}; public static final float[] MOUNT_SPEED={1f,1.35f,1.6f,1.85f}; static final int[] MOUNT_COST={0,200,500,1100};
    public int mountCost(Unit h){ int n=h.mount+1; if(n>=MOUNT_COST.length) return -1; return (int)(MOUNT_COST[n]*(1f-0.05f*renownTier())); }
    public boolean buyMount(Unit h){ int c=mountCost(h); if(h==null||h.kind!=0||c<0||gold<c) return false; gold-=c; h.mount++; say(h.name+" acquires a "+MOUNT_NAME[h.mount]+"."); return true; }
    public boolean toggleRide(Unit h){ if(h==null||h.kind!=0||h.down||h.mount<=0) return false; if(h.riding){ h.riding=false; return true; } if(h.dismountT>0){ say("Your mount is skittish ("+(int)Math.ceil(h.dismountT)+"s)."); return false; } if(gathering&&h==active) return false; h.riding=true; return true; }
    void mountTick(float dt){ for(Unit h:roster){ if(h.dismountT>0) h.dismountT-=dt; if(h.riding&&(h.down||h.dead)) h.riding=false; } if(gathering&&active!=null&&active.riding) active.riding=false; }
    // ---------- wildlife, hunting, camps, legendary trophies ----------
    public final ArrayList<float[]> lootFx=new ArrayList<>(); boolean popOn; float popX,popY,popZ;
    /** kinds: 0 coin 1 pouch 2 sword 3 axe 4 hammer 5 arrow 6 dagger 7 bow 8 staff-crystal 9 helm 10 armor 11 leather 12 ring 13 crystal 14 meat 15 star 16 potion 17 heart */
    public void lootPop(float x,float y,float z,int kind,int col){ if(lootFx.size()>40) return; float a=rng.nextFloat()*6.28f,sp=1.5f+rng.nextFloat()*2f; lootFx.add(new float[]{x,y,z,(float)Math.cos(a)*sp,4.5f+rng.nextFloat()*2f,(float)Math.sin(a)*sp,0f,kind,col}); }
    static int itemKind(Item it){ if(it.legend>0&&it.legend<Relics.FIRST) return 15; switch(it.slot){ case 0: switch(it.wtype){ case 1: return 3; case 2: return 4; case 3: return 5; case 4: return 6; case 5: return 7; case 6: return 8; default: return 2; } case 1: return 9; case 2: return 10; case 3: return 11; default: return 12; } }
    void lootTick(float dt){ for(int i=lootFx.size()-1;i>=0;i--){ float[] f=lootFx.get(i); f[6]+=dt; if(f[6]<0.5f){ f[4]-=14f*dt; f[0]+=f[3]*dt; f[1]+=f[4]*dt; f[2]+=f[5]*dt; float gy=world.height(f[0],f[2])+0.5f; if(f[1]<gy){ f[1]=gy; f[4]=Math.abs(f[4])*0.4f; } } else if(active!=null){ float k=Math.min(1f,(f[6]-0.5f)*3f*dt*6f); f[0]+=(active.x-f[0])*k; f[1]+=(active.y+1.4f-f[1])*k; f[2]+=(active.z-f[2])*k; } if(f[6]>1.2f) lootFx.remove(i); } }
    public final int[] rare=new int[6]; public int hunted; public final HashMap<String,Float> gameLeft=new HashMap<>();
    static final float[] GAME_RICH={0f,0.3f,1.3f,1.2f,0.4f,0.5f,0.4f,0.7f,1.4f,1.5f,0.3f,0.1f,0.2f,1.0f};
    public static String regionKey(float x,float z){ return World.floorDiv(x,World.REG)+","+World.floorDiv(z,World.REG); }
    public float gameStock(float x,float z){ String k=regionKey(x,z); Float v=gameLeft.get(k); if(v==null){ int b=world.biome(x,z); v=160f*GAME_RICH[Math.max(0,Math.min(13,b))]; gameLeft.put(k,v); } return v; }
    void spawnPrey(Unit a){
        float ang=rng.nextFloat()*6.28f,d=38+rng.nextFloat()*30; float x=a.x+(float)Math.cos(ang)*d,z=a.z+(float)Math.sin(ang)*d;
        if(!world.walkable(x,z)) return; int b=world.biome(x,z); if(GAME_RICH[Math.max(0,Math.min(13,b))]<0.25f) return;
        if(world.nearestPoi(x,z,30)!=null) return; float r=rng.nextFloat(); int type,count;
        switch(b){ case World.B_FOREST: case World.B_FEY: type=r<0.7f?Defs.DEER:Defs.STAG; count=type==Defs.DEER?3:2; break;
            case World.B_SNOW: case World.B_ROCK: case World.B_ICE: type=r<0.6f?Defs.ALPACA:Defs.STAG; count=2; break;
            case World.B_SAVANNA: case World.B_GRASS: type=r<0.5f?Defs.AUROCH:r<0.85f?Defs.DEER:Defs.STAG; count=type==Defs.AUROCH?2:3; break;
            case World.B_JUNGLE: case World.B_SWAMP: type=r<0.6f?Defs.DEER:Defs.AUROCH; count=2; break;
            default: type=r<0.5f?Defs.ALPACA:Defs.DEER; count=2; }
        int lv=Math.max(1,(int)(Math.sqrt(x*x+z*z)/160f)+1);
        for(int i=0;i<count;i++){ Unit u=makeFoe(type,lv,x+rng.nextFloat()*5,z+rng.nextFloat()*5); if(!world.walkable(u.x,u.z)) continue; u.grazeT=rng.nextFloat()*6f; units.add(u); } }
    void aiPrey(Unit u,float dt){
        Unit threat=null; float bd=1e9f; for(Unit o:units){ if(o.dead||o.down||o.kind==2||o.kind==3) continue; float dx=o.x-u.x,dz=o.z-u.z,d2=dx*dx+dz*dz; float lim=(o.riding?16f:o==active?13f:10f)*Terrain.STEALTH[o.terr]*(Aug.has(o,Aug.WRAITH)?0.55f:1f); if(d2<lim*lim&&d2<bd){ bd=d2; threat=o; } }
        boolean fights=u.cls==Defs.AUROCH;
        if(fights&&u.target!=null&&!u.target.dead&&!u.target.down){ Unit t=u.target; float dx=t.x-u.x,dz=t.z-u.z,d=(float)Math.sqrt(dx*dx+dz*dz); if(d>22f){ u.target=null; return; } if(d>u.range()+t.radius()) step(u,dx,dz,dt,1.25f); else { u.face=(float)Math.atan2(dx,dz); if(u.atkCd<=0) basicAttack(u,t); } return; }
        if(u.target!=null&&u.target.dead) u.target=null;
        if(threat!=null||u.fleeT>0){ if(threat!=null) { u.fleeT=2.2f; } u.fleeT-=dt; Unit f=threat!=null?threat:u.target; if(f!=null){ float dx=u.x-f.x,dz=u.z-f.z; step(u,dx+(float)Math.sin(u.grazeT*3)*3f,dz,dt,f==active||f.riding?1.05f:0.55f); } return; }
        u.grazeT-=dt; if(u.grazeT<=0){ u.grazeT=4f+rng.nextFloat()*6f; float a=rng.nextFloat()*6.28f; u.wx=u.x+(float)Math.cos(a)*(5+rng.nextFloat()*8); u.wz=u.z+(float)Math.sin(a)*(5+rng.nextFloat()*8); u.hasGoal=rng.nextFloat()<0.55f; }
        if(u.hasGoal){ float dx=u.wx-u.x,dz=u.wz-u.z; if(dx*dx+dz*dz<2f) u.hasGoal=false; else step(u,dx,dz,dt,0.35f); } }
    static final float[] MEAT={14f,28f,42f,18f};
    void huntKill(Unit killer,Unit t){
        t.dead=true; hunted++; int pi=t.cls-Defs.DEER; Unit kr=killer!=null&&killer.kind==0?killer:active; boolean byPlayerSide=killer==null||killer.kind!=2;
        float meat=MEAT[pi]*(0.85f+0.3f*rng.nextFloat())*(1f+0.05f*t.level)*(1f+(kr!=null?kr.am[Aug.A_MATS]:0f)+(kr!=null?0.04f*kr.tal[3]+0.15f*kr.sk[Trees.W_FORAGE]:0f)); float hide=meat*0.18f; float[] v={meat,hide,0,0}; giveMat(v);
        snd(Sfx.FOE_DIE,t.x,t.z); floatText(t.x,t.y+2.6f,t.z,"+"+(int)meat+" Food",0xe0c060); if(hide>=1f) floatText(t.x,t.y+3.3f,t.z,"+"+(int)hide+" Timber (hide)",0x70b050);
        int g=1+t.level; gold+=g; lootPop(t.x,t.y+1.2f,t.z,14,0); lootPop(t.x,t.y+1.2f,t.z,0,0); if(kr!=null) gainXp(kr,Math.max(2,(long)(Defs.FOE[t.cls].xp*(0.6f+0.1f*t.level)))); if(rng.nextFloat()<0.05f) say("A fine kill: the "+t.name+" feeds the camp."); }
    void legendDrop(Unit killer,Unit t){ awardSkillPoint(killer!=null&&killer.kind==0?killer:active,"felled a legend");
        int li=t.cls-Defs.LEG0; if(li<0||li>=6) return; int n=1+(rng.nextFloat()<0.4f?1:0)+(rng.nextFloat()<0.15f?1:0); rare[li]+=n;
        say("LEGENDARY TROPHY: "+n+" x "+Defs.RARE_NAME[li]+"! Use it to raise a special building or forge legendary gear.");
        floatText(t.x,t.y+3.4f,t.z,"+"+n+" "+Defs.RARE_NAME[li],Defs.RARE_COLOR[li]); for(int i=0;i<n+1;i++) lootPop(t.x,t.y+1.5f,t.z,13,li); float[] v={90,40,10,10}; giveMat(v); giveItem(Item.gen(rng,t.level+3,rng.nextInt(5),4)); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); }
    // --- foraging camps ---
    public boolean canCamp(Team t){ return t!=null&&!t.temp&&t.order!=O_ATTACK; }
    public void orderCamp(Team t){ if(!canCamp(t)) return; t.path=null; t.order=O_CAMP; t.targetPoi=null; for(Unit m:t.members) m.target=null; say(t.name+" pitches a camp and sends out hunters."); }
    float campDt;
    boolean huntsPrey(Unit u){ return u==active||(u.team!=null&&u.team.order==O_CAMP); }
    void campHunters(Team t,float dt){ t.campAssign-=dt; if(t.campAssign<=0){ t.campAssign=1.5f; for(Unit m:t.members){ if(m.dead||m.down||m.kind!=1||(m.target!=null&&!m.target.dead)) continue; Unit best=null; float bd=48f*48f; for(Unit o:units){ if(!o.prey()||o.dead) continue; float d2=dist2xz(o.x,o.z,t.x,t.z); if(d2<bd){ bd=d2; best=o; } } if(best!=null) m.target=best; } }
        t.campSpawn-=dt; if(t.campSpawn>0) return; t.campSpawn=20f+rng.nextFloat()*10f; int n=0; for(Unit o:units) if(o.prey()&&!o.dead&&dist2xz(o.x,o.z,t.x,t.z)<50*50) n++; if(n>=2||gameStock(t.x,t.z)<40f) return;
        float a=rng.nextFloat()*6.28f,d=18+rng.nextFloat()*10; float x=t.x+(float)Math.cos(a)*d,z=t.z+(float)Math.sin(a)*d; if(!world.walkable(x,z)) return; int b=world.biome(x,z); int type=b==World.B_SNOW||b==World.B_ROCK||b==World.B_ICE?Defs.ALPACA:b==World.B_SAVANNA||b==World.B_GRASS?(rng.nextBoolean()?Defs.AUROCH:Defs.DEER):Defs.DEER;
        Unit p=makeFoe(type,Math.max(1,t.members.isEmpty()?1:t.members.get(0).level),x,z); p.inWorld=true; units.add(p); gameLeft.put(regionKey(t.x,t.z),gameStock(t.x,t.z)-MEAT[type-Defs.DEER]); }
    public float campFoodRate(Team t){ int hunters=Math.min(24,t.members.size()); return hunters*0.022f*Math.max(0.15f,Math.min(1.6f,GAME_RICH[Math.max(0,Math.min(13,world.biome(t.x,t.z)))])); }
    void campTick(Team t,float dt){
        float st=gameStock(t.x,t.z); float rate=campFoodRate(t); String k=regionKey(t.x,t.z);
        if(st<4f){ t.order=O_HOLD; say(t.name+" breaks camp: the game here is hunted out."); return; }
        if(mat[0]>=matCap()-1){ t.order=O_HOLD; say(t.name+" breaks camp: the larders are full."); return; }
        float take=Math.min(st,rate*dt); gameLeft.put(k,st-take); giveMat(new float[]{take,take*0.12f,0,0}); t.campAcc+=take;
        if(t.campAcc>=12f){ int n=(int)t.campAcc; t.campAcc-=n; if(t.real||dist2xz(t.x,t.z,active.x,active.z)<150*150) floatText(t.x,world.height(t.x,t.z)+3f,t.z,"+"+n+" Food (hunting)",0xe0c060); }
        for(Unit m:t.members) if(!m.dead&&!m.down&&m.hp<m.maxhp) m.hp=Math.min(m.maxhp,m.hp+m.maxhp*0.01f*dt);
        if(t.real) campHunters(t,dt); }
    void gameRegen(float dt){ for(Map.Entry<String,Float> e:gameLeft.entrySet()){ String[] s=e.getKey().split(","); float cx=(Integer.parseInt(s[0])+0.5f)*World.REG,cz=(Integer.parseInt(s[1])+0.5f)*World.REG; float cap=160f*GAME_RICH[Math.max(0,Math.min(13,world.biome(cx,cz)))]; if(e.getValue()<cap) e.setValue(Math.min(cap,e.getValue()+cap*0.004f*dt)); } }
    // --- special buildings (built from legendary trophies) ---
    public int[] specialMat(int k){ return new int[]{k==3?60:30,k==2||k==3?40:60,k==0||k==4?80:50,k==1||k==5?60:20}; }
    public int specialGold(World.Poi p,int k){ return 600+120*p.level; }
    public boolean canBuildSpecial(World.Poi p,int k){ Own o=owned.get(p.id); return o!=null&&o.special==0&&rare[k]>=2&&gold>=specialGold(p,k)&&canPay(specialMat(k)); }
    public boolean buildSpecial(World.Poi p,int k){ if(!canBuildSpecial(p,k)) return false; Own o=owned.get(p.id); gold-=specialGold(p,k); pay(specialMat(k)); rare[k]-=2; o.special=k+1; say(p.name+" raises the "+Defs.SPECIAL_NAME[k]+": "+Defs.SPECIAL_DESC[k]+"."); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); return true; }
    public int specialAt(World.Poi p){ Own o=p==null?null:owned.get(p.id); return o==null?0:o.special; }
    boolean xpShrineNear(Unit h){ for(Map.Entry<String,Own> e:owned.entrySet()){ if(e.getValue().special!=5) continue; World.Poi p=findPoi(e.getKey()); if(p!=null&&dist2xz(h.x,h.z,p.x,p.z)<45*45) return true; } return false; }
    float specialTickT;
    void specialTick(float dt){ specialTickT-=dt; if(specialTickT>0) return; float s=specialTickT+dt; specialTickT=0.5f; float step=0.5f;
        for(Map.Entry<String,Own> e:owned.entrySet()){ int sp=e.getValue().special; if(sp!=4&&sp!=5) continue; World.Poi p=findPoi(e.getKey()); if(p==null) continue;
            for(Unit h:roster){ if(h.dead||h.down||!h.inWorld||h.hp>=h.maxhp) continue; if(dist2xz(h.x,h.z,p.x,p.z)>45*45) continue; h.hp=Math.min(h.maxhp,h.hp+h.maxhp*(sp==5?0.03f:0.012f)*step); } }
        campRegenT+=step; if(campRegenT>=5f){ gameRegen(campRegenT); campRegenT=0; } }
    // --- legendary forge ---
    public int[] legendMat(int k){ return new int[]{0,0,k==0||k==4?40:20,k==1||k==5?70:40}; }
    public int legendGold(int k){ int lv=active!=null?active.level:1; return 500+90*lv; }
    public boolean canCraftLegend(int k){ return rare[k]>=(k==1?2:1)&&gold>=legendGold(k)&&canPay(legendMat(k))&&inv.size()<60; }
    public boolean craftLegend(int k){ if(!canCraftLegend(k)) return false; gold-=legendGold(k); pay(legendMat(k)); rare[k]-=(k==1?2:1);
        int lv=Math.max(6,(active!=null?active.level:1)+4); Item it=Item.gen(rng,lv,Defs.LEG_SLOT[k],5); if(it.slot==0) { it.wtype=0; } it.legend=k+1; it.name=Defs.LEG_ITEM[k]; it.power*=1.15f; it.value=it.value*3; inv.add(it); say("Forged "+it.name+" ("+Defs.LEG_EFFECT[k]+")!"); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); return true; }
    // ---------- bounty boards ----------
    public static final class Bounty { public int type,cls,need,prog,reward,level; public String key,town,title; public float wx,wz; public boolean done; public Unit boss; }
    public final ArrayList<Bounty> bounties=new ArrayList<>(); public final HashSet<String> bountyKeys=new HashSet<>();
    static final int[] BSLAY={Defs.WOLF,Defs.BANDIT,Defs.GOBLIN,Defs.SKELETON,Defs.ORC,Defs.BEAR,Defs.TROLL}, BWANT={Defs.ORC,Defs.BEAR,Defs.TROLL,Defs.WARLORD};
    public int renown;
    public static final String[] TIER_NAME={"Unknown","Known","Respected","Famed","Legendary"}; static final int[] TIER_AT={0,3,8,16,30};
    public int renownTier(){ int t=0; for(int i=0;i<TIER_AT.length;i++) if(renown>=TIER_AT[i]) t=i; return t; }
    public int bountyCap(){ return renownTier()>=3?4:3; }
    public float bountyBonus(){ return 1f+0.1f*renownTier(); }
    public int bountyEpoch(){ return (int)(playTime/600f); }
    /** Deterministic board contents for a settlement (refreshes every 10 minutes). */
    public ArrayList<Bounty> boardFor(World.Poi p){ ArrayList<Bounty> out=new ArrayList<>(); if(p==null||p.id==null) return out; int ep=bountyEpoch(); Random r=new Random(p.id.hashCode()*31L+ep*7919L+world.seed);
        for(int i=0;i<(renownTier()>=2?4:3);i++){ Bounty b=new Bounty(); b.key=p.id+"#"+ep+"#"+i; b.town=p.name; b.level=Math.max(2,p.level+1+r.nextInt(2)); boolean want=i>=2||r.nextFloat()<0.3f; if(i==3) b.level++;
            if(!want){ int hi=Math.min(BSLAY.length,3+p.level/2); b.type=0; b.cls=BSLAY[r.nextInt(Math.max(3,hi))]; b.need=4+r.nextInt(5)+p.level/2; b.reward=(int)(b.need*(10+4*b.level)*(0.8f+0.4f*Defs.FOE[b.cls].xp/30f)); b.title="Slay "+b.need+" "+Defs.FOE[b.cls].name+"s"; }
            else { b.type=1; b.cls=BWANT[r.nextInt(Math.min(BWANT.length,2+p.level/3))]; b.need=1; b.reward=250+90*b.level; float ang=r.nextFloat()*6.28f,d=150+r.nextFloat()*110; b.wx=p.x+(float)Math.cos(ang)*d; b.wz=p.z+(float)Math.sin(ang)*d; b.title="WANTED: "+FN[r.nextInt(FN.length)]+" "+EPI[r.nextInt(EPI.length)];
                int li=r.nextInt(6); if(i==2&&r.nextFloat()<0.28f&&p.level>=2){ b.cls=Defs.LEG0+li; b.level+=2; b.reward=900+260*Math.min(b.level,12); b.title="LEGENDARY: "+Defs.LEG_BEAST[li]; } }
            if(!bountyKeys.contains(b.key)) out.add(b); }
        return out; }
    public boolean acceptBounty(Bounty b){ if(b==null||bounties.size()>=bountyCap()||bountyKeys.contains(b.key)) return false; if(b.type==1){ for(int t=0;t<20&&!world.walkable(b.wx,b.wz);t++){ b.wx+=7f; b.wz+=5f; } } bountyKeys.add(b.key); bounties.add(b); say("Bounty accepted: "+b.title+" ("+b.reward+"g)."); return true; }
    public boolean claimBounty(Bounty b){ if(b==null||!b.done||!bounties.contains(b)) return false; bounties.remove(b); sea.onBounty(); deed(b.type==1?1.5f:0.8f,"Served the bounty board"); int pay=(int)(b.reward*bountyBonus()); gold+=pay; int ot=renownTier(); renown+=b.type==1?3:1; if(active!=null) gainXp(active,(long)(pay*0.6f)); say("Bounty claimed: +"+pay+"g."); if(renownTier()>ot) say("Your renown grows: you are now "+TIER_NAME[renownTier()]+"!"); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); return true; }
    public void abandonBounty(Bounty b){ if(b==null) return; if(b.boss!=null&&!b.boss.dead) b.boss.dead=true; bounties.remove(b); }
    void bountyKill(Unit t){ for(Bounty b:bounties){ if(b.done) continue; if(b.type==0&&t.cls==b.cls&&(t.home==null||!(t.home.startsWith("siege:")||t.home.startsWith("march:")||t.home.startsWith("aug:")))){ b.prog++; if(b.prog>=b.need){ b.done=true; say("Bounty complete: "+b.title+" - claim it at a bounty board."); } } else if(b.type==1&&b.boss==t){ b.prog=1; b.done=true; say(t.name+" is dead! Claim the bounty at a bounty board."); } } }
    void bountiesTick(float dt){ if(active==null) return; for(Bounty b:bounties){ if(b.type!=1||b.done) continue; float d2=dist2xz(active.x,active.z,b.wx,b.wz);
            if(b.boss==null&&d2<130f*130f&&!active.down){ Unit u=makeFoe(b.cls,b.level,b.wx,b.wz); u.boss=true; u.name=b.title.substring(b.title.indexOf(':')+2); u.maxhp=computeMaxHp(u)*1.4f; u.hp=u.maxhp; u.home="wanted"; u.homeX=b.wx; u.homeZ=b.wz; units.add(u); b.boss=u; say("You sense "+u.name+" nearby..."); }
            else if(b.boss!=null&&!b.boss.dead&&d2>520f*520f){ b.boss.dead=true; b.boss=null; } else if(b.boss!=null&&b.boss.dead&&!b.done){ b.boss=null; } } }
    String bountyJson(){ JSONArray a=new JSONArray(); try{ for(Bounty b:bounties){ JSONObject j=new JSONObject(); j.put("k",b.key); j.put("t",b.type); j.put("c",b.cls); j.put("n",b.need); j.put("p",b.prog); j.put("r",b.reward); j.put("l",b.level); j.put("tn",b.town); j.put("ti",b.title); j.put("x",b.wx); j.put("z",b.wz); j.put("d",b.done); a.put(j); } }catch(JSONException e){} return a.toString(); }
    // ---------- real-time siege defence ----------
    public static final class Siege { String poiId; int realm; Team team; Ev ev; float t; float strength; final ArrayList<Unit> raiders=new ArrayList<>(),defenders=new ArrayList<>(); int[] init=new int[4]; int total; }
    public final ArrayList<Siege> sieges=new ArrayList<>();
    static int raiderType(int lv,int i){ if(lv<6) return i%3==0?Defs.GOBLIN:Defs.BANDIT; if(lv<12) return i%3==0?Defs.BARCHER:i%3==1?Defs.ORC:Defs.BANDIT; return i%4==0?Defs.BARCHER:i%4==1?Defs.TROLL:Defs.ORC; }
    boolean startSiege(Ev e,World.Poi p,Own o){
        Siege s=new Siege(); s.poiId=p.id; s.realm=e.realm; s.ev=e; s.strength=e.strength; int lv=Math.max(1,p.level); int n=Math.max(3,Math.min(14,Math.round(e.strength/16f))); s.total=n;
        float base=rng.nextFloat()*6.28f;
        if(e.march!=null){ for(Unit u:e.march) if(!u.dead){ u.home="siege:"+p.id; s.raiders.add(u); } s.total=Math.max(1,e.marchN0); s.strength=e.strength*(float)s.raiders.size()/Math.max(1,e.marchN0); e.march=null; n=0; }
        for(int i=0;i<n;i++){ float a=base+(rng.nextFloat()-0.5f)*1.6f,d=26+rng.nextFloat()*8; float x=p.x+(float)Math.cos(a)*d,z=p.z+(float)Math.sin(a)*d; if(!world.walkable(x,z)){ x=p.x+(float)Math.cos(a)*14; z=p.z+(float)Math.sin(a)*14; }
            Unit u=makeFoe(raiderType(lv,i),lv,x,z); u.home="siege:"+p.id; u.homeX=p.x; u.homeZ=p.z; units.add(u); s.raiders.add(u); }
        s.team=newTeam("Garrison of "+p.name); s.team.real=true; s.team.temp=true; s.team.order=O_HOLD; s.team.x=p.x; s.team.z=p.z;
        float wallBoost=(1+0.25f*o.walls+0.1f*o.keep)*(1f+0.07f*(o.sanctum+o.forge)); int[] cls={0,1,2,3};
        for(int c=1;c<=3;c++){ int cnt=Math.min(o.troops[c],10); s.init[c]=cnt; for(int i=0;i<cnt;i++){ float a=rng.nextFloat()*6.28f,d=3+rng.nextFloat()*5; Unit u=makeSoldier(c,lv+o.barracks,p.x+(float)Math.cos(a)*d,p.z+(float)Math.sin(a)*d); u.maxhp*=wallBoost; u.hp=u.maxhp; addToTeam(s.team,u); addUnit(u); s.defenders.add(u); } }
        lore.siegeDefenders(s.team,s.defenders,o,p,lv);
        for(Unit u:raiders0(s)) u.target=s.defenders.isEmpty()?active:s.defenders.get(rng.nextInt(s.defenders.size()));
        sieges.add(s); e.sieging=true; say("THE SIEGE OF "+p.name.toUpperCase()+" BEGINS! "+n+" raiders vs "+s.defenders.size()+" defenders - fight beside your garrison!"); snd(Sfx.HORN,p.x,p.z); return true; }
    List<Unit> raiders0(Siege s){ return s.raiders; }
    void endSiege(Siege s,boolean won,boolean abstractEnd){
        World.Poi p=findPoi(s.poiId); Own o=owned.get(s.poiId);
        for(Unit u:s.raiders) if(!u.dead){ u.dead=true; }
        int[] left=new int[4]; for(Unit u:s.defenders) if(!u.dead&&!u.down&&u.spec==0) left[Math.min(3,Math.max(1,u.cls))]++;
        if(o!=null) for(int c=1;c<=3;c++){ int unspawned=Math.max(0,o.troops[c]-s.init[c]); o.troops[c]=left[c]+unspawned; }
        for(Unit u:new ArrayList<>(s.defenders)) removeUnit(u); teams.remove(s.team);
        sieges.remove(s); events.remove(s.ev);
        String who=s.realm>=0?lordName(s.realm):"The marauders";
        if(p==null||o==null) return;
        if(won){ deed(2f,"Defended "+p.name+" from siege"); say("THE SIEGE IS BROKEN! "+who+" is routed at "+p.name+"."); gainXp(active,(long)s.strength*2); int loot=(int)(s.strength*2.2f); gold+=loot; say("Spoils: "+loot+" gold."); if(s.realm>=0) rel[s.realm]=Math.max(-100,rel[s.realm]-3); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); }
        else { int stolen=(int)(gold*0.2f); gold-=stolen; looseMats(); say(who+" STORMED "+p.name+"! Settlement lost, "+stolen+"g and a fifth of your stores stolen."); if(active!=null) snd(Sfx.HORN,active.x,active.z); owned.remove(s.poiId); cleared.remove(s.poiId); garrisons.remove(s.poiId); } }
    void siegeTick(float dt){
        for(int i=sieges.size()-1;i>=0;i--){ Siege s=sieges.get(i); s.t+=dt; World.Poi p=findPoi(s.poiId); if(p==null||!owned.containsKey(s.poiId)){ for(Unit u:s.raiders) u.dead=true; for(Unit u:new ArrayList<>(s.defenders)) removeUnit(u); teams.remove(s.team); sieges.remove(i); events.remove(s.ev); continue; }
            int ra=0,da=0; for(Unit u:s.raiders) if(!u.dead) ra++; for(Unit u:s.defenders) if(!u.dead&&!u.down) da++; s.ev.raidAlive=ra; s.ev.defAlive=da;
            float dx=active.x-p.x,dz=active.z-p.z; boolean far=dx*dx+dz*dz>170f*170f;
            if(ra==0){ endSiege(s,true,false); continue; }
            if(far||s.t>240f){ // resolve the remainder abstractly
                Own o=owned.get(s.poiId); float frac=(float)ra/s.total; float str=s.strength*frac; float def=defenseOf(p,o)*(da>0?1f:0.4f); endSiege(s,def>=str,true); continue; }
            if(da==0&&s.t>8f){ boolean heroNear=dx*dx+dz*dz<30f*30f; if(!heroNear&&ra>0){ s.ev.ttl-=dt; if(s.ev.ttl<-25f){ endSiege(s,false,false); continue; } } } }
    }
    void routedWarband(Ev e){ World.Poi p=findPoi(e.poiId); String who=e.realm>=0?lordName(e.realm):"The marauders"; deed(2f,"Routed a warband before it reached the walls"); say("You cut down the warband before it reached "+(p!=null?p.name:"the walls")+"! "+who+" is routed in the field."); gainXp(active,(long)e.strength*2); int loot=(int)(e.strength*2.5f); gold+=loot; giveMat(new float[]{e.strength*0.3f,e.strength*0.2f,e.strength*0.2f,e.strength*0.15f}); say("Spoils: "+loot+" gold and supplies."); if(e.realm>=0) rel[e.realm]=Math.max(-100,rel[e.realm]-4); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); }
    void resolveRaidEvent(Ev e){ World.Poi p=findPoi(e.poiId); Own o=owned.get(e.poiId); if(p==null||o==null) return; float def=defenseOf(p,o); String why="";
        if(active!=null){ float dx=active.x-p.x,dz=active.z-p.z; if(dx*dx+dz*dz<80f*80f){ def*=1.6f; why+=" Your presence rallied the garrison."; } }
        int near=0; for(int r=0;r<stance.length;r++) if(stance[r]==ST_ALLY){ near++; } if(near>0){ def*=1+Math.min(0.4f,0.15f*near); why+=" Allies reinforced the walls."; }
        String who=e.realm>=0?lordName(e.realm):"The marauders";
        if(def>=e.strength){ deed(1f,"Repelled a raid on "+p.name); say(who+" attacked "+p.name+" and was repelled!"+why); gainXp(active,(long)e.strength); int loot=(int)(e.strength*1.5f); gold+=loot; if(e.realm>=0){ rel[e.realm]=Math.max(-100,rel[e.realm]-3); } say("Spoils of the battle: "+loot+" gold."); }
        else { int stolen=(int)(gold*0.2f); gold-=stolen; if(active!=null) snd(Sfx.HORN,active.x,active.z); looseMats(); say(who+" OVERRAN "+p.name+"! Settlement lost, "+stolen+"g and a fifth of your stores stolen."); owned.remove(e.poiId); cleared.remove(e.poiId); garrisons.remove(e.poiId); } }
    // ---------- world events ----------
    public static final int EV_AMBUSH=0,EV_CARAVAN=1,EV_CACHE=2,EV_SHRINE=3,EV_KNIGHT=4,EV_RAID=5,EV_RIVAL=6,EV_MERCHANT=7;
    public static final String[] EV_NAME={"Ambush","Caravan under attack","Buried cache","Ancient shrine","Wounded knight","Warband raid","Rival wielder","Travelling merchant"};
    public static final int[] EV_COLOR={0xff3030,0xffc040,0x40e0ff,0xc080ff,0x60ff60,0xff5a20,0xff40ff,0xffd040};
    public static final class Ev { public ArrayList<Unit> march; public int marchN0; public boolean sieging; public int raidAlive,defAlive; public int type,realm=-1; public String poiId; public float strength; public float x,y,z,ttl; public ArrayList<Unit> guards=new ArrayList<>(); public ArrayList<Ware> wares; public boolean armed=true; }
    public final ArrayList<Ev> events=new ArrayList<>(); float evT=50; public float blessT;
    boolean hostileNear(Unit a,float r){ for(Unit o:units) if(o.kind==2&&!o.prey()&&!o.dead){ float dx=o.x-a.x,dz=o.z-a.z; if(dx*dx+dz*dz<r*r) return true; } return false; }
    void eventsTick(float dt){
        if(blessT>0){ blessT-=dt; for(Unit h:roster) if(!h.dead&&!h.down&&h.hp<h.maxhp) h.hp=Math.min(h.maxhp,h.hp+h.maxhp*0.008f*dt); if(blessT<=0) say("The shrine's blessing fades."); }
        if(active==null) return; evT-=dt; siegeTick(dt); augmentsTick(dt); gatherTick(dt); lordsTick(dt); armiesTick(dt); routesTick(dt); bountiesTick(dt); mountTick(dt); moralTick(dt); lore.worldTick(dt); weather.tick(dt); folk.tick(dt); infilTick(dt); arenaTick(dt); delveTick(dt); questPoll(); if(((int)(playTime*2))%10==0) rumorTick();
        for(int i=events.size()-1;i>=0;i--){ Ev e=events.get(i); e.ttl-=dt; float dx=active.x-e.x,dz=active.z-e.z; float d2=dx*dx+dz*dz;
            if(e.type==EV_MERCHANT){ if(d2<5f*5f&&e.armed&&merchant==null&&!hostileNear(active,25f)){ merchant=e; e.armed=false; } else if(d2>11f*11f) e.armed=true; if(e.ttl<=0||d2>300f*300f){ if(merchant==e) merchant=null; events.remove(i); say("The travelling merchant has moved on."); } continue; }
            if(e.type==EV_RAID){ if(e.sieging) continue; if(!owned.containsKey(e.poiId)){ if(e.march!=null) for(Unit mu:e.march) mu.dead=true; events.remove(i); continue; }
                if(e.march!=null){ int alive=0; float near=1e9f; for(Unit mu:e.march) if(!mu.dead){ alive++; near=Math.min(near,dist2xz(mu.x,mu.z,e.x,e.z)); } e.raidAlive=alive;
                    if(alive==0){ routedWarband(e); events.remove(i); continue; }
                    if(near<45f*45f||e.ttl<=0){ World.Poi rp=findPoi(e.poiId); Own ro=owned.get(e.poiId); if(rp!=null&&ro!=null&&d2<150f*150f&&!active.down) startSiege(e,rp,ro); else { e.strength*=(float)alive/Math.max(1,e.marchN0); for(Unit mu:e.march) mu.dead=true; e.march=null; resolveRaidEvent(e); events.remove(i); } }
                    continue; }
                if(e.ttl<=0){ World.Poi rp=findPoi(e.poiId); Own ro=owned.get(e.poiId); if(rp!=null&&ro!=null&&d2<120f*120f&&!active.down){ startSiege(e,rp,ro); } else { resolveRaidEvent(e); events.remove(i); } } continue; }
            if(e.type==EV_RIVAL){ Unit rv=e.guards.isEmpty()?null:e.guards.get(0); if(rv==null||rv.dead){ events.remove(i); continue; } if(e.ttl<=0){ for(Unit u:e.guards) u.dead=true; for(int q=0;q<2;q++) if(rv.aug[q]>=0&&augCarrier[rv.aug[q]]==rv) augCarrier[rv.aug[q]]=null; say("The rival wielder grows bored and vanishes into the wilds."); events.remove(i); continue; }
                e.x=rv.x; e.z=rv.z; e.y=rv.y; for(Unit u:e.guards) if(!u.dead){ u.homeX=active.x; u.homeZ=active.z; } continue; }
            if(e.type==EV_CARAVAN){ boolean alive=false; for(Unit u:e.guards) if(!u.dead) alive=true; if(!alive){ resolveEvent(e); events.remove(i); continue; } }
            else if(d2<4.5f*4.5f){ resolveEvent(e); events.remove(i); continue; }
            if(e.ttl<=0||d2>300f*300f){ if(e.type!=EV_AMBUSH) say("The "+EV_NAME[e.type].toLowerCase()+" is gone."); events.remove(i); } }
        merchT-=dt; if(merchT<=0){ merchT=540f+rng.nextFloat()*360f; if(!hostileNear(active,30f)&&active.team!=null) spawnMerchant(); else merchT=60f; }
        rivalT-=dt; if(rivalT<=0){ rivalT=500+rng.nextFloat()*200; trySpawnRival(); }
        if(evT>0) return; evT=40+rng.nextFloat()*60; if(events.size()>=3||active.team==null||hostileNear(active,30f)) return;
        spawnEvent(); }
    float rivalT=420;
    public boolean rivalActive(){ for(Ev e:events) if(e.type==EV_RIVAL) return true; return false; }
    /** A rare augmented rival hunts the hero; killing it yields its runes. */
    public boolean trySpawnRival(){
        if(active==null||active.level<6||rivalActive()||active.down||hostileNear(active,40f)) return false;
        ArrayList<Integer> free=new ArrayList<>(); for(int k=0;k<Aug.N;k++) if(!augClaimed[k]&&!carrierAlive(k)&&!runes.contains(k)) free.add(k); if(free.isEmpty()) return false;
        for(int tries=0;tries<14;tries++){ float ang=rng.nextFloat()*6.28f,d=70+rng.nextFloat()*25; float x=active.x+(float)Math.cos(ang)*d,z=active.z+(float)Math.sin(ang)*d;
            if(!world.walkable(x,z)||world.biome(x,z)==World.B_WATER) continue;
            int a0=free.get(rng.nextInt(free.size())); int a1=-1; if(free.size()>1&&rng.nextFloat()<0.4f){ a1=free.get(rng.nextInt(free.size())); if(a1==a0) a1=-1; }
            int[] types={Defs.WARLORD,Defs.ORC,Defs.WRAITH,Defs.GOLEM,Defs.TROLL}; int lv=active.level+1+(a1>=0?1:0);
            Unit u=makeFoe(types[rng.nextInt(types.length)],lv,x,z); u.boss=true; u.aug[0]=a0; u.aug[1]=a1; Aug.apply(u); u.name=FN[rng.nextInt(FN.length)]+" the Augmented"; u.maxhp=computeMaxHp(u)*1.4f; u.hp=u.maxhp; u.home="march:rival"; u.homeX=active.x; u.homeZ=active.z; u.target=active; units.add(u);
            augCarrier[a0]=u; if(a1>=0) augCarrier[a1]=u;
            Ev e=new Ev(); e.type=EV_RIVAL; e.x=x; e.z=z; e.y=world.height(x,z); e.ttl=900f; e.guards.add(u);
            for(int i=0;i<2;i++){ Unit g=makeFoe(Defs.BANDIT,2,x+i*3f-1.5f,z+2f); g.home="march:rival"; g.homeX=active.x; g.homeZ=active.z; units.add(g); e.guards.add(g); }
            events.add(e); say("RIVAL WIELDER! "+u.name+" bearing the "+Aug.NAME[a0]+(a1>=0?" and the "+Aug.NAME[a1]:"")+" hunts you!"); snd(Sfx.HORN,active.x,active.z); return true; }
        return false; }
    void spawnEvent(){
        for(int tries=0;tries<12;tries++){ float ang=rng.nextFloat()*6.28f,d=42+rng.nextFloat()*50; float x=active.x+(float)Math.cos(ang)*d,z=active.z+(float)Math.sin(ang)*d;
            if(!world.walkable(x,z)||world.nearestPoi(x,z,46)!=null||world.biome(x,z)==World.B_WATER) continue;
            float r=rng.nextFloat(); int type=r<0.30f?EV_CARAVAN:r<0.58f?EV_CACHE:r<0.78f?EV_SHRINE:r<0.95f?EV_AMBUSH:EV_KNIGHT; if(type==EV_KNIGHT&&roster.size()>=8) type=EV_CACHE;
            float dist=(float)Math.sqrt(x*x+z*z); int lv=Math.max(1,1+(int)(dist/130f)+rng.nextInt(3)-1);
            if(type==EV_AMBUSH){ int b=world.biome(active.x,active.z); int n=3+rng.nextInt(3); int ft=b==World.B_SNOW||b==World.B_ICE?Defs.WOLF:b==World.B_DESERT||b==World.B_BADLANDS?Defs.BANDIT:b==World.B_SWAMP?Defs.GOBLIN:b==World.B_VOLCANIC?Defs.ORC:Defs.BANDIT;
                for(int i=0;i<n;i++){ float a2=i*6.28f/n; Unit u=makeFoe(ft,lv,active.x+(float)Math.cos(a2)*14,active.z+(float)Math.sin(a2)*14); u.target=active; units.add(u); }
                say("AMBUSH! "+n+" "+Defs.FOE[ft].name+"s spring from cover!"); snd(Sfx.HORN,active.x,active.z); return; }
            Ev e=new Ev(); e.type=type; e.x=x; e.z=z; e.y=world.height(x,z); e.ttl=type==EV_CARAVAN?260f:200f;
            if(type==EV_CARAVAN){ int n=3+rng.nextInt(2); for(int i=0;i<n;i++){ Unit u=makeFoe(rng.nextFloat()<0.5f?Defs.BANDIT:Defs.GOBLIN,lv,x+rng.nextFloat()*8-4,z+rng.nextFloat()*8-4); units.add(u); e.guards.add(u); } }
            events.add(e); say("Event: "+EV_NAME[type]+" nearby! Look for the beacon."); return; } }
    void resolveEvent(Ev e){
        float dist=(float)Math.sqrt(e.x*e.x+e.z*e.z); int lv=Math.max(1,1+(int)(dist/130f)); int b=world.biome(e.x,e.z);
        switch(e.type){
            case EV_CARAVAN: { int g=(int)(50*Math.pow(lv,1.2)*Terrain.GOLD[b]); gold+=g; potions++; giveItem(Item.gen(rng,lv+2,rng.nextInt(5),1+rng.nextInt(3))); giveMat(new float[]{12+4*lv,8+3*lv,0,0}); say("The merchants thank you! +"+g+" gold, a potion, supplies, and a gift."); deed(4f,"Rescued a merchant caravan"); snd(Sfx.COIN,e.x,e.z); break; }
            case EV_CACHE: { int g=(int)(70*Math.pow(lv,1.2)*Terrain.GOLD[b]); gold+=g; Item it=Item.gen(rng,lv+3,rng.nextInt(5),rng.nextFloat()<0.25f+Terrain.LOOT[b]?3:1+rng.nextInt(2)); giveItem(it); giveMat(new float[]{0,6+2*lv,10+4*lv,6+3*lv}); say("You dig up a buried cache: +"+g+" gold, ore, stone and "+it.name+"!"); snd(Sfx.LOOT,e.x,e.z); fx(1,e.x,e.y,e.z,0,0,4f,1f,0x40e0ff); break; }
            case EV_SHRINE: { blessT=150f; for(Unit h:roster) if(!h.dead&&!h.down) h.hp=Math.max(h.hp,h.maxhp*0.6f); say("The ancient shrine blesses you: +25% damage and regeneration for 150s."); snd(Sfx.BUFF,e.x,e.z); fx(2,e.x,e.y,e.z,0,0,8f,1.4f,0xc080ff); break; }
            case EV_KNIGHT: { Offer f=new Offer(); f.cls=1+rng.nextInt(Defs.CLASS.length-1); f.level=Math.max(1,lv); f.cost=0; for(int tr=0;tr<14&&Morality.refuses(f.cls,align);tr++) f.cls=1+rng.nextInt(Defs.CLASS.length-1); f.name=FN[rng.nextInt(FN.length)]+" "+EPI[rng.nextInt(EPI.length)]; if(recruit(f)){ deed(3f,"Aided a wounded wanderer"); say("A wounded wanderer pledges their sword to you - free of charge!"); } break; }
        } }
    // ---------- companion quests ----------
    static final String[] QT={"Old Debts","A Test of Steel","The Legend's Road"};
    static final int[][] QFOES={{Defs.WOLF,Defs.BANDIT,Defs.GOBLIN},{Defs.ORC,Defs.BEAR,Defs.BARCHER,Defs.SKELETON},{Defs.TROLL,Defs.WRAITH,Defs.DMAGE,Defs.WYVERN}};
    public void newQuest(Unit h){ if(h==null||h.kind!=0||h.qStage>=3) return; Random r=new Random(h.name.hashCode()*31L+h.qStage*7919L+13);
        int[] pool=h.qStage==0?new int[]{0,1,2,5,7,10}:new int[]{0,1,2,3,4,5,6,7,8,9,10}; int pi=r.nextInt(pool.length); if(h.qStage>0&&pool[pi]==h.qType) pi=(pi+1)%pool.length; int t=pool[pi];
        h.qType=t; h.qProg=0; h.qMask=questStat(t); h.qTarget="";
        switch(t){ case 0: { int[] fl=QFOES[h.qStage]; h.qTarget=""+fl[r.nextInt(fl.length)]; h.qNeed=10+6*h.qStage+r.nextInt(5); break; }
            case 1: h.qNeed=1+h.qStage; break; case 2: h.qNeed=3+2*h.qStage; break; case 3: h.qNeed=1; break; case 4: h.qNeed=1+h.qStage; break; case 5: h.qNeed=6+4*h.qStage+r.nextInt(3); break; case 6: h.qNeed=2+2*h.qStage; break; case 7: h.qNeed=5+5*h.qStage; break; case 8: h.qNeed=2+h.qStage; break; case 10: h.qNeed=3+2*h.qStage; break; default: h.qNeed=2+h.qStage; } }
    int questStat(int t){ switch(t){ case 5: return hunted; case 7: return fished; case 8: return boughtFromMerchants; case 9: return arenaWins; case 10: return ambushes; default: return 0; } }
    void questPoll(){ for(Unit h:roster){ if(!questActive(h)||h.qType<5) continue; if(h.qType==6){ int n=Math.min(h.qNeed,owned.size()); if(n>h.qProg){ h.qProg=n; if(n>=h.qNeed) questComplete(h); } continue; } int p=questStat(h.qType)-h.qMask; if(p>h.qProg) questAdvance(h,p-h.qProg); } }
    public String questLine(Unit h){ if(h==null||h.kind!=0||(!roster.isEmpty()&&h==roster.get(0))) return "";
        if(h.qStage>=3) return "LEGEND - oath fulfilled (+30% HP, +21% damage)";
        String d; switch(h.qType){ case 0: d="Slay "+h.qNeed+" "+Defs.FOE[Integer.parseInt(h.qTarget)].name+"s"; break; case 1: d="Conquer "+h.qNeed+" settlement"+(h.qNeed>1?"s":"")+" by force"; break; case 2: d="Walk through "+h.qNeed+" different terrains"; break; case 3: d="Clear a monster lair"; break; case 5: d="Hunt "+h.qNeed+" wild beasts"; break; case 6: d="Hold "+h.qNeed+" settlements at once"; break; case 7: d="Fish "+h.qNeed+" catches"; break; case 8: d="Trade with "+h.qNeed+" travelling merchants"; break; case 9: d="Win "+h.qNeed+" arena tournaments"; break; case 10: d="Ambush "+h.qNeed+" unaware foes from the shadows"; break; default: d="Slay "+h.qNeed+" boss"+(h.qNeed>1?"es":""); }
        return "Quest "+(h.qStage+1)+"/3 \u00b7 "+QT[h.qStage]+": "+d+" ("+h.qProg+"/"+h.qNeed+")"; }
    boolean questActive(Unit h){ return h.kind==0&&h.qStage<3&&!h.dead&&(roster.isEmpty()||h!=roster.get(0)); }
    void questKill(Unit t){ for(Unit h:roster){ if(!questActive(h)||!h.inWorld||dist2xz(h.x,h.z,t.x,t.z)>90*90) continue;
        if((h.qType==0&&h.qTarget.length()>0&&t.cls==Integer.parseInt(h.qTarget))||(h.qType==4&&t.boss)) questAdvance(h,1); } }
    void questConquer(boolean lair){ folk.onConquer(lair); for(Unit h:roster){ if(!questActive(h)) continue; if(h.qType==1||(h.qType==3&&lair)) questAdvance(h,1); } }
    void questTerrain(int nb){ folk.onTerrain(nb); if(active==null||active.team==null||nb==World.B_WATER) return; for(Unit h:new ArrayList<>(active.team.members)){ if(!questActive(h)||h.qType!=2) continue; int bit=1<<nb; if((h.qMask&bit)==0){ h.qMask|=bit; questAdvance(h,1); } } }
    void questAdvance(Unit h,int n){ h.qProg+=n; if(h.qProg>=h.qNeed){ questComplete(h); return; } if(h.qNeed-h.qProg<=2||h.qProg%4==0) say(h.name+": "+questLine(h)); }
    void questComplete(Unit h){ int st=h.qStage; float ratio=h.maxhp>0?h.hp/h.maxhp:1f; Defs.Cls c=Defs.CLASS[h.cls];
        if(st==0){ int gg=100*h.level; gold+=gg; giveItem(Item.gen(rng,h.level+2,1+rng.nextInt(4),2+rng.nextInt(2))); say(h.name+" completes '"+QT[0]+"'! +"+gg+"g, gear, and +10% HP / +7% damage."); }
        else if(st==1){ potions+=3; giveItem(Item.gen(rng,h.level+4,1+rng.nextInt(4),3)); say(h.name+" completes '"+QT[1]+"'! +3 potions, rare gear, and +10% HP / +7% damage."); }
        else { Item w=null; for(int i=0;i<80;i++){ w=Item.gen(rng,h.level+8,0,5); if(w.wtype==c.pref) break; } w.name=h.name+"'s Oath"; w.rarity=5; w.power*=1.25f; w.value*=3; Item old=h.gear[0]; h.gear[0]=w; if(old!=null) giveItem(old);
            say(h.name+" becomes a LEGEND! Wields "+w.name+" (+30% HP, +21% damage total)."); if(active!=null) snd(Sfx.FANFARE,active.x,active.z); }
        awardSkillPoint(h,"oath "+(st+1)+" fulfilled"); h.qStage++; h.maxhp=computeMaxHp(h); h.hp=Math.max(1f,h.maxhp*ratio); fx(1,h.x,h.y,h.z,0,0,5f,1.4f,0xffd040); snd(Sfx.LEVEL,h.x,h.z); if(h.qStage<3) newQuest(h); }
    float terrMsgT;
    void enterTerrain(int nb){ if(time-terrMsgT<10f||nb==World.B_WATER||nb==World.B_SAND) return; terrMsgT=time; say(Terrain.name(nb)+": "+Terrain.TIP[nb]); }
    void terrainEffects(Unit u,float dt){
        int b=u.terr; float d=Terrain.DOT[b]*(1-resist(u,resTypeOf(b))); { int rt=resTypeOf(b); if((rt==1&&Aug.has(u,Aug.EMBER))||(rt==2&&Aug.has(u,Aug.FROST))||(rt==3&&Aug.has(u,Aug.VENOM))) d=0; }
        if(u==active||u.kind==0){ u.terrFx-=dt; if(u.terrFx<=0&&(Terrain.DOT[b]>0||b==World.B_FEY)){ u.terrFx=0.7f+rng.nextFloat()*0.4f; fx(1,u.x+rng.nextFloat()*2-1,u.y+0.2f,u.z+rng.nextFloat()*2-1,0,0,1.1f,0.7f,Terrain.COLOR[b]); } }
        if(d>0){ u.envAcc+=u.maxhp*d*dt; if(u.envAcc>=1f){ float dm=u.envAcc; u.envAcc=0; if(d>=0.008f) u.lastDmgT=0; envHurt(u,dm,Terrain.COLOR[b]); if(u.dead||u.down) return; } }
        float hl=Terrain.HEAL[b]; if(hl>0&&u.hp<u.maxhp) u.hp=Math.min(u.maxhp,u.hp+u.maxhp*hl*dt);
        if(b==World.B_FEY){ u.sk1-=dt*0.5f; u.sk2-=dt*0.5f; }
    }
    void envHurt(Unit t,float dmg,int color){ if(t.dead||t.down) return; t.hp-=dmg; t.flash=0.06f; floatText(t.x,t.y+2.2f,t.z,""+(int)Math.max(1,dmg),color); if(t.hp<=0){ if(!tryPhoenix(t)){ t.hp=0; die(null,t); } } }
    boolean canGo(Unit u,float x,float z){ return u.kind==2?world.walkable(x,z):world.swimmable(x,z); }
    boolean step(Unit u,float dx,float dz,float dt,float speedMul){
        float len=(float)Math.sqrt(dx*dx+dz*dz); if(len<1e-4f) return false; dx/=len; dz/=len;
        { if(u.riding) speedMul*=MOUNT_SPEED[u.mount]*(1f+0.05f*u.sk[Trees.R_SADDLE]+(u.sk[Trees.R_SPUR]>0?0.25f:0f)); else if(u.kind!=2){ Unit ld=u.kind==1&&u.owner!=null?u.owner:(u.team!=null?u.team.leader:null); if(ld!=null&&ld!=u&&ld.riding) speedMul*=MOUNT_SPEED[ld.mount]; } if(u.tal[2]>0) speedMul*=1f+0.03f*u.tal[2]; if(u.slowT>0) speedMul*=0.6f; if(u.blockHeld) speedMul*=0.5f; if(u.kind!=2){ int tr=lrk(u,Trees.W_TRAIL); if(tr>0) speedMul*=1f+0.03f*tr; } if(u.sneak) speedMul*=Math.min(1f,0.6f+sneakSpeedOf(u)); if(Aug.has(u,Aug.GALE)) speedMul*=1.25f; speedMul*=Math.max(0.3f,1f+u.am[Aug.A_SPEED]); if(Aug.has(u,Aug.LASTSTAND)&&u.hp<u.maxhp*0.25f) speedMul*=1.3f; }
        { float sm=Terrain.SPEED[u.terr]; if(sm<1f&&u.kind==0){ sm=1-(1-sm)*(1-(u.terr==World.B_SWAMP||u.terr==World.B_JUNGLE?resist(u,3):0)); } { int pr=u.kind!=2?lrk(u,Trees.W_PATH):0; if(sm<1f&&pr>0) sm=1-(1-sm)*(1-0.25f*pr); } speedMul*=sm; }
        if(u.swim) speedMul*=0.85f;
        if(u.terr==World.B_ICE){ float k=Math.min(1f,dt*3.5f*(1+2*resist(u,2))); dx=u.vx+(dx-u.vx)*k; dz=u.vz+(dz-u.vz)*k; float l2=(float)Math.sqrt(dx*dx+dz*dz); if(l2>1e-3f){ dx/=l2; dz/=l2; } }
        u.vx=dx; u.vz=dz;
        float sp=u.speed*speedMul*dt; float nx=u.x+dx*sp, nz=u.z+dz*sp;
        if(!canGo(u,nx,nz)){ if(canGo(u,nx,u.z)){ nz=u.z; } else if(canGo(u,u.x,nz)){ nx=u.x; } else if(!canGo(u,u.x,u.z)&&world.terrainHeight(nx,nz)>=world.terrainHeight(u.x,u.z)-0.05f){ /* stuck in deep water: always allow moving uphill */ } else return false; }
        float[] pos={nx,nz}; world.collide(pos,u.radius()); u.x=pos[0];u.z=pos[1]; u.face=(float)Math.atan2(dx,dz); u.anim+=dt*u.speed*1.6f; u.mv=0.15f; return true; }

    Unit nearestHostile(Unit u,float maxD){
        Unit best=null; float bd=maxD*maxD; boolean enemy=u.kind==2;
        for(Unit o:units){ if(o.dead||o.down||o==u) continue; if(enemy==(o.kind==2)) continue; if(enemy&&o.smokeT>0) continue; if(enemy&&o.kind==0&&o.fcls==u.cls&&o.fcls>=0&&!u.boss&&u.nem==0&&u.target!=o) continue; if(o.prey()&&!huntsPrey(u)) continue; float dx=o.x-u.x,dz=o.z-u.z; float d=dx*dx+dz*dz; if(d>=bd) continue; float lim=enemy?maxD*weather.detectMul()*Terrain.STEALTH[o.terr]*(Aug.has(o,Aug.WRAITH)?0.55f:1f)*Math.max(0.3f,1f-o.am[Aug.A_STEALTH])*sneakMul(u,o)*((enemy&&isBeast(u))?Math.max(0.3f,1f-0.3f*lrk(o,Trees.R_FRIEND)):1f):maxD; if(d<lim*lim&&d<bd){bd=d;best=o;} }
        return best; }

    void aiEnemy(Unit u,float dt){
        if(u.prey()){ aiPrey(u,dt); return; }
        if(u.windT>0){ heavyTick(u,dt); return; }
        if(u.pacT>0){ u.pacT-=dt; u.target=null; return; }
        if(u.fleeT>0){ u.fleeT-=dt; Unit f=u.target!=null&&!u.target.dead?u.target:nearestHostile(u,20f); if(f!=null) step(u,u.x-f.x,u.z-f.z,dt,1.1f); if(u.fleeT<=0) u.target=null; return; }
        if(u.target==null||u.target.dead||u.target.down||rng.nextFloat()<dt*0.5f){ float aggro=u.home!=null?20:15; if(u.boss) aggro=26; Unit cand=nearestHostile(u,aggro); if(u.target==null&&cand!=null&&cand.sneak){ if(!noticeTick(u,cand,aggro,dt)) cand=null; } else if(u.target==null&&u.alert>0) u.alert=Math.max(0f,u.alert-dt*0.5f); if(cand==null&&u.target!=null&&!u.target.dead&&!u.target.down&&u.invT<=0&&u.home==null){ u.invX=u.target.x; u.invZ=u.target.z; u.invT=6f; u.alert=Math.max(u.alert,0.6f); floatText(u.x,u.y+2.6f,u.z,"?",0xffd040); } u.target=cand; }
        Unit t=u.target;
        if(t==null){ if(u.invT>0){ u.invT-=dt; float ix=u.invX-u.x,iz=u.invZ-u.z; if(ix*ix+iz*iz>4f) step(u,ix,iz,dt,0.55f); return; } if(u.home!=null){ float dx=u.homeX-u.x,dz=u.homeZ-u.z; if(dx*dx+dz*dz>64) step(u,dx,dz,dt,u.home.startsWith("march:")?1f:0.6f);} return; }
        float dx=t.x-u.x,dz=t.z-u.z,d=(float)Math.sqrt(dx*dx+dz*dz);
        if(u.home!=null&&!u.home.startsWith("march:")){ float hx=u.homeX-u.x,hz=u.homeZ-u.z; if(hx*hx+hz*hz>45*45){ u.target=null; step(u,hx,hz,dt,1f); return; } }
        float range=u.range()+t.radius();
        if((u.cls==Defs.BARCHER||u.cls==Defs.DMAGE)&&!u.boss&&d<5.5f&&step(u,-dx,-dz,dt,0.9f)){ u.face=(float)Math.atan2(dx,dz); if(u.atkCd<=0&&d<=range) basicAttack(u,t); return; }
        if(d>range){ step(u,dx,dz,dt,1f); } else { u.face=(float)Math.atan2(dx,dz); if(u.atkCd<=0){ if(u.range()<4f&&bigFoe(u)&&u.heavyCd<=0&&rng.nextFloat()<0.4f) startHeavy(u,t); else basicAttack(u,t); } }
    }
    void aiAlly(Unit u,float dt){
        if(sea.pinned(u)){ if(u==active&&attackHeld&&!command) playerAttack(u); return; }
        boolean player=(u==active)&&!command; Team t=u.team;
        if(player){
            autoFightTick(u,dt); if(!af) walkTick(u,dt);
            float fx=-(float)Math.sin(camYaw),fz=-(float)Math.cos(camYaw),rx=(float)Math.cos(camYaw),rz=-(float)Math.sin(camYaw);
            float mx=fx*inZ+rx*inX,mz=fz*inZ+rz*inX; float m=(float)Math.sqrt(mx*mx+mz*mz);
            if(m>0.12f){ step(u,mx,mz,dt,Math.min(1f,m)); if(m>0.3f&&t!=null&&t.leader==u&&t.order!=O_HOLD) t.order=O_HOLD; }
            if(atkBuf>0f) atkBuf-=dt; if(attackHeld||atkBuf>0f) playerAttack(u);
            return; }
        if(u.kind==0&&u.rollCd<=0&&u.stun<=0&&!u.riding&&u.windT<=0){ for(Unit fo:units){ if(fo.kind!=2||fo.windT<=0||fo.windT>0.6f) continue; float ddx=u.x-fo.windX,ddz=u.z-fo.windZ; if(ddx*ddx+ddz*ddz>(HEAVY_R+0.6f)*(HEAVY_R+0.6f)) continue; if(rng.nextFloat()<dt*4f){ float L=(float)Math.sqrt(ddx*ddx+ddz*ddz); if(L<0.1f){ ddx=1f; ddz=0f; L=1f; } rollDir(u,ddx/L,ddz/L); return; } } }
        Unit lead=t!=null?t.leader:u.owner; if(lead!=null&&(lead.dead||!lead.inWorld)) lead=null; boolean isLead=lead==u||(lead==null&&t!=null);
        int stance=t!=null?t.stance:0; if(stance>=3&&!stanceOk(stance)) stance=0; boolean ambushSt=stance==3,wallSt=stance==4; if(stance>=3) stance=1; if(wallSt&&u.kind!=2) u.guard=Math.max(u.guard,0.4f); boolean attacking=t!=null&&t.order==O_ATTACK;
        float refX=lead!=null&&lead!=u?lead.x:(t!=null?t.x:u.x), refZ=lead!=null&&lead!=u?lead.z:(t!=null?t.z:u.z);
        float scan=attacking?28:stance==2?26:stance==1?9:13; if(u==active) scan=10;
        boolean huntLock=u.target!=null&&!u.target.dead&&u.target.prey()&&t!=null&&t.order==O_CAMP; if(u.target==null||u.target.dead||(!huntLock&&rng.nextFloat()<dt*0.7f)){ Unit tg=nearestHostile(u,scan); if(tg!=null&&stance!=2&&!attacking){ float rx=tg.x-refX,rz=tg.z-refZ; if(rx*rx+rz*rz>(scan+8)*(scan+8)) tg=null; } if(u.sneak&&tg!=null&&tg.target==null&&!tg.prey()) tg=null; u.target=tg; }
        Unit tg=u.target;
        if(tg!=null){ float dx=tg.x-u.x,dz=tg.z-u.z,d=(float)Math.sqrt(dx*dx+dz*dz); float range=u.range()+tg.radius();
            if(d>range){ if(stance!=1||d<range+3) step(u,dx,dz,dt,1f); } else { u.face=(float)Math.atan2(dx,dz); if(u.kind==0&&u.atkCd<=0&&u.artCd<=0&&u.gear[0]!=null&&rng.nextFloat()<0.35f&&weaponArt(u)){ } else if(u.atkCd<=0) basicAttack(u,tg); if(u.kind==0) autoSkills(u); }
            return; }
        boolean marching=t!=null&&t.order!=O_HOLD;
        if(marching&&(isLead||lead==null||lead==u)){
            float[] tp=marchTarget(t); int idx=t.members.indexOf(u); float ox=0,oz=0; if(lead!=u){ ox=((idx%5)-2)*1.7f; oz=(((idx/5)%5)-2)*1.7f; }
            float dx=tp[0]+ox-u.x,dz=tp[1]+oz-u.z; if(dx*dx+dz*dz>(lead==u?6f:3f)) step(u,dx,dz,dt,lead==u?1f:1f); return; }
        if(lead!=null&&lead!=u){ // formation around the leader
            int idx=t!=null?t.members.indexOf(u):(units.indexOf(u)%7); float ang=idx*0.9f+lead.face+3.14f; float off=3f+(u.kind==1?2.5f:1.5f);
            float tx=lead.x+(float)Math.cos(ang)*off,tz=lead.z+(float)Math.sin(ang)*off; float dx=tx-u.x,dz=tz-u.z; float d2=dx*dx+dz*dz;
            if(d2>4f) step(u,dx,dz,dt,d2>100?1.6f:1f); }
    }
    float[] marchTarget(Team t){ if(t.path!=null&&t.pi<t.path.size()) return t.path.get(t.pi); return baseTarget(t); }
    float[] baseTarget(Team t){
        switch(t.order){ case O_ATTACK: case O_GARRISON: { World.Poi p=t.targetPoi!=null?findPoi(t.targetPoi):null; if(p!=null) return new float[]{p.x,p.z}; break; }
            case O_JOIN: { if(active!=null) return new float[]{active.x,active.z}; break; }
            case O_JOINTEAM: { Team o=teamById(t.targetTeam); if(o!=null) return new float[]{o.x,o.z}; break; } }
        return new float[]{t.tx,t.tz}; }
    void autoSkills(Unit u){
        Defs.Cls c=u.hc(); boolean s1ok=u.sk1<=0, s2ok=u.sk2<=0;
        if(s1ok&&aiWantsSkill(u,c.s1)) castSkill(u,0);
        if(s2ok&&aiWantsSkill(u,c.s2)) castSkill(u,1);
    }
    boolean aiWantsSkill(Unit u,int s){
        if(s==Defs.HEAL){ for(Unit o:units) if(o.ally()&&!o.dead&&o.hp<o.maxhp*0.6f){ float dx=o.x-u.x,dz=o.z-u.z; if(dx*dx+dz*dz<81) return true; } return false; }
        if(s==Defs.GUARD) return u.hp<u.maxhp*0.7f; if(s==Defs.WARCRY||s==Defs.SUMMON) return nearestHostile(u,12)!=null;
        return nearestHostile(u,9)!=null; }

    // ---------- combat ----------
    public void playerAttack(Unit u){ if(sea.sailing&&sea.boarding==null){ sea.fireBroadside(); return; } if(u.atkCd>0||u.stun>0||u.blockHeld) return; Unit t=pickTarget(u,u.range()+1.5f+(u.style()==0?0.5f:6f+2f*u.sk[Trees.K_REACH]));
        if(t==null&&u.kind==0){ /* soft lock: a swing with a foe close by but off to the side turns and steps toward it instead of whiffing */ Unit nb=null; float bd=1e9f; float lr=u.style()==0?5.5f:0f; for(Unit o:units){ if(o.dead||o.kind!=2||(o.prey()&&!huntsPrey(u))) continue; float dx=o.x-u.x,dz=o.z-u.z,d=dx*dx+dz*dz; if(d<lr*lr&&d<bd){ bd=d; nb=o; } } if(nb!=null){ u.face=(float)Math.atan2(nb.x-u.x,nb.z-u.z); t=pickTarget(u,u.range()+1.5f+0.5f); if(t==null){ u.lungeT=0.16f; u.lungeX=(float)Math.sin(u.face); u.lungeZ=(float)Math.cos(u.face); u.atkCd=0.12f; u.attackAnim=0.2f; atkBuf=Math.max(atkBuf,0.2f); return; } } }
        atkBuf=0f; if(t!=null){ u.face=(float)Math.atan2(t.x-u.x,t.z-u.z); basicAttack(u,t);} else { u.atkCd=0.35f; u.attackAnim=0.25f; } }
    Unit pickTarget(Unit u,float maxD){
        Unit best=null; float bs=1e9f; for(Unit o:units){ if(o.dead||o.kind!=2) continue; if(o.prey()&&!huntsPrey(u)) continue; float dx=o.x-u.x,dz=o.z-u.z; float d=(float)Math.sqrt(dx*dx+dz*dz); if(d>maxD+o.radius()) continue;
            float ang=Math.abs(angDiff((float)Math.atan2(dx,dz),u.face)); float score=d+ang*3f; if(ang>1.6f&&d>2.5f) continue; if(score<bs){bs=score;best=o;} } return best; }
    static float angDiff(float a,float b){ float d=a-b; while(d>3.14159f) d-=6.28318f; while(d<-3.14159f) d+=6.28318f; return d; }
    void basicAttack(Unit u,Unit t){
        float cd=u.kind==2||u.beast||u.fcls>=0?(u.boss?1.1f:1.3f): u.hc().cd; if(Aug.has(u,Aug.QUICK)) cd*=0.77f; if(u.kind!=2&&u.style()!=0) cd*=u.kind==0?1f-0.10f*u.sk[Trees.K_VOLLEY]:1f-0.15f*lrk(u,Trees.K_VOLLEY); cd/=Math.max(0.5f,1f+u.am[Aug.A_ATKSPD]); if(u.kind==0&&u.gear[0]!=null) cd*=Defs.WSPEED[u.gear[0].wtype]; if(u.kind==0&&u.gear[0]==null) cd=0.8f;
        u.atkCd=cd*(u.kind==2?1f:1f); u.attackAnim=ATK_ANIM; if(u.kind!=2&&u.style()==0&&!u.beast){ u.swingN++;  float ddx=t.x-u.x,ddz=t.z-u.z,dl=(float)Math.sqrt(ddx*ddx+ddz*ddz); if(dl>1.6f){ u.lungeT=0.1f; u.lungeX=ddx/dl; u.lungeZ=ddz/dl; } } float D=atkDamage(u)*(0.9f+0.2f*rng.nextFloat()); boolean crit=rng.nextFloat()<0.1f+0.04f*u.sk[Trees.K_CRIT]; if(crit) D*=1.7f+(u.style()!=0&&u.sk[Trees.K_HEAD]>0?0.5f:0f); D=comboAttack(u,t,D); if(u.style()==0&&!u.beast&&u.kind!=2){ u.cstep=lastFin?2:(u.swingN&1); }
        if(u.style()==0&&!u.beast&&(u.kind==0||u.kind==3)){ float sx=t.x-u.x,sz=t.z-u.z,sl=(float)Math.sqrt(sx*sx+sz*sz)+1e-4f,sg=(u.swingN&1)==0?1f:-1f;
            if(lastFin){ fx(21,u.x,u.y+1.0f,u.z,sx/sl,sz/sl,3.6f,0.3f,0xffd060); fx(1,t.x,world.height(t.x,t.z),t.z,0,0,3.2f,0.35f,0xffc040); }
            else fx(20,u.x,u.y+1.2f,u.z,sx/sl,sz/sl,sg*2.6f,0.22f,0xe8f0ff); }
        int st=u.style(); if(u.kind==1&&!u.beast&&u.fcls<0) st=u.soldierStyle==1&&u.hc().style==0?(u.hc().style):u.hc().style;
        if(st==0){ hitHeavy=comboHeavy; hurt(u,t,D,crit?0xffc040:0xffffff,crit); hitHeavy=1f; weaponProc(u,t,D,lastFin); }
        else { Proj p=new Proj(); p.x=u.x;p.y=u.y+1.4f;p.z=u.z; float dx=t.x-u.x,dz=t.z-u.z,d=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f; float sp=st==1?24f:18f; p.vx=dx/d*sp;p.vz=dz/d*sp; p.dmg=D; p.friendly=u.ally(); p.life=1.2f; p.color=st==1?0xd8c090:0xc080ff; p.type=st; p.src=u; projs.add(p); }
    }
    public void hurt(Unit src,Unit t,float dmg,int color,boolean crit){
        if(t.dead||t.down) return; if(dmg>0f&&t==active&&dmg>t.maxhp*0.07f) shake=Math.max(shake,Math.min(0.32f,0.1f+dmg/t.maxhp)); else if(dmg>0f&&src==active&&crit) shake=Math.max(shake,0.12f); boolean unaware0=t.kind==2&&t.target==null; if(t.sneak&&src!=null&&t.kind!=2&&dmg>0){ if(t==active) sneakIn=false; t.sneak=false; } if(t.iframe>0&&src!=null&&src!=t&&dmg>0){ if(t.counterT<=0){ t.counterT=3f; t.rollCd=Math.min(t.rollCd,0.5f); floatText(t.x,t.y+2.6f,t.z,"PERFECT DODGE",0xffe080); } else floatText(t.x,t.y+2.2f,t.z,"dodge",0xc0ffc0); return; }
        if(t.kind==1&&t.guard>0&&src!=null&&src.kind==2&&dmg>0&&src.range()<4f&&frontal(t,src)&&rng.nextFloat()<0.3f){ floatText(t.x,t.y+2.6f,t.z,"parry",0xffe080); fx(2,t.x,t.y+1f,t.z,0,0,2f,0.3f,0xffe080); if(src.staggerImm<=0f) stagger(src); knock(t,src,1.6f); return; }
        if(t.blockHeld&&src!=null&&src!=t&&dmg>0&&t.kind!=2&&frontal(t,src)){ if(t.blockT<0.28f+0.08f*t.sk[Trees.C_PARRY]){ t.counterT=3f; t.rollCd=0f; floatText(t.x,t.y+2.6f,t.z,"PARRY!",0xffe080); fx(2,t.x,t.y+1f,t.z,0,0,2.5f,0.4f,0xffe080); if(src.kind==2){ src.staggerImm=0f; stagger(src); knock(t,src,2.2f); } return; } dmg*=0.3f; floatText(t.x,t.y+2.2f,t.z,"blocked",0xc0d0ff); if(hitHeavy>=3f){ hitHeavy=1f; stagger(t); floatText(t.x,t.y+3.1f,t.z,"GUARD BROKEN",0xff8060); } }
        int attLv=src!=null?src.level:t.level; if(t.riding&&dmg>0){ ridHit=t; if(t.sk[Trees.R_HARDY]>0&&rng.nextFloat()<0.25f*t.sk[Trees.R_HARDY]){ floatText(t.x,t.y+2.6f,t.z,"holds the saddle",0xc0a060); } else { t.riding=false; t.dismountT=8f; say(t.name+" is thrown from the saddle!"); } } if(src!=null&&src.kind==0&&src.tal[0]>0) dmg*=1f+0.05f*src.tal[0]; if(t.kind==0&&t.tal[4]>0) dmg*=1f-0.04f*t.tal[4]; dmg*=moralDmgMul(src,t); dmg=folk.hit(src,t,dmg); if(src!=null&&src.loreImbT>0f&&t.kind==2&&dmg>0f){ dmg*=1f+src.loreImbMul; if(src.loreImbSt>=0&&rng.nextFloat()<0.35f) applyStatus(src,t,src.loreImbSt,Math.max(1f,dmg*0.4f)); } dmg=treeDmg(src,t,dmg); if(t.shockT>0) dmg*=1.15f; if(t.brokenT>0) dmg*=1.3f;
        dmg*=alch.mul(src,t);
        if(Aug.any(t)||Aug.any(src)||t.markT>0||bannerNear(src)){ dmg=augHurt(src,t,dmg); if(dmg<0) return; }
        if(src!=null&&src.kind!=2&&t.brokenT>0&&dmg>0&&!crit){ dmg*=1.5f; t.brokenT=0f; floatText(t.x,t.y+3.4f,t.z,"CRUSHING",0xff8040); }
        if(src!=null&&(src.nem>0||t.nem>0)) dmg=nemesis.adjust(src,t,dmg); if((t.champ>0)||(src!=null&&src.champ>0)) dmg=champs.adjust(src,t,dmg);
        float a=armor(t); float red=a/(a+25+5*attLv); if(t.guard>0) red=Math.min(0.9f,red+0.55f); dmg*=(1-Math.min(0.85f,red)); dmg=combatHit(src,t,dmg,crit);
        if(t==active) dmg=destiny.onHit(t,dmg);
        t.hp-=dmg; if(src!=null&&src.kind==0&&src.fcls>=0&&src.sk[Trees.K_LAST]>0&&!src.dead) src.hp=Math.min(src.maxhp,src.hp+dmg*0.04f*src.sk[Trees.K_LAST]); t.flash=0.12f; if(t.hitT<=0&&dmg>=t.maxhp*0.04f) t.hitT=0.5f; snd(crit?Sfx.CRIT:Sfx.HIT,t.x,t.z); t.lastDmgT=0; floatText(t.x,t.y+2.2f,t.z,(crit?"!":"")+(int)Math.max(1,dmg),t.ally()?0xff6060:color);
        if(t.kind==2&&src!=null&&t.target==null) t.target=src; combatProc(src,t,dmg); stealthNoise(src,t,unaware0); treeAfter(src,t,dmg);
        if(t.hp>0) moraleCheck(t,src);
        if(t.hp<=0&&(tryPhoenix(t)||destiny.unbroken(t))){ if(src!=null&&Aug.any(src)) augOnHit(src,t,dmg); return; }
        if(t.hp<=0){ t.hp=0; die(src,t); }
        if(src!=null&&src!=t&&Aug.any(src)) augOnHit(src,t,dmg);
    }
    void die(Unit killer,Unit t){
        if(t.prey()){ huntKill(killer,t); return; }
        if(t.kind==2){ rout(t); t.dead=true; kills++; trials.onKill(killer,t); live.onKill(t); bestiary.onKill(t); champs.onKill(killer,t); if(t.champ>0&&rng.nextFloat()<0.3f) treasure.give("taken from "+t.name); nemesis.onKillBy(killer,t); beasts.onKill(killer,t); nemesis.onFoeDeath(killer,t); folk.onKill(killer,t); necro.onKill(killer,t); necro.onFoeKilled(killer,t); popX=t.x; popY=t.y+1.2f; popZ=t.z; popOn=true; { int b=Math.max(0,Math.min(13,t.terr)); float m=(t.boss?6f:0.35f)*(0.6f+0.1f*t.level); if(t.home==null||t.boss) { float[] d=new float[4]; for(int i=0;i<4;i++) d[i]=YF[b][i]*m*(i==0?0.8f:0.5f)*(rng.nextFloat()<0.5f?1f:0f); { Unit km=killer!=null&&killer.kind==0?killer:active; float mm=(Aug.has(km,Aug.TREASURE)?1.3f:1f)*(1f+km.am[Aug.A_MATS]); if(mm!=1f) for(int i=0;i<4;i++) d[i]*=mm; } giveMat(d); } } snd(Sfx.FOE_DIE,t.x,t.z); snd(Sfx.COIN,t.x,t.z); Defs.Foe f=t.fc(); questKill(t); long xp=(long)(f.xp*(0.8f+0.2f*t.level)*(t.boss?4:1)*Terrain.XP[t.terr]); gainXp(killer!=null&&killer.kind==0?killer:active,xp);
            int g=(int)((2+t.level*1.5f)*f.xp/10f*(0.6f+0.8f*rng.nextFloat())*(t.boss?3:1)*Terrain.GOLD[t.terr]); { Unit kr=killer!=null&&killer.kind==0?killer:active; if(Aug.has(kr,Aug.MIDAS)) g=(int)(g*1.5f); g=(int)(g*(1f+kr.am[Aug.A_GOLD])); g=(int)(g*(1f+0.06f*kr.tal[3]+0.06f*kr.sk[Trees.D_FORTUNE])); if(killer!=null&&killer.kind!=0&&killer.kind!=2) g=(int)(g*(1f+0.15f*lrk(killer,Trees.U_CREW))); if(kr.am[Aug.A_KILLHEAL]>0) kr.hp=Math.min(kr.maxhp,kr.hp+kr.maxhp*kr.am[Aug.A_KILLHEAL]); treeKill(kr,t); if(Aug.has(kr,Aug.SOUL)){ kr.hp=Math.min(kr.maxhp,kr.hp+kr.maxhp*0.15f); kr.sk1=kr.sk2=0; } } gold+=g; floatText(t.x,t.y+2.8f,t.z,"+"+g+"g",0xffd040); bountyKill(t); if(t.aug[0]>=0) grantRune(t.aug[0],t); if(t.aug[1]>=0) grantRune(t.aug[1],t); if(t.home!=null&&t.home.equals("march:rival")){ gainXp(active,(long)(t.level*60)); say("The rival wielder falls!"); }
            Unit kl=killer!=null&&killer.kind==0?killer:active; float dc=t.boss?1f:(0.14f+Terrain.LOOT[t.terr])*(Aug.has(kl,Aug.TREASURE)?1.3f:1f)*(1f+kl.am[Aug.A_LOOT]); float bf=(Aug.has(kl,Aug.BLAST)?0.4f:0f)+kl.am[Aug.A_BLAST]; if(bf>0&&!augRec){ augRec=true; try{ float bd=t.maxhp*bf; fx(1,t.x,t.y,t.z,0,0,6f,0.8f,0xff5000); for(Unit o:new ArrayList<>(units)){ if(o==t||o.dead||o.down||o.kind!=2||dist2xz(o.x,o.z,t.x,t.z)>36f) continue; hurt(kl,o,bd,0xff5000,false); } } finally { augRec=false; } }  if(rng.nextFloat()<dc){ int rar=t.boss?Math.max(1,rng.nextInt(5)):-1; giveItem(Item.gen(rng,t.level+(t.boss?2:0),rng.nextInt(5),rar)); }
            if(rng.nextFloat()<0.05f) { potions++; lootPop(t.x,t.y+1.2f,t.z,16,0); say("Found a healing potion."); }
            if(t.boss){ say("The "+t.name+" is slain!"); lore.bossLore(t,killer); if(rng.nextFloat()<0.22f) rollRelic(t.level); } sea.questDrop(t); if(Defs.isLegend(t.cls)) legendDrop(killer,t); popOn=false; { int nc=t.boss?5:2; for(int i=0;i<nc;i++) lootPop(t.x,t.y+1.2f,t.z,0,0); if(t.boss) lootPop(t.x,t.y+1.5f,t.z,1,0); } }
        else if(t.kind==0&&alch.phoenixSave(t)){ }
        else if(t.kind==0){ nemesis.onHeroDown(killer,t); snd(Sfx.FALL,t.x,t.z); t.down=true; t.reviveT=40f; t.target=null; say(t.name+" has fallen!"); t.hasGoal=false; }
        else { if(t.beast) beasts.onBeastDown(killer,t); else if(t.kind==1){ nemesis.onSoldierDown(killer,t); necro.onSoldierDown(t); } t.dead=true; if(t.team!=null) t.team.members.remove(t); }
    }
    public boolean usePotion(){ if(potions<=0||active==null||active.hp>=active.maxhp) return false; potions--; active.drinkT=0.8f; fx(1,active.x,active.y+0.2f,active.z,0f,0f,1.1f,0.8f,0x60ff60); snd(Sfx.POTION,active.x,active.z); active.hp=Math.min(active.maxhp,active.hp+active.maxhp*(0.55f+0.15f*active.sk[Trees.W_HERB])); cleanse(active); floatText(active.x,active.y+2.4f,active.z,"+HP",0x60ff60); return true; }
    public int potionCost(){ return (int)((25+active.level*6)*renownDisc()); }
    public boolean buyPotion(){ if(gold<potionCost()) return false; gold-=potionCost(); potions++; return true; }

    void updateProjs(float dt){
        for(int i=projs.size()-1;i>=0;i--){ Proj p=projs.get(i); p.x+=p.vx*dt;p.z+=p.vz*dt; p.life-=dt; boolean hit=false;
            for(Unit u:units){ if(u.dead||u.down||u.ally()==p.friendly) continue; float dx=u.x-p.x,dz=u.z-p.z; float r=u.radius()+0.5f; if(dx*dx+dz*dz<r*r){ hit=true; break; } }
            if(hit||p.life<=0){
                if(p.aoe>0){ for(Unit u:new ArrayList<>(units)){ if(u.dead||u.down||u.ally()==p.friendly) continue; float dx=u.x-p.x,dz=u.z-p.z; if(dx*dx+dz*dz<p.aoe*p.aoe){ hurt(p.src,u,p.dmg,0xff8030,false); if(p.type==3&&!u.dead&&!u.down) applyStatus(p.src,u,ST_BURN,p.dmg); } } fx(2,p.x,world.height(p.x,p.z),p.z,0,0,p.aoe,0.5f,0xff6020); }
                else if(hit){ for(Unit u:units){ if(u.dead||u.down||u.ally()==p.friendly) continue; float dx=u.x-p.x,dz=u.z-p.z; float r=u.radius()+0.5f; if(dx*dx+dz*dz<r*r){ hurt(p.src,u,p.dmg,0xffffff,false); if(p.src!=null&&p.src.kind==0&&p.type==1&&p.src.sk[Trees.K_PIERCE]>0&&!u.dead&&rng.nextFloat()<0.15f*p.src.sk[Trees.K_PIERCE]) applyStatus(p.src,u,ST_BLEED,p.dmg); break; } } }
                projs.remove(i); } }
    }
    void separate(){
        int n=units.size(); for(int i=0;i<n;i++){ Unit a=units.get(i); if(a.dead) continue; for(int j=i+1;j<n;j++){ Unit b=units.get(j); if(b.dead) continue; float dx=b.x-a.x,dz=b.z-a.z; float d2=dx*dx+dz*dz; float rr=a.radius()+b.radius();
            if(d2<rr*rr&&d2>1e-6f){ float d=(float)Math.sqrt(d2),push=(rr-d)*0.5f; dx/=d;dz/=d; if(a!=active||command){a.x-=dx*push;a.z-=dz*push;} if(b!=active||command){b.x+=dx*push;b.z+=dz*push;} } } }
    }
    public List<Unit> enemiesWithin(Unit u,float r,int max){
        ArrayList<Unit> l=new ArrayList<>(); for(Unit o:units){ if(o.dead||o.kind!=2&&u.kind==2) continue; if((o.kind==2)==(u.kind==2)) continue; if(o.dead||o.down) continue; float dx=o.x-u.x,dz=o.z-u.z; if(dx*dx+dz*dz<(r+o.radius())*(r+o.radius())) l.add(o); }
        Collections.sort(l,(a,b)->Float.compare(dist2(u,a),dist2(u,b))); return l.size()>max?l.subList(0,max):l; }
    static float dist2(Unit a,Unit b){ float dx=a.x-b.x,dz=a.z-b.z; return dx*dx+dz*dz; }
    public float skillCd(Unit u,int i){ return i==0?u.sk1:u.sk2; }
    public int skillId(Unit u,int i){ return i==0?u.hc().s1:u.hc().s2; }
    public boolean castSkill(Unit u,int idx){
        if(u.stun>0||u.dead||u.down) return false; float cd=idx==0?u.sk1:u.sk2; if(cd>0) return false; int s=skillId(u,idx); float D=atkDamage(u); boolean ok=false;
        Unit nt=nearestHostile(u,16); if(nt!=null&&u==active&&!command) {}
        switch(s){
        case Defs.CLEAVE: { List<Unit> l=enemiesWithin(u,4f,20); if(l.isEmpty()) return false; for(Unit e:l){ hurt(u,e,D*1.7f,0xffd060,false); applyStatus(u,e,ST_BLEED,D); } fx(3,u.x,u.y,u.z,0,0,4f,0.35f,0xffd060); ok=true; break; }
        case Defs.CHARGE: { float dx=(float)Math.sin(u.face),dz=(float)Math.cos(u.face); if(nt!=null&&nt!=null){ dx=nt.x-u.x; dz=nt.z-u.z; float L=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f; dx/=L; dz/=L; }
            u.chgT=CHG_TIME; u.chgX=dx; u.chgZ=dz; if(u.chgHit!=null) u.chgHit.clear(); u.face=(float)Math.atan2(dx,dz); u.swimT=0f; fx(3,u.x,u.y,u.z,0,0,2.8f,0.3f,0xffa040); ok=true; break; }
        case Defs.GUARD: { u.guard=6f; for(Unit o:units) if(o.ally()&&!o.dead&&o!=u&&dist2(u,o)<36) o.guard=Math.max(o.guard,3f); fx(2,u.x,u.y,u.z,0,0,2.5f,0.8f,0x80c0ff); ok=true; break; }
        case Defs.HEAL: { boolean any=false; float amt=(30+u.level*8+0.2f*u.maxhp)*(1f+0.12f*u.sk[Trees.P_MEND]); for(Unit o:units){ if(!o.ally()||o.dead||o.down||dist2(u,o)>100) continue; cleanse(o); if(o.hp<o.maxhp){ any=true; o.hp=Math.min(o.maxhp,o.hp+amt); floatText(o.x,o.y+2.4f,o.z,"+"+(int)amt,0x60ff60); } } if(!any) return false; fx(2,u.x,u.y,u.z,0,0,9f,0.6f,0x60ff90); ok=true; break; }
        case Defs.VOLLEY: { float base=nt!=null?(float)Math.atan2(nt.x-u.x,nt.z-u.z):u.face; for(int i=-3;i<=3;i++){ Proj p=new Proj(); float a=base+i*0.13f; p.x=u.x;p.y=u.y+1.4f;p.z=u.z; p.vx=(float)Math.sin(a)*24f;p.vz=(float)Math.cos(a)*24f; p.dmg=D*0.75f; p.friendly=true; p.life=0.8f; p.color=0xd8c090; p.type=1; p.src=u; projs.add(p);} u.face=base; ok=true; break; }
        case Defs.FIREBALL: { if(nt==null) return false; Proj p=new Proj(); float dx=nt.x-u.x,dz=nt.z-u.z,d=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f; p.x=u.x;p.y=u.y+1.4f;p.z=u.z; p.vx=dx/d*16f;p.vz=dz/d*16f; p.dmg=D*2.2f; p.aoe=4f; p.friendly=true; p.life=1.4f; p.color=0xff6020; p.type=3; p.src=u; projs.add(p); u.face=(float)Math.atan2(dx,dz); ok=true; break; }
        case Defs.BACKSTAB: { Unit t=nearestHostile(u,10); if(t==null) return false; float dx=t.x-u.x,dz=t.z-u.z,d=(float)Math.sqrt(dx*dx+dz*dz)+1e-4f; u.x=t.x+dx/d*1.4f; u.z=t.z+dz/d*1.4f; u.face=(float)Math.atan2(-dx,-dz); hurt(u,t,D*3f,0xff4040,true); applyStatus(u,t,ST_BLEED,D); applyStatus(u,t,ST_BLEED,D); fx(2,u.x,u.y,u.z,0,0,1.5f,0.3f,0x303040); ok=true; break; }
        case Defs.SUMMON: { for(int i=0;i<2;i++){ Unit s2=new Unit(); s2.kind=3;s2.cls=u.cls;s2.level=u.level;s2.name="Risen Dead";s2.owner=u; s2.x=u.x+rng.nextFloat()*3-1.5f;s2.z=u.z+rng.nextFloat()*3-1.5f;s2.y=world.height(s2.x,s2.z); s2.life=40f*(1+u.sk[Trees.N_LICH]); s2.speed=4.6f; s2.maxhp=computeMaxHp(s2)*1.4f; s2.hp=s2.maxhp; units.add(s2);} fx(2,u.x,u.y,u.z,0,0,3f,0.8f,0x8040c0); ok=true; break; }
        case Defs.DRAIN: { List<Unit> l=enemiesWithin(u,8f,3); if(l.isEmpty()) return false; float tot=0; for(Unit e:l){ float b=e.hp; hurt(u,e,D*1.1f,0xb040ff,false); applyStatus(u,e,ST_CHILL,D); tot+=Math.max(0,b-Math.max(0,e.hp)); fx(4,u.x,u.y+1.2f,u.z,e.x,e.z,0.2f,0.3f,0xb040ff);} u.hp=Math.min(u.maxhp,u.hp+tot*0.5f*(1+u.sk[Trees.N_LICH])); ok=true; break; }
        case Defs.WARCRY: { for(Unit o:units) if(o.ally()&&!o.dead&&dist2(u,o)<144) o.warcry=8f; fx(2,u.x,u.y,u.z,0,0,12f,0.7f,0xff8040); ok=true; break; }
        case Defs.POISON: { List<Unit> l=enemiesWithin(u,6f,30); if(l.isEmpty()) return false; for(Unit e:l){ e.poison=6f; e.poisonDps=D*0.4f; } fx(2,u.x,u.y,u.z,0,0,6f,1.0f,0x60c040); ok=true; break; }
        case Defs.STORM: { List<Unit> l=enemiesWithin(u,14f,5); if(l.isEmpty()) return false; for(Unit e:l){ hurt(u,e,D*1.4f,0x80c0ff,false); applyStatus(u,e,ST_SHOCK,D); fx(4,e.x,e.y+6,e.z,e.x,e.z,0.3f,0.3f,0xa0d0ff);} ok=true; break; }
        case Defs.SLAM: { List<Unit> l=enemiesWithin(u,5f,30); if(l.isEmpty()) return false; for(Unit e:l){ hitHeavy=2f; hurt(u,e,D*1.3f,0xc0a060,false); hitHeavy=1f; applyStatus(u,e,ST_SUNDER,D); e.stun=Math.max(e.stun,2f);} fx(3,u.x,u.y,u.z,0,0,5f,0.5f,0xc0a060); ok=true; break; }
        case Defs.SMITE: { Unit t=nearestHostile(u,10); if(t==null) return false; hurt(u,t,D*2.2f,0xfff080,false); applyStatus(u,t,ST_BURN,D); u.hp=Math.min(u.maxhp,u.hp+u.maxhp*0.12f); fx(4,t.x,t.y+8,t.z,t.x,t.z,0.5f,0.35f,0xfff080); ok=true; break; }
        }
        if(ok){ float c=Defs.SKILL_CD[s]*(Aug.has(u,Aug.SAGE)?0.75f:1f)*Math.max(0.4f,1f-u.am[Aug.A_CDR])*(1f-0.04f*u.tal[6])*(1f-0.03f*u.sk[Trees.M_FOCUS]); if(idx==0) u.sk1=c; else u.sk2=c; u.attackAnim=0.4f; u.skId=s; u.skT=SK_TIME; }
        return ok;
    }

    // ---------- commands (map view) ----------
    public void commandMove(float x,float z){ Team t=playerTeam(); if(t!=null) orderMove(t,x,z); }
    public void commandAttack(Unit t){ Team pt=playerTeam(); if(pt==null) return; for(Unit h:pt.members){ if(!h.dead&&!h.down){ h.target=t; } } }
    public Unit unitAt(float x,float z,float r){ Unit b=null; float bd=r*r; for(Unit u:units){ if(u.dead||u.kind!=2) continue; float d=(u.x-x)*(u.x-x)+(u.z-z)*(u.z-z); if(d<bd){bd=d;b=u;} } return b; }

    public World.Poi hub(){ if(active==null) return null; World.Poi p=world.nearestPoi(active.x,active.z,22); if(p==null) return null;
        if(p.type==World.T_TOWN||p.type==World.T_VILLAGE) return hostile.contains(p.id)?null:p; if(isOwned(p)) return p; return null; }


    // ================= teams, armies, strategic orders =================
    public Team newTeam(String name){ Team t=new Team(); t.id=teamSeq++; t.name=name; teams.add(t); return t; }
    public Team teamById(int id){ for(Team t:teams) if(t.id==id) return t; return null; }
    public ArrayList<Team> commandTeams(){ ArrayList<Team> r=new ArrayList<>(); for(Team t:teams) if(!t.crew) r.add(t); return r; }
    public Team playerTeam(){ return active!=null?active.team:null; }
    public void addUnit(Unit u){ if(!u.inWorld){ u.inWorld=true; units.add(u); } }
    public void removeUnit(Unit u){ if(u.inWorld){ u.inWorld=false; units.remove(u); } }
    public void addToTeam(Team t,Unit u){ if(u.team==t) return; if(u.team!=null) u.team.members.remove(u); u.team=t; if(!t.members.contains(u)) t.members.add(u); u.target=null; }
    public Unit firstHero(Team t){ for(Unit u:t.members) if(u.kind==0&&!u.dead) return u; return null; }
    public void materialize(Team t){
        t.real=true; int i=0; for(Unit m:t.members){ if(m.dead) continue; float ang=i*0.9f+1f,r=i==0?0f:2.5f+0.35f*i; m.x=t.x+(float)Math.cos(ang)*r; m.z=t.z+(float)Math.sin(ang)*r; if(!world.walkable(m.x,m.z)){ m.x=t.x; m.z=t.z; } m.y=world.height(m.x,m.z); m.target=null; addUnit(m); i++; } }
    public void dematerialize(Team t){ t.real=false; for(Unit m:t.members){ removeUnit(m); m.target=null; } }
    boolean enemyNear(Team t){ for(Unit e:units) if(e.kind==2&&!e.prey()&&!e.dead&&dist2xz(e.x,e.z,t.x,t.z)<28*28) return true; return false; }
    /** Move a hero (and not their soldiers) into another team instantly. */
    public void moveHero(Unit h,Team to){ Team from=h.team; if(from==to||to.temp) return; if(from!=null){ from.members.remove(h); if(from.leader==h) from.leader=firstHero(from); if(from.members.isEmpty()) teams.remove(from); } addToTeam(to,h); if(to.leader==null) to.leader=h; if(to.real&&!h.inWorld) addUnit(h); else if(!to.real) removeUnit(h); }
    public void mergeTeams(Team from,Team to){ if(from==to||from.temp||to.temp) return; ArrayList<Unit> ms=new ArrayList<>(from.members); for(Unit m:ms){ addToTeam(to,m); if(to.real){ if(!m.inWorld){ m.x=to.x+rng.nextFloat()*4-2; m.z=to.z+rng.nextFloat()*4-2; m.y=world.height(m.x,m.z); addUnit(m); } } else removeUnit(m); }
        if(to.leader==null) to.leader=firstHero(to); teams.remove(from); say(from.name+" joins "+to.name+"."); }
    public Team heroOwnTeam(Unit h){
        if(h.team!=null&&h.team.members.size()==1) return h.team; Team old=h.team; Team t=newTeam(h.name.split(" ")[0]+"'s Company");
        if(old!=null){ old.members.remove(h); if(old.leader==h) old.leader=firstHero(old); t.x=old.x; t.z=old.z; t.real=old.real; } t.x=h.x; t.z=h.z; t.real=h.inWorld; addToTeam(t,h); t.leader=h; say(h.name+" now leads their own company."); return t; }
    /** Assign a hero to another team: instantly if close, otherwise the hero's company marches over to join. */
    public void assignHero(Unit h,Team to){
        if(h.team==to||to.temp||(h.team!=null&&h.team.temp)) return; Team own=h.team; if(own!=null&&own.members.size()>1) own=heroOwnTeam(h);
        if(own==null){ own=heroOwnTeam(h); }
        float d2=dist2xz(own.x,own.z,to.x,to.z); if(d2<25*25){ moveHero(h,to); say(h.name+" joins "+to.name+"."); } else { own.order=O_JOINTEAM; own.targetPoi=null; own.targetTeam=to.id; planPath(own); say(h.name+" is marching to join "+to.name+"."); } }
    public Team splitTeam(Team t,float frac){ if(t.temp) return null;
        ArrayList<Unit> sol=new ArrayList<>(); for(Unit u:t.members) if(u.kind!=0) sol.add(u); int n=(int)(sol.size()*frac); if(n<=0) return null;
        Team a=newTeam("Army "+(armySeq++)); a.x=t.x;a.z=t.z;a.real=t.real; for(int i=0;i<n;i++){ addToTeam(a,sol.get(i)); } say(a.name+" detached from "+t.name+" ("+n+" troops)."); return a; }
    public Team formArmy(World.Poi p){
        Own o=owned.get(p.id); if(o==null||o.stock()==0) return null; Team a=newTeam("Army "+(armySeq++)); a.x=p.x+4;a.z=p.z+4; int lv=Math.max(1,p.level+o.barracks*2);
        for(int c=1;c<=3;c++){ for(int i=0;i<o.troops[c];i++) addToTeam(a,makeSoldier(c,lv,a.x,a.z)); o.troops[c]=0; }
        a.real=dist2xz(a.x,a.z,active.x,active.z)<120*120; if(a.real) materialize(a); say(a.name+" musters at "+p.name+" ("+a.members.size()+" troops)."); return a; }
    public boolean recruitTroop(World.Poi p,int cls){
        Own o=owned.get(p.id); if(o==null) return false; int cost=troopCost(p); int[] mc=troopMat(cls); if(gold<cost||!canPay(mc)||o.stock()>=6+6*o.barracks+(o.special==1?4:0)) return false; gold-=cost; pay(mc); o.troops[cls]++; return true; }
    public static int resCap(Own o){ return 3+4*o.barracks+(o.special==1?4:0); }
    public int troopCost(World.Poi p){ Own o=owned.get(p.id); return (int)((25+8*p.level)*(o!=null&&o.special==2?0.7f:1f)*Morality.troopCostMul(align)*(1f-0.05f*pk(Trees.L_QUARTER))*folk.legacy.mul("troop")); }
    public void orderHold(Team t){ if(t.temp) return; t.path=null; t.order=O_HOLD; t.targetPoi=null; for(Unit m:t.members) m.target=null; }
    public void orderMove(Team t,float x,float z){ if(t.temp) return; t.order=O_MOVE; t.tx=x; t.tz=z; t.targetPoi=null; for(Unit m:t.members) m.target=null; planPath(t); }
    public void orderAttack(Team t,World.Poi p){ if(t.temp) return; if(isOwned(p)){ orderGarrison(t,p); return; } t.order=O_ATTACK; t.targetPoi=p.id; t.tx=p.x; t.tz=p.z; if((p.type==World.T_TOWN||p.type==World.T_VILLAGE)) startConquest(p); say(t.name+" marches on "+p.name+"."); planPath(t); }
    public void orderGarrison(Team t,World.Poi p){ if(t.temp) return; t.order=O_GARRISON; t.targetPoi=p.id; t.tx=p.x; t.tz=p.z; planPath(t); }
    public void orderJoinPlayer(Team t){ if(t==playerTeam()||t.temp) return; t.order=O_JOIN; t.targetPoi=null; planPath(t); }
    public void takeControl(Team t){ if(t.temp) return;
        Unit u=t.leader!=null&&!t.leader.dead&&!t.leader.down?t.leader:null; if(u==null) for(Unit m:t.members) if(!m.dead&&!m.down){ u=m; break; } if(u==null) return;
        if(!t.real){ t.real=false; materialize(t); } setActive(u); t.order=O_HOLD; command=false; say("You take direct control of "+u.name+" ("+t.name+")."); }

    // ---------- pathfinding (coarse grid A*) ----------
    final HashMap<Long,Boolean> walkCache=new HashMap<>();
    boolean cellWalk(int cx,int cz){ if(walkCache.size()>150000) walkCache.clear(); long k=((long)cx<<32)^(cz&0xffffffffL); Boolean b=walkCache.get(k); if(b==null){ b=world.height(cx*16+8f,cz*16+8f)>-0.4f; walkCache.put(k,b); } return b; }
    public ArrayList<float[]> findPath(float x0,float z0,float x1,float z1){
        int sx=World.floorDiv(x0,16),sz=World.floorDiv(z0,16),gx=World.floorDiv(x1,16),gz=World.floorDiv(z1,16);
        if(!cellWalk(gx,gz)){ boolean f=false; for(int r=1;r<=5&&!f;r++) for(int i=-r;i<=r&&!f;i++) for(int j=-r;j<=r&&!f;j++) if(cellWalk(gx+i,gz+j)){ gx+=i; gz+=j; f=true; } if(!f) return null; }
        if(sx==gx&&sz==gz){ ArrayList<float[]> p=new ArrayList<>(); p.add(new float[]{x1,z1}); return p; }
        HashMap<Long,Float> cost=new HashMap<>(); HashMap<Long,Long> from=new HashMap<>(); PriorityQueue<double[]> open=new PriorityQueue<>((a,b)->Double.compare(a[0],b[0]));
        long sk=((long)sx<<32)^(sz&0xffffffffL); cost.put(sk,0f); open.add(new double[]{0,sx,sz}); int expanded=0; boolean found=false; long gk=((long)gx<<32)^(gz&0xffffffffL);
        int[] dx={1,-1,0,0,1,1,-1,-1},dz={0,0,1,-1,1,-1,1,-1};
        while(!open.isEmpty()&&expanded<30000){ double[] n=open.poll(); int cx=(int)n[1],cz=(int)n[2]; long ck=((long)cx<<32)^(cz&0xffffffffL); expanded++; if(ck==gk){ found=true; break; }
            float cg=cost.get(ck); if(n[0]>cg+octile(cx,cz,gx,gz)*1.5f+1e-3f&&false) continue;
            for(int k=0;k<8;k++){ int nx=cx+dx[k],nz=cz+dz[k]; if(!cellWalk(nx,nz)) continue; if(k>=4&&(!cellWalk(cx+dx[k],cz)||!cellWalk(cx,cz+dz[k]))) continue;
                float ng=cg+(k<4?1f:1.414f); long nk=((long)nx<<32)^(nz&0xffffffffL); Float old=cost.get(nk); if(old==null||ng<old){ cost.put(nk,ng); from.put(nk,ck); open.add(new double[]{ng+octile(nx,nz,gx,gz)*1.5f,nx,nz}); } } }
        if(!found) return null;
        ArrayList<float[]> rev=new ArrayList<>(); long k=gk; while(k!=sk){ int cx=(int)(k>>32),cz=(int)k; rev.add(new float[]{cx*16+8f,cz*16+8f}); Long p=from.get(k); if(p==null) break; k=p; }
        ArrayList<float[]> path=new ArrayList<>(); for(int i=rev.size()-1;i>=0;i-=1){ if(i%2==0||i==0) path.add(rev.get(i)); }
        if(!path.isEmpty()) path.set(path.size()-1,new float[]{x1,z1}); else path.add(new float[]{x1,z1}); return path; }
    static float octile(int ax,int az,int bx,int bz){ float dx=Math.abs(ax-bx),dz=Math.abs(az-bz); return Math.max(dx,dz)+0.414f*Math.min(dx,dz); }
    public void planPath(Team t){
        if(t.order==O_HOLD){ t.path=null; return; } float[] b=baseTarget(t); ArrayList<float[]> p=findPath(t.x,t.z,b[0],b[1]); t.path=p; t.pi=0; t.repathT=4f;
        if(p==null) say(t.name+": no route to that destination."); }
    void moveAbstract(Team t,float dt){
        if(t.order==O_HOLD) return; float[] tp=marchTarget(t); float dx=tp[0]-t.x,dz=tp[1]-t.z; float d=(float)Math.sqrt(dx*dx+dz*dz); if(d<2.5f) return;
        float sp=4.4f*dt*Terrain.SPEED[world.biome(t.x,t.z)]; dx/=d; dz/=d; float[] tries={0,0.5f,-0.5f,1f,-1f,1.6f,-1.6f};
        for(float a:tries){ float c=(float)Math.cos(a),sn=(float)Math.sin(a); float nx=t.x+(dx*c-dz*sn)*sp,nz=t.z+(dx*sn+dz*c)*sp; if(world.walkable(nx,nz)){ t.x=nx; t.z=nz; return; } } if(t.repathT<=0&&t.order!=O_HOLD){ planPath(t); } }
    void manageTeams(float dt){
        if(active==null) return; Team pt=playerTeam(); campDt=dt;
        exploreT-=dt; boolean reveal=exploreT<=0; if(reveal) exploreT=0.8f;
        for(int i=teams.size()-1;i>=0;i--){ Team t=teams.get(i);
            if(t.crew){ sea.crewTick(t); continue; }
            for(int k=t.members.size()-1;k>=0;k--){ Unit m=t.members.get(k); if(m.dead&&m.kind!=0) t.members.remove(k); }
            if(t.members.isEmpty()){ teams.remove(i); continue; }
            if(t.leader!=null&&(t.leader.dead||!t.members.contains(t.leader))) t.leader=firstHero(t);
            if(t.real){ Unit l=t.leader; if(l!=null&&l.inWorld){ t.x=l.x; t.z=l.z; } else { float sx=0,sz=0; int n=0; for(Unit m:t.members) if(m.inWorld&&!m.dead){ sx+=m.x;sz+=m.z;n++; } if(n>0){ t.x=sx/n; t.z=sz/n; } } }
            else moveAbstract(t,dt);
            float dx=t.x-active.x,dz=t.z-active.z,d2=dx*dx+dz*dz;
            if(t==pt){ if(!t.real) materialize(t); }
            else if(!t.real&&d2<120*120) materialize(t); else if(t.real&&d2>190*190&&!enemyNear(t)) dematerialize(t);
            if(t.path!=null){ while(t.pi<t.path.size()-0&&t.pi<t.path.size()&&dist2xz(t.x,t.z,t.path.get(t.pi)[0],t.path.get(t.pi)[1])<(t.real?6*6:4*4)) t.pi++; if(t.pi>=t.path.size()&&t.order!=O_JOIN&&t.order!=O_JOINTEAM) t.path=null; }
            if(t.order==O_JOIN||t.order==O_JOINTEAM){ t.repathT-=dt; if(t.repathT<=0) planPath(t); }
            progressOrder(t);
            if(reveal) revealAround(t.x,t.z,100f);
        }
        if(reveal) revealAround(active.x,active.z,120f);
    }
    public void revealAround(float x,float z,float r){ int c0=World.floorDiv(x-r,32),c1=World.floorDiv(x+r,32),r0=World.floorDiv(z-r,32),r1=World.floorDiv(z+r,32);
        for(int i=c0;i<=c1;i++)for(int j=r0;j<=r1;j++){ float cx=i*32+16-x,cz=j*32+16-z; if(cx*cx+cz*cz<=r*r) explored.add(((long)i<<32)^(j&0xffffffffL)); } }
    public boolean isExplored(float x,float z){ return explored.contains(((long)World.floorDiv(x,32)<<32)^(World.floorDiv(z,32)&0xffffffffL)); }
    void progressOrder(Team t){
        switch(t.order){
        case O_MOVE: if(dist2xz(t.x,t.z,t.tx,t.tz)<16) t.order=O_HOLD; break;
        case O_ATTACK: { World.Poi p=t.targetPoi!=null?findPoi(t.targetPoi):null; if(p==null){ t.order=O_HOLD; break; }
            if(isOwned(p)){ orderGarrison(t,p); say(t.name+" secured "+p.name+"."); break; }
            if(dist2xz(t.x,t.z,p.x,p.z)<14*14&&garrisons.get(p.id)==null) resolveAbstractBattle(t,p); break; }
        case O_CAMP: campTick(t,campDt); break;
        case O_GARRISON: { World.Poi p=t.targetPoi!=null?findPoi(t.targetPoi):null; if(p==null||!isOwned(p)) t.order=O_HOLD; break; }
        case O_JOIN: { Team pt=playerTeam(); if(pt==null||pt==t){ t.order=O_HOLD; break; } if(dist2xz(t.x,t.z,pt.x,pt.z)<8*8) mergeTeams(t,pt); break; }
        case O_JOINTEAM: { Team o=teamById(t.targetTeam); if(o==null||o==t){ t.order=O_HOLD; break; } if(dist2xz(t.x,t.z,o.x,o.z)<8*8) mergeTeams(t,o); break; }
        } }
    /** Fast, headless combat model that mirrors live combat rules (armor, melee slots, ranged, focus fire). Mutates hp. Returns {aSurvivingFrac,bSurvivingFrac}. */
    public static float MELEE_EFF=0.95f; public static int MELEE_SLOTS=4;
    public float[] quickBattle(List<Unit> a,List<Unit> b){
        int na=a.size(),nb=b.size(),n=na+nb; if(na==0||nb==0) return new float[]{na==0?0:1,nb==0?0:1};
        Unit[] us=new Unit[n]; for(int i=0;i<na;i++) us[i]=a.get(i); for(int i=0;i<nb;i++) us[na+i]=b.get(i);
        float[] hp=new float[n],dps=new float[n],ar=new float[n]; boolean[] melee=new boolean[n]; int[] slots=new int[n];
        for(int i=0;i<n;i++){ Unit u=us[i]; hp[i]=u.hp; ar[i]=armor(u); float cd=u.kind==2||u.beast||u.fcls>=0?(u.boss?1.1f:1.3f):u.hc().cd; if(u.kind==0&&u.gear[0]!=null) cd*=Defs.WSPEED[u.gear[0].wtype];
            dps[i]=atkDamage(u)/cd*(u.kind==0?1.45f:1f)*(1+0.1f*0.7f); melee[i]=u.range()<4f; }
        float t=0; float dt=0.5f; int aliveA=na,aliveB=nb;
        while(t<180&&aliveA>0&&aliveB>0){
            java.util.Arrays.fill(slots,0);
            for(int i=0;i<n;i++){ if(hp[i]<=0) continue; boolean isA=i<na; if(melee[i]&&t<3f) continue;
                int lo=isA?na:0,hi=isA?n:na; Unit me=us[i]; int tgt=-1;
                for(int tries=0;tries<4&&tgt<0;tries++){ int c=lo+rng.nextInt(hi-lo); if(hp[c]<=0) continue; if(melee[i]&&slots[c]>=MELEE_SLOTS) continue; tgt=c; }
                if(tgt<0) continue; if(melee[i]) slots[tgt]++;
                float red=ar[tgt]/(ar[tgt]+25+5*me.level); float d=dps[i]*dt*(melee[i]?MELEE_EFF:1f)*(1-Math.min(0.85f,red));
                if(us[tgt].guard>0) d*=0.45f; hp[tgt]-=d; if(hp[tgt]<=0){ if(tgt<na) aliveA--; else aliveB--; } }
            t+=dt; }
        for(int i=0;i<n;i++){ us[i].hp=Math.max(0,hp[i]); }
        float fa=0,fb=0; for(int i=0;i<n;i++){ if(hp[i]>0){ if(i<na) fa+=1; else fb+=1; } }
        return new float[]{fa/na,fb/nb}; }
    public void resolveAbstractBattle(Team t,World.Poi p){
        ArrayList<Unit> mine=new ArrayList<>(); for(Unit m:t.members) if(!m.dead&&!m.down) mine.add(m);
        List<Unit> foes=buildGarrison(p); float[] res=quickBattle(mine,new ArrayList<>(foes)); boolean win=res[1]<=0f&&res[0]>0f; if(win) necro.atlasConvert(t,foes);
        int lost=0; for(Unit m:new ArrayList<>(t.members)){ if(m.dead||m.down) continue; if(m.hp<=0){ if(m.kind==0){ m.hp=1; m.down=true; m.reviveT=60f; } else { m.dead=true; t.members.remove(m); removeUnit(m); lost++; } } }
        if(win){ say(t.name+" took "+p.name+(lost>0?" ("+lost+" troops lost)":"")+"!"); awardTeam(t,p); capture(p,true); orderGarrison(t,p); }
        else { for(Unit m:new ArrayList<>(t.members)){ if(m.kind==0){ if(!m.down){ m.down=true; m.reviveT=60f; m.hp=1; } } else { m.dead=true; t.members.remove(m); removeUnit(m); lost++; } }
            say(t.name+" was routed at "+p.name+"! "+lost+" troops lost."); t.x=restX; t.z=restZ; t.order=O_HOLD; t.targetPoi=null; t.path=null; for(Unit m:t.members) m.target=null; }
    }
    /** XP for an off-screen victory goes to the fighting team's heroes only. */
    void awardTeam(Team t,World.Poi p){ long xp=(long)(30*p.level*Math.pow(1.1,p.level)); for(Unit h:t.members) if(h.kind==0&&!h.down&&!h.dead) addXp(h,xp); }

    // ---------- persistence ----------
    /** Resolve any live sieges abstractly (used before saving, since sieges are not persisted). */
    void settleSieges(){ for(int i=sieges.size()-1;i>=0;i--){ Siege s=sieges.get(i); World.Poi p=findPoi(s.poiId); Own o=owned.get(s.poiId); int ra=0,da=0; for(Unit u:s.raiders) if(!u.dead) ra++; for(Unit u:s.defenders) if(!u.dead&&!u.down) da++; if(p==null||o==null){ endSiege(s,true,true); continue; } float str=s.strength*(float)ra/Math.max(1,s.total); float def=defenseOf(p,o)*(da>0?1f:0.4f); endSiege(s,ra==0||def>=str,true); } }
    public String save(){ ArrayList<float[]> forms=necro.suspend(); try{ return save0(); } finally { necro.resume(forms); } }
    String save0(){ settleSieges(); settleArena();
        try{ JSONObject o=new JSONObject(); o.put("nv",sea.save()); o.put("bs",bases.save()); o.put("seed",world.seed); o.put("gold",gold); o.put("rare",new JSONArray(rare)); o.put("hunted",hunted); o.put("fished",fished); o.put("al",align); o.put("tx",taxPolicy); o.put("cd",conduct); { JSONArray da=new JSONArray(); for(String ds:deeds) da.put(ds); o.put("dd",da); } o.put("dlm",dilemma); o.put("dlT",dilemmaT); o.put("dr",dRealm); o.put("aw",arenaWins); o.put("fame",fame); o.put("bround",bestRound); o.put("amsel",arenaMutSel); o.put("dv",delves); o.put("deep",deepBest); o.put("amb",ambushes); o.put("mb",boughtFromMerchants); { JSONArray ma=new JSONArray(),ta2=new JSONArray(); for(int q=0;q<mercyN.length;q++){ ma.put(mercyN[q]); ta2.put(terrorN[q]); } o.put("mn",ma); o.put("tn",ta2); } o.put("ld",lastDilemma); o.put("fm",flagMin); { JSONArray fa=new JSONArray(); for(String fl:flags) fa.put(fl); o.put("fl",fa); JSONObject mo=new JSONObject(); for(Map.Entry<String,Float> e:mods.entrySet()) mo.put(e.getKey(),(double)e.getValue()); o.put("md",mo); JSONArray fo=new JSONArray(); for(float[] f:follows){ JSONArray q=new JSONArray(); q.put((int)f[0]); q.put((double)f[1]); q.put((int)f[2]); fo.put(q); } o.put("fo",fo); } o.put("pot",potions); o.put("kills",kills); o.put("time",time); o.put("play",playTime);
            { JSONArray ra=new JSONArray(),sa=new JSONArray(),ta=new JSONArray(); for(int r=0;r<rel.length;r++){ ra.put(rel[r]); sa.put(stance[r]); ta.put(taken[r]); } o.put("rel",ra); o.put("stn",sa); o.put("tkn",ta); o.put("relinit",relInit); }
            { { JSONArray ru=new JSONArray(); for(Rumor r:rumors) ru.put(r.kind+"|"+r.x+"|"+r.z+"|"+r.text); o.put("rum",ru); } try{ o.put("bty",new JSONArray(bountyJson())); }catch(JSONException e){} JSONArray bk=new JSONArray(); for(String s:bountyKeys) bk.put(s); o.put("bky",bk); o.put("ren",renown); } { JSONArray ma=new JSONArray(); for(int i=0;i<4;i++) ma.put((double)mat[i]); o.put("mat",ma); } { JSONArray ra=new JSONArray(),ca=new JSONArray(); for(int k:runes) ra.put(k); for(int k=0;k<Aug.N;k++) if(augClaimed[k]) ca.put(k); o.put("runes",ra); o.put("augc",ca); } { JSONArray sp=new JSONArray(); for(Map.Entry<Long,Float> e:spent.entrySet()) sp.put(e.getKey()+":"+(int)(float)e.getValue()); o.put("spent",sp); } { JSONArray pa=new JSONArray(),ha=new JSONArray(); for(int r=0;r<lordPower.length;r++) pa.put((double)lordPower[r]); for(Map.Entry<String,Integer> e:lordHeld.entrySet()) ha.put(e.getKey()+"|"+e.getValue()); o.put("lpw",pa); o.put("lhd",ha); o.put("lpi",powInit); JSONArray ua=new JSONArray(); for(Map.Entry<String,Float> e:lordUnrest.entrySet()) ua.put(e.getKey()+"|"+(int)(float)e.getValue()); o.put("lur",ua); } { JSONArray ra=new JSONArray(); for(Route r:routes) ra.put(r.a+"|"+r.b+"|"+(int)r.susp); o.put("rts",ra); } o.put("uid",uncivId);o.put("ucit",uncivCities);o.put("ugold",uncivGold);o.put("utech",uncivTechs);o.put("uturn",uncivTurns);o.put("crowned",crowned);o.put("empire",empire);o.put("kingdom",kingdom);o.put("rest",lastRest);o.put("rx",restX);o.put("rz",restZ);o.put("rs",recruitSeed);o.put("tseq",teamSeq);o.put("aseq",armySeq);
            JSONArray hs=new JSONArray(); for(Unit h:roster){ JSONObject j=new JSONObject(); lore.saveHero(h,j); j.put("au",new JSONArray(new int[]{h.aug[0],h.aug[1]})); j.put("tl",new JSONArray(h.tal)); j.put("sk",new JSONArray(h.sk)); j.put("skb",h.skBonus); j.put("mt",h.mount); j.put("qs",h.qStage);j.put("qt",h.qType);j.put("qn",h.qNeed);j.put("qp",h.qProg);j.put("qm",h.qMask);j.put("qg",h.qTarget);j.put("ds",(double)h.dissent);j.put("n",h.name);j.put("c",h.cls);j.put("l",h.level);j.put("x",h.xp);j.put("hp",h.hp);j.put("down",h.down);
                JSONArray g=new JSONArray(); for(int i=0;i<5;i++) g.put(h.gear[i]==null?JSONObject.NULL:h.gear[i].toJson()); j.put("g",g); hs.put(j); } o.put("heroes",hs);
            Unit act=active; if(act==null||act.kind!=0) act=act!=null&&act.team!=null&&act.team.leader!=null?act.team.leader:roster.get(0); o.put("act",roster.indexOf(act));
            JSONArray ts=new JSONArray(); for(Team t:teams){ JSONObject j=new JSONObject(); j.put("id",t.id);j.put("name",t.name);j.put("lead",t.leader!=null?roster.indexOf(t.leader):-1);j.put("order",t.order);j.put("stance",t.stance);j.put("tx",t.tx);j.put("tz",t.tz);j.put("x",t.x);j.put("z",t.z);j.put("tp",t.targetPoi==null?"":t.targetPoi);j.put("tt",t.targetTeam); j.put("cw",t.crew);
                JSONArray hm=new JSONArray(),sm=new JSONArray(); for(Unit m:t.members){ if(m.kind==0) hm.put(roster.indexOf(m)); else if(!m.beast){ JSONArray a=new JSONArray(); a.put(m.cls);a.put(m.level);a.put((double)m.hp); a.put(m.spec); a.put(m.specLv); a.put(m.rank); a.put(m.vk); a.put(m.nem); a.put(m.undead?1:0); a.put(m.fcls); sm.put(a); } } j.put("h",hm); j.put("s",sm); ts.put(j); } o.put("teams",ts);
            JSONArray iv=new JSONArray(); for(Item it:inv) iv.put(it.toJson()); o.put("inv",iv);
            JSONObject ow=new JSONObject(); for(Map.Entry<String,Own> e:owned.entrySet()){ Own w=e.getValue(); ow.put(e.getKey(),new JSONArray(new int[]{w.walls,w.barracks,w.market,w.keep,w.troops[1],w.troops[2],w.troops[3],w.workshop,w.special,Math.round(w.loy),w.sanctum,w.forge,w.harp,w.terra,w.homes,w.vet,w.pen,w.breeder,w.trainer,w.altar})); } o.put("owned",ow);
            StringBuilder ex=new StringBuilder(); for(Long k:explored){ ex.append(Long.toString(k>>32,36)).append(':').append(Long.toString((int)(long)k,36)).append(','); } o.put("explored",ex.toString());
            o.put("cds",new JSONArray(new double[]{arenaCd,delveCd,almsCd,merchT,rivalT,raidT}));
            { JSONObject dp=new JSONObject(); for(Map.Entry<String,Own> e:owned.entrySet()) if(e.getValue().depop>0f) dp.put(e.getKey(),(double)e.getValue().depop); o.put("depop",dp); }
            o.put("sb",new JSONObject(sabotaged)); o.put("lore",lore.save()); o.put("wx",weather.save()); o.put("creed",creed.save()); o.put("justice",justice.save()); o.put("faith",faith.save()); o.put("nemesis",nemesis.save()); o.put("beasts",beasts.save()); o.put("necro",necro.save()); o.put("alch",alch.save()); o.put("court",court.save()); { JSONObject bj=new JSONObject(); for(Map.Entry<String,Integer> e:boons.entrySet()) bj.put(e.getKey(),(int)e.getValue()); o.put("boons",bj); o.put("lep",new JSONArray(lordEpoch)); o.put("relics",new JSONArray(relics)); o.put("chron",new JSONArray(chronicle)); } o.put("intr",intrigue.save()); o.put("bonds",bonds.save()); o.put("trials",trials.save()); o.put("tmaps",treasure.save()); o.put("destiny",destiny.save()); o.put("live",live.save()); o.put("best",bestiary.save()); o.put("exped",exped.save()); o.put("season",season.save()); o.put("jobs",jobs.save()); o.put("dug",treasure.dug); o.put("feats",feats.save()); o.put("events",townEvents.save()); o.put("wonders",wonders.save()); o.put("folk",folk.save()); o.put("lorek",lore.saveKnown()); o.put("cleared",new JSONArray(cleared)); o.put("hostile",new JSONArray(hostile)); return o.toString();
        }catch(Exception e){ return null; } }
    public static Game load(String s){
        try{ JSONObject o=new JSONObject(s); Game g=new Game(o.getLong("seed")); g.gold=o.getInt("gold"); g.fished=o.optInt("fished",0); g.align=(float)o.optDouble("al",0); g.taxPolicy=Math.max(0,Math.min(2,o.optInt("tx",1))); g.conduct=Math.max(0,Math.min(2,o.optInt("cd",1))); { JSONArray da=o.optJSONArray("dd"); if(da!=null) for(int q=0;q<da.length()&&q<16;q++) g.deeds.add(da.getString(q)); } g.dilemma=o.optInt("dlm",-1); if(g.dilemma>=Morality.D_COUNT) g.dilemma=-1; g.dilemmaT=(float)o.optDouble("dlT",240); g.dRealm=Math.max(0,Math.min(Defs.REALM.length-1,o.optInt("dr",0))); g.arenaWins=o.optInt("aw",0); g.fame=Math.max(0,o.optInt("fame")); g.bestRound=Math.max(0,o.optInt("bround")); g.arenaMutSel=o.optInt("amsel")&15; g.delves=o.optInt("dv",0); g.deepBest=o.optInt("deep",0); g.ambushes=o.optInt("amb",0); g.boughtFromMerchants=o.optInt("mb",0); { JSONArray ma=o.optJSONArray("mn"),ta2=o.optJSONArray("tn"); for(int q=0;q<g.mercyN.length;q++){ if(ma!=null&&q<ma.length()) g.mercyN[q]=ma.getInt(q); if(ta2!=null&&q<ta2.length()) g.terrorN[q]=ta2.getInt(q); } } g.lastDilemma=o.optInt("ld",-1); g.flagMin=o.optInt("fm",0); { JSONArray fa=o.optJSONArray("fl"); if(fa!=null) for(int q=0;q<fa.length();q++) g.flags.add(fa.getString(q)); JSONObject mo=o.optJSONObject("md"); if(mo!=null) for(Iterator<String> it=mo.keys();it.hasNext();){ String mk=it.next(); g.mods.put(mk,(float)mo.getDouble(mk)); } JSONArray fo=o.optJSONArray("fo"); if(fo!=null) for(int q=0;q<fo.length();q++){ JSONArray f=fo.getJSONArray(q); g.follows.add(new float[]{f.getInt(0),(float)f.getDouble(1),f.getInt(2)}); } } { JSONArray ra=o.optJSONArray("rare"); if(ra!=null) for(int i=0;i<6&&i<ra.length();i++) g.rare[i]=ra.optInt(i,0); g.hunted=o.optInt("hunted",0); }g.potions=o.optInt("pot",1);g.kills=o.optInt("kills");g.time=(float)o.optDouble("time",60);g.playTime=(float)o.optDouble("play",0);
            { JSONArray ra=o.optJSONArray("rel"),sa=o.optJSONArray("stn"),ta=o.optJSONArray("tkn"); if(ra!=null) for(int r=0;r<g.rel.length&&r<ra.length();r++){ g.rel[r]=ra.optInt(r); g.stance[r]=sa!=null?sa.optInt(r):0; g.taken[r]=ta!=null?ta.optInt(r):0; } g.relInit=o.optBoolean("relinit"); }
            { JSONArray ma=o.optJSONArray("mat"); if(ma!=null) for(int i=0;i<4&&i<ma.length();i++) g.mat[i]=(float)ma.optDouble(i,0); }
            { JSONArray ra=o.optJSONArray("runes"),ca=o.optJSONArray("augc"); if(ra!=null) for(int i=0;i<ra.length();i++) g.runes.add(ra.getInt(i)); if(ca!=null) for(int i=0;i<ca.length();i++){ int k=ca.getInt(i); if(k>=0&&k<Aug.N) g.augClaimed[k]=true; } }
            g.renown=o.optInt("ren",0); { JSONArray ru=o.optJSONArray("rum"); if(ru!=null) for(int i=0;i<ru.length();i++){ String[] kv=ru.getString(i).split("\\|",4); if(kv.length==4){ Rumor r=new Rumor(); r.kind=Integer.parseInt(kv[0]); r.x=Float.parseFloat(kv[1]); r.z=Float.parseFloat(kv[2]); r.text=kv[3]; g.rumors.add(r); } } } { JSONArray bk=o.optJSONArray("bky"); if(bk!=null) for(int i=0;i<bk.length();i++) g.bountyKeys.add(bk.getString(i)); JSONArray bt=o.optJSONArray("bty"); if(bt!=null) for(int i=0;i<bt.length();i++){ JSONObject j=bt.getJSONObject(i); Bounty b=new Bounty(); b.key=j.getString("k"); b.type=j.getInt("t"); b.cls=j.getInt("c"); b.need=j.getInt("n"); b.prog=j.getInt("p"); b.reward=j.getInt("r"); b.level=j.getInt("l"); b.town=j.optString("tn"); b.title=j.optString("ti"); b.wx=(float)j.getDouble("x"); b.wz=(float)j.getDouble("z"); b.done=j.getBoolean("d"); g.bounties.add(b); } } { JSONArray sp=o.optJSONArray("spent"); if(sp!=null) for(int i=0;i<sp.length();i++){ String[] kv=sp.getString(i).split(":"); if(kv.length==2) g.spent.put(Long.parseLong(kv[0]),Float.parseFloat(kv[1])); } }
            { JSONArray pa=o.optJSONArray("lpw"),ha=o.optJSONArray("lhd"); if(pa!=null){ for(int r=0;r<g.lordPower.length&&r<pa.length();r++) g.lordPower[r]=(float)pa.optDouble(r,1); g.powInit=o.optBoolean("lpi",true); } if(ha!=null) for(int i=0;i<ha.length();i++){ String[] kv=ha.getString(i).split("\\|"); if(kv.length==2) g.lordHeld.put(kv[0],Integer.parseInt(kv[1])); } JSONArray ua=o.optJSONArray("lur"); if(ua!=null) for(int i=0;i<ua.length();i++){ String[] kv=ua.getString(i).split("\\|"); if(kv.length==2) g.lordUnrest.put(kv[0],Float.parseFloat(kv[1])); } }
            { JSONArray ra=o.optJSONArray("rts"); if(ra!=null) for(int i=0;i<ra.length();i++){ String[] kv=ra.getString(i).split("\\|"); if(kv.length==3){ Route r=new Route(); r.a=kv[0]; r.b=kv[1]; r.susp=Float.parseFloat(kv[2]); r.ambT=90f+g.rng.nextFloat()*90f; World.Poi pa=g.findPoi(r.a),pb=g.findPoi(r.b); r.dist=(pa!=null&&pb!=null)?g.routeDist(pa,pb):0f; g.routes.add(r); } } }
            g.uncivId=o.optString("uid","");g.uncivCities=o.optString("ucit","");g.uncivGold=o.optInt("ugold");g.uncivTechs=o.optInt("utech");g.uncivTurns=o.optInt("uturn");g.crowned=o.optBoolean("crowned");g.empire=o.optBoolean("empire");g.kingdom=o.optString("kingdom","Kingdom");g.lastRest=o.optString("rest","Mudgate");g.restX=(float)o.optDouble("rx",26);g.restZ=(float)o.optDouble("rz",26);g.recruitSeed=o.optInt("rs",1);g.teamSeq=o.optInt("tseq",1);g.armySeq=o.optInt("aseq",1);
            g.lore.load(o.optJSONArray("lore")); g.weather.load(o.optJSONArray("wx")); g.wonders.load(o.optJSONObject("wonders")); g.folk.load(o.optJSONObject("folk")); g.creed.load(o.optJSONObject("creed")); g.justice.load(o.optJSONObject("justice")); g.faith.load(o.optJSONObject("faith")); g.nemesis.load(o.optJSONObject("nemesis")); g.townEvents.load(o.optJSONObject("events")); g.lore.loadKnown(o.optJSONObject("lorek")); JSONArray hs=o.getJSONArray("heroes"); for(int i=0;i<hs.length();i++){ JSONObject j=hs.getJSONObject(i); Unit h=g.makeHero(j.getString("n"),j.getInt("c"),j.getInt("l")); h.xp=j.getLong("x"); g.lore.loadHero(h,j); h.dissent=(float)j.optDouble("ds",0);
                h.mount=j.optInt("mt",0); { JSONArray tl=j.optJSONArray("tl"); if(tl!=null) for(int q=0;q<8&&q<tl.length();q++) h.tal[q]=tl.getInt(q); Aug.apply(h); } { h.skBonus=j.optInt("skb",0); JSONArray ska=j.optJSONArray("sk"); if(ska!=null) for(int q=0;q<Trees.NP&&q<ska.length();q++) h.sk[q]=ska.getInt(q); } { JSONArray au=j.optJSONArray("au"); if(au!=null&&au.length()>=2){ h.aug[0]=au.getInt(0); h.aug[1]=au.getInt(1); Aug.apply(h); } }
                JSONArray ga=j.getJSONArray("g"); for(int k=0;k<5;k++) if(!ga.isNull(k)) h.gear[k]=Item.fromJson(ga.getJSONObject(k)); h.maxhp=g.computeMaxHp(h); h.hp=Math.min(h.maxhp*1.6f,(float)j.getDouble("hp")); h.down=j.optBoolean("down"); h.reviveT=10f; h.qStage=j.optInt("qs",0);h.qType=j.optInt("qt");h.qNeed=j.optInt("qn");h.qProg=j.optInt("qp");h.qMask=j.optInt("qm");h.qTarget=j.optString("qg",""); h.maxhp=g.computeMaxHp(h); h.hp=Math.min(h.maxhp*1.6f,(float)j.getDouble("hp")); if(i>0&&h.qStage==0&&h.qNeed==0) g.newQuest(h); g.roster.add(h); }
            JSONArray ts=o.optJSONArray("teams");
            if(ts==null||ts.length()==0){ Team t=g.newTeam("Company"); for(Unit h:g.roster) g.addToTeam(t,h); t.leader=g.roster.get(0); t.x=g.restX; t.z=g.restZ; }
            else for(int i=0;i<ts.length();i++){ JSONObject j=ts.getJSONObject(i); Team t=new Team(); t.id=j.getInt("id"); g.teamSeq=Math.max(g.teamSeq,t.id+1); t.name=j.getString("name"); t.order=j.getInt("order"); t.stance=j.optInt("stance"); t.tx=(float)j.getDouble("tx"); t.tz=(float)j.getDouble("tz"); t.x=(float)j.getDouble("x"); t.z=(float)j.getDouble("z"); String tp=j.optString("tp",""); t.targetPoi=tp.isEmpty()?null:tp; t.targetTeam=j.optInt("tt",-1); t.crew=j.optBoolean("cw",false); g.teams.add(t);
                JSONArray hm=j.getJSONArray("h"); for(int k=0;k<hm.length();k++){ Unit h=g.roster.get(hm.getInt(k)); g.addToTeam(t,h); } int li=j.optInt("lead",-1); t.leader=li>=0?g.roster.get(li):null;
                JSONArray sm=j.getJSONArray("s"); for(int k=0;k<sm.length();k++){ JSONArray a=sm.getJSONArray(k); Unit so=g.makeSoldier(a.getInt(0),a.getInt(1),t.x,t.z); if(a.length()>=5&&a.getInt(3)>0) g.lore.makeSpec(so,a.getInt(3),a.getInt(4)); if(a.length()>=7){ so.rank=a.getInt(5); so.vk=a.getInt(6); so.maxhp=g.computeMaxHp(so); } if(a.length()>=8&&a.getInt(7)>0&&a.getInt(7)<=g.nemesis.list.size()){ so.nem=a.getInt(7); so.name=g.nemesis.list.get(so.nem-1).full(); so.maxhp=g.computeMaxHp(so)*1.3f; } if(a.length()>=10&&a.getInt(8)>0){ so.undead=true; so.fcls=a.getInt(9); if(so.fcls>=Defs.LEG0||so.fcls>=Defs.FOE.length) so.fcls=-1; if(so.fcls>=0) so.speed=Defs.FOE[so.fcls].speed; so.name="Risen "+(so.fcls>=0?Defs.FOE[so.fcls].name:so.hc().name); so.maxhp=g.computeMaxHp(so); } so.hp=Math.min(so.maxhp,(float)a.getDouble(2)); g.addToTeam(t,so); } }
            for(Unit h:g.roster) if(h.team==null){ Team t=g.newTeam(h.name.split(" ")[0]+"'s Company"); g.addToTeam(t,h); t.leader=h; t.x=g.restX; t.z=g.restZ; }
            g.active=g.roster.get(Math.max(0,Math.min(g.roster.size()-1,o.optInt("act",0)))); if(g.active.team.leader==null) g.active.team.leader=g.active; if(g.active.team.crew){ for(Unit q:g.roster) if(q.team!=null&&!q.team.crew){ g.active=q; break; } }
            JSONArray iv=o.getJSONArray("inv"); for(int i=0;i<iv.length();i++) g.inv.add(Item.fromJson(iv.getJSONObject(i)));
            JSONObject ow=o.getJSONObject("owned"); for(Iterator<String> it=ow.keys();it.hasNext();){ String k=it.next(); JSONArray a=ow.getJSONArray(k); Own w=new Own(); w.walls=a.getInt(0);w.barracks=a.getInt(1);w.market=a.getInt(2);w.keep=a.getInt(3); if(a.length()>=7){ w.troops[1]=a.getInt(4);w.troops[2]=a.getInt(5);w.troops[3]=a.getInt(6);} if(a.length()>=8) w.workshop=a.getInt(7); if(a.length()>=9) w.special=a.getInt(8); if(a.length()>=10) w.loy=a.getInt(9); if(a.length()>=12){ w.sanctum=a.getInt(10); w.forge=a.getInt(11); } if(a.length()>=14){ w.harp=a.getInt(12); w.terra=a.getInt(13); } if(a.length()>=15) w.homes=a.getInt(14); if(a.length()>=19){ w.vet=a.getInt(15); w.pen=a.getInt(16); w.breeder=a.getInt(17); w.trainer=a.getInt(18); } if(a.length()>=20) w.altar=a.getInt(19); g.owned.put(k,w); }
            String ex=o.optString("explored",""); if(!ex.isEmpty()) for(String part:ex.split(",")){ if(part.isEmpty()) continue; String[] kv=part.split(":"); g.explored.add((Long.parseLong(kv[0],36)<<32)^(Integer.parseInt(kv[1],36)&0xffffffffL)); }
            { JSONArray cd=o.optJSONArray("cds"); if(cd!=null&&cd.length()>=3){ g.arenaCd=Math.max(0f,(float)cd.optDouble(0,0)); g.delveCd=Math.max(0f,(float)cd.optDouble(1,0)); g.almsCd=Math.max(0f,(float)cd.optDouble(2,0)); if(cd.length()>=6){ g.merchT=Math.max(1f,(float)cd.optDouble(3,300)); g.rivalT=Math.max(1f,(float)cd.optDouble(4,420)); g.raidT=Math.max(1f,(float)cd.optDouble(5,140)); } }
              JSONObject dp=o.optJSONObject("depop"); if(dp!=null){ Iterator<String> di=dp.keys(); while(di.hasNext()){ String dk=di.next(); Own w=g.owned.get(dk); if(w!=null) w.depop=(float)dp.optDouble(dk,0); } } }
            JSONObject sbj=o.optJSONObject("sb"); if(sbj!=null){ Iterator<String> ki=sbj.keys(); while(ki.hasNext()){ String kk=ki.next(); g.sabotaged.put(kk,sbj.getInt(kk)); } } JSONArray cl=o.getJSONArray("cleared"); for(int i=0;i<cl.length();i++) g.cleared.add(cl.getString(i)); JSONArray ho=o.optJSONArray("hostile"); if(ho!=null) for(int i=0;i<ho.length();i++) g.hostile.add(ho.getString(i));
            g.beasts.load(o.optJSONObject("beasts")); g.beasts.rebuild(); g.necro.load(o.optJSONObject("necro")); g.alch.load(o.optJSONObject("alch")); g.court.load(o.optJSONObject("court")); { JSONObject bj=o.optJSONObject("boons"); if(bj!=null){ Iterator<String> bi=bj.keys(); while(bi.hasNext()){ String bk=bi.next(); int bv=bj.optInt(bk,0); if(bv>0&&bv<BOON_NAME.length) g.boons.put(bk,bv); } } JSONArray ra=o.optJSONArray("relics"); if(ra!=null) for(int i=0;i<ra.length();i++){ int ri=ra.optInt(i,-1); if(ri>=0&&ri<Relics.N) g.relics.add(ri); } JSONArray la=o.optJSONArray("lep"); if(la!=null) for(int i=0;i<g.lordEpoch.length&&i<la.length();i++) g.lordEpoch[i]=Math.max(0,la.optInt(i)); JSONArray ca=o.optJSONArray("chron"); if(ca!=null) for(int i=0;i<ca.length();i++) g.chronicle.add(ca.optString(i)); } g.intrigue.load(o.optJSONObject("intr")); g.bonds.load(o.optJSONObject("bonds")); g.trials.load(o.optJSONObject("trials")); g.treasure.load(o.optJSONArray("tmaps"),o.optInt("dug",0)); g.destiny.load(o.optJSONArray("destiny")); g.live.load(o.optJSONObject("live")); g.bestiary.load(o.optJSONObject("best")); g.exped.load(o.optJSONObject("exped")); g.season.load(o.optJSONObject("season")); g.jobs.load(o.optJSONObject("jobs")); g.feats.load(o.optJSONArray("feats")); Team at=g.active.team; if(at.x==0&&at.z==0){ at.x=g.restX; at.z=g.restZ; } g.materialize(at);
            g.sea.load(o.optJSONObject("nv")); g.bases.load(o.optJSONObject("bs")); g.say("Welcome back, "+g.title()+" "+g.active.name+"."); return g;
        }catch(Exception e){ e.printStackTrace(); return null; } }
}
