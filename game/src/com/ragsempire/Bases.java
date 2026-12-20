package com.ragsempire;
import java.util.*;
import org.json.*;

/** Churches (respawn points) and founded colonies (camps made from base ships). */
public final class Bases {
    public static final String[] CAMP_NAME={"Outpost","Trading Post","Raider Camp","Fort","Mission"};
    public static final String[] CAMP_DESC={"Settlers' stockade: food, timber and a little gold.","Market stalls on the beach: strong gold income.","Warriors' camp: trains guards, brings iron.","Earthworks and towers: stone, iron and a hard garrison.","A chapel and pilgrims: you wake here if you fall, and heroes heal."};
    static final int[] CAP_BASE={5,3,8,10,4};
    static final String[] PLACE={"Landfall","Driftwood","Saltmarsh","Gull's Rest","Beacon","Haven","Ironcoast","Dawnlanding","Windfall","Kestrel Point"};
    public static final int MAX_CAMPS=8;

    public static final class Camp { public int id,type,lv,teamId=-1; public float x,z,acc,trainT,raidT=420f,pillagedT,goldAcc; public String name; public float campHealT; }

    final Game g; public final HashSet<String> attuned=new HashSet<>(), churches=new HashSet<>(); public final ArrayList<Camp> camps=new ArrayList<>(); int campSeq=1; float chapelT; public String lastRespawn="";
    Bases(Game g){ this.g=g; }
    static float d2(float ax,float az,float bx,float bz){ return (ax-bx)*(ax-bx)+(az-bz)*(az-bz); }

    // ---- churches --------------------------------------------------------
    public boolean hasChapel(World.Poi p){ return p!=null&&(p.type==World.T_TOWN||p.type==World.T_VILLAGE); }
    public boolean hasChurch(World.Poi p){ return p!=null&&churches.contains(p.id)&&g.isOwned(p); }
    public int churchGold(World.Poi p){ return (int)(400*(1+p.level*0.12f)); }
    public int[] churchMat(){ return new int[]{0,60,80,0}; }
    public boolean canBuildChurch(World.Poi p){ return p!=null&&g.isOwned(p)&&hasChapel(p)&&!churches.contains(p.id)&&g.gold>=churchGold(p)&&g.canPay(churchMat()); }
    public boolean buildChurch(World.Poi p){ if(!canBuildChurch(p)) return false; g.gold-=churchGold(p); g.pay(churchMat()); churches.add(p.id); attuned.add(p.id); Game.Own o=g.owned.get(p.id); if(o!=null) o.loy=Math.min(100f,o.loy+20f); g.deed(0.5f,"Raised a church"); g.say(p.name+" raises a church. You will wake here if you fall."); g.fx(1,p.x,p.y,p.z,0,0,12f,2f,0xfff0b0); if(g.active!=null) g.snd(Sfx.FANFARE,g.active.x,g.active.z); return true; }
    public void tick(float dt){
        if(g.active==null) return; chapelT-=dt; if(chapelT<=0){ chapelT=0.6f; World.Poi p=g.world.nearestPoi(g.active.x,g.active.z,42f); if(p!=null&&hasChapel(p)&&!attuned.contains(p.id)&&!g.hostile.contains(p.id)){ attuned.add(p.id); g.say("You kneel at the chapel of "+p.name+". If you fall, you will wake here."); g.floatText(g.active.x,g.active.y+3.4f,g.active.z,"Chapel attuned",0xfff0b0); } }
        campsTick(dt); }
    /** nearest place you would wake: {x,z,nameIdx} via name in lastRespawn */
    public float[] respawnPoint(float x,float z){ float best=1e18f; float[] r=null; String nm=null;
        for(String id:attuned){ World.Poi p=g.findPoi(id); if(p==null||g.hostile.contains(id)) continue; float d=d2(p.x,p.z,x,z); if(churches.contains(id)&&g.isOwned(p)) d*=0.5f; if(d<best){ best=d; r=new float[]{p.x+3f,p.z+3f}; nm=(churches.contains(id)&&g.isOwned(p)?"the church of ":"the chapel of ")+p.name; } }
        for(Camp c:camps) if(c.type==4){ float d=d2(c.x,c.z,x,z)*0.5f; if(d<best){ best=d; r=new float[]{c.x+2f,c.z+2f}; nm="the "+c.name+" mission"; } }
        lastRespawn=nm==null?"":nm; return r; }

