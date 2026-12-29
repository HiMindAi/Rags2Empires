package com.ragsempire;
import java.util.*;
import org.json.*;

/** Troop ranks, the Nemesis system (foes who beat you rise and hunt you) and its reverse (soldiers who slay bosses become heroes). */
public final class Nemesis {
    // ---------- ranks ----------
    public static final String[] RANK={"Recruit","Regular","Veteran","Elite","Champion"};
    public static final int[] RANK_AT={0,4,12,28,55};
    public static int rankFor(int vk){ int r=0; for(int i=1;i<RANK_AT.length;i++) if(vk>=RANK_AT[i]) r=i; return r; }
    public static String rankName(Game.Unit u){ return RANK[Math.max(0,Math.min(4,u.rank))]; }
    public static String stars(int r){ StringBuilder b=new StringBuilder(); for(int i=0;i<r;i++) b.append('*'); return b.toString(); }
    // ---------- traits ----------
    public static final String[][] STR={{"fire","Fireproof","Cannot be set alight."},{"armor","Armoured","Takes 25% less damage until broken or sundered."},{"fear","Fearless","Never routs or flees."},{"rage","Berserker","Hits 40% harder below half health."},{"vamp","Vampiric","Heals from the damage it deals."},{"brute","Brutal","Hits 25% harder."},{"regen","Regenerating","Slowly recovers health."}};
    public static final String[][] WEAK={{"ffire","Fears Fire","Takes 60% more damage while burning."},{"arrow","Hates Arrows","Takes 50% more damage from ranged attacks."},{"sunder","Brittle","Takes 50% more damage when broken or sundered."},{"shock","Fears Lightning","Takes 50% more damage while shocked."},{"frail","Frail","Has 20% less health."}};
    static final String[] SYL1={"Gru","Skar","Mor","Throk","Vask","Drog","Kra","Zul","Rag","Bor","Hesk","Ulf","Gash","Nok"};
    static final String[] SYL2={"gash","nak","mar","thul","rek","dak","gor","vik","zug","mok","bul","ash"};
    static final String[] BEAST={"Old Scar","Bloodmaw","Greyfang","Nightclaw","Ghostpaw","Rimefang","Redjaw","Hollow-eye"};
    static final String[] TITLE={"the Flayer","Hero-Breaker","the Merciless","Bonegnawer","the Undying","Warhowler","Oathbreaker","the Butcher","Ashbringer","the Crow-Feeder"};
    static final String[] TAUNT_HERO={"I remember you, %s. Still bleeding?","%s fell so easily. Shall we go again?","Your friend %s still limps, does it not?","Come back for more, little king!","I have waited for this day."};
    static final String[] TAUNT_GEN={"You again!","This time I finish it.","The crows have been hungry for you.","Did you miss me?","Kneel, or die standing."};
    static final String[] TAUNT_SCAR={"You scarred me. I will repay it tenfold!","I crawled out of the dirt for this.","Pain made me stronger."};
    static final String[] LEGEND_BANE={"Trollbane","Orcbane","Warlordbane","Wraithbane","Golembane","Giantsbane","Doombringer","Bossbreaker"};

    public static final class Nem {
        public int id,type,level,kills,sold,escapes,state,betrayals; public String sworn; public String name,title,victim; public ArrayList<String> traits=new ArrayList<>(); public boolean known;
        public float farT,revT,tauntCd; public Game.Unit u; public boolean scarred;
        public String full(){ return name.startsWith("Old ")||BEASTSET.contains(name)?name:name+" "+title; }
    }
    static final HashSet<String> BEASTSET=new HashSet<>(Arrays.asList(BEAST));
    public static final int ALIVE=0,SLAIN=1,TURNCOAT=2,LOST=3;
    final Game g; public final ArrayList<Nem> list=new ArrayList<>(); public final ArrayList<String> legends=new ArrayList<>(); final ArrayList<Game.Unit> ascQ=new ArrayList<>(); final ArrayList<String> ascFoe=new ArrayList<>(); float scanT; public int slain,ascended;
    public Nemesis(Game g){ this.g=g; }

