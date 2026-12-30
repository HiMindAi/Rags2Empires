package com.ragsempire;
import org.json.*;
import java.util.*;

/** Scouting expeditions that run in real time: hire a party, name one of your heroes as its leader, come back later for the haul. */
public final class Expeditions {
    public static final int N=5,MAX=3;
    public static final String[] NAME={"Forage the Greenwood","Prospect the Hills","Trade Caravan to the Coast","Raid a Bandit Hideout","Explore the Ancient Ruins"};
    public static final String[] BLURB={"Food and timber for the larders.","Stone and iron from the high seams.","Carry goods to the coast and sell them dear.","Steal back what the bandits stole. Gold, and maybe gear.","Crumbling halls: maps, gear, and the odd relic."};
    public static final int[] MINUTES={5,15,30,60,120},COST={40,120,250,500,1000};
    public static final float[] BASE={0.90f,0.82f,0.78f,0.65f,0.55f};
    public static final class Exp { public int dest; public long start; public String leader; public boolean win; }
    final Game g; public final ArrayList<Exp> list=new ArrayList<>(); public int done,failed;
    public Expeditions(Game g){ this.g=g; }
    public long now(){ return g.live.now(); }
    public long endsAt(Exp e){ return e.start+MINUTES[e.dest]*60000L; }
    public long msLeft(Exp e){ return Math.max(0L,endsAt(e)-now()); }
    public boolean ready(Exp e){ return now()>=endsAt(e); }
    public boolean leading(String name){ for(Exp e:list) if(e.leader.equals(name)) return true; return false; }
    public ArrayList<Game.Unit> eligible(){ ArrayList<Game.Unit> out=new ArrayList<>(); for(Game.Unit u:g.roster) if(u!=null&&u.kind==0&&u!=g.active&&!u.dead&&!leading(u.name)) out.add(u); return out; }
    public Game.Unit hero(String name){ for(Game.Unit u:g.roster) if(u!=null&&u.kind==0&&name.equals(u.name)) return u; return null; }
    public float chance(int dest,Game.Unit leader){ float c=BASE[dest]+0.015f*(leader==null?0:leader.level); return Math.max(0.25f,Math.min(0.95f,c)); }
    public String block(int dest,Game.Unit leader){ if(dest<0||dest>=N) return "Unknown"; if(list.size()>=MAX) return "All "+MAX+" parties are already out"; if(leader==null||leading(leader.name)||leader==g.active) return "Choose an available hero to lead"; if(g.gold<COST[dest]) return "You need "+COST[dest]+" gold"; return null; }
    public boolean send(int dest,Game.Unit leader){ if(block(dest,leader)!=null) return false; g.gold-=COST[dest]; Exp e=new Exp(); e.dest=dest; e.start=now(); e.leader=leader.name; e.win=g.rng.nextFloat()<chance(dest,leader); list.add(e); g.say("EXPEDITION: "+leader.name+" leads a party to "+NAME[dest].toLowerCase()+" ("+MINUTES[dest]+" min)."); return true; }
    public int readyCount(){ int n=0; for(Exp e:list) if(ready(e)) n++; return n; }
    float annAcc; java.util.HashSet<Exp> told=new java.util.HashSet<>();
    public void tick(float dt){ if(list.isEmpty()||g.active==null) return; annAcc+=dt; if(annAcc<2f) return; annAcc=0f; for(Exp e:list) if(ready(e)&&told.add(e)) g.say("EXPEDITION RETURNED: "+NAME[e.dest]+" ("+e.leader+"). Collect it from the Expeditions screen."); }
    public boolean collect(int i){ if(i<0||i>=list.size()) return false; Exp e=list.get(i); if(!ready(e)) return false; list.remove(i); told.remove(e); Game.Unit ld=hero(e.leader); int lv=Math.max(1,ld!=null?ld.level:g.active.level); int d=e.dest;
        if(!e.win){ failed++; int back=COST[d]*3/10; g.gold+=back; g.say("EXPEDITION FAILED: "+NAME[d]+". The party limps home with "+back+" gold."); if(ld!=null) g.gainXp(ld,4L*lv); return true; }
        done++; String msg=NAME[d]+" succeeded! ";
        switch(d){
            case 0: { float[] m={60+lv*3,50+lv*3,0,0}; g.giveMat(m); msg+="+"+(int)m[0]+" food, +"+(int)m[1]+" timber."; break; }
            case 1: { float[] m={0,0,50+lv*3,25+lv*2}; g.giveMat(m); msg+="+"+(int)m[2]+" stone, +"+(int)m[3]+" iron."; break; }
            case 2: { int gold=(int)(COST[d]*(1.7f+g.rng.nextFloat()*0.9f))+lv*20; g.gold+=gold; msg+="+"+gold+" gold."; break; }
            case 3: { int gold=(int)(COST[d]*(1.4f+g.rng.nextFloat()*0.8f))+lv*40; g.gold+=gold; msg+="+"+gold+" gold."; if(g.rng.nextFloat()<0.5f){ Item it=Item.gen(g.rng,lv+2,g.rng.nextInt(5),1+g.rng.nextInt(3)); g.giveItem(it); msg+=" Recovered "+it.name+"."; } break; }
            default: { int gold=(int)(COST[d]*(0.6f+g.rng.nextFloat()*0.6f))+lv*60; g.gold+=gold; msg+="+"+gold+" gold."; Item it=Item.gen(g.rng,lv+4,g.rng.nextInt(5),2+g.rng.nextInt(3)); g.giveItem(it); msg+=" Found "+it.name+"."; if(g.rng.nextFloat()<0.35f) g.treasure.give("found in the ruins"); if(g.rng.nextFloat()<0.12f) g.rollRelic(lv); break; } }
        g.say(msg); if(ld!=null) g.gainXp(ld,12L*lv+COST[d]/10); g.live.onJob(); return true; }
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray a=new JSONArray(); for(Exp e:list){ JSONObject q=new JSONObject(); q.put("d",e.dest); q.put("s",e.start); q.put("l",e.leader); q.put("w",e.win); a.put(q); } o.put("l",a); o.put("n",done); o.put("f",failed); }catch(Exception x){} return o; }
    public void load(JSONObject o){ list.clear(); told.clear(); done=failed=0; if(o==null) return; done=o.optInt("n"); failed=o.optInt("f"); JSONArray a=o.optJSONArray("l"); if(a==null) return; for(int i=0;i<a.length()&&i<MAX;i++){ JSONObject q=a.optJSONObject(i); if(q==null) continue; Exp e=new Exp(); e.dest=Math.max(0,Math.min(N-1,q.optInt("d"))); e.start=q.optLong("s"); e.leader=q.optString("l",""); e.win=q.optBoolean("w"); list.add(e); } }
}