    // ---- camps ---------------------------------------------------------
    public Camp nearCamp(float x,float z,float r){ Camp b=null; float bd=r*r; for(Camp c:camps){ float d=d2(c.x,c.z,x,z); if(d<bd){ bd=d; b=c; } } return b; }
    public String deployBlock(Sea.Ship s){ Game.Unit a=g.active; if(s==null||Sea.BASE[s.type]<0||!g.sea.fleet.contains(s)) return "Not a base ship"; if(g.sea.sailing||g.sea.boarding!=null) return "Go ashore first"; if(a==null||a.down) return "Unavailable"; if(camps.size()>=MAX_CAMPS) return "Too many colonies"; if(d2(a.x,a.z,s.x,s.z)>70f*70f) return "Ship is too far"; if(!g.world.walkable(a.x,a.z)||g.world.terrainHeight(a.x,a.z)<0.1f) return "Needs dry land"; World.Poi p=g.world.nearestPoi(a.x,a.z,55f); if(p!=null) return "Too close to "+p.name; if(nearCamp(a.x,a.z,45f)!=null) return "Too close to another colony"; return null; }
    public Sea.Ship deployShip(){ Game.Unit a=g.active; Sea.Ship best=null; float bd=1e18f; for(Sea.Ship s:g.sea.fleet){ if(Sea.BASE[s.type]<0||!s.alive()) continue; float d=d2(a.x,a.z,s.x,s.z); if(d<bd){ bd=d; best=s; } } return best; }
    public Camp deploy(Sea.Ship s){ if(deployBlock(s)!=null) return null; Game.Unit a=g.active; Camp c=new Camp(); c.id=campSeq++; c.type=Sea.BASE[s.type]; c.lv=1; c.x=a.x; c.z=a.z; c.name=PLACE[g.rng.nextInt(PLACE.length)]+" "+CAMP_NAME[c.type]; camps.add(c);
        g.sea.crewAshore(s); g.sea.fleet.remove(s); g.sea.ships.remove(s); int n=Math.max(2,Math.min(CAP_BASE[c.type],s.crew/2)); Game.Team t=g.newTeam(c.name+" Guard"); t.x=c.x+3; t.z=c.z+3; t.order=Game.O_HOLD; int lv=Math.max(1,g.active.level/2+1); for(int i=0;i<n;i++) g.addToTeam(t,g.makeSoldier(c.type==3&&i%2==1?2:1,lv,t.x,t.z)); t.real=d2(t.x,t.z,a.x,a.z)<120f*120f; if(t.real) g.materialize(t); c.teamId=t.id;
        g.say("The "+s.name+" is unloaded and broken up: "+c.name+" is founded."); g.fx(1,c.x,g.world.height(c.x,c.z),c.z,0,0,10f,1.8f,0xffd040); g.snd(Sfx.FANFARE,c.x,c.z); g.deed(0.4f,"Founded a colony"); return c; }
    public Game.Team teamOf(Camp c){ if(c.teamId<0) return null; for(Game.Team t:g.teams) if(t.id==c.teamId) return t; return null; }
    public int garrison(Camp c){ Game.Team t=teamOf(c); if(t==null) return 0; int n=0; for(Game.Unit u:t.members) if(u.kind!=0&&!u.dead&&d2(u.x,u.z,c.x,c.z)<45f*45f||(u.kind!=0&&!u.dead&&!t.real&&d2(t.x,t.z,c.x,c.z)<45f*45f)) n++; return n; }
    public int cap(Camp c){ return CAP_BASE[c.type]+3*(c.lv-1); }
    public int upGold(Camp c){ return (int)(500*Math.pow(c.lv,1.8)); }
    public int[] upMat(Camp c){ return new int[]{0,120*c.lv,100*c.lv,0}; }
    public boolean canUpgrade(Camp c){ return c!=null&&c.lv<3&&g.gold>=upGold(c)&&g.canPay(upMat(c)); }
    public boolean upgrade(Camp c){ if(!canUpgrade(c)) return false; g.gold-=upGold(c); g.pay(upMat(c)); c.lv++; g.say(c.name+" grows to level "+c.lv+"."); return true; }
    public int guardCost(Camp c){ return 55+10*c.lv; }
    public boolean hireGuard(Camp c){ if(c==null||g.gold<guardCost(c)||garrison(c)>=cap(c)) return false; Game.Team t=teamOf(c); if(t==null){ t=g.newTeam(c.name+" Guard"); t.x=c.x+3; t.z=c.z+3; t.order=Game.O_HOLD; c.teamId=t.id; t.real=d2(t.x,t.z,g.active.x,g.active.z)<120f*120f; }
        g.gold-=guardCost(c); Game.Unit u=g.makeSoldier(c.type==3&&g.rng.nextBoolean()?2:1,Math.max(1,g.active.level/2+c.lv),c.x+2,c.z+2); g.addToTeam(t,u); if(t.real) g.addUnit(u); return true; }
    public boolean abandon(Camp c){ if(c==null||!camps.remove(c)) return false; Game.Team t=teamOf(c); if(t!=null&&t.order==Game.O_HOLD){ t.name="Disbanded guard"; } g.say(c.name+" is abandoned."); return true; }
    public float[] income(Camp c){ float m=1f+0.7f*(c.lv-1); float[] r=new float[5]; // gold, food, timber, stone, iron per minute
        switch(c.type){ case 0: r[0]=4; r[1]=8; r[2]=5; break; case 1: r[0]=30; r[3]=2; break; case 2: r[0]=10; r[4]=6; break; case 3: r[0]=6; r[3]=6; r[4]=3; break; default: r[0]=10; r[1]=3; }
        for(int i=0;i<5;i++) r[i]*=m; return r; }
    public String incomeText(Camp c){ float[] r=income(c); StringBuilder b=new StringBuilder(); String[] nm={"gold","food","timber","stone","iron"}; for(int i=0;i<5;i++) if(r[i]>0) b.append("+").append((int)r[i]).append(' ').append(nm[i]).append("  "); return b.toString().trim(); }
    public float defenseOf(Camp c){ return garrison(c)*18f*(1f+0.3f*c.lv)+(c.type==3?120f:0f)+20f*c.lv; }
    void campsTick(float dt){ for(int i=camps.size()-1;i>=0;i--){ Camp c=camps.get(i);
            if(c.pillagedT>0) c.pillagedT-=dt; else { float[] in=income(c); c.acc+=dt/60f; if(c.acc>=0.1f){ float k=c.acc; c.acc=0f; c.goldAcc+=in[0]*k; int gi=(int)c.goldAcc; if(gi>0){ g.gold+=gi; c.goldAcc-=gi; } float[] m=new float[]{in[1]*k,in[2]*k,in[3]*k,in[4]*k}; g.giveMat(m); } }
            if(c.type==2&&c.pillagedT<=0){ c.trainT+=dt; if(c.trainT>=100f){ c.trainT=0; if(garrison(c)<cap(c)){ Game.Team t=teamOf(c); if(t!=null){ Game.Unit u=g.makeSoldier(1,Math.max(1,g.active.level/2+c.lv),c.x+2,c.z+2); g.addToTeam(t,u); if(t.real) g.addUnit(u); } } } }
            if(c.type==4){ c.campHealT-=dt; if(c.campHealT<=0){ c.campHealT=1f; for(Game.Unit h:g.roster) if(!h.dead&&!h.down&&d2(h.x,h.z,c.x,c.z)<12f*12f&&h.hp<h.maxhp) h.hp=Math.min(h.maxhp,h.hp+h.maxhp*0.03f); } }
            // abstract raids while you are away
            c.raidT-=dt; if(c.raidT<=0){ c.raidT=360f+g.rng.nextFloat()*240f; if(g.active==null||d2(g.active.x,g.active.z,c.x,c.z)>90f*90f) raid(c); else c.raidT=60f; }
        } }
    void raid(Camp c){ float str=(70f+22f*g.active.level)*(0.6f+g.rng.nextFloat()*0.8f); float def=defenseOf(c);
        if(def>=str){ g.say(c.name+" repelled a raid."); return; }
        Game.Team t=teamOf(c); int lost=0; if(t!=null) for(Game.Unit u:new ArrayList<>(t.members)){ if(u.kind==0||u.dead) continue; u.dead=true; t.members.remove(u); g.removeUnit(u); lost++; }
        if(def<str*0.45f&&lost==0){ camps.remove(c); g.say("RAIDERS HAVE BURNED "+c.name.toUpperCase()+" TO THE GROUND."); return; }
        c.pillagedT=300f; g.say(c.name+" was pillaged by raiders ("+lost+" guards lost). Its income halts for a while."); }
    public void restAtCamp(Camp c){ for(Game.Unit h:g.roster){ h.hp=h.maxhp; h.down=false; h.dead=false; h.sk1=h.sk2=0; } g.say("You rest at "+c.name+". Heroes restored."); }

