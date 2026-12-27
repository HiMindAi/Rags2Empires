package com.ragsempire;
import java.util.*;
import org.json.*;

/** Crime and notoriety: every realm remembers what you did there. Heat rises with crimes, fades slowly, and brings bounty hunters. */
public final class Justice {
    final Game g; public final float[] heat=new float[Defs.REALM.length]; final HashMap<String,Float> cool=new HashMap<>(); float decayT,hunterT=30f,guardT=10f; int cur; float curHeat;
    public Justice(Game g){ this.g=g; }
    public static String level(float h){ return h>=90f?"Outlaw":h>=60f?"Wanted":h>=30f?"Suspect":h>=8f?"Watched":"Clean"; }
    public static int levelIdx(float h){ return h>=90f?4:h>=60f?3:h>=30f?2:h>=8f?1:0; }
    public static final int[] LEVEL_COLOR={0xc8c8c8,0xe0d080,0xe0a040,0xe06040,0xff3030};
    public String tag(){ int l=levelIdx(curHeat); return l>=2?" · "+level(curHeat).toUpperCase():""; }
    public float priceAdd(){ return (curHeat>=60f?0.20f:curHeat>=30f?0.10f:0f)+g.necro.dread(); }
    public String realmName(int r){ return Defs.REALM[Math.max(0,Math.min(Defs.REALM.length-1,r))]; }
    /** a crime was witnessed in this realm */
    public void crime(int realm,float sev,String why){ if(realm<0||realm>=heat.length) return; int before=levelIdx(heat[realm]); heat[realm]=Math.min(100f,heat[realm]+sev); g.faith.onCrime(sev); g.deed(-sev*0.1f,why); int after=levelIdx(heat[realm]); if(after>before) g.say(realmName(realm)+" now considers you "+level(heat[realm]).toLowerCase()+"."); }
    // ---------- pickpocketing ----------
    public float pickChance(Game.Unit u){ float c=0.38f+0.04f*(u.sk[Trees.S_LIGHT]+u.sk[Trees.S_CUT]); if(u.cls==4||u.cls==18||u.cls==15) c+=0.12f; if(g.creed.ed[10]) c+=0.08f; if(g.weather!=null) c*=1f+(1f-g.weather.detectMul())*0.5f; c*=1f+Math.max(0f,-g.folk.legacy.sum("detect")); return Math.max(0.12f,Math.min(0.92f,c)); }
    public String pickBlock(Folk.Npc n){ Float t=cool.get(n.id); if(t!=null&&t>g.playTime) return "They are watching you ("+(int)(t-g.playTime)+"s)"; if(g.active==null||g.active.down) return "Not now"; return null; }
    public boolean pickpocket(Folk.Npc n,World.Poi p){ if(pickBlock(n)!=null||p==null) return false; int r=g.world.realmAt(p.x,p.z); cool.put(n.id,g.playTime+900f);
        if(g.rng.nextFloat()<pickChance(g.active)){ int take=12+8*Math.max(1,p.level)+g.rng.nextInt(20); g.gold+=take; heat[r]=Math.min(100f,heat[r]+4f); g.faith.onCrime(8f); g.deed(-1.2f,"Picked a pocket in "+p.name); g.say("Light fingers: you lift "+take+" gold from "+n.name+"."); g.addXpPublic(g.active,10+3L*g.active.level); return true; }
        crime(r,20f,"Caught stealing in "+p.name); g.say(n.name+" shouts for the watch!"); return false; }
    // ---------- paying it off ----------
    public int fineCost(int r){ return (int)(heat[r]*6f*(1f+g.active.level/5f)); }
    public int bribeCost(int r){ return (int)(heat[r]*4f*(1f+g.active.level/5f)); }
    public boolean payFine(int r){ if(heat[r]<1f||g.gold<fineCost(r)) return false; g.gold-=fineCost(r); heat[r]=0f; g.say("You pay the court. "+realmName(r)+" forgives you."); return true; }
    public boolean bribe(int r){ if(heat[r]<1f||g.gold<bribeCost(r)) return false; g.gold-=bribeCost(r); heat[r]*=0.4f; g.deed(-1f,"Bribed an official in "+realmName(r)); return true; }
    // ---------- tick ----------
    public void tick(float dt){ if(g.active==null) return; cur=g.world.realmAt(g.active.x,g.active.z); curHeat=heat[cur];
        decayT+=dt; if(decayT>=30f){ decayT=0f; float k=0.5f*(1f+g.creed.sum("forgive")); for(int i=0;i<heat.length;i++) if(heat[i]>0f) heat[i]=Math.max(0f,heat[i]-k); }
        guardT-=dt; if(curHeat>=60f&&guardT<=0f){ guardT=40f; World.Poi tp=g.world.nearestPoi(g.active.x,g.active.z,30f); if(tp!=null&&(tp.type==World.T_TOWN||tp.type==World.T_VILLAGE)&&!g.owned.containsKey(tp.id)){ int alive=0; for(Game.Unit u:g.units) if(!u.dead&&u.kind==2&&"Town Guard".equals(u.name)) alive++; if(alive<4){ for(int i=0;i<2;i++){ float a2=g.rng.nextFloat()*6.28f; Game.Unit gu=g.makeFoe(Defs.GUARD_UNIT,Math.max(2,g.active.level),tp.x+(float)Math.cos(a2)*6f,tp.z+(float)Math.sin(a2)*6f); gu.name="Town Guard"; gu.target=g.active; g.addUnit(gu); } g.say("The guards of "+tp.name+" move to seize you!"); g.snd(Sfx.HORN,g.active.x,g.active.z); } } }
        if(curHeat>=60f){ hunterT-=dt; if(hunterT<=0f){ hunterT=75f; int alive=0; for(Game.Unit u:g.units) if(!u.dead&&u.kind==2&&"Bounty Hunter".equals(u.name)) alive++; if(alive<4){ int n=curHeat>=90f?3:2; for(int i=0;i<n;i++){ float a=g.rng.nextFloat()*6.28f; float x=g.active.x+(float)Math.cos(a)*38f,z=g.active.z+(float)Math.sin(a)*38f; Game.Unit h=g.makeFoe(Defs.BANDIT,Math.max(3,g.active.level),x,z); h.name="Bounty Hunter"; g.addUnit(h); } g.say("Bounty hunters from "+realmName(cur)+" have tracked you down!"); if(g.active!=null) g.snd(Sfx.HORN,g.active.x,g.active.z); } } } else hunterT=Math.max(hunterT,30f); }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray a=new JSONArray(); for(float h:heat) a.put((double)h); o.put("h",a); JSONObject cj=new JSONObject(); for(Map.Entry<String,Float> m:cool.entrySet()) if(m.getValue()>g.playTime) cj.put(m.getKey(),(double)m.getValue()); o.put("c",cj); }catch(Exception e){} return o; }
    public void load(JSONObject o){ Arrays.fill(heat,0f); cool.clear(); if(o==null) return; JSONArray a=o.optJSONArray("h"); if(a!=null) for(int i=0;i<heat.length&&i<a.length();i++) heat[i]=(float)a.optDouble(i,0); JSONObject cj=o.optJSONObject("c"); if(cj!=null) for(Iterator<String> it=cj.keys();it.hasNext();){ String k=it.next(); cool.put(k,(float)cj.optDouble(k,0)); } }
}