    // ---------- helpers ----------
    static boolean eligible(Game.Unit t){ return t!=null&&t.kind==2&&!t.boss&&!t.prey()&&t.cls!=Defs.GUARD_UNIT&&t.cls<Defs.LEG0&&(t.cls<=Defs.GOLEM||t.cls==Defs.SPIDER); }
    public static boolean beast(int c){ return c==Defs.WOLF||c==Defs.BEAR||c==Defs.WYVERN||c==Defs.SPIDER; }
    public Nem of(Game.Unit u){ if(u==null||u.nem<=0||u.nem>list.size()) return null; return list.get(u.nem-1); }
    public boolean has(Game.Unit u,String code){ Nem n=of(u); return n!=null&&n.traits.contains(code); }
    public float hpMul(Game.Unit u){ Nem n=of(u); if(n==null) return 1f; float m=1.5f; if(n.traits.contains("frail")) m*=0.8f; if(n.scarred) m*=0.92f; return m; }
    public float dmgMul(Game.Unit u){ Nem n=of(u); if(n==null) return 1f; return 1.2f*(n.scarred?1.15f:1f); }
    public int bounty(Nem n){ return 150+60*n.level+80*n.kills; }
    public int intelCost(Nem n){ return 100+35*n.level; }
    public boolean buyIntel(Nem n){ if(n==null||n.known||n.state!=ALIVE||g.gold<intelCost(n)) return false; g.gold-=intelCost(n); n.known=true; g.say("An informant tells you everything about "+n.full()+"."); g.snd(Sfx.COIN,g.active.x,g.active.z); return true; }
    public boolean anyAlive(){ for(Nem n:list) if(n.state==ALIVE) return true; return false; }
    public int aliveCount(){ int c=0; for(Nem n:list) if(n.state==ALIVE) c++; return c; }
    public static String traitName(String code){ for(String[] s:STR) if(s[0].equals(code)) return s[1]; for(String[] s:WEAK) if(s[0].equals(code)) return s[1]; return code; }
    public static String traitDesc(String code){ for(String[] s:STR) if(s[0].equals(code)) return s[2]; for(String[] s:WEAK) if(s[0].equals(code)) return s[2]; return ""; }
    public static boolean isWeak(String code){ for(String[] s:WEAK) if(s[0].equals(code)) return true; return false; }

    // ---------- troop ranks ----------
    public void rankGain(Game.Unit s,int pts){ if(s==null||s.kind!=1||s.beast||pts<=0) return; s.vk+=pts; int r=rankFor(s.vk); if(r>s.rank){ s.rank=r; float f=s.maxhp>0?s.hp/s.maxhp:1f; s.maxhp=g.computeMaxHp(s); s.hp=Math.min(s.maxhp,Math.max(s.hp,s.maxhp*(f+0.4f))); g.floatText(s.x,s.y+2.8f,s.z,"PROMOTED: "+RANK[r],0xffe060); g.fx(1,s.x,s.y,s.z,0,0,3f,0.8f,0xffe060); g.snd(Sfx.LEVEL,s.x,s.z); if(r>=2) g.say(s.name+" is promoted to "+RANK[r]+"."); } }
    public int[] rankCounts(){ int[] c=new int[5]; for(Game.Team t:g.teams) for(Game.Unit m:t.members) if(m.kind==1&&!m.beast) c[Math.max(0,Math.min(4,m.rank))]++; return c; }
    public ArrayList<Game.Unit> veterans(int max){ ArrayList<Game.Unit> l=new ArrayList<>(); for(Game.Team t:g.teams) for(Game.Unit m:t.members) if(m.kind==1&&!m.beast&&m.rank>=1) l.add(m); for(int i=1;i<l.size();i++){ Game.Unit k=l.get(i); int j=i-1; while(j>=0&&l.get(j).vk<k.vk){ l.set(j+1,l.get(j)); j--; } l.set(j+1,k); } return l.size()>max?new ArrayList<>(l.subList(0,max)):l; }

