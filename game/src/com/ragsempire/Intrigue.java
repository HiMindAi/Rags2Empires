package com.ragsempire;
import java.util.*;
import org.json.*;

/** Spy network: informants in every realm, covert operations, and enemy spies in your own towns. */
public final class Intrigue {
    public static final int N_OPS=3,INTEL=0,STEAL=1,POISON=2;
    public static final String[] OP={"Gather Intel","Steal from the Treasury","Poison the Wells"};
    public static final String[] DESC={"Your agents map the realm's defences. For 5 minutes your conquests there are easier (-15% enemy strength). Needs 10 informants.",
        "Raid the treasury for gold. Success chance equals your informants. Failure burns agents and angers the realm. Needs 40 informants.",
        "Weaken the realm's lords (-0.25 power). Success chance is informants minus 15%. Failure is a diplomatic incident. Needs 60 informants."};
    public static final int[] NEED={10,40,60};
    final Game g; public final float[] net=new float[Defs.REALM.length]; public final float[] intel=new float[Defs.REALM.length]; public final float[] opCd=new float[Defs.REALM.length];
    float spyT=200f,decayT; public int caught,ops;
    public Intrigue(Game g){ this.g=g; }
    public int recruitCost(int r){ return (int)(120*(1f+net[r]/40f)); }
    public String recruitBlock(int r){ if(net[r]>=100f) return "Network is complete"; if(g.gold<recruitCost(r)) return "Need "+recruitCost(r)+" gold"; return null; }
    public boolean recruit(int r){ if(recruitBlock(r)!=null) return false; g.gold-=recruitCost(r); net[r]=Math.min(100f,net[r]+15f); g.say("Informants take root in "+Defs.REALM[r]+"."); return true; }
    public int opCost(int k){ return k==INTEL?100:k==STEAL?200:500; }
    public String opBlock(int r,int k){ if(r<0||r>=net.length||k<0||k>=N_OPS) return "?"; if(g.active==null) return "Not now"; if(g.stance[r]==Game.ST_VASSAL||g.stance[r]==Game.ST_ALLY) return "You do not spy on friends"; if(opCd[r]>0f) return "Agents lying low ("+(int)opCd[r]+"s)"; if(net[r]<NEED[k]) return "Need "+NEED[k]+" informants"; if(g.gold<opCost(k)) return "Need "+opCost(k)+" gold"; return null; }
    public boolean run(int r,int k){ if(opBlock(r,k)!=null) return false; g.initPowers(); g.gold-=opCost(k); opCd[r]=240f; ops++; String rn=Defs.REALM[r]; float roll=g.rng.nextFloat();
        if(k==INTEL){ intel[r]=300f; g.say("Your agents bring maps of "+rn+"'s defences."); return true; }
        boolean ok=k==STEAL?roll<net[r]/100f:roll<Math.max(0.05f,(net[r]-15f)/100f);
        if(ok){ if(k==STEAL){ int loot=(int)(250+g.lordPower[r]*150f+g.active.level*20f); g.gold+=loot; g.deed(-1.5f,"Robbed the treasury of "+rn); g.say("Your agents loot "+loot+" gold from "+rn+"."); } else { g.lordPower[r]=Math.max(0.3f,g.lordPower[r]-0.25f); g.deed(-2.5f,"Poisoned the wells of "+rn); g.say("Sickness spreads in "+rn+". Its lords weaken."); } }
        else { net[r]=Math.max(0f,net[r]-30f); g.rel[r]=Math.max(-100,g.rel[r]-20); g.justice.crime(r,k==STEAL?12f:20f,"Spies caught in "+rn); g.say("Your agents are caught in "+rn+"! The network is shattered."); }
        return true; }
    /** Combat-strength multiplier for conquests in a realm. */
    public float strengthMul(int r){ return r>=0&&r<intel.length&&intel[r]>0f?0.85f:1f; }
    public void tick(float dt){ for(int i=0;i<net.length;i++){ if(opCd[i]>0f) opCd[i]=Math.max(0f,opCd[i]-dt); if(intel[i]>0f) intel[i]=Math.max(0f,intel[i]-dt); }
        decayT+=dt; if(decayT>=60f){ decayT=0f; for(int i=0;i<net.length;i++) if(net[i]>0f) net[i]=Math.max(0f,net[i]-0.5f); }
        if(g.active==null||g.owned.isEmpty()) return; spyT-=dt; if(spyT>0f) return; spyT=180f+g.rng.nextFloat()*120f;
        ArrayList<Integer> foes=new ArrayList<>(); for(int r=0;r<net.length;r++) if(g.stance[r]==Game.ST_WAR) foes.add(r); if(foes.isEmpty()) return;
        ArrayList<String> ids=new ArrayList<>(g.owned.keySet()); Collections.sort(ids); String id=ids.get(g.rng.nextInt(ids.size())); Game.Own o=g.owned.get(id); World.Poi p=g.findPoi(id); if(o==null||p==null) return;
        int r=foes.get(g.rng.nextInt(foes.size())); float catchP=Math.min(0.85f,0.25f+0.1f*Math.min(3,o.barracks)+0.05f*Math.min(4,o.keep)+0.1f*net[r]/100f);
        if(g.rng.nextFloat()<catchP){ caught++; int bounty=60+g.rng.nextInt(80); g.gold+=bounty; g.say("A spy from "+Defs.REALM[r]+" is caught in "+p.name+"! (+"+bounty+" gold)"); }
        else { o.loy=Math.max(0f,o.loy-15f); g.say("Saboteurs from "+Defs.REALM[r]+" stir unrest in "+p.name+" (loyalty -15)."); } }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray a=new JSONArray(),b=new JSONArray(),c=new JSONArray(); for(int i=0;i<net.length;i++){ a.put((double)net[i]); b.put((double)intel[i]); c.put((double)opCd[i]); } o.put("net",a); o.put("int",b); o.put("cd",c); o.put("caught",caught); o.put("ops",ops); }catch(Exception e){} return o; }
    public void load(JSONObject o){ Arrays.fill(net,0f); Arrays.fill(intel,0f); Arrays.fill(opCd,0f); caught=0; ops=0; if(o==null) return; JSONArray a=o.optJSONArray("net"),b=o.optJSONArray("int"),c=o.optJSONArray("cd");
        for(int i=0;i<net.length;i++){ if(a!=null) net[i]=Math.max(0f,Math.min(100f,(float)a.optDouble(i,0))); if(b!=null) intel[i]=Math.max(0f,(float)b.optDouble(i,0)); if(c!=null) opCd[i]=Math.max(0f,(float)c.optDouble(i,0)); } caught=o.optInt("caught"); ops=o.optInt("ops"); }
}
