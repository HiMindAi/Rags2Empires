package com.ragsempire;
import java.util.*;
import org.json.*;

/** Wanderer's Trials: personal feats of the lone hero. Each completed trial pays out and permanently strengthens the hero you play. */
public final class Trials {
    public static final String[] NAME={"Lone Wolf","Untouchable","Giant-Slayer","Night Walker","Marathon","Executioner","Beast Bane","Dragonbane","Grave Hunter","Underdog","Last Stand","Trailblazer","Deep Delver","Champion Slayer","Treasure Hunter","Odd Jobber","Pit Fighter","Gauntlet Runner","Bestiary Scholar","Expedition Master","Season Veteran","Fisher King","Master Hunter","Cartographer","Ruin Conqueror","Warband Founder"};
    public static final String[] DESC={"Defeat 25 foes with no ally within 30 paces.","Defeat 10 foes in a row without taking a scratch.","Defeat 3 bosses.","Defeat 15 foes after dark.","Walk 15000 paces on foot.","Defeat 5 foes within 10 seconds.","Defeat 20 wild beasts.","Defeat 3 wyverns.","Defeat 20 undead.","Defeat 5 foes 4 or more levels above you.","Defeat 10 foes while below 30% health.","Explore 400 tiles of the world.","Reach depth 10 of the endless descent.","Slay 5 wandering champions.","Unearth 5 hidden hoards.","Finish 12 jobs from settlement job boards.","Win 5 arena tournaments.","Clear all 8 rounds of an arena gauntlet.","Earn 20 bestiary mastery tiers.","Bring home 15 successful expeditions.","Reach level 20 of a season pass.","Catch 50 fish.","Bring in 50 game animals.","Dig up 10 treasure hoards.","Conquer 5 ruins in the depths.","Have 6 heroes in your roster."};
    public static final int[] NEED={25,10,3,15,15000,5,20,3,20,5,10,400,10,5,5,12,5,8,20,15,20,50,50,10,5,6};
    public static final int[] TIER={1,2,2,1,2,2,1,3,1,3,3,2,3,3,2,2,2,3,2,2,2,2,2,2,3,2};
    public static final int N=NAME.length;
    /** A title for each trial, worn as an epithet; the worn title adds a small perk. */
    public static final String[] TITLE={"Lone Wolf","Untouchable","Giant-Slayer","Night Walker","Marathoner","Executioner","Beast Bane","Dragonbane","Grave Hunter","Underdog","Unyielding","Trailblazer","Deep Delver","Champion Slayer","Treasure Hunter","Odd Jobber","Pit Fighter","Gauntlet Runner","Bestiary Scholar","Expedition Master","Season Veteran","Fisher King","Master Hunter","Cartographer","Ruin Conqueror","Warband Founder"};
    public static final int[] TP_ATOM={Aug.A_DMG,Aug.A_DODGE,Aug.A_DMG,Aug.A_AMBUSH,Aug.A_SPEED,Aug.A_DOUBLE,Aug.A_HP,Aug.A_ARMOR,Aug.A_KILLHEAL,Aug.A_XP,Aug.A_LIFESTEAL,Aug.A_SPEED,Aug.A_HP,Aug.A_DMG,Aug.A_XP,Aug.A_SPEED,Aug.A_DMG,Aug.A_DMG,Aug.A_HP,Aug.A_MATS,Aug.A_XP,Aug.A_SPEED,Aug.A_AMBUSH,Aug.A_SPEED,Aug.A_ARMOR,Aug.A_HP};
    public static final float[] TP_VAL={0.04f,0.04f,0.05f,0.25f,0.06f,0.04f,0.08f,0.08f,0.06f,0.10f,0.04f,0.05f,0.12f,0.06f,0.08f,0.05f,0.05f,0.06f,0.08f,0.10f,0.08f,0.05f,0.20f,0.05f,0.08f,0.08f};
    public int titleSel=-1;
    public String titleText(){ return titleSel>=0&&titleSel<N&&done[titleSel]?"the "+TITLE[titleSel]:null; }
    public String perkText(int i){ return Relics.fmt(TP_ATOM[i],TP_VAL[i]); }
    public boolean wear(int i){ if(i<-1||i>=N||(i>=0&&!done[i])) return false; titleSel=i; return true; }
    final Game g; public final float[] prog=new float[N]; public final boolean[] done=new boolean[N];
    float lastHp=-1f,lastX,lastZ; boolean haveXZ; int streak; final ArrayList<Float> recent=new ArrayList<>();
    public Trials(Game g){ this.g=g; }
    public int count(){ int n=0; for(boolean b:done) if(b) n++; return n; }
    /** Permanent bonus from finished trials. */
    public float might(){ int c=count(); return 0.015f*Math.min(16,c)+0.008f*Math.max(0,c-16); }
    public void overlay(Game.Unit h){ if(h!=g.active||h.kind!=0||count()==0) return; float[] a=h.am==Aug.ZERO?new float[Aug.NA]:h.am; a[Aug.A_DMG]+=might(); a[Aug.A_HP]+=might(); if(titleSel>=0&&done[titleSel]) a[TP_ATOM[titleSel]]+=TP_VAL[titleSel]; h.am=a; }
    static boolean isBeast(int c){ return c==Defs.WOLF||c==Defs.BEAR||c==Defs.SPIDER||c==Defs.RAT||c==Defs.WASP||c==Defs.BULL; }
    static boolean isUndead(int c){ return c==Defs.SKELETON||c==Defs.WRAITH; }
    boolean night(){ return (float)Math.sin(g.dayFrac()*6.2832f-1.2f)<-0.15f; }
    void bump(int i,float a){ if(done[i]) return; prog[i]=Math.min(NEED[i],prog[i]+a); if(prog[i]>=NEED[i]) complete(i); }
    void best(int i,float v){ if(done[i]) return; prog[i]=Math.max(prog[i],Math.min(NEED[i],v)); if(prog[i]>=NEED[i]) complete(i); }
    void complete(int i){ done[i]=true; prog[i]=NEED[i]; Game.Unit a=g.active; int lv=a!=null?a.level:1; int gold=120*TIER[i]*(1+lv/4); g.gold+=gold; if(a!=null) g.gainXp(a,60L*TIER[i]*lv);
        g.say("TRIAL COMPLETE: "+NAME[i]+"! +"+gold+" gold, and your hero grows stronger (+1.5% damage and health)."); if(a!=null){ g.snd(Sfx.FANFARE,a.x,a.z); g.floatText(a.x,a.y+3f,a.z,"TRIAL: "+NAME[i],0xffffe080); }
        if(TIER[i]>=3&&g.rng.nextFloat()<0.6f) g.rollRelic(lv); g.chronicle("Completed the trial "+NAME[i]+"."); if(a!=null){ float f=a.maxhp>0?a.hp/a.maxhp:1f; Aug.apply(a); overlay(a); a.maxhp=g.computeMaxHp(a); a.hp=Math.max(1f,a.maxhp*f); } }
    public void onChampion(){ bump(13,1); }
    public void onTreasure(){ bump(14,1); }
    public void onJob(){ bump(15,1); }
    /** Called for every foe death with the unit that struck the killing blow. */
    public void onKill(Game.Unit killer,Game.Unit t){ Game.Unit a=g.active; if(a==null||killer!=a||t.kind!=2) return;
        boolean alone=true; for(Game.Unit u:g.units) if(u!=a&&!u.dead&&(u.kind==1||u.kind==0||u.kind==3)&&Game.dist2xz(u.x,u.z,a.x,a.z)<30f*30f){ alone=false; break; }
        if(alone) bump(0,1); streak++; best(1,streak); if(t.boss) bump(2,1); if(night()) bump(3,1);
        float now=g.playTime; recent.add(now); while(!recent.isEmpty()&&now-recent.get(0)>10f) recent.remove(0); best(5,recent.size());
        if(isBeast(t.cls)) bump(6,1); if(t.cls==Defs.WYVERN) bump(7,1); if(isUndead(t.cls)) bump(8,1);
        if(t.level>=a.level+4) bump(9,1); if(a.maxhp>0&&a.hp<a.maxhp*0.3f) bump(10,1); }
    public void tick(float dt){ Game.Unit a=g.active; if(a==null||a.dead) return;
        if(lastHp>=0f&&a.hp<lastHp-0.01f) streak=0; lastHp=a.hp;
        if(haveXZ&&!a.riding){ float d=(float)Math.sqrt(Game.dist2xz(a.x,a.z,lastX,lastZ)); if(d<8f) bump(4,d); } lastX=a.x; lastZ=a.z; haveXZ=true;
        best(11,g.explored.size()); best(12,g.deepBest); best(16,g.arenaWins); best(17,g.bestRound); best(18,g.bestiary.tiers()); best(19,g.exped.done); best(20,g.season.level()); best(21,g.fished); best(22,g.hunted); best(23,g.treasure.dug); best(24,g.delves); best(25,g.roster.size()); }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray p=new JSONArray(),d=new JSONArray(); for(int i=0;i<N;i++){ p.put((double)prog[i]); d.put(done[i]); } o.put("p",p); o.put("d",d); o.put("t",titleSel); }catch(Exception e){} return o; }
    public void load(JSONObject o){ Arrays.fill(prog,0f); Arrays.fill(done,false); titleSel=-1; streak=0; recent.clear(); lastHp=-1f; haveXZ=false; if(o==null) return; JSONArray p=o.optJSONArray("p"),d=o.optJSONArray("d"); for(int i=0;i<N;i++){ if(p!=null&&i<p.length()) prog[i]=(float)p.optDouble(i,0); if(d!=null&&i<d.length()) done[i]=d.optBoolean(i); } titleSel=o.optInt("t",-1); }
}