    // ---------- hooks from combat ----------
    public void adjustGuard(){}
    /** Damage tweak when a nemesis is hit or hits. */
    public float adjust(Game.Unit src,Game.Unit t,float dmg){
        Nem tn=of(t);
        if(src!=null&&src.nem>0){ Nem sn=of(src); if(sn!=null){ if(sn.traits.contains("brute")) dmg*=1.25f; if(sn.victim!=null&&sn.state==ALIVE&&sn.victim.equals(t.name)) dmg*=1.2f; if(sn.traits.contains("rage")&&src.hp<src.maxhp*0.5f) dmg*=1.4f; if(sn.traits.contains("vamp")) src.hp=Math.min(src.maxhp,src.hp+dmg*0.15f); } }
        if(tn!=null){ if(tn.victim!=null&&tn.state==ALIVE&&src!=null&&tn.victim.equals(src.name)) dmg*=1.15f; if(tn.traits.contains("fire")) t.burnT=0f; if(tn.traits.contains("armor")&&t.brokenT<=0f&&t.sunderT<=0f) dmg*=0.75f;
            boolean hit=false; if(tn.traits.contains("ffire")&&t.burnT>0f){ dmg*=1.6f; hit=true; } if(tn.traits.contains("arrow")&&src!=null&&src.range()>=5f){ dmg*=1.5f; hit=true; } if(tn.traits.contains("sunder")&&(t.brokenT>0f||t.sunderT>0f)){ dmg*=1.5f; hit=true; } if(tn.traits.contains("shock")&&t.shockT>0f){ dmg*=1.5f; hit=true; }
            if(hit&&!tn.known){ tn.known=true; g.say("You found a weakness of "+tn.full()+"!"); }
            if(dmg>0f&&tn.state==ALIVE&&t.kind==2&&t.hp-dmg<=0f&&tn.escapes<3&&!tn.traits.contains("fear")&&g.rng.nextFloat()<0.35f&&g.arenaWave<=0){ escape(tn,t); return 0f; } }
        return dmg; }
    void escape(Nem n,Game.Unit t){ n.escapes++; n.level=Math.min(40,n.level+1); n.scarred=true; n.revT=240f+g.rng.nextFloat()*200f; n.farT=0f; t.hp=Math.max(1f,t.maxhp*0.15f); t.dead=true; if(!n.known&&g.rng.nextFloat()<0.5f) n.known=true;
        g.say(n.full()+" slips away, bleeding, and vows revenge!"); g.floatText(t.x,t.y+3f,t.z,"ESCAPES",0xffc080); g.fx(2,t.x,t.y+1f,t.z,0,0,3f,0.6f,0x404040); }
    public void onHeroDown(Game.Unit killer,Game.Unit hero){ if(killer==null||!eligible(killer)||g.arenaWave>0) return; Nem n=promote(killer,2,hero.name); if(n!=null){ n.kills++; n.victim=hero.name; taunt(n,killer,true); } }
    public void onSoldierDown(Game.Unit killer,Game.Unit s){ if(s!=null&&s.nem>0){ Nem tc=of(s); if(tc!=null&&tc.state==TURNCOAT){ tc.state=LOST; tc.u=null; g.say(tc.full()+" has fallen in your service."); } } if(killer==null||!eligible(killer)||g.arenaWave>0||s==null||s.kind!=1) return; Nem n=of(killer); if(n==null){ if(g.rng.nextFloat()>=0.10f) return; n=promote(killer,1,null); if(n==null) return; } n.sold++; if(n.sold%2==0&&n.level<40){ n.level++; killer.level=n.level; float f=killer.hp/killer.maxhp; killer.maxhp=g.computeMaxHp(killer); killer.hp=killer.maxhp*Math.min(1f,f+0.2f); g.say(n.full()+" grows stronger from the slaughter."); } }
    Nem promote(Game.Unit f,int bump,String victim){ Nem n=of(f); if(n==null){ n=new Nem(); n.id=list.size(); n.type=f.cls; n.level=Math.min(40,f.level+bump); n.victim=victim; makeIdentity(n); list.add(n); f.nem=n.id+1; n.u=f; n.name=n.name; f.name=n.full(); n.revT=300f+g.rng.nextFloat()*240f; g.say("Your defeat has made a legend: "+n.full()+" (level "+n.level+") rises in the ranks!"); }
        else { n.level=Math.min(40,n.level+1); }
        f.level=n.level; f.maxhp=g.computeMaxHp(f); f.hp=f.maxhp; n.u=f; g.fx(2,f.x,f.y+1f,f.z,0,0,3.5f,0.7f,0xc02020); g.snd(Sfx.HORN,f.x,f.z); return n; }
    void makeIdentity(Nem n){ Random r=g.rng; if(beast(n.type)){ String b; int tries=0; do{ b=BEAST[r.nextInt(BEAST.length)]; }while(nameTaken(b)&&++tries<20); n.name=b; n.title="the Hunter"; }
        else { String nm; int tries=0; do{ nm=SYL1[r.nextInt(SYL1.length)]+SYL2[r.nextInt(SYL2.length)]; nm=Character.toUpperCase(nm.charAt(0))+nm.substring(1); }while(nameTaken(nm)&&++tries<20); n.name=nm; n.title=TITLE[r.nextInt(TITLE.length)]; }
        ArrayList<String> s=new ArrayList<>(); for(String[] x:STR) s.add(x[0]); Collections.shuffle(s,r); n.traits.add(s.get(0)); n.traits.add(s.get(1)); n.traits.add(WEAK[r.nextInt(WEAK.length)][0]); }
    boolean nameTaken(String nm){ for(Nem n:list) if(n.name.equals(nm)) return true; return false; }
    void taunt(Nem n,Game.Unit u,boolean fresh){ String s; if(n.scarred&&g.rng.nextBoolean()) s=TAUNT_SCAR[g.rng.nextInt(TAUNT_SCAR.length)]; else if(n.victim!=null&&g.rng.nextFloat()<0.6f){ String t=TAUNT_HERO[g.rng.nextInt(TAUNT_HERO.length)]; s=t.contains("%s")?String.format(t,n.victim):t; } else s=TAUNT_GEN[g.rng.nextInt(TAUNT_GEN.length)];
        g.say(n.full()+": \""+s+"\""); g.floatText(u.x,u.y+3.4f,u.z,s.length()>26?s.substring(0,26)+"...":s,0xffff8060); n.tauntCd=150f; }
    public void onFoeDeath(Game.Unit killer,Game.Unit t){
        if(t==null) return; Nem n=of(t);
        if(n!=null&&n.state==ALIVE){ n.state=SLAIN; slain++; n.u=null; int gold=bounty(n); g.gold+=gold; g.gainXp(killer,60+40*n.level); Item it=Item.gen(g.rng,n.level+2,0,4); it.name=n.name+"'s "+it.name; g.inv.add(it); g.say(n.full()+" is slain! Bounty "+gold+" gold, and you take "+it.name+"."); g.snd(Sfx.FANFARE,t.x,t.z); g.fx(1,t.x,t.y,t.z,0,0,5f,1.2f,0xffd040);
            if(n.victim!=null) g.say("Your fallen friend "+n.victim+" is avenged."); if(g.arenaWave<=0&&list.size()<40&&g.rng.nextFloat()<0.4f) avenger(n); }
        if((t.boss||n!=null)&&killer!=null&&killer.kind==1&&!killer.beast&&!killer.undead&&killer.nem==0&&!killer.dead&&!killer.down&&killer.team!=null&&!ascQ.contains(killer)){ ascQ.add(killer); ascFoe.add(n!=null?n.full():t.name); } }
    public void onKillBy(Game.Unit killer,Game.Unit t){ if(killer==null||killer.kind!=1||t==null||t.kind!=2) return; int p=1+t.level/3; if(t.boss) p+=12; if(t.nem>0) p+=6; rankGain(killer,p); }

