package com.ragsempire;
import java.util.*;
import org.json.*;

/** Town events in settlements you own: festivals, plagues, harvests and fires. */
public final class Events {
    public static final int FESTIVAL=0,PLAGUE=1;
    public static final class Ev { public int type; public float t,maxT; public boolean aided; }
    final Game g; public final HashMap<String,Ev> act=new HashMap<>(); float rollT; public final HashMap<String,Float> cool=new HashMap<>();
    public Events(Game g){ this.g=g; }
    public static String name(int t){ return t==FESTIVAL?"Festival":"Plague"; }
    public Ev of(String id){ return act.get(id); }
    public float incomeMul(String id){ Ev e=act.get(id); if(e==null) return 1f; if(e.type==FESTIVAL) return e.aided?1.4f:1.2f; return e.aided?0.9f:(0.72f+(mitigated(id)?0.14f:0f)); }
    boolean mitigated(String id){ Game.Own o=g.owned.get(id); return (o!=null&&o.sanctum>0)||(g.faith.god==0&&g.faith.myTier()>=1); }
    public int aidCost(String id){ World.Poi p=g.findPoi(id); return 80+25*(p==null?1:p.level+1)+10*g.active.level; }
    public String aidBlock(String id){ Ev e=act.get(id); if(e==null) return "No event"; if(e.aided) return "Already done"; if(g.gold<aidCost(id)) return "Need "+aidCost(id)+" gold"; return null; }
    public boolean aid(String id){ if(aidBlock(id)!=null) return false; Ev e=act.get(id); World.Poi p=g.findPoi(id); g.gold-=aidCost(id); e.aided=true; Game.Own o=g.owned.get(id);
        if(e.type==FESTIVAL){ g.deed(1.5f,"Funded the feast in "+(p==null?"town":p.name)); if(o!=null) o.loy=Math.min(100f,o.loy+6f); g.say("The feast is the talk of "+(p==null?"the town":p.name)+"."); }
        else { g.deed(2.5f,"Paid healers in "+(p==null?"town":p.name)); e.t=Math.min(e.t,60f); g.say("Healers tend the sick."); }
        g.snd(Sfx.COIN,g.active.x,g.active.z); return true; }
    public void start(String id,int type){ if(act.containsKey(id)) return; Ev e=new Ev(); e.type=type; e.maxT=e.t=type==FESTIVAL?240f:360f; act.put(id,e); World.Poi p=g.findPoi(id); String n=p==null?"A settlement":p.name;
        g.say(type==FESTIVAL?n+" holds a festival. Trade is brisk.":"Plague breaks out in "+n+"! Income falls and the people lose heart."); }
    public void rollOne(String id,Game.Own o){ if(act.containsKey(id)) return; Float c=cool.get(id); if(c!=null&&c>0f) return; World.Poi p=g.findPoi(id); if(p==null) return; float r=g.rng.nextFloat();
        float pPlague=0.10f+(o.homes>0?0.06f:0f)-(o.sanctum>0?0.07f:0f)-(g.faith.god==0?0.03f:0f); pPlague=Math.max(0.02f,pPlague);
        float pFest=0.14f+(o.market>0?0.06f:0f)+(o.loy>70f?0.06f:0f)+(g.faith.god==3?0.04f:0f); float pHarv=0.12f; float pFire=o.keep>0?0.02f:0.07f;
        if(r<pPlague){ start(id,PLAGUE); cool.put(id,1500f); } else if(r<pPlague+pFest){ start(id,FESTIVAL); cool.put(id,1200f); }
        else if(r<pPlague+pFest+pHarv){ int gold=(int)(g.incomeOf(p,o)*40f*(g.faith.god==3?1.5f:1f)); g.gold+=gold; g.say("A bountiful harvest in "+p.name+": +"+gold+" gold."); cool.put(id,900f); }
        else if(r<pPlague+pFest+pHarv+pFire){ int lost=(int)Math.min(g.gold*0.03f,300f); g.gold-=lost; o.loy=Math.max(0f,o.loy-4f); g.say("Fire in "+p.name+" destroys stores worth "+lost+" gold."+(o.keep>0?"":" A keep would have helped.")); cool.put(id,1200f); } }
    public void tick(float dt){ if(g.active==null||g.owned.isEmpty()) return;
        for(Iterator<Map.Entry<String,Ev>> it=act.entrySet().iterator();it.hasNext();){ Map.Entry<String,Ev> m=it.next(); Ev e=m.getValue(); Game.Own o=g.owned.get(m.getKey()); if(o==null){ it.remove(); continue; } e.t-=dt;
            if(e.type==FESTIVAL) o.loy=Math.min(100f,o.loy+0.012f*dt); else o.loy=Math.max(0f,o.loy-(e.aided?0.005f:mitigated(m.getKey())?0.02f:0.04f)*dt);
            if(e.t<=0f){ World.Poi p=g.findPoi(m.getKey()); g.say((e.type==FESTIVAL?"The festival in ":"The plague in ")+(p==null?"town":p.name)+" has ended."); it.remove(); } }
        for(String k:new ArrayList<>(cool.keySet())){ float v=cool.get(k)-dt; if(v<=0f) cool.remove(k); else cool.put(k,v); }
        rollT+=dt; if(rollT<45f) return; rollT=0f; ArrayList<String> ids=new ArrayList<>(g.owned.keySet()); if(ids.isEmpty()) return; String id=ids.get(g.rng.nextInt(ids.size())); if(g.rng.nextFloat()<0.5f) rollOne(id,g.owned.get(id)); }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ for(Map.Entry<String,Ev> m:act.entrySet()){ Ev e=m.getValue(); o.put(m.getKey(),new JSONArray(new double[]{e.type,e.t,e.maxT,e.aided?1:0})); } JSONObject cj=new JSONObject(); for(Map.Entry<String,Float> m:cool.entrySet()) cj.put(m.getKey(),(double)m.getValue()); o.put("_cool",cj); }catch(Exception ex){} return o; }
    public void load(JSONObject o){ act.clear(); cool.clear(); if(o==null) return; JSONObject cj=o.optJSONObject("_cool"); if(cj!=null) for(Iterator<String> it=cj.keys();it.hasNext();){ String k=it.next(); float v=(float)cj.optDouble(k,0); if(v>0f) cool.put(k,v); } for(Iterator<String> it=o.keys();it.hasNext();){ String k=it.next(); JSONArray a=o.optJSONArray(k); if(a==null) continue; Ev e=new Ev(); e.type=a.optInt(0); e.t=(float)a.optDouble(1); e.maxT=(float)a.optDouble(2); e.aided=a.optInt(3)==1; act.put(k,e); } }
}
