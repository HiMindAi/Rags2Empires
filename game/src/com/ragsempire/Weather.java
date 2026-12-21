package com.ragsempire;
import java.util.*;
import org.json.*;

/** Roaming weather: rain douses fire and amplifies shock, storms call lightning on whoever stands in the open, fog hides armies, and ships labour in heavy seas. */
public final class Weather {
    public static final int CLEAR=0,CLOUDY=1,RAIN=2,STORM=3,FOG=4;
    public static final String[] NAME={"Clear","Overcast","Rain","Thunderstorm","Fog"};
    public static final String[] START={"The sky clears.","Clouds roll in and the light turns grey.","Rain begins to fall.","A thunderstorm breaks overhead! Lightning will strike the open ground.","A thick fog creeps over the land."};
    static final float[] TARGET={0f,0.4f,0.7f,1f,0.85f};
    final Game g;
    public int type; public float left=240f,level;
    public static final class Strike { public float x,z,t; }
    public final ArrayList<Strike> strikes=new ArrayList<>(); float strikeT=6f,thunderT=10f;
    public Weather(Game g){ this.g=g; }
    boolean outdoors(){ return g.delveFloor<=0; }
    /** rain and storms fall as snow and blizzards over snow and ice */
    public boolean snow(){ return outdoors()&&(type==RAIN||type==STORM)&&level>0.3f&&g.active!=null&&(g.active.terr==World.B_SNOW||g.active.terr==World.B_ICE); }
    public boolean wet(){ return outdoors()&&(type==RAIN||type==STORM)&&level>0.4f&&!snow(); }
    public float detectMul(){ if(!outdoors()) return 1f; if(snow()) return type==STORM?1f-0.3f*level:1f-0.1f*level; return type==FOG?1f-0.45f*level:type==STORM?1f-0.15f*level:1f; }
    public float seaMul(){ return type==STORM?1f-0.12f*level:type==RAIN?1f-0.04f*level:1f; }
    public float visual(){ return outdoors()?level:0f; }
    /** ambience loudness for the audio thread: {rain, wind} 0..1 */
    public float rainVol(){ return (type==RAIN||type==STORM)&&outdoors()&&!snow()?Math.min(1f,level)*(type==STORM?1f:0.7f):0f; }
    public float windVol(){ if(!outdoors()) return 0f; float v=snow()?(type==STORM?1f:0.45f)*level:type==STORM?0.5f*level:type==FOG?0.25f*level:type==CLOUDY?0.12f*level:0f; return Math.min(1f,v); }
    public String label(){ return snow()?(type==STORM?"Blizzard":"Snow"):NAME[type]; }
    int pick(){ int[] w={34,18,20,9,12}; w[type]=Math.max(1,w[type]/3); int s=0; for(int v:w) s+=v; int r=g.rng.nextInt(s); for(int i=0;i<5;i++){ r-=w[i]; if(r<0) return i; } return 0; }
    public void set(int tp,float dur){ type=Math.max(0,Math.min(4,tp)); left=dur; strikes.clear(); strikeT=4f+g.rng.nextFloat()*4f; }
    public void tick(float dt){ if(g.active==null) return; left-=dt; if(left<=0f){ int n=pick(); set(n,120f+g.rng.nextFloat()*220f); if(outdoors()) g.say(snow()&&n==RAIN?"Snow begins to fall.":snow()&&n==STORM?"A blizzard howls in off the peaks!":START[n]); }
        float tg=TARGET[type]; level+=Math.max(-0.2f*dt,Math.min(0.2f*dt,tg-level));
        if(wet()){ for(Game.Unit u:g.units){ if(u.burnT>0f&&!u.dead){ u.burnT-=dt; } } }
        for(int i=strikes.size()-1;i>=0;i--){ Strike s=strikes.get(i); s.t-=dt; if(s.t<=0f){ strikes.remove(i); land(s); } }
        if(type==STORM&&level>0.6f&&outdoors()&&!snow()){ strikeT-=dt; thunderT-=dt; if(thunderT<=0f){ thunderT=14f+g.rng.nextFloat()*16f; g.snd(Sfx.THUNDER,g.active.x,g.active.z); } if(strikeT<=0f){ strikeT=4f+g.rng.nextFloat()*6f; aim(); } } }
    void aim(){ ArrayList<Game.Unit> c=new ArrayList<>(); for(Game.Unit u:g.units){ if(u.dead||u.down||u.prey()) continue; float dx=u.x-g.active.x,dz=u.z-g.active.z; if(dx*dx+dz*dz<45f*45f) c.add(u); } if(c.isEmpty()||strikes.size()>=4) return;
        Game.Unit t=c.get(g.rng.nextInt(c.size())); Strike s=new Strike(); s.x=t.x+(g.rng.nextFloat()-0.5f)*2f; s.z=t.z+(g.rng.nextFloat()-0.5f)*2f; s.t=1.3f; strikes.add(s); g.fx(1,s.x,g.world.height(s.x,s.z)+0.2f,s.z,0,0,3.6f,s.t,0xfff0a0); }
    void land(Strike s){ float y=g.world.height(s.x,s.z); g.fx(7,s.x,y,s.z,0,0,4f,0.5f,0xe8f0ff); g.fx(1,s.x,y+0.3f,s.z,0,0,5f,0.4f,0xffffff); g.snd(Sfx.THUNDER,s.x,s.z);
        for(Game.Unit o:new ArrayList<>(g.units)){ if(o.dead||o.down||o.prey()) continue; float dx=o.x-s.x,dz=o.z-s.z; if(dx*dx+dz*dz>3.6f*3.6f) continue; g.hurt(null,o,o.maxhp*0.08f+10f+2f*o.level,0xe8f0ff,false); if(!o.dead) g.applyStatus(null,o,Game.ST_SHOCK,10f); } }
    // ---- save
    public JSONArray save(){ JSONArray a=new JSONArray(); try{ a.put(type); a.put((double)left); a.put((double)level); }catch(Exception e){} return a; }
    public void load(JSONArray a){ if(a==null||a.length()<3) return; try{ type=Math.max(0,Math.min(4,a.getInt(0))); left=(float)a.getDouble(1); level=(float)a.getDouble(2); }catch(Exception e){} }
}