    /** A slain nemesis's lieutenant rises to avenge them. */
    void avenger(Nem dead){ Nem n=new Nem(); n.id=list.size(); n.type=dead.type; n.level=Math.min(40,dead.level+2); makeIdentity(n); n.title="the Avenger"; n.sworn=dead.name; n.victim=null; n.revT=200f+g.rng.nextFloat()*140f; n.farT=0f; list.add(n); g.say("Word spreads: "+n.full()+" has sworn to avenge "+dead.name+"."); }
    public int parleyCost(Nem n){ return 300+120*n.level; }
    public float parleyChance(Nem n){ float c=0.6f+0.02f*(g.active.level-n.level); if(n.traits.contains("fear")) c-=0.2f; if(g.align>20f) c+=0.1f; if(g.align<-30f) c-=0.1f; return Math.max(0.15f,Math.min(0.9f,c)); }
    public String parleyBlock(Nem n){ if(n.state!=ALIVE) return "Not at large"; if(!n.known) return "Learn their ways first (buy intel)"; if(g.gold<parleyCost(n)) return "Need "+parleyCost(n)+" gold"; if(g.active==null||g.active.team==null) return "No company"; return null; }
    public boolean parley(Nem n){ if(parleyBlock(n)!=null) return false; if(g.rng.nextFloat()<parleyChance(n)){ g.gold-=parleyCost(n); turn(n); return true; } int lost=parleyCost(n)/2; g.gold-=lost; n.level=Math.min(40,n.level+1); if(n.u!=null) n.u.level=n.level; g.say(n.full()+" laughs at your offer, pockets "+lost+" gold and grows bolder."); return true; }
    void turn(Nem n){ if(n.u!=null&&!n.u.dead) n.u.dead=true; Game.Unit s=g.makeSoldier(1,n.level,g.active.x+2f,g.active.z+2f); s.name=n.full(); s.nem=n.id+1; s.vk=RANK_AT[4]; s.rank=4; s.maxhp=g.computeMaxHp(s)*1.3f; s.hp=s.maxhp; g.addToTeam(g.active.team,s); if(g.active.inWorld) g.addUnit(s); n.state=TURNCOAT; n.u=s; n.farT=0f; g.deed(-0.5f,"Bought a warlord's loyalty"); g.say(n.full()+" swears to serve you. Their strengths are now yours, until they betray you."); g.snd(Sfx.FANFARE,s.x,s.z); }
    void betray(Nem n){ Game.Unit s=n.u; if(s==null||s.dead) return; float x=s.x,z=s.z; s.dead=true; if(s.team!=null) s.team.members.remove(s); g.removeUnit(s); n.betrayals++; n.state=ALIVE; n.level=Math.min(40,n.level+2); n.scarred=false; n.victim=g.active.name; n.sworn=null;
        Game.Unit u=g.makeFoe(n.type,n.level,x,z); u.nem=n.id+1; u.name=n.full(); u.maxhp=g.computeMaxHp(u); u.hp=u.maxhp; u.target=g.active; g.units.add(u); u.inWorld=true; n.u=u; n.farT=0f; n.revT=300f; g.say(n.full()+" betrays you!"); g.floatText(x,s.y+3.4f,z,"BETRAYAL",0xffff4040); g.snd(Sfx.HORN,x,z); }
    float rivalT;
    void rivalry(){ ArrayList<Nem> c=new ArrayList<>(); for(Nem n:list) if(n.state==ALIVE&&(n.u==null||Game.dist2xz(n.u.x,n.u.z,g.active.x,g.active.z)>130f*130f)) c.add(n); if(c.size()<2) return; Nem a=c.get(g.rng.nextInt(c.size())),b=c.get(g.rng.nextInt(c.size())); if(a==b) return; Nem w=a.level>=b.level?a:b,l=w==a?b:a; w.level=Math.min(40,w.level+1); l.level=Math.max(2,l.level-1); g.say("Rumour: "+w.full()+" has humbled "+l.full()+" in a power struggle."); }

