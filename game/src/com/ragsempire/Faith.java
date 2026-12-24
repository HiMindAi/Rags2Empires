package com.ragsempire;
import java.util.*;
import org.json.*;

/** Patron gods: follow one, earn favor by living by its creed, and receive lasting boons. */
public final class Faith {
    // id|name|epithet|creed|boon tier1|boon tier2|boon tier3 (key:val lists, cumulative)
    public static final String[] GOD={
        "Solara|Solara|the Dawn-Mother|Loves mercy and kindness. Is angered by cruelty. Blesses healing and wards against the dead.|regen:0.002|undead:-0.15|regen:0.004,taken:-0.04",
        "Karnor|Karnor|the Iron Father|Loves battle: kills earn favor, bosses earn much more. Scorns oathbreakers.|dealt:0.03|dealt:0.03|dealt:0.03,troop:-0.10",
        "Veyra|Veyra|the Veiled Lady|Loves stealth and light fingers. Favours sneak attacks and daring thefts.|detect:-0.06|detect:-0.06,price:-0.04|detect:-0.06,gpk:0.3",
        "Thessa|Thessa|the Harvest-Giver|Loves generosity. Kindness and donations earn favor. Blesses coffers and contentment.|income:0.04|income:0.04|income:0.04,loy:0.03",
        "Orun|Orun|the Storm-Lord|Loves the sea: every ship sunk is a hymn. Blesses sailors and shields against storm and cold.|sea:0.06|sea:0.06,chill:-0.20|sea:0.06,dealt:0.04"};
    static final String[][] G=new String[GOD.length][]; static{ for(int i=0;i<GOD.length;i++) G[i]=GOD[i].split("\\|"); }
    public static final String[] TIER={"Seeker","Devout","Zealot","Champion"};
    public int god=-1; public float favor,blessT,prayCd; final Game g; float decayT; boolean sinking;
    public Faith(Game g){ this.g=g; }
    public static int tier(float f){ return f>=80f?3:f>=50f?2:f>=20f?1:0; }
    public int myTier(){ return god<0?0:tier(favor); }
    public int followCost(){ return god<0?0:500*(1+g.active.level/5); }
    public String followBlock(int id){ if(id==god) return "Already your patron"; if(god>=0&&g.gold<followCost()) return "Forsaking costs "+followCost()+" gold"; return null; }
    public boolean follow(int id){ if(followBlock(id)!=null) return false; if(god>=0){ g.gold-=followCost(); favor*=0.25f; g.say("You forsake "+G[god][1]+" for "+G[id][1]+"."); } else g.say("You kneel before "+G[id][1]+" "+G[id][2]+"."); god=id; favor=Math.max(favor,5f); blessT=0f; return true; }
    public void forsake(){ if(god<0) return; g.say("You turn from "+G[god][1]+"."); god=-1; favor=0f; blessT=0f; }
    public int donateCost(){ return 100*(1+g.active.level/5); }
    public boolean donate(){ if(god<0||g.gold<donateCost()||favor>=100f) return false; g.gold-=donateCost(); gain(god==3?7f:4f); g.say(G[god][1]+" accepts your offering."); return true; }
    public String prayBlock(){ if(god<0) return "Choose a patron first"; if(prayCd>0f) return "Your prayers are answered in "+(int)prayCd+"s"; int c=prayCost(); if(g.gold<c) return "Need "+c+" gold"; return null; }
    public int prayCost(){ return 60+20*g.active.level; }
    public boolean pray(){ if(prayBlock()!=null) return false; g.gold-=prayCost(); gain(3f); blessT=300f; prayCd=900f; g.say(G[god][1]+" blesses you: your boons are 50% stronger for five minutes."); if(g.active!=null) g.snd(Sfx.FANFARE,g.active.x,g.active.z); return true; }
    void gain(float d){ if(god<0) return; int b=tier(favor); favor=Math.max(0f,Math.min(100f,favor+d)); int a=tier(favor); if(a>b) g.say(G[god][1]+" is pleased: you are now "+TIER[a]+"."); else if(a<b) g.say(G[god][1]+" is displeased: you fall to "+TIER[a]+"."); }
    // ---- events ----
    public void onDeed(float app){ if(god<0) return; if(god==0){ gain(app>0?0.8f*app:1.2f*app); } else if(god==3){ if(app>0) gain(0.5f*app); } else if(god==1&&app<=-8f&&app>-20f){ } }
    public void onKill(Game.Unit killer,Game.Unit t){ if(god!=1||t==null||t.kind!=2||killer==null||killer.kind==2||t.prey()) return; gain(t.boss?1.5f:0.15f); }
    public void onSneak(){ if(god==2) gain(0.5f); }
    public void onCrime(float sev){ if(god==2) gain(sev*0.15f); }
    public void onShip(){ if(god==4) gain(1f); }
    public void onOathbreak(){ if(god==1) gain(-6f); }
    public float sum(String key){ if(god<0) return 0f; int t=myTier(); float s=0f; for(int i=0;i<t;i++) s+=Creed.part(G[god][4+i],key); if(blessT>0f) s*=1.5f; return s; }
    public void tick(float dt){ if(blessT>0f) blessT-=dt; if(prayCd>0f) prayCd-=dt; if(god<0) return; decayT+=dt; if(decayT>=60f){ decayT=0f; favor=Math.max(0f,favor-0.1f); } }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ o.put("g",god); o.put("f",(double)favor); o.put("b",(double)blessT); o.put("p",(double)prayCd); }catch(Exception e){} return o; }
    public void load(JSONObject o){ god=-1; favor=blessT=prayCd=0f; if(o==null) return; god=o.optInt("g",-1); if(god>=G.length) god=-1; favor=(float)o.optDouble("f",0); blessT=(float)o.optDouble("b",0); prayCd=(float)o.optDouble("p",0); g.folk.legacy.lastN=-1; }
}
