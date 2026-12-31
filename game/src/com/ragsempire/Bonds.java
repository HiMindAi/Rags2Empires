package com.ragsempire;
import java.util.*;
import org.json.*;

/** Companion bonds: every recruited hero has a temperament and a growing bond with you. Bonds unlock perks, scenes and banter. */
public final class Bonds {
    public static final String[] TRAIT={"Loyal","Ruthless","Greedy","Pious","Reckless","Cunning"};
    public static final String[] TRAIT_DESC={"Values oaths and mercy. Likes kind deeds, hates cruelty.","Respects strength. Likes harsh deeds, hates soft ones.","Loves coin. Gifts mean double.","Seeks the light. Likes good deeds, hates cruelty.","Lives for the fight. Bonds fastest in battle.","Watches and waits. Likes clever work, stays calm."};
    public static final int MAXLV=5; static final int[] NEED={30,90,200,400,800};
    public static final String[] PERK3={"Shieldwall: +6% block","Bloodrage: +15% berserk","Tithe-taker: +10% XP","Mercy's touch: heal on kill","Fleetfoot: +8% speed","Backstab: +40% ambush"};
    public static final String[] PERK5={"Unbreakable: +15% armor, +15% health","Reaver: +20% damage, +6% lifesteal","Fortune's favourite: +10% double strike, +15% XP","Saint's vigil: +20% health, +10% armor","Frenzy: +12% damage, +10% double strike","Ghost: +8% dodge, +6% stun"};
    static final String[][] BANTER={
        {"I'll hold the line as long as you ask me to.","We keep our word, you and I. That is what makes us different.","Whatever comes, I'm with you.","Sleep. I'll take the watch."},
        {"Mercy is how kingdoms die. Remember that.","The strong take. The weak explain. Be strong.","Show me the next fight.","Your enemies will fear you. Good."},
        {"Plunder first, speeches later.","Gold talks. Mine says it likes you.","I know a merchant who owes me. Many merchants, actually.","Every fortress has a price. What's this one's?"},
        {"The old gods are watching. Let's give them something worth seeing.","I pray for you. Don't tell anyone.","There is light in this land yet.","Spare the weak. It costs little and counts for much."},
        {"Is something about to happen? Please say yes.","I've never run from anything. I should try it once.","Faster! Charge now, plan on the way.","Ha! Did you see that?"},
        {"I counted the guards while you were talking.","Patience wins more battles than swords.","Never tell them your plan. Not even me.","There's always a back door."}};
    static final float[][][] P3={{{Aug.A_BLOCK,0.06f}},{{Aug.A_BERSERK,0.15f}},{{Aug.A_XP,0.1f}},{{Aug.A_KILLHEAL,0.08f}},{{Aug.A_SPEED,0.08f}},{{Aug.A_AMBUSH,0.4f}}};
    static final float[][][] P5={{{Aug.A_ARMOR,0.15f},{Aug.A_HP,0.15f}},{{Aug.A_DMG,0.2f},{Aug.A_LIFESTEAL,0.06f}},{{Aug.A_DOUBLE,0.1f},{Aug.A_XP,0.15f}},{{Aug.A_HP,0.2f},{Aug.A_ARMOR,0.1f}},{{Aug.A_DMG,0.12f},{Aug.A_DOUBLE,0.1f}},{{Aug.A_DODGE,0.08f},{Aug.A_STUN,0.06f}}};
    final Game g; public final HashMap<String,Float> xp=new HashMap<>(); public final HashMap<String,Float> giftCd=new HashMap<>(); float tickT,banterT=70f,sceneAcc; public int sceneCount;
    public Bonds(Game g){ this.g=g; }
    public static int trait(String name){ return Math.abs(name.hashCode())%TRAIT.length; }
    public int trait(Game.Unit h){ return trait(h.name); }
    public float xpOf(Game.Unit h){ Float f=xp.get(h.name); return f==null?0f:f; }
    public static int levelFor(float x){ int l=0; for(int i=0;i<MAXLV;i++) if(x>=NEED[i]) l=i+1; return l; }
    public int level(Game.Unit h){ return levelFor(xpOf(h)); }
    public static float nextNeed(int level){ return level>=MAXLV?NEED[MAXLV-1]:NEED[level]; }
    boolean companion(Game.Unit h){ return h!=null&&h.kind==0&&g.active!=null&&h!=g.active&&g.roster.contains(h)&&!h.dead; }
    /** Companions at the highest bond level form a Sworn Circle: +1% damage and health each (up to six). */
    public int circle(){ int n=0; for(Game.Unit h:g.roster) if(companion(h)&&level(h)>=MAXLV) n++; return Math.min(6,n); }
    public void add(Game.Unit h,float amt){ if(!companion(h)||amt==0f) return; if(amt>0f) amt*=g.destiny.bondMul(); int before=level(h); float v=Math.max(0f,Math.min(NEED[MAXLV-1]+50f,xpOf(h)+amt)); xp.put(h.name,v); int after=level(h); if(after>before){ scene(h,after); } if(after<before) g.say(h.name+" grows distant. (Bond lowered)"); refresh(h); }
    void scene(Game.Unit h,int lv){ int t=trait(h); sceneCount++; String[] L={"", "trusts you a little more.","shares a story of their past.","has made a vow to you.","would follow you into the dark.","is sworn to you for life."};
        g.say("BOND "+lv+": "+h.name+" the "+TRAIT[t]+" "+L[lv]+(lv==3?" Perk: "+PERK3[t]+".":"")+(lv==5?" Perk: "+PERK5[t]+".":"")); g.snd(Sfx.FANFARE,g.active.x,g.active.z); g.floatText(h.x,h.y+3f,h.z,"BOND "+lv,0xffff90b0); if(lv>=3) g.say(h.name+": \""+BANTER[t][g.rng.nextInt(4)]+"\""); }
    /** Bond points the hero's temperament assigns to a deed of the given size. */
    public static float deedReaction(int t,float amt){ switch(t){ case 0: case 3: return amt>=1.5f?3f:(amt<=-1.5f?-4f:0f); case 1: return amt<=-1.5f?3f:(amt>=3f?-3f:0f); default: return 0f; } }
    public void onDeed(float amt){ for(Game.Unit h:g.roster) if(companion(h)){ float r=deedReaction(trait(h),amt); if(r!=0f) add(h,r); } }
    public static int giftCost(Game.Unit h){ return 40+15*h.level; }
    public boolean canGift(Game.Unit h){ Float c=giftCd.get(h.name); return companion(h)&&level(h)<MAXLV&&g.gold>=giftCost(h)&&(c==null||c<=0f); }
    public boolean gift(Game.Unit h){ if(!canGift(h)) return false; g.gold-=giftCost(h); giftCd.put(h.name,45f); float a=12f*(trait(h)==2?2f:1f); add(h,a); g.say(h.name+" accepts your gift. "+(trait(h)==2?"They count it twice. ":"")+"Bond +"+(int)a+"."); return true; }
    public void tick(float dt){ if(g.active==null) return; for(Map.Entry<String,Float> e:giftCd.entrySet()) if(e.getValue()>0f) e.setValue(e.getValue()-dt);
        tickT+=dt; banterT-=dt; if(tickT<10f) return; float s=tickT; tickT=0f; boolean fight=false; for(Game.Unit e:g.units) if(e.kind==2&&!e.dead&&g.dist2xz(e.x,e.z,g.active.x,g.active.z)<28f*28f){ fight=true; break; }
        ArrayList<Game.Unit> near=new ArrayList<>(); for(Game.Unit h:g.roster) if(companion(h)&&!h.down&&h.inWorld&&g.dist2xz(h.x,h.z,g.active.x,g.active.z)<30f*30f) near.add(h);
        for(Game.Unit h:near){ float a=(fight?2f:0.7f)*(trait(h)==4&&fight?1.5f:1f)*s/10f; add(h,a); }
        if(banterT<=0f&&!near.isEmpty()&&!fight){ banterT=80f+g.rng.nextFloat()*80f; Game.Unit h=near.get(g.rng.nextInt(near.size())); g.say(h.name+": \""+BANTER[trait(h)][g.rng.nextInt(4)]+"\""); } }
    void refresh(Game.Unit h){ Aug.apply(h); overlay(h); float f=h.maxhp>0?h.hp/h.maxhp:1f; h.maxhp=g.computeMaxHp(h); h.hp=Math.max(1f,Math.min(h.maxhp,h.maxhp*f)); }
    /** Add bond perks on top of a freshly computed u.am (never mutates the shared ZERO array). */
    public void overlay(Game.Unit h){ if(h.kind==0){ int c=circle(); if(c>0){ float[] q=h.am==Aug.ZERO?new float[Aug.NA]:h.am; q[Aug.A_DMG]+=0.01f*c; q[Aug.A_HP]+=0.01f*c; h.am=q; } } if(h.kind!=0||h==g.active||level(h)<=0) return; float[] a=h.am==Aug.ZERO?new float[Aug.NA]:h.am; applyTo(a,h); h.am=a; }
    /** Apply the hero's bond perks to an augment array. */
    public void applyTo(float[] am,Game.Unit h){ if(h==g.active) return; int lv=level(h); if(lv<=0) return; int t=trait(h); am[Aug.A_DMG]+=0.02f*Math.min(lv,5); am[Aug.A_HP]+=0.02f*Math.min(lv,5); if(lv>=2) am[Aug.A_DODGE]+=0.03f; if(lv>=3) for(float[] p:P3[t]) am[(int)p[0]]+=p[1]; if(lv>=4){ am[Aug.A_DMG]+=0.04f; am[Aug.A_ARMOR]+=0.04f; } if(lv>=5) for(float[] p:P5[t]) am[(int)p[0]]+=p[1]; }
    public int sworn(){ int n=0; for(Game.Unit h:g.roster) if(h!=g.active&&level(h)>=MAXLV) n++; return n; }
    public int bonded3(){ int n=0; for(Game.Unit h:g.roster) if(h!=g.active&&level(h)>=3) n++; return n; }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONObject a=new JSONObject(); for(Map.Entry<String,Float> e:xp.entrySet()) a.put(e.getKey(),(double)e.getValue()); o.put("xp",a); o.put("sc",sceneCount); }catch(Exception e){} return o; }
    public void load(JSONObject o){ xp.clear(); giftCd.clear(); sceneCount=0; if(o==null) return; JSONObject a=o.optJSONObject("xp"); if(a!=null){ Iterator<String> it=a.keys(); while(it.hasNext()){ String k=it.next(); xp.put(k,(float)a.optDouble(k,0)); } } sceneCount=o.optInt("sc"); }
}