    // ---------- reverse nemesis ----------
    static final int[][] PICK={{},{13,5,7,15,17},{9,2,4,18},{16,3,10,8,14}};
    void ascend(Game.Unit s,String foe){
        Game.Team team=s.team; if(team==null||s.dead||s.down) return; String bane=foe.contains(" ")?foe.split(" ")[0]:foe; String ep=LEGEND_BANE[g.rng.nextInt(LEGEND_BANE.length)];
        if(g.roster.size()>=8){ rankGain(s,60); g.gold+=300+20*s.level; g.say(s.name+" slew "+foe+" and is decorated a Champion (the roster is full, so no seat is free) and is rewarded with gold."); return; }
        int cls=s.cls>=1&&s.cls<=3?PICK[s.cls][g.rng.nextInt(PICK[s.cls].length)]:s.cls; if(cls<=0||cls>=Defs.CLASS.length) cls=1;
        int lv=Math.max(5,s.level+4+s.rank); String nm=g.randomName().split(" ")[0]+" "+ep; Game.Unit h=g.makeHero(nm,cls,lv); h.x=s.x; h.z=s.z; h.y=s.y; h.uniq=1+g.rng.nextInt(Folk.PASSIVE.length-1);
        Defs.Cls c=Defs.CLASS[cls]; Random r=new Random(nm.hashCode()); h.gear[0]=g.weaponOfType(r,c.pref,lv); h.gear[0].rarity=Math.max(h.gear[0].rarity,4); h.gear[2]=Item.gen(r,lv,2,0); h.gear[1]=Item.gen(r,lv,1,0); h.maxhp=g.computeMaxHp(h); h.hp=h.maxhp;
        boolean inW=s.inWorld; g.roster.add(h); Game.Team dest=team.temp||!g.teams.contains(team)?(g.active!=null&&g.active.team!=null?g.active.team:team):team; g.addToTeam(dest,h); s.dead=true; team.members.remove(s); g.removeUnit(s); if(dest!=team&&dest.real){ inW=true; h.x=g.active.x+1f; h.z=g.active.z+1f; h.y=g.world.height(h.x,h.z); } if(inW) g.addUnit(h); g.newQuest(h);
        legends.add(nm+"|"+cls+"|"+foe); ascended++; g.say("Legend! "+s.name+" slew "+foe+" and rises as a hero: "+nm+" the "+c.name+" joins your company!"); g.snd(Sfx.FANFARE,h.x,h.z); g.fx(1,h.x,h.y,h.z,0,0,6f,1.4f,0xffd040); g.floatText(h.x,h.y+3f,h.z,"A HERO IS BORN",0xffffd040); }

