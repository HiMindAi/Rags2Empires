package com.ragsempire;
import org.json.*;
import java.util.*;

/** The hero's personal destiny tree: three paths for the character you play, from nobody to emperor. Points come from levels and trials. */
public final class Destiny {
    public static final String[] BRANCH={"Survivor","Wanderer","Sovereign"};
    public static final String[] BLURB={"The boy who had nothing: grit, stubbornness and refusing to fall.","The road is the teacher: speed, learning and eyes for fortune.","Born to rule: leadership, loyalty and the weight of a crown."};
    public static final int[] COL={0xe05040,0x50b060,0xe0c040};
    public static final String[] NAME={"Scrapper","Thick Skin","Second Wind","Nothing to Lose","Unbroken","Road-Hardened","Keen Eye","Light Foot","Cartographer","Legend of the Road","Commanding Voice","Natural Leader","Crown's Favour","Born to Rule","Emperor-in-Waiting"};
    public static final String[] DESC={"+5% damage per rank","+6% health per rank","When struck below 25% health, heal 30% (once per 90s)","+12% rage damage when wounded, per rank","Once per 4 minutes, survive a killing blow at 1 health","+4% movement speed per rank","+8% XP per rank","+3% dodge per rank","Treasure maps cost half and you can carry one more","Trial bonuses (+1.5% each) are doubled","+5% damage to everyone in your aura, per rank","Companion bonds grow 25% faster per rank","+4% settlement income per rank","+6% armor per rank","+10% damage, health, XP and income"};
    public static final int[] MAX={3,3,1,2,1, 3,3,2,1,1, 3,2,3,2,1};
    public static final int[] COST={1,1,1,1,2, 1,1,1,2,2, 1,1,1,1,3};
    public static final int N=NAME.length,PER=5;
    final Game g; public final int[] rank=new int[N]; float windCd,unbrokenCd;
    public Destiny(Game g){ this.g=g; }
    public int earned(){ int lv=g.active!=null?g.active.level:1; return lv/2+g.trials.count(); }
    public int spent(){ int s=0; for(int i=0;i<N;i++) s+=rank[i]*COST[i]; return s; }
    public int free(){ return earned()-spent(); }
    public int r(int i){ return rank[i]; }
    /** A node needs at least one rank in the node before it on its path. */
    public boolean prereq(int i){ return i%PER==0||rank[i-1]>0; }
    public boolean canBuy(int i){ return i>=0&&i<N&&rank[i]<MAX[i]&&prereq(i)&&free()>=COST[i]; }
    public boolean buy(int i){ if(!canBuy(i)) return false; rank[i]++; refresh(); return true; }
    public int respecCost(){ return 100*Math.max(1,g.active!=null?g.active.level:1); }
    public boolean respec(){ if(spent()==0||g.gold<respecCost()) return false; g.gold-=respecCost(); Arrays.fill(rank,0); refresh(); g.say("You clear your path and begin again."); return true; }
    void refresh(){ Game.Unit a=g.active; if(a==null) return; float f=a.maxhp>0?a.hp/a.maxhp:1f; Aug.apply(a); g.bonds.overlay(a); g.trials.overlay(a); g.camp.overlay(a); overlay(a); a.maxhp=g.computeMaxHp(a); a.hp=Math.max(1f,Math.min(a.maxhp,a.maxhp*f)); }
    public void overlay(Game.Unit u){ if(u!=g.active||u.kind!=0) return; boolean any=false; for(int v:rank) if(v>0){ any=true; break; } if(!any) return; float[] a=u.am==Aug.ZERO?new float[Aug.NA]:u.am;
        a[Aug.A_DMG]+=0.05f*rank[0]; a[Aug.A_HP]+=0.06f*rank[1]; a[Aug.A_BERSERK]+=0.12f*rank[3]; a[Aug.A_SPEED]+=0.04f*rank[5]; a[Aug.A_XP]+=0.08f*rank[6]; a[Aug.A_DODGE]+=0.03f*rank[7]; a[Aug.A_AURADMG]+=0.05f*rank[10]; a[Aug.A_ARMOR]+=0.06f*rank[13];
        if(rank[9]>0) for(int k=0;k<g.trials.count();k++){ a[Aug.A_DMG]+=0.015f; a[Aug.A_HP]+=0.015f; }
        if(rank[14]>0){ a[Aug.A_DMG]+=0.10f; a[Aug.A_HP]+=0.10f; a[Aug.A_XP]+=0.10f; } u.am=a; }
    public float incomeMul(){ return 1f+0.04f*rank[12]+(rank[14]>0?0.10f:0f); }
    public float bondMul(){ return 1f+0.25f*rank[11]; }
    public int mapCap(){ return Treasure.MAX+(rank[8]>0?1:0); }
    public int mapPrice(){ return rank[8]>0?Game.MAP_PRICE/2:Game.MAP_PRICE; }
    /** Called before damage lands on the hero: Second Wind. */
    public float onHit(Game.Unit t,float dmg){ if(t!=g.active||rank[2]<=0||windCd>0f||dmg<=0f) return dmg; if(t.hp-dmg<t.maxhp*0.25f&&t.hp-dmg>0f){ windCd=90f; t.hp=Math.min(t.maxhp,t.hp+t.maxhp*0.30f); g.floatText(t.x,t.y+3f,t.z,"SECOND WIND",0xff90ff90); g.say("Second Wind! You find strength you did not know you had."); } return dmg; }
    /** Unbroken: refuse to die. */
    public boolean unbroken(Game.Unit t){ if(t!=g.active||rank[4]<=0||unbrokenCd>0f) return false; unbrokenCd=240f; t.hp=1f; g.floatText(t.x,t.y+3f,t.z,"UNBROKEN",0xffffd060); g.say("Unbroken! You refuse to fall."); return true; }
    public void tick(float dt){ if(windCd>0f) windCd-=dt; if(unbrokenCd>0f) unbrokenCd-=dt; }
    public JSONArray save(){ JSONArray a=new JSONArray(); for(int v:rank) a.put(v); return a; }
    public void load(JSONArray a){ Arrays.fill(rank,0); windCd=unbrokenCd=0f; if(a==null) return; for(int i=0;i<N&&i<a.length();i++) rank[i]=Math.max(0,Math.min(MAX[i],a.optInt(i))); }
}
