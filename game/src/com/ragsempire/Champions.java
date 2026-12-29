package com.ragsempire;
import java.util.*;

/** Wandering champions: named elite foes with an affix, roaming the wilds. Hunt them for guaranteed loot and a chance at a relic. */
public final class Champions {
    public static final String[] AFFIX={"Frenzied","Armored","Vampiric","Thorned","Regenerating","Swift","Giant"};
    public static final String[] DESC={"hits 30% harder","takes 40% less damage","heals itself as it wounds","reflects some of the pain back","slowly mends its wounds","moves much faster","towers over others with extra health"};
    public static final int[] COL={0xff3020,0x9aa0b0,0xb01060,0x40c040,0x40e0a0,0x40c0ff,0xe0a030};
    static final String[] FIRST={"Gorrak","Vilmar","Skarn","Maldrek","Hroth","Zul","Brannoch","Ysolde","Karg","Morwen","Drazul","Fenrik"};
    public static final int AF_FRENZY=1,AF_ARMOR=2,AF_VAMP=3,AF_THORN=4,AF_REGEN=5,AF_SWIFT=6,AF_GIANT=7;
    final Game g; float regenT,spawnGap=240f; public int slain;
    public Champions(Game g){ this.g=g; }
    public static String affixName(int a){ return a>=1&&a<=AFFIX.length?AFFIX[a-1]:""; }
    /** Promote a freshly spawned wild foe to a champion. */
    public void promote(Game.Unit u,int affix){ u.champ=affix; u.boss=true; u.level+=2; u.name=FIRST[g.rng.nextInt(FIRST.length)]+" the "+AFFIX[affix-1]; float hp=2.2f*(affix==AF_GIANT?1.5f:1f); u.maxhp=g.computeMaxHp(u)*hp; u.hp=u.maxhp; if(affix==AF_SWIFT) u.speed*=1.4f; }
    /** Maybe turn a new wild pack's leader into a champion. Returns true if it did. */
    public boolean maybe(Game.Unit leader){ if(leader==null||leader.prey()||g.active==null||g.active.level<3) return false; if(alive()>=2) return false; if(g.rng.nextFloat()>0.07f) return false;
        promote(leader,1+g.rng.nextInt(AFFIX.length)); if(g.dist2xz(leader.x,leader.z,g.active.x,g.active.z)<90f*90f){ g.say("A champion roams nearby: "+leader.name+" ("+DESC[leader.champ-1]+")."); g.snd(Sfx.HORN,g.active.x,g.active.z); } return true; }
    public int alive(){ int n=0; for(Game.Unit u:g.units) if(u.kind==2&&!u.dead&&u.champ>0) n++; return n; }
    /** Damage adjustment, called for every hit involving a champion. */
    public float adjust(Game.Unit src,Game.Unit t,float dmg){ if(dmg<=0f) return dmg;
        if(t!=null&&t.champ==AF_ARMOR) dmg*=0.6f;
        if(src!=null&&src.champ>0&&src.kind==2){ if(src.champ==AF_FRENZY) dmg*=1.3f; if(src.champ==AF_VAMP) src.hp=Math.min(src.maxhp,src.hp+dmg*0.4f); }
        if(t!=null&&t.champ==AF_THORN&&src!=null&&src.kind!=2&&!src.dead) src.hp=Math.max(1f,src.hp-dmg*0.15f);
        return dmg; }
    public void tick(float dt){ regenT+=dt; if(regenT<1f) return; float s=regenT; regenT=0f; for(Game.Unit u:g.units) if(u.kind==2&&!u.dead&&u.champ==AF_REGEN) u.hp=Math.min(u.maxhp,u.hp+u.maxhp*0.02f*s); }
    public void onKill(Game.Unit killer,Game.Unit t){ if(t.champ<=0||t.kind!=2) return; slain++; int lv=Math.max(1,t.level); int gold=60*lv; g.gold+=gold; if(g.active!=null) g.gainXp(g.active,40L*lv);
        Item it=Item.gen(g.rng,lv+3,g.rng.nextInt(5),Math.min(5,3+g.rng.nextInt(2))); g.giveItem(it); String extra=""; if(g.rng.nextFloat()<0.2f){ g.rollRelic(Math.max(1,g.active!=null?g.active.level:lv)); }
        g.say("CHAMPION SLAIN: "+t.name+"! +"+gold+" gold and "+it.name+extra+"."); g.chronicle("Slew "+t.name+"."); g.trials.onChampion(); }
}