    // ---------- tick ----------
    boolean safe(){ if(g.active==null||g.arenaWave>0||g.sea.sailing||g.active.down||g.active.dead) return false; return g.world.nearestPoi(g.active.x,g.active.z,60)==null; }
    public void tick(float dt){ if(g.active==null) return;
        while(!ascQ.isEmpty()){ Game.Unit s=ascQ.remove(0); String f=ascFoe.remove(0); ascend(s,f); }
        if(list.isEmpty()) return; scanT+=dt; if(scanT<1f) return; float s=scanT; scanT=0f;
        rivalT+=s; if(rivalT>=600f){ rivalT=0f; rivalry(); }
        for(Nem n:list){ if(n.state==TURNCOAT){ if(n.u==null||n.u.dead){ Game.Unit f=null; for(Game.Team t:g.teams) for(Game.Unit m:t.members) if(m.kind==1&&m.nem==n.id+1&&!m.dead) f=m; if(f==null){ n.state=LOST; n.u=null; } else n.u=f; }
                else { float p=0.0025f+(g.align<-20f?0.004f:0f)+(g.gold<50?0.003f:0f); if(g.faith.god>=0) p*=0.7f; if(g.rng.nextFloat()<p*s/5f&&n.u.target==null&&!n.u.down) betray(n); } continue; }
            if(n.state!=ALIVE) continue; if(n.tauntCd>0f) n.tauntCd-=s; boolean present=n.u!=null&&!n.u.dead&&g.units.contains(n.u);
            if(present){ Game.Unit u=n.u; if(n.traits.contains("regen")&&u.hp<u.maxhp) u.hp=Math.min(u.maxhp,u.hp+u.maxhp*0.01f*s); float d2=Game.dist2xz(u.x,u.z,g.active.x,g.active.z); if(d2<130f*130f) n.farT=0f; else n.farT+=s; if(d2<16f*16f&&n.tauntCd<=0f&&u.target!=null) taunt(n,u,false); if(n.u.target==null&&d2<60f*60f&&u.alert>0f) {} }
            else { n.u=null; n.farT+=s; }
            if(n.farT>=n.revT&&safe()) ambush(n); } }
    void ambush(Nem n){ Game.Unit a=g.active; float ang=g.rng.nextFloat()*6.28f,d=30f; float x=a.x+(float)Math.cos(ang)*d,z=a.z+(float)Math.sin(ang)*d; if(!g.world.walkable(x,z)){ x=a.x-(float)Math.cos(ang)*d; z=a.z-(float)Math.sin(ang)*d; if(!g.world.walkable(x,z)) return; }
        if(n.u!=null&&!n.u.dead) n.u.dead=true; Game.Unit u=g.makeFoe(n.type,n.level,x,z); u.nem=n.id+1; u.name=n.full(); u.maxhp=g.computeMaxHp(u); u.hp=u.maxhp; u.target=a; u.alert=1f; g.units.add(u); u.inWorld=true; n.u=u; n.farT=0f; n.revT=300f+g.rng.nextFloat()*300f;
        for(int i=0;i<2;i++){ Game.Unit m=g.makeFoe(n.type,Math.max(1,n.level-2),x+g.rng.nextFloat()*4-2f,z+g.rng.nextFloat()*4-2f); m.target=a; g.units.add(m); m.inWorld=true; }
        g.say(n.full()+" has tracked you down!"); taunt(n,u,true); g.snd(Sfx.HORN,x,z); }