    // ---- persistence ----------------------------------------------------
    public JSONObject save() throws JSONException { JSONObject o=new JSONObject(); o.put("at",new JSONArray(attuned)); o.put("ch",new JSONArray(churches)); o.put("seq",campSeq);
        JSONArray ca=new JSONArray(); for(Camp c:camps){ JSONObject j=new JSONObject(); j.put("id",c.id); j.put("t",c.type); j.put("lv",c.lv); j.put("x",(double)c.x); j.put("z",(double)c.z); j.put("n",c.name); j.put("tm",c.teamId); j.put("pl",(double)c.pillagedT); ca.put(j); } o.put("camps",ca); return o; }
    public void load(JSONObject o){ if(o==null) return; try{ JSONArray a=o.optJSONArray("at"); if(a!=null) for(int i=0;i<a.length();i++) attuned.add(a.getString(i)); a=o.optJSONArray("ch"); if(a!=null) for(int i=0;i<a.length();i++) churches.add(a.getString(i)); campSeq=o.optInt("seq",1);
            a=o.optJSONArray("camps"); if(a!=null) for(int i=0;i<a.length();i++){ JSONObject j=a.getJSONObject(i); Camp c=new Camp(); c.id=j.getInt("id"); c.type=j.getInt("t"); c.lv=j.getInt("lv"); c.x=(float)j.getDouble("x"); c.z=(float)j.getDouble("z"); c.name=j.getString("n"); c.teamId=-1; c.pillagedT=(float)j.optDouble("pl",0); camps.add(c);
                int n=Math.max(2,CAP_BASE[c.type]/2+c.lv); Game.Team t=g.newTeam(c.name+" Guard"); t.x=c.x+3; t.z=c.z+3; t.order=Game.O_HOLD; for(int k=0;k<n;k++) g.addToTeam(t,g.makeSoldier(c.type==3&&k%2==1?2:1,Math.max(1,c.lv+2),t.x,t.z)); t.real=false; c.teamId=t.id; }
        } catch(JSONException e){} }
}
