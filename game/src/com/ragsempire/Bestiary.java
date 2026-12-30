package com.ragsempire;
import org.json.*;

/** Bestiary mastery: every foe kind has three mastery tiers (10, 50 and 200 kills). Each tier pays out once and adds a little permanent power to your hero. */
public final class Bestiary {
    public static final int[] TIER={10,50,200};
    public static final int N=18;
    final Game g; public final int[] kills=new int[N]; public final int[] tier=new int[N];
    public Bestiary(Game g){ this.g=g; }
    public static String name(int f){ return f>=0&&f<Defs.FOE.length?Defs.FOE[f].name:"Foe "+f; }
    public int tiers(){ int s=0; for(int v:tier) s+=v; return s; }
    public int nextAt(int f){ return tier[f]>=TIER.length?-1:TIER[tier[f]]; }
    public void onKill(Game.Unit t){ if(t==null) return; int f=t.beast?t.bc:t.fcls>=0?t.fcls:t.cls; if(f<0||f>=N) return; kills[f]++; while(tier[f]<TIER.length&&kills[f]>=TIER[tier[f]]){ int ti=tier[f]++; reward(f,ti); } }
    void reward(int f,int ti){ int lv=g.active!=null?Math.max(1,g.active.level):1; String n=name(f);
        if(ti==0){ int gold=lv*50+100; g.gold+=gold; g.say("BESTIARY: Novice "+n+" slayer (10 kills). +"+gold+" gold."); }
        else if(ti==1){ int gold=lv*150+300; g.gold+=gold; g.potions+=2; g.treasure.give("a bestiary honour"); g.say("BESTIARY: Veteran "+n+" slayer (50 kills). +"+gold+" gold, 2 potions."); }
        else { g.say("BESTIARY: Master "+n+" slayer (200 kills)!"); if(g.rollRelic(lv)==null) g.gold+=1500+lv*100; g.chronicle("Mastered the hunt of the "+n+"."); }
        if(g.active!=null) g.snd(Sfx.FANFARE,g.active.x,g.active.z); }
    /** +0.3% damage and health per tier earned (all 54 tiers: +16%). */
    public void overlay(Game.Unit u){ if(u!=g.active||u.kind!=0) return; int t=tiers(); if(t==0) return; float[] a=u.am==Aug.ZERO?new float[Aug.NA]:u.am; a[Aug.A_DMG]+=0.003f*t; a[Aug.A_HP]+=0.003f*t; u.am=a; }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray k=new JSONArray(); for(int v:kills) k.put(v); o.put("k",k); }catch(Exception e){} return o; }
    public void load(JSONObject o){ java.util.Arrays.fill(kills,0); java.util.Arrays.fill(tier,0); if(o==null) return; JSONArray k=o.optJSONArray("k"); if(k==null) return; for(int i=0;i<N&&i<k.length();i++){ kills[i]=Math.max(0,k.optInt(i)); int t=0; while(t<TIER.length&&kills[i]>=TIER[t]) t++; tier[i]=t; } }
}