    // ---------- save ----------
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray a=new JSONArray(); for(Nem n:list){ JSONObject j=new JSONObject(); j.put("id",n.id); j.put("t",n.type); j.put("l",n.level); j.put("k",n.kills); j.put("s",n.sold); j.put("e",n.escapes); j.put("st",n.state); j.put("n",n.name); j.put("ti",n.title); j.put("v",n.victim==null?"":n.victim); j.put("tr",new JSONArray(n.traits)); j.put("kn",n.known); j.put("sc",n.scarred); j.put("bt",n.betrayals); j.put("sw",n.sworn==null?"":n.sworn); j.put("rv",(double)n.revT); j.put("fa",(double)n.farT); a.put(j); } o.put("list",a); o.put("leg",new JSONArray(legends)); o.put("slain",slain); o.put("asc",ascended); }catch(Exception e){} return o; }
    public void load(JSONObject o){ list.clear(); legends.clear(); slain=ascended=0; if(o==null) return; try{ JSONArray a=o.optJSONArray("list"); if(a!=null) for(int i=0;i<a.length();i++){ JSONObject j=a.getJSONObject(i); Nem n=new Nem(); n.id=list.size(); n.type=j.optInt("t"); n.level=j.optInt("l",1); n.kills=j.optInt("k"); n.sold=j.optInt("s"); n.escapes=j.optInt("e"); n.state=j.optInt("st"); n.name=j.optString("n","?"); n.title=j.optString("ti",""); n.victim=j.optString("v",""); if(n.victim.length()==0) n.victim=null; JSONArray t=j.optJSONArray("tr"); if(t!=null) for(int k=0;k<t.length();k++) n.traits.add(t.getString(k)); n.known=j.optBoolean("kn"); n.scarred=j.optBoolean("sc"); n.betrayals=j.optInt("bt"); n.sworn=j.optString("sw",""); if(n.sworn.length()==0) n.sworn=null; n.revT=(float)j.optDouble("rv",300); n.farT=(float)j.optDouble("fa",0); list.add(n); }
        JSONArray l=o.optJSONArray("leg"); if(l!=null) for(int i=0;i<l.length();i++) legends.add(l.getString(i)); slain=o.optInt("slain"); ascended=o.optInt("asc"); }catch(Exception e){} }
}
