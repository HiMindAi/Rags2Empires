package com.ragsempire;
import java.util.*;
import org.json.*;

/** Treasure maps: found in loot and adventures, each marks a spot in the wilds. Walk there, dig, beat the guardians, claim the hoard. */
public final class Treasure {
    public static final int MAX=3;
    public static final class Map { public float x,z; public int lv; public int state; public String clue; public final ArrayList<Game.Unit> guards=new ArrayList<>(); }
    final Game g; public final ArrayList<Map> maps=new ArrayList<>(); public int dug; float pulse;
    public Treasure(Game g){ this.g=g; }
    /** A new map to somewhere 250-700 paces away. Returns false if the pack is full or no site could be found. */
    public boolean give(String why){ if(g.active==null||maps.size()>=g.destiny.mapCap()) return false;
        for(int i=0;i<40;i++){ float a=g.rng.nextFloat()*6.2832f,d=250f+g.rng.nextFloat()*450f; float x=g.active.x+(float)Math.cos(a)*d,z=g.active.z+(float)Math.sin(a)*d;
            if(!g.world.walkable(x,z)||g.world.nearestPoi(x,z,60)!=null) continue; Map m=new Map(); m.x=x; m.z=z; m.lv=Math.max(1,g.active.level+g.rng.nextInt(3)); maps.add(m);
            if(g.rng.nextFloat()<0.35f) makeClue(m);
            g.say("You obtained a TREASURE MAP"+(why==null?"":" ("+why+")")+". "+(m.clue!=null?"It is cryptic: "+m.clue:"It marks a spot "+(int)d+" paces away "+dirName(a)+".")); return true; }
        return false; }
    /** A cryptic map names a landmark instead of your own position. Reads: from <town>, walk about N paces <dir>. */
    void makeClue(Map m){ World.Poi p=g.world.nearestPoi(m.x,m.z,900f); if(p==null) return; float dx=m.x-p.x,dz=m.z-p.z; int d=Math.max(50,Math.round((float)Math.sqrt(dx*dx+dz*dz)/50f)*50); m.clue="From "+p.name+", walk about "+d+" paces "+dirName((float)Math.atan2(dz,dx))+"."; }
    static final String[] DIR={"east","south-east","south","south-west","west","north-west","north","north-east"};
    public static String dirName(float ang){ int i=Math.round(ang/(6.2832f/8f)); return DIR[((i%8)+8)%8]; }
    public Map nearest(){ Map b=null; float bd=1e18f; for(Map m:maps){ float d=g.dist2xz(m.x,m.z,g.active.x,g.active.z); if(d<bd){ bd=d; b=m; } } return b; }
    public String hudLine(){ if(g.active==null||maps.isEmpty()) return null; Map m=nearest(); float dx=m.x-g.active.x,dz=m.z-g.active.z; int d=(int)Math.sqrt(dx*dx+dz*dz); if(m.clue!=null&&m.state==0&&d>120) return "Cryptic map: "+m.clue+(maps.size()>1?"  ("+maps.size()+" maps)":""); if(m.state==1) return "Treasure: defeat the guardians ("+m.guards.size()+" left)"; return "Treasure: "+d+" paces "+dirName((float)Math.atan2(dz,dx))+(maps.size()>1?"  ("+maps.size()+" maps)":""); }
    public void tick(float dt){ if(g.active==null||g.active.dead||maps.isEmpty()) return; pulse+=dt; boolean ping=pulse>=1f; if(ping) pulse=0f;
        for(int i=maps.size()-1;i>=0;i--){ Map m=maps.get(i); float d2=g.dist2xz(m.x,m.z,g.active.x,g.active.z);
            if(ping&&d2<70f*70f&&m.state==0) g.fx(5,m.x,g.world.height(m.x,m.z),m.z,0f,0f,1.2f,1.5f,0xffe060);
            if(m.state==0&&d2<6f*6f&&g.calmNow()) dig(m);
            else if(m.state==1){ for(int k=m.guards.size()-1;k>=0;k--) if(m.guards.get(k).dead) m.guards.remove(k); if(m.guards.isEmpty()){ claim(m); maps.remove(i); } } } }
    void dig(Map m){ m.state=1; m.guards.clear(); int n=3+m.lv/5; int[] types={Defs.BANDIT,Defs.SKELETON,Defs.GOBLIN,Defs.ORC}; int ty=types[g.rng.nextInt(types.length)]; g.say("You dig... and the hoard's guardians rise from the earth!"); g.snd(Sfx.HORN,m.x,m.z);
        for(int i=0;i<n;i++){ float a=i*6.2832f/n; Game.Unit u=g.makeFoe(i==0&&n>=4?Defs.TROLL:ty,m.lv+1,m.x+(float)Math.cos(a)*9f,m.z+(float)Math.sin(a)*9f); u.target=g.active; g.units.add(u); m.guards.add(u); } }
    void claim(Map m){ int lv=m.lv; dug++; int gold=(int)((90*lv+g.rng.nextInt(60*lv+1))*(m.clue!=null?1.5f:1f)); g.gold+=gold; g.gainXp(g.active,30L*lv); Item a=Item.gen(g.rng,lv+2,g.rng.nextInt(5),3),b=Item.gen(g.rng,lv+1,g.rng.nextInt(5),2+g.rng.nextInt(2)); g.giveItem(a); g.giveItem(b);
        g.say("TREASURE UNEARTHED: "+gold+" gold, "+a.name+" and "+b.name+"!"); g.snd(Sfx.FANFARE,m.x,m.z); if(g.rng.nextFloat()<0.15f) g.rollRelic(Math.max(1,g.active.level)); g.chronicle("Unearthed a hidden hoard."); g.trials.onTreasure(); g.live.onTreasure(); }
    public JSONArray save(){ JSONArray a=new JSONArray(); try{ for(Map m:maps){ JSONArray r=new JSONArray(); r.put((double)m.x); r.put((double)m.z); r.put(m.lv); if(m.clue!=null) r.put(m.clue); a.put(r); } }catch(Exception e){} return a; }
    public void load(JSONArray a,int dug){ maps.clear(); this.dug=dug; if(a==null) return; for(int i=0;i<a.length()&&i<MAX;i++){ JSONArray r=a.optJSONArray(i); if(r==null||r.length()<3) continue; Map m=new Map(); m.x=(float)r.optDouble(0); m.z=(float)r.optDouble(1); m.lv=Math.max(1,r.optInt(2,1)); if(r.length()>3) m.clue=r.optString(3,null); maps.add(m); } }
}
