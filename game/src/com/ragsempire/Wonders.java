package com.ragsempire;
import java.util.*;
import org.json.*;

/** The two capstone buildings: the HARP Tower (Science) rules a region's weather, the Terraform Tower (Magic) remakes a region's biome. */
public final class Wonders {
    final Game g;
    public Wonders(Game g){ this.g=g; }
    public static final int HARP=0,TERRA=1;
    public static final int[] BIOMES={World.B_GRASS,World.B_FOREST,World.B_DESERT,World.B_SNOW,World.B_ROCK,World.B_SWAMP,World.B_JUNGLE,World.B_SAVANNA,World.B_BADLANDS,World.B_VOLCANIC,World.B_ICE,World.B_FEY};
    public static final int[] WEATHERS={Weather.CLEAR,Weather.CLOUDY,Weather.RAIN,Weather.STORM,Weather.FOG};
    public static final float HARP_SECS=300f,HARP_CD=60f;
    final HashMap<String,Float> harpCd=new HashMap<>();

    public static String name(int kind){ return kind==HARP?"HARP Tower":"Terraform Tower"; }
    public static int level(Game.Own o,int kind){ return kind==HARP?o.harp:o.terra; }
    // ---- unlocking and building
    /** the final level of the Science (Engineering) or Magic (Arcana) skill: any hero of yours at the cap */
    public boolean unlocked(int kind){ for(Game.Unit h:g.roster){ if(h==null||h.dead) continue; if((kind==HARP?h.eng:h.arc)>=Lore.SKILL_MAX) return true; } return false; }
    public int cost(int kind){ return kind==HARP?20000:25000; }
    public int[] mats(int kind){ return kind==HARP?new int[]{0,150,300,400}:new int[]{0,200,400,150}; }
    public String buildBlock(World.Poi p,int kind){ Game.Own o=p==null?null:g.owned.get(p.id); if(o==null) return "Not yours"; if(level(o,kind)>0) return "Already built"; if(!unlocked(kind)) return kind==HARP?"Needs a hero with Engineering "+Lore.SKILL_MAX:"Needs a hero with Arcana "+Lore.SKILL_MAX;
        if((kind==HARP?o.forge:o.sanctum)<5) return kind==HARP?"Needs a level 5 Forge here":"Needs a level 5 Sanctum here"; if(g.gold<cost(kind)) return "Not enough gold"; if(!g.canPay(mats(kind))) return "Not enough materials"; return null; }
    public boolean build(World.Poi p,int kind){ if(buildBlock(p,kind)!=null) return false; Game.Own o=g.owned.get(p.id); g.gold-=cost(kind); g.pay(mats(kind)); if(kind==HARP) o.harp=1; else o.terra=1;
        g.fx(2,p.x,g.world.height(p.x,p.z)+0.3f,p.z,0,0,16f,1.6f,kind==HARP?0x60d0ff:0xc060ff); g.fx(5,p.x,g.world.height(p.x,p.z),p.z,0,0,10f,2f,kind==HARP?0x60d0ff:0xc060ff); g.snd(Sfx.FANFARE,p.x,p.z); g.say("The "+name(kind)+" of "+p.name+" is complete!"); return true; }
    // ---- HARP: weather control
    public static int rx(World.Poi p){ return World.floorDiv(p.x,World.REG); } public static int rz(World.Poi p){ return World.floorDiv(p.z,World.REG); }
    public static String key(World.Poi p){ return rx(p)+","+rz(p); }
    public boolean harpAt(float x,float z){ World.Poi p=g.world.poiNear(x,z); if(p==null) return false; Game.Own o=g.owned.get(p.id); return o!=null&&o.harp>0; }
    public int harpCost(int type){ return type==Weather.CLEAR||type==Weather.CLOUDY?250:type==Weather.STORM?700:450; }
    public float cooldown(World.Poi p){ Float f=harpCd.get(key(p)); return f==null?0f:Math.max(0f,f-g.playTime); }
    public String harpBlock(World.Poi p,int type){ Game.Own o=p==null?null:g.owned.get(p.id); if(o==null||o.harp<=0) return "No HARP Tower here"; if(cooldown(p)>0f) return "The array is recharging ("+(int)cooldown(p)+"s)"; if(g.gold<harpCost(type)) return "Not enough gold"; if(g.mat[3]<8) return "Needs 8 iron"; return null; }
    public boolean harpSet(World.Poi p,int type){ if(harpBlock(p,type)!=null) return false; g.gold-=harpCost(type); g.mat[3]-=8; harpCd.put(key(p),g.playTime+HARP_CD); g.weather.setRegion(key(p),type,HARP_SECS);
        g.fx(2,p.x,g.world.height(p.x,p.z)+0.3f,p.z,0,0,20f,1.2f,0x60d0ff); g.say("The HARP array hums: "+Weather.NAME[type]+" over "+p.name+" for "+(int)(HARP_SECS/60)+" minutes."); return true; }
    public boolean harpRelease(World.Poi p){ if(p==null) return false; return g.weather.clearRegion(key(p)); }
    // ---- Terraform
    public int terraCost(int biome){ return 3000; }
    public int[] terraMats(){ return new int[]{0,0,80,20}; }
    public String terraBlock(World.Poi p,int biome){ Game.Own o=p==null?null:g.owned.get(p.id); if(o==null||o.terra<=0) return "No Terraform Tower here"; if(biome>=0&&biome==current(p)) return "Already that biome"; int c=biome<0?500:terraCost(biome); if(g.gold<c) return "Not enough gold"; if(biome>=0&&!g.canPay(terraMats())) return "Needs 80 stone, 20 iron"; if(g.hostileNear(g.active,30f)) return "Not with enemies about"; return null; }
    /** the region's dominant dry-land biome (its override if terraformed) */
    public int current(World.Poi p){ int tb=g.world.terraAt(p.x,p.z); if(tb>=0) return tb; int[] n=new int[16]; int rx0=rx(p)*World.REG,rz0=rz(p)*World.REG; for(int i=0;i<8;i++) for(int j=0;j<8;j++){ float x=rx0+(i+0.5f)*World.REG/8f,z=rz0+(j+0.5f)*World.REG/8f; float h=g.world.height(x,z); if(h<0.9f) continue; n[g.world.biomeAt(x,z,h)]++; } int best=World.B_GRASS,bc=-1; for(int b=0;b<n.length;b++) if(n[b]>bc){ bc=n[b]; best=b; } return best; }
    public boolean terraform(World.Poi p,int biome){ if(terraBlock(p,biome)!=null) return false; g.gold-=biome<0?500:terraCost(biome); if(biome>=0) g.pay(terraMats());
        g.world.setTerra(rx(p),rz(p),biome); dirtyRegion(rx(p),rz(p)); g.fx(2,p.x,g.world.height(p.x,p.z)+0.3f,p.z,0,0,40f,2f,0xc060ff); g.fx(5,p.x,g.world.height(p.x,p.z),p.z,0,0,20f,2.5f,0xe0a0ff); g.snd(Sfx.BUFF,p.x,p.z);
        g.say(biome<0?"The land around "+p.name+" returns to its natural shape.":"The land around "+p.name+" reshapes itself into "+Terrain.NAME[biome]+"!"); return true; }
    void dirtyRegion(int rx,int rz){ int c0x=World.floorDiv(rx*World.REG,World.CH)-1,c1x=World.floorDiv((rx+1)*World.REG,World.CH)+1,c0z=World.floorDiv(rz*World.REG,World.CH)-1,c1z=World.floorDiv((rz+1)*World.REG,World.CH)+1; for(int i=c0x;i<=c1x;i++) for(int j=c0z;j<=c1z;j++) g.chunkDirty.add(new int[]{i,j}); }
    // ---- save
    public JSONObject save(){ JSONObject o=new JSONObject(); try{ JSONArray t=new JSONArray(); for(Map.Entry<Long,Integer> e:g.world.terra.entrySet()){ long k=e.getKey(); t.put(new JSONArray(new int[]{(int)(k>>32),(int)k,e.getValue()})); } o.put("tf",t); }catch(Exception e){} return o; }
    public void load(JSONObject o){ if(o==null) return; JSONArray t=o.optJSONArray("tf"); if(t==null) return; try{ for(int i=0;i<t.length();i++){ JSONArray a=t.getJSONArray(i); int b=a.getInt(2); if(b>=0&&b<Terrain.NAME.length) g.world.setTerra(a.getInt(0),a.getInt(1),b); } }catch(Exception e){} }
}
