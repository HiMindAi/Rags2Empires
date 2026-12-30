package com.ragsempire;
import org.json.*;
import java.util.*;

/** Rotating limited-time world events, like a freemium kingdom builder's, minus every cent: earn event tokens by playing, claim milestones, spend tokens in the event shop. Everything is free. */
public final class LiveEvents {
    public static final int N=16,SLOTS=3,MS=5,SHOP=5;
    public static final long SLOT_MS=3L*24*3600*1000;
    public static final String[] NAME={"Hunt of the Harvest Moon","Night of the Restless Dead","Warbanner Rally","Great Harvest Fair","Dragon Hoard Week","Titanfall","Merchant's Carnival","Champion's Tourney","Plague of Vermin","Siege of the Gate","The Bandit King's Ransom","Night of Wraiths","Trade Winds Expo","Wyvern Rising","Goblin Gold Rush","Bull Run Festival"};
    public static final String[] TOKEN={"Moon Pelts","Grave Dust","Warbanners","Golden Sheaves","Dragon Scales","Giant Bones","Carnival Tickets","Laurels","Plague Hides","Siege Bolts","Ransom Chests","Spirit Gems","Trade Seals","Wyvern Fangs","Gold Nuggets","Rodeo Ribbons"};
    public static final String[] HOW={"Slay wild beasts (wolves, bears, spiders, rats, wasps, bulls). Champions pay 4.","Slay skeletons and wraiths (1 each) and dark mages (2). Champions pay 4.","Slay bandits, goblins, orcs, archers, warlords and guards. Bosses pay 3.","Finish jobs from settlement job boards (3 each) and unearth hoards (2).","Unearth treasure (6), slay champions (3) and wyverns (3).","Slay trolls, golems, wyverns and dark mages (2 each).","Finish jobs (2), unearth hoards (2) and slay anything (a ticket one time in four).","Slay champions (5) and bosses (2).","Slay spiders, rats and wasps. Champions pay 3 extra.","Slay guards, archers and orcs.","Slay bandits (2) and warlords (5). Bosses pay 2 extra.","Slay wraiths and dark mages (3 each).","Finish jobs (4) and unearth hoards (1).","Slay wyverns (6). Any boss pays 2.","Slay goblins (2), finish jobs (1) and a ticket on one kill in four.","Slay bulls (3), bears (2) and wolves (1)."};
    public static final String[] FLAVOR={"The moon is full and the beasts are bold. Bring back pelts for the furriers!","The graves are open tonight. Sweep the dust and the bones back where they came from.","Every lord is buying banners. Break a few warbands and collect their colours.","Bring in the sheaves! The fair pays well for honest work.","Word is a dragon's hoard is up for grabs. Dig fast, and fight what guards it.","Giants walk the hills. Their bones fetch a king's price.","The carnival is in town: wagers, prizes and a ticket for every deed.","The lists are open. Glory goes to whoever fells the mightiest.","The vermin are everywhere. Somebody has to thin them out.","The gate is under siege. Every bolt counts.","A fat ransom sits in a bandit chest. Go and take it.","The wraiths are restless and their gems glow cold.","The expo is open: seals for every honest delivery.","A wyvern has been seen over the ridge. Its fangs are worth a fortune.","Goblins hoard shiny things. Relieve them of the burden.","Fastest ribbon wins. Take on the bulls, bears and wolves of the plains."};
    public static final int[] RELIC={2,5,9,12,16,20,23,26,1,3,7,10,14,18,22,25};
    static final int[][] KT=new int[N][18]; static final int[] CH=new int[N],BS=new int[N],JB=new int[N],TR=new int[N],ANY=new int[N]; static final boolean[] CHANY=new boolean[N],BSANY=new boolean[N];
    static void k(int ev,int v,int... foes){ for(int f:foes) KT[ev][f]=v; }
    static { k(0,1,0,6,14,15,16,17); CH[0]=3; k(1,1,3,11); k(1,2,8); CH[1]=3; k(2,1,1,2,4,7,10,13); BS[2]=2; JB[3]=3; TR[3]=2; TR[4]=6; CH[4]=3; CHANY[4]=true; k(4,3,9); k(5,2,5,12,9,8); JB[6]=2; TR[6]=2; ANY[6]=1; CH[7]=5; BS[7]=2; CHANY[7]=true; BSANY[7]=true;
        k(8,1,14,15,16); CH[8]=3; k(9,1,13,7,4); k(10,2,1); k(10,5,10); BS[10]=2; k(11,3,11,8); JB[12]=4; TR[12]=1; k(13,6,9); BS[13]=2; BSANY[13]=true; k(14,2,2); JB[14]=1; ANY[14]=1; k(15,3,17); k(15,2,6); k(15,1,0); }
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
    public static int[] pick(long slot){ Random r=new Random(slot*2654435761L+17); int a=r.nextInt(N); int b=(a+1+r.nextInt(N-1))%N; int c=r.nextInt(N); while(c==a||c==b) c=r.nextInt(N); return new int[]{a,b,c}; }
    public int[] current(){ return pick(slot()); }
    public Rec rec(int ev){ for(Rec r:recs) if(r.ev==ev&&r.slot==slot()) return r; return null; }
    public int lv(){ return g.active!=null?Math.max(1,g.active.level):1; }
    /** Retire stale events (leftover tokens become gold) and open fresh ones. */
    public void sync(){ long s=slot(); int[] cur=pick(s);
        for(int i=recs.size()-1;i>=0;i--){ Rec r=recs.get(i); if(r.slot!=s){ recs.remove(i); int gold=r.tok*5*lv(); g.gold+=gold; g.say("EVENT OVER: "+NAME[r.ev]+" has ended."+(gold>0?" Your leftover "+r.tok+" "+TOKEN[r.ev]+" fetched "+gold+" gold.":"")); } }
        for(int e:cur) if(rec(e)==null){ Rec r=new Rec(); r.ev=e; r.slot=s; recs.add(r); g.say("LIMITED-TIME EVENT: "+NAME[e]+"! "+HOW[e]); } }
    public void tick(float dt){ if(g.active==null) return; acc+=dt; if(acc<1f) return; acc=0f; sync(); g.season.sync(); dailySync(); wbTick(); }
    void add(int ev,int n){ Rec r=rec(ev); if(r==null||n<=0) return; r.tok+=n; }
    public void onKill(Game.Unit t){ if(t==null) return; int f=t.beast?t.bc:t.fcls>=0?t.fcls:t.cls; if(f<0||f>=18) f=0; boolean ch=t.champ>0; daily(0,1); if(ch) daily(3,1); g.season.add(ch?10:t.boss?8:1); if(recs.isEmpty()) return;
        for(Rec r:recs){ int e=r.ev; int n=KT[e][f]; if(ch&&(n>0||CHANY[e])) n+=CH[e]; if(t.boss&&(n>0||BSANY[e])) n+=BS[e]; if(ANY[e]>0&&g.rng.nextInt(4)==0) n+=ANY[e]; add(e,n); } }
    public void onJob(){ daily(1,1); g.season.add(15); for(Rec r:recs) add(r.ev,JB[r.ev]+(r.ev==6?0:0)); }
    public void onTreasure(){ daily(2,1); g.season.add(30); for(Rec r:recs) add(r.ev,TR[r.ev]); }
    // ---- the world boss: one per slot, same place for everyone, spawns when you come near ----
    static final int[] WB_FOE={Defs.TROLL,Defs.GOLEM,Defs.WYVERN,Defs.WARLORD};
    public long wbDone=-1; public Game.Unit wb; long wbSlotCached=-1; World.Poi wbPoi;
    public World.Poi wbSpot(){ long s=slot(); if(wbSlotCached==s) return wbPoi; wbSlotCached=s; wbPoi=null; Random r=new Random(s*40503L+99); World.Poi any=null; for(int i=0;i<300;i++){ World.Poi q=g.world.poiOfRegion(r.nextInt(17)-8,r.nextInt(17)-8); if(q==null||q.id==null||q.name==null) continue; if(any==null) any=q; if(q.type==World.T_RUIN||q.type==World.T_FORT){ wbPoi=q; return q; } } wbPoi=any; return any; }
    public int wbFoe(){ return WB_FOE[(int)(slot()%WB_FOE.length)]; }
    public boolean wbOpen(){ return wbDone!=slot()&&wbSpot()!=null; }
    public String wbLine(){ if(g.active==null||!wbOpen()) return null; World.Poi q=wbSpot(); float dx=q.x-g.active.x,dz=q.z-g.active.z; return "World Boss: the "+Defs.FOE[wbFoe()].name+" near "+q.name+" - "+(int)Math.sqrt(dx*dx+dz*dz)+"m "+Treasure.dirName((float)Math.atan2(dz,dx)); }
    void wbTick(){ if(g.active==null) return; long s=slot();
        if(wb!=null&&wbDone!=s){ if(wb.dead){ boolean cur=wb.slotTag==s; wb=null; if(cur){ wbReward(); wbDone=s; return; } } if(!g.units.contains(wb)) wb=null; }
        if(wbDone==s) { wb=null; return; }
        if(wb!=null&&wb.slotTag!=s){ g.units.remove(wb); wb=null; }
        World.Poi q=wbSpot(); if(q==null||wb!=null) return; if(Math.hypot(g.active.x-q.x,g.active.z-q.z)>260f) return;
        int lv=Math.max(6,lv()+3); Game.Unit u=g.makeFoe(wbFoe(),lv,q.x+40f,q.z+40f); g.champs.promote(u,1+(int)(s%7)); u.maxhp*=3f; u.hp=u.maxhp; u.name=u.name+" (World Boss)"; u.slotTag=s; g.units.add(u); wb=u; g.say("WORLD BOSS: "+u.name+" stirs near "+q.name+"!"); }
    void wbReward(){ int lv=lv(); int gold=lv*400+500; g.gold+=gold; for(Rec r:recs) r.tok+=20; g.season.add(150); g.say("WORLD BOSS SLAIN! +"+gold+" gold and 20 tokens for every live event."); if(g.rng.nextFloat()<0.5f){ if(g.rollRelic(lv)==null) g.gold+=1000; } else g.potions+=3; g.chronicle("Slew the world boss "+Defs.FOE[wbFoe()].name+"."); if(g.active!=null) g.snd(Sfx.FANFARE,g.active.x,g.active.z); }
    // ---- daily challenges: three free tasks per real day, with a streak ----
    public static final int D_N=3; public static final String[] DK={"Slay %d foes","Finish %d job%s","Unearth %d hoard%s","Slay %d champion%s"};
    public long dDay=-1; public final int[] dKind=new int[D_N],dNeed=new int[D_N],dProg=new int[D_N]; public int dMask,streak; public long lastClear=-1;
    public long day(){ return now()/86400000L; }
    public void dailySync(){ long d=day(); if(d==dDay) return; if(dDay>=0&&lastClear!=dDay-1&&lastClear!=dDay) { } dDay=d; dMask=0; Random r=new Random(d*7919L+5); int lv=lv(); int[] kinds={0,1,2,3}; for(int i=0;i<D_N;i++){ int k=i==0?0:1+r.nextInt(3); if(i==2&&k==dKind[1]&&dDay>=0) k=(k%3)+1; dKind[i]=k; dProg[i]=0; dNeed[i]=k==0?12+lv/2+r.nextInt(8):k==1?1+r.nextInt(2):k==2?1:1+(lv>=10?r.nextInt(2):0); }
        if(lastClear>=0&&lastClear<d-1) streak=0; }
    public String dailyText(int i){ int n=dNeed[i]; return String.format(DK[dKind[i]],n,n==1?"":"s"); }
    public int dailyReward(){ return 80+lv()*30; }
    void daily(int kind,int n){ if(g.active==null) return; dailySync(); for(int i=0;i<D_N;i++) if(dKind[i]==kind&&(dMask&(1<<i))==0){ dProg[i]+=n; if(dProg[i]>=dNeed[i]){ dProg[i]=dNeed[i]; dMask|=1<<i; int gold=dailyReward(); g.gold+=gold; for(Rec r:recs) r.tok+=5; g.season.add(25); g.say("DAILY DONE: "+dailyText(i)+". +"+gold+" gold and 5 tokens for every live event."); if(dMask==(1<<D_N)-1) allDone(); } } }
    void allDone(){ if(lastClear==dDay) return; streak=(lastClear==dDay-1)?streak+1:1; lastClear=dDay; int bonus=streak*lv()*30; g.gold+=bonus; g.say("ALL DAILIES DONE! Streak "+streak+": +"+bonus+" gold."); if(streak%7==0){ if(g.rollRelic(lv())==null) g.gold+=1000; } }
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
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray a=new JSONArray(); for(Rec r:recs){ JSONObject q=new JSONObject(); q.put("e",r.ev); q.put("s",r.slot); q.put("t",r.tok); q.put("m",r.ms); JSONArray b=new JSONArray(); for(int v:r.bought) b.put(v); q.put("b",b); a.put(q); } o.put("r",a); o.put("dd",dDay); o.put("wd",wbDone); o.put("dm",dMask); o.put("st",streak); o.put("lc",lastClear); JSONArray dk=new JSONArray(),dn=new JSONArray(),dp=new JSONArray(); for(int i=0;i<D_N;i++){ dk.put(dKind[i]); dn.put(dNeed[i]); dp.put(dProg[i]); } o.put("dk",dk); o.put("dn",dn); o.put("dp",dp); }catch(Exception e){} return o; }
    public void load(JSONObject o){ recs.clear(); wbDone=-1; wb=null; wbSlotCached=-1; dDay=-1; dMask=0; streak=0; lastClear=-1; if(o==null) return; dDay=o.optLong("dd",-1); wbDone=o.optLong("wd",-1); dMask=o.optInt("dm"); streak=o.optInt("st"); lastClear=o.optLong("lc",-1); { JSONArray dk=o.optJSONArray("dk"),dn=o.optJSONArray("dn"),dp=o.optJSONArray("dp"); if(dk!=null&&dn!=null&&dp!=null&&dk.length()>=D_N&&dn.length()>=D_N&&dp.length()>=D_N) for(int i=0;i<D_N;i++){ dKind[i]=Math.max(0,Math.min(3,dk.optInt(i))); dNeed[i]=Math.max(1,dn.optInt(i,1)); dProg[i]=Math.max(0,dp.optInt(i)); } else dDay=-1; } JSONArray a=o.optJSONArray("r"); if(a==null) return; for(int i=0;i<a.length();i++){ JSONObject q=a.optJSONObject(i); if(q==null) continue; Rec r=new Rec(); r.ev=Math.max(0,Math.min(N-1,q.optInt("e"))); r.slot=q.optLong("s"); r.tok=Math.max(0,q.optInt("t")); r.ms=q.optInt("m"); JSONArray b=q.optJSONArray("b"); if(b!=null) for(int k=0;k<SHOP&&k<b.length();k++) r.bought[k]=b.optInt(k); recs.add(r); } }
}
