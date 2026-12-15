package com.ragsempire;
import java.util.*;
public class TerrTest { public static void main(String[] a){
  int fails=0;
  for(int b=World.B_SWAMP;b<=World.B_FEY;b++){
    Game g=Game.newGame(5); World w=g.world; float[] at=null;
    outer: for(int i=-120;i<120;i++)for(int j=-120;j<120;j++){ float x=i*30f,z=j*30f; if(w.biome(x,z)==b&&w.biome(x+6,z)==b&&w.biome(x,z+6)==b&&w.walkable(x,z)&&w.nearestPoi(x,z,60)==null){ at=new float[]{x,z}; break outer; } }
    if(at==null){ System.out.println("NO "+Terrain.name(b)+" found"); fails++; continue; }
    Game.Unit u=g.active; u.x=at[0]; u.z=at[1]; u.y=w.height(u.x,u.z); g.units.removeIf(o->o.kind==2);
    u.hp=u.maxhp*0.5f; u.lastDmgT=99; float hp0=u.hp; float x0=u.x,z0=u.z;
    for(int i=0;i<200;i++){ g.update(0.05f); g.units.removeIf(o->o.kind==2); if(u.terr!=b&&i>5) break; }
    float dh=u.hp-hp0; String eff=Terrain.DOT[b]>0?(dh<0?"drains":"NO DRAIN"):Terrain.HEAL[b]>0?(dh>0?"heals":"NO HEAL"):"neutral";
    if(Terrain.DOT[b]>0&&dh>=0) fails++; if(Terrain.HEAL[b]>0&&dh<=0) fails++;
    // speed: walk for 2s
    u.x=at[0]; u.z=at[1]; u.terr=b; u.terrT=5; float sx=u.x,sz=u.z; for(int i=0;i<40;i++){ g.step(u,1,0,0.05f,1f); }
    float dist=(float)Math.hypot(u.x-sx,u.z-sz); float expect=u.speed*Terrain.SPEED[b]*2f;
    System.out.printf("%-10s at (%.0f,%.0f) hp %.1f->%.1f %s | walked %.1f (expect<=%.1f) lava=%s%n",Terrain.name(b),at[0],at[1],hp0,u.hp,eff,dist,expect,w.lava(at[0],at[1]));
  }
  // lava impassable + exists
  World w=new World(5); int lava=0,tot=0; for(int i=-100;i<100;i++)for(int j=-100;j<100;j++){ float x=i*12f,z=j*12f; if(w.biome(x,z)==World.B_VOLCANIC){ tot++; if(w.lava(x,z)){ lava++; if(w.walkable(x,z)) fails++; } } }
  System.out.println("volcanic samples="+tot+" lava="+lava);
  // stealth effect: foe at 20m sees hero in meadow but not in jungle
  Game g=Game.newGame(9); Game.Unit h=g.active; h.x=0;h.z=0; h.terr=World.B_GRASS; Game.Unit f=g.makeFoe(Defs.WOLF,1,16,0); g.units.add(f);
  Game.Unit tg=null; h.terr=World.B_JUNGLE; f.target=null; for(int i=0;i<40&&f.target==null;i++){ g.update(0.05f); h.terr=World.B_JUNGLE; h.terrT=9; }
  System.out.println("jungle stealth: foe at 16m noticed hero? "+(f.target!=null)+" (expect false, range 15*0.5=7.5)");
  if(f.target!=null) fails++;
  System.out.println("FAILS="+fails);
}}
