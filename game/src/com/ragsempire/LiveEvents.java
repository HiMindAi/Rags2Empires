package com.ragsempire;
import org.json.*;
import java.util.*;

/** Rotating limited-time world events, like a freemium kingdom builder's, minus every cent: earn event tokens by playing, claim milestones, spend tokens in the event shop. Everything is free. */
public final class LiveEvents {
    public static final int N=8,SLOTS=2,MS=5,SHOP=5;
    public static final long SLOT_MS=3L*24*3600*1000;
    public static final String[] NAME={"Hunt of the Harvest Moon","Night of the Restless Dead","Warbanner Rally","Great Harvest Fair","Dragon Hoard Week","Titanfall","Merchant's Carnival","Champion's Tourney"};
    public static final String[] TOKEN={"Moon Pelts","Grave Dust","Warbanners","Golden Sheaves","Dragon Scales","Giant Bones","Carnival Tickets","Laurels"};
    public static final String[] HOW={"Slay wild beasts (wolves, bears, spiders, rats, wasps, bulls). Champions pay 4.","Slay skeletons and wraiths (1 each) and dark mages (2). Champions pay 4.","Slay bandits, goblins, orcs, archers, warlords and guards. Bosses pay 3.","Finish jobs from settlement job boards (3 each) and unearth hoards (2).","Unearth treasure (6), slay champions (3) and wyverns (3).","Slay trolls, golems, wyverns and dark mages (2 each).","Finish jobs (2), unearth hoards (2) and slay anything (a ticket one time in four).","Slay champions (5) and bosses (2)."};
    public static final String[] FLAVOR={"The moon is full and the beasts are bold. Bring back pelts for the furriers!","The graves are open tonight. Sweep the dust and the bones back where they came from.","Every lord is buying banners. Break a few warbands and collect their colours.","Bring in the sheaves! The fair pays well for honest work.","Word is a dragon's hoard is up for grabs. Dig fast, and fight what guards it.","Giants walk the hills. Their bones fetch a king's price.","The carnival is in town: wagers, prizes and a ticket for every deed.","The lists are open. Glory goes to whoever fells the mightiest."};
    public static final int[] RELIC={2,5,9,12,16,20,23,26};
    public static final int[] MSAT={10,30,60,100,150};
    public static final String[] MSNAME={"Purse of coins","Crate of materials","Treasure map","Hero's reward","A relic"};
    public static final String[] SHOPNAME={"Healing cache (+4 potions)","Material crate (+80 of each)","Cartographer's gift (treasure map)","Heavy gold purse","Event relic (exclusive)"};
    public static final int[] SHOPCOST={12,20,30,25,90};
    public static final int[] SHOPLIM={5,3,2,4,1};
    public static final class Rec { public int ev; public long slot; public int tok,ms; public final int[] bought=new int[SHOP]; }
    final Game g; public final ArrayList<Rec> recs=new ArrayList<>(); float acc; public long testNow=-1;
    public LiveEvents(Game g){ this.g=g; }
    public long now(){ return testNow>=0?testNow:System.currentTimeMillis(); }
    public long slot(){ return now()/SLOT_MS; }
    public long msLeft(){ return (slot()+1)*SLOT_MS-now(); }
    public static int[] pick(long slot){ Random r=new Random(slot*2654435761L+17); int a=r.nextInt(N); int b=(a+1+r.nextInt(N-1))%N; return new int[]{a,b}; }
    public int[] current(){ return pick(slot()); }
    public Rec rec(int ev){ for(Rec r:recs) if(r.ev==ev&&r.slot==slot()) return r; return null; }
    public int lv(){ return g.active!=null?Math.max(1,g.active.level):1; }
    /** Retire stale events (leftover tokens become gold) and open fresh ones. */
    public void sync(){ long s=slot(); int[] cur=pick(s);
        for(int i=recs.size()-1;i>=0;i--){ Rec r=recs.get(i); if(r.slot!=s){ recs.remove(i); int gold=r.tok*5*lv(); g.gold+=gold; g.say("EVENT OVER: "+NAME[r.ev]+" has ended."+(gold>0?" Your leftover "+r.tok+" "+TOKEN[r.ev]+" fetched "+gold+" gold.":"")); } }
        for(int e:cur) if(rec(e)==null){ Rec r=new Rec(); r.ev=e; r.slot=s; recs.add(r); g.say("LIMITED-TIME EVENT: "+NAME[e]+"! "+HOW[e]); } }
    public void tick(float dt){ if(g.active==null) return; acc+=dt; if(acc<1f) return; acc=0f; sync(); }
    void add(int ev,int n){ Rec r=rec(ev); if(r==null||n<=0) return; r.tok+=n; }
    public void onKill(Game.Unit t){ if(t==null||recs.isEmpty()) return; int f=t.beast?t.bc:t.fcls>=0?t.fcls:t.cls; boolean ch=t.champ>0;
        switch(f){ case 6: case 0: case 14: case 15: case 16: case 17: add(0,ch?4:1); break; case 3: case 11: add(1,ch?4:1); break; case 8: add(1,ch?4:2); break; default: break; }
        switch(f){ case 1: case 2: case 4: case 7: case 10: case 13: add(2,t.boss?3:1); break; default: break; }
        if(f==5||f==12||f==9||f==8) add(5,2); if(f==9) add(4,3);
        if(ch){ add(4,3); add(7,5); } else if(t.boss) add(7,2);
        if(g.rng.nextInt(4)==0) add(6,1); }
    public void onJob(){ add(3,3); add(6,2); }
    public void onTreasure(){ add(3,2); add(4,6); add(6,2); }
    public boolean canClaim(Rec r,int i){ return i>=0&&i<MS&&r.tok>=MSAT[i]&&(r.ms&(1<<i))==0; }
    public boolean claim(Rec r,int i){ if(r==null||!canClaim(r,i)) return false; r.ms|=1<<i; int lv=lv();
        switch(i){ case 0: g.gold+=100+lv*60; break; case 1: for(int k=0;k<4;k++) g.mat[k]+=40f; break; case 2: g.treasure.give("an event reward"); break; case 3: g.gold+=lv*200; g.potions+=3; break; default: if(g.rollRelic(lv)==null) g.gold+=500+lv*40; }
        g.say("EVENT REWARD: "+MSNAME[i]+" ("+NAME[r.ev]+")."); return true; }
    public boolean canBuy(Rec r,int i){ return r!=null&&i>=0&&i<SHOP&&r.tok>=SHOPCOST[i]&&r.bought[i]<SHOPLIM[i]; }
    public boolean buy(Rec r,int i){ if(!canBuy(r,i)) return false; int lv=lv();
        if(i==2&&g.treasure.maps.size()>=g.destiny.mapCap()) return false;
        r.tok-=SHOPCOST[i]; r.bought[i]++;
        switch(i){ case 0: g.potions+=4; break; case 1: for(int k=0;k<4;k++) g.mat[k]+=80f; break; case 2: g.treasure.give("the event shop"); break; case 3: g.gold+=lv*250; break; default: g.giveRelic(RELIC[r.ev],lv); }
        g.say("EVENT SHOP: bought "+SHOPNAME[i]+"."); return true; }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray a=new JSONArray(); for(Rec r:recs){ JSONObject q=new JSONObject(); q.put("e",r.ev); q.put("s",r.slot); q.put("t",r.tok); q.put("m",r.ms); JSONArray b=new JSONArray(); for(int v:r.bought) b.put(v); q.put("b",b); a.put(q); } o.put("r",a); }catch(Exception e){} return o; }
    public void load(JSONObject o){ recs.clear(); if(o==null) return; JSONArray a=o.optJSONArray("r"); if(a==null) return; for(int i=0;i<a.length();i++){ JSONObject q=a.optJSONObject(i); if(q==null) continue; Rec r=new Rec(); r.ev=Math.max(0,Math.min(N-1,q.optInt("e"))); r.slot=q.optLong("s"); r.tok=Math.max(0,q.optInt("t")); r.ms=q.optInt("m"); JSONArray b=q.optJSONArray("b"); if(b!=null) for(int k=0;k<SHOP&&k<b.length();k++) r.bought[k]=b.optInt(k); recs.add(r); } }
}
