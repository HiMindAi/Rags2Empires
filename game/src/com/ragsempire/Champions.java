package com.ragsempire;
import java.util.*;

/** Wandering champions: named elite foes with an affix, roaming the wilds. Hunt them for guaranteed loot and a chance at a relic. */
public final class Champions {
    public static final String[] AFFIX={"Frenzied","Armored","Vampiric","Thorned","Regenerating","Swift","Giant","Volatile","Warlord","Gilded","Blinking"};
    public static final String[] DESC={"hits 30% harder","takes 40% less damage","heals itself as it wounds","reflects some of the pain back","slowly mends its wounds","moves much faster","towers over others with extra health","bursts in a blast when it dies","calls minions to its side","carries a hoard: triple gold and extra loot","blinks across the field to reach you"};
    public static final int[] COL={0xff3020,0x9aa0b0,0xb01060,0x40c040,0x40e0a0,0x40c0ff,0xe0a030,0xff8000,0xa040ff,0xffd700,0x60ffff};
    static final String[] FIRST={"Gorrak","Vilmar","Skarn","Maldrek","Hroth","Zul","Brannoch","Ysolde","Karg","Morwen","Drazul","Fenrik"};
    public static final int AF_FRENZY=1,AF_ARMOR=2,AF_VAMP=3,AF_THORN=4,AF_REGEN=5,AF_SWIFT=6,AF_GIANT=7,AF_VOLATILE=8,AF_WARLORD=9,AF_GILDED=10,AF_BLINK=11;
    final Game g; float regenT,spawnGap=240f,blinkT,callT; public int slain; final HashMap<Game.Unit,ArrayList<Game.Unit>> minions=new HashMap<>();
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
    public void tick(float dt){ blinkT+=dt; callT+=dt; if(blinkT>=6f){ blinkT=0f; for(Game.Unit u:g.units) if(u.kind==2&&!u.dead&&u.champ==AF_BLINK&&u.target!=null&&!u.target.dead){ float dx=u.target.x-u.x,dz=u.target.z-u.z,d=(float)Math.sqrt(dx*dx+dz*dz); if(d>10f&&d<60f){ float k=(d-4f)/d; u.x+=dx*k; u.z+=dz*k; u.y=g.world.height(u.x,u.z); g.fx(5,u.x,u.y,u.z,0f,0f,1.4f,0.6f,0x60ffff); } } }
        if(callT>=12f){ callT=0f; for(Game.Unit u:new ArrayList<>(g.units)) if(u.kind==2&&!u.dead&&u.champ==AF_WARLORD&&u.target!=null){ ArrayList<Game.Unit> m=minions.get(u); if(m==null){ m=new ArrayList<>(); minions.put(u,m); } for(int i=m.size()-1;i>=0;i--) if(m.get(i).dead) m.remove(i); for(int k=0;k<2&&m.size()<4;k++){ float a2=g.rng.nextFloat()*6.28f; Game.Unit s=g.makeFoe(u.cls,Math.max(1,u.level-3),u.x+(float)Math.cos(a2)*4f,u.z+(float)Math.sin(a2)*4f); s.target=u.target; g.units.add(s); m.add(s); } if(m.size()>0&&g.active!=null&&g.dist2xz(u.x,u.z,g.active.x,g.active.z)<80f*80f) g.say(u.name+" calls its minions!"); } }
        if(!minions.isEmpty()){ Iterator<Map.Entry<Game.Unit,ArrayList<Game.Unit>>> it=minions.entrySet().iterator(); while(it.hasNext()){ Map.Entry<Game.Unit,ArrayList<Game.Unit>> e=it.next(); if(e.getKey().dead||!g.units.contains(e.getKey())) it.remove(); } }
        regenT+=dt; if(regenT<1f) return; float s=regenT; regenT=0f; for(Game.Unit u:g.units) if(u.kind==2&&!u.dead&&u.champ==AF_REGEN) u.hp=Math.min(u.maxhp,u.hp+u.maxhp*0.02f*s); }
    public void onKill(Game.Unit killer,Game.Unit t){ if(t.champ<=0||t.kind!=2) return; slain++; int lv=Math.max(1,t.level); int gold=60*lv*(t.champ==AF_GILDED?3:1); g.gold+=gold; if(t.champ==AF_GILDED){ g.giveItem(Item.gen(g.rng,lv+4,g.rng.nextInt(5),Math.min(5,4+g.rng.nextInt(2)))); } if(t.champ==AF_VOLATILE){ boolean hit=false; for(Game.Unit h:g.units) if(h.kind==0&&!h.dead&&!h.down&&g.dist2xz(h.x,h.z,t.x,t.z)<9f*9f){ h.hp=Math.max(1f,h.hp-h.maxhp*0.15f); hit=true; } g.fx(5,t.x,t.y,t.z,0f,0f,3.5f,0.8f,0xff8000); if(hit) g.say(t.name+" explodes!"); } if(g.active!=null) g.gainXp(g.active,40L*lv);
        Item it=Item.gen(g.rng,lv+3,g.rng.nextInt(5),Math.min(5,3+g.rng.nextInt(2))); g.giveItem(it); String extra=""; if(g.rng.nextFloat()<0.2f){ g.rollRelic(Math.max(1,g.active!=null?g.active.level:lv)); }
        g.say("CHAMPION SLAIN: "+t.name+"! +"+gold+" gold and "+it.name+extra+"."); g.chronicle("Slew "+t.name+"."); g.trials.onChampion(); }
}
