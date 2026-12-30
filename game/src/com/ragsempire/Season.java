package com.ragsempire;
import org.json.*;

/** A free season pass: everything you do earns season XP, each level has a reward, and a new season starts every 28 days of real time. No premium track, no cost. */
public final class Season {
    public static final int LEVELS=40; public static final long LEN=28L*24*3600*1000;
    public static final String[] NAME={"Season of Ash","Season of the Wolf","Season of Iron Crowns","Season of Storms","Season of the Raven","Season of Gilded Banners","Season of Frost","Season of the Red Moon"};
    final Game g; public long season=-1; public long xp; public int claimed;
    public Season(Game g){ this.g=g; }
    public long now(){ return g.live.now(); }
    public long idx(){ return now()/LEN; }
    public String name(){ return NAME[(int)(idx()%NAME.length)]; }
    public long msLeft(){ return (idx()+1)*LEN-now(); }
    public static long need(int lvl){ return 100L+25L*lvl; }
    public static long total(int lvl){ long s=0; for(int i=0;i<lvl;i++) s+=need(i+1); return s; }
    public int level(){ int l=0; while(l<LEVELS&&xp>=total(l+1)) l++; return l; }
    public float frac(){ int l=level(); if(l>=LEVELS) return 1f; return (xp-total(l))/(float)need(l+1); }
    public int claimable(){ return level()-claimed; }
    public void add(int n){ if(n<=0) return; sync(); xp+=n; }
    public void sync(){ long s=idx(); if(season==s) return; if(season>=0){ int pending=claimable(); if(pending>0&&g.active!=null){ claimAll(); g.say("SEASON OVER: your unclaimed rewards were granted."); } g.say("A NEW SEASON BEGINS: "+name()+"!"); } season=s; xp=0; claimed=0; }
    public String rewardText(int l){ int lv=lvl(); if(l%10==0) return "A relic"; if(l%5==0) return "Treasure map + 3 potions"; if(l%2==0) return "Materials crate"; return (lv*15+50*l/2)+" gold"; }
    int lvl(){ return g.active!=null?Math.max(1,g.active.level):1; }
    void give(int l){ int lv=lvl();
        if(l%10==0){ if(g.rollRelic(lv)==null) g.gold+=1000+lv*50; }
        else if(l%5==0){ g.treasure.give("the season pass"); g.potions+=3; }
        else if(l%2==0){ float[] m={20f+l,20f+l,15f+l/2,8f+l/3}; g.giveMat(m); }
        else g.gold+=lv*15+50*l/2; }
    public int claimAll(){ int n=0; int top=level(); while(claimed<top){ claimed++; give(claimed); n++; } if(n>0) g.say("SEASON REWARDS: "+n+" level"+(n==1?"":"s")+" claimed."); return n; }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ o.put("s",season); o.put("x",xp); o.put("c",claimed); }catch(Exception e){} return o; }
    public void load(JSONObject o){ season=-1; xp=0; claimed=0; if(o==null) return; season=o.optLong("s",-1); xp=Math.max(0L,o.optLong("x")); claimed=Math.max(0,Math.min(LEVELS,o.optInt("c"))); if(claimed>level()) claimed=level(); }
}
